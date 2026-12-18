package com.joshi.coaching.academic;

import com.joshi.coaching.model.Role;
import com.joshi.coaching.model.UserAccount;
import com.joshi.coaching.repository.UserAccountRepository;
import com.joshi.coaching.tutor.TutorStudentProfile;
import com.joshi.coaching.tutor.TutorStudentProfileRepository;
import com.joshi.coaching.notification.NotificationService;
import com.joshi.coaching.service.AdminAuditService;
import java.security.Principal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.*;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/tutor-connect")
public class BatchLearningController {
    private final UserAccountRepository users;
    private final CoachingBatchRepository batches;
    private final BatchEnrollmentRepository enrollments;
    private final BatchClassSessionRepository sessions;
    private final BatchAttendanceRepository attendance;
    private final BatchAssignmentRepository assignments;
    private final BatchAssignmentSubmissionRepository submissions;
    private final TutorStudentProfileRepository students;
    private final NotificationService notifications;
    private final AdminAuditService audit;

    public BatchLearningController(UserAccountRepository users, CoachingBatchRepository batches,
            BatchEnrollmentRepository enrollments, BatchClassSessionRepository sessions,
            BatchAttendanceRepository attendance, BatchAssignmentRepository assignments,
            BatchAssignmentSubmissionRepository submissions, TutorStudentProfileRepository students,
            NotificationService notifications, AdminAuditService audit) {
        this.users=users; this.batches=batches; this.enrollments=enrollments; this.sessions=sessions;
        this.attendance=attendance; this.assignments=assignments; this.submissions=submissions;
        this.students=students; this.notifications=notifications; this.audit=audit;
    }

    private UserAccount account(Principal p) {
        UserAccount u=users.findByEmailIgnoreCase(p.getName()).orElseThrow(()->new IllegalStateException("Account not found."));
        if(u.getRole()!=Role.ROLE_CUSTOMER) throw new IllegalStateException("Use a parent or approved teacher account.");
        return u;
    }
    private void requireTeacherAccess(UserAccount u) {
        if (!u.isTeacherAccessEnabled()) throw new IllegalStateException("Teacher access has not been granted or has been revoked. Please contact the administrator.");
    }
    private CoachingBatch ownedBatch(String id,UserAccount u) {
        CoachingBatch b=batches.findById(id).orElseThrow(()->new IllegalArgumentException("Batch not found."));
        if(!u.getId().equals(b.getTeacherUserId())) throw new IllegalStateException("You are not assigned to this batch.");
        return b;
    }

    @GetMapping("/teaching")
    public String teaching(Principal p,Model m) {
        UserAccount u=account(p);
        requireTeacherAccess(u);
        List<CoachingBatch> mine=batches.findAllByOrderByCreatedAtDesc().stream().filter(b->u.getId().equals(b.getTeacherUserId())).toList();
        Set<String> ids=new HashSet<>(); mine.forEach(b->ids.add(b.getId()));
        List<BatchClassSession> mySessions=sessions.findAllByOrderByCreatedAtDesc().stream().filter(s->ids.contains(s.getBatchId())).toList();
        List<BatchAssignment> myAssignments=assignments.findAllByOrderByCreatedAtDesc().stream().filter(a->ids.contains(a.getBatchId())).toList();
        Map<String,List<BatchAttendance>> attendanceMap=new HashMap<>();
        for(BatchClassSession s:mySessions) attendanceMap.put(s.getId(),attendance.findBySessionId(s.getId()));
        Map<String,List<BatchAssignmentSubmission>> submissionMap=new HashMap<>();
        for(BatchAssignment a:myAssignments) submissionMap.put(a.getId(),submissions.findByAssignmentId(a.getId()));
        m.addAttribute("batches",mine); m.addAttribute("sessions",mySessions); m.addAttribute("assignments",myAssignments);
        m.addAttribute("attendanceMap",attendanceMap); m.addAttribute("submissionMap",submissionMap);
        m.addAttribute("pageTitle","Teacher workspace"); return "tutor/batch-teaching";
    }

