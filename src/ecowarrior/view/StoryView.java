// Menempatkan kelas tampilan cerita pada paket view.
package ecowarrior.view;

// Mengimpor dunia permainan untuk ukuran layar.
import ecowarrior.model.GameWorld;

// Mengimpor komponen Swing untuk antarmuka cerita.
import javax.swing.*;
// Mengimpor kelas grafis dan tata letak AWT.
import java.awt.*;
// Mengimpor event aksi untuk binding keyboard.
import java.awt.event.ActionEvent;
// Mengimpor adapter mouse untuk navigasi klik.
import java.awt.event.MouseAdapter;
// Mengimpor event mouse sebagai parameter klik.
import java.awt.event.MouseEvent;
// Mengimpor transformasi affine untuk ilustrasi.
import java.awt.geom.AffineTransform;
// Mengimpor daftar dinamis untuk kebutuhan gambar.
import java.util.ArrayList;
// Mengimpor tipe daftar umum.
import java.util.List;

// Mengimpor konstanta skala piksel dari Pix.
import static ecowarrior.view.Pix.S;

/**
 * Opening story: lima panel singkat dengan efek ketik, ilustrasi per adegan, dan tombol Skip
 * yang selalu terlihat. Setelah adegan terakhir selesai, presenter diberi tahu lewat
 * {@link Listener#onStoryDone(boolean)}.
 */
public class StoryView extends JPanel implements IStoryView {
    /** Teks tiap adegan: {nama penutur, isi dialog}. */
    private static final String[][] SCENES = {
            {"NARATOR", "Di jantung Kalimantan, hutan hujan membentang hijau. Orangutan, bekantan, enggang, dan macan dahan hidup damai di bawah rindangnya pepohonan."},
            {"BOS ARANG", "Bakar saja hutannya! Lahan kosong berarti kebun, kebun berarti uang. Tidak akan ada yang tahu siapa pelakunya."},
            {"NARATOR", "Api pun menyala. Dalam sekejap hutan dilalap kobaran, asap menutupi langit, dan satwa kehilangan rumah mereka."},
            {"KAPTEN RIMBA", "Semua unit Eco Warrior, bergerak! Padamkan api, hentikan para pembakar, dan selamatkan setiap satwa yang terjebak!"},
            {"MISI KARHUTLA", "Hutan ini tinggal bergantung pada kalian. Lakukan semuanya sebelum hutan habis."}
    };

    /** Penerima sinyal selesai cerita. */
    // Menyimpan pendengar sinyal cerita selesai.
    private Listener listener;

    /** Indeks adegan aktif dan jumlah karakter yang sudah diketik. */
    // Menyimpan indeks adegan dan jumlah karakter terketik.
    private int scene, typed;

    /** Skin Eco Warrior dan Destroyer yang dipakai pada ilustrasi cerita. */
    // Menyimpan skin Eco Warrior dan Destroyer.
    private int skin, destroyerSkin;

    /** Timer efek ketik (satu karakter per tick). */
    // Timer yang menambah satu karakter setiap tick.
    private final Timer timer = new Timer(33, e -> tick());
    // Waktu mulai animasi dalam nanodetik.
    private long t0 = System.nanoTime();

    // Tombol untuk melanjutkan ke adegan berikutnya.
    private final PixelUI.PixelButton next = new PixelUI.PixelButton("LANJUT", new Color(0x3f9a4a));
    // Tombol untuk melewati seluruh cerita.
    private final PixelUI.PixelButton skip = new PixelUI.PixelButton("SKIP >>", new Color(0x8a5a2e));

    /** Menyiapkan tombol navigasi dan binding SPASI/ENTER/ESC. */
    public StoryView() {
        // Menghilangkan layout otomatis pada layar cerita.
        setLayout(null);
        // Menetapkan ukuran layar sesuai dunia permainan.
        setPreferredSize(new Dimension(GameWorld.W, GameWorld.H));
        // Menempatkan tombol skip di sudut kanan atas.
        skip.setBounds(850, 14, 134, 44);
        // Menutup cerita dengan status dilewati.
        skip.addActionListener(e -> finish(true));
        // Menambahkan tombol skip ke layar.
        add(skip);
        // Menempatkan tombol lanjut di sudut kanan bawah.
        next.setBounds(850, 586, 134, 50);
        // Memajukan cerita saat tombol lanjut ditekan.
        next.addActionListener(e -> advance());
        // Menambahkan tombol lanjut ke layar.
        add(next);
        addMouseListener(new MouseAdapter() {
            @Override public void mousePressed(MouseEvent e) { if (e.getY() > 410) advance(); }
        });
        // Menghubungkan tombol SPASI dengan aksi lanjut.
        getInputMap(WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke("SPACE"), "next");
        // Menghubungkan tombol ENTER dengan aksi lanjut.
        getInputMap(WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke("ENTER"), "next");
        // Menghubungkan tombol ESC dengan aksi lewati.
        getInputMap(WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke("ESCAPE"), "skip");
        getActionMap().put("next", new AbstractAction() { @Override public void actionPerformed(ActionEvent e) { advance(); } });
        getActionMap().put("skip", new AbstractAction() { @Override public void actionPerformed(ActionEvent e) { finish(true); } });
    }

