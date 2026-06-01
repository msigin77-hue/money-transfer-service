package ru.netology.model;

import jakarta.validation.constraints.NotBlank;
import com.fasterxml.jackson.annotation.JsonProperty;

public class ConfirmRequest {

    @NotBlank(message = "Operation ID is required")
    @JsonProperty("operationId")
    private String operationId;

    @NotBlank(message = "Code is required")
    private String code;

    public String getOperationId() {
        return operationId;
    }

    public void setOperationId(String operationId) {
        this.operationId = operationId;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }
}