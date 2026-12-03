package com.sinarmart.ui;

import com.sinarmart.model.*;
import com.sinarmart.service.TokoService;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;

public class PemilikFrame extends javax.swing.JFrame {

    private final TokoService service;
    private DefaultTableModel modelLaporan;
    private DefaultTableModel modelVerifPenerimaan;
    private DefaultTableModel modelVerifRetur;
    private DefaultTableModel modelHargaPemilik;

    public PemilikFrame() {
        this.service = TokoService.getInstance();
        initComponents();
        setLocationRelativeTo(null);
        inisialisasiTabel();
        refreshSemua();
    }

    private void inisialisasiTabel() {
        modelLaporan = new DefaultTableModel(new Object[]{"No Transaksi", "Kasir", "Waktu", "Subtotal", "Diskon", "Total", "Laba Kotor", "Metode"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        tblLaporanServer.setModel(modelLaporan);

        modelVerifPenerimaan = new DefaultTableModel(new Object[]{"No Faktur", "Pemasok", "Barang", "Faktur", "Baik", "Rusak", "Bayar", "Status"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        tblVerifPenerimaan.setModel(modelVerifPenerimaan);

        modelVerifRetur = new DefaultTableModel(new Object[]{"No Retur", "No TRX", "Barang", "Qty", "Alasan", "Tindakan", "Layak Jual", "Status"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        tblVerifRetur.setModel(modelVerifRetur);

        modelHargaPemilik = new DefaultTableModel(new Object[]{"Kode", "Nama Barang", "Harga Beli", "Harga Jual", "Stok", "Stok Minimum"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        tblHargaPemilik.setModel(modelHargaPemilik);
    }

    private void refreshSemua() {
        modelLaporan.setRowCount(0);
        double totalOmzet = 0;
        double totalLaba = 0;
        for (Transaksi t : service.getServer().getTransaksiTersimpanServer()) {
            double labaTrx = 0;
            for (DetailTransaksi dt : t.getItems()) labaTrx += dt.getLabaKotor();
            labaTrx -= t.getDiskon();
            totalOmzet += t.getTotal();
            totalLaba += labaTrx;
            modelLaporan.addRow(new Object[]{
                t.getNoTransaksi(), t.getNamaKasir(), t.getWaktuFormatted(),
                String.format("%,.0f", t.getSubtotal()), String.format("%,.0f", t.getDiskon()),
                String.format("%,.0f", t.getTotal()), String.format("%,.0f", labaTrx),
                t.getPembayaran().getMetode().toUpperCase()
            });
        }
        lblRingkasanOmzet.setText(String.format(
            "Data Pusat Server -> Transaksi Unik: %d | Total Omzet: Rp%,.0f | Total Laba Kotor: Rp%,.0f",
            service.getServer().getJumlahTransaksiUnik(), totalOmzet, totalLaba
        ));

        modelVerifPenerimaan.setRowCount(0);
        for (Penerimaan p : service.getDaftarPenerimaan()) {
            modelVerifPenerimaan.addRow(new Object[]{
                p.getNoFaktur(), p.getPemasok(), p.getBarang().getNama(),
                p.getJumlahFaktur(), p.getJumlahBaik(), p.getJumlahRusak(),
                p.getStatusBayar().toUpperCase(), p.getStatusVerifikasi().toUpperCase()
            });
        }

        modelVerifRetur.setRowCount(0);
        for (Retur r : service.getDaftarRetur()) {
            modelVerifRetur.addRow(new Object[]{
                r.getNoRetur(), r.getTransaksi().getNoTransaksi(), r.getBarang().getNama(),
                r.getJumlah(), r.getAlasan(), r.getTindakan(),
                r.isLayakJual() ? "Ya" : "Tidak", r.getStatus().toUpperCase()
            });
        }

        modelHargaPemilik.setRowCount(0);
        for (Barang b : service.getSemuaBarang()) {
            modelHargaPemilik.addRow(new Object[]{
                b.getKode(), b.getNama(),
                String.format("%,.0f", b.getHargaBeli()), String.format("%,.0f", b.getHargaJual()),
                b.getStok(), b.getStokMinimum()
            });
        }

        StringBuilder sbLog = new StringBuilder();
        for (String log : service.getJejakPerubahan()) {
            sbLog.append(log).append("\n");
        }
        txtLogAudit.setText(sbLog.toString());
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        pnlTop = new javax.swing.JPanel();
        lblTitle = new javax.swing.JLabel();
        btnRefresh = new javax.swing.JButton();
        btnLogout = new javax.swing.JButton();
        BukaKasir = new javax.swing.JButton();
        BukaAdmin = new javax.swing.JButton();
        tabPemilik = new javax.swing.JTabbedPane();
        pnlTabLaporan = new javax.swing.JPanel();
        lblRingkasanOmzet = new javax.swing.JLabel();
        jScrollPane1 = new javax.swing.JScrollPane();
        tblLaporanServer = new javax.swing.JTable();
        pnlTabVerifikasi = new javax.swing.JPanel();
        pnlVerifFaktur = new javax.swing.JPanel();
        btnSetujuiFaktur = new javax.swing.JButton();
        btnTolakFaktur = new javax.swing.JButton();
        jScrollPane2 = new javax.swing.JScrollPane();
        tblVerifPenerimaan = new javax.swing.JTable();
        pnlVerifRetur = new javax.swing.JPanel();
        btnSetujuiRetur = new javax.swing.JButton();
        btnTolakRetur = new javax.swing.JButton();
        jScrollPane3 = new javax.swing.JScrollPane();
        tblVerifRetur = new javax.swing.JTable();
        pnlTabHarga = new javax.swing.JPanel();
        pnlUbahHarga = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        txtKodeUbah = new javax.swing.JTextField();
        jLabel2 = new javax.swing.JLabel();
        txtBeliBaru = new javax.swing.JTextField();
        jLabel3 = new javax.swing.JLabel();
        txtJualBaru = new javax.swing.JTextField();
        jLabel4 = new javax.swing.JLabel();
        txtAlasanHarga = new javax.swing.JTextField();
        btnSimpanHarga = new javax.swing.JButton();
        jScrollPane4 = new javax.swing.JScrollPane();
        tblHargaPemilik = new javax.swing.JTable();
        pnlTabAudit = new javax.swing.JPanel();
        jScrollPane5 = new javax.swing.JScrollPane();
        txtLogAudit = new javax.swing.JTextArea();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setTitle("Pemilik Toko - Toko Sinar Mart");
        setBackground(new java.awt.Color(255, 255, 255));

        pnlTop.setBackground(new java.awt.Color(255, 255, 255));
        pnlTop.setBorder(javax.swing.BorderFactory.createEtchedBorder());

        lblTitle.setText("MODUL PEMILIK TOKO - LAPORAN & OTORISASI");

        btnRefresh.setText("Refresh Data Server");
        btnRefresh.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnRefreshActionPerformed(evt);
            }
        });

        btnLogout.setText("Logout / Ganti Akun");
        btnLogout.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnLogoutActionPerformed(evt);
            }
        });

        BukaKasir.setText("Buka Modul Kasir");
        BukaKasir.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                BukaKasirActionPerformed(evt);
            }
        });

