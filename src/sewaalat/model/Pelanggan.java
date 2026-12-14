package sewaalat.model;

/**
 * Representasi data pelanggan penyewa alat outdoor.
 */
public class Pelanggan {
    private String idPelanggan;
    private String nama;
    private String noTelepon;
    private boolean member;

    public Pelanggan(String idPelanggan, String nama, String noTelepon, boolean member) {
        if (idPelanggan == null || idPelanggan.trim().isEmpty()) {
            throw new IllegalArgumentException("ID pelanggan tidak boleh kosong.");
        }
        if (nama == null || nama.trim().isEmpty()) {
            throw new IllegalArgumentException("Nama pelanggan tidak boleh kosong.");
        }
        if (noTelepon == null || noTelepon.trim().isEmpty()) {
            throw new IllegalArgumentException("Nomor telepon tidak boleh kosong.");
        }
        this.idPelanggan = idPelanggan.trim();
        this.nama = nama.trim();
        this.noTelepon = noTelepon.trim();
        this.member = member;
    }

    public String getIdPelanggan() {
        return idPelanggan;
    }

    public String getNama() {
        return nama;
    }

    public String getNoTelepon() {
        return noTelepon;
    }

    public boolean isMember() {
        return member;
    }

    public void setMember(boolean member) {
        this.member = member;
    }

    public String getInfoSingkat() {
        return idPelanggan + " - " + nama + " (" + (member ? "Member" : "Reguler") + ")";
    }
}
