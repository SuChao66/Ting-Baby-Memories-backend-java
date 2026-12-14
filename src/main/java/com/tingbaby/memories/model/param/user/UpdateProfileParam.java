package com.tingbaby.memories.model.param.user;

import java.time.LocalDate;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * author: suchao
 * date: 2026/12/14
 * 更新用户信息
 */
@Data
public class UpdateProfileParam {

    /** 昵称nickname，最长20个字符（1-20） */
    @NotBlank(message = "昵称不能为空")
    @Size(max=20, message="昵称最长20个字符")
    private String nickname;

    /** 性别：0 女 1 男，没选传 null */
    @Min(value = 0, message = "性别参数不正确")
    @Max(value = 1, message = "性别参数不正确")
    private Integer gender;

    /** birthday: 不能是未来，可以为null */
    @PastOrPresent(message = "生日不能是未来的日期")
    private LocalDate birthday;

    /** 头像url：avatarUrl */
    @Size(max=255, message="头像url最长255个字符")
    private String avatarUrl;
}
