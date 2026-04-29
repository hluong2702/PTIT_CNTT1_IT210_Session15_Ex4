package com.Session15.Bai4;

import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class ProductService {

    @Autowired
    private ProductRepository productRepository;

    @Transactional
    public String updateCategoryDiscount(String categoryName, Double discountPercentage) {

        // --- Xử lý Bẫy 1: Dữ liệu tính toán âm/vô lý ---
        if (discountPercentage == null || discountPercentage < 0 || discountPercentage > 100) {
            throw new IllegalArgumentException("Phần trăm giảm giá phải nằm trong khoảng từ 0 đến 100!");
        }

        // --- Xử lý Bẫy 2: Danh mục rỗng hoặc không có sản phẩm ACTIVE ---
        long count = productRepository.countByCategoryAndStatus(categoryName, "ACTIVE");
        if (count == 0) {
            throw new RuntimeException("Không tìm thấy sản phẩm nào thuộc danh mục '" + categoryName + "' đang kinh doanh để cập nhật!");
        }

        // --- Thực thi cập nhật hàng loạt ---
        int updatedCount = productRepository.bulkUpdatePriceByCategory(categoryName, discountPercentage);

        return "Cập nhật thành công cho " + updatedCount + " sản phẩm thuộc danh mục " + categoryName;
    }
}