package com.asmj.marketplace.repository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.mongodb.repository.MongoRepository;
import com.asmj.marketplace.model.Role;
import com.asmj.marketplace.model.UserAccount;
import com.asmj.marketplace.model.VendorStatus;

public interface UserAccountRepository extends MongoRepository<UserAccount, String> {
    Optional<UserAccount> findByEmailIgnoreCase(String email);
    Optional<UserAccount> findByReferralCodeIgnoreCase(String referralCode);
    List<UserAccount> findByReferredByUserId(String referredByUserId);
    boolean existsByEmailIgnoreCase(String email);
    List<UserAccount> findByRoleOrderByCreatedAtDesc(Role role);
    List<UserAccount> findAllByOrderByCreatedAtDesc();
    long countByRoleAndVendorStatus(Role role, VendorStatus status);
}
