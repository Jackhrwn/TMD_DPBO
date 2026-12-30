// Menetapkan paket tampilan untuk cutscene akhir permainan.
package ecowarrior.view;

// Mengimpor model hewan untuk menampilkan satwa yang diselamatkan.
import ecowarrior.model.Animal;
// Mengimpor data dunia permainan untuk ukuran kanvas dan panggung.
import ecowarrior.model.GameWorld;

// Mengimpor aksi abstrak untuk menangani pintasan papan ketik.
import javax.swing.AbstractAction;
// Mengimpor panel dasar sebagai fondasi tampilan ending.
import javax.swing.JPanel;
// Mengimpor representasi tombol untuk pemetaan input.
import javax.swing.KeyStroke;
// Mengimpor timer untuk menggerakkan animasi secara berkala.
import javax.swing.Timer;
// Mengimpor kelas warna untuk palet visual cutscene.
import java.awt.Color;
// Mengimpor dimensi untuk mengunci ukuran panel.
import java.awt.Dimension;
// Mengimpor metrik huruf untuk perhitungan lebar teks dialog.
import java.awt.FontMetrics;
// Mengimpor konteks grafis dasar untuk melukis komponen.
import java.awt.Graphics;
// Mengimpor konteks grafis tingkat lanjut untuk transformasi dan bentuk.
import java.awt.Graphics2D;
// Mengimpor bentuk area untuk menyimpan dan memulihkan klip gambar.
import java.awt.Shape;
// Mengimpor event aksi dari pintasan papan ketik.
import java.awt.event.ActionEvent;
// Mengimpor adapter mouse agar hanya klik yang relevan ditangani.
import java.awt.event.MouseAdapter;
// Mengimpor data event mouse saat pemain mengklik layar.
import java.awt.event.MouseEvent;
// Mengimpor transformasi affine untuk menyimpan posisi gambar.
import java.awt.geom.AffineTransform;
// Mengimpor daftar dinamis untuk menyalin data satwa.
import java.util.ArrayList;
// Mengimpor antarmuka daftar untuk data satwa terselamatkan.
import java.util.List;

// Mengimpor satuan piksel skala agar ukuran sprite konsisten.
import static ecowarrior.view.Pix.S;

/**
 * Cutscene Ending Story setelah Game Over:
 * - Adegan 1: Kegagalan pemain (sosok Presiden Prabowo tertawa satir di tengah hutan terbakar).
 * - Adegan 2: Suasana surga yang damai bersama hewan-hewan yang berhasil diselamatkan pemain.
 * Menyediakan transisi halus antaradegan serta tombol Skip menuju halaman Result Game.
 */
public class EndingView extends JPanel implements IEndingView {
    /** Teks tetap untuk Adegan 1 dan nama penutur Adegan 2. */
    // Menyimpan nama penutur pada adegan kegagalan.
    private static final String SCENE1_SPEAKER = "PRABOWO";
    // Menyimpan kalimat tawa khas pada adegan pertama.
    private static final String SCENE1_DIALOG = "\"Hahahaha...!\"";
    // Menyimpan narasi pendukung yang muncul setelah dialog pertama.
    private static final String SCENE1_SUB = "(Prabowo tertawa melihat usaha pemain yang sia-sia.)";
    // Menyimpan nama penutur untuk adegan surga.
    private static final String SCENE2_SPEAKER = "PARA SATWA";

    /** Fase transisi cutscene. */
    private enum Phase { FADE_IN, PLAYING, FADE_OUT }

    // Menyimpan pendengar yang menerima sinyal selesainya cutscene.
    private Listener listener;
    // Menyimpan nama pemain dengan nilai awal yang aman.
    private String username = "Eco Warrior";
    // Menampung daftar satwa yang berhasil diselamatkan pemain.
    private List<Animal.Type> rescuedAnimals = List.of();

    /** Indeks adegan: 0 = kegagalan, 1 = surga. */
    // Menandai adegan yang sedang ditampilkan.
    private int scene;

    /** Jumlah karakter dialog yang sudah diketik. */
    // Mencatat banyaknya karakter dialog yang sudah muncul.
    private int typed;

    /** Fase transisi dan nilai fade (1 = tertutup penuh, 0 = terlihat penuh). */
    // Menyimpan fase transisi yang sedang berlangsung.
    private Phase phase = Phase.FADE_IN;
    // Menyimpan tingkat kegelapan atau cahaya pada lapisan transisi.
    private float fade = 1f;
    // Mencatat waktu mulai untuk menghitung animasi berbasis detik.
    private long t0 = System.nanoTime();

    /** Timer animasi ketik dan fade. */
    // Menjalankan pembaruan animasi setiap tiga puluh tiga milidetik.
    private final Timer timer = new Timer(33, e -> tick());
    // Tombol untuk melanjutkan dialog atau berpindah adegan.
    private final PixelUI.PixelButton nextBtn = new PixelUI.PixelButton("LANJUT", new Color(0x3f9a4a));
    // Tombol untuk melewati seluruh cutscene menuju hasil.
    private final PixelUI.PixelButton skipBtn = new PixelUI.PixelButton("SKIP >>", new Color(0x8a5a2e));

