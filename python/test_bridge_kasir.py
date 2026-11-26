import unittest

from bridge_kasir import (BerkasPdf, GagalKeluaran, Item, KirimWhatsApp, NotaUtangPelanggan,
                          PrinterThermal58, StrukPenjualan, Transaksi)


class Tiruan(BerkasPdf):
    def __init__(self, aktif=True, gagal=False):
        self._aktif, self._gagal, self.diterima = aktif, gagal, []

    def aktif(self):
        return self._aktif

    def keluarkan(self, dokumen):
        if self._gagal:
            raise GagalKeluaran("tiruan")
        self.diterima.append(dokumen)


T = Transaksi("INV-1", "Ibu Marlina", "081345678901", (Item("Nasi", 5, 15000),), 60000)
LUNAS = Transaksi("INV-2", "Pak Yohanes", "0812345678", (Item("Teh", 2, 5000),), 10000)


class BridgeTest(unittest.TestCase):
    def test_fallback_saat_tidak_aktif(self):
        utama, cadangan = Tiruan(aktif=False), Tiruan()
        ok, via, _ = NotaUtangPelanggan(T, utama, [cadangan]).terbitkan()
        self.assertTrue(ok)
        self.assertEqual(len(cadangan.diterima), 1)

    def test_fallback_saat_exception(self):
        utama, cadangan = Tiruan(gagal=True), Tiruan()
        doc = StrukPenjualan(T, utama, [cadangan])
        doc.terbitkan()
        self.assertIs(doc.media, cadangan)

    def test_nota_menolak_transaksi_lunas(self):
        with self.assertRaises(ValueError):
            NotaUtangPelanggan(LUNAS, Tiruan())

    def test_isi_sama_untuk_implementor_berbeda(self):
        self.assertEqual(StrukPenjualan(T, Tiruan()).susun(), StrukPenjualan(T, Tiruan()).susun())


if __name__ == "__main__":
    unittest.main()
