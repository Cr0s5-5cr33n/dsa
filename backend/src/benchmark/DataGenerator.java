package benchmark;

import app.Student;
import java.io.BufferedWriter;
import java.io.FileOutputStream;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.util.Random;

public class DataGenerator {
    private static final String[] HO = {"Nguyen", "Tran", "Le", "Pham", "Hoang", "Huynh", "Phan", "Vu", "Vo", "Dang", "Bui", "Do"};
    private static final String[] DEM = {"Van", "Thi", "Minh", "Hoang", "Gia", "Anh", "Duc", "Quoc", "Ngoc", "Thien"};
    private static final String[] TEN = {"An", "Binh", "Cuong", "Dung", "Giang", "Hai", "Huy", "Khanh", "Linh", "Long", "Nam", "Ngan", "Phuc", "Quan", "Thao", "Trang", "Vy", "Y"};
    private static final String[] LOP = {"23110A", "23110B", "23162A", "24110A", "25162A"};

    public static void generate(String filePath, int count, long seed) {
        Random rand = new Random(seed);
        try (BufferedWriter bw = new BufferedWriter(new OutputStreamWriter(new FileOutputStream(filePath), StandardCharsets.UTF_8))) {
            bw.write("MSSV,HoTen,Lop,DiemToan,DiemLy,DiemHoa,DiemTB,XepLoai");
            bw.newLine();

            for (int i = 1; i <= count; i++) {
                String mssv = String.format("23%06d", i);
                String hoTen = HO[rand.nextInt(HO.length)] + " " + DEM[rand.nextInt(DEM.length)] + " " + TEN[rand.nextInt(TEN.length)];
                String lop = LOP[rand.nextInt(LOP.length)];
                double toan = Math.round((1.5 + rand.nextDouble() * 8.5) * 10.0) / 10.0;
                double ly = Math.round((1.5 + rand.nextDouble() * 8.5) * 10.0) / 10.0;
                double hoa = Math.round((1.5 + rand.nextDouble() * 8.5) * 10.0) / 10.0;

                Student sv = new Student(mssv, hoTen, lop, toan, ly, hoa);
                bw.write(sv.toCsvRow());
                bw.newLine();
            }
            System.out.println("Da sinh thanh cong " + count + " sinh vien vao: " + filePath);
        } catch (Exception e) {
            System.err.println("Loi ghi file: " + e.getMessage());
        }
    }

    public static void main(String[] args) {
        generate("data/students_sample.csv", 100, 42L);
        generate("data/students_100k.csv", 100000, 2026L);
    }
}