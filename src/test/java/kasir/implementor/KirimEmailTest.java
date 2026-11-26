package kasir.implementor;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Properties;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class KirimEmailTest {

    @Test
    @DisplayName("Email memakai penerima bawaan bila tujuan bukan alamat email")
    void memakaiPenerimaBawaan() throws Exception {
        Properties p = new Properties();
        p.setProperty("email.penerimaDefault", "pemilik@example.com");
        ByteArrayOutputStream buf = new ByteArrayOutputStream();
        new KirimEmail(p, new PrintStream(buf, true, StandardCharsets.UTF_8))
                .keluarkan(new Dokumen("K", "LAPORAN", List.of("x"), "081298765432"));
        assertTrue(buf.toString(StandardCharsets.UTF_8).contains("Kepada: pemilik@example.com"));
    }

    @Test
    @DisplayName("Email gagal bila tidak ada penerima sama sekali")
    void gagalTanpaPenerima() {
        KirimEmail email = new KirimEmail(new Properties(), new PrintStream(new ByteArrayOutputStream()));
        assertThrows(GagalKeluaranException.class,
                () -> email.keluarkan(new Dokumen("K", "J", List.of("x"), null)));
    }
}