    /** Menyiapkan tombol navigasi dan binding SPASI/ENTER/ESC. */
    public EndingView() {
        // Menonaktifkan pengaturan tata letak otomatis agar posisi tombol presisi.
        setLayout(null);
        // Menyamakan ukuran panel dengan kanvas permainan.
        setPreferredSize(new Dimension(GameWorld.W, GameWorld.H));

        // Menempatkan tombol lewati di sudut kanan atas.
        skipBtn.setBounds(850, 14, 134, 44);
        // Menghubungkan tombol lewati dengan penyelesaian cutscene.
        skipBtn.addActionListener(e -> finish());
        // Memasang tombol lewati ke dalam panel.
        add(skipBtn);

        // Menempatkan tombol lanjut di sudut kanan bawah.
        nextBtn.setBounds(850, 586, 134, 50);
        // Menghubungkan tombol lanjut dengan fungsi kemajuan cerita.
        nextBtn.addActionListener(e -> advance());
        // Memasang tombol lanjut ke dalam panel.
        add(nextBtn);

        addMouseListener(new MouseAdapter() {
            // Mengganti perilaku klik mouse untuk memajukan dialog.
            @Override
            public void mousePressed(MouseEvent e) {
                // Memajukan cerita hanya ketika klik terjadi di area bawah layar.
                if (e.getY() > 410) advance();
            }
        });

        // Memetakan tombol spasi sebagai pintasan lanjut.
        getInputMap(WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke("SPACE"), "nextEnding");
        // Memetakan tombol enter sebagai pintasan lanjut juga.
        getInputMap(WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke("ENTER"), "nextEnding");
        // Memetakan tombol escape untuk melewati cutscene.
        getInputMap(WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke("ESCAPE"), "skipEnding");
        getActionMap().put("nextEnding", new AbstractAction() {
            @Override public void actionPerformed(ActionEvent e) { advance(); }
        });
        getActionMap().put("skipEnding", new AbstractAction() {
            @Override public void actionPerformed(ActionEvent e) { finish(); }
        });
    }

    // Mengganti metode pemasangan listener dari antarmuka tampilan.
    @Override
    public void setListener(Listener l) {
        // Menyimpan referensi listener agar dapat dipanggil nanti.
        this.listener = l;
    }

    /** Menerima username pemain dan daftar satwa terselamatkan untuk ditampilkan pada Adegan 2. */
    // Mengganti metode pengisian data ending dari antarmuka.
    @Override
    public void setEndingData(String username, List<Animal.Type> rescuedAnimals) {
        // Membersihkan nama pengguna dari spasi berlebih dan nilai kosong.
        String clean = username == null ? "" : username.trim();
        // Memakai nama bawaan ketika pemain tidak mengisi username.
        this.username = clean.isEmpty() ? "Eco Warrior" : clean;
        // Menyalin daftar satwa agar aman dari perubahan luar.
        this.rescuedAnimals = rescuedAnimals == null ? List.of() : new ArrayList<>(rescuedAnimals);
    }

    // Mengganti metode persiapan saat halaman mulai ditampilkan.
    @Override
    public void onShow() {
        // Mengembalikan cutscene ke adegan kegagalan.
        scene = 0;
        // Mengosongkan progres ketik dialog.
        typed = 0;
        // Memulai cutscene dengan efek fade in.
        phase = Phase.FADE_IN;
        // Mengatur layar tertutup penuh sebelum memudar.
        fade = 1f;
        // Memperbarui waktu acuan animasi untuk sesi baru.
        t0 = System.nanoTime();
        // Mengembalikan label tombol lanjut ke teks awal.
        nextBtn.setText("LANJUT");
        // Menjalankan timer agar animasi bergerak.
        timer.start();
    }

    // Mengganti metode pembersihan saat halaman disembunyikan.
    @Override
    public void onHide() {
        // Menghentikan timer agar tidak ada animasi saat tidak terlihat.
        timer.stop();
    }

    /** Mengembalikan teks dialog sesuai adegan aktif dan menyisipkan username pemain otomatis. */
    private String currentDialog() {
        // Memilih dialog tawa khusus untuk adegan kegagalan.
        if (scene == 0) return SCENE1_DIALOG;
        // Menyusun ucapan terima kasih dengan nama pemain pada adegan surga.
        return "\"No effort is ever wasted. Thank you, " + username + ", for saving us.\"";
    }

