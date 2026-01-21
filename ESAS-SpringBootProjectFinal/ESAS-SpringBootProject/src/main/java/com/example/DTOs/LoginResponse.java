package com.example.DTOs;

import lombok.Data;
import lombok.Getter;
import lombok.Setter;

@Data
public class LoginResponse {
    private String token;
    public LoginResponse(String token){
        this.token = token;
    }
}
