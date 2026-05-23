package com.wu.controller;

import com.wu.dto.budgets.MonthlyBudgetsCreateRequestDto;
import com.wu.dto.budgets.MonthlyBudgetsUpdateRequestDto;
import com.wu.service.MonthlyBudgetsService;
import com.wu.util.AjaxResult;
import com.wu.vo.MonthlyBudgetsVo;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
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
@RequestMapping("/api/ledger/budgets")
@RequiredArgsConstructor
@Validated
@Tag(name = "月次予算管理", description = "月次予算の検索、登録、更新、論理削除。中文：月度预算的查询、新增、修改和软删除")
public class MonthlyBudgetsController {

    private final MonthlyBudgetsService monthlyBudgetsService;

    @Operation(summary = "予算一覧を取得", description = "userId と予算月に基づいて、未削除の予算一覧を取得します。中文：根据 userId 和预算月份查询未删除预算列表")
    @GetMapping("/list")
    public AjaxResult<List<MonthlyBudgetsVo>> listBudgets(
            @Parameter(description = "ユーザーID。中文：用户ID", required = true, example = "1")
            @RequestParam @NotNull(message = "userId不能为空") @Positive(message = "userId必须大于0") Long userId,
            @Parameter(description = "予算月。形式：yyyy-MM。中文：预算月份，格式 yyyy-MM", required = true, example = "2026-05")
            @RequestParam
            @NotBlank(message = "预算月份不能为空")
            @Pattern(regexp = "^\\d{4}-\\d{2}$", message = "预算月份格式必须为 yyyy-MM") String budgetMonth) {
        return AjaxResult.success(monthlyBudgetsService.listBudgets(userId, budgetMonth));
    }

    @Operation(summary = "予算詳細を取得", description = "予算IDと userId に基づいて、未削除の予算詳細を取得します。中文：根据预算ID和 userId 查询未删除的预算详情")
    @GetMapping("/detail/{id}")
    public AjaxResult<MonthlyBudgetsVo> getBudget(
            @Parameter(description = "予算ID。中文：预算ID", required = true, example = "1")
            @PathVariable @Positive(message = "id必须大于0") Long id,
            @Parameter(description = "ユーザーID。中文：用户ID", required = true, example = "1")
            @RequestParam @NotNull(message = "userId不能为空") @Positive(message = "userId必须大于0") Long userId) {
        return AjaxResult.success(monthlyBudgetsService.getBudget(id, userId));
    }

    @Operation(summary = "予算を登録", description = "月次予算を登録します。予算は EXPENSE 種別のカテゴリだけに設定できます。中文：新增月度预算，预算只能绑定 EXPENSE 类型分类")
    @PostMapping("/add")
    public AjaxResult<MonthlyBudgetsVo> createBudget(@RequestBody @Valid MonthlyBudgetsCreateRequestDto request) {
        return AjaxResult.success(monthlyBudgetsService.createBudget(request));
    }

    @Operation(summary = "予算を更新", description = "予算IDに基づいて予算情報を更新します。同じ月・同じカテゴリには1件だけ登録できます。中文：根据预算ID修改预算信息，同一月份同一分类只能有一条预算")
    @PostMapping("/update/{id}")
    public AjaxResult<MonthlyBudgetsVo> updateBudget(
            @Parameter(description = "予算ID。中文：预算ID", required = true, example = "1")
            @PathVariable @Positive(message = "id必须大于0") Long id,
            @RequestBody @Valid MonthlyBudgetsUpdateRequestDto request) {
        return AjaxResult.success(monthlyBudgetsService.updateBudget(id, request));
    }

    @Operation(summary = "予算を削除", description = "予算IDと userId に基づいて予算を論理削除します。中文：根据预算ID和 userId 软删除预算")
    @PostMapping("/delete/{id}")
    public AjaxResult<Void> deleteBudget(
            @Parameter(description = "予算ID。中文：预算ID", required = true, example = "1")
            @PathVariable @Positive(message = "id必须大于0") Long id,
            @Parameter(description = "ユーザーID。中文：用户ID", required = true, example = "1")
            @RequestParam @NotNull(message = "userId不能为空") @Positive(message = "userId必须大于0") Long userId) {
        monthlyBudgetsService.deleteBudget(id, userId);
        return AjaxResult.success();
    }
}
