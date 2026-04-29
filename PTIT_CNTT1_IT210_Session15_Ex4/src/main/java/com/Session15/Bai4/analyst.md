Phần A: Phân tích & Đề xuất
1. Phân tích I/O
   Input: * categoryName (String): Tên danh mục cần giảm giá.

discountPercentage (Double): Phần trăm giảm giá (Ví dụ: 15.0).

Output: * int: Số lượng sản phẩm đã được cập nhật thành công.

Exception: Ném ra lỗi nếu dữ liệu đầu vào vi phạm quy tắc nghiệp vụ.

2. Đề xuất 2 giải pháp Spring Data JPA
   Giải pháp 1: Xử lý tại tầng ứng dụng (Java Logic)

Sử dụng productRepository.findByCategoryAndStatus(category, "ACTIVE") để lấy toàn bộ 50.000 đối tượng Product lên RAM.

Dùng vòng lặp for để duyệt từng sản phẩm, tính toán giá mới bằng Java và gọi product.setPrice(newPrice).

Kết thúc transaction, Hibernate tự động đồng bộ (Dirty Checking) hoặc gọi saveAll().

Giải pháp 2: Xử lý tại tầng Cơ sở dữ liệu (Bulk Update)

Sử dụng @Modifying và @Query để viết một câu lệnh UPDATE duy nhất bằng JPQL.

Phép tính toán giá mới được thực hiện trực tiếp bởi bộ máy (Engine) của Database.

Phần B: So sánh và Lựa chọn

- RAM (Memory) :
  - Giải pháp 1 (Java Logic) : Rất cao: Phải chứa 50.000 Entity trong bộ nhớ. Dễ gây lỗi OutOfMemoryError.
  - Giải pháp 2 (Bulk Update) : Rất thấp: Chỉ truyền câu lệnh SQL đi, không tải dữ liệu lên RAM.
- Tốc độ (Performance) :
  - Giải pháp 1 (Java Logic) : Chậm: Hibernate sinh ra 50.000 câu lệnh UPDATE riêng biệt (N+1 issue).
  - Giải pháp 2 (Bulk Update) : Rất nhanh: Chỉ tốn đúng 01 câu lệnh SQL duy nhất.
- Tính đồng bộ :
  - Giải pháp 1 (Java Logic) : An toàn vì đi qua Persistence Context.
  - Giải pháp 2 (Bulk Update) : Cần cẩn trọng vì nó bỏ qua Persistence Context (Nên dùng clearAutomatically = true).

- Lựa chọn: Giải pháp 2 (Bulk Update) là lựa chọn tối ưu bắt buộc cho trường hợp 50.000 bản ghi để đảm bảo hiệu năng và tránh treo server.
