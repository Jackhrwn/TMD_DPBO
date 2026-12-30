// Menetapkan paket untuk seluruh kelas tampilan permainan.
package ecowarrior.view;

// Mengambil semua kelas model yang menyusun state permainan.
import ecowarrior.model.*;

// Menyediakan komponen Swing seperti panel dan utilitas antarmuka.
import javax.swing.*;
// Menyediakan kelas grafis dan tata letak dari toolkit AWT.
import java.awt.*;
// Menangani objek aksi yang dipicu tombol keyboard.
import java.awt.event.ActionEvent;
// Memudahkan pendeteksian klik tanpa mengimplementasikan semua method mouse.
import java.awt.event.MouseAdapter;
// Membawa informasi tombol dan koordinat saat mouse ditekan.
import java.awt.event.MouseEvent;
// Menyediakan koleksi dinamis untuk menampung objek gambar.
import java.util.ArrayList;
// Menyediakan tipe antarmuka daftar untuk parameter dan variabel.
import java.util.List;

// Menggunakan skala piksel bersama agar ukuran sprite konsisten.
import static ecowarrior.view.Pix.S;
// Menggunakan pembulatan grid agar gambar tetap tajam.
import static ecowarrior.view.Pix.snap;

/**
 * Tampilan permainan (modul View): hanya menggambar state {@link GameWorld} dan meneruskan input
 * ke presenter. Seluruh gambar objek diurutkan berdasarkan koordinat y agar tampak saling menutupi
 * secara alami (depth sorting).
 */
public class GameView extends JPanel implements IGameView {
    /** Dunia yang sedang ditampilkan; null sebelum presenter memanggil {@link #bind}. */
    // Menyimpan referensi dunia yang sedang ditampilkan.
    private GameWorld w;

    /** Penerima aksi pengguna (klik, spasi, jeda, mute, volume). */
    // Menerima aksi pengguna dari panel permainan.
    private Listener listener;

    /** Waktu mulai panel, dipakai sebagai sumber animasi berbasis detik. */
    // Mencatat waktu mulai untuk animasi berbasis detik.
    private final long t0 = System.nanoTime();

    /** Pesan singkat yang tampil sementara di atas layar. */
    // Menyimpan pesan singkat yang tampil sementara.
    private String toast = "";

    /** Waktu kedaluwarsa pesan {@link #toast} dalam milidetik. */
    // Menyimpan batas waktu tampilnya pesan singkat.
    private long toastUntil;

    /**lambda gambar yang dapat ditunda agar bisa diurutkan berdasarkan y. */
    private interface Drawer { void draw(Graphics2D g); }

    /** Satu objek gambar beserta koordinat y untuk pengurutan kedalaman. */
    private static final class Item {
        // Menyimpan koordinat kedalaman objek untuk pengurutan.
        final float y;
        // Menyimpan rutin gambar yang dijalankan saat objek dirender.
        final Drawer d;
        Item(float y, Drawer d) { this.y = y; this.d = d; }
    }

    /** Menyiapkan panel, kursor, serta binding tombol SPACE/P/M/volume. */
    public GameView() {
        // Menetapkan ukuran panel agar sama dengan ukuran dunia.
        setPreferredSize(new Dimension(GameWorld.W, GameWorld.H));
        // Mengaktifkan panel sebagai penerima fokus keyboard.
        setFocusable(true);
        // Mengubah kursor menjadi crosshair untuk memilih target.
        setCursor(Cursor.getPredefinedCursor(Cursor.CROSSHAIR_CURSOR));
        addMouseListener(new MouseAdapter() {
            // Menangani klik mouse pada area permainan.
            @Override
            public void mousePressed(MouseEvent e) {
                // Mengembalikan fokus ke panel setelah pengguna mengklik.
                requestFocusInWindow();
                // Meneruskan klik kiri beserta koordinatnya kepada presenter.
                if (listener != null && SwingUtilities.isLeftMouseButton(e)) listener.onClick(e.getX(), e.getY());
            }
        });
        bindKey("SPACE", () -> { if (listener != null) listener.onSpace(); });
        bindKey("P", () -> { if (listener != null) listener.onTogglePause(); });
        bindKey("M", () -> { if (listener != null) listener.onToggleMute(); });
        bindKey("MINUS", () -> { if (listener != null) listener.onVolume(-10); });
        bindKey("EQUALS", () -> { if (listener != null) listener.onVolume(10); });
    }

    /** Mendaftarkan aksi keyboard agar tetap aktif meskipun fokus berada di komponen lain. */
    private void bindKey(String key, Runnable r) {
        // Memasang pemetaan tombol pada cakupan seluruh jendela.
        getInputMap(WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke(key), key);
        getActionMap().put(key, new AbstractAction() {
            @Override public void actionPerformed(ActionEvent e) { r.run(); }
        });
    }

    @Override public void setListener(Listener l) { listener = l; }

    @Override public void bind(GameWorld world) { w = world; }

    @Override public void refresh() { repaint(); }

    /** Menampilkan pesan singkat selama 1,5 detik. */
    public void toast(String s) {
        // Menyimpan pesan yang akan ditampilkan sementara.
        toast = s;
        // Menetapkan pesan berakhir setelah satu setengah detik.
        toastUntil = System.currentTimeMillis() + 1500;
    }

    /** Menggambar dunia; akses ke state model disinkronkan dengan lock GameWorld. */
    // Menimpa metode gambar panel untuk merender dunia.
    @Override
    protected void paintComponent(Graphics g0) {
        // Mengubah konteks grafis menjadi Graphics2D untuk menggambar.
        Graphics2D g = (Graphics2D) g0;
        // Mengaktifkan rendering tajam khas gaya pixel art.
        PixelUI.crisp(g);
        // Menyalin referensi dunia agar tetap aman selama penggambaran.
        GameWorld world = w;
        if (world == null) {
            // Mewarnai latar panel dengan warna gelap bawaan.
            g.setColor(PixelUI.DARK);
            // Menutup seluruh area panel sebelum dunia tersedia.
            g.fillRect(0, 0, getWidth(), getHeight());
            // Menghentikan penggambaran karena belum ada state permainan.
            return;
        }
        synchronized (world.lock) {
            // Melukis dunia sambil memegang lock agar state tidak berubah.
            draw(g, world);
        }
    }

