package com.asmj.marketplace.tutor;

import java.time.Instant;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

/** Persisted shared canvas state for one authenticated Tutor Connect class session. */
@Document(collection = "tutor_whiteboard_states")
public class TutorWhiteboardState {
    @Id private String sessionId;
    private String agreementId;
    private String tutorUserId;
    private String parentUserId;
    private String boardJson = "{\"strokes\":[]}";
    private boolean studentWriteEnabled;
    private String worksheetUrl;
    private String worksheetName;
    private Instant updatedAt = Instant.now();

    public String getSessionId(){return sessionId;} public void setSessionId(String v){sessionId=v;}
    public String getAgreementId(){return agreementId;} public void setAgreementId(String v){agreementId=v;}
    public String getTutorUserId(){return tutorUserId;} public void setTutorUserId(String v){tutorUserId=v;}
    public String getParentUserId(){return parentUserId;} public void setParentUserId(String v){parentUserId=v;}
    public String getBoardJson(){return boardJson;} public void setBoardJson(String v){boardJson=v;}
    public boolean isStudentWriteEnabled(){return studentWriteEnabled;} public void setStudentWriteEnabled(boolean v){studentWriteEnabled=v;}
    public String getWorksheetUrl(){return worksheetUrl;} public void setWorksheetUrl(String v){worksheetUrl=v;}
    public String getWorksheetName(){return worksheetName;} public void setWorksheetName(String v){worksheetName=v;}
    public Instant getUpdatedAt(){return updatedAt;} public void setUpdatedAt(Instant v){updatedAt=v;}
}
