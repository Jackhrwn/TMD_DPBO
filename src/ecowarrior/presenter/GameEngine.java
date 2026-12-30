// Mendeklarasikan paket presentasi tempat mesin permainan berada.
package ecowarrior.presenter;

// Mengimpor seluruh kelas model yang digunakan mesin permainan.
import ecowarrior.model.*;

// Mengimpor kelas persegi untuk area kemunculan acak.
import java.awt.Rectangle;
// Mengimpor antarmuka daftar untuk menampung objek dunia.
import java.util.List;
// Mengimpor pembangkit angka acak untuk variasi permainan.
import java.util.Random;

/**
 * Inti aturan permainan: pergerakan karakter, penyemprotan api, penyelamatan hewan,
 * penyebaran api, dan kondisi game over.
 *
 * <p>{@link #update(float)} dipanggil dari thread {@link GameLoop}, sedangkan
 * {@link #click(float, float)} dipanggil dari thread Swing. Pemanggil wajib
 * memegang {@code world.lock} agar kedua thread tidak mengubah dunia bersamaan.</p>
 *
 * <p>Aturan poin: memadamkan api +10, melumpuhkan Destroyer +50,
 * menyelamatkan hewan +100. Setiap 3 hewan yang diselamatkan menambah
 * satu cadangan Eco Warrior.</p>
 */
public class GameEngine {
    /** Poin untuk setiap aksi. */
    // Menetapkan nilai poin untuk memadamkan api, melumpuhkan Destroyer, dan menyelamatkan hewan.
    public static final int SCORE_FIRE = 10, SCORE_DESTROYER = 50, SCORE_ANIMAL = 100;

    // Kecepatan gerak (piksel/detik). Eco Warrior sengaja lebih cepat dari Destroyer.
    // Mengatur kecepatan jelajah Eco Warrior dan Destroyer dalam piksel per detik.
    static final float EW_SPEED = 118f, D_SPEED = 56f;
    // Jangkauan menyerang: semprot api, semprot Destroyer, dan lempar botol Destroyer.
    // Menentukan jangkauan serangan air, Destroyer, dan lemparan botol.
    static final float RANGE_FIRE = 115f, RANGE_DESTROYER = 150f, BOTTLE_RANGE = 170f;
    // Kecepatan proyektil.
    // Mengatur laju proyektil air dan botol saat melesat.
    static final float WATER_SPEED = 430f, BOTTLE_SPEED = 240f;
    // Kekuatan serangan awal.
    // Menetapkan besaran kerusakan dasar kedua jenis serangan.
    static final float DAMAGE_WATER = 10f, DAMAGE_BOTTLE = 8f;
    // HP dasar karakter.
    // Menentukan kapasitas nyawa awal Destroyer dan Eco Warrior.
    static final float DESTROYER_HP = 60f, WARRIOR_HP = 100f;
    // Batas jumlah objek agar permainan tetap ringan.
    // Membatasi jumlah pasukan, titik api, dan partikel agar permainan tetap ringan.
    static final int MAX_WARRIORS = 3, MAX_FIRES = 16, MAX_PARTICLES = 450;
    /** Durasi satu wave dalam detik (90 detik). */
    // Menyimpan durasi satu wave yang diambil dari konstanta dunia.
    public static final float WAVE_DURATION = GameWorld.WAVE_DURATION;

    // Menyimpan referensi dunia yang memuat seluruh keadaan permainan.
    private final GameWorld w;
    // Menyimpan pemutar efek suara untuk umpan balik audio.
    private final SoundPlayer snd;
    // Menyediakan satu sumber acak untuk semua kejadian probabilistik.
    private final Random rnd = new Random();
    /** Hitung mundur kemunculan Eco Warrior, Destroyer, dan hewan. */
    // Menyimpan hitung mundur kemunculan Eco Warrior, Destroyer, dan hewan.
    private float ecoCd = 4f, destCd = 5f, animalCd = 3f;
    /** True setelah jeda tampilan game over selesai; presenter lalu membuka halaman hasil. */
    // Menandai bahwa jeda tampilan game over sudah selesai.
    private boolean gameOverReady;

    /** Membuat mesin untuk satu sesi dan menurunkan pasukan awal. */
    public GameEngine(GameWorld world, SoundPlayer snd) {
        // Menyimpan referensi dunia agar dapat dipakai semua metode.
        this.w = world;
        // Menyimpan pemutar suara untuk efek sepanjang sesi.
        this.snd = snd;
        // Menurunkan Eco Warrior pertama ke medan permainan.
        spawnWarrior();
        // Menambah satu Eco Warrior lagi sebagai rekan awal.
        spawnWarrior();
        // Menempatkan Destroyer pertama sebagai ancaman.
        spawnDestroyer();
        // Memunculkan hewan pertama yang dapat diselamatkan.
        spawnAnimal();
        // Melengkapi kuota hewan awal di hutan.
        spawnAnimal();
    }

    /** True bila animasi game over sudah selesai dan hasil siap ditampilkan. */
    public boolean isGameOverReady() {
        // Mengembalikan status kesiapan halaman hasil.
        return gameOverReady;
    }

    // ------------------------------------------------------------------ update

    /**
     * Memperbarui seluruh dunia satu langkah. Saat jeda, tidak ada yang bergerak.
     * Saat game over, hanya partikel dan hitung mundur tampilan yang berjalan.
     */
    public void update(float dt) {
        // Menghentikan pembaruan saat permainan sedang dijeda.
        if (w.paused) return;
        // Menganimasikan partikel lebih dahulu agar efek tetap hidup.
        updateParticles(dt);
        if (w.gameOver) {
            // Menambah waktu tunggu sebelum halaman hasil dibuka.
            w.gameOverTimer += dt;
            // Membuka halaman hasil setelah jeda 2,8 detik.
            if (w.gameOverTimer >= 2.8f) gameOverReady = true;
            // Keluar lebih awal karena dunia tidak perlu diperbarui.
            return;
        }
        // Waktu bermain dan pergantian wave setiap 90 detik.
        // Menambah durasi permainan yang sudah berjalan.
        w.elapsed += dt;
        // Menyusutkan sisa waktu tampil spanduk wave.
        if (w.waveBannerTimer > 0) w.waveBannerTimer = Math.max(0f, w.waveBannerTimer - dt);
        // Menghitung wave yang seharusnya aktif saat ini.
        int expectedWave = 1 + (int) (w.elapsed / WAVE_DURATION);
        if (expectedWave > w.wave) {
            // Menaikkan nomor wave ke nilai yang baru.
            w.wave = expectedWave;
            // Menampilkan spanduk wave selama 4,5 detik.
            w.waveBannerTimer = 4.5f;
            // Menambah Destroyer bila jumlah aktif masih di bawah batas wave.
            if (activeDestroyers() < maxDestroyersForWave()) spawnDestroyer();
            // Membunyikan alarm pergantian wave.
            snd.play(Sfx.ALERT);
        }
        // Menjalankan jadwal kemunculan objek baru.
        spawns(dt);
        // Simpan jumlah awal agar objek baru tidak ikut diperbarui pada frame yang sama.
        // Memperbarui setiap Eco Warrior yang ada pada awal frame.
        for (int i = 0, n = w.warriors.size(); i < n; i++) updateWarrior(w.warriors.get(i), dt);
        // Memperbarui perilaku seluruh Destroyer.
        for (int i = 0, n = w.destroyers.size(); i < n; i++) updateDestroyer(w.destroyers.get(i), dt);
        // Memperbarui umur dan penyebaran setiap api.
        for (int i = 0, n = w.fires.size(); i < n; i++) updateFire(w.fires.get(i), dt);
        // Memperbarui status dan gerak hewan.
        for (int i = 0, n = w.animals.size(); i < n; i++) updateAnimal(w.animals.get(i), dt);
        // Menggerakkan semua proyektil yang melayang.
        for (int i = 0, n = w.projectiles.size(); i < n; i++) updateProjectile(w.projectiles.get(i), dt);
        // Buang objek yang sudah ditandai selesai/hilang.
        // Membuang Eco Warrior yang animasinya sudah selesai.
        w.warriors.removeIf(e -> e.removed);
        // Membuang Destroyer yang telah hilang dari dunia.
        w.destroyers.removeIf(e -> e.removed);
        // Membuang api yang sudah padam atau hangus.
        w.fires.removeIf(e -> e.removed);
        // Membuang hewan yang sudah kabur atau mati.
        w.animals.removeIf(e -> e.removed);
        // Membuang proyektil yang sudah mengenai sasaran.
        w.projectiles.removeIf(e -> e.removed);
        // Memeriksa apakah kondisi akhir permainan tercapai.
        checkGameOver();
    }

