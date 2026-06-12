package com.campus.delivery.module.user.vo;

import java.math.BigDecimal;

public class LoginVO {

    private String token;
    private UserVO user;
    private BigDecimal balance;

    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }

    public UserVO getUser() {
        return user;
    }

    public void setUser(UserVO user) {
        this.user = user;
    }

    public BigDecimal getBalance() {
        return balance;
    }

    public void setBalance(BigDecimal balance) {
        this.balance = balance;
    }
}
