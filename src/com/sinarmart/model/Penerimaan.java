package com.sinarmart.model;

import java.time.LocalDate;

public class Penerimaan {
    private String noFaktur;
    private String pemasok;
    private LocalDate tanggal;
    private Barang barang;
    private int jumlahFaktur;
    private int jumlahBaik;
    private int jumlahRusak;
    private String statusBayar;
    private String jatuhTempo;
    private String statusVerifikasi;

    public Penerimaan(String noFaktur, String pemasok, Barang barang, int jumlahFaktur,
                      int jumlahBaik, int jumlahRusak, String statusBayar, String jatuhTempo) {
        this.noFaktur = noFaktur;
        this.pemasok = pemasok;
        this.tanggal = LocalDate.now();
        this.barang = barang;
        this.jumlahFaktur = jumlahFaktur;
        this.jumlahBaik = jumlahBaik;
        this.jumlahRusak = jumlahRusak;
        this.statusBayar = statusBayar;
        this.jatuhTempo = jatuhTempo;
        this.statusVerifikasi = "menunggu";
    }

    public void verifikasiPemilik(boolean setuju) {
        if (!"menunggu".equals(statusVerifikasi)) throw new IllegalStateException("Faktur penerimaan ini sudah diverifikasi!");
        if (setuju) {
            this.statusVerifikasi = "disetujui";
            barang.tambahStok(jumlahBaik);
        } else {
            this.statusVerifikasi = "ditolak";
        }
    }

    public String getNoFaktur() { return noFaktur; }
    public String getPemasok() { return pemasok; }
    public LocalDate getTanggal() { return tanggal; }
    public Barang getBarang() { return barang; }
    public int getJumlahFaktur() { return jumlahFaktur; }
    public int getJumlahBaik() { return jumlahBaik; }
    public int getJumlahRusak() { return jumlahRusak; }
    public String getStatusBayar() { return statusBayar; }
    public String getJatuhTempo() { return jatuhTempo; }
    public String getStatusVerifikasi() { return statusVerifikasi; }
}