    /** Memperbarui efek ketik dan transisi fade halus antaradegan. */
    private void tick() {
        if (phase == Phase.FADE_IN) {
            // Mengurangi kegelapan secara bertahap saat fase fade in.
            fade = Math.max(0f, fade - 0.06f);
            // Berpindah ke fase bermain ketika layar sudah terlihat penuh.
            if (fade <= 0f) phase = Phase.PLAYING;
        } else if (phase == Phase.FADE_OUT) {
            // Menambah kegelapan secara bertahap saat fase fade out.
            fade = Math.min(1f, fade + 0.07f);
            if (fade >= 1f) {
                if (scene == 0) {
                    // Masuk ke Adegan 2 dengan transisi cahaya surga yang lembut
                    // Berpindah ke adegan surga setelah transisi selesai.
                    scene = 1;
                    // Mengulang efek ketik untuk dialog adegan kedua.
                    typed = 0;
                    // Mengubah label tombol menjadi penuju halaman hasil.
                    nextBtn.setText("HASIL >>");
                    // Memudarkan adegan baru agar muncul dengan halus.
                    phase = Phase.FADE_IN;
                } else {
                    // Menutup cutscene ketika adegan terakhir selesai.
                    finish();
                    // Menghentikan pemrosesan tick setelah cutscene berakhir.
                    return;
                }
            }
        } else {
            // Mengambil dialog lengkap untuk animasi ketik.
            String full = currentDialog();
            // Menambah satu karakter dialog selama animasi mengetik berjalan.
            if (typed < full.length()) typed++;
        }
        // Meminta panel digambar ulang dengan progres terbaru.
        repaint();
    }

    /** Menuntaskan teks ketik yang sedang berjalan, atau memulai transisi ke adegan berikutnya / Result Game. */
    private void advance() {
        // Mengabaikan perintah lanjut ketika transisi masih berlangsung.
        if (phase != Phase.PLAYING) return;
        // Mengambil teks dialog yang sedang aktif.
        String full = currentDialog();
        if (typed < full.length()) {
            // Menampilkan seluruh dialog seketika saat pemain ingin mempercepat.
            typed = full.length();
            // Memperbarui tampilan agar teks langsung lengkap.
            repaint();
            // Menghentikan proses lanjut karena teks baru saja dituntaskan.
            return;
        }
        // Mulai transisi fade out sebelum berpindah ke adegan berikutnya atau Result Game
        // Memulai transisi keluar menuju adegan berikutnya.
        phase = Phase.FADE_OUT;
    }

    /** Menghentikan animasi cutscene dan memberi tahu AppFlow untuk membuka halaman Result Game. */
    private void finish() {
        // Menghentikan animasi sebelum halaman hasil dibuka.
        timer.stop();
        // Memberi tahu presenter bahwa cutscene telah selesai.
        if (listener != null) listener.onEndingDone();
    }

    // ------------------------------------------------------------------ gambar

