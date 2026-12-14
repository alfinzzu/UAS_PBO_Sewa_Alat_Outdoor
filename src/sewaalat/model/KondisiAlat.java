package sewaalat.model;

/**
 * Status kondisi fisik alat saat dikembalikan oleh pelanggan.
 */
public enum KondisiAlat {
    BAIK("Baik"),
    RUSAK_RINGAN("Rusak Ringan"),
    RUSAK_BERAT("Rusak Berat");

    private final String label;

    KondisiAlat(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
