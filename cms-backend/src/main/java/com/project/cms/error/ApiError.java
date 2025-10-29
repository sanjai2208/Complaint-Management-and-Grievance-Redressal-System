package com.project.cms.error;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
public class ApiError {
    private String timeStamp;
    private String path;
    private int status;
    private String code;
    private String message;
    private List<String> details = new ArrayList<>();

    public ApiError() {}

    public ApiError(String path, int status, String code, String message) {
        this.timeStamp = Instant.now().toString();
        this.path = path;
        this.status = status;
        this.code = code;
        this.message = message;
    }

    public String getTimestamp() { return timeStamp; }
    public String getPath() { return path; }
    public int getStatus() { return status; }
    public String getCode() { return code; }
    public String getMessage() { return message; }
    public List<String> getDetails() { return details; }

    public void setTimestamp(String timestamp) { this.timeStamp = timestamp; }
    public void setPath(String path) { this.path = path; }
    public void setStatus(int status) { this.status = status; }
    public void setCode(String code) { this.code = code; }
    public void setMessage(String message) { this.message = message; }
    public void setDetails(List<String> details) { this.details = details; }

    public ApiError addDetail(String detail) { this.details.add(detail); return this; }


}
