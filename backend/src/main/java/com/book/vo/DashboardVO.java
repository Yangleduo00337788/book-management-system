package com.book.vo;

import lombok.Data;
import java.util.List;
import java.util.Map;

@Data
public class DashboardVO {

    private Long totalBooks;
    private Long totalUsers;
    private Long borrowingCount;
    private Long overdueCount;
    private Long todayBorrows;
    private Long todayReturns;
    private List<Map<String, Object>> categoryStats;
    private List<Map<String, Object>> monthlyBorrows;
    private List<Map<String, Object>> hotBooks;
    private List<Map<String, Object>> activeUsers;
}
