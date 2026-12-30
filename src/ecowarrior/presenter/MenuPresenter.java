// Menempatkan presenter menu di paket presentasi.
package ecowarrior.presenter;

// Mengimpor Achievement untuk data pencapaian pemain.
import ecowarrior.model.Achievement;
// Mengimpor repositori sebagai akses ke database.
import ecowarrior.model.AchievementRepository;
// Mengimpor DestroyerSkin untuk daftar skin Destroyer.
import ecowarrior.model.DestroyerSkin;
// Mengimpor PlayerData untuk data kepemilikan pemain.
import ecowarrior.model.PlayerData;
// Mengimpor ShopAnimal untuk daftar hewan Shop.
import ecowarrior.model.ShopAnimal;
// Mengimpor ShopBuff untuk daftar buff Shop.
import ecowarrior.model.ShopBuff;
// Mengimpor Skin untuk aturan skin Eco Warrior.
import ecowarrior.model.Skin;
// Mengimpor antarmuka view menu utama.
import ecowarrior.view.IMenuView;

// Mengimpor ArrayList untuk cache achievement.
import java.util.ArrayList;
// Mengimpor LinkedHashSet untuk himpunan id yang unik.
import java.util.LinkedHashSet;
// Mengimpor List sebagai tipe daftar umum.
import java.util.List;
// Mengimpor Set untuk himpunan id kepemilikan.
import java.util.Set;

/**
 * Presenter menu utama: memvalidasi username, menampilkan achievement,
 * serta mengelola pemilihan skin dan transaksi Shop.
 */
public class MenuPresenter implements IMenuView.Listener {
    /** Aturan username: 1-20 karakter huruf, angka, spasi, garis bawah, atau strip. */
    private static final String NAME_RULE = "[A-Za-z0-9_\\- ]{1,20}";

    // Menyimpan view menu yang dikendalikan presenter.
    private final IMenuView view;
    // Menyimpan repositori untuk operasi database.
    private final AchievementRepository repo;
    // Menyimpan kontrol audio untuk musik dan efek suara.
    private final AudioControl audio;
    // Menyimpan pengatur alur untuk navigasi layar.
    private final AppFlow flow;
    /** Salinan tabel achievement agar pencarian rank tidak melakukan query setiap ketikan. */
    // Menyimpan cache achievement agar pencarian tetap cepat.
    private List<Achievement> cache = new ArrayList<>();

    public MenuPresenter(IMenuView view, AchievementRepository repo, AudioControl audio, AppFlow flow) {
        // Menyimpan referensi view menu.
        this.view = view;
        // Menyimpan repositori untuk operasi data.
        this.repo = repo;
        // Menyimpan kontrol audio milik menu.
        this.audio = audio;
        // Menyimpan pengatur alur aplikasi.
        this.flow = flow;
        // Mendaftarkan presenter sebagai pendengar input view.
        view.setListener(this);
        // Menyelaraskan volume awal dengan pengaturan audio.
        view.setVolume(audio.getVolume());
    }

    /** Memuat ulang seluruh isi tabel {@code tachievement} ke tampilan menu. */
    public void refresh() {
        try {
            // Memuat seluruh achievement dari database.
            cache = repo.findAll();
            // Menampilkan daftar achievement di tabel menu.
            view.showAchievements(cache);
        } catch (RuntimeException e) {
            // Menampilkan pesan bila database gagal dibaca.
            view.showStatus("Gagal membaca database: " + e.getMessage(), true);
        }
    }

    /** Mencari pemain di salinan tabel tanpa membedakan huruf besar/kecil. */
    private Achievement lookup(String name) {
        for (Achievement achievement : cache) {
            // Mencocokkan nama tanpa membedakan huruf besar/kecil.
            if (achievement.username.equalsIgnoreCase(name.trim())) return achievement;
        }
        // Mengembalikan null bila nama tidak ditemukan.
        return null;
    }

