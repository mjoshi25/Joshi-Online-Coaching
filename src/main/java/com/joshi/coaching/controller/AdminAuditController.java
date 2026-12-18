package com.joshi.coaching.controller;

import com.joshi.coaching.repository.AdminAuditEventRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class AdminAuditController {
    private final AdminAuditEventRepository events;
    public AdminAuditController(AdminAuditEventRepository events) { this.events = events; }

    @GetMapping("/admin/audit")
    public String audit(Model model) {
        model.addAttribute("events", events.findTop300ByOrderByCreatedAtDesc());
        model.addAttribute("pageTitle", "Admin activity and audit history");
        return "admin/audit";
    }
}
