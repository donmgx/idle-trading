package com.idle.user.domain.vo;

import lombok.Data;

@Data
public class UserVO {
    private Long id;
    private String userName;
    private String icon;
    private Integer balance;
}
