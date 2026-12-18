package com.joshi.coaching.controller;

import com.joshi.coaching.model.UserAccount;
import com.joshi.coaching.repository.UserAccountRepository;
import java.security.Principal;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

@ControllerAdvice
public class CurrentUserAdvice {
    private final UserAccountRepository users;
    public CurrentUserAdvice(UserAccountRepository users){this.users=users;}
    @ModelAttribute("currentUser") public UserAccount currentUser(Principal principal){
        if(principal==null)return null; return users.findByEmailIgnoreCase(principal.getName()).orElse(null);
    }
}