    /** Menurunkan Eco Warrior, Destroyer, dan hewan sesuai jadwal masing-masing. */
    private void spawns(float dt) {
        // Mengurangi jeda kemunculan Eco Warrior.
        ecoCd -= dt;
        // Mengurangi jeda kemunculan Destroyer.
        destCd -= dt;
        // Mengurangi jeda kemunculan hewan.
        animalCd -= dt;
        if (ecoCd <= 0) {
            if (aliveWarriors() < MAX_WARRIORS && w.reserves > 0) {
                // Memanggil Eco Warrior baru dari cadangan.
                spawnWarrior();
                // Menjadwalkan kemunculan berikutnya dalam 6 detik.
                ecoCd = 6f;
            } else {
                // Batas tercapai atau cadangan habis: periksa lagi nanti.
                // Mencoba lagi sebentar lagi tanpa memunculkan pasukan.
                ecoCd = 1f;
            }
        }
        if (destCd <= 0) {
            // Menentukan batas Destroyer untuk wave saat ini.
            int maxD = maxDestroyersForWave();
            // Menambah Destroyer bila masih ada ruang.
            if (activeDestroyers() < maxD) spawnDestroyer();
            // Semakin tinggi wave, Destroyer muncul semakin cepat.
            // Menghitung posisi waktu di dalam wave berjalan.
            float withinWave = w.elapsed % WAVE_DURATION;
            // Mempercepat jeda kemunculan seiring naiknya wave.
            destCd = Math.max(2.8f, 10f - (w.wave - 1) * 1.4f - withinWave / 60f);
        }
        if (animalCd <= 0) {
            // Menghitung hewan yang masih berada di hutan.
            int n = 0;
            for (Animal a : w.animals) {
                // Menyertakan hewan yang berkeliaran, terjebak, atau sedang diselamatkan.
                if (a.state == Animal.State.WANDER || a.state == Animal.State.TRAPPED || a.state == Animal.State.BEING_RESCUED) n++;
            }
            // Menjaga populasi hewan tetap di bawah empat ekor.
            if (n < 4) spawnAnimal();
            // Memberi jeda acak antara 5 sampai 9 detik.
            animalCd = 5f + rnd.nextFloat() * 4f;
        }
    }

    /** Jumlah Eco Warrior yang masih hidup (bukan DEAD dan HP masih ada). */
    private int aliveWarriors() {
        // Mulai menghitung dari nol.
        int n = 0;
        for (EcoWarrior e : w.warriors) {
            // Hanya menghitung prajurit yang belum hilang, tidak mati, dan masih ber-HP.
            if (!e.removed && e.state != EcoWarrior.State.DEAD && e.hp > 0) n++;
        }
        // Mengembalikan jumlah Eco Warrior yang bertugas.
        return n;
    }

    /** Jumlah Destroyer yang masih aktif (belum lumpuh). */
    private int activeDestroyers() {
        // Menyiapkan penghitung Destroyer aktif.
        int n = 0;
        for (Destroyer d : w.destroyers) {
            // Melewati Destroyer yang sudah pergi atau lumpuh.
            if (!d.removed && d.state != Destroyer.State.DOWN) n++;
        }
        // Mengembalikan jumlah Destroyer yang masih mengancam.
        return n;
    }

    /** Memunculkan Eco Warrior baru di bunker bila cadangan masih tersedia. */
    private void spawnWarrior() {
        // Berhenti bila tidak ada cadangan pasukan.
        if (w.reserves <= 0) return;
        // Memilih lokasi acak yang bebas di area bunker.
        float[] p = randomIn(GameWorld.E_SPAWN, 7);
        // HP awal = dasar + bonus rank + buff Bintang 3 + buff Perisai Eco.
        // Menjumlahkan HP dasar dengan bonus dari pangkat pemain.
        float hp = WARRIOR_HP + w.rank.hpBonus
                // Menambahkan bonus sementara dari efek Bintang 3.
                + (w.star3BuffActive ? 20f : 0f)
                // Menambahkan bonus permanen dari buff Perisai Eco.
                + (w.hasBuff(ShopBuff.HP_BOOST) ? 30f : 0f);
        // Membentuk objek Eco Warrior pada posisi dan HP tersebut.
        EcoWarrior e = new EcoWarrior(p[0], p[1], hp);
        // Menghadapkan karakter ke kiri saat muncul.
        e.facing = -1;
        // Memasukkan Eco Warrior ke daftar pasukan dunia.
        w.warriors.add(e);
        // Mengurangi satu jatah cadangan.
        w.reserves--;
        // Memeriahkan kemunculan dengan ledakan partikel hijau.
        burst(p[0], p[1] - 10, 0x9be15d, 8, 60f);
        // Memutar suara kemunculan pasukan.
        snd.play(Sfx.SPAWN);
    }

    /** Batas Destroyer aktif: wave 1 = 2, wave 2 = 3, dan seterusnya sampai maksimal 8. */
    private int maxDestroyersForWave() {
        // Membatasi jumlah Destroyer maksimal delapan ekor.
        return Math.min(8, 1 + w.wave);
    }

    /** Memunculkan Destroyer baru; HP-nya bertambah 15 setiap kenaikan wave. */
    private void spawnDestroyer() {
        // Mencari titik muncul acak di area Destroyer.
        float[] p = randomIn(GameWorld.D_SPAWN, 7);
        // Menaikkan HP Destroyer seiring bertambahnya wave.
        float hp = DESTROYER_HP + (w.wave - 1) * 15f;
        // Menambahkan Destroyer baru ke dunia permainan.
        w.destroyers.add(new Destroyer(p[0], p[1], hp));
        // Menampilkan efek asap kelabu saat Destroyer muncul.
        burst(p[0], p[1] - 10, 0x555555, 8, 60f);
    }

    /** Memunculkan hewan di area hutan yang tidak terhalang dan jauh dari api. */
    private void spawnAnimal() {
        // Mengambil daftar hewan yang boleh muncul.
        List<Animal.Type> pool = w.spawnableAnimals;
        // Tidak ada hewan yang bisa muncul berarti tidak perlu membuat apa pun.
        if (pool.isEmpty()) return;
        // Hewan Shop diberi peluang 50% agar pemain sering melihat koleksinya.
        // Menyiapkan wadah khusus untuk hewan koleksi toko.
        List<Animal.Type> shopPool = new java.util.ArrayList<>();
        for (Animal.Type t : pool) {
            // Mengumpulkan hewan yang bukan hewan bawaan peta.
            if (!t.defaultSpawn) shopPool.add(t);
        }
        for (int tries = 0; tries < 40; tries++) {
            // Mengacak koordinat horizontal di dalam hutan.
            float x = 50 + rnd.nextFloat() * (GameWorld.W - 100);
            // Mengacak koordinat vertikal di antara batas hutan.
            float y = GameWorld.FOREST_TOP + 40 + rnd.nextFloat() * (GameWorld.FOREST_BOTTOM - GameWorld.FOREST_TOP - 40);
            // Melewati titik yang terhalang atau terlalu dekat dengan api.
            if (w.isBlocked(x, y, 12) || nearestFireDist(x, y) < 130) continue;
            // Memberi setengah peluang untuk memilih hewan koleksi toko.
            Animal.Type chosen = (!shopPool.isEmpty() && rnd.nextFloat() < 0.5f)
                    // Mengambil hewan toko secara acak bila terpilih.
                    ? shopPool.get(rnd.nextInt(shopPool.size()))
                    // Jika tidak, memakai hewan bawaan peta.
                    : pool.get(rnd.nextInt(pool.size()));
            // Membuat hewan pada lokasi yang lolos pemeriksaan.
            Animal a = new Animal(x, y, chosen);
            // Memberi jeda awal sebelum hewan mulai bergerak.
            a.wanderTimer = 0.5f;
            // Mendaftarkan hewan ke dunia.
            w.animals.add(a);
            // Menaburkan partikel hijau sebagai tanda kemunculan.
            burst(x, y - 8, 0x7fcf5a, 10, 50f);
            // Selesai setelah satu hewan berhasil ditempatkan.
            return;
        }
    }

    /** Memilih titik acak yang tidak terhalang di dalam persegi; fallback ke titik tengah. */
    private float[] randomIn(Rectangle r, float rad) {
        for (int i = 0; i < 30; i++) {
            // Mengundi koordinat di dalam persegi yang diberikan.
            float x = r.x + rnd.nextFloat() * r.width, y = r.y + rnd.nextFloat() * r.height;
            if (!w.isBlocked(x, y, rad)) return new float[]{x, y};
        }
        return new float[]{r.x + r.width / 2f, r.y + r.height / 2f};
    }

    // ------------------------------------------------------------------ input

