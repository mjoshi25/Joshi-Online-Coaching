package com.asmj.marketplace.tutor;

import java.time.Instant;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

/** Immutable lesson snapshot saved from a class whiteboard. */
@Document(collection="tutor_saved_lessons")
public class TutorSavedLesson {
 @Id private String id;
 @Indexed private String sessionId;
 @Indexed private String agreementId;
 @Indexed private String tutorUserId;
 @Indexed private String parentUserId;
 private String title;
 private String subject;
 private String studentDisplayName;
 private String boardJson;
 private Instant savedAt=Instant.now();
 public String getId(){return id;} public void setId(String v){id=v;}
 public String getSessionId(){return sessionId;} public void setSessionId(String v){sessionId=v;}
 public String getAgreementId(){return agreementId;} public void setAgreementId(String v){agreementId=v;}
 public String getTutorUserId(){return tutorUserId;} public void setTutorUserId(String v){tutorUserId=v;}
 public String getParentUserId(){return parentUserId;} public void setParentUserId(String v){parentUserId=v;}
 public String getTitle(){return title;} public void setTitle(String v){title=v;}
 public String getSubject(){return subject;} public void setSubject(String v){subject=v;}
 public String getStudentDisplayName(){return studentDisplayName;} public void setStudentDisplayName(String v){studentDisplayName=v;}
 public String getBoardJson(){return boardJson;} public void setBoardJson(String v){boardJson=v;}
 public Instant getSavedAt(){return savedAt;} public void setSavedAt(Instant v){savedAt=v;}
}
