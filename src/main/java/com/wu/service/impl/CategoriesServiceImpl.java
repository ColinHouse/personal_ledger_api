package com.wu.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.wu.domain.Categories;
import com.wu.mapper.CategoriesMapper;
import com.wu.service.CategoriesService;
import org.springframework.stereotype.Service;

/**
* @author wu
* @description 针对表【categories(收支分类表)】的数据库操作Service实现
* @createDate 2026-05-22 23:46:46
*/
@Service
public class CategoriesServiceImpl extends ServiceImpl<CategoriesMapper, Categories>
    implements CategoriesService {

}




