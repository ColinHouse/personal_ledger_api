package com.wu.controller;

import com.wu.dto.categories.CategoriesCreateRequestDto;
import com.wu.dto.categories.CategoriesUpdateRequestDto;
import com.wu.service.CategoriesService;
import com.wu.util.AjaxResult;
import com.wu.vo.CategoriesVo;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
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
@RequestMapping("/api/ledger/categories")
@RequiredArgsConstructor
@Validated
@Tag(name = "分类管理", description = "收入和支出分类的查询、新增、修改和软删除")
public class CategoriesController {

    private final CategoriesService categoriesService;

    @Operation(summary = "查询分类列表", description = "根据 userId 查询分类列表，type 可选：INCOME 或 EXPENSE")
    @GetMapping("/list")
    public AjaxResult<List<CategoriesVo>> listCategories(
            @Parameter(description = "用户ID", required = true, example = "1")
            @RequestParam @NotNull(message = "userId不能为空") @Positive(message = "userId必须大于0") Long userId,
            @Parameter(description = "分类类型：INCOME 或 EXPENSE", example = "EXPENSE")
            @RequestParam(required = false)
            @Pattern(regexp = "INCOME|EXPENSE", message = "分类类型只能是 INCOME 或 EXPENSE") String type) {
        return AjaxResult.success(categoriesService.listCategories(userId, type));
    }

    @Operation(summary = "查询分类详情", description = "根据分类ID和 userId 查询未删除的分类详情")
    @GetMapping("/detail/{id}")
    public AjaxResult<CategoriesVo> getCategory(
            @Parameter(description = "分类ID", required = true, example = "3")
            @PathVariable @Positive(message = "id必须大于0") Long id,
            @Parameter(description = "用户ID", required = true, example = "1")
            @RequestParam @NotNull(message = "userId不能为空") @Positive(message = "userId必须大于0") Long userId) {
        return AjaxResult.success(categoriesService.getCategory(id, userId));
    }

    @Operation(summary = "新增分类", description = "新增收入或支出分类；同一用户下 name + type 不能重复")
    @PostMapping("/add")
    public AjaxResult<CategoriesVo> createCategory(@RequestBody @Valid CategoriesCreateRequestDto request) {
        return AjaxResult.success(categoriesService.createCategory(request));
    }

    @Operation(summary = "修改分类", description = "根据分类ID修改分类信息，不允许修改分类所属 userId")
    @PostMapping("/update/{id}")
    public AjaxResult<CategoriesVo> updateCategory(
            @Parameter(description = "分类ID", required = true, example = "3")
            @PathVariable @Positive(message = "id必须大于0") Long id,
            @RequestBody @Valid CategoriesUpdateRequestDto request) {
        return AjaxResult.success(categoriesService.updateCategory(id, request));
    }

    @Operation(summary = "删除分类", description = "软删除分类；如果分类下存在未删除流水或预算，则不允许删除")
    @PostMapping("/delete/{id}")
    public AjaxResult<Void> deleteCategory(
            @Parameter(description = "分类ID", required = true, example = "3")
            @PathVariable @Positive(message = "id必须大于0") Long id,
            @Parameter(description = "用户ID", required = true, example = "1")
            @RequestParam @NotNull(message = "userId不能为空") @Positive(message = "userId必须大于0") Long userId) {
        categoriesService.deleteCategory(id, userId);
        return AjaxResult.success();
    }
}
