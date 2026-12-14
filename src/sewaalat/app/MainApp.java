package sewaalat.app;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;
import sewaalat.model.AlatElektronik;
import sewaalat.model.AlatOutdoor;
import sewaalat.model.AlatPendakian;
import sewaalat.model.AlatShelter;
import sewaalat.model.ItemSewa;
import sewaalat.model.KondisiAlat;
import sewaalat.model.Pelanggan;
import sewaalat.model.StatusTransaksi;
import sewaalat.model.TransaksiSewa;
import sewaalat.service.KatalogAlat;
import sewaalat.service.RentalService;
import sewaalat.strategy.diskon.DiskonDurasi;
import sewaalat.strategy.diskon.DiskonMember;
import sewaalat.strategy.diskon.DiskonStrategy;
import sewaalat.strategy.diskon.TanpaDiskon;
import sewaalat.strategy.pembayaran.MetodePembayaran;
import sewaalat.strategy.pembayaran.PembayaranQris;
import sewaalat.strategy.pembayaran.PembayaranTransfer;
import sewaalat.strategy.pembayaran.PembayaranTunai;
import sewaalat.util.PencetakNota;

/**
 * Titik masuk aplikasi konsol Sewa Alat Outdoor.
 */
public class MainApp {
    private final RentalService rentalService;
    private final PencetakNota pencetakNota;
    private final Scanner scanner;

    public MainApp() {
        KatalogAlat katalog = new KatalogAlat();
        katalog.inisialisasiDataAwal();
        this.rentalService = new RentalService(katalog);
        this.rentalService.inisialisasiPelangganAwal();
        this.pencetakNota = new PencetakNota();
        this.scanner = new Scanner(System.in, StandardCharsets.UTF_8);
    }

    public static void main(String[] args) {
        MainApp app = new MainApp();
        app.jalankan();
    }

    public void jalankan() {
        boolean berjalan = true;
        while (berjalan) {
            System.out.println("\n=========================================");
            System.out.println("     APLIKASI SEWA ALAT OUTDOOR (CLI)");
            System.out.println("=========================================");
            System.out.println("1. Kelola Katalog Alat");
            System.out.println("2. Kelola Data Pelanggan");
            System.out.println("3. Buat Transaksi Sewa Baru");
            System.out.println("4. Proses Pengembalian Alat");
            System.out.println("5. Lihat Riwayat & Laporan Transaksi");
            System.out.println("6. Keluar");
            System.out.println("-----------------------------------------");

            int pilihan = bacaInt("Pilih menu (1-6): ");
            switch (pilihan) {
                case 1:
                    menuKatalog();
                    break;
                case 2:
                    menuPelanggan();
                    break;
                case 3:
                    menuTransaksiSewa();
                    break;
                case 4:
                    menuPengembalian();
                    break;
                case 5:
                    menuLaporan();
                    break;
                case 6:
                    berjalan = false;
                    System.out.println("Terima kasih telah menggunakan Aplikasi Sewa Alat Outdoor.");
                    break;
                default:
                    System.out.println("Pilihan tidak valid. Silakan pilih angka 1 sampai 6.");
                    break;
            }
        }
    }

