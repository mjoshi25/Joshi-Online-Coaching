package com.joshi.coaching.tutor;
import java.util.List;
import org.springframework.data.mongodb.repository.MongoRepository;
public interface TutorLearningTaskRepository extends MongoRepository<TutorLearningTask,String> { List<TutorLearningTask> findByParentUserIdOrTutorUserIdOrderByCreatedAtDesc(String parentUserId,String tutorUserId); List<TutorLearningTask> findByAgreementIdOrderByCreatedAtDesc(String agreementId); }
