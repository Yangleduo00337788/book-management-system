package com.book.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import cn.hutool.core.io.FileUtil;
import cn.hutool.core.util.IdUtil;
import com.book.common.Result;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;

@RestController
@RequestMapping("/file")
public class FileController {

    @Value("${file.upload-dir:uploads}")
    private String uploadDir;

    @Value("${file.base-url:/uploads}")
    private String baseUrl;

    @PostMapping("/upload")
    @SaCheckPermission("book:edit")
    public Result<String> upload(@RequestParam("file") MultipartFile file) {
        if (file.isEmpty()) {
            return Result.error("请选择文件");
        }

        String originalName = file.getOriginalFilename();
        if (originalName == null) {
            return Result.error("文件名为空");
        }

        String ext = FileUtil.extName(originalName);
        if (!ext.matches("jpg|jpeg|png|gif|webp")) {
            return Result.error("仅支持 jpg/jpeg/png/gif/webp 格式");
        }

        if (file.getSize() > 10 * 1024 * 1024) {
            return Result.error("文件大小不能超过 10MB");
        }

        String fileName = IdUtil.fastSimpleUUID() + "." + ext;
        String relativePath = "/covers/" + fileName;

        // 上传目录基于项目运行目录
        String fullPath = System.getProperty("user.dir") + File.separator + uploadDir + relativePath;
        try {
            File dest = new File(fullPath);
            FileUtil.mkParentDirs(dest);
            file.transferTo(dest);
        } catch (IOException e) {
            return Result.error("文件上传失败: " + e.getMessage());
        }

        return Result.success("/api" + baseUrl + relativePath);
    }
}
