package benchmark;

import app.GradeCsv;
import app.Student;
import members.member1.MyArrayList;
import members.member1.MyHashTable;

public class SearchBench {
    public static Student linear(MyArrayList<Student> list, String id) {
        for (int i = 0; i < list.size(); i++) {
            Student student = list.get(i);
            if (student.getMssv().equals(id)) return student;
        }
        return null;
    }

    public static Student binary(MyArrayList<Student> list, String id) {
        int left = 0;
        int right = list.size() - 1;
        while (left <= right) {
            int mid = left + (right - left) / 2;
            Student student = list.get(mid);
            int cmp = student.getMssv().compareTo(id);
            if (cmp == 0) return student;
            if (cmp < 0) left = mid + 1;
            else right = mid - 1;
        }
        return null;
    }

    private interface Search {
        Student find(String id);
    }

    private static void measure(String name, Search search, String[] ids, Student[] expected) {
        Student[] results = new Student[ids.length];
        long total = 0;
        int rounds = 5;
        for (int round = 0; round <= rounds; round++) {
            long start = System.nanoTime();
            for (int i = 0; i < ids.length; i++) {
                results[i] = search.find(ids[i]);
            }
            long elapsed = System.nanoTime() - start;
            if (round > 0) total += elapsed;
            for (int i = 0; i < ids.length; i++) {
                if (results[i] != expected[i]) throw new AssertionError(name + ": " + ids[i]);
            }
        }
        System.out.printf("%-16s %12.1f ns/lượt%n", name, (double) total / rounds / ids.length);
    }

    public static void main(String[] args) {
        MyArrayList<Student> list = new MyArrayList<>();
        MyHashTable table = new MyHashTable();
        GradeCsv.loadFromCsv("data/students_100k.csv", list, table);
        if (list.size() != 100_000 || table.size() != list.size()) {
            throw new IllegalStateException("Cần 100.000 MSSV khác nhau.");
        }
        for (int i = 1; i < list.size(); i++) {
            if (list.get(i - 1).getMssv().compareTo(list.get(i).getMssv()) >= 0) {
                throw new IllegalStateException("CSV phải tăng dần theo MSSV.");
            }
        }
        String[] ids = new String[1000];
        Student[] expected = new Student[ids.length];
        for (int i = 0; i < ids.length; i++) {
            if (i % 5 == 0) {
                ids[i] = "missing" + i;
            } else {
                int position = (i * 7919) % list.size();
                expected[i] = list.get(position);
                ids[i] = new String(expected[i].getMssv().toCharArray());
            }
        }
        System.out.println(list.size() + " SV | " + ids.length + " truy vấn/vòng | 20% không tồn tại");
        measure("Tuần tự", id -> linear(list, id), ids, expected);
        measure("Nhị phân", id -> binary(list, id), ids, expected);
        measure("Bảng băm", table::get, ids, expected);
    }
}
