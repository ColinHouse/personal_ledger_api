package com.wu;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.Map;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.transaction.annotation.Transactional;

// 需要 MySQL。手动运行 ./mvnw -Dtest=LedgerIsolationIT test，测试结束时回滚。
@SpringBootTest(properties = "jwt.secret=only-for-test-only-for-test-only-for-test")
@AutoConfigureMockMvc
@Transactional
class LedgerIsolationIT {

    private static final String LEDGER = "/api/ledger/";

    @Autowired
    private MockMvc mvc;

    @Autowired
    private ObjectMapper json;

    @Test
    void budgetIncludesOnlyThisMonthsExpensesAndStartsAtTheFullAmount() throws Exception {
        String user = registerAndLogin();
        long food = addFoodCategory(user);
        data(write(user, "budgets/add", Map.of("categoryId", food, "budgetMonth", "2026-05", "amount", 50000)));
        String report = "statistics/budget-usages?budgetMonth=2026-05";
        JsonNode unused = data(read(user, report));
        assertThat(unused.at("/0/usedAmount").decimalValue()).isEqualByComparingTo("0");
        assertThat(unused.at("/0/remainingAmount").decimalValue()).isEqualByComparingTo("50000");

        JsonNode wallet = data(write(user, "accounts/add", Map.of("name", "現金", "type", "CASH")));
        long id = wallet.get("id").asLong();
        data(addExpense(user, id, food, 850, "2026-05-01"));
        data(addExpense(user, id, food, 1200, "2026-05-31"));
        data(addExpense(user, id, food, 10000, "2026-06-01"));
        JsonNode used = data(read(user, report));
        assertThat(used.at("/0/usedAmount").decimalValue()).isEqualByComparingTo("2050");
        assertThat(used.at("/0/remainingAmount").decimalValue()).isEqualByComparingTo("47950");
    }

    @Test
    void twoUsersCannotShareEntriesOrTotalsByChangingIds() throws Exception {
        String alice = registerAndLogin();
        String bob = registerAndLogin();

        JsonNode wallet = data(write(alice, "accounts/add", Map.of("name", "現金", "type", "CASH")));
        long owner = wallet.get("userId").asLong();
        long account = wallet.get("id").asLong();

        // 即使 Bob 在 JSON 或 URL 中填了 Alice 的 userId，操作的仍然是 Bob 的账户。
        JsonNode other = data(write(bob, "accounts/add", Map.of("name", "現金", "type", "CASH", "userId", owner)));
        assertThat(other.get("userId").asLong()).isNotEqualTo(owner);
        JsonNode accounts = data(read(bob, "accounts/list?userId=" + owner));
        assertThat(accounts.size()).isEqualTo(1);
        assertThat(accounts.get(0).get("id")).isEqualTo(other.get("id"));

        long food = addFoodCategory(alice);
        long otherFood = addFoodCategory(bob);
        long entry = data(addExpense(alice, account, food, 550)).asLong();
        long otherAccount = other.get("id").asLong();
        data(addExpense(bob, otherAccount, otherFood, 1200));

        read(bob, "transactions/detail/" + entry).andExpect(status().isNotFound());
        write(bob, "transactions/update/" + entry, Map.of("amount", 1, "userId", owner))
                .andExpect(status().isNotFound());
        write(bob, "transactions/delete/" + entry + "?userId=" + owner, Map.of())
                .andExpect(status().isNotFound());
        addExpense(bob, account, otherFood, 1).andExpect(status().isNotFound());
        addExpense(bob, otherAccount, food, 1).andExpect(status().isNotFound());
        write(bob, "budgets/add", Map.of("categoryId", food, "budgetMonth", "2026-05", "amount", 5000))
                .andExpect(status().isNotFound());

        JsonNode page = data(read(bob, "transactions/list?userId=" + owner));
        assertThat(page.get("total").asInt()).isEqualTo(1);
        assertThat(page.at("/records/0/amount").decimalValue()).isEqualByComparingTo("1200");
        String summary = "statistics/monthly-summary?year=2026&month=5&userId=" + owner;
        assertThat(data(read(alice, summary)).get("totalExpense").decimalValue()).isEqualByComparingTo("550");
        assertThat(data(read(bob, summary)).get("totalExpense").decimalValue()).isEqualByComparingTo("1200");
    }

    private String registerAndLogin() throws Exception {
        Map<String, String> credentials = Map.of("username", UUID.randomUUID().toString(), "password", "test1234");
        String body = json.writeValueAsString(credentials);
        mvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isOk());
        JsonNode login = data(mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON).content(body)));
        return "Bearer " + login.get("token").asText();
    }

    private long addFoodCategory(String bearer) throws Exception {
        return data(write(bearer, "categories/add", Map.of("name", "食費", "type", "EXPENSE"))).get("id").asLong();
    }

    private ResultActions addExpense(String bearer, long account, long category, int amount) throws Exception {
        return addExpense(bearer, account, category, amount, "2026-05-02");
    }

    private ResultActions addExpense(String bearer, long account, long category, int amount, String date) throws Exception {
        return write(bearer, "transactions/add", Map.of(
                "accountId", account, "categoryId", category, "amount", amount,
                "type", "EXPENSE", "transactionDate", date));
    }

    private ResultActions read(String bearer, String path) throws Exception {
        return mvc.perform(get(LEDGER + path).header(HttpHeaders.AUTHORIZATION, bearer));
    }

    private ResultActions write(String bearer, String path, Map<String, Object> body) throws Exception {
        return mvc.perform(post(LEDGER + path).header(HttpHeaders.AUTHORIZATION, bearer)
                .contentType(MediaType.APPLICATION_JSON).content(json.writeValueAsBytes(body)));
    }

    private JsonNode data(ResultActions result) throws Exception {
        byte[] content = result.andExpect(status().isOk()).andReturn().getResponse().getContentAsByteArray();
        return json.readTree(content).get("data");
    }
}
