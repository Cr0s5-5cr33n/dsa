## 1. Các file và thứ tự đọc

| File | Nhiệm vụ |
|---|---|
| StudentComparator.java | Quy tắc so sánh theo từng tiêu chí |
| MergeSort.java | Chia để trị, đệ quy và trộn ổn định |
| Statistics.java | Đếm, tính tỷ lệ xếp loại theo một lớp hoặc tất cả lớp |
| Ranking.java | Xếp hạng toàn danh sách hoặc theo lớp |
| AcademicWarning.java | Lọc sinh viên cảnh báo học vụ |
| Demo.java | Demo tính ổn định trên 10 SV cùng điểm và các chức năng trên CSV |
| M2Test.java | Kiểm thử chức năng, trường hợp biên và dữ liệu lớn |

## 2. Quy tắc nghiệp vụ tạm chọn

- Tên A–Z: lấy từ cuối của họ tên, nếu trùng thì so sánh toàn bộ họ tên; không phân biệt chữ hoa/thường. So sánh bằng compareToIgnoreCase, phù hợp với CSV hiện tại không dấu; chưa dùng bảng đối chiếu tiếng Việt có dấu chuẩn.
- Điểm: dùng chính getDiemTB() đã làm tròn từ Student.java. Không tính lại điểm.
- Đồng hạng kiểu 1, 2, 2, 4. Các sinh viên bằng điểm giữ nguyên thứ tự tương đối đầu vào.
- Thống kê thành 5 nhóm không chồng lấn: Giỏi (>= 8), Khá (>= 6.5), Trung bình (>= 5), Yếu (>= 4), Cảnh báo học vụ (< 4). Dùng getXepLoai() của Student. Nếu cần số sinh viên dưới trung bình thì cộng Yếu + Cảnh báo.
- Tỷ lệ phần trăm = số SV thuộc nhóm * 100.0 / tổng số SV của lớp; lớp rỗng trả về 0.
- Ba tiêu chí đơn độc lập và thêm tiêu chí kết hợp lớp tăng dần -> ĐTB giảm dần -> tên tăng dần. Tính ổn định được xét theo toàn bộ tiêu chí của lần sắp xếp.
- Danh sách kết quả chứa tham chiếu tới Student gốc, không sao chép sâu đối tượng. Mặc định không thay đổi thứ tự danh sách gốc, không ghi CSV; nếu sửa điểm thì cần chạy lại thống kê/xếp hạng.

## 3. API cho M3 tích hợp

```java
import app.GradeCsv;
import app.Student;
import members.member1.MyArrayList;
import members.member1.MyHashTable;
import members.member2.MergeSort;
import members.member2.StudentComparator.SortBy;
import members.member2.Statistics;
import members.member2.Ranking;
import members.member2.AcademicWarning;

// Nạp danh sách theo API M1.
MyArrayList<Student> students = new MyArrayList<>();
MyHashTable table = new MyHashTable();
GradeCsv.loadFromCsv("data/students_sample.csv", students, table);

// Sắp xếp trên bản sao.
MyArrayList<Student> sortedByScore = MergeSort.sort(students, SortBy.AVERAGE_DESC);
MyArrayList<Student> sortedByName = MergeSort.sort(students, SortBy.NAME_ASC);
MyArrayList<Student> sortedByClass = MergeSort.sort(students, SortBy.CLASS_ASC);
MyArrayList<Student> combined = MergeSort.sort(students, SortBy.CLASS_AVERAGE_NAME);

// Thống kê.
Statistics.ClassStats stats = Statistics.summarizeClass(students, "23110A");
MyArrayList<Statistics.ClassStats> allStats = Statistics.summarizeAllClasses(students);
int total = stats.getTotal();
double excellentPercentage = stats.getExcellentPercentage();

// Xếp hạng.
MyArrayList<Ranking.RankEntry> ranked = Ranking.rank(students);
MyArrayList<Ranking.RankEntry> classRanked = Ranking.rankClass(students, "23110A");
if (!ranked.isEmpty()) {
    int firstRank = ranked.get(0).getRank();
    Student firstStudent = ranked.get(0).getStudent();
}

// Lọc cảnh báo.
MyArrayList<Student> warnings = AcademicWarning.filter(students);
MyArrayList<Student> classWarnings = AcademicWarning.filterClass(students, "23110A");
```

Nếu cần sắp xếp trực tiếp danh sách được truyền vào, dùng `MergeSort.sortInPlace(students, sortBy)` thay vì `sort()`. Thông thường server nên dùng sort() để giữ thứ tự dữ liệu nguồn.

ClassStats cung cấp getter cho className, total, excellent, good, average, weak, warning và tỷ lệ tương ứng (ví dụ getGoodPercentage()).

## 4. Độ phức tạp

Giả sử độ dài MSSV, tên và mã lớp được giới hạn; n là tổng số sinh viên, k là số sinh viên trong lớp được chọn, w là số sinh viên cảnh báo, c là số lớp.

| Hàm | Thời gian | Bộ nhớ bổ sung |
|---|---|---|
| MergeSort.sort / sortInPlace | O(n log n) | O(n) + O(log n) call stack |
| Statistics.summarizeClass | O(n) | O(1) |
| Statistics.summarizeAllClasses | O(n log n) | O(n + c) |
| Ranking.rank | O(n log n) | O(n) |
| Ranking.rankClass | O(n + k log k) | O(k) |
| AcademicWarning.filter / filterClass | O(n) | O(w) (O(n) trường hợp xấu nhất) |

Trường hợp n bằng 0 hoặc 1 thì MergeSort dừng ngay. Với MergeSort, mỗi lần chia đôi đến khi còn một phần tử, sau đó trộn 2 nửa. Mỗi tầng trộn có tổng chi phí O(n) và có O(log n) tầng. Mảng temp được cấp phát một lần thay vì tạo lại ở mỗi lời gọi.

Điểm quyết định sự ổn định nằm ở điều kiện `StudentComparator.compare(first, second, sortBy) <= 0`: khi hai phần tử bằng nhau, chọn phần tử trái trước.
