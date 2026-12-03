package com.sinarmart.model;

public class DetailTransaksi {
    private Barang barang;
    private int jumlah;
    private double hargaSatuan;
    private double hargaBeli;

    public DetailTransaksi(Barang barang, int jumlah) {
        if (jumlah <= 0) throw new IllegalArgumentException("Jumlah barang harus lebih dari 0.");
        if (!barang.cekStokCukup(jumlah)) {
            throw new IllegalStateException("Aturan 2: Stok " + barang.getNama() + " tidak mencukupi (Stok: " + barang.getStok() + ").");
        }
        this.barang = barang;
        this.jumlah = jumlah;
        this.hargaSatuan = barang.getHargaJual();
        this.hargaBeli = barang.getHargaBeli();
    }

    public double getSubtotal() { return hargaSatuan * jumlah; }
    public double getLabaKotor() { return (hargaSatuan - hargaBeli) * jumlah; }
    public Barang getBarang() { return barang; }
    public int getJumlah() { return jumlah; }
    public void setJumlah(int jumlah) {
        if (jumlah <= 0) throw new IllegalArgumentException("Jumlah minimal 1.");
        if (!barang.cekStokCukup(jumlah)) {
            throw new IllegalStateException("Aturan 2: Stok tidak mencukupi untuk jumlah " + jumlah);
        }
        this.jumlah = jumlah;
    }
    public double getHargaSatuan() { return hargaSatuan; }
    public double getHargaBeli() { return hargaBeli; }
}
