package sewaalat.model;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import sewaalat.strategy.diskon.DiskonStrategy;
import sewaalat.strategy.diskon.TanpaDiskon;
import sewaalat.strategy.pembayaran.MetodePembayaran;

/**
 * Entitas transaksi penyewaan yang mengelola item, diskon, pembayaran, dan pengembalian.
 */
public class TransaksiSewa {
    private String idTransaksi;
    private Pelanggan pelanggan;
    private List<ItemSewa> daftarItem;
    private int durasiHari;
    private LocalDate tanggalSewa;
    private DiskonStrategy strategiDiskon;
    private MetodePembayaran metodePembayaran;
    private StatusTransaksi status;
    private Pengembalian detailPengembalian;

    public TransaksiSewa(String idTransaksi, Pelanggan pelanggan, int durasiHari) {
        if (idTransaksi == null || idTransaksi.trim().isEmpty()) {
            throw new IllegalArgumentException("ID transaksi tidak boleh kosong.");
        }
        if (pelanggan == null) {
            throw new IllegalArgumentException("Pelanggan tidak boleh null.");
        }
        if (durasiHari <= 0) {
            throw new IllegalArgumentException("Durasi sewa harus lebih dari 0 hari.");
        }
        this.idTransaksi = idTransaksi.trim();
        this.pelanggan = pelanggan;
        this.daftarItem = new ArrayList<>();
        this.durasiHari = durasiHari;
        this.tanggalSewa = LocalDate.now();
        this.strategiDiskon = new TanpaDiskon();
        this.status = StatusTransaksi.MENUNGGU_BAYAR;
    }

    public void tambahItem(AlatOutdoor alat, int jumlah) {
        if (status != StatusTransaksi.MENUNGGU_BAYAR) {
            throw new IllegalStateException("Item hanya dapat ditambahkan saat status Menunggu Bayar.");
        }
        if (alat == null) {
            throw new IllegalArgumentException("Alat tidak boleh null.");
        }
        if (jumlah <= 0) {
            throw new IllegalArgumentException("Jumlah sewa harus lebih dari 0.");
        }

        for (int i = 0; i < daftarItem.size(); i++) {
            ItemSewa itemLama = daftarItem.get(i);
            if (itemLama.getAlat().getKodeAlat().equalsIgnoreCase(alat.getKodeAlat())) {
                int totalJumlah = itemLama.getJumlah() + jumlah;
                if (!alat.isStokCukup(totalJumlah)) {
                    throw new IllegalStateException("Stok alat " + alat.getNamaAlat()
                            + " tidak mencukupi (tersedia: " + alat.getStok() + ").");
                }
                daftarItem.set(i, new ItemSewa(alat, totalJumlah));
                return;
            }
        }

        if (!alat.isStokCukup(jumlah)) {
            throw new IllegalStateException("Stok alat " + alat.getNamaAlat()
                    + " tidak mencukupi (tersedia: " + alat.getStok() + ").");
        }
        daftarItem.add(new ItemSewa(alat, jumlah));
    }

    public void setStrategiDiskon(DiskonStrategy strategi) {
        if (status != StatusTransaksi.MENUNGGU_BAYAR) {
            throw new IllegalStateException("Strategi diskon hanya dapat diubah sebelum pembayaran.");
        }
        if (strategi == null) {
            throw new IllegalArgumentException("Strategi diskon tidak boleh null.");
        }
        this.strategiDiskon = strategi;
    }

    public double hitungSubtotalSewa() {
        double subtotal = 0.0;
        for (ItemSewa item : daftarItem) {
            subtotal += item.hitungBiayaSewa(durasiHari);
        }
        return subtotal;
    }

    public double hitungTotalBiayaTambahan() {
        double totalTambahan = 0.0;
        for (ItemSewa item : daftarItem) {
            totalTambahan += item.hitungBiayaTambahan();
        }
        return totalTambahan;
    }

    public double hitungNominalDiskon() {
        return strategiDiskon.hitungDiskon(hitungSubtotalSewa(), pelanggan, durasiHari);
    }

