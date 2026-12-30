package com.wu.agent;

import com.wu.exception.BusinessException;
import com.wu.util.ErrorEnum;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import org.springframework.stereotype.Component;

/** One pending draft per authenticated user. A restart discards drafts, never transactions. */
@Component
class DraftStore {
    private record Pending(AgentReply.Draft draft, Instant deadline) {}
    private final Map<Long, Pending> drafts = new HashMap<>();
    private final Clock clock;

    DraftStore(Clock clock) {
        this.clock = clock;
    }

    synchronized void save(Long userId, AgentReply.Draft draft) {
        Instant now = clock.instant();
        drafts.values().removeIf(item -> !now.isBefore(item.deadline()));
        drafts.put(userId, new Pending(draft, now.plus(Duration.ofMinutes(10))));
    }

    // Checking and removing in the same critical section prevents concurrent double confirmation.
    synchronized AgentReply.Draft take(Long userId, UUID draftId) {
        Pending pending = drafts.get(userId);
        if (pending == null || !pending.draft().id().equals(draftId) || !clock.instant().isBefore(pending.deadline())) {
            throw new BusinessException(ErrorEnum.NOT_FOUND, "草稿不存在、已处理或已过期");
        }
        drafts.remove(userId);
        return pending.draft();
    }
}
