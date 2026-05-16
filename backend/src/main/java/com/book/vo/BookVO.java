package com.book.vo;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
public class BookVO {

    private Long id;
    private String isbn;
    private String title;
    private String author;
    private String publisher;
    private LocalDate publishDate;
    private Long categoryId;
    private String categoryName;
    private String coverImage;
    private String description;
    private BigDecimal price;
    private Integer pageCount;
    private String language;
    private Integer totalCount;
    private Integer availableCount;
    private Integer borrowedCount;
    private String location;
    private String tags;
    private BigDecimal rating;
    private Integer ratingCount;
    private Integer status;
    private LocalDateTime createTime;
}
