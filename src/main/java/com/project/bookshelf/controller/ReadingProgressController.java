package com.project.bookshelf.controller;

import com.project.bookshelf.entity.ReadingProgress;
import com.project.bookshelf.service.ReadingProgressService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/reading-progress")
public class ReadingProgressController {
    private final ReadingProgressService readingProgressService;

    public ReadingProgressController(ReadingProgressService readingProgressService) {
        this.readingProgressService = readingProgressService;
    }

    @PostMapping("/{bookId}")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<ReadingProgress> updateProgress(@PathVariable Long bookId, @RequestParam int currentPage) {
        try {
            ReadingProgress progress = readingProgressService.updateProgress(bookId, currentPage);
            return ResponseEntity.ok(progress);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(null);
        }
    }

    @GetMapping("/{bookId}")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<ReadingProgress> getProgress(@PathVariable Long bookId) {
        try {
            ReadingProgress progress = readingProgressService.getProgress(bookId);
            return ResponseEntity.ok(progress);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(null);
        }
    }
}
