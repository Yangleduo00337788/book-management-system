package com.book.enums;

import lombok.Getter;

@Getter
public enum BorrowStatus {

    CANCELLED(0, "已取消"),
    BORROWING(1, "借阅中"),
    RETURNED(2, "已归还"),
    OVERDUE(3, "已逾期"),
    RESERVED(4, "预约中");

    private final Integer code;
    private final String name;

    BorrowStatus(Integer code, String name) {
        this.code = code;
        this.name = name;
    }
}