    /**
     * Klik mouse: memilih target (hewan terjebak, Destroyer, atau api) di sekitar titik klik,
     * lalu memberi perintah kepada Eco Warrior terdekat yang masih bisa bertugas.
     */
    public void click(float mx, float my) {
        // Mengabaikan klik saat permainan dijeda atau berakhir.
        if (w.paused || w.gameOver) return;
        // Menyimpan target terbaik yang ditemukan.
        Entity best = null;
        // Jarak target terbaik dimulai dari nilai sangat besar.
        float bd = 1e9f;
        // Hewan yang terjebak diprioritaskan dengan radius klik kecil.
        for (Animal a : w.animals) {
            // Hanya hewan terjebak yang menjadi prioritas klik.
            if (a.state != Animal.State.TRAPPED) continue;
            // Mengukur jarak klik ke hewan dengan offset visual.
            float d = a.dist(mx, my + 8);
            if (d < 34 && d < bd) { bd = d; best = a; }
        }
        for (Destroyer d0 : w.destroyers) {
            // Melewati Destroyer yang lumpuh atau sudah hilang.
            if (d0.state == Destroyer.State.DOWN || d0.removed) continue;
            // Mengukur jarak klik ke tubuh Destroyer.
            float d = d0.dist(mx, my + 16);
            if (d < 34 && d < bd) { bd = d; best = d0; }
        }
        for (Fire f : w.fires) {
            // Melewati api yang sudah tidak ada.
            if (f.removed) continue;
            // Mengukur jarak klik ke titik api.
            float d = f.dist(mx, my + 12);
            if (d < 36 && d < bd) { bd = d; best = f; }
        }
        if (best == null) {
            // Umpan balik klik kosong.
            // Menampilkan cincin putih sebagai tanda klik kosong.
            addParticle(Particle.RING, mx, my, 0, 0, 0, 0.35f, 6, 0xffffff);
            // Tidak ada target sehingga perintah dihentikan.
            return;
        }

        // Pilih Eco Warrior terdekat dengan prioritas:
        // 1) sedang menganggur, 2) tidak menjalankan perintah manual/menyelamatkan hewan,
        // 3) tidak sedang menyelamatkan hewan, 4) siapa saja yang masih hidup.
        // Menyiapkan penampung Eco Warrior terpilih.
        EcoWarrior chosen = null;
        // Jarak terdekat sementara dibuat sangat jauh.
        float cd = 1e9f;
        for (int pass = 0; pass < 4 && chosen == null; pass++) {
            for (EcoWarrior e : w.warriors) {
                // Mengabaikan prajurit yang gugur atau sudah hilang.
                if (e.removed || e.state == EcoWarrior.State.DEAD || e.hp <= 0) continue;
                // Prioritas pertama adalah prajurit yang sedang menganggur.
                if (pass == 0 && (e.target != null || e.state == EcoWarrior.State.RETURNING)) continue;
                // Prioritas kedua adalah prajurit tanpa perintah manual atau penyelamatan.
                if (pass == 1 && (e.manualOrder || e.state == EcoWarrior.State.RESCUING)) continue;
                // Prioritas ketiga adalah prajurit yang tidak sedang menyelamatkan hewan.
                if (pass == 2 && e.state == EcoWarrior.State.RESCUING) continue;
                // Mengukur jarak prajurit ke target.
                float d = e.dist(best);
                if (d < cd) { cd = d; chosen = e; }
            }
        }
        if (chosen == null) {
            // Memberi tahu pemain bahwa tidak ada prajurit tersedia.
            text("Tidak ada Eco Warrior!", mx, my - 10, 0xff6a5a);
            // Menghentikan pemrosesan perintah.
            return;
        }
        // Melepaskan tugas lama sebelum memberi perintah baru.
        releaseTarget(chosen);
        // Menetapkan target yang dipilih pemain.
        chosen.target = best;
        // Menandai bahwa perintah berasal dari klik manual.
        chosen.manualOrder = true;
        // Mengubah status prajurit menjadi bergerak.
        chosen.state = EcoWarrior.State.MOVING;
        // Cincin kuning menandai perintah diterima.
        // Menandai target dengan cincin kuning.
        addParticle(Particle.RING, best.x, best.y - 4, 0, 0, 0, 0.5f, 10, 0xffe14d);
        // Memutar suara konfirmasi klik.
        snd.play(Sfx.CLICK);
    }

    // ------------------------------------------------------------------ Eco Warrior

    /**
     * Memperbarui satu Eco Warrior: damage panas api, pemulihan di bunker,
     * pemilihan target otomatis, pergerakan, penyemprotan, dan penyelamatan.
     */
    private void updateWarrior(EcoWarrior e, float dt) {
        // Memajukan waktu animasi prajurit.
        e.animTime += dt;
        // Memudarkan kilatan saat prajurit terkena serangan.
        e.hurtFlash = Math.max(0, e.hurtFlash - dt);
        // Menyusutkan durasi animasi semprotan.
        e.sprayAnim = Math.max(0, e.sprayAnim - dt);
        // Menyesuaikan bar HP yang ditampilkan.
        approachShown(e, dt);
        if (e.state == EcoWarrior.State.DEAD) {
            // Mengurangi sisa waktu animasi kematian.
            e.deadTimer -= dt;
            // Menghapus prajurit setelah animasi gugur selesai.
            if (e.deadTimer <= 0) e.removed = true;
            // Keluar karena prajurit sudah tidak aktif.
            return;
        }
        // Mengurangi waktu tunggu sebelum serangan berikutnya.
        e.cooldown -= dt;
        // Berdiri terlalu dekat api: HP berkurang 7 per detik.
        for (int i = 0; i < w.fires.size(); i++) {
            // Mengambil satu api untuk diperiksa jaraknya.
            Fire f = w.fires.get(i);
            // Memberi damage panas bila prajurit berdiri terlalu dekat.
            if (!f.removed && e.dist(f.x, f.y) < 24) e.damage(7f * dt);
        }
        if (e.hp <= 0) { killWarrior(e); return; }
        // Di sekitar bunker: HP pulih 9 per detik.
        if (e.dist(GameWorld.ECO_HOME_X, GameWorld.ECO_HOME_Y) < GameWorld.ECO_HOME_R) {
            // Memulihkan HP secara bertahap di dalam bunker.
            e.hp = Math.min(e.maxHp, e.hp + 9f * dt);
        }
        // Melepas target yang sudah tidak valid.
        if (e.target != null && !validTarget(e)) releaseTarget(e);
        // Bela diri otomatis hanya bila Destroyer sudah dekat dan HP masih di atas 30%.
        if (e.target == null && e.state != EcoWarrior.State.RETURNING && e.hp > e.maxHp * 0.3f) {
            // Mencari Destroyer terdekat dalam radius pertahanan.
            Destroyer near = nearestDestroyer(e, 125f);
            if (near != null) {
                // Menjadikan Destroyer itu target bela diri.
                e.target = near;
                // Menandai bahwa ini bukan perintah manual.
                e.manualOrder = false;
            }
        }
        // Menghitung kecepatan jalan dengan kemungkinan buff.
        float moveSpeed = EW_SPEED * (w.hasBuff(ShopBuff.SPEED_BOOST) ? 1.25f : 1f);
        if (e.target == null) {
            // Pulih 90%: kembali siaga. Di bawah 45%: pulang ke bunker.
            // Kembali siaga setelah HP pulih hingga 90 persen.
            if (e.state == EcoWarrior.State.RETURNING && e.hp >= e.maxHp * 0.9f) e.state = EcoWarrior.State.IDLE;
            // Pulang ke bunker bila HP turun di bawah 45 persen.
            if (e.hp < e.maxHp * 0.45f) e.state = EcoWarrior.State.RETURNING;
            if (e.state == EcoWarrior.State.RETURNING) {
                if (e.dist(GameWorld.ECO_HOME_X - 10, GameWorld.ECO_HOME_Y) > 45) {
                    // Melangkah menuju titik pemulihan di bunker.
                    step(e, GameWorld.ECO_HOME_X - 10, GameWorld.ECO_HOME_Y, moveSpeed, dt);
                }
            } else {
                // Berdiri siaga bila tidak perlu pulang.
                e.state = EcoWarrior.State.IDLE;
            }
            // Mengakhiri pembaruan karena tidak ada target.
            return;
        }

        // Menyimpan target aktif untuk diproses.
        Entity t = e.target;
        // Menghitung jarak ke target.
        float d = e.dist(t);
        if (t instanceof Animal) {
            // Menyelamatkan hewan membutuhkan waktu sekitar 2,2 detik setelah tiba.
            // Mengubah target menjadi objek hewan.
            Animal a = (Animal) t;
            if (d > 24) {
                if (a.state == Animal.State.BEING_RESCUED && a.rescuer == e) { a.state = Animal.State.TRAPPED; a.rescuer = null; }
                // Bergerak menuju hewan yang akan diselamatkan.
                e.state = EcoWarrior.State.MOVING;
                // Mengulang progres penyelamatan dari awal.
                e.rescueProgress = 0;
                // Melangkah mendekati hewan.
                step(e, a.x, a.y, moveSpeed, dt);
            } else {
                if (a.state == Animal.State.TRAPPED) { a.state = Animal.State.BEING_RESCUED; a.rescuer = e; }
                // Mengunci status prajurit sebagai penyelamat.
                e.state = EcoWarrior.State.RESCUING;
                // Menghadap ke arah hewan.
                e.facing = a.x >= e.x ? 1 : -1;
                // Menambah progres penyelamatan seiring waktu.
                e.rescueProgress += dt / 2.2f;
                // Menuntaskan penyelamatan saat progres penuh.
                if (e.rescueProgress >= 1f) completeRescue(e, a);
            }
        } else {
            // Api memiliki jangkauan semprot lebih pendek daripada Destroyer.
            // Memilih jangkauan sesuai jenis target.
            float range = (t instanceof Fire) ? RANGE_FIRE : RANGE_DESTROYER;
            if (d > range - 12f) {
                // Bela diri otomatis tidak mengejar Destroyer keluar jangkauan.
                if (!e.manualOrder && t instanceof Destroyer) {
                    // Melepas target agar prajurit tidak mengejar terlalu jauh.
                    releaseTarget(e);
                    // Menghentikan proses pengejaran.
                    return;
                }
                // Bergerak mendekati target.
                e.state = EcoWarrior.State.MOVING;
                // Melangkah menuju posisi target.
                step(e, t.x, t.y, moveSpeed, dt);
            } else {
                // Bersiap menyemprot target.
                e.state = EcoWarrior.State.SPRAYING;
                // Menghadap ke arah target.
                e.facing = t.x >= e.x ? 1 : -1;
                // Menembak bila waktu tunggu sudah habis.
                if (e.cooldown <= 0) shoot(e, t);
            }
        }
    }

