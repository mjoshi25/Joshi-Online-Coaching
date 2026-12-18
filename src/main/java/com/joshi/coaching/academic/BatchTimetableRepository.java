package com.joshi.coaching.academic;

import java.util.List;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface BatchTimetableRepository extends MongoRepository<BatchTimetable, String> {
    List<BatchTimetable> findAllByOrderByCreatedAtDesc();
    List<BatchTimetable> findByBatchId(String batchId);
}
