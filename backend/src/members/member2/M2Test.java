package members.member2;

import app.GradeCsv;
import app.Student;
import members.member1.MyArrayList;
import members.member1.MyHashTable;
import members.member2.StudentComparator.SortBy;
import members.member2.Statistics.ClassStats;
import members.member2.Ranking.RankEntry;

public class M2Test {
    private static int passed;
    private static int failed;

    private static void check(boolean condition, String testName) {
        if (condition) {
            passed++;
            System.out.println("[PASS] " + testName);
        } else {
            failed++;
            System.err.println("[FAIL] " + testName);
        }
    }

    private static Student student(String id, String name, String className, double score) {
        return new Student(id, name, className, score, score, score);
    }

    // Dữ liệu cố ý chưa sắp xếp, có trùng điểm, trùng tên và nhiều lớp.
    private static MyArrayList<Student> createSample() {
        MyArrayList<Student> students = new MyArrayList<>();
        students.add(student("A", "Nguyen Van Binh", "B", 7.0));
        students.add(student("B", "Tran Van An", "A", 9.0));
        students.add(student("C", "Le Thi An", "B", 7.0));
        students.add(student("D", "Pham Van Dung", "A", 3.99));
        students.add(student("E", "Hoang Van Hai", "B", 9.0));
        students.add(student("F", "Do Thi Em", "A", 5.0));
        students.add(student("G", "Le Thi An", "B", 7.0));
        students.add(student("H", "Vu Van Giang", "A", 4.0));
        students.add(student("I", "Vo Thi Hoa", "A", 6.5));
        students.add(student("J", "Bui Van Khanh", "B", 8.0));
        return students;
    }

    private static String ids(MyArrayList<Student> students) {
        StringBuilder result = new StringBuilder();
        for (int i = 0; i < students.size(); i++) {
            result.append(students.get(i).getMssv());
        }
        return result.toString();
    }

    private static boolean equalPercentage(double actual, double expected) {
        return Math.abs(actual - expected) < 0.000001;
    }

    private static boolean isSorted(MyArrayList<Student> students, SortBy sortBy) {
        for (int i = 1; i < students.size(); i++) {
            if (StudentComparator.compare(students.get(i - 1), students.get(i), sortBy) > 0) {
                return false;
            }
        }
        return true;
    }

    private static void testSort() {
        MyArrayList<Student> students = createSample();

        check(ids(MergeSort.sort(students, SortBy.AVERAGE_DESC)).equals("BEJACGIFHD"),
                "Sắp xếp theo ĐTB giảm dần và giữ thứ tự khi đồng điểm");
        check(ids(MergeSort.sort(students, SortBy.NAME_ASC)).equals("CGBADFHEIJ"),
                "Sắp xếp theo tên gọi, sau đó toàn bộ họ tên");
        check(ids(MergeSort.sort(students, SortBy.CLASS_ASC)).equals("BDFHIACEGJ"),
                "Sắp xếp theo lớp và giữ thứ tự trong lớp");
        check(ids(MergeSort.sort(students, SortBy.CLASS_AVERAGE_NAME)).equals("BIFHDEJCGA"),
                "Sắp xếp kết hợp lớp, ĐTB và tên");
        check(ids(students).equals("ABCDEFGHIJ"),
                "Sắp xếp trên bản sao không đổi thứ tự danh sách gốc");

        MyArrayList<Student> tiedStudents = new MyArrayList<>();
        for (int i = 0; i < 10; i++) {
            tiedStudents.add(student("ID" + (9 - i), "Student" + (9 - i), "A", 8.0));
        }
        MyArrayList<Student> tiedSorted = MergeSort.sort(tiedStudents, SortBy.AVERAGE_DESC);
        boolean stable = tiedStudents.size() == tiedSorted.size();
        for (int i = 0; i < tiedStudents.size(); i++) {
            if (tiedStudents.get(i) != tiedSorted.get(i)) stable = false;
        }
        check(stable, "Ổn định trên 10 sinh viên cùng điểm");

        MyArrayList<Student> empty = new MyArrayList<>();
        check(MergeSort.sort(empty, SortBy.AVERAGE_DESC).isEmpty(), "Mảng rỗng");
        empty.add(students.get(0));
        check(MergeSort.sort(empty, SortBy.AVERAGE_DESC).get(0) == students.get(0),
                "Mảng có đúng một phần tử");

        MergeSort.sortInPlace(students, SortBy.AVERAGE_DESC);
        check(ids(students).equals("BEJACGIFHD"), "Sắp xếp trực tiếp khi gọi sortInPlace");
    }

