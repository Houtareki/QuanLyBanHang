package quanlybanhang;

import java.io.Serializable;

public class KhachHang implements Serializable {
    private int maKH;
    private String hoTen;
    private String diaChi;
    private String sdt;
    private static int id = 10000;

    public KhachHang() {}

    public KhachHang(int maKH, String hoTen, String diaChi, String sdt) {
        this.maKH = maKH;
        this.hoTen = hoTen;
        this.diaChi = diaChi;
        this.sdt = sdt;
    }

    public KhachHang(String hoTen, String diaChi, String sdt) {
        this.maKH = id++;
        this.hoTen = hoTen;
        this.diaChi = diaChi;
        this.sdt = sdt;
    }

    public static int getId() {
        return id;
    }

    public static void setId(int id) {
        KhachHang.id = id;
    }

    public int getMaKH() {
        return maKH;
    }

    public void setMaKH(int maKH) {
        this.maKH = maKH;
    }

    public String getSdt() {
        return sdt;
    }

    public String getDiaChi() {
        return diaChi;
    }

    public String getHoTen() {
        return hoTen;
    }

    public Object[] toObject() {
        return new Object[]{maKH, hoTen, sdt, diaChi};
    }

    @Override
    public String toString() {
        return maKH + ", " + hoTen + ", " + sdt + ", " + diaChi;
    }
}
