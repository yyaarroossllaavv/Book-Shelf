package com.project.bookshelf.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.util.List;

@Entity
@Table(name = "bookshelves")
@Data
public class Bookshelf {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @OneToMany(mappedBy = "bookshelf")
    private List<BookshelfBook> bookshelfBooks;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public List<BookshelfBook> getBookshelfBooks() {
        return bookshelfBooks;
    }

    public void setBookshelfBooks(List<BookshelfBook> bookshelfBooks) {
        this.bookshelfBooks = bookshelfBooks;
    }
}