    @PostMapping("/teaching/batches/{batchId}/assignments")
    public String createAssignment(@PathVariable String batchId,@RequestParam String title,@RequestParam String instructions,
            @RequestParam String dueDate,@RequestParam(defaultValue="HOMEWORK") String type,@RequestParam(defaultValue="0") double maxMarks,
            @RequestParam(required=false) String resourceUrl,Principal p,RedirectAttributes ra) {
        try {
            UserAccount u=account(p); requireTeacherAccess(u); CoachingBatch b=ownedBatch(batchId,u);
            if(!"ACTIVE".equals(b.getStatus())) throw new IllegalStateException("Assignments can only be published for active batches.");
            if(!StringUtils.hasText(title)||title.trim().length()>120) throw new IllegalArgumentException("Enter an assignment title (up to 120 characters).");
            if(!StringUtils.hasText(instructions)||instructions.trim().length()>5000) throw new IllegalArgumentException("Instructions are required and must be under 5,000 characters.");
            LocalDate due=LocalDate.parse(dueDate); if(due.isBefore(LocalDate.now())) throw new IllegalArgumentException("Due date cannot be in the past.");
            if(!List.of("HOMEWORK","PRACTICE","PROJECT","TEST").contains(type)) throw new IllegalArgumentException("Choose a valid learning activity type.");
            if(maxMarks<0||maxMarks>10000) throw new IllegalArgumentException("Maximum marks must be between 0 and 10,000.");
            if(StringUtils.hasText(resourceUrl)&&!(resourceUrl.startsWith("https://")||resourceUrl.startsWith("http://"))) throw new IllegalArgumentException("Resource link must be a valid HTTP(S) URL.");
            BatchAssignment a=new BatchAssignment(); a.setBatchId(b.getId()); a.setBatchName(b.getName()); a.setType(type); a.setTitle(title.trim());
            a.setInstructions(instructions.trim()); a.setDueDate(due.toString()); a.setMaxMarks(maxMarks);
            a.setResourceUrl(resourceUrl==null?"":resourceUrl.trim()); a.setCreatedByTeacherUserId(u.getId()); assignments.save(a);
            for(BatchEnrollment e:enrollments.findByBatchId(b.getId())) if("ENROLLED".equals(e.getStatus()))
                notifications.notifyUser(e.getGuardianUserId(),"New class assignment",a.getTitle()+" has been assigned for "+b.getName()+". Due "+a.getDueDate()+".","BATCH_ASSIGNMENT",a.getId());
            audit.record(u.getEmail(),"BATCH_ASSIGNMENT_CREATED","BATCH_ASSIGNMENT",a.getId(),"Published "+a.getTitle()+" for "+b.getName());
            ra.addFlashAttribute("successMessage","Assignment published and parents notified.");
        } catch(RuntimeException ex){ra.addFlashAttribute("errorMessage",ex.getMessage());}
        return "redirect:/tutor-connect/teaching";
    }

    @PostMapping("/teaching/sessions/{sessionId}/teacher-attendance")
    public String teacherAttendance(@PathVariable String sessionId,@RequestParam String status,Principal p,RedirectAttributes ra) {
        try {
            UserAccount u=account(p); requireTeacherAccess(u);
            BatchClassSession session=sessions.findById(sessionId).orElseThrow(()->new IllegalArgumentException("Class session not found."));
            ownedBatch(session.getBatchId(),u);
            if(!List.of("PRESENT","LATE").contains(status)) throw new IllegalArgumentException("Teacher attendance can be marked Present or Late.");
            session.setTeacherAttendanceStatus(status); session.setTeacherAttendanceMarkedBy(u.getEmail());
            session.setTeacherAttendanceMarkedAt(Instant.now()); sessions.save(session);
            audit.record(u.getEmail(),"TEACHER_ATTENDANCE_"+status,"BATCH_CLASS_SESSION",sessionId,"Teacher attendance recorded for "+session.getBatchName());
            ra.addFlashAttribute("successMessage","Your class attendance was recorded.");
        } catch(RuntimeException ex){ra.addFlashAttribute("errorMessage",ex.getMessage());}
        return "redirect:/tutor-connect/teaching";
    }

