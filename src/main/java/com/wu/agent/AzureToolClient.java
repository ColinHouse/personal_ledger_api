package com.wu.agent;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.Optional;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;

/**
 * One tool call, no chat history, database contents, account ID, or token in the prompt.
 * Azure App Service supplies the managed identity endpoint and rotating identity header.
 */
@Slf4j
@Component
class AzureToolClient {
    private final HttpClient http = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(4)).build();
    private final ObjectMapper json;
    private final CallBudget budget;
    private final String endpoint;
    private final String model;
    private final String instructions;
    private final JsonNode tools;

    AzureToolClient(ObjectMapper json, CallBudget budget, @Value("${ledger.ai.endpoint}") String endpoint,
                    @Value("${ledger.ai.model}") String model) throws IOException {
        this.json = json;
        this.budget = budget;
        this.endpoint = endpoint.replaceAll("/+$", "");
        this.model = model;
        if (!this.endpoint.isEmpty() && !this.endpoint.matches("https://[a-z0-9-]+[.]openai[.]azure[.]com")) {
            throw new IllegalArgumentException("LEDGER_AI_ENDPOINT must be an Azure OpenAI HTTPS resource root");
        }
        this.instructions = resource("instructions.txt");
        this.tools = json.readTree(resource("tools.json"));
    }

    private String resource(String name) throws IOException {
        return new ClassPathResource("agent/" + name).getContentAsString(StandardCharsets.UTF_8);
    }

    Optional<ToolCall> select(Long userId, String message, LocalDate today, YearMonth month) {
        if (endpoint.isBlank()) {
            return Optional.empty();
        }
        try {
            if (!budget.reserve(userId)) {
                return Optional.empty();
            }
            HttpRequest.Builder request = HttpRequest.newBuilder(URI.create(endpoint + "/openai/v1/chat/completions"))
                    .timeout(Duration.ofSeconds(15)).header("Content-Type", "application/json");
            String key = System.getenv("LEDGER_AI_API_KEY");
            if (key != null && !key.isBlank()) {
                request.header("api-key", key);
            } else {
                request.header("Authorization", "Bearer " + identityToken());
            }
            request.POST(HttpRequest.BodyPublishers.ofString(payload(message, today, month).toString()));
            JsonNode response = send(request.build());
            return Optional.of(decode(response, message, today));
        } catch (InterruptedException interrupted) {
            Thread.currentThread().interrupt();
        } catch (IOException | RuntimeException failure) {
            // Keep prompts, model output, request headers, tokens and stack traces out of logs.
            log.warn("Planner unavailable ({}). Using local rules.", failure.getClass().getSimpleName());
        }
        return Optional.empty();
    }

    ObjectNode payload(String message, LocalDate today, YearMonth month) {
        ObjectNode data = json.createObjectNode();
        data.put("model", model);
        data.put("max_completion_tokens", 512);
        data.put("reasoning_effort", "minimal");
        data.put("tool_choice", "required");
        data.put("parallel_tool_calls", false);
        data.set("tools", tools);
        var messages = data.putArray("messages");
        messages.addObject().put("role", "system").put("content", instructions.formatted(today, month));
        messages.addObject().put("role", "user").put("content", message);
        return data;
    }

    ToolCall decode(JsonNode response, String message, LocalDate today) throws IOException {
        JsonNode choice = response.path("choices").path(0);
        JsonNode calls = choice.path("message").path("tool_calls");
        if (!"tool_calls".equals(choice.path("finish_reason").asText()) || !calls.isArray() || calls.size() != 1
                || !"function".equals(calls.get(0).path("type").asText())) {
            return ToolCall.clarify();
        }
        JsonNode fn = calls.get(0).path("function");
        return ToolCall.parse(fn.path("name").asText(), json.readTree(fn.path("arguments").asText()), message, today);
    }

    private String identityToken() throws InterruptedException, IOException {
        String service = System.getenv("IDENTITY_ENDPOINT");
        String header = System.getenv("IDENTITY_HEADER");
        if (service == null || header == null) {
            throw new IOException("Managed identity unavailable");
        }
        URI uri = URI.create(service + "?resource=https%3A%2F%2Fcognitiveservices.azure.com%2F&api-version=2019-08-01");
        HttpRequest request = HttpRequest.newBuilder(uri).header("X-IDENTITY-HEADER", header)
                .timeout(Duration.ofSeconds(4)).GET().build();
        String token = send(request).path("access_token").asText();
        if (token.isBlank()) {
            throw new IOException("No identity token");
        }
        return token;
    }

    private JsonNode send(HttpRequest request) throws IOException, InterruptedException {
        HttpResponse<String> response = http.send(request, HttpResponse.BodyHandlers.ofString());
        if (response.statusCode() != 200) {
            log.warn("Azure {} returned HTTP {}", request.method(), response.statusCode());
            throw new IOException("Azure unavailable");
        }
        return json.readTree(response.body());
    }
}
