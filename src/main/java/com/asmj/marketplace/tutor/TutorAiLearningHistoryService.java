package com.asmj.marketplace.tutor;

import java.time.Instant;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
public class TutorAiLearningHistoryService {
    private final TutorAiLearningConversationRepository repository;
    public TutorAiLearningHistoryService(TutorAiLearningConversationRepository repository){this.repository=repository;}

    public List<TutorAiLearningConversation> list(String guardianId) {
        return repository.findByGuardianUserIdOrderByUpdatedAtDesc(guardianId);
    }
    public TutorAiLearningConversation get(String guardianId, String id) {
        return repository.findByIdAndGuardianUserId(id, guardianId)
            .orElseThrow(() -> new IllegalArgumentException("Learning conversation not found."));
    }
    public TutorAiLearningConversation saveTurn(String guardianId, TutorStudentProfile learner,
            String subject, String question, String answer, String conversationId) {
        if (!StringUtils.hasText(question) || question.trim().length()>1200)
            throw new IllegalArgumentException("Enter a learning question within 1,200 characters.");
        if (!StringUtils.hasText(answer)) throw new IllegalArgumentException("The AI answer could not be saved.");
        TutorAiLearningConversation c;
        if (StringUtils.hasText(conversationId)) {
            c=get(guardianId,conversationId);
            if (!learner.getId().equals(c.getLearnerProfileId()))
                throw new IllegalArgumentException("This conversation belongs to a different learner.");
            if (!subject.equals(c.getSubject()))
                throw new IllegalArgumentException("Continue this conversation using its original subject.");
        } else {
            c=new TutorAiLearningConversation();
            c.setGuardianUserId(guardianId); c.setLearnerProfileId(learner.getId());
            c.setLearnerName(learner.getStudentDisplayName()); c.setSubject(subject);
            String title=question.trim().replaceAll("\\s+"," ");
            c.setTitle(title.length()>72?title.substring(0,72)+"…":title);
        }
        c.getTurns().add(new TutorAiLearningConversation.Turn(question.trim(),answer.trim()));
        c.setUpdatedAt(Instant.now());
        return repository.save(c);
    }
    public String context(TutorAiLearningConversation c) {
        StringBuilder b=new StringBuilder();
        List<TutorAiLearningConversation.Turn> turns=c.getTurns();
        int start=Math.max(0,turns.size()-8);
        for(int i=start;i<turns.size();i++){
            var t=turns.get(i);
            b.append("Previous learner question: ").append(t.getQuestion()).append("\\n")
             .append("Previous AI explanation: ").append(t.getAnswer()).append("\\n");
        }
        return b.toString();
    }
    public void delete(String guardianId,String id){repository.delete(get(guardianId,id));}
}
