package com.project.bookshelf.repository;

import com.project.bookshelf.entity.BookshelfBook;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BookshelfBookRepository extends JpaRepository<BookshelfBook, Long> {
}