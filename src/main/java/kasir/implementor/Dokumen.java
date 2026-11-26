package kasir.implementor;

import java.util.List;
import java.util.Objects;

/**
 * Dokumen netral-platform yang disusun oleh Abstraction dan dirender oleh Implementor.
 * Baris bernilai {@link #GARIS} adalah penanda pemisah; setiap media merendernya sendiri.
 */
public record Dokumen(String kode, String judul, List<String> baris, String tujuan) {
    public static final String GARIS = "---";

    public Dokumen {
        Objects.requireNonNull(kode, "kode");
        Objects.requireNonNull(judul, "judul");
        baris = List.copyOf(baris);
    }
}
