package kasir.model;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

public record Transaksi(String nomor, LocalDateTime waktu, String kasir,
                        Pelanggan pelanggan, List<ItemTransaksi> item, long dibayar) {
    public Transaksi {
        Objects.requireNonNull(nomor, "nomor");
        Objects.requireNonNull(waktu, "waktu");
        Objects.requireNonNull(kasir, "kasir");
        Objects.requireNonNull(pelanggan, "pelanggan");
        item = List.copyOf(item);
        if (item.isEmpty()) {
            throw new IllegalArgumentException("Transaksi minimal memuat satu item");
        }
        if (dibayar < 0) {
            throw new IllegalArgumentException("Jumlah bayar tidak boleh negatif");
        }
    }

    public long total() {
        return item.stream().mapToLong(ItemTransaksi::subtotal).sum();
    }

    public long kembalian() {
        return Math.max(0, dibayar - total());
    }

    public long sisaUtang() {
        return Math.max(0, total() - dibayar);
    }

    public boolean lunas() {
        return sisaUtang() == 0;
    }
}
