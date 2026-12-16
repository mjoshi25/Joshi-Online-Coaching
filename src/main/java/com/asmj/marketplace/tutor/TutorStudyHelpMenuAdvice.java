package com.asmj.marketplace.tutor;

import java.security.Principal;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

@ControllerAdvice
public class TutorStudyHelpMenuAdvice {
    private final TutorConnectSettingsService settings;
    public TutorStudyHelpMenuAdvice(TutorConnectSettingsService settings) { this.settings = settings; }

    @ModelAttribute("aiStudyHelpMenuEnabled")
    public boolean aiStudyHelpMenuEnabled(Principal principal) {
        try {
            return principal != null && settings.isAiStudyHelpAllowed(principal.getName());
        } catch (RuntimeException ex) {
            return false;
        }
    }
}
