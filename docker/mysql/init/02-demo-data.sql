-- デモ用データ。MySQL の初回起動時に一度だけ実行されます。
-- ID は README・Swagger・test-api.http の例（userId=1, accountId=1, categoryId=3）に合わせています。
SET NAMES utf8mb4;

-- パスワードは demo1234（BCrypt でハッシュ化した値を保存）
INSERT INTO users (id, username, password_hash, display_name) VALUES
    (1, 'demo', '$2a$10$PQzdG9jhf9t1lizjAHh2quxWsae9hFlOVfL3vTriNyjexobDCo0ja', 'デモユーザー');

INSERT INTO accounts (id, user_id, name, type, initial_balance) VALUES
    (1, 1, '現金', 'CASH', 10000),
    (2, 1, '銀行口座', 'BANK', 200000),
    (3, 1, 'PayPay', 'E_WALLET', 3000);

INSERT INTO categories (id, user_id, name, type, sort_order) VALUES
    (1, 1, '給料', 'INCOME', 1),
    (2, 1, 'その他収入', 'INCOME', 2),
    (3, 1, '食費', 'EXPENSE', 10),
    (4, 1, '交通費', 'EXPENSE', 20),
    (5, 1, '日用品', 'EXPENSE', 30);

INSERT INTO ledger_transactions (id, user_id, account_id, category_id, type, amount, transaction_date, description) VALUES
    (1, 1, 1, 3, 'EXPENSE', 850, '2026-05-02', '昼食'),
    (2, 1, 3, 3, 'EXPENSE', 1200, '2026-05-10', 'スーパー'),
    (3, 1, 2, 4, 'EXPENSE', 9000, '2026-05-12', '定期券'),
    (4, 1, 2, 1, 'INCOME', 200000, '2026-05-25', '5月分の給料');

INSERT INTO monthly_budgets (id, user_id, category_id, budget_month, amount) VALUES
    (1, 1, 3, '2026-05', 50000);
