package members.member3;

import app.Student;
import app.Server;
import com.sun.net.httpserver.HttpServer;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import benchmark.SearchBench;
import members.member1.MyArrayList;
import members.member1.MyHashTable;

public class M3Test {
    private static void check(boolean ok, String message) {
        if (!ok) throw new AssertionError(message);
    }

    private static void stackTest() {
        MyStack<Integer> stack = new MyStack<>();
        check(stack.isEmpty(), "Stack mới");
        for (int i = 0; i < 100; i++) stack.push(i);
        check(stack.peek() == 99 && stack.size() == 100, "peek không xóa");
        for (int i = 99; i >= 0; i--) check(stack.pop() == i, "LIFO");
        check(stack.isEmpty() && stack.pop() == null && stack.peek() == null, "Stack rỗng");
    }

    private static void undoTest() {
        Student a = new Student("01", "An", "A", 7, 8, 9);
        Student b = new Student("02", "Bình", "A", 5, 5, 5);
        UndoManager history = new UndoManager();
        history.update(a, 1, 2, 3);
        check(a.getDiemTB() == 2, "Sửa điểm");
        history.update(b, 8, 8, 8);
        history.update(b, 8, 8, 8);
        for (double invalid : new double[]{-1, 11, Double.NaN, Double.POSITIVE_INFINITY}) {
            try {
                history.update(a, 2, invalid, 6);
                throw new AssertionError("Chấp nhận điểm sai");
            } catch (IllegalArgumentException expected) {
                check(a.getDiemLy() == 2, "Không sửa điểm khi lỗi");
            }
        }
        check(history.undo() == b && b.getDiemTB() == 5, "Undo B");
        check(history.undo() == a && a.getDiemToan() == 7 && a.getDiemLy() == 8
                && a.getDiemHoa() == 9 && a.getDiemTB() == 8 && a.getXepLoai().equals("Gioi"), "Undo A");
        check(history.undo() == null, "Hết lịch sử");
    }

    private static void searchTest() {
        MyArrayList<Student> list = new MyArrayList<>();
        MyHashTable table = new MyHashTable();
        check(SearchBench.binary(list, "01") == null, "Danh sách rỗng");
        for (String id : new String[]{"01", "03", "05"}) {
            Student student = new Student(id, "An", "A", 5, 6, 7);
            list.add(student);
            table.put(id, student);
        }
        for (String id : new String[]{"00", "01", "02", "03", "05", "06"}) {
            check(SearchBench.linear(list, id) == table.get(id), "Tuần tự: " + id);
            check(SearchBench.binary(list, id) == table.get(id), "Nhị phân: " + id);
        }
    }

    private static final HttpClient client = HttpClient.newHttpClient();

    private static String request(String url, String method, String body, int status) throws Exception {
        HttpRequest request = HttpRequest.newBuilder(URI.create(url))
                .header("Content-Type", "application/x-www-form-urlencoded")
                .method(method, HttpRequest.BodyPublishers.ofString(body)).build();
        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
        check(response.statusCode() == status, url + " : " + response.body());
        return response.body();
    }

    private static void apiTest() throws Exception {
        HttpServer server = Server.start(0, "data/students_sample.csv");
        String api = "http://127.0.0.1:" + server.getAddress().getPort() + "/api/";
        try {
            String search = api + "search?mssv=23000001";
            String before = request(search, "GET", "", 200);
            check(before.contains("Le Hoang An"), "Tìm MSSV");
            request(api + "search?mssv=000", "GET", "", 404);
            request(api + "grades", "PUT", "mssv=23000001&toan=12&ly=1&hoa=2", 400);
            request(api + "undo", "POST", "", 409);
            request(api + "grades", "PUT", "mssv=23000001&toan=1&ly=2&hoa=3", 200);
            check(request(search, "GET", "", 200).contains("\"tb\":2.0"), "Sửa qua API");
            check(request(api + "warnings", "GET", "", 200).contains("23000001"), "Cảnh báo");
            check(request(api + "undo", "POST", "", 200).equals(before), "Undo qua API");
            check(request(search, "GET", "", 200).equals(before), "Tra lại điểm cũ");
            check(request(api + "students", "GET", "", 200).contains("23000001"), "Danh sách");
            check(request(api + "ranking", "GET", "", 200).contains("\"rank\":1,"), "Hạng");
            check(request(api + "statistics", "GET", "", 200).contains("25162A"), "Thống kê");
            request(api + "undo", "GET", "", 405);
            request(api + "students?page=0", "GET", "", 400);
        } finally {
            server.stop(0);
        }
    }

    public static void main(String[] args) throws Exception {
        stackTest();
        undoTest();
        searchTest();
        apiTest();
        System.out.println("M3Test: PASS");
    }
}