package kasir.abstraksi;

import java.util.List;

/** Ringkasan hasil penerbitan dokumen, termasuk catatan kegagalan media sebelum fallback. */
public record HasilPenerbitan(boolean berhasil, String mediaDipakai, boolean beralih, List<String> riwayat) {
    public HasilPenerbitan {
        riwayat = List.copyOf(riwayat);
    }
}
