package com.wu.controller;

import com.wu.dto.transactions.LedgerTransactionsCreateRequestDto;
import com.wu.dto.transactions.LedgerTransactionsQueryRequestDto;
import com.wu.dto.transactions.LedgerTransactionsUpdateRequestDto;
import com.wu.service.LedgerTransactionsService;
import com.wu.util.AjaxResult;
import com.wu.util.PageResult;
import com.wu.vo.LedgerTransactionsVo;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/ledger/transactions")
@RequiredArgsConstructor
@Validated
@Tag(name = "收支流水管理", description = "收入和支出流水的分页查询、新增、修改和软删除")
public class LedgerTransactionsController {

    private final LedgerTransactionsService ledgerTransactionsService;

    @Operation(summary = "分页查询流水", description = "根据 userId、日期、类型、账户、分类和关键词分页查询未删除流水")
    @GetMapping("/list")
    public AjaxResult<PageResult<LedgerTransactionsVo>> pageTransactions(
            @Valid @ModelAttribute LedgerTransactionsQueryRequestDto request) {
        return AjaxResult.success(ledgerTransactionsService.pageTransactions(request));
    }

    @Operation(summary = "查询流水详情", description = "根据流水ID和 userId 查询未删除的流水详情")
    @GetMapping("/detail/{id}")
    public AjaxResult<LedgerTransactionsVo> getTransaction(
            @Parameter(description = "流水ID", required = true, example = "1")
            @PathVariable @Positive(message = "id必须大于0") Long id,
            @Parameter(description = "用户ID", required = true, example = "1")
            @RequestParam @NotNull(message = "userId不能为空") @Positive(message = "userId必须大于0") Long userId) {
        return AjaxResult.success(ledgerTransactionsService.getTransaction(id, userId));
    }

    @Operation(summary = "新增流水", description = "新增收入或支出流水；流水类型必须和分类类型一致")
    @PostMapping("/add")
    public AjaxResult<Long> createTransaction(@RequestBody @Valid LedgerTransactionsCreateRequestDto request) {
        return AjaxResult.success(ledgerTransactionsService.createTransaction(request));
    }

    @Operation(summary = "修改流水", description = "根据流水ID修改流水信息；如果修改分类或类型，会重新校验分类类型")
    @PostMapping("/update/{id}")
    public AjaxResult<Void> updateTransaction(
            @Parameter(description = "流水ID", required = true, example = "1")
            @PathVariable @Positive(message = "id必须大于0") Long id,
            @RequestBody @Valid LedgerTransactionsUpdateRequestDto request) {
        ledgerTransactionsService.updateTransaction(id, request);
        return AjaxResult.success();
    }

    @Operation(summary = "删除流水", description = "根据流水ID和 userId 软删除流水")
    @PostMapping("/delete/{id}")
    public AjaxResult<Void> deleteTransaction(
            @Parameter(description = "流水ID", required = true, example = "1")
            @PathVariable @Positive(message = "id必须大于0") Long id,
            @Parameter(description = "用户ID", required = true, example = "1")
            @RequestParam @NotNull(message = "userId不能为空") @Positive(message = "userId必须大于0") Long userId) {
        ledgerTransactionsService.deleteTransaction(id, userId);
        return AjaxResult.success();
    }
}