    /** True bila target Eco Warrior masih dapat ditangani. */
    private boolean validTarget(EcoWarrior e) {
        // Mengambil target yang sedang dipegang.
        Entity t = e.target;
        // Target kosong atau sudah hilang dianggap tidak valid.
        if (t == null || t.removed) return false;
        // Destroyer lumpuh tidak perlu ditangani lagi.
        if (t instanceof Destroyer) return ((Destroyer) t).state != Destroyer.State.DOWN;
        // Api yang sudah padam tidak lagi menjadi target.
        if (t instanceof Fire) return ((Fire) t).hp > 0;
        if (t instanceof Animal) {
            // Mengubah target menjadi objek hewan.
            Animal a = (Animal) t;
            // Hewan valid bila terjebak atau sedang diselamatkan prajurit ini.
            return a.state == Animal.State.TRAPPED || (a.state == Animal.State.BEING_RESCUED && a.rescuer == e);
        }
        // Jenis target lain dianggap tidak valid.
        return false;
    }

    /** Melepas target aktif dan mengembalikan Eco Warrior ke status siaga. */
    private void releaseTarget(EcoWarrior e) {
        if (e.target instanceof Animal) {
            // Mengambil hewan yang tengah diselamatkan.
            Animal a = (Animal) e.target;
            if (a.rescuer == e && a.state == Animal.State.BEING_RESCUED) {
                // Mengembalikan hewan ke status terjebak.
                a.state = Animal.State.TRAPPED;
                // Melepas ikatan penyelamat pada hewan.
                a.rescuer = null;
            }
        }
        // Menghapus target aktif.
        e.target = null;
        // Mencabut status perintah manual.
        e.manualOrder = false;
        // Mengosongkan progres penyelamatan.
        e.rescueProgress = 0;
        // Mengembalikan prajurit hidup ke status siaga.
        if (e.state != EcoWarrior.State.DEAD) e.state = EcoWarrior.State.IDLE;
    }

    /** Menandai Eco Warrior gugur; objeknya masih tampil beberapa saat sebelum hilang. */
    private void killWarrior(EcoWarrior e) {
        // Melepaskan target yang mungkin masih dipegang.
        releaseTarget(e);
        // Menandai prajurit sebagai gugur.
        e.state = EcoWarrior.State.DEAD;
        // Memberi waktu tampil sebelum jasad menghilang.
        e.deadTimer = 2.4f;
        // Menampilkan ledakan partikel keperakan.
        burst(e.x, e.y - 14, 0xdddddd, 12, 90f);
        // Memberi pesan bahwa prajurit telah gugur.
        text("Eco Warrior gugur!", e.x, e.y - 40, 0xff6a5a);
        // Memutar suara prajurit tumbang.
        snd.play(Sfx.EW_DOWN);
    }

    /** Menyelesaikan penyelamatan: hewan pulih, skor bertambah, dan tiap 3 hewan memberi cadangan. */
    private void completeRescue(EcoWarrior e, Animal a) {
        // Mengubah hewan ke status pemulihan.
        a.state = Animal.State.RECOVERING;
        // Mengatur lama hewan dalam status pemulihan.
        a.stateTimer = 1.7f;
        // Melepas penyelamat dari hewan.
        a.rescuer = null;
        // Mengosongkan target prajurit.
        e.target = null;
        // Mencabut status perintah manual.
        e.manualOrder = false;
        // Mereset progres penyelamatan.
        e.rescueProgress = 0;
        // Mengembalikan prajurit ke status siaga.
        e.state = EcoWarrior.State.IDLE;
        // Menaikkan jumlah hewan yang berhasil diselamatkan.
        w.sAnimal++;
        // Mencatat jenis hewan untuk koleksi pemain.
        w.rescuedTypes.add(a.type);
        // Menambahkan skor penyelamatan hewan.
        w.sScore += SCORE_ANIMAL;
        // Menampilkan teks skor di atas hewan.
        text("+" + SCORE_ANIMAL + " " + a.type.label + " selamat!", a.x, a.y - 44, 0x7dff8a);
        for (int i = 0; i < 6; i++) {
            // Menaburkan beberapa partikel hati.
            addParticle(Particle.HEART, a.x - 14 + rnd.nextFloat() * 28, a.y - 20,
                    // Memberi arah dan kecepatan acak pada tiap hati.
                    (rnd.nextFloat() - 0.5f) * 20, -35 - rnd.nextFloat() * 20, 0, 1.4f, 7, 0xff5c8a);
        }
        // Memutar suara keberhasilan penyelamatan.
        snd.play(Sfx.RESCUE);
        if (w.sAnimal % 3 == 0) {
            // Menambah satu cadangan Eco Warrior.
            w.reserves++;
            // Memberi tahu pemain tentang bala bantuan.
            text("Bala bantuan +1 Eco Warrior!", GameWorld.E_BUNKER.x + 30, GameWorld.E_BUNKER.y - 10, 0x9be15d);
        }
    }

    /** Menembakkan air ke target; kekuatan bertambah dari rank dan buff. */
    private void shoot(EcoWarrior e, Entity t) {
        // Membuat proyektil baru.
        Projectile p = new Projectile();
        // Menandai proyektil sebagai semburan air.
        p.water = true;
        // Menempatkan proyektil di depan tangan prajurit.
        p.x = e.x + e.facing * 13;
        // Mengangkat posisi proyektil setinggi dada.
        p.y = e.y - 24;
        // Mengunci target yang akan dibidik.
        p.target = t;
        // Memakai kecepatan proyektil air.
        p.speed = WATER_SPEED;
        // Menghitung damage dasar air.
        p.damage = DAMAGE_WATER + w.rank.dmgBonus
                // Menambah damage dari efek Bintang 3.
                + (w.star3BuffActive ? 3f : 0f)
                // Menambah damage dari buff Kekuatan Air.
                + (w.hasBuff(ShopBuff.WATER_POWER) ? 5f : 0f);
        // Memasukkan proyektil ke daftar dunia.
        w.projectiles.add(p);
        // Memberi jeda sebelum tembakan berikutnya.
        e.cooldown = 0.45f;
        // Memainkan animasi semprotan singkat.
        e.sprayAnim = 0.2f;
        // Memutar suara semburan air.
        snd.play(Sfx.SPRAY);
    }

    /** Destroyer aktif terdekat dalam jangkauan, atau null bila tidak ada. */
    private Destroyer nearestDestroyer(Mobile from, float range) {
        // Menyimpan kandidat terbaik sementara.
        Destroyer best = null;
        // Batas jarak awal adalah jangkauan yang diminta.
        float bd = range;
        for (Destroyer d : w.destroyers) {
            // Melewati Destroyer yang hilang atau lumpuh.
            if (d.removed || d.state == Destroyer.State.DOWN) continue;
            // Mengukur jarak dari sumber pencarian.
            float dd = from.dist(d);
            if (dd < bd) { bd = dd; best = d; }
        }
        // Mengembalikan Destroyer terdekat atau null.
        return best;
    }

