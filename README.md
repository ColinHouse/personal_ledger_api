# Personal Ledger API

Personal Ledger API は、個人の収入・支出を管理するためのシンプルなバックエンド API です。  
口座、カテゴリ、取引記録、月別予算を管理し、月ごとの収支や予算使用状況を確認できます。

このプロジェクトは、Spring Boot と MyBatis Plus を使って、基本的な CRUD、条件検索、集計 SQL、例外処理、Swagger API ドキュメントを学ぶために作成しました。

## 技術スタック

| 分類 | 使用技術 |
| --- | --- |
| 言語 | Java 17 |
| フレームワーク | Spring Boot 3 |
| ORM | MyBatis Plus |
| データベース | MySQL |
| バリデーション | Spring Validation |
| API ドキュメント | springdoc-openapi / Swagger UI |
| ビルド | Maven |
| コンテナ | Docker / Docker Compose |

## 表設計

主なテーブルは以下の通りです。

| テーブル名 | 役割 |
| --- | --- |
| users | ユーザー情報を管理します。現在はログイン機能なしで、userId をリクエストで渡します。 |
| accounts | 現金、銀行口座、クレジットカード、電子マネーなどの口座を管理します。 |
| categories | 収入・支出のカテゴリを管理します。例：給料、食費、交通費など。 |
| ledger_transactions | 実際の収入・支出の記録を管理します。 |
| monthly_budgets | 月ごとのカテゴリ別予算を管理します。 |

主な関係は以下です。

- 1人のユーザーは複数の口座を持てます。
- 1人のユーザーは複数のカテゴリを持てます。
- 1件の取引は、1つの口座と1つのカテゴリに紐づきます。
- 予算は、支出カテゴリに対して月単位で設定します。
- 削除は `is_delete = 1` にする論理削除です。ただし、予算だけは物理削除します。

## 起動方法

### 1. パスワードを設定する

DB のパスワードはリポジトリに含めず、`.env` ファイルから読み込みます。

```bash
cp .env.example .env
```

`.env` を開いて、`MYSQL_ROOT_PASSWORD` と `MYSQL_PASSWORD` に好きな値を設定してください。  
ローカルのポート 3307 が使用中の場合は、`MYSQL_PORT` も変更してください。

### 2. 起動する

アプリと MySQL をまとめて起動する場合：

```bash
docker compose up -d --build
```

MySQL だけを Docker で起動し、アプリはローカルで動かす場合：

```bash
docker compose up -d mysql
./mvnw spring-boot:run
```

どちらの場合も、API は以下でアクセスできます。

```text
http://localhost:9091
```

初回起動時に `userId=1` のデモ用データが登録されるので、Swagger UI からすぐに試せます。

### DB の接続情報

| 項目 | 値 |
| --- | --- |
| Host | localhost（自分の PC からのみ接続可能） |
| Port | 3307（`.env` の `MYSQL_PORT`） |
| Database | cash_management |
| User | ledger_app（cash_management だけ操作できるアプリ専用ユーザー） |

## API リスト

### 口座管理

| 機能 | Method | URL |
| --- | --- | --- |
| 口座一覧 | GET | `/api/ledger/accounts/list?userId=1` |
| 口座詳細 | GET | `/api/ledger/accounts/detail/{id}?userId=1` |
| 口座登録 | POST | `/api/ledger/accounts/add` |
| 口座更新 | POST | `/api/ledger/accounts/update/{id}` |
| 口座削除 | POST | `/api/ledger/accounts/delete/{id}?userId=1` |

### カテゴリ管理

| 機能 | Method | URL |
| --- | --- | --- |
| カテゴリ一覧 | GET | `/api/ledger/categories/list?userId=1` |
| 種別で検索 | GET | `/api/ledger/categories/list?userId=1&type=EXPENSE` |
| カテゴリ詳細 | GET | `/api/ledger/categories/detail/{id}?userId=1` |
| カテゴリ登録 | POST | `/api/ledger/categories/add` |
| カテゴリ更新 | POST | `/api/ledger/categories/update/{id}` |
| カテゴリ削除 | POST | `/api/ledger/categories/delete/{id}?userId=1` |

### 収支流水管理