    @Override public void setListener(Listener l) { listener = l; }

    @Override public void setSkin(int skinId) { skin = skinId; }

    @Override public void setDestroyerSkin(int destroyerSkinId) { destroyerSkin = destroyerSkinId; }

    // Menimpa kontrak layar untuk mereset cerita.
    @Override
    public void onShow() {
        // Memulai kembali dari adegan pertama.
        scene = 0;
        // Mengosongkan jumlah karakter terketik.
        typed = 0;
        // Mencatat ulang waktu mulai animasi.
        t0 = System.nanoTime();
        // Mengembalikan label tombol menjadi LANJUT.
        next.setText("LANJUT");
        // Menjalankan timer efek ketik.
        timer.start();
    }

    @Override public void onHide() { timer.stop(); }

    /** Menambah satu karakter teks per tick agar muncul efek mengetik. */
    private void tick() {
        // Menambah satu karakter bila teks adegan belum habis.
        if (typed < SCENES[scene][1].length()) typed++;
        // Menyegarkan tampilan agar karakter baru terlihat.
        repaint();
    }

    /** Klik pertama menyelesaikan efek ketik; klik berikutnya pindah adegan atau menutup cerita. */
    private void advance() {
        if (typed < SCENES[scene][1].length()) { typed = SCENES[scene][1].length(); repaint(); return; }
        if (scene == SCENES.length - 1) { finish(false); return; }
        // Berpindah ke adegan berikutnya.
        scene++;
        // Mengulang efek ketik dari awal.
        typed = 0;
        // Mengubah label tombol saat adegan terakhir.
        next.setText(scene == SCENES.length - 1 ? "MULAI!" : "LANJUT");
        // Menggambar ulang adegan baru.
        repaint();
    }

    /** Menghentikan timer dan memberi tahu presenter bahwa cerita selesai (dilewati atau tidak). */
    private void finish(boolean skipped) {
        // Menghentikan timer efek ketik.
        timer.stop();
        // Memberi tahu presenter bahwa cerita selesai.
        if (listener != null) listener.onStoryDone(skipped);
    }


