package com.project.bookshelf.dto;

import lombok.Data;

@Data
public class AccessRequestRequest {
    private String comment;

    public String getComment() {
        return comment;
    }

    public void setComment(String comment) {
        this.comment = comment;
    }
}
