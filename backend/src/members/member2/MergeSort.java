package members.member2;

import app.Student;
import members.member1.MyArrayList;
import members.member2.StudentComparator.SortBy;

public class MergeSort {

    // Trả về một danh sách mới, không đổi thứ tự danh sách gốc.
    public static MyArrayList<Student> sort(
            MyArrayList<Student> students, SortBy sortBy) {
        MyArrayList<Student> result = new MyArrayList<>(students.size());

        for (int i = 0; i < students.size(); i++) {
            result.add(students.get(i));
        }

        sortInPlace(result, sortBy);
        return result;
    }

    // Sắp xếp trực tiếp danh sách truyền vào nếu cần.
    public static void sortInPlace(
            MyArrayList<Student> students, SortBy sortBy) {
        if (sortBy == null) {
            throw new IllegalArgumentException("Thiếu tiêu chí sắp xếp.");
        }

        // Chỉ cấp phát mảng phụ một lần cho toàn bộ quá trình đệ quy.
        Student[] temp = new Student[students.size()];
        mergeSort(students, temp, 0, students.size() - 1, sortBy);
    }

    // Chia danh sách thành hai nửa rồi sắp xếp từng nửa bằng đệ quy.
    private static void mergeSort(MyArrayList<Student> students, Student[] temp,
            int left, int right, SortBy sortBy) {
        if (left >= right) {
            return;
        }

        int middle = left + (right - left) / 2;

        mergeSort(students, temp, left, middle, sortBy);
        mergeSort(students, temp, middle + 1, right, sortBy);
        merge(students, temp, left, middle, right, sortBy);
    }

    // Trộn hai nửa đã sắp xếp thành một đoạn có thứ tự.
    private static void merge(MyArrayList<Student> students, Student[] temp,
            int left, int middle, int right, SortBy sortBy) {
        int leftIndex = left;
        int rightIndex = middle + 1;
        int writeIndex = left;

        while (leftIndex <= middle && rightIndex <= right) {
            Student first = students.get(leftIndex);
            Student second = students.get(rightIndex);

            // Khi bằng nhau, lấy phần tử bên trái trước để đảm bảo stable.
            if (StudentComparator.compare(first, second, sortBy) <= 0) {
                temp[writeIndex++] = first;
                leftIndex++;
            } else {
                temp[writeIndex++] = second;
                rightIndex++;
            }
        }

        // Sao chép các phần tử còn lại của hai nửa.
        while (leftIndex <= middle) {
            temp[writeIndex++] = students.get(leftIndex++);
        }
        while (rightIndex <= right) {
            temp[writeIndex++] = students.get(rightIndex++);
        }

        // Ghi đoạn đã trộn trở lại danh sách.
        for (int i = left; i <= right; i++) {
            students.set(i, temp[i]);
        }
    }
}
