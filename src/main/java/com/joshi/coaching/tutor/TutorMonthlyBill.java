package com.joshi.coaching.tutor;

import java.time.Instant;
import java.time.LocalDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

/** Monthly tuition invoice and its auditable payment/commission state. All money is paise. */
@Document(collection="tutor_monthly_bills")
@CompoundIndex(name="agreement_period_unique", def="{'agreementId':1,'billingPeriod':1}", unique=true)
public class TutorMonthlyBill {
 @Id private String id;
 @Indexed private String agreementId;
 @Indexed private String parentUserId;
 @Indexed private String tutorUserId;
 private String studentDisplayName, subject, billingPeriod;
 private long tuitionFeePaise, commissionPaise;
 private long hourlyRatePaise;
 private int completedMinutes;
 private double commissionPercentSnapshot;
 private LocalDate dueDate;
 private String billStatus="ISSUED";
 private String paymentMode, paymentStatus="UNPAID", paymentReference, paymentNote;
 private long declaredReceivedPaise, totalPaidPaise;
 private Instant tutorDeclaredAt, parentConfirmedAt;
 private String disputeReason;
 private long commissionDuePaise;
 private LocalDate commissionDueDate;
 private String commissionStatus="NOT_DUE";
 private String commissionPaymentReference;
 private Instant commissionPaidDeclaredAt, commissionVerifiedAt;
 private Instant createdAt=Instant.now(), updatedAt=Instant.now();
 public String getId(){return id;} public void setId(String v){id=v;}
 public String getAgreementId(){return agreementId;} public void setAgreementId(String v){agreementId=v;}
 public String getParentUserId(){return parentUserId;} public void setParentUserId(String v){parentUserId=v;}
 public String getTutorUserId(){return tutorUserId;} public void setTutorUserId(String v){tutorUserId=v;}
 public String getStudentDisplayName(){return studentDisplayName;} public void setStudentDisplayName(String v){studentDisplayName=v;}
 public String getSubject(){return subject;} public void setSubject(String v){subject=v;}
 public String getBillingPeriod(){return billingPeriod;} public void setBillingPeriod(String v){billingPeriod=v;}
 public long getTuitionFeePaise(){return tuitionFeePaise;} public void setTuitionFeePaise(long v){tuitionFeePaise=v;}
 public long getHourlyRatePaise(){return hourlyRatePaise;} public void setHourlyRatePaise(long v){hourlyRatePaise=v;}
 public int getCompletedMinutes(){return completedMinutes;} public void setCompletedMinutes(int v){completedMinutes=v;}
 public long getCommissionPaise(){return commissionPaise;} public void setCommissionPaise(long v){commissionPaise=v;}
 public double getCommissionPercentSnapshot(){return commissionPercentSnapshot;} public void setCommissionPercentSnapshot(double v){commissionPercentSnapshot=v;}
 public LocalDate getDueDate(){return dueDate;} public void setDueDate(LocalDate v){dueDate=v;}
 public String getBillStatus(){return billStatus;} public void setBillStatus(String v){billStatus=v;}
 public String getPaymentMode(){return paymentMode;} public void setPaymentMode(String v){paymentMode=v;}
 public String getPaymentStatus(){return paymentStatus;} public void setPaymentStatus(String v){paymentStatus=v;}
 public String getPaymentReference(){return paymentReference;} public void setPaymentReference(String v){paymentReference=v;}
 public String getPaymentNote(){return paymentNote;} public void setPaymentNote(String v){paymentNote=v;}
 public long getDeclaredReceivedPaise(){return declaredReceivedPaise;} public void setDeclaredReceivedPaise(long v){declaredReceivedPaise=v;}
 public long getTotalPaidPaise(){return totalPaidPaise;} public void setTotalPaidPaise(long v){totalPaidPaise=v;}
 public Instant getTutorDeclaredAt(){return tutorDeclaredAt;} public void setTutorDeclaredAt(Instant v){tutorDeclaredAt=v;}
 public Instant getParentConfirmedAt(){return parentConfirmedAt;} public void setParentConfirmedAt(Instant v){parentConfirmedAt=v;}
 public String getDisputeReason(){return disputeReason;} public void setDisputeReason(String v){disputeReason=v;}
 public long getCommissionDuePaise(){return commissionDuePaise;} public void setCommissionDuePaise(long v){commissionDuePaise=v;}
 public LocalDate getCommissionDueDate(){return commissionDueDate;} public void setCommissionDueDate(LocalDate v){commissionDueDate=v;}
 public String getCommissionStatus(){return commissionStatus;} public void setCommissionStatus(String v){commissionStatus=v;}
 public String getCommissionPaymentReference(){return commissionPaymentReference;} public void setCommissionPaymentReference(String v){commissionPaymentReference=v;}
 public Instant getCommissionPaidDeclaredAt(){return commissionPaidDeclaredAt;} public void setCommissionPaidDeclaredAt(Instant v){commissionPaidDeclaredAt=v;}
 public Instant getCommissionVerifiedAt(){return commissionVerifiedAt;} public void setCommissionVerifiedAt(Instant v){commissionVerifiedAt=v;}
 public Instant getCreatedAt(){return createdAt;} public void setCreatedAt(Instant v){createdAt=v;}
 public Instant getUpdatedAt(){return updatedAt;} public void setUpdatedAt(Instant v){updatedAt=v;}
}
