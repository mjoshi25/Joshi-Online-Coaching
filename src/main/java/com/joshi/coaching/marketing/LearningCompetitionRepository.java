package com.joshi.coaching.marketing;
import java.util.List;
import org.springframework.data.mongodb.repository.MongoRepository;
public interface LearningCompetitionRepository extends MongoRepository<LearningCompetition,String> {
 List<LearningCompetition> findByStatusOrderByStartDateAsc(String status);
 List<LearningCompetition> findAllByOrderByCreatedAtDesc();
}
