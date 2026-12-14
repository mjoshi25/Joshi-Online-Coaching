package com.asmj.marketplace.resume;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "career_resumes")
public class ResumeProfile {
    @Id private String id;
    @Indexed private String ownerEmail;
    private String title = "My Resume";
    private String template = "CLASSIC";
    private String fullName;
    private String email;
    private String phone;
    private String city;
    private String photographUrl;
    private String headline;
    private String summary;
    private String education;
    private String experience;
    private String skills;
    private String projects;
    private String certifications;
    private String achievements;
    private String languages;
    private Instant createdAt = Instant.now();
    private Instant updatedAt = Instant.now();

    public String getId(){return id;} public void setId(String v){id=v;}
    public String getOwnerEmail(){return ownerEmail;} public void setOwnerEmail(String v){ownerEmail=v;}
    public String getTitle(){return title;} public void setTitle(String v){title=v;}
    public String getTemplate(){return template;} public void setTemplate(String v){template=v;}
    public String getFullName(){return fullName;} public void setFullName(String v){fullName=v;}
    public String getEmail(){return email;} public void setEmail(String v){email=v;}
    public String getPhone(){return phone;} public void setPhone(String v){phone=v;}
    public String getCity(){return city;} public void setCity(String v){city=v;}
    public String getPhotographUrl(){return photographUrl;} public void setPhotographUrl(String v){photographUrl=v;}
    public String getHeadline(){return headline;} public void setHeadline(String v){headline=v;}
    public String getSummary(){return summary;} public void setSummary(String v){summary=v;}
    public String getEducation(){return education;} public void setEducation(String v){education=v;}
    public String getExperience(){return experience;} public void setExperience(String v){experience=v;}
    public String getSkills(){return skills;} public void setSkills(String v){skills=v;}
    public String getProjects(){return projects;} public void setProjects(String v){projects=v;}
    public String getCertifications(){return certifications;} public void setCertifications(String v){certifications=v;}
    public String getAchievements(){return achievements;} public void setAchievements(String v){achievements=v;}
    public String getLanguages(){return languages;} public void setLanguages(String v){languages=v;}
    public Instant getCreatedAt(){return createdAt;} public void setCreatedAt(Instant v){createdAt=v;}
    public Instant getUpdatedAt(){return updatedAt;} public void setUpdatedAt(Instant v){updatedAt=v;}
}
