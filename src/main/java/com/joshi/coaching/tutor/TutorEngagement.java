package com.joshi.coaching.tutor;

import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

/** Parent-tutor enquiry, private conversation, demo request and accepted tuition agreement. */
@Document(collection="tutor_engagements")
public class TutorEngagement {
 @Id private String id;
 @Indexed private String parentUserId;
 @Indexed private String tutorUserId;
 private String tutorProfileId;
 private String studentProfileId;
 private String studentDisplayName;
 private String subject;
 private String message;
 private String status="ENQUIRY_SENT";
 private List<TutorEngagementMessage> messages=new ArrayList<>();
 private LocalDate demoDate;
 private String demoTime;
 private String demoMode;
 private String demoStatus="NOT_REQUESTED";
 private String demoMeetingUrl;
 private long monthlyFeePaise; // legacy agreements only
 private long hourlyRatePaise;
 private double commissionPercentSnapshot;
 private long monthlyCommissionPaise;
 private String agreementTerms;
 private String agreementStatus="NOT_PROPOSED";
 private Instant parentAcceptedAt;
 private Instant tutorAcceptedAt;
 private LocalDate startDate;
 private String scheduleSummary;
 // Structured booking request details; scheduleSummary remains the human-readable agreement schedule.
 private String bookingReference;
 private String bookingStatus="NOT_REQUESTED";
 private LocalDate requestedStartDate;
 private List<String> requestedDays=new ArrayList<>();
 private String requestedStartTime;
 private String requestedEndTime;
 private String requestedMode;
 private int tutorHourlyRateSnapshotRupees;
 private int requestedHourlyBudgetRupees;
 private Instant createdAt=Instant.now();
 private Instant updatedAt=Instant.now();
 public String getId(){return id;} public void setId(String v){id=v;}
 public String getParentUserId(){return parentUserId;} public void setParentUserId(String v){parentUserId=v;}
 public String getTutorUserId(){return tutorUserId;} public void setTutorUserId(String v){tutorUserId=v;}
 public String getTutorProfileId(){return tutorProfileId;} public void setTutorProfileId(String v){tutorProfileId=v;}
 public String getStudentProfileId(){return studentProfileId;} public void setStudentProfileId(String v){studentProfileId=v;}
 public String getStudentDisplayName(){return studentDisplayName;} public void setStudentDisplayName(String v){studentDisplayName=v;}
 public String getSubject(){return subject;} public void setSubject(String v){subject=v;}
 public String getMessage(){return message;} public void setMessage(String v){message=v;}
 public String getStatus(){return status;} public void setStatus(String v){status=v;}
 public List<TutorEngagementMessage> getMessages(){return messages;} public void setMessages(List<TutorEngagementMessage> v){messages=v==null?new ArrayList<>():v;}
 public LocalDate getDemoDate(){return demoDate;} public void setDemoDate(LocalDate v){demoDate=v;}
 public String getDemoTime(){return demoTime;} public void setDemoTime(String v){demoTime=v;}
 public String getDemoMode(){return demoMode;} public void setDemoMode(String v){demoMode=v;}
 public String getDemoStatus(){return demoStatus;} public void setDemoStatus(String v){demoStatus=v;}
 public String getDemoMeetingUrl(){return demoMeetingUrl;} public void setDemoMeetingUrl(String v){demoMeetingUrl=v;}
 public long getMonthlyFeePaise(){return monthlyFeePaise;} public void setMonthlyFeePaise(long v){monthlyFeePaise=v;}
 public long getHourlyRatePaise(){return hourlyRatePaise;} public void setHourlyRatePaise(long v){hourlyRatePaise=v;}
 public double getCommissionPercentSnapshot(){return commissionPercentSnapshot;} public void setCommissionPercentSnapshot(double v){commissionPercentSnapshot=v;}
 public long getMonthlyCommissionPaise(){return monthlyCommissionPaise;} public void setMonthlyCommissionPaise(long v){monthlyCommissionPaise=v;}
 public String getAgreementTerms(){return agreementTerms;} public void setAgreementTerms(String v){agreementTerms=v;}
 public String getAgreementStatus(){return agreementStatus;} public void setAgreementStatus(String v){agreementStatus=v;}
 public Instant getParentAcceptedAt(){return parentAcceptedAt;} public void setParentAcceptedAt(Instant v){parentAcceptedAt=v;}
 public Instant getTutorAcceptedAt(){return tutorAcceptedAt;} public void setTutorAcceptedAt(Instant v){tutorAcceptedAt=v;}
 public LocalDate getStartDate(){return startDate;} public void setStartDate(LocalDate v){startDate=v;}
 public String getScheduleSummary(){return scheduleSummary;} public void setScheduleSummary(String v){scheduleSummary=v;}
 public String getBookingReference(){return bookingReference;} public void setBookingReference(String v){bookingReference=v;}
 public String getBookingStatus(){return bookingStatus;} public void setBookingStatus(String v){bookingStatus=v;}
 public LocalDate getRequestedStartDate(){return requestedStartDate;} public void setRequestedStartDate(LocalDate v){requestedStartDate=v;}
 public List<String> getRequestedDays(){return requestedDays;} public void setRequestedDays(List<String> v){requestedDays=v==null?new ArrayList<>():v;}
 public String getRequestedStartTime(){return requestedStartTime;} public void setRequestedStartTime(String v){requestedStartTime=v;}
 public String getRequestedEndTime(){return requestedEndTime;} public void setRequestedEndTime(String v){requestedEndTime=v;}
 public String getRequestedMode(){return requestedMode;} public void setRequestedMode(String v){requestedMode=v;}
 public int getTutorHourlyRateSnapshotRupees(){return tutorHourlyRateSnapshotRupees;} public void setTutorHourlyRateSnapshotRupees(int v){tutorHourlyRateSnapshotRupees=v;}
 public int getRequestedHourlyBudgetRupees(){return requestedHourlyBudgetRupees;} public void setRequestedHourlyBudgetRupees(int v){requestedHourlyBudgetRupees=v;}
 public Instant getCreatedAt(){return createdAt;} public void setCreatedAt(Instant v){createdAt=v;}
 public Instant getUpdatedAt(){return updatedAt;} public void setUpdatedAt(Instant v){updatedAt=v;}
}
