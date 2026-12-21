package members.member2;

import app.Student;
import members.member1.MyArrayList;
import members.member2.StudentComparator.SortBy;

public class Statistics {

    // Kết quả thống kê của một lớp.
    public static class ClassStats {
        private final String className;
        private int total;
        private int excellent;
        private int good;
        private int average;
        private int weak;
        private int warning;

        private ClassStats(String className) {
            this.className = className;
        }

        // Tận dụng xếp loại có sẵn trong Student, không tính lại điểm.
        private void countStudent(Student student) {
            switch (student.getXepLoai()) {
                case "Gioi": excellent++; break;
                case "Kha": good++; break;
                case "Trung binh": average++; break;
                case "Yeu": weak++; break;
                case "Canh bao hoc vu": warning++; break;
                default:
                    throw new IllegalArgumentException("Xếp loại không hợp lệ.");
            }
            total++;
        }

        // Tránh chia cho 0 nếu lớp không có sinh viên.
        private double percentage(int count) {
            if (total == 0) return 0.0;
            return count * 100.0 / total;
        }

        public String getClassName() { return className; }
        public int getTotal() { return total; }
        public int getExcellent() { return excellent; }
        public int getGood() { return good; }
        public int getAverage() { return average; }
        public int getWeak() { return weak; }
        public int getWarning() { return warning; }

        public double getExcellentPercentage() { return percentage(excellent); }
        public double getGoodPercentage() { return percentage(good); }
        public double getAveragePercentage() { return percentage(average); }
        public double getWeakPercentage() { return percentage(weak); }
        public double getWarningPercentage() { return percentage(warning); }
    }

    // Thống kê một lớp: duyệt toàn bộ danh sách một lần, O(n).
    public static ClassStats summarizeClass(
            MyArrayList<Student> students, String className) {
        ClassStats result = new ClassStats(className);

        for (int i = 0; i < students.size(); i++) {
            Student student = students.get(i);
            if (student.getLop().equalsIgnoreCase(className)) {
                result.countStudent(student);
            }
        }

        return result;
    }

    // Thống kê tất cả lớp: sắp xếp theo lớp rồi gom các SV cùng lớp.
    // O(n log n), không sửa thứ tự danh sách gốc.
    public static MyArrayList<ClassStats> summarizeAllClasses(
            MyArrayList<Student> students) {
        MyArrayList<Student> sorted = MergeSort.sort(students, SortBy.CLASS_ASC);
        MyArrayList<ClassStats> results = new MyArrayList<>();
        ClassStats current = null;

        for (int i = 0; i < sorted.size(); i++) {
            Student student = sorted.get(i);

            if (current == null ||
                    !current.getClassName().equalsIgnoreCase(student.getLop())) {
                current = new ClassStats(student.getLop());
                results.add(current);
            }

            current.countStudent(student);
        }

        return results;
    }
}
