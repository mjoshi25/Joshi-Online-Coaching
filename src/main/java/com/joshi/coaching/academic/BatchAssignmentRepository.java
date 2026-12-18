package com.joshi.coaching.academic;

import java.util.List;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface BatchAssignmentRepository extends MongoRepository<BatchAssignment, String> {
    List<BatchAssignment> findAllByOrderByCreatedAtDesc();
    List<BatchAssignment> findByBatchIdOrderByDueDateAsc(String batchId);
}
