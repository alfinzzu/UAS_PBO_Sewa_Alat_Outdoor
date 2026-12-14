package sewaalat.model;

/**
 * Representasi alat kategori shelter seperti tenda, flysheet, atau bivak.
 */
public final class AlatShelter extends AlatOutdoor {
    private int kapasitasOrang;
    private double biayaPerawatan;

    public AlatShelter(String kodeAlat, String namaAlat, double hargaSewaPerHari, int stok,
            int kapasitasOrang, double biayaPerawatan) {
        super(kodeAlat, namaAlat, hargaSewaPerHari, stok);
        validasiPositif(kapasitasOrang, "Kapasitas orang");
        validasiPositif(biayaPerawatan, "Biaya perawatan");
        this.kapasitasOrang = kapasitasOrang;
        this.biayaPerawatan = biayaPerawatan;
    }

    public int getKapasitasOrang() {
        return kapasitasOrang;
    }

    public double getBiayaPerawatan() {
        return biayaPerawatan;
    }

    @Override
    public String getKategori() {
        return "Shelter";
    }

    @Override
    public double hitungBiayaTambahan(int jumlah) {
        if (jumlah <= 0) {
            return 0.0;
        }
        return biayaPerawatan * jumlah;
    }

    @Override
    public double hitungDepositPerUnit() {
        return getHargaSewaPerHari() * 2.0;
    }

    @Override
    public double hitungDendaKerusakan(KondisiAlat kondisi, int jumlah) {
        if (kondisi == null || jumlah <= 0) {
            return 0.0;
        }
        switch (kondisi) {
            case RUSAK_RINGAN:
                return getHargaSewaPerHari() * 1.5 * jumlah;
            case RUSAK_BERAT:
                return getHargaSewaPerHari() * 4.0 * jumlah;
            case BAIK:
            default:
                return 0.0;
        }
    }

    @Override
    public String getInfoSpesifik() {
        return "Kapasitas " + kapasitasOrang + " org | Perawatan Rp" + (long) biayaPerawatan;
    }
}
