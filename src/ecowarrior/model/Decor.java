// Menempatkan kelas hiasan lingkungan di paket model.
package ecowarrior.model;

/**
 * Hiasan lingkungan: semak yang bisa dilewati dan batu yang menghalangi gerak.
 */
public class Decor extends Entity {
    /** Jenis hiasan. */
    // Membedakan semak yang dapat dilewati dari batu penghalang.
    public static final int BUSH = 0, ROCK = 1;
    /** Jenis hiasan dan variasi gambarnya. */
    // Menyimpan kategori hiasan beserta variasi tampilannya.
    public int type, variant;

    public Decor(float x, float y, int type, int variant) {
        // Menempatkan hiasan pada posisi horizontal yang diberikan.
        this.x = x;
        // Menempatkan hiasan pada posisi vertikal yang diberikan.
        this.y = y;
        // Menentukan apakah hiasan berupa semak atau batu.
        this.type = type;
        // Memilih variasi gambar agar tampilan tidak seragam.
        this.variant = variant;
        // Memberi tabrakan hanya pada batu, sedangkan semak dapat ditembus.
        this.radius = type == ROCK ? 12f : 0f;
    }
}
