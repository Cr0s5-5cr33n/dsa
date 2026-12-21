package members.member2;

import app.Student;
import members.member1.MyArrayList;

public class AcademicWarning {

    // Lọc sinh viên bị cảnh báo học vụ (ĐTB dưới 4.0 theo Student.java).
    public static MyArrayList<Student> filter(MyArrayList<Student> students) {
        MyArrayList<Student> results = new MyArrayList<>();

        for (int i = 0; i < students.size(); i++) {
            Student student = students.get(i);
            if ("Canh bao hoc vu".equals(student.getXepLoai())) {
                results.add(student);
            }
        }

        return results;
    }

    // Lọc riêng sinh viên bị cảnh báo học vụ trong một lớp.
    public static MyArrayList<Student> filterClass(
            MyArrayList<Student> students, String className) {
        MyArrayList<Student> results = new MyArrayList<>();

        for (int i = 0; i < students.size(); i++) {
            Student student = students.get(i);
            if (student.getLop().equalsIgnoreCase(className)
                    && "Canh bao hoc vu".equals(student.getXepLoai())) {
                results.add(student);
            }
        }

        return results;
    }
}
