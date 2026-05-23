package com.wu.controller;

import com.wu.dto.accounts.AccountsCreateRequestDto;
import com.wu.dto.accounts.AccountsUpdateRequestDto;
import com.wu.service.AccountsService;
import com.wu.util.AjaxResult;
import com.wu.vo.AccountsVo;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/ledger/accounts")
@RequiredArgsConstructor
@Validated
@Tag(name = "账户管理", description = "账户的查询、新增、修改和软删除")
public class AccountsController {

    private final AccountsService accountsService;

    @Operation(summary = "查询账户列表", description = "根据 userId 查询当前用户未删除的账户列表")
    @GetMapping("/list")
    public AjaxResult<List<AccountsVo>> listAccounts(
            @Parameter(description = "用户ID", required = true, example = "1")
            @RequestParam @NotNull(message = "userId不能为空") @Positive(message = "userId必须大于0") Long userId) {
        return AjaxResult.success(accountsService.listAccounts(userId));
    }

    @Operation(summary = "查询账户详情", description = "根据账户ID和 userId 查询未删除的账户详情")
    @GetMapping("/detail/{id}")
    public AjaxResult<AccountsVo> getAccount(
            @Parameter(description = "账户ID", required = true, example = "1")
            @PathVariable @Positive(message = "id必须大于0") Long id,
            @Parameter(description = "用户ID", required = true, example = "1")
            @RequestParam @NotNull(message = "userId不能为空") @Positive(message = "userId必须大于0") Long userId) {
        return AjaxResult.success(accountsService.getAccount(id, userId));
    }

    @Operation(summary = "新增账户", description = "新增一个账户，默认使用 JPY 币种和 0 初始余额")
    @PostMapping("/add")
    public AjaxResult<AccountsVo> createAccount(@RequestBody @Valid AccountsCreateRequestDto request) {
        return AjaxResult.success(accountsService.createAccount(request));
    }

    @Operation(summary = "修改账户", description = "根据账户ID修改账户信息，不允许修改账户所属 userId")
    @PostMapping("/update/{id}")
    public AjaxResult<AccountsVo> updateAccount(
            @Parameter(description = "账户ID", required = true, example = "1")
            @PathVariable @Positive(message = "id必须大于0") Long id,
            @RequestBody @Valid AccountsUpdateRequestDto request) {
        return AjaxResult.success(accountsService.updateAccount(id, request));
    }

    @Operation(summary = "删除账户", description = "软删除账户；如果账户下存在未删除流水，则不允许删除")
    @PostMapping("/delete/{id}")
    public AjaxResult<Void> deleteAccount(
            @Parameter(description = "账户ID", required = true, example = "1")
            @PathVariable @Positive(message = "id必须大于0") Long id,
            @Parameter(description = "用户ID", required = true, example = "1")
            @RequestParam @NotNull(message = "userId不能为空") @Positive(message = "userId必须大于0") Long userId) {
        accountsService.deleteAccount(id, userId);
        return AjaxResult.success();
    }
}
