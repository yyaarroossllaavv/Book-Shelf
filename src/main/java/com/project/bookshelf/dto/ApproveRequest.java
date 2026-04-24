package com.project.bookshelf.dto;

import lombok.Data;

@Data
public class ApproveRequest {
    private boolean temporary;
    private Long days;

    public boolean isTemporary() {
        return temporary;
    }

    public void setTemporary(boolean temporary) {
        this.temporary = temporary;
    }

    public Long getDays() {
        return days;
    }

    public void setDays(Long days) {
        this.days = days;
    }
}
