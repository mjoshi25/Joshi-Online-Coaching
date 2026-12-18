package com.joshi.coaching.tutor;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class TutorBillingAdminController {
    private final TutorBillingService billing;
    public TutorBillingAdminController(TutorBillingService billing){this.billing=billing;}
    @GetMapping("/admin/tutor-connect/billing")
    public String billingTracker(Model model){model.addAttribute("bills",billing.adminBills());return "admin/tutor-connect-billing";}
}
