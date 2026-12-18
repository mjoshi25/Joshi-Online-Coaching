package com.joshi.coaching.controller;

import com.joshi.coaching.tutor.TutorStudentProfile;
import com.joshi.coaching.tutor.TutorStudentProfileRepository;
import java.util.Locale;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import java.security.Principal;
import java.time.Instant;

@Controller
public class AdminStudentController {
    private final TutorStudentProfileRepository students;
    private final com.joshi.coaching.service.AdminAuditService audit;
    public AdminStudentController(TutorStudentProfileRepository students, com.joshi.coaching.service.AdminAuditService audit) { this.students = students; this.audit = audit; }

    @GetMapping("/admin/students")
    public String students(@RequestParam(required=false) String q, Model model) {
        var all = students.findAllByOrderByCreatedAtDesc();
        String term = q == null ? "" : q.trim().toLowerCase(Locale.ROOT);
        var filtered = all.stream().filter(s ->
            term.isEmpty()
            || safe(s.getStudentDisplayName()).toLowerCase(Locale.ROOT).contains(term)
            || safe(s.getGuardianEmail()).toLowerCase(Locale.ROOT).contains(term)
            || safe(s.getGrade()).toLowerCase(Locale.ROOT).contains(term)
            || safe(s.getCity()).toLowerCase(Locale.ROOT).contains(term))
            .toList();
        model.addAttribute("students", filtered);
        model.addAttribute("q", q == null ? "" : q);
        model.addAttribute("totalStudents", all.size());
        model.addAttribute("pageTitle", "Student admissions");
        return "admin/students";
    }

    @PostMapping("/admin/students/{id}/admission")
    public String updateAdmission(@PathVariable String id, @RequestParam String status,
                                  Principal principal, RedirectAttributes redirect) {
        try {
            if (!java.util.List.of("PENDING_REVIEW", "ENROLLED", "ON_HOLD", "REJECTED").contains(status))
                throw new IllegalArgumentException("Invalid admission status.");
            TutorStudentProfile student = students.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Learner profile not found."));
            student.setAdmissionStatus(status);
            student.setUpdatedAt(Instant.now());
            students.save(student);
            audit.record(principal == null ? "system" : principal.getName(),
                "STUDENT_ADMISSION_" + status, "STUDENT_PROFILE", id,
                "Admission status changed to " + status);
            redirect.addFlashAttribute("successMessage", "Student admission status updated.");
        } catch (RuntimeException ex) {
            redirect.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/admin/students";
    }

    private String safe(String value) { return value == null ? "" : value; }
}
