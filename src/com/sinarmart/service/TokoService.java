package com.sinarmart.service;

import com.sinarmart.model.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;

public class TokoService {
    private static TokoService instance;

    private final List<Pengguna> daftarPengguna = new ArrayList<>();
    private final Map<String, Barang> daftarBarang = new LinkedHashMap<>();
    private final List<String[]> daftarPemasok = new ArrayList<>();
    private final List<Shift> daftarShift = new ArrayList<>();
    private final List<Penerimaan> daftarPenerimaan = new ArrayList<>();
    private final List<Retur> daftarRetur = new ArrayList<>();
    private final List<String> jejakPerubahan = new ArrayList<>();
    private final LayananServer server;
    private final AntreanKirim antreanKirim;

    private Pengguna penggunaAktif;
    private Shift shiftAktifKasir = null;
    private int urutanTransaksi = 1;
    private int urutanShift = 1;
    private int urutanRetur = 1;

    public TokoService() {
        this.server = new LayananServer();
        this.antreanKirim = new AntreanKirim(server, "data_lokal/antrean_transaksi.json");
        muatDataAwal();
    }

    public static synchronized TokoService getInstance() {
        if (instance == null) instance = new TokoService();
        return instance;
    }

    private void muatDataAwal() {
        daftarPengguna.add(new Pengguna(1, "Pemilik Toko", "pemilik", "123", "pemilik", true));
        daftarPengguna.add(new Pengguna(2, "Rina (Kasir)", "rina", "123", "kasir", true));
        daftarPengguna.add(new Pengguna(3, "Admin Gudang", "admin", "123", "admin_gudang", true));

        tambahBarangBaru(new Barang("B001", "Beras 5 kg", "Sembako", "kantong", 62000, 68000, 38, 10, true));
        tambahBarangBaru(new Barang("B002", "Minyak 1 L", "Sembako", "botol", 16000, 18000, 60, 15, true));
        tambahBarangBaru(new Barang("B003", "Teh Botol", "Minuman", "botol", 3800, 5000, 120, 24, true));
        tambahBarangBaru(new Barang("B004", "Air Mineral 600 ml", "Minuman", "botol", 2000, 3000, 32, 24, true));
        tambahBarangBaru(new Barang("B005", "Gula 1 kg", "Sembako", "kantong", 14000, 16000, 8, 12, true));

        daftarPemasok.add(new String[]{"P01", "CV Tirta Makmur", "0812-0000-0001", "Distributor Minuman & Air Mineral"});
        daftarPemasok.add(new String[]{"P02", "PT Sembako Jaya", "0813-1111-2222", "Distributor Beras, Minyak & Gula"});

        Barang air = daftarBarang.get("B004");
        daftarPenerimaan.add(new Penerimaan("FKT-20261205-001", "CV Tirta Makmur", air, 24, 22, 2, "utang", "2026-12-19"));
    }

    public Pengguna login(String username, String password) {
        for (Pengguna p : daftarPengguna) {
            if (p.isAktif() && p.getUsername().equalsIgnoreCase(username.trim()) && p.getPassword().equals(password)) {
                this.penggunaAktif = p;
                return p;
            }
        }
        throw new IllegalArgumentException("Username atau password salah!");
    }

    public Pengguna getPenggunaAktif() { return penggunaAktif; }
    public void logout() { this.penggunaAktif = null; }

    public String generateNomorTransaksi() {
        String tgl = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        return String.format("TRX-%s-%04d", tgl, urutanTransaksi++);
    }

    public Shift bukaShift(String namaKasir, double modalAwal) {
        if (shiftAktifKasir != null && !shiftAktifKasir.isTerkunci()) {
            throw new IllegalStateException("Aturan 9: Kasir " + shiftAktifKasir.getNamaKasir()
                    + " masih memiliki shift aktif yang belum ditutup!");
        }
        Shift baru = new Shift(urutanShift++, namaKasir, modalAwal);
        shiftAktifKasir = baru;
        daftarShift.add(baru);
        return baru;
    }

    public void tutupShiftAktif(double uangFisik, String catatan) {
        if (shiftAktifKasir == null || shiftAktifKasir.isTerkunci()) {
            throw new IllegalStateException("Tidak ada shift aktif yang dapat ditutup.");
        }
        shiftAktifKasir.tutupShift(uangFisik, catatan);
        shiftAktifKasir = null;
    }

    public Shift getShiftAktifKasir() { return shiftAktifKasir; }
    public List<Shift> getDaftarShift() { return Collections.unmodifiableList(daftarShift); }

    public void tambahBarangBaru(Barang b) {
        if (daftarBarang.containsKey(b.getKode())) {
            throw new IllegalArgumentException("Aturan 1: Kode barang " + b.getKode() + " sudah terdaftar!");
        }
        daftarBarang.put(b.getKode(), b);
    }

