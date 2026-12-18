package com.joshi.coaching.academic;

import com.joshi.coaching.model.UserAccount;
import com.joshi.coaching.repository.UserAccountRepository;
import java.security.Principal;
import java.util.List;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class StudyLibraryController {
    private final StudyMaterialRepository materials; private final UserAccountRepository users;
    public StudyLibraryController(StudyMaterialRepository materials, UserAccountRepository users) { this.materials=materials; this.users=users; }
    @GetMapping("/tutor-connect/study-materials") public String library(Principal principal, Model model) {
        UserAccount account=users.findByEmailIgnoreCase(principal.getName()).orElseThrow();
        List<StudyMaterial> all=materials.findAllByOrderByCreatedAtDesc();
        model.addAttribute("materials", all); model.addAttribute("pageTitle", "Study material library");
        model.addAttribute("learnerName", account.getFullName()); return "tutor/study-material-library";
    }
}
