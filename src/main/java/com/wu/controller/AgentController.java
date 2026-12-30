package com.wu.controller;

import com.wu.agent.LedgerAgent;
import com.wu.agent.AgentReply;
import com.wu.config.CurrentUserId;
import com.wu.util.AjaxResult;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.time.YearMonth;
import java.util.UUID;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/agent")
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "家計簿アシスタント", description = "下書きと集計。中文：查询或生成草稿，确认后才入账")
public class AgentController {
    private final LedgerAgent agent;

    public AgentController(LedgerAgent agent) {
        this.agent = agent;
    }

    public record Chat(
            @Schema(example = "今日のランチ、850円")
            @NotBlank @Size(max = 180) String message,
            @Schema(example = "ja")
            @NotNull @Pattern(regexp = "zh|ja") String locale,
            @Schema(example = "2026-12", description = "表示月。中文：界面选择的月份")
            @NotNull @Pattern(regexp = "(?:19\\d\\d|20\\d\\d|2100)-(?:0[1-9]|1[0-2])") String month,
            @Schema(example = "false", description = "false の場合は Java ルールを使用。中文：关闭时使用 Java 规则")
            boolean useAi) {}

    public record Decision(
            @Schema(description = "chat の data.draft.id。中文：复制 chat 返回的 data.draft.id")
            @NotNull UUID draftId) {}

    @Operation(summary = "下書きの作成・照会。中文：准备草稿或查账")
    @PostMapping("/chat")
    public AjaxResult<AgentReply> chat(@CurrentUserId Long userId, @Valid @RequestBody Chat request) {
        return AjaxResult.success(agent.chat(userId, request.message().strip(), YearMonth.parse(request.month()),
                request.locale().equals("zh"), request.useAi()));
    }

    @Operation(summary = "本人の下書きを記録。中文：确认本人的草稿并入账")
    @PostMapping("/confirm")
    public AjaxResult<Long> confirm(@CurrentUserId Long userId, @Valid @RequestBody Decision request) {
        return AjaxResult.success(agent.confirm(userId, request.draftId()));
    }

    @Operation(summary = "下書きの破棄。中文：取消本人的草稿")
    @PostMapping("/cancel")
    public AjaxResult<Void> cancel(@CurrentUserId Long userId, @Valid @RequestBody Decision request) {
        agent.cancel(userId, request.draftId());
        return AjaxResult.success();
    }
}
