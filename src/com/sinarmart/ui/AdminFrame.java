package com.sinarmart.ui;

import com.sinarmart.model.Barang;
import com.sinarmart.model.Penerimaan;
import com.sinarmart.service.TokoService;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;

public class AdminFrame extends javax.swing.JFrame {

    private final TokoService service;
    private DefaultTableModel modelBarang;
    private DefaultTableModel modelStokMenipis;
    private DefaultTableModel modelPenerimaan;
    private DefaultTableModel modelPemasok;

    public AdminFrame() {
        this.service = TokoService.getInstance();
        initComponents();
        setLocationRelativeTo(null);
        inisialisasiTabel();
        refreshSemua();
    }

    private void inisialisasiTabel() {
        modelBarang = new DefaultTableModel(new Object[]{"Kode", "Nama", "Kategori", "Satuan", "Harga Beli", "Harga Jual", "Stok", "Min", "Status"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        tblBarang.setModel(modelBarang);

        modelStokMenipis = new DefaultTableModel(new Object[]{"Kode", "Nama Barang", "Stok Saat Ini", "Stok Minimum", "Kekurangan", "Status"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        tblStokMenipis.setModel(modelStokMenipis);

        modelPenerimaan = new DefaultTableModel(new Object[]{"No Faktur", "Pemasok", "Barang", "Jml Faktur", "Baik", "Rusak", "Bayar", "Jatuh Tempo", "Status Verifikasi"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        tblPenerimaan.setModel(modelPenerimaan);

        modelPemasok = new DefaultTableModel(new Object[]{"Kode", "Nama Pemasok", "Kontak", "Keterangan"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        tblPemasok.setModel(modelPemasok);
    }

    private void refreshSemua() {
        modelBarang.setRowCount(0);
        modelStokMenipis.setRowCount(0);
        cmbBarangFaktur.removeAllItems();

        for (Barang b : service.getSemuaBarang()) {
            modelBarang.addRow(new Object[]{
                b.getKode(), b.getNama(), b.getKategori(), b.getSatuan(),
                String.format("%,.0f", b.getHargaBeli()), String.format("%,.0f", b.getHargaJual()),
                b.getStok(), b.getStokMinimum(), b.isAktif() ? "AKTIF" : "NONAKTIF"
            });
            if (b.isAktif()) cmbBarangFaktur.addItem(b);
            if (b.isStokMenipis()) {
                int kurang = Math.max(1, (b.getStokMinimum() * 2) - b.getStok());
                modelStokMenipis.addRow(new Object[]{
                    b.getKode(), b.getNama(), b.getStok(), b.getStokMinimum(),
                    kurang + " " + b.getSatuan(), "PERLU RESTOK!"
                });
            }
        }

        modelPenerimaan.setRowCount(0);
        for (Penerimaan p : service.getDaftarPenerimaan()) {
            modelPenerimaan.addRow(new Object[]{
                p.getNoFaktur(), p.getPemasok(), p.getBarang().getNama(),
                p.getJumlahFaktur(), p.getJumlahBaik(), p.getJumlahRusak(),
                p.getStatusBayar().toUpperCase(), p.getJatuhTempo(),
                p.getStatusVerifikasi().toUpperCase()
            });
        }

        modelPemasok.setRowCount(0);
        cmbPemasokFaktur.removeAllItems();
        for (String[] pm : service.getDaftarPemasok()) {
            modelPemasok.addRow(pm);
            cmbPemasokFaktur.addItem(pm[1]);
        }
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        pnlTop = new javax.swing.JPanel();
        lblTitle = new javax.swing.JLabel();
        btnLogout = new javax.swing.JButton();
        tabAdmin = new javax.swing.JTabbedPane();
        pnlTabStokMenipis = new javax.swing.JPanel();
        lblInfoStokMin = new javax.swing.JLabel();
        jScrollPane2 = new javax.swing.JScrollPane();
        tblStokMenipis = new javax.swing.JTable();
        pnlTabPenerimaan = new javax.swing.JPanel();
        pnlFormFaktur = new javax.swing.JPanel();
        jLabel9 = new javax.swing.JLabel();
        txtNoFaktur = new javax.swing.JTextField();
        jLabel10 = new javax.swing.JLabel();
        cmbPemasokFaktur = new javax.swing.JComboBox();
        jLabel11 = new javax.swing.JLabel();
        cmbBarangFaktur = new javax.swing.JComboBox();
        jLabel12 = new javax.swing.JLabel();
        txtJmlFaktur = new javax.swing.JTextField();
        jLabel13 = new javax.swing.JLabel();
        txtJmlBaik = new javax.swing.JTextField();
        jLabel14 = new javax.swing.JLabel();
        txtJmlRusak = new javax.swing.JTextField();
        cmbBayarFaktur = new javax.swing.JComboBox();
        txtJatuhTempo = new javax.swing.JTextField();
        btnCatatFaktur = new javax.swing.JButton();
        jScrollPane3 = new javax.swing.JScrollPane();
        tblPenerimaan = new javax.swing.JTable();
        pnlTabPemasok = new javax.swing.JPanel();
        pnlFormPemasok = new javax.swing.JPanel();
        jLabel15 = new javax.swing.JLabel();
        txtKodePemasok = new javax.swing.JTextField();
        jLabel16 = new javax.swing.JLabel();
        txtNamaPemasok = new javax.swing.JTextField();
        jLabel17 = new javax.swing.JLabel();
        txtKontakPemasok = new javax.swing.JTextField();
        jLabel18 = new javax.swing.JLabel();
        txtKetPemasok = new javax.swing.JTextField();
        btnTambahPemasok = new javax.swing.JButton();
        jScrollPane4 = new javax.swing.JScrollPane();
        tblPemasok = new javax.swing.JTable();
        pnlTabBarang = new javax.swing.JPanel();
        pnlFormBarang = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        txtKode = new javax.swing.JTextField();
        jLabel2 = new javax.swing.JLabel();
        txtNama = new javax.swing.JTextField();
        jLabel3 = new javax.swing.JLabel();
        txtKategori = new javax.swing.JTextField();
        jLabel4 = new javax.swing.JLabel();
        txtSatuan = new javax.swing.JTextField();
        jLabel5 = new javax.swing.JLabel();
        txtHargaBeli = new javax.swing.JTextField();
        jLabel6 = new javax.swing.JLabel();
        txtHargaJual = new javax.swing.JTextField();
        jLabel7 = new javax.swing.JLabel();
        txtStok = new javax.swing.JTextField();
        jLabel8 = new javax.swing.JLabel();
        txtStokMin = new javax.swing.JTextField();
        btnSimpanBarang = new javax.swing.JButton();
        btnNonaktifkan = new javax.swing.JButton();
        jScrollPane1 = new javax.swing.JScrollPane();
        tblBarang = new javax.swing.JTable();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setTitle("Admin Gudang - Toko Sinar Mart");
        setBackground(new java.awt.Color(255, 255, 255));

        pnlTop.setBackground(new java.awt.Color(255, 255, 255));
        pnlTop.setBorder(javax.swing.BorderFactory.createEtchedBorder());

        lblTitle.setText("MODUL ADMIN GUDANG - TOKO SINAR MART");

        btnLogout.setText("Logout / Ganti Akun");
        btnLogout.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnLogoutActionPerformed(evt);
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
                .addComponent(btnLogout)
                .addContainerGap())
        );
        pnlTopLayout.setVerticalGroup(
            pnlTopLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlTopLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(pnlTopLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblTitle)
                    .addComponent(btnLogout))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        tabAdmin.setBackground(new java.awt.Color(255, 255, 255));

        pnlTabStokMenipis.setBackground(new java.awt.Color(255, 255, 255));

        lblInfoStokMin.setBackground(new java.awt.Color(255, 255, 255));
        lblInfoStokMin.setText("Daftar Barang dengan Stok <= Stok Minimum (Aturan 8 - Segera Lakukan Pemesanan ke Pemasok):");

        jScrollPane2.setViewportView(tblStokMenipis);

        javax.swing.GroupLayout pnlTabStokMenipisLayout = new javax.swing.GroupLayout(pnlTabStokMenipis);
        pnlTabStokMenipis.setLayout(pnlTabStokMenipisLayout);
        pnlTabStokMenipisLayout.setHorizontalGroup(
            pnlTabStokMenipisLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlTabStokMenipisLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(pnlTabStokMenipisLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblInfoStokMin, javax.swing.GroupLayout.DEFAULT_SIZE, 868, Short.MAX_VALUE)
                    .addComponent(jScrollPane2))
                .addContainerGap())
        );
        pnlTabStokMenipisLayout.setVerticalGroup(
            pnlTabStokMenipisLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlTabStokMenipisLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(lblInfoStokMin)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jScrollPane2, javax.swing.GroupLayout.DEFAULT_SIZE, 479, Short.MAX_VALUE)
                .addContainerGap())
        );

        tabAdmin.addTab("2. Monitoring Stok Menipis", pnlTabStokMenipis);

        pnlTabPenerimaan.setBackground(new java.awt.Color(255, 255, 255));

        pnlFormFaktur.setBackground(new java.awt.Color(255, 255, 255));
        pnlFormFaktur.setBorder(javax.swing.BorderFactory.createTitledBorder("Catat Penerimaan Barang dari Pemasok (P2 - Menunggu Verifikasi Pemilik sebelum Stok Bertambah)"));

        jLabel9.setText("No Faktur:");

        txtNoFaktur.setText("FKT-20261206-002");

        jLabel10.setText("Pemasok:");

        jLabel11.setText("Barang:");

        jLabel12.setText("Faktur:");

        txtJmlFaktur.setText("24");

        jLabel13.setText("Baik:");

        txtJmlBaik.setText("24");

        jLabel14.setText("Rusak:");

        txtJmlRusak.setText("0");

        cmbBayarFaktur.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "Tunai", "Utang" }));

