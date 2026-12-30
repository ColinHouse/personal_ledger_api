package com.wu.service;

import com.wu.dto.accounts.AccountsCreateRequestDto;
import com.wu.dto.budgets.MonthlyBudgetsCreateRequestDto;
import com.wu.dto.categories.CategoriesCreateRequestDto;
import com.wu.dto.transactions.LedgerTransactionsCreateRequestDto;
import com.wu.exception.BusinessException;
import com.wu.util.ErrorEnum;
import jakarta.annotation.Resource;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.ZoneId;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Created inside the registration transaction. Sample records are exclusive to guests. */
@Service
public class StarterLedger {
    @Resource private AccountsService accounts;
    @Resource private CategoriesService categories;
    @Resource private MonthlyBudgetsService budgets;
    @Resource private LedgerTransactionsService transactions;

    @Transactional
    public void initializeEmpty(Long user) {
        if (!accounts.listAccounts(user).isEmpty() || !categories.listCategories(user, null).isEmpty()) {
            throw new BusinessException(ErrorEnum.BUSINESS_ERROR, "账本已初始化");
        }
        initialize(user, false);
    }

    public void initialize(Long user, boolean demo) {
        Long cash = account(user, "現金", "CASH");
        Long bank = account(user, "銀行", "BANK");
        Long food = category(user, "食費", "EXPENSE", 1);
        Long transit = category(user, "交通費", "EXPENSE", 2);
        category(user, "日用品", "EXPENSE", 3);
        category(user, "家賃", "EXPENSE", 4);
        category(user, "娯楽", "EXPENSE", 5);
        category(user, "その他", "EXPENSE", 6);
        Long salary = category(user, "給与", "INCOME", 7);
        category(user, "臨時収入", "INCOME", 8);
        if (!demo) {
            return;
        }
        LocalDate today = LocalDate.now(ZoneId.of("Asia/Tokyo"));
        MonthlyBudgetsCreateRequestDto budget = new MonthlyBudgetsCreateRequestDto();
        budget.setBudgetMonth(YearMonth.from(today).toString());
        budget.setCategoryId(food);
        budget.setAmount(BigDecimal.valueOf(50000));
        budgets.createBudget(user, budget);

        sample(user, bank, salary, "INCOME", 200000, today, 25, "給与振込");
        sample(user, bank, transit, "EXPENSE", 9000, today, 12, "通勤定期");
        sample(user, cash, food, "EXPENSE", 1200, today, 10, "スーパー");
        sample(user, cash, food, "EXPENSE", 850, today, 2, "ランチ");
    }

    private Long account(Long user, String name, String type) {
        AccountsCreateRequestDto input = new AccountsCreateRequestDto();
        input.setName(name);
        input.setType(type);
        input.setInitialBalance(BigDecimal.ZERO);
        input.setCurrency("JPY");
        return accounts.createAccount(user, input).getId();
    }

    private Long category(Long user, String name, String type, int priority) {
        CategoriesCreateRequestDto input = new CategoriesCreateRequestDto();
        input.setName(name);
        input.setType(type);
        input.setSortOrder(priority);
        return categories.createCategory(user, input).getId();
    }

    private void sample(Long user, Long account, Long category, String type,
                        long yen, LocalDate today, int day, String label) {
        LedgerTransactionsCreateRequestDto input = new LedgerTransactionsCreateRequestDto();
        input.setAccountId(account);
        input.setCategoryId(category);
        input.setType(type);
        input.setAmount(BigDecimal.valueOf(yen));
        input.setTransactionDate(today.withDayOfMonth(Math.min(day, today.getDayOfMonth())));
        input.setDescription(label);
        transactions.createTransaction(user, input);
    }
}
