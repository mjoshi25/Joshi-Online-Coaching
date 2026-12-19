package com.joshi.coaching.tutor;

import com.joshi.coaching.model.UserAccount;
import java.time.Instant;
import java.util.*;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
public class MultiSubjectTuitionService {
 private final MultiSubjectTuitionRequestRepository requests;
 private final TutorProfileRepository tutors;
 private final TutorStudentProfileRepository students;
 private final TutorConnectSettingsService settings;
 private final com.joshi.coaching.notification.NotificationService notifications;
 public MultiSubjectTuitionService(MultiSubjectTuitionRequestRepository r,TutorProfileRepository t,TutorStudentProfileRepository s,TutorConnectSettingsService cfg,com.joshi.coaching.notification.NotificationService n){requests=r;tutors=t;students=s;settings=cfg;notifications=n;}
 public MultiSubjectTuitionRequest create(UserAccount parent,String tutorProfileId,String studentId,String grade,String mode,List<String> subjects,List<Long> budgets){
  if(!settings.get().isEnabled())throw new IllegalStateException("Tutor Connect is unavailable.");
  TutorProfile tutor=tutors.findById(tutorProfileId).orElseThrow(()->new IllegalArgumentException("Tutor not found."));
  if(!"APPROVED".equals(tutor.getApplicationStatus())||tutor.getRegistrationValidUntil()==null||!tutor.getRegistrationValidUntil().isAfter(Instant.now()))throw new IllegalArgumentException("Tutor is not currently accepting requests.");
  TutorStudentProfile student=students.findById(studentId).filter(x->parent.getId().equals(x.getGuardianUserId())&&x.isGuardianConsent()&&TutorStudentService.CONSENT_VERSION.equals(x.getConsentVersion())).orElseThrow(()->new IllegalArgumentException("Select a learner profile with current guardian consent."));
  if(subjects==null||budgets==null||subjects.isEmpty()||subjects.size()!=budgets.size()||subjects.size()>12)throw new IllegalArgumentException("Select 1–12 subjects and enter a budget for each.");
  MultiSubjectTuitionRequest req=new MultiSubjectTuitionRequest();req.setParentUserId(parent.getId());req.setTutorUserId(tutor.getUserId());req.setTutorProfileId(tutor.getId());req.setStudentProfileId(student.getId());req.setStudentDisplayName(student.getStudentDisplayName());req.setGrade(grade);req.setTeachingMode(mode);
  Set<String> unique=new HashSet<>();
  for(int i=0;i<subjects.size();i++){String subject=subjects.get(i)==null?"":subjects.get(i).trim();long budget=budgets.get(i)==null?0:budgets.get(i);if(!StringUtils.hasText(subject)||!unique.add(subject.toLowerCase(Locale.ROOT))||budget<100||budget>100000000L)throw new IllegalArgumentException("Each subject must be unique and have a valid maximum hourly budget.");if(tutor.getSubjects().stream().noneMatch(x->x.equalsIgnoreCase(subject)))throw new IllegalArgumentException("Tutor does not list "+subject+".");TuitionSubjectLine line=new TuitionSubjectLine();line.setSubject(subject);line.setMaximumHourlyBudgetPaise(budget);Integer defaultRate=tutor.getSubjectHourlyRates().get(subject);line.setTutorDefaultHourlyRatePaise(defaultRate==null?0:defaultRate.longValue()*100);req.getSubjects().add(line);}
  req.setUpdatedAt(Instant.now());MultiSubjectTuitionRequest saved=requests.save(req);notifications.notifyUser(saved.getTutorUserId(),"Multi-subject tuition request","A parent requested tuition for "+saved.getSubjects().size()+" subjects.","MULTI_TUITION",saved.getId());notifications.notifyAdmins("Tuition request needs review","A multi-subject tuition request was submitted.","MULTI_TUITION",saved.getId());return saved;
 }
 public List<MultiSubjectTuitionRequest> parentList(UserAccount u){return requests.findByParentUserIdOrderByUpdatedAtDesc(u.getId());}
 public List<MultiSubjectTuitionRequest> tutorList(UserAccount u){return requests.findByTutorUserIdOrderByUpdatedAtDesc(u.getId());}
 public List<MultiSubjectTuitionRequest> adminList(){return requests.findTop500ByOrderByUpdatedAtDesc();}
 public MultiSubjectTuitionRequest get(UserAccount u,String id){MultiSubjectTuitionRequest r=requests.findById(id).orElseThrow(()->new IllegalArgumentException("Request not found."));if(!u.getId().equals(r.getParentUserId())&&!u.getId().equals(r.getTutorUserId())&&u.getRole()!=com.joshi.coaching.model.Role.ROLE_ADMIN)throw new IllegalArgumentException("You cannot access this request.");return r;}
 public MultiSubjectTuitionRequest adminDecision(String id,int index,String decision){MultiSubjectTuitionRequest r=requests.findById(id).orElseThrow();TuitionSubjectLine l=line(r,index);if(!"PENDING".equals(l.getAdminDecision()))throw new IllegalStateException("Admin has already decided this subject.");if(!List.of("ACCEPTED","REJECTED").contains(decision))throw new IllegalArgumentException("Invalid decision.");l.setAdminDecision(decision);l.setStatus("ACCEPTED".equals(decision)?"ADMIN_ACCEPTED":"REJECTED");touch(r);return requests.save(r);}
 public MultiSubjectTuitionRequest tutorFinalise(UserAccount tutor,String id,int index,long ratePaise,String note){MultiSubjectTuitionRequest r=get(tutor,id);if(!tutor.getId().equals(r.getTutorUserId()))throw new IllegalArgumentException("Only assigned tutor can make the offer.");TuitionSubjectLine l=line(r,index);if(!"ACCEPTED".equals(l.getAdminDecision())||!"ADMIN_ACCEPTED".equals(l.getStatus()))throw new IllegalStateException("Only admin-accepted subjects can receive a final offer.");if(ratePaise<1||ratePaise>1000000000L)throw new IllegalArgumentException("Enter a valid hourly rate.");l.setProposedHourlyRatePaise(ratePaise);l.setFinalHourlyRatePaise(ratePaise);l.setTutorNote(note==null?"":note.trim());l.setFinalisedAt(Instant.now());l.setStatus("FINAL_OFFER");touch(r);MultiSubjectTuitionRequest saved=requests.save(r);notifications.notifyUser(r.getParentUserId(),"Final tuition offer ready","The tutor has finalised the offer for "+l.getSubject()+". You can accept or decline it.","MULTI_TUITION",r.getId());return saved;}
 public MultiSubjectTuitionRequest parentDecision(UserAccount parent,String id,int index,boolean accept){MultiSubjectTuitionRequest r=get(parent,id);if(!parent.getId().equals(r.getParentUserId()))throw new IllegalArgumentException("Only the parent can respond.");TuitionSubjectLine l=line(r,index);if(!"FINAL_OFFER".equals(l.getStatus()))throw new IllegalStateException("There is no final offer awaiting your decision.");l.setStatus(accept?"FINAL_ACCEPTED":"FINAL_DECLINED");l.setParentDecisionAt(Instant.now());touch(r);MultiSubjectTuitionRequest saved=requests.save(r);notifications.notifyUser(r.getTutorUserId(),accept?"Final tuition offer accepted":"Final tuition offer declined",l.getSubject()+" offer was "+(accept?"accepted":"declined")+".","MULTI_TUITION",r.getId());return saved;}
 private TuitionSubjectLine line(MultiSubjectTuitionRequest r,int i){if(i<0||i>=r.getSubjects().size())throw new IllegalArgumentException("Invalid subject selection.");return r.getSubjects().get(i);}
 private void touch(MultiSubjectTuitionRequest r){r.setUpdatedAt(Instant.now());}
}
