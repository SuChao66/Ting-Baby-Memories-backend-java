package com.tingbaby.memories.model.vo.user;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * author: suchao
 * date: 2026/12/07
 * 返回给前端的用户信息。没有 password / openid / isDeleted，实体有的字段这里不一定有。
 * 只有字段，不带方法。
 */
@Data
public class UserInfoResponse {

    @Schema(description = "用户 id")
    private Long id;

    @Schema(description = "昵称")
    private String nickname;

    @Schema(description = "头像")
    private String avatarUrl;

    @Schema(description = "性别")
    private Integer gender;

    @Schema(description = "手机号")
    private String phone;

    @Schema(description = "生日")
    private LocalDate birthday;

    @Schema(description = "是否设置过密码")
    private Boolean hasPassword;

    @Schema(description = "注册时间")
    private LocalDateTime createdAt;
}