    // ---------------------------------------------------------------- username dan skin Eco Warrior

    /** Tombol Play: validasi username, daftarkan bila baru, lalu buka cerita pembuka. */
    // Menangani tombol Play dengan username yang diisi.
    @Override
    public void onPlay(String raw) {
        // Membersihkan spasi dan menangani input kosong.
        String name = raw == null ? "" : raw.trim();
        if (!name.matches(NAME_RULE)) {
            // Memberi tahu aturan username yang valid.
            view.showStatus("Username 1-20 karakter: huruf, angka, spasi, _ atau -", true);
            // Membatalkan proses karena username tidak valid.
            return;
        }
        try {
            // Username disimpan hanya saat Play diklik.
            // Mendaftarkan username baru bila belum ada.
            repo.ensureUser(name);
            // Membaca data username yang tersimpan.
            Achievement stored = repo.find(name);
            // Memakai ejaan username yang tercatat di database.
            if (stored != null) name = stored.username;
        } catch (RuntimeException e) {
            // Menampilkan pesan bila username gagal disimpan.
            view.showStatus("Gagal menyimpan username: " + e.getMessage(), true);
            // Menghentikan proses karena penyimpanan gagal.
            return;
        }
        // Menghapus pesan status sebelumnya.
        view.showStatus("", false);
        // Memutar efek suara klik tombol.
        audio.play(Sfx.CLICK);
        // Membuka sesi permainan untuk username tersebut.
        flow.beginSession(name);
    }

    @Override public void onQuit() { flow.quit(); }

    @Override public void onVolume(int value) { audio.setVolume(value); }

    /** Menampilkan rank pemain yang namanya sedang diketik. */
    // Menangani perubahan nama pada kolom username.
    @Override
    public void onUsernameChanged(String name) {
        // Memperbarui pratinjau rank sesuai isi kolom nama.
        view.showPlayerInfo(name == null || name.trim().isEmpty() ? null : lookup(name));
    }

    /** Membuka panel skin Eco Warrior milik pemain. */
    // Menangani permintaan membuka panel skin.
    @Override
    public void onOpenSkins(String raw) {
        // Membersihkan spasi dari username yang dikirim.
        String name = raw == null ? "" : raw.trim();
        if (!name.matches(NAME_RULE)) {
            // Meminta username diisi sebelum membuka skin.
            view.showStatus("Isi username dulu untuk melihat dan memilih skin", true);
            // Membatalkan proses karena username belum valid.
            return;
        }
        try {
            // Mengambil data achievement pemain.
            Achievement achievement = repo.find(name);
            // Menghapus pesan status sebelumnya.
            view.showStatus("", false);
            // Menampilkan skin awal untuk pemain yang belum terdaftar.
            if (achievement == null) view.showSkins(name, 0, 0, false);
            // Menampilkan skin milik pemain yang sudah terdaftar.
            else view.showSkins(achievement.username, achievement.achievement, achievement.skin, true);
        } catch (RuntimeException e) {
            // Menampilkan pesan bila data gagal dibaca.
            view.showStatus("Gagal membaca database: " + e.getMessage(), true);
        }
    }

