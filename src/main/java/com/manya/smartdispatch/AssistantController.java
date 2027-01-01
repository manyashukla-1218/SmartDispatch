package com.manya.smartdispatch;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/assistant")
public class AssistantController {
    record Question(@NotBlank @Size(max = 500) String message) {}
    record Answer(String reply) {}

    private final ChatClient chat;
    private final OrderTools tools;

    public AssistantController(ChatClient.Builder builder, OrderTools tools) {
        this.chat = builder.defaultSystem("You are a delivery support assistant. "
                + "Use the tool for order data. Never invent order details.").build();
        this.tools = tools;
    }

    @PostMapping
    public Answer ask(@Valid @RequestBody Question q) {
        return new Answer(chat.prompt().user(q.message()).tools(tools).call().content());
    }
}
