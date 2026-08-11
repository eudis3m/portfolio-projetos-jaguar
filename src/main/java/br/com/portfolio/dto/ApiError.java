package br.com.portfolio.dto;

public class ApiError {
    private final long timestamp;
    private final int status;
    private final String code;
    private final String message;

    public ApiError(int status, String code, String message) {
        this.timestamp = System.currentTimeMillis();
        this.status = status;
        this.code = code;
        this.message = message;
    }

    public long getTimestamp() { return timestamp; }
    public int getStatus() { return status; }
    public String getCode() { return code; }
    public String getMessage() { return message; }
}

