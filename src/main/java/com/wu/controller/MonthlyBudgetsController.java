package com.wu.controller;

import com.wu.dto.budgets.MonthlyBudgetsCreateRequestDto;
import com.wu.dto.budgets.MonthlyBudgetsUpdateRequestDto;
import com.wu.service.MonthlyBudgetsService;
import com.wu.util.AjaxResult;
import com.wu.vo.MonthlyBudgetsVo;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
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
@RequestMapping("/api/ledger/budgets")
@RequiredArgsConstructor
@Validated
public class MonthlyBudgetsController {

    private final MonthlyBudgetsService monthlyBudgetsService;

    @GetMapping
    public AjaxResult<List<MonthlyBudgetsVo>> listBudgets(
            @RequestParam @NotNull(message = "userId不能为空") @Positive(message = "userId必须大于0") Long userId,
            @RequestParam
            @NotBlank(message = "预算月份不能为空")
            @Pattern(regexp = "^\\d{4}-\\d{2}$", message = "预算月份格式必须为 yyyy-MM") String budgetMonth) {
        return AjaxResult.success(monthlyBudgetsService.listBudgets(userId, budgetMonth));
    }

    @GetMapping("/{id}")
    public AjaxResult<MonthlyBudgetsVo> getBudget(
            @PathVariable @Positive(message = "id必须大于0") Long id,
            @RequestParam @NotNull(message = "userId不能为空") @Positive(message = "userId必须大于0") Long userId) {
        return AjaxResult.success(monthlyBudgetsService.getBudget(id, userId));
    }

    @PostMapping
    public AjaxResult<MonthlyBudgetsVo> createBudget(@RequestBody @Valid MonthlyBudgetsCreateRequestDto request) {
        return AjaxResult.success(monthlyBudgetsService.createBudget(request));
    }

    @PutMapping("/{id}")
    public AjaxResult<MonthlyBudgetsVo> updateBudget(
            @PathVariable @Positive(message = "id必须大于0") Long id,
            @RequestBody @Valid MonthlyBudgetsUpdateRequestDto request) {
        return AjaxResult.success(monthlyBudgetsService.updateBudget(id, request));
    }

    @DeleteMapping("/{id}")
    public AjaxResult<Void> deleteBudget(
            @PathVariable @Positive(message = "id必须大于0") Long id,
            @RequestParam @NotNull(message = "userId不能为空") @Positive(message = "userId必须大于0") Long userId) {
        monthlyBudgetsService.deleteBudget(id, userId);
        return AjaxResult.success();
    }
}
