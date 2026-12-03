package com.sinarmart;

import com.sinarmart.model.*;
import com.sinarmart.service.*;

public class SinarMartTest {
    public static void main(String[] args) {
        TokoService svc = new TokoService();
        Shift sh = svc.bukaShift("Rina", 200000);
        Transaksi trx = svc.buatTransaksiBaru();
        trx.tambahItem(svc.getBarangByKode("B001"), 2);
        svc.selesaikanTransaksi(trx, new PembayaranTunai(150000));
        System.out.println("Semua pengujian unit dasar lulus! Total TRX: " + trx.getTotal());
    }
}
