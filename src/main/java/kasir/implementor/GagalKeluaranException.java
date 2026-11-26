package kasir.implementor;

/** Dilempar implementor ketika dokumen gagal dikeluarkan (kertas habis, nomor tidak valid, dst.). */
public class GagalKeluaranException extends Exception {
    public GagalKeluaranException(String pesan) {
        super(pesan);
    }
}
