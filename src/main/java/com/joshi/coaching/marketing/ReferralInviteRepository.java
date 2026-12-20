package com.joshi.coaching.marketing;
import java.util.Optional;
import org.springframework.data.mongodb.repository.MongoRepository;
public interface ReferralInviteRepository extends MongoRepository<ReferralInvite,String> {
 Optional<ReferralInvite> findByCodeIgnoreCase(String code);
 Optional<ReferralInvite> findByReferrerUserId(String id);
}