    /** Menggambar adegan aktif, kotak dialog, indikator progres, dan lapisan fade. */
    // Mengganti metode penggambaran komponen panel.
    @Override
    protected void paintComponent(Graphics g0) {
        // Mengubah konteks grafis menjadi Graphics2D untuk transformasi.
        Graphics2D g = (Graphics2D) g0;
        // Mengaktifkan penggambaran tajam khas gaya piksel.
        PixelUI.crisp(g);
        // Menghitung waktu berjalan untuk animasi adegan.
        float t = (System.nanoTime() - t0) / 1e9f;

        // Menyimpan area klip sebelum adegan digambar.
        Shape oldClip = g.getClip();
        // Membatasi gambar adegan pada bagian atas layar.
        g.setClip(0, 0, GameWorld.W, 410);
        // Memilih penggambaran adegan gagal atau surga sesuai indeks.
        if (scene == 0) paintSceneFailure(g, t);
        // Menggambar suasana surga untuk adegan kedua.
        else paintSceneHeaven(g, t);
        // Memulihkan area klip semula sebelum menggambar antarmuka.
        g.setClip(oldClip);

        // Kotak dialog bawah (konsisten dengan StoryView)
        // Mewarnai pembatas antara panggung dan kotak dialog.
        g.setColor(PixelUI.BORDER);
        // Mengisi bagian atas kotak dialog dengan warna batas.
        g.fillRect(0, 406, GameWorld.W, 244);
        // Menyiapkan warna latar gelap untuk kotak dialog.
        g.setColor(new Color(0x14231a));
        // Mengisi badan kotak dialog dengan latar hijau gelap.
        g.fillRect(0, 410, GameWorld.W, 240);

        // Menggambar panel dialog dengan warna sesuai suasana adegan.
        PixelUI.panel(g, 24, 424, 810, 196, scene == 0 ? new Color(0x2a1b1b) : PixelUI.PANEL);
        // Memakai huruf piksel berukuran sedang untuk label penutur.
        g.setFont(PixelUI.font(16));
        // Menentukan nama penutur berdasarkan adegan aktif.
        String speaker = scene == 0 ? SCENE1_SPEAKER : SCENE2_SPEAKER;
        // Memilih warna lencana penutur yang sesuai suasana.
        Color badgeBg = scene == 0 ? new Color(0x8a2e2e) : PixelUI.GOLD.darker();
        // Menggambar lencana nama penutur di atas panel dialog.
        PixelUI.panel(g, 44, 410, g.getFontMetrics().stringWidth(speaker) + 36, 30, badgeBg);
        // Menuliskan nama penutur di dalam lencana.
        PixelUI.text(g, speaker, 62, 431, PixelUI.TEXT);

        // Teks dialog dengan efek ketik dan word wrap
        // Mengambil teks dialog lengkap untuk ditampilkan bertahap.
        String full = currentDialog();
        // Memotong dialog sesuai jumlah karakter yang sudah diketik.
        String visibleText = full.substring(0, Math.min(typed, full.length()));
        // Mengatur ukuran huruf dialog berbeda untuk tiap adegan.
        g.setFont(PixelUI.font(scene == 0 ? 28 : 20));
        // Mengambil metrik huruf untuk menghitung lebar kata.
        FontMetrics fm = g.getFontMetrics();
        // Menentukan posisi vertikal awal baris dialog.
        int y = scene == 0 ? 484 : 478;
        // Menetapkan lebar maksimum agar teks tidak keluar panel.
        int maxW = 766;
        // Menyusun kata-kata menjadi baris yang muat di panel.
        StringBuilder line = new StringBuilder();
        for (String word : visibleText.split(" ", -1)) {
            if (fm.stringWidth(line + word) > maxW) {
                // Menggambar baris penuh sebelum melanjutkan ke baris berikutnya.
                PixelUI.text(g, line.toString(), 48, y, scene == 0 ? new Color(0xffc966) : PixelUI.TEXT);
                // Menurunkan posisi untuk baris teks selanjutnya.
                y += 32;
                // Mengosongkan penampung baris setelah dicetak.
                line.setLength(0);
            }
            // Menambahkan kata dan spasi ke baris yang sedang disusun.
            line.append(word).append(' ');
        }
        // Mencetak baris terakhir dari dialog yang terlihat.
        PixelUI.text(g, line.toString(), 48, y, scene == 0 ? new Color(0xffc966) : PixelUI.TEXT);

        // Keterangan narasi pada Adegan 1 setelah teks dialog selesai diketik
        if (scene == 0 && typed >= full.length()) {
            // Memakai huruf kecil untuk keterangan narasi tambahan.
            g.setFont(PixelUI.font(15));
            // Menampilkan narasi satir setelah dialog pertama selesai.
            PixelUI.text(g, SCENE1_SUB, 48, 542, new Color(0xe0b4b4));
        } else if (scene == 1 && typed >= full.length()) {
            // Memakai huruf kecil untuk keterangan jumlah satwa.
            g.setFont(PixelUI.font(13));
            // Menyiapkan teks tambahan pada adegan surga.
            String sub = rescuedAnimals.isEmpty()
                    // Memilih pesan damai ketika tidak ada satwa yang terselamatkan.
                    ? "Hutan tetap mengingat setiap perjuanganmu untuk melindunginya."
                    // Menyebutkan jumlah satwa yang hidup tenang di surga.
                    : rescuedAnimals.size() + " satwa yang kamu selamatkan hidup damai dan berterima kasih padamu.";
            // Menggambar keterangan tambahan di bawah dialog.
            PixelUI.text(g, sub, 48, 560, new Color(0xb9d8b0));
        }

        if (typed >= full.length() && ((int) (t * 2)) % 2 == 0) {
            // Menampilkan penanda berkedip bahwa dialog siap dilanjutkan.
            PixelUI.text(g, "v", 800, 604, PixelUI.GOLD);
        }

        // Indikator progres 2 adegan di kiri bawah
        for (int i = 0; i < 2; i++) {
            // Mewarnai indikator adegan aktif dengan emas.
            g.setColor(i == scene ? PixelUI.GOLD : new Color(0x3d5a45));
            // Menggambar kotak indikator untuk setiap adegan.
            g.fillRect(48 + i * 26, 640 - 14, 18, 8);
        }
        // Memakai huruf sangat kecil untuk petunjuk kontrol.
        g.setFont(PixelUI.font(10));
        // Menampilkan petunjuk tombol lanjut di sisi kanan.
        PixelUI.textCenter(g, "SPASI/ENTER lanjut", 917, 560, new Color(0x9fc4a0));
        // Menampilkan petunjuk tombol lewati di bawahnya.
        PixelUI.textCenter(g, "ESC lewati", 917, 574, new Color(0x9fc4a0));

        // Lapisan transisi fade halus (gelap di adegan 1, cahaya putih-emas saat masuk ke surga)
        if (fade > 0f) {
            // Menentukan warna lapisan transisi sesuai adegan tujuan.
            Color transColor = scene == 1
                    // Memakai cahaya putih keemasan saat masuk ke adegan surga.
                    ? new Color(255, 248, 220, Math.min(255, Math.round(fade * 255)))
                    // Memakai warna gelap saat berpindah dari adegan kegagalan.
                    : new Color(10, 8, 12, Math.min(255, Math.round(fade * 255)));
            // Menerapkan warna transisi yang telah dipilih.
            g.setColor(transColor);
            // Menutup seluruh layar dengan lapisan transisi.
            g.fillRect(0, 0, GameWorld.W, GameWorld.H);
        }
    }

