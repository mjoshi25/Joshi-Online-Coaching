package com.joshi.coaching.tutor;
import java.util.List;
import org.springframework.data.mongodb.repository.MongoRepository;
public interface TutorClassSessionRepository extends MongoRepository<TutorClassSession,String> {
 List<TutorClassSession> findByParentUserIdOrTutorUserIdOrderByStartsAtDesc(String parentUserId,String tutorUserId);
 List<TutorClassSession> findByAgreementIdOrderByStartsAtAsc(String agreementId);
}
