package com.tingbaby.memories.common.exception;

import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import com.tingbaby.memories.common.response.ApiResponse;
import com.tingbaby.memories.common.response.ResponseCode;

import lombok.extern.slf4j.Slf4j;
import java.util.stream.Collectors;

/**
 * 全局异常处理：Controller 里抛出的任何异常都在这里接住，统一变成 ApiResponse。
 * @RestControllerAdvice = 对所有 Controller 全局生效的"异常接住器"，返回值自动转 JSON
 */
@RestControllerAdvice 
@Slf4j
public class GlobalExceptionHandler {
    /** 业务异常：按异常里指定的 HTTP 状态返回（默认 200）。用 info 不用 error：用户输错了不是系统故障 */
    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<ApiResponse<Void>> handleBusiness(BusinessException e) {
        log.info("业务异常 code={} message={}", e.getCode(), e.getMessage());

        return ResponseEntity.status(e.getHttpStatus()).body(ApiResponse.error(e.getCode(), e.getMessage()));
    }

    /** @Valid 参数校验失败：HTTP 400，多条错误用 "; " 拼接（对齐原 Node 的 validateMiddleware） */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiResponse<Void>> handleMethodArgumentNotValid(MethodArgumentNotValidException e) {
        // Stream 流水线，从左往右读：
        //   getBindingResult().getFieldErrors()   List<FieldError>，所有字段错误，可能多条
        //   .stream()                              列表变成"传送带"，元素一个个往后送
        //   .map(FieldError::getDefaultMessage)    每个元素变形：FieldError → 它的提示文案
        //                                           :: 是方法引用，等价于 fe -> fe.getDefaultMessage()
        //   .collect(Collectors.joining(";"))      传送带尽头收集，用 ; 拼成一个字符串
        // 例：用户名空 + 密码太短 → "用户名不能为空;密码至少6位"
        String message = e.getBindingResult().getFieldErrors().stream()
                .map(FieldError::getDefaultMessage).collect(Collectors.joining(";"));
        
        return ResponseEntity.badRequest().body(ApiResponse.error(ResponseCode.BAD_REQUEST, message));
    }

    /** 请求体不是合法 JSON：HTTP 400  */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ApiResponse<Void>> handleUnreadable(HttpMessageNotReadableException e) {
        return ResponseEntity.badRequest().body(ApiResponse.error(ResponseCode.BAD_REQUEST, "请求体格式错误"));
    }

    /** 路径不存在：HTTP 404。Boot 3.2 起静态资源找不到也抛这个，不用额外配置 */
    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<ApiResponse<Void>> handleNotFound(NoResourceFoundException e) {
        return ResponseEntity.status(404).body(ApiResponse.error(ResponseCode.NOT_FOUND, "接口不存在"));
    }

    /** 请求方法不对（对 GET 接口发 POST）：HTTP 405 */
    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<ApiResponse<Void>> handleMethodNotAllowed(HttpRequestMethodNotSupportedException e) {
        return ResponseEntity.status(405).body(ApiResponse.error(ResponseCode.METHOD_NOT_ALLOWED, "请求方法不支持"));
    }

    /** 兜底：任何没预料到的异常，对外只给通用文案，详细堆栈进日志 */
    @ExceptionHandler (Exception.class)
    public ResponseEntity<ApiResponse<Void>> handleOther(Exception e) {
        log.error("未捕获异常", e);

        return ResponseEntity.status(500).body(ApiResponse.error(ResponseCode.SERVER_ERROR, "服务器内部错误"));
    }

}
