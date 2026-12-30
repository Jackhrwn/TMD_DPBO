// Menempatkan objek hasil permainan di paket presentasi.
package ecowarrior.presenter;

// Mengimpor Animal untuk daftar hewan yang diselamatkan.
import ecowarrior.model.Animal;
// Mengimpor Rank untuk informasi peringkat pemain.
import ecowarrior.model.Rank;
// Mengimpor Skin untuk daftar skin yang terbuka.
import ecowarrior.model.Skin;

// Mengimpor Collections untuk membungkus daftar hasil.
import java.util.Collections;
// Mengimpor List sebagai tipe daftar hewan dan skin.
import java.util.List;

/**
 * Rekapitulasi satu sesi permainan untuk cutscene Ending dan halaman Game Result.
 * Objek ini hanya dibaca oleh view; seluruh nilainya sudah dihitung presenter.
 */
public class GameResult {
    /** Bonus achievement saat pemain mencapai 3 bintang. */
    // Menjadi hadiah achievement tetap bagi pemain bintang tiga.
    public static final int STAR3_ACHIEVEMENT_BONUS = 500;

    /** Username pemain dan alasan sesi berakhir. */
    // Menyimpan identitas sesi dan penyebab berakhirnya.
    public final String username, reason;
    /** Statistik sesi: skor, Destroyer, api, hewan selamat, dan hewan hilang. */
    // Merangkum angka utama yang ditampilkan di halaman hasil.
    public final int score, destroyer, fire, animal, animalLost, totalAchievement;
    /** Lama bermain dalam detik. */
    // Mencatat lama permainan untuk statistik akhir.
    public final float seconds;
    /** Rank sebelum dan sesudah sesi. */
    // Menyimpan posisi rank lama dan rank baru.
    public final Rank oldRank, newRank;
    /** True bila hasil sesi berhasil disimpan ke database. */
    // Menandai hasil yang berhasil masuk ke penyimpanan.
    public final boolean saved;
    /** Skin Eco Warrior yang baru terbuka pada sesi ini. */
    // Mencatat skin yang terbuka agar bisa diumumkan.
    public final List<Skin> unlockedSkins;
    /** Jumlah bintang (0..3) berdasarkan skor sesi. */
    // Menyimpan bintang hasil perhitungan skor.
    public final int stars;
    /** True bila hadiah Bintang 3 diberikan pada sesi ini. */
    // Menandai sesi yang berhak atas hadiah bintang tiga.
    public final boolean star3RewardGranted;
    /** Besaran bonus achievement Bintang 3 yang diberikan. */
    // Mencatat nominal bonus yang benar-benar diberikan.
    public final int star3AchievementBonus;
    /** Jenis hewan yang berhasil diselamatkan pada sesi ini. */
    // Menyimpan hewan yang berhasil diselamatkan.
    public final List<Animal.Type> rescuedAnimals;

    // Menerima seluruh nilai hasil sesi dari presenter.
    public GameResult(String username, String reason, int score, int destroyer, int fire, int animal, int animalLost,
                      // Melanjutkan parameter total, durasi, rank, dan status simpan.
                      int totalAchievement, float seconds, Rank oldRank, Rank newRank, boolean saved,
                      // Melanjutkan parameter skin terbuka dan hadiah bintang tiga.
                      List<Skin> unlockedSkins, boolean star3RewardGranted, int star3AchievementBonus,
                      List<Animal.Type> rescuedAnimals) {
        // Menyimpan nama pemain pada hasil.
        this.username = username;
        // Menyimpan alasan sesi berakhir.
        this.reason = reason;
        // Menyimpan skor akhir sesi.
        this.score = score;
        // Menyimpan jumlah Destroyer yang dilumpuhkan.
        this.destroyer = destroyer;
        // Menyimpan jumlah api yang dipadamkan.
        this.fire = fire;
        // Menyimpan jumlah hewan yang diselamatkan.
        this.animal = animal;
        // Menyimpan jumlah hewan yang hilang.
        this.animalLost = animalLost;
        // Menyimpan total achievement setelah sesi.
        this.totalAchievement = totalAchievement;
        // Menyimpan durasi sesi dalam detik.
        this.seconds = seconds;
        // Menyimpan rank sebelum sesi.
        this.oldRank = oldRank;
        // Menyimpan rank setelah sesi.
        this.newRank = newRank;
        // Menyimpan status keberhasilan penyimpanan.
        this.saved = saved;
        // Menyimpan daftar skin yang baru terbuka.
        this.unlockedSkins = unlockedSkins;
        // Menghitung jumlah bintang dari skor.
        this.stars = starsForScore(score);
        // Menyimpan status pemberian hadiah bintang tiga.
        this.star3RewardGranted = star3RewardGranted;
        // Menyimpan besaran bonus bintang tiga.
        this.star3AchievementBonus = star3AchievementBonus;
        // Membungkus daftar hewan agar tidak dapat diubah.
        this.rescuedAnimals = rescuedAnimals == null ? List.of() : Collections.unmodifiableList(rescuedAnimals);
    }

    /**
     * Menentukan jumlah bintang dari skor sesi:
     * <ul>
     *   <li>di bawah 500: 0 bintang,</li>
     *   <li>500 - 1.000: 1 bintang,</li>
     *   <li>1.001 - 2.000: 2 bintang,</li>
     *   <li>2.001 ke atas: 3 bintang.</li>
     * </ul>
     */
    public static int starsForScore(int score) {
        // Memberi tiga bintang untuk skor tinggi.
        if (score >= 2001) return 3;
        // Memberi dua bintang untuk skor menengah.
        if (score >= 1001) return 2;
        // Memberi satu bintang untuk skor awal.
        if (score >= 500) return 1;
        // Memberi nol bintang untuk skor rendah.
        return 0;
    }
}
