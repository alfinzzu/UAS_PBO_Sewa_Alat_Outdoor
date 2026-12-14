package sewaalat.strategy.diskon;

import sewaalat.model.Pelanggan;

/**
 * Strategi diskon berdasarkan minimal durasi hari penyewaan.
 */
public class DiskonDurasi implements DiskonStrategy {
    private final int minimalHari;
    private final double persentase;

    public DiskonDurasi(int minimalHari, double persentase) {
        if (minimalHari <= 0) {
            throw new IllegalArgumentException("Minimal hari harus lebih dari 0.");
        }
        if (persentase <= 0 || persentase > 1.0) {
            throw new IllegalArgumentException("Persentase diskon harus antara 0 dan 1.");
        }
        this.minimalHari = minimalHari;
        this.persentase = persentase;
    }

    @Override
    public String getNamaDiskon() {
        return "Diskon Durasi >= " + minimalHari + " Hari (" + Math.round(persentase * 100) + "%)";
    }

    @Override
    public boolean isMemenuhiSyarat(Pelanggan pelanggan, int durasiHari) {
        return durasiHari >= minimalHari;
    }

    @Override
    public double hitungDiskon(double subtotalSewa, Pelanggan pelanggan, int durasiHari) {
        if (!isMemenuhiSyarat(pelanggan, durasiHari) || subtotalSewa <= 0) {
            return 0.0;
        }
        return subtotalSewa * persentase;
    }
}
