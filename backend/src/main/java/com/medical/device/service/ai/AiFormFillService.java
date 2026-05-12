package com.medical.device.service.ai;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.medical.device.common.BizException;
import com.medical.device.config.AiProperties;
import com.medical.device.entity.User;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.io.IOException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class AiFormFillService {

    private final AiProperties aiProperties;
    private final DeepSeekClient deepSeekClient;
    private final ObjectMapper objectMapper;

    public AiFormFillResponse fill(AiFormFillRequest request, User currentUser) {
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("model", aiProperties.getModel());
        payload.put("temperature", aiProperties.getTemperature());
        payload.put("max_tokens", aiProperties.getMaxTokens());
        payload.put("stream", false);
        payload.put("response_format", responseFormat());
        payload.put("messages", buildMessages(request, currentUser));

        String content = deepSeekClient.chat(payload);
        AiFormFillResponse response = parse(content);
        response.setRaw(content);
        normalize(response);
        return response;
    }

    private List<Map<String, String>> buildMessages(AiFormFillRequest request, User currentUser) {
        List<Map<String, String>> messages = new ArrayList<>();
        messages.add(message("system", systemPrompt()));

        addExample(messages,
                "当前页面: 设备管理。帮我登记一台移动DR，设备编号 MD-2026-XR-098，型号 XR-Mobile-A1，批次 BATCH-XR-202605，序列号 SN-XR-0098，生产厂家华康精密医疗制造厂，生产日期 2026-04-18。",
                "{\"intent\":\"DEVICE_REGISTER\",\"fields\":{\"deviceCode\":\"MD-2026-XR-098\",\"deviceName\":\"移动DR\",\"deviceType\":\"影像设备\",\"model\":\"XR-Mobile-A1\",\"manufacturer\":\"华康精密医疗制造厂\",\"batchNo\":\"BATCH-XR-202605\",\"serialNo\":\"SN-XR-0098\",\"productionDate\":\"2026-04-18\"},\"missingFields\":[],\"suggestedAction\":\"APPLY_TO_FORM\",\"confidence\":0.9}");
        addExample(messages,
                "医院A想采购 MD-2026-MRI-001 这台磁共振兼容输注泵，供应商华康，用于放射科MR检查室扩容。",
                "{\"intent\":\"PURCHASE_APPLY\",\"fields\":{\"deviceCode\":\"MD-2026-MRI-001\",\"supplierName\":\"Huakang Medical Supply Co Ltd\",\"hospitalName\":\"First Peoples Hospital\",\"remark\":\"用于放射科MR检查室扩容\"},\"missingFields\":[],\"suggestedAction\":\"APPLY_TO_FORM\",\"confidence\":0.92}");
        addExample(messages,
                "医院B想向医院A借 MD-2026-XR-001 移动DR，发热门诊临时扩容，预计 2026-05-20 归还。",
                "{\"intent\":\"BORROW_APPLY\",\"fields\":{\"deviceCode\":\"MD-2026-XR-001\",\"lenderHospitalName\":\"First Peoples Hospital\",\"borrowerHospitalName\":\"Second Central Hospital\",\"reason\":\"发热门诊临时扩容\",\"expectedReturnDate\":\"2026-05-20\"},\"missingFields\":[],\"suggestedAction\":\"APPLY_TO_FORM\",\"confidence\":0.92}");
        addExample(messages,
                "监管方按交易哈希查一下 0xcb07014a6265241fb83d80910f65163ddd14c8a71fdf521fbd1da3b0bc7bcf20 对应哪条存证。",
                "{\"intent\":\"REGULATE_QUERY\",\"fields\":{\"queryType\":\"TX_HASH\",\"txHash\":\"0xcb07014a6265241fb83d80910f65163ddd14c8a71fdf521fbd1da3b0bc7bcf20\"},\"missingFields\":[],\"suggestedAction\":\"APPLY_TO_FORM\",\"confidence\":0.93}");
        addExample(messages,
                "帮二院借一台DR，急诊要用。",
                "{\"intent\":\"BORROW_APPLY\",\"fields\":{\"borrowerHospitalName\":\"Second Central Hospital\",\"deviceKeyword\":\"DR\",\"reason\":\"急诊要用\"},\"missingFields\":[\"deviceCode\",\"lenderHospitalName\",\"expectedReturnDate\"],\"suggestedAction\":\"ASK_CLARIFICATION\",\"confidence\":0.76}");

        StringBuilder userPrompt = new StringBuilder();
        userPrompt.append("请解析下面这次用户输入，并只返回 JSON 对象。\n");
        userPrompt.append("当前登录用户: ").append(nullToEmpty(currentUser.getUsername())).append("\n");
        userPrompt.append("当前角色: ").append(nullToEmpty(currentUser.getRole())).append("\n");
        userPrompt.append("当前机构ID: ").append(currentUser.getOrgId()).append("\n");
        userPrompt.append("当前机构名称: ").append(nullToEmpty(currentUser.getOrgName())).append("\n");
        userPrompt.append("当前页面: ").append(nullToEmpty(request.getTitle())).append(" / ").append(nullToEmpty(request.getPage())).append("\n");
        userPrompt.append("当前路径: ").append(nullToEmpty(request.getPath())).append("\n");
        userPrompt.append("用户输入: ").append(request.getMessage());
        messages.add(message("user", userPrompt.toString()));
        return messages;
    }

    private String systemPrompt() {
        return "你是医疗器械流转多方查验平台的 AI 自动填单助手。必须只输出合法 JSON，不要 Markdown，不要解释。\n"
                + "你的任务是把用户自然语言解析成表单建议，不直接提交业务。\n"
                + "固定 schema: {\"intent\":\"DEVICE_REGISTER|PURCHASE_APPLY|BORROW_APPLY|REGULATE_QUERY|UNKNOWN\",\"fields\":{},\"missingFields\":[],\"suggestedAction\":\"APPLY_TO_FORM|ASK_CLARIFICATION\",\"confidence\":0.0}\n"
                + "DEVICE_REGISTER fields 可包含: deviceCode, deviceName, deviceType, model, manufacturer, supplierName, batchNo, serialNo, productionDate, validUntil, maintenanceStatus。\n"
                + "PURCHASE_APPLY fields 可包含: deviceCode, deviceKeyword, supplierName, hospitalName, remark。\n"
                + "BORROW_APPLY fields 可包含: deviceCode, deviceKeyword, lenderHospitalName, borrowerHospitalName, reason, expectedReturnDate。\n"
                + "REGULATE_QUERY fields 可包含: queryType, deviceCode, txHash, orgName, eventType, startTime, endTime, timeRange, flowId, chainStatus。\n"
                + "已知机构别名: 医院A/一院/第一医院=First Peoples Hospital; 医院B/二院/第二医院=Second Central Hospital; 医院C/三院/第三医院=Third Rehabilitation Hospital; 华康/华康医疗=Huakang Medical Supply Co Ltd; 瑞源/瑞源生物=Ruiyuan Biomed Tech Co Ltd。\n"
                + "规则: 不要编造设备编号、txHash、序列号、生产日期；缺字段写入 missingFields；字段足够打开表单就 APPLY_TO_FORM，否则 ASK_CLARIFICATION；日期能明确换成 YYYY-MM-DD，不能明确就保留原文。";
    }

    private void addExample(List<Map<String, String>> messages, String user, String assistant) {
        messages.add(message("user", user));
        messages.add(message("assistant", assistant));
    }

    private Map<String, String> message(String role, String content) {
        Map<String, String> message = new LinkedHashMap<>();
        message.put("role", role);
        message.put("content", content);
        return message;
    }

    private Map<String, Object> responseFormat() {
        Map<String, Object> format = new LinkedHashMap<>();
        format.put("type", "json_object");
        return format;
    }

    private AiFormFillResponse parse(String content) {
        try {
            return objectMapper.readValue(content, AiFormFillResponse.class);
        } catch (IOException e) {
            throw new BizException(502, "AI 返回内容不是合法 JSON：" + trim(content));
        }
    }

    private void normalize(AiFormFillResponse response) {
        if (!StringUtils.hasText(response.getIntent())) {
            response.setIntent("UNKNOWN");
        }
        if (response.getFields() == null) {
            response.setFields(new LinkedHashMap<>());
        }
        if (response.getMissingFields() == null) {
            response.setMissingFields(new ArrayList<>());
        }
        if (!StringUtils.hasText(response.getSuggestedAction())) {
            response.setSuggestedAction(response.getMissingFields().isEmpty() ? "APPLY_TO_FORM" : "ASK_CLARIFICATION");
        }
    }

    private String nullToEmpty(Object value) {
        return value == null ? "" : String.valueOf(value);
    }

    private String trim(String value) {
        if (value == null) {
            return "";
        }
        return value.length() > 240 ? value.substring(0, 240) + "..." : value;
    }
}
