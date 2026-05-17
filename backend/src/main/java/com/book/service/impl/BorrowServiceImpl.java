package com.book.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.dev33.satoken.stp.StpUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.book.common.BusinessException;
import com.book.common.PageResult;
import com.book.dto.BorrowDTO;
import com.book.entity.BookInfo;
import com.book.entity.BorrowRecord;
import com.book.entity.SysNotification;
import com.book.entity.SysUser;
import com.book.mapper.BookInfoMapper;
import com.book.mapper.BorrowRecordMapper;
import com.book.mapper.SysUserMapper;
import com.book.service.BorrowService;
import com.book.service.NotificationService;
import com.book.vo.BorrowVO;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Service
@RequiredArgsConstructor
public class BorrowServiceImpl extends ServiceImpl<BorrowRecordMapper, BorrowRecord> implements BorrowService {

    private final BookInfoMapper bookInfoMapper;
    private final SysUserMapper userMapper;
    private final NotificationService notificationService;

    @Value("${book.borrow.max-renew-count:2}")
    private int maxRenewCount;

    @Value("${book.borrow.overdue-fee-per-day:0.50}")
    private BigDecimal overdueFeePerDay;

    @Override
    public PageResult<BorrowVO> getBorrowPage(Integer page, Integer size, Long userId, Integer status) {
        LambdaQueryWrapper<BorrowRecord> wrapper = new LambdaQueryWrapper<>();
        if (userId != null) {
            wrapper.eq(BorrowRecord::getUserId, userId);
        }
        if (status != null) {
            wrapper.eq(BorrowRecord::getStatus, status);
        }
        wrapper.orderByDesc(BorrowRecord::getCreateTime);

        Page<BorrowRecord> pageResult = page(new Page<>(page, size), wrapper);
        List<BorrowVO> records = BeanUtil.copyToList(pageResult.getRecords(), BorrowVO.class);

        records.forEach(vo -> {
            SysUser user = userMapper.selectById(vo.getUserId());
            if (user != null) {
                vo.setUserName(user.getRealName() != null ? user.getRealName() : user.getUsername());
            }
            BookInfo book = bookInfoMapper.selectById(vo.getBookId());
            if (book != null) {
                vo.setBookTitle(book.getTitle());
                vo.setBookIsbn(book.getIsbn());
                vo.setBookCover(book.getCoverImage());
            }
        });

        return PageResult.of(records, pageResult.getTotal(), pageResult.getSize(), pageResult.getCurrent());
    }

    @Override
    @Transactional
    public void borrowBook(BorrowDTO dto) {
        Long userId = StpUtil.getLoginIdAsLong();

        SysUser user = userMapper.selectById(userId);
        if (user == null) {
            throw BusinessException.notFound("用户不存在");
        }

        long borrowingCount = count(new LambdaQueryWrapper<BorrowRecord>()
                .eq(BorrowRecord::getUserId, userId)
                .eq(BorrowRecord::getStatus, 1));
        if (borrowingCount >= user.getMaxBorrowCount()) {
            throw BusinessException.badRequest("已达到最大借阅数量限制");
        }

        BookInfo book = bookInfoMapper.selectById(dto.getBookId());
        if (book == null || book.getDeleted() == 1) {
            throw BusinessException.notFound("图书不存在");
        }
        if (book.getAvailableCount() <= 0) {
            throw BusinessException.badRequest("图书库存不足，可预约");
        }

        BorrowRecord record = new BorrowRecord();
        record.setUserId(userId);
        record.setBookId(dto.getBookId());
        record.setBorrowTime(LocalDateTime.now());
        if (dto.getDueDate() != null) {
            record.setDueTime(dto.getDueDate().atTime(23, 59, 59));
        } else {
            record.setDueTime(LocalDateTime.now().plusDays(user.getBorrowDayLimit()));
        }
        record.setRenewCount(0);
        record.setMaxRenewCount(maxRenewCount);
        record.setStatus(1);
        record.setOverdueFee(BigDecimal.ZERO);
        record.setFeePaid(0);
        record.setRemark(dto.getRemark());
        save(record);

        book.setAvailableCount(book.getAvailableCount() - 1);
        book.setBorrowedCount(book.getBorrowedCount() + 1);
        bookInfoMapper.updateById(book);
    }

