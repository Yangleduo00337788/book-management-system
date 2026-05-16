package com.book.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.book.common.BusinessException;
import com.book.entity.BookCategory;
import com.book.entity.BookInfo;
import com.book.mapper.BookCategoryMapper;
import com.book.mapper.BookInfoMapper;
import com.book.service.CategoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CategoryServiceImpl extends ServiceImpl<BookCategoryMapper, BookCategory> implements CategoryService {

    private final BookInfoMapper bookInfoMapper;

    @Override
    public List<BookCategory> getCategoryTree() {
        List<BookCategory> allCategories = list(new LambdaQueryWrapper<BookCategory>()
                .eq(BookCategory::getDeleted, 0)
                .orderByAsc(BookCategory::getSortOrder));

        return buildTree(allCategories, 0L);
    }

    private List<BookCategory> buildTree(List<BookCategory> categories, Long parentId) {
        return categories.stream()
                .filter(c -> parentId.equals(c.getParentId()))
                .peek(c -> c.setChildren(buildTree(categories, c.getId())))
                .collect(Collectors.toList());
    }

    @Override
    public void createCategory(BookCategory category) {
        long count = count(new LambdaQueryWrapper<BookCategory>()
                .eq(BookCategory::getCategoryName, category.getCategoryName())
                .eq(BookCategory::getDeleted, 0));
        if (count > 0) {
            throw BusinessException.badRequest("分类名称已存在");
        }
        save(category);
    }

    @Override
    public void updateCategory(BookCategory category) {
        BookCategory existing = getById(category.getId());
        if (existing == null) {
            throw BusinessException.notFound("分类不存在");
        }
        updateById(category);
    }

    @Override
    public void deleteCategory(Long id) {
        long bookCount = bookInfoMapper.selectCount(new LambdaQueryWrapper<BookInfo>()
                .eq(BookInfo::getCategoryId, id)
                .eq(BookInfo::getDeleted, 0));
        if (bookCount > 0) {
            throw BusinessException.badRequest("该分类下有图书，无法删除");
        }

        long childCount = count(new LambdaQueryWrapper<BookCategory>()
                .eq(BookCategory::getParentId, id)
                .eq(BookCategory::getDeleted, 0));
        if (childCount > 0) {
            throw BusinessException.badRequest("该分类下有子分类，无法删除");
        }

        removeById(id);
    }
}
