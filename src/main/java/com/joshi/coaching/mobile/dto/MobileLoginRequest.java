package com.joshi.coaching.mobile.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class MobileLoginRequest {
    @NotBlank @Email @Size(max=160) private String email;
    @NotBlank @Size(max=72) private String password;
    public String getEmail(){ return email; }
    public void setEmail(String email){ this.email=email; }
    public String getPassword(){ return password; }
    public void setPassword(String password){ this.password=password; }
}
