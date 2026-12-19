package com.joshi.coaching.tutor;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection="multi_subject_tuition_requests")
public class MultiSubjectTuitionRequest {
    @Id private String id;
    @Indexed private String parentUserId;
    @Indexed private String tutorUserId;
    private String tutorProfileId;
    private String studentProfileId;
    private String studentDisplayName;
    private String grade;
    private String teachingMode;
    private List<TuitionSubjectLine> subjects = new ArrayList<>();
    private String overallStatus="SUBMITTED";
    private Instant createdAt=Instant.now();
    private Instant updatedAt=Instant.now();
    public String getId(){return id;} public void setId(String v){id=v;}
    public String getParentUserId(){return parentUserId;} public void setParentUserId(String v){parentUserId=v;}
    public String getTutorUserId(){return tutorUserId;} public void setTutorUserId(String v){tutorUserId=v;}
    public String getTutorProfileId(){return tutorProfileId;} public void setTutorProfileId(String v){tutorProfileId=v;}
    public String getStudentProfileId(){return studentProfileId;} public void setStudentProfileId(String v){studentProfileId=v;}
    public String getStudentDisplayName(){return studentDisplayName;} public void setStudentDisplayName(String v){studentDisplayName=v;}
    public String getGrade(){return grade;} public void setGrade(String v){grade=v;}
    public String getTeachingMode(){return teachingMode;} public void setTeachingMode(String v){teachingMode=v;}
    public List<TuitionSubjectLine> getSubjects(){return subjects;} public void setSubjects(List<TuitionSubjectLine> v){subjects=v==null?new ArrayList<>():v;}
    public String getOverallStatus(){return overallStatus;} public void setOverallStatus(String v){overallStatus=v;}
    public Instant getCreatedAt(){return createdAt;} public void setCreatedAt(Instant v){createdAt=v;}
    public Instant getUpdatedAt(){return updatedAt;} public void setUpdatedAt(Instant v){updatedAt=v;}
}
