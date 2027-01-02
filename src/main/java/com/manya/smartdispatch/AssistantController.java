package com.manya.smartdispatch;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/assistant")
@Tag(name = "Assistant", description = "Questions in plain language")
public class AssistantController {
    record Question(@Schema(example = "What is the status of order 1?") @NotBlank @Size(max = 500) String message) {}
    record Answer(@Schema(example = "Order 1 is ASSIGNED, rider: Ravi Kumar.") String reply) {}

    private final ChatClient chat;
    private final OrderTools tools;

    public AssistantController(ChatClient.Builder builder, OrderTools tools) {
        this.chat = builder.defaultSystem("You are a delivery support assistant. "
                + "Use the tool for order data. Never invent order details.").build();
        this.tools = tools;
    }

    @Operation(summary = "Ask about orders and riders",
            description = "Answers questions about order status, waiting orders and free riders. It cannot change anything.")
    @PostMapping
    public Answer ask(@Valid @RequestBody Question q) {
        return new Answer(chat.prompt().user(q.message()).tools(tools).call().content());
    }
}
