package com.joshi.coaching.controller;

import com.joshi.coaching.academic.BatchEnrollmentRepository;
import com.joshi.coaching.academic.CoachingBatchRepository;
import com.joshi.coaching.model.UserAccount;
import com.joshi.coaching.repository.UserAccountRepository;
import com.joshi.coaching.tutor.*;
import java.util.*;
import java.util.stream.Collectors;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

/** Admin-only directory and complete relationship views for teacher and learner profiles. */
@Controller
public class AdminPeopleController {
    private final UserAccountRepository users;
    private final TutorProfileRepository teachers;
    private final TutorStudentProfileRepository students;
    private final TutorOfferingRepository offerings;
    private final TutorEngagementRepository engagements;
    private final TutorMonthlyBillRepository bills;
    private final TutorClassSessionRepository sessions;
    private final BatchEnrollmentRepository batchEnrollments;
    private final CoachingBatchRepository batches;

    public AdminPeopleController(UserAccountRepository users, TutorProfileRepository teachers,
            TutorStudentProfileRepository students, TutorOfferingRepository offerings,
            TutorEngagementRepository engagements, TutorMonthlyBillRepository bills,
            TutorClassSessionRepository sessions, BatchEnrollmentRepository batchEnrollments,
            CoachingBatchRepository batches) {
        this.users = users; this.teachers = teachers; this.students = students;
        this.offerings = offerings; this.engagements = engagements; this.bills = bills;
        this.sessions = sessions; this.batchEnrollments = batchEnrollments; this.batches = batches;
    }

    @GetMapping("/admin/tutor-connect/teachers")
    public String teacherDirectory(@RequestParam(required=false) String q, Model model) {
        String term = clean(q).toLowerCase(Locale.ROOT);
        List<Map<String,Object>> rows = teachers.findAll().stream().map(profile -> {
            UserAccount account = users.findById(profile.getUserId()).orElse(null);
            Map<String,Object> row = new LinkedHashMap<>(); row.put("profile", profile); row.put("account", account);
            row.put("offeringCount", offerings.findByTutorProfileIdOrderByClassNameAscSubjectAsc(profile.getId()).size());
            return row;
        }).filter(row -> term.isEmpty() || contains(((TutorProfile)row.get("profile")).getFullName(),term)
                || contains(((TutorProfile)row.get("profile")).getEmail(),term)
                || (row.get("account") != null && contains(((UserAccount)row.get("account")).getEmail(),term)))
          .sorted(Comparator.comparing(row -> Optional.ofNullable(((TutorProfile)row.get("profile")).getUpdatedAt()).orElse(java.time.Instant.EPOCH), Comparator.reverseOrder()))
          .toList();
        model.addAttribute("teachers", rows); model.addAttribute("q", clean(q));
        return "admin/tutor-connect-teachers";
    }

    @GetMapping("/admin/tutor-connect/teachers/{id}")
    public String teacherDetail(@PathVariable String id, Model model) {
        TutorProfile profile = teachers.findById(id).orElseThrow();
        UserAccount account = users.findById(profile.getUserId()).orElse(null);
        model.addAttribute("teacher", profile); model.addAttribute("account", account);
        model.addAttribute("offerings", offerings.findByTutorProfileIdOrderByClassNameAscSubjectAsc(id));
        model.addAttribute("enquiries", engagements.findByTutorUserIdOrderByUpdatedAtDesc(profile.getUserId()));
        model.addAttribute("bills", bills.findByTutorUserIdOrderByBillingPeriodDesc(profile.getUserId()));
        model.addAttribute("sessions", sessions.findByParentUserIdOrTutorUserIdOrderByStartsAtDesc("", profile.getUserId()));
        return "admin/tutor-connect-teacher-detail";
    }

    @GetMapping("/admin/students/{id}")
    public String studentDetail(@PathVariable String id, Model model) {
        TutorStudentProfile student = students.findById(id).orElseThrow();
        UserAccount guardian = users.findById(student.getGuardianUserId()).orElse(null);
        List<TutorEngagement> studentEnquiries = engagements.findByParentUserIdOrderByUpdatedAtDesc(student.getGuardianUserId()).stream()
                .filter(e -> id.equals(e.getStudentProfileId())).toList();
        List<TutorMonthlyBill> studentBills = bills.findByParentUserIdOrderByBillingPeriodDesc(student.getGuardianUserId()).stream()
                .filter(b -> Objects.equals(student.getStudentDisplayName(), b.getStudentDisplayName())).toList();
        List<TutorClassSession> studentSessions = sessions.findByParentUserIdOrTutorUserIdOrderByStartsAtDesc(student.getGuardianUserId(), "").stream()
                .filter(s -> Objects.equals(student.getStudentDisplayName(), s.getStudentDisplayName())).toList();
        List<?> enrollments = batchEnrollments.findByGuardianUserId(student.getGuardianUserId()).stream()
                .filter(e -> id.equals(e.getStudentProfileId())).toList();
        Map<String,String> batchNames = batches.findAll().stream().collect(Collectors.toMap(b -> b.getId(), b -> b.getName(), (a,b) -> a));
        model.addAttribute("student", student); model.addAttribute("guardian", guardian);
        model.addAttribute("enquiries", studentEnquiries); model.addAttribute("bills", studentBills);
        model.addAttribute("sessions", studentSessions); model.addAttribute("enrollments", enrollments);
        model.addAttribute("batchNames", batchNames);
        return "admin/student-profile-detail";
    }

    private static String clean(String value) { return value == null ? "" : value.trim(); }
    private static boolean contains(String value, String term) { return value != null && value.toLowerCase(Locale.ROOT).contains(term); }
}
