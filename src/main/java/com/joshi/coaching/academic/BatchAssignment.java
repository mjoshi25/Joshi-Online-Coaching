package com.joshi.coaching.academic;

import java.time.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "coaching_batch_assignments")
public class BatchAssignment {
    @Id private String id;
    private String batchId;
    private String batchName;
    private String type = "HOMEWORK";
    private String title;
    private String instructions;
    private String dueDate;
    private double maxMarks = 0;
    private String resourceUrl;
    private String createdByTeacherUserId;
    private String status = "PUBLISHED";
    private Instant createdAt = Instant.now();
    public String getId(){return id;} public void setId(String v){id=v;}
    public String getBatchId(){return batchId;} public void setBatchId(String v){batchId=v;}
    public String getBatchName(){return batchName;} public void setBatchName(String v){batchName=v;}
    public String getType(){return type;} public void setType(String v){type=v;}
    public String getTitle(){return title;} public void setTitle(String v){title=v;}
    public String getInstructions(){return instructions;} public void setInstructions(String v){instructions=v;}
    public String getDueDate(){return dueDate;} public void setDueDate(String v){dueDate=v;}
    public double getMaxMarks(){return maxMarks;} public void setMaxMarks(double v){maxMarks=v;}
    public String getResourceUrl(){return resourceUrl;} public void setResourceUrl(String v){resourceUrl=v;}
    public String getCreatedByTeacherUserId(){return createdByTeacherUserId;} public void setCreatedByTeacherUserId(String v){createdByTeacherUserId=v;}
    public String getStatus(){return status;} public void setStatus(String v){status=v;}
    public Instant getCreatedAt(){return createdAt;} public void setCreatedAt(Instant v){createdAt=v;}
}
