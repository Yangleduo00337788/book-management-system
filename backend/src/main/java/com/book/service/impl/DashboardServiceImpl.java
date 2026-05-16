package com.book.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.book.entity.BookInfo;
import com.book.entity.BorrowRecord;
import com.book.entity.SysUser;
import com.book.mapper.BookInfoMapper;
import com.book.mapper.BorrowRecordMapper;
import com.book.mapper.SysUserMapper;
import com.book.service.DashboardService;
import com.book.vo.DashboardVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class DashboardServiceImpl implements DashboardService {

    private final BookInfoMapper bookInfoMapper;
    private final SysUserMapper userMapper;
    private final BorrowRecordMapper borrowRecordMapper;

    @Override
    public DashboardVO getDashboardData() {
        DashboardVO vo = new DashboardVO();

        vo.setTotalBooks(bookInfoMapper.selectCount(
                new LambdaQueryWrapper<BookInfo>().eq(BookInfo::getDeleted, 0)));

        vo.setTotalUsers(userMapper.selectCount(
                new LambdaQueryWrapper<SysUser>().eq(SysUser::getDeleted, 0)));

        vo.setBorrowingCount(borrowRecordMapper.selectCount(
                new LambdaQueryWrapper<BorrowRecord>().eq(BorrowRecord::getStatus, 1)));

        vo.setOverdueCount(borrowRecordMapper.selectCount(
                new LambdaQueryWrapper<BorrowRecord>().eq(BorrowRecord::getStatus, 3)));

        LocalDateTime todayStart = LocalDateTime.of(LocalDate.now(), LocalTime.MIN);
        LocalDateTime todayEnd = LocalDateTime.of(LocalDate.now(), LocalTime.MAX);

        vo.setTodayBorrows(borrowRecordMapper.selectCount(
                new LambdaQueryWrapper<BorrowRecord>()
                        .ge(BorrowRecord::getBorrowTime, todayStart)
                        .le(BorrowRecord::getBorrowTime, todayEnd)));

        vo.setTodayReturns(borrowRecordMapper.selectCount(
                new LambdaQueryWrapper<BorrowRecord>()
                        .ge(BorrowRecord::getReturnTime, todayStart)
                        .le(BorrowRecord::getReturnTime, todayEnd)));

        vo.setCategoryStats(bookInfoMapper.selectCategoryStats());
        vo.setMonthlyBorrows(borrowRecordMapper.selectMonthlyBorrows());
        vo.setHotBooks(bookInfoMapper.selectHotBooks(10));
        vo.setActiveUsers(borrowRecordMapper.selectActiveUsers(10));

        return vo;
    }
}
