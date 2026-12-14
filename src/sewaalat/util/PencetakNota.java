package sewaalat.util;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.List;
import sewaalat.model.AlatOutdoor;
import sewaalat.model.ItemSewa;
import sewaalat.model.Pelanggan;
import sewaalat.model.Pengembalian;
import sewaalat.model.TransaksiSewa;

/**
 * Utilitas stateless untuk mencetak katalog, daftar pelanggan, nota transaksi, dan laporan ke konsol.
 */
public class PencetakNota {

    public void cetakKatalog(List<AlatOutdoor> daftarAlat) {
        System.out.println("====================================================================================================");
        System.out.println("                                   KATALOG ALAT OUTDOOR");
        System.out.println("====================================================================================================");
        if (daftarAlat == null || daftarAlat.isEmpty()) {
            System.out.println("Belum ada alat terdaftar di katalog.");
            System.out.println("====================================================================================================");
            return;
        }
        System.out.printf("%-8s | %-28s | %-11s | %-13s | %-4s | %s%n",
                "Kode", "Nama Alat", "Kategori", "Harga/Hari", "Stok", "Spesifikasi");
        System.out.println("----------------------------------------------------------------------------------------------------");
        for (AlatOutdoor alat : daftarAlat) {
            System.out.printf("%-8s | %-28s | %-11s | %-13s | %-4d | %s%n",
                    alat.getKodeAlat(),
                    alat.getNamaAlat(),
                    alat.getKategori(),
                    formatRupiah(alat.getHargaSewaPerHari()),
                    alat.getStok(),
                    alat.getInfoSpesifik());
        }
        System.out.println("====================================================================================================");
    }

    public void cetakDaftarPelanggan(List<Pelanggan> daftarPelanggan) {
        System.out.println("=========================================================================");
        System.out.println("                          DAFTAR PELANGGAN");
        System.out.println("=========================================================================");
        if (daftarPelanggan == null || daftarPelanggan.isEmpty()) {
            System.out.println("Belum ada pelanggan terdaftar.");
            System.out.println("=========================================================================");
            return;
        }
        System.out.printf("%-10s | %-25s | %-15s | %s%n",
                "ID", "Nama Pelanggan", "No. Telepon", "Status");
        System.out.println("-------------------------------------------------------------------------");
        for (Pelanggan p : daftarPelanggan) {
            System.out.printf("%-10s | %-25s | %-15s | %s%n",
                    p.getIdPelanggan(),
                    p.getNama(),
                    p.getNoTelepon(),
                    p.isMember() ? "Member" : "Reguler");
        }
        System.out.println("=========================================================================");
    }

    public void cetakNotaSewa(TransaksiSewa transaksi) {
        if (transaksi == null) {
            System.out.println("Data transaksi tidak tersedia.");
            return;
        }
        System.out.println("=========================================================================");
        System.out.println("                        NOTA PENYEWAAN ALAT OUTDOOR");
        System.out.println("=========================================================================");
        System.out.println("ID Transaksi   : " + transaksi.getIdTransaksi());
        System.out.println("Tanggal Sewa   : " + transaksi.getTanggalSewa());
        System.out.println("Pelanggan      : " + transaksi.getPelanggan().getInfoSingkat());
        System.out.println("Durasi Sewa    : " + transaksi.getDurasiHari() + " hari");
        System.out.println("Status         : " + transaksi.getStatus().getLabel());
        System.out.println("-------------------------------------------------------------------------");
        System.out.printf("%-8s | %-26s | %-4s | %-13s | %s%n",
                "Kode", "Nama Alat", "Jml", "Biaya Sewa", "Tambahan");
        System.out.println("-------------------------------------------------------------------------");
        for (ItemSewa item : transaksi.getDaftarItem()) {
            System.out.printf("%-8s | %-26s | %-4d | %-13s | %s%n",
                    item.getAlat().getKodeAlat(),
                    item.getAlat().getNamaAlat(),
                    item.getJumlah(),
                    formatRupiah(item.hitungBiayaSewa(transaksi.getDurasiHari())),
                    formatRupiah(item.hitungBiayaTambahan()));
        }
        System.out.println("-------------------------------------------------------------------------");
        System.out.println("Subtotal Sewa       : " + formatRupiah(transaksi.hitungSubtotalSewa()));
        System.out.println("Biaya Tambahan      : " + formatRupiah(transaksi.hitungTotalBiayaTambahan()));
        System.out.println("Diskon (" + transaksi.getStrategiDiskon().getNamaDiskon() + ") : -"
                + formatRupiah(transaksi.hitungNominalDiskon()));
        System.out.println("Total Deposit       : " + formatRupiah(transaksi.hitungTotalDeposit()));
        System.out.println("Biaya Admin         : " + formatRupiah(transaksi.hitungBiayaAdmin()));
        System.out.println("TOTAL TAGIHAN       : " + formatRupiah(transaksi.hitungTotalTagihan()));
        if (transaksi.getMetodePembayaran() != null) {
            System.out.println("Pembayaran          : " + transaksi.getMetodePembayaran().getRingkasanPembayaran());
        }
        System.out.println("=========================================================================");
    }

