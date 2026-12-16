package com.asmj.marketplace.tutor;

import java.time.Instant;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

/** Admin-controlled foundation settings for Tutor Connect. No payment is collected by this document. */
@Document(collection = "tutor_connect_settings")
public class TutorConnectSettings {
    @Id private String id = "global";
    private boolean enabled;
    private boolean aiStudyHelpEnabled = false;
    private String aiStudyHelpAllowedEmails = "";
    private long teacherRegistrationFeePaise = 0L;
    private int registrationValidityDays = 365;
    private double defaultMonthlyCommissionPercent = 5.0d;
    private boolean onlinePaymentsEnabled = true;
    private boolean directPaymentsEnabled = true;
    private int commissionDueDay = 10;
    private int commissionGraceDays = 7;
    private boolean tutorApprovalRequired = true;
    private boolean qualificationVerificationRequired = true;
    private String policyVersion = "TUTOR-CONNECT-1.0";
    private Instant updatedAt = Instant.now();
    private String updatedBy;

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getAiStudyHelpAllowedEmails() { return aiStudyHelpAllowedEmails; }
    public void setAiStudyHelpAllowedEmails(String value) { this.aiStudyHelpAllowedEmails = value; }
    public boolean isAiStudyHelpEnabled() { return aiStudyHelpEnabled; }
    public void setAiStudyHelpEnabled(boolean value) { this.aiStudyHelpEnabled = value; }
    public boolean isEnabled() { return enabled; }
    public void setEnabled(boolean enabled) { this.enabled = enabled; }
    public long getTeacherRegistrationFeePaise() { return teacherRegistrationFeePaise; }
    public void setTeacherRegistrationFeePaise(long value) { this.teacherRegistrationFeePaise = value; }
    public int getRegistrationValidityDays() { return registrationValidityDays; }
    public void setRegistrationValidityDays(int value) { this.registrationValidityDays = value; }
    public double getDefaultMonthlyCommissionPercent() { return defaultMonthlyCommissionPercent; }
    public void setDefaultMonthlyCommissionPercent(double value) { this.defaultMonthlyCommissionPercent = value; }
    public boolean isOnlinePaymentsEnabled() { return onlinePaymentsEnabled; }
    public void setOnlinePaymentsEnabled(boolean value) { this.onlinePaymentsEnabled = value; }
    public boolean isDirectPaymentsEnabled() { return directPaymentsEnabled; }
    public void setDirectPaymentsEnabled(boolean value) { this.directPaymentsEnabled = value; }
    public int getCommissionDueDay() { return commissionDueDay; }
    public void setCommissionDueDay(int value) { this.commissionDueDay = value; }
    public int getCommissionGraceDays() { return commissionGraceDays; }
    public void setCommissionGraceDays(int value) { this.commissionGraceDays = value; }
    public boolean isTutorApprovalRequired() { return tutorApprovalRequired; }
    public void setTutorApprovalRequired(boolean value) { this.tutorApprovalRequired = value; }
    public boolean isQualificationVerificationRequired() { return qualificationVerificationRequired; }
    public void setQualificationVerificationRequired(boolean value) { this.qualificationVerificationRequired = value; }
    public String getPolicyVersion() { return policyVersion; }
    public void setPolicyVersion(String value) { this.policyVersion = value; }
    public Instant getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(Instant value) { this.updatedAt = value; }
    public String getUpdatedBy() { return updatedBy; }
    public void setUpdatedBy(String value) { this.updatedBy = value; }
}
