# ĐỒ ÁN CUỐI KỲ: QUẢN LÝ ĐIỂM SINH VIÊN (Đề tài 14)

**Môn học:** Cấu trúc dữ liệu và giải thuật (DASA230179)  
**Lớp:** 01
**Nhóm:** Nhóm 9  
**Thành viên:**
1. Đỗ Thị Kim Ngân - 23162063 (`member1`)
2. Nguyễn Thị Như Ý - 24110070 (`member2`)
3. Nguyễn Thiên Long - 25162076 (`member3`)

---

## 1. Giới thiệu bài toán & Cấu trúc dữ liệu chính
Hệ thống hỗ trợ quản lý điểm của hàng nghìn đến 100.000 sinh viên đọc từ file CSV, cho phép tra cứu, sắp xếp đa tiêu chí, thống kê xếp hạng, lọc cảnh báo học vụ và hoàn tác thao tác sửa điểm.

Toàn bộ cấu trúc dữ liệu và thuật toán lõi đều **tự cài đặt bằng Java thuần** (không dùng thư viện `java.util` cho phần lõi):
- **`MyArrayList`**: Mảng động tự động nhân đôi kích thước lưu danh sách sinh viên.
- **`MyHashTable`**: Bảng băm (xử lý đụng độ bằng danh sách liên kết đơn - Chaining, có `rehash`) dùng để tìm kiếm, thêm, xóa sinh viên theo MSSV với độ phức tạp trung bình $O(1)$.
- **`MergeSort`**: Thuật toán sắp xếp trộn ổn định (Stable) độ phức tạp $O(n \log n)$ dùng cho sắp xếp xếp hạng đa tiêu chí.
- **`MyStack`**: Ngăn xếp (LIFO) tự cài đặt phục vụ tính năng nâng cao **Hoàn tác (Undo)** khi sửa điểm.

---

## 2. Cấu trúc thư mục dự án

```text
dack/
├── backend/src/
│   ├── app/            # Tầng kết nối: Model Student, đọc/ghi CSV, Server HTTP
│   ├── benchmark/      # Sinh dữ liệu mẫu 100.000 SV và đo thực nghiệm (SearchBench, SortBench)
│   └── members/        # Module code riêng của từng thành viên (gồm CTDL, Demo, Test)
│       ├── member1/    # MyArrayList, MyHashTable, CRUD & CSV
│       ├── member2/    # MergeSort đa tiêu chí & Thống kê/Cảnh báo học vụ
│       └── member3/    # MyStack & UndoManager (Hoàn tác sửa điểm)
├── frontend/           # Giao diện Web (index.html, app.js) gọi API từ Java Server
├── data/               # Chứa dữ liệu mẫu (students_sample.csv, students_100k.csv)
├── docs/               # Báo cáo và slide thuyết trình
└── README.md
```

---

## 3. Hướng dẫn biên dịch và chạy (JDK 17+)

Mở Terminal/CMD tại thư mục gốc của dự án (`dack/`):

### Biên dịch toàn bộ dự án
```cmd
javac -encoding UTF-8 -d out backend/src/app/*.java backend/src/benchmark/*.java backend/src/members/member1/*.java backend/src/members/member2/*.java backend/src/members/member3/*.java
```

### Chạy ứng dụng Web
```cmd
java -cp out app.Server
```
Sau đó mở trình duyệt tại địa chỉ: `http://127.0.0.1:8080/`

### Chạy kiểm thử (Unit Test)
```cmd
java -cp out members.member1.M1Test
java -cp out members.member2.M2Test
java -cp out members.member3.M3Test
```

### Chạy đo thực nghiệm (Benchmark 100.000 SV)
```cmd
java -cp out benchmark.SearchBench
java -cp out benchmark.SortBench
```