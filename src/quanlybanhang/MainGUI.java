package quanlybanhang;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.text.NumberFormat;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

public class MainGUI extends JFrame {
    private ArrayList<MatHang> dsMatHang;
    private ArrayList<KhachHang> dsKhachHang;
    private ArrayList<QLBanHang> dsQLBanHang;

    private final NumberFormat currencyFormat;

    public MainGUI() throws Exception {
        currencyFormat = NumberFormat.getInstance(Locale.of("vi", "VN"));

        setTitle("HỆ THỐNG QUẢN LÝ BÁN HÀNG SIÊU THỊ");
        setSize(1200, 750);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        // Load dữ liệu
        khoiTaoDuLieu();

        // Tạo UI
        taoGiaoDien();

        setVisible(true);
    }

    private void khoiTaoDuLieu() throws Exception {
        dsMatHang = FileIO.docMatHang("MH.TXT");
        dsKhachHang = FileIO.docKhachHang("KH.TXT");
        dsQLBanHang = FileIO.docQLBanHang("QLBH.TXT");
    }

    private void taoGiaoDien() {
        JTabbedPane tabbedPane = new JTabbedPane();

        tabbedPane.addTab("📦 Quản lý Mặt hàng", taoTabMatHang());
        tabbedPane.addTab("👥 Quản lý Khách hàng", taoTabKhachHang());
        tabbedPane.addTab("🛒 Quản lý Bán hàng", taoTabBanHang());
        tabbedPane.addTab("📄 Hóa đơn", taoTabHoaDon());

        add(tabbedPane);
    }

    // ==================== TAB MẶT HÀNG ====================
    private JPanel taoTabMatHang() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        // Form nhập
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(Color.BLUE, 2),
                "THÊM MẶT HÀNG MỚI"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JTextField txtTenMH = new JTextField(25);
        String[] nhomHang = {"Hàng thời trang", "Hàng tiêu dùng", "Hàng điện máy", "Hàng gia dụng"};
        JComboBox<String> cboNhomHang = new JComboBox<>(nhomHang);
        JTextField txtGiaBan = new JTextField(25);

        gbc.gridx = 0; gbc.gridy = 0;
        formPanel.add(new JLabel("Tên mặt hàng:"), gbc);
        gbc.gridx = 1;
        formPanel.add(txtTenMH, gbc);

        gbc.gridx = 0; gbc.gridy = 1;
        formPanel.add(new JLabel("Nhóm hàng:"), gbc);
        gbc.gridx = 1;
        formPanel.add(cboNhomHang, gbc);

        gbc.gridx = 0; gbc.gridy = 2;
        formPanel.add(new JLabel("Giá bán (VNĐ):"), gbc);
        gbc.gridx = 1;
        formPanel.add(txtGiaBan, gbc);

        JButton btnThem = new JButton("➕ Thêm");
        JButton btnHienThi = new JButton("📋 Hiển thị DS");
        JButton btnXoa = new JButton("🗑 Xóa trắng");

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        btnPanel.add(btnThem);
        btnPanel.add(btnHienThi);
        btnPanel.add(btnXoa);

        gbc.gridx = 0; gbc.gridy = 3; gbc.gridwidth = 2;
        formPanel.add(btnPanel, gbc);

        // Bảng hiển thị
        String[] columns = {"Mã MH", "Tên mặt hàng", "Nhóm hàng", "Giá bán (VNĐ)"};
        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        JTable table = new JTable(model);
        table.setRowHeight(25);
        table.getTableHeader().setFont(new Font("Arial", Font.BOLD, 13));
        JScrollPane scrollPane = new JScrollPane(table);

