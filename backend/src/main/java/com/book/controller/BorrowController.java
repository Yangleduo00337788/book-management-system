package com.book.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import cn.dev33.satoken.stp.StpUtil;
import com.book.common.PageResult;
import com.book.common.Result;
import com.book.dto.BorrowDTO;
import com.book.mapper.SysUserMapper;
import com.book.service.BorrowService;
import com.book.service.NotificationService;
import com.book.vo.BorrowVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "借阅管理")
@RestController
@RequestMapping("/borrow")
@RequiredArgsConstructor
public class BorrowController {

    private final BorrowService borrowService;
    private final SysUserMapper userMapper;
    private final NotificationService notificationService;

    private boolean hasRole(String role) {
        Long userId = StpUtil.getLoginIdAsLong();
        List<String> roles = userMapper.selectRoleKeysByUserId(userId);
        return roles.contains(role);
    }

    @Operation(summary = "分页查询借阅记录")
    @GetMapping("/page")
    @SaCheckPermission("borrow:view")
    public Result<PageResult<BorrowVO>> getBorrowPage(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) Long userId,
            @RequestParam(required = false) Integer status) {
        // 读者只能查看自己的记录
        if (!hasRole("admin") && !hasRole("librarian")) {
            userId = StpUtil.getLoginIdAsLong();
        }
        return Result.success(borrowService.getBorrowPage(page, size, userId, status));
    }

    @Operation(summary = "借阅图书(读者)")
    @PostMapping
    @SaCheckPermission("borrow:add")
    public Result<Void> borrowBook(@Valid @RequestBody BorrowDTO dto) {
        borrowService.borrowBook(dto);
        return Result.success();
    }

    @Operation(summary = "归还图书")
    @PutMapping("/{id}/return")
    @SaCheckPermission("borrow:return")
    public Result<Void> returnBook(@PathVariable Long id,
                                   @RequestParam(required = false) Double rating) {
        borrowService.returnBook(id, rating);
        return Result.success();
    }

    @Operation(summary = "续借图书")
    @PutMapping("/{id}/renew")
    @SaCheckPermission("borrow:renew")
    public Result<Void> renewBook(@PathVariable Long id,
                                  @RequestParam(required = false, defaultValue = "30") Integer days) {
        borrowService.renewBook(id, days);
        return Result.success();
    }

    @Operation(summary = "发送逾期提醒(馆员)")
    @PostMapping("/{id}/remind")
    @SaCheckPermission("borrow:remind")
    public Result<Void> sendReminder(@PathVariable Long id) {
        borrowService.sendOverdueReminder(id);
        return Result.success();
    }
}
