package com.joshi.coaching.repository;

import com.joshi.coaching.model.AdminAuditEvent;
import java.util.List;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface AdminAuditEventRepository extends MongoRepository<AdminAuditEvent, String> {
    List<AdminAuditEvent> findTop300ByOrderByCreatedAtDesc();
}
