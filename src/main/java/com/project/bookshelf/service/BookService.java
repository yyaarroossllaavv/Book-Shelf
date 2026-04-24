package com.project.bookshelf.service;

import com.project.bookshelf.dto.BookRequest;
import com.project.bookshelf.entity.Book;
import com.project.bookshelf.entity.User;
import com.project.bookshelf.repository.BookRepository;
import com.project.bookshelf.repository.UserRepository;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Async;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;


@Service
public class BookService {
    private final Logger logger = LoggerFactory.getLogger(BookService.class);
    private final BookRepository bookRepository;
    private final UserRepository userRepository;
    private final String uploadDir = "uploads/";
    private final String convertedDir = "uploads/converted/";

    public BookService(BookRepository bookRepository, UserRepository userRepository) {
        this.bookRepository = bookRepository;
        this.userRepository = userRepository;
        // Создаём папки при инициализации
        createDirectories();
    }

    private void createDirectories() {
        try {
            Files.createDirectories(Paths.get(uploadDir));
            Files.createDirectories(Paths.get(convertedDir));
            logger.info("Directories created: {} and {}", uploadDir, convertedDir);
        } catch (IOException e) {
            logger.error("Failed to create directories: {}", e.getMessage());
        }
    }

    public Book addBook(BookRequest request, MultipartFile file) throws Exception {
        logger.info("Adding book with title: {}, author: {}", request.getTitle(), request.getAuthor());
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
        logger.info("User found: {}", username);

        // Валидация файла
        if (file.isEmpty()) {
            logger.error("File is empty");
            throw new IllegalArgumentException("File is empty");
        }
        if (file.getSize() > 10 * 1024 * 1024) {
            logger.error("File size exceeds 10MB: {}", file.getSize());
            throw new IllegalArgumentException("File size exceeds 10MB");
        }
        if (!"application/pdf".equals(file.getContentType())) {
            logger.error("Invalid file type: {}", file.getContentType());
            throw new IllegalArgumentException("Only PDF files are supported");
        }

        // Сохранение исходного файла в постоянной папке
        String fileName = UUID.randomUUID().toString() + "_" + file.getOriginalFilename();
        String filePath = uploadDir + fileName;
        Path destPath = Paths.get(filePath);
        logger.info("Saving file to: {}", filePath);
        try {
            Files.copy(file.getInputStream(), destPath, java.nio.file.StandardCopyOption.REPLACE_EXISTING);
            logger.info("File saved successfully at: {}", filePath);
        } catch (IOException e) {
            logger.error("Failed to save file: {}", e.getMessage());
            throw new RuntimeException("Failed to save file: " + e.getMessage(), e);
        }

        Book book = new Book();
        book.setTitle(request.getTitle());
        book.setAuthor(request.getAuthor());
        book.setDescription(request.getDescription());
        book.setFilePath(filePath);
        book.setOwner(user);
        book.setUploadDate(LocalDateTime.now());
        book.setConverted(false);

        Book savedBook = bookRepository.save(book);
        logger.info("Book saved in DB with ID: {}", savedBook.getId());

        // Запуск асинхронной конвертации
        convertBookToHtmlAsync(savedBook.getId(), filePath);

        return savedBook;
    }

