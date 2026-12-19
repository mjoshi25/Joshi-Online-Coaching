package com.joshi.coaching.tutor;

import com.joshi.coaching.model.Role;
import com.joshi.coaching.model.UserAccount;
import com.joshi.coaching.repository.UserAccountRepository;
import java.security.Principal;
import java.util.List;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class MultiSubjectTuitionController {
 private final UserAccountRepository users; private final MultiSubjectTuitionService service; private final TutorStudentService students; private final TutorProfileRepository tutors;
 public MultiSubjectTuitionController(UserAccountRepository u,MultiSubjectTuitionService s,TutorStudentService st,TutorProfileRepository t){users=u;service=s;students=st;tutors=t;}
 private UserAccount account(Principal p){return users.findByEmailIgnoreCase(p.getName()).orElseThrow();}
 @GetMapping("/tutor-connect/multi-requests") public String list(Principal p,Model m){UserAccount u=account(p);if(u.getRole()!=Role.ROLE_CUSTOMER&&u.getRole()!=Role.ROLE_TEACHER)throw new IllegalStateException("Access denied.");m.addAttribute("parentRequests",u.getRole()==Role.ROLE_CUSTOMER?service.parentList(u):List.of());m.addAttribute("tutorRequests",u.getRole()==Role.ROLE_TEACHER?service.tutorList(u):List.of());return "tutor/multi-requests";}
 @PostMapping("/tutor-connect/multi-requests") public String create(@RequestParam String tutorProfileId,@RequestParam String studentId,@RequestParam String grade,@RequestParam String teachingMode,@RequestParam List<String> subjects,@RequestParam List<Long> maximumHourlyBudgetRupees,Principal p,RedirectAttributes ra){try{List<Long> paise=maximumHourlyBudgetRupees.stream().map(v->Math.multiplyExact(v,100L)).toList();MultiSubjectTuitionRequest r=service.create(account(p),tutorProfileId,studentId,grade,teachingMode,subjects,paise);ra.addFlashAttribute("successMessage","Your multi-subject request was submitted.");return "redirect:/tutor-connect/multi-requests/"+r.getId();}catch(RuntimeException ex){ra.addFlashAttribute("errorMessage",ex.getMessage());return "redirect:/tutor-connect/multi-requests";}}
 @GetMapping("/tutor-connect/multi-requests/{id}") public String detail(@PathVariable String id,Principal p,Model m){UserAccount u=account(p);MultiSubjectTuitionRequest r=service.get(u,id);m.addAttribute("request",r);m.addAttribute("isParent",u.getId().equals(r.getParentUserId()));m.addAttribute("isTutor",u.getId().equals(r.getTutorUserId()));return "tutor/multi-request-detail";}
 @PostMapping("/tutor-connect/multi-requests/{id}/finalise") public String finalise(@PathVariable String id,@RequestParam int subjectIndex,@RequestParam long hourlyRateRupees,@RequestParam(required=false) String note,Principal p,RedirectAttributes ra){try{service.tutorFinalise(account(p),id,subjectIndex,Math.multiplyExact(hourlyRateRupees,100L),note);ra.addFlashAttribute("successMessage","Final offer sent. The parent can only accept or decline.");}catch(RuntimeException ex){ra.addFlashAttribute("errorMessage",ex.getMessage());}return "redirect:/tutor-connect/multi-requests/"+id;}
 @PostMapping("/tutor-connect/multi-requests/{id}/decision") public String decision(@PathVariable String id,@RequestParam int subjectIndex,@RequestParam boolean accept,Principal p,RedirectAttributes ra){try{service.parentDecision(account(p),id,subjectIndex,accept);ra.addFlashAttribute("successMessage",accept?"Final offer accepted.":"Final offer declined.");}catch(RuntimeException ex){ra.addFlashAttribute("errorMessage",ex.getMessage());}return "redirect:/tutor-connect/multi-requests/"+id;}
 @GetMapping("/admin/multi-tuition-requests") public String adminList(Model m){m.addAttribute("requests",service.adminList());return "admin/multi-tuition-requests";}
 @PostMapping("/admin/multi-tuition-requests/{id}/subject-decision") public String adminDecision(@PathVariable String id,@RequestParam int subjectIndex,@RequestParam String decision,RedirectAttributes ra){try{service.adminDecision(id,subjectIndex,decision);ra.addFlashAttribute("successMessage","Subject decision saved.");}catch(RuntimeException ex){ra.addFlashAttribute("errorMessage",ex.getMessage());}return "redirect:/admin/multi-tuition-requests";}
}