    /** Menggambar ilustrasi adegan di atas dan kotak dialog dengan word wrap di bawah. */
    // Menimpa penggambaran layar cerita.
    @Override
    protected void paintComponent(Graphics g0) {
        // Mengubah konteks grafis menjadi Graphics2D.
        Graphics2D g = (Graphics2D) g0;
        // Mengaktifkan penggambaran tajam khas piksel.
        PixelUI.crisp(g);
        // Menghitung waktu animasi berjalan.
        float t = (System.nanoTime() - t0) / 1e9f;
        // Menyimpan area klip grafis sebelumnya.
        Shape oldClip = g.getClip();
        // Membatasi gambar adegan di bagian atas.
        g.setClip(0, 0, GameWorld.W, 410);
        // Menggambar ilustrasi adegan aktif.
        paintScene(g, scene, t);
        // Mengembalikan area klip semula.
        g.setClip(oldClip);
        // Mengatur warna bingkai pemisah.
        g.setColor(PixelUI.BORDER);
        // Menggambar bingkai pemisah adegan dan dialog.
        g.fillRect(0, 406, GameWorld.W, 244);
        // Mengatur warna latar kotak dialog.
        g.setColor(new Color(0x14231a));
        // Menggambar latar kotak dialog.
        g.fillRect(0, 410, GameWorld.W, 240);

        // Menggambar panel dialog dengan bayangan.
        PixelUI.panel(g, 24, 424, 810, 196, PixelUI.PANEL);
        // Memakai font untuk nama penutur.
        g.setFont(PixelUI.font(16));
        // Mengambil nama penutur adegan aktif.
        String name = SCENES[scene][0];
        // Menggambar label nama penutur.
        PixelUI.panel(g, 44, 410, g.getFontMetrics().stringWidth(name) + 36, 30, PixelUI.GOLD.darker());
        // Menulis nama penutur.
        PixelUI.text(g, name, 62, 431, PixelUI.TEXT);
        // Memakai font lebih besar untuk isi dialog.
        g.setFont(PixelUI.font(19));
        // Mengambil metrik font untuk lebar teks.
        FontMetrics fm = g.getFontMetrics();
        // Mengambil teks sesuai karakter terketik.
        String text = SCENES[scene][1].substring(0, typed);
        // Menentukan posisi awal dan lebar maksimum.
        int y = 474, maxW = 770;
        // Menyiapkan penampung baris berjalan.
        StringBuilder line = new StringBuilder();
        for (String word : text.split(" ", -1)) {
            if (fm.stringWidth(line + word) > maxW) { PixelUI.text(g, line.toString(), 48, y, PixelUI.TEXT); y += 30; line.setLength(0); }
            // Menambahkan kata ke baris berjalan.
            line.append(word).append(' ');
        }
        // Menggambar baris terakhir dialog.
        PixelUI.text(g, line.toString(), 48, y, PixelUI.TEXT);
        // Menampilkan penanda lanjut yang berkedip.
        if (typed >= SCENES[scene][1].length() && ((int) (t * 2)) % 2 == 0) PixelUI.text(g, "v", 800, 604, PixelUI.GOLD);
        for (int i = 0; i < SCENES.length; i++) {
            // Mewarnai indikator sesuai adegan aktif.
            g.setColor(i == scene ? PixelUI.GOLD : new Color(0x3d5a45));
            // Menggambar kotak indikator adegan.
            g.fillRect(48 + i * 22, 640 - 14, 14, 8);
        }
        // Memakai font kecil untuk petunjuk tombol.
        g.setFont(PixelUI.font(11));
        // Menulis petunjuk navigasi di bawah layar.
        PixelUI.text(g, "SPASI/ENTER lanjut  |  ESC lewati", 860, 574, new Color(0x9fc4a0));
    }

    /** Gradasi langit dari warna atas ke warna bawah. */
    private void sky(Graphics2D g, int top, int bottom) {
        for (int y = 0; y < 410; y += 10) {
            // Menghitung warna campuran setiap pita.
            g.setColor(new Color(Pix.mix(top, bottom, y / 410f)));
            // Menggambar pita langit selebar layar.
            g.fillRect(0, y, GameWorld.W, 10);
        }
    }

    /** Tanah dua warna dengan tekstur piksel acak-deterministik. */
    private void ground(Graphics2D g, int c1, int c2) {
        // Mengatur warna tanah bagian atas.
        g.setColor(new Color(c1));
        // Menggambar bidang tanah.
        g.fillRect(0, 300, GameWorld.W, 110);
        // Mengatur warna tekstur tanah.
        g.setColor(new Color(c2));
        // Menambahkan bercak tekstur berulang.
        for (int x = 0; x < GameWorld.W; x += 12) g.fillRect(x, 300 + (x * 7 % 5) * 3, 12, 6);
    }

    /** Menempatkan sprite pohon dengan titik acuan di kaki batang. */
    private void tree(Graphics2D g, int x, int y, int size, int var, int state) {
        // Menggambar pohon dengan acuan kaki batang.
        g.drawImage(Sprites.tree(size, var, state, false), Pix.snap(x) - 12 * S, Pix.snap(y) - 31 * S, null);
    }