    /** Memasang skin Eco Warrior yang sudah terbuka. */
    // Menangani pemilihan skin Eco Warrior.
    @Override
    public void onSelectSkin(String name, int skinId) {
        try {
            // Mengambil data pemain yang akan diubah.
            Achievement achievement = repo.find(name);
            // Mengambil seluruh daftar skin yang tersedia.
            Skin[] all = Skin.values();
            // Memastikan skin valid dan sudah terbuka.
            if (achievement == null || skinId < 0 || skinId >= all.length || !all[skinId].isUnlocked(achievement.achievement)) return;
            // Menyimpan pilihan skin ke database.
            repo.setSkin(achievement.username, skinId);
            // Menyiapkan data achievement yang sudah diperbarui.
            Achievement updated = new Achievement(achievement.username, achievement.achievement, achievement.destroyer,
                    // Melengkapi data dengan statistik dan id skin baru.
                    achievement.fire, achievement.animal, skinId);
            for (int i = 0; i < cache.size(); i++) {
                // Memperbarui cache agar pencarian berikutnya akurat.
                if (cache.get(i).username.equalsIgnoreCase(achievement.username)) cache.set(i, updated);
            }
            // Memutar efek suara saat skin berhasil dipasang.
            audio.play(Sfx.RESCUE);
            // Menampilkan info pemain dengan skin baru.
            view.showPlayerInfo(updated);
            // Menyegarkan panel skin setelah perubahan.
            view.showSkins(achievement.username, achievement.achievement, skinId, true);
        } catch (RuntimeException e) {
            // Menampilkan pesan bila skin gagal disimpan.
            view.showStatus("Gagal menyimpan skin: " + e.getMessage(), true);
        }
    }

    // ---------------------------------------------------------------- Shop

    /** Membuka Shop dengan saldo achievement dan data kepemilikan pemain. */
    // Menangani permintaan membuka Shop.
    @Override
    public void onOpenShop(String raw) {
        // Membersihkan spasi dari username yang dikirim.
        String name = raw == null ? "" : raw.trim();
        if (!name.matches(NAME_RULE)) {
            // Meminta username diisi sebelum membuka Shop.
            view.showStatus("Isi username dulu untuk membuka Shop", true);
            // Membatalkan proses karena username belum valid.
            return;
        }
        try {
            // Mengambil data achievement pemain.
            Achievement achievement = repo.find(name);
            // Menghapus pesan status sebelumnya.
            view.showStatus("", false);
            if (achievement == null) {
                // Menampilkan Shop kosong untuk pemain baru.
                view.showShop(name, 0, PlayerData.empty(name), false);
            } else {
                // Mengambil data kepemilikan item pemain.
                PlayerData data = repo.getPlayerData(achievement.username);
                // Menampilkan Shop dengan saldo dan item pemain.
                view.showShop(achievement.username, achievement.achievement, data, true);
            }
        } catch (RuntimeException e) {
            // Menampilkan pesan bila Shop gagal dibuka.
            view.showStatus("Gagal membuka Shop: " + e.getMessage(), true);
        }
    }

