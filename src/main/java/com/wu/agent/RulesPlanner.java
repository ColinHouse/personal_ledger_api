package com.wu.agent;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** A deliberately small offline vocabulary. Unsupported requests ask for clarification. */
final class RulesPlanner {
    private static final Pattern AMOUNT = Pattern.compile("[0-9]+");

    private RulesPlanner() {}

    static ToolCall plan(String message, LocalDate today, YearMonth selected) {
        String text = ToolCall.normalize(message);
        if (text.matches(".*(削除|消し|消す|変更|修正|振替|删除|删掉|修改|转账|預金移動|他人|SQL).*")) {
            return ToolCall.clarify();
        }
        YearMonth month = selected;
        if (text.matches(".*(今月|本月|这个月).*")) {
            month = YearMonth.from(today);
        } else if (text.matches(".*(先月|上月|上个月).*")) {
            month = YearMonth.from(today).minusMonths(1);
        }
        Matcher number = AMOUNT.matcher(text);
        if (!number.find()) {
            if (text.matches(".*(予算|预算).*")) {
                return new ToolCall("budget_status", month, null);
            }
            if (text.matches(".*(口座|残高|余额|账户).*")) {
                return new ToolCall("account_balances", null, null);
            }
            if (text.matches(".*(カテゴリ|内訳|分類|分类|明细|食費|餐饮).*")) {
                return new ToolCall("category_spending", month, null);
            }
            if (text.matches(".*(収支|收支|支出|收入|収入|使った|花了|结余|总结|月报|いくら).*")) {
                return new ToolCall("monthly_summary", month, null);
            }
            return ToolCall.clarify();
        }
        String digits = number.group();
        if (digits.length() > 9 || number.find() || text.matches(".*(月|明日|明天|先週|上周|予定|来週|\\?|いくら|多少|预算|予算|ドル|人民币|(?<!日)元|USD|\\$).*")) {
            return ToolCall.clarify();
        }
        boolean income = text.matches(".*(収入|收入|入金|給与|給料|工资|奖金|ボーナス).*");
        String category;
        if (income) {
            category = text.matches(".*(給与|給料|工资).*") ? "給与" : "臨時収入";
        } else if (text.matches(".*(ランチ|昼食|夕食|朝食|ご飯|弁当|カフェ|コーヒー|パン|食費|ラーメン|スーパー|饭|餐|咖啡|吃|买菜|奶茶).*")) {
            category = "食費";
        } else if (text.matches(".*(電車|電車代|バス|定期|タクシー|交通|地铁|打车|公交).*")) {
            category = "交通費";
        } else if (text.matches(".*(家賃|房租).*")) {
            category = "家賃";
        } else if (text.matches(".*(映画|电影|游戏|ゲーム|娯楽).*")) {
            category = "娯楽";
        } else if (text.matches(".*(日用品|洗剤|纸巾).*")) {
            category = "日用品";
        } else if (text.matches(".*(支出|使った|払った|花了|买了|记一笔|記録).*")) {
            category = "その他";
        } else {
            return ToolCall.clarify();
        }
        String account = text.contains("現金") || text.contains("现金") ? "CASH"
                : income || text.contains("銀行") || text.contains("银行") ? "BANK" : "CASH";
        LocalDate date = text.matches(".*(昨日|昨天).*") ? today.minusDays(1) : today;
        String label = text.replaceAll("(今日の?|今天|昨日の?|昨天|現金で|现金|支出|花了|记一笔|¥|[0-9]+\\s*(日元|円|块)?)", "")
                .replaceAll("(払った|使った|支払いました)$", "")
                .replaceAll("^[\\s、,。]+|[\\s、,。]+$", "");
        ToolCall.Entry entry = new ToolCall.Entry(Long.parseLong(digits), income ? "INCOME" : "EXPENSE",
                category, account, label.isBlank() ? category : label, date);
        return ToolCall.prepare(entry, message, today);
    }
}
