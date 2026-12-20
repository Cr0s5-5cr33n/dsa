package members.member1;

import app.Student;

public class Demo {
    public static void main(String[] args) {
        MyHashTable table = new MyHashTable(8);

        table.put("23000001", new Student("23000001", "Nguyen Van An", "23110A", 8.5, 8.0, 9.0));
        table.put("23000002", new Student("23000002", "Tran Thi Binh", "23110B", 4.0, 3.5, 3.0));
        table.put("23000003", new Student("23000003", "Le Hoang Nam", "23162A", 7.0, 7.5, 6.5));

        System.out.println("So SV: " + table.size() + " | Dung luong bang bam: " + table.getCapacity() + " | So lan dung do: " + table.getCollisionCount());
        System.out.println("Ket qua tim 23000002:");
        System.out.println(table.get("23000002"));
    }
}