// Menempatkan kelas hewan di paket model permainan.
package ecowarrior.model;

/**
 * Hewan hutan yang dapat berkeliaran, terjebak api, diselamatkan, lalu kabur.
 * Empat hewan pertama muncul otomatis; sepuluh sisanya dibuka lewat Shop.
 */
public class Animal extends Mobile {
    /** Jenis hewan beserta sifatnya. */
    public enum Type {
        // Mendaftarkan orangutan sebagai hewan bawaan yang berjalan darat.
        ORANGUTAN("Orangutan", true, false),
        // Menambahkan bekantan ke daftar hewan bawaan tanpa kemampuan terbang.
        BEKANTAN("Bekantan", true, false),
        // Menetapkan enggang sebagai hewan bawaan yang dapat terbang.
        ENGGANG("Enggang", true, true),
        // Menyertakan macan dahan sebagai hewan bawaan darat.
        MACAN_DAHAN("Macan Dahan", true, false),
        // Membuka beruang madu melalui Shop karena bukan hewan bawaan.
        BERUANG_MADU("Beruang Madu", false, false),
        // Menjadikan trenggiling hewan darat yang harus dibeli dulu.
        TRENGGILING("Trenggiling", false, false),
        // Menyediakan kukang sebagai spesies tambahan di Shop.
        KUKANG("Kukang", false, false),
        // Menambahkan rusa sambar untuk melengkapi koleksi hewan darat.
        RUSA_SAMBAR("Rusa Sambar", false, false),
        // Mendaftarkan tapir sebagai hewan darat berstatus terkunci.
        TAPIR("Tapir", false, false),
        // Menyiapkan tarsius sebagai hewan darat yang dapat dibuka.
        TARSIUS("Tarsius", false, false),
        // Memberi kuau raja kemampuan terbang meski bukan hewan bawaan.
        KUAU_RAJA("Kuau Raja", false, true),
        // Menambahkan kancil sebagai pilihan hewan darat di Shop.
        KANCIL("Kancil", false, false),
        // Mendaftarkan owa Kalimantan sebagai hewan darat tambahan.
        OWA("Owa Kalimantan", false, false),
        // Melengkapi koleksi dengan badak Kalimantan yang harus dibeli.
        BADAK("Badak Kalimantan", false, false);

        /** Nama hewan yang tampil di layar. */
        // Menyimpan label spesies untuk kebutuhan tampilan.
        public final String label;
        /** True bila hewan muncul tanpa perlu dibeli di Shop. */
        // Menandai spesies yang otomatis hadir di hutan.
        public final boolean defaultSpawn;
        /** True bila hewan dapat terbang melewati sungai dan pohon. */
        // Menandai spesies yang mampu terbang melewati rintangan.
        public final boolean flying;

        Type(String label, boolean defaultSpawn, boolean flying) {
            // Menyimpan label yang akan ditampilkan untuk spesies ini.
            this.label = label;
            // Mengatur apakah spesies tersedia tanpa pembelian.
            this.defaultSpawn = defaultSpawn;
            // Menentukan kemampuan terbang spesies tersebut.
            this.flying = flying;
        }
    }

    /** Status perilaku hewan saat ini. */
    public enum State { WANDER, TRAPPED, BEING_RESCUED, RECOVERING, FLEEING, DEAD }

    /** Jenis hewan ini. */
    // Menyimpan spesies milik hewan yang sedang aktif.
    public Type type;
    /** Status perilaku, dimulai dari berkeliaran. */
    // Menentukan perilaku hewan pada saat ini.
    public State state = State.WANDER;
    /** Tingkat asap (0..1); mencapai 1 berarti hewan tidak selamat. */
    // Mengukur paparan asap yang diterima hewan.
    public float smoke;
    /** Arah gerak, jeda berkeliaran, hitung mundur status, dan progres muncul (0..1). */
    // Menyimpan parameter gerak dan waktu perilaku hewan.
    public float dirX, dirY, wanderTimer, stateTimer, appear;
    /** Eco Warrior yang sedang menyelamatkan hewan ini, atau null. */
    // Merujuk penyelamat yang sedang menangani hewan ini.
    public EcoWarrior rescuer;

    public Animal(float x, float y, Type type) {
        // Menyalin posisi horizontal hewan dari pemanggil.
        this.x = x;
        // Menyalin posisi vertikal hewan dari pemanggil.
        this.y = y;
        // Menyimpan spesies agar perilaku dan gambar sesuai.
        this.type = type;
        // Memberi radius tabrakan kecil untuk hewan.
        this.radius = 9f;
    }
}
