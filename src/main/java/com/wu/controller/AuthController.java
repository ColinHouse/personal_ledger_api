package com.wu.controller;

import com.wu.dto.auth.LoginRequestDto;
import com.wu.dto.auth.RegisterRequestDto;
import com.wu.service.AuthService;
import com.wu.util.AjaxResult;
import com.wu.vo.LoginVo;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
@Tag(name = "認証", description = "ユーザー登録とログイン。中文：注册和登录")
public class AuthController {

    @Resource
    private AuthService authService;

    @Operation(summary = "専用のサンプル家計簿を作成。中文：体验独立的演示账本")
    @PostMapping("/demo")
    public AjaxResult<LoginVo> demo() {
        return AjaxResult.success(authService.demo());
    }

    @Operation(summary = "ユーザー登録", description = "新しいユーザーを登録します。ユーザー名は重複できません。中文：注册新用户，用户名不能重复")
    @PostMapping("/register")
    public AjaxResult<Void> register(@RequestBody @Valid RegisterRequestDto request) {
        authService.register(request);
        return AjaxResult.success();
    }

    @Operation(summary = "ログイン", description = "ユーザー名とパスワードを確認し、JWT を返します。中文：核对用户名和密码，返回 JWT")
    @PostMapping("/login")
    public AjaxResult<LoginVo> login(@RequestBody @Valid LoginRequestDto request) {
        return AjaxResult.success(authService.login(request));
    }
}