    // ------------------------------------------------------------------ Destroyer

    /**
     * Memperbarui satu Destroyer: melempar botol api, memilih pohon,
     * berjalan menuju pohon, lalu menyulutnya hingga api menyala.
     */
    private void updateDestroyer(Destroyer d, float dt) {
        // Memajukan waktu animasi Destroyer.
        d.animTime += dt;
        // Memudarkan kilatan saat terkena serangan.
        d.hurtFlash = Math.max(0, d.hurtFlash - dt);
        // Menyusutkan durasi animasi melempar.
        d.throwAnim = Math.max(0, d.throwAnim - dt);
        // Memperbarui bar HP yang tampil.
        approachShown(d, dt);
        if (d.state == Destroyer.State.DOWN) {
            // Mengurangi sisa waktu lumpuh.
            d.downTimer -= dt;
            // Menghapus Destroyer setelah animasi lumpuh selesai.
            if (d.downTimer <= 0) d.removed = true;
            // Keluar karena Destroyer sudah tidak aktif.
            return;
        }
        if (d.hp <= 0) { defeat(d); return; }

        // Lempar botol api ke Eco Warrior terdekat dalam jangkauan.
        // Mengurangi waktu tunggu lemparan botol.
        d.throwCd -= dt;
        if (d.throwCd <= 0) {
            // Menyiapkan calon korban lemparan.
            EcoWarrior victim = null;
            // Jarak korban dibatasi jangkauan lempar.
            float bd = BOTTLE_RANGE;
            for (EcoWarrior e : w.warriors) {
                // Melewati prajurit yang gugur atau sudah hilang.
                if (e.removed || e.state == EcoWarrior.State.DEAD || e.hp <= 0) continue;
                // Mengukur jarak Destroyer ke prajurit.
                float dd = d.dist(e);
                if (dd < bd) { bd = dd; victim = e; }
            }
            if (victim != null) {
                // Membuat proyektil botol baru.
                Projectile p = new Projectile();
                // Menandai proyektil sebagai botol api.
                p.water = false;
                // Melempar dari posisi Destroyer.
                p.x = d.x;
                // Mengangkat titik lempar setinggi tangan.
                p.y = d.y - 22;
                // Botol menuju posisi korban saat dilempar, sehingga masih bisa dihindari.
                // Mengarahkan botol ke posisi korban saat ini.
                p.tx = victim.x;
                // Membidik bagian tubuh korban.
                p.ty = victim.y - 14;
                // Memakai kecepatan botol yang lebih lambat.
                p.speed = BOTTLE_SPEED;
                // Damage botol bertambah sedikit tiap wave.
                p.damage = DAMAGE_BOTTLE + Math.min(8f, (w.wave - 1) * 1.5f);
                // Memasukkan botol ke daftar proyektil.
                w.projectiles.add(p);
                // Menghadap ke arah korban.
                d.facing = victim.x >= d.x ? 1 : -1;
                // Memainkan animasi melempar.
                d.throwAnim = 0.4f;
                // Menjadwalkan lemparan berikutnya dengan jeda acak.
                d.throwCd = Math.max(1.5f, 2.8f - (w.wave - 1) * 0.25f) + rnd.nextFloat() * 1.0f;
                // Memutar suara lemparan botol.
                snd.play(Sfx.THROW);
            } else {
                // Mencoba melempar lagi setengah detik kemudian.
                d.throwCd = 0.5f;
            }
        }

        // Sedang menyulut: tunggu hingga progres penuh, lalu nyalakan api pada pohon.
        if (d.state == Destroyer.State.IGNITING) {
            // Durasi penyulutan memendek seiring naiknya wave.
            float igniteDuration = Math.max(1.0f, 2.0f - (w.wave - 1) * 0.18f);
            // Menambah progres penyulutan.
            d.igniteProgress += dt / igniteDuration;
            if (d.igniteProgress >= 1f) {
                // Menghitung batas api yang boleh ada.
                int maxFires = MAX_FIRES + Math.min(10, (w.wave - 1) * 2);
                if (d.targetTree != null && d.targetTree.state == Tree.HEALTHY && w.fires.size() < maxFires + 4) {
                    // Menyalakan pohon yang menjadi sasaran.
                    igniteTree(d.targetTree);
                }
                // Mengosongkan sasaran pohon.
                d.targetTree = null;
                // Kembali berjalan mencari pohon lain.
                d.state = Destroyer.State.WALKING;
                // Memberi jeda berpikir singkat sebelum bergerak.
                d.thinkTimer = Math.max(0.5f, 1.5f - (w.wave - 1) * 0.2f) + rnd.nextFloat() * 2.2f;
            }
            // Menunggu sampai penyulutan selesai.
            return;
        }
        if (d.thinkTimer > 0) { d.thinkTimer -= dt; return; }
        // Memilih pohon sehat baru bila belum punya.
        if (d.targetTree == null || d.targetTree.state != Tree.HEALTHY) d.targetTree = pickTree(d);
        // Tidak ada pohon tersedia sehingga Destroyer menunggu.
        if (d.targetTree == null) return;
        // Menyimpan pohon sasaran untuk diproses.
        Tree t = d.targetTree;
        if (d.dist(t) <= 30) {
            // Mulai menyulut karena sudah dekat pohon.
            d.state = Destroyer.State.IGNITING;
            // Mengosongkan progres penyulutan.
            d.igniteProgress = 0;
            // Menghadap ke pohon yang disulut.
            d.facing = t.x >= d.x ? 1 : -1;
        } else {
            // Kecepatan jalan bertambah seiring wave.
            float speed = D_SPEED + Math.min(34f, (w.wave - 1) * 6f);
            // Melangkah menuju pohon sasaran.
            step(d, t.x, t.y, speed, dt);
        }
    }

    /** Memilih pohon sehat; 70% kemungkinan di sisi sungai yang sama agar tidak selalu menyeberang. */
    private Tree pickTree(Destroyer d) {
        // Mengambil daftar seluruh pohon.
        List<Tree> ts = w.trees;
        // Tiga puluh persen peluang memilih dari sisi mana pun.
        boolean anySide = rnd.nextFloat() < 0.3f;
        // Mencatat sisi sungai tempat Destroyer berada.
        int mySide = GameWorld.side(d.x, d.y);
        for (int tries = 0; tries < 40; tries++) {
            // Memilih satu pohon secara acak.
            Tree t = ts.get(rnd.nextInt(ts.size()));
            // Melewati pohon yang tidak sehat.
            if (t.state != Tree.HEALTHY) continue;
            // Sebagian besar percobaan dibatasi ke sisi sungai yang sama.
            if (!anySide && tries < 25 && GameWorld.side(t.x, t.y) != mySide) continue;
            // Mengembalikan pohon yang memenuhi syarat.
            return t;
        }
        // Tidak ada pohon sehat yang ditemukan.
        return null;
    }

    /** Melumpuhkan Destroyer, menambah skor 50, dan menampilkan efek bintang. */
    private void defeat(Destroyer d) {
        // Menandai Destroyer dalam keadaan lumpuh.
        d.state = Destroyer.State.DOWN;
        // Mengatur lama tampilan animasi lumpuh.
        d.downTimer = 2.6f;
        // Membatalkan sasaran pohon yang lama.
        d.targetTree = null;
        // Menaikkan jumlah Destroyer yang dilumpuhkan.
        w.sDestroyer++;
        // Menambahkan skor atas pelumpuhan.
        w.sScore += SCORE_DESTROYER;
        // Menampilkan teks perolehan skor.
        text("+" + SCORE_DESTROYER + " Pelaku dilumpuhkan!", d.x, d.y - 44, 0xffd23f);
        for (int i = 0; i < 4; i++) {
            // Memancarkan partikel bintang di sekitar Destroyer.
            addParticle(Particle.STAR, d.x - 12 + i * 8, d.y - 34, 0, -10, 0, 1.6f, 6, 0xffe14d);
        }
        // Memutar suara Destroyer tumbang.
        snd.play(Sfx.DESTROYER_DOWN);
    }

    // ------------------------------------------------------------------ Api

    /** Menyalakan api pada pohon sehat dan memutar suara penyulutan. */
    private void igniteTree(Tree t) {
        // Mengubah pohon menjadi terbakar.
        t.state = Tree.BURNING;
        // Membuat objek api untuk pohon tersebut.
        Fire f = new Fire(t);
        // Menautkan api ke pohonnya.
        t.fire = f;
        // Mendaftarkan api ke dunia.
        w.fires.add(f);
        // Menampilkan percikan api saat penyulutan.
        burst(t.x, t.y - 10, 0xff8a1e, 10, 80f);
        // Memutar suara api tersulut.
        snd.play(Sfx.IGNITE);
    }

