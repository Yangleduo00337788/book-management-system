package com.book.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.dev33.satoken.stp.StpUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.book.common.BusinessException;
import com.book.common.PageResult;
import com.book.entity.BookInfo;
import com.book.entity.ReservationRecord;
import com.book.entity.SysUser;
import com.book.mapper.BookInfoMapper;
import com.book.mapper.ReservationRecordMapper;
import com.book.mapper.SysUserMapper;
import com.book.service.ReservationService;
import com.book.vo.BorrowVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ReservationServiceImpl extends ServiceImpl<ReservationRecordMapper, ReservationRecord> implements ReservationService {

    private final BookInfoMapper bookInfoMapper;
    private final SysUserMapper userMapper;

    @Override
    public PageResult<BorrowVO> getReservationPage(Integer page, Integer size, Long userId) {
        LambdaQueryWrapper<ReservationRecord> wrapper = new LambdaQueryWrapper<>();
        if (userId != null) {
            wrapper.eq(ReservationRecord::getUserId, userId);
        }
        wrapper.orderByDesc(ReservationRecord::getCreateTime);

        Page<ReservationRecord> pageResult = page(new Page<>(page, size), wrapper);
        List<BorrowVO> records = new java.util.ArrayList<>();

        for (ReservationRecord r : pageResult.getRecords()) {
            BorrowVO vo = new BorrowVO();
            vo.setId(r.getId());
            vo.setUserId(r.getUserId());
            vo.setBookId(r.getBookId());
            vo.setBorrowTime(r.getReservationTime());
            vo.setDueTime(r.getExpireTime());
            vo.setStatus(r.getStatus());
            vo.setCreateTime(r.getCreateTime());

            SysUser user = userMapper.selectById(r.getUserId());
            if (user != null) {
                vo.setUserName(user.getRealName() != null ? user.getRealName() : user.getUsername());
            }
            BookInfo book = bookInfoMapper.selectById(r.getBookId());
            if (book != null) {
                vo.setBookTitle(book.getTitle());
                vo.setBookIsbn(book.getIsbn());
            }
            records.add(vo);
        }

        return PageResult.of(records, pageResult.getTotal(), pageResult.getSize(), pageResult.getCurrent());
    }

    @Override
    @Transactional
    public void reserveBook(Long bookId) {
        Long userId = StpUtil.getLoginIdAsLong();

        BookInfo book = bookInfoMapper.selectById(bookId);
        if (book == null || book.getDeleted() == 1) {
            throw BusinessException.notFound("图书不存在");
        }
        if (book.getAvailableCount() > 0) {
            throw BusinessException.badRequest("图书有库存，可直接借阅");
        }

        long existingReservation = count(new LambdaQueryWrapper<ReservationRecord>()
                .eq(ReservationRecord::getUserId, userId)
                .eq(ReservationRecord::getBookId, bookId)
                .eq(ReservationRecord::getStatus, 1));
        if (existingReservation > 0) {
            throw BusinessException.badRequest("您已预约该图书");
        }

        ReservationRecord record = new ReservationRecord();
        record.setUserId(userId);
        record.setBookId(bookId);
        record.setReservationTime(LocalDateTime.now());
        record.setExpireTime(LocalDateTime.now().plusHours(48));
        record.setStatus(1);
        save(record);
    }

    @Override
    public void cancelReservation(Long id) {
        ReservationRecord record = getById(id);
        if (record == null) {
            throw BusinessException.notFound("预约记录不存在");
        }
        if (record.getStatus() != 1) {
            throw BusinessException.badRequest("只有预约中的记录才能取消");
        }
        record.setStatus(0);
        updateById(record);
    }

    @Override
    public void approveReservation(Long id) {
        ReservationRecord record = getById(id);
        if (record == null) {
            throw BusinessException.notFound("预约记录不存在");
        }
        if (record.getStatus() != 1) {
            throw BusinessException.badRequest("只有预约中的记录才能审批");
        }
        // Status 5 = 已通过
        record.setStatus(5);
        updateById(record);
    }

    @Override
    public void rejectReservation(Long id) {
        ReservationRecord record = getById(id);
        if (record == null) {
            throw BusinessException.notFound("预约记录不存在");
        }
        if (record.getStatus() != 1) {
            throw BusinessException.badRequest("只有预约中的记录才能审批");
        }
        // Status 6 = 已驳回
        record.setStatus(6);
        updateById(record);
    }

    @Override
    @Transactional
    public void processExpiredReservations() {
        List<ReservationRecord> records = list(new LambdaQueryWrapper<ReservationRecord>()
                .eq(ReservationRecord::getStatus, 1)
                .lt(ReservationRecord::getExpireTime, LocalDateTime.now()));

        for (ReservationRecord record : records) {
            record.setStatus(4);
            updateById(record);
        }
    }
}
