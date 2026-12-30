// Menentukan paket antarmuka tampilan permainan.
package ecowarrior.view;

// Mengimpor GameResult sebagai data yang ditampilkan di halaman hasil.
import ecowarrior.presenter.GameResult;

/**
 * Kontrak halaman hasil permainan.
 */
public interface IResultView extends IScreen {
    /** Aksi pemain di halaman hasil. */
    interface Listener {
        /** Kembali ke menu utama. */
        // Mengembalikan pemain ke menu utama.
        void onMainMenu();

        /** Ulangi permainan; {@code showStory} menentukan apakah cerita pembuka ditampilkan lagi. */
        // Memulai permainan baru sesuai pilihan alur cerita.
        void onPlayAgain(boolean showStory);

        /** Keluar dari aplikasi. */
        // Menutup aplikasi dari halaman hasil.
        void onQuit();
    }

    // Mendaftarkan penerima panggilan balik untuk halaman hasil.
    void setListener(Listener listener);

    /** Mengisi halaman dengan rekap hasil sesi. */
    // Menampilkan rekap hasil sesi yang baru selesai.
    void showResult(GameResult result);
}