| 機能 | Method | URL |
| --- | --- | --- |
| 取引一覧・条件検索 | GET | `/api/ledger/transactions/list?userId=1&pageNum=1&pageSize=10` |
| キーワード検索 | GET | `/api/ledger/transactions/list?userId=1&keyword=ランチ` |
| 取引詳細 | GET | `/api/ledger/transactions/detail/{id}?userId=1` |
| 取引登録 | POST | `/api/ledger/transactions/add` |
| 取引更新 | POST | `/api/ledger/transactions/update/{id}` |
| 取引削除 | POST | `/api/ledger/transactions/delete/{id}?userId=1` |

### 月別予算管理

| 機能 | Method | URL |
| --- | --- | --- |
| 予算一覧 | GET | `/api/ledger/budgets/list?userId=1&budgetMonth=2026-05` |
| 予算詳細 | GET | `/api/ledger/budgets/detail/{id}?userId=1` |
| 予算登録 | POST | `/api/ledger/budgets/add` |
| 予算更新 | POST | `/api/ledger/budgets/update/{id}` |
| 予算削除 | POST | `/api/ledger/budgets/delete/{id}?userId=1` |

### 統計

| 機能 | Method | URL |
| --- | --- | --- |
| 月別収支サマリー | GET | `/api/ledger/statistics/monthly-summary?userId=1&year=2026&month=5` |
| カテゴリ別支出サマリー | GET | `/api/ledger/statistics/category-expenses?userId=1&year=2026&month=5` |
| 口座残高一覧 | GET | `/api/ledger/statistics/account-balances?userId=1` |
| 予算使用状況 | GET | `/api/ledger/statistics/budget-usages?userId=1&budgetMonth=2026-05` |

## Swagger アクセス先

```text
http://localhost:9091/swagger-ui.html
```

もし上の URL で開けない場合は、以下も確認します。

```text
http://localhost:9091/swagger-ui/index.html
```

OpenAPI JSON：

```text
http://localhost:9091/v3/api-docs
```

## 主要機能スクリーンショット

| 画面            | 画像例                            |
|---------------|--------------------------------|
| Swagger UI    | `images/swagger-ui.png`        |
| 口座管理 API      | `images/accounts-list.png`     |
| 収支記録管理 API    | `images/transactions-list.png` |
| 統計レポート        | `images/monthly-summary.png`   |
| 月次予算管理とカテゴリ管理 | `images/budget-usages.png`     |

例：

```markdown
![Swagger UI](images/swagger-ui.png)
```

## 工夫した点

- Controller、Service、Mapper、DTO、VO に分けて、役割を分かりやすくしました。
- すべてのレスポンスを `AjaxResult` で統一しました。
- Service 層で業務チェックを行い、エラー時は `BusinessException` を投げるようにしました。
- `GlobalExceptionHandler` を使って、エラー応答の形式を統一しました。HTTP ステータスも内容に合わせて返します（例：存在しない場合は 404、重複は 409）。
- 削除は `is_delete` を使った論理削除にしました。ただし、予算は履歴を残す必要のない設定データなので物理削除にしています。
- 取引一覧では、日付、タイプ、口座、カテゴリ、キーワードで検索できるようにしました。
- 統計機能では、MySQL の集計 SQL を使って月別収支、カテゴリ別支出、口座残高、予算使用状況を取得しています。
- Swagger UI を追加して、ブラウザから API を確認・実行できるようにしました。
- Docker を使って MySQL を簡単に起動できるようにしました。
- DB のパスワードは `.env` で管理し、アプリは root ではなく専用ユーザーで接続するようにしました。

## 今後の改善点

- ログイン機能を追加し、リクエストで `userId` を渡さなくてもよい形にしたいです。
- JWT などを使って、ユーザーごとの認証・認可を実装したいです。
- フロントエンドを追加して、ブラウザから家計簿を操作できるようにしたいです。
- テストコードを増やして、Service 層の業務チェックをより安全にしたいです。
- データ量が増えた場合に備えて、検索条件に合わせたインデックスを見直したいです。
- 画像アップロードやレシート管理など、より実用的な機能も追加したいです。
- 現在は小規模な学習用 API のため Redis は使っていませんが、将来キャッシュやランキングのような機能が必要になった場合は検討します。
