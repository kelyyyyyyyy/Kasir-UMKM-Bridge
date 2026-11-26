package kasir.abstraksi;

import java.time.format.DateTimeFormatter;

/** Format tanggal bersama untuk seluruh Refined Abstraction. */
final class Format {
    static final DateTimeFormatter TANGGAL = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    static final DateTimeFormatter WAKTU = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private Format() { }
}
