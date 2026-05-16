package com.book.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import com.book.common.PageResult;
import com.book.common.Result;
import com.book.dto.BookDTO;
import com.book.service.BookService;
import com.book.vo.BookVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@Tag(name = "图书管理")
@RestController
@RequestMapping("/book")
@RequiredArgsConstructor
public class BookController {

    private final BookService bookService;

    @Operation(summary = "分页查询图书列表")
    @GetMapping("/page")
    @SaCheckPermission("book:view")
    public Result<PageResult<BookVO>> getBookPage(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) Integer status) {
        return Result.success(bookService.getBookPage(page, size, keyword, categoryId, status));
    }

    @Operation(summary = "根据ID查询图书")
    @GetMapping("/{id}")
    @SaCheckPermission("book:view")
    public Result<BookVO> getBookById(@PathVariable Long id) {
        return Result.success(bookService.getBookById(id));
    }

    @Operation(summary = "创建图书")
    @PostMapping
    @SaCheckPermission("book:add")
    public Result<Void> createBook(@Valid @RequestBody BookDTO dto) {
        bookService.createBook(dto);
        return Result.success();
    }

    @Operation(summary = "更新图书")
    @PutMapping
    @SaCheckPermission("book:edit")
    public Result<Void> updateBook(@Valid @RequestBody BookDTO dto) {
        bookService.updateBook(dto);
        return Result.success();
    }

    @Operation(summary = "删除图书")
    @DeleteMapping("/{id}")
    @SaCheckPermission("book:delete")
    public Result<Void> deleteBook(@PathVariable Long id) {
        bookService.deleteBook(id);
        return Result.success();
    }

    @Operation(summary = "更新图书状态")
    @PutMapping("/{id}/status/{status}")
    @SaCheckPermission("book:edit")
    public Result<Void> updateStatus(@PathVariable Long id, @PathVariable Integer status) {
        bookService.updateStatus(id, status);
        return Result.success();
    }
}
