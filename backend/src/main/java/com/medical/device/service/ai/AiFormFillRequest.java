package com.medical.device.service.ai;

import lombok.Data;

import javax.validation.constraints.NotBlank;

@Data
public class AiFormFillRequest {

    @NotBlank(message = "请输入要解析的内容")
    private String message;

    private String page;
    private String path;
    private String title;
}