        txtJatuhTempo.setText("2026-12-20");

        btnCatatFaktur.setText("Simpan Penerimaan");
        btnCatatFaktur.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnCatatFakturActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout pnlFormFakturLayout = new javax.swing.GroupLayout(pnlFormFaktur);
        pnlFormFaktur.setLayout(pnlFormFakturLayout);
        pnlFormFakturLayout.setHorizontalGroup(
            pnlFormFakturLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlFormFakturLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(pnlFormFakturLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addGroup(pnlFormFakturLayout.createSequentialGroup()
                        .addComponent(jLabel9)
                        .addGap(18, 18, 18)
                        .addComponent(txtNoFaktur, javax.swing.GroupLayout.PREFERRED_SIZE, 207, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(pnlFormFakturLayout.createSequentialGroup()
                        .addComponent(jLabel10)
                        .addGap(18, 18, 18)
                        .addComponent(cmbPemasokFaktur, javax.swing.GroupLayout.PREFERRED_SIZE, 211, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 72, Short.MAX_VALUE)
                .addGroup(pnlFormFakturLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(pnlFormFakturLayout.createSequentialGroup()
                        .addGroup(pnlFormFakturLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jLabel11)
                            .addComponent(jLabel12))
                        .addGap(18, 18, 18)
                        .addGroup(pnlFormFakturLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(pnlFormFakturLayout.createSequentialGroup()
                                .addComponent(cmbBarangFaktur, javax.swing.GroupLayout.PREFERRED_SIZE, 170, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                            .addGroup(pnlFormFakturLayout.createSequentialGroup()
                                .addComponent(txtJmlFaktur, javax.swing.GroupLayout.PREFERRED_SIZE, 35, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(33, 33, 33)
                                .addComponent(jLabel13)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                .addComponent(txtJmlBaik, javax.swing.GroupLayout.PREFERRED_SIZE, 35, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(26, 26, 26)
                                .addComponent(jLabel14)
                                .addGap(18, 18, 18)
                                .addComponent(txtJmlRusak, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(133, 413, Short.MAX_VALUE))))
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, pnlFormFakturLayout.createSequentialGroup()
                        .addComponent(cmbBayarFaktur, javax.swing.GroupLayout.PREFERRED_SIZE, 167, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addGroup(pnlFormFakturLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(txtJatuhTempo, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(btnCatatFaktur, javax.swing.GroupLayout.PREFERRED_SIZE, 188, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addContainerGap())))
        );
        pnlFormFakturLayout.setVerticalGroup(
            pnlFormFakturLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlFormFakturLayout.createSequentialGroup()
                .addGroup(pnlFormFakturLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel9)
                    .addComponent(txtNoFaktur, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel11)
                    .addComponent(cmbBarangFaktur, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(39, 39, 39)
                .addGroup(pnlFormFakturLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel10)
                    .addComponent(cmbPemasokFaktur, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel12)
                    .addComponent(txtJmlFaktur, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel13)
                    .addComponent(txtJmlBaik, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel14)
                    .addComponent(txtJmlRusak, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtJatuhTempo, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 27, Short.MAX_VALUE)
                .addGroup(pnlFormFakturLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(cmbBayarFaktur, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnCatatFaktur))
                .addGap(13, 13, 13))
        );

        jScrollPane3.setViewportView(tblPenerimaan);

        javax.swing.GroupLayout pnlTabPenerimaanLayout = new javax.swing.GroupLayout(pnlTabPenerimaan);
        pnlTabPenerimaan.setLayout(pnlTabPenerimaanLayout);
        pnlTabPenerimaanLayout.setHorizontalGroup(
            pnlTabPenerimaanLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlTabPenerimaanLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(pnlTabPenerimaanLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(pnlFormFaktur, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jScrollPane3))
                .addContainerGap())
        );
        pnlTabPenerimaanLayout.setVerticalGroup(
            pnlTabPenerimaanLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlTabPenerimaanLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(pnlFormFaktur, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGap(18, 18, 18)
                .addComponent(jScrollPane3, javax.swing.GroupLayout.PREFERRED_SIZE, 314, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap())
        );

        tabAdmin.addTab("3. Penerimaan Barang (Faktur)", pnlTabPenerimaan);

        pnlTabPemasok.setBackground(new java.awt.Color(255, 255, 255));

        pnlFormPemasok.setBackground(new java.awt.Color(255, 255, 255));
        pnlFormPemasok.setBorder(javax.swing.BorderFactory.createTitledBorder("Tambah Data Pemasok"));

        jLabel15.setText("Kode:");

        txtKodePemasok.setText("P03");

        jLabel16.setText("Nama Pemasok:");

        jLabel17.setText("Kontak:");

        jLabel18.setText("Keterangan:");

        btnTambahPemasok.setText("Simpan Pemasok");
        btnTambahPemasok.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnTambahPemasokActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout pnlFormPemasokLayout = new javax.swing.GroupLayout(pnlFormPemasok);
        pnlFormPemasok.setLayout(pnlFormPemasokLayout);
        pnlFormPemasokLayout.setHorizontalGroup(
            pnlFormPemasokLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlFormPemasokLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(pnlFormPemasokLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel15)
                    .addComponent(jLabel16)
                    .addComponent(jLabel17))
                .addGap(30, 30, 30)
                .addGroup(pnlFormPemasokLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(txtKodePemasok, javax.swing.GroupLayout.DEFAULT_SIZE, 160, Short.MAX_VALUE)
                    .addComponent(txtNamaPemasok)
                    .addComponent(txtKontakPemasok))
                .addGap(136, 136, 136)
                .addGroup(pnlFormPemasokLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(txtKetPemasok, javax.swing.GroupLayout.PREFERRED_SIZE, 200, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel18)
                    .addComponent(btnTambahPemasok))
                .addContainerGap(58, Short.MAX_VALUE))
        );
        pnlFormPemasokLayout.setVerticalGroup(
            pnlFormPemasokLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlFormPemasokLayout.createSequentialGroup()
                .addGroup(pnlFormPemasokLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel15)
                    .addComponent(txtKodePemasok, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel18))
                .addGroup(pnlFormPemasokLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(pnlFormPemasokLayout.createSequentialGroup()
                        .addGap(18, 18, 18)
                        .addGroup(pnlFormPemasokLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jLabel16)
                            .addComponent(txtNamaPemasok, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))
                    .addGroup(pnlFormPemasokLayout.createSequentialGroup()
                        .addGap(6, 6, 6)
                        .addComponent(txtKetPemasok, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addGap(18, 18, 18)
                .addGroup(pnlFormPemasokLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(pnlFormPemasokLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                        .addComponent(jLabel17)
                        .addComponent(txtKontakPemasok, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addComponent(btnTambahPemasok))
                .addGap(0, 6, Short.MAX_VALUE))
        );

        jScrollPane4.setViewportView(tblPemasok);

        javax.swing.GroupLayout pnlTabPemasokLayout = new javax.swing.GroupLayout(pnlTabPemasok);
        pnlTabPemasok.setLayout(pnlTabPemasokLayout);
        pnlTabPemasokLayout.setHorizontalGroup(
            pnlTabPemasokLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlTabPemasokLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jScrollPane4, javax.swing.GroupLayout.DEFAULT_SIZE, 1087, Short.MAX_VALUE)
                .addContainerGap())
            .addGroup(pnlTabPemasokLayout.createSequentialGroup()
                .addGap(190, 190, 190)
                .addComponent(pnlFormPemasok, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        pnlTabPemasokLayout.setVerticalGroup(
            pnlTabPemasokLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlTabPemasokLayout.createSequentialGroup()
                .addGap(31, 31, 31)
                .addComponent(pnlFormPemasok, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 38, Short.MAX_VALUE)
                .addComponent(jScrollPane4, javax.swing.GroupLayout.PREFERRED_SIZE, 306, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap())
        );

        tabAdmin.addTab("4. Data Pemasok", pnlTabPemasok);

        pnlFormBarang.setBackground(new java.awt.Color(255, 255, 255));
        pnlFormBarang.setBorder(javax.swing.BorderFactory.createTitledBorder("Input Barang Baru (Aturan 1: Harga Jual >= Harga Beli)"));

        jLabel1.setText("Kode:");

        jLabel2.setText("Nama:");

        jLabel3.setText("Kategori:");

        txtKategori.setText("Sembako");

        jLabel4.setText("Satuan:");

        txtSatuan.setText("pcs");
        txtSatuan.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtSatuanActionPerformed(evt);
            }
        });

        jLabel5.setText("Harga Beli:");

        jLabel6.setText("Harga Jual:");

        jLabel7.setText("Stok Awal:");

        jLabel8.setText("Stok Min:");

        btnSimpanBarang.setText("Simpan Barang");
        btnSimpanBarang.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnSimpanBarangActionPerformed(evt);
            }
        });

        btnNonaktifkan.setText("Nonaktifkan Barang Terpilih (P1)");
        btnNonaktifkan.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnNonaktifkanActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout pnlFormBarangLayout = new javax.swing.GroupLayout(pnlFormBarang);
        pnlFormBarang.setLayout(pnlFormBarangLayout);
        pnlFormBarangLayout.setHorizontalGroup(
            pnlFormBarangLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlFormBarangLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(pnlFormBarangLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(pnlFormBarangLayout.createSequentialGroup()
                        .addGroup(pnlFormBarangLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jLabel1)
                            .addComponent(jLabel2)
                            .addComponent(jLabel7))
                        .addGap(38, 38, 38)
                        .addGroup(pnlFormBarangLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(txtNama)
                            .addComponent(txtStok)
                            .addComponent(txtKode, javax.swing.GroupLayout.DEFAULT_SIZE, 137, Short.MAX_VALUE)))
                    .addGroup(pnlFormBarangLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                        .addGroup(javax.swing.GroupLayout.Alignment.LEADING, pnlFormBarangLayout.createSequentialGroup()
                            .addComponent(jLabel8, javax.swing.GroupLayout.PREFERRED_SIZE, 72, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addGap(18, 18, 18)
                            .addComponent(txtStokMin, javax.swing.GroupLayout.PREFERRED_SIZE, 140, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGroup(pnlFormBarangLayout.createSequentialGroup()
                            .addGroup(pnlFormBarangLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                .addComponent(jLabel3)
                                .addComponent(jLabel4))
                            .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addGroup(pnlFormBarangLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                                .addComponent(txtKategori, javax.swing.GroupLayout.DEFAULT_SIZE, 140, Short.MAX_VALUE)
                                .addComponent(txtSatuan)
                                .addComponent(txtHargaBeli)
                                .addComponent(txtHargaJual))))
                    .addComponent(jLabel5)
                    .addComponent(jLabel6))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, pnlFormBarangLayout.createSequentialGroup()
                .addGap(0, 42, Short.MAX_VALUE)
                .addComponent(btnNonaktifkan)
                .addGap(18, 18, 18)
                .addComponent(btnSimpanBarang)
                .addGap(47, 47, 47))
        );
        pnlFormBarangLayout.setVerticalGroup(
            pnlFormBarangLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlFormBarangLayout.createSequentialGroup()
                .addGap(53, 53, 53)
                .addGroup(pnlFormBarangLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel1)
                    .addComponent(txtKode, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(pnlFormBarangLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel2)
                    .addComponent(txtNama, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(pnlFormBarangLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel7)
                    .addComponent(txtStok, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(27, 27, 27)
                .addGroup(pnlFormBarangLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel8)
                    .addComponent(txtStokMin, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(pnlFormBarangLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel3)
                    .addComponent(txtKategori, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(26, 26, 26)
                .addGroup(pnlFormBarangLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel4)
                    .addComponent(txtSatuan, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 29, Short.MAX_VALUE)
                .addGroup(pnlFormBarangLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel5)
                    .addComponent(txtHargaBeli, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(27, 27, 27)
                .addGroup(pnlFormBarangLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel6)
                    .addComponent(txtHargaJual, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(31, 31, 31)
                .addGroup(pnlFormBarangLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnNonaktifkan)
                    .addComponent(btnSimpanBarang))
                .addGap(32, 32, 32))
        );

        jScrollPane1.setViewportView(tblBarang);

        javax.swing.GroupLayout pnlTabBarangLayout = new javax.swing.GroupLayout(pnlTabBarang);
        pnlTabBarang.setLayout(pnlTabBarangLayout);
        pnlTabBarangLayout.setHorizontalGroup(
            pnlTabBarangLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlTabBarangLayout.createSequentialGroup()
                .addComponent(pnlFormBarang, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.DEFAULT_SIZE, 657, Short.MAX_VALUE)
                .addContainerGap())
        );
        pnlTabBarangLayout.setVerticalGroup(
            pnlTabBarangLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlTabBarangLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(pnlTabBarangLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jScrollPane1)
                    .addGroup(pnlTabBarangLayout.createSequentialGroup()
                        .addComponent(pnlFormBarang, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(0, 0, Short.MAX_VALUE)))
                .addContainerGap())
        );

        tabAdmin.addTab("1. Kelola Data Barang", pnlTabBarang);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(pnlTop, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(tabAdmin))
                .addContainerGap())
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(pnlTop, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(tabAdmin)
                .addContainerGap())
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void btnLogoutActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnLogoutActionPerformed
        service.logout();
        new LoginFrame().setVisible(true);
        this.dispose();
    }//GEN-LAST:event_btnLogoutActionPerformed

    private void btnSimpanBarangActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSimpanBarangActionPerformed
        try {
            Barang b = new Barang(
                txtKode.getText().trim(), txtNama.getText().trim(),
                txtKategori.getText().trim(), txtSatuan.getText().trim(),
                Double.parseDouble(txtHargaBeli.getText().trim()),
                Double.parseDouble(txtHargaJual.getText().trim()),
                Integer.parseInt(txtStok.getText().trim()),
                Integer.parseInt(txtStokMin.getText().trim()),
                true
            );
            service.tambahBarangBaru(b);
            refreshSemua();
            JOptionPane.showMessageDialog(this, "Barang baru berhasil didaftarkan ke gudang!");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Validasi Barang", JOptionPane.ERROR_MESSAGE);
        }
    }//GEN-LAST:event_btnSimpanBarangActionPerformed

    private void btnNonaktifkanActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnNonaktifkanActionPerformed
        int row = tblBarang.getSelectedRow();
        if (row < 0) return;
        String kode = modelBarang.getValueAt(row, 0).toString();
        Barang b = service.getBarangByKode(kode);
        if (b != null) {
            b.setAktif(false);
            refreshSemua();
            JOptionPane.showMessageDialog(this, "Barang " + b.getNama() + " dinonaktifkan (P1: tidak dihapus).");
        }
    }//GEN-LAST:event_btnNonaktifkanActionPerformed

    private void btnCatatFakturActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCatatFakturActionPerformed
        try {
            Barang b = (Barang) cmbBarangFaktur.getSelectedItem();
            Penerimaan p = new Penerimaan(
                txtNoFaktur.getText().trim(),
                cmbPemasokFaktur.getSelectedItem().toString(),
                b,
                Integer.parseInt(txtJmlFaktur.getText().trim()),
                Integer.parseInt(txtJmlBaik.getText().trim()),
                Integer.parseInt(txtJmlRusak.getText().trim()),
                cmbBayarFaktur.getSelectedItem().toString().toLowerCase(),
                txtJatuhTempo.getText().trim()
            );
            service.catatPenerimaan(p);
            refreshSemua();
            JOptionPane.showMessageDialog(this, "Penerimaan barang dicatat! Stok akan bertambah setelah diverifikasi oleh Pemilik.");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error Penerimaan", JOptionPane.ERROR_MESSAGE);
        }
    }//GEN-LAST:event_btnCatatFakturActionPerformed

    private void btnTambahPemasokActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnTambahPemasokActionPerformed
        if (txtNamaPemasok.getText().trim().isEmpty()) return;
        service.tambahPemasok(txtKodePemasok.getText().trim(), txtNamaPemasok.getText().trim(),
                txtKontakPemasok.getText().trim(), txtKetPemasok.getText().trim());
        refreshSemua();
        JOptionPane.showMessageDialog(this, "Data pemasok berhasil ditambahkan.");
    }//GEN-LAST:event_btnTambahPemasokActionPerformed

    private void txtSatuanActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtSatuanActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtSatuanActionPerformed

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnCatatFaktur;
    private javax.swing.JButton btnLogout;
    private javax.swing.JButton btnNonaktifkan;
    private javax.swing.JButton btnSimpanBarang;
    private javax.swing.JButton btnTambahPemasok;
    private javax.swing.JComboBox cmbBarangFaktur;
    private javax.swing.JComboBox cmbBayarFaktur;
    private javax.swing.JComboBox cmbPemasokFaktur;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel10;
    private javax.swing.JLabel jLabel11;
    private javax.swing.JLabel jLabel12;
    private javax.swing.JLabel jLabel13;
    private javax.swing.JLabel jLabel14;
    private javax.swing.JLabel jLabel15;
    private javax.swing.JLabel jLabel16;
    private javax.swing.JLabel jLabel17;
    private javax.swing.JLabel jLabel18;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JLabel jLabel9;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JScrollPane jScrollPane3;
    private javax.swing.JScrollPane jScrollPane4;
    private javax.swing.JLabel lblInfoStokMin;
    private javax.swing.JLabel lblTitle;
    private javax.swing.JPanel pnlFormBarang;
    private javax.swing.JPanel pnlFormFaktur;
    private javax.swing.JPanel pnlFormPemasok;
    private javax.swing.JPanel pnlTabBarang;
    private javax.swing.JPanel pnlTabPemasok;
    private javax.swing.JPanel pnlTabPenerimaan;
    private javax.swing.JPanel pnlTabStokMenipis;
    private javax.swing.JPanel pnlTop;
    private javax.swing.JTabbedPane tabAdmin;
    private javax.swing.JTable tblBarang;
    private javax.swing.JTable tblPemasok;
    private javax.swing.JTable tblPenerimaan;
    private javax.swing.JTable tblStokMenipis;
    private javax.swing.JTextField txtHargaBeli;
    private javax.swing.JTextField txtHargaJual;
    private javax.swing.JTextField txtJatuhTempo;
    private javax.swing.JTextField txtJmlBaik;
    private javax.swing.JTextField txtJmlFaktur;
    private javax.swing.JTextField txtJmlRusak;
    private javax.swing.JTextField txtKategori;
    private javax.swing.JTextField txtKetPemasok;
    private javax.swing.JTextField txtKode;
    private javax.swing.JTextField txtKodePemasok;
    private javax.swing.JTextField txtKontakPemasok;
    private javax.swing.JTextField txtNama;
    private javax.swing.JTextField txtNamaPemasok;
    private javax.swing.JTextField txtNoFaktur;
    private javax.swing.JTextField txtSatuan;
    private javax.swing.JTextField txtStok;
    private javax.swing.JTextField txtStokMin;
    // End of variables declaration//GEN-END:variables
}
