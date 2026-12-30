# Hibicho · 日々帳

**[Try the demo · No sign-up](https://hibicho-15d7d308.azurewebsites.net/?demo=1)**　｜　[日本語](README.md)　｜　[API reference](API.md)　｜　[CI results](https://github.com/ColinHouse/personal_ledger_api/actions/workflows/ci.yml?query=branch%3Amain)

How much can you still spend on food after today's lunch? Hibicho turns a short note into a draft transaction. Check the amount, date, category and account, confirm the entry, then ask about your budget.

The app and assistant support **Japanese and Chinese**. The Japanese buttons below let you try the whole flow without typing. Choose **中文** in the header to switch languages.

## Try a ¥850 lunch

[Open a sample ledger](https://hibicho-15d7d308.azurewebsites.net/?demo=1). You start with four transactions for the current month and ¥2,050 spent out of a ¥50,000 food budget.

| Choose | What to look for |
| --- | --- |
| **今日のランチ、850円** · Lunch today, ¥850 | A draft appears under **食費** (food). The ledger still has **4 entries**. |
| **記録する** · Save | The count rises to **5**. Income minus expenses for the month drops from ¥188,950 to ¥188,100. |
| **入力例を見る** · Show examples, then **今月の予算はあといくら？** · How much is left? | Your remaining food budget is **¥47,100**. If you cancel the draft instead, it stays at ¥47,950. |

Expand **処理の詳細** to see which tool ran and whether Azure AI or a local rule selected it. On a phone, open **取引履歴** to see the entries.

> **Each demo session lasts two hours.** The free host may take a moment to wake up. Use sample data only. Keep personal details and real financial records out of the demo.

## How an entry reaches the ledger

A model can classify lunch as transport and still produce a valid amount and category. That is why the assistant prepares a draft and leaves the final decision to the person who entered it.

1. **Choose a tool.** With AI enabled, [AzureToolClient](src/main/java/com/wu/agent/AzureToolClient.java) asks GPT-5 nano on Azure OpenAI to choose one of [six tools](src/main/resources/agent/tools.json). It can prepare an entry, look up a monthly summary, spending by category, budgets or balances, or ask for clarification.
2. **Check the proposal.** [ToolCall](src/main/java/com/wu/agent/ToolCall.java) checks the amount against the original text. [LedgerDates](src/main/java/com/wu/agent/LedgerDates.java) handles expressions such as “today” and “last month”. [LedgerAgent](src/main/java/com/wu/agent/LedgerAgent.java) matches the account and category to the signed-in user.
3. **Confirm once.** The browser sends only the draft ID. [DraftStore](src/main/java/com/wu/agent/DraftStore.java) checks ownership and expiry, then removes the draft in the same synchronized operation. If two confirmations arrive together, only one can take the draft.
4. **Read the updated budget.** The [budget query](src/main/resources/mapper/LedgerStatisticsMapper.xml) joins budgets with recorded expenses from the start of the month up to, but excluding, the start of the next month. Categories with no spending retain their full budget.

### Data and limitations

- The UI and assistant work in Japanese yen. You can also add, edit and delete transactions by hand. Supported browsers can transcribe speech into the input field. Review the text before sending. Some browsers use an external speech service.
- AI starts on for demo sessions when configured. Registered users can opt in. Opening the demo makes no model call. A request sends the current message, fixed instructions and tool definitions to Azure OpenAI. The app keeps the JWT, transaction history and previous messages out of the model request.
- [Java rules](src/main/java/com/wu/agent/RulesPlanner.java) handle the built-in examples if AI is off, unavailable or out of quota. Their vocabulary is limited. Complex dates and currency conversion are outside the scope of the assistant.
- Passwords are hashed with BCrypt. Spring Security validates the JWT signature and expiry. Queries use the [authenticated user ID](src/main/java/com/wu/config/CurrentUserId.java). An unauthenticated request returns `401`. Another user's transaction returns the same `404` as a missing one.
- The server keeps one pending draft per user in memory for up to ten minutes. This design assumes one instance. A restart or a failed write can discard the draft. If the connection drops, check the ledger before trying again.
- The demo link and regular sign-in use separate sessions. If the browser blocks storage, reloading starts a fresh demo. In the hosted app, starting a demo removes guest ledgers older than three hours. Registered accounts are excluded.

## Run locally

Docker Compose starts the web app and MySQL 8.4. The default setup uses Java rules and needs no Azure subscription or API key.

```bash
git clone https://github.com/ColinHouse/personal_ledger_api.git
cd personal_ledger_api
cp -n .env.example .env
```

In `.env`, set `MYSQL_ROOT_PASSWORD`, `MYSQL_PASSWORD` and `JWT_SECRET` to different random values. Run `openssl rand -hex 32` separately for each. Keep an existing `.env` if you already have one.

```bash
docker compose up -d --build --wait
```

[Local demo](http://127.0.0.1:9091/?demo=1) · [Sign in](http://127.0.0.1:9091/) · [Swagger UI](http://127.0.0.1:9091/swagger-ui.html) · [OpenAPI](http://127.0.0.1:9091/v3/api-docs)

Change `APP_PORT` (default `9091`) or `MYSQL_PORT` (default `3307`) if needed. MySQL runs the initialization scripts only for a new volume. If an older database lacks `users.password_hash`, choose a different Compose project name and unused ports to keep your existing data intact.

<details>
<summary>Run the app directly with JDK 17 and Node.js 22</summary>

Prepare the same `.env` and run only MySQL in Docker.

```bash
docker compose up -d --wait mysql
npm --prefix frontend ci
npm --prefix frontend run build
./mvnw spring-boot:run
```

</details>

## Tests and deployment

Vite builds the Vue 3 and TypeScript frontend. Maven packages it in the same JAR as the Java 17, Spring Boot 3 and MyBatis-Plus API. Local development and CI use MySQL 8.4. The single-instance Azure App Service demo uses a persistent H2 file.

| Check | Command |
| --- | --- |
| Unit tests and H2-backed tests | `./mvnw test` |
| User isolation with a running MySQL database | `./mvnw -Dtest=LedgerIsolationIT test` |
| Drafts, concurrent confirmations, cancellation and budget totals | `node scripts/smoke.mjs http://127.0.0.1:9091` |
| Japanese and Chinese UI flows and mobile forms | `npm --prefix frontend run test:e2e` |

Run the last two checks against a disposable running app. They create sample ledgers and test accounts. The browser suite needs Chrome, Node.js 22 and `npm --prefix frontend ci`.

[GitHub Actions](.github/workflows/ci.yml) runs the checks automatically with simulated speech input and no calls to the model. Deployment is a manual step using the verified JAR. See the [Azure release guide in Japanese](DEPLOY.md) for configuration and limits.
