package com.joshi.coaching.tutor;

import java.security.Principal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class TutorBillingAdminController {
    private final TutorBillingService billing;

    public TutorBillingAdminController(TutorBillingService billing) {
        this.billing = billing;
    }

    @GetMapping("/admin/tutor-connect/billing")
    public String billingTracker(Model model) {
        model.addAttribute("bills", billing.adminBills());
        model.addAttribute("commissionPayables", billing.adminPayables().stream()
            .filter(b -> "AWAITING_ADMIN_VERIFICATION".equals(b.getCommissionStatus()))
            .toList());
        model.addAttribute("pageTitle", "Tuition fees and commission");
        return "admin/tutor-connect-billing";
    }

    @PostMapping("/admin/tutor-connect/billing/{id}/commission-verification")
    public String verifyCommission(@PathVariable String id,
                                   @RequestParam boolean verified,
                                   Principal principal,
                                   RedirectAttributes redirect) {
        try {
            billing.adminVerifyCommission(id, verified);
            redirect.addFlashAttribute("successMessage",
                verified ? "Commission payment verified." : "Commission payment rejected; it is payable again.");
        } catch (RuntimeException ex) {
            redirect.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/admin/tutor-connect/billing";
    }
}
