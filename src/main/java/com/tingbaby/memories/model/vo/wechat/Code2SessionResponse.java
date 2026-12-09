package com.tingbaby.memories.model.vo.wechat;

import lombok.Data;

/**
 * author: suchao
 * date: 2026/12/08
 * 微信 code2session 接口的返回。成功时有 openid，失败时有 errcode/errmsg。
 * 这个类只给 WechatService 用，不返回给前端。
 */
@Data
public class Code2SessionResponse {
    /** 用户在当前小程序里的唯一标识 */
    private String openid;

    /** 微信开放平台的统一id，没绑定开放平台时为null */
    private String unionid;

    /** 错误码,成功时没有这个字段 */
    private Integer errcode;

    /** 错误说明。成功时没有这个字段 */
    private String errmsg;
}
