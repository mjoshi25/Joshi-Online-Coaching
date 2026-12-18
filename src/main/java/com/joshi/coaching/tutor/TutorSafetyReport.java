package com.joshi.coaching.tutor;

import java.time.Instant;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection="tutor_safety_reports")
public class TutorSafetyReport {
 @Id private String id; @Indexed private String agreementId; @Indexed private String reporterUserId; private String reporterEmail; private String category; private String description; private String severity="STANDARD"; @Indexed private String status="OPEN"; private String adminNotes; private String assignedAdmin; private Instant createdAt=Instant.now(); private Instant updatedAt=Instant.now();
 public String getId(){return id;} public void setId(String v){id=v;} public String getAgreementId(){return agreementId;} public void setAgreementId(String v){agreementId=v;} public String getReporterUserId(){return reporterUserId;} public void setReporterUserId(String v){reporterUserId=v;} public String getReporterEmail(){return reporterEmail;} public void setReporterEmail(String v){reporterEmail=v;} public String getCategory(){return category;} public void setCategory(String v){category=v;} public String getDescription(){return description;} public void setDescription(String v){description=v;} public String getSeverity(){return severity;} public void setSeverity(String v){severity=v;} public String getStatus(){return status;} public void setStatus(String v){status=v;} public String getAdminNotes(){return adminNotes;} public void setAdminNotes(String v){adminNotes=v;} public String getAssignedAdmin(){return assignedAdmin;} public void setAssignedAdmin(String v){assignedAdmin=v;} public Instant getCreatedAt(){return createdAt;} public void setCreatedAt(Instant v){createdAt=v;} public Instant getUpdatedAt(){return updatedAt;} public void setUpdatedAt(Instant v){updatedAt=v;}
}
