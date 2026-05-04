package com.example.postsapi.model;

/**
 * Generic API response wrapper — standardizes every endpoint's JSON envelope.
 *
 * Every response from this service follows the same shape:
 * {
 *   "success": true,
 *   "message": "Posts fetched successfully",
 *   "data": { ... }
 * }
 *
 * This makes it trivial for front-end teams and API consumers to handle
 * success and error states without parsing different response shapes.
 *
 * @param <T>  The type of the payload stored in "data"
 */
public class ApiResponse<T> {

    private boolean success;
    private String  message;
    private T       data;

    // ── Constructors ───────────────────────────────────────────────────

    public ApiResponse() {}

    public ApiResponse(boolean success, String message, T data) {
        this.success = success;
        this.message = message;
        this.data    = data;
    }

    // ── Static factory helpers (mirrors Q2 ApiResponse pattern) ────────

    public static <T> ApiResponse<T> ok(String message, T data) {
        return new ApiResponse<>(true, message, data);
    }

    public static <T> ApiResponse<T> error(String message) {
        return new ApiResponse<>(false, message, null);
    }

    // ── Getters & Setters ──────────────────────────────────────────────

    public boolean isSuccess()       { return success; }
    public void setSuccess(boolean s){ this.success = s; }
    public String getMessage()       { return message; }
    public void setMessage(String m) { this.message = m; }
    public T getData()               { return data; }
    public void setData(T data)      { this.data = data; }
}
