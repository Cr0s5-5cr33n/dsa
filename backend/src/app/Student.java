package app;

public class Student {
    private String mssv;
    private String hoTen;
    private String lop;
    private double diemToan;
    private double diemLy;
    private double diemHoa;
    private double diemTB;
    private String xepLoai;

    public Student(String mssv, String hoTen, String lop, double diemToan, double diemLy, double diemHoa) {
        this.mssv = mssv.trim();
        this.hoTen = hoTen.trim();
        this.lop = lop.trim();
        this.diemToan = diemToan;
        this.diemLy = diemLy;
        this.diemHoa = diemHoa;
        capNhatDiemTBVaXepLoai();
    }

    public void capNhatDiemTBVaXepLoai() {
        this.diemTB = Math.round(((diemToan + diemLy + diemHoa) / 3.0) * 100.0) / 100.0;
        if (diemTB >= 8.0) {
            this.xepLoai = "Gioi";
        } else if (diemTB >= 6.5) {
            this.xepLoai = "Kha";
        } else if (diemTB >= 5.0) {
            this.xepLoai = "Trung binh";
        } else if (diemTB >= 4.0) {
            this.xepLoai = "Yeu";
        } else {
            this.xepLoai = "Canh bao hoc vu";
        }
    }

    // Getter & Setter
    public String getMssv() { return mssv; }
    public String getHoTen() { return hoTen; }
    public String getLop() { return lop; }
    public double getDiemToan() { return diemToan; }
    public double getDiemLy() { return diemLy; }
    public double getDiemHoa() { return diemHoa; }
    public double getDiemTB() { return diemTB; }
    public String getXepLoai() { return xepLoai; }

    public void setDiem(double toan, double ly, double hoa) {
        this.diemToan = toan;
        this.diemLy = ly;
        this.diemHoa = hoa;
        capNhatDiemTBVaXepLoai();
    }

    public String toCsvRow() {
        return mssv + "," + hoTen + "," + lop + "," + diemToan + "," + diemLy + "," + diemHoa + "," + diemTB + "," + xepLoai;
    }

    @Override
    public String toString() {
        return String.format("%-10s | %-20s | %-8s | %4.1f | %4.1f | %4.1f | %4.2f | %s",
                mssv, hoTen, lop, diemToan, diemLy, diemHoa, diemTB, xepLoai);
    }
}