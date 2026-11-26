package kasir.abstraksi;

import kasir.app.DataContoh;
import kasir.implementor.Dokumen;
import kasir.implementor.PerangkatTiruan;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class NotaUtangPelangganTest {

    @Test
    @DisplayName("Nota utang menolak transaksi yang sudah lunas")
    void menolakTransaksiLunas() {
        assertThrows(IllegalArgumentException.class, () ->
                new NotaUtangPelanggan(DataContoh.USAHA, DataContoh.T1,
                        LocalDate.of(2026, 12, 3), new PerangkatTiruan("A")));
    }

    @Test
    @DisplayName("Nota utang memuat sisa utang, jatuh tempo, dan tujuan WhatsApp pelanggan")
    void memuatSisaUtangDanTujuan() {
        Dokumen d = new NotaUtangPelanggan(DataContoh.USAHA, DataContoh.T2,
                LocalDate.of(2026, 12, 3), new PerangkatTiruan("A")).susunDokumen();
        assertTrue(d.baris().contains("Sisa utang   : Rp 45.000"));
        assertTrue(d.baris().contains("Jatuh tempo  : 03/12/2026"));
        assertEquals("081345678901", d.tujuan());
    }
}
