package com.project.bookshelf.repository;

import com.project.bookshelf.entity.BookAccessRequest;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface BookAccessRequestRepository extends JpaRepository<BookAccessRequest, Long> {
    List<BookAccessRequest> findByBookOwnerId(Long ownerId);
    List<BookAccessRequest> findByRequesterId(Long requesterId);
}