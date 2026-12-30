// Menempatkan presenter permainan di paket presentasi.
package ecowarrior.presenter;

// Mengimpor model Achievement untuk data pencapaian pemain.
import ecowarrior.model.Achievement;
// Mengimpor repositori sebagai akses ke database achievement.
import ecowarrior.model.AchievementRepository;
// Mengimpor Animal untuk mengenali jenis hewan yang diselamatkan.
import ecowarrior.model.Animal;
// Mengimpor GameWorld yang menyimpan seluruh keadaan permainan.
import ecowarrior.model.GameWorld;
// Mengimpor PlayerData untuk kepemilikan skin, hewan, dan buff.
import ecowarrior.model.PlayerData;
// Mengimpor Rank untuk menghitung peringkat pemain.
import ecowarrior.model.Rank;
// Mengimpor ShopAnimal untuk informasi hewan di Shop.
import ecowarrior.model.ShopAnimal;
// Mengimpor ShopBuff untuk informasi buff yang aktif.
import ecowarrior.model.ShopBuff;
// Mengimpor Skin untuk mendeteksi skin yang baru terbuka.
import ecowarrior.model.Skin;
// Mengimpor antarmuka view yang menjadi mitra presenter.
import ecowarrior.view.IGameView;

// Mengimpor SwingUtilities untuk berpindah ke thread antarmuka.
import javax.swing.SwingUtilities;
// Mengimpor ArrayList untuk daftar hewan dan hasil sesi.
import java.util.ArrayList;
// Mengimpor LinkedHashMap agar urutan stok buff tetap stabil.
import java.util.LinkedHashMap;
// Mengimpor LinkedHashSet untuk himpunan buff aktif yang unik.
import java.util.LinkedHashSet;
// Mengimpor List sebagai tipe daftar umum.
import java.util.List;
// Mengimpor Map untuk memetakan id buff ke jumlah stok.
import java.util.Map;
// Mengimpor Set untuk menyimpan buff yang dipakai.
import java.util.Set;

/**
 * Presenter permainan: menjalankan {@link GameLoop}, meneruskan input ke
 * {@link GameEngine}, dan menyimpan hasil sesi tepat satu kali ke database.
 */
public class GamePresenter implements IGameView.Listener {
    // Menyimpan view yang menerima pembaruan dari presenter.
    private final IGameView view;
    // Menyimpan repositori untuk membaca dan menulis data pemain.
    private final AchievementRepository repo;
    // Menyimpan kontrol audio untuk musik dan efek suara.
    private final AudioControl audio;
    // Menyimpan pengatur alur untuk berpindah layar.
    private final AppFlow flow;

    /** Thread animasi sesi yang sedang berjalan. */
    // Menyimpan pegangan loop agar dapat dihentikan kapan saja.
    private GameLoop loop;
    /** Dunia dan mesin aturan sesi yang sedang berjalan. */
    // Menyimpan dunia permainan yang sedang aktif.
    private GameWorld world;
    // Menyimpan mesin aturan yang memperbarui dunia.
    private GameEngine engine;
    /** Username pemain yang sedang bermain. */
    // Menyimpan nama pemain untuk dicatat pada hasil sesi.
    private String username;
    /** Penanda sesi sedang diakhiri, hasil sudah disimpan, hadiah Bintang 3 sudah diberikan, dan sesi aktif. */
    // Mengendalikan penyelesaian sesi melalui empat penanda.
    private boolean finishing, saved, rewardGranted, active;

    public GamePresenter(IGameView view, AchievementRepository repo, AudioControl audio, AppFlow flow) {
        // Menyimpan referensi view untuk pembaruan tampilan.
        this.view = view;
        // Menyimpan repositori untuk operasi data sesi.
        this.repo = repo;
        // Menyimpan pengendali audio milik sesi.
        this.audio = audio;
        // Menyimpan alur aplikasi untuk navigasi layar.
        this.flow = flow;
        // Mendaftarkan presenter sebagai pendengar input view.
        view.setListener(this);
    }

