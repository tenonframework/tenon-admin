package org.tenonframework.admin.common;

import java.util.Collections;

/**
 * Unified response envelope matching the shadcn-vue-admin IResponse contract.
 */
public class ApiResponse<T> {

    private T data;
    private Object extra;
    private int code;
    private String message;
    private boolean success;

    public ApiResponse() {
    }

    public ApiResponse(int code, String message, boolean success, T data, Object extra) {
        this.code = code;
        this.message = message;
        this.success = success;
        this.data = data;
        this.extra = extra == null ? Collections.emptyMap() : extra;
    }

    public static <T> ApiResponse<T> ok(T data) {
        return new ApiResponse<>(200, "ok", true, data, null);
    }

    public static <T> ApiResponse<T> ok(T data, Object extra) {
        return new ApiResponse<>(200, "ok", true, data, extra);
    }

    public static <T> ApiResponse<T> fail(int code, String message) {
        return new ApiResponse<>(code, message, false, null, null);
    }

    public T getData() {
        return data;
    }

    public void setData(T data) {
        this.data = data;
    }

    public Object getExtra() {
        return extra;
    }

    public void setExtra(Object extra) {
        this.extra = extra;
    }

    public int getCode() {
        return code;
    }

    public void setCode(int code) {
        this.code = code;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public boolean isSuccess() {
        return success;
    }

    public void setSuccess(boolean success) {
        this.success = success;
    }
}
