package sewaalat.strategy.pembayaran;

/**
 * Implementasi pembayaran tunai tanpa biaya admin dengan perhitungan kembalian.
 */
public class PembayaranTunai implements MetodePembayaran {
    private double nominalDibayar;
    private double kembalian;

    @Override
    public String getNamaMetode() {
        return "Tunai";
    }

    @Override
    public double hitungBiayaAdmin(double totalTagihan) {
        return 0.0;
    }

    @Override
    public boolean prosesPembayaran(double totalYangHarusDibayar, double nominalDibayar) {
        if (totalYangHarusDibayar < 0 || nominalDibayar < totalYangHarusDibayar) {
            return false;
        }
        this.nominalDibayar = nominalDibayar;
        this.kembalian = nominalDibayar - totalYangHarusDibayar;
        return true;
    }

    @Override
    public String getRingkasanPembayaran() {
        return "Tunai | Dibayar: Rp" + Math.round(nominalDibayar)
                + " | Kembalian: Rp" + Math.round(kembalian);
    }

    public double getKembalian() {
        return kembalian;
    }
}
