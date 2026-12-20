package com.joshi.coaching.tutor;

import com.joshi.coaching.model.UserAccount;
import com.joshi.coaching.repository.UserAccountRepository;
import java.security.Principal;
import java.time.Instant;
import java.time.LocalTime;
import java.util.*;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/** Teacher growth workspace: availability and a factual engagement overview. */
@Controller
public class TutorGrowthController {
 private final UserAccountRepository users;
 private final TutorProfileRepository profiles;
 private final TutorAvailabilityRepository availability;
 private final TutorEngagementRepository engagements;
 public TutorGrowthController(UserAccountRepository u,TutorProfileRepository p,TutorAvailabilityRepository a,TutorEngagementRepository e){users=u;profiles=p;availability=a;engagements=e;}
 private TutorProfile teacher(Principal principal){
  UserAccount user=users.findByEmailIgnoreCase(principal.getName()).orElseThrow();
  TutorProfile profile=profiles.findByUserId(user.getId()).orElseThrow(()->new IllegalStateException("Complete your teacher profile first."));
  if(!"APPROVED".equals(profile.getApplicationStatus())||!"VERIFIED".equals(profile.getIdentityVerificationStatus())||profile.getRegistrationValidUntil()==null||!profile.getRegistrationValidUntil().isAfter(Instant.now()))throw new IllegalStateException("Your teacher profile must be approved, verified and active.");
  return profile;
 }
 @GetMapping("/tutor-connect/teaching/growth")
 public String growth(Principal principal,Model model){
  TutorProfile t=teacher(principal);
  List<TutorEngagement> rows=engagements.findByTutorUserIdOrderByUpdatedAtDesc(t.getUserId());
  model.addAttribute("availability",availability.findByTutorProfileIdOrderByDayOfWeekAscStartTimeAsc(t.getId()));
  model.addAttribute("enquiryCount",rows.size());
  model.addAttribute("demoRequests",rows.stream().filter(e->e.getDemoStatus()!=null&&!List.of("NOT_REQUESTED","DECLINED").contains(e.getDemoStatus())).count());
  model.addAttribute("pendingDemos",rows.stream().filter(e->"REQUESTED".equals(e.getDemoStatus())).count());
  model.addAttribute("activeAgreements",rows.stream().filter(e->"ACTIVE".equals(e.getAgreementStatus())).count());
  model.addAttribute("bookingRequests",rows.stream().filter(e->e.getBookingStatus()!=null&&!List.of("NOT_REQUESTED","DECLINED").contains(e.getBookingStatus())).count());
  model.addAttribute("days",List.of("MONDAY","TUESDAY","WEDNESDAY","THURSDAY","FRIDAY","SATURDAY","SUNDAY"));
  return "tutor/teacher-growth";
 }
 @PostMapping("/tutor-connect/teaching/growth/availability")
 public String add(@RequestParam String dayOfWeek,@RequestParam String startTime,@RequestParam String endTime,@RequestParam(defaultValue="BOTH") String teachingMode,Principal principal,RedirectAttributes ra){
  try{
   TutorProfile t=teacher(principal);
   if(!List.of("MONDAY","TUESDAY","WEDNESDAY","THURSDAY","FRIDAY","SATURDAY","SUNDAY").contains(dayOfWeek))throw new IllegalArgumentException("Choose a valid day.");
   LocalTime start=LocalTime.parse(startTime),end=LocalTime.parse(endTime);
   if(!end.isAfter(start))throw new IllegalArgumentException("End time must be later than start time.");
   if(!List.of("ONLINE","HOME_TUITION","BOTH").contains(teachingMode))throw new IllegalArgumentException("Choose a valid teaching mode.");
   List<TutorAvailability> existing=availability.findByTutorProfileIdOrderByDayOfWeekAscStartTimeAsc(t.getId());
   boolean overlap=existing.stream().filter(TutorAvailability::isActive).filter(x->dayOfWeek.equals(x.getDayOfWeek())).anyMatch(x->{LocalTime a=LocalTime.parse(x.getStartTime()),b=LocalTime.parse(x.getEndTime());return start.isBefore(b)&&end.isAfter(a);});
   if(overlap)throw new IllegalArgumentException("This time overlaps an existing availability slot.");
   TutorAvailability slot=new TutorAvailability();slot.setTutorProfileId(t.getId());slot.setTutorUserId(t.getUserId());slot.setDayOfWeek(dayOfWeek);slot.setStartTime(start.toString());slot.setEndTime(end.toString());slot.setTeachingMode(teachingMode);availability.save(slot);
   ra.addFlashAttribute("successMessage","Availability added and published to your teacher profile.");
  }catch(RuntimeException ex){ra.addFlashAttribute("errorMessage",ex.getMessage());}
  return "redirect:/tutor-connect/teaching/growth";
 }
 @PostMapping("/tutor-connect/teaching/growth/availability/{id}/remove")
 public String remove(@PathVariable String id,Principal principal,RedirectAttributes ra){
  try{TutorProfile t=teacher(principal);TutorAvailability slot=availability.findById(id).filter(x->t.getId().equals(x.getTutorProfileId())).orElseThrow(()->new IllegalArgumentException("Availability slot not found."));slot.setActive(false);slot.setUpdatedAt(Instant.now());availability.save(slot);ra.addFlashAttribute("successMessage","Availability slot removed.");}
  catch(RuntimeException ex){ra.addFlashAttribute("errorMessage",ex.getMessage());}
  return "redirect:/tutor-connect/teaching/growth";
 }
}
