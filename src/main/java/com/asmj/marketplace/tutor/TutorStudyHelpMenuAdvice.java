package com.asmj.marketplace.tutor;

import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

@ControllerAdvice
public class TutorStudyHelpMenuAdvice {
    private final TutorConnectSettingsService settings;
    public TutorStudyHelpMenuAdvice(TutorConnectSettingsService settings) { this.settings = settings; }

    @ModelAttribute("aiStudyHelpMenuEnabled")
    public boolean aiStudyHelpMenuEnabled() {
        try {
            TutorConnectSettings current = settings.get();
            return current.isEnabled() && current.isAiStudyHelpEnabled();
        } catch (RuntimeException ex) {
            return false;
        }
    }
}
