package com.joshi.coaching.controller;

import com.joshi.coaching.model.Role;
import com.joshi.coaching.model.UserAccount;
import com.joshi.coaching.repository.UserAccountRepository;
import java.security.Principal;
import org.springframework.stereotype.Controller;
import com.joshi.coaching.service.AdminAuditService;
import java.util.List;
import java.util.Locale;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class AdminAccountController {
    private final UserAccountRepository users;
    private final AdminAuditService audit;

    public AdminAccountController(UserAccountRepository users, AdminAuditService audit) {
        this.users = users;
        this.audit = audit;
    }

    @GetMapping("/admin/accounts")
    public String accounts(@RequestParam(required = false) String q,
                           @RequestParam(required = false) String role,
                           @RequestParam(required = false) String status,
                           Model model) {
        List<UserAccount> all = users.findAllByOrderByCreatedAtDesc();
        String term = q == null ? "" : q.trim().toLowerCase(Locale.ROOT);
        List<UserAccount> filtered = all.stream()
            .filter(a -> term.isEmpty()
                || safe(a.getFullName()).toLowerCase(Locale.ROOT).contains(term)
                || safe(a.getEmail()).toLowerCase(Locale.ROOT).contains(term)
                || safe(a.getMobile()).toLowerCase(Locale.ROOT).contains(term))
            .filter(a -> role == null || role.isBlank()
                || (a.getRole() != null && a.getRole().name().equalsIgnoreCase(role)))
            .filter(a -> status == null || status.isBlank()
                || ("enabled".equalsIgnoreCase(status) && a.isEnabled())
                || ("disabled".equalsIgnoreCase(status) && !a.isEnabled()))
            .toList();
        model.addAttribute("accounts", filtered);
        model.addAttribute("q", q == null ? "" : q);
        model.addAttribute("roleFilter", role == null ? "" : role);
        model.addAttribute("statusFilter", status == null ? "" : status);
        model.addAttribute("totalAccounts", all.size());
        model.addAttribute("pageTitle", "Account management");
        return "admin/accounts";
    }

    private String safe(String value) { return value == null ? "" : value; }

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
            audit.record(principal == null ? "system" : principal.getName(),
                enabled ? "ACCOUNT_ENABLED" : "ACCOUNT_DISABLED", "USER_ACCOUNT", target.getId(),
                (enabled ? "Enabled " : "Disabled ") + target.getEmail());
            redirect.addFlashAttribute("successMessage",
                enabled ? "Account enabled successfully." : "Account disabled successfully.");
        } catch (RuntimeException ex) {
            redirect.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/admin/accounts";
    }
}
