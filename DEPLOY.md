# 日々帳の検証とリリース

## 環境の違い

| | 手元・CI | 公開デモ |
| --- | --- | --- |
| 実行 | Java 17 + MySQL 8.4 | Azure App Service Linux、Java SE 17、単一インスタンス |
| データ | Compose の専用ボリューム、CI は使い捨て | H2 のファイルを /home/data/hibicho に保存 |
| 入力の解釈 | 既定で Java ルール | Azure OpenAI（GPT-5 nano）または Java ルール |
| API 仕様 | Swagger UI 有効 | Swagger UI と H2 コンソールを無効化 |
| リリース | Docker Compose または Maven | 承認済みの JAR を Azure CLI で配布 |

## 1. 検証

[GitHub Actions](.github/workflows/ci.yml) はフロントエンドの型確認とビルド、使い捨て MySQL でのユーザー分離、H2 のクラウド構成、HTTP と Chrome の確認を行います。push による検証が成功した場合だけ、JAR と SHA-256 の組を 14 日間保存します。CI にクラウドの資格情報やモデルのキーは不要です。

## 2. 配布先を用意する場合

Linux の Java SE 17 Web アプリで HTTPS のみ許可し、マネージド ID を有効にします。モデルを使う場合は、対象の Azure OpenAI リソースだけにこの ID の「Cognitive Services OpenAI User」ロールを割り当てます。デプロイ名はモデル名と同じにします。利用できるリージョン・料金・クォータは契約によって異なります。

App Service のアプリ設定で以下を指定します。秘密値はランダムに生成し、Azure 側で保護してください。DB のパスワードを失うと既存ファイルを開けません。

| 設定 | 値 |
| --- | --- |
| SPRING_PROFILES_ACTIVE | cloud |
| JWT_SECRET | 32 バイト以上の個別のランダムな値 |
| LEDGER_DB_PASSWORD | JWT とは別の DB 用秘密値 |
| TZ | Asia/Tokyo |
| JAVA_OPTS | -Xms64m -Xmx384m -XX:TieredStopAtLevel=1 -Duser.timezone=Asia/Tokyo |
| WEBSITES_ENABLE_APP_SERVICE_STORAGE | true |
| LEDGER_AI_ENDPOINT | 任意。https://＜リソース名＞.openai.azure.com |
| LEDGER_AI_MODEL | gpt-5-nano |
| LEDGER_AI_LIMIT | 省略時は 0。公開デモでは累計 160 回 |

公開デモでは App Service の ID で短期トークンを取得します。ローカルから別途用意した Azure OpenAI への接続を試す場合だけ、手元の .env に LEDGER_AI_API_KEY、エンドポイント、モデル名と回数枠を設定します。個人データは入力しないでください。

1 回の入力は最大 180 文字、出力上限は 512 トークンです。モデルの呼び出しは 1 人につき分単位で最大 6 回、設定値にかかわらず全体で最大 180 回に制限しています。クラウドでは呼び出し前に DB のカウンターを更新し、失敗時も消費します。ローカルのカウンターはプロセス単位です。これは API 呼び出し数の管理であり、Azure の課金制限とは独立しています。

## 3. 手元から承認して配布する

GitHub CLI、Azure CLI、jq、Node.js 22、unzip、shasum を用意し、必要な権限を持つアカウントでログインします。通常は `main` への push で成功した実行を選び、Actions の結果と差分をレビューしてから配布先と承認したコミットを指定します。マージ前の版に戻せるよう、配布スクリプトは従来の `feat/ledger-agent` の実行も受け付けます。マージだけではデプロイされません。

```bash
export AZURE_SUBSCRIPTION='<subscription>'
export AZURE_GROUP='<resource-group>'
export AZURE_APP='<app-name>'
gh run list --repo ColinHouse/personal_ledger_api --branch main --event push --workflow ci.yml
./scripts/deploy-azure.sh <run-id> <full-commit-sha>
```

[配布スクリプト](scripts/deploy-azure.sh) はリポジトリ、ブランチ、イベント、コミット、結果、チェックサム、JAR 内のリビジョンを確認してから、Azure CLI で配布します。アプリが応答し、`/api/health` のリビジョンが一致したら、デモ用に新しい 2 人の帳簿を作って HTTP で確認します。通常の配布確認ではモデルの回数枠を消費しません。実際のモデルを確認する場合は以下を実行します。2 回分の枠を使います。

```bash
node scripts/smoke.mjs "https://$AZURE_APP.azurewebsites.net" --azure
```

## 4. 障害時

反映前の実行 ID とコミットを控え、必要なら成果物の保持期間中に同じスクリプトで前の JAR を配布します。JAR の切り戻しでは DB は戻りません。スキーマ変更時は事前にバックアップと互換性の確認が必要です。起動時は 01-ledger-schema.sql とクラウド専用カウンターの初期化のみを行い、固定のデモユーザーを持つ 02-demo-data.sql は使用しません。

無料プランでは休止後の起動待ちや利用上限があります。H2 とメモリ上の下書きは複数インスタンスを想定していません。金融データの本番運用には、外部 DB、永続的な承認状態、障害復旧、監視と利用者ごとのアクセス制御の見直しが必要です。