    /** Membeli skin Destroyer, atau langsung memasangnya bila sudah dimiliki. */
    // Menangani pembelian atau pemakaian skin Destroyer.
    @Override
    public void onBuyOrUseDestroyerSkin(String username, int skinId) {
        // Mencari definisi skin berdasarkan id.
        DestroyerSkin target = DestroyerSkin.byId(skinId);
        // Mengabaikan id skin yang tidak dikenal.
        if (target == null) return;
        try {
            // Mengambil data pemain yang bertransaksi.
            Achievement achievement = repo.find(username);
            // Menghentikan proses bila pemain tidak ditemukan.
            if (achievement == null) return;
            // Mengambil data kepemilikan skin Destroyer.
            PlayerData data = repo.getPlayerData(achievement.username);

            if (data.ownedDestroyerSkins.contains(skinId)) {
                if (data.destroyerSkin == skinId) {
                    // Memberi tahu bahwa skin tersebut sedang dipakai.
                    view.showShopFeedback("Skin " + target.title + " sudah sedang dipakai.", false);
                    // Menghentikan proses tanpa transaksi baru.
                    return;
                }
                // Menyiapkan data dengan skin yang dipasang.
                PlayerData updated = data.withDestroyerSkin(skinId);
                // Menyimpan pilihan skin ke database.
                repo.savePlayerData(updated);
                // Memutar efek suara saat skin dipasang.
                audio.play(Sfx.RESCUE);
                // Menyegarkan tampilan Shop.
                view.showShop(achievement.username, achievement.achievement, updated, true);
                // Memberi umpan balik bahwa skin berhasil dipasang.
                view.showShopFeedback("Skin Destroyer " + target.title + " dipasang!", false);
                // Mengakhiri proses pemakaian skin.
                return;
            }

            if (achievement.achievement < target.price) {
                // Memutar alarm karena saldo achievement kurang.
                audio.play(Sfx.ALERT);
                // Menampilkan kekurangan achievement yang dibutuhkan.
                view.showShopFeedback("Achievement tidak cukup! Butuh " + target.price + " (kurang " + (target.price - achievement.achievement) + ").", true);
                // Menghentikan proses pembelian.
                return;
            }
            if (!repo.spendAchievement(achievement.username, target.price)) {
                // Memutar alarm bila saldo tidak mencukupi.
                audio.play(Sfx.ALERT);
                // Memberi tahu bahwa pembelian gagal.
                view.showShopFeedback("Achievement tidak mencukupi untuk membeli " + target.title + ".", true);
                // Menghentikan proses pembelian.
                return;
            }

            // Menyalin daftar skin Destroyer yang dimiliki.
            Set<Integer> nextOwned = new LinkedHashSet<>(data.ownedDestroyerSkins);
            // Menambahkan skin baru ke daftar kepemilikan.
            nextOwned.add(skinId);
            // Menyiapkan data dengan skin baru sebagai pilihan aktif.
            PlayerData updated = data.withOwnedDestroyerSkins(nextOwned, skinId);
            // Menyimpan perubahan kepemilikan ke database.
            repo.savePlayerData(updated);

            // Memutar efek suara pembelian berhasil.
            audio.play(Sfx.RESCUE);
            // Memperbarui cache dan info rank setelah transaksi.
            refreshAfterShopPurchase(achievement.username);
            // Mengambil saldo achievement terbaru.
            Achievement latest = repo.find(achievement.username);
            // Menghitung saldo akhir bila data terbaru tidak tersedia.
            int latestAch = latest == null ? Math.max(0, achievement.achievement - target.price) : latest.achievement;
            // Menampilkan Shop dengan saldo terbaru.
            view.showShop(achievement.username, latestAch, updated, true);
            // Memberi umpan balik pembelian berhasil.
            view.showShopFeedback("Berhasil membeli & memakai " + target.title + " (-" + target.price + " Ach)!", false);
        } catch (RuntimeException e) {
            // Menampilkan pesan bila transaksi gagal.
            view.showShopFeedback("Gagal memproses pembelian: " + e.getMessage(), true);
        }
    }

    /** Mengembalikan Destroyer ke skin bawaan tanpa biaya. */
    // Menangani pengembalian skin Destroyer ke bawaan.
    @Override
    public void onResetDestroyerSkin(String username) {
        try {
            // Mengambil data pemain yang akan diubah.
            Achievement achievement = repo.find(username);
            // Menghentikan proses bila pemain tidak ditemukan.
            if (achievement == null) return;
            // Mengambil data kepemilikan skin Destroyer.
            PlayerData data = repo.getPlayerData(achievement.username);
            // Menyiapkan data dengan skin bawaan.
            PlayerData updated = data.withDestroyerSkin(0);
            // Menyimpan perubahan skin ke database.
            repo.savePlayerData(updated);
            // Memutar efek suara klik.
            audio.play(Sfx.CLICK);
            // Menyegarkan tampilan Shop.
            view.showShop(achievement.username, achievement.achievement, updated, true);
            // Memberi umpan balik bahwa skin telah direset.
            view.showShopFeedback("Destroyer kembali menggunakan tampilan bawaan.", false);
        } catch (RuntimeException e) {
            // Menampilkan pesan bila reset gagal.
            view.showShopFeedback("Gagal mengubah skin Destroyer: " + e.getMessage(), true);
        }
    }

