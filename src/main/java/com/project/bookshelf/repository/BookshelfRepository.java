package com.project.bookshelf.repository;

import com.project.bookshelf.entity.Bookshelf;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface BookshelfRepository extends JpaRepository<Bookshelf, Long> {
    List<Bookshelf> findByUserId(Long userId);
}
