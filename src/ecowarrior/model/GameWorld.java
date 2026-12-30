// Menempatkan kelas dalam paket model permainan.
package ecowarrior.model;

// Mengimpor Rectangle untuk area persegi pada peta.
import java.awt.Rectangle;
// Mengimpor ArrayList untuk daftar dinamis isi dunia.
import java.util.ArrayList;
// Mengimpor Collections untuk membungkus koleksi menjadi read-only.
import java.util.Collections;
// Mengimpor LinkedHashSet agar urutan himpunan tetap terjaga.
import java.util.LinkedHashSet;
// Mengimpor List sebagai tipe daftar yang dipakai dunia.
import java.util.List;
// Mengimpor Random untuk pengacakan peta dengan seed.
import java.util.Random;
// Mengimpor Set untuk menyimpan buff unik yang aktif.
import java.util.Set;

/**
 * Seluruh state satu sesi permainan: peta, karakter, api, hewan, dan statistik.
 * Satu instance dipakai oleh thread animasi dan thread tampilan, sehingga
 * akses yang mengubah state dibungkus dengan {@link #lock}.
 */
public class GameWorld {
    /** Ukuran dunia permainan dalam piksel. */
    // Menetapkan lebar dan tinggi dunia dalam piksel.
    public static final int W = 1000, H = 650;

    // ---------------------------------------------------------------- tata letak peta

    /** Bunker Destroyer di kiri bawah. */
    // Menyimpan area bunker Destroyer di kiri bawah.
    public static final Rectangle D_BUNKER = new Rectangle(10, 490, 150, 150);
    /** Bunker Eco Warrior di kanan bawah. */
    // Menyimpan area bunker Eco Warrior di kanan bawah.
    public static final Rectangle E_BUNKER = new Rectangle(W - 160, 490, 150, 150);
    /** Area kemunculan Destroyer di depan bunkernya. */
    // Menandai zona kemunculan pasukan Destroyer.
    public static final Rectangle D_SPAWN = new Rectangle(178, 540, 60, 60);
    /** Area kemunculan Eco Warrior di depan bunkernya. */
    // Menandai zona kemunculan pasukan Eco Warrior.
    public static final Rectangle E_SPAWN = new Rectangle(W - 238, 540, 60, 60);
    /** Jalan tanah mendatar yang menghubungkan kedua bunker. */
    // Mendefinisikan jalan tanah penghubung kedua bunker.
    public static final Rectangle ROAD_H = new Rectangle(160, 548, W - 320, 72);
    /** Jalur tanah dari jalan kiri menuju hutan. */
    // Membentuk jalur tanah kiri menuju hutan.
    public static final Rectangle TRAIL_L = new Rectangle(190, 330, 50, 222);
    /** Jalur tanah dari jalan kanan menuju hutan. */
    // Membentuk jalur tanah kanan menuju hutan.
    public static final Rectangle TRAIL_R = new Rectangle(W - 240, 330, 50, 222);
    /** Titik pusat dan radius area pemulihan HP Eco Warrior. */
    // Menentukan pusat dan jari-jari area pemulihan Eco Warrior.
    public static final float ECO_HOME_X = W - 200, ECO_HOME_Y = 580, ECO_HOME_R = 150;
    /** Batas atas dan bawah area hutan tempat hewan berkeliaran. */
    // Menetapkan batas vertikal hutan bagi pergerakan hewan.
    public static final float FOREST_TOP = 60, FOREST_BOTTOM = 470;

    /** Posisi x titik tengah sungai pada ketinggian {@code y}; sungai berkelok mengikuti sinus. */
    public static float riverX(float y) {
        // Menghitung posisi sungai yang berkelok mengikuti fungsi sinus.
        return 500f + 75f * (float) Math.sin(y / 120f);
    }

    /** Setengah lebar area air yang tidak bisa dilewati. */
    // Menyimpan setengah lebar sungai yang tidak bisa dilewati.
    public static final float RIVER_BLOCK = 36f;
    /** Batas atas dan bawah bagian jembatan yang dapat dilalui. */
    // Menentukan batas atas dan bawah jembatan yang dapat dilalui.
    public static final float BRIDGE_Y0 = 552f, BRIDGE_Y1 = 616f;
    /** Garis tengah jembatan, dipakai untuk menentukan rute penyeberangan. */
    // Menyimpan garis tengah jembatan untuk rute penyeberangan.
    public static final float BRIDGE_Y = 585f;

