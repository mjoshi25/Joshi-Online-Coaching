package com.joshi.coaching.marketing;
import java.util.List;
import java.util.Optional;
import org.springframework.data.mongodb.repository.MongoRepository;
public interface LearningCompetitionEntryRepository extends MongoRepository<LearningCompetitionEntry,String> {
 List<LearningCompetitionEntry> findByParentUserIdOrderByCreatedAtDesc(String id);
 List<LearningCompetitionEntry> findByCompetitionIdOrderByCreatedAtDesc(String id);
 Optional<LearningCompetitionEntry> findByCompetitionIdAndLearnerProfileId(String competitionId,String learnerProfileId);
}
