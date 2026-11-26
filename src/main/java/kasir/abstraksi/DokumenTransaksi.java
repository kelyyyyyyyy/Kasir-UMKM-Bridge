package kasir.abstraksi;

import kasir.implementor.Dokumen;
import kasir.implementor.GagalKeluaranException;
import kasir.implementor.MediaKeluaran;
import kasir.model.UsahaUmkm;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/** Abstraction pada Bridge Pattern: menyusun isi dokumen, lalu menyerahkan pengeluarannya ke media. */
public abstract class DokumenTransaksi {
    protected MediaKeluaran media;                       // jembatan ke hierarki implementor
    private final List<MediaKeluaran> cadangan = new ArrayList<>();
    protected final UsahaUmkm usaha;

    protected DokumenTransaksi(UsahaUmkm usaha, MediaKeluaran media) {
        this.usaha = Objects.requireNonNull(usaha, "usaha");
        this.media = Objects.requireNonNull(media, "media");
    }

    public void setMedia(MediaKeluaran mediaBaru) {
        this.media = Objects.requireNonNull(mediaBaru, "media");
    }

    public MediaKeluaran getMedia() {
        return media;
    }

    public void setCadangan(List<MediaKeluaran> daftar) {
        cadangan.clear();
        cadangan.addAll(daftar);
    }

    protected abstract String kode();

    protected abstract String susunJudul();

    protected abstract List<String> susunIsi();

    /** Alamat tujuan (misalnya nomor WhatsApp); null bila dokumen tidak punya tujuan khusus. */
    protected String susunTujuan() {
        return null;
    }

    /** Template: kepala usaha + isi khas jenis dokumen. */
    public final Dokumen susunDokumen() {
        List<String> baris = new ArrayList<>();
        baris.add(usaha.nama());
        baris.add(usaha.alamat());
        baris.add(Dokumen.GARIS);
        baris.addAll(susunIsi());
        return new Dokumen(kode(), susunJudul(), baris, susunTujuan());
    }

    /** Mengeluarkan dokumen ke media utama; bila tidak aktif atau gagal, beralih ke media cadangan. */
    public final HasilPenerbitan terbitkan() {
        Dokumen dokumen = susunDokumen();
        List<String> riwayat = new ArrayList<>();
        List<MediaKeluaran> antrean = new ArrayList<>();
        antrean.add(media);
        antrean.addAll(cadangan);

        for (MediaKeluaran kandidat : antrean) {
            if (!kandidat.aktif()) {
                riwayat.add(kandidat.nama() + " tidak aktif");
                continue;
            }
            try {
                kandidat.keluarkan(dokumen);
                boolean beralih = kandidat != media;
                if (beralih) {
                    MediaKeluaran lama = media;
                    cadangan.remove(kandidat);
                    cadangan.add(lama);
                    setMedia(kandidat);                  // jembatan dialihkan saat runtime
                }
                return new HasilPenerbitan(true, kandidat.nama(), beralih, riwayat);
            } catch (GagalKeluaranException e) {
                riwayat.add(kandidat.nama() + " gagal: " + e.getMessage());
            }
        }
        return new HasilPenerbitan(false, null, false, riwayat);
    }
}
