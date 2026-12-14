package sewaalat.strategy.diskon;

import sewaalat.model.Pelanggan;

/**
 * Kontrak strategi perhitungan diskon penyewaan alat outdoor.
 */
public interface DiskonStrategy {
    String getNamaDiskon();

    boolean isMemenuhiSyarat(Pelanggan pelanggan, int durasiHari);

    double hitungDiskon(double subtotalSewa, Pelanggan pelanggan, int durasiHari);
}