    @Async
    public void convertBookToHtmlAsync(Long bookId, String filePath) {
        logger.info("Starting conversion for bookId: {}, filePath: {}", bookId, filePath);
        try {
            File pdfFile = new File(filePath);
            if (!pdfFile.exists()) {
                logger.error("PDF file not found: {}", filePath);
                throw new IllegalArgumentException("PDF file not found at: " + filePath);
            }

            PDDocument document = PDDocument.load(pdfFile);
            PDFTextStripper stripper = new PDFTextStripper();
            String text = stripper.getText(document);
            logger.info("PDF text length: {}", text.length());

            String convertedFileName = UUID.randomUUID().toString() + ".html";
            String convertedFilePath = convertedDir + convertedFileName;
            Path convertedPath = Paths.get(convertedFilePath);
            logger.info("Creating HTML at: {}", convertedFilePath);

            StringBuilder htmlContent = new StringBuilder("<html><body>");
            if (text.trim().isEmpty()) {
                htmlContent.append("<div class=\"page\"><p>No content in PDF</p></div>");
            } else {
                String[] lines = text.split("\n");
                int pageSize = 40;
                for (int i = 0; i < lines.length; i += pageSize) {
                    htmlContent.append("<div class=\"page\">");
                    for (int j = i; j < i + pageSize && j < lines.length; j++) {
                        String line = lines[j].trim().replace("<", "&lt;").replace(">", "&gt;").replace("\r", "").replace("\f", ""); // Экранирование и удаление спецсимволов
                        if (!line.isEmpty()) {
                            htmlContent.append("<p>").append(line).append("</p>");
                        }
                    }
                    htmlContent.append("</div>");
                }
            }
            htmlContent.append("</body></html>");
            logger.info("Generated HTML length: {}", htmlContent.length());

            Files.writeString(convertedPath, htmlContent.toString(), java.nio.charset.StandardCharsets.UTF_8); // Явно UTF-8 для русского текста
            logger.info("HTML saved successfully");

            document.close();

            Book book = bookRepository.findById(bookId)
                    .orElseThrow(() -> new IllegalArgumentException("Book not found"));
            book.setConvertedFilePath(convertedFilePath);
            book.setConverted(true);
            bookRepository.save(book);
            logger.info("Book status updated to converted");
        } catch (IOException e) {
            logger.error("Conversion failed: {}", e.getMessage(), e);
            throw new RuntimeException("Failed to convert PDF to HTML: " + e.getMessage(), e);
        }
    }
//    @Async
//    public void convertBookToHtmlAsync(Long bookId, String filePath) {
//        logger.info("Starting conversion for bookId: {}, filePath: {}", bookId, filePath);
//        try {
//            File pdfFile = new File(filePath);
//            if (!pdfFile.exists()) {
//                logger.error("PDF file not found: {}", filePath);
//                throw new IllegalArgumentException("PDF file not found at: " + filePath);
//            }
//
//            PDDocument document = PDDocument.load(pdfFile);
//            PDFTextStripper stripper = new PDFTextStripper();
//            String text = stripper.getText(document);
//
//            // Создание HTML-файла (не PDF!)
//            String convertedFileName = UUID.randomUUID().toString() + ".html";
//            String convertedFilePath = convertedDir + convertedFileName;
//            Path convertedPath = Paths.get(convertedFilePath);
//            logger.info("Creating HTML at: {}", convertedFilePath);
//            try (FileWriter writer = new FileWriter(convertedPath.toFile())) {
//                writer.write("<html><body>");
//                String[] lines = text.split("\n");
//                int pageSize = 40;
//                for (int i = 0; i < lines.length; i += pageSize) {
//                    writer.write("<div class=\"page\">");
//                    for (int j = i; j < i + pageSize && j < lines.length; j++) {
//                        writer.write("<p>" + lines[j] + "</p>");
//                    }
//                    writer.write("</div>");
//                }
//                writer.write("</body></html>");
//            }
//
//            document.close();
//            logger.info("Conversion completed, HTML saved at: {}", convertedFilePath);
//
//            // Обновление статуса книги в БД
//            Book book = bookRepository.findById(bookId)
//                    .orElseThrow(() -> new IllegalArgumentException("Book not found"));
//            book.setConvertedFilePath(convertedFilePath);
//            book.setConverted(true);
//            bookRepository.save(book);
//            logger.info("Book status updated to converted");
//        } catch (IOException e) {
//            logger.error("Conversion failed: {}", e.getMessage(), e);
//            throw new RuntimeException("Failed to convert PDF to HTML: " + e.getMessage(), e);
//        } catch (Exception e) {
//            logger.error("Unexpected error in conversion: {}", e.getMessage(), e);
//            throw new RuntimeException("Conversion error: " + e.getMessage(), e);
//        }
//    }

