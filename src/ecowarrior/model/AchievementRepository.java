// Menempatkan kontrak repositori di paket model.
package ecowarrior.model;

// Mengimpor List untuk daftar pemain pada metode pencarian.
import java.util.List;

/**
 * Kontrak akses data pemain. Presenter hanya mengenal antarmuka ini,
 * sehingga detail penyimpanan MySQL dan file lokal tidak bocor ke lapisan view.
 */
public interface AchievementRepository {
    /** Semua pemain, diurutkan dari achievement tertinggi. */
    // Mengambil seluruh profil pemain untuk keperluan peringkat.
    List<Achievement> findAll();

    /** Satu pemain, atau {@code null} bila username belum terdaftar. */
    // Mencari profil berdasarkan nama pengguna tertentu.
    Achievement find(String username);

    /** Mendaftarkan username baru dengan statistik nol bila belum ada. */
    // Memastikan akun pemain tersedia sebelum sesi dimulai.
    void ensureUser(String username);

    /** Menambahkan hasil satu sesi ke total kumulatif pemain. */
    // Memperbarui statistik setelah permainan selesai.
    void addResult(String username, int destroyer, int fire, int animal, int score);

    /** Menyimpan skin Eco Warrior pilihan pemain. */
    // Mengganti skin aktif sesuai pilihan di Shop.
    void setSkin(String username, int skin);

    /** Mengurangi achievement untuk pembelian Shop; true bila saldo mencukupi. */
    // Memotong saldo achievement saat transaksi berhasil.
    boolean spendAchievement(String username, int amount);

    /** Menambahkan bonus achievement, misalnya hadiah Bintang 3. */
    // Memberi tambahan achievement di luar hasil permainan.
    void addAchievement(String username, int bonus);

    /** Mengambil data tambahan pemain (hewan, skin, kepemilikan Shop, buff). */
    // Memuat data pendukung yang tersimpan di luar tabel utama.
    PlayerData getPlayerData(String username);

    /** Menyimpan data tambahan pemain di luar tabel {@code tachievement}. */
    // Menuliskan perubahan data pendukung ke penyimpanan.
    void savePlayerData(PlayerData data);
}
