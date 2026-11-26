package kasir.abstraksi;

import kasir.implementor.Dokumen;
import kasir.implementor.MediaKeluaran;
import kasir.model.ItemTransaksi;
import kasir.model.Rupiah;
import kasir.model.Transaksi;
import kasir.model.UsahaUmkm;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/** Refined Abstraction: struk penjualan untuk satu transaksi. */
public class StrukPenjualan extends DokumenTransaksi {
    private final Transaksi transaksi;

    public StrukPenjualan(UsahaUmkm usaha, Transaksi transaksi, MediaKeluaran media) {
        super(usaha, media);
        this.transaksi = Objects.requireNonNull(transaksi, "transaksi");
    }

    @Override
    protected String kode() {
        return transaksi.nomor();
    }

    @Override
    protected String susunJudul() {
        return "STRUK PENJUALAN";
    }

    @Override
    protected List<String> susunIsi() {
        List<String> b = new ArrayList<>();
        b.add("No       : " + transaksi.nomor());
        b.add("Waktu    : " + Format.WAKTU.format(transaksi.waktu()));
        b.add("Kasir    : " + transaksi.kasir());
        b.add("Pelanggan: " + transaksi.pelanggan().nama());
        b.add(Dokumen.GARIS);
        for (ItemTransaksi i : transaksi.item()) {
            b.add(i.nama());
            b.add("  " + i.jumlah() + " x " + Rupiah.angka(i.hargaSatuan()) + " = " + Rupiah.angka(i.subtotal()));
        }
        b.add(Dokumen.GARIS);
        b.add("Total    : " + Rupiah.format(transaksi.total()));
        b.add("Bayar    : " + Rupiah.format(transaksi.dibayar()));
        if (transaksi.lunas()) {
            b.add("Kembali  : " + Rupiah.format(transaksi.kembalian()));
        } else {
            b.add("Sisa utang: " + Rupiah.format(transaksi.sisaUtang()));
        }
        b.add(Dokumen.GARIS);
        b.add("Terima kasih telah berbelanja.");
        return b;
    }

    @Override
    protected String susunTujuan() {
        return transaksi.pelanggan().noWa();
    }
}
