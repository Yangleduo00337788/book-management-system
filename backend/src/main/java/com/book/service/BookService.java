package com.book.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.book.common.PageResult;
import com.book.dto.BookDTO;
import com.book.entity.BookInfo;
import com.book.vo.BookVO;

public interface BookService extends IService<BookInfo> {

    PageResult<BookVO> getBookPage(Integer page, Integer size, String keyword, Long categoryId, Integer status);

    BookVO getBookById(Long id);

    void createBook(BookDTO dto);

    void updateBook(BookDTO dto);

    void deleteBook(Long id);

    void updateStatus(Long id, Integer status);
}
