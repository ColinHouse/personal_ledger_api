package com.wu.controller;

import com.wu.config.CurrentUserId;
import com.wu.service.StarterLedger;
import com.wu.util.AjaxResult;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@SecurityRequirement(name = "bearerAuth")
public class SetupController {
    private final StarterLedger starter;

    public SetupController(StarterLedger starter) {
        this.starter = starter;
    }

    @Operation(summary = "空の家計簿に口座とカテゴリを用意。中文：为空账本初始化账户和分类")
    @PostMapping("/api/ledger/setup")
    public AjaxResult<Void> setup(@CurrentUserId Long userId) {
        starter.initializeEmpty(userId);
        return AjaxResult.success();
    }
}
