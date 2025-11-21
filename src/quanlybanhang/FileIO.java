package quanlybanhang;

import java.util.*;
import java.io.*;

public class FileIO {

    public static void ghiMatHang(String fileName, ArrayList<MatHang> matHang) throws Exception{
        try (ObjectOutputStream  ois = new ObjectOutputStream (new FileOutputStream(fileName))) {
            ois.writeObject(matHang);
        }
    }

    public static ArrayList<MatHang> docMatHang(String fileName) throws Exception{
        ArrayList<MatHang> matHang = new ArrayList<>();
        File file = new File(fileName);
        if (!file.exists()){
            return matHang;
        }

        try (ObjectInputStream ois = new ObjectInputStream (new FileInputStream(fileName))) {
            matHang = (ArrayList<MatHang>) ois.readObject();

            int id = 1000;
            for (MatHang matHang1 : matHang) {
                if (matHang1.getMaHang() > id){
                    id = matHang1.getMaHang();
                }
            }
            MatHang.setId(id + 1);
        }
        catch (Exception e){
            System.err.println(e.getMessage());
        }
        return matHang;
    }

    public static void ghiKhachHang(String fileName, ArrayList<KhachHang> khachHangs) throws Exception{
        try (ObjectOutputStream  ois = new ObjectOutputStream (new FileOutputStream(fileName))) {
            ois.writeObject(khachHangs);
        }
    }

    public static ArrayList<KhachHang> docKhachHang(String fileName) throws Exception{
        ArrayList<KhachHang> khachHangs = new ArrayList<>();
        File file = new File(fileName);
        if (!file.exists()){
            return khachHangs;
        }

        try (ObjectInputStream ois = new ObjectInputStream (new FileInputStream(fileName))) {
            khachHangs = (ArrayList<KhachHang>) ois.readObject();

            int id = 10000;
            for (KhachHang khachHang : khachHangs) {
                if (khachHang.getMaKH() > id){
                    id = khachHang.getMaKH();
                }
            }
            KhachHang.setId(id + 1);
        }
        catch (Exception e){
            System.err.println(e.getMessage());
        }
        return khachHangs;
    }

    public static void ghiQLBanHang(String fileName, ArrayList<QLBanHang> qlBanHangs) throws Exception{
        try (ObjectOutputStream ois = new ObjectOutputStream (new FileOutputStream(fileName))) {
            ois.writeObject(qlBanHangs);
        }
    }

    public static ArrayList<QLBanHang> docQLBanHang(String fileName) throws Exception{
        ArrayList<QLBanHang> qlBanHangs = new ArrayList<>();
        File file = new File(fileName);
        if (!file.exists()){
            return qlBanHangs;
        }

        try (ObjectInputStream ois = new ObjectInputStream (new FileInputStream(fileName))) {
            qlBanHangs = (ArrayList<QLBanHang>) ois.readObject();
        }
        catch (Exception e){
            System.err.println(e.getMessage());
        }
        return qlBanHangs;
    }

}
