package sewaalat.model;

/**
 * Representasi alat kategori elektronik seperti headlamp, GPS, atau powerbank outdoor.
 */
public class AlatElektronik extends AlatOutdoor {
    private String tipeDaya;
    private boolean wajibCekFungsi;

    public AlatElektronik(String kodeAlat, String namaAlat, double hargaSewaPerHari, int stok,
            String tipeDaya, boolean wajibCekFungsi) {
        super(kodeAlat, namaAlat, hargaSewaPerHari, stok);
        if (tipeDaya == null || tipeDaya.trim().isEmpty()) {
            throw new IllegalArgumentException("Tipe daya tidak boleh kosong.");
        }
        this.tipeDaya = tipeDaya.trim();
        this.wajibCekFungsi = wajibCekFungsi;
    }

    public String getTipeDaya() {
        return tipeDaya;
    }

    public boolean isWajibCekFungsi() {
        return wajibCekFungsi;
    }

    @Override
    public String getKategori() {
        return "Elektronik";
    }

    @Override
    public double hitungBiayaTambahan(int jumlah) {
        return 0.0;
    }

    @Override
    public double hitungDepositPerUnit() {
        return getHargaSewaPerHari() * 2.5;
    }

    @Override
    public double hitungDendaKerusakan(KondisiAlat kondisi, int jumlah) {
        if (kondisi == null || jumlah <= 0) {
            return 0.0;
        }
        switch (kondisi) {
            case RUSAK_RINGAN:
                return getHargaSewaPerHari() * 2.0 * jumlah;
            case RUSAK_BERAT:
                return getHargaSewaPerHari() * 5.0 * jumlah;
            case BAIK:
            default:
                return 0.0;
        }
    }

    @Override
    public String getInfoSpesifik() {
        return "Daya: " + tipeDaya + (wajibCekFungsi ? " | Wajib Cek Fungsi" : "");
    }
}