    public void cetakNotaPengembalian(TransaksiSewa transaksi) {
        if (transaksi == null || transaksi.getDetailPengembalian() == null) {
            System.out.println("Data pengembalian belum tersedia.");
            return;
        }
        Pengembalian pengembalian = transaksi.getDetailPengembalian();
        System.out.println("=========================================================================");
        System.out.println("                       BUKTI PENGEMBALIAN ALAT OUTDOOR");
        System.out.println("=========================================================================");
        System.out.println("ID Transaksi    : " + transaksi.getIdTransaksi());
        System.out.println("Pelanggan       : " + transaksi.getPelanggan().getInfoSingkat());
        System.out.println("Tanggal Sewa    : " + transaksi.getTanggalSewa());
        System.out.println("Tanggal Kembali : " + pengembalian.getTanggalKembali());
        System.out.println("Keterlambatan   : " + pengembalian.getHariTerlambat() + " hari");
        System.out.println("Status          : " + transaksi.getStatus().getLabel());
        System.out.println("-------------------------------------------------------------------------");
        System.out.printf("%-8s | %-26s | %-4s | %-13s | %s%n",
                "Kode", "Nama Alat", "Jml", "Kondisi", "Denda Rusak");
        System.out.println("-------------------------------------------------------------------------");
        for (ItemSewa item : transaksi.getDaftarItem()) {
            System.out.printf("%-8s | %-26s | %-4d | %-13s | %s%n",
                    item.getAlat().getKodeAlat(),
                    item.getAlat().getNamaAlat(),
                    item.getJumlah(),
                    item.getKondisiKembali().getLabel(),
                    formatRupiah(item.hitungDendaKerusakan()));
        }
        System.out.println("-------------------------------------------------------------------------");
        System.out.println("Total Deposit Awal       : " + formatRupiah(transaksi.hitungTotalDeposit()));
        System.out.println("Denda Keterlambatan      : " + formatRupiah(pengembalian.getTotalDendaKeterlambatan()));
        System.out.println("Denda Kerusakan          : " + formatRupiah(pengembalian.getTotalDendaKerusakan()));
        System.out.println("Total Denda              : " + formatRupiah(pengembalian.hitungTotalDenda()));
        System.out.println("Sisa Deposit Dikembalikan: " + formatRupiah(pengembalian.getSisaDepositDikembalikan()));
        System.out.println("Kekurangan Bayar         : " + formatRupiah(pengembalian.getKekuranganBayar()));
        System.out.println("=========================================================================");
    }

    public void cetakLaporanTransaksi(List<TransaksiSewa> daftarTransaksi, double totalPendapatan) {
        System.out.println("==========================================================================================");
        System.out.println("                           RIWAYAT & LAPORAN TRANSAKSI SEWA");
        System.out.println("==========================================================================================");
        if (daftarTransaksi == null || daftarTransaksi.isEmpty()) {
            System.out.println("Belum ada transaksi yang tercatat.");
            System.out.println("Total Pendapatan Bersih (tanpa deposit): " + formatRupiah(totalPendapatan));
            System.out.println("==========================================================================================");
            return;
        }
        System.out.printf("%-9s | %-10s | %-20s | %-6s | %-14s | %s%n",
                "ID", "Tanggal", "Pelanggan", "Durasi", "Status", "Total Tagihan");
        System.out.println("------------------------------------------------------------------------------------------");
        for (TransaksiSewa t : daftarTransaksi) {
            System.out.printf("%-9s | %-10s | %-20s | %-6s | %-14s | %s%n",
                    t.getIdTransaksi(),
                    t.getTanggalSewa(),
                    t.getPelanggan().getNama(),
                    t.getDurasiHari() + " hr",
                    t.getStatus().getLabel(),
                    formatRupiah(t.hitungTotalTagihan()));
        }
        System.out.println("------------------------------------------------------------------------------------------");
        System.out.println("Total Pendapatan Bersih (tanpa deposit): " + formatRupiah(totalPendapatan));
        System.out.println("==========================================================================================");
    }

    public String formatRupiah(double nominal) {
        DecimalFormatSymbols simbol = new DecimalFormatSymbols();
        simbol.setGroupingSeparator('.');
        simbol.setDecimalSeparator(',');
        DecimalFormat formatter = new DecimalFormat("#,##0", simbol);
        long nilai = Math.round(nominal);
        if (nilai < 0) {
            return "-Rp " + formatter.format(Math.abs(nilai));
        }
        return "Rp " + formatter.format(nilai);
    }
}