    /**
     * Memulai sesi baru: state direset, loop lama dipastikan berhenti,
     * lalu data pemain dan item Shop yang aktif dibaca dari penyimpanan.
     */
    public void start(String user) {
        // Mencegah dua thread game berjalan bersamaan saat Play Again.
        // Menghentikan loop lama sebelum sesi baru dimulai.
        stop();
        // Mencatat nama pemain untuk sesi yang baru.
        username = user;
        // Menyiapkan variabel achievement sebelum dibaca dari database.
        Achievement achievement = null;
        // Menyiapkan data pemain kosong sebagai nilai awal.
        PlayerData playerData = PlayerData.empty(user);
        try {
            // Mengambil data achievement milik pemain dari database.
            achievement = repo.find(user);
            // Mengambil data kepemilikan item dan buff pemain.
            playerData = repo.getPlayerData(user);
        } catch (RuntimeException ignored) {
            // Gagal membaca profil: permainan tetap dimulai dengan nilai awal nol.
        }

        // Aktifkan 1 buff Bintang 3 dan masing-masing 1 stok buff Shop untuk sesi ini.
        // Menandai apakah buff Bintang 3 tersedia untuk sesi ini.
        boolean star3BuffActive = achievement != null && playerData.star3Buffs > 0;
        // Menyiapkan himpunan buff Shop yang akan aktif.
        Set<ShopBuff> activeBuffs = new LinkedHashSet<>();
        // Menyalin stok buff agar dapat dikurangi saat dipakai.
        Map<Integer, Integer> nextBuffCounts = new LinkedHashMap<>(playerData.shopBuffs);
        if (achievement != null) {
            for (ShopBuff buff : ShopBuff.values()) {
                // Membaca jumlah stok buff untuk jenis tertentu.
                int stock = playerData.buffCount(buff.id);
                if (stock > 0) {
                    // Mengaktifkan buff yang stoknya masih tersedia.
                    activeBuffs.add(buff);
                    // Mengurangi satu stok bila jumlahnya lebih dari satu.
                    if (stock > 1) nextBuffCounts.put(buff.id, stock - 1);
                    // Menghapus buff dari stok bila stok terakhir terpakai.
                    else nextBuffCounts.remove(buff.id);
                }
            }
        }
        if (star3BuffActive || !activeBuffs.isEmpty()) {
            try {
                // Menyusun data pemain setelah buff sesi dikonsumsi.
                PlayerData consumed = playerData
                        // Mengurangi kuota buff Bintang 3 bila sedang aktif.
                        .withStar3Buffs(star3BuffActive ? playerData.star3Buffs - 1 : playerData.star3Buffs)
                        // Menerapkan sisa stok buff Shop yang baru.
                        .withShopBuffs(nextBuffCounts);
                // Menyimpan perubahan stok agar tidak dipakai berulang.
                repo.savePlayerData(consumed);
            } catch (RuntimeException ignored) {
                // Stok gagal dikurangi: batalkan buff agar tidak dipakai gratis.
                // Membatalkan buff Bintang 3 bila penyimpanan gagal.
                star3BuffActive = false;
                // Mengosongkan buff aktif karena stok tidak berkurang.
                activeBuffs.clear();
            }
        }

        // Kumpulkan hewan Shop yang dimiliki dan sedang diaktifkan pemain.
        // Menyiapkan daftar hewan Shop yang akan muncul.
        List<Animal.Type> activeShopAnimals = new ArrayList<>();
        for (Integer id : playerData.activeAnimals) {
            if (playerData.ownedAnimals.contains(id)) {
                // Mengambil definisi hewan berdasarkan id yang dimiliki.
                ShopAnimal shopAnimal = ShopAnimal.byId(id);
                // Menambahkan hewan bila id-nya valid dan sudah dibeli.
                if (shopAnimal != null) activeShopAnimals.add(shopAnimal.animalType);
            }
        }
        // Menentukan skin Destroyer yang sah untuk dipakai.
        int activeDestroyerSkin = (achievement != null && playerData.ownedDestroyerSkins.contains(playerData.destroyerSkin))
                // Memakai skin pilihan hanya bila pemain memilikinya.
                ? playerData.destroyerSkin : 0;

        // Dunia baru dimulai dari data kumulatif pemain; skor dan karakter sesi lama tidak terbawa.
        // Menyiapkan dunia baru berdasarkan data kumulatif pemain.
        GameWorld newWorld = achievement == null
                // Memakai dunia kosong untuk pemain yang belum punya data.
                ? new GameWorld(0, 0, 0, 0, 0)
                // Membangun dunia dari achievement dan skin yang dipilih.
                : new GameWorld(achievement.achievement, achievement.destroyer, achievement.fire, achievement.animal, achievement.skin,
                // Melengkapi dunia dengan hewan dan buff aktif.
                activeDestroyerSkin, activeShopAnimals, star3BuffActive, activeBuffs);
        // Menyimpan dunia baru sebagai dunia sesi berjalan.
        world = newWorld;
        // Membuat mesin aturan untuk dunia tersebut.
        engine = new GameEngine(newWorld, audio);
        // Mengatur ulang penanda sesi sedang berakhir.
        finishing = false;
        // Mengatur ulang penanda hasil sudah disimpan.
        saved = false;
        // Mengatur ulang penanda hadiah Bintang 3.
        rewardGranted = false;
        // Menandai sesi sedang aktif.
        active = true;
        // Menghubungkan dunia baru ke view untuk digambar.
        view.bind(newWorld);
        // Membuat loop animasi dengan callback tick.
        loop = new GameLoop(this::tick);
        // Menjalankan loop pada thread terpisah.
        loop.start();
    }

