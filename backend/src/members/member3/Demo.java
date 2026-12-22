package members.member3;

import app.Student;

public class Demo {
    public static void main(String[] args) {
        Student student = new Student("01", "An", "A", 8, 7, 9);
        UndoManager history = new UndoManager();
        System.out.println("Ban đầu: " + student);
        history.update(student, 6, 7, 9);
        System.out.println("Lần 1:   " + student);
        history.update(student, 4, 7, 9);
        System.out.println("Lần 2:   " + student);
        System.out.println("Undo:    " + history.undo());
        System.out.println("Undo:    " + history.undo());
    }
}