    private void menuKatalog() {
        boolean kembali = false;
        while (!kembali) {
            System.out.println("\n--- KELOLA KATALOG ALAT ---");
            System.out.println("1. Lihat Daftar Alat");
            System.out.println("2. Tambah Alat Baru");
            System.out.println("3. Tambah Stok Alat");
            System.out.println("0. Kembali ke Menu Utama");

            int pilihan = bacaInt("Pilih submenu: ");
            switch (pilihan) {
                case 1:
                    pencetakNota.cetakKatalog(rentalService.getKatalog().getDaftarAlat());
                    break;
                case 2:
                    System.out.println("\nPilih Kategori Alat:");
                    System.out.println("1. Shelter");
                    System.out.println("2. Elektronik");
                    System.out.println("3. Pendakian");
                    int kategori = bacaInt("Kategori (1-3): ");
                    if (kategori < 1 || kategori > 3) {
                        System.out.println("Kategori tidak valid.");
                        break;
                    }

                    System.out.print("Kode Alat       : ");
                    String kode = scanner.nextLine().trim();
                    System.out.print("Nama Alat       : ");
                    String nama = scanner.nextLine().trim();
                    double harga = bacaDouble("Harga Sewa/Hari : ");
                    int stok = bacaInt("Stok Awal       : ");

                    try {
                        AlatOutdoor alatBaru;
                        if (kategori == 1) {
                            int kapasitas = bacaInt("Kapasitas Orang : ");
                            double perawatan = bacaDouble("Biaya Perawatan : ");
                            alatBaru = new AlatShelter(kode, nama, harga, stok, kapasitas, perawatan);
                        } else if (kategori == 2) {
                            System.out.print("Tipe Daya       : ");
                            String tipeDaya = scanner.nextLine().trim();
                            System.out.print("Wajib Cek Fungsi? (y/n): ");
                            boolean wajibCek = scanner.nextLine().trim().equalsIgnoreCase("y");
                            alatBaru = new AlatElektronik(kode, nama, harga, stok, tipeDaya, wajibCek);
                        } else {
                            System.out.print("Ukuran/Kapasitas: ");
                            String ukuran = scanner.nextLine().trim();
                            System.out.print("Bahan Utama     : ");
                            String bahan = scanner.nextLine().trim();
                            alatBaru = new AlatPendakian(kode, nama, harga, stok, ukuran, bahan);
                        }
                        rentalService.getKatalog().tambahAlat(alatBaru);
                        System.out.println("Alat berhasil ditambahkan ke katalog.");
                    } catch (IllegalArgumentException e) {
                        System.out.println("Gagal menambah alat: " + e.getMessage());
                    }
                    break;
                case 3:
                    pencetakNota.cetakKatalog(rentalService.getKatalog().getDaftarAlat());
                    System.out.print("Masukkan Kode Alat: ");
                    String kodeCari = scanner.nextLine().trim();
                    int tambahStok = bacaInt("Jumlah Tambah Stok: ");
                    try {
                        if (rentalService.getKatalog().tambahStokAlat(kodeCari, tambahStok)) {
                            System.out.println("Stok alat berhasil diperbarui.");
                        } else {
                            System.out.println("Alat dengan kode " + kodeCari + " tidak ditemukan.");
                        }
                    } catch (IllegalArgumentException e) {
                        System.out.println("Gagal menambah stok: " + e.getMessage());
                    }
                    break;
                case 0:
                    kembali = true;
                    break;
                default:
                    System.out.println("Pilihan tidak valid.");
                    break;
            }
        }
    }

    private void menuPelanggan() {
        boolean kembali = false;
        while (!kembali) {
            System.out.println("\n--- KELOLA DATA PELANGGAN ---");
            System.out.println("1. Lihat Daftar Pelanggan");
            System.out.println("2. Daftarkan Pelanggan Baru");
            System.out.println("0. Kembali ke Menu Utama");

            int pilihan = bacaInt("Pilih submenu: ");
            switch (pilihan) {
                case 1:
                    pencetakNota.cetakDaftarPelanggan(rentalService.getDaftarPelanggan());
                    break;
                case 2:
                    System.out.print("Nama Pelanggan : ");
                    String nama = scanner.nextLine().trim();
                    System.out.print("No. Telepon    : ");
                    String telepon = scanner.nextLine().trim();
                    System.out.print("Status Member? (y/n): ");
                    boolean member = scanner.nextLine().trim().equalsIgnoreCase("y");
                    try {
                        Pelanggan baru = rentalService.tambahPelanggan(nama, telepon, member);
                        System.out.println("Pelanggan berhasil didaftarkan: " + baru.getInfoSingkat());
                    } catch (IllegalArgumentException e) {
                        System.out.println("Gagal mendaftarkan pelanggan: " + e.getMessage());
                    }
                    break;
                case 0:
                    kembali = true;
                    break;
                default:
                    System.out.println("Pilihan tidak valid.");
                    break;
            }
        }
    }

