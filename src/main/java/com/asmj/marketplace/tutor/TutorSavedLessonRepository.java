package com.asmj.marketplace.tutor;
import java.util.List;
import org.springframework.data.mongodb.repository.MongoRepository;
public interface TutorSavedLessonRepository extends MongoRepository<TutorSavedLesson,String> {
 List<TutorSavedLesson> findBySessionIdOrderBySavedAtDesc(String sessionId);
 List<TutorSavedLesson> findByTutorUserIdOrParentUserIdOrderBySavedAtDesc(String tutorUserId,String parentUserId);
}
