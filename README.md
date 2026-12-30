# 日々帳（ひびちょう）・Personal Ledger API

「今日のランチ、850円」と入力すると、金額、日付、口座、カテゴリを確認してから記録できる家計簿です。日本語・中国語の Web 画面と、Java 17 / Spring Boot の API を一つの JAR にまとめました。

**[登録不要のデモを開く](https://hibicho-15d7d308.azurewebsites.net/?demo=1) ・ [通常のログイン画面](https://hibicho-15d7d308.azurewebsites.net/) ・ [検証結果](https://github.com/ColinHouse/personal_ledger_api/actions/workflows/ci.yml?query=branch%3Afeat%2Fledger-agent) ・ [Azure へのリリース](DEPLOY.md)**

1. 上のデモリンクから、4 件の明細が入ったサンプル家計簿を直接開けます。インストールやアカウント登録は不要です。無料プランのため初回の起動に時間がかかる場合があります。
2. 「今月の予算はあといくら？」を選択します。食費の予算 50,000 円に対し、使用額 2,050 円、残額 **47,950 円** です。
3. 「入力例を見る」からランチ 850 円の下書きを作ります。収支の差額はまだ 188,950 円です。「記録する」を押すと差額は 188,100 円、食費の残額は **47,100 円** になります。

回答の下の「処理の詳細」を開くと、選択されたツール名と記帳の有無を確認できます。

デモリンクを開くだけではモデルを呼び出しません。通常のログインとデモリンクのセッションを分けており、リンクにはトークンや利用者の情報を含めません。ブラウザでストレージが無効な場合は、再読み込み時に新しいサンプルが開きます。

公開環境は試用専用です。実際の家計データ、個人情報、他のサイトで使用中のパスワードは入力しないでください。デモのログインは 2 時間有効です。クラウドでは、作成から 3 時間以上経過したデモ用の帳簿を次回のデモ開始時に削除します。登録アカウントはこの自動削除の対象外です。

## 家計簿アシスタント

| 操作 | 例 | 処理 |
| --- | --- | --- |
| 月次収支 | 今月の収支は？ | 収入・支出・差額を集計 |
| カテゴリ別支出 | 支出の内訳を見せて | カテゴリごとの支出を集計 |
| 予算照会 | 今月の予算はあといくら？ | 設定済みの予算と残額を集計 |
| 口座残高 | 口座残高を教えて | 口座ごとの累積残高を計算 |
| 下書き | 今日のランチ、850円 | 内容を表示し、承認まで保存を保留 |
| 聞き返し | 金額がない、対象外の操作 | 書き込まず入力例を表示 |

- AI が有効な場合、[AzureToolClient](src/main/java/com/wu/agent/AzureToolClient.java) は 1 回の入力につき最大 1 回、Azure OpenAI の GPT-5 nano に[定義済みのツール](src/main/resources/agent/tools.json)を選ばせます。送信するのは入力文、固定の指示とツール定義です。JWT、既存の明細、会話履歴は送信しません。
- [ToolCall](src/main/java/com/wu/agent/ToolCall.java) で形式や金額を確認します。「今日」「先月」などの解釈は[Java 側](src/main/java/com/wu/agent/LedgerDates.java)で統一し、[LedgerAgent](src/main/java/com/wu/agent/LedgerAgent.java) が本人の口座とカテゴリに対応付けます。集計結果は Java が DB から取得します。DB 更新用のツールはモデルに公開していません。
- 下書きは利用者ごとに 1 件、最長 10 分間メモリに保持します。確認・取消時に本人と ID を照合し、同時に確認しても 1 回しか取り出せません。再起動や書き込み失敗で下書きは失われます。通信が途切れたら、再入力前に履歴を確認してください。
- デモでは AI を初期状態で有効にし、登録利用者は手動で選択します。接続障害・回数上限・未設定時は Java のルールを使い、回答の下に処理方法を表示します。ルールは限定的な語彙に対応し、複雑な日付や外貨換算には対応していません。
- 音声入力は対応ブラウザの音声認識を使用し、文字を入力欄に入れるだけです。ブラウザによっては音声が外部サービスで処理されます。送信前に認識結果を修正できます。画面とアシスタントの記帳は日本円単位です。

## 認証とデータの分離

- 登録時にパスワードを BCrypt でハッシュ化します。ログインすると、有効期間が 2 時間の JWT を発行します。
- 家計簿とアシスタントの API では Spring Security が署名と有効期限を検証します。`@CurrentUserId` で検証済みの JWT からユーザー ID を取得し、Service に渡します。
- 利用者が URL や JSON で `userId` を指定しても、操作対象のユーザーは変わりません。取引に紐づける口座・カテゴリや、月別予算のカテゴリも同じユーザーに属するか確認します。
- 未認証・期限切れは HTTP 401、他のユーザーの明細を指定した場合は、存在しない明細と同じ HTTP 404 を返します。

## 技術スタック

| 分類 | 使用技術 |
| --- | --- |
| 言語 | Java 17 |
| フレームワーク | Spring Boot 3 |
| データアクセス | MyBatis-Plus |
| 認証 | Spring Security / JWT |
| フロントエンド | Vue 3 / TypeScript / Vite |
| データベース | ローカル・CI は MySQL 8.4、クラウドデモは H2 ファイルモード |
| アシスタント | Azure OpenAI / Java HttpClient |
| 配信 | GitHub Actions / Azure App Service |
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
docker compose up -d --build --wait
```

[日々帳を開く](http://localhost:9091/) と、新しいサンプルを試せます。ローカルの既定はルール処理で、API キーは不要です。

JDK 17 と Node.js 22 で起動する場合は、代わりに次のコマンドを実行します。

```bash
docker compose up -d --wait mysql
npm --prefix frontend ci
npm --prefix frontend run build
./mvnw spring-boot:run
```

デモデータは新しい MySQL ボリュームを作成したときだけ登録されます。既存の DB に `users.password_hash` がない場合は、別の Compose プロジェクト名と未使用のポートで新規に起動してください。既存データを消す必要はありません。

### 3. Swagger UI で予算残額を確認する

1. [Swagger UI](http://localhost:9091/swagger-ui.html) を開き、`POST /api/auth/login` の **Try it out** を選びます。
2. ローカルデモ用の `{"username":"demo","password":"demo1234"}` を送信します。
3. 返ってきた `data.token` の値だけを、画面上部の **Authorize** に貼り付けます。引用符と `Bearer` は不要です。
4. `GET /api/ledger/statistics/budget-usages` で `budgetMonth` に `2026-05` を指定します。初期状態では食費の `usedAmount` が 2,050 円、`remainingAmount` が 47,950 円です。

HTTP クライアントからは `Authorization: Bearer <token>` を付けます。[IntelliJ 用のリクエスト例](src/test-api.http) では、ログイン後にトークンを自動で保存します。OpenAPI 仕様は [こちら](http://localhost:9091/v3/api-docs) から確認できます。

### 4. 自分専用のサンプルで下書きと承認を試す

1. ローカルの Swagger UI で `POST /api/auth/demo` を実行します。使い捨ての家計簿が作られます。上の手順で認証していた場合は **Authorize → Logout** して、今回の `data.token` で認証し直します。
2. `POST /api/agent/chat` の **Try it out → Execute** で表示例を送ります。`useAi: false` で Java のルールを使用するため、モデルの利用枠を消費しません。`data.draft.amount` が 850 であることを確認し、`data.draft.id` を控えます。
3. `POST /api/agent/confirm` の `draftId` にその ID を指定します。同じリクエストをもう一度送ると 404 になります。取り消したい場合は、承認する前に `POST /api/agent/cancel` に同じ ID を送ります。
4. `POST /api/agent/chat` の `message` を「今月の予算はあといくら？」に変えて送ります。承認した場合の食費の残りは 47,100 円、取り消した場合は 47,950 円です。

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
| デモ開始 | POST | `/api/auth/demo` |
| 空の家計簿を初期化 | POST | `/api/ledger/setup` |

### アシスタント

| 機能 | URL（POST） | JSON の例 |
| --- | --- | --- |
| 問い合わせ・下書き | `/api/agent/chat` | `{"message":"ランチ 850円","month":"2026-05","locale":"ja","useAi":false}` |
| 確認 | `/api/agent/confirm` | `{"draftId":"画面に返されたUUID"}` |
| 取消 | `/api/agent/cancel` | `{"draftId":"画面に返されたUUID"}` |

問い合わせは毎回独立しています。文中で月を指定しない照会では表示月、日付を指定しない記帳では東京の当日を用います。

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

### ブラウザと API の結合テスト

下記のテストは新しいサンプル帳簿やテスト用アカウントを作成します。専用の使い捨て環境で実行してください。Chrome と Node.js 22、上記の npm 依存関係が必要です。

```bash
node scripts/smoke.mjs http://127.0.0.1:9091
LEDGER_URL=http://127.0.0.1:9091 npm --prefix frontend run test:e2e
```

ブラウザテストではマイク入力を模擬します。実際のマイクや外部モデルを CI から呼び出すことはありません。

## 設計上の工夫

- 予算表を起点に取引を `LEFT JOIN` し、支出がない場合も予算全額を残額として返します。対象期間は月初以上・翌月初未満です。
- 取引が残っている口座やカテゴリの削除は HTTP 409 で拒否します。過去の取引履歴を保持するために論理削除を使い、再登録が必要な予算のみ物理削除します。
- 入力値とレスポンスを DTO・VO に分け、認証エラーを含めて `AjaxResult` 形式で返します。パスワードやそのハッシュはレスポンスに含めません。
