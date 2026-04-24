package com.project.bookshelf.service;

import com.project.bookshelf.entity.Book;
import com.project.bookshelf.entity.BookAccessRequest;
import com.project.bookshelf.entity.User;
import com.project.bookshelf.repository.BookAccessRequestRepository;
import com.project.bookshelf.repository.BookRepository;
import com.project.bookshelf.repository.UserRepository;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class BookAccessRequestService {
    private final BookAccessRequestRepository bookAccessRequestRepository;
    private final BookRepository bookRepository;
    private final UserRepository userRepository;

    public BookAccessRequestService(BookAccessRequestRepository bookAccessRequestRepository, BookRepository bookRepository, UserRepository userRepository) {
        this.bookAccessRequestRepository = bookAccessRequestRepository;
        this.bookRepository = bookRepository;
        this.userRepository = userRepository;
    }

    public BookAccessRequest createRequest(Long bookId, String comment) {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        User requester = userRepository.findByUsername(username)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
        Book book = bookRepository.findById(bookId)
                .orElseThrow(() -> new IllegalArgumentException("Book not found"));

        BookAccessRequest request = new BookAccessRequest();
        request.setRequester(requester);
        request.setBook(book);
        request.setOwner(book.getOwner());
        request.setComment(comment);
        request.setStatus(BookAccessRequest.RequestStatus.PENDING);
        return bookAccessRequestRepository.save(request);
    }

    public List<BookAccessRequest> getOwnerRequests() {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
        return bookAccessRequestRepository.findByRequesterId(user.getId());
    }

    public List<BookAccessRequest> getUserRequests() {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
        return bookAccessRequestRepository.findByRequesterId(user.getId());
    }

    public BookAccessRequest approveRequest(Long requestId, boolean isTemporary, Long days) {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        User owner = userRepository.findByUsername(username)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
        BookAccessRequest request = bookAccessRequestRepository.findById(requestId)
                .orElseThrow(() -> new IllegalArgumentException("Request not found"));
        if (!request.getOwner().getId().equals(owner.getId())) {
            throw new IllegalArgumentException("Not authorized");
        }

        request.setStatus(BookAccessRequest.RequestStatus.APPROVED);
        request.setAccessType(isTemporary ? BookAccessRequest.AccessType.TEMPORARY : BookAccessRequest.AccessType.PERMANENT);
        if (isTemporary && days != null) {
            request.setExpiryDate(LocalDateTime.now().plusDays(days));
        }
        return bookAccessRequestRepository.save(request);
    }

    public BookAccessRequest rejectRequest(Long requestId, String rejectionReason) {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        User owner = userRepository.findByUsername(username)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
        BookAccessRequest request = bookAccessRequestRepository.findById(requestId)
                .orElseThrow(() -> new IllegalArgumentException("Request not found"));
        if (!request.getOwner().getId().equals(owner.getId())) {
            throw new IllegalArgumentException("Not authorized");
        }

        request.setStatus(BookAccessRequest.RequestStatus.REJECTED);
        request.setComment(rejectionReason);
        return bookAccessRequestRepository.save(request);
    }
}