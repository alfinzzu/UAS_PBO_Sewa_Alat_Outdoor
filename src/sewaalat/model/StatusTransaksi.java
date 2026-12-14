package sewaalat.model;

/**
 * Status siklus hidup transaksi penyewaan alat outdoor.
 */
public enum StatusTransaksi {
    MENUNGGU_BAYAR("Menunggu Bayar"),
    DISEWA("Disewa"),
    SELESAI("Selesai");

    private final String label;

    StatusTransaksi(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
