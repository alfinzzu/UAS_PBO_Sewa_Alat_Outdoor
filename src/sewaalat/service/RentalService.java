package sewaalat.service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import sewaalat.model.AlatOutdoor;
import sewaalat.model.ItemSewa;
import sewaalat.model.KondisiAlat;
import sewaalat.model.Pelanggan;
import sewaalat.model.Pengembalian;
import sewaalat.model.StatusTransaksi;
import sewaalat.model.TransaksiSewa;
import sewaalat.strategy.pembayaran.MetodePembayaran;

/**
 * Layanan utama yang mengoordinasikan pelanggan, penyewaan, pembayaran, dan pengembalian alat.
 */
public class RentalService {
    private final KatalogAlat katalog;
    private final List<Pelanggan> daftarPelanggan;
    private final List<TransaksiSewa> daftarTransaksi;
    private int counterPelanggan;
    private int counterTransaksi;

    public RentalService(KatalogAlat katalog) {
        if (katalog == null) {
            throw new IllegalArgumentException("Katalog alat tidak boleh null.");
        }
        this.katalog = katalog;
        this.daftarPelanggan = new ArrayList<>();
        this.daftarTransaksi = new ArrayList<>();
        this.counterPelanggan = 0;
        this.counterTransaksi = 0;
    }

    public void inisialisasiPelangganAwal() {
        if (daftarPelanggan.isEmpty()) {
            tambahPelanggan("Andi Pratama", "081234567890", true);
            tambahPelanggan("Budi Santoso", "085678901234", false);
        }
    }

    public KatalogAlat getKatalog() {
        return katalog;
    }

    public Pelanggan tambahPelanggan(String nama, String noTelepon, boolean member) {
        String idBaru = String.format("PLG-%03d", ++counterPelanggan);
        Pelanggan pelanggan = new Pelanggan(idBaru, nama, noTelepon, member);
        daftarPelanggan.add(pelanggan);
        return pelanggan;
    }

    public Pelanggan cariPelangganById(String idPelanggan) {
        if (idPelanggan == null || idPelanggan.trim().isEmpty()) {
            return null;
        }
        String target = idPelanggan.trim();
        for (Pelanggan pelanggan : daftarPelanggan) {
            if (pelanggan.getIdPelanggan().equalsIgnoreCase(target)) {
                return pelanggan;
            }
        }
        return null;
    }

    public List<Pelanggan> getDaftarPelanggan() {
        return Collections.unmodifiableList(daftarPelanggan);
    }

    public TransaksiSewa buatTransaksiBaru(Pelanggan pelanggan, int durasiHari) {
        String idBaru = String.format("TRX-%03d", ++counterTransaksi);
        return new TransaksiSewa(idBaru, pelanggan, durasiHari);
    }

    public boolean konfirmasiPembayaran(TransaksiSewa transaksi, MetodePembayaran metode, double nominalBayar) {
        if (transaksi == null) {
            throw new IllegalArgumentException("Transaksi tidak boleh null.");
        }
        List<ItemSewa> items = transaksi.getDaftarItem();
        if (items.isEmpty()) {
            throw new IllegalStateException("Transaksi belum memiliki item sewa.");
        }

        for (ItemSewa item : items) {
            AlatOutdoor alatKatalog = katalog.cariAlatByKode(item.getAlat().getKodeAlat());
            if (alatKatalog == null || !alatKatalog.isStokCukup(item.getJumlah())) {
                throw new IllegalStateException("Stok untuk alat " + item.getAlat().getNamaAlat() + " tidak mencukupi.");
            }
        }

        boolean berhasil = transaksi.prosesPembayaran(metode, nominalBayar);
        if (!berhasil) {
            return false;
        }

        for (ItemSewa item : items) {
            AlatOutdoor alatKatalog = katalog.cariAlatByKode(item.getAlat().getKodeAlat());
            alatKatalog.kurangiStok(item.getJumlah());
        }
        if (!daftarTransaksi.contains(transaksi)) {
            daftarTransaksi.add(transaksi);
        }
        return true;
    }

    public Pengembalian prosesPengembalian(String idTransaksi, int hariTerlambat, List<KondisiAlat> daftarKondisi) {
        TransaksiSewa transaksi = cariTransaksiById(idTransaksi);
        if (transaksi == null) {
            throw new IllegalArgumentException("Transaksi dengan ID " + idTransaksi + " tidak ditemukan.");
        }
        if (transaksi.getStatus() != StatusTransaksi.DISEWA) {
            throw new IllegalStateException("Transaksi " + idTransaksi + " tidak berstatus Disewa.");
        }

        Pengembalian pengembalian = transaksi.selesaikanPengembalian(hariTerlambat, daftarKondisi);
        for (ItemSewa item : transaksi.getDaftarItem()) {
            AlatOutdoor alatKatalog = katalog.cariAlatByKode(item.getAlat().getKodeAlat());
            if (alatKatalog != null) {
                alatKatalog.tambahStok(item.getJumlah());
            } else {
                item.getAlat().tambahStok(item.getJumlah());
            }
        }
        return pengembalian;
    }

    public TransaksiSewa cariTransaksiById(String idTransaksi) {
        if (idTransaksi == null || idTransaksi.trim().isEmpty()) {
            return null;
        }
        String target = idTransaksi.trim();
        for (TransaksiSewa transaksi : daftarTransaksi) {
            if (transaksi.getIdTransaksi().equalsIgnoreCase(target)) {
                return transaksi;
            }
        }
        return null;
    }

    public List<TransaksiSewa> getDaftarTransaksi() {
        return Collections.unmodifiableList(daftarTransaksi);
    }

    public List<TransaksiSewa> getTransaksiAktif() {
        List<TransaksiSewa> aktif = new ArrayList<>();
        for (TransaksiSewa transaksi : daftarTransaksi) {
            if (transaksi.getStatus() == StatusTransaksi.DISEWA) {
                aktif.add(transaksi);
            }
        }
        return Collections.unmodifiableList(aktif);
    }

    public double hitungTotalPendapatan() {
        double totalPendapatan = 0.0;
        for (TransaksiSewa transaksi : daftarTransaksi) {
            StatusTransaksi status = transaksi.getStatus();
            if (status == StatusTransaksi.DISEWA || status == StatusTransaksi.SELESAI) {
                totalPendapatan += transaksi.hitungSubtotalSewa()
                        + transaksi.hitungTotalBiayaTambahan()
                        - transaksi.hitungNominalDiskon()
                        + transaksi.hitungBiayaAdmin();
                if (status == StatusTransaksi.SELESAI && transaksi.getDetailPengembalian() != null) {
                    totalPendapatan += transaksi.getDetailPengembalian().hitungTotalDenda();
                }
            }
        }
        return totalPendapatan;
    }
}
