package com.joshi.coaching.academic;

import java.time.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "coaching_batch_attendance")
public class BatchAttendance {
    @Id private String id;
    private String sessionId;
    private String batchId;
    private String studentProfileId;
    private String studentName;
    private String guardianUserId;
    private String status = "PENDING";
    private String remarks;
    private String markedBy;
    private Instant markedAt;
    public String getId(){return id;} public void setId(String v){id=v;}
    public String getSessionId(){return sessionId;} public void setSessionId(String v){sessionId=v;}
    public String getBatchId(){return batchId;} public void setBatchId(String v){batchId=v;}
    public String getStudentProfileId(){return studentProfileId;} public void setStudentProfileId(String v){studentProfileId=v;}
    public String getStudentName(){return studentName;} public void setStudentName(String v){studentName=v;}
    public String getGuardianUserId(){return guardianUserId;} public void setGuardianUserId(String v){guardianUserId=v;}
    public String getStatus(){return status;} public void setStatus(String v){status=v;}
    public String getRemarks(){return remarks;} public void setRemarks(String v){remarks=v;}
    public String getMarkedBy(){return markedBy;} public void setMarkedBy(String v){markedBy=v;}
    public Instant getMarkedAt(){return markedAt;} public void setMarkedAt(Instant v){markedAt=v;}
}
