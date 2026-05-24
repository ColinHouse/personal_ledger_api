package com.wu.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.wu.domain.Categories;
import com.wu.domain.Users;
import com.wu.dto.categories.CategoriesCreateRequestDto;
import com.wu.dto.categories.CategoriesUpdateRequestDto;
import com.wu.exception.BusinessException;
import com.wu.mapper.CategoriesMapper;
import com.wu.mapper.LedgerTransactionsMapper;
import com.wu.mapper.MonthlyBudgetsMapper;
import com.wu.mapper.UsersMapper;
import com.wu.service.CategoriesService;
import com.wu.util.ErrorEnum;
import com.wu.vo.CategoriesVo;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import org.springframework.stereotype.Service;

/**
* @author wu
* @description 针对表【categories(收支分类表)】的数据库操作Service实现
* @createDate 2026-05-22 23:46:46
*/
@Service
public class CategoriesServiceImpl extends ServiceImpl<CategoriesMapper, Categories>
    implements CategoriesService {

    private static final int NOT_DELETED = 0;
    private static final int DELETED = 1;
    private static final int DEFAULT_SORT_ORDER = 0;
    private static final Set<String> CATEGORY_TYPES = Set.of("INCOME", "EXPENSE");

    private final LedgerTransactionsMapper ledgerTransactionsMapper;
    private final MonthlyBudgetsMapper monthlyBudgetsMapper;
    private final UsersMapper usersMapper;

    public CategoriesServiceImpl(
            LedgerTransactionsMapper ledgerTransactionsMapper,
            MonthlyBudgetsMapper monthlyBudgetsMapper,
            UsersMapper usersMapper) {
        this.ledgerTransactionsMapper = ledgerTransactionsMapper;
        this.monthlyBudgetsMapper = monthlyBudgetsMapper;
        this.usersMapper = usersMapper;
    }

    @Override
    public List<CategoriesVo> listCategories(Long userId, String type) {
        validateUserExists(userId);
        LambdaQueryWrapper<Categories> queryWrapper = new LambdaQueryWrapper<Categories>()
                .eq(Categories::getUserId, userId)
                .eq(Categories::getIsDelete, NOT_DELETED)
                .orderByAsc(Categories::getSortOrder)
                .orderByAsc(Categories::getId);
        if (hasText(type)) {
            queryWrapper.eq(Categories::getType, normalizeCategoryType(type));
        }
        return list(queryWrapper).stream().map(this::toVo).toList();
    }

    @Override
    public CategoriesVo getCategory(Long id, Long userId) {
        return toVo(getActiveCategory(id, userId));
    }

    @Override
    public CategoriesVo createCategory(CategoriesCreateRequestDto request) {
        if (request == null) {
            throw new IllegalArgumentException("request body is required");
        }
        validateUserExists(request.getUserId());
        String name = requireText(request.getName(), "name");
        String type = normalizeCategoryType(request.getType());
        checkDuplicateCategory(request.getUserId(), name, type, null);

        LocalDateTime now = LocalDateTime.now();
        Categories category = new Categories();
        category.setUserId(request.getUserId());
        category.setName(name);
        category.setType(type);
        category.setIcon(request.getIcon());
        category.setSortOrder(request.getSortOrder() == null ? DEFAULT_SORT_ORDER : request.getSortOrder());
        category.setRemark(request.getRemark());
        category.setCreateTime(now);
        category.setUpdateTime(now);
        category.setCreateUser(request.getUserId());
        category.setUpdateUser(request.getUserId());
        category.setIsDelete(NOT_DELETED);
        save(category);
        return toVo(category);
    }

    @Override
    public CategoriesVo updateCategory(Long id, CategoriesUpdateRequestDto request) {
        if (request == null) {
            throw new IllegalArgumentException("request body is required");
        }
        validateUserId(request.getUserId());
        Categories category = getActiveCategory(id, request.getUserId());

        String newName = category.getName();
        String newType = category.getType();
        if (request.getName() != null) {
            newName = requireText(request.getName(), "name");
        }
        if (request.getType() != null) {
            newType = normalizeCategoryType(request.getType());
        }
        checkDuplicateCategory(request.getUserId(), newName, newType, id);

        category.setName(newName);
        category.setType(newType);
        if (request.getIcon() != null) {
            category.setIcon(request.getIcon());
        }
        if (request.getSortOrder() != null) {
            category.setSortOrder(request.getSortOrder());
        }
        if (request.getRemark() != null) {
            category.setRemark(request.getRemark());
        }
        category.setUpdateUser(request.getUserId());
        category.setUpdateTime(LocalDateTime.now());
        updateById(category);
        return toVo(category);
    }

    @Override
    public void deleteCategory(Long id, Long userId) {
        Categories category = getActiveCategory(id, userId);
        Long transactionCount = ledgerTransactionsMapper.countActiveByUserIdAndCategoryId(userId, id);
        if (transactionCount != null && transactionCount > 0) {
            throw new BusinessException(ErrorEnum.BUSINESS_ERROR, "该分类下存在流水，不能删除");
        }
        Long budgetCount = monthlyBudgetsMapper.countActiveByUserIdAndCategoryId(userId, id);
        if (budgetCount != null && budgetCount > 0) {
            throw new BusinessException(ErrorEnum.BUSINESS_ERROR, "该分类下存在预算，不能删除");
        }
        category.setIsDelete(DELETED);
        category.setUpdateUser(userId);
        category.setUpdateTime(LocalDateTime.now());
        updateById(category);
    }

    private Categories getActiveCategory(Long id, Long userId) {
        validateId(id);
        validateUserExists(userId);
        Categories category = getOne(new LambdaQueryWrapper<Categories>()
                .eq(Categories::getId, id)
                .eq(Categories::getUserId, userId)
                .eq(Categories::getIsDelete, NOT_DELETED), false);
        if (category == null) {
            throw new BusinessException(ErrorEnum.NOT_FOUND, "分类不存在");
        }
        return category;
    }

    private void checkDuplicateCategory(Long userId, String name, String type, Long currentId) {
        LambdaQueryWrapper<Categories> queryWrapper = new LambdaQueryWrapper<Categories>()
                .eq(Categories::getUserId, userId)
                .eq(Categories::getName, name)
                .eq(Categories::getType, type)
                .eq(Categories::getIsDelete, NOT_DELETED);
        if (currentId != null) {
            queryWrapper.ne(Categories::getId, currentId);
        }
        if (count(queryWrapper) > 0) {
            throw new BusinessException(ErrorEnum.BUSINESS_ERROR, "同一用户下已存在相同名称和类型的分类");
        }
    }

    private void validateId(Long id) {
        if (id == null || id <= 0) {
            throw new IllegalArgumentException("id must be greater than 0");
        }
    }

    private void validateUserId(Long userId) {
        if (userId == null || userId <= 0) {
            throw new IllegalArgumentException("userId must be greater than 0");
        }
    }

    private void validateUserExists(Long userId) {
        validateUserId(userId);
        Long count = usersMapper.selectCount(new LambdaQueryWrapper<Users>()
                .eq(Users::getId, userId)
                .eq(Users::getIsDelete, NOT_DELETED));
        if (count == null || count == 0) {
            throw new BusinessException(ErrorEnum.NOT_FOUND, "用户不存在");
        }
    }

    private String normalizeCategoryType(String type) {
        String normalizedType = requireText(type, "type").toUpperCase(Locale.ROOT);
        if (!CATEGORY_TYPES.contains(normalizedType)) {
            throw new IllegalArgumentException("type must be INCOME or EXPENSE");
        }
        return normalizedType;
    }

    private String requireText(String value, String fieldName) {
        if (!hasText(value)) {
            throw new IllegalArgumentException(fieldName + " is required");
        }
        return value.trim();
    }

    private boolean hasText(String value) {
        return value != null && !value.trim().isEmpty();
    }

    private CategoriesVo toVo(Categories category) {
        CategoriesVo vo = new CategoriesVo();
        vo.setId(category.getId());
        vo.setUserId(category.getUserId());
        vo.setName(category.getName());
        vo.setType(category.getType());
        vo.setIcon(category.getIcon());
        vo.setSortOrder(category.getSortOrder());
        vo.setRemark(category.getRemark());
        vo.setCreateTime(category.getCreateTime());
        vo.setUpdateTime(category.getUpdateTime());
        return vo;
    }
}




