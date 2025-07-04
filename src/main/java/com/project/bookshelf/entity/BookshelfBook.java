package com.project.bookshelf.entity;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Data
@Table(name = "bookshelf_books")
public class BookshelfBook {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "bookshelf_id", nullable = false)
    private Bookshelf bookshelf;

    @ManyToOne
    @JoinColumn(name = "book_id", nullable = false)
    private Book book;
}
