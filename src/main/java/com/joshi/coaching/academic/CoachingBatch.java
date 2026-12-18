package com.joshi.coaching.academic;

import java.time.*;
import java.util.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "coaching_batches")
public class CoachingBatch {
    @Id private String id;
    private String name;
    private String academicYearId;
    private String academicYearName;
    private String classId;
    private String className;
    private String subjectId;
    private String subjectName;
    private String teacherProfileId;
    private String teacherUserId;
    private String teacherName;
    private String mode = "ONLINE";
    private String location;
    private int capacity = 30;
    private String status = "ACTIVE";
    private Instant createdAt = Instant.now();
    private Instant updatedAt = Instant.now();
    public String getId(){return id;} public void setId(String v){id=v;}
    public String getName(){return name;} public void setName(String v){name=v;}
    public String getAcademicYearId(){return academicYearId;} public void setAcademicYearId(String v){academicYearId=v;}
    public String getAcademicYearName(){return academicYearName;} public void setAcademicYearName(String v){academicYearName=v;}
    public String getClassId(){return classId;} public void setClassId(String v){classId=v;}
    public String getClassName(){return className;} public void setClassName(String v){className=v;}
    public String getSubjectId(){return subjectId;} public void setSubjectId(String v){subjectId=v;}
    public String getSubjectName(){return subjectName;} public void setSubjectName(String v){subjectName=v;}
    public String getTeacherProfileId(){return teacherProfileId;} public void setTeacherProfileId(String v){teacherProfileId=v;}
    public String getTeacherUserId(){return teacherUserId;} public void setTeacherUserId(String v){teacherUserId=v;}
    public String getTeacherName(){return teacherName;} public void setTeacherName(String v){teacherName=v;}
    public String getMode(){return mode;} public void setMode(String v){mode=v;}
    public String getLocation(){return location;} public void setLocation(String v){location=v;}
    public int getCapacity(){return capacity;} public void setCapacity(int v){capacity=v;}
    public String getStatus(){return status;} public void setStatus(String v){status=v;}
    public Instant getCreatedAt(){return createdAt;} public void setCreatedAt(Instant v){createdAt=v;}
    public Instant getUpdatedAt(){return updatedAt;} public void setUpdatedAt(Instant v){updatedAt=v;}
}
