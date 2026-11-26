package kasir.model;

import java.util.Objects;

public record UsahaUmkm(String nama, String alamat, String noWaPemilik) {
    public UsahaUmkm {
        Objects.requireNonNull(nama, "nama");
        Objects.requireNonNull(alamat, "alamat");
    }
}
