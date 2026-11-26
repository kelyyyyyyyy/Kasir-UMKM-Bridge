package kasir.implementor;

import java.util.ArrayList;
import java.util.List;

/** Fungsi bantu pemformatan teks untuk implementor. */
final class TeksUtil {
    private TeksUtil() { }

    static String ulang(char c, int n) {
        return String.valueOf(c).repeat(Math.max(0, n));
    }

    static String tengah(String teks, int lebar) {
        if (teks.length() >= lebar) {
            return teks;
        }
        return " ".repeat((lebar - teks.length()) / 2) + teks;
    }

    /** Membungkus teks per kata agar tidak melebihi lebar kolom. */
    static List<String> bungkus(String teks, int lebar) {
        List<String> hasil = new ArrayList<>();
        if (teks.length() <= lebar) {
            hasil.add(teks);                       // baris pendek dipertahankan apa adanya (termasuk indentasi)
            return hasil;
        }
        StringBuilder baris = new StringBuilder();
        for (String kata : teks.split(" ")) {
            while (kata.length() > lebar) {
                if (baris.length() > 0) {
                    hasil.add(baris.toString());
                    baris.setLength(0);
                }
                hasil.add(kata.substring(0, lebar));
                kata = kata.substring(lebar);
            }
            if (baris.length() == 0) {
                baris.append(kata);
            } else if (baris.length() + 1 + kata.length() <= lebar) {
                baris.append(' ').append(kata);
            } else {
                hasil.add(baris.toString());
                baris.setLength(0);
                baris.append(kata);
            }
        }
        hasil.add(baris.toString());
        return hasil;
    }

    static String potong(String teks, int batas) {
        if (teks.length() <= batas) {
            return teks;
        }
        return teks.substring(0, batas - 3) + "...";
    }
}