    /** Memperbarui api: umur, penyebaran, pemulihan HP, dan efek asap/bara. */
    private void updateFire(Fire f, float dt) {
        // Mengabaikan api yang sudah padam.
        if (f.removed) return;
        // Menambah umur api.
        f.age += dt;
        // Buff Pelindung Hutan memperlambat waktu pembakaran menjadi 60%.
        // Menambah waktu bakar, diperlambat oleh buff pelindung hutan.
        f.burnTimer += dt * (w.hasBuff(ShopBuff.FOREST_SHIELD) ? 0.6f : 1f);
        // Memudarkan kilatan saat api terkena air.
        f.hitFlash = Math.max(0, f.hitFlash - dt);
        // Api pulih 1,5 HP per detik bila tidak terus disiram.
        // Memulihkan HP api secara perlahan.
        f.hp = Math.min(f.maxHp, f.hp + 1.5f * dt);
        // Terbakar 28 detik tanpa dipadamkan: pohon hangus.
        if (f.burnTimer >= 28f) { burnTree(f); return; }
        // Mengurangi waktu menuju penyebaran berikutnya.
        f.spreadTimer -= dt;
        if (f.spreadTimer <= 0) {
            // Menjadwalkan penyebaran berikutnya secara acak.
            f.spreadTimer = Math.max(3.4f, 6.5f - (w.wave - 1) * 0.6f) + rnd.nextFloat() * 2.5f;
            // Menghitung batas jumlah api pada wave ini.
            int maxFires = MAX_FIRES + Math.min(10, (w.wave - 1) * 2);
            if (w.fires.size() < maxFires && rnd.nextFloat() < 0.75f) {
                // Menyiapkan kandidat pohon terdekat.
                Tree best = null;
                // Radius penyebaran dibatasi 125 piksel.
                float bd = 125f;
                for (Tree t : w.trees) {
                    // Melewati pohon yang sudah tidak sehat.
                    if (t.state != Tree.HEALTHY) continue;
                    // Mengukur jarak api ke pohon.
                    float d = f.dist(t);
                    if (d < bd) { bd = d; best = t; }
                }
                // Menyalakan pohon terdekat bila ada.
                if (best != null) igniteTree(best);
            }
        }
        if (rnd.nextFloat() < dt * 5f) {
            // Kadang memunculkan kepulan asap.
            addParticle(Particle.SMOKE, f.x + (rnd.nextFloat() - 0.5f) * 12, f.y - 30 - rnd.nextFloat() * 20,
                    // Memberi arah naik dan kecepatan acak pada asap.
                    (rnd.nextFloat() - 0.3f) * 14, -22, 0, 2.2f, 10, 0x4a4a4a);
        }
        if (rnd.nextFloat() < dt * 4f) {
            // Kadang memunculkan bara api.
            addParticle(Particle.SQUARE, f.x + (rnd.nextFloat() - 0.5f) * 14, f.y - 20,
                    // Memberi gerak acak pada bara yang melayang.
                    (rnd.nextFloat() - 0.5f) * 30, -50 - rnd.nextFloat() * 30, 0, 0.9f, 3, 0xffa030);
        }
    }

    /** Menghanguskan pohon dan mengurangi kesehatan hutan (2,1% atau 3,5% dengan buff). */
    private void burnTree(Fire f) {
        // Menandai api sudah tidak ada.
        f.removed = true;
        // Mengambil pohon yang terbakar.
        Tree t = f.tree;
        // Mengubah pohon menjadi hangus.
        t.state = Tree.BURNT;
        // Memutus tautan api dari pohon.
        t.fire = null;
        // Menentukan besar kehilangan hutan sesuai buff.
        float loss = w.hasBuff(ShopBuff.FOREST_SHIELD) ? 2.1f : 3.5f;
        // Mengurangi kesehatan hutan tanpa turun di bawah nol.
        w.forest = Math.max(0, w.forest - loss);
        // Menampilkan kepulan asap gelap.
        burst(t.x, t.y - 24, 0x333333, 14, 70f);
        // Memberi informasi persentase hutan yang hilang.
        text(String.format(java.util.Locale.US, "Pohon hangus  -%.1f%% hutan", loss), t.x, t.y - 60, 0xff8a5a);
        // Memutar alarm tanda kerusakan hutan.
        snd.play(Sfx.ALERT);
    }

    /** Memadamkan api, menyelamatkan pohon, dan menambah skor 10. */
    private void extinguish(Fire f) {
        // Menghapus api dari dunia.
        f.removed = true;
        // Mengambil pohon yang berhasil diselamatkan.
        Tree t = f.tree;
        // Mengembalikan pohon ke keadaan sehat.
        t.state = Tree.HEALTHY;
        // Menandai pohon pernah terbakar.
        t.scorched = true;
        // Melepas tautan api dari pohon.
        t.fire = null;
        // Menaikkan jumlah api yang berhasil dipadamkan.
        w.sFire++;
        // Menambahkan skor pemadaman.
        w.sScore += SCORE_FIRE;
        // Menampilkan angka skor di lokasi api.
        text("+" + SCORE_FIRE, f.x, f.y - 40, 0x6fd5ff);
        for (int i = 0; i < 10; i++) {
            // Menyemburkan asap putih sebagai sisa pemadaman.
            addParticle(Particle.SMOKE, f.x + (rnd.nextFloat() - 0.5f) * 16, f.y - 16,
                    // Memberi sebaran acak pada asap.
                    (rnd.nextFloat() - 0.5f) * 20, -30 - rnd.nextFloat() * 20, 0, 1.4f, 9, 0xe8eef2);
        }
        // Memutar suara api padam.
        snd.play(Sfx.FIRE_OUT);
    }

    /** Jarak ke api terdekat yang masih menyala; nilai sangat besar bila tidak ada api. */
    private float nearestFireDist(float x, float y) {
        // Jarak awal dibuat sangat besar.
        float bd = 1e9f;
        for (Fire f : w.fires) {
            // Memperbarui jarak terdekat bila api masih menyala.
            if (!f.removed) bd = Math.min(bd, f.dist(x, y));
        }
        // Mengembalikan jarak ke api terdekat.
        return bd;
    }

    // ------------------------------------------------------------------ Hewan

