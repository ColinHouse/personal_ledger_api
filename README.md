# Personal Ledger API

Java 17 と Spring Boot で開発した家計簿の REST API です。口座、カテゴリ、取引、月別予算を管理し、月次収支やカテゴリごとの予算残額を確認できます。

たとえば、5 月の食費予算が 50,000 円で、850 円と 1,200 円の支出を記録した場合、残額は **47,950 円** です。初期データでこの例を [Swagger UI](http://localhost:9091/swagger-ui.html) から試せます。

## 認証とデータの分離

- 登録時にパスワードを BCrypt でハッシュ化します。ログインすると、有効期間が 2 時間の JWT を発行します。
- 家計簿の全 24 エンドポイントで Spring Security が署名と有効期限を検証します。`@CurrentUserId` で検証済みの JWT からユーザー ID を取得し、Service に渡します。
- 利用者が URL や JSON で `userId` を指定しても、操作対象のユーザーは変わりません。取引に紐づける口座・カテゴリや、月別予算のカテゴリも同じユーザーに属するか確認します。
- 未認証・期限切れは HTTP 401、他のユーザーの明細を指定した場合は、存在しない明細と同じ HTTP 404 を返します。

## 技術スタック

| 分類 | 使用技術 |
| --- | --- |
| 言語 | Java 17 |
| フレームワーク | Spring Boot 3 |
| データアクセス | MyBatis-Plus |
| 認証 | Spring Security / JWT |
| データベース | MySQL |
| バリデーション | Spring Validation |
| API ドキュメント | springdoc-openapi / Swagger UI |
| ビルド | Maven |
| コンテナ | Docker / Docker Compose |

## 表設計

主なテーブルは以下の通りです。

| テーブル名 | 役割 |
| --- | --- |
| users | ユーザー名とパスワードのハッシュを管理します。 |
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

DB のパスワードと JWT の署名鍵はリポジトリに含めず、`.env` ファイルから読み込みます。

```bash
cp .env.example .env
```

- `MYSQL_ROOT_PASSWORD` と `MYSQL_PASSWORD` には、それぞれ異なるパスワードを設定します。
- `JWT_SECRET` には、`openssl rand -hex 32` などで生成したランダムな文字列を設定します。
- ポートが使用中の場合は、`MYSQL_PORT`（既定値 3307）や `APP_PORT`（Compose での公開ポート、既定値 9091）を変更します。

### 2. 起動する

Docker Compose でアプリと MySQL をまとめて起動します。

```bash
docker compose up -d --build
```

アプリをローカルの JDK 17 で起動する場合は、代わりに次のコマンドを実行します。

```bash
docker compose up -d --wait mysql
./mvnw spring-boot:run
```

デモデータは新しい MySQL ボリュームを作成したときだけ登録されます。既存の DB に `users.password_hash` がない場合は、別の Compose プロジェクト名と未使用のポートで新規に起動してください。既存データを消す必要はありません。

### 3. Swagger UI で予算残額を確認する

1. [Swagger UI](http://localhost:9091/swagger-ui.html) を開き、`POST /api/auth/login` の **Try it out** を選びます。
2. ローカルデモ用の `{"username":"demo","password":"demo1234"}` を送信します。
3. 返ってきた `data.token` の値だけを、画面上部の **Authorize** に貼り付けます。引用符と `Bearer` は不要です。
4. `GET /api/ledger/statistics/budget-usages` で `budgetMonth` に `2026-05` を指定します。初期状態では食費の `usedAmount` が 2,050 円、`remainingAmount` が 47,950 円です。

HTTP クライアントからは `Authorization: Bearer <token>` を付けます。[IntelliJ 用のリクエスト例](src/test-api.http) では、ログイン後にトークンを自動で保存します。OpenAPI 仕様は [こちら](http://localhost:9091/v3/api-docs) から確認できます。

デモアカウントの認証情報は公開されています。Compose の接続先はローカルに限定しています。実際の家計データをデモに登録しないでください。

### DB の接続情報

| 項目 | 値 |
| --- | --- |
| Host | localhost（自分の PC からのみ接続可能） |
| Port | 3307（`.env` の `MYSQL_PORT`） |
| Database | cash_management |
| User | ledger_app（cash_management だけ操作できるアプリ専用ユーザー） |

## API リスト

### 認証

| 機能 | Method | URL |
| --- | --- | --- |
| ユーザー登録 | POST | `/api/auth/register` |
| ログイン | POST | `/api/auth/login` |

### 口座管理

| 機能 | Method | URL |
| --- | --- | --- |
| 口座一覧 | GET | `/api/ledger/accounts/list` |
| 口座詳細 | GET | `/api/ledger/accounts/detail/{id}` |
| 口座登録 | POST | `/api/ledger/accounts/add` |
| 口座更新 | POST | `/api/ledger/accounts/update/{id}` |
| 口座削除 | POST | `/api/ledger/accounts/delete/{id}` |

### カテゴリ管理

| 機能 | Method | URL |
| --- | --- | --- |
| カテゴリ一覧 | GET | `/api/ledger/categories/list` |
| 種別で検索 | GET | `/api/ledger/categories/list?type=EXPENSE` |
| カテゴリ詳細 | GET | `/api/ledger/categories/detail/{id}` |
| カテゴリ登録 | POST | `/api/ledger/categories/add` |
| カテゴリ更新 | POST | `/api/ledger/categories/update/{id}` |
| カテゴリ削除 | POST | `/api/ledger/categories/delete/{id}` |

### 取引管理

| 機能 | Method | URL |
| --- | --- | --- |
| 取引一覧・条件検索 | GET | `/api/ledger/transactions/list?pageNum=1&pageSize=10` |
| キーワード検索 | GET | `/api/ledger/transactions/list?keyword=昼食` |
| 取引詳細 | GET | `/api/ledger/transactions/detail/{id}` |
| 取引登録 | POST | `/api/ledger/transactions/add` |
| 取引更新 | POST | `/api/ledger/transactions/update/{id}` |
| 取引削除 | POST | `/api/ledger/transactions/delete/{id}` |

### 月別予算管理

| 機能 | Method | URL |
| --- | --- | --- |
| 予算一覧 | GET | `/api/ledger/budgets/list?budgetMonth=2026-05` |
| 予算詳細 | GET | `/api/ledger/budgets/detail/{id}` |
| 予算登録 | POST | `/api/ledger/budgets/add` |
| 予算更新 | POST | `/api/ledger/budgets/update/{id}` |
| 予算削除 | POST | `/api/ledger/budgets/delete/{id}` |

### 統計

| 機能 | Method | URL |
| --- | --- | --- |
| 月別収支サマリー | GET | `/api/ledger/statistics/monthly-summary?year=2026&month=5` |
| カテゴリ別支出サマリー | GET | `/api/ledger/statistics/category-expenses?year=2026&month=5` |
| 口座残高一覧 | GET | `/api/ledger/statistics/account-balances` |
| 予算使用状況 | GET | `/api/ledger/statistics/budget-usages?budgetMonth=2026-05` |

## テスト

JDK 17 で以下を実行します。通常のテストでは MySQL の起動は不要です。

```bash
./mvnw test
```

データ分離の結合テストでは、実際の MySQL と Spring Security を使用します。`.env` を設定してから実行してください。

```bash
docker compose up -d --wait mysql
./mvnw -Dtest=LedgerIsolationIT test
```

2 人のユーザーが同じ日に食費としてそれぞれ 550 円と 1,200 円を記録します。他人の明細の参照・更新・削除、別の利用者の口座やカテゴリの指定が拒否されること、ページ検索や月次集計が混在しないことを確認します。

予算のテストでは、支出がない場合に予算全額が残り、翌月の取引が今月の支出に含まれないことも確認します。テストデータはトランザクションのロールバックで破棄します。

## 設計上の工夫

- 予算表を起点に取引を `LEFT JOIN` し、支出がない場合も予算全額を残額として返します。対象期間は月初以上・翌月初未満です。
- 取引が残っている口座やカテゴリの削除は HTTP 409 で拒否します。過去の取引履歴を保持するために論理削除を使い、再登録が必要な予算のみ物理削除します。
- 入力値とレスポンスを DTO・VO に分け、認証エラーを含めて `AjaxResult` 形式で返します。パスワードやそのハッシュはレスポンスに含めません。
