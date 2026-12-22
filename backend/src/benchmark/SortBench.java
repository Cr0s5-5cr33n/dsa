package benchmark;

import app.GradeCsv;
import app.Student;
import members.member1.MyArrayList;
import members.member1.MyHashTable;
import members.member2.MergeSort;
import members.member2.StudentComparator.SortBy;

public class SortBench {
    private static MyArrayList<Student> slice(MyArrayList<Student> source, int n) {
        MyArrayList<Student> sub = new MyArrayList<>(n);
        for (int i = 0; i < n; i++) sub.add(source.get(i));
        return sub;
    }

    private static double measure(MyArrayList<Student> source, SortBy sortBy) {
        long totalNs = 0;
        int rounds = 5;
        for (int round = 0; round <= rounds; round++) {
            long start = System.nanoTime();
            MergeSort.sort(source, sortBy);
            long elapsed = System.nanoTime() - start;
            if (round > 0) totalNs += elapsed;
        }
        return (totalNs / (double) rounds) / 1_000_000.0;
    }

    public static void main(String[] args) {
        MyArrayList<Student> all = new MyArrayList<>(100_000);
        GradeCsv.loadFromCsv("data/students_100k.csv", all, new MyHashTable(16));

        int[] sizes = {100, 1_000, 10_000, 100_000};
        System.out.printf("%-10s | %12s | %12s | %12s | %12s%n",
                "n (SV)", "AVERAGE_DESC", "NAME_ASC", "CLASS_ASC", "CLASS+AVG+N");
        System.out.println("--------------------------------------------------------------------");
        for (int n : sizes) {
            MyArrayList<Student> sub = slice(all, n);
            System.out.printf("%-10d | %9.2f ms | %9.2f ms | %9.2f ms | %9.2f ms%n",
                    n,
                    measure(sub, SortBy.AVERAGE_DESC),
                    measure(sub, SortBy.NAME_ASC),
                    measure(sub, SortBy.CLASS_ASC),
                    measure(sub, SortBy.CLASS_AVERAGE_NAME));
        }
    }
}