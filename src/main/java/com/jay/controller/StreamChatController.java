package com.jay.controller;

import com.jay.service.DeepSeekStreamService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.util.Map;

@RestController
@RequestMapping("/api/chat")
public class StreamChatController {
    private final DeepSeekStreamService deepSeekStreamService;

    public StreamChatController(DeepSeekStreamService deepSeekStreamService) {
        this.deepSeekStreamService = deepSeekStreamService;
    }

    @PostMapping("/stream")
    public SseEmitter stream(@RequestBody Map<String,String> body){
        return deepSeekStreamService.streamChat(body.get("message"));
    }
}
