package com.project.bookshelf.dto;

import lombok.Data;

@Data
public class BookshelfRequest {
    private String name;

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }
}