    private static void testStatistics() {
        MyArrayList<Student> students = createSample();
        ClassStats stats = Statistics.summarizeClass(students, "A");
        check(stats.getTotal() == 5 && stats.getExcellent() == 1 &&
                stats.getGood() == 1 && stats.getAverage() == 1 &&
                stats.getWeak() == 1 && stats.getWarning() == 1,
                "Đếm đúng cả 5 nhóm xếp loại của lớp A");

        check(equalPercentage(stats.getExcellentPercentage(), 20.0) &&
                equalPercentage(stats.getGoodPercentage(), 20.0) &&
                equalPercentage(stats.getAveragePercentage(), 20.0) &&
                equalPercentage(stats.getWeakPercentage(), 20.0) &&
                equalPercentage(stats.getWarningPercentage(), 20.0),
                "Tính đúng tỷ lệ của 5 nhóm xếp loại");

        ClassStats missing = Statistics.summarizeClass(students, "NOT_FOUND");
        check(missing.getTotal() == 0 && missing.getExcellentPercentage() == 0.0 &&
                missing.getWarningPercentage() == 0.0,
                "Lớp không tồn tại: không chia cho 0");

        MyArrayList<ClassStats> all = Statistics.summarizeAllClasses(students);
        check(all.size() == 2 && all.get(0).getClassName().equals("A") &&
                all.get(0).getTotal() == 5 && all.get(1).getClassName().equals("B") &&
                all.get(1).getTotal() == 5 && all.get(1).getExcellent() == 2 &&
                all.get(1).getGood() == 3,
                "Thống kê tất cả lớp, đúng tổng số và phân loại");

        check(Statistics.summarizeAllClasses(new MyArrayList<Student>()).isEmpty(),
                "Thống kê danh sách rỗng");
        check(ids(students).equals("ABCDEFGHIJ"), "Thống kê không đổi thứ tự gốc");
    }

    private static void testRanking() {
        MyArrayList<Student> students = createSample();
        MyArrayList<RankEntry> ranks = Ranking.rank(students);
        int[] expected = {1, 1, 3, 4, 4, 4, 7, 8, 9, 10};
        String expectedIds = "BEJACGIFHD";
        boolean correct = ranks.size() == expected.length;

        for (int i = 0; i < ranks.size() && i < expected.length; i++) {
            if (ranks.get(i).getRank() != expected[i] ||
                    !ranks.get(i).getStudent().getMssv().equals(
                            expectedIds.substring(i, i + 1))) {
                correct = false;
            }
        }
        check(correct, "Xếp hạng đồng điểm, có bỏ qua hạng sau nhóm đồng hạng");

        MyArrayList<RankEntry> classRanks = Ranking.rankClass(students, "B");
        check(classRanks.size() == 5 && classRanks.get(0).getRank() == 1 &&
                classRanks.get(0).getStudent().getMssv().equals("E") &&
                classRanks.get(2).getRank() == 3 &&
                classRanks.get(4).getRank() == 3,
                "Xếp hạng riêng trong lớp B");
        check(Ranking.rank(new MyArrayList<Student>()).isEmpty(), "Xếp hạng danh sách rỗng");
        check(Ranking.rankClass(students, "NOT_FOUND").isEmpty(), "Xếp hạng lớp không tồn tại");
        check(ids(students).equals("ABCDEFGHIJ"), "Xếp hạng không đổi thứ tự gốc");
    }

    private static void testWarnings() {
        MyArrayList<Student> students = createSample();
        check(ids(AcademicWarning.filter(students)).equals("D"),
                "Cảnh báo dưới 4.0: 3.99 được lọc, 4.0 không bị lọc");
        check(ids(AcademicWarning.filterClass(students, "A")).equals("D"),
                "Cảnh báo học vụ riêng lớp A");
        check(AcademicWarning.filterClass(students, "B").isEmpty(), "Lớp không có cảnh báo");
        check(AcademicWarning.filter(new MyArrayList<Student>()).isEmpty(),
                "Lọc cảnh báo danh sách rỗng");

        // Student làm tròn trước khi xếp loại: 3.996 thành 4.00.
        MyArrayList<Student> boundary = new MyArrayList<>();
        boundary.add(student("K", "Test", "A", 3.996));
        check(AcademicWarning.filter(boundary).isEmpty(), "Tuân theo ĐTB đã làm tròn của Student");

        MyArrayList<Student> all = new MyArrayList<>();
        all.add(student("K", "Test", "A", 2));
        all.add(student("L", "Test", "A", 3));
        check(ids(AcademicWarning.filter(all)).equals("KL"), "Lọc tất cả SV và giữ thứ tự gốc");
    }