    @PostMapping("/teaching/sessions/{sessionId}/attendance/{attendanceId}")
    public String markAttendance(@PathVariable String sessionId,@PathVariable String attendanceId,
            @RequestParam String status,@RequestParam(required=false) String remarks,Principal p,RedirectAttributes ra) {
        try {
            UserAccount u=account(p); requireTeacherAccess(u);
            BatchClassSession session=sessions.findById(sessionId).orElseThrow(()->new IllegalArgumentException("Class session not found."));
            ownedBatch(session.getBatchId(),u);
            if(!List.of("PRESENT","ABSENT","LATE","EXCUSED").contains(status)) throw new IllegalArgumentException("Invalid attendance status.");
            BatchAttendance a=attendance.findById(attendanceId).orElseThrow(()->new IllegalArgumentException("Attendance record not found."));
            if(!sessionId.equals(a.getSessionId())) throw new IllegalArgumentException("Attendance record does not belong to this session.");
            a.setStatus(status); a.setRemarks(remarks==null?"":remarks.trim()); a.setMarkedBy(u.getEmail()); a.setMarkedAt(Instant.now()); attendance.save(a);
            audit.record(u.getEmail(),"BATCH_ATTENDANCE_UPDATED","BATCH_ATTENDANCE",a.getId(),"Attendance marked "+status+" for "+a.getStudentName());
            if("ABSENT".equals(status)) notifications.notifyUser(a.getGuardianUserId(),"Student absent from class",a.getStudentName()+" was marked absent for "+session.getBatchName()+" on "+session.getSessionDate()+".","BATCH_ATTENDANCE",sessionId);
            ra.addFlashAttribute("successMessage","Attendance saved.");
        } catch(RuntimeException ex){ra.addFlashAttribute("errorMessage",ex.getMessage());}
        return "redirect:/tutor-connect/teaching";
    }

    @PostMapping("/teaching/submissions/{submissionId}/grade")
    public String grade(@PathVariable String submissionId,@RequestParam double marks,@RequestParam(required=false) String feedback,
            Principal p,RedirectAttributes ra) {
        try {
            UserAccount u=account(p); requireTeacherAccess(u); BatchAssignmentSubmission sub=submissions.findById(submissionId).orElseThrow();
            BatchAssignment a=assignments.findById(sub.getAssignmentId()).orElseThrow(); ownedBatch(a.getBatchId(),u);
            if(marks<0||marks>a.getMaxMarks()) throw new IllegalArgumentException("Marks must be between zero and the assignment maximum.");
            if(feedback!=null&&feedback.length()>3000) throw new IllegalArgumentException("Feedback is too long.");
            sub.setMarks(marks); sub.setFeedback(feedback==null?"":feedback.trim()); sub.setStatus("GRADED");
            sub.setGradedBy(u.getEmail()); sub.setGradedAt(Instant.now()); submissions.save(sub);
            notifications.notifyUser(sub.getGuardianUserId(),"Assignment graded",a.getTitle()+" has been graded. Marks: "+marks+" / "+a.getMaxMarks()+".","BATCH_ASSIGNMENT",a.getId());
            audit.record(u.getEmail(),"BATCH_ASSIGNMENT_GRADED","BATCH_ASSIGNMENT_SUBMISSION",sub.getId(),"Graded "+sub.getStudentName()+" for "+a.getTitle());
            ra.addFlashAttribute("successMessage","Submission graded and parent notified.");
        } catch(RuntimeException ex){ra.addFlashAttribute("errorMessage",ex.getMessage());}
        return "redirect:/tutor-connect/teaching";
    }

