# 日々帳（ひびちょう） · Hibicho

**[デモを試す · Try the demo](https://hibicho-15d7d308.azurewebsites.net/?demo=1)**　｜　[English](README.en.md)　｜　[API 一覧](API.md)　｜　[テスト結果](https://github.com/ColinHouse/personal_ledger_api/actions/workflows/ci.yml?query=branch%3Amain)

日本語と中国語で使える家計簿です。「今日のランチ、850円」と入力すると、日付・金額・カテゴリ・口座が入った下書きができます。内容を確認して「記録する」を押したら、「今月の予算はあといくら？」と聞いてみてください。

Hibicho turns a note in Japanese or Chinese into a draft you can review. Confirm the entry, then ask how much is left in your food budget.

## 850 円のランチを記録する

登録は不要です。[デモ](https://hibicho-15d7d308.azurewebsites.net/?demo=1)を開くと、自分専用の家計簿に今月の明細が 4 件入っています。食費の予算は 50,000 円、すでに使った金額は 2,050 円です。

| 操作 | 確かめること |
| --- | --- |
| ① 「今日のランチ、850円」を選ぶ | 下書きのカテゴリは「食費」。明細はまだ **4 件** です。 |
| ② 「記録する」を押す | 明細が **5 件** になり、今月の収支は 188,950 円から 188,100 円に変わります。 |
| ③ 「入力例を見る」から「今月の予算はあといくら？」を選ぶ | 食費の残りは **47,100 円**。キャンセルした場合は 47,950 円のままです。 |

「処理の詳細」を開くと、どのツールを使ったか、Azure AI とローカルルールのどちらがツールを選んだかがわかります。スマートフォンでは「取引履歴」タブで明細を確認できます。

> **デモは 1 回につき 2 時間有効です。** 無料プランのため、初回の起動に時間がかかることがあります。サンプルデータでお試しください。実際の家計情報や個人情報の入力はお控えください。

## 記帳の仕組み

AI が「ランチ」を「交通費」に分類しても、金額とデータ形式の検証だけでは誤りに気づけません。そこで、アシスタントが作った下書きと、本人が確定した取引を分けています。

1. **処理を選ぶ。** AI が有効な場合は [AzureToolClient](src/main/java/com/wu/agent/AzureToolClient.java) が Azure OpenAI（GPT-5 nano）に[定義済みのツール](src/main/resources/agent/tools.json)から 1 つ選ぶよう依頼します。選択肢は下書き、月次収支、カテゴリ別支出、予算、口座残高、聞き返しの 6 つです。
2. **入力を照合する。** [ToolCall](src/main/java/com/wu/agent/ToolCall.java) が金額を原文と照合し、[LedgerDates](src/main/java/com/wu/agent/LedgerDates.java) が「今日」「先月」などの日付を解釈します。[LedgerAgent](src/main/java/com/wu/agent/LedgerAgent.java) が本人の口座とカテゴリを確認します。
3. **本人が確定する。** ブラウザは下書き ID だけを送ります。[DraftStore](src/main/java/com/wu/agent/DraftStore.java) は所有者と有効期限を確認して下書きを 1 回だけ取り出します。同じ下書きに対する 2 件の同時リクエストは、片方だけが成功します。
4. **予算を計算する。** [集計 SQL](src/main/resources/mapper/LedgerStatisticsMapper.xml) が予算と登録済みの支出を突き合わせます。対象期間は月初から翌月初の直前までです。支出のないカテゴリも予算の全額が残ります。

### 動作範囲とデータの扱い

- 画面とアシスタントは日本語・中国語に対応し、金額は日本円で扱います。手入力、明細の編集・削除にも対応しています。音声入力は対応ブラウザで文字に変換し、送信前に修正できます。ブラウザによっては外部の音声認識サービスを利用します。
- デモでは AI が初期状態でオンになり、登録ユーザーは自分でオンにできます。モデルに渡すのは今回の入力文、固定の指示、ツール定義です。JWT、過去の明細、会話履歴は渡しません。デモを開くだけではモデルを呼び出しません。
- モデルの未設定時、通信障害時、利用枠の上限に達したときは、[Java のルール](src/main/java/com/wu/agent/RulesPlanner.java)で入力例などを処理します。複雑な日付や通貨換算は対象外です。
- パスワードは BCrypt でハッシュ化します。Spring Security が JWT の署名と有効期限を検証し、[ログイン中のユーザー ID](src/main/java/com/wu/config/CurrentUserId.java) で検索範囲を絞ります。未認証は `401`、他人の明細を指定すると存在しない場合と同じ `404` を返します。
- 下書きは 1 人につき最新の 1 件をサーバーのメモリに最長 10 分間保持します。単一インスタンス向けの設計です。再起動や書き込み失敗で下書きが失われることがあります。通信が途切れたら、再入力前に履歴を確認してください。
- デモ用と通常ログイン用のセッションは別々です。ブラウザの保存領域が使えない場合、再読み込みで新しいデモが始まります。クラウドでは、作成から 3 時間を過ぎたデモ用の帳簿を次回のデモ開始時に削除します。登録したアカウントは削除対象外です。

## ローカルで動かす

Docker Compose で Web アプリと MySQL 8.4 を起動できます。初期設定では Java のルールが動作するため、Azure の契約や API キーは不要です。

```bash
git clone https://github.com/ColinHouse/personal_ledger_api.git
cd personal_ledger_api
cp -n .env.example .env
```

`.env` の `MYSQL_ROOT_PASSWORD`、`MYSQL_PASSWORD`、`JWT_SECRET` に別々のランダムな値を設定します。`openssl rand -hex 32` を 3 回実行して生成できます。既存の `.env` がある場合は、そのまま使ってください。

```bash
docker compose up -d --build --wait
```

[ローカルデモ](http://127.0.0.1:9091/?demo=1) · [ログイン](http://127.0.0.1:9091/) · [Swagger UI](http://127.0.0.1:9091/swagger-ui.html) · [OpenAPI](http://127.0.0.1:9091/v3/api-docs)

ポートが使用中の場合は `APP_PORT`（既定値 `9091`）、`MYSQL_PORT`（既定値 `3307`）を変更してください。MySQL の初期化は新規ボリューム作成時のみです。古い DB に `users.password_hash` がない場合は、既存データを残したまま別の Compose プロジェクト名とポートで起動してください。

<details>
<summary>JDK 17 と Node.js 22 で直接起動する</summary>

上記の `.env` を用意し、MySQL だけをコンテナで起動します。

```bash
docker compose up -d --wait mysql
npm --prefix frontend ci
npm --prefix frontend run build
./mvnw spring-boot:run
```

</details>

## テストとデプロイ

Vue 3 / TypeScript の画面を Vite でビルドし、Java 17 / Spring Boot 3 / MyBatis-Plus の API と同じ JAR にまとめています。ローカルと CI では MySQL 8.4、Azure App Service のデモではファイルに保存する H2 を使用します。

| 確認内容 | 実行方法 |
| --- | --- |
| 単体テストと H2 を使ったテスト | `./mvnw test` |
| MySQL 上での利用者ごとのデータ分離 | `./mvnw -Dtest=LedgerIsolationIT test` |
| 下書き、同時確定、取消、予算残額 | `node scripts/smoke.mjs http://127.0.0.1:9091` |
| 日中両言語の画面、スマートフォンでの入力 | `npm --prefix frontend run test:e2e` |

後半の 2 つは起動済みの使い捨て環境で実行してください。新しいサンプルやテスト用アカウントを作成します。ブラウザテストには Chrome と Node.js 22、`npm --prefix frontend ci` が必要です。

[GitHub Actions](.github/workflows/ci.yml) が自動で検証します。CI では音声入力を模擬し、モデルの利用枠を消費しません。検証を通過した JAR を手動で Azure に配布します。[リリース手順と制限事項](DEPLOY.md)も参照してください。
