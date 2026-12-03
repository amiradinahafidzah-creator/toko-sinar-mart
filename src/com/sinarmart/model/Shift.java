package com.sinarmart.model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class Shift {
    private int id;
    private String namaKasir;
    private LocalDateTime waktuBuka;
    private LocalDateTime waktuTutup;
    private double modalAwal;
    private double penjualanTunai;
    private double penjualanQris;
    private double penjualanTransfer;
    private int jumlahTransaksi;
    private double uangFisik;
    private double selisih;
    private boolean terkunci;
    private String catatanKlarifikasi;

    public Shift(int id, String namaKasir, double modalAwal) {
        if (modalAwal < 0) throw new IllegalArgumentException("Modal awal tidak boleh negatif.");
        this.id = id;
        this.namaKasir = namaKasir;
        this.waktuBuka = LocalDateTime.now();
        this.modalAwal = modalAwal;
        this.terkunci = false;
    }

    public void catatPenjualan(Transaksi trx) {
        if (terkunci) throw new IllegalStateException("Shift sudah ditutup dan terkunci!");
        String m = trx.getPembayaran().getMetode();
        if ("tunai".equalsIgnoreCase(m)) penjualanTunai += trx.getTotal();
        else if ("qris".equalsIgnoreCase(m)) penjualanQris += trx.getTotal();
        else if ("transfer".equalsIgnoreCase(m)) penjualanTransfer += trx.getTotal();
        jumlahTransaksi++;
    }

    public double getUangSeharusnya() { return modalAwal + penjualanTunai; }

    public void tutupShift(double uangFisik, String catatanKlarifikasi) {
        if (terkunci) throw new IllegalStateException("Shift sudah pernah ditutup sebelumnya.");
        this.uangFisik = uangFisik;
        this.selisih = uangFisik - getUangSeharusnya();
        this.waktuTutup = LocalDateTime.now();
        this.catatanKlarifikasi = catatanKlarifikasi;
        this.terkunci = true;
    }

    public int getId() { return id; }
    public String getNamaKasir() { return namaKasir; }
    public LocalDateTime getWaktuBuka() { return waktuBuka; }
    public LocalDateTime getWaktuTutup() { return waktuTutup; }
    public double getModalAwal() { return modalAwal; }
    public double getPenjualanTunai() { return penjualanTunai; }
    public double getPenjualanQris() { return penjualanQris; }
    public double getPenjualanTransfer() { return penjualanTransfer; }
    public int getJumlahTransaksi() { return jumlahTransaksi; }
    public double getUangFisik() { return uangFisik; }
    public double getSelisih() { return selisih; }
    public boolean isTerkunci() { return terkunci; }
    public String getCatatanKlarifikasi() { return catatanKlarifikasi; }
    public String getWaktuBukaFormatted() { return waktuBuka.format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")); }
    public String getWaktuTutupFormatted() { return waktuTutup == null ? "-" : waktuTutup.format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")); }
}
