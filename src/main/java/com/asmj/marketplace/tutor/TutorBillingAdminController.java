package com.asmj.marketplace.tutor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
@Controller
public class TutorBillingAdminController {
 private final TutorBillingService billing;
 public TutorBillingAdminController(TutorBillingService b){billing=b;}
 @GetMapping("/admin/tutor-connect/billing") public String billingTracker(Model m){m.addAttribute("bills",billing.adminBills());return "admin/tutor-connect-billing";}
 @GetMapping("/admin/tutor-connect/commissions") public String commissions(Model m){m.addAttribute("payables",billing.adminPayables());return "admin/tutor-connect-commissions";}
 @PostMapping("/admin/tutor-connect/commissions/{id}/verify") public String verify(@PathVariable String id,@RequestParam boolean verified,RedirectAttributes ra){try{billing.adminVerifyCommission(id,verified);ra.addFlashAttribute("successMessage",verified?"Commission payment verified.":"Commission payment not verified; obligation remains payable.");}catch(RuntimeException e){ra.addFlashAttribute("errorMessage",e.getMessage());}return "redirect:/admin/tutor-connect/commissions";}
}
