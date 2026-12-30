# 日々帳 API · Hibicho API

[日本語](README.md)　｜　[English](README.en.md)　｜　[Swagger UI](http://127.0.0.1:9091/swagger-ui.html)　｜　[OpenAPI JSON](http://127.0.0.1:9091/v3/api-docs)　｜　[IntelliJ HTTP](src/test-api.http)

Swagger UI はローカル環境で利用できます。`/api/health` と `/api/auth/*` 以外の下記の API には、`Authorization: Bearer <token>` が必要です。利用者の ID は検証済みの JWT から取得します。

Swagger UI is available locally. Every endpoint below except `/api/health` and `/api/auth/*` requires `Authorization: Bearer <token>`. The server reads the user ID from the verified JWT.

## 下書きから確認まで · Try a draft in Swagger UI

| | 日本語 | English |
| --- | --- | --- |
| 1 | `POST /api/auth/demo` を実行し、`data.token` の値だけを **Authorize** に貼り付けます。 | Execute `POST /api/auth/demo`. Paste only the value of `data.token` into **Authorize**, without quotes or the Bearer prefix. |
| 2 | `POST /api/agent/chat` に下記の JSON を送信し、`data.draft.id` を控えます。 | Send the JSON below to `POST /api/agent/chat`. Copy `data.draft.id`. |
| 3 | `POST /api/agent/confirm` に `{"draftId":"取得したUUID"}` を送ります。再送すると `404` です。 | Send `{"draftId":"<copied UUID>"}` to `POST /api/agent/confirm`. Repeating the request returns `404`. |
| 4 | `chat` の `message` を「今月の予算はあといくら？」に変更します。食費の残りは 47,100 円です。 | Change `message` to `今月の予算はあといくら？` and send it to `chat` again. The food budget has ¥47,100 left. |

```json
{
  "message": "今日のランチ、850円",
  "month": "2026-05",
  "locale": "ja",
  "useAi": false
}
```

`month` は画面の表示月です。日付のない記帳は東京の当日、月指定のない照会は表示月を使用します。「今月」は東京の現在の月です。`locale` は `ja` または `zh`、`useAi: false` は Java のルールを指定します。取消は確定する前に同じ ID を `/api/agent/cancel` へ送ります。

`month` is the selected month. An undated entry uses today's date in Tokyo. Reports default to the selected month unless the message specifies a month. `今月` means the current month in Tokyo. Use `ja` or `zh` for `locale`. Setting `useAi` to `false` uses Java rules. To cancel, send the same draft ID to `/api/agent/cancel` before confirming.

## 認証とアシスタント · Authentication and assistant

| Method | Path | 日本語 | English |
| --- | --- | --- | --- |
| GET | `/api/health` | 稼働状態とリビジョン | Health and build revision |
| POST | `/api/auth/register` | 新規登録 | Register |
| POST | `/api/auth/login` | ログイン | Sign in |
| POST | `/api/auth/demo` | サンプルを作成 | Start a guest session |
| POST | `/api/ledger/setup` | 空の家計簿に口座とカテゴリを作成 | Set up an empty ledger |
| POST | `/api/agent/chat` | 下書き・照会・聞き返し | Prepare a draft, report or clarification |
| POST | `/api/agent/confirm` | 本人の下書きを確定 | Confirm your draft |
| POST | `/api/agent/cancel` | 本人の下書きを破棄 | Discard your draft |

## 家計簿 · Ledger

### 口座 · Accounts

| Method | Path | 日本語 | English |
| --- | --- | --- | --- |
| GET | `/api/ledger/accounts/list` | 一覧 | List |
| GET | `/api/ledger/accounts/detail/{id}` | 詳細 | Details |
| POST | `/api/ledger/accounts/add` | 登録 | Create |
| POST | `/api/ledger/accounts/update/{id}` | 更新 | Update |
| POST | `/api/ledger/accounts/delete/{id}` | 削除 | Delete |

### カテゴリ · Categories

| Method | Path | 日本語 | English |
| --- | --- | --- | --- |
| GET | `/api/ledger/categories/list?type=EXPENSE` | 一覧 | List |
| GET | `/api/ledger/categories/detail/{id}` | 詳細 | Details |
| POST | `/api/ledger/categories/add` | 登録 | Create |
| POST | `/api/ledger/categories/update/{id}` | 更新 | Update |
| POST | `/api/ledger/categories/delete/{id}` | 削除 | Delete |

### 取引 · Transactions

| Method | Path | 日本語 | English |
| --- | --- | --- | --- |
| GET | `/api/ledger/transactions/list?pageNum=1&pageSize=10` | 一覧 | List |
| GET | `/api/ledger/transactions/detail/{id}` | 詳細 | Details |
| POST | `/api/ledger/transactions/add` | 登録 | Create |
| POST | `/api/ledger/transactions/update/{id}` | 更新 | Update |
| POST | `/api/ledger/transactions/delete/{id}` | 削除 | Delete |

### 月別予算 · Monthly budgets

| Method | Path | 日本語 | English |
| --- | --- | --- | --- |
| GET | `/api/ledger/budgets/list?budgetMonth=2026-05` | 一覧 | List |
| GET | `/api/ledger/budgets/detail/{id}` | 詳細 | Details |
| POST | `/api/ledger/budgets/add` | 登録 | Create |
| POST | `/api/ledger/budgets/update/{id}` | 更新 | Update |
| POST | `/api/ledger/budgets/delete/{id}` | 削除 | Delete |

## 集計 · Reports

| Method | Path | 日本語 | English |
| --- | --- | --- | --- |
| GET | `/api/ledger/statistics/monthly-summary?year=2026&month=5` | 月別収支 | Monthly income and expenses |
| GET | `/api/ledger/statistics/category-expenses?year=2026&month=5` | カテゴリ別支出 | Spending by category |
| GET | `/api/ledger/statistics/account-balances` | 口座残高 | Account balances |
| GET | `/api/ledger/statistics/budget-usages?budgetMonth=2026-05` | 予算の使用額と残額 | Budget spent and remaining |

## 補足 · Notes

- **検索 / Search** — `transactions/list` は `startDate`、`endDate`、`type`、`accountId`、`categoryId`、`keyword` で絞り込めます。Try `GET /api/ledger/transactions/list?keyword=ランチ` to search descriptions.
- **ローカルの固定データ / Local seed data** — 新しい MySQL ボリュームの初期データを試す場合は `POST /api/auth/login` に `{"username":"demo","password":"demo1234"}` を送ります。The local seed ledger uses May 2026. A fresh database returns ¥2,050 spent and ¥47,950 remaining for food. The hosted demo uses a separate guest ledger for the current month.
- **データ構造 / Schema** — [users, accounts, categories, ledger_transactions, monthly_budgets](docker/mysql/init/01-ledger-schema.sql)。取引は同じ利用者の口座とカテゴリに紐づきます。Each transaction belongs to a user and references that user's account and category. Monthly budgets are set per spending category.
- **削除 / Deletion** — 取引が残る口座やカテゴリの削除は `409` になります。Accounts and categories referenced by transactions cannot be removed. Transactions use soft deletion. Budgets are deleted physically so the same category and month can be reused.
- **検証 / Verification** — [データ分離のテスト / MySQL isolation tests](src/test/java/com/wu/LedgerIsolationIT.java) · [同時確定のテスト / Concurrent confirmations](scripts/smoke.mjs)
