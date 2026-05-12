package com.medical.device.service.ai;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.medical.device.common.BizException;
import com.medical.device.config.AiProperties;
import lombok.RequiredArgsConstructor;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.io.IOException;
import java.util.Map;
import java.util.concurrent.TimeUnit;

@Service
@RequiredArgsConstructor
public class DeepSeekClient {

    private static final MediaType JSON = MediaType.parse("application/json; charset=utf-8");

    private final AiProperties aiProperties;
    private final ObjectMapper objectMapper;

    public String chat(Map<String, Object> payload) {
        if (!aiProperties.isEnabled()) {
            throw new BizException(500, "AI 服务未启用");
        }
        if (!StringUtils.hasText(aiProperties.getApiKey())) {
            throw new BizException(500, "请先配置 DEEPSEEK_API_KEY 环境变量");
        }

        OkHttpClient client = new OkHttpClient.Builder()
                .connectTimeout(aiProperties.getTimeoutSeconds(), TimeUnit.SECONDS)
                .readTimeout(aiProperties.getTimeoutSeconds(), TimeUnit.SECONDS)
                .writeTimeout(aiProperties.getTimeoutSeconds(), TimeUnit.SECONDS)
                .callTimeout(aiProperties.getTimeoutSeconds() + 10L, TimeUnit.SECONDS)
                .build();

        try {
            String json = objectMapper.writeValueAsString(payload);
            Request request = new Request.Builder()
                    .url(normalizeBaseUrl(aiProperties.getBaseUrl()) + "/chat/completions")
                    .addHeader("Authorization", "Bearer " + aiProperties.getApiKey())
                    .addHeader("Content-Type", "application/json")
                    .post(RequestBody.create(json, JSON))
                    .build();

            try (Response response = client.newCall(request).execute()) {
                String body = response.body() == null ? "" : response.body().string();
                if (!response.isSuccessful()) {
                    throw new BizException(502, "AI 服务调用失败：" + response.code() + " " + trim(body));
                }
                JsonNode root = objectMapper.readTree(body);
                String content = root.path("choices").path(0).path("message").path("content").asText("");
                if (!StringUtils.hasText(content)) {
                    throw new BizException(502, "AI 服务没有返回可解析内容");
                }
                return content;
            }
        } catch (BizException e) {
            throw e;
        } catch (IOException e) {
            throw new BizException(502, "AI 服务网络异常：" + e.getMessage());
        }
    }

    private String normalizeBaseUrl(String baseUrl) {
        String url = StringUtils.hasText(baseUrl) ? baseUrl.trim() : "https://api.deepseek.com";
        while (url.endsWith("/")) {
            url = url.substring(0, url.length() - 1);
        }
        return url;
    }

    private String trim(String value) {
        if (value == null) {
            return "";
        }
        return value.length() > 240 ? value.substring(0, 240) + "..." : value;
    }
}
