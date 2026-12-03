package com.sinarmart.service;

import com.sinarmart.model.Transaksi;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class AntreanKirim {
    private final List<Transaksi> daftarLokal = new ArrayList<>();
    private final LayananServer server;
    private final String fileLokalPath;

    public AntreanKirim(LayananServer server, String fileLokalPath) {
        this.server = server;
        this.fileLokalPath = fileLokalPath;
    }

    public void tambahKeAntrean(Transaksi trx) {
        trx.setStatusKirim("Menunggu kirim");
        daftarLokal.add(trx);
        simpanKeJsonLokal();
        kirimSemuaAntrean();
    }

    public int kirimSemuaAntrean() {
        int terkirimBaru = 0;
        if (!server.isOnline()) {
            simpanKeJsonLokal();
            return 0;
        }
        for (Transaksi trx : daftarLokal) {
            if (!"Terkirim".equals(trx.getStatusKirim())) {
                try {
                    if (server.terimaTransaksi(trx)) {
                        trx.setStatusKirim("Terkirim");
                        terkirimBaru++;
                    }
                } catch (RuntimeException ignored) {}
            }
        }
        simpanKeJsonLokal();
        return terkirimBaru;
    }

    public void simpanKeJsonLokal() {
        try {
            File f = new File(fileLokalPath);
            if (f.getParentFile() != null) f.getParentFile().mkdirs();
            try (FileWriter fw = new FileWriter(f)) {
                fw.write("[\n");
                for (int i = 0; i < daftarLokal.size(); i++) {
                    Transaksi t = daftarLokal.get(i);
                    fw.write(String.format(
                        "  {\"no_transaksi\":\"%s\", \"kunci_idempoten\":\"%s\", \"total\":%.0f, \"status\":\"%s\"}%s\n",
                        t.getNoTransaksi(), t.getKunciIdempoten(), t.getTotal(), t.getStatusKirim(),
                        (i < daftarLokal.size() - 1 ? "," : "")
                    ));
                }
                fw.write("]\n");
            }
        } catch (IOException ignored) {}
    }

    public List<Transaksi> getDaftarLokal() { return Collections.unmodifiableList(daftarLokal); }
}
