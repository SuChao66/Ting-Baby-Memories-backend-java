package com.tingbaby.memories.common.exception;

import com.tingbaby.memories.common.response.ResponseCode;
import lombok.Getter;

/**
 * 业务异常：代码里任何地方"业务走不下去"就 new 一个抛出去，不用一路 return。
 * GlobalExceptionHandler 会统一接住，变成 {code, message, data:null}。
 */
@Getter
public class BusinessException extends RuntimeException {

    /**
     * 构造方法——名字和类名一模一样、没有返回类型，只在 new 的时候用
     */

    // 被 final 修饰的成员变量，只能赋值一次，赋值之后就不能再修改了。
    private final ResponseCode code;
    // 真正的 HTTP 状态码：业务错误默认 200（前端按 body.code 判断），鉴权错误才用 401/403
    private final int httpStatus;

    // 构造函数：参数和父类一样，但多了一个 httpStatus
    public BusinessException(ResponseCode code, String message, int httpStatus) {
        super(message);
        this.code = code;
        this.httpStatus = httpStatus;
    }

    /** 构造函数，业务错误：HTTP 200 + body.code */
    public BusinessException(ResponseCode code, String message) {
        // this(...) 带括号 = "调用本类的另一个构造方法"。
        // 规则：必须是构造方法的第一行。
        this(code, message, 200);
    }

    /** 错误请求 */
    public static BusinessException badRequest(String message) {
        return new BusinessException(ResponseCode.BAD_REQUEST, message);
    }

    /** 未授权 */
    public static BusinessException unauthorized(String message) {
        return new BusinessException(ResponseCode.UNAUTHORIZED, message, 401);
    }

    /** 禁止访问 */
    public static BusinessException forbidden(String message) {
        return new BusinessException(ResponseCode.FORBIDDEN, message, 403);
    }

    /** 资源不存在 */
    public static BusinessException notFound(String message) {
        return new BusinessException(ResponseCode.NOT_FOUND, message);
    }

    /** 服务器内部错误：HTTP 500 */
    public static BusinessException serverError(String message) {
        return new BusinessException(ResponseCode.SERVER_ERROR, message, 500);
    }
}
