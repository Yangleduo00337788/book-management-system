package com.book.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import cn.dev33.satoken.stp.StpUtil;
import com.book.common.PageResult;
import com.book.common.Result;
import com.book.mapper.SysUserMapper;
import com.book.service.ReservationService;
import com.book.vo.BorrowVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@Tag(name = "预约管理")
@RestController
@RequestMapping("/reservation")
@RequiredArgsConstructor
public class ReservationController {

    private final ReservationService reservationService;
    private final SysUserMapper userMapper;

    @Operation(summary = "分页查询预约记录")
    @GetMapping("/page")
    @SaCheckPermission("reservation:view")
    public Result<PageResult<BorrowVO>> getReservationPage(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) Long userId) {
        // 读者只能查看自己的记录
        Long currentUserId = StpUtil.getLoginIdAsLong();
        List<String> roles = userMapper.selectRoleKeysByUserId(currentUserId);
        if (!roles.contains("admin") && !roles.contains("librarian")) {
            userId = currentUserId;
        }
        return Result.success(reservationService.getReservationPage(page, size, userId));
    }

    @Operation(summary = "预约图书")
    @PostMapping("/{bookId}")
    @SaCheckPermission("reservation:add")
    public Result<Void> reserveBook(@PathVariable Long bookId) {
        reservationService.reserveBook(bookId);
        return Result.success();
    }

    @Operation(summary = "取消预约")
    @PutMapping("/{id}/cancel")
    @SaCheckPermission("reservation:cancel")
    public Result<Void> cancelReservation(@PathVariable Long id) {
        reservationService.cancelReservation(id);
        return Result.success();
    }

    @Operation(summary = "通过预约(馆员/管理员)")
    @PutMapping("/{id}/approve")
    @SaCheckPermission("reservation:approve")
    public Result<Void> approveReservation(@PathVariable Long id) {
        reservationService.approveReservation(id);
        return Result.success();
    }

    @Operation(summary = "驳回预约(馆员/管理员)")
    @PutMapping("/{id}/reject")
    @SaCheckPermission("reservation:reject")
    public Result<Void> rejectReservation(@PathVariable Long id) {
        reservationService.rejectReservation(id);
        return Result.success();
    }
}
