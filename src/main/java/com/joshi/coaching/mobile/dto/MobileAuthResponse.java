package com.joshi.coaching.mobile.dto;

import com.joshi.coaching.model.UserAccount;
import java.time.Instant;

public class MobileAuthResponse {
    private final String accessToken; private final String tokenType="Bearer"; private final long expiresIn;
    private final String userId,email,fullName,role; private final boolean teacherAccessEnabled; private final Instant issuedAt;
    public MobileAuthResponse(String token,long expiresIn,UserAccount u){this.accessToken=token;this.expiresIn=expiresIn;this.userId=u.getId();this.email=u.getEmail();this.fullName=u.getFullName();this.role=u.getRole().name();this.teacherAccessEnabled=u.isTeacherAccessEnabled();this.issuedAt=Instant.now();}
    public String getAccessToken(){return accessToken;} public String getTokenType(){return tokenType;} public long getExpiresIn(){return expiresIn;} public String getUserId(){return userId;} public String getEmail(){return email;} public String getFullName(){return fullName;} public String getRole(){return role;} public boolean isTeacherAccessEnabled(){return teacherAccessEnabled;} public Instant getIssuedAt(){return issuedAt;}
}