    public double hitungTotalDeposit() {
        double totalDeposit = 0.0;
        for (ItemSewa item : daftarItem) {
            totalDeposit += item.hitungTotalDeposit();
        }
        return totalDeposit;
    }

    public double hitungBiayaAdmin() {
        if (metodePembayaran == null) {
            return 0.0;
        }
        double dasarTagihan = (hitungSubtotalSewa() + hitungTotalBiayaTambahan() - hitungNominalDiskon())
                + hitungTotalDeposit();
        return metodePembayaran.hitungBiayaAdmin(dasarTagihan);
    }

    public double hitungTotalTagihan() {
        return (hitungSubtotalSewa() + hitungTotalBiayaTambahan() - hitungNominalDiskon())
                + hitungTotalDeposit() + hitungBiayaAdmin();
    }

    public boolean prosesPembayaran(MetodePembayaran metode, double nominalBayar) {
        if (status != StatusTransaksi.MENUNGGU_BAYAR) {
            throw new IllegalStateException("Transaksi sudah dibayar atau selesai.");
        }
        if (daftarItem.isEmpty()) {
            throw new IllegalStateException("Daftar item sewa tidak boleh kosong.");
        }
        if (metode == null) {
            throw new IllegalArgumentException("Metode pembayaran tidak boleh null.");
        }

        double dasarTagihan = (hitungSubtotalSewa() + hitungTotalBiayaTambahan() - hitungNominalDiskon())
                + hitungTotalDeposit();
        double biayaAdmin = metode.hitungBiayaAdmin(dasarTagihan);
        double total = dasarTagihan + biayaAdmin;

        if (metode.prosesPembayaran(total, nominalBayar)) {
            this.metodePembayaran = metode;
            this.status = StatusTransaksi.DISEWA;
            return true;
        }
        return false;
    }

    public Pengembalian selesaikanPengembalian(int hariTerlambat, List<KondisiAlat> daftarKondisi) {
        if (status != StatusTransaksi.DISEWA) {
            throw new IllegalStateException("Pengembalian hanya dapat diproses untuk transaksi berstatus Disewa.");
        }
        if (hariTerlambat < 0) {
            throw new IllegalArgumentException("Hari terlambat tidak boleh negatif.");
        }
        if (daftarKondisi == null || daftarKondisi.size() != daftarItem.size()) {
            throw new IllegalArgumentException("Jumlah kondisi pengembalian harus sesuai dengan jumlah item sewa.");
        }

        double totalDendaKeterlambatan = 0.0;
        double totalDendaKerusakan = 0.0;

        for (int i = 0; i < daftarItem.size(); i++) {
            KondisiAlat kondisi = daftarKondisi.get(i);
            if (kondisi == null) {
                throw new IllegalArgumentException("Kondisi alat pada item ke-" + (i + 1) + " tidak boleh null.");
            }
            ItemSewa item = daftarItem.get(i);
            item.setKondisiKembali(kondisi);
            totalDendaKeterlambatan += item.hitungDendaKeterlambatan(hariTerlambat);
            totalDendaKerusakan += item.hitungDendaKerusakan();
        }

        this.detailPengembalian = new Pengembalian(
                LocalDate.now(),
                hariTerlambat,
                totalDendaKeterlambatan,
                totalDendaKerusakan,
                hitungTotalDeposit()
        );
        this.status = StatusTransaksi.SELESAI;
        return this.detailPengembalian;
    }

    public String getIdTransaksi() {
        return idTransaksi;
    }

    public Pelanggan getPelanggan() {
        return pelanggan;
    }

    public List<ItemSewa> getDaftarItem() {
        return Collections.unmodifiableList(daftarItem);
    }

    public int getDurasiHari() {
        return durasiHari;
    }

    public LocalDate getTanggalSewa() {
        return tanggalSewa;
    }

    public DiskonStrategy getStrategiDiskon() {
        return strategiDiskon;
    }

    public MetodePembayaran getMetodePembayaran() {
        return metodePembayaran;
    }

    public StatusTransaksi getStatus() {
        return status;
    }

    public Pengembalian getDetailPengembalian() {
        return detailPengembalian;
    }
}
