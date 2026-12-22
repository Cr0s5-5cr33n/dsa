package members.member2;

import app.Student;
import members.member1.MyArrayList;
import members.member2.StudentComparator.SortBy;

public class Ranking {

    // Mỗi phần tử lưu thứ hạng và sinh viên tương ứng.
    public static class RankEntry {
        private final int rank;
        private final Student student;

        private RankEntry(int rank, Student student) {
            this.rank = rank;
            this.student = student;
        }

        public int getRank() { return rank; }
        public Student getStudent() { return student; }
    }

    // Xếp hạng toàn bộ sinh viên theo điểm trung bình giảm dần.
    public static MyArrayList<RankEntry> rank(MyArrayList<Student> students) {
        MyArrayList<Student> sorted = MergeSort.sort(students, SortBy.AVERAGE_DESC);
        MyArrayList<RankEntry> results = new MyArrayList<>(sorted.size());
        int rank = 0;

        for (int i = 0; i < sorted.size(); i++) {
            Student student = sorted.get(i);

            // Nếu khác điểm với người trước, hạng bằng vị trí hiện tại + 1.
            // Nếu bằng điểm, giữ nguyên hạng: 1, 2, 2, 4...
            if (i == 0 || Double.compare(student.getDiemTB(),
                    sorted.get(i - 1).getDiemTB()) != 0) {
                rank = i + 1;
            }

            results.add(new RankEntry(rank, student));
        }

        return results;
    }

    // Xếp hạng riêng trong một lớp.
    public static MyArrayList<RankEntry> rankClass(
            MyArrayList<Student> students, String className) {
        MyArrayList<Student> classStudents = new MyArrayList<>();

        for (int i = 0; i < students.size(); i++) {
            Student student = students.get(i);
            if (student.getLop().equalsIgnoreCase(className)) {
                classStudents.add(student);
            }
        }

        return rank(classStudents);
    }
}
