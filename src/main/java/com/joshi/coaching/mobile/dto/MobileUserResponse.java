package com.joshi.coaching.mobile.dto;
import com.joshi.coaching.model.UserAccount;
public class MobileUserResponse {
 private final String userId,email,fullName,mobile,role,profileImageUrl; private final boolean teacherAccessEnabled;
 public MobileUserResponse(UserAccount u){userId=u.getId();email=u.getEmail();fullName=u.getFullName();mobile=u.getMobile();role=u.getRole().name();profileImageUrl=u.getProfileImageUrl();teacherAccessEnabled=u.isTeacherAccessEnabled();}
 public String getUserId(){return userId;} public String getEmail(){return email;} public String getFullName(){return fullName;} public String getMobile(){return mobile;} public String getRole(){return role;} public String getProfileImageUrl(){return profileImageUrl;} public boolean isTeacherAccessEnabled(){return teacherAccessEnabled;}
}
