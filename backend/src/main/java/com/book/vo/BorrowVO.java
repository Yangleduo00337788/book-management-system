package com.book.vo;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class BorrowVO {

    private Long id;
    private Long userId;
    private String userName;
    private Long bookId;
    private String bookTitle;
    private String bookIsbn;
    private String bookCover;
    private LocalDateTime borrowTime;
    private LocalDateTime dueTime;
    private LocalDateTime returnTime;
    private Integer renewCount;
    private Integer maxRenewCount;
    private Integer status;
    private Integer overdueDays;
    private BigDecimal overdueFee;
    private Integer feePaid;
    private String remark;
    private LocalDateTime createTime;
}
