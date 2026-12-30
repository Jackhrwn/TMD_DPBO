/*
 * JANJI:
 * Saya Jaka Permana Herawan sebagai manusia yang berTuhan, saya mengerjakan evaluasi
 * Tugas Masa Depan dalam mata kuliah Desain dan Pemrograman Berorientasi Objek untuk
 * keberkahanNya maka saya tidak melakukan kecurangan seperti yang telah dispesifikasikan. Aamiin.
 *
 * Arsitektur MVP:
 *   model     : entitas permainan dan akses basis data MySQL (tabel tachievement)
 *   presenter : bisnis proses (GameEngine: pergerakan, GameLoop: thread animasi, input) dan alur layar
 *   view      : tampilan Swing (JFrame + CardLayout), digambar dengan pixel art prosedural
 * 
 * 
 * Compile & Run di CMD:
 * Buat file perantara  : dir /s /b src\*.java > sources.txt
 * Compile              : javac -encoding UTF-8 -cp "lib\mysql-connector-j-26.7.0.jar" -d out @sources.txt
 * Run                  : java -cp "out;lib\mysql-connector-j-26.7.0.jar" ecowarrior.Main
 * 
 */
// Menempatkan kelas utama pada paket aplikasi.
package ecowarrior;

// Mengimpor antarmuka penyimpanan achievement.
import ecowarrior.model.AchievementRepository;
// Mengimpor konfigurasi koneksi basis data.
import ecowarrior.model.DatabaseConfig;
// Mengimpor implementasi penyimpanan berbasis MySQL.
import ecowarrior.model.MySqlAchievementRepository;
// Mengimpor pengatur alur antarlayar.
import ecowarrior.presenter.AppFlow;
// Mengimpor pengelola musik dan efek suara.
import ecowarrior.view.AudioManager;
// Mengimpor jendela utama aplikasi.
import ecowarrior.view.MainFrame;

// Mengimpor dialog untuk menampilkan bantuan koneksi.
import javax.swing.JOptionPane;
// Mengimpor utilitas penjadwalan Event Dispatch Thread.
import javax.swing.SwingUtilities;

/**
 * Titik masuk aplikasi KARHUTLA. Kelas ini merangkai seluruh komponen MVP:
 * menyambung ke database, menyiapkan audio, membuat jendela, lalu menyerahkan kendali
 * alur layar kepada {@link AppFlow}.
 */
public class Main {
    private Main() {}

    /** Menjalankan aplikasi; seluruh komponen Swing dibuat di Event Dispatch Thread. */
    public static void main(String[] args) {
        // Menjalankan proses start melalui Event Dispatch Thread.
        SwingUtilities.invokeLater(Main::start);
    }

    /** Merangkai repository, audio, jendela, dan presenter sebelum menu ditampilkan. */
    private static void start() {
        // Game hanya memakai penyimpanan MySQL; tidak ada mode offline.
        // Menyiapkan akses penyimpanan achievement melalui MySQL.
        AchievementRepository repo = connectToDatabase();
        // Menginisialisasi pengelola audio.
        AudioManager audio = new AudioManager();
        // Membuat jendela utama beserta layarnya.
        MainFrame frame = new MainFrame();
        // Merangkai alur layar dengan repository, audio, dan view.
        AppFlow flow = new AppFlow(repo, audio, frame, frame.menu, frame.story, frame.game, frame.ending, frame.result);

        // Menutup jendela lewat tombol X tetap menyimpan progres lebih dahulu.
        // Menghubungkan penutupan jendela dengan proses keluar.
        frame.setOnClose(flow::quit);
        // Menampilkan menu utama sebagai layar awal.
        flow.toMenu();
        // Menampilkan jendela kepada pengguna.
        frame.setVisible(true);
    }

    /**
     * Menyambung ke MySQL dan mengulang dialog bantuan sampai berhasil atau pemain memilih keluar.
     * Pesan kesalahan menyebutkan langkah pemeriksaan yang paling sering dibutuhkan pengguna.
     */
    private static AchievementRepository connectToDatabase() {
        while (true) {
            try {
                // Membuka koneksi database dan mengembalikan repository.
                return new MySqlAchievementRepository();
            } catch (IllegalStateException e) {
                // Mengambil pesan kesalahan sebagai awal penjelasan.
                String message = e.getMessage()
                        // Menambahkan judul langkah pemeriksaan.
                        + "\n\nLangkah pemeriksaan:"
                        // Menjelaskan cara menyalakan layanan MySQL.
                        + "\n1. Nyalakan MySQL (XAMPP: klik Start pada MySQL)."
                        // Mengingatkan agar database sudah diimpor.
                        + "\n2. Pastikan database " + DatabaseConfig.NAME + " sudah diimpor."
                        // Meminta pencocokan konfigurasi koneksi.
                        + "\n3. Cocokkan HOST, PORT, USER, PASSWORD di model/DatabaseConfig.java."
                        // Memastikan driver JDBC tersedia di project.
                        + "\n4. Pastikan lib/mysql-connector-j-26.7.0.jar sudah menjadi Library project.";
                String[] options = {"Coba Lagi", "Keluar"};
                // Menampilkan dialog kegagalan koneksi.
                int choice = JOptionPane.showOptionDialog(null, message, "Koneksi Database Gagal",
                        // Menyusun parameter dialog beserta pilihan tombolnya.
                        JOptionPane.DEFAULT_OPTION, JOptionPane.ERROR_MESSAGE, null, options, options[0]);
                if (choice != 0) {
                    // Tanpa database, hasil permainan tidak dapat disimpan.
                    // Menghentikan aplikasi karena penyimpanan tidak tersedia.
                    System.exit(1);
                }
            }
        }
    }
}
