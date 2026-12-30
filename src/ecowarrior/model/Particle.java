// Menyimpan definisi partikel efek visual di dalam paket model.
package ecowarrior.model;

/**
 * Partikel efek visual sekali pakai (percikan, asap, cincin, hati, atau bintang).
 */
public class Particle {
    /** Bentuk partikel. */
    // Menyimpan kode bentuk partikel yang dikenali renderer.
    public static final int SQUARE = 0, SMOKE = 1, RING = 2, HEART = 3, STAR = 4;
    /** Bentuk dan warna partikel. */
    // Menyimpan jenis bentuk dan warna RGB partikel.
    public int kind, rgb;
    /** Posisi, kecepatan, gravitasi, sisa umur, umur awal, dan ukuran partikel. */
    // Menyimpan posisi, kecepatan, gravitasi, umur, dan ukuran partikel.
    public float x, y, vx, vy, gravity, life, maxLife, size;
}
