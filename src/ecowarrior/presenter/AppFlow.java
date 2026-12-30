// Menempatkan pengatur alur pada paket presenter.
package ecowarrior.presenter;

// Mengimpor data achievement pemain.
import ecowarrior.model.Achievement;
// Mengimpor antarmuka penyimpanan achievement.
import ecowarrior.model.AchievementRepository;
// Mengimpor data pemain.
import ecowarrior.model.PlayerData;
// Mengimpor data skin karakter.
import ecowarrior.model.Skin;
// Mengimpor seluruh antarmuka dan tampilan.
import ecowarrior.view.*;

/**
 * Pengatur alur antarlayar:
 * Menu -> Story -> Game -> Ending -> Result -> (Menu | Game | Keluar).
 * Kelas ini juga menjadi jembatan antara view dan presenter fitur.
 */
public class AppFlow implements IStoryView.Listener, IEndingView.Listener, IResultView.Listener {
    /** Daftar layar aplikasi. */
    public enum Screen { MENU, STORY, GAME, ENDING, RESULT }

    /** Kontrak perpindahan layar yang diimplementasikan oleh {@code MainFrame}. */
    public interface Navigator {
        /** Menampilkan layar tertentu. */
        // Menampilkan layar yang diminta.
        void show(Screen screen);
        /** Menutup aplikasi. */
        // Menutup aplikasi.
        void exit();
    }

    // Menyimpan navigator layar.
    private final Navigator nav;
    // Menyimpan kontrol audio.
    private final AudioControl audio;
    // Menyimpan akses penyimpanan achievement.
    private final AchievementRepository repo;
    // Menyimpan tampilan cerita.
    private final IStoryView storyView;
    // Menyimpan tampilan ending.
    private final IEndingView endingView;
    // Menyimpan tampilan hasil.
    private final IResultView resultView;
    // Menyimpan presenter menu.
    private final MenuPresenter menu;
    // Menyimpan presenter permainan.
    private final GamePresenter game;
    /** Username pemain yang sedang bermain. */
    // Menyimpan username pemain aktif.
    private String username;
    /** Hasil sesi yang menunggu ditampilkan setelah cutscene Ending selesai. */
    // Menyimpan hasil sesi yang menunggu ditampilkan.
    private GameResult pendingResult;

    /** Konstruktor untuk aplikasi tanpa layar Ending (dipakai pengujian lama). */
    // Menyediakan konstruktor tanpa layar ending.
    public AppFlow(AchievementRepository repo, AudioControl audio, Navigator nav,
                   IMenuView menuView, IStoryView storyView, IGameView gameView, IResultView resultView) {
        // Mendelegasikan ke konstruktor lengkap.
        this(repo, audio, nav, menuView, storyView, gameView, null, resultView);
    }

    // Membangun alur lengkap dengan layar ending.
    public AppFlow(AchievementRepository repo, AudioControl audio, Navigator nav,
                   // Melanjutkan daftar parameter konstruktor.
                   IMenuView menuView, IStoryView storyView, IGameView gameView,
                   IEndingView endingView, IResultView resultView) {
        // Menyimpan navigator layar.
        this.nav = nav;
        // Menyimpan kontrol audio.
        this.audio = audio;
        // Menyimpan akses penyimpanan achievement.
        this.repo = repo;
        // Menyimpan tampilan cerita.
        this.storyView = storyView;
        // Menyimpan tampilan ending.
        this.endingView = endingView;
        // Menyimpan tampilan hasil.
        this.resultView = resultView;
        // Membuat presenter menu dengan dependensinya.
        this.menu = new MenuPresenter(menuView, repo, audio, this);
        // Membuat presenter permainan dengan dependensinya.
        this.game = new GamePresenter(gameView, repo, audio, this);
        // Mendaftarkan alur sebagai pendengar cerita.
        storyView.setListener(this);
        // Mendaftarkan alur sebagai pendengar ending bila ada.
        if (endingView != null) endingView.setListener(this);
        // Mendaftarkan alur sebagai pendengar hasil.
        resultView.setListener(this);
    }

