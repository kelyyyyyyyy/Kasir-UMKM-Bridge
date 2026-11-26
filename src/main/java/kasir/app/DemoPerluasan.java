package kasir.app;

import kasir.abstraksi.LaporanMingguan;
import kasir.factory.MediaFactory;
import kasir.model.ItemTransaksi;
import kasir.model.Pelanggan;
import kasir.model.Transaksi;

import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;

/** Demonstrasi perluasan: LaporanMingguan (abstraksi baru) dan KirimEmail (implementor baru). */
public class DemoPerluasan {

    public static void main(String[] args) throws IOException {
        Properties normal = AplikasiKasir.muatKonfigurasi();
        Transaksi selasa = new Transaksi("INV-20261124-001", LocalDateTime.of(2026, 11, 24, 10, 0),
                "Dewi", new Pelanggan("Pelanggan Umum", null),
                List.of(new ItemTransaksi("Nasi Kuning", 3, 15_000)), 45_000);
        List<Transaksi> pekan = new ArrayList<>(DataContoh.SEMUA);
        pekan.add(selasa);

        System.out.println("=== PERLUASAN A: LaporanMingguan (baru) dikirim lewat Email (baru) ===\n");
        MediaFactory f = new MediaFactory(normal);
        LaporanMingguan lm = new LaporanMingguan(DataContoh.USAHA, LocalDate.of(2026, 11, 23), pekan,
                f.utama("laporanMingguan"));
        lm.setCadangan(f.cadangan("laporanMingguan"));
        AplikasiKasir.terbitkan("Laporan mingguan 23-29/11/2026", lm);

        System.out.println("=== PERLUASAN B: surel tidak aktif, laporan mingguan beralih ke PDF ===\n");
        Properties tanpaEmail = (Properties) normal.clone();
        tanpaEmail.setProperty("email.aktif", "false");
        MediaFactory f2 = new MediaFactory(tanpaEmail);
        LaporanMingguan lm2 = new LaporanMingguan(DataContoh.USAHA, LocalDate.of(2026, 11, 23), pekan,
                f2.utama("laporanMingguan"));
        lm2.setCadangan(f2.cadangan("laporanMingguan"));
        AplikasiKasir.terbitkan("Laporan mingguan 23-29/11/2026", lm2);

        System.out.println("=== PERLUASAN C: abstraksi lama (NotaUtang) memakai implementor baru (Email) ===\n");
        var nota = new kasir.abstraksi.NotaUtangPelanggan(DataContoh.USAHA, DataContoh.T2,
                LocalDate.of(2026, 12, 3), f.buat("EMAIL"));
        AplikasiKasir.terbitkan("Nota utang Ibu Marlina", nota);
    }
}
