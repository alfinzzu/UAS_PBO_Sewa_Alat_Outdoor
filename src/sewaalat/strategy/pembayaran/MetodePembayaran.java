package sewaalat.strategy.pembayaran;

/**
 * Kontrak strategi metode pembayaran transaksi penyewaan.
 */
public interface MetodePembayaran {
    String getNamaMetode();

    double hitungBiayaAdmin(double totalTagihan);

    boolean prosesPembayaran(double totalYangHarusDibayar, double nominalDibayar);

    String getRingkasanPembayaran();
}
