package kasir.model;

import java.util.Objects;

public record ItemTransaksi(String nama, int jumlah, long hargaSatuan) {
    public ItemTransaksi {
        Objects.requireNonNull(nama, "nama");
        if (jumlah <= 0) {
            throw new IllegalArgumentException("Jumlah harus positif");
        }
        if (hargaSatuan < 0) {
            throw new IllegalArgumentException("Harga tidak boleh negatif");
        }
    }

    public long subtotal() {
        return (long) jumlah * hargaSatuan;
    }
}