    /** Urutan render lengkap: latar, objek ber-depth sort, efek atmosfer, teks, HUD, dan overlay. */
    private void draw(Graphics2D g, GameWorld world) {
        // Menghitung umur animasi dalam detik sejak panel dibuat.
        final float t = (System.nanoTime() - t0) / 1e9f;
        // Menampilkan gambar latar peta yang sudah tersimpan di cache.
        g.drawImage(Ground.image(), 0, 0, null);
        // Mencatat jumlah pohon untuk mengukur tingkat kerusakan hutan.
        int nT = world.trees.size();
        // Menghitung pohon hangus dan pohon yang masih terbakar.
        int burnt = world.count(Tree.BURNT), burning = world.count(Tree.BURNING);
        // Menghitung bobot kerusakan hutan untuk efek suasana.
        float bf = Math.min(1f, (burnt + burning * 0.5f) / Math.max(1f, nT * 0.6f));
        // Menelusuri seluruh pohon untuk menampilkan sisa-sisa kebakaran.
        for (Tree tr : world.trees)
            // Menggambar abu pada posisi pohon yang telah hangus.
            if (tr.state == Tree.BURNT) g.drawImage(Sprites.ash(), snap(tr.x) - 8 * S, snap(tr.y) - 4 * S, null);

        // Menyiapkan daftar objek yang akan diurutkan menurut kedalaman.
        List<Item> items = new ArrayList<>();
        // Memasukkan setiap pohon sebagai objek gambar berkedalaman.
        for (Tree tr : world.trees) items.add(new Item(tr.y, gg -> drawTree(gg, tr, t)));
        for (Decor d : world.decor) items.add(new Item(d.y, gg -> {
            // Menggambar dekorasi batu atau semak sesuai jenisnya.
            BufferedImageHolder.draw(gg, d);
        }));
        // Menyimpan kotak bunker kedua pihak untuk perhitungan posisi.
        final Rectangle db = GameWorld.D_BUNKER, eb = GameWorld.E_BUNKER;
        // Menambahkan bunker Destroyer ke antrean gambar.
        items.add(new Item(db.y + 140, gg -> gg.drawImage(Sprites.bunkerDestroyer(), db.x, db.y, null)));
        items.add(new Item(eb.y + 140, gg -> {
            // Menggambar sprite bunker Eco Warrior.
            gg.drawImage(Sprites.bunkerEco(), eb.x, eb.y, null);
            // Menentukan fase kedipan lampu indikator bunker.
            boolean on = ((int) (t * 3)) % 2 == 0;
            // Memilih warna lampu sesuai fase kedipan saat ini.
            gg.setColor(on ? new Color(255, 60, 40, 220) : new Color(70, 140, 255, 220));
            // Melukis lampu indikator kecil di atas bunker.
            gg.fillRect(eb.x + 41 * S, eb.y, 4 * S, 2 * S);
            // Memakai warna glow yang lebih transparan.
            gg.setColor(on ? new Color(255, 60, 40, 50) : new Color(70, 140, 255, 50));
            // Menggambar lingkaran cahaya di sekitar lampu indikator.
            gg.fillOval(eb.x + 36 * S, eb.y - 18, 60, 40);
        }));
        // Memasukkan setiap titik api ke daftar objek gambar.
        for (Fire f : world.fires) items.add(new Item(f.y, gg -> drawFire(gg, f, t)));
        // Memasukkan hewan yang masih ada ke daftar objek gambar.
        for (Animal a : world.animals) items.add(new Item(a.y, gg -> drawAnimal(gg, a, t)));
        // Memasukkan Destroyer ke daftar objek gambar.
        for (Destroyer d : world.destroyers) items.add(new Item(d.y, gg -> drawDestroyer(gg, d, t)));
        // Memasukkan Eco Warrior ke daftar objek gambar.
        for (EcoWarrior e : world.warriors) items.add(new Item(e.y, gg -> drawWarrior(gg, e, t)));
        // Mengurutkan objek dari belakang ke depan berdasarkan posisi y.
        items.sort((a, b) -> Float.compare(a.y, b.y));
        // Menggambar seluruh objek sesuai urutan kedalaman.
        for (Item it : items) it.d.draw(g);

        // Menampilkan kupu-kupu yang tersisa di hutan.
        drawButterflies(g, t, bf);
        // Menandai target aktif masing-masing Eco Warrior.
        for (EcoWarrior e : world.warriors) drawMarker(g, e, t);
        // Menggambar proyektil air maupun bom api.
        for (Projectile p : world.projectiles) drawProjectile(g, p);
        // Menampilkan partikel efek yang sedang aktif.
        for (Particle p : world.particles) drawParticle(g, p);
        // Menerapkan lapisan atmosfer sesuai kondisi kebakaran.
        drawAtmosphere(g, bf, burning, t);
        // Menampilkan teks melayang seperti skor dan notifikasi.
        for (FloatText ft : world.texts) drawFloatText(g, ft);
        // Menggambar panel HUD lengkap dengan informasi sesi.
        drawHud(g, world, t);
        if (System.currentTimeMillis() < toastUntil) {
            // Memakai font kecil untuk pesan notifikasi.
            g.setFont(PixelUI.font(14));
            // Menghitung lebar panel berdasarkan panjang pesan.
            int tw = g.getFontMetrics().stringWidth(toast) + 24;
            // Menggambar latar panel notifikasi.
            PixelUI.panel(g, GameWorld.W / 2 - tw / 2, 84, tw, 28, PixelUI.PANEL);
            // Menuliskan pesan tepat di tengah panel.
            PixelUI.textCenter(g, toast, GameWorld.W / 2, 104, PixelUI.TEXT);
        }
        if (world.paused) {
            // Memberi lapisan hitam transparan saat permainan dijeda.
            g.setColor(new Color(0, 0, 0, 150));
            // Menutupi seluruh layar dengan lapisan tersebut.
            g.fillRect(0, 0, GameWorld.W, GameWorld.H);
            // Memakai font besar untuk judul jeda.
            g.setFont(PixelUI.font(48));
            // Menampilkan tulisan JEDA di tengah layar.
            PixelUI.textCenter(g, "JEDA", GameWorld.W / 2, 300, PixelUI.GOLD);
            // Mengganti font ke ukuran kecil untuk petunjuk.
            g.setFont(PixelUI.font(16));
            // Menjelaskan tombol yang dapat digunakan saat jeda.
            PixelUI.textCenter(g, "Tekan P untuk melanjutkan  |  SPASI untuk ke menu", GameWorld.W / 2, 336, PixelUI.TEXT);
        }
        if (world.gameOver) {
            // Menghitung transparansi lapisan sesuai lama permainan berakhir.
            float a = Math.min(0.75f, world.gameOverTimer / 1.5f * 0.75f);
            // Memilih warna merah gelap untuk suasana game over.
            g.setColor(new Color(0.1f, 0.02f, 0.0f, a));
            // Menutupi layar dengan lapisan akhir permainan.
            g.fillRect(0, 0, GameWorld.W, GameWorld.H);
            if (world.gameOverTimer > 0.4f) {
                // Menghitung getaran layar singkat pada awal game over.
                int shake = world.gameOverTimer < 1.2f ? (int) (Math.sin(t * 50) * 3) : 0;
                // Memakai font besar untuk judul GAME OVER.
                g.setFont(PixelUI.font(64));
                // Menampilkan judul dengan efek getar horizontal.
                PixelUI.textCenter(g, "GAME OVER", GameWorld.W / 2 + shake, 290, PixelUI.RED);
                // Mengecilkan font untuk keterangan tambahan.
                g.setFont(PixelUI.font(20));
                // Menuliskan alasan permainan berakhir.
                PixelUI.textCenter(g, world.gameOverReason, GameWorld.W / 2, 332, PixelUI.TEXT);
            }
        }
    }


