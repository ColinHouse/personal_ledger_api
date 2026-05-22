package com.wu.controller;

import com.wu.dto.transactions.LedgerTransactionsCreateRequestDto;
import com.wu.dto.transactions.LedgerTransactionsQueryRequestDto;
import com.wu.dto.transactions.LedgerTransactionsUpdateRequestDto;
import com.wu.service.LedgerTransactionsService;
import com.wu.util.AjaxResult;
import com.wu.util.PageResult;
import com.wu.vo.LedgerTransactionsVo;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/ledger/transactions")
@RequiredArgsConstructor
@Validated
public class LedgerTransactionsController {

    private final LedgerTransactionsService ledgerTransactionsService;

    @GetMapping
    public AjaxResult<PageResult<LedgerTransactionsVo>> pageTransactions(
            @Valid @ModelAttribute LedgerTransactionsQueryRequestDto request) {
        return AjaxResult.success(ledgerTransactionsService.pageTransactions(request));
    }

    @GetMapping("/{id}")
    public AjaxResult<LedgerTransactionsVo> getTransaction(
            @PathVariable @Positive(message = "id必须大于0") Long id,
            @RequestParam @NotNull(message = "userId不能为空") @Positive(message = "userId必须大于0") Long userId) {
        return AjaxResult.success(ledgerTransactionsService.getTransaction(id, userId));
    }

    @PostMapping
    public AjaxResult<Long> createTransaction(@RequestBody @Valid LedgerTransactionsCreateRequestDto request) {
        return AjaxResult.success(ledgerTransactionsService.createTransaction(request));
    }

    @PutMapping("/{id}")
    public AjaxResult<Void> updateTransaction(
            @PathVariable @Positive(message = "id必须大于0") Long id,
            @RequestBody @Valid LedgerTransactionsUpdateRequestDto request) {
        ledgerTransactionsService.updateTransaction(id, request);
        return AjaxResult.success();
    }

    @DeleteMapping("/{id}")
    public AjaxResult<Void> deleteTransaction(
            @PathVariable @Positive(message = "id必须大于0") Long id,
            @RequestParam @NotNull(message = "userId不能为空") @Positive(message = "userId必须大于0") Long userId) {
        ledgerTransactionsService.deleteTransaction(id, userId);
        return AjaxResult.success();
    }
}