    /** Posisi x tengah jembatan pada garis tengahnya. */
    public static float bridgeX() {
        // Mengambil posisi tengah jembatan dari bentuk sungai.
        return riverX(BRIDGE_Y);
    }

    /**
     * Menentukan sisi sungai suatu titik:
     * -1 = barat/kiri (sisi bunker Destroyer), 1 = timur/kanan (sisi bunker Eco Warrior).
     */
    public static int side(float x, float y) {
        // Membandingkan posisi titik dengan sungai untuk menentukan sisinya.
        return x < riverX(y) ? -1 : 1;
    }

    /** True bila lingkaran ({@code x}, {@code y}, {@code r}) berada di air sungai di luar jembatan. */
    public static boolean inWater(float x, float y, float r) {
        // Menganggap area jembatan aman dari air.
        if (y >= BRIDGE_Y0 && y <= BRIDGE_Y1) return false;
        // Memeriksa jarak ke sungai terhadap lebar air dan radius objek.
        return Math.abs(x - riverX(y)) < RIVER_BLOCK + r;
    }

    /** Kunci untuk menyinkronkan thread permainan dan thread tampilan. */
    // Menyediakan kunci sinkronisasi antara thread permainan dan tampilan.
    public final Object lock = new Object();

    // ---------------------------------------------------------------- isi dunia

    /** Daftar pohon. */
    // Menampung seluruh pohon yang tumbuh di peta.
    public final List<Tree> trees = new ArrayList<>();
    /** Daftar hiasan (semak dan batu). */
    // Menampung semak dan batu sebagai hiasan peta.
    public final List<Decor> decor = new ArrayList<>();
    /** Daftar Eco Warrior. */
    // Menyimpan daftar Eco Warrior yang sedang bertugas.
    public final List<EcoWarrior> warriors = new ArrayList<>();
    /** Daftar Destroyer. */
    // Menyimpan daftar Destroyer yang menyerang hutan.
    public final List<Destroyer> destroyers = new ArrayList<>();
    /** Daftar titik api. */
    // Mencatat titik api yang perlu dipadamkan.
    public final List<Fire> fires = new ArrayList<>();
    /** Daftar hewan. */
    // Menampung hewan yang berkeliaran di hutan.
    public final List<Animal> animals = new ArrayList<>();
    /** Daftar proyektil (air dan botol api). */
    // Menyimpan proyektil air dan botol api yang melayang.
    public final List<Projectile> projectiles = new ArrayList<>();
    /** Daftar partikel efek visual. */
    // Mengumpulkan partikel untuk efek visual sementara.
    public final List<Particle> particles = new ArrayList<>();
    /** Daftar teks melayang (skor dan peringatan). */
    // Menyimpan teks melayang seperti skor dan peringatan.
    public final List<FloatText> texts = new ArrayList<>();
    /** Jenis hewan yang berhasil diselamatkan pada sesi ini, untuk cutscene Ending. */
    // Mencatat jenis hewan yang selamat untuk cutscene akhir.
    public final List<Animal.Type> rescuedTypes = new ArrayList<>();

    // ---------------------------------------------------------------- statistik dan pengaturan sesi

    /** Statistik sesi: api dipadamkan, Destroyer dilumpuhkan, hewan selamat, hewan hilang, dan skor. */
    // Menyimpan statistik sesi untuk api, Destroyer, hewan, dan skor.
    public int sFire, sDestroyer, sAnimal, sAnimalLost, sScore;
    /** Total kumulatif dari database saat sesi dimulai. */
    // Menyimpan total achievement awal dari database.
    public final int baseAch, baseDes, baseFire, baseAnimal;
    /** Rank pemain pada awal sesi; menentukan bonus HP, serangan, dan pasukan. */
    // Menentukan rank pemain yang memengaruhi bonus sesi.
    public final Rank rank;
    /** Skin Eco Warrior yang dipakai pada sesi ini. */
    // Menyimpan skin Eco Warrior yang dipilih pemain.
    public final Skin skin;
    /** Id skin Destroyer yang dipakai (0 = standar, 1..5 = skin Shop). */
    // Menyimpan id skin Destroyer yang dipakai.
    public final int destroyerSkin;
    /** Jenis hewan yang dapat muncul di hutan (bawaan + hewan Shop yang aktif). */
    // Menyimpan jenis hewan yang boleh muncul di hutan.
    public final List<Animal.Type> spawnableAnimals;
    /** True bila buff hadiah Bintang 3 sedang aktif pada sesi ini. */
    // Menandai apakah buff hadiah Bintang 3 sedang aktif.
    public final boolean star3BuffActive;
    /** Buff Shop yang aktif pada sesi ini. */
    // Menyimpan kumpulan buff Shop yang aktif pada sesi.
    public final Set<ShopBuff> activeBuffs;

