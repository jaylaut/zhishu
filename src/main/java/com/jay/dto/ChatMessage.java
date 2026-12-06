package com.jay.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

/**
 * 对话消息。
 * role 取值：system/user/assitsant/tool
 * toolCalls 仅 assitsant 消息在 "申请调用工具"时携带;
 * toolCallId 仅 tool 消息携带，与assistant 消息里的tool_calls[].id对应。
 * @param role
 * @param content
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record ChatMessage(
        String role,
        String content,
        @JsonProperty("tool_calls") List<ToolCall> toolCalls,
        @JsonProperty("tool_call_id") String toolCallId
        ) {

    public ChatMessage(String role,String content){
        this(role,content,null,null);
    }

    public static ChatMessage system(String content){
        return new ChatMessage("system",content);
    }

    public static ChatMessage user(String content){
        return new ChatMessage("user",content);
    }

    //大模型申请调用工具的那条assistant 消息，必须原样回传
    public static ChatMessage assistantToolCalls(List<ToolCall> toolCalls){
        return new ChatMessage("assistant",null,toolCalls,null);
    }

    //工具执行结果消息，toolCallId 必须与申请里的ID一样
    public static ChatMessage tool(String toolCallId,String resultJson){
        return new ChatMessage("tool",resultJson,null,toolCallId);
    }

    @JsonInclude(JsonInclude.Include.NON_NULL)
    public record ToolCall(
            String id,
            String type,
            FunctionCall function
    ){
        @JsonInclude(JsonInclude.Include.NON_NULL)
        public record FunctionCall(String name,String arguments){}
    }


}
