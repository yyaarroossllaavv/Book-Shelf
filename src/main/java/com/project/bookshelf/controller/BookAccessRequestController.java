package com.project.bookshelf.controller;

import com.project.bookshelf.dto.AccessRequestRequest;
import com.project.bookshelf.dto.ApproveRequest;
import com.project.bookshelf.dto.RejectRequest;
import com.project.bookshelf.entity.BookAccessRequest;
import com.project.bookshelf.service.BookAccessRequestService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/book-access-requests")
public class BookAccessRequestController {
    private final BookAccessRequestService bookAccessRequestService;

    public BookAccessRequestController(BookAccessRequestService bookAccessRequestService) {
        this.bookAccessRequestService = bookAccessRequestService;
    }

    @PostMapping("/{bookId}")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<BookAccessRequest> createRequest(@PathVariable Long bookId, @RequestBody AccessRequestRequest request) {
        try {
            BookAccessRequest accessRequest = bookAccessRequestService.createRequest(bookId, request.getComment());
            return ResponseEntity.ok(accessRequest);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(null);
        }
    }

    @GetMapping("/owner")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<List<BookAccessRequest>> getOwnerRequests() {
        try {
            List<BookAccessRequest> requests = bookAccessRequestService.getOwnerRequests();
            return ResponseEntity.ok(requests);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(null);
        }
    }

    @GetMapping("/requester")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<List<BookAccessRequest>> getUserRequests() {
        try {
            List<BookAccessRequest> requests = bookAccessRequestService.getUserRequests();
            return ResponseEntity.ok(requests);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(null);
        }
    }

    @PostMapping("/{requestId}/approve")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<BookAccessRequest> approveRequest(@PathVariable Long requestId, @RequestBody ApproveRequest request) {
        try {
            BookAccessRequest accessRequest = bookAccessRequestService.approveRequest(requestId, request.isTemporary(), request.getDays());
            return ResponseEntity.ok(accessRequest);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(null);
        }
    }

    @PostMapping("/{requestId}/reject")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<BookAccessRequest> rejectRequest(@PathVariable Long requestId, @RequestBody RejectRequest request) {
        try {
            BookAccessRequest accessRequest = bookAccessRequestService.rejectRequest(requestId, request.getRejectionReason());
            return ResponseEntity.ok(accessRequest);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(null);
        }
    }
}
