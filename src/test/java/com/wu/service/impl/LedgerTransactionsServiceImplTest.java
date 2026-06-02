package com.wu.service.impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import com.wu.domain.Accounts;
import com.wu.domain.Categories;
import com.wu.domain.LedgerTransactions;
import com.wu.dto.transactions.LedgerTransactionsCreateRequestDto;
import com.wu.dto.transactions.LedgerTransactionsUpdateRequestDto;
import com.wu.exception.BusinessException;
import com.wu.mapper.AccountsMapper;
import com.wu.mapper.CategoriesMapper;
import com.wu.mapper.LedgerTransactionsMapper;
import com.wu.mapper.UsersMapper;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

@ExtendWith(MockitoExtension.class)
class LedgerTransactionsServiceImplTest {

    @Mock
    private LedgerTransactionsMapper ledgerTransactionsMapper;

    @Mock
    private AccountsMapper accountsMapper;

    @Mock
    private CategoriesMapper categoriesMapper;

    @Mock
    private UsersMapper usersMapper;

    @InjectMocks
    private LedgerTransactionsServiceImpl ledgerTransactionsService;

    @BeforeEach
    void setUp() {
        ReflectionTestUtils.setField(ledgerTransactionsService, "baseMapper", ledgerTransactionsMapper);
    }

    @Test
    void createTransaction_shouldSaveAndReturnId_whenRequestIsValid() {
        LedgerTransactionsCreateRequestDto request = new LedgerTransactionsCreateRequestDto();
        request.setUserId(1L);
        request.setAccountId(10L);
        request.setCategoryId(20L);
        request.setType("EXPENSE");
        request.setAmount(new BigDecimal("850.00"));
        request.setTransactionDate(LocalDate.of(2026, 5, 2));
        request.setDescription("午饭");

        Accounts account = new Accounts();
        account.setId(10L);
        account.setUserId(1L);
        account.setIsDelete(0);

        Categories category = new Categories();
        category.setId(20L);
        category.setUserId(1L);
        category.setType("EXPENSE");
        category.setIsDelete(0);

        when(usersMapper.selectCount(any())).thenReturn(1L);
        when(accountsMapper.selectOne(any())).thenReturn(account);
        when(categoriesMapper.selectOne(any())).thenReturn(category);
        when(ledgerTransactionsMapper.insert(any(LedgerTransactions.class))).thenAnswer(invocation -> {
            LedgerTransactions transaction = invocation.getArgument(0);
            transaction.setId(100L);
            return 1;
        });

        Long id = ledgerTransactionsService.createTransaction(request);

        ArgumentCaptor<LedgerTransactions> captor = ArgumentCaptor.forClass(LedgerTransactions.class);
        verify(ledgerTransactionsMapper).insert(captor.capture());
        LedgerTransactions savedTransaction = captor.getValue();

        assertThat(id).isEqualTo(100L);
        assertThat(savedTransaction.getUserId()).isEqualTo(1L);
        assertThat(savedTransaction.getAccountId()).isEqualTo(10L);
        assertThat(savedTransaction.getCategoryId()).isEqualTo(20L);
        assertThat(savedTransaction.getType()).isEqualTo("EXPENSE");
        assertThat(savedTransaction.getAmount()).isEqualByComparingTo("850.00");
        assertThat(savedTransaction.getTransactionDate()).isEqualTo(LocalDate.of(2026, 5, 2));
        assertThat(savedTransaction.getDescription()).isEqualTo("午饭");
        assertThat(savedTransaction.getCreateUser()).isEqualTo(1L);
        assertThat(savedTransaction.getUpdateUser()).isEqualTo(1L);
        assertThat(savedTransaction.getIsDelete()).isZero();
    }

    @Test
    void createTransaction_shouldThrowBusinessException_whenUserDoesNotExist() {
        LedgerTransactionsCreateRequestDto request = new LedgerTransactionsCreateRequestDto();
        request.setUserId(999L);

        when(usersMapper.selectCount(any())).thenReturn(0L);

        assertThatThrownBy(() -> ledgerTransactionsService.createTransaction(request))
                .isInstanceOf(BusinessException.class)
                .satisfies(exception -> {
                    BusinessException businessException = (BusinessException) exception;
                    assertThat(businessException.getCode()).isEqualTo(404);
                    assertThat(businessException.getMessage()).isEqualTo("用户不存在");
                });

        verifyNoInteractions(accountsMapper, categoriesMapper, ledgerTransactionsMapper);
    }

    @Test
    void createTransaction_shouldThrowBusinessException_whenCategoryTypeDoesNotMatch() {
        LedgerTransactionsCreateRequestDto request = new LedgerTransactionsCreateRequestDto();
        request.setUserId(1L);
        request.setAccountId(10L);
        request.setCategoryId(20L);
        request.setType("INCOME");
        request.setAmount(new BigDecimal("850.00"));
        request.setTransactionDate(LocalDate.of(2026, 5, 2));

        Accounts account = new Accounts();
        account.setId(10L);
        account.setUserId(1L);
        account.setIsDelete(0);

        Categories category = new Categories();
        category.setId(20L);
        category.setUserId(1L);
        category.setType("EXPENSE");
        category.setIsDelete(0);

        when(usersMapper.selectCount(any())).thenReturn(1L);
        when(accountsMapper.selectOne(any())).thenReturn(account);
        when(categoriesMapper.selectOne(any())).thenReturn(category);

        assertThatThrownBy(() -> ledgerTransactionsService.createTransaction(request))
                .isInstanceOf(BusinessException.class)
                .satisfies(exception -> {
                    BusinessException businessException = (BusinessException) exception;
                    assertThat(businessException.getCode()).isEqualTo(400);
                    assertThat(businessException.getMessage()).isEqualTo("流水类型必须和分类类型一致");
                });

        verify(ledgerTransactionsMapper, never()).insert(any(LedgerTransactions.class));
    }

    @Test
    void deleteTransaction_shouldMarkAsDeleted_whenTransactionExists() {
        LedgerTransactions transaction = new LedgerTransactions();
        transaction.setId(100L);
        transaction.setUserId(1L);
        transaction.setIsDelete(0);

        when(usersMapper.selectCount(any())).thenReturn(1L);
        when(ledgerTransactionsMapper.selectOne(any(), eq(false))).thenReturn(transaction);
        when(ledgerTransactionsMapper.updateById(any(LedgerTransactions.class))).thenReturn(1);

        ledgerTransactionsService.deleteTransaction(100L, 1L);

        ArgumentCaptor<LedgerTransactions> captor = ArgumentCaptor.forClass(LedgerTransactions.class);
        verify(ledgerTransactionsMapper).updateById(captor.capture());
        LedgerTransactions updatedTransaction = captor.getValue();

        assertThat(updatedTransaction.getIsDelete()).isEqualTo(1);
        assertThat(updatedTransaction.getUpdateUser()).isEqualTo(1L);
        assertThat(updatedTransaction.getUpdateTime()).isNotNull();
        verify(ledgerTransactionsMapper, never()).deleteById(any(Serializable.class));
    }
}
