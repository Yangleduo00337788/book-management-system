package com.book.enums;

import lombok.Getter;

@Getter
public enum UserRole {

    ADMIN("admin", "管理员"),
    LIBRARIAN("librarian", "馆员"),
    READER("reader", "读者");

    private final String key;
    private final String name;

    UserRole(String key, String name) {
        this.key = key;
        this.name = name;
    }
}
