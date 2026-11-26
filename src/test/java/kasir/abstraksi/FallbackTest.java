package kasir.abstraksi;

import kasir.app.DataContoh;
import kasir.implementor.PerangkatTiruan;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class FallbackTest {

    private StrukPenjualan struk(PerangkatTiruan utama, PerangkatTiruan... cadangan) {
        StrukPenjualan s = new StrukPenjualan(DataContoh.USAHA, DataContoh.T1, utama);
        s.setCadangan(List.of(cadangan));
        return s;
    }

    @Test
    @DisplayName("Media utama berhasil: tidak ada peralihan")
    void tidakBeralihJikaUtamaBerhasil() {
        PerangkatTiruan utama = new PerangkatTiruan("Utama");
        PerangkatTiruan cadangan = new PerangkatTiruan("Cadangan");
        HasilPenerbitan h = struk(utama, cadangan).terbitkan();
        assertTrue(h.berhasil());
        assertFalse(h.beralih());
        assertEquals(1, utama.diterima().size());
        assertEquals(0, cadangan.diterima().size());
    }

    @Test
    @DisplayName("Fallback saat aktif() media utama bernilai false")
    void fallbackSaatUtamaTidakAktif() {
        PerangkatTiruan utama = new PerangkatTiruan("Utama").aktif(false);
        PerangkatTiruan cadangan = new PerangkatTiruan("Cadangan");
        StrukPenjualan s = struk(utama, cadangan);
        HasilPenerbitan h = s.terbitkan();
        assertTrue(h.berhasil());
        assertTrue(h.beralih());
        assertEquals("Cadangan", h.mediaDipakai());
        assertSame(cadangan, s.getMedia());
    }

    @Test
    @DisplayName("Fallback saat media utama melempar exception")
    void fallbackSaatUtamaMelemparException() {
        PerangkatTiruan utama = new PerangkatTiruan("Utama").gagal(true);
        PerangkatTiruan cadangan = new PerangkatTiruan("Cadangan");
        HasilPenerbitan h = struk(utama, cadangan).terbitkan();
        assertTrue(h.berhasil());
        assertEquals("Cadangan", h.mediaDipakai());
        assertEquals(1, h.riwayat().size());
        assertTrue(h.riwayat().get(0).contains("gagal"));
    }

    @Test
    @DisplayName("Semua media gagal: hasil tidak berhasil dan riwayat lengkap")
    void semuaMediaGagal() {
        HasilPenerbitan h = struk(new PerangkatTiruan("A").gagal(true),
                new PerangkatTiruan("B").aktif(false)).terbitkan();
        assertFalse(h.berhasil());
        assertEquals(2, h.riwayat().size());
    }

    @Test
    @DisplayName("setMedia mengganti implementor saat runtime")
    void setMediaMenggantiImplementorSaatRuntime() {
        PerangkatTiruan a = new PerangkatTiruan("A");
        PerangkatTiruan b = new PerangkatTiruan("B");
        StrukPenjualan s = struk(a);
        s.terbitkan();
        s.setMedia(b);
        s.terbitkan();
        assertEquals(1, a.diterima().size());
        assertEquals(1, b.diterima().size());
    }
}