    @Override
    @Transactional
    public void returnBook(Long id, Double rating) {
        BorrowRecord record = getById(id);
        if (record == null) {
            throw BusinessException.notFound("借阅记录不存在");
        }
        if (record.getStatus() != 1 && record.getStatus() != 3) {
            throw BusinessException.badRequest("该记录状态不允许归还");
        }

        LocalDateTime now = LocalDateTime.now();
        record.setReturnTime(now);

        if (now.isAfter(record.getDueTime())) {
            long overdueDays = ChronoUnit.DAYS.between(record.getDueTime(), now);
            record.setOverdueDays((int) overdueDays);
            record.setOverdueFee(overdueFeePerDay.multiply(BigDecimal.valueOf(overdueDays)));
            record.setStatus(3);
        } else {
            record.setStatus(2);
        }

        updateById(record);

        BookInfo book = bookInfoMapper.selectById(record.getBookId());
        if (book != null) {
            book.setAvailableCount(book.getAvailableCount() + 1);
            book.setBorrowedCount(book.getBorrowedCount() - 1);

            // 更新图书评分
            if (rating != null && rating >= 1 && rating <= 5) {
                BigDecimal currentRating = book.getRating() != null ? book.getRating() : BigDecimal.ZERO;
                Integer ratingCount = book.getRatingCount() != null ? book.getRatingCount() : 0;
                BigDecimal newAvg = currentRating.multiply(BigDecimal.valueOf(ratingCount))
                        .add(BigDecimal.valueOf(rating))
                        .divide(BigDecimal.valueOf(ratingCount + 1), 1, BigDecimal.ROUND_HALF_UP);
                book.setRating(newAvg);
                book.setRatingCount(ratingCount + 1);
            }

            bookInfoMapper.updateById(book);
        }
    }

    @Override
    public void renewBook(Long id, Integer days) {
        BorrowRecord record = getById(id);
        if (record == null) {
            throw BusinessException.notFound("借阅记录不存在");
        }
        if (record.getStatus() != 1) {
            throw BusinessException.badRequest("只有借阅中的图书才能续借");
        }
        if (record.getRenewCount() >= record.getMaxRenewCount()) {
            throw BusinessException.badRequest("已达到最大续借次数");
        }

        int extraDays = (days != null && days > 0) ? days : 30;
        record.setDueTime(record.getDueTime().plusDays(extraDays));
        record.setRenewCount(record.getRenewCount() + 1);
        updateById(record);
    }

    @Override
    public void sendOverdueReminder(Long id) {
        BorrowRecord record = getById(id);
        if (record == null) {
            throw BusinessException.notFound("借阅记录不存在");
        }

        SysUser user = userMapper.selectById(record.getUserId());
        BookInfo book = bookInfoMapper.selectById(record.getBookId());
        String userName = user != null ? (user.getRealName() != null ? user.getRealName() : user.getUsername()) : "读者";
        String bookTitle = book != null ? book.getTitle() : "图书";

        LocalDateTime now = LocalDateTime.now();
        long daysLeft = ChronoUnit.DAYS.between(now, record.getDueTime());

        String title, content;
        if (daysLeft < 0) {
            title = "逾期提醒 - " + bookTitle;
            content = "您借阅的《" + bookTitle + "》已逾期 " + Math.abs(daysLeft) + " 天，请尽快归还。逾期将产生罚款。";
        } else if (daysLeft <= 3) {
            title = "即将到期提醒 - " + bookTitle;
            content = "您借阅的《" + bookTitle + "》将在 " + daysLeft + " 天后到期，请及时归还或续借。";
        } else {
            title = "借阅提醒 - " + bookTitle;
            content = "您借阅的《" + bookTitle + "》将于 " + record.getDueTime().toLocalDate() + " 到期，请注意归还时间。";
        }

        SysNotification notification = new SysNotification();
        notification.setUserId(record.getUserId());
        notification.setTitle(title);
        notification.setContent(content);
        notification.setType(3);
        notificationService.publish(notification);
    }

    @Override
    @Transactional
    public void checkOverdue() {
        List<BorrowRecord> records = list(new LambdaQueryWrapper<BorrowRecord>()
                .eq(BorrowRecord::getStatus, 1)
                .lt(BorrowRecord::getDueTime, LocalDateTime.now()));

        for (BorrowRecord record : records) {
            long overdueDays = ChronoUnit.DAYS.between(record.getDueTime(), LocalDateTime.now());
            record.setStatus(3);
            record.setOverdueDays((int) overdueDays);
            record.setOverdueFee(overdueFeePerDay.multiply(BigDecimal.valueOf(overdueDays)));
            updateById(record);
        }
    }
}
