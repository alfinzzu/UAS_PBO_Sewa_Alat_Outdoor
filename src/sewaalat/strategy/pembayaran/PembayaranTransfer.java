package sewaalat.strategy.pembayaran;

/**
 * Implementasi pembayaran transfer bank dengan biaya admin tetap.
 */
public class PembayaranTransfer implements MetodePembayaran {
    private final String namaBank;
    private final String nomorReferensi;
    private final double biayaAdmin = 2500.0;

    public PembayaranTransfer(String namaBank, String nomorReferensi) {
        this.namaBank = namaBank == null ? "" : namaBank.trim();
        this.nomorReferensi = nomorReferensi == null ? "" : nomorReferensi.trim();
    }

    @Override
    public String getNamaMetode() {
        return "Transfer Bank";
    }

    @Override
    public double hitungBiayaAdmin(double totalTagihan) {
        return biayaAdmin;
    }

    @Override
    public boolean prosesPembayaran(double totalYangHarusDibayar, double nominalDibayar) {
        return !namaBank.isEmpty()
                && !nomorReferensi.isEmpty()
                && totalYangHarusDibayar >= 0
                && nominalDibayar >= totalYangHarusDibayar;
    }

    @Override
    public String getRingkasanPembayaran() {
        return "Transfer " + namaBank + " | No. Ref: " + nomorReferensi
                + " | Admin: Rp" + Math.round(biayaAdmin);
    }
}