    /** Adegan 1: Latar hutan terbakar yang dramatis & sosok Presiden Prabowo tertawa satir. */
    private void paintSceneFailure(Graphics2D g, float t) {
        // Melukis langit merah gelap untuk suasana hutan terbakar.
        sky(g, 0x1a090c, 0x9c321c);

        // Bulan merah dramatis
        // Mewarnai bayangan bulan dengan merah transparan.
        g.setColor(new Color(220, 70, 45, 70));
        // Menggambar lingkar luar bulan merah.
        g.fillRect(104, 44, 84, 84);
        // Memilih warna merah menyala untuk bulan.
        g.setColor(new Color(0xe85a3a));
        // Menggambar inti bulan yang dramatis.
        g.fillRect(114, 54, 64, 64);

        // Tanah hangus
        // Menggambar tanah hangus berwarna gelap.
        ground(g, 0x261a18, 0x382420);

        // Pepohonan terbakar di kejauhan
        int[] xs = {65, 190, 315, 710, 840, 940};
        for (int i = 0; i < xs.length; i++) {
            // Menentukan kondisi pohon yang terbakar atau masih berdiri.
            int state = (i % 3 == 0) ? 2 : 1;
            // Menempatkan pohon-pohon terbakar di latar belakang.
            g.drawImage(Sprites.tree(2 - (i % 2), i, state, true), Pix.snap(xs[i]) - 12 * S, Pix.snap(335 + (i % 2) * 28) - 31 * S, null);
        }
        // Menyimpan transformasi sebelum memperbesar api.
        AffineTransform a0 = g.getTransform();
        // Memperbesar gambar agar efek api terlihat jelas.
        g.scale(2, 2);
        // Membuat pembantu piksel untuk menggambar api.
        Pix pf = new Pix(g);
        for (int i = 0; i < xs.length; i++) {
            if (i % 3 != 0) {
                // Menambahkan kobaran api pada pohon tertentu.
                Sprites.fire(pf.at(xs[i] / 2, (355 + (i % 2) * 28) / 2, false), t + i, 1.1f);
            }
        }
        // Mengembalikan transformasi ke keadaan semula.
        g.setTransform(a0);

        // Efek asap dramatis melayang
        for (int i = 0; i < 8; i++) {
            // Menghitung posisi asap yang bergerak perlahan.
            int sx = (int) ((i * 145 + t * 24) % (GameWorld.W + 80)) - 40;
            // Menentukan ketinggian asap berdasarkan indeks.
            int sy = 40 + (i % 3) * 38;
            // Memakai warna abu transparan untuk asap.
            g.setColor(new Color(35, 22, 22, 95));
            // Menggambar gumpalan asap di langit.
            g.fillRect(sx, sy, 90, 20);
        }

        // Podium/balkon gelap tempat Prabowo berdiri tertawa
        // Menyiapkan warna kayu gelap untuk podium.
        g.setColor(new Color(0x3a2618));
        // Menggambar badan podium tempat tokoh berdiri.
        g.fillRect(390, 336, 220, 74);
        // Memilih warna kayu lebih terang untuk permukaan podium.
        g.setColor(new Color(0x5a3c24));
        // Menggambar garis atas podium.
        g.fillRect(382, 330, 236, 12);
        // Memakai warna emas untuk emblem pada podium.
        g.setColor(new Color(0xf2b632));
        // Menggambar emblem persegi di depan podium.
        g.fillRect(468, 354, 64, 24);

        // Sosok pixel art Presiden Prabowo sedang tertawa terbahak-bahak
        // Menyimpan transformasi sebelum menggambar tokoh.
        AffineTransform old = g.getTransform();
        // Memindahkan titik gambar ke posisi tokoh.
        g.translate(500, 330);
        // Memperbesar sprite tokoh agar menonjol.
        g.scale(3, 3);
        // Menggambar tokoh tertawa dengan animasi mulut.
        drawPrabowoLaughing(new Pix(g).at(0, 0, false), t);
        // Memulihkan transformasi setelah tokoh selesai digambar.
        g.setTransform(old);

        // Teks tawa melayang di kiri-kanan tokoh
        // Mengatur gerakan naik turun teks tawa.
        int bob = ((int) (t * 6)) % 2 == 0 ? 0 : -6;
        // Memakai huruf berukuran lebih besar untuk tulisan tawa.
        g.setFont(PixelUI.font(18));
        // Menuliskan seruan tawa di sisi kiri tokoh.
        PixelUI.text(g, "HA!", 366, 174 + bob, new Color(0xffd23f));
        // Menuliskan seruan tawa di sisi kanan tokoh.
        PixelUI.text(g, "HAHA!", 598, 156 - bob, new Color(0xff9a4a));
    }

