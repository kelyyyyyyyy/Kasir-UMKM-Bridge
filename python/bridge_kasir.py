"""Porting sebagian sistem Kasir dan Nota UMKM (T4) ke Python 3.10+ dengan abc.ABC.

Bagian yang diporting: antarmuka Implementor, dua Concrete Implementor (thermal 58 mm
dan WhatsApp) ditambah PDF, serta Abstraction dengan dua Refined Abstraction.
"""
from __future__ import annotations

import re
from abc import ABC, abstractmethod
from dataclasses import dataclass, field

GARIS = "---"


class GagalKeluaran(Exception):
    """Dilempar implementor ketika dokumen gagal dikeluarkan."""


@dataclass(frozen=True)
class Item:
    nama: str
    jumlah: int
    harga: int

    @property
    def subtotal(self) -> int:
        return self.jumlah * self.harga


@dataclass(frozen=True)
class Transaksi:
    nomor: str
    pelanggan: str
    no_wa: str | None
    item: tuple[Item, ...]
    dibayar: int

    @property
    def total(self) -> int:
        return sum(i.subtotal for i in self.item)

    @property
    def sisa_utang(self) -> int:
        return max(0, self.total - self.dibayar)


def rupiah(n: int) -> str:
    return "Rp " + f"{n:,}".replace(",", ".")


@dataclass(frozen=True)
class Dokumen:
    kode: str
    judul: str
    baris: tuple[str, ...]
    tujuan: str | None = None


# ---------------- Implementor ----------------
class MediaKeluaran(ABC):
    @abstractmethod
    def nama(self) -> str: ...

    @abstractmethod
    def aktif(self) -> bool: ...

    @abstractmethod
    def keluarkan(self, dokumen: Dokumen) -> None: ...


class PrinterThermal58(MediaKeluaran):
    LEBAR = 32

    def __init__(self, kertas_habis: bool = False):
        self.kertas_habis = kertas_habis

    def nama(self) -> str:
        return "Printer Thermal 58 mm"

    def aktif(self) -> bool:
        return True

    def keluarkan(self, dokumen: Dokumen) -> None:
        if self.kertas_habis:
            raise GagalKeluaran("Kertas printer thermal habis")
        garis = "-" * self.LEBAR
        print("[THERMAL-58]")
        print(dokumen.judul.center(self.LEBAR).rstrip())
        for b in dokumen.baris:
            print(garis if b == GARIS else b[: self.LEBAR])
        print("[potong kertas]")


class KirimWhatsApp(MediaKeluaran):
    def __init__(self, online: bool = True):
        self.online = online

    def nama(self) -> str:
        return "WhatsApp"

    def aktif(self) -> bool:
        return self.online

    def keluarkan(self, dokumen: Dokumen) -> None:
        digit = re.sub(r"[\s\-+()]", "", dokumen.tujuan or "")
        if digit.startswith("0"):
            digit = "62" + digit[1:]
        if not re.fullmatch(r"62\d{8,12}", digit):
            raise GagalKeluaran(f"Nomor WhatsApp tidak valid: {dokumen.tujuan}")
        print(f"[WA -> +{digit}] *{dokumen.judul}*")
        for b in dokumen.baris:
            print("  " + ("- - - - - - - - - -" if b == GARIS else b))


class BerkasPdf(MediaKeluaran):
    def nama(self) -> str:
        return "Berkas PDF"

    def aktif(self) -> bool:
        return True

    def keluarkan(self, dokumen: Dokumen) -> None:
        print(f"[PDF] Berkas disimpan: keluaran/{dokumen.kode}.pdf ({len(dokumen.baris)} baris)")


