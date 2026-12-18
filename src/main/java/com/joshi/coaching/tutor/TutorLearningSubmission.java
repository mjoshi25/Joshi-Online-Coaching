package com.joshi.coaching.tutor;
import java.time.Instant;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.mapping.Document;
@Document(collection="tutor_learning_submissions")
@CompoundIndex(name="task_student_unique",def="{'taskId':1,'studentProfileId':1}",unique=true)
public class TutorLearningSubmission {
 @Id private String id; private String taskId,agreementId,parentUserId,tutorUserId,studentProfileId,studentDisplayName,answer,status="SUBMITTED",feedback; private double marksAwarded; private Instant submittedAt=Instant.now(),gradedAt;
 public String getId(){return id;} public void setId(String v){id=v;} public String getTaskId(){return taskId;} public void setTaskId(String v){taskId=v;} public String getAgreementId(){return agreementId;} public void setAgreementId(String v){agreementId=v;} public String getParentUserId(){return parentUserId;} public void setParentUserId(String v){parentUserId=v;} public String getTutorUserId(){return tutorUserId;} public void setTutorUserId(String v){tutorUserId=v;} public String getStudentProfileId(){return studentProfileId;} public void setStudentProfileId(String v){studentProfileId=v;} public String getStudentDisplayName(){return studentDisplayName;} public void setStudentDisplayName(String v){studentDisplayName=v;} public String getAnswer(){return answer;} public void setAnswer(String v){answer=v;} public String getStatus(){return status;} public void setStatus(String v){status=v;} public String getFeedback(){return feedback;} public void setFeedback(String v){feedback=v;} public double getMarksAwarded(){return marksAwarded;} public void setMarksAwarded(double v){marksAwarded=v;} public Instant getSubmittedAt(){return submittedAt;} public void setSubmittedAt(Instant v){submittedAt=v;} public Instant getGradedAt(){return gradedAt;} public void setGradedAt(Instant v){gradedAt=v;}
}
