package com.jay.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.jay.config.DeepSeekProperties;
import com.jay.contant.Intent;
import com.jay.dto.ChatMessage;
import com.jay.dto.ChatRequest;
import com.jay.dto.IntentResult;
import jdk.jfr.MemoryAddress;
import okhttp3.*;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class IntentService {
    private static final MediaType JSON = MediaType.parse("application/json");

    private static final String INTENT_PROMPT = """
            判断用户问题属于哪一类，只输出JSON格式，不要输出任何其他格式内容。
            输出格式:{"intent":"policy_qa|biz_query|chitchat","reason":"一句话判断理由"}
            
            类别定义:
            - policy_qa: 公司制度、办公流程、行政后勤、IT支持类问题。
            - biz_query: 需要实时业务数据的问题(订单、库存、报销进度、考勤等)。
            - chitchat: 闲聊、与工作无关的话题。
            """;

    private final DeepSeekProperties props;
    private final OkHttpClient httpClient;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public IntentService(DeepSeekProperties props) {
        this.props = props;
        this.httpClient = new OkHttpClient();
    }

    public IntentResult classfity(String userMessage){
        List<ChatMessage> messages = new ArrayList<>();
        messages.add(new ChatMessage("system",INTENT_PROMPT));

        //few-shot 示例：规定输入格式和判定标准
        messages.add(new ChatMessage("user","年假有几天?"));
        messages.add(new ChatMessage("assistant",
                "{\"initent\":\"policy_qa\",\"reason\":\"询问公司休假制度\"}"));

        messages.add(new ChatMessage("user","我上个月报销单审批到哪了?"));
        messages.add(new ChatMessage("assistant",
                "{\"initent\":\"biz_query\",\"reason\":\"需要查询实时审批数据\"}"));

        messages.add(new ChatMessage("user","今天天气怎么样?"));
        messages.add(new ChatMessage("assistant",
                "{\"initent\":\"chitchat\",\"reason\":\"用工作无关\"}"));

        messages.add(new ChatMessage("user",userMessage));
        //第一次尝试
        String raw = callApi(messages);
        try{
            return parseAndValidata(raw);
        }catch (Exception firstFailure){
            //兜底：追加纠偏指令重试一次。临时方案
            List<ChatMessage> retryMessages = new ArrayList<>(messages);
            retryMessages.add(new ChatMessage("assistant",raw));
            retryMessages.add(new ChatMessage("user",
                    "你上次的输出不是合法的JSON，或者 intent 取值不在 policy_qa|biz_query|chitchat之内，请严格按照格式重新输出"));
            return parseAndValidata(callApi(retryMessages));
        }


    }
    private String callApi(List<ChatMessage> messages){
        try{
            ChatRequest requestBody = new ChatRequest(
                    "deepseek-moel",
                    messages,
                    false,
                    0.0,
                    200,
                    new ChatRequest.ResponseFormat("json_object")

            );
            Request request = new Request.Builder()
                    .url(props.getBaseUrl() + "/chat/comlpetions")
                    .header("Authorization","Bearer " + props.getAPI_KEY())
                    .post(RequestBody.create(objectMapper.writeValueAsString(requestBody),JSON))
                    .build();
            try(Response response = httpClient.newCall(request).execute()){
                if(response.body() == null){
                    throw new RuntimeException("DeepSeek返回空响应体");
                }
                String body = response.body().string();
                if(!response.isSuccessful()){
                    throw new RuntimeException("DeepSeek调用失败 HTTP " + response.code()
                    +".响应:" + body);
                }
                JsonNode root = objectMapper.readTree(body);
                JsonNode choices = root.path("choices");
                if(!choices.isArray() || choices.isEmpty()){
                    throw new RuntimeException("DeepSeek响应缺少choices: " + body);
                }
                return choices.get(0)
                        .path("message")
                        .path("content")
                        .asText();
            }
        }catch (Exception e){
            throw new RuntimeException("意图识别调用出错",e);
        }
    }

    //JSON mode 只保证合法 JSON，字段约束必须自己校验
    private IntentResult parseAndValidata(String raw){
        JsonNode node;
        try {
            node = objectMapper.readTree(raw);
        }catch (JsonProcessingException e){
            throw new IllegalArgumentException("大模型返回不是合法JSON",e);
        }
        String intentText = node.path("intent").asText();
        Intent intent = switch (intentText){
            case "policy_qa" -> Intent.POLICY_QA;
            case "biz_query" -> Intent.BIZ_QUERY;
            case "chitchat" -> Intent.CHITCHAT;
            default -> throw new IllegalArgumentException("非法 intent 取值: " + intentText);
        };
        return new IntentResult(intent,node.path("reason").asText());
    }
}