    /** Membeli hewan baru, atau mengaktifkan/menonaktifkan kemunculannya di hutan. */
    // Menangani pembelian atau pengaktifan hewan Shop.
    @Override
    public void onBuyOrToggleAnimal(String username, int animalId) {
        // Mencari definisi hewan berdasarkan id.
        ShopAnimal target = ShopAnimal.byId(animalId);
        // Mengabaikan id hewan yang tidak dikenal.
        if (target == null) return;
        try {
            // Mengambil data pemain yang bertransaksi.
            Achievement achievement = repo.find(username);
            // Menghentikan proses bila pemain tidak ditemukan.
            if (achievement == null) return;
            // Mengambil data hewan yang dimiliki pemain.
            PlayerData data = repo.getPlayerData(achievement.username);

            if (data.ownedAnimals.contains(animalId)) {
                // Menyalin daftar hewan yang sedang aktif.
                Set<Integer> nextActive = new LinkedHashSet<>(data.activeAnimals);
                // Menyiapkan penanda status aktif hewan.
                boolean nowActive;
                if (nextActive.contains(animalId)) {
                    // Mengeluarkan hewan dari daftar aktif.
                    nextActive.remove(animalId);
                    // Mencatat bahwa hewan menjadi tidak aktif.
                    nowActive = false;
                } else {
                    // Memasukkan hewan ke daftar aktif.
                    nextActive.add(animalId);
                    // Mencatat bahwa hewan menjadi aktif.
                    nowActive = true;
                }
                // Menyiapkan data dengan daftar hewan terbaru.
                PlayerData updated = data.withAnimals(data.ownedAnimals, nextActive);
                // Menyimpan perubahan ke database.
                repo.savePlayerData(updated);
                // Memutar efek suara klik.
                audio.play(Sfx.CLICK);
                // Menyegarkan tampilan Shop.
                view.showShop(achievement.username, achievement.achievement, updated, true);
                // Memberi umpan balik status hewan terbaru.
                view.showShopFeedback(target.title + (nowActive ? " diaktifkan di hutan!" : " dinonaktifkan sementara."), false);
                // Mengakhiri proses pengaktifan hewan.
                return;
            }

            if (achievement.achievement < target.price) {
                // Memutar alarm karena saldo achievement kurang.
                audio.play(Sfx.ALERT);
                // Menampilkan kekurangan achievement yang dibutuhkan.
                view.showShopFeedback("Achievement tidak cukup! Butuh " + target.price + " (kurang " + (target.price - achievement.achievement) + ").", true);
                // Menghentikan proses pembelian.
                return;
            }
            if (!repo.spendAchievement(achievement.username, target.price)) {
                // Memutar alarm bila saldo tidak mencukupi.
                audio.play(Sfx.ALERT);
                // Memberi tahu bahwa pembelian gagal.
                view.showShopFeedback("Achievement tidak mencukupi untuk membeli " + target.title + ".", true);
                // Menghentikan proses pembelian.
                return;
            }

            // Menyalin daftar hewan yang sudah dimiliki.
            Set<Integer> nextOwned = new LinkedHashSet<>(data.ownedAnimals);
            // Menambahkan hewan baru ke daftar kepemilikan.
            nextOwned.add(animalId);
            // Menyalin daftar hewan yang sedang aktif.
            Set<Integer> nextActive = new LinkedHashSet<>(data.activeAnimals);
            // Mengaktifkan hewan baru di hutan.
            nextActive.add(animalId);
            // Menyiapkan data dengan kepemilikan dan hewan aktif.
            PlayerData updated = data.withAnimals(nextOwned, nextActive);
            // Menyimpan perubahan ke database.
            repo.savePlayerData(updated);

            // Memutar efek suara pembelian berhasil.
            audio.play(Sfx.RESCUE);
            // Memperbarui cache dan info rank setelah transaksi.
            refreshAfterShopPurchase(achievement.username);
            // Mengambil saldo achievement terbaru.
            Achievement latest = repo.find(achievement.username);
            // Menghitung saldo akhir bila data terbaru tidak tersedia.
            int latestAch = latest == null ? Math.max(0, achievement.achievement - target.price) : latest.achievement;
            // Menampilkan Shop dengan saldo terbaru.
            view.showShop(achievement.username, latestAch, updated, true);
            // Memberi umpan balik pembelian dan aktivasi hewan.
            view.showShopFeedback("Berhasil membeli " + target.title + " (-" + target.price + " Ach) & aktif di hutan!", false);
        } catch (RuntimeException e) {
            // Menampilkan pesan bila transaksi gagal.
            view.showShopFeedback("Gagal memproses pembelian: " + e.getMessage(), true);
        }
    }

