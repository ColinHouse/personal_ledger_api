package com.wu.agent;

import java.time.DateTimeException;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Only the original utterance and the server's Tokyo clock determine dates. */
final class LedgerDates {
    private static final Pattern DATE = Pattern.compile(
            "(?<!\\d)(?:(\\d{4})[-/年])?(\\d{1,2})[-/月](\\d{1,2})(?!\\d)日?");
    private static final Pattern MONTH = Pattern.compile(
            "(?<!\\d)(?:(\\d{4})[-/年](\\d{1,2})(?!\\d)月?|(\\d{1,2})月)");
    private static final Pattern RELATIVE = Pattern.compile("一昨日|おととい|前天|昨日|きのう|昨天|今日|きょう|今天");

    private LedgerDates() {}

    static YearMonth reportingMonth(String text, LocalDate today, YearMonth selected) {
        YearMonth current = YearMonth.from(today);
        Matcher explicit = MONTH.matcher(text);
        if (explicit.find()) {
            try {
                int year = explicit.group(1) == null ? selected.getYear() : Integer.parseInt(explicit.group(1));
                int month = Integer.parseInt(explicit.group(2) == null ? explicit.group(3) : explicit.group(2));
                if (year < 1900 || year > 2100 || explicit.find()) return null;
                return YearMonth.of(year, month);
            } catch (DateTimeException invalid) {
                return null;
            }
        }
        if (text.matches(".*(先々月|上上个月).*")) return current.minusMonths(2);
        if (text.matches(".*(先月|上月|上个月).*")) return current.minusMonths(1);
        if (text.matches(".*(来月|下个月|下月).*")) return current.plusMonths(1);
        if (text.matches(".*(今月|本月|这个月).*")) return current;
        return selected;
    }

    static LocalDate transactionDate(String text, LocalDate today) {
        Matcher explicit = DATE.matcher(text);
        Matcher relative = RELATIVE.matcher(text);
        if (text.matches(".*(明日|明天|先週|上周|昨年|去年|来週|予定|先月|上月|上个月|来月|下月|下个月|日前|天前).*")) {
            return null;
        }
        if (explicit.find()) {
            try {
                int year = explicit.group(1) == null ? today.getYear() : Integer.parseInt(explicit.group(1));
                int month = Integer.parseInt(explicit.group(2));
                int day = Integer.parseInt(explicit.group(3));
                if (explicit.find() || relative.find()) return null;
                return LocalDate.of(year, month, day);
            } catch (DateTimeException invalid) {
                return null;
            }
        }
        if (MONTH.matcher(text).find()) return null;
        if (!relative.find()) return today;
        String word = relative.group();
        if (relative.find()) return null;
        return switch (word) {
            case "昨日", "きのう", "昨天" -> today.minusDays(1);
            case "一昨日", "おととい", "前天" -> today.minusDays(2);
            default -> today;
        };
    }

    static String withoutDate(String text) {
        return DATE.matcher(text).replaceAll(" ");
    }

    static String withoutMonth(String text) {
        return MONTH.matcher(text).replaceAll(" ");
    }
}
