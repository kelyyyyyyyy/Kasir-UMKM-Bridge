package kasir.factory;

import kasir.implementor.BerkasPdf;
import kasir.implementor.KirimWhatsApp;
import kasir.implementor.MediaKeluaran;
import kasir.implementor.PrinterThermal58;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Properties;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MediaFactoryTest {

    private Properties konfig() {
        Properties p = new Properties();
        p.setProperty("media.THERMAL58", "kasir.implementor.PrinterThermal58");
        p.setProperty("media.PDF", "kasir.implementor.BerkasPdf");
        p.setProperty("media.WHATSAPP", "kasir.implementor.KirimWhatsApp");
        p.setProperty("notaUtang.utama", "WHATSAPP");
        p.setProperty("notaUtang.cadangan", "PDF, THERMAL58");
        return p;
    }

    @Test
    @DisplayName("Factory memilih media utama dan cadangan sesuai konfigurasi")
    void membuatMediaDariKonfigurasi() {
        MediaFactory f = new MediaFactory(konfig());
        assertTrue(f.utama("notaUtang") instanceof KirimWhatsApp);
        List<MediaKeluaran> cadangan = f.cadangan("notaUtang");
        assertEquals(2, cadangan.size());
        assertTrue(cadangan.get(0) instanceof BerkasPdf);
        assertTrue(cadangan.get(1) instanceof PrinterThermal58);
    }

    @Test
    @DisplayName("Factory menolak kode media yang tidak dikenal")
    void menolakKodeTidakDikenal() {
        assertThrows(IllegalArgumentException.class, () -> new MediaFactory(konfig()).buat("FAKS"));
    }
}
