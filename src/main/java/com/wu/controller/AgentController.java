package com.wu.controller;

import com.wu.agent.LedgerAgent;
import com.wu.agent.AgentReply;
import com.wu.config.CurrentUserId;
import com.wu.util.AjaxResult;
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
public class AgentController {
    private final LedgerAgent agent;

    public AgentController(LedgerAgent agent) {
        this.agent = agent;
    }

    public record Chat(
            @NotBlank @Size(max = 180) String message,
            @NotNull @Pattern(regexp = "zh|ja") String locale,
            @NotNull @Pattern(regexp = "(?:19\\d\\d|20\\d\\d|2100)-(?:0[1-9]|1[0-2])") String month,
            boolean useAi) {}

    public record Decision(@NotNull UUID draftId) {}

    @PostMapping("/chat")
    public AjaxResult<AgentReply> chat(@CurrentUserId Long userId, @Valid @RequestBody Chat request) {
        return AjaxResult.success(agent.chat(userId, request.message().strip(), YearMonth.parse(request.month()),
                request.locale().equals("zh"), request.useAi()));
    }

    @PostMapping("/confirm")
    public AjaxResult<Long> confirm(@CurrentUserId Long userId, @Valid @RequestBody Decision request) {
        return AjaxResult.success(agent.confirm(userId, request.draftId()));
    }

    @PostMapping("/cancel")
    public AjaxResult<Void> cancel(@CurrentUserId Long userId, @Valid @RequestBody Decision request) {
        agent.cancel(userId, request.draftId());
        return AjaxResult.success();
    }
}
