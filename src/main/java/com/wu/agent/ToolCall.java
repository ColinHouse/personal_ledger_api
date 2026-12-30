package com.wu.agent;

import com.fasterxml.jackson.databind.JsonNode;
import java.text.Normalizer;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.Set;
import java.util.regex.Pattern;

/** Only business arguments can come from a planner. Identity always comes from Spring Security. */
record ToolCall(String name, YearMonth month, Entry entry) {
    static final Set<String> REPORTS = Set.of("monthly_summary", "category_spending", "budget_status");
    static final Set<String> EXPENSE = Set.of("食費", "交通費", "日用品", "家賃", "娯楽", "その他");
    static final Set<String> INCOME = Set.of("給与", "臨時収入");

    record Entry(long amount, String type, String category, String accountType,
                 String description, LocalDate date) {}

    static ToolCall clarify() {
        return new ToolCall("clarify", null, null);
    }

    static ToolCall parse(String name, JsonNode args, String message, LocalDate today) {
        if (!args.isObject()) {
            return clarify();
        }
        if (REPORTS.contains(name) && args.size() == 1) {
            YearMonth month = YearMonth.parse(args.path("month").asText());
            if (month.getYear() >= 1900 && month.getYear() <= 2100) {
                return new ToolCall(name, month, null);
            }
        }
        if (name.equals("account_balances") && args.isEmpty()) {
            return new ToolCall(name, null, null);
        }
        if (name.equals("prepare_transaction") && args.size() == 6 && args.path("amount").isIntegralNumber()
                && args.path("amount").canConvertToLong() && args.path("description").isTextual()) {
            Entry entry = new Entry(args.path("amount").longValue(), args.path("type").asText(),
                    args.path("category").asText(), args.path("account").asText(),
                    args.path("description").textValue().strip(), LocalDate.parse(args.path("date").asText()));
            return prepare(entry, message, today);
        }
        return clarify();
    }

    static ToolCall prepare(Entry e, String message, LocalDate today) {
        if (e.amount() < 1 || e.amount() > 999_999_999 || e.description().isBlank()
                || e.description().length() > 60 || e.description().chars().anyMatch(Character::isISOControl)
                || e.date().isAfter(today) || e.date().getYear() < 1900
                || !Set.of("CASH", "BANK").contains(e.accountType())) {
            return clarify();
        }
        boolean income = "INCOME".equals(e.type()) && INCOME.contains(e.category());
        boolean expense = "EXPENSE".equals(e.type()) && EXPENSE.contains(e.category());
        // Reject invented numbers. The UI must also display the exact amount before the user approves it.
        String normalized = normalize(message);
        Pattern stated = Pattern.compile("(?<![0-9.\\-])" + e.amount() + "(?![0-9.]|万|千|百|億)");
        if ((!income && !expense) || !stated.matcher(normalized).find()) {
            return clarify();
        }
        return new ToolCall("prepare_transaction", null, e);
    }

    static String normalize(String text) {
        return Normalizer.normalize(text, Normalizer.Form.NFKC)
                .replaceAll("(?<=\\d),(?=\\d{3}(?!\\d))", "");
    }
}
