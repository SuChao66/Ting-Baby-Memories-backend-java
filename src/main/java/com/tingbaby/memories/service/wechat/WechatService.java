package com.tingbaby.memories.service.wechat;

public interface WechatService {
    /** 用 wx.login 拿到的 code 换 openid，失败抛 BusinessException */
    String codeToOpenid(String code);
}
