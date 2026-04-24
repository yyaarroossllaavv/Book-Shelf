package com.project.bookshelf.service;

import com.project.bookshelf.entity.Book;
import com.project.bookshelf.entity.ReadingProgress;
import com.project.bookshelf.entity.User;
import com.project.bookshelf.repository.BookRepository;
import com.project.bookshelf.repository.ReadingProgressRepository;
import com.project.bookshelf.repository.UserRepository;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class ReadingProgressService {
    private final ReadingProgressRepository readingProgressRepository;
    private final BookRepository bookRepository;
    private final UserRepository userRepository;

    public ReadingProgressService(ReadingProgressRepository readingProgressRepository, BookRepository bookRepository, UserRepository userRepository) {
        this.readingProgressRepository = readingProgressRepository;
        this.bookRepository = bookRepository;
        this.userRepository = userRepository;
    }

    public ReadingProgress updateProgress(Long bookId, int currentPage) {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
        Book book = bookRepository.findById(bookId)
                .orElseThrow(() -> new IllegalArgumentException("Book not found"));
        if (!book.getOwner().getId().equals(user.getId()) || !book.isConverted()) {
            throw new IllegalArgumentException("Book not accessible");
        }

        ReadingProgress progress = readingProgressRepository.findByUserIdAndBookId(user.getId(), bookId)
                .orElse(new ReadingProgress());
        progress.setUser(user);
        progress.setBook(book);
        progress.setCurrentPage(currentPage);
        progress.setLastUpdated(LocalDateTime.now());

        return readingProgressRepository.save(progress);
    }

    public ReadingProgress getProgress(Long bookId) {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
        return readingProgressRepository.findByUserIdAndBookId(user.getId(), bookId)
                .orElse(null);
    }
}
