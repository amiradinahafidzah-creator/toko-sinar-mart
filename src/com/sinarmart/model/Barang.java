package com.sinarmart.model;

public class Barang {
    private String kode;
    private String nama;
    private String kategori;
    private String satuan;
    private double hargaBeli;
    private double hargaJual;
    private int stok;
    private int stokMinimum;
    private boolean aktif;

    public Barang(String kode, String nama, String kategori, String satuan,
                  double hargaBeli, double hargaJual, int stok, int stokMinimum, boolean aktif) {
        if (hargaJual < hargaBeli) {
            throw new IllegalArgumentException("Aturan 1: Harga jual tidak boleh lebih rendah dari harga beli!");
        }
        this.kode = kode;
        this.nama = nama;
        this.kategori = kategori;
        this.satuan = satuan;
        this.hargaBeli = hargaBeli;
        this.hargaJual = hargaJual;
        this.stok = stok;
        this.stokMinimum = stokMinimum;
        this.aktif = aktif;
    }

    public boolean cekStokCukup(int jumlahDiminta) {
        return aktif && stok >= jumlahDiminta && jumlahDiminta > 0;
    }

    public void kurangiStok(int jumlah) {
        if (!cekStokCukup(jumlah)) {
            throw new IllegalStateException("Aturan 2: Stok barang " + nama + " tidak mencukupi (tersedia: " + stok + ").");
        }
        this.stok -= jumlah;
    }

    public void tambahStok(int jumlah) {
        if (jumlah > 0) this.stok += jumlah;
    }

    public boolean isStokMenipis() {
        return aktif && stok <= stokMinimum;
    }

    public String getKode() { return kode; }
    public String getNama() { return nama; }
    public void setNama(String nama) { this.nama = nama; }
    public String getKategori() { return kategori; }
    public void setKategori(String kategori) { this.kategori = kategori; }
    public String getSatuan() { return satuan; }
    public void setSatuan(String satuan) { this.satuan = satuan; }
    public double getHargaBeli() { return hargaBeli; }
    public void setHargaBeli(double hargaBeli) {
        if (this.hargaJual < hargaBeli) {
            throw new IllegalArgumentException("Aturan 1: Harga jual tidak boleh lebih rendah dari harga beli!");
        }
        this.hargaBeli = hargaBeli;
    }
    public double getHargaJual() { return hargaJual; }
    public void setHargaJual(double hargaJual) {
        if (hargaJual < this.hargaBeli) {
            throw new IllegalArgumentException("Aturan 1: Harga jual tidak boleh lebih rendah dari harga beli!");
        }
        this.hargaJual = hargaJual;
    }
    public int getStok() { return stok; }
    public void setStok(int stok) { this.stok = stok; }
    public int getStokMinimum() { return stokMinimum; }
    public void setStokMinimum(int stokMinimum) { this.stokMinimum = stokMinimum; }
    public boolean isAktif() { return aktif; }
    public void setAktif(boolean aktif) { this.aktif = aktif; }

    @Override
    public String toString() {
        return kode + " - " + nama + " (Rp" + String.format("%,.0f", hargaJual) + " | Stok: " + stok + ")";
    }
}
