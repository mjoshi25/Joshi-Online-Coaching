package com.joshi.coaching.controller;

import com.joshi.coaching.model.Role;
import com.joshi.coaching.model.UserAccount;
import com.joshi.coaching.repository.UserAccountRepository;
import com.joshi.coaching.service.AdminAuditService;
import java.security.Principal;
import java.util.List;
import java.util.Locale;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class AdminAccountController {
    private final UserAccountRepository users;
    private final AdminAuditService audit;
    private final PasswordEncoder passwords;

    public AdminAccountController(UserAccountRepository users, AdminAuditService audit, PasswordEncoder passwords) {
        this.users = users; this.audit = audit; this.passwords = passwords;
    }

    @GetMapping("/admin/accounts")
    public String accounts(@RequestParam(required = false) String q, @RequestParam(required = false) String role,
                           @RequestParam(required = false) String status, Model model) {
        List<UserAccount> all = users.findAllByOrderByCreatedAtDesc();
        String term = q == null ? "" : q.trim().toLowerCase(Locale.ROOT);
        List<UserAccount> filtered = all.stream()
            .filter(a -> term.isEmpty() || safe(a.getFullName()).toLowerCase(Locale.ROOT).contains(term)
                || safe(a.getEmail()).toLowerCase(Locale.ROOT).contains(term)
                || safe(a.getMobile()).toLowerCase(Locale.ROOT).contains(term))
            .filter(a -> role == null || role.isBlank() || (a.getRole() != null && a.getRole().name().equalsIgnoreCase(role)))
            .filter(a -> status == null || status.isBlank() || ("enabled".equalsIgnoreCase(status) && a.isEnabled())
                || ("disabled".equalsIgnoreCase(status) && !a.isEnabled()))
            .toList();
        model.addAttribute("accounts", filtered); model.addAttribute("q", q == null ? "" : q);
        model.addAttribute("roleFilter", role == null ? "" : role); model.addAttribute("statusFilter", status == null ? "" : status);
        model.addAttribute("totalAccounts", all.size()); model.addAttribute("pageTitle", "Account management");
        return "admin/accounts";
    }

    @PostMapping("/admin/accounts/create")
    public String create(@RequestParam String fullName, @RequestParam String email,
                         @RequestParam(required=false) String mobile, @RequestParam String password,
                         @RequestParam(defaultValue="CUSTOMER") String accountType,
                         @RequestParam(defaultValue="false") boolean teacherAccess,
                         Principal principal, RedirectAttributes redirect) {
        try {
            if (!StringUtils.hasText(fullName) || fullName.trim().length() > 100) throw new IllegalArgumentException("Enter a name up to 100 characters.");
            String normalizedEmail = email == null ? "" : email.trim().toLowerCase(Locale.ROOT);
            if (!normalizedEmail.matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")) throw new IllegalArgumentException("Enter a valid email address.");
            if (users.existsByEmailIgnoreCase(normalizedEmail)) throw new IllegalArgumentException("An account with this email already exists.");
            if (password == null || password.length() < 10 || password.length() > 72) throw new IllegalArgumentException("Password must be between 10 and 72 characters.");
            if (mobile != null && mobile.trim().length() > 20) throw new IllegalArgumentException("Mobile number is too long.");
            if (!"CUSTOMER".equals(accountType) && !"TEACHER".equals(accountType)) throw new IllegalArgumentException("Select a valid account type.");
            UserAccount account = new UserAccount(); account.setFullName(fullName.trim()); account.setEmail(normalizedEmail);
            account.setMobile(mobile == null ? "" : mobile.trim()); account.setPassword(passwords.encode(password));
            account.setRole(Role.ROLE_CUSTOMER); account.setEnabled(true); account.setTeacherAccessEnabled("TEACHER".equals(accountType) || teacherAccess);
            users.save(account);
            audit.record(principal.getName(), "ADMIN_USER_CREATED", "USER_ACCOUNT", account.getId(),
                "Created " + (account.isTeacherAccessEnabled() ? "teacher-enabled" : "customer") + " account " + normalizedEmail);
            redirect.addFlashAttribute("successMessage", "Account created successfully. Share the temporary password securely with the user.");
        } catch (RuntimeException ex) { redirect.addFlashAttribute("errorMessage", ex.getMessage()); }
        return "redirect:/admin/accounts";
    }

    @PostMapping("/admin/accounts/{id}/teacher-access")
    public String teacherAccess(@PathVariable String id, @RequestParam boolean enabled, Principal principal, RedirectAttributes redirect) {
        try {
            UserAccount target = users.findById(id).orElseThrow(() -> new IllegalArgumentException("Account not found."));
            if (target.getRole() != Role.ROLE_CUSTOMER) throw new IllegalArgumentException("Teacher rights can only be assigned to a customer account.");
            if (!target.isEnabled() && enabled) throw new IllegalArgumentException("Enable the account before granting teacher rights.");
            target.setTeacherAccessEnabled(enabled); users.save(target);
            audit.record(principal.getName(), enabled ? "TEACHER_ACCESS_GRANTED" : "TEACHER_ACCESS_REVOKED", "USER_ACCOUNT", target.getId(),
                (enabled ? "Granted" : "Revoked") + " teacher access for " + target.getEmail());
            redirect.addFlashAttribute("successMessage", enabled ? "Teacher rights granted. The user may need to sign in again." : "Teacher rights revoked. The user may need to sign in again.");
        } catch (RuntimeException ex) { redirect.addFlashAttribute("errorMessage", ex.getMessage()); }
        return "redirect:/admin/accounts";
    }

    @PostMapping("/admin/accounts/{id}/status")
    public String updateStatus(@PathVariable String id, @RequestParam boolean enabled, Principal principal, RedirectAttributes redirect) {
        try {
            UserAccount target = users.findById(id).orElseThrow(() -> new IllegalArgumentException("Account not found."));
            if (target.getRole() == Role.ROLE_ADMIN) throw new IllegalArgumentException("Administrator accounts cannot be disabled here.");
            if (principal != null && target.getEmail().equalsIgnoreCase(principal.getName())) throw new IllegalArgumentException("You cannot change your own account status.");
            target.setEnabled(enabled); users.save(target);
            audit.record(principal == null ? "system" : principal.getName(), enabled ? "ACCOUNT_ENABLED" : "ACCOUNT_DISABLED", "USER_ACCOUNT", target.getId(), (enabled ? "Enabled " : "Disabled ") + target.getEmail());
            redirect.addFlashAttribute("successMessage", enabled ? "Account enabled successfully." : "Account disabled successfully.");
        } catch (RuntimeException ex) { redirect.addFlashAttribute("errorMessage", ex.getMessage()); }
        return "redirect:/admin/accounts";
    }
    private String safe(String value) { return value == null ? "" : value; }
}
