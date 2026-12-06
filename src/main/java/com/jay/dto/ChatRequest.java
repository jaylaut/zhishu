package com.jay.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import org.apache.catalina.connector.ResponseFacade;

import java.util.List;

/**
 * 大模型(DeepSeek )请求体。字段命名对齐OpenAI兼容协议。
 * @JsonInclude(NON_NULL):不序列化null字段
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record ChatRequest(
        String model,
        List<ChatMessage> messages,
        Boolean stream,
        Double temperature,
        @JsonProperty("max_tokens") Integer maxTokens,
        @JsonProperty("response_format") ResponseFormat responseFormat
        ) {

    public record ResponseFormat(String type){}
}
