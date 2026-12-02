package com.tingbaby.memories.common.response;

/**
 * 统一响应体。所有接口永远返回这三个字段，data 没内容时为 null。
 * record 是 Java 16 语法：这一行等于写好了构造器 + getter + equals/hashCode/toString。
 */
public record ApiResponse<T>(int code, String message, T data) {

    /** 成功，无数据 */
    public static ApiResponse<Void> ok() {
        return ok(null, "success");
    }

    /** 成功，带数据，message 固定 "success" */
    public static <T> ApiResponse<T> ok(T data) {
        return ok(data, "success");
    }

    /** 成功，带数据和自定义文案，比如：“修改密码成功” */
    public static <T> ApiResponse<T> ok(T data, String message) {
        // 从左往右拆开读：
        //   ResponseCode      枚举类型（一个特殊的类）
        //   .SUCCESS          它的一个固定实例，相当于 new ResponseCode(0, "success")
        //   .getCode()        取这个实例内部的私有字段 code，结果就是 0
        // 不直接写 0：避免魔法数字散落各处，改码表只需改 ResponseCode 一处
        return new ApiResponse<>(ResponseCode.SUCCESS.getCode(), message, data);
    }

    /** 失败，data 固定 null。泛型是为了在任何 ApiResponse<Xxx> 的返回位置都能直接调用 */
    public static <T> ApiResponse<T> error(ResponseCode code, String message) {
        // 参数 code 本身就是枚举实例，同样用 getCode() 取出数字
        return new ApiResponse<>(code.getCode(), message, null);
    }
}