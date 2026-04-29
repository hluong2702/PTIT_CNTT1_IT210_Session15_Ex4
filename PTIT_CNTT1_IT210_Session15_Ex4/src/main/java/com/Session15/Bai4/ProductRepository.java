package com.Session15.Bai4;

import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {

    // Đếm số lượng sản phẩm thỏa mãn để chặn bẫy danh mục rỗng/không có sản phẩm active
    long countByCategoryAndStatus(String category, String status);

    @Modifying(clearAutomatically = true)
    @Transactional
    @Query("UPDATE Product p SET p.price = p.price - (p.price * :percentage / 100) " +
            "WHERE p.category = :category AND p.status = 'ACTIVE'")
    int bulkUpdatePriceByCategory(@Param("category") String category,
                                  @Param("percentage") Double percentage);
}
