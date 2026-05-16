package com.book;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@MapperScan("com.book.mapper")
@EnableScheduling
public class BookApplication {

    public static void main(String[] args) {
        SpringApplication.run(BookApplication.class, args);
        System.out.println("============================================");
        System.out.println("  图书管理系统启动成功!");
        System.out.println("  API文档: http://localhost:8080/api/doc.html");
        System.out.println("============================================");
    }
}
