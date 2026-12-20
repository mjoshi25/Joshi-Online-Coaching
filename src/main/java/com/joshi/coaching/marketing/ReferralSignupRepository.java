package com.joshi.coaching.marketing;
import java.util.List;
import org.springframework.data.mongodb.repository.MongoRepository;
public interface ReferralSignupRepository extends MongoRepository<ReferralSignup,String> {
 List<ReferralSignup> findByReferrerUserIdOrderByCreatedAtDesc(String id);
}
