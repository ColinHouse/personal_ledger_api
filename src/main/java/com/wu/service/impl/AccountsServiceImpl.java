package com.wu.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.wu.domain.Accounts;
import com.wu.domain.Users;
import com.wu.dto.accounts.AccountsCreateRequestDto;
import com.wu.dto.accounts.AccountsUpdateRequestDto;
import com.wu.exception.BusinessException;
import com.wu.mapper.AccountsMapper;
import com.wu.mapper.LedgerTransactionsMapper;
import com.wu.mapper.UsersMapper;
import com.wu.service.AccountsService;
import com.wu.util.ErrorEnum;
import com.wu.vo.AccountsVo;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import org.springframework.stereotype.Service;

/**
* @author wu
* @description 针对表【accounts(账户表)】的数据库操作Service实现
* @createDate 2026-05-22 23:46:46
*/
@Service
public class AccountsServiceImpl extends ServiceImpl<AccountsMapper, Accounts>
    implements AccountsService {

    private static final int NOT_DELETED = 0;
    private static final int DELETED = 1;
    private static final String DEFAULT_CURRENCY = "JPY";
    private static final Set<String> ACCOUNT_TYPES = Set.of("CASH", "BANK", "CREDIT_CARD", "E_WALLET");

    private final LedgerTransactionsMapper ledgerTransactionsMapper;
    private final UsersMapper usersMapper;

    public AccountsServiceImpl(LedgerTransactionsMapper ledgerTransactionsMapper, UsersMapper usersMapper) {
        this.ledgerTransactionsMapper = ledgerTransactionsMapper;
        this.usersMapper = usersMapper;
    }

    @Override
    public List<AccountsVo> listAccounts(Long userId) {
        validateUserExists(userId);
        List<Accounts> accounts = list(new LambdaQueryWrapper<Accounts>()
                .eq(Accounts::getUserId, userId)
                .eq(Accounts::getIsDelete, NOT_DELETED)
                .orderByAsc(Accounts::getId));
        return accounts.stream().map(this::toVo).toList();
    }

    @Override
    public AccountsVo getAccount(Long id, Long userId) {
        return toVo(getActiveAccount(id, userId));
    }

    @Override
    public AccountsVo createAccount(AccountsCreateRequestDto request) {
        if (request == null) {
            throw new IllegalArgumentException("request body is required");
        }
        validateUserExists(request.getUserId());
        String name = requireText(request.getName(), "name");
        String type = normalizeAccountType(request.getType());
        BigDecimal initialBalance = request.getInitialBalance() == null
                ? BigDecimal.ZERO
                : request.getInitialBalance();
        String currency = hasText(request.getCurrency())
                ? request.getCurrency().trim().toUpperCase(Locale.ROOT)
                : DEFAULT_CURRENCY;

        LocalDateTime now = LocalDateTime.now();
        Accounts account = new Accounts();
        account.setUserId(request.getUserId());
        account.setName(name);
        account.setType(type);
        account.setInitialBalance(initialBalance);
        account.setCurrency(currency);
        account.setRemark(request.getRemark());
        account.setCreateTime(now);
        account.setUpdateTime(now);
        account.setCreateUser(request.getUserId());
        account.setUpdateUser(request.getUserId());
        account.setIsDelete(NOT_DELETED);
        save(account);
        return toVo(account);
    }

    @Override
    public AccountsVo updateAccount(Long id, AccountsUpdateRequestDto request) {
        if (request == null) {
            throw new IllegalArgumentException("request body is required");
        }
        validateUserId(request.getUserId());
        Accounts account = getActiveAccount(id, request.getUserId());

        if (request.getName() != null) {
            account.setName(requireText(request.getName(), "name"));
        }
        if (request.getType() != null) {
            account.setType(normalizeAccountType(request.getType()));
        }
        if (request.getInitialBalance() != null) {
            account.setInitialBalance(request.getInitialBalance());
        }
        if (request.getCurrency() != null) {
            account.setCurrency(requireText(request.getCurrency(), "currency").toUpperCase(Locale.ROOT));
        }
        if (request.getRemark() != null) {
            account.setRemark(request.getRemark());
        }
        account.setUpdateTime(LocalDateTime.now());
        account.setUpdateUser(request.getUserId());
        updateById(account);
        return toVo(account);
    }

    @Override
    public void deleteAccount(Long id, Long userId) {
        Accounts account = getActiveAccount(id, userId);
        Long usedCount = ledgerTransactionsMapper.countActiveByUserIdAndAccountId(userId, id);
        if (usedCount != null && usedCount > 0) {
            throw new BusinessException(ErrorEnum.BUSINESS_ERROR, "该账户下存在流水，不能删除");
        }
        account.setIsDelete(DELETED);
        account.setUpdateUser(userId);
        account.setUpdateTime(LocalDateTime.now());
        updateById(account);
    }

    private Accounts getActiveAccount(Long id, Long userId) {
        validateId(id);
        validateUserExists(userId);
        Accounts account = getOne(new LambdaQueryWrapper<Accounts>()
                .eq(Accounts::getId, id)
                .eq(Accounts::getUserId, userId)
                .eq(Accounts::getIsDelete, NOT_DELETED), false);
        if (account == null) {
            throw new BusinessException(ErrorEnum.NOT_FOUND, "账户不存在");
        }
        return account;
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

    private String normalizeAccountType(String type) {
        String normalizedType = requireText(type, "type").toUpperCase(Locale.ROOT);
        if (!ACCOUNT_TYPES.contains(normalizedType)) {
            throw new IllegalArgumentException("type must be one of " + Arrays.toString(ACCOUNT_TYPES.toArray()));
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

    private AccountsVo toVo(Accounts account) {
        AccountsVo vo = new AccountsVo();
        vo.setId(account.getId());
        vo.setUserId(account.getUserId());
        vo.setName(account.getName());
        vo.setType(account.getType());
        vo.setInitialBalance(account.getInitialBalance());
        vo.setCurrency(account.getCurrency());
        vo.setRemark(account.getRemark());
        vo.setCreateTime(account.getCreateTime());
        vo.setUpdateTime(account.getUpdateTime());
        return vo;
    }
}


