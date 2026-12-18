package com.joshi.coaching.notification;
import java.util.List;
import org.springframework.data.mongodb.repository.MongoRepository;
public interface NotificationRepository extends MongoRepository<CoachingNotification,String> {
 List<CoachingNotification> findTop100ByRecipientUserIdOrderByCreatedAtDesc(String userId);
 long countByRecipientUserIdAndReadFalse(String userId);
 List<CoachingNotification> findByRecipientUserIdAndReadFalse(String userId);
}
