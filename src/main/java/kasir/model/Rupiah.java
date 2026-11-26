package kasir.model;

/** Utilitas pemformatan nilai rupiah tanpa bergantung pada locale mesin. */
public final class Rupiah {
    private Rupiah() { }

    /** Contoh: 12500 menjadi "12.500". */
    public static String angka(long nilai) {
        String digit = Long.toString(Math.abs(nilai));
        StringBuilder sb = new StringBuilder();
        int hitung = 0;
        for (int i = digit.length() - 1; i >= 0; i--) {
            sb.append(digit.charAt(i));
            if (++hitung % 3 == 0 && i > 0) {
                sb.append('.');
            }
        }
        return (nilai < 0 ? "-" : "") + sb.reverse();
    }

    /** Contoh: 12500 menjadi "Rp 12.500". */
    public static String format(long nilai) {
        return "Rp " + angka(nilai);
    }
}
