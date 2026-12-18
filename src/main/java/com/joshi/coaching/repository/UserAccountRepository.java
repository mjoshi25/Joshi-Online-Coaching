package com.joshi.coaching.repository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.mongodb.repository.MongoRepository;
import com.joshi.coaching.model.Role;
import com.joshi.coaching.model.UserAccount;

public interface UserAccountRepository extends MongoRepository<UserAccount, String> {
    Optional<UserAccount> findByEmailIgnoreCase(String email);
    boolean existsByEmailIgnoreCase(String email);
    List<UserAccount> findByRoleOrderByCreatedAtDesc(Role role);
    List<UserAccount> findAllByOrderByCreatedAtDesc();
    long countByRole(Role role);
    long countByEnabled(boolean enabled);
}
