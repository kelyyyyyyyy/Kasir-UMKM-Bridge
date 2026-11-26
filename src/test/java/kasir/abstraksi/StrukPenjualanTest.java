package kasir.abstraksi;

import kasir.app.DataContoh;
import kasir.implementor.Dokumen;
import kasir.implementor.PerangkatTiruan;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class StrukPenjualanTest {

    @Test
    @DisplayName("Struk memuat total dan kembalian yang benar")
    void strukMemuatTotalDanKembalian() {
        Dokumen d = new StrukPenjualan(DataContoh.USAHA, DataContoh.T1, new PerangkatTiruan("A")).susunDokumen();
        assertEquals("STRUK PENJUALAN", d.judul());
        assertTrue(d.baris().contains("Total    : Rp 40.000"));
        assertTrue(d.baris().contains("Kembali  : Rp 10.000"));
    }

    @Test
    @DisplayName("Isi dokumen identik walau implementor berbeda (dua dimensi independen)")
    void isiSamaUntukImplementorBerbeda() {
        Dokumen a = new StrukPenjualan(DataContoh.USAHA, DataContoh.T1, new PerangkatTiruan("A")).susunDokumen();
        Dokumen b = new StrukPenjualan(DataContoh.USAHA, DataContoh.T1, new PerangkatTiruan("B")).susunDokumen();
        assertEquals(a, b);
    }
}
