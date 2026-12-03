package com.sinarmart.model;

public class PembayaranNonTunai extends Pembayaran {
    private boolean buktiTerverifikasi;

    public PembayaranNonTunai(String metode, double totalBelanja, boolean buktiTerverifikasi) {
        super(metode.toLowerCase(), totalBelanja);
        this.buktiTerverifikasi = buktiTerverifikasi;
    }

    @Override
    public void validasi(double totalBelanja) {
        if (!buktiTerverifikasi) {
            throw new IllegalStateException("Bukti pembayaran " + metode.toUpperCase() + " belum dikonfirmasi lunas!");
        }
    }

    @Override
    public double hitungKembalian(double totalBelanja) {
        validasi(totalBelanja);
        return 0.0;
    }
}
