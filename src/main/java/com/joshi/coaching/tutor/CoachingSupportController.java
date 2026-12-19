package com.joshi.coaching.tutor;
import com.joshi.coaching.model.Role;
import com.joshi.coaching.model.UserAccount;
import com.joshi.coaching.repository.UserAccountRepository;
import java.security.Principal;
import java.time.Instant;
import java.util.List;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
@Controller
public class CoachingSupportController {
 private static final List<String> CATEGORIES=List.of("Account and registration","Tutor onboarding and verification","Tuition requests and bookings","Fees and payments","Commission and billing","Classes and classroom","Whiteboard and technical issues","Study materials and examinations","Safety and complaints","Other");
 private final UserAccountRepository users; private final CoachingSupportTicketRepository tickets; private final com.joshi.coaching.notification.NotificationService notifications;
 public CoachingSupportController(UserAccountRepository u,CoachingSupportTicketRepository t,com.joshi.coaching.notification.NotificationService n){users=u;tickets=t;notifications=n;}
 private UserAccount user(Principal p){return users.findByEmailIgnoreCase(p.getName()).orElseThrow();}
 @GetMapping("/support") public String support(Principal p,Model m){UserAccount u=user(p);m.addAttribute("categories",CATEGORIES);m.addAttribute("tickets",tickets.findByRequesterUserIdOrderByUpdatedAtDesc(u.getId()));return "support/inbox";}
 @PostMapping("/support") public String create(@RequestParam String category,@RequestParam String subject,@RequestParam String description,Principal p,RedirectAttributes ra){try{if(!CATEGORIES.contains(category)||subject==null||subject.isBlank()||subject.length()>160||description==null||description.isBlank()||description.length()>5000)throw new IllegalArgumentException("Choose a category and enter a subject and description within the allowed length.");UserAccount u=user(p);CoachingSupportTicket t=new CoachingSupportTicket();t.setRequesterUserId(u.getId());t.setRequesterEmail(u.getEmail());t.setCategory(category);t.setSubject(subject.trim());t.setDescription(description.trim());CoachingSupportTicket saved=tickets.save(t);notifications.notifyAdmins("New coaching support ticket",category+": "+subject,"SUPPORT_TICKET",saved.getId());ra.addFlashAttribute("successMessage","Support request submitted.");}catch(RuntimeException ex){ra.addFlashAttribute("errorMessage",ex.getMessage());}return "redirect:/support";}
 @GetMapping("/admin/support-inbox") public String adminInbox(Model m){m.addAttribute("tickets",tickets.findTop500ByOrderByUpdatedAtDesc());m.addAttribute("categories",CATEGORIES);return "admin/support-inbox";}
 @PostMapping("/admin/support-inbox/{id}/update") public String update(@PathVariable String id,@RequestParam String status,@RequestParam(required=false) String priority,@RequestParam(required=false) String response,Principal p,RedirectAttributes ra){try{if(!List.of("OPEN","IN_PROGRESS","RESOLVED","CLOSED").contains(status)||priority!=null&&!List.of("LOW","NORMAL","HIGH","URGENT").contains(priority))throw new IllegalArgumentException("Invalid ticket status or priority.");CoachingSupportTicket t=tickets.findById(id).orElseThrow();t.setStatus(status);if(priority!=null)t.setPriority(priority);if(response!=null&&response.length()>3000)throw new IllegalArgumentException("Response is too long.");t.setAdminResponse(response==null?null:response.trim());t.setAssignedAdmin(p.getName());t.setUpdatedAt(Instant.now());tickets.save(t);notifications.notifyUser(t.getRequesterUserId(),"Support ticket updated","Your support request status is now "+status+".","SUPPORT_TICKET",t.getId());ra.addFlashAttribute("successMessage","Support ticket updated.");}catch(RuntimeException ex){ra.addFlashAttribute("errorMessage",ex.getMessage());}return "redirect:/admin/support-inbox";}
}
