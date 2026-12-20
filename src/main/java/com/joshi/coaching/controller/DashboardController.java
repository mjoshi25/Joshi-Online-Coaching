package com.joshi.coaching.controller;

import com.joshi.coaching.model.Role;
import com.joshi.coaching.model.UserAccount;
import com.joshi.coaching.repository.UserAccountRepository;
import com.joshi.coaching.repository.AdminAuditEventRepository;
import com.joshi.coaching.tutor.TutorProfileRepository;
import com.joshi.coaching.tutor.TutorStudentProfileRepository;
import com.joshi.coaching.tutor.TutorMonthlyBillRepository;
import com.joshi.coaching.tutor.TutorSafetyReportRepository;
import com.joshi.coaching.tutor.TutorOffering;
import com.joshi.coaching.tutor.TutorOfferingRepository;
import com.joshi.coaching.tutor.TutorConnectSettingsService;
import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.Comparator;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import java.security.Principal;
import java.util.List;

@Controller
public class DashboardController {
    private final UserAccountRepository users;
    private final TutorProfileRepository teachers;
    private final TutorStudentProfileRepository students;
    private final TutorMonthlyBillRepository bills;
    private final TutorSafetyReportRepository safety;
    private final AdminAuditEventRepository audit;
    private final TutorOfferingRepository offerings;
    private final TutorConnectSettingsService coachingSettings;

    public DashboardController(UserAccountRepository users, TutorProfileRepository teachers,
            TutorStudentProfileRepository students, TutorMonthlyBillRepository bills,
            TutorSafetyReportRepository safety, AdminAuditEventRepository audit,
            TutorOfferingRepository offerings, TutorConnectSettingsService coachingSettings) {
        this.users = users; this.teachers = teachers; this.students = students;
        this.bills = bills; this.safety = safety; this.audit = audit;
        this.offerings = offerings; this.coachingSettings = coachingSettings;
    }

    @GetMapping("/")
    public String home(Model model) {
        List<TutorOffering> published = coachingSettings.get().isEnabled()
            ? offerings.findByActiveTrueOrderByClassNameAscSubjectAsc() : List.of();
        List<String> classes = published.stream().map(TutorOffering::getClassName)
            .filter(org.springframework.util.StringUtils::hasText).map(String::trim).distinct()
            .sorted(String.CASE_INSENSITIVE_ORDER).toList();
        List<String> subjects = published.stream().map(TutorOffering::getSubject)
            .filter(org.springframework.util.StringUtils::hasText).map(String::trim).distinct()
            .sorted(String.CASE_INSENSITIVE_ORDER).toList();
        List<Map<String,Object>> featured = new ArrayList<>();
        for (TutorOffering offering : published) {
            if (featured.size() >= 6) break;
            com.joshi.coaching.tutor.TutorProfile teacher = teachers.findById(offering.getTutorProfileId()).orElse(null);
            if (teacher == null || !"APPROVED".equalsIgnoreCase(teacher.getApplicationStatus())
                    || !"VERIFIED".equalsIgnoreCase(teacher.getIdentityVerificationStatus())
                    || teacher.getRegistrationValidUntil() == null
                    || !teacher.getRegistrationValidUntil().isAfter(Instant.now())) continue;
            Map<String,Object> card = new HashMap<>();
            card.put("offering", offering); card.put("teacher", teacher);
            featured.add(card);
        }
        model.addAttribute("homeClasses", classes);
        model.addAttribute("homeSubjects", subjects);
        model.addAttribute("featuredTeachers", featured);
        model.addAttribute("coachingSearchEnabled", coachingSettings.get().isEnabled());
        return "home";
    }

    @GetMapping("/dashboard") public String dashboard(Principal principal) {
        if (principal == null) return "redirect:/login";
        UserAccount user = users.findByEmailIgnoreCase(principal.getName()).orElseThrow();
        if (user.getRole() == Role.ROLE_ADMIN) return "redirect:/admin/dashboard";
        return "dashboard";
    }

    @GetMapping("/admin/dashboard")
    public String adminDashboard(Model model) {
        List<UserAccount> accounts = users.findAllByOrderByCreatedAtDesc();
        List<com.joshi.coaching.tutor.TutorProfile> teacherProfiles = teachers.findTop300ByOrderByUpdatedAtDesc();
        List<com.joshi.coaching.tutor.TutorMonthlyBill> recentBills = bills.findTop500ByOrderByUpdatedAtDesc();
        List<com.joshi.coaching.tutor.TutorSafetyReport> safetyReports = safety.findAllByOrderByCreatedAtDesc();

        model.addAttribute("pageTitle", "Coaching administration");
        model.addAttribute("dashboardRole", "ADMIN");
        model.addAttribute("adminTotalAccounts", accounts.size());
        model.addAttribute("adminEnabledAccounts", accounts.stream().filter(UserAccount::isEnabled).count());
        model.addAttribute("adminParentAccounts", accounts.stream().filter(a -> a.getRole() == Role.ROLE_CUSTOMER).count());
        model.addAttribute("adminStudentProfiles", students.findAllByOrderByCreatedAtDesc().size());
        model.addAttribute("adminTeacherApplications", teacherProfiles.size());
        model.addAttribute("adminPendingTeacherApplications", teacherProfiles.stream()
            .filter(t -> "SUBMITTED".equalsIgnoreCase(t.getApplicationStatus())).count());
        model.addAttribute("adminPendingSafetyReports", safetyReports.stream()
            .filter(r -> "OPEN".equalsIgnoreCase(r.getStatus()) || "ACTION_REQUIRED".equalsIgnoreCase(r.getStatus())).count());
        model.addAttribute("adminOutstandingBills", recentBills.stream()
            .filter(b -> b.getTuitionFeePaise() > b.getTotalPaidPaise()).count());
        model.addAttribute("adminAuditEvents", audit.findTop300ByOrderByCreatedAtDesc().size());
        return "dashboard";
    }
}
