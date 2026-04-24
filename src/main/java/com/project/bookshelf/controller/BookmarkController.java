package com.project.bookshelf.controller;

import com.project.bookshelf.entity.Bookmark;
import com.project.bookshelf.service.BookmarkService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/bookmarks")
public class BookmarkController {
    private final BookmarkService bookmarkService;

    public BookmarkController(BookmarkService bookmarkService) {
        this.bookmarkService = bookmarkService;
    }

    @PostMapping("/{bookId}")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<Bookmark> addBookmark(@PathVariable Long bookId, @RequestParam int pageNumber, @RequestParam(required = false) String note) {
        try {
            Bookmark bookmark = bookmarkService.addBookmark(bookId, pageNumber, note);
            return ResponseEntity.ok(bookmark);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(null);
        }
    }

    @GetMapping("/{bookId}")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<List<Bookmark>> getBookmarks(@PathVariable Long bookId) {
        try {
            List<Bookmark> bookmarks = bookmarkService.getBookmarks(bookId);
            return ResponseEntity.ok(bookmarks);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(null);
        }
    }
}
