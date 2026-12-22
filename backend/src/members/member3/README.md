# Module Member 3: Hoàn tác sửa điểm, benchmark tìm kiếm và ghép nối Web

## 1. Các file và thứ tự đọc khi vấn đáp

| File | Nhiệm vụ |
|---|---|
| `Demo.java` | Sửa điểm Toán từ 8 → 6 → 4 rồi hoàn tác hai lần về 6 → 8. |
| `MyStack.java` | Cài đặt ngăn xếp bằng danh sách liên kết đơn, dùng nút đầu làm `top`. |
| `UndoManager.java` | Lưu điểm cũ trước khi sửa và khôi phục lần sửa gần nhất. |
| `../../benchmark/SearchBench.java` | So sánh ba cách tìm theo MSSV trên 100.000 sinh viên. |
| `../../app/Server.java` | Nhận yêu cầu từ giao diện, gọi các chức năng của M1, M2, M3 và trả JSON. |
| `M3Test.java` | Kiểm thử ngăn xếp, hoàn tác, tìm kiếm và API. |

## 2. Quy tắc hoàn tác

- Mỗi lần sửa, `Change` lưu tham chiếu đến sinh viên và ba điểm Toán, Lý, Hóa trước khi sửa. Nếu chỉ lưu tham chiếu thì sau khi gọi `setDiem()`, cả hai nơi đều nhìn thấy điểm mới.
- Điểm phải nằm trong khoảng 0–10. Nếu điểm không hợp lệ hoặc cả ba điểm không đổi thì không thêm vào lịch sử.
- `undo()` lấy lần sửa gần nhất ra khỏi ngăn xếp và gọi `setDiem()` để khôi phục điểm, tính lại ĐTB và xếp loại. Nếu sửa A rồi sửa B thì hoàn tác B trước, A sau. Khi hết lịch sử, `undo()` trả về `null`.
- Các tab dùng chung lịch sử trên server. Thay đổi chỉ lưu trong bộ nhớ, không ghi vào CSV.

## 3. Độ phức tạp và cách đo

| Thao tác | Thời gian |
|---|---|
| `push`, `pop`, `peek`, `undo` | O(1) |
| Tìm tuần tự | O(n) |
| Tìm nhị phân trên danh sách tăng dần theo MSSV | O(log n) |
| Tìm bằng `MyHashTable` của M1 | Trung bình O(1), xấu nhất O(n) |

Với n sinh viên và k lần sửa chưa hoàn tác, ngăn xếp dùng O(k) bộ nhớ. Mỗi lần sửa chỉ lưu thông tin của một sinh viên.

`SearchBench` kiểm tra 100.000 MSSV trong `data/students_100k.csv` không trùng và đã tăng dần. Mỗi thuật toán chạy 1 vòng làm nóng và 5 vòng đo trên cùng 1.000 truy vấn mỗi vòng, trong đó 20% không có kết quả. Thời gian trung bình tính bằng ns/lượt, không tính đọc CSV, dựng bảng băm và kiểm tra kết quả.

## 4. Biên dịch và chạy thử

Chạy từ thư mục gốc dự án với JDK 17 trở lên. Cần có cả `member1` và `member2` để biên dịch server và chạy test.

```sh
javac --release 17 -encoding UTF-8 -d out backend/src/app/*.java backend/src/benchmark/*.java backend/src/members/member1/*.java backend/src/members/member2/*.java backend/src/members/member3/*.java
java -cp out members.member3.Demo
java -cp out members.member3.M3Test
java -cp out benchmark.SearchBench
java -cp out app.Server
```

`M3Test` tự khởi động và dừng server thử nghiệm. Không cần mở giao diện để chạy test hoặc benchmark.

Khi chạy `app.Server`, có thể tra cứu tại `GET /api/search?mssv=23000001`, sửa điểm bằng `PUT /api/grades` và hoàn tác bằng `POST /api/undo`. Nếu có giao diện trong `frontend/`, mở `http://127.0.0.1:8080/` để thao tác trực tiếp.
