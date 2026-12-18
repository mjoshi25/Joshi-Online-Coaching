package com.joshi.coaching.academic;

import java.util.List;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface BatchClassSessionRepository extends MongoRepository<BatchClassSession, String> {
    List<BatchClassSession> findAllByOrderByCreatedAtDesc();
    List<BatchClassSession> findByBatchIdOrderBySessionDateAscStartTimeAsc(String batchId);
    List<BatchClassSession> findBySessionDateBetweenOrderBySessionDateAscStartTimeAsc(String from, String to);
}
