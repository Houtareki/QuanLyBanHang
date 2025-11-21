package quanlybanhang;

import java.io.Serializable;

public class QLBanHang implements Serializable {
    private KhachHang khachHang;
    private MatHang matHang;
    private int soLuong;

    public QLBanHang(KhachHang khachHang, MatHang matHang, int soLuong) {
        this.khachHang = khachHang;
        this.matHang = matHang;
        this.soLuong = soLuong;
    }

    public KhachHang getKhachHang() {
        return khachHang;
    }

    public void setKhachHang(KhachHang khachHang) {
        this.khachHang = khachHang;
    }

    public MatHang getMatHang() {
        return matHang;
    }

    public void setMatHang(MatHang matHang) {
        this.matHang = matHang;
    }

    public int getSoLuong() {
        return soLuong;
    }

    public void setSoLuong(int soLuong) {
        this.soLuong = soLuong;
    }

    public double TinhTien(){
        return matHang.getGiaBan() * soLuong;
    }

    public Object[] toObject(){
        return new Object[]{
                khachHang.getMaKH(),
                khachHang.getHoTen(),
                matHang.getMaHang(),
                matHang.getTenHang(),
                soLuong
        };
    }
}
