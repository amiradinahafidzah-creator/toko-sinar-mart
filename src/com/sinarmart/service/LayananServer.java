package com.sinarmart.service;

import com.sinarmart.model.Transaksi;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class LayananServer {
    private boolean online = true;
    private boolean simulasiResponsHilang = false;
    private final Set<String> kunciIdempotenDiterima = new HashSet<>();
    private final List<Transaksi> transaksiTersimpanServer = new ArrayList<>();

    public boolean isOnline() { return online; }
    public void setOnline(boolean online) { this.online = online; }
    public void setSimulasiResponsHilang(boolean simulasiResponsHilang) { this.simulasiResponsHilang = simulasiResponsHilang; }

    public synchronized boolean terimaTransaksi(Transaksi trx) {
        if (!online) throw new RuntimeException("Koneksi ke server terputus (OFFLINE).");
        if (!kunciIdempotenDiterima.contains(trx.getKunciIdempoten())) {
            kunciIdempotenDiterima.add(trx.getKunciIdempoten());
            transaksiTersimpanServer.add(trx);
        }
        if (simulasiResponsHilang) {
            simulasiResponsHilang = false;
            throw new RuntimeException("Timeout: Respons dari server hilang di jaringan!");
        }
        return true;
    }

    public List<Transaksi> getTransaksiTersimpanServer() { return Collections.unmodifiableList(transaksiTersimpanServer); }
    public int getJumlahTransaksiUnik() { return transaksiTersimpanServer.size(); }
}
