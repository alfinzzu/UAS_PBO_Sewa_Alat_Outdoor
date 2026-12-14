package sewaalat.model;

import java.time.LocalDate;

/**
 * Detail pencatatan pengembalian alat, perhitungan denda, dan penyelesaian deposit.
 */
public class Pengembalian {
    private LocalDate tanggalKembali;
    private int hariTerlambat;
    private double totalDendaKeterlambatan;
    private double totalDendaKerusakan;
    private double sisaDepositDikembalikan;
    private double kekuranganBayar;

    public Pengembalian(LocalDate tanggalKembali, int hariTerlambat,
            double totalDendaKeterlambatan, double totalDendaKerusakan, double totalDeposit) {
        if (tanggalKembali == null) {
            throw new IllegalArgumentException("Tanggal kembali tidak boleh null.");
        }
        if (hariTerlambat < 0) {
            throw new IllegalArgumentException("Hari terlambat tidak boleh negatif.");
        }
        if (totalDendaKeterlambatan < 0 || totalDendaKerusakan < 0 || totalDeposit < 0) {
            throw new IllegalArgumentException("Nilai denda dan deposit tidak boleh negatif.");
        }
        this.tanggalKembali = tanggalKembali;
        this.hariTerlambat = hariTerlambat;
        this.totalDendaKeterlambatan = totalDendaKeterlambatan;
        this.totalDendaKerusakan = totalDendaKerusakan;
        hitungPenyelesaianDeposit(totalDeposit);
    }

    private void hitungPenyelesaianDeposit(double totalDeposit) {
        double totalDenda = hitungTotalDenda();
        if (totalDeposit >= totalDenda) {
            this.sisaDepositDikembalikan = totalDeposit - totalDenda;
            this.kekuranganBayar = 0.0;
        } else {
            this.sisaDepositDikembalikan = 0.0;
            this.kekuranganBayar = totalDenda - totalDeposit;
        }
    }

    public final double hitungTotalDenda() {
        return totalDendaKeterlambatan + totalDendaKerusakan;
    }

    public LocalDate getTanggalKembali() {
        return tanggalKembali;
    }

    public int getHariTerlambat() {
        return hariTerlambat;
    }

    public double getTotalDendaKeterlambatan() {
        return totalDendaKeterlambatan;
    }

    public double getTotalDendaKerusakan() {
        return totalDendaKerusakan;
    }

    public double getSisaDepositDikembalikan() {
        return sisaDepositDikembalikan;
    }

    public double getKekuranganBayar() {
        return kekuranganBayar;
    }
}
