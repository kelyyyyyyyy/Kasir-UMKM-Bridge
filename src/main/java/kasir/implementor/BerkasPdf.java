package kasir.implementor;

import java.io.PrintStream;
import java.util.Properties;

/** Concrete Implementor: berkas PDF. Penyimpanan berkas disimulasikan dengan PrintStream. */
public class BerkasPdf implements MediaKeluaran {
    private final String folder;
    private final int barisPerHalaman;
    private final boolean aktif;
    private final PrintStream keluaran;

    public BerkasPdf(Properties konfig) {
        this(konfig, System.out);
    }

    public BerkasPdf(Properties konfig, PrintStream keluaran) {
        this.folder = konfig.getProperty("pdf.folder", "keluaran");
        this.barisPerHalaman = Integer.parseInt(konfig.getProperty("pdf.barisPerHalaman", "40"));
        this.aktif = Boolean.parseBoolean(konfig.getProperty("pdf.aktif", "true"));
        this.keluaran = keluaran;
    }

    @Override
    public String nama() {
        return "Berkas PDF";
    }

    @Override
    public boolean aktif() {
        return aktif;
    }

    @Override
    public void keluarkan(Dokumen dokumen) throws GagalKeluaranException {
        String aman = dokumen.kode().replaceAll("[^A-Za-z0-9_-]", "_");
        int halaman = Math.max(1, (int) Math.ceil(dokumen.baris().size() / (double) barisPerHalaman));
        keluaran.println("[PDF] Berkas disimpan: " + folder + "/" + aman + ".pdf"
                + " | judul \"" + dokumen.judul() + "\" | " + dokumen.baris().size()
                + " baris | " + halaman + " halaman");
    }
}
