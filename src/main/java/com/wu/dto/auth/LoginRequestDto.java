package com.wu.dto.auth;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import lombok.ToString;

@Data
@Schema(description = "ログインリクエスト。中文：登录请求")
public class LoginRequestDto {

    @Schema(description = "ユーザー名。中文：用户名", example = "demo")
    @NotBlank(message = "用户名不能为空")
    private String username;

    @Schema(description = "パスワード。中文：密码", example = "demo1234")
    @NotBlank(message = "密码不能为空")
    @ToString.Exclude
    private String password;
}
