package com.tingbaby.memories.common.response;

/**
 * 业务码表：所有接口返回的 body.code 都从这里取，前端按数字判断。
 * 注意 code 和 HTTP 状态码不是一回事：业务错误 HTTP 恒为 200，code 才是真实结果。
 */
public enum ResponseCode {
    SUCCESS(0, "success"),
    BAD_REQUEST(400, "请求错误"),
    UNAUTHORIZED(401, "未授权"),
    FORBIDDEN(403, "禁止访问"),
    NOT_FOUND(404, "资源不存在"),
    METHOD_NOT_ALLOWED(405, "请求方法不支持"),
    RATE_LIMIT(429, "请求过于频繁"),
    SERVER_ERROR(500, "服务器内部错误"); 

    private final int code;
    private final String message;

    ResponseCode(int code, String message) {
        this.code = code;
        this.message = message;
    }

    public int getCode() {
        return code;
    }

    public String getMessage() {
        return message;
    }
}
