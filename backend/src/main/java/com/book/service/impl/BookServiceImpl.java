package com.book.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.book.common.BusinessException;
import com.book.common.PageResult;
import com.book.dto.BookDTO;
import com.book.entity.BookCategory;
import com.book.entity.BookInfo;
import com.book.mapper.BookCategoryMapper;
import com.book.mapper.BookInfoMapper;
import com.book.service.BookService;
import com.book.vo.BookVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;

@Service
@RequiredArgsConstructor
public class BookServiceImpl extends ServiceImpl<BookInfoMapper, BookInfo> implements BookService {

    private final BookCategoryMapper categoryMapper;

    @Override
    public PageResult<BookVO> getBookPage(Integer page, Integer size, String keyword, Long categoryId, Integer status) {
        LambdaQueryWrapper<BookInfo> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(BookInfo::getDeleted, 0);

        if (StringUtils.hasText(keyword)) {
            wrapper.and(w -> w.like(BookInfo::getTitle, keyword)
                    .or().like(BookInfo::getAuthor, keyword)
                    .or().like(BookInfo::getIsbn, keyword));
        }
        if (categoryId != null) {
            wrapper.eq(BookInfo::getCategoryId, categoryId);
        }
        if (status != null) {
            wrapper.eq(BookInfo::getStatus, status);
        }
        wrapper.orderByDesc(BookInfo::getCreateTime);

        Page<BookInfo> pageResult = page(new Page<>(page, size), wrapper);
        List<BookVO> records = BeanUtil.copyToList(pageResult.getRecords(), BookVO.class);

        records.forEach(vo -> {
            if (vo.getCategoryId() != null) {
                BookCategory category = categoryMapper.selectById(vo.getCategoryId());
                if (category != null) {
                    vo.setCategoryName(category.getCategoryName());
                }
            }
        });

        return PageResult.of(records, pageResult.getTotal(), pageResult.getSize(), pageResult.getCurrent());
    }

    @Override
    public BookVO getBookById(Long id) {
        BookInfo book = getById(id);
        if (book == null) {
            throw BusinessException.notFound("图书不存在");
        }
        BookVO vo = BeanUtil.copyProperties(book, BookVO.class);
        if (book.getCategoryId() != null) {
            BookCategory category = categoryMapper.selectById(book.getCategoryId());
            if (category != null) {
                vo.setCategoryName(category.getCategoryName());
            }
        }
        return vo;
    }

    @Override
    public void createBook(BookDTO dto) {
        if (StringUtils.hasText(dto.getIsbn())) {
            long count = count(new LambdaQueryWrapper<BookInfo>()
                    .eq(BookInfo::getIsbn, dto.getIsbn())
                    .eq(BookInfo::getDeleted, 0));
            if (count > 0) {
                throw BusinessException.badRequest("ISBN已存在");
            }
        }

        BookInfo book = BeanUtil.copyProperties(dto, BookInfo.class);
        book.setAvailableCount(dto.getTotalCount());
        book.setBorrowedCount(0);
        save(book);
    }

    @Override
    public void updateBook(BookDTO dto) {
        BookInfo book = getById(dto.getId());
        if (book == null) {
            throw BusinessException.notFound("图书不存在");
        }

        BookInfo update = BeanUtil.copyProperties(dto, BookInfo.class);
        update.setAvailableCount(dto.getTotalCount() - book.getBorrowedCount());
        updateById(update);
    }

    @Override
    public void deleteBook(Long id) {
        BookInfo book = getById(id);
        if (book == null) {
            throw BusinessException.notFound("图书不存在");
        }
        if (book.getBorrowedCount() > 0) {
            throw BusinessException.badRequest("该图书有借阅记录，无法删除");
        }
        removeById(id);
    }

    @Override
    public void updateStatus(Long id, Integer status) {
        BookInfo book = new BookInfo();
        book.setId(id);
        book.setStatus(status);
        updateById(book);
    }
}
