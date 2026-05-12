package com.medical.device.service.chain;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.medical.device.config.ChainProperties;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;
import org.springframework.core.io.Resource;
import org.springframework.core.io.ResourceLoader;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

@Slf4j
@Component
@RequiredArgsConstructor
public class WeBaseFrontClient {

    private final ChainProperties properties;
    private final ObjectMapper objectMapper;
    private final ResourceLoader resourceLoader;

    private OkHttpClient httpClient;
    private List<Map<String, Object>> fullAbi = Collections.emptyList();

    @PostConstruct
    public void init() {
        httpClient = new OkHttpClient.Builder()
                .connectTimeout(properties.getTimeoutSeconds(), TimeUnit.SECONDS)
                .readTimeout(properties.getTimeoutSeconds() * 2L, TimeUnit.SECONDS)
                .writeTimeout(properties.getTimeoutSeconds(), TimeUnit.SECONDS)
                .build();
        try {
            Resource resource = resourceLoader.getResource(properties.getAbiPath());
            try (InputStream inputStream = resource.getInputStream()) {
                fullAbi = objectMapper.readValue(inputStream, new TypeReference<List<Map<String, Object>>>() {});
            }
            log.info("DeviceTrace ABI loaded, functions={}", fullAbi.size());
        } catch (Exception e) {
            log.warn("DeviceTrace ABI not loaded. Real chain calls will fail until abiPath is valid: {}",
                    properties.getAbiPath(), e);
        }
    }

    @SuppressWarnings("unchecked")
    public Map<String, Object> sendTransaction(String functionName, List<Object> params) {
        try {
            Map<String, Object> body = buildBody(functionName, params);
            String requestJson = objectMapper.writeValueAsString(body);
            RequestBody requestBody = RequestBody.create(requestJson, MediaType.parse("application/json"));
            Request request = new Request.Builder()
                    .url(properties.getWebaseFrontUrl() + "/trans/handle")
                    .post(requestBody)
                    .build();
            try (Response response = httpClient.newCall(request).execute()) {
                String responseBody = response.body() == null ? "{}" : response.body().string();
                if (!response.isSuccessful()) {
                    throw new IllegalStateException("WeBASE-Front HTTP " + response.code() + ": " + responseBody);
                }
                return objectMapper.readValue(responseBody, Map.class);
            }
        } catch (Exception e) {
            throw new IllegalStateException("调用 WeBASE-Front 失败: " + e.getMessage(), e);
        }
    }

    private Map<String, Object> buildBody(String functionName, List<Object> params) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("groupId", String.valueOf(properties.getGroupId()));
        body.put("user", properties.getUserAddress());
        body.put("contractName", properties.getContractName());
        body.put("contractPath", "/");
        body.put("version", "");
        body.put("funcName", functionName);
        body.put("funcParam", params.stream().map(p -> p == null ? "" : p.toString()).collect(Collectors.toList()));
        body.put("contractAddress", properties.getContractAddress());
        body.put("contractAbi", Collections.singletonList(buildAbiWithValues(functionName, params)));
        body.put("useAes", false);
        body.put("useCns", false);
        body.put("cnsName", "");
        return body;
    }

    @SuppressWarnings("unchecked")
    private Map<String, Object> buildAbiWithValues(String functionName, List<Object> params) {
        Map<String, Object> functionAbi = fullAbi.stream()
                .filter(item -> "function".equals(item.get("type")) && functionName.equals(item.get("name")))
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("ABI 中找不到函数: " + functionName));
        Map<String, Object> copy = new LinkedHashMap<>(functionAbi);
        List<Map<String, Object>> inputs = (List<Map<String, Object>>) functionAbi.get("inputs");
        if (inputs != null) {
            List<Map<String, Object>> copiedInputs = new ArrayList<>();
            for (int i = 0; i < inputs.size(); i++) {
                Map<String, Object> input = new LinkedHashMap<>(inputs.get(i));
                if (i < params.size() && params.get(i) != null) {
                    input.put("value", params.get(i).toString());
                }
                copiedInputs.add(input);
            }
            copy.put("inputs", copiedInputs);
        }
        return copy;
    }
}
