package com.sinarmart.ui;

import com.sinarmart.model.*;
import com.sinarmart.service.TokoService;
import java.awt.Color;
import java.io.IOException;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;

public class KasirFrame extends javax.swing.JFrame {

    private final TokoService service;
    private Transaksi transaksiAktif;
    private Struk strukTerakhir;

    private DefaultTableModel modelKeranjang;
    private DefaultTableModel modelRiwayatLokal;
    private DefaultTableModel modelReturKasir;
    private DefaultTableModel modelRiwayatShift;

    public KasirFrame() {
        this.service = TokoService.getInstance();
        initComponents();
        setLocationRelativeTo(null);
        inisialisasiTabel();
        if (service.getPenggunaAktif() != null) {
            txtNamaKasirShift.setText(service.getPenggunaAktif().getNama());
        }
        if (service.getShiftAktifKasir() != null && !service.getShiftAktifKasir().isTerkunci()) {
            transaksiAktif = service.buatTransaksiBaru();
        }
        refreshSemua();
    }

    private void inisialisasiTabel() {
        modelKeranjang = new DefaultTableModel(new Object[]{"Kode", "Nama Barang", "Harga", "Qty", "Subtotal"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        tblKeranjang.setModel(modelKeranjang);

        modelRiwayatLokal = new DefaultTableModel(new Object[]{"No Transaksi", "Waktu", "Subtotal", "Diskon", "Total", "Metode", "Status Kirim", "Kunci Idempoten"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        tblRiwayatLokal.setModel(modelRiwayatLokal);

        modelReturKasir = new DefaultTableModel(new Object[]{"No Retur", "No TRX", "Barang", "Qty", "Alasan", "Tindakan", "Layak Jual", "Status"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        tblReturKasir.setModel(modelReturKasir);

        modelRiwayatShift = new DefaultTableModel(new Object[]{"ID", "Kasir", "Buka", "Tutup", "Modal", "Tunai", "QRIS", "Transfer", "Uang Fisik", "Selisih", "Status"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        tblRiwayatShift.setModel(modelRiwayatShift);
    }

    private void refreshSemua() {
        updateStatusJaringan();
        updateInfoShift();
        muatComboBarang();
        refreshKeranjang();
        refreshRiwayatLokal();
        refreshRetur();
        refreshShiftTable();
    }

    private void updateStatusJaringan() {
        boolean online = service.getServer().isOnline();
        if (online) {
            lblStatusJaringan.setText("JARINGAN: ONLINE");
            lblStatusJaringan.setForeground(new Color(0, 128, 0));
            btnToggleJaringan.setText("Simulasi Putus Koneksi (Offline)");
        } else {
            lblStatusJaringan.setText("JARINGAN: OFFLINE (Antrean Lokal)");
            lblStatusJaringan.setForeground(Color.RED);
            btnToggleJaringan.setText("Sambungkan Kembali (Online)");
        }
    }

    private void updateInfoShift() {
        Shift s = service.getShiftAktifKasir();
        if (s != null && !s.isTerkunci()) {
            lblBannerShift.setText(String.format("SHIFT AKTIF #%d | Kasir: %s | Modal Awal: Rp%,.0f | Penjualan Tunai: Rp%,.0f",
                    s.getId(), s.getNamaKasir(), s.getModalAwal(), s.getPenjualanTunai()));
            lblBannerShift.setForeground(new Color(0, 102, 204));
            btnBukaShift.setEnabled(false);
            btnTutupShift.setEnabled(true);
            lblRekapTutupShift.setText(String.format(
                "Rekap Shift Aktif -> Modal Awal: Rp%,.0f | Tunai: Rp%,.0f | QRIS: Rp%,.0f | Transfer: Rp%,.0f | Uang Seharusnya di Laci: Rp%,.0f",
                s.getModalAwal(), s.getPenjualanTunai(), s.getPenjualanQris(), s.getPenjualanTransfer(), s.getUangSeharusnya()
            ));
        } else {
            lblBannerShift.setText("PERHATIAN: Shift belum dibuka! Buka shift pada Tab '4. Buka / Tutup Shift' sebelum transaksi.");
            lblBannerShift.setForeground(Color.RED);
            btnBukaShift.setEnabled(true);
            btnTutupShift.setEnabled(false);
            lblRekapTutupShift.setText("Tidak ada shift yang sedang aktif.");
        }
    }

    private void muatComboBarang() {
        cmbBarang.removeAllItems();
        for (Barang b : service.cariBarang(txtCariBarang.getText())) {
            cmbBarang.addItem(b);
        }
    }

    private void refreshKeranjang() {
        modelKeranjang.setRowCount(0);
        if (transaksiAktif == null) {
            lblNoTrx.setText("No TRX: -");
            lblSubtotal.setText("Rp 0");
            lblDiskon.setText("Rp 0");
            lblTotal.setText("Rp 0");
            lblKembalian.setText("Rp 0");
            return;
        }
        lblNoTrx.setText("No TRX: " + transaksiAktif.getNoTransaksi());
        for (DetailTransaksi dt : transaksiAktif.getItems()) {
            modelKeranjang.addRow(new Object[]{
                dt.getBarang().getKode(), dt.getBarang().getNama(),
                String.format("%,.0f", dt.getHargaSatuan()), dt.getJumlah(),
                String.format("%,.0f", dt.getSubtotal())
            });
        }
        lblSubtotal.setText(String.format("Rp %,.0f", transaksiAktif.getSubtotal()));
        lblDiskon.setText(String.format("Rp %,.0f", transaksiAktif.getDiskon()));
        lblTotal.setText(String.format("Rp %,.0f", transaksiAktif.getTotal()));
        lblKembalian.setText(String.format("Rp %,.0f", transaksiAktif.getKembalian()));
    }

    private void refreshRiwayatLokal() {
        modelRiwayatLokal.setRowCount(0);
        for (Transaksi t : service.getAntreanKirim().getDaftarLokal()) {
            modelRiwayatLokal.addRow(new Object[]{
                t.getNoTransaksi(), t.getWaktuFormatted(),
                String.format("%,.0f", t.getSubtotal()), String.format("%,.0f", t.getDiskon()),
                String.format("%,.0f", t.getTotal()), t.getPembayaran().getMetode().toUpperCase(),
                t.getStatusKirim(), t.getKunciIdempoten()
            });
        }
    }

    private void refreshRetur() {
        modelReturKasir.setRowCount(0);
        for (Retur r : service.getDaftarRetur()) {
            modelReturKasir.addRow(new Object[]{
                r.getNoRetur(), r.getTransaksi().getNoTransaksi(), r.getBarang().getNama(),
                r.getJumlah(), r.getAlasan(), r.getTindakan(),
                r.isLayakJual() ? "Ya" : "Tidak", r.getStatus().toUpperCase()
            });
        }
    }

    private void refreshShiftTable() {
        modelRiwayatShift.setRowCount(0);
        for (Shift s : service.getDaftarShift()) {
            modelRiwayatShift.addRow(new Object[]{
                s.getId(), s.getNamaKasir(), s.getWaktuBukaFormatted(), s.getWaktuTutupFormatted(),
                String.format("%,.0f", s.getModalAwal()), String.format("%,.0f", s.getPenjualanTunai()),
                String.format("%,.0f", s.getPenjualanQris()), String.format("%,.0f", s.getPenjualanTransfer()),
                s.isTerkunci() ? String.format("%,.0f", s.getUangFisik()) : "-",
                s.isTerkunci() ? String.format("%,.0f", s.getSelisih()) : "-",
                s.isTerkunci() ? "TERKUNCI" : "AKTIF"
            });
        }
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        pnlTop = new javax.swing.JPanel();
        lblTitle = new javax.swing.JLabel();
        lblStatusJaringan = new javax.swing.JLabel();
        btnToggleJaringan = new javax.swing.JButton();
        btnLogout = new javax.swing.JButton();
        lblBannerShift = new javax.swing.JLabel();
        tabKasir = new javax.swing.JTabbedPane();
        pnlTabTransaksi = new javax.swing.JPanel();
        pnlPilihBarang = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        txtCariBarang = new javax.swing.JTextField();
        cmbBarang = new javax.swing.JComboBox();
        jLabel2 = new javax.swing.JLabel();
        spnQty = new javax.swing.JSpinner();
        btnTambahItem = new javax.swing.JButton();
        btnUbahQty = new javax.swing.JButton();
        btnBatalItem = new javax.swing.JButton();
        jScrollPane1 = new javax.swing.JScrollPane();
        tblKeranjang = new javax.swing.JTable();
        pnlBayar = new javax.swing.JPanel();
        lblNoTrx = new javax.swing.JLabel();
        jLabel3 = new javax.swing.JLabel();
        lblSubtotal = new javax.swing.JLabel();
        jLabel4 = new javax.swing.JLabel();
        lblDiskon = new javax.swing.JLabel();
        jLabel5 = new javax.swing.JLabel();
        lblTotal = new javax.swing.JLabel();
        jLabel6 = new javax.swing.JLabel();
        cmbMetode = new javax.swing.JComboBox();
        jLabel7 = new javax.swing.JLabel();
        txtNominalBayar = new javax.swing.JTextField();
        jLabel8 = new javax.swing.JLabel();
        lblKembalian = new javax.swing.JLabel();
        btnProsesBayar = new javax.swing.JButton();
        btnSimpanStruk = new javax.swing.JButton();
        jScrollPane2 = new javax.swing.JScrollPane();
        txtStrukPreview = new javax.swing.JTextArea();
        pnlTabSinkronisasi = new javax.swing.JPanel();
        btnKirimUlangManual = new javax.swing.JButton();
        btnSimulasiResponsHilang = new javax.swing.JButton();
        jScrollPane3 = new javax.swing.JScrollPane();
        tblRiwayatLokal = new javax.swing.JTable();
        pnlTabRetur = new javax.swing.JPanel();
        pnlFormRetur = new javax.swing.JPanel();
        jLabel9 = new javax.swing.JLabel();
        txtNoTrxRetur = new javax.swing.JTextField();
        jLabel10 = new javax.swing.JLabel();
        txtKodeBarangRetur = new javax.swing.JTextField();
        jLabel11 = new javax.swing.JLabel();
        txtQtyRetur = new javax.swing.JTextField();
        jLabel12 = new javax.swing.JLabel();
        txtAlasanRetur = new javax.swing.JTextField();
        cmbTindakanRetur = new javax.swing.JComboBox();
        chkLayakJual = new javax.swing.JCheckBox();
        btnKirimRetur = new javax.swing.JButton();
        jScrollPane4 = new javax.swing.JScrollPane();
        tblReturKasir = new javax.swing.JTable();
        pnlTabShift = new javax.swing.JPanel();
        pnlBukaShift = new javax.swing.JPanel();
        jLabel13 = new javax.swing.JLabel();
        txtNamaKasirShift = new javax.swing.JTextField();
        jLabel14 = new javax.swing.JLabel();
        txtModalAwal = new javax.swing.JTextField();
        btnBukaShift = new javax.swing.JButton();
        pnlTutupShift = new javax.swing.JPanel();
        lblRekapTutupShift = new javax.swing.JLabel();
        jLabel15 = new javax.swing.JLabel();
        txtUangFisik = new javax.swing.JTextField();
        jLabel16 = new javax.swing.JLabel();
        txtCatatanShift = new javax.swing.JTextField();
        btnTutupShift = new javax.swing.JButton();
        jScrollPane5 = new javax.swing.JScrollPane();
        tblRiwayatShift = new javax.swing.JTable();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setTitle("Kasir POS - Toko Sinar Mart");

        pnlTop.setBackground(new java.awt.Color(255, 255, 255));
        pnlTop.setBorder(javax.swing.BorderFactory.createEtchedBorder());

        lblTitle.setText("MODUL KASIR - TOKO SINAR MART");

        lblStatusJaringan.setText("JARINGAN: ONLINE");

        btnToggleJaringan.setText("Simulasi Putus Koneksi (Offline)");
        btnToggleJaringan.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnToggleJaringanActionPerformed(evt);
            }
        });

        btnLogout.setText("Logout / Ganti Akun");
        btnLogout.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnLogoutActionPerformed(evt);
            }
        });

        lblBannerShift.setBackground(new java.awt.Color(255, 255, 255));
        lblBannerShift.setText("Status Shift...");

        javax.swing.GroupLayout pnlTopLayout = new javax.swing.GroupLayout(pnlTop);
        pnlTop.setLayout(pnlTopLayout);
        pnlTopLayout.setHorizontalGroup(
            pnlTopLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlTopLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(pnlTopLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(pnlTopLayout.createSequentialGroup()
                        .addComponent(lblTitle)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(lblStatusJaringan)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(btnToggleJaringan)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btnLogout))
                    .addComponent(lblBannerShift, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addContainerGap())
        );
        pnlTopLayout.setVerticalGroup(
            pnlTopLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlTopLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(pnlTopLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblTitle)
                    .addComponent(lblStatusJaringan)
                    .addComponent(btnToggleJaringan)
                    .addComponent(btnLogout))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(lblBannerShift)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        tabKasir.setBackground(new java.awt.Color(255, 255, 255));

        pnlTabTransaksi.setBackground(new java.awt.Color(255, 255, 255));

        pnlPilihBarang.setBackground(new java.awt.Color(255, 255, 255));
        pnlPilihBarang.setBorder(javax.swing.BorderFactory.createTitledBorder("Cari & Pilih Barang"));

        jLabel1.setText("Cari:");

        txtCariBarang.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                txtCariBarangKeyReleased(evt);
            }
        });

