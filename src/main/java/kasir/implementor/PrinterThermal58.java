package kasir.implementor;

import java.io.PrintStream;
import java.util.Properties;

/** Concrete Implementor: printer thermal 58 mm (32 kolom). Keluaran disimulasikan dengan PrintStream. */
public class PrinterThermal58 implements MediaKeluaran {
    private final int lebar;
    private final boolean aktif;
    private final boolean kertasHabis;
    private final PrintStream keluaran;

    public PrinterThermal58(Properties konfig) {
        this(konfig, System.out);
    }

    public PrinterThermal58(Properties konfig, PrintStream keluaran) {
        this.lebar = Integer.parseInt(konfig.getProperty("thermal58.lebar", "32"));
        this.aktif = Boolean.parseBoolean(konfig.getProperty("thermal58.aktif", "true"));
        this.kertasHabis = Boolean.parseBoolean(konfig.getProperty("thermal58.kertasHabis", "false"));
        this.keluaran = keluaran;
    }

    @Override
    public String nama() {
        return "Printer Thermal 58 mm";
    }

    @Override
    public boolean aktif() {
        return aktif;
    }

    @Override
    public void keluarkan(Dokumen dokumen) throws GagalKeluaranException {
        if (kertasHabis) {
            throw new GagalKeluaranException("Kertas printer thermal habis");
        }
        String garis = TeksUtil.ulang('-', lebar);
        keluaran.println("[THERMAL-58]");
        keluaran.println(TeksUtil.tengah(dokumen.judul(), lebar));
        keluaran.println(garis);
        for (String baris : dokumen.baris()) {
            if (Dokumen.GARIS.equals(baris)) {
                keluaran.println(garis);
            } else {
                TeksUtil.bungkus(baris, lebar).forEach(keluaran::println);
            }
        }
        keluaran.println(garis);
        keluaran.println("[potong kertas]");
    }
}
