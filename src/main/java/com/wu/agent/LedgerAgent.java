package com.wu.agent;

import com.wu.dto.transactions.LedgerTransactionsCreateRequestDto;
import com.wu.exception.BusinessException;
import com.wu.service.AccountsService;
import com.wu.service.CategoriesService;
import com.wu.service.LedgerStatisticsService;
import com.wu.service.LedgerTransactionsService;
import com.wu.util.ErrorEnum;
import com.wu.vo.AccountsVo;
import com.wu.vo.CategoriesVo;
import com.wu.vo.MonthlySummaryVo;
import java.math.BigDecimal;
import java.text.NumberFormat;
import java.time.Clock;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class LedgerAgent {
    private final AzureToolClient azure;
    private final Clock clock;
    private final DraftStore drafts;
    private final AccountsService accounts;
    private final CategoriesService categories;
    private final LedgerStatisticsService statistics;
    private final LedgerTransactionsService transactions;

    public AgentReply chat(Long userId, String message, YearMonth selected, boolean zh, boolean useAi) {
        LocalDate today = LocalDate.now(clock);
        Optional<ToolCall> choice = useAi ? azure.select(userId, message, today, selected) : Optional.empty();
        String source = choice.isPresent() ? "azure" : "rules";
        ToolCall call = choice.orElseGet(() -> RulesPlanner.plan(message, today, selected));
        if (call.name().equals("clarify")) {
            return hint(source, zh ? "请一次只说一笔日元收支，例如「今天午餐 850 日元」，也可以问「本月收支如何？」"
                    : "「今日のランチ 850円」のように、1件ずつ金額を数字で教えてください。「今月の収支は？」も聞けます。");
        }
        List<AccountsVo> mine = accounts.listAccounts(userId);
        if (mine.isEmpty() || mine.stream().anyMatch(account -> !"JPY".equals(account.getCurrency()))) {
            return hint(source, zh ? "助手仅支持日元账本，请检查账户和币种。" : "円建ての口座がある家計簿に対応しています。通貨をご確認ください。");
        }
        if (call.name().equals("prepare_transaction")) {
            return propose(userId, call.entry(), mine, source, zh);
        }
        return new AgentReply("report", source, call.name(), report(userId, call, zh), null);
    }

    private AgentReply propose(Long userId, ToolCall.Entry entry, List<AccountsVo> mine, String source, boolean zh) {
        List<AccountsVo> matched = mine.stream().filter(a -> entry.accountType().equals(a.getType())).toList();
        List<CategoriesVo> options = categories.listCategories(userId, entry.type());
        CategoriesVo category = options.stream().filter(c -> entry.category().equals(c.getName())).findFirst().orElse(null);
        if (category == null && "INCOME".equals(entry.type())) {
            // The original MySQL seed predates the web UI and uses different labels for income.
            String legacy = entry.category().equals("給与") ? "給料" : "その他収入";
            category = options.stream().filter(c -> legacy.equals(c.getName())).findFirst().orElse(null);
        }
        if (matched.size() != 1 || category == null) {
            return hint(source, zh ? "无法唯一确定账户或分类，请改用手动记账。" : "口座またはカテゴリを特定できません。手入力で選択してください。");
        }
        AccountsVo account = matched.get(0);
        AgentReply.Draft draft = new AgentReply.Draft(UUID.randomUUID(), entry.type(), entry.amount(), entry.date(),
                account.getId(), account.getName(), category.getId(), category.getName(), entry.description());
        drafts.save(userId, draft);
        return new AgentReply("draft", source, "prepare_transaction", zh ? "请确认这笔收支。确认前不会入账。"
                : "こちらの内容で記録しますか？", draft);
    }

    private AgentReply hint(String source, String message) {
        return new AgentReply("clarify", source, "clarify", message, null);
    }

    private String report(Long userId, ToolCall call, boolean zh) {
        if (call.name().equals("account_balances")) {
            return statistics.getAccountBalances(userId).stream()
                    .map(a -> a.getAccountName() + "  " + yen(a.getCurrentBalance()))
                    .collect(Collectors.joining("\n", zh ? "当前账户余额\n" : "現在の口座残高\n", ""));
        }
        YearMonth month = call.month();
        int y = month.getYear();
        int m = month.getMonthValue();
        String title = y + "年" + m + "月";
        switch (call.name()) {
            case "monthly_summary" -> {
                MonthlySummaryVo totals = statistics.getMonthlySummary(userId, y, m);
                return title + (zh ? "收支\n收入  " : "の収支\n収入  ") + yen(totals.getTotalIncome())
                        + "\n支出  " + yen(totals.getTotalExpense())
                        + (zh ? "\n结余  " : "\n差引  ") + yen(totals.getBalance());
            }
            case "category_spending" -> {
                String items = statistics.getCategoryExpenseSummary(userId, y, m).stream()
                        .map(c -> c.getCategoryName() + "  " + yen(c.getTotalAmount())).collect(Collectors.joining("\n"));
                return title + (zh ? "分类支出\n" : "の支出内訳\n")
                        + (items.isBlank() ? (zh ? "暂无支出" : "支出はありません") : items);
            }
            case "budget_status" -> {
                String items = statistics.getBudgetUsages(userId, month.toString()).stream()
                        .map(b -> b.getCategoryName() + (zh ? "  已用 " : "  使用額 ") + yen(b.getUsedAmount())
                                + " / " + yen(b.getBudgetAmount()) + (zh ? "  剩余 " : "  残り ") + yen(b.getRemainingAmount()))
                        .collect(Collectors.joining("\n"));
                return title + (zh ? "预算\n" : "の予算\n")
                        + (items.isBlank() ? (zh ? "本月未设置预算" : "予算は未設定です") : items);
            }
            default -> throw new IllegalArgumentException("Unsupported report");
        }
    }

    private String yen(BigDecimal amount) {
        return "¥" + NumberFormat.getNumberInstance(Locale.JAPAN).format(amount);
    }

    // The only write path. The client provides an opaque draft ID, never replacement values.
    public Long confirm(Long userId, UUID id) {
        AgentReply.Draft draft = drafts.take(userId, id);
        AccountsVo account = accounts.getAccount(draft.accountId(), userId);
        CategoriesVo category = categories.getCategory(draft.categoryId(), userId);
        if (!account.getName().equals(draft.accountName()) || !"JPY".equals(account.getCurrency())
                || !category.getName().equals(draft.categoryName()) || !category.getType().equals(draft.type())) {
            throw new BusinessException(ErrorEnum.BUSINESS_ERROR, "账户或分类已改变，请重新生成草稿");
        }
        LedgerTransactionsCreateRequestDto input = new LedgerTransactionsCreateRequestDto();
        input.setAccountId(draft.accountId());
        input.setCategoryId(draft.categoryId());
        input.setAmount(BigDecimal.valueOf(draft.amount()));
        input.setType(draft.type());
        input.setTransactionDate(draft.transactionDate());
        input.setDescription(draft.description());
        return transactions.createTransaction(userId, input);
    }

    public void cancel(Long userId, UUID id) {
        drafts.take(userId, id);
    }
}
