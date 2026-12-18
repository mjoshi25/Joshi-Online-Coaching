package com.joshi.coaching.tutor;

import com.joshi.coaching.model.UserAccount;
import java.time.Instant;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
public class TutorStudentService {
    public static final String CONSENT_VERSION = "TUTOR-GUARDIAN-CONSENT-1.0";
    private final TutorStudentProfileRepository repository;
    private final TutorConnectSettingsService settings;
    public TutorStudentService(TutorStudentProfileRepository repository, TutorConnectSettingsService settings){this.repository=repository;this.settings=settings;}
    public List<TutorStudentProfile> list(UserAccount guardian){return repository.findByGuardianUserIdOrderByCreatedAtDesc(guardian.getId());}
    public TutorStudentProfile save(UserAccount guardian, TutorStudentProfile form, boolean consent){
        if(!settings.get().isEnabled()) throw new IllegalStateException("Tutor Connect is temporarily unavailable.");
        if(!consent) throw new IllegalArgumentException("A parent or legal guardian must accept the student privacy and safety consent.");
        if(!StringUtils.hasText(form.getStudentDisplayName())||!StringUtils.hasText(form.getAgeBand())||!StringUtils.hasText(form.getGrade())||form.getSubjects().isEmpty()||!StringUtils.hasText(form.getLearningMode())||!StringUtils.hasText(form.getCity())||!StringUtils.hasText(form.getPinCode())||!StringUtils.hasText(form.getGuardianRelationship())) throw new IllegalArgumentException("Complete all required student and guardian fields.");
        if(!List.of("UNDER_6","6_12","13_15","16_17","18_PLUS").contains(form.getAgeBand())) throw new IllegalArgumentException("Select a valid age band.");
        if(!List.of("HOME_TUITION","ONLINE","BOTH").contains(form.getLearningMode())) throw new IllegalArgumentException("Select a valid learning mode.");
        if(!form.getPinCode().matches("[0-9]{6}")) throw new IllegalArgumentException("Enter a valid 6-digit PIN code.");
        TutorStudentProfile p;
        if(StringUtils.hasText(form.getId())) { p=repository.findById(form.getId()).filter(x->guardian.getId().equals(x.getGuardianUserId())).orElseThrow(()->new IllegalArgumentException("Student profile not found.")); }
        else { p=new TutorStudentProfile(); p.setGuardianUserId(guardian.getId());p.setGuardianEmail(guardian.getEmail()); }
        p.setStudentDisplayName(form.getStudentDisplayName().trim());p.setAgeBand(form.getAgeBand());p.setGrade(form.getGrade().trim());p.setSubjects(form.getSubjects());p.setLearningMode(form.getLearningMode());p.setCity(form.getCity().trim());p.setPinCode(form.getPinCode());p.setGuardianRelationship(form.getGuardianRelationship());p.setGuardianConsent(true);p.setConsentVersion(CONSENT_VERSION);p.setConsentAcceptedAt(Instant.now());p.setUpdatedAt(Instant.now());
        return repository.save(p);
    }
    public void delete(UserAccount guardian,String id){TutorStudentProfile p=repository.findById(id).filter(x->guardian.getId().equals(x.getGuardianUserId())).orElseThrow(()->new IllegalArgumentException("Student profile not found."));repository.delete(p);}
}
