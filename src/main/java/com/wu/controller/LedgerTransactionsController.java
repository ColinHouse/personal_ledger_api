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
@Tag(name = "収支記録管理", description = "収入・支出記録のページ検索、登録、更新、論理削除。中文：收入和支出流水的分页查询、新增、修改和软删除")
public class LedgerTransactionsController {

    private final LedgerTransactionsService ledgerTransactionsService;

    @Operation(summary = "収支記録をページ検索", description = "userId、日付、種別、口座、カテゴリ、キーワードで未削除の収支記録をページ検索します。中文：根据条件分页查询未删除流水")
    @GetMapping("/list")
    public AjaxResult<PageResult<LedgerTransactionsVo>> pageTransactions(
            @Valid @ModelAttribute LedgerTransactionsQueryRequestDto request) {
        return AjaxResult.success(ledgerTransactionsService.pageTransactions(request));
    }

    @Operation(summary = "収支記録詳細を取得", description = "記録IDと userId に基づいて、未削除の収支記録詳細を取得します。中文：根据流水ID和 userId 查询未删除的流水详情")
    @GetMapping("/detail/{id}")
    public AjaxResult<LedgerTransactionsVo> getTransaction(
            @Parameter(description = "収支記録ID。中文：流水ID", required = true, example = "1")
            @PathVariable @Positive(message = "id必须大于0") Long id,
            @Parameter(description = "ユーザーID。中文：用户ID", required = true, example = "1")
            @RequestParam @NotNull(message = "userId不能为空") @Positive(message = "userId必须大于0") Long userId) {
        return AjaxResult.success(ledgerTransactionsService.getTransaction(id, userId));
    }

    @Operation(summary = "収支記録を登録", description = "収入または支出の記録を登録します。記録種別とカテゴリ種別は一致する必要があります。中文：新增流水，流水类型必须和分类类型一致")
    @PostMapping("/add")
    public AjaxResult<Long> createTransaction(@RequestBody @Valid LedgerTransactionsCreateRequestDto request) {
        return AjaxResult.success(ledgerTransactionsService.createTransaction(request));
    }

    @Operation(summary = "収支記録を更新", description = "記録IDに基づいて収支記録を更新します。カテゴリや種別を変更する場合は再チェックします。中文：根据流水ID修改流水信息，并重新校验分类类型")
    @PostMapping("/update/{id}")
    public AjaxResult<Void> updateTransaction(
            @Parameter(description = "収支記録ID。中文：流水ID", required = true, example = "1")
            @PathVariable @Positive(message = "id必须大于0") Long id,
            @RequestBody @Valid LedgerTransactionsUpdateRequestDto request) {
        ledgerTransactionsService.updateTransaction(id, request);
        return AjaxResult.success();
    }

    @Operation(summary = "収支記録を削除", description = "記録IDと userId に基づいて収支記録を論理削除します。中文：根据流水ID和 userId 软删除流水")
    @PostMapping("/delete/{id}")
    public AjaxResult<Void> deleteTransaction(
            @Parameter(description = "収支記録ID。中文：流水ID", required = true, example = "1")
            @PathVariable @Positive(message = "id必须大于0") Long id,
            @Parameter(description = "ユーザーID。中文：用户ID", required = true, example = "1")
            @RequestParam @NotNull(message = "userId不能为空") @Positive(message = "userId必须大于0") Long userId) {
        ledgerTransactionsService.deleteTransaction(id, userId);
        return AjaxResult.success();
    }
}
