package com.joshi.coaching.tutor;
import java.time.Instant;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.mapping.Document;
@Document(collection="tutor_attendance")
@CompoundIndex(name="session_student_unique",def="{'sessionId':1,'studentProfileId':1}",unique=true)
public class TutorAttendance {
 @Id private String id; private String sessionId,agreementId,parentUserId,tutorUserId,studentProfileId,studentDisplayName,status,remarks; private Instant markedAt=Instant.now();
 public String getId(){return id;} public void setId(String v){id=v;} public String getSessionId(){return sessionId;} public void setSessionId(String v){sessionId=v;} public String getAgreementId(){return agreementId;} public void setAgreementId(String v){agreementId=v;} public String getParentUserId(){return parentUserId;} public void setParentUserId(String v){parentUserId=v;} public String getTutorUserId(){return tutorUserId;} public void setTutorUserId(String v){tutorUserId=v;} public String getStudentProfileId(){return studentProfileId;} public void setStudentProfileId(String v){studentProfileId=v;} public String getStudentDisplayName(){return studentDisplayName;} public void setStudentDisplayName(String v){studentDisplayName=v;} public String getStatus(){return status;} public void setStatus(String v){status=v;} public String getRemarks(){return remarks;} public void setRemarks(String v){remarks=v;} public Instant getMarkedAt(){return markedAt;} public void setMarkedAt(Instant v){markedAt=v;}
}
