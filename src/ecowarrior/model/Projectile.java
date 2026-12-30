// Menempatkan kelas proyektil di dalam paket model permainan.
package ecowarrior.model;

/**
 * Proyektil: semprotan air milik Eco Warrior ({@code water = true}) yang mengejar target,
 * atau botol api milik Destroyer yang meluncur ke titik tetap.
 */
public class Projectile extends Entity {
    /** True untuk air, false untuk botol api. */
    // Menandai jenis proyektil: true untuk air, false untuk botol api.
    public boolean water;
    /** Target yang dikejar peluru air. */
    // Menyimpan target yang dikejar oleh proyektil air.
    public Entity target;
    /** Titik tujuan tetap peluru botol api. */
    // Menyimpan koordinat tujuan tetap untuk botol api.
    public float tx, ty;
    /** Kecepatan dan kekuatan serangan proyektil. */
    // Menentukan kecepatan gerak dan kekuatan serangan proyektil.
    public float speed, damage;
}
