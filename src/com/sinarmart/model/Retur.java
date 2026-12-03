package com.sinarmart.model;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

public class Retur {
    private String noRetur;
    private Transaksi transaksi;
    private Barang barang;
    private int jumlah;
    private String alasan;
    private String tindakan;
    private boolean layakJual;
    private String status;

    public Retur(String noRetur, Transaksi transaksi, Barang barang, int jumlah,
                 String alasan, String tindakan, boolean layakJual) {
        if (transaksi == null || !transaksi.isLunas()) {
            throw new IllegalArgumentException("Aturan 7: Nomor transaksi sah wajib disertakan!");
        }
        long hariSelisih = ChronoUnit.DAYS.between(transaksi.getWaktu(), LocalDateTime.now());
        if (hariSelisih > 2) {
            throw new IllegalStateException("Aturan 7: Batas waktu retur maksimal 2 hari setelah pembelian telah kedaluwarsa!");
        }
        this.noRetur = noRetur;
        this.transaksi = transaksi;
        this.barang = barang;
        this.jumlah = jumlah;
        this.alasan = alasan;
        this.tindakan = tindakan;
        this.layakJual = layakJual;
        this.status = "menunggu";
    }

    public void verifikasiPemilik(boolean setuju) {
        if (!"menunggu".equals(status)) throw new IllegalStateException("Retur sudah pernah diverifikasi.");
        if (setuju) {
            this.status = "disetujui";
            if (layakJual) barang.tambahStok(jumlah);
        } else {
            this.status = "ditolak";
        }
    }

    public String getNoRetur() { return noRetur; }
    public Transaksi getTransaksi() { return transaksi; }
    public Barang getBarang() { return barang; }
    public int getJumlah() { return jumlah; }
    public String getAlasan() { return alasan; }
    public String getTindakan() { return tindakan; }
    public boolean isLayakJual() { return layakJual; }
    public String getStatus() { return status; }
}
