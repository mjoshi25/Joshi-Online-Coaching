package com.joshi.coaching.tutor;

import com.joshi.coaching.model.UserAccount;
import com.joshi.coaching.repository.UserAccountRepository;
import java.security.Principal;
import java.time.Instant;
import java.util.*;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class TutorCatalogueController {
 private final UserAccountRepository users;
 private final TutorProfileRepository profiles;
 private final TutorOfferingRepository offerings;
 private final TutorStudentProfileRepository students;
 private final TutorEngagementService engagements;
 private final TutorConnectSettingsService settings;
 private final TutorAvailabilityRepository availability;
 public TutorCatalogueController(UserAccountRepository u,TutorProfileRepository p,TutorOfferingRepository o,TutorStudentProfileRepository s,TutorEngagementService e,TutorConnectSettingsService c,TutorAvailabilityRepository a){users=u;profiles=p;offerings=o;students=s;engagements=e;settings=c;availability=a;}
 private boolean sameClass(String a,String b){String x=a==null?"":a.replaceAll("[^0-9]","");String y=b==null?"":b.replaceAll("[^0-9]","");return !x.isEmpty()&&x.equals(y);}
 private UserAccount account(Principal p){return users.findByEmailIgnoreCase(p.getName()).orElseThrow();}
 private TutorProfile approvedTeacher(Principal p){UserAccount u=account(p);TutorProfile t=profiles.findByUserId(u.getId()).orElseThrow(()->new IllegalStateException("Complete your teacher profile first."));if(!"APPROVED".equals(t.getApplicationStatus())||t.getRegistrationValidUntil()==null||!t.getRegistrationValidUntil().isAfter(Instant.now())||!"VERIFIED".equals(t.getIdentityVerificationStatus()))throw new IllegalStateException("Your teacher profile must be approved, verified and currently active before publishing classes.");return t;}
 @GetMapping("/tutor-connect/teaching/classes") public String manage(Principal p,Model m){TutorProfile t=approvedTeacher(p);m.addAttribute("profile",t);m.addAttribute("offerings",offerings.findByTutorProfileIdOrderByClassNameAscSubjectAsc(t.getId()));m.addAttribute("classes",t.getGrades());m.addAttribute("subjectsByClass",t.getSubjectsByClass());m.addAttribute("legacySubjects",t.getSubjects());return "tutor/manage-classes";}
 @PostMapping("/tutor-connect/teaching/classes") public String save(@RequestParam(required=false) String id,@RequestParam String className,@RequestParam String subject,@RequestParam long hourlyFeeRupees,@RequestParam(defaultValue="BOTH") String teachingMode,Principal p,RedirectAttributes ra){try{TutorProfile t=approvedTeacher(p);List<String> approvedSubjects=t.getSubjectsByClass().getOrDefault(className,t.getSubjects());
 if(!t.getGrades().contains(className)||!approvedSubjects.contains(subject))throw new IllegalArgumentException("Choose a subject approved for the selected class.");if(hourlyFeeRupees<1||hourlyFeeRupees>1000000)throw new IllegalArgumentException("Enter an hourly fee between ₹1 and ₹10,00,000.");if(!List.of("ONLINE","HOME_TUITION","BOTH").contains(teachingMode))throw new IllegalArgumentException("Choose a valid teaching mode.");TutorOffering o;
 if(id!=null&&!id.isBlank())o=offerings.findById(id).filter(x->x.getTutorProfileId().equals(t.getId())).orElseThrow(()->new IllegalArgumentException("Class entry not found."));
 else o=offerings.findByTutorProfileIdOrderByClassNameAscSubjectAsc(t.getId()).stream().filter(x->x.getClassName().equalsIgnoreCase(className)&&x.getSubject().equalsIgnoreCase(subject)).findFirst().orElseGet(TutorOffering::new);o.setTutorProfileId(t.getId());o.setTutorUserId(t.getUserId());o.setClassName(className);o.setSubject(subject);o.setHourlyFeeRupees(hourlyFeeRupees);o.setTeachingMode(teachingMode);o.setActive(true);o.setUpdatedAt(Instant.now());offerings.save(o);ra.addFlashAttribute("successMessage","Class and subject charge saved.");}catch(RuntimeException ex){ra.addFlashAttribute("errorMessage",ex.getMessage());}return "redirect:/tutor-connect/teaching/classes";}
 @PostMapping("/tutor-connect/teaching/classes/{id}/deactivate") public String deactivate(@PathVariable String id,Principal p,RedirectAttributes ra){try{TutorProfile t=approvedTeacher(p);TutorOffering o=offerings.findById(id).filter(x->x.getTutorProfileId().equals(t.getId())).orElseThrow();o.setActive(false);o.setUpdatedAt(Instant.now());offerings.save(o);ra.addFlashAttribute("successMessage","Class entry removed from student search.");}catch(RuntimeException ex){ra.addFlashAttribute("errorMessage",ex.getMessage());}return "redirect:/tutor-connect/teaching/classes";}
 @GetMapping("/tutor-connect/classes") public String search(@RequestParam(required=false) String className,@RequestParam(required=false) String subject,Principal p,Model m){if(!settings.get().isEnabled()){m.addAttribute("closed",true);m.addAttribute("availableClasses",List.of());m.addAttribute("availableSubjects",List.of());return "tutor/class-search";}List<TutorOffering> published=offerings.findByActiveTrueOrderByClassNameAscSubjectAsc();List<String> availableClasses=published.stream().map(TutorOffering::getClassName).filter(StringUtils::hasText).map(String::trim).distinct().sorted(String.CASE_INSENSITIVE_ORDER).toList();List<String> availableSubjects=published.stream().map(TutorOffering::getSubject).filter(StringUtils::hasText).map(String::trim).distinct().sorted(String.CASE_INSENSITIVE_ORDER).toList();List<Map<String,Object>> results=new ArrayList<>();for(TutorOffering o:published){if(StringUtils.hasText(className)&&!sameClass(o.getClassName(),className))continue;if(StringUtils.hasText(subject)&&!o.getSubject().toLowerCase(Locale.ROOT).contains(subject.trim().toLowerCase(Locale.ROOT)))continue;TutorProfile t=profiles.findById(o.getTutorProfileId()).orElse(null);if(t==null||!"APPROVED".equals(t.getApplicationStatus())||!"VERIFIED".equals(t.getIdentityVerificationStatus())||t.getRegistrationValidUntil()==null||!t.getRegistrationValidUntil().isAfter(Instant.now()))continue;Map<String,Object> row=new HashMap<>();row.put("offering",o);row.put("teacher",t);row.put("seoPath","/learn/"+o.getClassName().toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9]+","-").replaceAll("(^-|-$)","")+"/"+o.getSubject().toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9]+","-").replaceAll("(^-|-$)",""));results.add(row);}m.addAttribute("results",results);m.addAttribute("availableClasses",availableClasses);m.addAttribute("availableSubjects",availableSubjects);m.addAttribute("className",className);m.addAttribute("subject",subject);m.addAttribute("learners",p==null?List.of():students.findByGuardianUserIdOrderByCreatedAtDesc(account(p).getId()).stream().filter(x->x.isGuardianConsent()&&TutorStudentService.CONSENT_VERSION.equals(x.getConsentVersion())).toList());return "tutor/class-search";}
 @GetMapping("/tutor-connect/teachers/{id}")
 public String publicTeacherProfile(@PathVariable String id,Model m) {
  TutorProfile teacher=profiles.findById(id)
   .filter(t->"APPROVED".equalsIgnoreCase(t.getApplicationStatus()))
   .filter(t->"VERIFIED".equalsIgnoreCase(t.getIdentityVerificationStatus()))
   .filter(t->t.getRegistrationValidUntil()!=null&&t.getRegistrationValidUntil().isAfter(Instant.now()))
   .orElseThrow(()->new org.springframework.web.server.ResponseStatusException(org.springframework.http.HttpStatus.NOT_FOUND,"Teacher profile not found"));
  List<TutorOffering> activeOfferings=offerings.findByTutorProfileIdOrderByClassNameAscSubjectAsc(teacher.getId())
   .stream().filter(TutorOffering::isActive).toList();
  m.addAttribute("teacher",teacher);
  m.addAttribute("offerings",activeOfferings);
  m.addAttribute("availability",availability.findByTutorProfileIdAndActiveTrueOrderByDayOfWeekAscStartTimeAsc(teacher.getId()));
  return "tutor/public-teacher-profile";
 }
 @PostMapping("/tutor-connect/classes/enquire") public String enquire(@RequestParam String offeringId,@RequestParam String studentId,@RequestParam String message,Principal p,RedirectAttributes ra){try{UserAccount parent=account(p);TutorOffering o=offerings.findById(offeringId).filter(TutorOffering::isActive).orElseThrow(()->new IllegalArgumentException("This class is no longer available."));TutorStudentProfile student=students.findById(studentId).filter(x->parent.getId().equals(x.getGuardianUserId())&&x.isGuardianConsent()&&TutorStudentService.CONSENT_VERSION.equals(x.getConsentVersion())).orElseThrow(()->new IllegalArgumentException("Choose a learner profile with current guardian consent."));if(!sameClass(o.getClassName(),student.getGrade()))throw new IllegalArgumentException("This teacher's offering does not match the learner's class.");TutorEngagement e=engagements.enquire(parent,o.getTutorProfileId(),studentId,o.getSubject(),message);engagements.setAdvertisedRateSnapshot(parent,e.getId(),Math.toIntExact(o.getHourlyFeeRupees()));ra.addFlashAttribute("successMessage","Your enquiry has been sent to the teacher.");return "redirect:/tutor-connect/enquiries/"+e.getId();}catch(RuntimeException ex){ra.addFlashAttribute("errorMessage",ex.getMessage());return "redirect:/tutor-connect/classes";}}
}
