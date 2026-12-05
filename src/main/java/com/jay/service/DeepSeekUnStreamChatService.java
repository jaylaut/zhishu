package com.jay.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.jay.config.DeepSeekProperties;
import okhttp3.*;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
public class DeepSeekUnStreamChatService {

    private static final MediaType JSON = MediaType.parse("application/json");

    private final DeepSeekProperties deepSeekProperties;
    private final OkHttpClient httpClient;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public DeepSeekUnStreamChatService(DeepSeekProperties deepSeekProperties) {
        this.deepSeekProperties = deepSeekProperties;
        this.httpClient = new OkHttpClient();
    }

    /**
     * 非流式对话：即一次请求同时获取所有内容
     */
    public String chat(String userMessage, List<Map<String,String>> history) throws JsonProcessingException {
        // 组装messages:system在最前，然后是历史对话，最后是当前答案
        List<Map<String,String>> messages= new ArrayList<>();
        messages.add(Map.of("role","system","content","你是【智枢】企业文档助手，回答简洁明确"));
        messages.addAll(history);
        messages.add(Map.of("role","user","content",userMessage));

       Map<String,Object> requestBody = Map.of(
               "model", "deepseek-flash",
               "message",messages,
               "stream",false
       );

        Request request = new Request.Builder()
                .url(deepSeekProperties.getBaseUrl() + "/chat/completions")
                .header("Autoorization","Bearer" + deepSeekProperties.getAPI_KEY())
                .post(RequestBody.create(objectMapper.writeValueAsString(requestBody),JSON))
                .build();
        try(Response response = httpClient.newCall(request).execute()){
            String body = response.body().string();
            if(!response.isSuccessful()){
                throw new RuntimeException("DeepSeek 调用失败 HTTP " + response.code() + ".响应:" + body);
            }
            JsonNode root = objectMapper.readTree(body);
            //计费信息保存到日志，临时打印
            System.out.println("[usage] " + root.path("usage"));
            return root.path("choices").get(0)
                    .path("message")
                    .path("content")
                    .asText();
        }catch (Exception e){
            throw new RuntimeException("调用DeepSeek 失败",e);
        }
    }
}
