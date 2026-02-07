package com.vehiclesales.web.response;

import java.time.LocalDateTime;

public class ApiResponse<T> {
    private LocalDateTime timestamp;
    private String path;
    private T data;
    private ApiError error;

    public ApiResponse() {
    }

    public ApiResponse(LocalDateTime timestamp, String path, T data, ApiError error) {
        this.timestamp = timestamp;
        this.path = path;
        this.data = data;
        this.error = error;
    }

    public static <T> ApiResponseBuilder<T> builder() {
        return new ApiResponseBuilder<>();
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
    }

    public String getPath() {
        return path;
    }

    public void setPath(String path) {
        this.path = path;
    }

    public T getData() {
        return data;
    }

    public void setData(T data) {
        this.data = data;
    }

    public ApiError getError() {
        return error;
    }

    public void setError(ApiError error) {
        this.error = error;
    }

    public static class ApiError {
        private String code;
        private String message;
        private Object details;

        public ApiError() {
        }

        public ApiError(String code, String message, Object details) {
            this.code = code;
            this.message = message;
            this.details = details;
        }

        public static ApiErrorBuilder builder() {
            return new ApiErrorBuilder();
        }

        public String getCode() {
            return code;
        }

        public void setCode(String code) {
            this.code = code;
        }

        public String getMessage() {
            return message;
        }

        public void setMessage(String message) {
            this.message = message;
        }

        public Object getDetails() {
            return details;
        }

        public void setDetails(Object details) {
            this.details = details;
        }

        public static class ApiErrorBuilder {
            private String code;
            private String message;
            private Object details;

            ApiErrorBuilder() {
            }

            public ApiErrorBuilder code(String code) {
                this.code = code;
                return this;
            }

            public ApiErrorBuilder message(String message) {
                this.message = message;
                return this;
            }

            public ApiErrorBuilder details(Object details) {
                this.details = details;
                return this;
            }

            public ApiError build() {
                return new ApiError(code, message, details);
            }
        }
    }

    public static class ApiResponseBuilder<T> {
        private LocalDateTime timestamp;
        private String path;
        private T data;
        private ApiError error;

        ApiResponseBuilder() {
        }

        public ApiResponseBuilder<T> timestamp(LocalDateTime timestamp) {
            this.timestamp = timestamp;
            return this;
        }

        public ApiResponseBuilder<T> path(String path) {
            this.path = path;
            return this;
        }

        public ApiResponseBuilder<T> data(T data) {
            this.data = data;
            return this;
        }

        public ApiResponseBuilder<T> error(ApiError error) {
            this.error = error;
            return this;
        }

        public ApiResponse<T> build() {
            return new ApiResponse<>(timestamp, path, data, error);
        }
    }

    public static <T> ApiResponse<T> success(T data, String path) {
        return ApiResponse.<T>builder()
                .timestamp(LocalDateTime.now())
                .path(path)
                .data(data)
                .build();
    }

    public static ApiResponse<Void> error(String code, String message, Object details, String path) {
        return ApiResponse.<Void>builder()
                .timestamp(LocalDateTime.now())
                .path(path)
                .error(ApiError.builder()
                        .code(code)
                        .message(message)
                        .details(details)
                        .build())
                .build();
    }
}