        BukaAdmin.setText("Buka Modul Admin");
        BukaAdmin.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                BukaAdminActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout pnlTopLayout = new javax.swing.GroupLayout(pnlTop);
        pnlTop.setLayout(pnlTopLayout);
        pnlTopLayout.setHorizontalGroup(
            pnlTopLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlTopLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(lblTitle)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(BukaKasir)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(BukaAdmin, javax.swing.GroupLayout.PREFERRED_SIZE, 142, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(btnRefresh)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(btnLogout)
                .addContainerGap())
        );
        pnlTopLayout.setVerticalGroup(
            pnlTopLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlTopLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(pnlTopLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(pnlTopLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                        .addComponent(BukaAdmin, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(BukaKasir))
                    .addGroup(pnlTopLayout.createSequentialGroup()
                        .addGroup(pnlTopLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(lblTitle)
                            .addComponent(btnRefresh)
                            .addComponent(btnLogout))
                        .addGap(0, 0, Short.MAX_VALUE)))
                .addContainerGap())
        );

        tabPemilik.setBackground(new java.awt.Color(255, 255, 255));

        pnlTabLaporan.setBackground(new java.awt.Color(255, 255, 255));

        lblRingkasanOmzet.setBackground(new java.awt.Color(255, 255, 255));
        lblRingkasanOmzet.setText("Ringkasan Omzet Server...");

