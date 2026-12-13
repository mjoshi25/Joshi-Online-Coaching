package com.asmj.marketplace.tutor;

import com.asmj.marketplace.model.Role;
import com.asmj.marketplace.model.UserAccount;
import com.asmj.marketplace.repository.UserAccountRepository;
import java.security.Principal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class TutorBillingController {
 private final UserAccountRepository users; private final TutorBillingService billing;
 public TutorBillingController(UserAccountRepository u,TutorBillingService b){users=u;billing=b;}
 private UserAccount customer(Principal p){UserAccount u=users.findByEmailIgnoreCase(p.getName()).orElseThrow();if(u.getRole()!=Role.ROLE_CUSTOMER)throw new IllegalStateException("Please sign in with your customer account.");return u;}
 @GetMapping("/tutor-connect/billing") public String list(Principal p,Model m){UserAccount u=customer(p);m.addAttribute("parentBills",billing.parentBills(u));m.addAttribute("tutorBills",billing.tutorBills(u));return "tutor/billing";}
 @PostMapping("/tutor-connect/billing/{id}/declare-receipt") public String declare(@PathVariable String id,@RequestParam long amountRupees,@RequestParam(required=false) String reference,@RequestParam(required=false) String note,Principal p,RedirectAttributes ra){try{if(amountRupees<1)throw new IllegalArgumentException("Enter a valid received amount.");billing.tutorDeclareDirect(customer(p),id,Math.multiplyExact(amountRupees,100L),reference,note);ra.addFlashAttribute("successMessage","Receipt declaration submitted. The parent must confirm or dispute it.");}catch(RuntimeException e){ra.addFlashAttribute("errorMessage",e.getMessage());}return "redirect:/tutor-connect/billing";}
 @PostMapping("/tutor-connect/billing/{id}/confirm") public String confirm(@PathVariable String id,@RequestParam boolean confirm,@RequestParam(required=false) String reason,Principal p,RedirectAttributes ra){try{billing.parentConfirm(customer(p),id,confirm,reason);ra.addFlashAttribute("successMessage",confirm?"Payment confirmed. Tutor commission obligation recorded.":"Payment declaration disputed and placed on hold.");}catch(RuntimeException e){ra.addFlashAttribute("errorMessage",e.getMessage());}return "redirect:/tutor-connect/billing";}
 @PostMapping("/tutor-connect/billing/{id}/online") public String online(@PathVariable String id,Principal p,RedirectAttributes ra){try{billing.onlinePending(customer(p),id);}catch(RuntimeException e){ra.addFlashAttribute("errorMessage",e.getMessage());}return "redirect:/tutor-connect/billing";}
 @PostMapping("/tutor-connect/billing/{id}/commission-paid") public String commissionPaid(@PathVariable String id,@RequestParam String reference,Principal p,RedirectAttributes ra){try{billing.tutorDeclareCommissionPaid(customer(p),id,reference);ra.addFlashAttribute("successMessage","Commission payment declaration submitted for Admin verification.");}catch(RuntimeException e){ra.addFlashAttribute("errorMessage",e.getMessage());}return "redirect:/tutor-connect/billing";}
 @PostMapping("/tutor-connect/agreements/{id}/issue-bill") public String issue(@PathVariable String id,@RequestParam String period,Principal p,RedirectAttributes ra){try{TutorMonthlyBill b=billing.issue(customer(p),id,period);ra.addFlashAttribute("successMessage","Monthly bill is available.");}catch(RuntimeException e){ra.addFlashAttribute("errorMessage",e.getMessage());}return "redirect:/tutor-connect/billing";}
}
