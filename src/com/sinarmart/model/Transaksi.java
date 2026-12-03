package com.sinarmart.model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

public class Transaksi {
    private String noTransaksi;
    private String kunciIdempoten;
    private Shift shift;
    private String namaKasir;
    private LocalDateTime waktu;
    private List<DetailTransaksi> items;
    private double subtotal;
    private double diskon;
    private double total;
    private Pembayaran pembayaran;
    private double kembalian;
    private boolean lunas;
    private String statusKirim;

    public Transaksi(String noTransaksi, Shift shift, String namaKasir) {
        this.noTransaksi = noTransaksi;
        this.kunciIdempoten = "IDEMP-" + UUID.randomUUID().toString();
        this.shift = shift;
        this.namaKasir = namaKasir;
        this.waktu = LocalDateTime.now();
        this.items = new ArrayList<>();
        this.lunas = false;
        this.statusKirim = "Menunggu kirim";
    }

    public void tambahItem(Barang barang, int jumlah) {
        if (lunas) throw new IllegalStateException("Aturan 6: Transaksi yang sudah lunas tidak boleh diubah!");
        for (DetailTransaksi dt : items) {
            if (dt.getBarang().getKode().equals(barang.getKode())) {
                dt.setJumlah(dt.getJumlah() + jumlah);
                hitungUlang();
                return;
            }
        }
        items.add(new DetailTransaksi(barang, jumlah));
        hitungUlang();
    }

    public void ubahJumlahItem(int index, int jumlahBaru) {
        if (lunas) throw new IllegalStateException("Aturan 6: Transaksi yang sudah lunas tidak boleh diubah!");
        if (index >= 0 && index < items.size()) {
            items.get(index).setJumlah(jumlahBaru);
            hitungUlang();
        }
    }

    public void hapusItem(int index) {
        if (lunas) throw new IllegalStateException("Aturan 6: Transaksi yang sudah lunas tidak boleh diubah!");
        if (index >= 0 && index < items.size()) {
            items.remove(index);
            hitungUlang();
        }
    }

    public void hitungUlang() {
        subtotal = 0;
        for (DetailTransaksi dt : items) subtotal += dt.getSubtotal();
        diskon = (subtotal > 100000.0) ? subtotal * 0.05 : 0.0;
        total = subtotal - diskon;
    }

    public void prosesPembayaran(Pembayaran pembayaran) {
        if (lunas) throw new IllegalStateException("Aturan 6: Transaksi sudah lunas dan tidak dapat diproses ulang!");
        if (items.isEmpty()) throw new IllegalStateException("Keranjang belanja masih kosong!");
        for (DetailTransaksi dt : items) {
            if (!dt.getBarang().cekStokCukup(dt.getJumlah())) {
                throw new IllegalStateException("Aturan 2: Stok " + dt.getBarang().getNama() + " tidak mencukupi!");
            }
        }
        pembayaran.validasi(total);
        this.kembalian = pembayaran.hitungKembalian(total);
        this.pembayaran = pembayaran;
        for (DetailTransaksi dt : items) dt.getBarang().kurangiStok(dt.getJumlah());
        this.lunas = true;
        if (shift != null && !shift.isTerkunci()) shift.catatPenjualan(this);
    }

    public void hapusTransaksi() {
        if (lunas) throw new IllegalStateException("Aturan 6: Transaksi yang sudah lunas tidak boleh dihapus! Koreksi hanya melalui retur.");
        items.clear();
    }

    public String getNoTransaksi() { return noTransaksi; }
    public String getKunciIdempoten() { return kunciIdempoten; }
    public void setKunciIdempoten(String kunciIdempoten) { this.kunciIdempoten = kunciIdempoten; }
    public Shift getShift() { return shift; }
    public String getNamaKasir() { return namaKasir; }
    public LocalDateTime getWaktu() { return waktu; }
    public List<DetailTransaksi> getItems() { return Collections.unmodifiableList(items); }
    public double getSubtotal() { return subtotal; }
    public double getDiskon() { return diskon; }
    public double getTotal() { return total; }
    public Pembayaran getPembayaran() { return pembayaran; }
    public double getKembalian() { return kembalian; }
    public boolean isLunas() { return lunas; }
    public String getStatusKirim() { return statusKirim; }
    public void setStatusKirim(String statusKirim) { this.statusKirim = statusKirim; }
    public String getWaktuFormatted() { return waktu.format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")); }
}
