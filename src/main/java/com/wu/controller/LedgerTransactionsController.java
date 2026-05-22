package com.wu.controller;

import com.wu.dto.transactions.LedgerTransactionsCreateRequestDto;
import com.wu.dto.transactions.LedgerTransactionsQueryRequestDto;
import com.wu.dto.transactions.LedgerTransactionsUpdateRequestDto;
import com.wu.service.LedgerTransactionsService;
import com.wu.util.AjaxResult;
import com.wu.util.PageResult;
import com.wu.vo.LedgerTransactionsVo;
import lombok.RequiredArgsConstructor;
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
public class LedgerTransactionsController {

    private final LedgerTransactionsService ledgerTransactionsService;

    @GetMapping
    public AjaxResult<PageResult<LedgerTransactionsVo>> pageTransactions(
            @ModelAttribute LedgerTransactionsQueryRequestDto request) {
        return AjaxResult.success(ledgerTransactionsService.pageTransactions(request));
    }

    @GetMapping("/{id}")
    public AjaxResult<LedgerTransactionsVo> getTransaction(
            @PathVariable Long id,
            @RequestParam Long userId) {
        return AjaxResult.success(ledgerTransactionsService.getTransaction(id, userId));
    }

    @PostMapping
    public AjaxResult<Long> createTransaction(@RequestBody LedgerTransactionsCreateRequestDto request) {
        return AjaxResult.success(ledgerTransactionsService.createTransaction(request));
    }

    @PutMapping("/{id}")
    public AjaxResult<Void> updateTransaction(
            @PathVariable Long id,
            @RequestBody LedgerTransactionsUpdateRequestDto request) {
        ledgerTransactionsService.updateTransaction(id, request);
        return AjaxResult.success();
    }

    @DeleteMapping("/{id}")
    public AjaxResult<Void> deleteTransaction(
            @PathVariable Long id,
            @RequestParam Long userId) {
        ledgerTransactionsService.deleteTransaction(id, userId);
        return AjaxResult.success();
    }
}
