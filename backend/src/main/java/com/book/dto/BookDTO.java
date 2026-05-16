package com.book.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class BookDTO {

    private Long id;

    private String isbn;

    @NotBlank(message = "书名不能为空")
    private String title;

    private String author;

    private String publisher;

    private LocalDate publishDate;

    @NotNull(message = "分类不能为空")
    private Long categoryId;

    private String coverImage;

    private String description;

    private BigDecimal price;

    private Integer pageCount;

    private String language;

    @NotNull(message = "数量不能为空")
    private Integer totalCount;

    private String location;

    private String tags;

    private Integer status;
}
