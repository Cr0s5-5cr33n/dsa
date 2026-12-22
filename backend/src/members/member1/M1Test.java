package members.member1;

import app.GradeCsv;
import app.Student;

public class M1Test {
    private static int passed = 0;
    private static int failed = 0;

    private static void check(boolean condition, String testName) {
        if (condition) {
            System.out.println("[PASS] " + testName);
            passed++;
        } else {
            System.err.println("[FAIL] " + testName);
            failed++;
        }
    }

    public static void main(String[] args) {
        System.out.println("=== BAT DAU KIEM THU MODULE MEMBER 1 ===");

        // Test 1: MyArrayList tự động mở rộng kích thước
        MyArrayList<Integer> arr = new MyArrayList<>(2);
        for (int i = 0; i < 100; i++) arr.add(i);
        check(arr.size() == 100 && arr.get(99) == 99, "MyArrayList tu dong resize dung");

        // Test 2: Thêm, tìm, cập nhật, xóa trên MyHashTable
        MyHashTable table = new MyHashTable(8);
        table.put("23000001", new Student("23000001", "Nguyen Van A", "23110A", 8, 8, 8));
        table.put("23000002", new Student("23000002", "Tran Thi B", "23110B", 5, 5, 5));
        check(table.get("23000001") != null && table.get("23000001").getHoTen().equals("Nguyen Van A"),
                "Them va tim SV theo MSSV");

        // Cập nhật đè lên MSSV đã tồn tại
        table.put("23000001", new Student("23000001", "Nguyen Van A", "23110A", 9, 9, 9));
        check(table.size() == 2 && table.get("23000001").getDiemTB() == 9.0,
                "Cap nhat SV khong lam tang size");

        // Xóa SV
        check(table.remove("23000002") && table.get("23000002") == null && table.size() == 1,
                "Xoa SV khoi MyHashTable");

        // Test 3: Đọc file mẫu students_sample.csv (100 dòng)
        MyArrayList<Student> sampleList = new MyArrayList<>();
        MyHashTable sampleTable = new MyHashTable(16);
        int loadedSample = GradeCsv.loadFromCsv("data/students_sample.csv", sampleList, sampleTable);
        check(loadedSample == 100 && sampleList.size() == 100 && sampleTable.size() == 100,
                "Doc dung 100 SV tu data/students_sample.csv");

        // Test 4: Chịu tải 100.000 sinh viên từ students_100k.csv
        MyArrayList<Student> bigList = new MyArrayList<>(100000);
        MyHashTable bigTable = new MyHashTable(16);
        long start = System.nanoTime();
        int loadedBig = GradeCsv.loadFromCsv("data/students_100k.csv", bigList, bigTable);
        long elapsedMs = (System.nanoTime() - start) / 1_000_000;

        Student target = bigTable.get("23099999");
        check(loadedBig == 100000 && target != null,
                "Nap 100.000 SV va tra cuu chinh xac (" + elapsedMs + " ms, dung luong bang bam: "
                        + bigTable.getCapacity() + ", dung do: " + bigTable.getCollisionCount() + ")");

        // Test 5: Kiểm thử va chạm thực tế bằng 2 key có cùng mã hash (Aa và BB có cùng hash = 2112)
        MyHashTable collisionTable = new MyHashTable(16);
        collisionTable.put("Aa", new Student("Aa", "SV Va Cham 1", "23110A", 8, 8, 8));
        collisionTable.put("BB", new Student("BB", "SV Va Cham 2", "23110A", 9, 9, 9));
        check(collisionTable.getCollisionCount() >= 1
                        && collisionTable.get("Aa") != null
                        && collisionTable.get("BB") != null,
                "Xu ly va cham (Separate Chaining) giua 'Aa' va 'BB' thanh cong");

        // Test 6: Tìm và xóa MSSV không tồn tại
        check(table.get("99999999") == null, "Tim MSSV khong ton tai tra ve null");
        check(!table.remove("99999999"), "Xoa MSSV khong ton tai tra ve false");

        System.out.println("=== KET QUA: " + passed + " PASS / " + failed + " FAIL ===");
    }
}