package sewaalat.strategy.diskon;

import sewaalat.model.Pelanggan;

/**
 * Strategi default tanpa potongan harga.
 */
public class TanpaDiskon implements DiskonStrategy {
    @Override
    public String getNamaDiskon() {
        return "Tanpa Diskon";
    }

    @Override
    public boolean isMemenuhiSyarat(Pelanggan pelanggan, int durasiHari) {
        return true;
    }

    @Override
    public double hitungDiskon(double subtotalSewa, Pelanggan pelanggan, int durasiHari) {
        return 0.0;
    }
}
