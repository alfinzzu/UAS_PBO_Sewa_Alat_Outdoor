package sewaalat.strategy.pembayaran;

/**
 * Implementasi pembayaran non-tunai menggunakan QRIS dengan biaya admin tetap.
 */
public class PembayaranQris implements MetodePembayaran {
    private final double biayaAdmin = 2000.0;
    private final String kodeReferensi;

    public PembayaranQris(String kodeReferensi) {
        this.kodeReferensi = kodeReferensi == null ? "" : kodeReferensi.trim();
    }

    @Override
    public String getNamaMetode() {
        return "QRIS";
    }

    @Override
    public double hitungBiayaAdmin(double totalTagihan) {
        return biayaAdmin;
    }

    @Override
    public boolean prosesPembayaran(double totalYangHarusDibayar, double nominalDibayar) {
        return !kodeReferensi.isEmpty()
                && totalYangHarusDibayar >= 0
                && nominalDibayar >= totalYangHarusDibayar;
    }

    @Override
    public String getRingkasanPembayaran() {
        return "QRIS | Kode Ref: " + kodeReferensi + " | Admin: Rp" + Math.round(biayaAdmin);
    }
}
