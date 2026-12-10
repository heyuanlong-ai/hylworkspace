package com.example.diary.controller;

import com.example.diary.common.Result;
import com.example.diary.dto.request.LoginRequest;
import com.example.diary.dto.request.RegisterRequest;
import com.example.diary.dto.response.LoginResponse;
import com.example.diary.dto.response.UserInfoVO;
import com.example.diary.service.UserService;
import com.example.diary.util.UserContext;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 用户控制器
 *
 * @author diary-system
 * @since 1.0.0
 */
@RestController
@RequestMapping("/api/user")
@RequiredArgsConstructor
@Tag(name = "用户管理", description = "用户登录、注册、登出等接口")
public class UserController {

    private final UserService userService;

    /**
     * 用户登录
     *
     * @param request 登录请求
     * @return 登录结果
     */
    @PostMapping("/login")
    @Operation(summary = "用户登录", description = "用户使用用户名和密码登录")
    public Result<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
        LoginResponse response = userService.login(request);
        return Result.success(response);
    }

    /**
     * 用户注册
     *
     * @param request 注册请求
     * @return 注册结果
     */
    @PostMapping("/register")
    @Operation(summary = "用户注册", description = "新用户注册账号")
    public Result<Long> register(@Valid @RequestBody RegisterRequest request) {
        Long userId = userService.register(request);
        return Result.success("注册成功", userId);
    }

    /**
     * 用户登出
     *
     * @return 登出结果
     */
    @PostMapping("/logout")
    @Operation(summary = "用户登出", description = "退出当前登录状态")
    public Result<Void> logout() {
        Long userId = UserContext.getUserId();
        userService.logout(userId);
        return Result.success();
    }

    /**
     * 获取当前用户信息
     *
     * @return 用户信息
     */
    @GetMapping("/info")
    @Operation(summary = "获取用户信息", description = "获取当前登录用户的信息")
    public Result<UserInfoVO> getUserInfo() {
        Long userId = UserContext.getUserId();
        UserInfoVO userInfo = userService.getUserInfo(userId);
        return Result.success(userInfo);
    }

    /**
     * 获取家长名下的孩子列表（家庭版）
     *
     * @return 孩子信息列表
     */
    @GetMapping("/children")
    @Operation(summary = "获取孩子列表", description = "家长账号查询绑定的孩子列表")
    public Result<List<UserInfoVO>> listChildren() {
        Long userId = UserContext.getUserId();
        return Result.success(userService.listChildren(userId));
    }
}