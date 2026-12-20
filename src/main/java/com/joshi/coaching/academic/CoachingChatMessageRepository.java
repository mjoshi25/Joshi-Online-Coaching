package com.joshi.coaching.academic;
import java.util.List;
import org.springframework.data.mongodb.repository.MongoRepository;
public interface CoachingChatMessageRepository extends MongoRepository<CoachingChatMessage,String> {
 List<CoachingChatMessage> findTop300ByBatchIdAndScopeOrderBySentAtAsc(String batchId,String scope);
 List<CoachingChatMessage> findTop300ByBatchIdAndScopeAndGuardianUserIdOrderBySentAtAsc(String batchId,String scope,String guardianUserId);
}