    private static void testCsv(String filePath, int expectedCount) {
        MyArrayList<Student> students = new MyArrayList<>();
        long start = System.nanoTime();
        int loaded = GradeCsv.loadFromCsv(filePath, students, new MyHashTable());
        check(loaded == expectedCount && students.size() == expectedCount,
                "Đọc đủ " + expectedCount + " SV: " + filePath);
        if (loaded != expectedCount || students.size() != expectedCount) return;

        // Với CSV của nhóm, MSSV dạng 23xxxxxx và tăng theo thứ tự đầu vào.
        for (SortBy sortBy : SortBy.values()) {
            MyArrayList<Student> sorted = MergeSort.sort(students, sortBy);

            // Kiểm tra đủ phần tử, không bị mất hoặc trùng đối tượng khi sắp xếp.
            boolean[] seen = new boolean[students.size()];
            boolean correct = sorted.size() == students.size() && isSorted(sorted, sortBy);
            boolean stable = true;
            int previousIndex = -1;

            for (int i = 0; i < sorted.size(); i++) {
                Student current = sorted.get(i);
                int index = Integer.parseInt(current.getMssv().substring(2)) - 1;
                if (index < 0 || index >= seen.length || seen[index] ||
                        students.get(index) != current) {
                    correct = false;
                    stable = false;
                    break;
                }
                seen[index] = true;

                if (i > 0 && StudentComparator.compare(sorted.get(i - 1),
                        current, sortBy) == 0 && previousIndex > index) {
                    stable = false;
                }
                previousIndex = index;
            }

            check(correct, expectedCount + " SV: đúng thứ tự và đủ dữ liệu - " + sortBy);
            check(stable, expectedCount + " SV: ổn định - " + sortBy);
        }

        MyArrayList<ClassStats> all = Statistics.summarizeAllClasses(students);
        int total = 0;
        int warnings = 0;
        boolean classCountsCorrect = true;
        for (int i = 0; i < all.size(); i++) {
            ClassStats stats = all.get(i);
            ClassStats independent = Statistics.summarizeClass(students, stats.getClassName());
            if (stats.getTotal() != independent.getTotal() ||
                    stats.getExcellent() != independent.getExcellent() ||
                    stats.getGood() != independent.getGood() ||
                    stats.getAverage() != independent.getAverage() ||
                    stats.getWeak() != independent.getWeak() ||
                    stats.getWarning() != independent.getWarning() ||
                    !equalPercentage(stats.getExcellentPercentage() + stats.getGoodPercentage()
                        + stats.getAveragePercentage() + stats.getWeakPercentage()
                        + stats.getWarningPercentage(), 100.0)) {
                classCountsCorrect = false;
            }
            total += stats.getTotal();
            warnings += stats.getWarning();
        }
        check(total == expectedCount && classCountsCorrect,
                expectedCount + " SV: thống kê toàn bộ lớp đúng");

        MyArrayList<Student> warningStudents = AcademicWarning.filter(students);
        boolean warningCorrect = warningStudents.size() == warnings;
        int warningIndex = 0;
        for (int i = 0; i < students.size(); i++) {
            if (students.get(i).getDiemTB() < 4.0) {
                if (warningIndex >= warningStudents.size() ||
                        warningStudents.get(warningIndex) != students.get(i)) {
                    warningCorrect = false;
                }
                warningIndex++;
            }
        }
        check(warningCorrect && warningIndex == warningStudents.size(),
                expectedCount + " SV: lọc cảnh báo đầy đủ, đúng thứ tự");

        MyArrayList<RankEntry> ranks = Ranking.rank(students);
        boolean rankingCorrect = ranks.size() == expectedCount;
        for (int i = 0; i < ranks.size(); i++) {
            RankEntry entry = ranks.get(i);
            if (i == 0) {
                if (entry.getRank() != 1) rankingCorrect = false;
            } else {
                RankEntry previous = ranks.get(i - 1);
                double previousScore = previous.getStudent().getDiemTB();
                double currentScore = entry.getStudent().getDiemTB();
                if (previousScore < currentScore ||
                        entry.getRank() != (previousScore == currentScore
                                ? previous.getRank() : i + 1)) {
                    rankingCorrect = false;
                }
            }
        }
        check(rankingCorrect, expectedCount + " SV: xếp hạng đúng");
        boolean unchanged = true;
        for (int i = 0; i < students.size(); i++) {
            if (Integer.parseInt(students.get(i).getMssv().substring(2)) != i + 1) {
                unchanged = false;
                break;
            }
        }
        check(unchanged, expectedCount + " SV: dữ liệu gốc giữ nguyên thứ tự");
        System.out.printf("Thời gian tổng hợp kiểm thử %d SV: %.2f ms%n",
                expectedCount, (System.nanoTime() - start) / 1_000_000.0);
    }

    public static void main(String[] args) {
        testSort();
        testStatistics();
        testRanking();
        testWarnings();

        testCsv("data/students_sample.csv", 100);
        testCsv("data/students_100k.csv", 100000);

        System.out.println("=== KẾT QUẢ: " + passed + " PASS / " + failed + " FAIL ===");
        if (failed > 0) {
            System.exit(1);
        }
    }
}
