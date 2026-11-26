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
import java.util.TreeMap;

/** Refined Abstraction baru (perluasan 2): rekap tujuh hari sejak awalPekan. */
public class LaporanMingguan extends DokumenTransaksi {
    private final LocalDate awalPekan;
    private final List<Transaksi> daftar;

    public LaporanMingguan(UsahaUmkm usaha, LocalDate awalPekan, List<Transaksi> semua, MediaKeluaran media) {
        super(usaha, media);
        this.awalPekan = Objects.requireNonNull(awalPekan, "awalPekan");
        LocalDate akhir = awalPekan.plusDays(6);
        this.daftar = semua.stream()
                .filter(t -> !t.waktu().toLocalDate().isBefore(awalPekan) && !t.waktu().toLocalDate().isAfter(akhir))
                .toList();
        if (daftar.isEmpty()) {
            throw new IllegalArgumentException("Tidak ada transaksi pada pekan yang dipilih");
        }
    }

    @Override
    protected String kode() {
        return "LAPMGG-" + awalPekan.toString().replace("-", "");
    }

    @Override
    protected String susunJudul() {
        return "LAPORAN MINGGUAN " + Format.TANGGAL.format(awalPekan) + " - "
                + Format.TANGGAL.format(awalPekan.plusDays(6));
    }

    @Override
    protected List<String> susunIsi() {
        long omzet = daftar.stream().mapToLong(Transaksi::total).sum();
        long piutang = daftar.stream().mapToLong(Transaksi::sisaUtang).sum();
        TreeMap<LocalDate, Long> perHari = new TreeMap<>();
        daftar.forEach(t -> perHari.merge(t.waktu().toLocalDate(), t.total(), Long::sum));

        List<String> b = new ArrayList<>();
        b.add("Jumlah transaksi: " + daftar.size());
        b.add("Omzet     : " + Rupiah.format(omzet));
        b.add("Kas masuk : " + Rupiah.format(omzet - piutang));
        b.add("Piutang   : " + Rupiah.format(piutang));
        b.add(Dokumen.GARIS);
        b.add("Omzet per hari:");
        perHari.forEach((tgl, nilai) -> b.add(Format.TANGGAL.format(tgl) + " : " + Rupiah.format(nilai)));
        return b;
    }

    @Override
    protected String susunTujuan() {
        return usaha.noWaPemilik();
    }
}
