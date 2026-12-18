package com.joshi.coaching.security;

import com.joshi.coaching.model.UserAccount;
import com.joshi.coaching.repository.UserAccountRepository;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class CoachingUserDetailsService implements UserDetailsService {
    private final UserAccountRepository users;

    public CoachingUserDetailsService(UserAccountRepository users) {
        this.users = users;
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        UserAccount account = users.findByEmailIgnoreCase(username.trim())
                .orElseThrow(() -> new UsernameNotFoundException("Account not found"));
        java.util.List<String> authorities = new java.util.ArrayList<>();
        authorities.add(account.getRole().name());
        if (account.isTeacherAccessEnabled() && account.getRole() == com.joshi.coaching.model.Role.ROLE_CUSTOMER) {
            authorities.add("ROLE_TEACHER");
        }
        return User.withUsername(account.getEmail())
                .password(account.getPassword())
                .authorities(authorities.toArray(String[]::new))
                .disabled(!account.isEnabled())
                .build();
    }
}
