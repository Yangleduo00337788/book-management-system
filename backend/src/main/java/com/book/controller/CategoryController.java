package com.book.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import com.book.common.Result;
import com.book.entity.BookCategory;
import com.book.service.CategoryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "分类管理")
@RestController
@RequestMapping("/category")
@RequiredArgsConstructor
public class CategoryController {

    private final CategoryService categoryService;

    @Operation(summary = "获取分类树")
    @GetMapping("/tree")
    @SaCheckPermission("category:view")
    public Result<List<BookCategory>> getCategoryTree() {
        return Result.success(categoryService.getCategoryTree());
    }

    @Operation(summary = "创建分类")
    @PostMapping
    @SaCheckPermission("category:add")
    public Result<Void> createCategory(@RequestBody BookCategory category) {
        categoryService.createCategory(category);
        return Result.success();
    }

    @Operation(summary = "更新分类")
    @PutMapping
    @SaCheckPermission("category:edit")
    public Result<Void> updateCategory(@RequestBody BookCategory category) {
        categoryService.updateCategory(category);
        return Result.success();
    }

    @Operation(summary = "删除分类")
    @DeleteMapping("/{id}")
    @SaCheckPermission("category:delete")
    public Result<Void> deleteCategory(@PathVariable Long id) {
        categoryService.deleteCategory(id);
        return Result.success();
    }
}
