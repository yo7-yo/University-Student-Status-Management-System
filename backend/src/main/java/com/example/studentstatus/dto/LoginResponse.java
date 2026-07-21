package com.example.studentstatus.dto;

import com.example.studentstatus.entity.UserAccount;

public class LoginResponse {
    public String token;
    public UserAccount user;

    public LoginResponse(String token, UserAccount user) {
        this.token = token;
        this.user = user;
    }
}
