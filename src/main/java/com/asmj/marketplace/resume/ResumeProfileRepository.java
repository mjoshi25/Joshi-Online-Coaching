package com.asmj.marketplace.resume;

import java.util.List;
import java.util.Optional;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface ResumeProfileRepository extends MongoRepository<ResumeProfile, String> {
    List<ResumeProfile> findByOwnerEmailOrderByUpdatedAtDesc(String ownerEmail);
    Optional<ResumeProfile> findByIdAndOwnerEmail(String id, String ownerEmail);
}
