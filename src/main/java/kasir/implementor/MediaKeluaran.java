package kasir.implementor;

/**
 * Implementor pada Bridge Pattern. Hanya memuat operasi primitif;
 * tidak ada metode yang menyebut jenis dokumen (struk, laporan, nota).
 */
public interface MediaKeluaran {
    String nama();

    boolean aktif();

    void keluarkan(Dokumen dokumen) throws GagalKeluaranException;
}
