// Menempatkan kelas dasar karakter bergerak di dalam paket model.
package ecowarrior.model;

/**
 * Objek yang dapat bergerak dan dianimasikan, yaitu karakter dan hewan.
 * Menambahkan HP, arah hadap, serta waktu animasi di atas {@link Entity}.
 */
public abstract class Mobile extends Entity {
    /** HP saat ini, HP maksimum, dan nilai HP yang ditampilkan pada bar (turun bertahap). */
    // Menyimpan HP saat ini, HP maksimum, dan HP yang ditampilkan.
    public float hp = 1, maxHp = 1, shownHp = 1;
    /** Kilat putih saat terkena serangan (detik) dan waktu animasi berjalan (detik). */
    // Menyimpan durasi kilat luka dan waktu animasi berjalan.
    public float hurtFlash, animTime;
    /** Arah hadap: 1 = kanan, -1 = kiri. */
    // Menentukan arah hadap karakter: 1 kanan, -1 kiri.
    public int facing = 1;
    /** Arah putaran saat menghindari rintangan. */
    // Menyimpan arah putaran saat menghindari rintangan.
    public int avoidSign = 1;

    /** True bila HP masih di atas nol. */
    public boolean alive() {
        // Menandai karakter masih hidup selama HP di atas nol.
        return hp > 0;
    }

    /** Mengurangi HP dan menyalakan efek kilat saat terkena serangan. */
    public void damage(float d) {
        // Mengurangi HP tanpa membiarkannya turun di bawah nol.
        hp = Math.max(0, hp - d);
        // Menyalakan kilatan putih singkat sebagai tanda terkena serangan.
        hurtFlash = 0.25f;
    }
}