    /** Kesehatan hutan (0..100); game over bila mencapai 0. */
    // Melacak kesehatan hutan dari 0 hingga 100.
    public float forest = 100f;
    /** Waktu bermain dalam detik. */
    // Mencatat durasi permainan yang sudah berjalan.
    public float elapsed;
    /** Durasi tiap wave dalam detik. */
    // Menetapkan panjang setiap wave dalam detik.
    public static final float WAVE_DURATION = 90f;
    /** Nomor wave saat ini, naik setiap 90 detik. */
    // Menunjukkan nomor wave yang sedang berlangsung.
    public int wave = 1;
    /** Sisa waktu tampil banner wave baru. */
    // Menyimpan sisa waktu tampil banner wave.
    public float waveBannerTimer;
    /** Jumlah cadangan Eco Warrior yang belum diturunkan. */
    // Mencatat jumlah Eco Warrior cadangan yang tersedia.
    public int reserves;
    /** Status jeda dan status game over. */
    // Menandai status jeda dan berakhirnya permainan.
    public boolean paused, gameOver;
    /** Alasan game over untuk halaman hasil. */
    // Menyimpan alasan game over untuk halaman hasil.
    public String gameOverReason = "";
    /** Waktu yang berlalu sejak game over. */
    // Menghitung waktu sejak permainan berakhir.
    public float gameOverTimer;

    /** Konstruktor sederhana tanpa kustomisasi skin Destroyer, hewan Shop, atau buff. */
    public GameWorld(int baseAch, int baseDes, int baseFire, int baseAnimal, int skinId) {
        // Mendelegasikan ke konstruktor lengkap dengan pengaturan bawaan.
        this(baseAch, baseDes, baseFire, baseAnimal, skinId, 0, List.of(), false, Set.of());
    }

    /** Konstruktor tanpa daftar buff Shop terpisah. */
    // Memudahkan pemanggilan saat belum ada buff Shop yang aktif.
    public GameWorld(int baseAch, int baseDes, int baseFire, int baseAnimal, int skinId,
                     int destroyerSkin, List<Animal.Type> activeShopAnimals, boolean star3BuffActive) {
        // Meneruskan seluruh parameter dengan buff Shop kosong.
        this(baseAch, baseDes, baseFire, baseAnimal, skinId, destroyerSkin, activeShopAnimals, star3BuffActive, Set.of());
    }