    /**
     * Memperbarui perilaku hewan sesuai statusnya:
     * berkeliaran, terjebak asap, diselamatkan, pulih, kabur, atau mati.
     */
    private void updateAnimal(Animal a, float dt) {
        // Memajukan waktu animasi hewan.
        a.animTime += dt;
        // Menumbuhkan hewan secara bertahap saat muncul.
        a.appear = Math.min(1f, a.appear + dt);
        switch (a.state) {
            case WANDER: {
                // Mengurangi waktu menjelang perubahan arah.
                a.wanderTimer -= dt;
                if (a.wanderTimer <= 0) {
                    // Mengundi jeda gerak berikutnya.
                    a.wanderTimer = 1.5f + rnd.nextFloat() * 2.5f;
                    // 30% kemungkinan berhenti sejenak.
                    if (rnd.nextFloat() < 0.3f) {
                        // Menghentikan gerak mendatar.
                        a.dirX = 0;
                        // Menghentikan gerak vertikal.
                        a.dirY = 0;
                    } else {
                        // Memilih sudut arah secara acak penuh.
                        double angle = rnd.nextDouble() * Math.PI * 2;
                        // Menentukan komponen gerak mendatar.
                        a.dirX = (float) Math.cos(angle);
                        // Gerak vertikal dibuat lebih pendek agar hewan cenderung mendatar.
                        // Memperkecil komponen vertikal agar gerak lebih mendatar.
                        a.dirY = (float) Math.sin(angle) * 0.6f;
                    }
                }
                // Hewan terbang bergerak lebih cepat daripada hewan darat.
                float speed = a.type.flying ? 32f : 22f;
                if (a.dirX != 0 || a.dirY != 0) {
                    // Menghitung posisi mendatar berikutnya.
                    float nx = a.x + a.dirX * speed * dt;
                    // Menghitung posisi vertikal berikutnya.
                    float ny = a.y + a.dirY * speed * dt;
                    // Memeriksa apakah posisi baru masih di dalam hutan.
                    boolean inside = nx > 40 && nx < GameWorld.W - 40
                            // Memastikan hewan tetap di antara batas atas dan bawah hutan.
                            && ny > GameWorld.FOREST_TOP + 30 && ny < GameWorld.FOREST_BOTTOM;
                    // Hewan terbang boleh melewati sungai dan pohon.
                    if (inside && (a.type.flying || !w.isBlocked(nx, ny, a.radius))) {
                        // Memindahkan hewan ke posisi mendatar baru.
                        a.x = nx;
                        // Memindahkan hewan ke posisi vertikal baru.
                        a.y = ny;
                        // Menyesuaikan arah hadap bila gerak mendatar cukup jelas.
                        if (Math.abs(a.dirX) > 0.2f) a.facing = a.dirX > 0 ? 1 : -1;
                    } else {
                        // Membalik arah mendatar saat menabrak batas.
                        a.dirX = -a.dirX;
                        // Membalik arah vertikal saat menabrak batas.
                        a.dirY = -a.dirY;
                    }
                }
                // Api dalam radius 90 px membuat hewan terjebak.
                if (nearestFireDist(a.x, a.y) < 90f) {
                    // Mengubah hewan menjadi terjebak.
                    a.state = Animal.State.TRAPPED;
                    // Meminta pertolongan lewat teks melayang.
                    text("Tolong!", a.x, a.y - 40, 0xff6a5a);
                    // Memutar alarm tanda hewan terjebak.
                    snd.play(Sfx.ALERT);
                }
                // Selesai memproses status berkeliaran.
                break;
            }
            case TRAPPED: {
                // Asap menumpuk selama api masih dekat; hewan selamat dalam sekitar 26 detik.
                // Menambah kepulan asap selama api masih dekat.
                if (nearestFireDist(a.x, a.y) < 110f) a.smoke += dt / 26f;
                // Mengurangi asap bila api sudah menjauh.
                else a.smoke -= dt / 6f;
                if (a.smoke <= 0) {
                    // Menghapus sisa asap.
                    a.smoke = 0;
                    // Mengembalikan hewan ke status berkeliaran.
                    a.state = Animal.State.WANDER;
                    // Memberi jeda sebelum bergerak lagi.
                    a.wanderTimer = 1f;
                } else if (a.smoke >= 1f) {
                    // Hewan dinyatakan mati karena asap.
                    a.state = Animal.State.DEAD;
                    // Mengatur lama tampilan hewan mati.
                    a.stateTimer = 2.2f;
                    // Mencatat hewan yang tidak tertolong.
                    w.sAnimalLost++;
                    // Mengurangi kesehatan hutan karena kehilangan hewan.
                    w.forest = Math.max(0, w.forest - 6f);
                    // Memberi kabar kerugian hutan.
                    text("Hewan tidak selamat  -6% hutan", a.x, a.y - 44, 0xff6a5a);
                    // Memutar suara duka.
                    snd.play(Sfx.EW_DOWN);
                }
                // Selesai memproses status terjebak.
                break;
            }
            case BEING_RESCUED: {
                // Bila penyelamat gugur/berganti tugas, hewan kembali terjebak.
                // Mengambil prajurit yang menyelamatkan hewan.
                EcoWarrior rescuer = a.rescuer;
                if (rescuer == null || rescuer.removed || rescuer.state == EcoWarrior.State.DEAD || rescuer.target != a) {
                    // Mengembalikan hewan ke status terjebak.
                    a.state = Animal.State.TRAPPED;
                    // Melepas penyelamat yang tidak lagi bertugas.
                    a.rescuer = null;
                }
                // Selesai memproses status diselamatkan.
                break;
            }
            case RECOVERING: {
                // Mengurangi sisa waktu pemulihan.
                a.stateTimer -= dt;
                if (a.stateTimer <= 0) {
                    // Mengubah hewan menjadi kabur setelah pulih.
                    a.state = Animal.State.FLEEING;
                    // Kabur ke tepi peta pada sisi sungai yang sama, tanpa menyeberang.
                    // Menentukan arah kabur sesuai sisi sungai.
                    a.dirX = GameWorld.side(a.x, a.y);
                    // Tidak ada gerak vertikal saat kabur.
                    a.dirY = 0;
                    // Menghadap ke arah kabur.
                    a.facing = (int) a.dirX;
                }
                // Selesai memproses status pemulihan.
                break;
            }
            case FLEEING: {
                // Menggeser hewan secara mendatar.
                a.x += a.dirX * 85f * dt;
                // Menggeser hewan secara vertikal.
                a.y += a.dirY * 85f * dt;
                // Menghapus hewan yang sudah keluar peta.
                if (a.x < -40 || a.x > GameWorld.W + 40 || a.y < -40) a.removed = true;
                // Selesai memproses status kabur.
                break;
            }
            case DEAD: {
                // Mengurangi sisa waktu tampilan hewan mati.
                a.stateTimer -= dt;
                // Menghapus hewan setelah waktunya habis.
                if (a.stateTimer <= 0) a.removed = true;
                // Selesai memproses status mati.
                break;
            }
        }
    }

    // ------------------------------------------------------------------ Proyektil

    /** Menggerakkan proyektil menuju target dan memproses tumbukan saat tiba. */
    private void updateProjectile(Projectile p, float dt) {
        // Menyiapkan koordinat tujuan proyektil.
        float tx, ty;
        if (p.water) {
            // Air mengejar target; bila target hilang, air pecah.
            if (p.target == null || p.target.removed) {
                // Memecahkan air bila target menghilang.
                splash(p.x, p.y, 0x7fd6ff);
                // Menandai proyektil sudah selesai.
                p.removed = true;
                // Keluar tanpa memproses gerak.
                return;
            }
            // Mengunci posisi mendatar target.
            tx = p.target.x;
            // Membidik sedikit di atas pusat target.
            ty = p.target.y - (p.target instanceof Fire ? 10 : 16);
        } else {
            // Botol api menuju titik tetap.
            // Memakai titik jatuh tetap untuk botol.
            tx = p.tx;
            // Memakai ketinggian titik jatuh tetap.
            ty = p.ty;
        }
        // Menghitung selisih posisi menuju tujuan.
        float dx = tx - p.x, dy = ty - p.y;
        // Menghitung jarak lurus ke tujuan.
        float d = (float) Math.sqrt(dx * dx + dy * dy);
        // Menghitung panjang langkah untuk frame ini.
        float step = p.speed * dt;
        if (p.water) {
            if (rnd.nextFloat() < 0.7f) {
                // Menyemburkan partikel air di belakang proyektil.
                addParticle(Particle.SQUARE, p.x, p.y, (rnd.nextFloat() - 0.5f) * 20,
                        // Memberi kecepatan acak pada butiran air.
                        (rnd.nextFloat() - 0.2f) * 20, 60, 0.3f, 3, 0x9fe3ff);
            }
        } else {
            if (rnd.nextFloat() < 0.8f) {
                // Menyemburkan partikel bara dari botol.
                addParticle(Particle.SQUARE, p.x, p.y, (rnd.nextFloat() - 0.5f) * 20,
                        // Memberi sebaran acak pada bara.
                        -10, 0, 0.35f, 3, 0xff9a2a);
            }
        }
        // Toleransi 4 px agar proyektil tidak melewati target berukuran kecil.
        if (d <= step + 4f) {
            // Menandai proyektil sudah mengenai sasaran.
            p.removed = true;
            // Memproses tumbukan air.
            if (p.water) hitWater(p);
            // Memproses pecahnya botol api.
            else hitBottle(p);
        } else {
            // Menggeser proyektil mendatar menuju tujuan.
            p.x += dx / d * step;
            // Menggeser proyektil vertikal menuju tujuan.
            p.y += dy / d * step;
        }
    }

    /** Menangani air yang mengenai api atau Destroyer. */
    private void hitWater(Projectile p) {
        // Mengambil target yang dikenai air.
        Entity t = p.target;
        // Menampilkan percikan air.
        splash(p.x, p.y, 0x7fd6ff);
        // Memutar suara tumbukan.
        snd.play(Sfx.HIT);
        if (t instanceof Fire) {
            // Mengubah target menjadi objek api.
            Fire f = (Fire) t;
            // Mengurangi HP api sesuai damage air.
            f.hp -= p.damage;
            // Menyalakan kilatan pada api.
            f.hitFlash = 0.15f;
            // Memadamkan api bila HP habis.
            if (f.hp <= 0 && !f.removed) extinguish(f);
        } else if (t instanceof Destroyer) {
            // Mengubah target menjadi objek Destroyer.
            Destroyer d = (Destroyer) t;
            // Tidak perlu memproses Destroyer yang sudah lumpuh.
            if (d.state == Destroyer.State.DOWN) return;
            // Mengurangi HP Destroyer.
            d.damage(p.damage);
            // Melumpuhkan Destroyer bila HP habis.
            if (d.hp <= 0) defeat(d);
        }
    }

