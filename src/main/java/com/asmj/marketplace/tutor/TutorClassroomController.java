package com.asmj.marketplace.tutor;

import com.asmj.marketplace.model.Role;
import com.asmj.marketplace.model.UserAccount;
import com.asmj.marketplace.repository.UserAccountRepository;
import java.security.Principal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import org.springframework.stereotype.Controller;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class TutorClassroomController {
 private final UserAccountRepository users; private final TutorClassroomService classroom; private final TutorConnectSettingsService settings;
 public TutorClassroomController(UserAccountRepository u,TutorClassroomService c,TutorConnectSettingsService s){users=u;classroom=c;settings=s;}
 /**
  * Classroom accounts are the authenticated parent (including legacy CUSTOMER)
  * and the assigned teacher. STUDENT access is intentionally withheld until a
  * student login can be bound to a specific guardian-owned learner profile.
  */
 static boolean isSupportedClassroomAccountRole(Role role) {
  return role == Role.ROLE_CUSTOMER || role == Role.ROLE_PARENT || role == Role.ROLE_TEACHER;
 }
 private UserAccount account(Principal p) {
  if (p == null || p.getName() == null || p.getName().isBlank()) {
   throw new AccessDeniedException("Sign in with your parent or teacher account.");
  }
  UserAccount u = users.findByEmailIgnoreCase(p.getName())
      .orElseThrow(() -> new AccessDeniedException("Your account could not be verified."));
  if (!u.isEnabled() || !isSupportedClassroomAccountRole(u.getRole())) {
   throw new AccessDeniedException("Classroom access is available to the assigned teacher or parent account.");
  }
  return u;
 }
 @GetMapping("/tutor-connect/classroom") public String home(Principal p,Model m){if(!settings.get().isEnabled()){m.addAttribute("closed",true);return "tutor/classroom";}UserAccount u=account(p);m.addAttribute("agreements",classroom.agreements(u));m.addAttribute("sessions",classroom.sessions(u));m.addAttribute("tasks",classroom.tasks(u));m.addAttribute("submissions",classroom.submissions(u));m.addAttribute("isTutor",classroom.agreements(u).stream().anyMatch(e->u.getId().equals(e.getTutorUserId())));return "tutor/classroom";}
 @GetMapping("/tutor-connect/classroom/agreements/{id}") public String detail(@PathVariable String id,Principal p,Model m){UserAccount u=account(p);m.addAttribute("agreementId",id);m.addAttribute("sessions",classroom.sessions(u).stream().filter(s->s.getAgreementId().equals(id)).toList());m.addAttribute("tasks",classroom.tasksForAgreement(u,id));m.addAttribute("attendance",classroom.attendance(u,id));m.addAttribute("submissions",classroom.submissionsForAgreement(u,id));m.addAttribute("isTutor",classroom.agreements(u).stream().anyMatch(e->e.getId().equals(id)&&u.getId().equals(e.getTutorUserId())));return "tutor/classroom-detail";}
 @PostMapping("/tutor-connect/classroom/agreements/{id}/sessions") public String schedule(@PathVariable String id,@RequestParam String title,@RequestParam(required=false) String description,@RequestParam LocalDateTime startsAt,@RequestParam(defaultValue="60") int durationMinutes,@RequestParam String mode,@RequestParam(required=false) String meetingUrl,Principal p,RedirectAttributes ra){try{classroom.schedule(account(p),id,title,description,startsAt,durationMinutes,mode,meetingUrl);ra.addFlashAttribute("successMessage","Class session scheduled.");}catch(RuntimeException e){ra.addFlashAttribute("errorMessage",e.getMessage());}return "redirect:/tutor-connect/classroom/agreements/"+id;}
 @GetMapping("/tutor-connect/classroom/sessions/{id}/join") public String joinSession(@PathVariable String id,Principal p,RedirectAttributes ra){try{return "redirect:"+classroom.meetingUrlFor(account(p),id);}catch(RuntimeException e){ra.addFlashAttribute("errorMessage",e.getMessage());return "redirect:/tutor-connect/classroom";}}
 @PostMapping("/tutor-connect/classroom/sessions/{id}/attendance") public String attendance(@PathVariable String id,@RequestParam String status,@RequestParam(required=false) String remarks,Principal p,RedirectAttributes ra){String agreementId="";try{TutorClassSession s=classroom.sessions(account(p)).stream().filter(x->x.getId().equals(id)).findFirst().orElseThrow();agreementId=s.getAgreementId();classroom.markAttendance(account(p),id,status,remarks);ra.addFlashAttribute("successMessage","Attendance saved.");}catch(RuntimeException e){ra.addFlashAttribute("errorMessage",e.getMessage());}return agreementId.isBlank()?"redirect:/tutor-connect/classroom":"redirect:/tutor-connect/classroom/agreements/"+agreementId;}
 @PostMapping("/tutor-connect/classroom/agreements/{id}/tasks") public String task(@PathVariable String id,@RequestParam String type,@RequestParam String title,@RequestParam String instructions,@RequestParam LocalDate dueDate,@RequestParam(defaultValue="0") double maxMarks,@RequestParam(required=false) String resourceUrl,Principal p,RedirectAttributes ra){try{classroom.createTask(account(p),id,type,title,instructions,dueDate,maxMarks,resourceUrl);ra.addFlashAttribute("successMessage","Learning item published.");}catch(RuntimeException e){ra.addFlashAttribute("errorMessage",e.getMessage());}return "redirect:/tutor-connect/classroom/agreements/"+id;}
 @PostMapping("/tutor-connect/classroom/tasks/{id}/submit") public String submit(@PathVariable String id,@RequestParam String answer,Principal p,RedirectAttributes ra){String agreementId="";try{TutorLearningTask t=classroom.tasks(account(p)).stream().filter(x->x.getId().equals(id)).findFirst().orElseThrow();agreementId=t.getAgreementId();classroom.submit(account(p),id,answer);ra.addFlashAttribute("successMessage","Your work has been submitted.");}catch(RuntimeException e){ra.addFlashAttribute("errorMessage",e.getMessage());}return agreementId.isBlank()?"redirect:/tutor-connect/classroom":"redirect:/tutor-connect/classroom/agreements/"+agreementId;}
 @PostMapping("/tutor-connect/classroom/submissions/{id}/grade") public String grade(@PathVariable String id,@RequestParam double marks,@RequestParam String feedback,Principal p,RedirectAttributes ra){String agreementId="";try{TutorLearningSubmission sub=classroom.submissions(account(p)).stream().filter(x->x.getId().equals(id)).findFirst().orElseThrow();agreementId=sub.getAgreementId();classroom.grade(account(p),id,marks,feedback);ra.addFlashAttribute("successMessage","Submission graded.");}catch(RuntimeException e){ra.addFlashAttribute("errorMessage",e.getMessage());}return agreementId.isBlank()?"redirect:/tutor-connect/classroom":"redirect:/tutor-connect/classroom/agreements/"+agreementId;}
}
