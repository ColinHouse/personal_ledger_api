package com.wu.agent;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.Clock;
import java.time.YearMonth;
import java.util.Map;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.core.env.Environment;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest(properties = {
        "jwt.secret=only-for-cloud-test-only-for-cloud-test",
        "spring.datasource.url=jdbc:h2:mem:agents;MODE=MySQL;DATABASE_TO_LOWER=TRUE;DB_CLOSE_DELAY=-1",
        "spring.datasource.password=only-for-this-in-memory-test",
        "ledger.ai.endpoint=",
        "ledger.ai.limit=0"
})
@ActiveProfiles("cloud")
@AutoConfigureMockMvc
@Transactional
class AgentFlowTest {
    @Autowired MockMvc mvc;
    @Autowired ObjectMapper json;
    @Autowired Clock clock;
    @Autowired JdbcTemplate jdbc;
    @Autowired Environment environment;

    @Test
    void guestBooksAreSeparateAndOnlyStoredValuesAreConfirmed() throws Exception {
        String alice = guest();
        String bob = guest();
        JsonNode draft = data(chat(alice, "ランチ 850円")).get("draft");
        assertThat(draft.path("amount").asLong()).isEqualTo(850);
        String id = draft.path("id").textValue();
        assertThat(data(chat(alice, "今月の収支")).get("message").asText()).contains("188,950");
        var approval = Map.of("draftId", id, "amount", 4000, "userId", 999);
        write(bob, "confirm", approval).andExpect(status().isNotFound());
        write(bob, "cancel", approval).andExpect(status().isNotFound());
        long transaction = data(write(alice, "confirm", approval)).asLong();
        write(alice, "confirm", approval).andExpect(status().isNotFound());
        String detail = "/api/ledger/transactions/detail/" + transaction;
        var row = data(mvc.perform(get(detail).header("Authorization", "Bearer " + alice)));
        assertThat(row.path("amount").asLong()).isEqualTo(850);
        mvc.perform(get(detail).header("Authorization", "Bearer " + bob)).andExpect(status().isNotFound());
        assertThat(data(chat(bob, "今月の収支")).path("message").asText()).contains("188,950");
        assertThat(data(chat(alice, "今月の予算")).path("message").asText()).contains("47,100");
        assertThat(data(chat(alice, "今月の内訳")).path("message").asText()).contains("2,900");
        assertThat(data(chat(alice, "口座残高")).path("message").asText()).contains("銀行", "現金");
    }

    @Test
    void replacedAndCancelledDraftsCannotBeUsedAndInvalidInputDoesNotWrite() throws Exception {
        String token = guest();
        String first = data(chat(token, "午饭 500 日元")).at("/draft/id").asText();
        String second = data(chat(token, "昨日のカフェ 360円")).at("/draft/id").asText();
        assertThat(first).isNotEmpty().isNotEqualTo(second);
        write(token, "confirm", Map.of("draftId", first)).andExpect(status().isNotFound());
        data(write(token, "cancel", Map.of("draftId", second)));
        write(token, "confirm", Map.of("draftId", second)).andExpect(status().isNotFound());
        assertThat(data(chat(token, "確認")).path("kind").asText()).isEqualTo("clarify");
        chat(token, "a".repeat(181)).andExpect(status().isBadRequest());
        write(token, "chat", Map.of("month", "2026-14", "locale", "ja", "message", "ランチ"))
                .andExpect(status().isBadRequest());
        assertThat(data(chat(token, "今月の収支")).path("message").asText()).contains("188,950");
        mvc.perform(post("/api/agent/chat")).andExpect(status().isUnauthorized());
        mvc.perform(get("/v3/api-docs")).andExpect(status().isNotFound());
        mvc.perform(post("/api/agent/chat").header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON).content("x".repeat(8193))).andExpect(status().isPayloadTooLarge());
    }

    @Test
    void durableBudgetIsSharedAcrossInstancesAndDoesNotReset() {
        CallBudget budget = new CallBudget(7, jdbc, environment, clock);
        for (int n = 0; n < 6; n++) {
            assertThat(budget.reserve(1L)).isTrue();
        }
        assertThat(budget.reserve(1L)).isFalse();
        CallBudget reloaded = new CallBudget(7, jdbc, environment, clock);
        assertThat(reloaded.reserve(2L)).isTrue();
        assertThat(reloaded.reserve(3L)).isFalse();
    }

    @Test
    void nextGuestPurgesOnlyExpiredSandboxes() throws Exception {
        var user = Map.of("username", "registered-" + UUID.randomUUID(), "password", "sample-user-pass",
                "initializeLedger", true);
        data(mvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON)
                .content(json.writeValueAsString(user))));
        guest();
        jdbc.update("UPDATE users SET create_time = '2020-01-01 00:00:00'");
        guest();
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM users", Integer.class)).isEqualTo(2);
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM accounts", Integer.class)).isEqualTo(4);
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM ledger_transactions", Integer.class)).isEqualTo(4);
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM monthly_budgets", Integer.class)).isEqualTo(1);
        String token = data(mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                .content(json.writeValueAsString(user)))).path("token").asText();
        assertThat(data(chat(token, "ランチ 100円")).path("kind").asText()).isEqualTo("draft");
        assertThat(data(chat(token, "今月の内訳")).path("message").asText()).contains("ありません");
    }

    private String guest() throws Exception {
        return data(mvc.perform(post("/api/auth/demo"))).path("token").asText();
    }

    private ResultActions chat(String token, String message) throws Exception {
        return write(token, "chat", Map.of("message", message, "locale", "ja",
                "month", YearMonth.now(clock).toString(), "useAi", true));
    }

    private ResultActions write(String token, String action, Object body) throws Exception {
        return mvc.perform(post("/api/agent/" + action).header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON).content(json.writeValueAsBytes(body)));
    }

    private JsonNode data(ResultActions result) throws Exception {
        byte[] body = result.andExpect(status().isOk()).andReturn().getResponse().getContentAsByteArray();
        return json.readTree(body).path("data");
    }
}
