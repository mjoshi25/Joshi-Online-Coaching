package com.joshi.coaching.tutor;

import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

/** Teacher application and institute verification profile. */
@Document(collection = "tutor_profiles")
public class TutorProfile {
    @Id private String id;
    @Indexed(unique = true) private String userId;
    @Indexed private String email;
    private String fullName;
    private String mobile;
    private LocalDate dateOfBirth;
    private String gender;
    private String bio;
    private String highestQualification;
    private String teachingExperience;
    private List<String> subjects = new ArrayList<>();
    /** Tutor default hourly price by subject, stored in rupees. */
    private java.util.Map<String, Integer> subjectHourlyRates = new java.util.LinkedHashMap<>();
    private List<String> grades = new ArrayList<>();
    private List<String> pendingGrades = new ArrayList<>();
    private List<String> pendingSubjects = new ArrayList<>(); // legacy requests, retained for compatibility
    private java.util.Map<String, List<String>> pendingSubjectsByClass = new java.util.LinkedHashMap<>();
    private java.util.Map<String, List<String>> subjectsByClass = new java.util.LinkedHashMap<>();
    private List<String> teachingModes = new ArrayList<>();
    private String languages;
    private String addressLine;
    private String city;
    private String state;
    private String pinCode;
    private String identityDocumentUrl;
    private String identityDocumentName;
    private String qualificationDocumentUrl;
    private String qualificationDocumentName;
    private String identityVerificationStatus = "PENDING";
    private String qualificationVerificationStatus = "PENDING";
    private String applicationStatus = "DRAFT";
    private String adminNote;
    private long registrationFeePaise;
    private String registrationFeeStatus = "NOT_REQUIRED";
    private String registrationPaymentMethod;
    private String registrationPaymentReference;
    private String registrationPaymentProofUrl;
    private String registrationPaymentStatus = "NOT_SUBMITTED";
    private String reviewedBy;
    private Instant reviewedAt;
    private Instant createdAt = Instant.now();
    private Instant updatedAt = Instant.now();
    private Instant registrationValidUntil;

    public String getId(){return id;} public void setId(String v){id=v;}
    public String getUserId(){return userId;} public void setUserId(String v){userId=v;}
    public String getEmail(){return email;} public void setEmail(String v){email=v;}
    public String getFullName(){return fullName;} public void setFullName(String v){fullName=v;}
    public String getMobile(){return mobile;} public void setMobile(String v){mobile=v;}
    public LocalDate getDateOfBirth(){return dateOfBirth;} public void setDateOfBirth(LocalDate v){dateOfBirth=v;}
    public String getGender(){return gender;} public void setGender(String v){gender=v;}
    public String getBio(){return bio;} public void setBio(String v){bio=v;}
    public String getHighestQualification(){return highestQualification;} public void setHighestQualification(String v){highestQualification=v;}
    public String getTeachingExperience(){return teachingExperience;} public void setTeachingExperience(String v){teachingExperience=v;}
    public List<String> getSubjects(){return subjects;} public void setSubjects(List<String> v){subjects=v==null?new ArrayList<>():v;}
    public java.util.Map<String,Integer> getSubjectHourlyRates(){return subjectHourlyRates;} public void setSubjectHourlyRates(java.util.Map<String,Integer> v){subjectHourlyRates=v==null?new java.util.LinkedHashMap<>():v;}
    public List<String> getGrades(){return grades;} public void setGrades(List<String> v){grades=v==null?new ArrayList<>():v;}
    public List<String> getPendingGrades(){return pendingGrades;} public void setPendingGrades(List<String> v){pendingGrades=v==null?new ArrayList<>():v;}
    public List<String> getPendingSubjects(){return pendingSubjects;} public void setPendingSubjects(List<String> v){pendingSubjects=v==null?new ArrayList<>():v;}
    public java.util.Map<String,List<String>> getPendingSubjectsByClass(){return pendingSubjectsByClass;} public void setPendingSubjectsByClass(java.util.Map<String,List<String>> v){pendingSubjectsByClass=v==null?new java.util.LinkedHashMap<>():v;}
    public java.util.Map<String,List<String>> getSubjectsByClass(){return subjectsByClass;} public void setSubjectsByClass(java.util.Map<String,List<String>> v){subjectsByClass=v==null?new java.util.LinkedHashMap<>():v;}
    public List<String> getTeachingModes(){return teachingModes;} public void setTeachingModes(List<String> v){teachingModes=v==null?new ArrayList<>():v;}
    public String getLanguages(){return languages;} public void setLanguages(String v){languages=v;}
    public String getAddressLine(){return addressLine;} public void setAddressLine(String v){addressLine=v;}
    public String getCity(){return city;} public void setCity(String v){city=v;}
    public String getState(){return state;} public void setState(String v){state=v;}
    public String getPinCode(){return pinCode;} public void setPinCode(String v){pinCode=v;}
    public String getIdentityDocumentUrl(){return identityDocumentUrl;} public void setIdentityDocumentUrl(String v){identityDocumentUrl=v;}
    public String getIdentityDocumentName(){return identityDocumentName;} public void setIdentityDocumentName(String v){identityDocumentName=v;}
    public String getQualificationDocumentUrl(){return qualificationDocumentUrl;} public void setQualificationDocumentUrl(String v){qualificationDocumentUrl=v;}
    public String getQualificationDocumentName(){return qualificationDocumentName;} public void setQualificationDocumentName(String v){qualificationDocumentName=v;}
    public String getIdentityVerificationStatus(){return identityVerificationStatus;} public void setIdentityVerificationStatus(String v){identityVerificationStatus=v;}
    public String getQualificationVerificationStatus(){return qualificationVerificationStatus;} public void setQualificationVerificationStatus(String v){qualificationVerificationStatus=v;}
    public String getApplicationStatus(){return applicationStatus;} public void setApplicationStatus(String v){applicationStatus=v;}
    public String getAdminNote(){return adminNote;} public void setAdminNote(String v){adminNote=v;}
    public long getRegistrationFeePaise(){return registrationFeePaise;} public void setRegistrationFeePaise(long v){registrationFeePaise=v;}
    public String getRegistrationFeeStatus(){return registrationFeeStatus;} public void setRegistrationFeeStatus(String v){registrationFeeStatus=v;}
    public String getRegistrationPaymentMethod(){return registrationPaymentMethod;} public void setRegistrationPaymentMethod(String v){registrationPaymentMethod=v;}
    public String getRegistrationPaymentReference(){return registrationPaymentReference;} public void setRegistrationPaymentReference(String v){registrationPaymentReference=v;}
    public String getRegistrationPaymentProofUrl(){return registrationPaymentProofUrl;} public void setRegistrationPaymentProofUrl(String v){registrationPaymentProofUrl=v;}
    public String getRegistrationPaymentStatus(){return registrationPaymentStatus;} public void setRegistrationPaymentStatus(String v){registrationPaymentStatus=v;}
    public String getReviewedBy(){return reviewedBy;} public void setReviewedBy(String v){reviewedBy=v;}
    public Instant getReviewedAt(){return reviewedAt;} public void setReviewedAt(Instant v){reviewedAt=v;}
    public Instant getCreatedAt(){return createdAt;} public void setCreatedAt(Instant v){createdAt=v;}
    public Instant getUpdatedAt(){return updatedAt;} public void setUpdatedAt(Instant v){updatedAt=v;}
    public Instant getRegistrationValidUntil(){return registrationValidUntil;} public void setRegistrationValidUntil(Instant v){registrationValidUntil=v;}
}
