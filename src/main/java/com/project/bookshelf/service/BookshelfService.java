package com.project.bookshelf.service;

import com.project.bookshelf.entity.Book;
import com.project.bookshelf.entity.Bookshelf;
import com.project.bookshelf.entity.BookshelfBook;
import com.project.bookshelf.entity.User;
import com.project.bookshelf.repository.BookRepository;
import com.project.bookshelf.repository.BookshelfBookRepository;
import com.project.bookshelf.repository.BookshelfRepository;
import com.project.bookshelf.repository.UserRepository;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class BookshelfService {
    private final BookshelfRepository bookshelfRepository;
    private final BookshelfBookRepository bookshelfBookRepository;
    private final BookRepository bookRepository;
    private final UserRepository userRepository;

    public BookshelfService(BookshelfRepository bookshelfRepository, BookshelfBookRepository bookshelfBookRepository, BookRepository bookRepository, UserRepository userRepository) {
        this.bookshelfRepository = bookshelfRepository;
        this.bookshelfBookRepository = bookshelfBookRepository;
        this.bookRepository = bookRepository;
        this.userRepository = userRepository;
    }

    public Bookshelf createBookshelf(String name) {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        Bookshelf bookshelf = new Bookshelf();
        bookshelf.setName(name);
        bookshelf.setUser(user);
        return bookshelfRepository.save(bookshelf);
    }

    public List<Bookshelf> getUserBookshelves() {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
        return bookshelfRepository.findByUserId(user.getId());
    }

    public void addBookToBookshelf(Long bookshelfId, Long bookId) {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
        Bookshelf bookshelf = bookshelfRepository.findById(bookshelfId)
                .orElseThrow(() -> new IllegalArgumentException("Bookshelf not found"));
        Book book = bookRepository.findById(bookId)
                .orElseThrow(() -> new IllegalArgumentException("Book not found"));
        if (!bookshelf.getUser().getId().equals(user.getId()) || !book.getOwner().getId().equals(user.getId())) {
            throw new IllegalArgumentException("Access denied");
        }

        BookshelfBook bookshelfBook = new BookshelfBook();
        bookshelfBook.setBookshelf(bookshelf);
        bookshelfBook.setBook(book);
        bookshelfBookRepository.save(bookshelfBook);
    }

    public void deleteBookshelf(Long bookshelfId) {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
        Bookshelf bookshelf = bookshelfRepository.findById(bookshelfId)
                .orElseThrow(() -> new IllegalArgumentException("Bookshelf not found"));
        if (!bookshelf.getUser().getId().equals(user.getId())) {
            throw new IllegalArgumentException("Access denied");
        }
        bookshelfBookRepository.deleteAll(bookshelf.getBookshelfBooks());
        bookshelfRepository.delete(bookshelf);
    }
}
