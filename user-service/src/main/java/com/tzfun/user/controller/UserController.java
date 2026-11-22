package com.tzfun.user.controller;

import com.tzfun.common.CustomException;
import com.tzfun.common.Result;
import com.tzfun.common.UserContext;
import com.tzfun.user.dto.LoginDTO;
import com.tzfun.user.dto.RegisterDTO;
import com.tzfun.user.dto.UserUpdateDTO;
import com.tzfun.user.entity.User;
import com.tzfun.user.mapper.UserMapper;
import com.tzfun.user.service.CaptchaService;
import com.tzfun.user.service.UserService;
import com.tzfun.user.vo.LoginVO;
import com.tzfun.user.vo.UserVO;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.beans.BeanUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * 用户接口：注册 / 登录 / 当前用户信息 / 修改资料。
 */
@RestController
@RequestMapping("/user")
public class UserController {

    @Resource
    private UserService userService;
    @Resource
    private UserMapper userMapper;
    @Resource
    private CaptchaService captchaService;

    @PostMapping("/register")
    public Result<Void> register(@Valid @RequestBody RegisterDTO dto) {
        userService.register(dto);
        return Result.success();
    }

    @PostMapping("/login")
    public Result<LoginVO> login(@Valid @RequestBody LoginDTO dto) {
        return Result.success(userService.login(dto));
    }

    @PostMapping("/logout")
    public Result<Void> logout(@RequestHeader("Authorization") String auth) {
        if (auth == null || !auth.startsWith("Bearer ")) {
            throw new CustomException("401", "未登录");
        }
        userService.logout(auth.substring(7));
        return Result.success();
    }

    @GetMapping("/info")
    public Result<UserVO> info() {
        User user = userMapper.selectById(UserContext.getUserId());
        if (user == null) {
            throw new CustomException("404", "用户不存在");
        }
        UserVO vo = new UserVO();
        BeanUtils.copyProperties(user, vo);
        return Result.success(vo);
    }

    /** 修改个人资料（姓名/手机号/驾照/身份证/头像）。 */
    @PutMapping("/info")
    public Result<Void> updateInfo(@RequestBody UserUpdateDTO dto) {
        userService.updateInfo(UserContext.getUserId(), dto);
        return Result.success();
    }

    /** 图形验证码。 */
    @GetMapping("/captcha")
    public Result<Map<String, String>> captcha() {
        return Result.success(captchaService.generate());
    }
}
