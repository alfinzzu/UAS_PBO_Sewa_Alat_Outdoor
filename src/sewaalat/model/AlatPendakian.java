package sewaalat.model;

/**
 * Representasi alat kategori pendakian seperti carrier, trekking pole, atau sleeping bag.
 */
public class AlatPendakian extends AlatOutdoor {
    private String ukuranAtauKapasitas;
    private String bahanUtama;

    public AlatPendakian(String kodeAlat, String namaAlat, double hargaSewaPerHari, int stok,
            String ukuranAtauKapasitas, String bahanUtama) {
        super(kodeAlat, namaAlat, hargaSewaPerHari, stok);
        if (ukuranAtauKapasitas == null || ukuranAtauKapasitas.trim().isEmpty()) {
            throw new IllegalArgumentException("Ukuran atau kapasitas tidak boleh kosong.");
        }
        if (bahanUtama == null || bahanUtama.trim().isEmpty()) {
            throw new IllegalArgumentException("Bahan utama tidak boleh kosong.");
        }
        this.ukuranAtauKapasitas = ukuranAtauKapasitas.trim();
        this.bahanUtama = bahanUtama.trim();
    }

    public String getUkuranAtauKapasitas() {
        return ukuranAtauKapasitas;
    }

    public String getBahanUtama() {
        return bahanUtama;
    }

    @Override
    public String getKategori() {
        return "Pendakian";
    }

    @Override
    public double hitungBiayaTambahan(int jumlah) {
        return 0.0;
    }

    @Override
    public double hitungDepositPerUnit() {
        return getHargaSewaPerHari() * 1.0;
    }

    @Override
    public double hitungDendaKerusakan(KondisiAlat kondisi, int jumlah) {
        if (kondisi == null || jumlah <= 0) {
            return 0.0;
        }
        switch (kondisi) {
            case RUSAK_RINGAN:
                return getHargaSewaPerHari() * 1.0 * jumlah;
            case RUSAK_BERAT:
                return getHargaSewaPerHari() * 3.0 * jumlah;
            case BAIK:
            default:
                return 0.0;
        }
    }

    @Override
    public String getInfoSpesifik() {
        return ukuranAtauKapasitas + " | Bahan: " + bahanUtama;
    }
}
