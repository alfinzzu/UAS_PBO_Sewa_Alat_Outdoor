package sewaalat.strategy.diskon;

import sewaalat.model.Pelanggan;

/**
 * Strategi diskon khusus pelanggan berstatus member.
 */
public class DiskonMember implements DiskonStrategy {
    private final double persentase;

    public DiskonMember(double persentase) {
        if (persentase <= 0 || persentase > 1.0) {
            throw new IllegalArgumentException("Persentase diskon harus antara 0 dan 1.");
        }
        this.persentase = persentase;
    }

    @Override
    public String getNamaDiskon() {
        return "Diskon Member (" + Math.round(persentase * 100) + "%)";
    }

    @Override
    public boolean isMemenuhiSyarat(Pelanggan pelanggan, int durasiHari) {
        return pelanggan != null && pelanggan.isMember();
    }

    @Override
    public double hitungDiskon(double subtotalSewa, Pelanggan pelanggan, int durasiHari) {
        if (!isMemenuhiSyarat(pelanggan, durasiHari) || subtotalSewa <= 0) {
            return 0.0;
        }
        return subtotalSewa * persentase;
    }
}
