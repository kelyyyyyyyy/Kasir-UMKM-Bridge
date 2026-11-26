package kasir.implementor;

import java.io.PrintStream;
import java.util.Properties;

/** Concrete Implementor baru (perluasan 1): surel. Bila tujuan bukan alamat email, dipakai penerima bawaan. */
public class KirimEmail implements MediaKeluaran {
    private final boolean aktif;
    private final String penerimaBawaan;
    private final PrintStream keluaran;

    public KirimEmail(Properties konfig) {
        this(konfig, System.out);
    }

    public KirimEmail(Properties konfig, PrintStream keluaran) {
        this.aktif = Boolean.parseBoolean(konfig.getProperty("email.aktif", "true"));
        this.penerimaBawaan = konfig.getProperty("email.penerimaDefault");
        this.keluaran = keluaran;
    }

    @Override
    public String nama() {
        return "Email";
    }

    @Override
    public boolean aktif() {
        return aktif;
    }

    @Override
    public void keluarkan(Dokumen dokumen) throws GagalKeluaranException {
        String penerima = (dokumen.tujuan() != null && dokumen.tujuan().contains("@"))
                ? dokumen.tujuan() : penerimaBawaan;
        if (penerima == null || penerima.isBlank()) {
            throw new GagalKeluaranException("Alamat email penerima tidak tersedia");
        }
        keluaran.println("[EMAIL] Kepada: " + penerima + " | Subjek: " + dokumen.judul());
        keluaran.println("  (" + dokumen.baris().size() + " baris, ditutup tanda tangan 'Sistem Kasir UMKM UNAMIN')");
    }
}
