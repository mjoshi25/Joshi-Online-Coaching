package com.joshi.coaching.tutor;
import java.time.Instant;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;
@Document(collection="coaching_support_tickets")
public class CoachingSupportTicket {
 @Id private String id; @Indexed private String requesterUserId; private String requesterEmail; private String category; private String subject; private String description; private String status="OPEN"; private String priority="NORMAL"; private String assignedAdmin; private String adminResponse; private Instant createdAt=Instant.now(); private Instant updatedAt=Instant.now();
 public String getId(){return id;} public void setId(String v){id=v;} public String getRequesterUserId(){return requesterUserId;} public void setRequesterUserId(String v){requesterUserId=v;} public String getRequesterEmail(){return requesterEmail;} public void setRequesterEmail(String v){requesterEmail=v;} public String getCategory(){return category;} public void setCategory(String v){category=v;} public String getSubject(){return subject;} public void setSubject(String v){subject=v;} public String getDescription(){return description;} public void setDescription(String v){description=v;} public String getStatus(){return status;} public void setStatus(String v){status=v;} public String getPriority(){return priority;} public void setPriority(String v){priority=v;} public String getAssignedAdmin(){return assignedAdmin;} public void setAssignedAdmin(String v){assignedAdmin=v;} public String getAdminResponse(){return adminResponse;} public void setAdminResponse(String v){adminResponse=v;} public Instant getCreatedAt(){return createdAt;} public void setCreatedAt(Instant v){createdAt=v;} public Instant getUpdatedAt(){return updatedAt;} public void setUpdatedAt(Instant v){updatedAt=v;}
}
