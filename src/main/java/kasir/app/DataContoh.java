package kasir.app;

import kasir.model.ItemTransaksi;
import kasir.model.Pelanggan;
import kasir.model.Transaksi;
import kasir.model.UsahaUmkm;

import java.time.LocalDateTime;
import java.util.List;

/** Data fiktif untuk demonstrasi dan pengujian. */
public final class DataContoh {
    public static final UsahaUmkm USAHA = new UsahaUmkm(
            "Warung Bu Ani (UMKM Binaan UNAMIN)", "Jl. Basuki Rahmat, Kota Sorong", "081298765432");

    public static final Transaksi T1 = new Transaksi("INV-20261126-001",
            LocalDateTime.of(2026, 11, 26, 9, 15), "Siti",
            new Pelanggan("Pak Yohanes", "0812-3456-7890"),
            List.of(new ItemTransaksi("Nasi Kuning", 2, 15_000), new ItemTransaksi("Es Teh", 2, 5_000)),
            50_000);

    public static final Transaksi T2 = new Transaksi("INV-20261126-002",
            LocalDateTime.of(2026, 11, 26, 11, 40), "Siti",
            new Pelanggan("Ibu Marlina", "081345678901"),
            List.of(new ItemTransaksi("Nasi Kuning", 5, 15_000), new ItemTransaksi("Pisang Goreng", 3, 10_000)),
            60_000);

    public static final Transaksi T3 = new Transaksi("INV-20261126-003",
            LocalDateTime.of(2026, 11, 26, 13, 5), "Dewi",
            new Pelanggan("Pelanggan Umum", null),
            List.of(new ItemTransaksi("Es Teh", 1, 5_000), new ItemTransaksi("Pisang Goreng", 2, 10_000)),
            30_000);

    public static final List<Transaksi> SEMUA = List.of(T1, T2, T3);

    private DataContoh() { }
}
