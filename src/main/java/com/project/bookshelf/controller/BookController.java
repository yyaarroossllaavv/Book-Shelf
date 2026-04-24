package com.project.bookshelf.controller;

import com.project.bookshelf.dto.BookRequest;
import com.project.bookshelf.entity.Book;
import com.project.bookshelf.service.BookService;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/books")
public class BookController {
    private final BookService bookService;

    public BookController(BookService bookService) {
        this.bookService = bookService;
    }

    private final Logger logger = LoggerFactory.getLogger(BookController.class);

    @PostMapping(consumes = "multipart/form-data")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<?> addBook(@RequestPart("book") @Valid BookRequest request, @RequestPart("file") MultipartFile file) {
        try {
            Book book = bookService.addBook(request, file);
            logger.info("Book added successfully with ID: {}", book.getId());
            return ResponseEntity.ok(book);
        } catch (IllegalArgumentException e) {
            logger.error("Validation error: {}", e.getMessage());
            return ResponseEntity.badRequest().body("Validation error: " + e.getMessage());
        } catch (Exception e) {
            logger.error("General error: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Failed to add book: " + e.getMessage());
        }
    }

    @GetMapping
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<List<Book>> getUserBooks() {
        try {
            List<Book> books = bookService.getUserBooks();
            return ResponseEntity.ok(books);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(null);
        }
    }

    @GetMapping("/{id}/read")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<?> readBook(@PathVariable Long id, @RequestParam(defaultValue = "1") int page) {
        try {
            String content = bookService.getBookContent(id, page);
            return ResponseEntity.ok(content);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body("Error: " + e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Failed to read book: " + e.getMessage());
        }
    }
}
