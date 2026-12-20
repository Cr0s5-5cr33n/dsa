# Module Member 1: Quản lý dữ liệu CSV & Bảng băm (`MyHashTable`)

## Thứ tự đọc file khi vấn đáp
1. `Demo.java`: Chạy thử thêm, tìm kiếm, xem số lượng đụng độ trên bảng băm nhỏ.
2. `MyHashTable.java`: Phần thuật toán chính — hàm băm đa thức cơ số 31, xử lý đụng độ bằng danh sách liên kết đơn (Separate Chaining), tự động `rehash()` khi hệ số tải $\ge 0.75$.
3. `MyArrayList.java`: Mảng động tự động nhân đôi dung lượng khi đầy (không dùng `java.util.ArrayList`).
4. `app/GradeCsv.java`: Đọc/ghi file CSV chuẩn UTF-8 vào cả `MyArrayList` và `MyHashTable`.
5. `M1Test.java`: 4 bài kiểm thử tự động gồm cả tải 100.000 sinh viên.

## Lệnh biên dịch & chạy thử
```cmd
javac -encoding UTF-8 -d out backend\src\app\Student.java backend\src\app\GradeCsv.java backend\src\members\member1\*.java
java -cp out members.member1.Demo
java -cp out members.member1.M1Test