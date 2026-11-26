package kasir.abstraksi;

import kasir.app.DataContoh;
import kasir.implementor.Dokumen;
import kasir.implementor.PerangkatTiruan;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertTrue;

class LaporanHarianTest {

    @Test
    @DisplayName("Laporan harian menjumlahkan omzet, kas masuk, dan piutang")
    void menjumlahOmzetKasDanPiutang() {
        Dokumen d = new LaporanHarian(DataContoh.USAHA, LocalDate.of(2026, 11, 26),
                DataContoh.SEMUA, new PerangkatTiruan("A")).susunDokumen();
        assertTrue(d.baris().contains("Jumlah transaksi: 3"));
        assertTrue(d.baris().contains("Omzet     : Rp 170.000"));
        assertTrue(d.baris().contains("Kas masuk : Rp 125.000"));
        assertTrue(d.baris().contains("Piutang   : Rp 45.000"));
    }
}
