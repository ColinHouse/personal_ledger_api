package com.wu.agent;

import static org.assertj.core.api.Assertions.assertThat;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import org.junit.jupiter.api.Test;

class LedgerDatesTest {
    private final LocalDate today = LocalDate.of(2026, 1, 1);
    private final YearMonth selected = YearMonth.of(2025, 3);

    @Test
    void newYearAndLeapDayAreCalendarOperations() {
        assertThat(LedgerDates.transactionDate("今日のランチ、850円", today)).isEqualTo(today);
        assertThat(LedgerDates.transactionDate("昨天的午饭 850", today)).isEqualTo(LocalDate.of(2025,12,31));
        assertThat(LedgerDates.transactionDate("一昨日の電車 600円", today)).isEqualTo(LocalDate.of(2025,12,30));
        assertThat(LedgerDates.transactionDate("2024年2月29日 食費 300円", today)).isEqualTo(LocalDate.of(2024,2,29));
        assertThat(LedgerDates.reportingMonth("上个月的预算", today, selected)).isEqualTo(YearMonth.of(2025,12));
        assertThat(LedgerDates.reportingMonth("2月の収支", today, selected)).isEqualTo(YearMonth.of(2025,2));
        assertThat(LedgerDates.reportingMonth("预算", today, selected)).isEqualTo(selected);
        assertThat(LedgerDates.reportingMonth("2025年13月の収支", today, selected)).isNull();
    }

    @Test
    void modelCannotSupplyADateAndNeitherPlannerAcceptsAnInvalidDateOrCurrency() {
        var args = new ObjectMapper().createObjectNode().put("type","EXPENSE").put("amount",850)
                .put("description","昼食").put("category","食費").put("account","CASH");
        var message = "2025-12-21 ランチ 850円";
        var model = ToolCall.parse("prepare_transaction", args, message, today, selected);
        var rules = RulesPlanner.plan(message, today, selected);
        assertThat(model.entry().date()).isEqualTo(LocalDate.of(2025,12,21));
        assertThat(rules.entry().date()).isEqualTo(model.entry().date());
        for (String bad : List.of("2025/02/29 ランチ 850円", "2027-02-01 ランチ 850円",
                "ランチ 850ドル", "ランチ 850円 コーヒー 120円", "午饭 850 元", "昨天明天午饭850日元")) {
            assertThat(ToolCall.parse("prepare_transaction", args, bad, today, selected)).as(bad).isEqualTo(ToolCall.clarify());
            assertThat(RulesPlanner.plan(bad, today, selected)).as(bad).isEqualTo(ToolCall.clarify());
        }
        args.put("date","2025-12-31");
        assertThat(ToolCall.parse("prepare_transaction", args, message, today, selected)).isEqualTo(ToolCall.clarify());
    }
}