    /** Menghentikan thread game; aman dipanggil berulang kali. */
    public void stop() {
        // Menghentikan loop bila masih ada.
        if (loop != null) loop.stop();
        // Menghapus referensi loop setelah dihentikan.
        loop = null;
    }

    /** Satu langkah animasi: perbarui dunia dan minta view menggambar ulang. */
    private void tick(float dt) {
        // Menyalin referensi dunia agar aman dipakai di callback.
        GameWorld currentWorld = world;
        // Menyalin referensi mesin untuk langkah saat ini.
        GameEngine currentEngine = engine;
        // Berhenti bila sesi belum siap atau sudah dibersihkan.
        if (currentWorld == null || currentEngine == null) return;
        synchronized (currentWorld.lock) {
            // Memperbarui dunia di bawah kunci bersama.
            currentEngine.update(dt);
        }
        // Meminta view menggambar keadaan terbaru.
        view.refresh();
        if (currentEngine.isGameOverReady() && !finishing) {
            // Menandai bahwa proses game over sudah dimulai.
            finishing = true;
            // Pindah ke thread Swing untuk menyimpan hasil dan membuka layar berikutnya.
            // Mengalihkan penyimpanan hasil ke thread Swing.
            SwingUtilities.invokeLater(() -> afterGameOver(currentWorld));
        }
    }

    /** Dipanggil sekali setelah animasi game over selesai. */
    private void afterGameOver(GameWorld finishedWorld) {
        // Mengabaikan hasil dari dunia yang sudah tidak aktif.
        if (finishedWorld != world) return;
        // Menghentikan loop animasi sesi ini.
        stop();
        // Menyimpan hasil sesi satu kali saja.
        GameResult result = saveOnce(finishedWorld, finishedWorld.gameOverReason);
        // Menandai sesi sudah tidak aktif.
        active = false;
        // Membuka layar Ending dengan hasil tersebut.
        flow.showEnding(result);
    }

    /** Menyimpan statistik sesi ke database; dijaga flag agar tidak terhitung dua kali. */
    private GameResult saveOnce(GameWorld finishedWorld, String reason) {
        // Menampung statistik sesi sebelum disalin ke hasil.
        int score, destroyers, fires, animals, lost;
        // Menyiapkan durasi bermain dalam detik.
        float seconds;
        // Menyiapkan daftar hewan yang berhasil diselamatkan.
        List<Animal.Type> rescued;
        synchronized (finishedWorld.lock) {
            // Membaca skor akhir dari dunia.
            score = finishedWorld.sScore;
            // Membaca jumlah Destroyer yang dilumpuhkan.
            destroyers = finishedWorld.sDestroyer;
            // Membaca jumlah api yang dipadamkan.
            fires = finishedWorld.sFire;
            // Membaca jumlah hewan yang diselamatkan.
            animals = finishedWorld.sAnimal;
            // Membaca jumlah hewan yang hilang.
            lost = finishedWorld.sAnimalLost;
            // Membaca lama sesi berlangsung.
            seconds = finishedWorld.elapsed;
            // Menyalin jenis hewan yang berhasil diselamatkan.
            rescued = new ArrayList<>(finishedWorld.rescuedTypes);
        }

        if (!saved) {
            try {
                // Menambahkan hasil sesi ke rekap pemain.
                repo.addResult(username, destroyers, fires, animals, score);
                // Menandai hasil sudah tersimpan.
                saved = true;
                // Hadiah Bintang 3 hanya diberikan sekali per sesi yang memenuhi syarat.
                if (GameResult.starsForScore(score) == 3 && !rewardGranted) {
                    // Menandai hadiah Bintang 3 sudah diberikan.
                    rewardGranted = true;
                    // Menambahkan bonus achievement Bintang 3.
                    repo.addAchievement(username, GameResult.STAR3_ACHIEVEMENT_BONUS);
                    // Mengambil data pemain untuk pembaruan hadiah.
                    PlayerData data = repo.getPlayerData(username);
                    // Menambah satu stok buff Bintang 3.
                    repo.savePlayerData(data.withStar3Buffs(data.star3Buffs + 1));
                }
            } catch (RuntimeException e) {
                // Mencatat kegagalan penyimpanan agar mudah ditelusuri.
                e.printStackTrace();
            }
        }

        // Menghitung bonus yang benar-benar diberikan sesi ini.
        int star3Bonus = rewardGranted ? GameResult.STAR3_ACHIEVEMENT_BONUS : 0;
        // Menjumlahkan achievement lama, skor, dan bonus.
        int totalAchievement = finishedWorld.baseAch + score + star3Bonus;
        // Menyusun objek hasil lengkap untuk layar berikutnya.
        return new GameResult(username, reason, score, destroyers, fires, animals, lost, totalAchievement, seconds,
                // Menyertakan rank sebelum dan sesudah sesi.
                Rank.of(finishedWorld.baseAch), Rank.of(totalAchievement), saved,
                // Menghitung skin yang baru terbuka.
                Skin.newlyUnlocked(finishedWorld.baseAch, totalAchievement),
                // Melengkapi hasil dengan hadiah dan hewan selamat.
                rewardGranted, star3Bonus, rescued);
    }

