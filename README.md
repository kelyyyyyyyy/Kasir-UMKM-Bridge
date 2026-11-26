# Kasir dan Nota UMKM - Bridge Pattern (Tema T4)

Prototipe tugas kelompok PBO Pertemuan 10 (Program Studi Teknik Informatika, Universitas Muhammadiyah Sorong).
Sistem mencetak tiga jenis dokumen transaksi UMKM binaan kampus ke tiga media keluaran dengan Bridge Pattern.

| Dimensi | Varian |
| --- | --- |
| Abstraksi (`kasir.abstraksi`) | `StrukPenjualan`, `LaporanHarian`, `NotaUtangPelanggan` |
| Implementasi (`kasir.implementor`) | `PrinterThermal58`, `BerkasPdf`, `KirimWhatsApp` |

Pemilihan implementor dilakukan `MediaFactory` berdasarkan `src/main/resources/config.properties`.
Bila media utama tidak aktif atau gagal, `DokumenTransaksi.terbitkan()` otomatis beralih ke media cadangan.

## Cara menjalankan (Java 21)
```
mvn test                                   # menjalankan pengujian JUnit 5
mvn compile exec:java -Dexec.mainClass=kasir.app.AplikasiKasir
```
Tanpa Maven: kompilasi seluruh `src/main/java`, salin `config.properties` ke folder keluaran kelas, lalu jalankan `kasir.app.AplikasiKasir`.

## Porting Python 3.10+
```
cd python && python test_bridge_kasir.py && python bridge_kasir.py
```

## Pembagian peran
Lihat Lampiran A pada laporan teknis. Setiap anggota wajib menjadi penulis commit sesuai perannya.
