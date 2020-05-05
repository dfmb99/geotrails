package com.example.geotrails.Entities;

public class LoginUtil {

    private String username;
    private String password;

    public LoginUtil(String username, String pwd) {
        this.username = username;
        this.password = pwd;
    }

    public boolean isValid() {
        return !username.isEmpty() && !password.isEmpty();
    }

    public String getUsername() {
        return username;
    }

    public String getPwd() {
        return password;
    }
}
