package com.asmj.marketplace.tutor;

import com.asmj.marketplace.model.Role;
import com.asmj.marketplace.model.UserAccount;
import com.asmj.marketplace.repository.UserAccountRepository;
import java.security.Principal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class TutorConnectPortalController {
    private final UserAccountRepository users; private final TutorStudentService students; private final TutorStudentProfileRepository studentProfiles; private final TutorDiscoveryService discovery; private final TutorConnectSettingsService settings; private final TutorStudyHelpService studyHelp;
    public TutorConnectPortalController(UserAccountRepository users,TutorStudentService students,TutorStudentProfileRepository studentProfiles,TutorDiscoveryService discovery,TutorConnectSettingsService settings,TutorStudyHelpService studyHelp){this.users=users;this.students=students;this.studentProfiles=studentProfiles;this.discovery=discovery;this.settings=settings;this.studyHelp=studyHelp;}
    private UserAccount account(Principal p){return users.findByEmailIgnoreCase(p.getName()).orElseThrow();}
    private UserAccount customer(Principal p){UserAccount u=account(p);if(u.getRole()!=Role.ROLE_CUSTOMER)throw new IllegalStateException("Please sign in with a customer/parent account to manage student profiles.");return u;}
    @GetMapping("/tutor-connect/study-help") public String studyHelp(Principal p,Model m){
        if(!settings.get().isEnabled() || !settings.get().isAiStudyHelpEnabled()){m.addAttribute("closed",true);return "tutor/study-help";}
        UserAccount u=customer(p);
        m.addAttribute("studentProfiles",students.list(u));
        m.addAttribute("studyHelpEnabled", true);
        return "tutor/study-help";
    }
    @PostMapping("/tutor-connect/study-help/ask") public String askStudyQuestion(@RequestParam String studentProfileId,@RequestParam String subject,@RequestParam(value="question",required=false,defaultValue="") String question,@RequestParam(value="studyImage",required=false) org.springframework.web.multipart.MultipartFile studyImage,@RequestParam(value="cameraImage",required=false) org.springframework.web.multipart.MultipartFile cameraImage,Principal p,Model m){
        UserAccount guardian=customer(p);
        if(!settings.get().isEnabled() || !settings.get().isAiStudyHelpEnabled()){m.addAttribute("closed",true);return "tutor/study-help";}
        m.addAttribute("studentProfiles",students.list(guardian));
        m.addAttribute("studyHelpEnabled",true);
        m.addAttribute("selectedStudentId",studentProfileId);
        m.addAttribute("selectedSubject",subject);
        m.addAttribute("question",question);
        try {
            TutorStudentProfile learner=studentProfiles.findById(studentProfileId)
                .filter(x->guardian.getId().equals(x.getGuardianUserId()) && x.isGuardianConsent() && TutorStudentService.CONSENT_VERSION.equals(x.getConsentVersion()))
                .orElseThrow(()->new IllegalArgumentException("Choose a learner profile with current parent/guardian consent."));
            org.springframework.web.multipart.MultipartFile selectedImage =
                (cameraImage != null && !cameraImage.isEmpty()) ? cameraImage : studyImage;
            if (selectedImage != null && !selectedImage.isEmpty()) {
                m.addAttribute("answer",studyHelp.answer(learner,subject,question,selectedImage.getBytes(),selectedImage.getContentType()));
                m.addAttribute("uploadedImageName",selectedImage.getOriginalFilename());
            } else {
                m.addAttribute("answer",studyHelp.answer(learner,subject,question));
            }
            m.addAttribute("answeredFor",learner.getStudentDisplayName());
        } catch(Exception ex) { m.addAttribute("studyError",ex.getMessage()); }
        return "tutor/study-help";
    }
    @GetMapping("/tutor-connect/students") public String students(Principal p,Model m){if(!settings.get().isEnabled()){m.addAttribute("closed",true);return "tutor/students";}UserAccount u=customer(p);m.addAttribute("students",students.list(u));m.addAttribute("student",new TutorStudentProfile());m.addAttribute("editing",false);m.addAttribute("consentVersion",TutorStudentService.CONSENT_VERSION);return "tutor/students";}
    @GetMapping("/tutor-connect/students/{id}/edit") public String editStudent(@PathVariable String id,Principal p,Model m){if(!settings.get().isEnabled())return "redirect:/tutor-connect/students";UserAccount u=customer(p);TutorStudentProfile selected=studentProfiles.findById(id).filter(x->u.getId().equals(x.getGuardianUserId())).orElseThrow();m.addAttribute("students",students.list(u));m.addAttribute("student",selected);m.addAttribute("editing",true);m.addAttribute("consentVersion",TutorStudentService.CONSENT_VERSION);return "tutor/students";}
    @PostMapping("/tutor-connect/students") public String saveStudent(@ModelAttribute("student") TutorStudentProfile form,@RequestParam(defaultValue="false") boolean guardianConsent,Principal p,RedirectAttributes ra){try{students.save(customer(p),form,guardianConsent);ra.addFlashAttribute("successMessage","Student profile saved with guardian consent.");}catch(RuntimeException ex){ra.addFlashAttribute("errorMessage",ex.getMessage());}return "redirect:/tutor-connect/students";}
    @PostMapping("/tutor-connect/students/{id}/delete") public String deleteStudent(@PathVariable String id,Principal p,RedirectAttributes ra){try{students.delete(customer(p),id);ra.addFlashAttribute("successMessage","Student profile deleted.");}catch(RuntimeException ex){ra.addFlashAttribute("errorMessage",ex.getMessage());}return "redirect:/tutor-connect/students";}
    @GetMapping("/tutor-connect/tutors") public String tutors(@RequestParam(required=false) String subject,@RequestParam(required=false) String grade,@RequestParam(required=false) String mode,@RequestParam(required=false) String city,@RequestParam(required=false) String pinCode,@RequestParam(required=false) String language,@RequestParam(required=false) String location,Principal principal,Model m){if(!settings.get().isEnabled()){m.addAttribute("closed",true);return "tutor/directory";}m.addAttribute("tutors",discovery.search(subject,grade,mode,city,pinCode,language,location));m.addAttribute("subject",subject);m.addAttribute("grade",grade);m.addAttribute("mode",mode);m.addAttribute("city",city);m.addAttribute("pinCode",pinCode);m.addAttribute("language",language);m.addAttribute("location",location);if(principal!=null){UserAccount u=account(principal);if(u.getRole()==Role.ROLE_CUSTOMER)m.addAttribute("students",students.list(u));}return "tutor/directory";}
}
