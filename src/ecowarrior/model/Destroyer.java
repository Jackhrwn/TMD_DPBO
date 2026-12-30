// Menempatkan kelas antagonis pembakar hutan di paket model.
package ecowarrior.model;

/**
 * Oknum pembakar hutan (antagonis). Berjalan menuju pohon, menyulutnya,
 * dan sesekali melempar botol api ke Eco Warrior terdekat.
 */
public class Destroyer extends Mobile {
    /** Status perilaku Destroyer. */
    public enum State { WALKING, IGNITING, DOWN }

    /** Status perilaku saat ini. */
    // Mencatat aktivitas Destroyer pada saat ini.
    public State state = State.WALKING;
    /** Pohon yang sedang dituju. */
    // Menyimpan pohon yang sedang dijadikan sasaran pembakaran.
    public Tree targetTree;
    /** Progres menyulut pohon (0..1). */
    // Mengukur seberapa jauh proses penyulutan berjalan.
    public float igniteProgress;
    /** Sisa waktu sebelum memilih target baru. */
    // Menghitung waktu tunggu sebelum mencari target lain.
    public float thinkTimer;
    /** Jeda sebelum melempar botol api berikutnya. */
    // Mencegah pelemparan botol api terlalu sering.
    public float throwCd;
    /** Sisa waktu animasi melempar. */
    // Mengatur durasi gerakan melempar agar terlihat wajar.
    public float throwAnim;
    /** Sisa waktu tampilan sebelum Destroyer yang lumpuh hilang. */
    // Menentukan lama jasad Destroyer masih tampil.
    public float downTimer;

    public Destroyer(float x, float y, float hp) {
        // Menempatkan Destroyer pada posisi horizontal awal.
        this.x = x;
        // Menempatkan Destroyer pada posisi vertikal awal.
        this.y = y;
        // Menetapkan jumlah nyawa awal Destroyer.
        this.hp = hp;
        // Menyimpan batas nyawa untuk perhitungan bar HP.
        this.maxHp = hp;
        // Menyamakan nilai HP tampilan dengan HP awal.
        this.shownHp = hp;
        // Memberi ukuran tabrakan yang sesuai tubuh Destroyer.
        this.radius = 7f;
        // Memberi jeda awal sebelum botol pertama dilempar.
        this.throwCd = 2f;
    }
}
