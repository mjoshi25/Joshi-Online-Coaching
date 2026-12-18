package com.joshi.coaching.academic;

import java.time.Instant;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "coaching_study_materials")
public class StudyMaterial {
    @Id private String id;
    private String chapterId;
    private String chapterTitle;
    private String title;
    private String description;
    private String fileUrl;
    private String fileType;
    private String uploadedBy;
    private Instant createdAt = Instant.now();
    public String getId(){ return id; }
    public void setId(String value){ id=value; }
    public String getChapterId(){ return chapterId; }
    public void setChapterId(String value){ chapterId=value; }
    public String getChapterTitle(){ return chapterTitle; }
    public void setChapterTitle(String value){ chapterTitle=value; }
    public String getTitle(){ return title; }
    public void setTitle(String value){ title=value; }
    public String getDescription(){ return description; }
    public void setDescription(String value){ description=value; }
    public String getFileUrl(){ return fileUrl; }
    public void setFileUrl(String value){ fileUrl=value; }
    public String getFileType(){ return fileType; }
    public void setFileType(String value){ fileType=value; }
    public String getUploadedBy(){ return uploadedBy; }
    public void setUploadedBy(String value){ uploadedBy=value; }
    public Instant getCreatedAt(){ return createdAt; }
    public void setCreatedAt(Instant value){ createdAt=value; }
}
