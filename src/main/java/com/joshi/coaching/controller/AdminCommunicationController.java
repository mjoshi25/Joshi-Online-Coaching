package com.joshi.coaching.controller;

import com.joshi.coaching.model.Role;
import com.joshi.coaching.model.UserAccount;
import com.joshi.coaching.repository.UserAccountRepository;
import com.joshi.coaching.notification.NotificationService;
import com.joshi.coaching.service.AdminAuditService;
import java.security.Principal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class AdminCommunicationController {
    private final UserAccountRepository users; private final NotificationService notifications; private final AdminAuditService audit;
    public AdminCommunicationController(UserAccountRepository users, NotificationService notifications, AdminAuditService audit) { this.users=users; this.notifications=notifications; this.audit=audit; }
    @GetMapping("/admin/communications") public String page(Model model) { model.addAttribute("recipientCount", users.countByRole(Role.ROLE_CUSTOMER)); model.addAttribute("pageTitle", "Parent communication"); return "admin/communications"; }
    @PostMapping("/admin/communications/announce") public String announce(@RequestParam String title, @RequestParam String message, @RequestParam(defaultValue="ALL") String audience, Principal principal, RedirectAttributes redirect) {
        try {
            if (!StringUtils.hasText(title) || title.trim().length()>100) throw new IllegalArgumentException("Enter a title up to 100 characters.");
            if (!StringUtils.hasText(message) || message.trim().length()>1500) throw new IllegalArgumentException("Enter a message up to 1,500 characters.");
            if (!java.util.List.of("ALL","PARENTS","TEACHERS").contains(audience)) throw new IllegalArgumentException("Select a valid audience.");
            int sent=0;
            for (UserAccount u: users.findByRoleOrderByCreatedAtDesc(Role.ROLE_CUSTOMER)) {
                if (!u.isEnabled()) continue;
                if ("TEACHERS".equals(audience) && !u.isTeacherAccessEnabled()) continue;
                if ("PARENTS".equals(audience) && u.isTeacherAccessEnabled()) continue;
                notifications.notifyUser(u.getId(), title.trim(), message.trim(), "ADMIN_ANNOUNCEMENT", null); sent++;
            }
            audit.record(principal.getName(), "ANNOUNCEMENT_SENT", "NOTIFICATION", null, "Sent announcement to " + sent + " accounts; audience=" + audience);
            redirect.addFlashAttribute("successMessage", "Announcement delivered to " + sent + " accounts.");
        } catch (RuntimeException ex) { redirect.addFlashAttribute("errorMessage", ex.getMessage()); }
        return "redirect:/admin/communications";
    }
}
