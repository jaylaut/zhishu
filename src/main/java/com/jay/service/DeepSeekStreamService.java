package com.jay.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.jay.config.DeepSeekProperties;
import okhttp3.*;
import org.springframework.stereotype.Service;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.util.List;
import java.util.Map;

@Service
public class DeepSeekStreamService {
    private static final MediaType JSON = MediaType.parse("application/json");

    private final DeepSeekProperties deepSeekProperties;
    private final OkHttpClient httpClient;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public DeepSeekStreamService(DeepSeekProperties deepSeekProperties) {
        this.deepSeekProperties = deepSeekProperties;
        this.httpClient = new OkHttpClient();
    }

    public SseEmitter streamChat(String userMessage){
        //2分钟超时，按模型实际调用定义
        SseEmitter emitter = new SseEmitter(120_000L);

        // SseEmitter 的回调在异步线程里触发，这里简单用新线程发起上游调用；
        // 线程管理（池化操作）属于生产方案，后面上
        new Thread(() ->{
           try {
               List<Map<String,String>> message = List.of(
                       Map.of("role","system",
                               "content","你是【智枢】企业问答助手，回答简洁准确。"),
                       Map.of("role","user","content",userMessage)
               );
               Map<String,Object> requestBody = Map.of(
                       "model","deepseek-flash",
                       "message",message,
                       "stream",true
               );

               Request request = new Request.Builder()
                       .url(deepSeekProperties.getBaseUrl() + "/chat/completions")
                       .header("Authorization","Bearer " + deepSeekProperties.getAPI_KEY())
                       .post(RequestBody.create(objectMapper.writeValueAsString(requestBody),JSON))
                       .build();

               try(Response response = httpClient.newCall(request).execute()){
                   if(!response.isSuccessful()){
                       emitter.send(SseEmitter.event()
                               .name("error")
                               .data("DeepSeep 调用失败 HTTP " + response.code()));
                       emitter.completeWithError(new RuntimeException("upstream error"));
                       return;
                   }
                   //逐行读取SSE流，按空格分包
                   ResponseBody responseBody = response.body();
                   String line;
                   while((line = responseBody.source().readUtf8Line()) != null){
                       if(!line.startsWith("data:")){
                           continue;
                       }
                       String payload = line.substring("data:".length()).trim();
                       if("[DONE]".equals(payload)){
                           //流结束标志
                           break;
                       }
                       JsonNode chunk = objectMapper.readTree(payload);
                       String delta = chunk.path("choices").get(0)
                               .path("delta")
                               .path("content").asText(null);
                       if(delta != null && !delta.isBlank()){
                           emitter.send(SseEmitter.event().data(delta));
                       }
                   }
                   emitter.complete();
               }
           }catch (Exception e){
               emitter.completeWithError(e);
           }
        },"deepseek-stream-call").start();
        return emitter;
    }
}