    /** Konstruktor lengkap dengan skin Destroyer, hewan Shop aktif, buff Bintang 3, dan buff Shop. */
    // Menerima seluruh konfigurasi sesi sebelum dunia dibangun.
    public GameWorld(int baseAch, int baseDes, int baseFire, int baseAnimal, int skinId,
                     // Melengkapi parameter dengan status buff Bintang 3.
                     int destroyerSkin, List<Animal.Type> activeShopAnimals, boolean star3BuffActive,
                     Set<ShopBuff> activeBuffs) {
        // Menyimpan total achievement awal pemain.
        this.baseAch = baseAch;
        // Menyimpan total Destroyer yang telah dilumpuhkan.
        this.baseDes = baseDes;
        // Menyimpan total api yang telah dipadamkan.
        this.baseFire = baseFire;
        // Menyimpan total hewan yang pernah diselamatkan.
        this.baseAnimal = baseAnimal;
        // Menentukan rank berdasarkan achievement awal.
        this.rank = Rank.of(baseAch);
        // Skin yang belum terbuka otomatis kembali ke Standar.
        // Memvalidasi skin agar hanya yang terbuka dapat dipakai.
        this.skin = Skin.usable(skinId, baseAch);
        // Membatasi id skin Destroyer pada rentang yang valid.
        this.destroyerSkin = Math.max(0, Math.min(5, destroyerSkin));
        // Mencatat status aktif buff Bintang 3.
        this.star3BuffActive = star3BuffActive;
        // Menyimpan buff Shop sebagai koleksi yang tidak dapat diubah.
        this.activeBuffs = activeBuffs == null || activeBuffs.isEmpty()
                // Memakai koleksi kosong bila tidak ada buff.
                ? Set.of()
                // Menyalin buff ke himpunan baru agar aman dari perubahan luar.
                : Collections.unmodifiableSet(new LinkedHashSet<>(activeBuffs));
        // Gabungkan hewan bawaan dengan hewan Shop yang sedang aktif.
        // Menyiapkan wadah untuk menggabungkan hewan bawaan dan Shop.
        List<Animal.Type> animalsPool = new ArrayList<>();
        for (Animal.Type type : Animal.Type.values()) {
            // Memasukkan hewan yang muncul secara default.
            if (type.defaultSpawn) animalsPool.add(type);
        }
        if (activeShopAnimals != null) {
            for (Animal.Type type : activeShopAnimals) {
                // Menambahkan hewan Shop yang belum ada di daftar.
                if (!animalsPool.contains(type)) animalsPool.add(type);
            }
        }
        // Menyimpan daftar hewan sebagai koleksi read-only.
        this.spawnableAnimals = Collections.unmodifiableList(animalsPool);
        // Cadangan awal: 6 + bonus rank + buff Bintang 3 + buff Bala Bantuan.
        // Menghitung cadangan awal dari basis, rank, dan buff.
        this.reserves = 6 + rank.reserveBonus + (star3BuffActive ? 1 : 0) + (hasBuff(ShopBuff.EXTRA_RESERVE) ? 2 : 0);
        // Peta dibuat dengan seed tetap agar susunan pohon selalu sama.
        // Membangun peta dengan seed tetap agar konsisten.
        generateMap(42);
    }

    /** True bila buff Shop tertentu sedang aktif pada sesi ini. */
    public boolean hasBuff(ShopBuff buff) {
        // Memeriksa keberadaan buff pada sesi ini.
        return buff != null && activeBuffs.contains(buff);
    }

    /** Menyebar pohon, batu, dan semak dengan seed tetap agar peta konsisten. */
    private void generateMap(long seed) {
        // Membuat sumber acak dengan seed agar peta selalu sama.
        Random random = new Random(seed);
        // Maksimal 70 pohon, dengan jarak minimal 74 px agar karakter dapat lewat.
        for (int i = 0; i < 4000 && trees.size() < 70; i++) {
            // Mengacak posisi horizontal pohon.
            float x = 40 + random.nextFloat() * (W - 80);
            // Mengacak posisi vertikal pohon di area hutan.
            float y = 105 + random.nextFloat() * (520 - 105);
            // Melewati titik yang tidak memenuhi syarat penempatan.
            if (!validSpot(x, y, 34)) continue;
            // Menandai apakah pohon baru berjarak cukup dari pohon lain.
            boolean cukupJauh = true;
            for (Tree tree : trees) {
                if (tree.dist(x, y) < 74) {
                    // Menolak posisi yang terlalu dekat dengan pohon lama.
                    cukupJauh = false;
                    // Menghentikan pemeriksaan setelah jarak terbukti terlalu rapat.
                    break;
                }
            }
            // Menambahkan pohon bila seluruh syarat terpenuhi.
            if (cukupJauh) trees.add(new Tree(x, y, random.nextInt(3), random.nextInt(3)));
        }
        // Maksimal 12 batu, tidak terlalu dekat pohon.
        // Menghitung jumlah batu yang sudah ditempatkan.
        int rocks = 0;
        for (int i = 0; i < 2000 && rocks < 12; i++) {
            // Mengacak posisi horizontal batu.
            float x = 40 + random.nextFloat() * (W - 80);
            // Mengacak posisi vertikal batu.
            float y = 120 + random.nextFloat() * (520 - 120);
            // Melewati lokasi yang tidak layak atau terlalu dekat pohon.
            if (!validSpot(x, y, 30) || nearTree(x, y, 56)) continue;
            // Menambahkan batu dengan variasi bentuk acak.
            decor.add(new Decor(x, y, Decor.ROCK, random.nextInt(2)));
            // Menaikkan jumlah batu yang sudah dibuat.
            rocks++;
        }
        // Maksimal 34 semak.
        // Menghitung jumlah semak yang sudah ditempatkan.
        int bushes = 0;
        for (int i = 0; i < 2000 && bushes < 34; i++) {
            // Mengacak posisi horizontal semak.
            float x = 30 + random.nextFloat() * (W - 60);
            // Mengacak posisi vertikal semak.
            float y = 90 + random.nextFloat() * (530 - 90);
            // Melewati lokasi semak yang tidak valid.
            if (!validSpot(x, y, 10) || nearTree(x, y, 30)) continue;
            // Menambahkan semak dengan variasi bentuk acak.
            decor.add(new Decor(x, y, Decor.BUSH, random.nextInt(3)));
            // Menaikkan jumlah semak yang sudah dibuat.
            bushes++;
        }
    }

