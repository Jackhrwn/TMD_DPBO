// Menempatkan kelas dasar entitas di paket model.
package ecowarrior.model;

/**
 * Kelas dasar seluruh objek yang berada di dunia permainan.
 * Menyimpan posisi, radius tabrakan, dan penanda bahwa objek sudah dihapus.
 */
public abstract class Entity {
    /** Posisi pusat objek pada koordinat dunia (piksel). */
    // Menyimpan koordinat pusat objek di dunia permainan.
    public float x, y;
    /** Radius tabrakan objek dalam piksel. */
    // Menentukan luas area tabrakan objek.
    public float radius = 8f;
    /** True bila objek sudah tidak dipakai dan boleh dibuang dari daftar dunia. */
    // Menandai objek yang siap dibuang dari dunia.
    public boolean removed;

    /** Jarak Euclidean dari objek ini ke titik ({@code ox}, {@code oy}). */
    public float dist(float ox, float oy) {
        // Mencari selisih koordinat terhadap titik acuan.
        float dx = x - ox, dy = y - oy;
        // Mengembalikan jarak Euclidean hasil perhitungan.
        return (float) Math.sqrt(dx * dx + dy * dy);
    }

    /** Jarak Euclidean dari objek ini ke objek lain. */
    public float dist(Entity o) {
        // Meneruskan koordinat objek lain ke perhitungan jarak.
        return dist(o.x, o.y);
    }
}
