package app;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import members.member1.MyArrayList;
import members.member1.MyHashTable;
import members.member2.AcademicWarning;
import members.member2.Ranking;
import members.member2.Statistics;
import members.member3.UndoManager;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.file.Files;
import java.nio.file.Path;
import static java.nio.charset.StandardCharsets.UTF_8;

public class Server {
    private final MyArrayList<Student> students = new MyArrayList<>();
    private final MyHashTable table = new MyHashTable();
    private final UndoManager history = new UndoManager();
    private static final int PAGE_SIZE = 20;

    public static HttpServer start(int port, String csv) throws IOException {
        Server app = new Server();
        int count = GradeCsv.loadFromCsv(csv, app.students, app.table);
        if (count == 0 || count != app.table.size()) {
            throw new IOException("CSV trống, không đọc được hoặc có MSSV trùng.");
        }
        HttpServer server = HttpServer.create(new InetSocketAddress("127.0.0.1", port), 0);
        server.createContext("/", app::handle);
        server.start();
        return server;
    }

    public static void main(String[] args) throws IOException {
        String csv = args.length == 0 ? "data/students_100k.csv" : args[0];
        start(8080, csv);
        System.out.println("http://127.0.0.1:8080/ | " + csv);
    }

    private void handle(HttpExchange exchange) throws IOException {
        try {
            String path = exchange.getRequestURI().getPath();
            String method = exchange.getRequestMethod();
            String origin = exchange.getRequestHeaders().getFirst("Origin");
            String host = "127.0.0.1:" + exchange.getLocalAddress().getPort();
            if (!host.equals(exchange.getRequestHeaders().getFirst("Host"))
                    || (origin != null && !origin.equals("http://" + host))) {
                error(exchange, 403, "Chỉ cho phép truy cập nội bộ.");
                return;
            }
            String expected = switch (path) {
                case "/api/grades" -> "PUT";
                case "/api/undo" -> "POST";
                default -> "GET";
            };
            if (!method.equals(expected)) {
                exchange.getResponseHeaders().set("Allow", expected);
                error(exchange, 405, "Sai phương thức HTTP.");
                return;
            }
            String query = exchange.getRequestURI().getRawQuery();
            switch (path) {
                case "/", "/index.html" -> file(exchange, "index.html", "text/html");
                case "/app.js" -> file(exchange, "app.js", "text/javascript");
                case "/api/search" -> studentResponse(exchange, table.get(param(query, "mssv")));
                case "/api/grades" -> update(exchange);
                case "/api/undo" -> {
                    Student restored = history.undo();
                    if (restored == null) error(exchange, 409, "Không còn thao tác để hoàn tác.");
                    else studentResponse(exchange, restored);
                }
                case "/api/students", "/api/ranking", "/api/warnings" -> page(exchange, path, query);
                case "/api/statistics" -> json(exchange, 200, statistics());
                default -> error(exchange, 404, "Không tìm thấy đường dẫn.");
            }
        } catch (IllegalArgumentException ex) {
            error(exchange, 400, "Kiểm tra MSSV, số trang và điểm từ 0 đến 10.");
        } finally {
            exchange.close();
        }
    }

    private static String param(String data, String key) {
        if (data != null) {
            for (String pair : data.split("&")) {
                if (pair.startsWith(key + "=")) {
                    return URLDecoder.decode(pair.substring(key.length() + 1), UTF_8).trim();
                }
            }
        }
        throw new IllegalArgumentException(key);
    }

    private void update(HttpExchange exchange) throws IOException {
        byte[] bytes = exchange.getRequestBody().readNBytes(1025);
        if (bytes.length > 1024) {
            error(exchange, 413, "Dữ liệu quá dài.");
            return;
        }
        String body = new String(bytes, UTF_8);
        Student student = table.get(param(body, "mssv"));
        if (student != null) {
            double toan = Double.parseDouble(param(body, "toan"));
            double ly = Double.parseDouble(param(body, "ly"));
            double hoa = Double.parseDouble(param(body, "hoa"));
            history.update(student, toan, ly, hoa);
        }
        studentResponse(exchange, student);
    }

