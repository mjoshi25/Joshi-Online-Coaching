package com.asmj.marketplace.tutor;

import java.util.List;
import java.util.Optional;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface TutorAiLearningConversationRepository extends MongoRepository<TutorAiLearningConversation,String> {
    List<TutorAiLearningConversation> findByGuardianUserIdOrderByUpdatedAtDesc(String guardianUserId);
    Optional<TutorAiLearningConversation> findByIdAndGuardianUserId(String id, String guardianUserId);
}
