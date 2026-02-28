package com.org.after.controller;

import lombok.Data;

@Data
public class LoginDTO {
    private String username;
    private String password;
    private Integer userType;
}