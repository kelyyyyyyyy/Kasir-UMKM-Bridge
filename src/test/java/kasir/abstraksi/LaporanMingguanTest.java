package kasir.abstraksi;

import kasir.app.DataContoh;
import kasir.implementor.Dokumen;
import kasir.implementor.PerangkatTiruan;
import kasir.model.ItemTransaksi;
import kasir.model.Pelanggan;
import kasir.model.Transaksi;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LaporanMingguanTest {

    private final Transaksi selasa = new Transaksi("INV-20261124-001", LocalDateTime.of(2026, 11, 24, 10, 0),
            "Dewi", new Pelanggan("Pelanggan Umum", null),
            List.of(new ItemTransaksi("Nasi Kuning", 3, 15_000)), 45_000);

    @Test
    @DisplayName("Laporan mingguan mengelompokkan omzet per hari")
    void mengelompokkanOmzetPerHari() {
        List<Transaksi> semua = new ArrayList<>(DataContoh.SEMUA);
        semua.add(selasa);
        Dokumen d = new LaporanMingguan(DataContoh.USAHA, LocalDate.of(2026, 11, 23), semua,
                new PerangkatTiruan("A")).susunDokumen();
        assertTrue(d.baris().contains("24/11/2026 : Rp 45.000"));
        assertTrue(d.baris().contains("26/11/2026 : Rp 170.000"));
        assertTrue(d.baris().contains("Omzet     : Rp 215.000"));
    }

    @Test
    @DisplayName("Laporan mingguan menolak pekan tanpa transaksi")
    void menolakPekanKosong() {
        assertThrows(IllegalArgumentException.class, () ->
                new LaporanMingguan(DataContoh.USAHA, LocalDate.of(2026, 10, 5), DataContoh.SEMUA,
                        new PerangkatTiruan("A")));
    }
}