    /** Membeli satu stok buff; stok otomatis aktif pada sesi game berikutnya. */
    // Menangani pembelian stok buff Shop.
    @Override
    public void onBuyBuff(String username, int buffId) {
        // Mencari definisi buff berdasarkan id.
        ShopBuff target = ShopBuff.byId(buffId);
        // Mengabaikan id buff yang tidak dikenal.
        if (target == null) return;
        try {
            // Mengambil data pemain yang bertransaksi.
            Achievement achievement = repo.find(username);
            // Menghentikan proses bila pemain tidak ditemukan.
            if (achievement == null) return;
            if (achievement.achievement < target.price) {
                // Memutar alarm karena saldo achievement kurang.
                audio.play(Sfx.ALERT);
                // Menampilkan kekurangan achievement yang dibutuhkan.
                view.showShopFeedback("Achievement tidak cukup! Butuh " + target.price + " (kurang " + (target.price - achievement.achievement) + ").", true);
                // Menghentikan proses pembelian.
                return;
            }
            if (!repo.spendAchievement(achievement.username, target.price)) {
                // Memutar alarm bila saldo tidak mencukupi.
                audio.play(Sfx.ALERT);
                // Memberi tahu bahwa pembelian gagal.
                view.showShopFeedback("Achievement tidak mencukupi untuk membeli " + target.title + ".", true);
                // Menghentikan proses pembelian.
                return;
            }

            // Mengambil data kepemilikan buff pemain.
            PlayerData data = repo.getPlayerData(achievement.username);
            // Menambah satu stok buff yang dibeli.
            PlayerData updated = data.addShopBuff(buffId);
            // Menyimpan perubahan stok ke database.
            repo.savePlayerData(updated);

            // Memutar efek suara pembelian berhasil.
            audio.play(Sfx.RESCUE);
            // Memperbarui cache dan info rank setelah transaksi.
            refreshAfterShopPurchase(achievement.username);
            // Mengambil saldo achievement terbaru.
            Achievement latest = repo.find(achievement.username);
            // Menghitung saldo akhir bila data terbaru tidak tersedia.
            int latestAch = latest == null ? Math.max(0, achievement.achievement - target.price) : latest.achievement;
            // Menampilkan Shop dengan saldo terbaru.
            view.showShop(achievement.username, latestAch, updated, true);
            // Membaca jumlah stok buff setelah pembelian.
            int stock = updated.buffCount(buffId);
            // Memberi umpan balik stok dan masa aktif buff.
            view.showShopFeedback("Berhasil membeli Buff " + target.title + " (-" + target.price + " Ach)! Stok: " + stock + " (aktif di game berikutnya).", false);
        } catch (RuntimeException e) {
            // Menampilkan pesan bila pembelian buff gagal.
            view.showShopFeedback("Gagal memproses pembelian buff: " + e.getMessage(), true);
        }
    }

    /** Memperbarui tabel achievement dan info rank setelah transaksi Shop. */
    private void refreshAfterShopPurchase(String username) {
        // Memuat ulang seluruh daftar achievement.
        refresh();
        // Mencari data pemain terbaru dari cache.
        Achievement latest = lookup(username);
        // Menampilkan rank pemain setelah transaksi.
        view.showPlayerInfo(latest);
    }
}
