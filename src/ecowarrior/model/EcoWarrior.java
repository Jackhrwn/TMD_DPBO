// Menempatkan kelas protagonis pemadam kebakaran di paket model.
package ecowarrior.model;

/**
 * Petugas pemadam kebakaran (protagonis). Bergerak menuju target yang dipilih
 * pemain, menyemprot api/Destroyer, atau menyelamatkan hewan.
 */
public class EcoWarrior extends Mobile {
    /** Status perilaku Eco Warrior. */
    public enum State { IDLE, MOVING, SPRAYING, RESCUING, RETURNING, DEAD }

    /** Status perilaku saat ini. */
    // Menunjukkan kegiatan Eco Warrior saat ini.
    public State state = State.IDLE;
    /** Target aktif: Destroyer, Fire, Animal, atau null. */
    // Menyimpan sasaran yang sedang ditangani.
    public Entity target;
    /** True bila target diberikan langsung lewat klik pemain. */
    // Menandai perintah klik langsung dari pemain.
    public boolean manualOrder;
    /** Sisa jeda sebelum dapat menyemprot lagi. */
    // Membatasi frekuensi penyemprotan air.
    public float cooldown;
    /** Sisa waktu tampilan sebelum Eco Warrior yang gugur hilang. */
    // Mengatur lama karakter yang gugur tetap terlihat.
    public float deadTimer;
    /** Progres penyelamatan hewan (0..1). */
    // Mengukur kemajuan proses penyelamatan hewan.
    public float rescueProgress;
    /** Sisa waktu animasi menyemprot. */
    // Mengatur durasi animasi penyemprotan.
    public float sprayAnim;

    public EcoWarrior(float x, float y, float hp) {
        // Menetapkan posisi awal Eco Warrior secara horizontal.
        this.x = x;
        // Menetapkan posisi awal Eco Warrior secara vertikal.
        this.y = y;
        // Memberi jumlah nyawa awal karakter.
        this.hp = hp;
        // Menyimpan nyawa maksimum untuk bar HP.
        this.maxHp = hp;
        // Menyamakan HP tampilan dengan nilai awal.
        this.shownHp = hp;
        // Menentukan ukuran tabrakan karakter.
        this.radius = 7f;
    }
}
