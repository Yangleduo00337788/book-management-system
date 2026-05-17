package com.book.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import com.book.common.PageResult;
import com.book.common.Result;
import com.book.dto.UserDTO;
import com.book.service.UserService;
import com.book.vo.UserVO;

import java.util.List;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@Tag(name = "用户管理")
@RestController
@RequestMapping("/user")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @Operation(summary = "分页查询用户列表")
    @GetMapping("/page")
    @SaCheckPermission("user:view")
    public Result<PageResult<UserVO>> getUserPage(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Integer status) {
        return Result.success(userService.getUserPage(page, size, keyword, status));
    }

    @Operation(summary = "根据ID查询用户")
    @GetMapping("/{id}")
    @SaCheckPermission("user:view")
    public Result<UserVO> getUserById(@PathVariable Long id) {
        return Result.success(userService.getUserById(id));
    }

    @Operation(summary = "创建用户")
    @PostMapping
    @SaCheckPermission("user:add")
    public Result<Void> createUser(@Valid @RequestBody UserDTO dto) {
        userService.createUser(dto);
        return Result.success();
    }

    @Operation(summary = "更新用户")
    @PutMapping
    @SaCheckPermission("user:edit")
    public Result<Void> updateUser(@Valid @RequestBody UserDTO dto) {
        userService.updateUser(dto);
        return Result.success();
    }

    @Operation(summary = "删除用户")
    @DeleteMapping("/{id}")
    @SaCheckPermission("user:delete")
    public Result<Void> deleteUser(@PathVariable Long id) {
        userService.deleteUser(id);
        return Result.success();
    }

    @Operation(summary = "更新用户状态")
    @PutMapping("/{id}/status/{status}")
    @SaCheckPermission("user:edit")
    public Result<Void> updateStatus(@PathVariable Long id, @PathVariable Integer status) {
        userService.updateStatus(id, status);
        return Result.success();
    }

    @Operation(summary = "重置密码")
    @PutMapping("/{id}/reset-password")
    @SaCheckPermission("user:resetpwd")
    public Result<Void> resetPassword(@PathVariable Long id, @RequestParam String newPassword) {
        userService.resetPassword(id, newPassword);
        return Result.success();
    }

    @Operation(summary = "获取用户个人权限")
    @GetMapping("/{id}/permissions")
    @SaCheckPermission("user:permission")
    public Result<List<Long>> getUserPermissions(@PathVariable Long id) {
        return Result.success(userService.getUserPermissionMenuIds(id));
    }

    @Operation(summary = "获取用户角色权限")
    @GetMapping("/{id}/role-permissions")
    @SaCheckPermission("user:permission")
    public Result<List<Long>> getUserRolePermissions(@PathVariable Long id) {
        return Result.success(userService.getUserRoleMenuIds(id));
    }

    @Operation(summary = "更新用户个人权限")
    @PutMapping("/{id}/permissions")
    @SaCheckPermission("user:permission")
    public Result<Void> updateUserPermissions(@PathVariable Long id, @RequestBody List<Long> menuIds) {
        userService.updateUserPermissions(id, menuIds);
        return Result.success();
    }
}
