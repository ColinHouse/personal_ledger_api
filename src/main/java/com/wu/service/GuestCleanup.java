package com.wu.service;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

/** On the next demo start, remove only generated, passwordless sandboxes after their JWT expires. */
@Component
@Profile("cloud")
@RequiredArgsConstructor
public class GuestCleanup {
    private final JdbcTemplate jdbc;
    private final Clock clock;

    public void removeExpired() {
        LocalDateTime cutoff = LocalDateTime.now(clock).minusHours(3);
        String expired = "SELECT id FROM users WHERE password_hash = '!guest' AND create_time < ?";
        for (String table : List.of("monthly_budgets", "ledger_transactions", "accounts", "categories")) {
            jdbc.update("DELETE FROM " + table + " WHERE user_id IN (" + expired + ")", cutoff);
        }
        jdbc.update("DELETE FROM users WHERE password_hash = '!guest' AND create_time < ?", cutoff);
    }
}
