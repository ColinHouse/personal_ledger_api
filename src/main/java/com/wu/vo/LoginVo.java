package com.wu.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
@Schema(description = "ログインレスポンス。中文：登录响应")
public class LoginVo {

    @Schema(description = "JWT。2時間有効です。中文：登录成功后得到的 JWT，2小时内有效")
    private String token;
}
