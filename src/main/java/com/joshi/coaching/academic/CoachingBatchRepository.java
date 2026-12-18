package com.joshi.coaching.academic;

import java.util.List;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface CoachingBatchRepository extends MongoRepository<CoachingBatch, String> {
    List<CoachingBatch> findAllByOrderByCreatedAtDesc();
    List<CoachingBatch> findByBatchId(String batchId);
}
