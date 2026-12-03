package com.tingbaby.memories.module.user.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;

import lombok.Data;
import lombok.ToString;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 用户实体，对应表 t_user。字段驼峰，MP 自动映射到下划线列。
 * 实体永远不直接返回给前端（有 password），响应一律走 dto。
 */
@Data
@TableName("t_user")
public class User {

    /** 主键。ASSIGN_ID = MP 用雪花算法生成 19 位 Long，insert 后自动回填到这个字段 */
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    private String openid;

    private String unionid;

    private String username;

    /** BCrypt 哈希，未设置密码为 null */
    /** 排除password，避免打印日志暴露密码 */
    @ToString.Exclude
    private String password;

    private String nickname;

    private String avatarUrl;

    /** 0 女 1 男 */
    private Integer gender;

    private String phone;

    private LocalDate birthday;

    /** 0 禁用 1 正常 */
    private Integer status;

    /** 改密/重置/登出 +1，旧 token 失效 */
    private Integer passwordVersion;

    private LocalDateTime lastLoginAt;

    /** 逻辑删除，不是删除数据库中的值。加了注解后：查询自动追加 is_deleted=0，deleteById 变成 UPDATE */
    @TableLogic
    private Integer isDeleted;

    /** 由数据库默认值生成，insert 后对象里是 null，要拿到得再查一次 */
    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

}
 