    /** Pembantu gambar dekorasi (batu/semak) pada posisi kakinya. */
    private static final class BufferedImageHolder {
        static void draw(Graphics2D g, Decor d) {
            // Menghitung posisi dekorasi yang sudah sejajar grid piksel.
            int px = snap(d.x), py = snap(d.y);
            // Menggambar batu dengan offset agar berdiri di titik kakinya.
            if (d.type == Decor.ROCK) g.drawImage(Sprites.rock(d.variant), px - 7 * S, py - 9 * S, null);
            // Menggambar semak untuk dekorasi selain batu.
            else g.drawImage(Sprites.bush(d.variant), px - 7 * S, py - 8 * S, null);
        }
    }

    /** Menggambar pohon, bayangan, dan kobaran api tambahan bila pohon sedang terbakar. */
    private void drawTree(Graphics2D g, Tree tr, float t) {
        // Menghitung posisi pohon yang sudah disejajarkan ke grid.
        int px = snap(tr.x), py = snap(tr.y);
        if (tr.state != Tree.BURNT) {
            // Memakai warna hitam transparan untuk bayangan.
            g.setColor(new Color(0, 0, 0, 45));
            // Menyesuaikan lebar bayangan dengan ukuran pohon.
            int sw = 28 + tr.size * 10;
            // Melukis bayangan mendatar di bawah pohon.
            g.fillRect(px - sw / 2, py - 3, sw, 7);
        }
        // Menggambar sprite pohon sesuai ukuran, varian, dan kondisinya.
        g.drawImage(Sprites.tree(tr.size, tr.variant, tr.state, tr.scorched), px - Sprites.TW / 2 * S, py - (Sprites.TH - 1) * S, null);
        if (tr.state == Tree.BURNING) {
            // Mengambil ukuran batang serta tajuk untuk menempatkan api.
            int th = Sprites.TRUNK_H[tr.size], ch = Sprites.CANOPY_H[tr.size], cw = Sprites.CANOPY_W[tr.size];
            // Membuat pembantu gambar piksel untuk efek nyala.
            Pix p = new Pix(g);
            // Menyalakan api di sisi kiri tajuk pohon.
            Sprites.fire(p.at(px - cw / 4 * S, py - (th + ch / 2) * S, false), t + tr.x, 0.8f);
            // Menyalakan api di sisi kanan tajuk pohon.
            Sprites.fire(p.at(px + cw / 4 * S, py - (th + ch / 3) * S, false), t + tr.y, 0.7f);
            // Menambahkan kobaran api di bagian tengah tajuk.
            Sprites.fire(p.at(px, py - (th + ch - 2) * S, false), t * 1.1f + tr.x, 0.6f);
        }
    }

    /** Menggambar titik api beserta glow, kilau saat dipadamkan, dan bar nyala. */
    private void drawFire(Graphics2D g, Fire f, float t) {
        // Menghitung posisi api yang sudah sejajar grid.
        int px = snap(f.x), py = snap(f.y);
        // Mengambil intensitas nyala untuk menentukan ukuran efek.
        float in = f.intensity();
        g.setPaint(new RadialGradientPaint(px, py - 14, 50 + in * 30, new float[]{0f, 1f},
                new Color[]{new Color(255, 150, 40, 95), new Color(255, 150, 40, 0)}));
        // Menggambar lingkaran cahaya kemerahan di sekitar api.
        g.fillOval(px - 90, py - 100, 180, 170);
        // Menampilkan sprite api dengan kilau saat terkena air.
        Sprites.fire(new Pix(g).at(px, py, false).flash(f.hitFlash > 0), t + f.x * 0.01f, in);
        if (f.hp < f.maxHp - 0.5f) {
            // Menentukan ukuran dan posisi bar ketahanan api.
            int bw = 24, bx = px - bw / 2, by = py - 26 - (int) (in * 8) * S / 2;
            // Memakai warna bingkai untuk garis luar bar.
            g.setColor(PixelUI.BORDER);
            // Menggambar bingkai di sekeliling bar.
            g.fillRect(bx - 1, by - 1, bw + 2, 6);
            // Mengisi latar bar dengan biru tua.
            g.setColor(new Color(0x2a3a4a));
            // Melukis latar bar sebelum isinya.
            g.fillRect(bx, by, bw, 4);
            // Memakai warna cyan untuk menunjukkan sisa kekuatan.
            g.setColor(PixelUI.CYAN);
            // Menggambar isi bar sesuai proporsi HP api.
            g.fillRect(bx, by, Math.round(bw * f.hp / f.maxHp), 4);
        }
    }

    /** Bar HP di atas karakter; berkedip merah saat HP kritis. */
    private void hpBar(Graphics2D g, int cx, int top, Mobile m, float t) {
        // Menentukan ukuran bar dan posisi awalnya.
        int bw = 32, bh = 5, x = cx - bw / 2;
        // Menghitung proporsi HP terhadap HP maksimum.
        float frac = m.hp / m.maxHp;
        // Memakai warna bingkai untuk garis luar.
        g.setColor(PixelUI.BORDER);
        // Menggambar bingkai bar HP.
        g.fillRect(x - 2, top - 2, bw + 4, bh + 4);
        // Mewarnai latar bar dengan merah gelap.
        g.setColor(new Color(0x3a1a1a));
        // Mengisi latar bar sebelum nilai HP digambar.
        g.fillRect(x, top, bw, bh);
        // Memakai warna terang untuk lapisan HP yang halus.
        g.setColor(new Color(0xf4e8c0));
        // Melukis HP yang ditampilkan secara bertahap.
        g.fillRect(x, top, Math.round(bw * Math.max(0, m.shownHp) / m.maxHp), bh);
        // Menandai kondisi HP yang sudah kritis.
        boolean crit = frac < 0.25f && m.hp > 0;
        // Memilih warna bar berdasarkan sisa HP.
        int col = frac > 0.5f ? 0x5fd35f : frac > 0.25f ? 0xf2c230 : (((int) (t * 6)) % 2 == 0 ? 0xe0402a : 0xff9a8a);
        // Menerapkan warna pilihan pada bar.
        g.setColor(new Color(col));
        // Menggambar isi bar sesuai proporsi HP saat ini.
        g.fillRect(x, top, Math.round(bw * Math.max(0, frac)), bh);
        // Memakai warna gelap transparan untuk garis pemisah.
        g.setColor(new Color(0, 0, 0, 90));
        // Membagi bar menjadi empat bagian agar mudah dibaca.
        for (int i = 1; i < 4; i++) g.fillRect(x + bw * i / 4, top, 1, bh);
        if (crit && ((int) (t * 4)) % 2 == 0) {
            // Memakai font kecil untuk tanda peringatan.
            g.setFont(PixelUI.font(13));
            // Menampilkan tanda seru berkedip saat HP kritis.
            PixelUI.textCenter(g, "!", cx, top - 4, PixelUI.RED);
        }
    }

