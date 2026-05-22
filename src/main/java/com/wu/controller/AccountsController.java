package com.wu.controller;

import com.wu.dto.accounts.AccountsCreateRequestDto;
import com.wu.dto.accounts.AccountsUpdateRequestDto;
import com.wu.service.AccountsService;
import com.wu.util.AjaxResult;
import com.wu.vo.AccountsVo;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/ledger/accounts")
@RequiredArgsConstructor
public class AccountsController {

    private final AccountsService accountsService;

    @GetMapping
    public AjaxResult<List<AccountsVo>> listAccounts(@RequestParam Long userId) {
        return AjaxResult.success(accountsService.listAccounts(userId));
    }

    @GetMapping("/{id}")
    public AjaxResult<AccountsVo> getAccount(
            @PathVariable Long id,
            @RequestParam Long userId) {
        return AjaxResult.success(accountsService.getAccount(id, userId));
    }

    @PostMapping
    public AjaxResult<AccountsVo> createAccount(@RequestBody AccountsCreateRequestDto request) {
        return AjaxResult.success(accountsService.createAccount(request));
    }

    @PutMapping("/{id}")
    public AjaxResult<AccountsVo> updateAccount(
            @PathVariable Long id,
            @RequestBody AccountsUpdateRequestDto request) {
        return AjaxResult.success(accountsService.updateAccount(id, request));
    }

    @DeleteMapping("/{id}")
    public AjaxResult<Void> deleteAccount(
            @PathVariable Long id,
            @RequestParam Long userId) {
        accountsService.deleteAccount(id, userId);
        return AjaxResult.success();
    }
}
