package kasir.abstraksi;

import kasir.implementor.Dokumen;
import kasir.implementor.MediaKeluaran;
import kasir.model.ItemTransaksi;
import kasir.model.Rupiah;
import kasir.model.Transaksi;
import kasir.model.UsahaUmkm;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/** Refined Abstraction: nota utang untuk transaksi yang belum lunas. */
public class NotaUtangPelanggan extends DokumenTransaksi {
    private final Transaksi transaksi;
    private final LocalDate jatuhTempo;

    public NotaUtangPelanggan(UsahaUmkm usaha, Transaksi transaksi, LocalDate jatuhTempo, MediaKeluaran media) {
        super(usaha, media);
        this.transaksi = Objects.requireNonNull(transaksi, "transaksi");
        this.jatuhTempo = Objects.requireNonNull(jatuhTempo, "jatuhTempo");
        if (transaksi.lunas()) {
            throw new IllegalArgumentException("Transaksi sudah lunas, tidak ada utang yang dicatat");
        }
    }

    @Override
    protected String kode() {
        return "UTG-" + transaksi.nomor();
    }

    @Override
    protected String susunJudul() {
        return "NOTA UTANG PELANGGAN";
    }

    @Override
    protected List<String> susunIsi() {
        List<String> b = new ArrayList<>();
        b.add("No nota  : " + kode());
        b.add("Tanggal  : " + Format.TANGGAL.format(transaksi.waktu()));
        b.add("Pelanggan: " + transaksi.pelanggan().nama());
        b.add(Dokumen.GARIS);
        for (ItemTransaksi i : transaksi.item()) {
            b.add(i.jumlah() + " x " + i.nama() + " = " + Rupiah.angka(i.subtotal()));
        }
        b.add(Dokumen.GARIS);
        b.add("Total belanja: " + Rupiah.format(transaksi.total()));
        b.add("Sudah dibayar: " + Rupiah.format(transaksi.dibayar()));
        b.add("Sisa utang   : " + Rupiah.format(transaksi.sisaUtang()));
        b.add("Jatuh tempo  : " + Format.TANGGAL.format(jatuhTempo));
        b.add(Dokumen.GARIS);
        b.add("Mohon dilunasi sebelum jatuh tempo.");
        b.add("Pencatatan ini dibuat sebagai amanah, sesuai semangat QS. Al-Baqarah: 282.");
        return b;
    }

    @Override
    protected String susunTujuan() {
        return transaksi.pelanggan().noWa();
    }
}
