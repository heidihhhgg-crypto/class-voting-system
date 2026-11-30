package com.classvote.ai;

import lombok.Data;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * Qwen 配置：从环境变量读取，避免硬编码密钥。
 */
@Data
@Component
public class QwenProperties {

    @Value("${qwen.api-key:}")
    private String apiKey;

    /**
     * OpenAI 兼容的 baseUrl，例如：
     * - https://your-qwen-proxy.com
     * - http://localhost:8000
     *
     * 代码会自动拼接 /v1/chat/completions
     */
    @Value("${qwen.base-url:}")
    private String baseUrl;

    @Value("${qwen.model:qwen-plus}")
    private String model;
}

