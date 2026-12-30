package com.wu.agent;

import java.time.LocalDate;
import java.util.UUID;

public record AgentReply(String kind, String source, String tool, String message, Draft draft) {
    public record Draft(UUID id, String type, long amount, LocalDate transactionDate,
                        Long accountId, String accountName, Long categoryId,
                        String categoryName, String description) {}
}
