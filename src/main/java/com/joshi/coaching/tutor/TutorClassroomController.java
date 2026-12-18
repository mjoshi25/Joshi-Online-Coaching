package com.joshi.coaching.tutor;

import com.joshi.coaching.model.Role;
import com.joshi.coaching.model.UserAccount;
import com.joshi.coaching.repository.UserAccountRepository;
import java.security.Principal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.Collections;
import java.util.stream.Collectors;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class TutorClassroomController {
 private final UserAccountRepository users; private final TutorClassroomService classroom; private final TutorConnectSettingsService settings;
 public TutorClassroomController(UserAccountRepository u,TutorClassroomService c,TutorConnectSettingsService s){users=u;classroom=c;settings=s;}
 private static final DateTimeFormatter CLASS_DATE_FORMAT = DateTimeFormatter.ofPattern("EEEE, dd MMM yyyy");
 private static final DateTimeFormatter CLASS_TIME_FORMAT = DateTimeFormatter.ofPattern("hh:mm a");
 private <T> List<T> safeList(List<T> items){return items == null ? Collections.emptyList() : items;}
 private Map<String,String> sessionDateLabels(List<TutorClassSession> items){return safeList(items).stream().filter(x->x.getStartsAt()!=null).collect(Collectors.toMap(TutorClassSession::getId,x->x.getStartsAt().format(CLASS_DATE_FORMAT)+" · "+x.getStartsAt().format(CLASS_TIME_FORMAT), (a,b)->a));}
 private UserAccount account(Principal p){UserAccount u=users.findByEmailIgnoreCase(p.getName()).orElseThrow();if(u.getRole()!=Role.ROLE_CUSTOMER)throw new IllegalStateException("Please use your parent/tutor account.");return u;}
 @GetMapping("/tutor-connect/classroom")
 public String home(Principal p,Model m){
  // Always provide non-null collections because the Thymeleaf view uses #lists.size/isEmpty.
  m.addAttribute("agreements",Collections.emptyList());
  m.addAttribute("sessions",Collections.emptyList());
  m.addAttribute("sessionDateLabels",Collections.emptyMap());
  m.addAttribute("tasks",Collections.emptyList());
  m.addAttribute("submissions",Collections.emptyList());
  m.addAttribute("isTutor",false);
  if(!settings.get().isEnabled()){
   m.addAttribute("closed",true);
   return "tutor/classroom";
  }
  UserAccount u=account(p);
  List<TutorClassSession> sessionList=safeList(classroom.sessions(u));
  List<TutorEngagement> agreementList=safeList(classroom.agreements(u));
  m.addAttribute("agreements",agreementList);
  m.addAttribute("sessions",sessionList);
  m.addAttribute("sessionDateLabels",sessionDateLabels(sessionList));
  m.addAttribute("tasks",safeList(classroom.tasks(u)));
  m.addAttribute("submissions",safeList(classroom.submissions(u)));
  m.addAttribute("isTutor",agreementList.stream().anyMatch(e->u.getId().equals(e.getTutorUserId())));
  return "tutor/classroom";
 }
 @GetMapping("/tutor-connect/classroom/agreements/{id}") public String detail(@PathVariable String id,Principal p,Model m){UserAccount u=account(p);m.addAttribute("agreementId",id);List<TutorClassSession> agreementSessions=safeList(classroom.sessions(u)).stream().filter(s->s.getAgreementId().equals(id)).toList();m.addAttribute("sessions",agreementSessions);m.addAttribute("sessionDateLabels",sessionDateLabels(agreementSessions));m.addAttribute("tasks",safeList(classroom.tasksForAgreement(u,id)));m.addAttribute("attendance",safeList(classroom.attendance(u,id)));m.addAttribute("submissions",safeList(classroom.submissionsForAgreement(u,id)));m.addAttribute("isTutor",safeList(classroom.agreements(u)).stream().anyMatch(e->e.getId().equals(id)&&u.getId().equals(e.getTutorUserId())));return "tutor/classroom-detail";}
 @PostMapping("/tutor-connect/classroom/agreements/{id}/sessions") public String schedule(@PathVariable String id,@RequestParam String title,@RequestParam(required=false) String description,@RequestParam LocalDateTime startsAt,@RequestParam(defaultValue="60") int durationMinutes,@RequestParam String mode,@RequestParam(required=false) String meetingUrl,Principal p,RedirectAttributes ra){try{classroom.schedule(account(p),id,title,description,startsAt,durationMinutes,mode,meetingUrl);ra.addFlashAttribute("successMessage","Class session scheduled.");}catch(RuntimeException e){ra.addFlashAttribute("errorMessage",e.getMessage());}return "redirect:/tutor-connect/classroom/agreements/"+id;}
 @GetMapping("/tutor-connect/classroom/sessions/{id}/join") public String joinSession(@PathVariable String id,Principal p,RedirectAttributes ra){try{return "redirect:"+classroom.meetingUrlFor(account(p),id);}catch(RuntimeException e){ra.addFlashAttribute("errorMessage",e.getMessage());return "redirect:/tutor-connect/classroom";}}
 @PostMapping("/tutor-connect/classroom/sessions/{id}/attendance") public String attendance(@PathVariable String id,@RequestParam String status,@RequestParam(required=false) String remarks,Principal p,RedirectAttributes ra){String agreementId="";try{TutorClassSession s=classroom.sessions(account(p)).stream().filter(x->x.getId().equals(id)).findFirst().orElseThrow();agreementId=s.getAgreementId();classroom.markAttendance(account(p),id,status,remarks);ra.addFlashAttribute("successMessage","Attendance saved.");}catch(RuntimeException e){ra.addFlashAttribute("errorMessage",e.getMessage());}return agreementId.isBlank()?"redirect:/tutor-connect/classroom":"redirect:/tutor-connect/classroom/agreements/"+agreementId;}
 @PostMapping("/tutor-connect/classroom/agreements/{id}/tasks") public String task(@PathVariable String id,@RequestParam String type,@RequestParam String title,@RequestParam String instructions,@RequestParam LocalDate dueDate,@RequestParam(defaultValue="0") double maxMarks,@RequestParam(required=false) String resourceUrl,Principal p,RedirectAttributes ra){try{classroom.createTask(account(p),id,type,title,instructions,dueDate,maxMarks,resourceUrl);ra.addFlashAttribute("successMessage","Learning item published.");}catch(RuntimeException e){ra.addFlashAttribute("errorMessage",e.getMessage());}return "redirect:/tutor-connect/classroom/agreements/"+id;}
 @PostMapping("/tutor-connect/classroom/tasks/{id}/submit") public String submit(@PathVariable String id,@RequestParam String answer,Principal p,RedirectAttributes ra){String agreementId="";try{TutorLearningTask t=classroom.tasks(account(p)).stream().filter(x->x.getId().equals(id)).findFirst().orElseThrow();agreementId=t.getAgreementId();classroom.submit(account(p),id,answer);ra.addFlashAttribute("successMessage","Your work has been submitted.");}catch(RuntimeException e){ra.addFlashAttribute("errorMessage",e.getMessage());}return agreementId.isBlank()?"redirect:/tutor-connect/classroom":"redirect:/tutor-connect/classroom/agreements/"+agreementId;}
 @PostMapping("/tutor-connect/classroom/submissions/{id}/grade") public String grade(@PathVariable String id,@RequestParam double marks,@RequestParam String feedback,Principal p,RedirectAttributes ra){String agreementId="";try{TutorLearningSubmission sub=classroom.submissions(account(p)).stream().filter(x->x.getId().equals(id)).findFirst().orElseThrow();agreementId=sub.getAgreementId();classroom.grade(account(p),id,marks,feedback);ra.addFlashAttribute("successMessage","Submission graded.");}catch(RuntimeException e){ra.addFlashAttribute("errorMessage",e.getMessage());}return agreementId.isBlank()?"redirect:/tutor-connect/classroom":"redirect:/tutor-connect/classroom/agreements/"+agreementId;}
}
