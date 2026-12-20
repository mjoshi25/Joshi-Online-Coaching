package com.joshi.coaching.tutor;

import com.joshi.coaching.model.Role;
import com.joshi.coaching.model.UserAccount;
import com.joshi.coaching.repository.UserAccountRepository;
import java.security.Principal;
import java.time.LocalDate;
import java.util.*;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

/** Parent-owned learning overview. Every record is scoped to the signed-in guardian. */
@Controller
public class ParentLearningProgressController {
    private final UserAccountRepository users;
    private final TutorStudentProfileRepository students;
    private final TutorEngagementRepository engagements;
    private final TutorAttendanceRepository attendance;
    private final TutorClassSessionRepository sessions;
    private final TutorLearningTaskRepository tasks;
    private final TutorLearningSubmissionRepository submissions;
    private final TutorAiLearningHistoryService aiHistory;

    public ParentLearningProgressController(UserAccountRepository users, TutorStudentProfileRepository students,
            TutorEngagementRepository engagements, TutorAttendanceRepository attendance,
            TutorClassSessionRepository sessions, TutorLearningTaskRepository tasks,
            TutorLearningSubmissionRepository submissions, TutorAiLearningHistoryService aiHistory) {
        this.users=users; this.students=students; this.engagements=engagements; this.attendance=attendance;
        this.sessions=sessions; this.tasks=tasks; this.submissions=submissions; this.aiHistory=aiHistory;
    }

    @GetMapping("/tutor-connect/progress")
    public String progress(Principal principal, Model model) {
        UserAccount parent=users.findByEmailIgnoreCase(principal.getName()).orElseThrow();
        if(parent.getRole()!=Role.ROLE_CUSTOMER) throw new IllegalStateException("This learning overview is available to parent/guardian accounts.");

        List<TutorStudentProfile> learners=students.findByGuardianUserIdOrderByCreatedAtDesc(parent.getId());
        List<TutorEngagement> allEngagements=engagements.findByParentUserIdOrderByUpdatedAtDesc(parent.getId());
        List<TutorClassSession> allSessions=sessions.findByParentUserIdOrTutorUserIdOrderByStartsAtDesc(parent.getId(),parent.getId());
        List<TutorLearningTask> allTasks=tasks.findByParentUserIdOrTutorUserIdOrderByCreatedAtDesc(parent.getId(),parent.getId());
        List<TutorAiLearningConversation> aiConversations=aiHistory.list(parent.getId());

        List<Map<String,Object>> rows=new ArrayList<>();
        int totalPresent=0, totalAttendance=0, totalAssignments=0, totalGraded=0, totalTests=0;
        for(TutorStudentProfile learner:learners) {
            List<TutorEngagement> learnerAgreements=allEngagements.stream()
                .filter(e->learner.getId().equals(e.getStudentProfileId()) && "ACTIVE".equals(e.getAgreementStatus())).toList();
            Set<String> agreementIds=new HashSet<>();
            learnerAgreements.forEach(e->agreementIds.add(e.getId()));
            List<TutorAttendance> learnerAttendance=learnerAgreements.stream()
                .flatMap(e->attendance.findByAgreementIdOrderByMarkedAtDesc(e.getId()).stream())
                .filter(a->learner.getId().equals(a.getStudentProfileId())).toList();
            List<TutorClassSession> learnerSessions=allSessions.stream()
                .filter(s->agreementIds.contains(s.getAgreementId())).toList();
            List<TutorLearningTask> learnerTasks=allTasks.stream()
                .filter(t->agreementIds.contains(t.getAgreementId()) && !"MATERIAL".equals(t.getType())).toList();
            List<TutorLearningSubmission> learnerSubmissions=learnerAgreements.stream()
                .flatMap(e->submissions.findByAgreementIdOrderBySubmittedAtDesc(e.getId()).stream())
                .filter(s->learner.getId().equals(s.getStudentProfileId())).toList();
            List<TutorAiLearningConversation> learnerAi=aiConversations.stream()
                .filter(c->learner.getId().equals(c.getLearnerProfileId())).toList();

            long present=learnerAttendance.stream().filter(a->"PRESENT".equals(a.getStatus())||"LATE".equals(a.getStatus())).count();
            long graded=learnerSubmissions.stream().filter(s->"GRADED".equals(s.getStatus())).count();
            long tests=learnerTasks.stream().filter(t->"TEST".equals(t.getType())).count();
            long assignments=learnerTasks.stream().filter(t->"ASSIGNMENT".equals(t.getType())).count();
            Map<String,Object> row=new LinkedHashMap<>();
            row.put("learner",learner); row.put("agreements",learnerAgreements);
            row.put("sessions",learnerSessions); row.put("attendance",learnerAttendance);
            row.put("tasks",learnerTasks); row.put("submissions",learnerSubmissions);
            row.put("aiConversations",learnerAi); row.put("present",present);
            row.put("attendanceCount",learnerAttendance.size()); row.put("graded",graded);
            row.put("assignments",assignments); row.put("tests",tests);
            row.put("upcomingSessions",learnerSessions.stream().filter(s->s.getStartsAt()!=null && s.getStartsAt().isAfter(java.time.LocalDateTime.now())).count());
            rows.add(row);
            totalPresent+=present; totalAttendance+=learnerAttendance.size();
            totalAssignments+=assignments; totalGraded+=graded; totalTests+=tests;
        }
        model.addAttribute("learnerRows",rows);
        model.addAttribute("learnerCount",learners.size());
        model.addAttribute("activeAgreements",allEngagements.stream().filter(e->"ACTIVE".equals(e.getAgreementStatus())).count());
        model.addAttribute("upcomingSessions",allSessions.stream().filter(s->s.getStartsAt()!=null && s.getStartsAt().isAfter(java.time.LocalDateTime.now())).count());
        model.addAttribute("totalPresent",totalPresent);
        model.addAttribute("totalAttendance",totalAttendance);
        model.addAttribute("totalAssignments",totalAssignments);
        model.addAttribute("totalGraded",totalGraded);
        model.addAttribute("totalTests",totalTests);
        model.addAttribute("aiConversationCount",aiConversations.size());
        model.addAttribute("today",LocalDate.now());
        return "tutor/parent-progress";
    }
}