    /** True bila ada pohon dalam jarak {@code d} dari titik ({@code x}, {@code y}). */
    private boolean nearTree(float x, float y, float d) {
        for (Tree tree : trees) {
            // Menganggap titik dekat pohon sebagai area terlarang.
            if (tree.dist(x, y) < d) return true;
        }
        // Menyatakan tidak ada pohon dalam jarak yang diperiksa.
        return false;
    }

    /** Area yang boleh ditempati pohon/dekorasi: bukan jalan, bunker, sungai, atau area HUD. */
    private boolean validSpot(float x, float y, float margin) {
        // Menolak area HUD di kiri atas.
        if (x < 280 && y < 170) return false;
        // Menjauhkan dekorasi dari tepi sungai.
        if (Math.abs(x - riverX(y)) < 52 + margin * 0.3f) return false;
        // Menghindari penempatan di sekitar bunker.
        if (inflate(D_BUNKER, 30).contains(x, y) || inflate(E_BUNKER, 30).contains(x, y)) return false;
        // Menghindari penempatan di jalan tanah utama.
        if (inflate(ROAD_H, 20).contains(x, y)) return false;
        // Menghindari penempatan di jalur menuju hutan.
        if (inflate(TRAIL_L, 28).contains(x, y) || inflate(TRAIL_R, 28).contains(x, y)) return false;
        // Menghindari penempatan di zona kemunculan pasukan.
        if (inflate(D_SPAWN, 40).contains(x, y) || inflate(E_SPAWN, 40).contains(x, y)) return false;
        // Menyatakan titik layak untuk dekorasi.
        return true;
    }

    /** Memperbesar persegi {@code r} sebesar {@code m} piksel di semua sisi. */
    private static Rectangle inflate(Rectangle r, int m) {
        // Membuat persegi baru yang diperbesar di semua sisi.
        return new Rectangle(r.x - m, r.y - m, r.width + 2 * m, r.height + 2 * m);
    }

    /** True bila lingkaran ({@code x}, {@code y}, {@code r}) menabrak batas peta, bunker, pohon, atau batu. */
    public boolean isBlocked(float x, float y, float r) {
        // Menolak posisi di luar batas dunia.
        if (x < 14 || x > W - 14 || y < 40 || y > H - 8) return true;
        // Menolak posisi yang berada di air sungai.
        if (inWater(x, y, r)) return true;
        // Menolak posisi yang menabrak bunker.
        if (inflate(D_BUNKER, (int) r).contains(x, y) || inflate(E_BUNKER, (int) r).contains(x, y)) return true;
        for (Tree tree : trees) {
            // Menolak posisi yang menabrak pohon.
            if (tree.dist(x, y) < tree.radius + r) return true;
        }
        for (Decor decoration : decor) {
            // Hanya batu yang menghalangi; semak dapat dilewati.
            // Menolak posisi yang menabrak batu.
            if (decoration.type == Decor.ROCK && decoration.dist(x, y) < decoration.radius + r) return true;
        }
        // Menyatakan posisi bebas dari hambatan.
        return false;
    }

    /** Menghitung jumlah pohon dengan status tertentu. */
    public int count(int treeState) {
        // Menyiapkan penghitung pohon dengan status tertentu.
        int count = 0;
        for (Tree tree : trees) {
            // Menambah hitungan saat status pohon cocok.
            if (tree.state == treeState) count++;
        }
        // Mengembalikan jumlah pohon yang ditemukan.
        return count;
    }

    /** Total achievement pemain = achievement awal + skor sesi ini. */
    public int totalAchievement() { return baseAch + sScore; }
}
