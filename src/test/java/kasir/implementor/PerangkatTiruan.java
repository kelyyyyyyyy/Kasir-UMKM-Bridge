package kasir.implementor;

import java.util.ArrayList;
import java.util.List;

/** Implementor tiruan untuk pengujian: dapat diprogram aktif/gagal dan merekam dokumen yang diterima. */
public class PerangkatTiruan implements MediaKeluaran {
    private final String nama;
    private boolean aktif = true;
    private boolean gagal = false;
    private final List<Dokumen> diterima = new ArrayList<>();

    public PerangkatTiruan(String nama) {
        this.nama = nama;
    }

    public PerangkatTiruan aktif(boolean nilai) {
        this.aktif = nilai;
        return this;
    }

    public PerangkatTiruan gagal(boolean nilai) {
        this.gagal = nilai;
        return this;
    }

    public List<Dokumen> diterima() {
        return diterima;
    }

    @Override
    public String nama() {
        return nama;
    }

    @Override
    public boolean aktif() {
        return aktif;
    }

    @Override
    public void keluarkan(Dokumen dokumen) throws GagalKeluaranException {
        if (gagal) {
            throw new GagalKeluaranException("kegagalan tiruan pada " + nama);
        }
        diterima.add(dokumen);
    }
}
