package com.wu.config;

import io.swagger.v3.oas.annotations.Parameter;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import org.springframework.security.core.annotation.AuthenticationPrincipal;

/** 从 Spring Security 验证过的 JWT 取当前用户 ID，不接受请求参数指定身份。 */
@Target(ElementType.PARAMETER)
@Retention(RetentionPolicy.RUNTIME)
@AuthenticationPrincipal(expression = "claims['userId']", errorOnInvalidType = true)
@Parameter(hidden = true)
public @interface CurrentUserId {
}
