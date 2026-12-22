package members.member3;

import app.Student;

public class UndoManager {
    private record Change(Student student, double toan, double ly, double hoa) {}

    private final MyStack<Change> history = new MyStack<>();

    private boolean valid(double score) {
        return score >= 0 && score <= 10;
    }

    public void update(Student student, double toan, double ly, double hoa) {
        if (!valid(toan) || !valid(ly) || !valid(hoa)) {
            throw new IllegalArgumentException("Điểm phải từ 0 đến 10.");
        }
        double oldToan = student.getDiemToan();
        double oldLy = student.getDiemLy();
        double oldHoa = student.getDiemHoa();
        if (toan == oldToan && ly == oldLy && hoa == oldHoa) return;

        history.push(new Change(student, oldToan, oldLy, oldHoa));
        student.setDiem(toan, ly, hoa);
    }

    public Student undo() {
        Change last = history.pop();
        if (last == null) return null;
        last.student().setDiem(last.toan(), last.ly(), last.hoa());
        return last.student();
    }
}
