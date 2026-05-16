package com.book.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import com.book.common.Result;
import com.book.entity.AiConfig;
import com.book.service.AiService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "AI管理")
@RestController
@RequestMapping("/ai")
@RequiredArgsConstructor
public class AiController {

    private final AiService aiService;

    @Operation(summary = "获取AI配置列表")
    @GetMapping("/config")
    @SaCheckPermission("ai:config")
    public Result<List<AiConfig>> getConfigs() {
        return Result.success(aiService.getConfigs());
    }

    @Operation(summary = "保存AI配置")
    @PostMapping("/config")
    @SaCheckPermission("ai:config")
    public Result<Void> saveConfig(@RequestBody AiConfig config) {
        aiService.saveConfig(config);
        return Result.success();
    }

    @Operation(summary = "删除AI配置")
    @DeleteMapping("/config/{id}")
    @SaCheckPermission("ai:config")
    public Result<Void> deleteConfig(@PathVariable Long id) {
        aiService.deleteConfig(id);
        return Result.success();
    }

    @Operation(summary = "设置默认AI配置")
    @PutMapping("/config/{id}/default")
    @SaCheckPermission("ai:config")
    public Result<Void> setDefault(@PathVariable Long id) {
        aiService.setDefault(id);
        return Result.success();
    }

    @Operation(summary = "测试AI连接")
    @PostMapping("/config/{id}/test")
    @SaCheckPermission("ai:config")
    public Result<String> testConnection(@PathVariable Long id) {
        return Result.success(aiService.testConnection(id));
    }
}
