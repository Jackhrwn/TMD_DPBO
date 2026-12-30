// Menempatkan kelas pohon hutan di dalam paket model.
package ecowarrior.model;

/**
 * Pohon di dalam hutan. Pohon sehat dapat disulut Destroyer, terbakar,
 * berhasil diselamatkan, atau hangus dan mengurangi kesehatan hutan.
 */
public class Tree extends Entity {
    /** Status pohon. */
    // Menyimpan kode status sehat, terbakar, dan hangus.
    public static final int HEALTHY = 0, BURNING = 1, BURNT = 2;
    /** Ukuran pohon: 0 kecil, 1 sedang, 2 besar. */
    // Menentukan ukuran pohon: 0 kecil, 1 sedang, 2 besar.
    public int size;
    /** Variasi gambar pohon. */
    // Menyimpan variasi bentuk pohon untuk penggambaran.
    public int variant;
    /** Status pohon saat ini. */
    // Menyimpan status pohon saat ini.
    public int state = HEALTHY;
    /** True bila pohon pernah terbakar tetapi berhasil diselamatkan. */
    // Menandai pohon yang pernah terbakar tetapi berhasil diselamatkan.
    public boolean scorched;
    /** Api yang sedang menyala pada pohon ini, atau null. */
    // Menyimpan referensi api yang menyala pada pohon ini.
    public Fire fire;

    public Tree(float x, float y, int size, int variant) {
        // Menentukan posisi horizontal pohon.
        this.x = x;
        // Menentukan posisi vertikal pohon.
        this.y = y;
        // Menyimpan ukuran pohon untuk penggambaran.
        this.size = size;
        // Menyimpan variasi bentuk pohon.
        this.variant = variant;
        // Memberi radius tabrakan yang tetap.
        this.radius = 9f;
    }
}
