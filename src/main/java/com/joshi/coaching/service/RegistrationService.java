package com.joshi.coaching.service;

import com.joshi.coaching.dto.RegistrationForm;
import com.joshi.coaching.model.Role;
import com.joshi.coaching.model.UserAccount;
import com.joshi.coaching.repository.UserAccountRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import java.time.Instant;

@Service
public class RegistrationService {
    private final UserAccountRepository users; private final PasswordEncoder encoder;
    public RegistrationService(UserAccountRepository users, PasswordEncoder encoder) { this.users=users; this.encoder=encoder; }
    public void registerCustomer(RegistrationForm form) {
        String email=form.getEmail().trim().toLowerCase();
        if(users.existsByEmailIgnoreCase(email)) throw new IllegalArgumentException("An account with this email already exists.");
        if(!form.isTermsAccepted()) throw new IllegalArgumentException("You must agree to the Terms & Conditions before registering.");
        UserAccount account=new UserAccount(); account.setFullName(form.getFullName().trim()); account.setEmail(email);
        account.setMobile(form.getMobile()==null?"":form.getMobile().trim()); account.setPassword(encoder.encode(form.getPassword()));
        account.setRole(Role.ROLE_CUSTOMER);
        account.setTermsAccepted(true); account.setAcceptedTermsVersion("1.0"); account.setTermsAcceptedAt(Instant.now());
        UserAccount saved=users.save(account); if(saved==null || !StringUtils.hasText(saved.getId())) throw new IllegalStateException("The database did not confirm account creation. Please retry.");
    }
}
