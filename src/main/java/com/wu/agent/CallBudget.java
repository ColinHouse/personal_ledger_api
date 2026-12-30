package com.wu.agent;

import java.time.Clock;
import java.util.HashMap;
import java.util.Map;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.env.Environment;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

/** No automatic retries. A failed call also costs one slot. Single-instance demo. */
@Component
class CallBudget {
    private final int limit;
    private final JdbcTemplate jdbc;
    private final Clock clock;
    private final Map<Long, Integer> requests = new HashMap<>();
    private long minute;
    private int localCount;

    CallBudget(@Value("${ledger.ai.limit}") int limit, JdbcTemplate jdbc, Environment environment, Clock clock) {
        this.limit = Math.max(0, Math.min(180, limit));
        this.jdbc = environment.matchesProfiles("cloud") ? jdbc : null;
        this.clock = clock;
    }

    synchronized boolean reserve(Long userId) {
        long now = clock.millis() / 60_000;
        if (minute != now) {
            minute = now;
            requests.clear();
        }
        int count = requests.getOrDefault(userId, 0);
        if (limit == 0 || count >= 6) {
            return false;
        }
        if (jdbc != null) {
            // Autocommit BEFORE calling the provider. Never reset this row when booting.
            int changed = jdbc.update("UPDATE agent_meter SET calls = calls + 1 WHERE id = 1 AND calls < ?", limit);
            if (changed != 1) {
                return false;
            }
        } else if (localCount >= limit) {
            return false;
        }
        localCount++;
        requests.put(userId, count + 1);
        return true;
    }
}