        jLabel2.setText("Qty:");

        btnTambahItem.setText("Tambah");
        btnTambahItem.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnTambahItemActionPerformed(evt);
            }
        });

        btnUbahQty.setText("Ubah Qty");
        btnUbahQty.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnUbahQtyActionPerformed(evt);
            }
        });

        btnBatalItem.setText("Batalkan Barang");
        btnBatalItem.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnBatalItemActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout pnlPilihBarangLayout = new javax.swing.GroupLayout(pnlPilihBarang);
        pnlPilihBarang.setLayout(pnlPilihBarangLayout);
        pnlPilihBarangLayout.setHorizontalGroup(
            pnlPilihBarangLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlPilihBarangLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel1)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(txtCariBarang, javax.swing.GroupLayout.PREFERRED_SIZE, 95, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(cmbBarang, 0, 270, Short.MAX_VALUE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jLabel2)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(spnQty, javax.swing.GroupLayout.PREFERRED_SIZE, 55, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(btnTambahItem)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(btnUbahQty)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(btnBatalItem)
                .addContainerGap())
        );
        pnlPilihBarangLayout.setVerticalGroup(
            pnlPilihBarangLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlPilihBarangLayout.createSequentialGroup()
                .addGroup(pnlPilihBarangLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel1)
                    .addComponent(txtCariBarang, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(cmbBarang, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel2)
                    .addComponent(spnQty, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnTambahItem)
                    .addComponent(btnUbahQty)
                    .addComponent(btnBatalItem))
                .addGap(0, 6, Short.MAX_VALUE))
        );

        jScrollPane1.setViewportView(tblKeranjang);

        pnlBayar.setBackground(new java.awt.Color(255, 255, 255));
        pnlBayar.setBorder(javax.swing.BorderFactory.createTitledBorder("Pembayaran & Struk"));

        lblNoTrx.setText("No TRX: -");

        jLabel3.setText("Subtotal:");

        lblSubtotal.setText("Rp 0");

        jLabel4.setText("Diskon 5% (>100rb):");

        lblDiskon.setText("Rp 0");

        jLabel5.setText("TOTAL:");

        lblTotal.setText("Rp 0");

        jLabel6.setText("Metode:");

        cmbMetode.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "Tunai", "QRIS", "Transfer" }));

        jLabel7.setText("Nominal Bayar:");

        jLabel8.setText("Kembalian:");

        lblKembalian.setText("Rp 0");

        btnProsesBayar.setText("Bayar & Simpan");
        btnProsesBayar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnProsesBayarActionPerformed(evt);
            }
        });

        btnSimpanStruk.setText("Simpan Struk (.txt)");
        btnSimpanStruk.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnSimpanStrukActionPerformed(evt);
            }
        });

        jScrollPane2.setViewportView(txtStrukPreview);

        javax.swing.GroupLayout pnlBayarLayout = new javax.swing.GroupLayout(pnlBayar);
        pnlBayar.setLayout(pnlBayarLayout);
        pnlBayarLayout.setHorizontalGroup(
            pnlBayarLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlBayarLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(pnlBayarLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jScrollPane2, javax.swing.GroupLayout.DEFAULT_SIZE, 265, Short.MAX_VALUE)
                    .addComponent(btnProsesBayar, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(btnSimpanStruk, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addGroup(pnlBayarLayout.createSequentialGroup()
                        .addComponent(jLabel3)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(lblSubtotal))
                    .addGroup(pnlBayarLayout.createSequentialGroup()
                        .addComponent(jLabel4)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(lblDiskon))
                    .addGroup(pnlBayarLayout.createSequentialGroup()
                        .addComponent(jLabel5)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(lblTotal))
                    .addGroup(pnlBayarLayout.createSequentialGroup()
                        .addComponent(jLabel6)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(cmbMetode, javax.swing.GroupLayout.PREFERRED_SIZE, 120, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(pnlBayarLayout.createSequentialGroup()
                        .addComponent(jLabel7)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(txtNominalBayar, javax.swing.GroupLayout.PREFERRED_SIZE, 120, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(pnlBayarLayout.createSequentialGroup()
                        .addComponent(jLabel8)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(lblKembalian))
                    .addGroup(pnlBayarLayout.createSequentialGroup()
                        .addComponent(lblNoTrx)
                        .addGap(0, 0, Short.MAX_VALUE)))
                .addContainerGap())
        );
        pnlBayarLayout.setVerticalGroup(
            pnlBayarLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlBayarLayout.createSequentialGroup()
                .addComponent(lblNoTrx)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(pnlBayarLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel3)
                    .addComponent(lblSubtotal))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(pnlBayarLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel4)
                    .addComponent(lblDiskon))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(pnlBayarLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel5)
                    .addComponent(lblTotal))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(pnlBayarLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel6)
                    .addComponent(cmbMetode, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(pnlBayarLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel7)
                    .addComponent(txtNominalBayar, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(pnlBayarLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel8)
                    .addComponent(lblKembalian))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(btnProsesBayar, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(btnSimpanStruk)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jScrollPane2, javax.swing.GroupLayout.DEFAULT_SIZE, 353, Short.MAX_VALUE)
                .addContainerGap())
        );

        javax.swing.GroupLayout pnlTabTransaksiLayout = new javax.swing.GroupLayout(pnlTabTransaksi);
        pnlTabTransaksi.setLayout(pnlTabTransaksiLayout);
        pnlTabTransaksiLayout.setHorizontalGroup(
            pnlTabTransaksiLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlTabTransaksiLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(pnlTabTransaksiLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(pnlPilihBarang, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jScrollPane1))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(pnlBayar, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap())
        );
        pnlTabTransaksiLayout.setVerticalGroup(
            pnlTabTransaksiLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlTabTransaksiLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(pnlTabTransaksiLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(pnlBayar, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addGroup(pnlTabTransaksiLayout.createSequentialGroup()
                        .addComponent(pnlPilihBarang, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 0, Short.MAX_VALUE)))
                .addContainerGap())
        );

        tabKasir.addTab("1. Transaksi Penjualan", pnlTabTransaksi);

        pnlTabSinkronisasi.setBackground(new java.awt.Color(255, 255, 255));

        btnKirimUlangManual.setText("Kirim Ulang Antrean Sekarang (Idempoten)");
        btnKirimUlangManual.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnKirimUlangManualActionPerformed(evt);
            }
        });

        btnSimulasiResponsHilang.setText("Simulasi Respons Server Hilang (Uji Bukti 2)");
        btnSimulasiResponsHilang.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnSimulasiResponsHilangActionPerformed(evt);
            }
        });

        jScrollPane3.setViewportView(tblRiwayatLokal);

        javax.swing.GroupLayout pnlTabSinkronisasiLayout = new javax.swing.GroupLayout(pnlTabSinkronisasi);
        pnlTabSinkronisasi.setLayout(pnlTabSinkronisasiLayout);
        pnlTabSinkronisasiLayout.setHorizontalGroup(
            pnlTabSinkronisasiLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlTabSinkronisasiLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(pnlTabSinkronisasiLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jScrollPane3, javax.swing.GroupLayout.DEFAULT_SIZE, 1090, Short.MAX_VALUE)
                    .addGroup(pnlTabSinkronisasiLayout.createSequentialGroup()
                        .addComponent(btnKirimUlangManual)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btnSimulasiResponsHilang)
                        .addGap(0, 0, Short.MAX_VALUE)))
                .addContainerGap())
        );
        pnlTabSinkronisasiLayout.setVerticalGroup(
            pnlTabSinkronisasiLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlTabSinkronisasiLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(pnlTabSinkronisasiLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnKirimUlangManual)
                    .addComponent(btnSimulasiResponsHilang))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jScrollPane3, javax.swing.GroupLayout.DEFAULT_SIZE, 584, Short.MAX_VALUE)
                .addContainerGap())
        );

        tabKasir.addTab("2. Riwayat & Sinkronisasi Antrean", pnlTabSinkronisasi);

        pnlTabRetur.setBackground(new java.awt.Color(255, 255, 255));

        pnlFormRetur.setBackground(new java.awt.Color(255, 255, 255));
        pnlFormRetur.setBorder(javax.swing.BorderFactory.createTitledBorder("Ajukan Retur Pelanggan (Aturan 7: Maksimal 2 Hari + No Struk)"));

        jLabel9.setText("No Transaksi:");

        jLabel10.setText("Kode Barang:");

        txtKodeBarangRetur.setText("B003");
        txtKodeBarangRetur.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtKodeBarangReturActionPerformed(evt);
            }
        });

        jLabel11.setText("Qty:");

        txtQtyRetur.setText("1");

        jLabel12.setText("Alasan:");

        txtAlasanRetur.setText("Kemasan bocor");

        cmbTindakanRetur.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "uang_kembali", "tukar_barang" }));

        chkLayakJual.setText("Barang Layak Jual");

        btnKirimRetur.setText("Ajukan ke Pemilik");
        btnKirimRetur.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnKirimReturActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout pnlFormReturLayout = new javax.swing.GroupLayout(pnlFormRetur);
        pnlFormRetur.setLayout(pnlFormReturLayout);
        pnlFormReturLayout.setHorizontalGroup(
            pnlFormReturLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlFormReturLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(pnlFormReturLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addGroup(pnlFormReturLayout.createSequentialGroup()
                        .addComponent(jLabel9)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(txtNoTrxRetur, javax.swing.GroupLayout.PREFERRED_SIZE, 135, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(pnlFormReturLayout.createSequentialGroup()
                        .addGroup(pnlFormReturLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jLabel10)
                            .addComponent(jLabel11))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(pnlFormReturLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(pnlFormReturLayout.createSequentialGroup()
                                .addComponent(txtQtyRetur, javax.swing.GroupLayout.PREFERRED_SIZE, 35, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(0, 0, Short.MAX_VALUE))
                            .addComponent(txtKodeBarangRetur))))
                .addGap(85, 85, 85)
                .addGroup(pnlFormReturLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(pnlFormReturLayout.createSequentialGroup()
                        .addComponent(jLabel12)
                        .addGap(18, 18, 18)
                        .addComponent(txtAlasanRetur, javax.swing.GroupLayout.DEFAULT_SIZE, 219, Short.MAX_VALUE)
                        .addGap(492, 492, 492))
                    .addGroup(pnlFormReturLayout.createSequentialGroup()
                        .addComponent(cmbTindakanRetur, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                    .addGroup(pnlFormReturLayout.createSequentialGroup()
                        .addComponent(chkLayakJual)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(btnKirimRetur)
                        .addGap(22, 22, 22))))
        );
        pnlFormReturLayout.setVerticalGroup(
            pnlFormReturLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlFormReturLayout.createSequentialGroup()
                .addGroup(pnlFormReturLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel9)
                    .addComponent(txtNoTrxRetur, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel12)
                    .addComponent(txtAlasanRetur, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(27, 27, 27)
                .addGroup(pnlFormReturLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel10)
                    .addComponent(txtKodeBarangRetur, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(cmbTindakanRetur, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGroup(pnlFormReturLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(pnlFormReturLayout.createSequentialGroup()
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addGroup(pnlFormReturLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jLabel11, javax.swing.GroupLayout.Alignment.TRAILING)
                            .addComponent(txtQtyRetur, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addContainerGap())
                    .addGroup(pnlFormReturLayout.createSequentialGroup()
                        .addGap(18, 18, 18)
                        .addGroup(pnlFormReturLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(chkLayakJual)
                            .addComponent(btnKirimRetur))
                        .addContainerGap(20, Short.MAX_VALUE))))
        );

        jScrollPane4.setViewportView(tblReturKasir);

        javax.swing.GroupLayout pnlTabReturLayout = new javax.swing.GroupLayout(pnlTabRetur);
        pnlTabRetur.setLayout(pnlTabReturLayout);
        pnlTabReturLayout.setHorizontalGroup(
            pnlTabReturLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlTabReturLayout.createSequentialGroup()
                .addGap(17, 17, 17)
                .addGroup(pnlTabReturLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(pnlFormRetur, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jScrollPane4))
                .addContainerGap())
        );
        pnlTabReturLayout.setVerticalGroup(
            pnlTabReturLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlTabReturLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(pnlFormRetur, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(36, 36, 36)
                .addComponent(jScrollPane4, javax.swing.GroupLayout.PREFERRED_SIZE, 235, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(193, Short.MAX_VALUE))
        );

        tabKasir.addTab("3. Pengajuan Retur", pnlTabRetur);

        pnlTabShift.setBackground(new java.awt.Color(255, 255, 255));

        pnlBukaShift.setBackground(new java.awt.Color(255, 255, 255));
        pnlBukaShift.setBorder(javax.swing.BorderFactory.createTitledBorder("Buka Shift Kasir (Aturan 9: Satu Shift Aktif per Kasir)"));

        jLabel13.setText("Nama Kasir:");

        txtNamaKasirShift.setText("Rina");

        jLabel14.setText("Modal Awal Laci (Rp):");

        txtModalAwal.setText("200000");

        btnBukaShift.setText("Buka Shift Sekarang");
        btnBukaShift.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnBukaShiftActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout pnlBukaShiftLayout = new javax.swing.GroupLayout(pnlBukaShift);
        pnlBukaShift.setLayout(pnlBukaShiftLayout);
        pnlBukaShiftLayout.setHorizontalGroup(
            pnlBukaShiftLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, pnlBukaShiftLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(pnlBukaShiftLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addGroup(javax.swing.GroupLayout.Alignment.LEADING, pnlBukaShiftLayout.createSequentialGroup()
                        .addComponent(jLabel14)
                        .addGap(18, 18, 18)
                        .addComponent(txtModalAwal, javax.swing.GroupLayout.DEFAULT_SIZE, 235, Short.MAX_VALUE))
                    .addGroup(javax.swing.GroupLayout.Alignment.LEADING, pnlBukaShiftLayout.createSequentialGroup()
                        .addComponent(jLabel13)
                        .addGap(71, 71, 71)
                        .addComponent(txtNamaKasirShift))
                    .addGroup(pnlBukaShiftLayout.createSequentialGroup()
                        .addGap(0, 0, Short.MAX_VALUE)
                        .addComponent(btnBukaShift)))
                .addGap(39, 39, 39))
        );
        pnlBukaShiftLayout.setVerticalGroup(
            pnlBukaShiftLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlBukaShiftLayout.createSequentialGroup()
                .addGap(26, 26, 26)
                .addGroup(pnlBukaShiftLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel13)
                    .addComponent(txtNamaKasirShift, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGroup(pnlBukaShiftLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel14)
                    .addComponent(txtModalAwal, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(19, 19, 19)
                .addComponent(btnBukaShift)
                .addGap(23, 23, 23))
        );

        pnlTutupShift.setBackground(new java.awt.Color(255, 255, 255));
        pnlTutupShift.setBorder(javax.swing.BorderFactory.createTitledBorder("Tutup Shift & Cocokkan Uang Fisik Laci (P6)"));

        lblRekapTutupShift.setText("Rekap Shift Aktif...");

        jLabel15.setText("Uang Fisik di Laci (Rp):");

        jLabel16.setText("Catatan Klarifikasi Selisih:");

        txtCatatanShift.setText("-");

        btnTutupShift.setText("Tutup & Kunci Shift");
        btnTutupShift.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnTutupShiftActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout pnlTutupShiftLayout = new javax.swing.GroupLayout(pnlTutupShift);
        pnlTutupShift.setLayout(pnlTutupShiftLayout);
        pnlTutupShiftLayout.setHorizontalGroup(
            pnlTutupShiftLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlTutupShiftLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(pnlTutupShiftLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblRekapTutupShift, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addGroup(pnlTutupShiftLayout.createSequentialGroup()
                        .addGroup(pnlTutupShiftLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                            .addComponent(btnTutupShift)
                            .addGroup(pnlTutupShiftLayout.createSequentialGroup()
                                .addGroup(pnlTutupShiftLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(jLabel16)
                                    .addComponent(jLabel15))
                                .addGap(18, 18, 18)
                                .addGroup(pnlTutupShiftLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                                    .addComponent(txtCatatanShift, javax.swing.GroupLayout.DEFAULT_SIZE, 250, Short.MAX_VALUE)
                                    .addComponent(txtUangFisik))))
                        .addGap(0, 20, Short.MAX_VALUE)))
                .addContainerGap())
        );
        pnlTutupShiftLayout.setVerticalGroup(
            pnlTutupShiftLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlTutupShiftLayout.createSequentialGroup()
                .addComponent(lblRekapTutupShift)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(pnlTutupShiftLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel15)
                    .addComponent(txtUangFisik, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(24, 24, 24)
                .addGroup(pnlTutupShiftLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel16)
                    .addComponent(txtCatatanShift, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(34, 34, 34)
                .addComponent(btnTutupShift)
                .addGap(0, 36, Short.MAX_VALUE))
        );

        jScrollPane5.setViewportView(tblRiwayatShift);

        javax.swing.GroupLayout pnlTabShiftLayout = new javax.swing.GroupLayout(pnlTabShift);
        pnlTabShift.setLayout(pnlTabShiftLayout);
        pnlTabShiftLayout.setHorizontalGroup(
            pnlTabShiftLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlTabShiftLayout.createSequentialGroup()
                .addContainerGap(70, Short.MAX_VALUE)
                .addComponent(pnlBukaShift, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(59, 59, 59)
                .addComponent(pnlTutupShift, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(105, 105, 105))
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, pnlTabShiftLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jScrollPane5)
                .addContainerGap())
        );
        pnlTabShiftLayout.setVerticalGroup(
            pnlTabShiftLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlTabShiftLayout.createSequentialGroup()
                .addGap(47, 47, 47)
                .addGroup(pnlTabShiftLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(pnlTutupShift, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(pnlBukaShift, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addGap(43, 43, 43)
                .addComponent(jScrollPane5, javax.swing.GroupLayout.DEFAULT_SIZE, 323, Short.MAX_VALUE))
        );

        tabKasir.addTab("4. Buka / Tutup Shift", pnlTabShift);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(pnlTop, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(tabKasir))
                .addContainerGap())
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(pnlTop, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(tabKasir)
                .addContainerGap())
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void btnToggleJaringanActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnToggleJaringanActionPerformed
        boolean statusBaru = !service.getServer().isOnline();
        service.getServer().setOnline(statusBaru);
        updateStatusJaringan();
        if (statusBaru) {
            int terkirim = service.getAntreanKirim().kirimSemuaAntrean();
            refreshSemua();
            JOptionPane.showMessageDialog(this, "Jaringan kembali ONLINE! " + terkirim + " transaksi antrean terkirim tanpa duplikasi.");
        }
    }//GEN-LAST:event_btnToggleJaringanActionPerformed

    private void btnLogoutActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnLogoutActionPerformed
        service.logout();
        new LoginFrame().setVisible(true);
        this.dispose();
    }//GEN-LAST:event_btnLogoutActionPerformed

    private void txtCariBarangKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtCariBarangKeyReleased
        muatComboBarang();
    }//GEN-LAST:event_txtCariBarangKeyReleased

    private void btnTambahItemActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnTambahItemActionPerformed
        try {
            if (transaksiAktif == null) transaksiAktif = service.buatTransaksiBaru();
            Barang b = (Barang) cmbBarang.getSelectedItem();
            if (b == null) return;
            transaksiAktif.tambahItem(b, (Integer) spnQty.getValue());
            refreshKeranjang();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Validasi Barang", JOptionPane.ERROR_MESSAGE);
        }
    }//GEN-LAST:event_btnTambahItemActionPerformed

    private void btnUbahQtyActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnUbahQtyActionPerformed
        try {
            int row = tblKeranjang.getSelectedRow();
            if (row < 0 || transaksiAktif == null) return;
            String val = JOptionPane.showInputDialog(this, "Masukkan Qty baru:");
            if (val != null) {
                transaksiAktif.ubahJumlahItem(row, Integer.parseInt(val.trim()));
                refreshKeranjang();
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Gagal Ubah Qty", JOptionPane.ERROR_MESSAGE);
        }
    }//GEN-LAST:event_btnUbahQtyActionPerformed

    private void btnBatalItemActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnBatalItemActionPerformed
        try {
            int row = tblKeranjang.getSelectedRow();
            if (row < 0 || transaksiAktif == null) return;
            transaksiAktif.hapusItem(row);
            refreshKeranjang();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Gagal Batalkan Item", JOptionPane.ERROR_MESSAGE);
        }
    }//GEN-LAST:event_btnBatalItemActionPerformed

    private void btnProsesBayarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnProsesBayarActionPerformed
        try {
            if (transaksiAktif == null || transaksiAktif.getItems().isEmpty()) {
                JOptionPane.showMessageDialog(this, "Keranjang masih kosong!");
                return;
            }
            String metode = cmbMetode.getSelectedItem().toString();
            Pembayaran p;
            if ("Tunai".equalsIgnoreCase(metode)) {
                double bayar = Double.parseDouble(txtNominalBayar.getText().trim());
                p = new PembayaranTunai(bayar);
            } else {
                int ok = JOptionPane.showConfirmDialog(this, "Konfirmasi bukti pembayaran " + metode + " sudah diterima?", "Verifikasi Non-Tunai", JOptionPane.YES_NO_OPTION);
                p = new PembayaranNonTunai(metode, transaksiAktif.getTotal(), ok == JOptionPane.YES_OPTION);
            }
            service.selesaikanTransaksi(transaksiAktif, p);
            strukTerakhir = new Struk(transaksiAktif);
            txtStrukPreview.setText(strukTerakhir.generateTeksStruk());
            txtNoTrxRetur.setText(transaksiAktif.getNoTransaksi());

            JOptionPane.showMessageDialog(this,
                "Transaksi Lunas! Kembalian: Rp " + String.format("%,.0f", transaksiAktif.getKembalian())
                + (service.getServer().isOnline() ? "\nStatus: Terkirim ke Server" : "\nStatus: Disimpan Lokal (OFFLINE)"));

            txtNominalBayar.setText("");
            transaksiAktif = service.buatTransaksiBaru();
            refreshSemua();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Validasi Pembayaran", JOptionPane.ERROR_MESSAGE);
        }
    }//GEN-LAST:event_btnProsesBayarActionPerformed

    private void btnSimpanStrukActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSimpanStrukActionPerformed
        if (strukTerakhir == null) {
            JOptionPane.showMessageDialog(this, "Belum ada transaksi lunas untuk dicetak.");
            return;
        }
        try {
            String file = strukTerakhir.simpanKeFileTxt("struk_output");
            JOptionPane.showMessageDialog(this, "Struk berhasil disimpan ke: " + file);
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Gagal simpan struk: " + ex.getMessage());
        }
    }//GEN-LAST:event_btnSimpanStrukActionPerformed

    private void btnKirimUlangManualActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnKirimUlangManualActionPerformed
        int n = service.getAntreanKirim().kirimSemuaAntrean();
        refreshSemua();
        JOptionPane.showMessageDialog(this, "Sinkronisasi selesai. Transaksi baru masuk server: " + n + " (Duplikat otomatis ditolak via kunci idempoten).");
    }//GEN-LAST:event_btnKirimUlangManualActionPerformed

    private void btnSimulasiResponsHilangActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSimulasiResponsHilangActionPerformed
        service.getServer().setSimulasiResponsHilang(true);
        JOptionPane.showMessageDialog(this, "Simulasi diaktifkan: Transaksi berikutnya saat ONLINE akan diterima server tetapi ACK hilang di jaringan (uji anti-duplikat).");
    }//GEN-LAST:event_btnSimulasiResponsHilangActionPerformed

    private void btnKirimReturActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnKirimReturActionPerformed
        try {
            Retur r = service.ajukanRetur(
                txtNoTrxRetur.getText(),
                txtKodeBarangRetur.getText().trim(),
                Integer.parseInt(txtQtyRetur.getText().trim()),
                txtAlasanRetur.getText(),
                cmbTindakanRetur.getSelectedItem().toString(),
                chkLayakJual.isSelected()
            );
            refreshSemua();
            JOptionPane.showMessageDialog(this, "Retur " + r.getNoRetur() + " berhasil diajukan! Menunggu persetujuan Pemilik.");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Retur Ditolak", JOptionPane.ERROR_MESSAGE);
        }
    }//GEN-LAST:event_btnKirimReturActionPerformed

    private void btnBukaShiftActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnBukaShiftActionPerformed
        try {
            service.bukaShift(txtNamaKasirShift.getText().trim(), Double.parseDouble(txtModalAwal.getText().trim()));
            transaksiAktif = service.buatTransaksiBaru();
            refreshSemua();
            JOptionPane.showMessageDialog(this, "Shift kasir berhasil dibuka!");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Gagal Buka Shift", JOptionPane.ERROR_MESSAGE);
        }
    }//GEN-LAST:event_btnBukaShiftActionPerformed

    private void btnTutupShiftActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnTutupShiftActionPerformed
        try {
            Shift s = service.getShiftAktifKasir();
            if (s == null) return;
            double fisik = Double.parseDouble(txtUangFisik.getText().trim());
            double selisih = fisik - s.getUangSeharusnya();
            service.tutupShiftAktif(fisik, txtCatatanShift.getText());
            transaksiAktif = null;
            txtUangFisik.setText("");
            refreshSemua();
            JOptionPane.showMessageDialog(this, String.format("Shift ditutup & dikunci!\nUang Fisik: Rp%,.0f\nSelisih Kas: Rp%,.0f", fisik, selisih));
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Gagal Tutup Shift", JOptionPane.ERROR_MESSAGE);
        }
    }//GEN-LAST:event_btnTutupShiftActionPerformed

    private void txtKodeBarangReturActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtKodeBarangReturActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtKodeBarangReturActionPerformed

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnBatalItem;
    private javax.swing.JButton btnBukaShift;
    private javax.swing.JButton btnKirimRetur;
    private javax.swing.JButton btnKirimUlangManual;
    private javax.swing.JButton btnLogout;
    private javax.swing.JButton btnProsesBayar;
    private javax.swing.JButton btnSimpanStruk;
    private javax.swing.JButton btnSimulasiResponsHilang;
    private javax.swing.JButton btnTambahItem;
    private javax.swing.JButton btnToggleJaringan;
    private javax.swing.JButton btnTutupShift;
    private javax.swing.JButton btnUbahQty;
    private javax.swing.JCheckBox chkLayakJual;
    private javax.swing.JComboBox cmbBarang;
    private javax.swing.JComboBox cmbMetode;
    private javax.swing.JComboBox cmbTindakanRetur;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel10;
    private javax.swing.JLabel jLabel11;
    private javax.swing.JLabel jLabel12;
    private javax.swing.JLabel jLabel13;
    private javax.swing.JLabel jLabel14;
    private javax.swing.JLabel jLabel15;
    private javax.swing.JLabel jLabel16;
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
    private javax.swing.JScrollPane jScrollPane5;
    private javax.swing.JLabel lblBannerShift;
    private javax.swing.JLabel lblDiskon;
    private javax.swing.JLabel lblKembalian;
    private javax.swing.JLabel lblNoTrx;
    private javax.swing.JLabel lblRekapTutupShift;
    private javax.swing.JLabel lblStatusJaringan;
    private javax.swing.JLabel lblSubtotal;
    private javax.swing.JLabel lblTitle;
    private javax.swing.JLabel lblTotal;
    private javax.swing.JPanel pnlBayar;
    private javax.swing.JPanel pnlBukaShift;
    private javax.swing.JPanel pnlFormRetur;
    private javax.swing.JPanel pnlPilihBarang;
    private javax.swing.JPanel pnlTabRetur;
    private javax.swing.JPanel pnlTabShift;
    private javax.swing.JPanel pnlTabSinkronisasi;
    private javax.swing.JPanel pnlTabTransaksi;
    private javax.swing.JPanel pnlTop;
    private javax.swing.JPanel pnlTutupShift;
    private javax.swing.JSpinner spnQty;
    private javax.swing.JTabbedPane tabKasir;
    private javax.swing.JTable tblKeranjang;
    private javax.swing.JTable tblReturKasir;
    private javax.swing.JTable tblRiwayatLokal;
    private javax.swing.JTable tblRiwayatShift;
    private javax.swing.JTextField txtAlasanRetur;
    private javax.swing.JTextField txtCariBarang;
    private javax.swing.JTextField txtCatatanShift;
    private javax.swing.JTextField txtKodeBarangRetur;
    private javax.swing.JTextField txtModalAwal;
    private javax.swing.JTextField txtNamaKasirShift;
    private javax.swing.JTextField txtNoTrxRetur;
    private javax.swing.JTextField txtNominalBayar;
    private javax.swing.JTextField txtQtyRetur;
    private javax.swing.JTextArea txtStrukPreview;
    private javax.swing.JTextField txtUangFisik;
    // End of variables declaration//GEN-END:variables
}
