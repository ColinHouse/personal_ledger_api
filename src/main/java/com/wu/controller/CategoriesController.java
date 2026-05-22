package com.wu.controller;

import com.wu.dto.categories.CategoriesCreateRequestDto;
import com.wu.dto.categories.CategoriesUpdateRequestDto;
import com.wu.service.CategoriesService;
import com.wu.util.AjaxResult;
import com.wu.vo.CategoriesVo;
import jakarta.validation.Valid;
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
@RequestMapping("/api/ledger/categories")
@RequiredArgsConstructor
@Validated
public class CategoriesController {

    private final CategoriesService categoriesService;

    @GetMapping
    public AjaxResult<List<CategoriesVo>> listCategories(
            @RequestParam @NotNull(message = "userId不能为空") @Positive(message = "userId必须大于0") Long userId,
            @RequestParam(required = false)
            @Pattern(regexp = "INCOME|EXPENSE", message = "分类类型只能是 INCOME 或 EXPENSE") String type) {
        return AjaxResult.success(categoriesService.listCategories(userId, type));
    }

    @GetMapping("/{id}")
    public AjaxResult<CategoriesVo> getCategory(
            @PathVariable @Positive(message = "id必须大于0") Long id,
            @RequestParam @NotNull(message = "userId不能为空") @Positive(message = "userId必须大于0") Long userId) {
        return AjaxResult.success(categoriesService.getCategory(id, userId));
    }

    @PostMapping
    public AjaxResult<CategoriesVo> createCategory(@RequestBody @Valid CategoriesCreateRequestDto request) {
        return AjaxResult.success(categoriesService.createCategory(request));
    }

    @PutMapping("/{id}")
    public AjaxResult<CategoriesVo> updateCategory(
            @PathVariable @Positive(message = "id必须大于0") Long id,
            @RequestBody @Valid CategoriesUpdateRequestDto request) {
        return AjaxResult.success(categoriesService.updateCategory(id, request));
    }

    @DeleteMapping("/{id}")
    public AjaxResult<Void> deleteCategory(
            @PathVariable @Positive(message = "id必须大于0") Long id,
            @RequestParam @NotNull(message = "userId不能为空") @Positive(message = "userId必须大于0") Long userId) {
        categoriesService.deleteCategory(id, userId);
        return AjaxResult.success();
    }
}