    public List<Book> getUserBooks() {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
        return bookRepository.findByOwnerId(user.getId());
    }

//    public String getBookContent(Long bookId, int page) throws Exception {
//        logger.info("Fetching content for bookId: {}, page: {}", bookId, page);
//        String username = SecurityContextHolder.getContext().getAuthentication().getName();
//        User user = userRepository.findByUsername(username)
//                .orElseThrow(() -> new IllegalArgumentException("User not found"));
//        logger.info("User found: {}", username);
//
//        Book book = bookRepository.findById(bookId)
//                .orElseThrow(() -> new IllegalArgumentException("Book not found with ID: " + bookId));
//        logger.info("Book found: {}, converted: {}, convertedFilePath: {}", book.getId(), book.isConverted(), book.getConvertedFilePath());
//
//        if (!book.getOwner().getId().equals(user.getId()) || !book.isConverted()) {
//            logger.warn("Book not accessible: ownerId={}, userId={}, isConverted={}", book.getOwner().getId(), user.getId(), book.isConverted());
//            throw new IllegalArgumentException("Book not accessible");
//        }
//
//        File htmlFile = new File(book.getConvertedFilePath());
//        if (!htmlFile.exists()) {
//            logger.error("Converted HTML file not found at: {}", book.getConvertedFilePath());
//            throw new IllegalArgumentException("Converted file not found at: " + book.getConvertedFilePath());
//        }
//        logger.info("HTML file exists at: {}", book.getConvertedFilePath());
//
//        String htmlContent = Files.readString(htmlFile.toPath());
//        logger.info("HTML content length: {}", htmlContent.length());
//        String[] pages = htmlContent.split("<div class=\"page\">");
//        logger.info("Total pages found: {}", pages.length);
//
//        if (page < 1 || page >= pages.length) {
//            logger.warn("Invalid page number: {}, total pages: {}", page, pages.length);
//            throw new IllegalArgumentException("Invalid page number: " + page + ", total pages: " + pages.length);
//        }
//        logger.info("Returning content for page: {}", page);
//        return pages[page].split("</div>")[0];
//    }

    public String getBookContent(Long bookId, int page) throws Exception {
        logger.info("Fetching content for bookId: {}, page: {}", bookId, page);
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
        logger.info("User found: {}", username);

        Book book = bookRepository.findById(bookId)
                .orElseThrow(() -> new IllegalArgumentException("Book not found with ID: " + bookId));
        logger.info("Book found: {}, converted: {}, convertedFilePath: {}", book.getId(), book.isConverted(), book.getConvertedFilePath());

        if (!book.getOwner().getId().equals(user.getId()) || !book.isConverted()) {
            logger.warn("Book not accessible: ownerId={}, userId={}, isConverted={}", book.getOwner().getId(), user.getId(), book.isConverted());
            throw new IllegalArgumentException("Book not accessible");
        }

        File htmlFile = new File(book.getConvertedFilePath());
        if (!htmlFile.exists()) {
            logger.error("Converted HTML file not found at: {}", book.getConvertedFilePath());
            throw new IllegalArgumentException("Converted file not found at: " + book.getConvertedFilePath());
        }
        logger.info("HTML file exists at: {}", book.getConvertedFilePath());

        String htmlContent = Files.readString(htmlFile.toPath());
        logger.info("HTML content length: {}, first 200 chars: {}", htmlContent.length(), htmlContent.substring(0, Math.min(200, htmlContent.length())));

        if (htmlContent.trim().isEmpty()) {
            logger.warn("HTML content is empty");
            throw new IllegalArgumentException("Book content is empty");
        }

        if (page == 0) {
            logger.info("Returning full HTML content");
            return htmlContent; // Полный HTML для расчёта страниц
        }

        String[] pages = htmlContent.split("<div class=\"page\">");
        logger.info("Total pages found: {}", pages.length);

        if (page < 1 || page > pages.length - 1) { // Изменено на > pages.length - 1
            logger.warn("Invalid page number: {}, total pages: {}", page, pages.length - 1);
            throw new IllegalArgumentException("Invalid page number: " + page + ", total pages: " + (pages.length - 1));
        }

        String pageContent = pages[page].split("</div>")[0];
        logger.info("Returning content for page: {}, length: {}", page, pageContent.length());
        return pageContent;
    }
}