    /** Menggambar pixel art Presiden Prabowo mengenakan peci & jas/safari sedang tertawa. */
    private void drawPrabowoLaughing(Pix p, float t) {
        int laugh = ((int) (t * 8)) & 1; // 0 = mulut buka sedang, 1 = mulut buka lebar & bahu naik
        // Menggeser tubuh tokoh mengikuti animasi tawa.
        int u = -laugh;

        // Kaki/celana hitam berdiri di belakang podium
        // Menggambar kaki kiri tokoh dengan celana gelap.
        p.r(0x181a22, -4, -6, 3, 6);
        // Menggambar kaki kanan tokoh dengan warna senada.
        p.r(0x181a22, 1, -6, 3, 6);

        // Jas / safari cokelat-abu resmi & kemeja putih + dasi merah
        // Membentuk jas tokoh dengan warna abu kebiruan.
        p.r(0x222630, -6, -18 + u, 12, 12);
        // Menambahkan sisi gelap pada jas agar bervolume.
        p.r(0x161922, 4, -18 + u, 2, 12);
        // Kerah putih & dasi merah
        // Menggambar kerah putih pada kemeja tokoh.
        p.r(0xf4f4ee, -2, -18 + u, 4, 4);
        // Menambahkan dasi merah di tengah kerah.
        p.r(0xc62d2d, -1, -17 + u, 2, 6);
        // Lencana emas kecil di dada kiri
        // Menaruh lencana emas kecil di dada tokoh.
        p.r(0xf2b632, 2, -15 + u, 2, 2);

        // Tangan kanan berkacak pinggang, tangan kiri terangkat saat tertawa
        // Menggambar lengan kanan yang berkacak pinggang.
        p.r(0x222630, -9, -16 + u, 3, 7);
        // Menambahkan tangan kanan di ujung lengan.
        p.r(0xe0aa7a, -8, -10 + u, 2, 2);
        // Menggambar lengan kiri yang terangkat saat tertawa.
        p.r(0x222630, 6, -19 + u * 2, 3, 6);
        // Menambahkan tangan kiri yang ikut bergerak.
        p.r(0xe0aa7a, 7, -21 + u * 2, 2, 2);

        // Kepala & leher
        // Membentuk wajah tokoh dengan warna kulit.
        p.r(0xe0aa7a, -4, -26 + u, 8, 8);
        // Menambahkan bayangan telinga kiri.
        p.r(0xd19462, -5, -24 + u, 1, 3);
        // Menambahkan bayangan telinga kanan.
        p.r(0xd19462, 4, -24 + u, 1, 3);

        // Rambut sisi & peci hitam khas Presiden Indonesia
        // Menggambar garis rambut di atas wajah.
        p.r(0x2b2b32, -4, -27 + u, 8, 2);
        // Membentuk peci hitam khas tokoh.
        p.r(0x111116, -4, -31 + u, 8, 4);
        // Memberi aksen terang pada bagian peci.
        p.r(0x282832, -3, -31 + u, 4, 1);

        // Mata menyipit senang saat tertawa & alis tegas
        // Menggambar mata kiri yang menyipit gembira.
        p.r(0x1b1b20, -3, -24 + u, 2, 1);
        // Menggambar mata kanan yang menyipit gembira.
        p.r(0x1b1b20, 1, -24 + u, 2, 1);
        // Menambahkan garis bawah mata kiri.
        p.r(0x111111, -3, -23 + u, 2, 1);
        // Menambahkan garis bawah mata kanan.
        p.r(0x111111, 1, -23 + u, 2, 1);

        // Mulut tertawa lebar (beranimasi membuka & menutup cepat)
        if (laugh == 1) {
            // Menggambar mulut terbuka lebar saat tawa memuncak.
            p.r(0x6b1414, -2, -21 + u, 4, 3);
            // Menampilkan gigi putih di dalam mulut.
            p.r(0xffffff, -2, -21 + u, 4, 1);
        } else {
            // Menggambar mulut terbuka sedang pada fase tawa lain.
            p.r(0x6b1414, -2, -21 + u, 4, 2);
            // Menambahkan kilau gigi pada mulut yang lebih kecil.
            p.r(0xffffff, -1, -21 + u, 2, 1);
        }
    }

