package com.joshi.coaching.tutor;

import com.joshi.coaching.model.UserAccount;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
public class TutorEngagementService {
 private final TutorEngagementRepository engagements; private final TutorProfileRepository tutors; private final TutorStudentProfileRepository students; private final TutorConnectSettingsService settings; private final com.joshi.coaching.notification.NotificationService notifications;
 public TutorEngagementService(TutorEngagementRepository e,TutorProfileRepository t,TutorStudentProfileRepository s,TutorConnectSettingsService c,com.joshi.coaching.notification.NotificationService n){engagements=e;tutors=t;students=s;settings=c;notifications=n;}
 public List<TutorEngagement> parentList(UserAccount u){return engagements.findByParentUserIdOrderByUpdatedAtDesc(u.getId());}
 public List<TutorEngagement> tutorList(UserAccount u){return engagements.findByTutorUserIdOrderByUpdatedAtDesc(u.getId());}
 public TutorEngagement findFor(UserAccount u,String id){TutorEngagement e=engagements.findById(id).orElseThrow(()->new IllegalArgumentException("Enquiry not found."));if(!u.getId().equals(e.getParentUserId())&&!u.getId().equals(e.getTutorUserId()))throw new IllegalArgumentException("You do not have access to this enquiry.");return e;}
 public TutorEngagement enquire(UserAccount parent,String tutorId,String studentId,String subject,String message){ensureEnabled();TutorProfile t=tutors.findById(tutorId).orElseThrow(()->new IllegalArgumentException("Tutor not found."));if(!"APPROVED".equals(t.getApplicationStatus())||t.getRegistrationValidUntil()==null||!t.getRegistrationValidUntil().isAfter(Instant.now())||!"VERIFIED".equals(t.getIdentityVerificationStatus())||(settings.get().isQualificationVerificationRequired()&& !"VERIFIED".equals(t.getQualificationVerificationStatus())))throw new IllegalArgumentException("This tutor is not currently eligible for enquiries.");TutorStudentProfile s=students.findById(studentId).filter(x->parent.getId().equals(x.getGuardianUserId())&&x.isGuardianConsent()&&TutorStudentService.CONSENT_VERSION.equals(x.getConsentVersion())).orElseThrow(()->new IllegalArgumentException("Select a learner profile you manage with current guardian consent."));if(!StringUtils.hasText(subject)||!StringUtils.hasText(message))throw new IllegalArgumentException("Subject and enquiry message are required.");TutorEngagement e=new TutorEngagement();e.setParentUserId(parent.getId());e.setTutorUserId(t.getUserId());e.setTutorProfileId(t.getId());e.setStudentProfileId(s.getId());e.setStudentDisplayName(s.getStudentDisplayName());e.setSubject(subject.trim());e.setTutorHourlyRateSnapshotRupees(t.getSubjectHourlyRates()==null?0:t.getSubjectHourlyRates().getOrDefault(subject.trim(),0));e.setMessage(message.trim());e.getMessages().add(new TutorEngagementMessage(parent.getId(),"PARENT",message.trim()));TutorEngagement saved=engagements.save(e);notifications.notifyUser(saved.getTutorUserId(),"New tutor enquiry","A parent has sent a tuition enquiry for "+saved.getStudentDisplayName()+".","TUTOR_CONNECT",saved.getId());return saved;}
 public TutorEngagement setAdvertisedRateSnapshot(UserAccount parent,String id,int hourlyRateRupees){TutorEngagement e=findFor(parent,id);if(!parent.getId().equals(e.getParentUserId()))throw new IllegalArgumentException("Only the parent can create this enquiry.");if(hourlyRateRupees<1)throw new IllegalArgumentException("Invalid advertised hourly fee.");e.setTutorHourlyRateSnapshotRupees(hourlyRateRupees);e.setUpdatedAt(Instant.now());return engagements.save(e);}
 public TutorEngagement message(UserAccount u,String id,String body){TutorEngagement e=findFor(u,id);if(!StringUtils.hasText(body)||body.trim().length()>2000)throw new IllegalArgumentException("Message must contain 1–2000 characters.");if("CANCELLED".equals(e.getStatus()))throw new IllegalArgumentException("This enquiry is closed.");e.getMessages().add(new TutorEngagementMessage(u.getId(),u.getId().equals(e.getParentUserId())?"PARENT":"TUTOR",body.trim()));e.setUpdatedAt(Instant.now());TutorEngagement saved=engagements.save(e);String recipient=u.getId().equals(e.getParentUserId())?e.getTutorUserId():e.getParentUserId();notifications.notifyUser(recipient,"New tutor message","You received a new message about "+e.getSubject()+".","TUTOR_CONNECT",e.getId());return saved;}
 public TutorEngagement demo(UserAccount u,String id,LocalDate date,String time,String mode){TutorEngagement e=findFor(u,id);if(!u.getId().equals(e.getParentUserId()))throw new IllegalArgumentException("Only the parent/guardian can request a demo.");if(date==null||date.isBefore(LocalDate.now())||!StringUtils.hasText(time)||!List.of("ONLINE","HOME_TUITION").contains(mode))throw new IllegalArgumentException("Choose a future date, time and valid demo mode.");e.setDemoDate(date);e.setDemoTime(time.trim());e.setDemoMode(mode);e.setDemoMeetingUrl(null);e.setDemoStatus("REQUESTED");e.setUpdatedAt(Instant.now());TutorEngagement saved=engagements.save(e);notifications.notifyUser(e.getTutorUserId(),"Demo request received","A parent requested a demo for "+e.getStudentDisplayName()+".","TUTOR_CONNECT",e.getId());return saved;}
 public TutorEngagement requestBooking(UserAccount u,String id,LocalDate startDate,List<String> days,String startTime,String endTime,String mode,int hourlyBudgetRupees){
  TutorEngagement e=findFor(u,id);
  if(!u.getId().equals(e.getParentUserId()))throw new IllegalArgumentException("Only the parent/guardian can request tuition booking.");
  if(startDate==null||startDate.isBefore(LocalDate.now())||days==null||days.isEmpty()||!StringUtils.hasText(startTime)||!StringUtils.hasText(endTime)||!List.of("ONLINE","HOME_TUITION").contains(mode)||hourlyBudgetRupees<1||hourlyBudgetRupees>100000)throw new IllegalArgumentException("Choose a future start date, at least one day, start/end time and teaching mode.");
  java.time.LocalTime from; java.time.LocalTime to;
  try{from=java.time.LocalTime.parse(startTime);to=java.time.LocalTime.parse(endTime);}catch(Exception ex){throw new IllegalArgumentException("Enter valid booking times.");}
  if(!to.isAfter(from))throw new IllegalArgumentException("End time must be after start time.");
  List<String> allowed=List.of("MONDAY","TUESDAY","WEDNESDAY","THURSDAY","FRIDAY","SATURDAY","SUNDAY");
  List<String> normalized=days.stream().filter(x->x!=null).map(x->x.trim().toUpperCase(java.util.Locale.ROOT)).distinct().toList();
  if(normalized.isEmpty()||!allowed.containsAll(normalized))throw new IllegalArgumentException("Select valid weekdays.");
  e.setRequestedStartDate(startDate);e.setRequestedDays(new java.util.ArrayList<>(normalized));e.setRequestedStartTime(from.toString());e.setRequestedEndTime(to.toString());e.setRequestedMode(mode);e.setRequestedHourlyBudgetRupees(hourlyBudgetRupees);e.setBookingStatus("REQUESTED");e.setUpdatedAt(Instant.now());
  TutorEngagement saved=engagements.save(e);
  notifications.notifyUser(e.getTutorUserId(),"Tuition booking request received","A parent requested tuition for "+e.getStudentDisplayName()+" in "+e.getSubject()+".","TUTOR_CONNECT",e.getId());
  return saved;
 }
 private void ensureNoBookingConflict(TutorEngagement candidate){
  if(candidate.getRequestedDays()==null||candidate.getRequestedDays().isEmpty())return;
  java.time.LocalTime from=java.time.LocalTime.parse(candidate.getRequestedStartTime());java.time.LocalTime to=java.time.LocalTime.parse(candidate.getRequestedEndTime());
  for(TutorEngagement other:engagements.findByTutorUserIdAndAgreementStatus(candidate.getTutorUserId(),"ACTIVE")){
   if(other.getId().equals(candidate.getId())||other.getRequestedDays()==null||other.getRequestedDays().isEmpty()||other.getRequestedStartDate()==null)continue;
   if(other.getStartDate()!=null&&other.getStartDate().isAfter(candidate.getRequestedStartDate()))continue;
   boolean sameDay=other.getRequestedDays().stream().anyMatch(candidate.getRequestedDays()::contains);
   if(!sameDay)continue;
   java.time.LocalTime otherFrom=java.time.LocalTime.parse(other.getRequestedStartTime());java.time.LocalTime otherTo=java.time.LocalTime.parse(other.getRequestedEndTime());
   if(from.isBefore(otherTo)&&otherFrom.isBefore(to))throw new IllegalArgumentException("This tutor already has an active class during one or more selected days/times. Please choose another slot.");
  }
 }
 public TutorEngagement bookingDecision(UserAccount u,String id,boolean accept){
  TutorEngagement e=findFor(u,id);
  if(!u.getId().equals(e.getTutorUserId()))throw new IllegalArgumentException("Only the assigned tutor can respond to a tuition booking request.");
  if(!"REQUESTED".equals(e.getBookingStatus()))throw new IllegalArgumentException("There is no pending tuition booking request.");
  if(accept){ensureNoBookingConflict(e);e.setBookingStatus("ACCEPTED");}
  else e.setBookingStatus("DECLINED");
  e.setUpdatedAt(Instant.now());
  TutorEngagement saved=engagements.save(e);
  notifications.notifyUser(e.getParentUserId(),accept?"Tuition request accepted":"Tuition request declined",accept?"The tutor accepted your preferred tuition schedule.":"The tutor declined your preferred tuition schedule. You can discuss alternatives.","TUTOR_CONNECT",e.getId());
  return saved;
 }
 public TutorEngagement demoDecision(UserAccount u,String id,boolean accept){
  TutorEngagement e=findFor(u,id);
  if(!u.getId().equals(e.getTutorUserId()))throw new IllegalArgumentException("Only the tutor can respond to a demo request.");
  if(!"REQUESTED".equals(e.getDemoStatus()))throw new IllegalArgumentException("There is no pending demo request.");
  e.setDemoStatus(accept?"CONFIRMED":"DECLINED");
  if(accept && "ONLINE".equals(e.getDemoMode())) e.setDemoMeetingUrl(jitsiRoom("demo"));
  else e.setDemoMeetingUrl(null);
  e.setUpdatedAt(Instant.now());TutorEngagement saved=engagements.save(e);
  notifications.notifyUser(e.getParentUserId(),accept?"Demo confirmed":"Demo declined",accept?"The tutor confirmed your demo request.":"The tutor declined your demo request. You can discuss another time.","TUTOR_CONNECT",e.getId());
  return saved;
 }
 public String demoMeetingUrl(UserAccount u,String id){
  TutorEngagement e=findFor(u,id);
  if(!"CONFIRMED".equals(e.getDemoStatus())||!"ONLINE".equals(e.getDemoMode())||!StringUtils.hasText(e.getDemoMeetingUrl()))throw new IllegalArgumentException("The online demo is not confirmed or is unavailable.");
  return e.getDemoMeetingUrl();
 }
 private String jitsiRoom(String purpose){
  String room="asmj-tutor-"+purpose+"-"+java.util.UUID.randomUUID().toString().replace("-","")+java.util.UUID.randomUUID().toString().substring(0,8);
  return "https://meet.jit.si/"+room;
 }
 public TutorEngagement propose(UserAccount u,String id,long hourlyRatePaise,LocalDate start){
  TutorEngagement e=findFor(u,id);
  if(!u.getId().equals(e.getTutorUserId()))throw new IllegalArgumentException("Only the tutor can propose tuition terms.");
  if(hourlyRatePaise<100||hourlyRatePaise>100000000L||start==null||start.isBefore(LocalDate.now()))
   throw new IllegalArgumentException("Enter a valid hourly charge and future start date.");
  if("REQUESTED".equals(e.getBookingStatus()))ensureNoBookingConflict(e);
  e.setHourlyRatePaise(hourlyRatePaise);e.setMonthlyFeePaise(0L);
  e.setCommissionPercentSnapshot(0d);e.setMonthlyCommissionPaise(0L);e.setStartDate(start);
  String schedule="To be agreed between parent and tutor";
  if(e.getRequestedDays()!=null&&!e.getRequestedDays().isEmpty()&&e.getRequestedStartTime()!=null&&e.getRequestedEndTime()!=null)
   schedule=String.join(", ",e.getRequestedDays())+", "+e.getRequestedStartTime()+"–"+e.getRequestedEndTime()+" ("+e.getRequestedMode()+")";
  e.setScheduleSummary(schedule);
  e.setAgreementTerms("Subject: "+e.getSubject()+". Hourly tuition charge: ₹"+java.math.BigDecimal.valueOf(hourlyRatePaise).divide(java.math.BigDecimal.valueOf(100))+" per hour. Fees are calculated from completed classes marked present.");
  e.setAgreementStatus("PENDING_PARENT_ACCEPTANCE");e.setParentAcceptedAt(null);e.setTutorAcceptedAt(Instant.now());e.setUpdatedAt(Instant.now());
  TutorEngagement saved=engagements.save(e);
  notifications.notifyUser(e.getParentUserId(),"Hourly tuition proposal received","The tutor proposed an hourly rate for "+e.getSubject()+". Review and accept the agreement.","TUTOR_CONNECT",e.getId());
  return saved;
 }
 public TutorEngagement decline(UserAccount u,String id){TutorEngagement e=findFor(u,id);if(!u.getId().equals(e.getParentUserId()))throw new IllegalArgumentException("Only the parent/guardian can decline the final hourly charge.");if(!"PENDING_PARENT_ACCEPTANCE".equals(e.getAgreementStatus()))throw new IllegalArgumentException("There is no final charge awaiting your decision.");e.setAgreementStatus("DECLINED");e.setUpdatedAt(Instant.now());TutorEngagement saved=engagements.save(e);notifications.notifyUser(e.getTutorUserId(),"Hourly charge declined","The parent declined the final hourly charge for "+e.getSubject()+".","TUTOR_CONNECT",e.getId());return saved;}
 public TutorEngagement accept(UserAccount u,String id){TutorEngagement e=findFor(u,id);if(!"PENDING_PARENT_ACCEPTANCE".equals(e.getAgreementStatus()))throw new IllegalArgumentException("There is no agreement awaiting your acceptance.");if(!u.getId().equals(e.getParentUserId()))throw new IllegalArgumentException("Only the parent/guardian can accept this proposal.");e.setParentAcceptedAt(Instant.now());double rate=settings.get().getDefaultMonthlyCommissionPercent();e.setCommissionPercentSnapshot(rate);e.setMonthlyCommissionPaise(e.getHourlyRatePaise()>0?0L:java.math.BigDecimal.valueOf(e.getMonthlyFeePaise()).multiply(java.math.BigDecimal.valueOf(rate)).divide(java.math.BigDecimal.valueOf(100),0,java.math.RoundingMode.HALF_UP).longValueExact());e.setAgreementStatus("ACTIVE");e.setStatus("AGREEMENT_ACTIVE");if("REQUESTED".equals(e.getBookingStatus())){e.setBookingReference("JOC-"+java.util.UUID.randomUUID().toString().substring(0,8).toUpperCase(java.util.Locale.ROOT));e.setBookingStatus("CONFIRMED");}e.setUpdatedAt(Instant.now());TutorEngagement saved=engagements.save(e);notifications.notifyUser(e.getTutorUserId(),"Tuition agreement activated","The parent accepted the tuition proposal.","TUTOR_CONNECT",e.getId());return saved;}
 private void ensureEnabled(){if(!settings.get().isEnabled())throw new IllegalStateException("Tutor Connect is temporarily unavailable.");}
}
