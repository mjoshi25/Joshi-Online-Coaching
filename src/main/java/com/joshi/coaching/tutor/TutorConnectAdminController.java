package com.joshi.coaching.tutor;

import java.security.Principal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class TutorConnectAdminController {
    private final TutorConnectSettingsService settingsService;
    private final com.joshi.coaching.service.AdminAuditService audit;
    public TutorConnectAdminController(TutorConnectSettingsService settingsService, com.joshi.coaching.service.AdminAuditService audit) { this.settingsService = settingsService; this.audit = audit; }

    @GetMapping("/admin/tutor-connect/settings")
    public String settings(Model model) {
        model.addAttribute("settings", settingsService.get());
        return "admin/tutor-connect-settings";
    }

    @PostMapping("/admin/tutor-connect/settings")
    public String save(@ModelAttribute("settings") TutorConnectSettings settings, Principal principal, RedirectAttributes redirect) {
        try {
            settingsService.update(settings, principal == null ? "unknown" : principal.getName());
            audit.record(principal == null ? "unknown" : principal.getName(),
                "COACHING_SETTINGS_UPDATED", "COACHING_SETTINGS", "global", "Coaching settings updated");
            redirect.addFlashAttribute("successMessage", "Tutor Connect settings saved.");
        } catch (IllegalArgumentException ex) {
            redirect.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/admin/tutor-connect/settings";
    }
}
