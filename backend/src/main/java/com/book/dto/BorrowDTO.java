package com.book.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDate;

@Data
public class BorrowDTO {

    @NotNull(message = "图书ID不能为空")
    private Long bookId;

    private String remark;

    private LocalDate dueDate;
}