    private void menuTransaksiSewa() {
        System.out.println("\n--- BUAT TRANSAKSI SEWA BARU ---");
        pencetakNota.cetakDaftarPelanggan(rentalService.getDaftarPelanggan());
        System.out.print("Masukkan ID Pelanggan (atau 0 untuk batal): ");
        String idPelanggan = scanner.nextLine().trim();
        if ("0".equals(idPelanggan)) {
            return;
        }

        Pelanggan pelanggan = rentalService.cariPelangganById(idPelanggan);
        if (pelanggan == null) {
            System.out.println("Pelanggan dengan ID " + idPelanggan + " tidak ditemukan.");
            return;
        }

        int durasiHari = bacaInt("Durasi Sewa (hari): ");
        TransaksiSewa transaksi;
        try {
            transaksi = rentalService.buatTransaksiBaru(pelanggan, durasiHari);
        } catch (IllegalArgumentException e) {
            System.out.println("Gagal membuat transaksi: " + e.getMessage());
            return;
        }

        boolean tambahLagi = true;
        while (tambahLagi) {
            pencetakNota.cetakKatalog(rentalService.getKatalog().getDaftarAlat());
            System.out.print("Masukkan Kode Alat (atau 0 untuk selesai memilih): ");
            String kodeAlat = scanner.nextLine().trim();
            if ("0".equals(kodeAlat)) {
                break;
            }

            AlatOutdoor alat = rentalService.getKatalog().cariAlatByKode(kodeAlat);
            if (alat == null) {
                System.out.println("Alat dengan kode " + kodeAlat + " tidak ditemukan.");
                continue;
            }

            int jumlah = bacaInt("Jumlah Sewa: ");
            try {
                transaksi.tambahItem(alat, jumlah);
                System.out.println("Item " + alat.getNamaAlat() + " (x" + jumlah + ") ditambahkan.");
            } catch (IllegalArgumentException | IllegalStateException e) {
                System.out.println("Gagal menambahkan item: " + e.getMessage());
            }

            System.out.print("Tambah item lagi? (y/n): ");
            tambahLagi = scanner.nextLine().trim().equalsIgnoreCase("y");
        }

        if (transaksi.getDaftarItem().isEmpty()) {
            System.out.println("Transaksi dibatalkan karena tidak ada item yang dipilih.");
            return;
        }

        System.out.println("\nPilih Strategi Diskon:");
        System.out.println("1. Tanpa Diskon");
        System.out.println("2. Diskon Member (10%)");
        System.out.println("3. Diskon Durasi >= 3 Hari (15%)");
        int pilihDiskon = bacaInt("Pilihan diskon (1-3): ");

        DiskonStrategy strategiDiskon;
        switch (pilihDiskon) {
            case 2:
                strategiDiskon = new DiskonMember(0.10);
                break;
            case 3:
                strategiDiskon = new DiskonDurasi(3, 0.15);
                break;
            case 1:
            default:
                strategiDiskon = new TanpaDiskon();
                break;
        }
        transaksi.setStrategiDiskon(strategiDiskon);
        if (!strategiDiskon.isMemenuhiSyarat(pelanggan, durasiHari)) {
            System.out.println("Catatan: Syarat " + strategiDiskon.getNamaDiskon()
                    + " tidak terpenuhi, diskon dihitung Rp 0.");
        }

        System.out.println("\nRincian Tagihan Sementara:");
        pencetakNota.cetakNotaSewa(transaksi);

        boolean lunas = false;
        while (!lunas) {
            System.out.println("\nPilih Metode Pembayaran:");
            System.out.println("1. Tunai (Admin Rp 0)");
            System.out.println("2. QRIS (Admin Rp 2.000)");
            System.out.println("3. Transfer Bank (Admin Rp 2.500)");
            System.out.println("0. Batalkan Transaksi");
            int pilihBayar = bacaInt("Pilihan pembayaran (0-3): ");
            if (pilihBayar == 0) {
                System.out.println("Transaksi dibatalkan sebelum pembayaran.");
                return;
            }

            MetodePembayaran metode;
            if (pilihBayar == 1) {
                metode = new PembayaranTunai();
            } else if (pilihBayar == 2) {
                System.out.print("Masukkan Kode Referensi QRIS: ");
                String kodeRef = scanner.nextLine().trim();
                metode = new PembayaranQris(kodeRef);
            } else if (pilihBayar == 3) {
                System.out.print("Masukkan Nama Bank          : ");
                String namaBank = scanner.nextLine().trim();
                System.out.print("Masukkan Nomor Referensi    : ");
                String noRef = scanner.nextLine().trim();
                metode = new PembayaranTransfer(namaBank, noRef);
            } else {
                System.out.println("Metode pembayaran tidak valid.");
                continue;
            }

            double dasarTagihan = (transaksi.hitungSubtotalSewa() + transaksi.hitungTotalBiayaTambahan()
                    - transaksi.hitungNominalDiskon()) + transaksi.hitungTotalDeposit();
            double totalHarusDibayar = dasarTagihan + metode.hitungBiayaAdmin(dasarTagihan);
            System.out.println("Total Yang Harus Dibayar (termasuk admin): "
                    + pencetakNota.formatRupiah(totalHarusDibayar));

            double nominalBayar = bacaDouble("Masukkan Nominal Pembayaran: ");
            try {
                lunas = rentalService.konfirmasiPembayaran(transaksi, metode, nominalBayar);
                if (lunas) {
                    System.out.println("\nPembayaran berhasil dikonfirmasi!");
                    pencetakNota.cetakNotaSewa(transaksi);
                } else {
                    System.out.println("Pembayaran gagal. Pastikan nominal mencukupi dan data referensi terisi.");
                }
            } catch (IllegalArgumentException | IllegalStateException e) {
                System.out.println("Gagal memproses pembayaran: " + e.getMessage());
                return;
            }
        }
    }

