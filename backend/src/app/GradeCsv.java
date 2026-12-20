package app;

import members.member1.MyArrayList;
import members.member1.MyHashTable;
import java.io.*;
import java.nio.charset.StandardCharsets;

public class GradeCsv {

    // Đọc file CSV vào cả MyArrayList và MyHashTable
    public static int loadFromCsv(String filePath, MyArrayList<Student> list, MyHashTable table) {
        int count = 0;
        try (BufferedReader br = new BufferedReader(
                new InputStreamReader(new FileInputStream(filePath), StandardCharsets.UTF_8))) {

            String line = br.readLine(); // Bỏ qua dòng tiêu đề (header)
            while ((line = br.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty()) continue;

                String[] parts = line.split(",");
                if (parts.length < 6) continue;

                String mssv = parts[0].trim();
                String hoTen = parts[1].trim();
                String lop = parts[2].trim();
                double toan = Double.parseDouble(parts[3].trim());
                double ly = Double.parseDouble(parts[4].trim());
                double hoa = Double.parseDouble(parts[5].trim());

                Student sv = new Student(mssv, hoTen, lop, toan, ly, hoa);
                list.add(sv);
                table.put(mssv, sv);
                count++;
            }
        } catch (IOException e) {
            System.err.println("Loi doc file CSV (" + filePath + "): " + e.getMessage());
        } catch (NumberFormatException e) {
            System.err.println("Loi dinh dang so trong file CSV: " + e.getMessage());
        }
        return count;
    }

    // Ghi toàn bộ danh sách từ MyArrayList ngược lại file CSV
    public static boolean saveToCsv(String filePath, MyArrayList<Student> list) {
        try (BufferedWriter bw = new BufferedWriter(
                new OutputStreamWriter(new FileOutputStream(filePath), StandardCharsets.UTF_8))) {

            bw.write("MSSV,HoTen,Lop,DiemToan,DiemLy,DiemHoa,DiemTB,XepLoai");
            bw.newLine();

            for (int i = 0; i < list.size(); i++) {
                bw.write(list.get(i).toCsvRow());
                bw.newLine();
            }
            return true;
        } catch (IOException e) {
            System.err.println("Loi ghi file CSV (" + filePath + "): " + e.getMessage());
            return false;
        }
    }
}