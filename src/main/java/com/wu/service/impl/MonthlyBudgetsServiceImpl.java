package com.wu.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.wu.domain.Categories;
import com.wu.domain.MonthlyBudgets;
import com.wu.domain.Users;
import com.wu.dto.budgets.MonthlyBudgetsCreateRequestDto;
import com.wu.dto.budgets.MonthlyBudgetsUpdateRequestDto;
import com.wu.exception.BusinessException;
import com.wu.mapper.CategoriesMapper;
import com.wu.mapper.MonthlyBudgetsMapper;
import com.wu.mapper.UsersMapper;
import com.wu.service.MonthlyBudgetsService;
import com.wu.util.ErrorEnum;
import com.wu.vo.MonthlyBudgetsVo;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.format.DateTimeParseException;
import java.util.List;
import org.springframework.stereotype.Service;

/**
* @author wu
* @description 针对表【monthly_budgets(月度预算表)】的数据库操作Service实现
* @createDate 2026-05-22 23:46:46
*/
@Service
public class MonthlyBudgetsServiceImpl extends ServiceImpl<MonthlyBudgetsMapper, MonthlyBudgets>
    implements MonthlyBudgetsService {

    private static final int NOT_DELETED = 0;
    private static final int DELETED = 1;
    private static final String EXPENSE = "EXPENSE";

    private final MonthlyBudgetsMapper monthlyBudgetsMapper;
    private final CategoriesMapper categoriesMapper;
    private final UsersMapper usersMapper;

    public MonthlyBudgetsServiceImpl(
            MonthlyBudgetsMapper monthlyBudgetsMapper,
            CategoriesMapper categoriesMapper,
            UsersMapper usersMapper) {
        this.monthlyBudgetsMapper = monthlyBudgetsMapper;
        this.categoriesMapper = categoriesMapper;
        this.usersMapper = usersMapper;
    }

    @Override
    public List<MonthlyBudgetsVo> listBudgets(Long userId, String budgetMonth) {
        validateUserExists(userId);
        String normalizedBudgetMonth = normalizeBudgetMonth(budgetMonth);
        return monthlyBudgetsMapper.selectBudgetList(userId, normalizedBudgetMonth);
    }

    @Override
    public MonthlyBudgetsVo getBudget(Long id, Long userId) {
        validateId(id);
        validateUserExists(userId);
        MonthlyBudgetsVo vo = monthlyBudgetsMapper.selectBudgetDetail(id, userId);
        if (vo == null) {
            throw new BusinessException(ErrorEnum.NOT_FOUND, "预算不存在");
        }
        return vo;
    }

    @Override
    public MonthlyBudgetsVo createBudget(MonthlyBudgetsCreateRequestDto request) {
        if (request == null) {
            throw new IllegalArgumentException("request body is required");
        }
        validateUserExists(request.getUserId());
        validateId(request.getCategoryId(), "categoryId");
        String budgetMonth = normalizeBudgetMonth(request.getBudgetMonth());
        validateAmount(request.getAmount());
        validateExpenseCategory(request.getCategoryId(), request.getUserId());
        checkDuplicateBudget(request.getUserId(), request.getCategoryId(), budgetMonth, null);

        LocalDateTime now = LocalDateTime.now();
        MonthlyBudgets budget = new MonthlyBudgets();
        budget.setUserId(request.getUserId());
        budget.setCategoryId(request.getCategoryId());
        budget.setBudgetMonth(budgetMonth);
        budget.setAmount(request.getAmount());
        budget.setCreateTime(now);
        budget.setUpdateTime(now);
        budget.setCreateUser(request.getUserId());
        budget.setUpdateUser(request.getUserId());
        budget.setIsDelete(NOT_DELETED);
        save(budget);
        return getBudget(budget.getId(), request.getUserId());
    }

    @Override
    public MonthlyBudgetsVo updateBudget(Long id, MonthlyBudgetsUpdateRequestDto request) {
        if (request == null) {
            throw new IllegalArgumentException("request body is required");
        }
        MonthlyBudgets budget = getActiveBudget(id, request.getUserId());

        Long newCategoryId = request.getCategoryId() == null ? budget.getCategoryId() : request.getCategoryId();
        String newBudgetMonth = request.getBudgetMonth() == null
                ? budget.getBudgetMonth()
                : normalizeBudgetMonth(request.getBudgetMonth());

        validateId(newCategoryId, "categoryId");
        validateExpenseCategory(newCategoryId, request.getUserId());
        checkDuplicateBudget(request.getUserId(), newCategoryId, newBudgetMonth, id);

        if (request.getAmount() != null) {
            validateAmount(request.getAmount());
            budget.setAmount(request.getAmount());
        }
        budget.setCategoryId(newCategoryId);
        budget.setBudgetMonth(newBudgetMonth);
        budget.setUpdateUser(request.getUserId());
        budget.setUpdateTime(LocalDateTime.now());
        updateById(budget);
        return getBudget(id, request.getUserId());
    }

    @Override
    public void deleteBudget(Long id, Long userId) {
        MonthlyBudgets budget = getActiveBudget(id, userId);
        budget.setIsDelete(DELETED);
        budget.setUpdateUser(userId);
        budget.setUpdateTime(LocalDateTime.now());
        updateById(budget);
    }

    private MonthlyBudgets getActiveBudget(Long id, Long userId) {
        validateId(id);
        validateUserExists(userId);
        MonthlyBudgets budget = getOne(new LambdaQueryWrapper<MonthlyBudgets>()
                .eq(MonthlyBudgets::getId, id)
                .eq(MonthlyBudgets::getUserId, userId)
                .eq(MonthlyBudgets::getIsDelete, NOT_DELETED), false);
        if (budget == null) {
            throw new BusinessException(ErrorEnum.NOT_FOUND, "预算不存在");
        }
        return budget;
    }

    private Categories validateExpenseCategory(Long categoryId, Long userId) {
        Categories category = categoriesMapper.selectOne(new LambdaQueryWrapper<Categories>()
                .eq(Categories::getId, categoryId)
                .eq(Categories::getUserId, userId)
                .eq(Categories::getIsDelete, NOT_DELETED));
        if (category == null) {
            throw new BusinessException(ErrorEnum.NOT_FOUND, "分类不存在");
        }
        if (!EXPENSE.equals(category.getType())) {
            throw new BusinessException(ErrorEnum.PARAM_ERROR, "只有支出分类可以设置预算");
        }
        return category;
    }

    private void checkDuplicateBudget(Long userId, Long categoryId, String budgetMonth, Long currentId) {
        LambdaQueryWrapper<MonthlyBudgets> queryWrapper = new LambdaQueryWrapper<MonthlyBudgets>()
                .eq(MonthlyBudgets::getUserId, userId)
                .eq(MonthlyBudgets::getCategoryId, categoryId)
                .eq(MonthlyBudgets::getBudgetMonth, budgetMonth)
                .eq(MonthlyBudgets::getIsDelete, NOT_DELETED);
        if (currentId != null) {
            queryWrapper.ne(MonthlyBudgets::getId, currentId);
        }
        if (count(queryWrapper) > 0) {
            throw new BusinessException(ErrorEnum.BUSINESS_ERROR, "该月份该分类预算已存在");
        }
    }

    private String normalizeBudgetMonth(String budgetMonth) {
        if (!hasText(budgetMonth)) {
            throw new IllegalArgumentException("budgetMonth is required");
        }
        try {
            return YearMonth.parse(budgetMonth.trim()).toString();
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("budgetMonth must use yyyy-MM format");
        }
    }

    private void validateAmount(BigDecimal amount) {
        if (amount == null) {
            throw new IllegalArgumentException("amount is required");
        }
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("amount must be greater than 0");
        }
    }

    private void validateId(Long id) {
        validateId(id, "id");
    }

    private void validateId(Long id, String fieldName) {
        if (id == null || id <= 0) {
            throw new IllegalArgumentException(fieldName + " must be greater than 0");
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

    private boolean hasText(String value) {
        return value != null && !value.trim().isEmpty();
    }
}




