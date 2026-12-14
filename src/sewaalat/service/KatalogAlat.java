package sewaalat.service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import sewaalat.model.AlatElektronik;
import sewaalat.model.AlatOutdoor;
import sewaalat.model.AlatPendakian;
import sewaalat.model.AlatShelter;

/**
 * Mengelola daftar persediaan alat outdoor yang tersedia untuk disewa.
 */
public class KatalogAlat {
    private final List<AlatOutdoor> daftarAlat;

    public KatalogAlat() {
        this.daftarAlat = new ArrayList<>();
    }

    public void inisialisasiDataAwal() {
        AlatOutdoor[] dataAwal = {
            new AlatShelter("SHL-01", "Tenda Dome Kapasitas 4 Orang", 55000, 5, 4, 15000),
            new AlatShelter("SHL-02", "Flysheet Ultralight 3x4m", 25000, 8, 6, 5000),
            new AlatElektronik("ELK-01", "Headlamp Rechargeable 500Lm", 20000, 10, "Baterai Li-Ion USB-C", true),
            new AlatElektronik("ELK-02", "GPS Handheld Navigasi", 65000, 4, "Baterai AA 2x", true),
            new AlatPendakian("PND-01", "Carrier Gunung 60L", 40000, 6, "60 Liter", "Cordura Nylon"),
            new AlatPendakian("PND-02", "Trekking Pole Carbon", 18000, 12, "110-135 cm", "Carbon Fiber")
        };

        for (AlatOutdoor alat : dataAwal) {
            if (cariAlatByKode(alat.getKodeAlat()) == null) {
                tambahAlat(alat);
            }
        }
    }

    public void tambahAlat(AlatOutdoor alat) {
        if (alat == null) {
            throw new IllegalArgumentException("Alat tidak boleh null.");
        }
        if (cariAlatByKode(alat.getKodeAlat()) != null) {
            throw new IllegalArgumentException("Kode alat " + alat.getKodeAlat() + " sudah terdaftar.");
        }
        daftarAlat.add(alat);
    }

    public AlatOutdoor cariAlatByKode(String kodeAlat) {
        if (kodeAlat == null || kodeAlat.trim().isEmpty()) {
            return null;
        }
        String target = kodeAlat.trim();
        for (AlatOutdoor alat : daftarAlat) {
            if (alat.getKodeAlat().equalsIgnoreCase(target)) {
                return alat;
            }
        }
        return null;
    }

    public boolean tambahStokAlat(String kodeAlat, int jumlah) {
        AlatOutdoor alat = cariAlatByKode(kodeAlat);
        if (alat == null) {
            return false;
        }
        alat.tambahStok(jumlah);
        return true;
    }

    public List<AlatOutdoor> getDaftarAlat() {
        return Collections.unmodifiableList(daftarAlat);
    }
}
