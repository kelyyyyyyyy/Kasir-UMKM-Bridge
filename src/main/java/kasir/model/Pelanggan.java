package kasir.model;

import java.util.Objects;

/** Nomor WhatsApp boleh null untuk pelanggan umum. */
public record Pelanggan(String nama, String noWa) {
    public Pelanggan {
        Objects.requireNonNull(nama, "nama");
    }
}
