package com.joshi.coaching.tutor;

import com.joshi.coaching.model.UserAccount;
import com.joshi.coaching.repository.UserAccountRepository;
import com.joshi.coaching.service.CloudinaryImageService;
import java.security.Principal;
import java.util.Map;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class TutorOnboardingController {
 private final com.joshi.coaching.service.AdminAuditService audit; private final UserAccountRepository users; private final TutorProfileRepository profiles; private final TutorOnboardingService service; private final TutorConnectSettingsService settings; private final CloudinaryImageService uploads;
 public TutorOnboardingController(UserAccountRepository users,TutorProfileRepository profiles,TutorOnboardingService service,TutorConnectSettingsService settings,CloudinaryImageService uploads,com.joshi.coaching.service.AdminAuditService audit){this.audit=audit;this.users=users;this.profiles=profiles;this.service=service;this.settings=settings;this.uploads=uploads;}
 private UserAccount user(Principal p){return users.findByEmailIgnoreCase(p.getName()).orElseThrow();}
 @GetMapping("/tutor-connect/apply") public String form(Principal p,Model m){if(!settings.get().isEnabled()){m.addAttribute("closed",true);return "tutor/apply";}m.addAttribute("profile",service.getOrCreate(user(p)));m.addAttribute("settings",settings.get());return "tutor/apply";}
 @PostMapping("/tutor-connect/apply") public String submit(@ModelAttribute TutorProfile form,Principal p,RedirectAttributes ra){try{TutorProfile saved=service.saveApplication(user(p),form);ra.addFlashAttribute("successMessage",saved.getApplicationStatus().equals("SUBMITTED")?"Application submitted for Admin review.":"Profile saved. Complete the required document steps before review.");}catch(RuntimeException ex){ra.addFlashAttribute("errorMessage",ex.getMessage());}return "redirect:/tutor-connect/apply";}
 @PostMapping("/tutor-connect/document") public String document(@RequestParam String type,@RequestParam MultipartFile file,Principal p,RedirectAttributes ra){try{if(file==null||file.isEmpty()||file.getSize()>8*1024*1024)throw new IllegalArgumentException("Choose a document smaller than 8 MB.");String ct=file.getContentType();if(ct==null||!(ct.equals("application/pdf")||ct.startsWith("image/")))throw new IllegalArgumentException("Only PDF or image documents are accepted.");TutorProfile profile=service.getOrCreate(user(p));Map<String,Object> uploaded=uploads.uploadDocument(file,"joshi-online-coaching/tutor-documents");String url=String.valueOf(uploaded.get("secure_url"));if("IDENTITY".equals(type))service.attachIdentity(profile,url,file.getOriginalFilename());else if("QUALIFICATION".equals(type))service.attachQualification(profile,url,file.getOriginalFilename());else throw new IllegalArgumentException("Invalid document type.");ra.addFlashAttribute("successMessage","Document uploaded. Verification is pending.");}catch(RuntimeException ex){ra.addFlashAttribute("errorMessage",ex.getMessage());}return "redirect:/tutor-connect/apply";}
 @GetMapping("/admin/tutor-connect/applications") public String queue(Model m){m.addAttribute("profiles",profiles.findTop300ByOrderByUpdatedAtDesc());return "admin/tutor-connect-applications";}
 @GetMapping("/admin/tutor-connect/applications/{id}") public String detail(@PathVariable String id,Model m){m.addAttribute("profile",profiles.findById(id).orElseThrow());return "admin/tutor-connect-application-detail";}
 @PostMapping("/admin/tutor-connect/applications/{id}/document") public String verifyDoc(@PathVariable String id,@RequestParam String type,@RequestParam String status,Principal p,RedirectAttributes ra){try{service.verifyDocument(profiles.findById(id).orElseThrow(),type,status,p.getName());audit.record(p.getName(),"TEACHER_DOCUMENT_"+status,"TEACHER_PROFILE",id,type+" document "+status);ra.addFlashAttribute("successMessage","Document verification updated.");}catch(RuntimeException ex){ra.addFlashAttribute("errorMessage",ex.getMessage());}return "redirect:/admin/tutor-connect/applications/"+id;}
 @PostMapping("/admin/tutor-connect/applications/{id}/decision") public String decision(@PathVariable String id,@RequestParam String decision,@RequestParam(required=false) String note,Principal p,RedirectAttributes ra){try{service.decide(profiles.findById(id).orElseThrow(),decision,note,p.getName());audit.record(p.getName(),"TEACHER_APPLICATION_"+decision,"TEACHER_PROFILE",id,"Teacher application decision: "+decision);ra.addFlashAttribute("successMessage","Tutor application status updated.");}catch(RuntimeException ex){ra.addFlashAttribute("errorMessage",ex.getMessage());}return "redirect:/admin/tutor-connect/applications/"+id;}
}