    /** Menggambar Eco Warrior, animasi gugur, serta progres penyelamatan hewan. */
    private void drawWarrior(Graphics2D g, EcoWarrior e, float t) {
        // Menghitung posisi karakter yang sudah sejajar grid.
        int px = snap(e.x), py = snap(e.y);
        if (e.state == EcoWarrior.State.DEAD) {
            // Menyimpan pengaturan komposisi sebelum animasi gugur.
            Composite old = g.getComposite();
            // Mengatur transparansi karakter sesuai waktu gugur.
            g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, Math.max(0f, Math.min(1f, e.deadTimer / 1.2f))));
            // Menggambar karakter dalam posisi terbaring.
            Sprites.lying(new Pix(g).at(px, py, e.facing < 0), true, t);
            // Mengembalikan pengaturan komposisi semula.
            g.setComposite(old);
            // Menghentikan penggambaran karena karakter sudah gugur.
            return;
        }
        // Menggeser posisi saat terkena serangan agar tampak bergetar.
        if (e.hurtFlash > 0) px += (int) (Math.sin(t * 60) * 3);
        // Menentukan apakah karakter sedang bergerak.
        boolean moving = e.state == EcoWarrior.State.MOVING || (e.state == EcoWarrior.State.RETURNING && e.target == null);
        // Menggambar sprite Eco Warrior beserta status animasinya.
        Sprites.eco(new Pix(g).at(px, py, e.facing < 0).flash(e.hurtFlash > 0.12f), (int) (e.animTime * 8), moving,
                // Meneruskan status menembak, menyelamatkan, dan animasi semprot.
                e.state == EcoWarrior.State.SPRAYING, e.state == EcoWarrior.State.RESCUING, e.sprayAnim > 0,
                // Memakai skin karakter yang tersimpan di dunia.
                w.skin.id());
        // Menampilkan bar HP di atas karakter.
        hpBar(g, px, py - 20 * S - 6, e, t);
        if (e.state == EcoWarrior.State.RESCUING) {
            // Menentukan ukuran dan posisi bar proses penyelamatan.
            int bw = 38, bx = px - bw / 2, by = py - 20 * S - 20;
            // Memakai warna bingkai untuk garis luar bar.
            g.setColor(PixelUI.BORDER);
            // Menggambar bingkai bar penyelamatan.
            g.fillRect(bx - 2, by - 2, bw + 4, 8);
            // Mengisi latar bar dengan hijau tua.
            g.setColor(new Color(0x1d3a24));
            // Melukis latar bar proses penyelamatan.
            g.fillRect(bx, by, bw, 4);
            // Memakai warna hijau untuk isi bar.
            g.setColor(PixelUI.GREEN);
            // Menggambar isi bar sesuai progres penyelamatan.
            g.fillRect(bx, by, Math.round(bw * e.rescueProgress), 4);
        }
    }

    /** Menggambar Destroyer, animasi tumbang, dan progres pembakaran pohon. */
    private void drawDestroyer(Graphics2D g, Destroyer d, float t) {
        // Menghitung posisi Destroyer yang sudah sejajar grid.
        int px = snap(d.x), py = snap(d.y);
        if (d.state == Destroyer.State.DOWN) {
            // Menyimpan pengaturan komposisi sebelum animasi tumbang.
            Composite old = g.getComposite();
            // Mengatur transparansi sesuai lama waktu tumbang.
            g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, Math.max(0f, Math.min(1f, d.downTimer / 1.0f))));
            // Menggambar Destroyer dalam posisi terbaring.
            Sprites.lying(new Pix(g).at(px, py, d.facing < 0), false, t);
            // Mengembalikan pengaturan komposisi semula.
            g.setComposite(old);
            // Menghentikan penggambaran karena Destroyer sudah tumbang.
            return;
        }
        // Menggeser posisi saat terluka agar terlihat bergetar.
        if (d.hurtFlash > 0) px += (int) (Math.sin(t * 60) * 3);
        // Menentukan apakah Destroyer sedang berjalan menuju target.
        boolean moving = d.state == Destroyer.State.WALKING && d.thinkTimer <= 0 && d.targetTree != null;
        // Menggambar sprite Destroyer beserta animasinya.
        Sprites.destroyer(new Pix(g).at(px, py, d.facing < 0).flash(d.hurtFlash > 0.12f), (int) (d.animTime * 7), moving,
                // Meneruskan status pembakaran dan animasi lempar.
                d.state == Destroyer.State.IGNITING, d.throwAnim > 0, t, w == null ? 0 : w.destroyerSkin);
        // Menampilkan bar HP di atas Destroyer.
        hpBar(g, px, py - 21 * S - 6, d, t);
        if (d.state == Destroyer.State.IGNITING) {
            // Menentukan ukuran dan posisi bar proses pembakaran.
            int bw = 32, bx = px - bw / 2, by = py - 21 * S - 18;
            // Memakai warna bingkai untuk garis luar bar.
            g.setColor(PixelUI.BORDER);
            // Menggambar bingkai bar pembakaran.
            g.fillRect(bx - 2, by - 2, bw + 4, 8);
            // Mengisi latar bar dengan cokelat tua.
            g.setColor(new Color(0x3a2210));
            // Melukis latar bar proses pembakaran.
            g.fillRect(bx, by, bw, 4);
            // Memakai warna oranye untuk isi bar.
            g.setColor(new Color(0xff8a1e));
            // Menggambar isi bar sesuai progres pembakaran.
            g.fillRect(bx, by, Math.round(bw * d.igniteProgress), 4);
        }
    }

    /** Menggambar hewan, transisi muncul/hilang, tanda terperangkap, dan efek penyembuhan. */
    private void drawAnimal(Graphics2D g, Animal a, float t) {
        // Menghitung posisi hewan yang sudah sejajar grid.
        int px = snap(a.x), py = snap(a.y);
        // Menyimpan pengaturan komposisi sebelum efek transparansi.
        Composite old = g.getComposite();
        // Menghitung transparansi sesuai kondisi hewan.
        float alpha = a.state == Animal.State.DEAD ? Math.max(0f, a.stateTimer / 2.2f) : Math.min(1f, a.appear);
        // Menerapkan transparansi pada gambar hewan.
        g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, Math.max(0f, Math.min(1f, alpha))));
        // Menggeser hewan yang terperangkap agar tampak gelisah.
        if (a.state == Animal.State.TRAPPED || a.state == Animal.State.BEING_RESCUED) px += (int) (Math.sin(t * 30) * 2);
        // Menentukan apakah hewan sedang bergerak.
        boolean moving = (a.state == Animal.State.WANDER && (a.dirX != 0 || a.dirY != 0)) || a.state == Animal.State.FLEEING;
        // Memilih frame animasi berdasarkan waktu berjalan.
        int frame = (int) (a.animTime * 6);
        // Membuat pembantu gambar piksel untuk hewan.
        Pix p = new Pix(g).at(px, py, a.facing < 0);
        // Menggambar sprite hewan sesuai jenis dan keadaannya.
        Sprites.animal(p, a.type, frame, moving, t);
        // Mengembalikan pengaturan komposisi semula.
        g.setComposite(old);
        if (a.state == Animal.State.TRAPPED) {
            // Menempatkan tanda peringatan di atas hewan terperangkap.
            int by = py - 64;
            // Menggambar panel kecil sebagai latar tanda seru.
            PixelUI.panel(g, px - 12, by - 6, 24, 24, new Color(0xfff2cc));
            // Memakai font besar untuk tanda peringatan.
            g.setFont(PixelUI.font(18));
            // Menampilkan tanda seru berkedip.
            PixelUI.textCenter(g, "!", px, by + 12, (((int) (t * 5)) % 2 == 0) ? PixelUI.RED : new Color(0xff9a2a));
            // Menentukan ukuran dan posisi bar asap.
            int bw = 30, bx = px - bw / 2;
            // Memakai warna bingkai untuk garis luar bar.
            g.setColor(PixelUI.BORDER);
            // Menggambar bingkai bar asap.
            g.fillRect(bx - 2, by + 20, bw + 4, 8);
            // Mengisi latar bar dengan abu-abu gelap.
            g.setColor(new Color(0x3a3a3a));
            // Melukis latar bar kondisi hewan.
            g.fillRect(bx, by + 22, bw, 4);
            // Memilih warna bar berdasarkan tingkat asap.
            g.setColor(a.smoke < 0.6f ? new Color(0xf2c230) : PixelUI.RED);
            // Menggambar isi bar sesuai tingkat asap.
            g.fillRect(bx, by + 22, Math.round(bw * a.smoke), 4);
        } else if (a.state == Animal.State.RECOVERING || a.state == Animal.State.BEING_RESCUED) {
            // Memakai warna hijau transparan untuk efek penyembuhan.
            g.setColor(new Color(120, 255, 140, 130));
            for (int i = 0; i < 4; i++) {
                // Menghitung sudut putar efek penyembuhan.
                double ang = t * 3 + i * Math.PI / 2;
                // Menentukan posisi percikan di sekitar hewan.
                int sx = px + (int) (Math.cos(ang) * 22), sy = py - 20 + (int) (Math.sin(ang) * 14);
                // Menggambar garis vertikal percikan.
                g.fillRect(sx - 1, sy - 4, 3, 9);
                // Menggambar garis horizontal percikan.
                g.fillRect(sx - 4, sy - 1, 9, 3);
            }
        }
    }

    /** Panah penanda target di atas objek yang sedang dituju Eco Warrior. */
    private void drawMarker(Graphics2D g, EcoWarrior e, float t) {
        // Mengambil target yang sedang dituju Eco Warrior.
        Entity tg = e.target;
        // Menghentikan penggambaran bila target tidak valid.
        if (tg == null || tg.removed || e.state == EcoWarrior.State.DEAD) return;
        // Menentukan tinggi penanda sesuai jenis target.
        int off = tg instanceof Fire ? 50 : tg instanceof Animal ? 80 : 78;
        // Menghitung posisi penanda dengan gerakan naik turun.
        int x = snap(tg.x), y = snap(tg.y) - off + (int) (Math.sin(t * 8) * 3);
        // Memakai warna bingkai untuk panah penanda.
        g.setColor(PixelUI.BORDER);
        // Menggambar bagian atas panah.
        g.fillRect(x - 8, y - 2, 16, 8);
        // Menggambar bagian tengah panah.
        g.fillRect(x - 5, y + 6, 10, 5);
        // Menggambar ujung bawah panah.
        g.fillRect(x - 2, y + 11, 4, 4);
        // Memakai warna emas untuk isi panah.
        g.setColor(PixelUI.GOLD);
        // Melukis isi bagian atas panah.
        g.fillRect(x - 6, y, 12, 4);
        // Melukis isi bagian tengah panah.
        g.fillRect(x - 3, y + 4, 6, 4);
        // Melukis ujung panah bagian bawah.
        g.fillRect(x - 1, y + 8, 2, 3);
    }

    /** Proyektil air (pemadam) atau bom api (Destroyer). */
    private void drawProjectile(Graphics2D g, Projectile p) {
        // Membulatkan koordinat proyektil agar tetap tajam.
        int x = Math.round(p.x), y = Math.round(p.y);
        if (p.water) {
            // Memakai warna biru untuk proyektil air.
            g.setColor(new Color(0x2f9fe0));
            // Menggambar bentuk proyektil air.
            g.fillRect(x - 4, y - 4, 8, 8);
            // Menambahkan kilau terang pada proyektil air.
            g.setColor(new Color(0xbfeaff));
            // Melukis kilau di bagian atas proyektil.
            g.fillRect(x - 3, y - 3, 4, 4);
        } else {
            // Memakai warna hijau untuk bom api.
            g.setColor(new Color(0x2c7a3d));
            // Menggambar badan bom api.
            g.fillRect(x - 3, y - 3, 6, 8);
            // Memakai warna oranye untuk nyala bom.
            g.setColor(new Color(0xff8a1e));
            // Melukis nyala di atas bom.
            g.fillRect(x - 2, y - 7, 4, 4);
            // Memakai warna kuning untuk inti nyala.
            g.setColor(new Color(0xffd84a));
            // Menambahkan titik terang pada nyala bom.
            g.fillRect(x - 1, y - 6, 2, 2);
        }
    }

    /** Menggambar partikel sesuai jenisnya (asap, cincin, hati, bintang, serpihan). */
    private void drawParticle(Graphics2D g, Particle p) {
        // Menghitung sisa umur partikel sebagai faktor transparansi.
        float a = Math.max(0f, Math.min(1f, p.life / p.maxLife));
        // Membulatkan koordinat partikel agar tetap tajam.
        int x = Math.round(p.x), y = Math.round(p.y);
        // Mengambil warna dasar partikel.
        Color base = new Color(p.rgb);
        switch (p.kind) {
            case Particle.SMOKE: {
                // Membesarkan ukuran asap seiring memudarnya partikel.
                int s = Math.round(p.size * (1f + (1f - a) * 1.4f));
                // Menerapkan warna asap dengan transparansi.
                g.setColor(new Color(base.getRed(), base.getGreen(), base.getBlue(), (int) (a * 120)));
                // Menggambar kepulan asap kecil.
                g.fillRect(snap(x), snap(y), s, s);
                // Menghentikan penanganan kasus asap.
                break;
            }
            case Particle.RING: {
                // Menghitung radius cincin yang makin membesar.
                int r = Math.round((1f - a) * p.size * 4f + 5f);
                // Menerapkan warna cincin sesuai sisa umur.
                g.setColor(new Color(base.getRed(), base.getGreen(), base.getBlue(), (int) (a * 255)));
                // Memakai ketebalan garis tiga piksel.
                g.setStroke(new BasicStroke(3));
                // Menggambar cincin sebagai kotak berlubang.
                g.drawRect(x - r, y - r, r * 2, r * 2);
                // Mengembalikan ketebalan garis ke satu piksel.
                g.setStroke(new BasicStroke(1));
                // Menghentikan penanganan kasus cincin.
                break;
            }
            case Particle.HEART: {
                // Menerapkan warna hati sesuai sisa umur.
                g.setColor(new Color(base.getRed(), base.getGreen(), base.getBlue(), (int) (a * 255)));
                // Menggambar bagian atas hati kiri.
                g.fillRect(x, y, 4, 2);
                // Menggambar bagian atas hati kanan.
                g.fillRect(x + 6, y, 4, 2);
                // Menyambung kedua bagian atas hati.
                g.fillRect(x, y + 2, 10, 2);
                // Membentuk ujung hati yang meruncing.
                g.fillRect(x + 2, y + 4, 6, 2);
                // Menutup ujung hati paling bawah.
                g.fillRect(x + 4, y + 6, 2, 2);
                // Menghentikan penanganan kasus hati.
                break;
            }
            case Particle.STAR: {
                // Menerapkan warna bintang sesuai sisa umur.
                g.setColor(new Color(base.getRed(), base.getGreen(), base.getBlue(), (int) (a * 255)));
                // Menggambar garis vertikal bintang.
                g.fillRect(x - 1, y - 5, 3, 11);
                // Menggambar garis horizontal bintang.
                g.fillRect(x - 5, y - 1, 11, 3);
                // Menghentikan penanganan kasus bintang.
                break;
            }
            default: {
                // Menerapkan warna serpihan sesuai sisa umur.
                g.setColor(new Color(base.getRed(), base.getGreen(), base.getBlue(), (int) (a * 255)));
                // Menentukan ukuran serpihan minimal dua piksel.
                int s = Math.max(2, Math.round(p.size));
                // Menggambar serpihan pada posisinya.
                g.fillRect(x, y, s, s);
            }
        }
    }

    private void drawFloatText(Graphics2D g, FloatText ft) {
        // Menghitung transparansi berdasarkan sisa umur teks.
        float a = Math.min(1f, ft.life / 0.5f);
        // Memakai font kecil untuk teks melayang.
        g.setFont(PixelUI.font(13));
        // Mengukur lebar teks agar posisinya tetap di dalam layar.
        int w2 = g.getFontMetrics().stringWidth(ft.text);
        // Membatasi posisi horizontal agar teks tidak keluar layar.
        int x = Math.max(6, Math.min(GameWorld.W - w2 - 6, Math.round(ft.x) - w2 / 2)), y = Math.round(ft.y);
        // Memakai warna hitam transparan untuk bayangan teks.
        g.setColor(new Color(0, 0, 0, (int) (a * 255)));
        // Menggambar bayangan teks sedikit bergeser.
        g.drawString(ft.text, x + 2, y + 2);
        // Menyusun warna teks dari nilai RGB dan transparansi.
        g.setColor(new Color((ft.rgb >> 16) & 255, (ft.rgb >> 8) & 255, ft.rgb & 255, (int) (a * 255)));
        // Menuliskan teks di atas bayangannya.
        g.drawString(ft.text, x, y);
    }

    /** Kupu-kupu kecil yang beterbangan; jumlahnya berkurang saat hutan makin terbakar. */
    private void drawButterflies(Graphics2D g, float t, float bf) {
        // Tidak menampilkan kupu-kupu saat hutan terlalu rusak.
        if (bf > 0.3f) return;
        int[] cols = {0xf6e05a, 0xff8fb1, 0x8fd0ff, 0xffffff, 0xc58cff};
        // Menghitung transparansi kupu-kupu sesuai kerusakan hutan.
        float alpha = 1f - bf / 0.3f;
        for (int i = 0; i < 9; i++) {
            // Menentukan posisi horizontal dengan gerakan mengambang.
            int bx = snap(120 + (i * 97) % 760 + (float) Math.sin(t * 0.7 + i) * 50);
            // Menentukan posisi vertikal dengan gerakan naik turun.
            int by = snap(130 + (i * 53) % 300 + (float) Math.sin(t * 1.1 + i * 2) * 30);
            // Mengatur kepakan sayap berdasarkan waktu.
            boolean up = ((int) (t * 6 + i)) % 2 == 0;
            // Menerapkan warna sayap dengan transparansi.
            g.setColor(new Color((cols[i % 5] >> 16) & 255, (cols[i % 5] >> 8) & 255, cols[i % 5] & 255, (int) (alpha * 255)));
            // Menggambar sayap kiri kupu-kupu.
            g.fillRect(bx, by + (up ? 0 : S), S, up ? 2 * S : S);
            // Menggambar sayap kanan kupu-kupu.
            g.fillRect(bx + 2 * S, by + (up ? 0 : S), S, up ? 2 * S : S);
            // Memakai warna gelap untuk badan kupu-kupu.
            g.setColor(new Color(40, 30, 20, (int) (alpha * 255)));
            // Menggambar badan di antara kedua sayap.
            g.fillRect(bx + S, by + S, S, S);
        }
    }

    /** Atmosfer: hutan asri (cahaya hangat) berubah menjadi gelap, berasap, dan kemerahan saat terbakar. */
    private void drawAtmosphere(Graphics2D g, float bf, int burning, float t) {
        if (bf < 0.5f) {
            // Menambahkan cahaya hangat saat hutan masih sehat.
            g.setColor(new Color(255, 240, 170, (int) (22 * (1 - bf * 2))));
            // Menutupi layar dengan lapisan cahaya tersebut.
            g.fillRect(0, 0, GameWorld.W, GameWorld.H);
            // Memakai cahaya kuning pucat untuk berkas matahari.
            g.setColor(new Color(255, 250, 200, (int) (14 * (1 - bf * 2))));
            for (int i = 0; i < 3; i++) {
                // Menentukan posisi berkas cahaya secara berkala.
                int x = 150 + i * 330;
                g.fillPolygon(new int[]{x, x + 70, x + 250, x + 180}, new int[]{0, 0, 520, 520}, 4);
            }
        }
        // Memberi lapisan gelap yang menebal seiring kebakaran.
        g.setColor(new Color(25, 8, 0, (int) (105 * bf)));
        // Menutupi layar dengan lapisan gelap tersebut.
        g.fillRect(0, 0, GameWorld.W, GameWorld.H);
        // Menghitung intensitas warna merah dari jumlah api.
        int red = Math.min(55, burning * 7) ;
        if (red > 0) {
            // Menggambar lapisan merah berdenyut saat banyak api.
            g.setColor(new Color(255, 80, 20, (int) (red * (0.85 + 0.15 * Math.sin(t * 5)))));
            // Menutupi layar dengan lapisan merah tersebut.
            g.fillRect(0, 0, GameWorld.W, GameWorld.H);
        }
        for (int k = 0; k < 6; k++) {
            // Memilih warna asap yang makin pekat di atas layar.
            g.setColor(new Color(60, 58, 58, (int) (75 * bf * (1 - k / 6f))));
            // Menggambar lapisan asap secara bertingkat.
            g.fillRect(0, k * 18, GameWorld.W, 18);
        }
    }


    /** HUD: skor, achievement, nyawa, bintang target, buffer buff, dan tombol bantuan. */
    private void drawHud(Graphics2D g, GameWorld wd, float t) {
        // Menggambar panel latar untuk informasi skor.
        PixelUI.panel(g, 8, 8, 250, 134, PixelUI.PANEL);
        // Memakai font ukuran empat belas untuk isi panel.
        g.setFont(PixelUI.font(14));
        // Menampilkan total achievement yang diraih.
        PixelUI.text(g, "achievement: " + wd.totalAchievement(), 20, 29, PixelUI.GOLD);
        // Menampilkan jumlah Destroyer yang dikalahkan.
        PixelUI.text(g, "destroyer  : " + (wd.baseDes + wd.sDestroyer), 20, 48, PixelUI.TEXT);
        // Menampilkan jumlah api yang berhasil dipadamkan.
        PixelUI.text(g, "fire       : " + (wd.baseFire + wd.sFire), 20, 67, PixelUI.TEXT);
        // Menampilkan jumlah hewan yang diselamatkan.
        PixelUI.text(g, "hewan      : " + (wd.baseAnimal + wd.sAnimal), 20, 86, PixelUI.TEXT);
        // Memakai warna hijau tua untuk garis pemisah.
        g.setColor(new Color(0x3d6a45));
        // Menggambar garis pemisah di dalam panel.
        g.fillRect(18, 94, 230, 2);
        // Mengecilkan font untuk baris skor sesi.
        g.setFont(PixelUI.font(12));
        // Menampilkan perolehan skor pada sesi ini.
        PixelUI.text(g, "Skor Sesi  : " + wd.sScore + " poin", 20, 112, PixelUI.CYAN);
        // Menampilkan pangkat pemain saat ini.
        PixelUI.text(g, "Pangkat    : " + wd.rank.title, 20, 130, PixelUI.GREEN);
        if ((wd.star3BuffActive || !wd.activeBuffs.isEmpty()) && wd.elapsed < 8f && !wd.gameOver) {
            // Menyiapkan daftar keterangan buff yang sedang aktif.
            List<String> buffLines = new ArrayList<>();
            // Menambahkan keterangan buff bintang tiga bila aktif.
            if (wd.star3BuffActive) buffLines.add("Bintang 3: +1 Tim | +3 Air | +20 HP");
            // Menambahkan setiap buff aktif beserta efek singkatnya.
            for (ShopBuff b : wd.activeBuffs) buffLines.add(b.title + ": " + b.shortEffect);
            // Menghitung tinggi panel sesuai jumlah baris buff.
            int bh = 22 + buffLines.size() * 13;
            // Menggambar panel latar untuk daftar buff.
            PixelUI.panel(g, 8, 146, 250, bh, new Color(0x2a3b2e));
            // Memakai font kecil untuk judul daftar buff.
            g.setFont(PixelUI.font(11));
            // Menuliskan judul buff aktif.
            PixelUI.text(g, "BUFF AKTIF SESI INI!", 20, 161, PixelUI.GOLD);
            // Memakai font lebih kecil untuk rincian buff.
            g.setFont(PixelUI.font(10));
            for (int i = 0; i < buffLines.size(); i++) {
                // Menampilkan setiap baris keterangan buff.
                PixelUI.text(g, buffLines.get(i), 20, 175 + i * 13, PixelUI.TEXT);
            }
        }

        // Menentukan lebar dan posisi panel kesehatan hutan.
        int bw = 300, bx = GameWorld.W / 2 - bw / 2;
        // Menggambar panel latar untuk kesehatan hutan.
        PixelUI.panel(g, bx - 8, 8, bw + 16, 40, PixelUI.PANEL);
        // Memakai font kecil pada panel kesehatan.
        g.setFont(PixelUI.font(12));
        // Menampilkan persentase kesehatan hutan saat ini.
        PixelUI.text(g, "KESEHATAN HUTAN " + Math.round(wd.forest) + "%", bx, 25, PixelUI.TEXT);
        // Memakai warna bingkai untuk garis luar bar.
        g.setColor(PixelUI.BORDER);
        // Menggambar bingkai bar kesehatan hutan.
        g.fillRect(bx - 1, 30, bw + 2, 12);
        // Mengisi latar bar dengan merah gelap.
        g.setColor(new Color(0x3a1a1a));
        // Melukis latar bar sebelum isinya.
        g.fillRect(bx, 31, bw, 10);
        // Mengubah persentase hutan menjadi proporsi nol sampai satu.
        float fr = wd.forest / 100f;
        // Menandai kondisi hutan kritis agar bar berkedip.
        boolean low = fr < 0.3f && ((int) (t * 4)) % 2 == 0;
        // Memilih warna bar sesuai tingkat kesehatan hutan.
        g.setColor(low ? new Color(0xff9a8a) : fr > 0.6f ? new Color(0x5fd35f) : fr > 0.3f ? new Color(0xf2c230) : PixelUI.RED);
        // Menggambar isi bar sesuai kesehatan hutan.
        g.fillRect(bx, 31, Math.round(bw * fr), 10);

        // Menyiapkan penghitung Eco Warrior yang masih aktif.
        int alive = 0;
        // Menghitung warrior yang hidup dan belum dihapus.
        for (EcoWarrior e : wd.warriors) if (e.state != EcoWarrior.State.DEAD && !e.removed && e.hp > 0) alive++;
        // Menggambar panel informasi pasukan di kanan atas.
        PixelUI.panel(g, GameWorld.W - 236, 8, 228, 86, PixelUI.PANEL);
        // Memakai font ukuran tiga belas untuk isi panel.
        g.setFont(PixelUI.font(13));
        // Menampilkan jumlah Eco Warrior yang aktif.
        PixelUI.text(g, "Eco Warrior : " + alive + " aktif", GameWorld.W - 222, 28, PixelUI.TEXT);
        // Menampilkan jumlah cadangan dengan warna peringatan bila habis.
        PixelUI.text(g, "Cadangan    : " + wd.reserves, GameWorld.W - 222, 46, wd.reserves == 0 ? PixelUI.RED : PixelUI.TEXT);
        // Menampilkan nomor wave yang sedang berlangsung.
        PixelUI.text(g, "Wave        : " + wd.wave, GameWorld.W - 222, 64, PixelUI.CYAN);
        // Mengambil waktu permainan dalam satuan detik.
        int sec = (int) wd.elapsed;
        // Mengambil durasi satu wave dalam detik.
        int waveLen = (int) GameWorld.WAVE_DURATION;
        // Menghitung sisa waktu menuju wave berikutnya.
        int nextWaveSec = Math.max(0, waveLen - (sec % waveLen));
        // Mengecilkan font untuk baris waktu.
        g.setFont(PixelUI.font(11));
        // Menampilkan waktu sesi dan hitungan mundur wave.
        PixelUI.text(g, String.format("Waktu %02d:%02d  (Wave +%ds)", sec / 60, sec % 60, nextWaveSec), GameWorld.W - 222, 82, PixelUI.GOLD);

        if (wd.waveBannerTimer > 0 && !wd.gameOver) {
            // Menentukan ukuran dan posisi banner wave.
            int bw2 = 340, bx2 = GameWorld.W / 2 - bw2 / 2, by2 = 114;
            // Menggambar panel latar banner.
            PixelUI.panel(g, bx2, by2, bw2, 44, new Color(0x4a1e18));
            // Memakai warna merah untuk garis tepi banner.
            g.setColor(PixelUI.RED);
            // Menggambar garis tepi di dalam panel.
            g.drawRect(bx2 + 1, by2 + 1, bw2 - 3, 41);
            // Memakai font sedang untuk judul banner.
            g.setFont(PixelUI.font(15));
            // Menampilkan pengumuman dimulainya wave.
            PixelUI.textCenter(g, "WAVE " + wd.wave + " DIMULAI!", GameWorld.W / 2, by2 + 21, PixelUI.GOLD);
            // Mengecilkan font untuk keterangan tambahan.
            g.setFont(PixelUI.font(10));
            // Menjelaskan bahwa musuh menjadi lebih kuat.
            PixelUI.textCenter(g, "Musuh lebih kuat, cepat & agresif!", GameWorld.W / 2, by2 + 37, PixelUI.TEXT);
        }

        if (wd.elapsed < 9f && !wd.gameOver) {
            // Memakai font sedang untuk petunjuk awal.
            g.setFont(PixelUI.font(14));
            // Menyusun teks petunjuk cara memberi perintah.
            String s = "KLIK pelaku, api, atau hewan terjebak (!) untuk memberi perintah";
            // Menghitung lebar panel sesuai panjang petunjuk.
            int tw = g.getFontMetrics().stringWidth(s) + 24;
            // Menggambar latar panel petunjuk.
            PixelUI.panel(g, GameWorld.W / 2 - tw / 2, 56, tw, 26, PixelUI.PANEL);
            // Menampilkan petunjuk di tengah panel.
            PixelUI.textCenter(g, s, GameWorld.W / 2, 74, PixelUI.GOLD);
        } else if (wd.elapsed >= 9.5f && wd.elapsed < 18.5f && !wd.gameOver) {
            // Menentukan ukuran dan posisi panel target bintang.
            int pw = 456, px = GameWorld.W / 2 - pw / 2, py = 54, ph = 54;
            // Menggambar latar panel target bintang.
            PixelUI.panel(g, px, py, pw, ph, PixelUI.PANEL);
            // Memakai font kecil untuk isi panel.
            g.setFont(PixelUI.font(12));
            // Menuliskan judul target bintang.
            PixelUI.textCenter(g, "TARGET BINTANG (POIN SESI)", GameWorld.W / 2, py + 19, PixelUI.GOLD);
            // Memakai warna hijau tua untuk garis pemisah.
            g.setColor(new Color(0x3d6a45));
            // Menggambar garis pemisah di bawah judul.
            g.fillRect(px + 14, py + 24, pw - 28, 1);

            String[] ranges = {"500-1.000", "1.001-2.000", "2.001-3.000"};
            // Memakai font kecil untuk rentang poin.
            g.setFont(PixelUI.font(11));
            // Mengambil metrik font untuk mengukur teks.
            FontMetrics fm = g.getFontMetrics();
            // Membagi lebar panel menjadi tiga kolom.
            int colW = (pw - 24) / 3;
            for (int c = 0; c < 3; c++) {
                // Menentukan jumlah bintang untuk kolom saat ini.
                int starCount = c + 1;
                // Menghitung total lebar gambar bintang.
                int starsW = starCount * 10 + (starCount - 1) * 2;
                // Mengukur lebar teks rentang poin.
                int textW = fm.stringWidth(ranges[c]);
                // Menghitung lebar gabungan bintang dan teks.
                int totalW = starsW + 5 + textW;
                // Menentukan titik tengah kolom.
                int colCenter = px + 12 + c * colW + colW / 2;
                // Menghitung posisi awal agar konten berada di tengah.
                int startX = colCenter - totalW / 2;
                for (int s = 0; s < starCount; s++) {
                    // Menggambar bintang sebanyak jumlah pada kolom.
                    drawMiniStar(g, startX + s * 12, py + 32);
                }
                // Menuliskan rentang poin di samping bintang.
                PixelUI.text(g, ranges[c], startX + starsW + 5, py + 43, PixelUI.TEXT);
                if (c < 2) {
                    // Memakai warna hijau tua untuk garis pemisah.
                    g.setColor(new Color(0x3d6a45));
                    // Menggambar garis pemisah antar kolom.
                    g.fillRect(px + 12 + (c + 1) * colW, py + 30, 1, 16);
                }
            }
        }
        // Memakai font kecil untuk baris petunjuk tombol.
        g.setFont(PixelUI.font(11));
        // Menyusun teks petunjuk kontrol permainan.
        String hint = "[KLIK] target   [SPASI] menu   [P] jeda   [M] suara   [-/+] volume";
        // Menghitung lebar latar petunjuk.
        int hw = g.getFontMetrics().stringWidth(hint) + 16;
        // Memakai warna hitam transparan untuk latar.
        g.setColor(new Color(0, 0, 0, 130));
        // Menggambar latar petunjuk di bagian bawah layar.
        g.fillRect(GameWorld.W / 2 - hw / 2, GameWorld.H - 22, hw, 18);
        // Menampilkan petunjuk kontrol di tengah bawah.
        PixelUI.textCenter(g, hint, GameWorld.W / 2, GameWorld.H - 9, PixelUI.TEXT);
    }

    /** Menggambar satu bintang pixel kecil (10x10 px) untuk petunjuk target bintang di HUD. */
    private static void drawMiniStar(Graphics2D g, int x, int y) {
        String[] pat = {"..#..", "..#..", "#####", ".###.", "##.##"};
        // Memakai warna emas untuk seluruh bintang.
        g.setColor(PixelUI.GOLD);
        for (int row = 0; row < 5; row++) {
            for (int col = 0; col < 5; col++) {
                if (pat[row].charAt(col) == '#') {
                    // Menggambar satu piksel bintang bila pola menunjukkan tanda pagar.
                    g.fillRect(x + col * 2, y + row * 2, 2, 2);
                }
            }
        }
    }
}
