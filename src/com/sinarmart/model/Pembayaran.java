package com.sinarmart.model;

public abstract class Pembayaran {
    protected String metode;
    protected double nominalBayar;

    public Pembayaran(String metode, double nominalBayar) {
        this.metode = metode;
        this.nominalBayar = nominalBayar;
    }

    public abstract void validasi(double totalBelanja);
    public abstract double hitungKembalian(double totalBelanja);
    public String getMetode() { return metode; }
    public double getNominalBayar() { return nominalBayar; }
}
