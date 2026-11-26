package kasir.implementor;

import java.io.PrintStream;
import java.util.Properties;

/** Concrete Implementor: pesan WhatsApp (simulasi). Memvalidasi nomor dan membatasi panjang pesan. */
public class KirimWhatsApp implements MediaKeluaran {
    public static final int BATAS_KARAKTER = 1000;

    private final boolean aktif;
    private final PrintStream keluaran;

    public KirimWhatsApp(Properties konfig) {
        this(konfig, System.out);
    }

    public KirimWhatsApp(Properties konfig, PrintStream keluaran) {
        this.aktif = Boolean.parseBoolean(konfig.getProperty("whatsapp.aktif", "true"));
        this.keluaran = keluaran;
    }

    @Override
    public String nama() {
        return "WhatsApp";
    }

    @Override
    public boolean aktif() {
        return aktif;
    }

    @Override
    public void keluarkan(Dokumen dokumen) throws GagalKeluaranException {
        String nomor = normalisasi(dokumen.tujuan());
        StringBuilder pesan = new StringBuilder("*").append(dokumen.judul()).append("*\n");
        for (String baris : dokumen.baris()) {
            pesan.append(Dokumen.GARIS.equals(baris) ? "- - - - - - - - - -" : baris).append('\n');
        }
        String isi = TeksUtil.potong(pesan.toString().stripTrailing(), BATAS_KARAKTER);
        keluaran.println("[WA -> +" + nomor + "]");
        isi.lines().forEach(l -> keluaran.println("  " + l));
    }

    /** Mengubah 08xx menjadi 628xx dan menolak nomor yang tidak wajar. */
    static String normalisasi(String tujuan) throws GagalKeluaranException {
        if (tujuan == null || tujuan.isBlank()) {
            throw new GagalKeluaranException("Nomor WhatsApp tujuan tidak tersedia");
        }
        String digit = tujuan.replaceAll("[\\s\\-+()]", "");
        if (digit.startsWith("0")) {
            digit = "62" + digit.substring(1);
        }
        if (!digit.matches("62\\d{8,12}")) {
            throw new GagalKeluaranException("Nomor WhatsApp tidak valid: " + tujuan);
        }
        return digit;
    }
}
