package com.sinarmart.model;

public class PembayaranTunai extends Pembayaran {
    public PembayaranTunai(double nominalBayar) { super("tunai", nominalBayar); }

    @Override
    public void validasi(double totalBelanja) {
        if (nominalBayar < totalBelanja) {
            throw new IllegalArgumentException(
                String.format("Aturan 4: Nominal tunai (Rp%,.0f) kurang dari total belanja (Rp%,.0f)!", nominalBayar, totalBelanja)
            );
        }
    }

    @Override
    public double hitungKembalian(double totalBelanja) {
        validasi(totalBelanja);
        return nominalBayar - totalBelanja;
    }
}