    /** Adegan 2: Suasana surga yang indah & damai dengan hewan-hewan yang berhasil diselamatkan pemain. */
    private void paintSceneHeaven(Graphics2D g, float t) {
        // Langit surga biru cerah lembut ke keemasan
        // Melukis langit biru cerah menuju keemasan.
        sky(g, 0x6ec6ff, 0xfff3c4);

        // Pancaran sinar surga diagonal dari tengah atas
        // Memakai cahaya kuning transparan untuk pancaran surga.
        g.setColor(new Color(255, 250, 210, 42));
        for (int i = -1; i <= 1; i++) {
            // Menentukan titik awal setiap berkas cahaya.
            int topX = 470 + i * 75;
            g.fillPolygon(new int[]{topX, topX + 55, topX + 190 + i * 70, topX + 90 + i * 70},
                    new int[]{0, 0, 410, 410}, 4);
        }

        // Matahari / cahaya surga keemasan di tengah atas
        // Menyiapkan aura keemasan di sekitar matahari.
        g.setColor(new Color(255, 246, 180, 90));
        // Menggambar lapisan luar cahaya surga.
        g.fillRect(436, 18, 128, 128);
        // Memilih warna kuning terang untuk inti cahaya.
        g.setColor(new Color(255, 240, 150));
        // Menggambar lapisan tengah matahari.
        g.fillRect(460, 42, 80, 80);
        // Memakai warna hampir putih untuk pusat sinar.
        g.setColor(new Color(255, 252, 220));
        // Menggambar inti matahari yang paling terang.
        g.fillRect(474, 56, 52, 52);

        // Awan putih lembut bergerak pelan
        int[] cloudXs = {90, 290, 650, 840};
        int[] cloudYs = {68, 118, 76, 132};
        for (int i = 0; i < cloudXs.length; i++) {
            // Menghitung posisi awan yang bergeser pelan.
            int cx = (int) ((cloudXs[i] + t * (10 + i * 2)) % (GameWorld.W + 140)) - 70;
            // Menentukan ketinggian awan dari data tetap.
            int cy = cloudYs[i];
            // Memakai putih lembut untuk awan.
            g.setColor(new Color(255, 255, 255, 215));
            // Menggambar badan awan berbentuk persegi panjang.
            g.fillRect(cx, cy, 88, 22);
            // Menambahkan bagian atas awan agar terlihat bergelombang.
            g.fillRect(cx + 16, cy - 12, 52, 16);
        }

        // Padang rumput surga hijau cerah & bunga warna-warni
        // Menggambar padang rumput hijau cerah.
        ground(g, 0x68c468, 0x82dc74);
        int[] flowerCols = {0xfff07a, 0xff9ec4, 0xffffff, 0x9be7ff};
        for (int i = 0; i < 24; i++) {
            // Menentukan posisi horizontal bunga secara berpola.
            int fx = 36 + (i * 41) % (GameWorld.W - 72);
            // Menentukan posisi vertikal bunga di padang.
            int fy = 314 + (i * 29) % 80;
            // Memilih warna bunga berdasarkan indeks.
            g.setColor(new Color(flowerCols[i % flowerCols.length]));
            // Menggambar kelopak bunga kecil.
            g.fillRect(fx, fy, 6, 6);
        }

        // Pohon rindang asri di tepi kiri & kanan
        // Menempatkan pohon rindang di sisi kiri.
        g.drawImage(Sprites.tree(2, 0, 0, false), Pix.snap(60) - 12 * S, Pix.snap(336) - 31 * S, null);
        // Menempatkan pohon rindang di sisi kanan.
        g.drawImage(Sprites.tree(2, 1, 0, false), Pix.snap(940) - 12 * S, Pix.snap(336) - 31 * S, null);

        // Kilau cahaya surga & hati melayang
        for (int i = 0; i < 14; i++) {
            // Menghitung fase kilau yang naik secara berkala.
            float phase = (t * 0.6f + i * 0.23f) % 1f;
            // Menentukan posisi horizontal kilau cahaya.
            int sx = 80 + (i * 67) % 840;
            // Menghitung posisi vertikal kilau yang melayang naik.
            int sy = 360 - (int) (phase * 290);
            // Menghitung transparansi kilau sesuai fase.
            int alpha = (int) ((1f - phase) * 190);
            // Menerapkan warna keemasan dengan alpha tertentu.
            g.setColor(new Color(255, 245, 160, Math.max(0, alpha)));
            // Menggambar garis vertikal kilau.
            g.fillRect(sx - 1, sy - 4, 3, 9);
            // Menggambar garis horizontal untuk membentuk bintang.
            g.fillRect(sx - 4, sy - 1, 9, 3);
        }

        // Tampilkan hewan-hewan yang berhasil diselamatkan pemain dengan animasi bahagia
        // Menampilkan satwa yang diselamatkan di padang surga.
        paintRescuedAnimalsInHeaven(g, t);
    }

