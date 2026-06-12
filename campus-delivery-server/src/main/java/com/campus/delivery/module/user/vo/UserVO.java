package com.campus.delivery.module.user.vo;

import lombok.Data;

@Data
public class UserVO {

    private Long id;
    private String username;
    private String phone;
    private Integer userType;
    private String nickname;
    private String avatar;
    private Integer status;
}
