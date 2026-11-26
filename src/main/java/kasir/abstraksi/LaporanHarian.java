package kasir.abstraksi;

import kasir.implementor.Dokumen;
import kasir.implementor.MediaKeluaran;
import kasir.model.Rupiah;
import kasir.model.Transaksi;
import kasir.model.UsahaUmkm;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/** Refined Abstraction: rekap penjualan satu hari. */
public class LaporanHarian extends DokumenTransaksi {
    private final LocalDate tanggal;
    private final List<Transaksi> daftar;

    public LaporanHarian(UsahaUmkm usaha, LocalDate tanggal, List<Transaksi> daftar, MediaKeluaran media) {
        super(usaha, media);
        this.tanggal = Objects.requireNonNull(tanggal, "tanggal");
        this.daftar = List.copyOf(daftar);
        if (this.daftar.isEmpty()) {
            throw new IllegalArgumentException("Laporan harian memerlukan minimal satu transaksi");
        }
    }

    @Override
    protected String kode() {
        return "LAP-" + tanggal.toString().replace("-", "");
    }

    @Override
    protected String susunJudul() {
        return "LAPORAN HARIAN " + Format.TANGGAL.format(tanggal);
    }

    @Override
    protected List<String> susunIsi() {
        long omzet = daftar.stream().mapToLong(Transaksi::total).sum();
        long piutang = daftar.stream().mapToLong(Transaksi::sisaUtang).sum();
        List<String> b = new ArrayList<>();
        b.add("Jumlah transaksi: " + daftar.size());
        b.add("Omzet     : " + Rupiah.format(omzet));
        b.add("Kas masuk : " + Rupiah.format(omzet - piutang));
        b.add("Piutang   : " + Rupiah.format(piutang));
        b.add(Dokumen.GARIS);
        for (Transaksi t : daftar) {
            b.add(t.nomor() + " " + Rupiah.format(t.total()) + (t.lunas() ? "" : " (utang)"));
        }
        return b;
    }

    @Override
    protected String susunTujuan() {
        return usaha.noWaPemilik();
    }
}
