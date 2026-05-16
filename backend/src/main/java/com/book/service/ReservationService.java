package com.book.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.book.common.PageResult;
import com.book.entity.ReservationRecord;
import com.book.vo.BorrowVO;

public interface ReservationService extends IService<ReservationRecord> {

    PageResult<BorrowVO> getReservationPage(Integer page, Integer size, Long userId);

    void reserveBook(Long bookId);

    void cancelReservation(Long id);

    void approveReservation(Long id);

    void rejectReservation(Long id);

    void processExpiredReservations();
}
