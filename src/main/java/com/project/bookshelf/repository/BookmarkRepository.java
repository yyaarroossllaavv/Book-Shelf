package com.project.bookshelf.repository;

import com.project.bookshelf.entity.Bookmark;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface BookmarkRepository extends JpaRepository<Bookmark, Long> {
    List<Bookmark> findByUserIdAndBookId(Long userId, Long bookId);
}
