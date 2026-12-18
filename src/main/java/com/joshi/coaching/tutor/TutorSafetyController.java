package com.joshi.coaching.tutor;

import com.joshi.coaching.model.UserAccount;
import com.joshi.coaching.repository.UserAccountRepository;
import java.security.Principal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller public class TutorSafetyController {
 private final UserAccountRepository users; private final TutorSafetyService safety; private final com.joshi.coaching.service.AdminAuditService audit;
 public TutorSafetyController(UserAccountRepository u,TutorSafetyService s,com.joshi.coaching.service.AdminAuditService audit){users=u;safety=s;this.audit=audit;}
 private UserAccount actor(Principal p){return users.findByEmailIgnoreCase(p.getName()).orElseThrow();}
 @GetMapping("/tutor-connect/safety") public String mine(Principal p,Model m){m.addAttribute("reports",safety.mine(actor(p)));return "tutor/safety";}
 @PostMapping("/tutor-connect/safety") public String submit(@RequestParam String agreementId,@RequestParam String category,@RequestParam String description,@RequestParam(defaultValue="STANDARD") String severity,Principal p,RedirectAttributes ra){try{safety.submit(actor(p),agreementId,category,description,severity);ra.addFlashAttribute("successMessage","Your confidential report has been submitted to the Admin team.");}catch(RuntimeException e){ra.addFlashAttribute("errorMessage",e.getMessage());}return "redirect:/tutor-connect/safety";}
 @GetMapping("/admin/tutor-connect/safety") public String admin(Model m){m.addAttribute("reports",safety.all());return "admin/tutor-connect-safety";}
 @PostMapping("/admin/tutor-connect/safety/{id}") public String update(@PathVariable String id,@RequestParam String status,@RequestParam(required=false) String notes,Principal p,RedirectAttributes ra){try{safety.update(id,status,notes,p.getName());audit.record(p.getName(),"SAFETY_REPORT_"+status,"SAFETY_REPORT",id,"Safety report status changed to "+status);ra.addFlashAttribute("successMessage","Safety report updated.");}catch(RuntimeException e){ra.addFlashAttribute("errorMessage",e.getMessage());}return "redirect:/admin/tutor-connect/safety";}
}
