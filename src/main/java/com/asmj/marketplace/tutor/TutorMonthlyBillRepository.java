package com.asmj.marketplace.tutor;
import java.util.List;
import java.util.Optional;
import org.springframework.data.mongodb.repository.MongoRepository;
public interface TutorMonthlyBillRepository extends MongoRepository<TutorMonthlyBill,String> {
 List<TutorMonthlyBill> findByParentUserIdOrderByBillingPeriodDesc(String id);
 List<TutorMonthlyBill> findByTutorUserIdOrderByBillingPeriodDesc(String id);
 List<TutorMonthlyBill> findTop500ByOrderByUpdatedAtDesc();
 List<TutorMonthlyBill> findByCommissionStatusOrderByCommissionDueDateAsc(String status);
 List<TutorMonthlyBill> findByCommissionStatusInOrderByCommissionDueDateAsc(java.util.Collection<String> statuses);
 Optional<TutorMonthlyBill> findByAgreementIdAndBillingPeriod(String agreementId,String period);
}