# ---------------- Abstraction ----------------
class DokumenTransaksi(ABC):
    def __init__(self, media: MediaKeluaran, cadangan: list[MediaKeluaran] | None = None):
        self.media = media                       # jembatan, diterima dari luar
        self.cadangan = list(cadangan or [])

    def set_media(self, media_baru: MediaKeluaran) -> None:
        self.media = media_baru

    @abstractmethod
    def kode(self) -> str: ...

    @abstractmethod
    def judul(self) -> str: ...

    @abstractmethod
    def isi(self) -> list[str]: ...

    def tujuan(self) -> str | None:
        return None

    def susun(self) -> Dokumen:
        return Dokumen(self.kode(), self.judul(), tuple(self.isi()), self.tujuan())

    def terbitkan(self) -> tuple[bool, str | None, list[str]]:
        dokumen, riwayat = self.susun(), []
        for kandidat in [self.media, *self.cadangan]:
            if not kandidat.aktif():
                riwayat.append(f"{kandidat.nama()} tidak aktif")
                continue
            try:
                kandidat.keluarkan(dokumen)
            except GagalKeluaran as e:
                riwayat.append(f"{kandidat.nama()} gagal: {e}")
                continue
            if kandidat is not self.media:
                self.cadangan.remove(kandidat)
                self.cadangan.append(self.media)
                self.set_media(kandidat)         # penggantian implementor saat runtime
            return True, kandidat.nama(), riwayat
        return False, None, riwayat


class StrukPenjualan(DokumenTransaksi):
    def __init__(self, transaksi: Transaksi, media: MediaKeluaran, cadangan=None):
        super().__init__(media, cadangan)
        self.t = transaksi

    def kode(self) -> str:
        return self.t.nomor

    def judul(self) -> str:
        return "STRUK PENJUALAN"

    def isi(self) -> list[str]:
        baris = [f"No : {self.t.nomor}", f"Pelanggan: {self.t.pelanggan}", GARIS]
        for i in self.t.item:
            baris += [i.nama, f"  {i.jumlah} x {i.harga:,} = {i.subtotal:,}".replace(",", ".")]
        baris += [GARIS, f"Total : {rupiah(self.t.total)}", f"Bayar : {rupiah(self.t.dibayar)}"]
        return baris

    def tujuan(self) -> str | None:
        return self.t.no_wa


class NotaUtangPelanggan(DokumenTransaksi):
    def __init__(self, transaksi: Transaksi, media: MediaKeluaran, cadangan=None):
        super().__init__(media, cadangan)
        if transaksi.sisa_utang == 0:
            raise ValueError("Transaksi sudah lunas, tidak ada utang yang dicatat")
        self.t = transaksi

    def kode(self) -> str:
        return "UTG-" + self.t.nomor

    def judul(self) -> str:
        return "NOTA UTANG PELANGGAN"

    def isi(self) -> list[str]:
        return [f"Pelanggan: {self.t.pelanggan}", f"Total : {rupiah(self.t.total)}",
                f"Sisa utang: {rupiah(self.t.sisa_utang)}", GARIS,
                "Dicatat sebagai amanah (QS. Al-Baqarah: 282)."]

    def tujuan(self) -> str | None:
        return self.t.no_wa


if __name__ == "__main__":
    t = Transaksi("INV-20261126-002", "Ibu Marlina", "081345678901",
                  (Item("Nasi Kuning", 5, 15000), Item("Pisang Goreng", 3, 10000)), 60000)
    print("=== Normal: nota utang via WhatsApp ===")
    ok, via, cat = NotaUtangPelanggan(t, KirimWhatsApp(), [BerkasPdf()]).terbitkan()
    print(f"-> berhasil={ok}, via={via}, catatan={cat}\n")
    print("=== Fallback: WhatsApp offline, dialihkan ke PDF ===")
    ok, via, cat = NotaUtangPelanggan(t, KirimWhatsApp(online=False), [BerkasPdf()]).terbitkan()
    print(f"-> berhasil={ok}, via={via}, catatan={cat}\n")
    print("=== Fallback: kertas habis, dialihkan ke PDF ===")
    ok, via, cat = StrukPenjualan(t, PrinterThermal58(kertas_habis=True), [BerkasPdf()]).terbitkan()
    print(f"-> berhasil={ok}, via={via}, catatan={cat}")