    /** Menangani botol api yang pecah dan melukai Eco Warrior di sekitar titik jatuh. */
    private void hitBottle(Projectile p) {
        // Menampilkan ledakan botol.
        burst(p.x, p.y, 0xff8a1e, 12, 90f);
        // Memutar suara pecahan.
        snd.play(Sfx.HIT);
        for (EcoWarrior e : w.warriors) {
            // Melewati prajurit yang sudah tidak aktif.
            if (e.removed || e.state == EcoWarrior.State.DEAD || e.hp <= 0) continue;
            if (e.dist(p.x, p.y + 14) < 28) {
                // Mengurangi HP prajurit yang terkena.
                e.damage(p.damage);
                // Menampilkan angka damage di atas prajurit.
                text("-" + (int) p.damage, e.x, e.y - 40, 0xff6a5a);
            }
        }
    }

    // ------------------------------------------------------------------ Efek

    /** Memperbarui umur dan posisi partikel serta teks melayang. */
    private void updateParticles(float dt) {
        // Iterasi mundur agar penghapusan elemen tidak menggeser indeks berikutnya.
        for (int i = w.particles.size() - 1; i >= 0; i--) {
            // Mengambil partikel pada indeks saat ini.
            Particle p = w.particles.get(i);
            // Mengurangi sisa umur partikel.
            p.life -= dt;
            if (p.life <= 0) {
                // Menghapus partikel yang sudah habis umurnya.
                w.particles.remove(i);
                // Melanjutkan ke partikel berikutnya.
                continue;
            }
            // Menerapkan gravitasi pada kecepatan vertikal.
            p.vy += p.gravity * dt;
            // Menggeser partikel secara mendatar.
            p.x += p.vx * dt;
            // Menggeser partikel secara vertikal.
            p.y += p.vy * dt;
        }
        for (int i = w.texts.size() - 1; i >= 0; i--) {
            // Mengambil teks melayang pada indeks saat ini.
            FloatText t = w.texts.get(i);
            // Mengurangi sisa umur teks.
            t.life -= dt;
            // Menaikkan posisi teks perlahan.
            t.y -= 22 * dt;
            // Menghapus teks yang sudah habis umurnya.
            if (t.life <= 0) w.texts.remove(i);
        }
    }

    /** Menurunkan bar HP yang ditampilkan secara bertahap menuju HP sebenarnya. */
    private void approachShown(Mobile m, float dt) {
        // Menurunkan bar HP secara bertahap menuju nilai sebenarnya.
        if (m.shownHp > m.hp) m.shownHp = Math.max(m.hp, m.shownHp - 55f * dt);
        // Menyamakan bar HP bila tidak sedang menurun.
        else m.shownHp = m.hp;
    }

    /** Menambah satu partikel bila batas jumlah partikel belum tercapai. */
    private void addParticle(int kind, float x, float y, float vx, float vy, float g, float life, float size, int rgb) {
        // Berhenti bila kuota partikel sudah penuh.
        if (w.particles.size() >= MAX_PARTICLES) return;
        // Membuat objek partikel baru.
        Particle p = new Particle();
        // Menyalin jenis, posisi, dan kecepatan partikel.
        p.kind = kind; p.x = x; p.y = y; p.vx = vx; p.vy = vy; p.gravity = g;
        // Menyalin umur, ukuran, dan warna partikel.
        p.life = life; p.maxLife = life; p.size = size; p.rgb = rgb;
        // Memasukkan partikel ke daftar dunia.
        w.particles.add(p);
    }

    /** Ledakan partikel ke segala arah. */
    private void burst(float x, float y, int rgb, int n, float speed) {
        for (int i = 0; i < n; i++) {
            // Memilih arah ledakan secara acak.
            double angle = rnd.nextDouble() * Math.PI * 2;
            // Mengundi kecepatan partikel.
            float s = speed * (0.3f + rnd.nextFloat() * 0.7f);
            // Memancarkan partikel ke segala arah.
            addParticle(Particle.SQUARE, x, y, (float) Math.cos(angle) * s, (float) Math.sin(angle) * s - 20,
                    // Mengatur gravitasi, umur, ukuran, dan warna partikel.
                    120, 0.6f + rnd.nextFloat() * 0.4f, 3, rgb);
        }
    }

    /** Percikan air kecil. */
    private void splash(float x, float y, int rgb) {
        for (int i = 0; i < 6; i++) {
            // Menyemburkan beberapa butir air.
            addParticle(Particle.SQUARE, x, y, (rnd.nextFloat() - 0.5f) * 80, -rnd.nextFloat() * 60, 220, 0.45f, 3, rgb);
        }
    }

    /** Menambahkan teks melayang di dunia. */
    private void text(String s, float x, float y, int rgb) {
        // Menambahkan teks melayang ke dunia.
        w.texts.add(new FloatText(s, x, y, rgb));
    }

    // ------------------------------------------------------------------ Gerak & akhir

    /**
     * Menggerakkan objek menuju titik tujuan sambil mencoba beberapa sudut belok
     * untuk menghindari pohon/batu. Mengembalikan true bila berhasil bergerak.
     */
    private boolean step(Mobile m, float tx, float ty, float speed, float dt) {
        // Menentukan titik tujuan antara lewat perutean.
        float[] goal = route(m, tx, ty);
        // Memakai koordinat mendatar hasil perutean.
        tx = goal[0];
        // Memakai koordinat vertikal hasil perutean.
        ty = goal[1];
        // Menghitung selisih posisi menuju tujuan.
        float dx = tx - m.x, dy = ty - m.y;
        // Menghitung jarak ke tujuan.
        float d = (float) Math.sqrt(dx * dx + dy * dy);
        // Berhenti bila sudah sangat dekat dengan tujuan.
        if (d < 0.5f) return false;
        // Menormalkan arah dan membatasi panjang langkah.
        float ux = dx / d, uy = dy / d, dist = Math.min(speed * dt, d);
        float[] angles = {0f, 0.6f, -0.6f, 1.2f, -1.2f, 1.9f, -1.9f};
        for (float angle : angles) {
            // Membalik sudut sesuai arah putaran objek.
            float adjusted = angle * m.avoidSign;
            // Menghitung kosinus dan sinus sudut.
            float cos = (float) Math.cos(adjusted), sin = (float) Math.sin(adjusted);
            // Memutar vektor arah sesuai sudut percobaan.
            float rx = ux * cos - uy * sin, ry = ux * sin + uy * cos;
            // Menghitung posisi baru setelah vektor diputar.
            float nx = m.x + rx * dist, ny = m.y + ry * dist;
            if (!w.isBlocked(nx, ny, m.radius)) {
                // Memindahkan objek secara mendatar.
                m.x = nx;
                // Memindahkan objek secara vertikal.
                m.y = ny;
                // Menyesuaikan arah hadap objek.
                if (Math.abs(ux) > 0.2f) m.facing = ux > 0 ? 1 : -1;
                // Melaporkan bahwa objek berhasil bergerak.
                return true;
            }
        }
        // Semua sudut terhalang: balik arah putaran agar percobaan berikutnya berbeda.
        // Membalik arah putaran untuk percobaan berikutnya.
        m.avoidSign = -m.avoidSign;
        // Melaporkan bahwa objek gagal bergerak.
        return false;
    }

    /**
     * Menentukan titik antara menuju target. Sungai hanya dapat diseberangi lewat jembatan:
     * (1) menuju ujung jembatan di sisi sendiri, (2) menyeberang, (3) baru menuju target.
     */
    private float[] route(Mobile m, float tx, float ty) {
        // Mengambil posisi jembatan sebagai titik penyeberangan.
        float bx = GameWorld.bridgeX(), by = GameWorld.BRIDGE_Y;
        // Menentukan sisi sungai objek dan target.
        int sm = GameWorld.side(m.x, m.y), st = GameWorld.side(tx, ty);
        // Memeriksa apakah objek sudah berada di jalur jembatan.
        boolean onDeckLine = Math.abs(m.y - by) < 22 && Math.abs(m.x - bx) < 84;
        if (onDeckLine) return new float[]{bx + st * 95f, by};
        if (sm != st) return new float[]{bx + sm * 78f, by};
        return new float[]{tx, ty};
    }

    /** Game over bila hutan hangus atau tidak ada Eco Warrior tersisa. */
    private void checkGameOver() {
        // Kalah bila kesehatan hutan habis.
        if (w.forest <= 0) end("Hutan telah hangus terbakar");
        // Kalah juga bila tidak ada prajurit dan cadangan.
        else if (aliveWarriors() == 0 && w.reserves <= 0) end("Seluruh Eco Warrior telah gugur");
    }

    /** Mengunci status game over dan memutar suara akhir permainan. */
    private void end(String reason) {
        // Mengunci permainan dalam status berakhir.
        w.gameOver = true;
        // Menyimpan alasan kekalahan.
        w.gameOverReason = reason;
        // Mereset hitung mundur tampilan akhir.
        w.gameOverTimer = 0;
        // Memutar suara akhir permainan.
        snd.play(Sfx.GAME_OVER);
    }
}
