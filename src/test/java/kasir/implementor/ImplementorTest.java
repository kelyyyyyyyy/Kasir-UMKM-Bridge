package kasir.implementor;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Properties;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ImplementorTest {

    @Test
    @DisplayName("Printer thermal tidak pernah melebihi 32 kolom")
    void thermalTidakMelebihi32Kolom() throws Exception {
        ByteArrayOutputStream buf = new ByteArrayOutputStream();
        PrinterThermal58 printer = new PrinterThermal58(new Properties(), new PrintStream(buf, true, StandardCharsets.UTF_8));
        String panjang = "Warung Bu Ani dengan nama usaha yang sangat panjang sekali sehingga harus dibungkus";
        printer.keluarkan(new Dokumen("K1", "STRUK", List.of(panjang), null));
        for (String baris : buf.toString(StandardCharsets.UTF_8).split("\\R")) {
            assertTrue(baris.length() <= 32, "Baris melebihi 32 kolom: " + baris);
        }
    }

    @Test
    @DisplayName("WhatsApp menolak nomor yang tidak valid atau kosong")
    void whatsappMenolakNomorTidakValid() {
        KirimWhatsApp wa = new KirimWhatsApp(new Properties(), new PrintStream(new ByteArrayOutputStream()));
        assertThrows(GagalKeluaranException.class, () -> wa.keluarkan(new Dokumen("K", "J", List.of("x"), "12345")));
        assertThrows(GagalKeluaranException.class, () -> wa.keluarkan(new Dokumen("K", "J", List.of("x"), null)));
    }

    @Test
    @DisplayName("WhatsApp menormalkan 08xx menjadi 628xx dan memotong pesan 1000 karakter")
    void whatsappNormalisasiDanPotong() throws Exception {
        ByteArrayOutputStream buf = new ByteArrayOutputStream();
        KirimWhatsApp wa = new KirimWhatsApp(new Properties(), new PrintStream(buf, true, StandardCharsets.UTF_8));
        wa.keluarkan(new Dokumen("K", "J", List.of("a".repeat(2000)), "0812-3456-7890"));
        String keluaran = buf.toString(StandardCharsets.UTF_8);
        assertTrue(keluaran.startsWith("[WA -> +6281234567890]"));
        // keluaran simulasi memberi indentasi dua spasi pada setiap baris pesan; dibuang sebelum mengukur
        String pesan = keluaran.substring(keluaran.indexOf('\n') + 1).lines()
                .map(l -> l.startsWith("  ") ? l.substring(2) : l)
                .collect(java.util.stream.Collectors.joining("\n"));
        assertEquals(KirimWhatsApp.BATAS_KARAKTER, pesan.length());
        assertTrue(pesan.endsWith("..."));
    }
}
