package com.joshi.coaching.mobile.service;

import com.joshi.coaching.dto.RegistrationForm;
import com.joshi.coaching.mobile.dto.*;
import com.joshi.coaching.mobile.security.MobileJwtService;
import com.joshi.coaching.model.*;
import com.joshi.coaching.repository.UserAccountRepository;
import com.joshi.coaching.service.RegistrationService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.dao.DuplicateKeyException;

@Service
public class MobileAuthService {
 private final UserAccountRepository users; private final PasswordEncoder passwords; private final RegistrationService registrations; private final MobileJwtService jwt;
 public MobileAuthService(UserAccountRepository users,PasswordEncoder passwords,RegistrationService registrations,MobileJwtService jwt){this.users=users;this.passwords=passwords;this.registrations=registrations;this.jwt=jwt;}
 public MobileAuthResponse login(MobileLoginRequest request){UserAccount u=users.findByEmailIgnoreCase(request.getEmail().trim()).orElseThrow(()->new IllegalArgumentException("Invalid email or password."));if(!u.isEnabled()||!passwords.matches(request.getPassword(),u.getPassword()))throw new IllegalArgumentException("Invalid email or password.");if(u.getRole()==Role.ROLE_ADMIN)throw new IllegalArgumentException("Admin access is available through the web dashboard.");return new MobileAuthResponse(jwt.createToken(u),jwt.getExpirySeconds(),u);}
 public void register(MobileRegisterRequest r){RegistrationForm f=new RegistrationForm();f.setFullName(r.getFullName());f.setEmail(r.getEmail());f.setPassword(r.getPassword());f.setMobile(r.getMobile());f.setTermsAccepted(r.isTermsAccepted());registrations.registerCustomer(f);}

 public MobileUserResponse current(String email){UserAccount u=users.findByEmailIgnoreCase(email).orElseThrow(()->new IllegalArgumentException("Account not found."));return new MobileUserResponse(u);}
}
