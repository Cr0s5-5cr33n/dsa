package members.member2;

import app.GradeCsv;
import app.Student;
import members.member1.MyArrayList;
import members.member1.MyHashTable;
import members.member2.StudentComparator.SortBy;
import members.member2.Statistics.ClassStats;
import members.member2.Ranking.RankEntry;

public class Demo {

    private static Student student(String id, String name, String className, double score) {
        return new Student(id, name, className, score, score, score);
    }

    private static void printStudents(MyArrayList<Student> students, int limit) {
        for (int i = 0; i < students.size() && i < limit; i++) {
            System.out.println(students.get(i));
        }
    }

    private static void printStats(ClassStats stats) {
        System.out.printf("%s (%d SV): Giỏi %d (%.2f%%), Khá %d (%.2f%%), "
                        + "TB %d (%.2f%%), Yếu %d (%.2f%%), Cảnh báo %d (%.2f%%)%n",
                stats.getClassName(), stats.getTotal(),
                stats.getExcellent(), stats.getExcellentPercentage(),
                stats.getGood(), stats.getGoodPercentage(),
                stats.getAverage(), stats.getAveragePercentage(),
                stats.getWeak(), stats.getWeakPercentage(),
                stats.getWarning(), stats.getWarningPercentage());
    }

    public static void main(String[] args) {
        System.out.println("=== DEMO M2: KIỂM TRA TÍNH ỔN ĐỊNH ===");
        MyArrayList<Student> tiedStudents = new MyArrayList<>();
        String[] names = {"Minh", "An", "Long", "Binh", "Y",
                "Trang", "Hai", "Nam", "Dung", "Khanh"};

        // 10 SV cùng điểm, cố ý tạo MSSV và tên không theo thứ tự.
        for (int i = 0; i < names.length; i++) {
            tiedStudents.add(student("230000" + (19 - i), names[i], "23110A", 8.0));
        }

        System.out.println("Trước khi sắp xếp:");
        printStudents(tiedStudents, 10);

        MyArrayList<Student> sorted = MergeSort.sort(tiedStudents, SortBy.AVERAGE_DESC);
        System.out.println("Sau khi sắp xếp theo ĐTB giảm dần:");
        printStudents(sorted, 10);

        boolean stable = sorted.size() == tiedStudents.size();
        for (int i = 0; i < sorted.size(); i++) {
            if (sorted.get(i) != tiedStudents.get(i)) {
                stable = false;
            }
        }
        System.out.println("Giữ nguyên thứ tự 10 sinh viên cùng điểm: " + (stable ? "ĐÚNG" : "SAI"));

        System.out.println("\n=== DEMO VỚI DỮ LIỆU CSV ===");
        String filePath = args.length > 0 ? args[0] : "data/students_sample.csv";
        MyArrayList<Student> students = new MyArrayList<>();
        int loaded = GradeCsv.loadFromCsv(filePath, students, new MyHashTable());
        System.out.println("Đã đọc " + loaded + " sinh viên từ " + filePath);
        if (students.isEmpty()) {
            System.err.println("Không có dữ liệu để demo.");
            return;
        }

        System.out.println("\n5 sinh viên đầu sau khi sắp theo tên A-Z:");
        printStudents(MergeSort.sort(students, SortBy.NAME_ASC), 5);

        System.out.println("\n5 sinh viên đầu sau khi sắp theo lớp:");
        printStudents(MergeSort.sort(students, SortBy.CLASS_ASC), 5);

        System.out.println("\nThống kê tất cả lớp:");
        MyArrayList<ClassStats> stats = Statistics.summarizeAllClasses(students);
        for (int i = 0; i < stats.size(); i++) {
            printStats(stats.get(i));
        }

        System.out.println("\nTop 10 sinh viên theo ĐTB:");
        MyArrayList<RankEntry> ranks = Ranking.rank(students);
        for (int i = 0; i < ranks.size() && i < 10; i++) {
            RankEntry entry = ranks.get(i);
            System.out.println("Hạng " + entry.getRank() + " | " + entry.getStudent());
        }

        MyArrayList<Student> warnings = AcademicWarning.filter(students);
        System.out.println("\nCảnh báo học vụ: " + warnings.size() + " sinh viên.");
        printStudents(warnings, 10);
    }
}