    private void menuPengembalian() {
        System.out.println("\n--- PROSES PENGEMBALIAN ALAT ---");
        List<TransaksiSewa> transaksiAktif = rentalService.getTransaksiAktif();
        if (transaksiAktif.isEmpty()) {
            System.out.println("Tidak ada transaksi aktif yang sedang disewa.");
            return;
        }

        System.out.println("Daftar Transaksi Aktif (Status: " + StatusTransaksi.DISEWA.getLabel() + "):");
        for (TransaksiSewa t : transaksiAktif) {
            System.out.println("- " + t.getIdTransaksi() + " | " + t.getPelanggan().getInfoSingkat()
                    + " | Tanggal Sewa: " + t.getTanggalSewa() + " | Durasi: " + t.getDurasiHari() + " hari");
        }

        System.out.print("Masukkan ID Transaksi (atau 0 untuk batal): ");
        String idTransaksi = scanner.nextLine().trim();
        if ("0".equals(idTransaksi)) {
            return;
        }

        TransaksiSewa transaksi = rentalService.cariTransaksiById(idTransaksi);
        if (transaksi == null || transaksi.getStatus() != StatusTransaksi.DISEWA) {
            System.out.println("Transaksi aktif dengan ID " + idTransaksi + " tidak ditemukan.");
            return;
        }

        int hariTerlambat = bacaInt("Jumlah Hari Terlambat (0 jika tepat waktu): ");
        if (hariTerlambat < 0) {
            System.out.println("Hari terlambat tidak boleh negatif.");
            return;
        }

        List<KondisiAlat> daftarKondisi = new ArrayList<>();
        System.out.println("\nMasukkan kondisi pengembalian tiap item:");
        for (ItemSewa item : transaksi.getDaftarItem()) {
            KondisiAlat kondisiDipilih = null;
            while (kondisiDipilih == null) {
                System.out.println("Item: " + item.getAlat().getKodeAlat() + " - "
                        + item.getAlat().getNamaAlat() + " (x" + item.getJumlah() + ")");
                System.out.println("  1. " + KondisiAlat.BAIK.getLabel());
                System.out.println("  2. " + KondisiAlat.RUSAK_RINGAN.getLabel());
                System.out.println("  3. " + KondisiAlat.RUSAK_BERAT.getLabel());
                int pilihKondisi = bacaInt("  Pilih kondisi (1-3): ");
                if (pilihKondisi == 1) {
                    kondisiDipilih = KondisiAlat.BAIK;
                } else if (pilihKondisi == 2) {
                    kondisiDipilih = KondisiAlat.RUSAK_RINGAN;
                } else if (pilihKondisi == 3) {
                    kondisiDipilih = KondisiAlat.RUSAK_BERAT;
                } else {
                    System.out.println("  Pilihan kondisi tidak valid.");
                }
            }
            daftarKondisi.add(kondisiDipilih);
        }

        try {
            rentalService.prosesPengembalian(idTransaksi, hariTerlambat, daftarKondisi);
            System.out.println("\nPengembalian berhasil diproses dan stok alat telah dikembalikan!");
            pencetakNota.cetakNotaPengembalian(transaksi);
        } catch (IllegalArgumentException | IllegalStateException e) {
            System.out.println("Gagal memproses pengembalian: " + e.getMessage());
        }
    }

    private void menuLaporan() {
        System.out.println();
        pencetakNota.cetakLaporanTransaksi(
                rentalService.getDaftarTransaksi(),
                rentalService.hitungTotalPendapatan()
        );
    }

    private int bacaInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            try {
                return Integer.parseInt(input);
            } catch (NumberFormatException e) {
                System.out.println("Input harus berupa bilangan bulat yang valid.");
            }
        }
    }

    private double bacaDouble(String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            try {
                return Double.parseDouble(input);
            } catch (NumberFormatException e) {
                System.out.println("Input harus berupa angka yang valid.");
            }
        }
    }
}
