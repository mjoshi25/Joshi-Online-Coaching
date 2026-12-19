package com.joshi.coaching.tutor;

import com.joshi.coaching.model.Role;
import com.joshi.coaching.model.UserAccount;
import com.joshi.coaching.repository.UserAccountRepository;
import java.security.Principal;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

/** Authenticated REST facade for the existing Tutor Connect domain services. */
@RestController
@RequestMapping("/api/mobile/tutor-connect")
public class MobileTutorConnectController {
    private final UserAccountRepository users;
    private final TutorConnectSettingsService settings;
    private final TutorDiscoveryService discovery;
    private final TutorStudentService students;
    private final TutorEngagementService engagements;
    private final TutorSafetyService safety;
    private final TutorProfileRepository tutorProfiles;
    private final TutorClassroomService classroom;
    private final TutorBillingService billing;
    private final TutorOnboardingService onboarding;

    public MobileTutorConnectController(UserAccountRepository users, TutorConnectSettingsService settings,
            TutorDiscoveryService discovery, TutorStudentService students, TutorEngagementService engagements,
            TutorSafetyService safety, TutorProfileRepository tutorProfiles, TutorClassroomService classroom, TutorBillingService billing, TutorOnboardingService onboarding) {
        this.users=users; this.settings=settings; this.discovery=discovery; this.students=students;
        this.engagements=engagements; this.safety=safety; this.tutorProfiles=tutorProfiles; this.classroom=classroom; this.billing=billing; this.onboarding=onboarding;
    }
    private UserAccount actor(Principal p) {
        if (p==null) throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);
        return users.findByEmailIgnoreCase(p.getName()).filter(UserAccount::isEnabled)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED));
    }
    private UserAccount parent(Principal p) {
        UserAccount u=actor(p);
        if (u.getRole()!=Role.ROLE_CUSTOMER) throw new ResponseStatusException(HttpStatus.FORBIDDEN,"A customer/parent account is required.");
        return u;
    }
    private Map<String,Object> tutorView(TutorProfile t) {
        Map<String,Object> m=new LinkedHashMap<>(); m.put("id",t.getId()); m.put("name",t.getFullName());
        m.put("bio",t.getBio()); m.put("qualification",t.getHighestQualification()); m.put("experience",t.getTeachingExperience());
        m.put("subjects",t.getSubjects()); m.put("grades",t.getGrades()); m.put("modes",t.getTeachingModes());
        m.put("languages",t.getLanguages()); m.put("city",t.getCity()); m.put("state",t.getState()); m.put("pinCode",t.getPinCode());
        return m;
    }
    private Map<String,Object> studentView(TutorStudentProfile s) {
        Map<String,Object> m=new LinkedHashMap<>(); m.put("id",s.getId());m.put("name",s.getStudentDisplayName());m.put("ageBand",s.getAgeBand());
        m.put("grade",s.getGrade());m.put("subjects",s.getSubjects());m.put("learningMode",s.getLearningMode());m.put("city",s.getCity());
        m.put("pinCode",s.getPinCode());m.put("guardianConsent",s.isGuardianConsent());return m;
    }
    @GetMapping("/status") public Map<String,Object> status() {
        TutorConnectSettings c=settings.get(); Map<String,Object> m=new LinkedHashMap<>();m.put("enabled",c.isEnabled());
        m.put("aiStudyHelpEnabled",c.isAiStudyHelpEnabled());return m;
    }
    @GetMapping("/tutors") public List<Map<String,Object>> tutors(@RequestParam(required=false) String subject,
            @RequestParam(required=false) String grade,@RequestParam(required=false) String mode,
            @RequestParam(required=false) String city,@RequestParam(required=false) String pinCode,
            @RequestParam(required=false) String language,@RequestParam(required=false) String location) {
        return discovery.search(subject,grade,mode,city,pinCode,language,location).stream().map(this::tutorView).toList();
    }
    @GetMapping("/students") public List<Map<String,Object>> students(Principal p) { return students.list(parent(p)).stream().map(this::studentView).toList(); }
    @PostMapping("/students") public Map<String,Object> saveStudent(Principal p,@RequestBody StudentRequest r) {
        TutorStudentProfile f=new TutorStudentProfile();f.setId(r.id());f.setStudentDisplayName(r.name());f.setAgeBand(r.ageBand());f.setGrade(r.grade());
        f.setSubjects(r.subjects());f.setLearningMode(r.learningMode());f.setCity(r.city());f.setPinCode(r.pinCode());f.setGuardianRelationship(r.guardianRelationship());
        return studentView(students.save(parent(p),f,r.guardianConsent()));
    }
    @DeleteMapping("/students/{id}") public Map<String,Object> deleteStudent(Principal p,@PathVariable String id) { students.delete(parent(p),id);return Map.of("success",true); }
    @PostMapping("/enquiries") public Map<String,Object> enquire(Principal p,@RequestBody EnquiryRequest r) {
        TutorEngagement e=engagements.enquire(parent(p),r.tutorId(),r.studentId(),r.subject(),r.message());return engagementView(e);
    }
    @GetMapping("/enquiries") public List<Map<String,Object>> enquiries(Principal p) {
        UserAccount u=actor(p); List<TutorEngagement> rows=tutorProfiles.findByUserId(u.getId()).isPresent()?engagements.tutorList(u):engagements.parentList(u);
        return rows.stream().map(this::engagementView).toList();
    }
    @PostMapping("/enquiries/{id}/messages") public Map<String,Object> message(Principal p,@PathVariable String id,@RequestBody MessageRequest r) {return engagementView(engagements.message(actor(p),id,r.message()));}


    @GetMapping("/enquiries/{id}") public Map<String,Object> enquiryDetail(Principal p,@PathVariable String id) {
        return engagementView(engagements.findFor(actor(p),id));
    }
    @PostMapping("/enquiries/{id}/booking-request") public Map<String,Object> requestBooking(Principal p,@PathVariable String id,@RequestBody BookingRequest r) {
        return engagementView(engagements.requestBooking(parent(p),id,r.startDate(),r.days(),r.startTime(),r.endTime(),r.mode(),r.hourlyBudgetRupees()));
    }
    @PostMapping("/enquiries/{id}/demo") public Map<String,Object> requestDemo(Principal p,@PathVariable String id,@RequestBody DemoRequest r) {
        return engagementView(engagements.demo(actor(p),id,r.date(),r.time(),r.mode()));
    }
    @PostMapping("/enquiries/{id}/demo-decision") public Map<String,Object> demoDecision(Principal p,@PathVariable String id,@RequestBody DemoDecisionRequest r) {
        return engagementView(engagements.demoDecision(actor(p),id,r.accept()));
    }
    @PostMapping("/enquiries/{id}/agreement") public Map<String,Object> proposeAgreement(Principal p,@PathVariable String id,@RequestBody AgreementRequest r) {
        long paise=Math.multiplyExact(r.monthlyFeeRupees(),100L);
        return engagementView(engagements.propose(actor(p),id,paise,r.startDate(),r.schedule(),r.terms()));
    }
    @PostMapping("/enquiries/{id}/accept") public Map<String,Object> acceptAgreement(Principal p,@PathVariable String id) {
        return engagementView(engagements.accept(actor(p),id));
    }


    @GetMapping("/classroom/overview") public Map<String,Object> classroomOverview(Principal p) {
        UserAccount u=actor(p);
        return Map.of("agreements", classroom.agreements(u).stream().map(this::engagementView).toList(),
                "sessions", classroom.sessions(u).stream().map(this::sessionView).toList(),
                "tasks", classroom.tasks(u).stream().map(this::taskView).toList(),
                "submissions", classroom.submissions(u).stream().map(this::submissionView).toList(),
                "attendance", classroom.agreements(u).stream().flatMap(a -> classroom.attendance(u,a.getId()).stream()).map(a -> Map.of("sessionId",a.getSessionId(),"studentName",a.getStudentDisplayName(),"status",a.getStatus(),"remarks",a.getRemarks()==null?"":a.getRemarks(),"markedAt",a.getMarkedAt())).toList());
    }
    @PostMapping("/classroom/agreements/{id}/sessions") public Map<String,Object> schedule(Principal p,@PathVariable String id,@RequestBody SessionRequest r) {
        String meetingUrl=r.meetingUrl();
        if ("ONLINE".equals(r.mode()) && (meetingUrl==null || meetingUrl.isBlank())) {
            meetingUrl="https://meet.jit.si/asmj-tutor-"+java.util.UUID.randomUUID();
        }
        return sessionView(classroom.schedule(actor(p),id,r.title(),r.description(),r.startsAt(),r.durationMinutes(),r.mode(),meetingUrl));
    }
    @GetMapping("/enquiries/{id}/demo/meeting") public Map<String,Object> demoMeeting(Principal p,@PathVariable String id) { return Map.of("meetingUrl",engagements.demoMeetingUrl(actor(p),id)); }
    @GetMapping("/classroom/sessions/{id}/meeting") public Map<String,Object> sessionMeeting(Principal p,@PathVariable String id) { return Map.of("meetingUrl",classroom.meetingUrlFor(actor(p),id)); }
    @PostMapping("/classroom/sessions/{id}/attendance") public Map<String,Object> attendance(Principal p,@PathVariable String id,@RequestBody AttendanceRequest r) {
        TutorAttendance a=classroom.markAttendance(actor(p),id,r.status(),r.remarks());
        return Map.of("id",a.getId(),"status",a.getStatus(),"remarks",a.getRemarks());
    }
    @PostMapping("/classroom/agreements/{id}/tasks") public Map<String,Object> createTask(Principal p,@PathVariable String id,@RequestBody TaskRequest r) {
        return taskView(classroom.createTask(actor(p),id,r.type(),r.title(),r.instructions(),r.dueDate(),r.maxMarks(),r.resourceUrl()));
    }
    @PostMapping("/classroom/tasks/{id}/submit") public Map<String,Object> submit(Principal p,@PathVariable String id,@RequestBody SubmissionRequest r) {
        return submissionView(classroom.submit(actor(p),id,r.answer()));
    }
    @PostMapping("/classroom/submissions/{id}/grade") public Map<String,Object> grade(Principal p,@PathVariable String id,@RequestBody GradeRequest r) {
        return submissionView(classroom.grade(actor(p),id,r.marks(),r.feedback()));
    }
    @GetMapping("/billing") public List<Map<String,Object>> bills(Principal p) {
        UserAccount u=actor(p); List<TutorMonthlyBill> rows=tutorProfiles.findByUserId(u.getId()).isPresent()?billing.tutorBills(u):billing.parentBills(u);
        return rows.stream().map(this::billView).toList();
    }
    @PostMapping("/billing/agreements/{id}/issue") public Map<String,Object> issueBill(Principal p,@PathVariable String id,@RequestBody IssueBillRequest r) {
        return billView(billing.issue(actor(p),id,r.period()));
    }
    @PostMapping("/billing/{id}/direct-receipt") public Map<String,Object> directReceipt(Principal p,@PathVariable String id,@RequestBody ReceiptRequest r) {
        return billView(billing.tutorDeclareDirect(actor(p),id,r.amountPaise(),r.reference(),r.note()));
    }
    @PostMapping("/billing/{id}/confirm") public Map<String,Object> confirmBill(Principal p,@PathVariable String id,@RequestBody ConfirmBillRequest r) {
        return billView(billing.parentConfirm(actor(p),id,r.confirm(),r.reason()));
    }
    private Map<String,Object> sessionView(TutorClassSession x){Map<String,Object> m=new LinkedHashMap<>();m.put("id",x.getId());m.put("agreementId",x.getAgreementId());m.put("title",x.getTitle());m.put("subject",x.getSubject());m.put("startsAt",x.getStartsAt());m.put("durationMinutes",x.getDurationMinutes());m.put("mode",x.getMode());m.put("meetingUrl",x.getMeetingUrl());m.put("status",x.getStatus());m.put("studentName",x.getStudentDisplayName());return m;}
    private Map<String,Object> taskView(TutorLearningTask x){Map<String,Object> m=new LinkedHashMap<>();m.put("id",x.getId());m.put("agreementId",x.getAgreementId());m.put("type",x.getType());m.put("title",x.getTitle());m.put("instructions",x.getInstructions());m.put("dueDate",x.getDueDate());m.put("maxMarks",x.getMaxMarks());m.put("resourceUrl",x.getResourceUrl());m.put("studentName",x.getStudentDisplayName());return m;}
    private Map<String,Object> submissionView(TutorLearningSubmission x){Map<String,Object> m=new LinkedHashMap<>();m.put("id",x.getId());m.put("taskId",x.getTaskId());m.put("title",x.getStudentDisplayName());m.put("answer",x.getAnswer());m.put("status",x.getStatus());m.put("marksAwarded",x.getMarksAwarded());m.put("feedback",x.getFeedback());return m;}
    private Map<String,Object> billView(TutorMonthlyBill x){Map<String,Object> m=new LinkedHashMap<>();m.put("id",x.getId());m.put("agreementId",x.getAgreementId());m.put("period",x.getBillingPeriod());m.put("tuitionFeePaise",x.getTuitionFeePaise());m.put("totalPaidPaise",x.getTotalPaidPaise());m.put("paymentStatus",x.getPaymentStatus());return m;}
    public record SessionRequest(String title,String description,java.time.LocalDateTime startsAt,int durationMinutes,String mode,String meetingUrl){}
    public record AttendanceRequest(String status,String remarks){}
    public record TaskRequest(String type,String title,String instructions,java.time.LocalDate dueDate,double maxMarks,String resourceUrl){}
    public record SubmissionRequest(String answer){}
    public record GradeRequest(double marks,String feedback){}
    public record IssueBillRequest(String period){}
    public record ReceiptRequest(long amountPaise,String reference,String note){}
    public record ConfirmBillRequest(boolean confirm,String reason){}