    @GetMapping("/learning")
    public String learning(Principal p,Model m) {
        UserAccount u=account(p);
        List<TutorStudentProfile> children=students.findByGuardianUserIdOrderByCreatedAtDesc(u.getId());
        Set<String> childIds=new HashSet<>(); children.forEach(s->childIds.add(s.getId()));
        List<BatchEnrollment> enrolled=enrollments.findByGuardianUserId(u.getId()).stream().filter(e->"ENROLLED".equals(e.getStatus())).toList();
        Set<String> batchIds=new HashSet<>(); enrolled.forEach(e->batchIds.add(e.getBatchId()));
        List<BatchClassSession> mySessions=sessions.findAllByOrderByCreatedAtDesc().stream().filter(s->batchIds.contains(s.getBatchId())).toList();
        List<BatchAttendance> myAttendance=attendance.findByGuardianUserIdOrderByMarkedAtDesc(u.getId());
        List<BatchAssignment> myAssignments=assignments.findAllByOrderByCreatedAtDesc().stream().filter(a->batchIds.contains(a.getBatchId())).toList();
        List<BatchAssignmentSubmission> mySubmissions=submissions.findByGuardianUserIdOrderBySubmittedAtDesc(u.getId());
        m.addAttribute("children",children); m.addAttribute("sessions",mySessions); m.addAttribute("attendance",myAttendance);
        m.addAttribute("assignments",myAssignments); m.addAttribute("submissions",mySubmissions);
        m.addAttribute("pageTitle","Student learning workspace"); return "tutor/batch-learning";
    }

    @PostMapping("/learning/assignments/{assignmentId}/submit")
    public String submit(@PathVariable String assignmentId,@RequestParam String studentProfileId,
            @RequestParam String answer,Principal p,RedirectAttributes ra) {
        try {
            UserAccount u=account(p);
            TutorStudentProfile child=students.findById(studentProfileId).filter(s->u.getId().equals(s.getGuardianUserId())&&s.isGuardianConsent())
                .orElseThrow(()->new IllegalArgumentException("Select a learner profile belonging to your account with guardian consent."));
            BatchAssignment a=assignments.findById(assignmentId).orElseThrow(()->new IllegalArgumentException("Assignment not found."));
            if(!"PUBLISHED".equals(a.getStatus())) throw new IllegalArgumentException("This assignment is not open for submissions.");
            boolean enrolled=enrollments.findByBatchId(a.getBatchId()).stream().anyMatch(e->child.getId().equals(e.getStudentProfileId())&&"ENROLLED".equals(e.getStatus()));
            if(!enrolled) throw new IllegalArgumentException("This learner is not enrolled in the assignment batch.");
            if(!StringUtils.hasText(answer)||answer.trim().length()>10000) throw new IllegalArgumentException("Enter your answer (up to 10,000 characters).");
            if(LocalDate.now().isAfter(LocalDate.parse(a.getDueDate()))) throw new IllegalArgumentException("The assignment deadline has passed.");
            BatchAssignmentSubmission sub=submissions.findByAssignmentIdAndStudentProfileId(assignmentId,studentProfileId).orElseGet(BatchAssignmentSubmission::new);
            sub.setAssignmentId(a.getId()); sub.setBatchId(a.getBatchId()); sub.setStudentProfileId(child.getId());
            sub.setStudentName(child.getStudentDisplayName()); sub.setGuardianUserId(u.getId()); sub.setAnswer(answer.trim());
            sub.setStatus("SUBMITTED"); sub.setSubmittedAt(Instant.now()); sub.setMarks(null); sub.setFeedback(""); sub.setGradedAt(null); sub.setGradedBy(null);
            submissions.save(sub);
            notifications.notifyUser(a.getCreatedByTeacherUserId(),"New assignment submission",child.getStudentDisplayName()+" submitted "+a.getTitle()+".","BATCH_ASSIGNMENT",a.getId());
            ra.addFlashAttribute("successMessage","Assignment submitted successfully.");
        } catch(RuntimeException ex){ra.addFlashAttribute("errorMessage",ex.getMessage());}
        return "redirect:/tutor-connect/learning";
    }
}