    /** Dipanggil saat aplikasi ditutup di tengah permainan agar progres tidak hilang. */
    public void shutdown() {
        if (active && !finishing && world != null) {
            // Menandai proses penutupan agar tidak dijalankan dua kali.
            finishing = true;
            // Menghentikan loop sebelum menyimpan.
            stop();
            // Menyimpan progres dengan alasan aplikasi ditutup.
            saveOnce(world, "Aplikasi ditutup");
        } else {
            // Tetap menghentikan loop bila sesi sudah tidak aktif.
            stop();
        }
    }

    // ---------------------------------------------------------------- input dari view

    /** Klik mouse diteruskan ke mesin untuk memilih target terdekat. */
    // Meneruskan klik pemain ke mesin permainan.
    @Override
    public void onClick(float x, float y) {
        // Menyalin referensi dunia untuk pemrosesan klik.
        GameWorld currentWorld = world;
        // Menyalin referensi mesin untuk pemrosesan klik.
        GameEngine currentEngine = engine;
        // Mengabaikan klik bila sesi belum siap atau sedang berakhir.
        if (currentWorld == null || currentEngine == null || finishing) return;
        synchronized (currentWorld.lock) {
            // Meneruskan koordinat klik ke mesin di bawah kunci.
            currentEngine.click(x, y);
        }
    }

    /** SPASI: hentikan permainan, simpan hasil, lalu kembali ke menu. */
    // Menangani tombol SPASI untuk mengakhiri sesi.
    @Override
    public void onSpace() {
        // Mengambil dunia yang sedang berjalan.
        GameWorld currentWorld = world;
        // Berhenti bila sesi sudah selesai atau tidak aktif.
        if (currentWorld == null || finishing || !active) return;
        // Menandai sesi sedang diakhiri.
        finishing = true;
        // Menghentikan animasi permainan.
        stop();
        // Menyimpan hasil dengan alasan dihentikan pemain.
        saveOnce(currentWorld, "Dihentikan pemain");
        // Menonaktifkan sesi setelah hasil disimpan.
        active = false;
        // Kembali ke menu utama.
        flow.toMenu();
    }

    // Menanggapi tombol jeda yang ditekan pemain.
    @Override
    public void onTogglePause() {
        // Menyimpan dunia yang akan diubah status jedanya.
        GameWorld currentWorld = world;
        // Mengabaikan permintaan bila sesi belum siap atau sedang berakhir.
        if (currentWorld == null || finishing) return;
        synchronized (currentWorld.lock) {
            // Membalik status jeda di bawah kunci dunia.
            currentWorld.paused = !currentWorld.paused;
        }
        // Memperbarui tampilan setelah status jeda berubah.
        view.refresh();
    }

    // Menanggapi tombol mute dari antarmuka.
    @Override
    public void onToggleMute() {
        // Membalik status mute dan menampilkan hasilnya.
        view.toast(audio.toggleMute() ? "Suara: MATI" : "Suara: HIDUP");
    }

    // Menanggapi perubahan volume dari antarmuka.
    @Override
    public void onVolume(int delta) {
        // Mengubah volume sesuai selisih yang diminta.
        audio.setVolume(audio.getVolume() + delta);
        // Menampilkan volume terbaru kepada pemain.
        view.toast("Volume: " + audio.getVolume() + "%");
    }
}
