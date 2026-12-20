package com.joshi.coaching.controller;

import com.joshi.coaching.dto.RegistrationForm;
import com.joshi.coaching.service.RegistrationService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.core.Authentication;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.dao.DataAccessException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Controller
public class AuthController {
    private static final Logger log=LoggerFactory.getLogger(AuthController.class);
    private final RegistrationService registrationService;
    public AuthController(RegistrationService service){this.registrationService=service;}
    @GetMapping("/terms") public String terms(){return "auth/terms";}
    @GetMapping("/login") public String login(Authentication a){return a!=null&&a.isAuthenticated()&&!(a instanceof AnonymousAuthenticationToken)?"redirect:/dashboard":"auth/login";}
    @GetMapping("/register") public String register(@RequestParam(required=false) String ref,Model model,Authentication a){if(a!=null&&a.isAuthenticated()&&!(a instanceof AnonymousAuthenticationToken))return "redirect:/dashboard";RegistrationForm form=new RegistrationForm();form.setReferralCode(ref);model.addAttribute("form",form);return "auth/register";}
    @PostMapping("/register/customer") public String registerCustomer(@Valid @ModelAttribute("form") RegistrationForm form, BindingResult result, Model model){
        if(result.hasErrors())return "auth/register";
        try{registrationService.registerCustomer(form);return "redirect:/login?registered";}
        catch(IllegalArgumentException ex){model.addAttribute("registrationError",ex.getMessage());return "auth/register";}
        catch(DuplicateKeyException ex){model.addAttribute("registrationError","An account with this email already exists. Please sign in or use another email.");return "auth/register";}
        catch(DataAccessException|IllegalStateException ex){log.error("Family account registration failed",ex);model.addAttribute("registrationError","We could not save your account. Please try again.");return "auth/register";}
    }
    @GetMapping("/access-denied") public String accessDenied(){return "auth/access-denied";}
}
