package com.jay.controller;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.jay.dto.IntentResult;
import com.jay.service.DeepSeekUnStreamChatService;
import com.jay.service.IntentService;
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

    private final IntentService intentService;

    public ChatUnStreamController(DeepSeekUnStreamChatService deepSeekUnSeeChatService, IntentService intentService) {
        this.deepSeekUnSeeChatService = deepSeekUnSeeChatService;
        this.intentService = intentService;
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

    @PostMapping("/v2")
    public Map<String,String> chat_v2(@RequestBody Map<String,String> body) throws JsonProcessingException {
        String message = body.get("message");
        IntentResult result = intentService.classfity(message);
        return switch (result.intent()){
            case POLICY_QA -> Map.of("answer",
                    deepSeekUnSeeChatService.chat(message,List.of()));//第二个参数是对话历史，本次暂时不传
            case BIZ_QUERY -> Map.of("answer",
                    "这个问题需要查实时数据，请登录业务系统查看.");// 临时写死，本次暂时不做
            case CHITCHAT -> Map.of("answer",
                    "我主要负责解答公司制度和办公问题。");
        };
    }
}
