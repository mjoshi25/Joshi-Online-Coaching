package com.joshi.coaching.service;

import com.joshi.coaching.dto.RegistrationForm;
import com.joshi.coaching.model.Role;
import com.joshi.coaching.model.UserAccount;
import com.joshi.coaching.repository.UserAccountRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import java.time.Instant;
import com.joshi.coaching.marketing.ReferralInviteRepository;
import com.joshi.coaching.marketing.ReferralSignup;

@Service
public class RegistrationService {
    private final UserAccountRepository users; private final PasswordEncoder encoder; private final ReferralInviteRepository referralInvites; private final com.joshi.coaching.marketing.ReferralSignupRepository referralSignups;
    public RegistrationService(UserAccountRepository users, PasswordEncoder encoder, ReferralInviteRepository referralInvites, com.joshi.coaching.marketing.ReferralSignupRepository referralSignups) { this.users=users; this.encoder=encoder; this.referralInvites=referralInvites; this.referralSignups=referralSignups; }
    public void registerCustomer(RegistrationForm form) {
        String email=form.getEmail().trim().toLowerCase();
        if(users.existsByEmailIgnoreCase(email)) throw new IllegalArgumentException("An account with this email already exists.");
        if(!form.isTermsAccepted()) throw new IllegalArgumentException("You must agree to the Terms & Conditions before registering.");
        UserAccount account=new UserAccount(); account.setFullName(form.getFullName().trim()); account.setEmail(email);
        account.setMobile(form.getMobile()==null?"":form.getMobile().trim()); account.setPassword(encoder.encode(form.getPassword()));
        account.setRole(Role.ROLE_CUSTOMER);
        account.setTermsAccepted(true); account.setAcceptedTermsVersion("1.0"); account.setTermsAcceptedAt(Instant.now());
        UserAccount saved=users.save(account); if(saved==null || !StringUtils.hasText(saved.getId())) throw new IllegalStateException("The database did not confirm account creation. Please retry.");
        if(StringUtils.hasText(form.getReferralCode())) {
            try {
                referralInvites.findByCodeIgnoreCase(form.getReferralCode().trim()).filter(invite -> !saved.getId().equals(invite.getReferrerUserId())).ifPresent(invite -> {
                    ReferralSignup signup=new ReferralSignup(); signup.setReferralCode(invite.getCode()); signup.setReferrerUserId(invite.getReferrerUserId()); signup.setReferredUserId(saved.getId()); referralSignups.save(signup);
                });
            } catch (org.springframework.dao.DataAccessException referralError) {
                org.slf4j.LoggerFactory.getLogger(RegistrationService.class).warn("Account registered but referral attribution could not be saved.", referralError);
            }
        }
    }
}
