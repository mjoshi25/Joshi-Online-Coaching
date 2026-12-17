package com.asmj.marketplace.tutor;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

/** Parent-owned AI learning conversation. Image bytes are deliberately not persisted. */
@Document(collection = "tutor_ai_learning_conversations")
public class TutorAiLearningConversation {
    @Id private String id;
    @Indexed private String guardianUserId;
    @Indexed private String learnerProfileId;
    private String learnerName;
    private String subject;
    private String title;
    private List<Turn> turns = new ArrayList<>();
    private Instant createdAt = Instant.now();
    private Instant updatedAt = Instant.now();

    public static class Turn {
        private String question;
        private String answer;
        private Instant createdAt = Instant.now();
        public Turn() {}
        public Turn(String question, String answer) { this.question=question; this.answer=answer; this.createdAt=Instant.now(); }
        public String getQuestion(){return question;} public void setQuestion(String v){question=v;}
        public String getAnswer(){return answer;} public void setAnswer(String v){answer=v;}
        public Instant getCreatedAt(){return createdAt;} public void setCreatedAt(Instant v){createdAt=v;}
    }
    public String getId(){return id;} public void setId(String v){id=v;}
    public String getGuardianUserId(){return guardianUserId;} public void setGuardianUserId(String v){guardianUserId=v;}
    public String getLearnerProfileId(){return learnerProfileId;} public void setLearnerProfileId(String v){learnerProfileId=v;}
    public String getLearnerName(){return learnerName;} public void setLearnerName(String v){learnerName=v;}
    public String getSubject(){return subject;} public void setSubject(String v){subject=v;}
    public String getTitle(){return title;} public void setTitle(String v){title=v;}
    public List<Turn> getTurns(){return turns;} public void setTurns(List<Turn> v){turns=v==null?new ArrayList<>():v;}
    public Instant getCreatedAt(){return createdAt;} public void setCreatedAt(Instant v){createdAt=v;}
    public Instant getUpdatedAt(){return updatedAt;} public void setUpdatedAt(Instant v){updatedAt=v;}
}
