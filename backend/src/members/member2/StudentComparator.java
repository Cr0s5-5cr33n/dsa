package members.member2;

import app.Student;

public class StudentComparator {

    // Các tiêu chí mà người dùng có thể lựa chọn.
    public enum SortBy {
        AVERAGE_DESC,
        NAME_ASC,
        CLASS_ASC,
        CLASS_AVERAGE_NAME
    }

    // Kết quả âm: first đứng trước second.
    // Kết quả dương: first đứng sau second.
    // Kết quả 0: hai sinh viên bằng nhau theo tiêu chí hiện tại.
    public static int compare(Student first, Student second, SortBy sortBy) {
        switch (sortBy) {
            case AVERAGE_DESC:
                return Double.compare(second.getDiemTB(), first.getDiemTB());
            case NAME_ASC:
                return compareNames(first, second);
            case CLASS_ASC:
                return first.getLop().compareToIgnoreCase(second.getLop());
            case CLASS_AVERAGE_NAME:
                // Ưu tiên lớp, sau đó điểm giảm dần, cuối cùng tên tăng dần.
                int result = first.getLop().compareToIgnoreCase(second.getLop());
                if (result != 0) return result;

                result = Double.compare(second.getDiemTB(), first.getDiemTB());
                if (result != 0) return result;

                return compareNames(first, second);
            default:
                throw new IllegalArgumentException("Tiêu chí không hợp lệ.");
        }
    }

    private static int compareNames(Student first, Student second) {
        int result = getGivenName(first.getHoTen())
                .compareToIgnoreCase(getGivenName(second.getHoTen()));

        // Nếu cùng tên gọi thì so sánh toàn bộ họ tên.
        if (result == 0) {
            return first.getHoTen().compareToIgnoreCase(second.getHoTen());
        }
        return result;
    }

    private static String getGivenName(String fullName) {
        String name = fullName.trim();
        int lastSpace = name.lastIndexOf(' ');
        return name.substring(lastSpace + 1);
    }
}
