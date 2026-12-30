package com.wu.dto.auth;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.ToString;

@Data
@Schema(description = "ユーザー登録リクエスト。中文：注册请求")
public class RegisterRequestDto {

    @Schema(description = "ユーザー名。中文：用户名", example = "taro")
    @NotBlank(message = "用户名不能为空")
    @Size(max = 64, message = "用户名长度不能超过64")
    private String username;

    @Schema(description = "パスワード。8文字以上。中文：密码，至少8位", example = "taro1234")
    @NotBlank(message = "密码不能为空")
    @Size(min = 8, max = 64, message = "密码长度必须在8到64之间")
    @ToString.Exclude
    private String password;

    @Schema(description = "日々帳の初期口座とカテゴリを作成。中文：为网页用户创建默认账户和分类")
    private boolean initializeLedger;
}
