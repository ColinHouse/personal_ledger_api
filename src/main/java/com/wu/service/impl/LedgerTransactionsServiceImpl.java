package com.wu.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.wu.domain.Accounts;
import com.wu.domain.Categories;
import com.wu.domain.LedgerTransactions;
import com.wu.domain.Users;
import com.wu.dto.transactions.LedgerTransactionsCreateRequestDto;
import com.wu.dto.transactions.LedgerTransactionsQueryRequestDto;
import com.wu.dto.transactions.LedgerTransactionsUpdateRequestDto;
import com.wu.exception.BusinessException;
import com.wu.mapper.AccountsMapper;
import com.wu.mapper.CategoriesMapper;
import com.wu.mapper.LedgerTransactionsMapper;
import com.wu.mapper.UsersMapper;
import com.wu.service.LedgerTransactionsService;
import com.wu.util.ErrorEnum;
import com.wu.util.PageResult;
import com.wu.vo.LedgerTransactionsVo;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Locale;
import java.util.Set;
import org.springframework.stereotype.Service;

/**
* @author wu
* @description 针对表【ledger_transactions(收支流水表)】的数据库操作Service实现
* @createDate 2026-05-22 23:46:46
*/
@Service
public class LedgerTransactionsServiceImpl extends ServiceImpl<LedgerTransactionsMapper, LedgerTransactions>
    implements LedgerTransactionsService {

    private static final int NOT_DELETED = 0;
    private static final int DELETED = 1;
    private static final int MAX_DESCRIPTION_LENGTH = 255;
    private static final int DEFAULT_PAGE_NUM = 1;
    private static final int DEFAULT_PAGE_SIZE = 10;
    private static final int MAX_PAGE_SIZE = 500;
    private static final Set<String> TRANSACTION_TYPES = Set.of("INCOME", "EXPENSE");

    private final LedgerTransactionsMapper ledgerTransactionsMapper;
    private final AccountsMapper accountsMapper;
    private final CategoriesMapper categoriesMapper;
    private final UsersMapper usersMapper;

    public LedgerTransactionsServiceImpl(
            LedgerTransactionsMapper ledgerTransactionsMapper,
            AccountsMapper accountsMapper,
            CategoriesMapper categoriesMapper,
            UsersMapper usersMapper) {
        this.ledgerTransactionsMapper = ledgerTransactionsMapper;
        this.accountsMapper = accountsMapper;
        this.categoriesMapper = categoriesMapper;
        this.usersMapper = usersMapper;
    }

    @Override
    public PageResult<LedgerTransactionsVo> pageTransactions(LedgerTransactionsQueryRequestDto request) {
        if (request == null) {
            throw new IllegalArgumentException("query request is required");
        }
        validateUserExists(request.getUserId());
        validateOptionalId(request.getAccountId(), "accountId");
        validateOptionalId(request.getCategoryId(), "categoryId");
        if (request.getStartDate() != null
                && request.getEndDate() != null
                && request.getStartDate().isAfter(request.getEndDate())) {
            throw new IllegalArgumentException("startDate must be before or equal to endDate");
        }
        if (hasText(request.getType())) {
            request.setType(normalizeTransactionType(request.getType()));
        }
        if (hasText(request.getKeyword())) {
            request.setKeyword(request.getKeyword().trim());
        }

        int pageNum = request.getPageNum() == null ? DEFAULT_PAGE_NUM : request.getPageNum();
        int pageSize = request.getPageSize() == null ? DEFAULT_PAGE_SIZE : request.getPageSize();
        validatePage(pageNum, pageSize);
        request.setPageNum(pageNum);
        request.setPageSize(pageSize);

        Page<LedgerTransactionsVo> page = new Page<>(pageNum, pageSize);
        IPage<LedgerTransactionsVo> resultPage = ledgerTransactionsMapper.selectTransactionPage(page, request);
        return PageResult.of(resultPage);
    }

    @Override
    public LedgerTransactionsVo getTransaction(Long id, Long userId) {
        validateId(id);
        validateUserExists(userId);
        LedgerTransactionsVo vo = ledgerTransactionsMapper.selectTransactionDetail(id, userId);
        if (vo == null) {
            throw new BusinessException(ErrorEnum.NOT_FOUND, "流水不存在");
        }
        return vo;
    }

    @Override
    public Long createTransaction(LedgerTransactionsCreateRequestDto request) {
        if (request == null) {
            throw new IllegalArgumentException("request body is required");
        }
        validateUserExists(request.getUserId());
        validateId(request.getAccountId(), "accountId");
        validateId(request.getCategoryId(), "categoryId");
        String type = normalizeTransactionType(request.getType());
        validateAmount(request.getAmount());
        if (request.getTransactionDate() == null) {
            throw new IllegalArgumentException("transactionDate is required");
        }
        validateDescription(request.getDescription());
        validateAccount(request.getAccountId(), request.getUserId());
        validateCategory(request.getCategoryId(), request.getUserId(), type);

        LocalDateTime now = LocalDateTime.now();
        LedgerTransactions transaction = new LedgerTransactions();
        transaction.setUserId(request.getUserId());
        transaction.setAccountId(request.getAccountId());
        transaction.setCategoryId(request.getCategoryId());
        transaction.setType(type);
        transaction.setAmount(request.getAmount());
        transaction.setTransactionDate(request.getTransactionDate());
        transaction.setDescription(request.getDescription());
        transaction.setCreateTime(now);
        transaction.setUpdateTime(now);
        transaction.setCreateUser(request.getUserId());
        transaction.setUpdateUser(request.getUserId());
        transaction.setIsDelete(NOT_DELETED);
        save(transaction);
        return transaction.getId();
    }

    @Override
    public void updateTransaction(Long id, LedgerTransactionsUpdateRequestDto request) {
        if (request == null) {
            throw new IllegalArgumentException("request body is required");
        }
        LedgerTransactions transaction = getActiveTransaction(id, request.getUserId());

        Long newAccountId = request.getAccountId() == null ? transaction.getAccountId() : request.getAccountId();
        Long newCategoryId = request.getCategoryId() == null ? transaction.getCategoryId() : request.getCategoryId();
        String newType = request.getType() == null
                ? transaction.getType()
                : normalizeTransactionType(request.getType());

        validateId(newAccountId, "accountId");
        validateId(newCategoryId, "categoryId");
        validateAccount(newAccountId, request.getUserId());
        validateCategory(newCategoryId, request.getUserId(), newType);

        if (request.getAmount() != null) {
            validateAmount(request.getAmount());
            transaction.setAmount(request.getAmount());
        }
        if (request.getTransactionDate() != null) {
            transaction.setTransactionDate(request.getTransactionDate());
        }
        if (request.getDescription() != null) {
            validateDescription(request.getDescription());
            transaction.setDescription(request.getDescription());
        }
        transaction.setAccountId(newAccountId);
        transaction.setCategoryId(newCategoryId);
        transaction.setType(newType);
        transaction.setUpdateUser(request.getUserId());
        transaction.setUpdateTime(LocalDateTime.now());
        updateById(transaction);
    }

    @Override
    public void deleteTransaction(Long id, Long userId) {
        LedgerTransactions transaction = getActiveTransaction(id, userId);
        transaction.setIsDelete(DELETED);
        transaction.setUpdateUser(userId);
        transaction.setUpdateTime(LocalDateTime.now());
        updateById(transaction);
    }

    private LedgerTransactions getActiveTransaction(Long id, Long userId) {
        validateId(id);
        validateUserExists(userId);
        LedgerTransactions transaction = getOne(new LambdaQueryWrapper<LedgerTransactions>()
                .eq(LedgerTransactions::getId, id)
                .eq(LedgerTransactions::getUserId, userId)
                .eq(LedgerTransactions::getIsDelete, NOT_DELETED), false);
        if (transaction == null) {
            throw new BusinessException(ErrorEnum.NOT_FOUND, "流水不存在");
        }
        return transaction;
    }

    private Accounts validateAccount(Long accountId, Long userId) {
        Accounts account = accountsMapper.selectOne(new LambdaQueryWrapper<Accounts>()
                .eq(Accounts::getId, accountId)
                .eq(Accounts::getUserId, userId)
                .eq(Accounts::getIsDelete, NOT_DELETED));
        if (account == null) {
            throw new BusinessException(ErrorEnum.NOT_FOUND, "账户不存在");
        }
        return account;
    }

    private Categories validateCategory(Long categoryId, Long userId, String transactionType) {
        Categories category = categoriesMapper.selectOne(new LambdaQueryWrapper<Categories>()
                .eq(Categories::getId, categoryId)
                .eq(Categories::getUserId, userId)
                .eq(Categories::getIsDelete, NOT_DELETED));
        if (category == null) {
            throw new BusinessException(ErrorEnum.NOT_FOUND, "分类不存在");
        }
        if (!transactionType.equals(category.getType())) {
            throw new BusinessException(ErrorEnum.PARAM_ERROR, "流水类型必须和分类类型一致");
        }
        return category;
    }

    private void validatePage(int pageNum, int pageSize) {
        if (pageNum < 1) {
            throw new IllegalArgumentException("pageNum must be greater than 0");
        }
        if (pageSize < 1 || pageSize > MAX_PAGE_SIZE) {
            throw new IllegalArgumentException("pageSize must be between 1 and " + MAX_PAGE_SIZE);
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

    private void validateOptionalId(Long id, String fieldName) {
        if (id != null && id <= 0) {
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

    private String normalizeTransactionType(String type) {
        String normalizedType = requireText(type, "type").toUpperCase(Locale.ROOT);
        if (!TRANSACTION_TYPES.contains(normalizedType)) {
            throw new IllegalArgumentException("type must be INCOME or EXPENSE");
        }
        return normalizedType;
    }

    private void validateAmount(BigDecimal amount) {
        if (amount == null) {
            throw new IllegalArgumentException("amount is required");
        }
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("amount must be greater than 0");
        }
    }

    private void validateDescription(String description) {
        if (description != null && description.length() > MAX_DESCRIPTION_LENGTH) {
            throw new IllegalArgumentException("description length must be less than or equal to 255");
        }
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
}




