package com.joshi.coaching.academic;

import java.time.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "coaching_batch_assignment_submissions")
public class BatchAssignmentSubmission {
    @Id private String id;
    private String assignmentId;
    private String batchId;
    private String studentProfileId;
    private String studentName;
    private String guardianUserId;
    private String answer;
    private String attachmentUrl;
    private String status = "SUBMITTED";
    private Double marks;
    private String feedback;
    private String gradedBy;
    private Instant submittedAt = Instant.now();
    private Instant gradedAt;
    public String getId(){return id;} public void setId(String v){id=v;}
    public String getAssignmentId(){return assignmentId;} public void setAssignmentId(String v){assignmentId=v;}
    public String getBatchId(){return batchId;} public void setBatchId(String v){batchId=v;}
    public String getStudentProfileId(){return studentProfileId;} public void setStudentProfileId(String v){studentProfileId=v;}
    public String getStudentName(){return studentName;} public void setStudentName(String v){studentName=v;}
    public String getGuardianUserId(){return guardianUserId;} public void setGuardianUserId(String v){guardianUserId=v;}
    public String getAnswer(){return answer;} public void setAnswer(String v){answer=v;}
    public String getAttachmentUrl(){return attachmentUrl;} public void setAttachmentUrl(String v){attachmentUrl=v;}
    public String getStatus(){return status;} public void setStatus(String v){status=v;}
    public Double getMarks(){return marks;} public void setMarks(Double v){marks=v;}
    public String getFeedback(){return feedback;} public void setFeedback(String v){feedback=v;}
    public String getGradedBy(){return gradedBy;} public void setGradedBy(String v){gradedBy=v;}
    public Instant getSubmittedAt(){return submittedAt;} public void setSubmittedAt(Instant v){submittedAt=v;}
    public Instant getGradedAt(){return gradedAt;} public void setGradedAt(Instant v){gradedAt=v;}
}
