package com.tzfun.user.service;

import com.tzfun.common.CustomException;
import jakarta.annotation.Resource;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import javax.imageio.ImageIO;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.time.Duration;
import java.util.Base64;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

/**
 * 图形验证码：4 位数字 + 干扰线，Redis 存 5 分钟，一次性使用。
 */
@Service
public class CaptchaService {

    private static final int WIDTH = 120;
    private static final int HEIGHT = 40;
    private static final Duration TTL = Duration.ofMinutes(5);

    @Resource
    private StringRedisTemplate redis;

    /** 生成验证码，返回 captchaKey + base64 图片。 */
    public Map<String, String> generate() {
        String code = randomCode();
        String key = UUID.randomUUID().toString().replace("-", "");
        redis.opsForValue().set("captcha:" + key, code, TTL);
        Map<String, String> m = new HashMap<>();
        m.put("captchaKey", key);
        m.put("captchaImg", "data:image/png;base64," + renderImage(code));
        return m;
    }

    /** 校验验证码；成功则删除（一次性），失败保留供重试。 */
    public void verify(String key, String code) {
        if (key == null || key.isBlank() || code == null || code.isBlank()) {
            throw new CustomException("400", "请输入验证码");
        }
        String v = redis.opsForValue().get("captcha:" + key);
        if (v == null) {
            throw new CustomException("400", "验证码已过期，请刷新");
        }
        if (!v.equalsIgnoreCase(code)) {
            throw new CustomException("400", "验证码错误");
        }
        redis.delete("captcha:" + key);
    }

    private String randomCode() {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 4; i++) {
            sb.append(ThreadLocalRandom.current().nextInt(10));
        }
        return sb.toString();
    }

    private String renderImage(String code) {
        BufferedImage img = new BufferedImage(WIDTH, HEIGHT, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = img.createGraphics();
        g.setColor(new Color(245, 247, 250));
        g.fillRect(0, 0, WIDTH, HEIGHT);
        // 干扰线
        for (int i = 0; i < 5; i++) {
            g.setColor(randomColor());
            g.drawLine(ThreadLocalRandom.current().nextInt(WIDTH), ThreadLocalRandom.current().nextInt(HEIGHT),
                    ThreadLocalRandom.current().nextInt(WIDTH), ThreadLocalRandom.current().nextInt(HEIGHT));
        }
        // 数字
        g.setFont(new Font("Arial", Font.BOLD, 28));
        for (int i = 0; i < code.length(); i++) {
            g.setColor(randomColor());
            g.drawString(String.valueOf(code.charAt(i)), 18 + i * 25, 30);
        }
        g.dispose();
        try (ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            ImageIO.write(img, "png", out);
            return Base64.getEncoder().encodeToString(out.toByteArray());
        } catch (Exception e) {
            throw new CustomException("500", "验证码生成失败");
        }
    }

    private Color randomColor() {
        return new Color(ThreadLocalRandom.current().nextInt(160),
                ThreadLocalRandom.current().nextInt(160),
                ThreadLocalRandom.current().nextInt(160));
    }
}
