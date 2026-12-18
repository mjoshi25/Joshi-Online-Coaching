package com.joshi.coaching.controller;

import com.joshi.coaching.model.Role;
import com.joshi.coaching.model.UserAccount;
import com.joshi.coaching.repository.UserAccountRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import java.security.Principal;

@Controller
public class DashboardController {
    private final UserAccountRepository users;
    public DashboardController(UserAccountRepository users) { this.users = users; }

    @GetMapping("/") public String home() { return "home"; }

    @GetMapping("/dashboard") public String dashboard(Principal principal) {
        if (principal == null) return "redirect:/login";
        UserAccount user = users.findByEmailIgnoreCase(principal.getName()).orElseThrow();
        if (user.getRole() == Role.ROLE_ADMIN) return "redirect:/admin/dashboard";
        return "dashboard";
    }

    @GetMapping("/admin/dashboard") public String adminDashboard(Model model) {
        model.addAttribute("pageTitle", "Coaching administration");
        model.addAttribute("dashboardRole", "ADMIN");
        return "dashboard";
    }
}
