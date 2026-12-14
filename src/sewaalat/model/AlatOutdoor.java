package sewaalat.model;

/**
 * Kelas abstrak dasar untuk seluruh peralatan outdoor yang disewakan.
 */
public abstract class AlatOutdoor {
    private String kodeAlat;
    private String namaAlat;
    private double hargaSewaPerHari;
    private int stok;

    public AlatOutdoor(String kodeAlat, String namaAlat, double hargaSewaPerHari, int stok) {
        if (kodeAlat == null || kodeAlat.trim().isEmpty()) {
            throw new IllegalArgumentException("Kode alat tidak boleh kosong.");
        }
        if (namaAlat == null || namaAlat.trim().isEmpty()) {
            throw new IllegalArgumentException("Nama alat tidak boleh kosong.");
        }
        validasiPositif(hargaSewaPerHari, "Harga sewa per hari");
        if (stok < 0) {
            throw new IllegalArgumentException("Stok alat tidak boleh bernilai negatif.");
        }
        this.kodeAlat = kodeAlat.trim();
        this.namaAlat = namaAlat.trim();
        this.hargaSewaPerHari = hargaSewaPerHari;
        this.stok = stok;
    }

    protected final void validasiPositif(double nilai, String namaField) {
        if (nilai <= 0) {
            throw new IllegalArgumentException(namaField + " harus lebih besar dari 0.");
        }
    }

    public void kurangiStok(int jumlah) {
        if (jumlah <= 0) {
            throw new IllegalArgumentException("Jumlah pengurangan stok harus lebih dari 0.");
        }
        if (stok < jumlah) {
            throw new IllegalStateException("Stok alat " + namaAlat + " tidak mencukupi.");
        }
        stok -= jumlah;
    }

    public void tambahStok(int jumlah) {
        if (jumlah <= 0) {
            throw new IllegalArgumentException("Jumlah penambahan stok harus lebih dari 0.");
        }
        stok += jumlah;
    }

    public boolean isStokCukup(int jumlah) {
        return jumlah > 0 && stok >= jumlah;
    }

    public String getKodeAlat() {
        return kodeAlat;
    }

    public String getNamaAlat() {
        return namaAlat;
    }

    public double getHargaSewaPerHari() {
        return hargaSewaPerHari;
    }

    public int getStok() {
        return stok;
    }

    public abstract String getKategori();

    public abstract double hitungBiayaTambahan(int jumlah);

    public abstract double hitungDepositPerUnit();

    public abstract double hitungDendaKerusakan(KondisiAlat kondisi, int jumlah);

    public abstract String getInfoSpesifik();
}