    private void page(HttpExchange exchange, String path, String query) throws IOException {
        int page = query == null ? 1 : Integer.parseInt(param(query, "page"));
        if (page < 1 || page > 1 + (students.size() - 1) / PAGE_SIZE) {
            throw new IllegalArgumentException("page");
        }
        MyArrayList<Student> list = students;
        MyArrayList<Ranking.RankEntry> ranks = null;
        if (path.equals("/api/warnings")) list = AcademicWarning.filter(students);
        if (path.equals("/api/ranking")) ranks = Ranking.rank(students);
        int start = (page - 1) * PAGE_SIZE;
        StringBuilder rows = new StringBuilder();
        for (int i = start; i < list.size() && i < start + PAGE_SIZE; i++) {
            if (i > start) rows.append(',');
            if (ranks == null) rows.append(studentJson(list.get(i), 0));
            else rows.append(studentJson(ranks.get(i).getStudent(), ranks.get(i).getRank()));
        }
        json(exchange, 200, "{\"total\":" + list.size() + ",\"pageSize\":" + PAGE_SIZE
                + ",\"items\":[" + rows + "]}");
    }

    private String statistics() {
        MyArrayList<Statistics.ClassStats> groups = Statistics.summarizeAllClasses(students);
        StringBuilder result = new StringBuilder("[");
        for (int i = 0; i < groups.size(); i++) {
            Statistics.ClassStats group = groups.get(i);
            if (i > 0) result.append(',');
            result.append("{\"lop\":").append(quote(group.getClassName()))
                    .append(",\"total\":").append(group.getTotal())
                    .append(",\"gioi\":").append(group.getExcellent())
                    .append(",\"kha\":").append(group.getGood())
                    .append(",\"trungBinh\":").append(group.getAverage())
                    .append(",\"yeu\":").append(group.getWeak())
                    .append(",\"canhBao\":").append(group.getWarning()).append('}');
        }
        return result.append(']').toString();
    }

    private static String quote(String value) {
        String escaped = value.replace("\\", "\\\\").replace("\"", "\\\"");
        return "\"" + escaped.replaceAll("[\\x00-\\x1F]", " ") + "\"";
    }

    private static String studentJson(Student s, int rank) {
        String prefix = rank == 0 ? "" : "\"rank\":" + rank + ",";
        return "{" + prefix + "\"mssv\":" + quote(s.getMssv()) + ",\"hoTen\":" + quote(s.getHoTen())
                + ",\"lop\":" + quote(s.getLop()) + ",\"toan\":" + s.getDiemToan()
                + ",\"ly\":" + s.getDiemLy() + ",\"hoa\":" + s.getDiemHoa()
                + ",\"tb\":" + s.getDiemTB() + ",\"xepLoai\":" + quote(s.getXepLoai()) + "}";
    }

    private static void studentResponse(HttpExchange exchange, Student student) throws IOException {
        if (student == null) error(exchange, 404, "Không tìm thấy sinh viên.");
        else json(exchange, 200, studentJson(student, 0));
    }

    private static void file(HttpExchange exchange, String name, String type) throws IOException {
        Path path = Path.of("frontend", name);
        if (Files.isRegularFile(path)) send(exchange, 200, type, Files.readString(path));
        else error(exchange, 404, "Chưa có giao diện. Dùng /api/students để xem dữ liệu.");
    }

    private static void error(HttpExchange exchange, int status, String message) throws IOException {
        json(exchange, status, "{\"error\":" + quote(message) + "}");
    }

    private static void json(HttpExchange exchange, int status, String data) throws IOException {
        send(exchange, status, "application/json", data);
    }

    private static void send(HttpExchange exchange, int status, String type, String text) throws IOException {
        byte[] bytes = text.getBytes(UTF_8);
        exchange.getResponseHeaders().set("Content-Type", type + "; charset=utf-8");
        exchange.getResponseHeaders().set("Cache-Control", "no-store");
        exchange.sendResponseHeaders(status, bytes.length);
        exchange.getResponseBody().write(bytes);
    }
}
