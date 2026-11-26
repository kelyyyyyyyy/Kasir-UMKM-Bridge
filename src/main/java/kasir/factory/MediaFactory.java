package kasir.factory;

import kasir.implementor.MediaKeluaran;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Properties;

/**
 * Memilih Concrete Implementor berdasarkan config.properties, sehingga klien tidak
 * pernah menyebut kelas konkret. Kelas dimuat lewat nama yang tercantum di berkas konfigurasi.
 */
public final class MediaFactory {
    private final Properties konfig;

    public MediaFactory(Properties konfig) {
        this.konfig = konfig;
    }

    public MediaKeluaran buat(String kode) {
        String namaKelas = konfig.getProperty("media." + kode);
        if (namaKelas == null) {
            throw new IllegalArgumentException("Kode media tidak dikenal: " + kode);
        }
        try {
            return Class.forName(namaKelas)
                    .asSubclass(MediaKeluaran.class)
                    .getConstructor(Properties.class)
                    .newInstance(konfig);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Gagal membuat media " + kode + " (" + namaKelas + ")", e);
        }
    }

    public MediaKeluaran utama(String jenisDokumen) {
        String kode = konfig.getProperty(jenisDokumen + ".utama");
        if (kode == null) {
            throw new IllegalArgumentException("Media utama belum dikonfigurasi untuk: " + jenisDokumen);
        }
        return buat(kode.trim());
    }

    public List<MediaKeluaran> cadangan(String jenisDokumen) {
        List<MediaKeluaran> hasil = new ArrayList<>();
        String daftar = konfig.getProperty(jenisDokumen + ".cadangan", "");
        Arrays.stream(daftar.split(","))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .forEach(kode -> hasil.add(buat(kode)));
        return hasil;
    }
}