@PostMapping("/safety-reports") public Map<String,Object> report(Principal p,@RequestBody SafetyRequest r) {
        TutorSafetyReport x=safety.submit(actor(p),r.agreementId(),r.category(),r.description(),r.severity());return safetyView(x);
    }
    @GetMapping("/safety-reports") public List<Map<String,Object>> reports(Principal p) {return safety.mine(actor(p)).stream().map(this::safetyView).toList();}
    private Map<String,Object> engagementView(TutorEngagement e) {Map<String,Object> m=new LinkedHashMap<>();m.put("id",e.getId());m.put("studentName",e.getStudentDisplayName());m.put("subject",e.getSubject());m.put("message",e.getMessage());m.put("status",e.getStatus());m.put("agreementStatus",e.getAgreementStatus());m.put("demoStatus",e.getDemoStatus());m.put("updatedAt",e.getUpdatedAt());m.put("demoDate",e.getDemoDate());m.put("demoTime",e.getDemoTime());m.put("demoMode",e.getDemoMode());m.put("demoMeetingUrl",e.getDemoMeetingUrl());m.put("monthlyFeePaise",e.getMonthlyFeePaise());m.put("scheduleSummary",e.getScheduleSummary());m.put("agreementTerms",e.getAgreementTerms());m.put("bookingReference",e.getBookingReference());m.put("bookingStatus",e.getBookingStatus());m.put("requestedStartDate",e.getRequestedStartDate());m.put("requestedDays",e.getRequestedDays());m.put("requestedStartTime",e.getRequestedStartTime());m.put("requestedEndTime",e.getRequestedEndTime());m.put("requestedMode",e.getRequestedMode());m.put("messages",e.getMessages().stream().map(x -> Map.of("role",x.getSenderRole(),"body",x.getBody(),"sentAt",x.getSentAt())).toList());return m;}
    private Map<String,Object> safetyView(TutorSafetyReport r) {Map<String,Object> m=new LinkedHashMap<>();m.put("id",r.getId());m.put("agreementId",r.getAgreementId());m.put("category",r.getCategory());m.put("description",r.getDescription());m.put("severity",r.getSeverity());m.put("status",r.getStatus());m.put("createdAt",r.getCreatedAt());return m;}
    public record StudentRequest(String id,String name,String ageBand,String grade,List<String> subjects,String learningMode,String city,String pinCode,String guardianRelationship,boolean guardianConsent){}
    public record EnquiryRequest(String tutorId,String studentId,String subject,String message){}
    public record MessageRequest(String message){}
    public record DemoRequest(java.time.LocalDate date,String time,String mode){}
    public record BookingRequest(java.time.LocalDate startDate,List<String> days,String startTime,String endTime,String mode,int hourlyBudgetRupees){}
    public record DemoDecisionRequest(boolean accept){}
    public record AgreementRequest(long monthlyFeeRupees,java.time.LocalDate startDate,String schedule,String terms){}
    public record SafetyRequest(String agreementId,String category,String description,String severity){}
}
