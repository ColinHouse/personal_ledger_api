package com.wu.controller;

import com.wu.config.CurrentUserId;
import com.wu.service.StarterLedger;
import com.wu.util.AjaxResult;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class SetupController {
    private final StarterLedger starter;

    public SetupController(StarterLedger starter) {
        this.starter = starter;
    }

    @PostMapping("/api/ledger/setup")
    public AjaxResult<Void> setup(@CurrentUserId Long userId) {
        starter.initializeEmpty(userId);
        return AjaxResult.success();
    }
}
