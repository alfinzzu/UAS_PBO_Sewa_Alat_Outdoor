package sewaalat.model;

/**
 * Representasi satu baris item alat yang disewa beserta jumlah dan kondisi pengembalian.
 */
public class ItemSewa {
    private AlatOutdoor alat;
    private int jumlah;
    private KondisiAlat kondisiKembali;

    public ItemSewa(AlatOutdoor alat, int jumlah) {
        if (alat == null) {
            throw new IllegalArgumentException("Alat outdoor tidak boleh null.");
        }
        if (jumlah <= 0) {
            throw new IllegalArgumentException("Jumlah item sewa harus lebih dari 0.");
        }
        this.alat = alat;
        this.jumlah = jumlah;
        this.kondisiKembali = KondisiAlat.BAIK;
    }

    public AlatOutdoor getAlat() {
        return alat;
    }

    public int getJumlah() {
        return jumlah;
    }

    public KondisiAlat getKondisiKembali() {
        return kondisiKembali;
    }

    public void setKondisiKembali(KondisiAlat kondisi) {
        if (kondisi == null) {
            throw new IllegalArgumentException("Kondisi kembali tidak boleh null.");
        }
        this.kondisiKembali = kondisi;
    }

    public double hitungBiayaSewa(int durasiHari) {
        if (durasiHari <= 0) {
            throw new IllegalArgumentException("Durasi sewa harus lebih dari 0 hari.");
        }
        return alat.getHargaSewaPerHari() * jumlah * durasiHari;
    }

    public double hitungBiayaTambahan() {
        return alat.hitungBiayaTambahan(jumlah);
    }

    public double hitungTotalDeposit() {
        return alat.hitungDepositPerUnit() * jumlah;
    }

    public double hitungDendaKeterlambatan(int hariTerlambat) {
        if (hariTerlambat <= 0) {
            return 0.0;
        }
        return alat.getHargaSewaPerHari() * jumlah * hariTerlambat * 1.25;
    }

    public double hitungDendaKerusakan() {
        return alat.hitungDendaKerusakan(kondisiKembali, jumlah);
    }
}
