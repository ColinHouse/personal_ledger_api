package com.wu.controller;

import com.wu.config.CurrentUserId;
import com.wu.dto.categories.CategoriesCreateRequestDto;
import com.wu.dto.categories.CategoriesUpdateRequestDto;
import com.wu.service.CategoriesService;
import com.wu.util.AjaxResult;
import com.wu.vo.CategoriesVo;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import java.util.List;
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
@Validated
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "カテゴリ管理", description = "収入・支出カテゴリの検索、登録、更新、論理削除。中文：收入和支出分类的查询、新增、修改和软删除")
public class CategoriesController {

    @Resource
    private CategoriesService categoriesService;

    @Operation(summary = "カテゴリ一覧を取得", description = "自分のカテゴリ一覧を取得します。type は INCOME または EXPENSE を指定できます。中文：查询当前用户的分类列表，type 可选")
    @GetMapping("/list")
    public AjaxResult<List<CategoriesVo>> listCategories(
            @CurrentUserId Long userId,
            @Parameter(description = "カテゴリ種別：INCOME または EXPENSE。中文：分类类型", example = "EXPENSE")
            @RequestParam(required = false)
            @Pattern(regexp = "INCOME|EXPENSE", message = "分类类型只能是 INCOME 或 EXPENSE") String type) {
        return AjaxResult.success(categoriesService.listCategories(userId, type));
    }

    @Operation(summary = "カテゴリ詳細を取得", description = "カテゴリIDで自分のカテゴリ詳細を取得します。中文：根据分类ID查询自己的分类详情")
    @GetMapping("/detail/{id}")
    public AjaxResult<CategoriesVo> getCategory(
            @Parameter(description = "カテゴリID。中文：分类ID", required = true, example = "3")
            @PathVariable @Positive(message = "id必须大于0") Long id,
            @CurrentUserId Long userId) {
        return AjaxResult.success(categoriesService.getCategory(id, userId));
    }

    @Operation(summary = "カテゴリを登録", description = "収入または支出カテゴリを登録します。同じユーザー内で name + type は重複できません。中文：新增分类，同一用户下 name + type 不能重复")
    @PostMapping("/add")
    public AjaxResult<CategoriesVo> createCategory(
            @CurrentUserId Long userId,
            @RequestBody @Valid CategoriesCreateRequestDto request) {
        return AjaxResult.success(categoriesService.createCategory(userId, request));
    }

    @Operation(summary = "カテゴリを更新", description = "カテゴリIDに基づいてカテゴリ情報を更新します。中文：根据分类ID修改分类信息")
    @PostMapping("/update/{id}")
    public AjaxResult<CategoriesVo> updateCategory(
            @Parameter(description = "カテゴリID。中文：分类ID", required = true, example = "3")
            @PathVariable @Positive(message = "id必须大于0") Long id,
            @CurrentUserId Long userId,
            @RequestBody @Valid CategoriesUpdateRequestDto request) {
        return AjaxResult.success(categoriesService.updateCategory(id, userId, request));
    }

    @Operation(summary = "カテゴリを削除", description = "カテゴリを論理削除します。未削除の取引または予算がある場合は削除できません。中文：软删除分类；如果分类下存在未删除流水或预算，则不允许删除")
    @PostMapping("/delete/{id}")
    public AjaxResult<Void> deleteCategory(
            @Parameter(description = "カテゴリID。中文：分类ID", required = true, example = "3")
            @PathVariable @Positive(message = "id必须大于0") Long id,
            @CurrentUserId Long userId) {
        categoriesService.deleteCategory(id, userId);
        return AjaxResult.success();
    }
}