    /** Menggambar jajaran hewan yang berhasil diselamatkan pemain dengan lompatan bahagia di padang surga. */
    private void paintRescuedAnimalsInHeaven(Graphics2D g, float t) {
        if (rescuedAnimals.isEmpty()) {
            // Jika belum ada hewan yang sempat diselamatkan, tampilkan kupu-kupu damai di padang surga
            int[] cols = {0xf6e05a, 0xff8fb1, 0x8fd0ff, 0xffffff};
            for (int i = 0; i < 8; i++) {
                // Menghitung posisi kupu-kupu dengan gerakan sinus.
                int bx = Pix.snap(220 + i * 75 + (float) Math.sin(t * 1.4 + i) * 20);
                // Menentukan ketinggian kupu-kupu yang berayun.
                int by = Pix.snap(270 + (i % 3) * 28 + (float) Math.cos(t * 2 + i) * 10);
                // Mengatur naik turunnya sayap kupu-kupu.
                boolean up = ((int) (t * 6 + i)) % 2 == 0;
                // Memilih warna sayap dari palet yang tersedia.
                g.setColor(new Color(cols[i % cols.length]));
                // Menggambar sayap kiri sesuai fase kepakan.
                g.fillRect(bx, by + (up ? 0 : S), S, up ? 2 * S : S);
                // Menggambar sayap kanan dengan gerakan serupa.
                g.fillRect(bx + 2 * S, by + (up ? 0 : S), S, up ? 2 * S : S);
            }
            // Menghentikan penggambaran satwa karena tidak ada data.
            return;
        }

        // Membatasi jumlah satwa yang ditampilkan agar rapi.
        int shown = Math.min(rescuedAnimals.size(), 12);
        // Menentukan banyaknya satwa dalam satu baris.
        int perRow = Math.min(6, shown);
        // Menghitung jumlah baris yang diperlukan.
        int rows = (shown + perRow - 1) / perRow;
        // Menyimpan transformasi sebelum menggambar setiap satwa.
        AffineTransform old = g.getTransform();

        for (int i = 0; i < shown; i++) {
            // Menentukan indeks baris satwa.
            int r = i / perRow;
            // Menentukan indeks kolom satwa.
            int c = i % perRow;
            // Menghitung jumlah satwa pada baris yang sedang diproses.
            int countInRow = (r == rows - 1) ? (shown - r * perRow) : perRow;
            // Menghitung jarak antar satwa agar muat di layar.
            int spacing = Math.min(130, 740 / Math.max(1, countInRow));
            // Menentukan titik awal baris agar susunan terpusat.
            int rowStartX = 500 - (countInRow - 1) * spacing / 2;
            // Menghitung posisi horizontal satwa saat ini.
            int ax = rowStartX + c * spacing;
            // Menentukan garis dasar ketinggian satwa.
            int baseY = rows == 1 ? 378 : (r == 0 ? 344 : 390);
            // Menghitung lompatan kecil untuk animasi bahagia.
            int hop = (int) Math.abs(Math.sin(t * 4.5 + i * 0.9) * 8);

            // Memindahkan titik gambar ke posisi satwa.
            g.translate(ax, baseY - hop);
            // Memperbesar sprite satwa agar mudah terlihat.
            g.scale(2, 2);
            // Membalik arah hadap satwa pada separuh kanan.
            boolean faceLeft = i >= shown / 2;
            // Menggambar satwa yang berhasil diselamatkan.
            Sprites.animal(new Pix(g).at(0, 0, faceLeft), rescuedAnimals.get(i), (int) (t * 6) + i, true, t);
            // Mengembalikan transformasi sebelum menggambar efek berikutnya.
            g.setTransform(old);

            // Hati kecil bahagia melayang di atas kepala tiap hewan
            // Menentukan posisi horizontal hati di atas satwa.
            int hx = ax - 5;
            // Menyesuaikan ketinggian hati untuk satwa terbang.
            int heartLift = rescuedAnimals.get(i).flying ? 96 : 82;
            // Menghitung posisi hati yang melayang naik turun.
            int hy = baseY - heartLift - hop - (int) (Math.sin(t * 3 + i) * 4);
            // Menggambar hati sebagai tanda kasih sayang.
            drawHeart(g, hx, hy, new Color(255, 110, 150, 220));
        }

        if (rescuedAnimals.size() > shown) {
            // Memakai huruf kecil untuk keterangan tambahan.
            g.setFont(PixelUI.font(12));
            // Memberi tahu jumlah satwa lain yang tidak muat ditampilkan.
            PixelUI.textCenter(g, "+" + (rescuedAnimals.size() - shown) + " satwa lainnya", 500, 312, PixelUI.GOLD);
        }
    }

    /** Hati pixel kecil sebagai efek kasih sayang di Adegan 2. */
    private static void drawHeart(Graphics2D g, int x, int y, Color col) {
        // Menerapkan warna hati yang diberikan.
        g.setColor(col);
        // Menggambar kelopak atas hati di sisi kiri.
        g.fillRect(x, y, 4, 2);
        // Menggambar kelopak atas hati di sisi kanan.
        g.fillRect(x + 6, y, 4, 2);
        // Menyambung kedua kelopak menjadi bentuk hati.
        g.fillRect(x, y + 2, 10, 2);
        // Meruncingkan bagian bawah hati.
        g.fillRect(x + 2, y + 4, 6, 2);
        // Menutup ujung hati dengan satu piksel.
        g.fillRect(x + 4, y + 6, 2, 2);
    }

    /** Gradasi langit dari warna atas ke warna bawah. */
    private void sky(Graphics2D g, int top, int bottom) {
        for (int y = 0; y < 410; y += 10) {
            // Menghitung warna gradasi untuk setiap pita langit.
            g.setColor(new Color(Pix.mix(top, bottom, y / 410f)));
            // Menggambar pita horizontal langit.
            g.fillRect(0, y, GameWorld.W, 10);
        }
    }

    /** Tanah dua warna dengan tekstur piksel. */
    private void ground(Graphics2D g, int c1, int c2) {
        // Menerapkan warna tanah pertama.
        g.setColor(new Color(c1));
        // Mengisi seluruh area tanah dengan warna dasar.
        g.fillRect(0, 300, GameWorld.W, 110);
        // Memilih warna tanah kedua untuk tekstur.
        g.setColor(new Color(c2));
        for (int x = 0; x < GameWorld.W; x += 12) {
            // Menambahkan bercak tekstur pada permukaan tanah.
            g.fillRect(x, 300 + (x * 7 % 5) * 3, 12, 6);
        }
    }
}
