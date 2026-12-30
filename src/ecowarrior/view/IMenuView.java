// Menyediakan paket untuk kontrak tampilan menu utama.
package ecowarrior.view;

// Mengimpor model Achievement untuk data pencapaian.
import ecowarrior.model.Achievement;
// Mengimpor PlayerData untuk data pemain di Shop.
import ecowarrior.model.PlayerData;

// Mengimpor List sebagai tipe kumpulan achievement.
import java.util.List;

/**
 * Kontrak tampilan menu utama. Presenter berkomunikasi dengan view hanya
 * melalui antarmuka ini, sehingga implementasi Swing dapat diganti tanpa
 * mengubah aturan permainan.
 */
public interface IMenuView extends IScreen {
    /** Aksi yang dikirim tampilan menu ke presenter. */
    interface Listener {
        /** Tombol Play ditekan dengan username yang diisi pemain. */
        // Mengirim username saat pemain menekan tombol Play.
        void onPlay(String username);

        /** Tombol Quit ditekan. */
        // Mengakhiri aplikasi saat tombol Quit ditekan.
        void onQuit();

        /** Slider volume digeser. */
        // Meneruskan nilai slider volume ke presenter.
        void onVolume(int value);

        /** Teks username berubah; view menampilkan rank pemain bila sudah terdaftar. */
        // Memberi tahu presenter ketika teks username berubah.
        void onUsernameChanged(String username);

        /** Tombol SKIN ditekan. */
        // Meminta presenter membuka panel pemilihan skin.
        void onOpenSkins(String username);

        /** Pemain memilih skin Eco Warrior yang sudah terbuka. */
        // Meneruskan pilihan skin Eco Warrior yang sudah terbuka.
        void onSelectSkin(String username, int skinId);

        /** Tombol SHOP ditekan. */
        // Meminta presenter membuka panel Shop.
        void onOpenShop(String username);

        /** Pemain membeli atau memakai skin Destroyer di Shop. */
        // Meneruskan pembelian atau pemakaian skin Destroyer.
        void onBuyOrUseDestroyerSkin(String username, int skinId);

        /** Pemain melepas skin Destroyer kembali ke tampilan bawaan. */
        // Meminta skin Destroyer dikembalikan ke bawaan.
        void onResetDestroyerSkin(String username);

        /** Pemain membeli atau mengaktifkan/menonaktifkan hewan baru di Shop. */
        // Meneruskan pembelian atau pengaktifan hewan.
        void onBuyOrToggleAnimal(String username, int animalId);

        /** Pemain membeli buff sekali pakai di Shop. */
        // Meneruskan pembelian buff sekali pakai.
        void onBuyBuff(String username, int buffId);
    }

    // Mendaftarkan listener agar aksi view diteruskan ke presenter.
    void setListener(Listener listener);

    /** Mengisi tabel achievement di menu. */
    // Mengisi daftar achievement yang ditampilkan di menu.
    void showAchievements(List<Achievement> rows);

    /** Menampilkan pesan status; {@code error} menentukan warna pesan. */
    // Menampilkan pesan status dengan warna sesuai jenisnya.
    void showStatus(String message, boolean error);

    /** Menyesuaikan slider volume tanpa memicu aksi berulang. */
    // Menyesuaikan slider volume tanpa memicu aksi berulang.
    void setVolume(int value);

    /** Menampilkan rank/progres pemain yang sedang diketik; null bila belum terdaftar. */
    // Menampilkan rank dan progres pemain yang sedang diketik.
    void showPlayerInfo(Achievement player);

    /** Membuka panel skin Eco Warrior; {@code registered = false} berarti username baru. */
    // Membuka panel skin dengan status dan pilihan saat ini.
    void showSkins(String username, int achievement, int selectedSkin, boolean registered);

    /** Membuka panel Shop (skin Destroyer, hewan baru, dan buff). */
    // Membuka panel Shop beserta data pemain terkini.
    void showShop(String username, int achievement, PlayerData data, boolean registered);

    /** Menampilkan pesan hasil aksi Shop. */
    // Menampilkan umpan balik hasil aksi di Shop.
    void showShopFeedback(String message, boolean error);
}
