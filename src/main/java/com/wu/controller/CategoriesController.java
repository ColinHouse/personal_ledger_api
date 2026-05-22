package com.wu.controller;

import com.wu.dto.categories.CategoriesCreateRequestDto;
import com.wu.dto.categories.CategoriesUpdateRequestDto;
import com.wu.service.CategoriesService;
import com.wu.util.AjaxResult;
import com.wu.vo.CategoriesVo;
import java.util.List;
import lombok.RequiredArgsConstructor;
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
public class CategoriesController {

    private final CategoriesService categoriesService;

    @GetMapping
    public AjaxResult<List<CategoriesVo>> listCategories(
            @RequestParam Long userId,
            @RequestParam(required = false) String type) {
        return AjaxResult.success(categoriesService.listCategories(userId, type));
    }

    @GetMapping("/{id}")
    public AjaxResult<CategoriesVo> getCategory(
            @PathVariable Long id,
            @RequestParam Long userId) {
        return AjaxResult.success(categoriesService.getCategory(id, userId));
    }

    @PostMapping
    public AjaxResult<CategoriesVo> createCategory(@RequestBody CategoriesCreateRequestDto request) {
        return AjaxResult.success(categoriesService.createCategory(request));
    }

    @PutMapping("/{id}")
    public AjaxResult<CategoriesVo> updateCategory(
            @PathVariable Long id,
            @RequestBody CategoriesUpdateRequestDto request) {
        return AjaxResult.success(categoriesService.updateCategory(id, request));
    }

    @DeleteMapping("/{id}")
    public AjaxResult<Void> deleteCategory(
            @PathVariable Long id,
            @RequestParam Long userId) {
        categoriesService.deleteCategory(id, userId);
        return AjaxResult.success();
    }
}
