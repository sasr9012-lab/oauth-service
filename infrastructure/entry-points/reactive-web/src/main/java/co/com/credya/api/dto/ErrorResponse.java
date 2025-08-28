package co.com.credya.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.OffsetDateTime;

@Schema(name = "ErrorResponse", description = "Standard error payload")
public class ErrorResponse {
    @Schema(example = "2025-01-01T12:34:56.000Z")
    private OffsetDateTime timestamp;
    @Schema(example = "400")
    private int status;
    @Schema(example = "BAD_REQUEST")
    private String error;
    @Schema(example = "Invalid request body or parameters.")
    private String message;
    @Schema(example = "/api/v1/usuarios")
    private String path;

    public OffsetDateTime getTimestamp() { return timestamp; }
    public void setTimestamp(OffsetDateTime timestamp) { this.timestamp = timestamp; }
    public int getStatus() { return status; }
    public void setStatus(int status) { this.status = status; }
    public String getError() { return error; }
    public void setError(String error) { this.error = error; }
    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
    public String getPath() { return path; }
    public void setPath(String path) { this.path = path; }
}