    /** Menghentikan sesi game bila aktif dan menampilkan menu dengan tabel achievement terbaru. */
    public void toMenu() {
        // Menghentikan sesi permainan yang aktif.
        game.stop();
        // Memutar musik menu.
        audio.playMusic(false);
        // Memuat ulang tabel achievement.
        menu.refresh();
        // Menampilkan layar menu.
        nav.show(Screen.MENU);
    }

    /** Memulai sesi baru untuk username terpilih dan meneruskan skin aktif ke layar Story. */
    public void beginSession(String name) {
        // Menyimpan username sesi baru.
        username = name;
        try {
            // Mengambil data achievement pemain.
            Achievement achievement = repo.find(name);
            // Mengambil data skin dan item pemain.
            PlayerData playerData = repo.getPlayerData(name);
            // Memakai skin yang layak atau skin bawaan.
            storyView.setSkin(achievement == null ? 0 : Skin.usable(achievement.skin, achievement.achievement).id());
            // Menentukan skin Destroyer yang boleh dipakai.
            storyView.setDestroyerSkin(achievement != null && playerData.ownedDestroyerSkins.contains(playerData.destroyerSkin) ? playerData.destroyerSkin : 0);
        } catch (RuntimeException e) {
            // Profil gagal dibaca: gunakan tampilan standar agar permainan tetap dapat dimulai.
            // Memakai skin karakter bawaan.
            storyView.setSkin(0);
            // Memakai skin Destroyer bawaan.
            storyView.setDestroyerSkin(0);
        }
        // Menampilkan layar cerita.
        nav.show(Screen.STORY);
    }

    /** Masuk ke layar permainan dan memulai sesi baru dari awal. */
    public void startGame() {
        // Memutar musik permainan.
        audio.playMusic(true);
        // Menampilkan layar permainan.
        nav.show(Screen.GAME);
        // Memulai sesi untuk username aktif.
        game.start(username);
    }

    /** Menampilkan cutscene Ending setelah Game Over, lalu halaman Result. */
    public void showEnding(GameResult result) {
        // Memutar musik menu.
        audio.playMusic(false);
        if (endingView == null) {
            // Langsung menampilkan hasil bila ending tidak ada.
            showResult(result);
            // Menghentikan alur tanpa cutscene ending.
            return;
        }
        // Menyimpan hasil untuk ditampilkan setelah ending.
        pendingResult = result;
        // Meneruskan data hasil ke layar ending.
        endingView.setEndingData(result.username, result.rescuedAnimals);
        // Menampilkan layar ending.
        nav.show(Screen.ENDING);
    }

    /** Menampilkan halaman rekap hasil permainan. */
    public void showResult(GameResult result) {
        // Memutar musik menu.
        audio.playMusic(false);
        // Meneruskan hasil ke layar rekap.
        resultView.showResult(result);
        // Menampilkan layar hasil.
        nav.show(Screen.RESULT);
    }

    /** Menyimpan progres sesi yang masih berjalan, lalu menutup aplikasi. */
    public void quit() {
        // Menghentikan seluruh sesi permainan.
        game.shutdown();
        // Menutup aplikasi melalui navigator.
        nav.exit();
    }

    // ---------------------------------------------------------------- callback view

    /** Cerita selesai atau dilewati: mulai permainan. */
    @Override public void onStoryDone(boolean skipped) { startGame(); }

    /** Cutscene Ending selesai atau dilewati: lanjut ke halaman Result. */
    // Melanjutkan ke hasil setelah cutscene selesai.
    @Override
    public void onEndingDone() {
        // Mengambil hasil yang tertunda.
        GameResult result = pendingResult;
        // Mengosongkan hasil tertunda.
        pendingResult = null;
        // Menampilkan hasil bila tersedia.
        if (result != null) showResult(result);
        // Kembali ke menu bila tidak ada hasil.
        else toMenu();
    }

    @Override public void onMainMenu() { toMenu(); }

    /** Ulangi permainan, dengan atau tanpa menampilkan cerita pembuka. */
    // Mengulang permainan sesuai pilihan pemain.
    @Override
    public void onPlayAgain(boolean showStory) {
        // Menampilkan cerita bila diminta.
        if (showStory) nav.show(Screen.STORY);
        // Langsung memulai permainan tanpa cerita.
        else startGame();
    }

    @Override public void onQuit() { quit(); }
}
