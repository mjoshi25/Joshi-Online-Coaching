package com.joshi.coaching.academic;
import java.util.List;
import org.springframework.data.mongodb.repository.MongoRepository;
public interface AdminSupportMessageRepository extends MongoRepository<AdminSupportMessage,String> {
 List<AdminSupportMessage> findTop300ByParticipantUserIdOrderBySentAtAsc(String participantUserId);
 List<AdminSupportMessage> findTop1ByParticipantUserIdOrderBySentAtDesc(String participantUserId);
}
