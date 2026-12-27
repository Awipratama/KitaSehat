package com.kitasehat.app.model;

import java.util.List;
import java.util.Map;

public class ErrorResponse {
    private String message;
    private Map<String, List<String>> errors;

    public String getMessage() { return message; }

    public String getFirstError(String field) {
        if (errors == null) return null;
        List<String> list = errors.get(field);
        return (list == null || list.isEmpty()) ? null : list.get(0);
    }
}