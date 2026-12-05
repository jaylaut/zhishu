package com.jay.controller;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.jay.service.DeepSeekUnStreamChatService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/chat/unsee")
public class ChatUnStreamController {

    private final DeepSeekUnStreamChatService deepSeekUnSeeChatService;

    public ChatUnStreamController(DeepSeekUnStreamChatService deepSeekUnSeeChatService) {
        this.deepSeekUnSeeChatService = deepSeekUnSeeChatService;
    }

    /**
     * 请求体示例：{"message":"出差住宿标准是多少?}
     * 历史对话暂时先不保存，后续接入
     */
    @PostMapping
    public Map<String,String> chat(@RequestBody Map<String,String> body) throws JsonProcessingException {
        String answer = deepSeekUnSeeChatService.chat(body.get("message"), List.of());
        return Map.of("answer",answer);
    }
}
