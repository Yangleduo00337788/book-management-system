package com.book.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.book.common.PageResult;
import com.book.dto.BorrowDTO;
import com.book.entity.BorrowRecord;
import com.book.vo.BorrowVO;

public interface BorrowService extends IService<BorrowRecord> {

    PageResult<BorrowVO> getBorrowPage(Integer page, Integer size, Long userId, Integer status);

    void borrowBook(BorrowDTO dto);

    void returnBook(Long id, Double rating);

    void renewBook(Long id, Integer days);

    void sendOverdueReminder(Long id);

    void checkOverdue();
}
