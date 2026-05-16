package com.book.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.book.entity.BookCategory;

import java.util.List;

public interface CategoryService extends IService<BookCategory> {

    List<BookCategory> getCategoryTree();

    void createCategory(BookCategory category);

    void updateCategory(BookCategory category);

    void deleteCategory(Long id);
}
