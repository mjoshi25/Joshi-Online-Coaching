package com.asmj.marketplace.product;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;
public interface ProductRepository extends MongoRepository<Product,String> {
    List<Product> findByVendorUserIdOrderByCreatedAtDesc(String vendorUserId);
    List<Product> findByStatusOrderByCreatedAtDesc(ProductStatus status);
    Page<Product> findByStatusOrderByCreatedAtDesc(ProductStatus status, Pageable pageable);
    List<Product> findByCategoryIdInAndStatusOrderByCreatedAtDesc(List<String> categoryIds, ProductStatus status);
    List<Product> findAllByOrderByCreatedAtDesc();
    boolean existsBySeedKey(String seedKey);
    List<Product> findBySeedBatchIdAndVendorUserId(String seedBatchId, String vendorUserId);
}
