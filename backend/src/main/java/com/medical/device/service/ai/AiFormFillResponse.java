package com.medical.device.service.ai;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class AiFormFillResponse {

    private String intent = "UNKNOWN";
    private Map<String, Object> fields = new LinkedHashMap<>();
    private List<String> missingFields = new ArrayList<>();
    private String suggestedAction = "ASK_CLARIFICATION";
    private double confidence = 0.0;
    private String raw = "";
}
