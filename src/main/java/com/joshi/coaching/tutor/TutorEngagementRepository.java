package com.joshi.coaching.tutor;
import java.util.List;
import org.springframework.data.mongodb.repository.MongoRepository;
public interface TutorEngagementRepository extends MongoRepository<TutorEngagement,String> {
 List<TutorEngagement> findByParentUserIdOrderByUpdatedAtDesc(String id);
 List<TutorEngagement> findByTutorUserIdOrderByUpdatedAtDesc(String id);
 List<TutorEngagement> findByTutorUserIdAndAgreementStatus(String id,String status);
}
