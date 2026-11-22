package com.tzfun.user.dto;

import lombok.Data;

/**
 * 修改用户资料入参（全量更新，前端传当前值）。
 */
@Data
public class UserUpdateDTO {

    private String name;
    private String phone;
    private String licenseNo;
    private String idcardNo;
    private String avatar;
}