        jScrollPane1.setViewportView(tblLaporanServer);

        javax.swing.GroupLayout pnlTabLaporanLayout = new javax.swing.GroupLayout(pnlTabLaporan);
        pnlTabLaporan.setLayout(pnlTabLaporanLayout);
        pnlTabLaporanLayout.setHorizontalGroup(
            pnlTabLaporanLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlTabLaporanLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(pnlTabLaporanLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblRingkasanOmzet, javax.swing.GroupLayout.DEFAULT_SIZE, 868, Short.MAX_VALUE)
                    .addComponent(jScrollPane1))
                .addContainerGap())
        );
        pnlTabLaporanLayout.setVerticalGroup(
            pnlTabLaporanLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlTabLaporanLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(lblRingkasanOmzet)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.DEFAULT_SIZE, 454, Short.MAX_VALUE)
                .addContainerGap())
        );

        tabPemilik.addTab("1. Laporan Penjualan & Laba Kotor", pnlTabLaporan);

        pnlTabVerifikasi.setBackground(new java.awt.Color(255, 255, 255));

        pnlVerifFaktur.setBackground(new java.awt.Color(255, 255, 255));
        pnlVerifFaktur.setBorder(javax.swing.BorderFactory.createTitledBorder("Verifikasi Penerimaan Barang (Aturan 3: Menambah Stok Fisik)"));

        btnSetujuiFaktur.setText("Setujui Penerimaan Terpilih");
        btnSetujuiFaktur.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnSetujuiFakturActionPerformed(evt);
            }
        });

        btnTolakFaktur.setText("Tolak Penerimaan Terpilih");
        btnTolakFaktur.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnTolakFakturActionPerformed(evt);
            }
        });

        jScrollPane2.setViewportView(tblVerifPenerimaan);

        javax.swing.GroupLayout pnlVerifFakturLayout = new javax.swing.GroupLayout(pnlVerifFaktur);
        pnlVerifFaktur.setLayout(pnlVerifFakturLayout);
        pnlVerifFakturLayout.setHorizontalGroup(
            pnlVerifFakturLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlVerifFakturLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(pnlVerifFakturLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jScrollPane2, javax.swing.GroupLayout.DEFAULT_SIZE, 844, Short.MAX_VALUE)
                    .addGroup(pnlVerifFakturLayout.createSequentialGroup()
                        .addComponent(btnSetujuiFaktur)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btnTolakFaktur)
                        .addGap(0, 0, Short.MAX_VALUE)))
                .addContainerGap())
        );
        pnlVerifFakturLayout.setVerticalGroup(
            pnlVerifFakturLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlVerifFakturLayout.createSequentialGroup()
                .addGroup(pnlVerifFakturLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnSetujuiFaktur)
                    .addComponent(btnTolakFaktur))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jScrollPane2, javax.swing.GroupLayout.DEFAULT_SIZE, 177, Short.MAX_VALUE)
                .addContainerGap())
        );

        pnlVerifRetur.setBackground(new java.awt.Color(255, 255, 255));
        pnlVerifRetur.setBorder(javax.swing.BorderFactory.createTitledBorder("Persetujuan Retur Pelanggan (Aturan 7)"));

        btnSetujuiRetur.setText("Setujui Retur Terpilih");
        btnSetujuiRetur.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnSetujuiReturActionPerformed(evt);
            }
        });

        btnTolakRetur.setText("Tolak Retur Terpilih");
        btnTolakRetur.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnTolakReturActionPerformed(evt);
            }
        });

        jScrollPane3.setViewportView(tblVerifRetur);

        javax.swing.GroupLayout pnlVerifReturLayout = new javax.swing.GroupLayout(pnlVerifRetur);
        pnlVerifRetur.setLayout(pnlVerifReturLayout);
        pnlVerifReturLayout.setHorizontalGroup(
            pnlVerifReturLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlVerifReturLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(pnlVerifReturLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jScrollPane3)
                    .addGroup(pnlVerifReturLayout.createSequentialGroup()
                        .addComponent(btnSetujuiRetur)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btnTolakRetur)
                        .addGap(0, 0, Short.MAX_VALUE)))
                .addContainerGap())
        );
        pnlVerifReturLayout.setVerticalGroup(
            pnlVerifReturLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlVerifReturLayout.createSequentialGroup()
                .addGroup(pnlVerifReturLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnSetujuiRetur)
                    .addComponent(btnTolakRetur))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jScrollPane3, javax.swing.GroupLayout.DEFAULT_SIZE, 177, Short.MAX_VALUE)
                .addContainerGap())
        );

        javax.swing.GroupLayout pnlTabVerifikasiLayout = new javax.swing.GroupLayout(pnlTabVerifikasi);
        pnlTabVerifikasi.setLayout(pnlTabVerifikasiLayout);
        pnlTabVerifikasiLayout.setHorizontalGroup(
            pnlTabVerifikasiLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlTabVerifikasiLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(pnlTabVerifikasiLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(pnlVerifFaktur, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(pnlVerifRetur, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addContainerGap())
        );
        pnlTabVerifikasiLayout.setVerticalGroup(
            pnlTabVerifikasiLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlTabVerifikasiLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(pnlVerifFaktur, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(pnlVerifRetur, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addContainerGap())
        );

        tabPemilik.addTab("2. Verifikasi Penerimaan & Retur", pnlTabVerifikasi);

        pnlTabHarga.setBackground(new java.awt.Color(255, 255, 255));

        pnlUbahHarga.setBackground(new java.awt.Color(255, 255, 255));
        pnlUbahHarga.setBorder(javax.swing.BorderFactory.createTitledBorder("Penetapan Harga Beli & Harga Jual (Aturan 1 & 10 - Dicatat di Jejak Perubahan)"));

        jLabel1.setText("Kode Barang:");

        txtKodeUbah.setText("B001");

        jLabel2.setText("Harga Beli Baru:");

        jLabel3.setText("Harga Jual Baru:");

        jLabel4.setText("Alasan Perubahan:");

        txtAlasanHarga.setText("Penyesuaian harga pemasok");

        btnSimpanHarga.setText("Simpan Perubahan Harga");
        btnSimpanHarga.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnSimpanHargaActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout pnlUbahHargaLayout = new javax.swing.GroupLayout(pnlUbahHarga);
        pnlUbahHarga.setLayout(pnlUbahHargaLayout);
        pnlUbahHargaLayout.setHorizontalGroup(
            pnlUbahHargaLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlUbahHargaLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(pnlUbahHargaLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addGroup(pnlUbahHargaLayout.createSequentialGroup()
                        .addComponent(jLabel2)
                        .addGap(67, 67, 67)
                        .addComponent(txtBeliBaru, javax.swing.GroupLayout.PREFERRED_SIZE, 90, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(pnlUbahHargaLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                        .addGroup(pnlUbahHargaLayout.createSequentialGroup()
                            .addComponent(jLabel1)
                            .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(txtKodeUbah, javax.swing.GroupLayout.PREFERRED_SIZE, 90, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGroup(pnlUbahHargaLayout.createSequentialGroup()
                            .addComponent(jLabel3)
                            .addGap(67, 67, 67)
                            .addComponent(txtJualBaru, javax.swing.GroupLayout.PREFERRED_SIZE, 90, javax.swing.GroupLayout.PREFERRED_SIZE))))
                .addGap(86, 86, 86)
                .addGroup(pnlUbahHargaLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addGroup(pnlUbahHargaLayout.createSequentialGroup()
                        .addComponent(jLabel4)
                        .addGap(26, 26, 26)
                        .addComponent(txtAlasanHarga, javax.swing.GroupLayout.PREFERRED_SIZE, 188, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addComponent(btnSimpanHarga))
                .addContainerGap(304, Short.MAX_VALUE))
        );
        pnlUbahHargaLayout.setVerticalGroup(
            pnlUbahHargaLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlUbahHargaLayout.createSequentialGroup()
                .addGap(43, 43, 43)
                .addGroup(pnlUbahHargaLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel1)
                    .addGroup(pnlUbahHargaLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                        .addComponent(txtKodeUbah, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addComponent(jLabel4)
                        .addComponent(txtAlasanHarga, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addGap(18, 18, 18)
                .addGroup(pnlUbahHargaLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel2, javax.swing.GroupLayout.PREFERRED_SIZE, 24, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtBeliBaru, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGroup(pnlUbahHargaLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(pnlUbahHargaLayout.createSequentialGroup()
                        .addGap(18, 18, 18)
                        .addGroup(pnlUbahHargaLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jLabel3)
                            .addComponent(txtJualBaru, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))
                    .addGroup(pnlUbahHargaLayout.createSequentialGroup()
                        .addGap(4, 4, 4)
                        .addComponent(btnSimpanHarga)))
                .addContainerGap(37, Short.MAX_VALUE))
        );

        jScrollPane4.setViewportView(tblHargaPemilik);

        javax.swing.GroupLayout pnlTabHargaLayout = new javax.swing.GroupLayout(pnlTabHarga);
        pnlTabHarga.setLayout(pnlTabHargaLayout);
        pnlTabHargaLayout.setHorizontalGroup(
            pnlTabHargaLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlTabHargaLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(pnlTabHargaLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(pnlUbahHarga, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jScrollPane4, javax.swing.GroupLayout.DEFAULT_SIZE, 960, Short.MAX_VALUE))
                .addContainerGap())
        );
        pnlTabHargaLayout.setVerticalGroup(
            pnlTabHargaLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlTabHargaLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(pnlUbahHarga, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jScrollPane4, javax.swing.GroupLayout.PREFERRED_SIZE, 257, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap())
        );

        tabPemilik.addTab("3. Penetapan Harga & Stok Min", pnlTabHarga);

        jScrollPane5.setViewportView(txtLogAudit);

        javax.swing.GroupLayout pnlTabAuditLayout = new javax.swing.GroupLayout(pnlTabAudit);
        pnlTabAudit.setLayout(pnlTabAuditLayout);
        pnlTabAuditLayout.setHorizontalGroup(
            pnlTabAuditLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlTabAuditLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jScrollPane5, javax.swing.GroupLayout.DEFAULT_SIZE, 960, Short.MAX_VALUE)
                .addContainerGap())
        );
        pnlTabAuditLayout.setVerticalGroup(
            pnlTabAuditLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlTabAuditLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jScrollPane5, javax.swing.GroupLayout.DEFAULT_SIZE, 476, Short.MAX_VALUE)
                .addContainerGap())
        );

        tabPemilik.addTab("4. Jejak Perubahan (Audit Log)", pnlTabAudit);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(pnlTop, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(tabPemilik, javax.swing.GroupLayout.Alignment.TRAILING))
                .addContainerGap())
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(pnlTop, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(tabPemilik)
                .addGap(24, 24, 24))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void btnRefreshActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnRefreshActionPerformed
        refreshSemua();
    }//GEN-LAST:event_btnRefreshActionPerformed

    private void btnLogoutActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnLogoutActionPerformed
        service.logout();
        new LoginFrame().setVisible(true);
        this.dispose();
    }//GEN-LAST:event_btnLogoutActionPerformed

    private void btnSetujuiFakturActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSetujuiFakturActionPerformed
        int row = tblVerifPenerimaan.getSelectedRow();
        if (row < 0) return;
        try {
            service.verifikasiPenerimaan(row, true);
            refreshSemua();
            JOptionPane.showMessageDialog(this, "Penerimaan disetujui! Stok barang baik otomatis ditambahkan ke gudang.");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Gagal Verifikasi", JOptionPane.ERROR_MESSAGE);
        }
    }//GEN-LAST:event_btnSetujuiFakturActionPerformed

    private void btnTolakFakturActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnTolakFakturActionPerformed
        int row = tblVerifPenerimaan.getSelectedRow();
        if (row < 0) return;
        try {
            service.verifikasiPenerimaan(row, false);
            refreshSemua();
            JOptionPane.showMessageDialog(this, "Penerimaan ditolak. Stok barang tidak berubah.");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Gagal Verifikasi", JOptionPane.ERROR_MESSAGE);
        }
    }//GEN-LAST:event_btnTolakFakturActionPerformed

    private void btnSetujuiReturActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSetujuiReturActionPerformed
        int row = tblVerifRetur.getSelectedRow();
        if (row < 0) return;
        try {
            service.verifikasiRetur(row, true);
            refreshSemua();
            JOptionPane.showMessageDialog(this, "Retur disetujui!");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Gagal Verifikasi Retur", JOptionPane.ERROR_MESSAGE);
        }
    }//GEN-LAST:event_btnSetujuiReturActionPerformed

    private void btnTolakReturActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnTolakReturActionPerformed
        int row = tblVerifRetur.getSelectedRow();
        if (row < 0) return;
        try {
            service.verifikasiRetur(row, false);
            refreshSemua();
            JOptionPane.showMessageDialog(this, "Retur ditolak.");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Gagal Verifikasi Retur", JOptionPane.ERROR_MESSAGE);
        }
    }//GEN-LAST:event_btnTolakReturActionPerformed

    private void btnSimpanHargaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSimpanHargaActionPerformed
        try {
            service.ubahHargaBarang(
                txtKodeUbah.getText().trim(),
                Double.parseDouble(txtBeliBaru.getText().trim()),
                Double.parseDouble(txtJualBaru.getText().trim()),
                txtAlasanHarga.getText()
            );
            refreshSemua();
            JOptionPane.showMessageDialog(this, "Harga berhasil diperbarui & dicatat dalam jejak perubahan!");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Validasi Harga", JOptionPane.ERROR_MESSAGE);
        }
    }//GEN-LAST:event_btnSimpanHargaActionPerformed

    private void BukaKasirActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BukaKasirActionPerformed
        new KasirFrame().setVisible(true);
    }//GEN-LAST:event_BukaKasirActionPerformed

    private void BukaAdminActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BukaAdminActionPerformed
        new AdminFrame().setVisible(true);
    }//GEN-LAST:event_BukaAdminActionPerformed

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton BukaAdmin;
    private javax.swing.JButton BukaKasir;
    private javax.swing.JButton btnLogout;
    private javax.swing.JButton btnRefresh;
    private javax.swing.JButton btnSetujuiFaktur;
    private javax.swing.JButton btnSetujuiRetur;
    private javax.swing.JButton btnSimpanHarga;
    private javax.swing.JButton btnTolakFaktur;
    private javax.swing.JButton btnTolakRetur;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JScrollPane jScrollPane3;
    private javax.swing.JScrollPane jScrollPane4;
    private javax.swing.JScrollPane jScrollPane5;
    private javax.swing.JLabel lblRingkasanOmzet;
    private javax.swing.JLabel lblTitle;
    private javax.swing.JPanel pnlTabAudit;
    private javax.swing.JPanel pnlTabHarga;
    private javax.swing.JPanel pnlTabLaporan;
    private javax.swing.JPanel pnlTabVerifikasi;
    private javax.swing.JPanel pnlTop;
    private javax.swing.JPanel pnlUbahHarga;
    private javax.swing.JPanel pnlVerifFaktur;
    private javax.swing.JPanel pnlVerifRetur;
    private javax.swing.JTabbedPane tabPemilik;
    private javax.swing.JTable tblHargaPemilik;
    private javax.swing.JTable tblLaporanServer;
    private javax.swing.JTable tblVerifPenerimaan;
    private javax.swing.JTable tblVerifRetur;
    private javax.swing.JTextField txtAlasanHarga;
    private javax.swing.JTextField txtBeliBaru;
    private javax.swing.JTextField txtJualBaru;
    private javax.swing.JTextField txtKodeUbah;
    private javax.swing.JTextArea txtLogAudit;
    // End of variables declaration//GEN-END:variables
}