    public void ubahHargaBarang(String kode, double hargaBeliBaru, double hargaJualBaru, String alasan) {
        Barang b = daftarBarang.get(kode);
        if (b == null) throw new IllegalArgumentException("Barang tidak ditemukan.");
        if (hargaJualBaru < hargaBeliBaru) {
            throw new IllegalArgumentException("Aturan 1: Harga jual tidak boleh lebih rendah dari harga beli!");
        }
        double lamaBeli = b.getHargaBeli();
        double lamaJual = b.getHargaJual();
        b.setHargaBeli(0);
        b.setHargaJual(hargaJualBaru);
        b.setHargaBeli(hargaBeliBaru);
        jejakPerubahan.add("[UBAH HARGA] " + kode + " (" + b.getNama() + "): Beli Rp" + lamaBeli + "->Rp" + hargaBeliBaru
                + ", Jual Rp" + lamaJual + "->Rp" + hargaJualBaru + " | Alasan: " + alasan);
    }

    public List<Barang> getSemuaBarang() { return new ArrayList<>(daftarBarang.values()); }

    public List<Barang> cariBarang(String keyword) {
        String kw = keyword.toLowerCase().trim();
        List<Barang> hasil = new ArrayList<>();
        for (Barang b : daftarBarang.values()) {
            if (b.isAktif() && (b.getKode().toLowerCase().contains(kw) || b.getNama().toLowerCase().contains(kw))) {
                hasil.add(b);
            }
        }
        return hasil;
    }

    public Barang getBarangByKode(String kode) { return daftarBarang.get(kode); }

    public void tambahPemasok(String kode, String nama, String kontak, String keterangan) {
        daftarPemasok.add(new String[]{kode, nama, kontak, keterangan});
        jejakPerubahan.add("[TAMBAH PEMASOK] " + kode + " - " + nama);
    }
    public List<String[]> getDaftarPemasok() { return Collections.unmodifiableList(daftarPemasok); }

    public Transaksi buatTransaksiBaru() {
        if (shiftAktifKasir == null || shiftAktifKasir.isTerkunci()) {
            throw new IllegalStateException("Buka shift kasir terlebih dahulu sebelum melakukan transaksi!");
        }
        return new Transaksi(generateNomorTransaksi(), shiftAktifKasir, shiftAktifKasir.getNamaKasir());
    }

    public void selesaikanTransaksi(Transaksi trx, Pembayaran pembayaran) {
        trx.prosesPembayaran(pembayaran);
        antreanKirim.tambahKeAntrean(trx);
    }

    public void catatPenerimaan(Penerimaan p) { daftarPenerimaan.add(p); }

    public void verifikasiPenerimaan(int index, boolean setuju) {
        Penerimaan p = daftarPenerimaan.get(index);
        p.verifikasiPemilik(setuju);
        jejakPerubahan.add("[VERIFIKASI PENERIMAAN] " + p.getNoFaktur() + " -> " + p.getStatusVerifikasi().toUpperCase()
                + (setuju ? " (+" + p.getJumlahBaik() + " " + p.getBarang().getNama() + ")" : ""));
    }

    public List<Penerimaan> getDaftarPenerimaan() { return Collections.unmodifiableList(daftarPenerimaan); }

    public Retur ajukanRetur(String noTransaksi, String kodeBarang, int jumlah, String alasan, String tindakan, boolean layakJual) {
        Transaksi targetTrx = null;
        for (Transaksi t : antreanKirim.getDaftarLokal()) {
            if (t.getNoTransaksi().equalsIgnoreCase(noTransaksi.trim())) {
                targetTrx = t;
                break;
            }
        }
        Barang brg = daftarBarang.get(kodeBarang);
        if (brg == null) throw new IllegalArgumentException("Kode barang tidak ditemukan.");
        String noRetur = String.format("RTR-%s-%04d", LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd")), urutanRetur++);
        Retur r = new Retur(noRetur, targetTrx, brg, jumlah, alasan, tindakan, layakJual);
        daftarRetur.add(r);
        return r;
    }

    public void verifikasiRetur(int index, boolean setuju) {
        Retur r = daftarRetur.get(index);
        r.verifikasiPemilik(setuju);
        jejakPerubahan.add("[VERIFIKASI RETUR] " + r.getNoRetur() + " -> " + r.getStatus().toUpperCase());
    }

    public List<Retur> getDaftarRetur() { return Collections.unmodifiableList(daftarRetur); }
    public LayananServer getServer() { return server; }
    public AntreanKirim getAntreanKirim() { return antreanKirim; }
    public List<String> getJejakPerubahan() { return Collections.unmodifiableList(jejakPerubahan); }
}
