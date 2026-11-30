package com.classvote.ai;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.http.*;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import javax.annotation.Resource;
import java.util.*;

/**
 * OpenAI 兼容的 Qwen 调用封装
 */
@Component
public class QwenClient {

    @Resource
    private QwenProperties qwenProperties;

    @Resource
    private ObjectMapper objectMapper;

    public String chatCompletion(String systemPrompt, String userPrompt) {
        if (qwenProperties.getApiKey() == null || qwenProperties.getApiKey().trim().isEmpty()) {
            throw new IllegalStateException("Qwen 未配置：请设置环境变量 qwen.api-key / QWEN_API_KEY");
        }
        if (qwenProperties.getBaseUrl() == null || qwenProperties.getBaseUrl().trim().isEmpty()) {
            throw new IllegalStateException("Qwen 未配置：请设置环境变量 qwen.base-url / QWEN_BASE_URL");
        }

        String baseUrl = qwenProperties.getBaseUrl().trim();
        if (baseUrl.endsWith("/")) {
            baseUrl = baseUrl.substring(0, baseUrl.length() - 1);
        }

        // 兼容：如果 baseUrl 已经包含 /v1，则直接拼 /chat/completions
        String url;
        if (baseUrl.contains("/v1")) {
            url = baseUrl + "/chat/completions";
        } else {
            url = baseUrl + "/v1/chat/completions";
        }

        RestTemplate restTemplate = new RestTemplate();

        Map<String, Object> body = new HashMap<>();
        body.put("model", qwenProperties.getModel());
        body.put("temperature", 0.7);
        body.put("messages", Arrays.asList(
                new HashMap<String, String>() {{
                    put("role", "system");
                    put("content", systemPrompt);
                }},
                new HashMap<String, String>() {{
                    put("role", "user");
                    put("content", userPrompt);
                }}
        ));

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBearerAuth(qwenProperties.getApiKey().trim());

        HttpEntity<Map<String, Object>> entity = new HttpEntity<>(body, headers);

        ResponseEntity<String> resp = restTemplate.exchange(url, HttpMethod.POST, entity, String.class);
        if (!resp.getStatusCode().is2xxSuccessful()) {
            throw new RuntimeException("Qwen 调用失败：HTTP " + resp.getStatusCodeValue());
        }

        try {
            JsonNode root = objectMapper.readTree(resp.getBody());
            JsonNode choices = root.get("choices");
            if (choices == null || !choices.isArray() || choices.size() == 0) {
                throw new RuntimeException("Qwen 返回结构异常：choices 为空");
            }
            JsonNode message = choices.get(0).get("message");
            if (message == null || message.get("content") == null) {
                throw new RuntimeException("Qwen 返回结构异常：content 为空");
            }
            return message.get("content").asText();
        } catch (Exception e) {
            throw new RuntimeException("解析 Qwen 响应失败", e);
        }
    }
}

