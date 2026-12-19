package com.joshi.coaching.tutor;

import java.time.Instant;

/** Independent subject decision and immutable final offer within a multi-subject request. */
public class TuitionSubjectLine {
    private String subject;
    private long maximumHourlyBudgetPaise;
    private long tutorDefaultHourlyRatePaise;
    private long proposedHourlyRatePaise;
    private long finalHourlyRatePaise;
    private String adminDecision = "PENDING";
    private String status = "REQUESTED";
    private String tutorNote;
    private Instant finalisedAt;
    private Instant parentDecisionAt;
    public String getSubject(){return subject;} public void setSubject(String v){subject=v;}
    public long getMaximumHourlyBudgetPaise(){return maximumHourlyBudgetPaise;} public void setMaximumHourlyBudgetPaise(long v){maximumHourlyBudgetPaise=v;}
    public long getTutorDefaultHourlyRatePaise(){return tutorDefaultHourlyRatePaise;} public void setTutorDefaultHourlyRatePaise(long v){tutorDefaultHourlyRatePaise=v;}
    public long getProposedHourlyRatePaise(){return proposedHourlyRatePaise;} public void setProposedHourlyRatePaise(long v){proposedHourlyRatePaise=v;}
    public long getFinalHourlyRatePaise(){return finalHourlyRatePaise;} public void setFinalHourlyRatePaise(long v){finalHourlyRatePaise=v;}
    public String getAdminDecision(){return adminDecision;} public void setAdminDecision(String v){adminDecision=v;}
    public String getStatus(){return status;} public void setStatus(String v){status=v;}
    public String getTutorNote(){return tutorNote;} public void setTutorNote(String v){tutorNote=v;}
    public Instant getFinalisedAt(){return finalisedAt;} public void setFinalisedAt(Instant v){finalisedAt=v;}
    public Instant getParentDecisionAt(){return parentDecisionAt;} public void setParentDecisionAt(Instant v){parentDecisionAt=v;}
}
