package quanlybanhang;

import java.io.Serializable;

public class MatHang implements Serializable {
    private int maHang;
    private String tenHang;
    private String nhomHang;
    private double giaBan;
    private static int id = 1000;

    public MatHang() {}

    public MatHang(int maMatHang, String tenMatHang, String nhomHang, double giaBan) {
        this.maHang = maMatHang;
        this.tenHang = tenMatHang;
        this.nhomHang = nhomHang;
        this.giaBan = giaBan;
    }

    public MatHang(String tenMatHang, String nhomHang, double giaBan) {
        this.maHang = id++;
        this.tenHang = tenMatHang;
        this.nhomHang = nhomHang;
        this.giaBan = giaBan;
    }


    public int getMaHang() {
        return maHang;
    }

    public void setMaHang(int maHang) {
        this.maHang = maHang;
    }

    public String getTenHang() {
        return tenHang;
    }

    public String getNhomHang() {
        return nhomHang;
    }

    public double getGiaBan() {
        return giaBan;
    }

    public static int getId() {
        return id;
    }

    public static void setId(int id) {
        MatHang.id = id;
    }

    public Object[] toObject() {
        return new Object[]{maHang, tenHang, nhomHang, giaBan};
    }

    @Override
    public String toString() {
        return maHang + " " + tenHang + " " + nhomHang + " " + giaBan;
    }
}
