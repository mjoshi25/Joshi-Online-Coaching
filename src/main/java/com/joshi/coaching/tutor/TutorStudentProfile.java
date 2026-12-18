package com.joshi.coaching.tutor;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

/** Minimal student record owned by a parent/guardian account. Avoids storing student contact details. */
@Document(collection = "tutor_student_profiles")
public class TutorStudentProfile {
    @Id private String id;
    @Indexed private String guardianUserId;
    private String guardianEmail;
    private String studentDisplayName;
    private String ageBand;
    private String grade;
    private List<String> subjects = new ArrayList<>();
    private String learningMode;
    private String city;
    private String pinCode;
    private String guardianRelationship;
    private boolean guardianConsent;
    private String admissionStatus = "PENDING_REVIEW";
    private String consentVersion;
    private Instant consentAcceptedAt;
    private Instant createdAt = Instant.now();
    private Instant updatedAt = Instant.now();
    public String getId(){return id;} public void setId(String v){id=v;}
    public String getGuardianUserId(){return guardianUserId;} public void setGuardianUserId(String v){guardianUserId=v;}
    public String getGuardianEmail(){return guardianEmail;} public void setGuardianEmail(String v){guardianEmail=v;}
    public String getStudentDisplayName(){return studentDisplayName;} public void setStudentDisplayName(String v){studentDisplayName=v;}
    public String getAgeBand(){return ageBand;} public void setAgeBand(String v){ageBand=v;}
    public String getGrade(){return grade;} public void setGrade(String v){grade=v;}
    public List<String> getSubjects(){return subjects;} public void setSubjects(List<String> v){subjects=v==null?new ArrayList<>():v;}
    public String getLearningMode(){return learningMode;} public void setLearningMode(String v){learningMode=v;}
    public String getCity(){return city;} public void setCity(String v){city=v;}
    public String getPinCode(){return pinCode;} public void setPinCode(String v){pinCode=v;}
    public String getGuardianRelationship(){return guardianRelationship;} public void setGuardianRelationship(String v){guardianRelationship=v;}
    public boolean isGuardianConsent(){return guardianConsent;} public void setGuardianConsent(boolean v){guardianConsent=v;}
    public String getAdmissionStatus(){return admissionStatus;} public void setAdmissionStatus(String v){admissionStatus=v;}
    public String getConsentVersion(){return consentVersion;} public void setConsentVersion(String v){consentVersion=v;}
    public Instant getConsentAcceptedAt(){return consentAcceptedAt;} public void setConsentAcceptedAt(Instant v){consentAcceptedAt=v;}
    public Instant getCreatedAt(){return createdAt;} public void setCreatedAt(Instant v){createdAt=v;}
    public Instant getUpdatedAt(){return updatedAt;} public void setUpdatedAt(Instant v){updatedAt=v;}
}
