package ru.netology.model;

import com.fasterxml.jackson.annotation.JsonProperty;

public class OperationResponse {

    @JsonProperty("operationId")
    private String operationId;

    public OperationResponse(String operationId) {
        this.operationId = operationId;
    }

    public String getOperationId() {
        return operationId;
    }

    public void setOperationId(String operationId) {
        this.operationId = operationId;
    }
}