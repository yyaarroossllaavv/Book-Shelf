package com.project.bookshelf.service;

import com.project.bookshelf.entity.Book;
import com.project.bookshelf.entity.Bookmark;
import com.project.bookshelf.entity.User;
import com.project.bookshelf.repository.BookRepository;
import com.project.bookshelf.repository.BookmarkRepository;
import com.project.bookshelf.repository.UserRepository;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class BookmarkService {
    private final BookmarkRepository bookmarkRepository;
    private final BookRepository bookRepository;
    private final UserRepository userRepository;

    public BookmarkService(BookmarkRepository bookmarkRepository, BookRepository bookRepository, UserRepository userRepository) {
        this.bookmarkRepository = bookmarkRepository;
        this.bookRepository = bookRepository;
        this.userRepository = userRepository;
    }

    public Bookmark addBookmark(Long bookId, int pageNumber, String note) {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
        Book book = bookRepository.findById(bookId)
                .orElseThrow(() -> new IllegalArgumentException("Book not found"));
        if (!book.getOwner().getId().equals(user.getId()) || !book.isConverted()) {
            throw new IllegalArgumentException("Book not accessible");
        }

        Bookmark bookmark = new Bookmark();
        bookmark.setUser(user);
        bookmark.setBook(book);
        bookmark.setPageNumber(pageNumber);
        bookmark.setNote(note);
        bookmark.setCreatedAt(LocalDateTime.now());
        return bookmarkRepository.save(bookmark);
    }

    public List<Bookmark> getBookmarks(Long bookId) {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
        return bookmarkRepository.findByUserIdAndBookId(user.getId(), bookId);
    }
}