        // Sự kiện nút Thêm
        btnThem.addActionListener(e -> {
            try {
                String ten = txtTenMH.getText().trim();
                if (ten.isEmpty()) {
                    throw new IllegalArgumentException("Tên mặt hàng không được để trống!");
                }

                String nhom = Objects.requireNonNull(cboNhomHang.getSelectedItem()).toString();

                String giaStr = txtGiaBan.getText().trim();
                if (giaStr.isEmpty()) {
                    throw new IllegalArgumentException("Giá bán không được để trống!");
                }

                double gia = Double.parseDouble(giaStr.replace(",", ""));
                if (gia <= 0) {
                    throw new IllegalArgumentException("Giá bán phải lớn hơn 0!");
                }

                MatHang mh = new MatHang(ten, nhom, gia);
                dsMatHang.add(mh);
                FileIO.ghiMatHang("MH.TXT", dsMatHang);

                JOptionPane.showMessageDialog(this,
                        "✅ Thêm mặt hàng thành công!\nMã MH: " + mh.getMaHang(),
                        "Thành công", JOptionPane.INFORMATION_MESSAGE);

                txtTenMH.setText("");
                txtGiaBan.setText("");
                cboNhomHang.setSelectedIndex(0);
                txtTenMH.requestFocus();

            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this,
                        "❌ Giá bán phải là số hợp lệ!",
                        "Lỗi nhập liệu", JOptionPane.ERROR_MESSAGE);
            } catch (IllegalArgumentException ex) {
                JOptionPane.showMessageDialog(this, "❌ " + ex.getMessage(),
                        "Lỗi", JOptionPane.ERROR_MESSAGE);
            } catch (IOException ex) {
                JOptionPane.showMessageDialog(this,
                        "❌ Lỗi ghi file: " + ex.getMessage(),
                        "Lỗi", JOptionPane.ERROR_MESSAGE);
            } catch (Exception ex) {
                throw new RuntimeException(ex);
            }
        });

        // Sự kiện nút Hiển thị
        btnHienThi.addActionListener(e -> {
            model.setRowCount(0);
            for (MatHang mh : dsMatHang) {
                model.addRow(new Object[]{
                        mh.getMaHang(),
                        mh.getTenHang(),
                        mh.getNhomHang(),
                        currencyFormat.format(mh.getGiaBan())
                });
            }
        });

        // Sự kiện nút Xóa trắng
        btnXoa.addActionListener(e -> {
            txtTenMH.setText("");
            txtGiaBan.setText("");
            cboNhomHang.setSelectedIndex(0);
        });

        panel.add(formPanel, BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
    }

    // ==================== TAB KHÁCH HÀNG ====================
    private JPanel taoTabKhachHang() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        // Form nhập
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(Color.GREEN.darker(), 2),
                "THÊM KHÁCH HÀNG MỚI"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JTextField txtHoTen = new JTextField(25);
        JTextField txtDiaChi = new JTextField(25);
        JTextField txtSDT = new JTextField(25);

        gbc.gridx = 0; gbc.gridy = 0;
        formPanel.add(new JLabel("Họ tên:"), gbc);
        gbc.gridx = 1;
        formPanel.add(txtHoTen, gbc);

        gbc.gridx = 0; gbc.gridy = 1;
        formPanel.add(new JLabel("Địa chỉ:"), gbc);
        gbc.gridx = 1;
        formPanel.add(txtDiaChi, gbc);

        gbc.gridx = 0; gbc.gridy = 2;
        formPanel.add(new JLabel("Số điện thoại:"), gbc);
        gbc.gridx = 1;
        formPanel.add(txtSDT, gbc);

        JButton btnThem = new JButton("➕ Thêm");
        JButton btnHienThi = new JButton("📋 Hiển thị DS");
        JButton btnXoa = new JButton("🗑 Xóa trắng");

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        btnPanel.add(btnThem);
        btnPanel.add(btnHienThi);
        btnPanel.add(btnXoa);

        gbc.gridx = 0; gbc.gridy = 3; gbc.gridwidth = 2;
        formPanel.add(btnPanel, gbc);

        // Bảng
        String[] columns = {"Mã KH", "Họ tên", "Địa chỉ", "Số điện thoại"};
        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        JTable table = new JTable(model);
        table.setRowHeight(25);
        table.getTableHeader().setFont(new Font("Arial", Font.BOLD, 13));
        JScrollPane scrollPane = new JScrollPane(table);

        // Sự kiện Thêm
        btnThem.addActionListener(e -> {
            try {
                KhachHang kh = getKhachHang(txtHoTen, txtDiaChi, txtSDT);
                dsKhachHang.add(kh);
                FileIO.ghiKhachHang("KH.TXT", dsKhachHang);

                JOptionPane.showMessageDialog(this,
                        "✅ Thêm khách hàng thành công!\nMã KH: " + kh.getMaKH(),
                        "Thành công", JOptionPane.INFORMATION_MESSAGE);

                txtHoTen.setText("");
                txtDiaChi.setText("");
                txtSDT.setText("");
                txtHoTen.requestFocus();

            } catch (IllegalArgumentException ex) {
                JOptionPane.showMessageDialog(this, "❌ " + ex.getMessage(),
                        "Lỗi", JOptionPane.ERROR_MESSAGE);
            } catch (IOException ex) {
                JOptionPane.showMessageDialog(this,
                        "❌ Lỗi ghi file: " + ex.getMessage(),
                        "Lỗi", JOptionPane.ERROR_MESSAGE);
            } catch (Exception ex) {
                throw new RuntimeException(ex);
            }
        });

        // Sự kiện Hiển thị
        btnHienThi.addActionListener(e -> {
            model.setRowCount(0);
            for (KhachHang kh : dsKhachHang) {
                model.addRow(kh.toObject());
            }
        });

        // Sự kiện Xóa trắng
        btnXoa.addActionListener(e -> {
            txtHoTen.setText("");
            txtDiaChi.setText("");
            txtSDT.setText("");
        });

        panel.add(formPanel, BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
    }

    private static KhachHang getKhachHang(JTextField txtHoTen, JTextField txtDiaChi, JTextField txtSDT) {
        String hoTen = txtHoTen.getText().trim();
        if (hoTen.isEmpty()) {
            throw new IllegalArgumentException("Họ tên không được để trống!");
        }

        String diaChi = txtDiaChi.getText().trim();
        if (diaChi.isEmpty()) {
            throw new IllegalArgumentException("Địa chỉ không được để trống!");
        }

        String sdt = txtSDT.getText().trim();
        if (sdt.isEmpty()) {
            throw new IllegalArgumentException("Số điện thoại không được để trống!");
        }

        if (!sdt.matches("\\d{10,11}")) {
            throw new IllegalArgumentException("Số điện thoại phải có 10-11 chữ số!");
        }

        return new KhachHang(hoTen, diaChi, sdt);
    }

    // ==================== TAB BÁN HÀNG ====================
    private JPanel taoTabBanHang() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        // Form
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(Color.ORANGE.darker(), 2),
                "LẬP DANH SÁCH MUA HÀNG"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JComboBox<KhachHang> cboKH = new JComboBox<>();
        JComboBox<MatHang> cboMH = new JComboBox<>();
        JTextField txtSoLuong = new JTextField(15);

        // Load dữ liệu vào combo
        for (KhachHang kh : dsKhachHang) {
            cboKH.addItem(kh);
        }
        for (MatHang mh : dsMatHang) {
            cboMH.addItem(mh);
        }

        gbc.gridx = 0; gbc.gridy = 0;
        formPanel.add(new JLabel("Khách hàng:"), gbc);
        gbc.gridx = 1; gbc.gridwidth = 2;
        formPanel.add(cboKH, gbc);

        gbc.gridx = 0; gbc.gridy = 1; gbc.gridwidth = 1;
        formPanel.add(new JLabel("Mặt hàng:"), gbc);
        gbc.gridx = 1; gbc.gridwidth = 2;
        formPanel.add(cboMH, gbc);

        gbc.gridx = 0; gbc.gridy = 2; gbc.gridwidth = 1;
        formPanel.add(new JLabel("Số lượng:"), gbc);
        gbc.gridx = 1; gbc.gridwidth = 2;
        formPanel.add(txtSoLuong, gbc);

        JButton btnThem = new JButton("➕ Thêm");
        JButton btnHienThi = new JButton("📋 Hiển thị");
        JButton btnSXTheoKH = new JButton("🔄 Sắp xếp theo KH");
        JButton btnSXTheoMH = new JButton("🔄 Sắp xếp theo MH");

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 5));
        btnPanel.add(btnThem);
        btnPanel.add(btnHienThi);
        btnPanel.add(btnSXTheoKH);
        btnPanel.add(btnSXTheoMH);

        gbc.gridx = 0; gbc.gridy = 3; gbc.gridwidth = 3;
        formPanel.add(btnPanel, gbc);

        // Bảng
        String[] columns = {"Mã KH", "Tên KH", "Mã MH", "Tên MH", "SL", "Thành tiền (VNĐ)"};
        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        JTable table = new JTable(model);
        table.setRowHeight(25);
        table.getTableHeader().setFont(new Font("Arial", Font.BOLD, 13));
        JScrollPane scrollPane = new JScrollPane(table);

        // Sự kiện Thêm
        btnThem.addActionListener(e -> {
            try {
                if (cboKH.getSelectedItem() == null) {
                    throw new IllegalArgumentException("Vui lòng chọn khách hàng!");
                }
                if (cboMH.getSelectedItem() == null) {
                    throw new IllegalArgumentException("Vui lòng chọn mặt hàng!");
                }

                KhachHang kh = (KhachHang) cboKH.getSelectedItem();
                MatHang mh = (MatHang) cboMH.getSelectedItem();

                String slStr = txtSoLuong.getText().trim();
                if (slStr.isEmpty()) {
                    throw new IllegalArgumentException("Số lượng không được để trống!");
                }

                int sl = Integer.parseInt(slStr);
                if (sl <= 0) {
                    throw new IllegalArgumentException("Số lượng phải lớn hơn 0!");
                }

                // Kiểm tra trùng
                for (QLBanHang ql : dsQLBanHang) {
                    if (ql.getKhachHang().getMaKH() == kh.getMaKH() &&
                            ql.getMatHang().getMaHang() == mh.getMaHang()) {
                        throw new IllegalArgumentException(
                                "Khách hàng này đã mua mặt hàng này!\nKhông thể thêm trùng.");
                    }
                }

                // Kiểm tra giới hạn 10 mặt hàng
                long count = dsQLBanHang.stream()
                        .filter(ql -> ql.getKhachHang().getMaKH() == kh.getMaKH())
                        .count();
                if (count >= 10) {
                    throw new IllegalArgumentException(
                            "Khách hàng này đã mua đủ 10 loại mặt hàng!\nKhông thể thêm nữa.");
                }

                QLBanHang ql = new QLBanHang(kh, mh, sl);
                dsQLBanHang.add(ql);
                FileIO.ghiQLBanHang("QLBH.TXT", dsQLBanHang);

                JOptionPane.showMessageDialog(this,
                        "✅ Thêm vào danh sách mua hàng thành công!",
                        "Thành công", JOptionPane.INFORMATION_MESSAGE);

                txtSoLuong.setText("");
                txtSoLuong.requestFocus();

            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this,
                        "❌ Số lượng phải là số nguyên!",
                        "Lỗi", JOptionPane.ERROR_MESSAGE);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "❌ " + ex.getMessage(),
                        "Lỗi", JOptionPane.ERROR_MESSAGE);
            }
        });

        // Sự kiện Hiển thị
        btnHienThi.addActionListener(e -> hienThiDSBanHang(model, dsQLBanHang));

        // Sắp xếp theo tên KH
        btnSXTheoKH.addActionListener(e -> {
            dsQLBanHang.sort((a, b) ->
                    a.getKhachHang().getHoTen().compareToIgnoreCase(b.getKhachHang().getHoTen()));
            try {
                FileIO.ghiQLBanHang("QLBH.TXT", dsQLBanHang);
                hienThiDSBanHang(model, dsQLBanHang);
                JOptionPane.showMessageDialog(this,
                        "✅ Đã sắp xếp theo tên khách hàng!");
            } catch (IOException ex) {
                JOptionPane.showMessageDialog(this,
                        "❌ Lỗi: " + ex.getMessage());
            } catch (Exception ex) {
                throw new RuntimeException(ex);
            }
        });

        // Sắp xếp theo tên MH
        btnSXTheoMH.addActionListener(e -> {
            dsQLBanHang.sort((a, b) ->
                    a.getMatHang().getTenHang().compareToIgnoreCase(b.getMatHang().getTenHang()));
            try {
                FileIO.ghiQLBanHang("QLBH.TXT", dsQLBanHang);
                hienThiDSBanHang(model, dsQLBanHang);
                JOptionPane.showMessageDialog(this,
                        "✅ Đã sắp xếp theo tên mặt hàng!");
            } catch (IOException ex) {
                JOptionPane.showMessageDialog(this,
                        "❌ Lỗi: " + ex.getMessage());
            } catch (Exception ex) {
                throw new RuntimeException(ex);
            }
        });

        panel.add(formPanel, BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
    }

    private void hienThiDSBanHang(DefaultTableModel model, ArrayList<QLBanHang> list) {
        model.setRowCount(0);
        for (QLBanHang ql : list) {
            Object[] row = ql.toObject();
            row[5] = currencyFormat.format(row[5]);
            model.addRow(row);
        }
    }

    // ==================== TAB HÓA ĐƠN ====================
    private JPanel taoTabHoaDon() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        // Panel top
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        topPanel.setBorder(BorderFactory.createTitledBorder("Chọn khách hàng"));

        topPanel.add(new JLabel("Khách hàng:"));
        JComboBox<KhachHang> cboKH = new JComboBox<>();
        for (KhachHang kh : dsKhachHang) {
            cboKH.addItem(kh);
        }
        topPanel.add(cboKH);

        JButton btnXemHD = new JButton("👁 Xem hóa đơn");
        JButton btnInHD = new JButton("🖨 In hóa đơn");
        JButton btnLuuFile = new JButton("💾 Lưu file TXT");

        topPanel.add(btnXemHD);
        topPanel.add(btnInHD);
        topPanel.add(btnLuuFile);

        // Text area
        JTextArea txtHoaDon = new JTextArea();
        txtHoaDon.setEditable(false);
        txtHoaDon.setFont(new Font("Courier New", Font.PLAIN, 13));
        JScrollPane scrollPane = new JScrollPane(txtHoaDon);

        // Sự kiện Xem hóa đơn
        btnXemHD.addActionListener(e -> {
            if (cboKH.getSelectedItem() == null) {
                JOptionPane.showMessageDialog(this,
                        "❌ Vui lòng chọn khách hàng!");
                return;
            }

            KhachHang kh = (KhachHang) cboKH.getSelectedItem();
            String hoaDon = taoHoaDon(kh);
            txtHoaDon.setText(hoaDon);
        });

        // Sự kiện In hóa đơn (hiển thị dialog)
        btnInHD.addActionListener(e -> {
            if (txtHoaDon.getText().isEmpty()) {
                JOptionPane.showMessageDialog(this,
                        "❌ Vui lòng xem hóa đơn trước!");
                return;
            }

            JOptionPane.showMessageDialog(this,
                    "✅ Đã gửi lệnh in hóa đơn!\n(Chức năng in thực tế cần cấu hình máy in)",
                    "Thông báo", JOptionPane.INFORMATION_MESSAGE);
        });

        // Sự kiện Lưu file
        btnLuuFile.addActionListener(e -> {
            if (txtHoaDon.getText().isEmpty()) {
                JOptionPane.showMessageDialog(this,
                        "❌ Vui lòng xem hóa đơn trước!");
                return;
            }

            try {
                KhachHang kh = (KhachHang) cboKH.getSelectedItem();

                if (kh == null) {
                    JOptionPane.showMessageDialog(this,
                            "❌ Chưa chọn khách hàng!",
                            "Lỗi", JOptionPane.ERROR_MESSAGE);
                    return;  // dừng hàm
                }

                String fileName = "HoaDon_" + kh.getMaKH() + "_" +
                        LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss")) + ".txt";

                try (BufferedWriter bw = new BufferedWriter(
                        new OutputStreamWriter(new FileOutputStream(fileName), StandardCharsets.UTF_8))) {
                    bw.write(txtHoaDon.getText());
                }

                JOptionPane.showMessageDialog(this,
                        "✅ Đã lưu hóa đơn vào file:\n" + fileName,
                        "Thành công", JOptionPane.INFORMATION_MESSAGE);

            } catch (IOException ex) {
                JOptionPane.showMessageDialog(this,
                        "❌ Lỗi lưu file: " + ex.getMessage(),
                        "Lỗi", JOptionPane.ERROR_MESSAGE);
            }
        });

        panel.add(topPanel, BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
    }

    private String taoHoaDon(KhachHang kh) {
        StringBuilder hd = new StringBuilder();
        DateTimeFormatter dtf = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");
        String ngayGio = LocalDateTime.now().format(dtf);

        hd.append("╔══════════════════════════════════════════════════════════════════════╗\n");
        hd.append("║                    SIÊU THỊ ABC - HÓA ĐƠN BÁN HÀNG                   ║\n");
        hd.append("║              Địa chỉ: 123 Đường ABC, Quận XYZ, TP.HCM                ║\n");
        hd.append("║                   Hotline: 1900-xxxx                                 ║\n");
        hd.append("╠══════════════════════════════════════════════════════════════════════╣\n");
        hd.append(String.format("║ Ngày giờ: %-58s ║\n", ngayGio));
        hd.append(String.format("║ Mã KH: %-22d Thu ngân: %-27s ║\n",
                kh.getMaKH(), "Admin"));
        hd.append(String.format("║ Khách hàng: %-56s ║\n",
                catChuoi(kh.getHoTen(), 56)));
        hd.append(String.format("║ Địa chỉ: %-59s ║\n",
                catChuoi(kh.getDiaChi(), 59)));
        hd.append(String.format("║ SĐT: %-63s ║\n", kh.getSdt()));
        hd.append("╠══════════════════════════════════════════════════════════════════════╣\n");
        hd.append("║ STT │ Tên mặt hàng                │ SL │ Đơn giá      │ Thành tiền  ║\n");
        hd.append("╠══════════════════════════════════════════════════════════════════════╣\n");

        double tongTien = 0;
        int stt = 0;

        ArrayList<QLBanHang> dsKH = dsQLBanHang.stream()
                .filter(ql -> ql.getKhachHang().getMaKH() == kh.getMaKH())
                .collect(Collectors.toCollection(ArrayList::new));

        if (dsKH.isEmpty()) {
            hd.append("║                      Khách hàng chưa mua hàng nào!                   ║\n");
        } else {
            for (QLBanHang ql : dsKH) {
                stt++;
                double thanhTien = ql.TinhTien();
                tongTien += thanhTien;

                String tenMH = catChuoi(ql.getMatHang().getTenHang(), 28);

                hd.append(String.format("║ %3d │ %-28s│ %2d │ %,12.0f │ %,11.0f ║\n",
                        stt, tenMH, ql.getSoLuong(),
                        ql.getMatHang().getGiaBan(), thanhTien));
            }
        }

        hd.append("╠══════════════════════════════════════════════════════════════════════╣\n");
        hd.append(String.format("║ TỔNG SỐ LƯỢNG: %3d mặt hàng                                           ║\n", stt));
        hd.append(String.format("║ TỔNG TIỀN:                                           %,14.0f VNĐ ║\n",
                tongTien));

        // Tính thuế VAT 10%
        double thueVAT = tongTien * 0.1;
        double tongThanhToan = tongTien + thueVAT;

        hd.append(String.format("║ Thuế VAT (10%%):                                      %,14.0f VNĐ ║\n",
                thueVAT));
        hd.append("╠══════════════════════════════════════════════════════════════════════╣\n");
        hd.append(String.format("║ TỔNG THANH TOÁN:                                     %,14.0f VNĐ ║\n",
                tongThanhToan));
        hd.append("╠══════════════════════════════════════════════════════════════════════╣\n");
        hd.append("║              Cảm ơn quý khách! Hẹn gặp lại!                          ║\n");
        hd.append("║         Quý khách vui lòng kiểm tra hàng hóa trước khi ra về        ║\n");
        hd.append("╚══════════════════════════════════════════════════════════════════════╝\n");

        return hd.toString();
    }

    private String catChuoi(String str, int maxLen) {
        if (str.length() <= maxLen) {
            return str;
        }
        return str.substring(0, maxLen - 3) + "...";
    }

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }

        SwingUtilities.invokeLater(() -> {
            try {
                new MainGUI(); //
            } catch (Exception e) {
                e.printStackTrace();
                JOptionPane.showMessageDialog(null, "Lỗi khởi chạy: " + e.getMessage());
            }
        });
    }
}