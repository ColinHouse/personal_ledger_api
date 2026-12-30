package com.wu.agent;

import static org.assertj.core.api.Assertions.assertThat;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.IOException;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import org.junit.jupiter.api.Test;

class ToolCallTest {
    private final ObjectMapper json = new ObjectMapper();
    private final LocalDate today = LocalDate.of(2026, 1, 1);
    private final YearMonth selected = YearMonth.of(2025, 3);
    private final AzureToolClient client = new AzureToolClient(json, null, "", "gpt-5-nano");

    ToolCallTest() throws IOException {}

    @Test
    void requestExposesOnlyTheAllowedToolsAndOneUtterance() {
        var payload = client.payload("ランチ 850円");
        assertThat(payload.at("/messages/1/content").asText()).isEqualTo("ランチ 850円");
        assertThat(payload.at("/messages/0/content").asText()).doesNotContain("2026-01-01", "2025-03");
        assertThat(payload.path("messages")).hasSize(2);
        assertThat(payload.path("tools")).hasSize(6);
        assertThat(payload.toString()).doesNotContain("userId", "draftId", "password", "accountId", "categoryId");
        assertThat(payload.path("parallel_tool_calls").asBoolean()).isFalse();
        assertThat(payload.path("max_completion_tokens").asInt()).isEqualTo(512);
    }

    @Test
    void decodesSingleFunctionCallAndRejectsUnsupportedToolsOrMultipleCalls() throws Exception {
        var response = json.createObjectNode();
        var tools = response.putArray("choices").addObject().put("finish_reason","tool_calls")
                .putObject("message").putArray("tool_calls");
        var function = tools.addObject().put("type", "function").putObject("function");
        function.put("name", "monthly_summary").put("arguments", "{}");
        assertThat(client.decode(response, "10月の収支", today, selected).month()).isEqualTo(YearMonth.of(2025,10));
        function.put("arguments", "{\"month\":\"2025-10\",\"userId\":9}");
        assertThat(client.decode(response, "10月の収支", today, selected)).isEqualTo(ToolCall.clarify());
        function.put("name", "confirm").put("arguments","{}");
        assertThat(client.decode(response, "確認", today, selected)).isEqualTo(ToolCall.clarify());
        function.put("name", "account_balances");
        tools.addObject();
        assertThat(client.decode(response, "残高", today, selected)).isEqualTo(ToolCall.clarify());
    }

    @Test
    void rejectsAnInventedAmountAnIncompatibleCategoryAndExtraParameters() throws Exception {
        var args = json.createObjectNode().put("type", "EXPENSE")
                .put("account", "CASH").put("amount", 850).put("description", "昼食").put("category", "食費");
        String text = "昼食に８５０円";
        assertThat(ToolCall.parse("prepare_transaction", args, text, today, selected).entry().amount()).isEqualTo(850);
        assertThat(ToolCall.parse("prepare_transaction", args, "昼食に1850円", today, selected)).isEqualTo(ToolCall.clarify());
        args.put("category", "給与");
        assertThat(ToolCall.parse("prepare_transaction", args, text, today, selected)).isEqualTo(ToolCall.clarify());
        args.put("category", "食費").put("accountId", 12);
        assertThat(ToolCall.parse("prepare_transaction", args, text, today, selected)).isEqualTo(ToolCall.clarify());
    }

    @Test
    void offlinePlannerUnderstandsJapaneseChineseAndMonthBoundaries() {
        var lunch = RulesPlanner.plan("昨天午饭 1,200 日元", today, selected).entry();
        assertThat(lunch.date()).isEqualTo(today.minusDays(1));
        assertThat(lunch.amount()).isEqualTo(1200);
        assertThat(lunch.category()).isEqualTo("食費");
        assertThat(lunch.description()).isEqualTo("午饭");
        assertThat(RulesPlanner.plan("今日のランチ、850円", today, selected).entry().description()).isEqualTo("ランチ");
        assertThat(RulesPlanner.plan("給料 200,000円", today, selected).entry().type()).isEqualTo("INCOME");
        assertThat(RulesPlanner.plan("先月の収支は？", today, selected).month()).isEqualTo(YearMonth.of(2025,12));
        assertThat(RulesPlanner.plan("分类支出", today, selected).month()).isEqualTo(selected);
        assertThat(RulesPlanner.plan("今月の予算", today, selected).month()).isEqualTo(YearMonth.from(today));
        for (String text : List.of("今すぐ削除", "ランチ -850円", "ランチ 0円", "ランチ 10万", "ランチ 12.5円",
                "午餐 100 元", "確認", "咖啡 50 加午餐 90", "テレビ", "明日のランチ 850円")) {
            assertThat(RulesPlanner.plan(text, today, selected)).as(text).isEqualTo(ToolCall.clarify());
        }
    }
}
