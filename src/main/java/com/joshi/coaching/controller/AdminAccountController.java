package com.joshi.coaching.controller;

import com.joshi.coaching.model.Role;
import com.joshi.coaching.model.UserAccount;
import com.joshi.coaching.repository.UserAccountRepository;
import java.security.Principal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class AdminAccountController {
    private final UserAccountRepository users;

    public AdminAccountController(UserAccountRepository users) {
        this.users = users;
    }

    @GetMapping("/admin/accounts")
    public String accounts(Model model) {
        model.addAttribute("accounts", users.findAllByOrderByCreatedAtDesc());
        model.addAttribute("pageTitle", "Account management");
        return "admin/accounts";
    }

    @PostMapping("/admin/accounts/{id}/status")
    public String updateStatus(@PathVariable String id,
                               @RequestParam boolean enabled,
                               Principal principal,
                               RedirectAttributes redirect) {
        try {
            UserAccount target = users.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Account not found."));
            if (target.getRole() == Role.ROLE_ADMIN) {
                throw new IllegalArgumentException("Administrator accounts cannot be disabled here.");
            }
            if (principal != null && target.getEmail().equalsIgnoreCase(principal.getName())) {
                throw new IllegalArgumentException("You cannot change your own account status.");
            }
            target.setEnabled(enabled);
            users.save(target);
            redirect.addFlashAttribute("successMessage",
                enabled ? "Account enabled successfully." : "Account disabled successfully.");
        } catch (RuntimeException ex) {
            redirect.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/admin/accounts";
    }
}
