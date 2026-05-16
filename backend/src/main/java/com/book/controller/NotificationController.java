package com.book.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import cn.dev33.satoken.stp.StpUtil;
import com.book.common.PageResult;
import com.book.common.Result;
import com.book.entity.SysNotification;
import com.book.service.NotificationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@Tag(name = "通知管理")
@RestController
@RequestMapping("/notification")
@RequiredArgsConstructor
public class NotificationController {

    private final NotificationService notificationService;

    @Operation(summary = "分页查询通知列表(管理员)")
    @GetMapping("/page")
    @SaCheckPermission("notification:view")
    public Result<PageResult<SysNotification>> getNotificationPage(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) Long userId,
            @RequestParam(required = false) Integer type) {
        return Result.success(notificationService.getNotificationPage(page, size, userId, type));
    }

    @Operation(summary = "获取当前用户所有通知")
    @GetMapping("/my")
    public Result<List<SysNotification>> getMyNotifications() {
        Long userId = StpUtil.getLoginIdAsLong();
        return Result.success(notificationService.getAllByUserId(userId));
    }

    @Operation(summary = "获取当前用户未读通知")
    @GetMapping("/unread")
    public Result<List<SysNotification>> getUnreadNotifications() {
        Long userId = StpUtil.getLoginIdAsLong();
        return Result.success(notificationService.getUnreadByUserId(userId));
    }

    @Operation(summary = "获取当前用户未读通知数量")
    @GetMapping("/unread/count")
    public Result<Map<String, Integer>> getUnreadCount() {
        Long userId = StpUtil.getLoginIdAsLong();
        int count = notificationService.getUnreadCount(userId);
        return Result.success(Map.of("count", count));
    }

    @Operation(summary = "发布通知")
    @PostMapping("/publish")
    @SaCheckPermission("notification:publish")
    public Result<Void> publishNotification(@RequestBody SysNotification notification) {
        notificationService.publish(notification);
        return Result.success();
    }

    @Operation(summary = "用户回复通知")
    @PostMapping("/reply")
    public Result<Void> replyNotification(@RequestBody Map<String, String> body) {
        Long userId = StpUtil.getLoginIdAsLong();
        String title = body.get("title");
        String content = body.get("content");
        notificationService.replyFromUser(userId, title, content);
        return Result.success();
    }

    @Operation(summary = "标记已读")
    @PutMapping("/{id}/read")
    public Result<Void> markAsRead(@PathVariable Long id) {
        Long userId = StpUtil.getLoginIdAsLong();
        notificationService.markAsRead(id, userId);
        return Result.success();
    }

    @Operation(summary = "全部标记已读")
    @PutMapping("/read-all")
    public Result<Void> markAllAsRead() {
        Long userId = StpUtil.getLoginIdAsLong();
        notificationService.markAllAsRead(userId);
        return Result.success();
    }

    @Operation(summary = "删除通知")
    @DeleteMapping("/{id}")
    @SaCheckPermission("notification:delete")
    public Result<Void> deleteNotification(@PathVariable Long id) {
        notificationService.deleteNotification(id);
        return Result.success();
    }
}
