package kasir.app;

import kasir.abstraksi.DokumenTransaksi;
import kasir.abstraksi.HasilPenerbitan;
import kasir.abstraksi.LaporanHarian;
import kasir.abstraksi.NotaUtangPelanggan;
import kasir.abstraksi.StrukPenjualan;
import kasir.factory.MediaFactory;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.Properties;

/** Klien: hanya mengenal Abstraction dan factory, tidak pernah menyebut kelas implementor konkret. */
public class AplikasiKasir {

    public static Properties muatKonfigurasi() throws IOException {
        Properties p = new Properties();
        try (InputStream in = AplikasiKasir.class.getResourceAsStream("/config.properties")) {
            if (in == null) {
                throw new IllegalStateException("config.properties tidak ditemukan");
            }
            p.load(new InputStreamReader(in, StandardCharsets.UTF_8));
        }
        return p;
    }

    static StrukPenjualan struk(MediaFactory f) {
        StrukPenjualan d = new StrukPenjualan(DataContoh.USAHA, DataContoh.T1, f.utama("struk"));
        d.setCadangan(f.cadangan("struk"));
        return d;
    }

    static LaporanHarian laporan(MediaFactory f) {
        LaporanHarian d = new LaporanHarian(DataContoh.USAHA, LocalDate.of(2026, 11, 26),
                DataContoh.SEMUA, f.utama("laporan"));
        d.setCadangan(f.cadangan("laporan"));
        return d;
    }

    static NotaUtangPelanggan notaUtang(MediaFactory f) {
        NotaUtangPelanggan d = new NotaUtangPelanggan(DataContoh.USAHA, DataContoh.T2,
                LocalDate.of(2026, 12, 3), f.utama("notaUtang"));
        d.setCadangan(f.cadangan("notaUtang"));
        return d;
    }

    static void terbitkan(String label, DokumenTransaksi dokumen) {
        System.out.println(">> " + label);
        HasilPenerbitan h = dokumen.terbitkan();
        h.riwayat().forEach(r -> System.out.println("   catatan: " + r));
        if (!h.berhasil()) {
            System.out.println("   => GAGAL: semua media tidak tersedia");
        } else if (h.beralih()) {
            System.out.println("   => FALLBACK: dialihkan ke " + h.mediaDipakai());
        } else {
            System.out.println("   => Berhasil melalui " + h.mediaDipakai());
        }
        System.out.println();
    }

    public static void main(String[] args) throws IOException {
        Properties normal = muatKonfigurasi();

        System.out.println("=== SKENARIO 1: semua media normal ===\n");
        MediaFactory f1 = new MediaFactory(normal);
        terbitkan("Struk penjualan INV-20261126-001", struk(f1));
        terbitkan("Laporan harian 26/11/2026", laporan(f1));
        terbitkan("Nota utang Ibu Marlina", notaUtang(f1));

        System.out.println("=== SKENARIO 2: WhatsApp tidak aktif (aktif() = false) ===\n");
        Properties tanpaWa = (Properties) normal.clone();
        tanpaWa.setProperty("whatsapp.aktif", "false");
        terbitkan("Nota utang Ibu Marlina", notaUtang(new MediaFactory(tanpaWa)));

        System.out.println("=== SKENARIO 3: kertas printer habis (keluarkan() melempar exception) ===\n");
        Properties tanpaKertas = (Properties) normal.clone();
        tanpaKertas.setProperty("thermal58.kertasHabis", "true");
        terbitkan("Struk penjualan INV-20261126-001", struk(new MediaFactory(tanpaKertas)));
    }
}
