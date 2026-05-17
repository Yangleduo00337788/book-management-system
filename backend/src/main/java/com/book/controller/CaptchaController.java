package com.book.controller;

import cn.hutool.core.util.IdUtil;
import com.book.common.Result;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;

@RestController
@RequestMapping("/captcha")
public class CaptchaController {

    private final StringRedisTemplate redisTemplate;

    private static final String CAPTCHA_PREFIX = "captcha:";
    private static final String SLIDER_PREFIX = "slider:";
    private static final long CAPTCHA_EXPIRE_MINUTES = 5;

    public CaptchaController(StringRedisTemplate redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    @GetMapping("/generate")
    public Result<Map<String, String>> generate() {
        String key = IdUtil.fastSimpleUUID();
        redisTemplate.opsForValue().set(SLIDER_PREFIX + key, "pending", CAPTCHA_EXPIRE_MINUTES, TimeUnit.MINUTES);

        Map<String, String> data = new HashMap<>();
        data.put("captchaKey", key);

        return Result.success(data);
    }

    @PostMapping("/verify")
    public Result<Map<String, String>> verify(@RequestParam String captchaKey) {
        String redisKey = SLIDER_PREFIX + captchaKey;
        String value = redisTemplate.opsForValue().get(redisKey);
        if (value == null) {
            return Result.error(400, "验证已过期，请重新验证");
        }
        redisTemplate.delete(redisKey);
        String verifiedToken = IdUtil.fastSimpleUUID();
        redisTemplate.opsForValue().set(CAPTCHA_PREFIX + captchaKey, verifiedToken, CAPTCHA_EXPIRE_MINUTES, TimeUnit.MINUTES);

        Map<String, String> data = new HashMap<>();
        data.put("verifiedToken", verifiedToken);
        return Result.success(data);
    }
}
