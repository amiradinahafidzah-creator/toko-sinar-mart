package com.sinarmart.model;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Locale;

public class Struk {
    private Transaksi transaksi;
    private boolean sudahDicetak;

    public Struk(Transaksi transaksi) {
        if (!transaksi.isLunas()) throw new IllegalStateException("Struk hanya dapat dibuat untuk transaksi yang sudah lunas!");
        this.transaksi = transaksi;
        this.sudahDicetak = false;
    }

    private String formatAngka(double angka) {
        DecimalFormatSymbols symbols = new DecimalFormatSymbols(new Locale("id", "ID"));
        symbols.setGroupingSeparator('.');
        DecimalFormat df = new DecimalFormat("#,##0", symbols);
        return df.format(angka);
    }

    public String generateTeksStruk() {
        StringBuilder sb = new StringBuilder();
        sb.append("        TOKO SINAR MART\n");
        sb.append("   Jl. Mawar No. 12, Kota Contoh\n");
        sb.append("----------------------------------\n");
        sb.append(String.format("No   : %s\n", transaksi.getNoTransaksi()));
        sb.append(String.format("Tgl  : %s\n", transaksi.getWaktuFormatted()));
        sb.append(String.format("Kasir: %s\n", transaksi.getNamaKasir()));
        sb.append("----------------------------------\n");
        for (DetailTransaksi dt : transaksi.getItems()) {
            String nama = dt.getBarang().getNama();
            if (nama.length() > 15) nama = nama.substring(0, 15);
            String qtyHarga = String.format("%d x %6s", dt.getJumlah(), formatAngka(dt.getHargaSatuan()));
            String sub = formatAngka(dt.getSubtotal());
            sb.append(String.format("%-15s %-10s %7s\n", nama, qtyHarga, sub));
        }
        sb.append("----------------------------------\n");
        sb.append(String.format("%-20s %13s\n", "Subtotal", formatAngka(transaksi.getSubtotal())));
        sb.append(String.format("%-20s %13s\n", "Diskon 5%", transaksi.getDiskon() > 0 ? "-" + formatAngka(transaksi.getDiskon()) : "0"));
        sb.append(String.format("%-20s %13s\n", "TOTAL", formatAngka(transaksi.getTotal())));
        String labelMetode = transaksi.getPembayaran().getMetode().substring(0, 1).toUpperCase() + transaksi.getPembayaran().getMetode().substring(1);
        sb.append(String.format("%-20s %13s\n", labelMetode, formatAngka(transaksi.getPembayaran().getNominalBayar())));
        sb.append(String.format("%-20s %13s\n", "Kembali", formatAngka(transaksi.getKembalian())));
        sb.append("----------------------------------\n");
        sb.append("  Terima kasih, selamat belanja\n");
        return sb.toString();
    }

    public String simpanKeFileTxt(String folderPath) throws IOException {
        File dir = new File(folderPath);
        if (!dir.exists()) dir.mkdirs();
        String fileName = folderPath + "/Struk_" + transaksi.getNoTransaksi() + ".txt";
        try (FileWriter writer = new FileWriter(fileName)) {
            writer.write(generateTeksStruk());
        }
        this.sudahDicetak = true;
        return fileName;
    }

    public boolean isSudahDicetak() { return sudahDicetak; }
}
