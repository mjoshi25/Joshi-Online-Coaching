package com.joshi.coaching.dto;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class RegistrationForm {
    @NotBlank @Size(max=100) private String fullName;
    @NotBlank @Email @Size(max=160) private String email;
    @NotBlank @Size(min=8,max=72) private String password;
    @Size(max=20) private String mobile;
    private boolean termsAccepted;
    @jakarta.validation.constraints.Size(max=40) private String referralCode;
    public String getFullName(){return fullName;} public void setFullName(String v){fullName=v;}
    public String getEmail(){return email;} public void setEmail(String v){email=v;}
    public String getPassword(){return password;} public void setPassword(String v){password=v;}
    public String getMobile(){return mobile;} public void setMobile(String v){mobile=v;}
    @AssertTrue(message="You must agree to the Terms & Conditions before registering.")
    public boolean isTermsAccepted(){return termsAccepted;} public void setTermsAccepted(boolean v){termsAccepted=v;}
    public String getReferralCode(){return referralCode;} public void setReferralCode(String v){referralCode=v;}
}
