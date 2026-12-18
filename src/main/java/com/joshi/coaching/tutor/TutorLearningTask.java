package com.joshi.coaching.tutor;
import java.time.Instant;
import java.time.LocalDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;
@Document(collection="tutor_learning_tasks")
public class TutorLearningTask {
 @Id private String id; @Indexed private String agreementId; @Indexed private String parentUserId; @Indexed private String tutorUserId; private String studentDisplayName,type,title,instructions,resourceUrl,status="PUBLISHED"; private LocalDate dueDate; private double maxMarks; private Instant createdAt=Instant.now(),updatedAt=Instant.now();
 public String getId(){return id;} public void setId(String v){id=v;} public String getAgreementId(){return agreementId;} public void setAgreementId(String v){agreementId=v;} public String getParentUserId(){return parentUserId;} public void setParentUserId(String v){parentUserId=v;} public String getTutorUserId(){return tutorUserId;} public void setTutorUserId(String v){tutorUserId=v;} public String getStudentDisplayName(){return studentDisplayName;} public void setStudentDisplayName(String v){studentDisplayName=v;} public String getType(){return type;} public void setType(String v){type=v;} public String getTitle(){return title;} public void setTitle(String v){title=v;} public String getInstructions(){return instructions;} public void setInstructions(String v){instructions=v;} public String getResourceUrl(){return resourceUrl;} public void setResourceUrl(String v){resourceUrl=v;} public String getStatus(){return status;} public void setStatus(String v){status=v;} public LocalDate getDueDate(){return dueDate;} public void setDueDate(LocalDate v){dueDate=v;} public double getMaxMarks(){return maxMarks;} public void setMaxMarks(double v){maxMarks=v;} public Instant getCreatedAt(){return createdAt;} public void setCreatedAt(Instant v){createdAt=v;} public Instant getUpdatedAt(){return updatedAt;} public void setUpdatedAt(Instant v){updatedAt=v;}
}