    /** Menggambar latar dan karakter untuk tiap adegan (0..4). */
    private void paintScene(Graphics2D g, int idx, float t) {
        // Menyimpan transformasi awal adegan.
        AffineTransform id = g.getTransform();
        switch (idx) {
            case 0: {
                // Menggambar langit cerah adegan pembuka.
                sky(g, 0x7fc8f8, 0xdff3ff);
                // Mengatur warna matahari.
                g.setColor(new Color(0xfff2a0));
                // Menggambar lingkaran luar matahari.
                g.fillRect(840, 50, 60, 60);
                // Mengatur warna inti matahari.
                g.setColor(new Color(0xffd84a));
                // Menggambar inti matahari.
                g.fillRect(846, 56, 48, 48);
                // Menggambar tanah hijau hutan.
                ground(g, 0x4a9d4c, 0x56ab52);
                int[] xs = {40, 190, 330, 480, 620, 760, 900};
                // Menempatkan pohon hutan secara berjajar.
                for (int i = 0; i < xs.length; i++) tree(g, xs[i], 330 + (i % 2) * 40, 2 - i % 3, i, 0);
                // Memperbesar karakter dua kali.
                g.scale(2, 2);
                // Menyiapkan konteks piksel karakter.
                Pix p = new Pix(g);
                // Menggambar orangutan yang bergerak pelan.
                Sprites.orangutan(p.at(160 / 2, 380 / 2, false), (int) (t * 4), false);
                // Menggambar enggang yang terbang bolak-balik.
                Sprites.enggang(p.at((int) (560 + Math.sin(t) * 50) / 2, 330 / 2, false), t);
                // Menggambar macan dahan di dahan.
                Sprites.macanDahan(p.at(820 / 2, 385 / 2, true), (int) (t * 5), false);
                // Menggambar bekantan di tanah.
                Sprites.bekantan(p.at(400 / 2, 390 / 2, false), (int) (t * 4), false);
                // Mengakhiri gambar adegan pertama.
                break;
            }
            case 1: {
                // Menggambar langit senja adegan pembakar.
                sky(g, 0x2a2040, 0x8a4a4a);
                // Menggambar tanah gelap.
                ground(g, 0x2a3a2a, 0x334634);
                // Menempatkan pohon di sisi kiri.
                tree(g, 60, 320, 2, 0, 0);
                // Menempatkan pohon di sisi kanan.
                tree(g, 940, 320, 2, 1, 0);
                // Menggambar bunker Destroyer.
                g.drawImage(Sprites.bunkerDestroyer(), 20, 160, null);
                // Mengatur warna kayu bangunan.
                g.setColor(new Color(0x4a2f18));
                // Menggambar balok utama bangunan.
                g.fillRect(380, 330, 280, 18);
                // Menggambar tiang penyangga kiri.
                g.fillRect(396, 348, 12, 40);
                // Menggambar tiang penyangga kanan.
                g.fillRect(632, 348, 12, 40);
                // Mengatur warna hijau papan.
                g.setColor(new Color(0x2f9e44));
                // Menggambar papan kecil di bangunan.
                g.fillRect(420, 322, 40, 8);
                // Mengatur warna cokelat peti.
                g.setColor(new Color(0x8a6a3a));
                // Menggambar peti di dekat bangunan.
                g.fillRect(560, 310, 36, 20);
                // Memperbesar karakter dua kali.
                g.scale(2, 2);
                // Menyiapkan konteks piksel karakter.
                Pix p = new Pix(g);
                // Menggambar Destroyer pertama.
                Sprites.destroyer(p.at(330 / 2, 395 / 2, false), 0, false, false, false, t, destroyerSkin);
                // Menggambar Destroyer kedua menghadap kiri.
                Sprites.destroyer(p.at(520 / 2, 395 / 2, true), 0, false, true, false, t, destroyerSkin);
                // Menggambar Destroyer ketiga dengan animasi.
                Sprites.destroyer(p.at(720 / 2, 395 / 2, true), (int) (t * 8), true, false, false, t, destroyerSkin);
                // Mengakhiri gambar adegan kedua.
                break;
            }
            case 2: {
                // Menggambar langit membara adegan kebakaran.
                sky(g, 0x3a1a10, 0xd0602a);
                // Menggambar tanah kering bekas terbakar.
                ground(g, 0x3a3a22, 0x4a4a2a);
                int[] xs = {40, 190, 330, 480, 620, 760, 900};
                // Menggambar pohon dengan sebagian terbakar.
                for (int i = 0; i < xs.length; i++) tree(g, xs[i], 330 + (i % 2) * 40, 2 - i % 3, i, i % 4 == 3 ? 2 : 1);
                // Menyimpan transformasi sebelum efek api.
                AffineTransform a0 = g.getTransform();
                // Memperbesar efek api dua kali.
                g.scale(2, 2);
                // Menyiapkan konteks piksel efek api.
                Pix p = new Pix(g);
                // Menggambar api pada pohon yang tersisa.
                for (int i = 0; i < xs.length; i++) if (i % 4 != 3) Sprites.fire(p.at(xs[i] / 2, (350 + (i % 2) * 40) / 2, false), t + i, 1.2f);
                // Menghitung posisi api yang bergerak.
                float ax = (t * 90) % 1100 - 60;
                // Menggambar orangutan yang berlari.
                Sprites.orangutan(p.at((int) ax / 2, 395 / 2, false), (int) (t * 8), true);
                // Menggambar macan dahan yang ikut berlari.
                Sprites.macanDahan(p.at((int) ((ax + 300) % 1100 - 60) / 2, 380 / 2, false), (int) (t * 8), true);
                // Mengembalikan transformasi setelah api.
                g.setTransform(a0);
                for (int k = 0; k < 6; k++) {
                    // Mengatur warna asap dengan alpha menurun.
                    g.setColor(new Color(60, 56, 56, 140 - k * 20));
                    // Menggambar lapisan asap di bagian atas.
                    g.fillRect(0, k * 22, GameWorld.W, 22);
                }
                // Mengakhiri gambar adegan ketiga.
                break;
            }
            case 3: {
                // Menggambar langit gelap adegan pasukan Eco.
                sky(g, 0x1a2236, 0x5a4a5a);
                // Menggambar tanah abu-abu.
                ground(g, 0x6f7a84, 0x7c868f);
                // Menempatkan pohon di sisi kiri.
                tree(g, 60, 330, 2, 0, 0);
                // Menggambar bunker Eco Warrior.
                g.drawImage(Sprites.bunkerEco(), 800, 160, null);
                // Menentukan fase kedip lampu bunker.
                boolean on = ((int) (t * 3)) % 2 == 0;
                // Memilih warna lampu merah atau biru.
                g.setColor(on ? new Color(255, 60, 40, 60) : new Color(70, 140, 255, 60));
                // Menutup layar dengan lapisan warna lampu.
                g.fillRect(0, 0, GameWorld.W, 410);
                // Memperbesar karakter dua kali.
                g.scale(2, 2);
                // Menyiapkan konteks piksel karakter.
                Pix p = new Pix(g);
                // Menggambar Eco Warrior utama.
                Sprites.eco(p.at(300 / 2, 395 / 2, false), 0, false, true, false, ((int) (t * 4)) % 2 == 0, skin);
                // Menggambar tiga Eco Warrior berlari.
                for (int i = 0; i < 3; i++) Sprites.eco(p.at((int) (700 - i * 90 - (t * 60) % 60) / 2, 395 / 2, true), (int) (t * 8), true, false, false, false, skin);
                // Mengakhiri gambar adegan keempat.
                break;
            }
            default: {
                // Menggambar langit hangat adegan misi.
                sky(g, 0xf6b66a, 0xffe6a0);
                // Menggambar tanah hijau penutup.
                ground(g, 0x4a9d4c, 0x56ab52);
                String[] cap = {"PADAMKAN API", "LUMPUHKAN PELAKU", "SELAMATKAN HEWAN", "LINDUNGI HUTAN"};
                for (int i = 0; i < 4; i++) {
                    // Menghitung posisi horizontal kartu misi.
                    int cx = 40 + i * 235;
                    // Menggambar kartu misi.
                    PixelUI.panel(g, cx, 60, 215, 290, PixelUI.PANEL);
                    // Memakai font judul misi.
                    g.setFont(PixelUI.font(15));
                    // Menulis judul misi pada kartu.
                    PixelUI.textCenter(g, cap[i], cx + 108, 90, PixelUI.GOLD);
                    // Menyimpan transformasi sebelum ilustrasi.
                    AffineTransform a0 = g.getTransform();
                    // Memindahkan titik gambar ke tengah kartu.
                    g.translate(cx + 108, 250);
                    // Memperbesar ilustrasi dua kali.
                    g.scale(2, 2);
                    // Menyiapkan konteks piksel ilustrasi.
                    Pix p = new Pix(g).at(0, 0, false);
                    // Menggambar api untuk misi pemadaman.
                    if (i == 0) Sprites.fire(p, t, 1.4f);
                    // Menggambar Destroyer untuk misi penangkapan.
                    else if (i == 1) Sprites.destroyer(p, (int) (t * 8), true, false, false, t, destroyerSkin);
                    // Menggambar orangutan untuk misi penyelamatan.
                    else if (i == 2) Sprites.orangutan(p, (int) (t * 4), false);
                    else { g.setTransform(a0); tree(g, cx + 108, 300, 2, 0, 0); }
                    // Mengembalikan transformasi setelah ilustrasi.
                    g.setTransform(a0);
                }
                // Mengakhiri gambar adegan penutup.
                break;
            }
        }
        // Mengembalikan transformasi grafis semula.
        g.setTransform(id);
    }
}
