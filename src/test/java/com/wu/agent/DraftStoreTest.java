package com.wu.agent;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.wu.exception.BusinessException;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class DraftStoreTest {
    @Test
    void draftExpiresAtTenMinutesAndIsNotExtendedByAForeignRequest() {
        Clock clock = mock(Clock.class);
        Instant start = Instant.parse("2026-12-30T00:00:00Z");
        when(clock.instant()).thenReturn(start);
        DraftStore store = new DraftStore(clock);
        var draft = new AgentReply.Draft(UUID.randomUUID(), "EXPENSE", 850, LocalDate.of(2026,12,30),
                1L, "現金", 3L, "食費", "ランチ");
        store.save(11L, draft);
        store.save(12L, draft);
        when(clock.instant()).thenReturn(start.plusSeconds(599));
        assertThatThrownBy(() -> store.take(13L, draft.id())).isInstanceOf(BusinessException.class);
        assertThat(store.take(11L, draft.id())).isEqualTo(draft);
        when(clock.instant()).thenReturn(start.plusSeconds(600));
        assertThatThrownBy(() -> store.take(12L, draft.id())).isInstanceOf(BusinessException.class);
    }
}
