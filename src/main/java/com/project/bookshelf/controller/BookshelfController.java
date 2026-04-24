package com.project.bookshelf.controller;

import com.project.bookshelf.dto.BookshelfRequest;
import com.project.bookshelf.entity.Bookshelf;
import com.project.bookshelf.service.BookshelfService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/bookshelves")
public class BookshelfController {
    private final BookshelfService bookshelfService;

    public BookshelfController(BookshelfService bookshelfService) {
        this.bookshelfService = bookshelfService;
    }

    @PostMapping
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<Bookshelf> createBookshelf(@RequestBody BookshelfRequest request) {
        try {
            Bookshelf bookshelf = bookshelfService.createBookshelf(request.getName());
            return ResponseEntity.ok(bookshelf);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(null);
        }
    }

    @GetMapping
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<List<Bookshelf>> getUserBookshelves() {
        try {
            List<Bookshelf> bookshelves = bookshelfService.getUserBookshelves();
            return ResponseEntity.ok(bookshelves);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(null);
        }
    }

    @PostMapping("/{bookshelfId}/books/{bookId}")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<Void> addBookToBookshelf(@PathVariable Long bookshelfId, @PathVariable Long bookId) {
        try {
            bookshelfService.addBookToBookshelf(bookshelfId, bookId);
            return ResponseEntity.ok().build();
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @DeleteMapping("/{bookshelfId}")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<Void> deleteBookshelf(@PathVariable Long bookshelfId) {
        try {
            bookshelfService.deleteBookshelf(bookshelfId);
            return ResponseEntity.ok().build();
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        }
    }
}
