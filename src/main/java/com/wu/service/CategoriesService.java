package com.wu.service;

import com.wu.domain.Categories;
import com.baomidou.mybatisplus.extension.service.IService;
import com.wu.dto.categories.CategoriesCreateRequestDto;
import com.wu.dto.categories.CategoriesUpdateRequestDto;
import com.wu.vo.CategoriesVo;
import java.util.List;

/**
* @author wu
* @description 针对表【categories(收支分类表)】的数据库操作Service
* @createDate 2026-05-22 23:46:46
*/
public interface CategoriesService extends IService<Categories> {

    List<CategoriesVo> listCategories(Long userId, String type);

    CategoriesVo getCategory(Long id, Long userId);

    CategoriesVo createCategory(Long userId, CategoriesCreateRequestDto request);

    CategoriesVo updateCategory(Long id, Long userId, CategoriesUpdateRequestDto request);

    void deleteCategory(Long id, Long userId);
}
