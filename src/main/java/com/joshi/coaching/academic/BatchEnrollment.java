package com.joshi.coaching.academic;

import java.time.*;
import java.util.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "coaching_batch_enrollments")
public class BatchEnrollment {
    @Id private String id;
    private String batchId;
    private String studentProfileId;
    private String studentName;
    private String guardianUserId;
    private String status = "ENROLLED";
    private Instant enrolledAt = Instant.now();
    public String getId(){return id;} public void setId(String v){id=v;}
    public String getBatchId(){return batchId;} public void setBatchId(String v){batchId=v;}
    public String getStudentProfileId(){return studentProfileId;} public void setStudentProfileId(String v){studentProfileId=v;}
    public String getStudentName(){return studentName;} public void setStudentName(String v){studentName=v;}
    public String getGuardianUserId(){return guardianUserId;} public void setGuardianUserId(String v){guardianUserId=v;}
    public String getStatus(){return status;} public void setStatus(String v){status=v;}
    public Instant getEnrolledAt(){return enrolledAt;} public void setEnrolledAt(Instant v){enrolledAt=v;}
}
