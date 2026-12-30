// Menetapkan paket tampilan untuk halaman hasil permainan.
package ecowarrior.view;

// Mengimpor data dunia untuk ukuran panel permainan.
import ecowarrior.model.GameWorld;
// Mengimpor model rank untuk menampilkan pangkat pemain.
import ecowarrior.model.Rank;
// Mengimpor data hasil permainan yang akan ditampilkan.
import ecowarrior.presenter.GameResult;

// Mengimpor komponen Swing untuk panel dan tombol.
import javax.swing.*;
// Mengimpor kelas grafis dan tata letak AWT.
import java.awt.*;

// Mengimpor satuan piksel skala untuk ikon dan bintang.
import static ecowarrior.view.Pix.S;

/**
 * Halaman Game Result: rekap skor, destroyer, api, hewan, rank, serta pilihan
 * Main Menu / Play Again / Quit. Angka dianimasikan naik sebelum panel benar-benar tenang.
 */
public class ResultView extends JPanel implements IResultView {
    /** Posisi tengah konten dan ukuran bintang rating. */
    // Menetapkan titik tengah horizontal untuk konten hasil.
    private static final int CENTER_X = 500;
    // Menentukan ukuran satu sel piksel bintang rating.
    private static final int STAR_CELL = 6;
    // Menghitung lebar total satu bintang.
    private static final int STAR_SIZE = 5 * STAR_CELL;
    // Menentukan jarak antar bintang rating.
    private static final int STAR_GAP = 12;

    /** Kotak rank di bagian bawah panel. */
    // Menetapkan posisi kiri kotak rank.
    private static final int BOX_X = 200, BOX_W = 600;
    // Menentukan jarak dalam di dalam kotak rank.
    private static final int PAD = 14;

    // Menyimpan listener untuk meneruskan pilihan pemain.
    private Listener listener;
    // Menyimpan data hasil permainan yang sedang ditampilkan.
    private GameResult result;

    /** Progres animasi 0..1 untuk angka dan bintang. */
    // Menyimpan progres animasi angka dan bintang.
    private float progress;

    /** True saat pengguna memilih Play Again dan diminta memilih alur cerita. */
    // Menandai apakah panel sedang menampilkan pilihan alur cerita.
    private boolean askStory;
    // Mencatat waktu mulai untuk animasi berkedip.
    private long t0 = System.nanoTime();

    /** Timer yang menaikkan progres sedikit demi sedikit hingga 1. */
    private final Timer timer = new Timer(30, e -> { progress = Math.min(1f, progress + 0.022f); repaint(); });
    // Tombol untuk kembali ke menu utama.
    private final PixelUI.PixelButton menuBtn = new PixelUI.PixelButton("MAIN MENU", new Color(0x2f7a8a));
    // Tombol untuk mengulang permainan.
    private final PixelUI.PixelButton againBtn = new PixelUI.PixelButton("PLAY AGAIN", new Color(0x3f9a4a));
    // Tombol untuk keluar dari permainan.
    private final PixelUI.PixelButton quitBtn = new PixelUI.PixelButton("QUIT", new Color(0xb23a2e));
    // Tombol untuk memulai ulang dengan alur cerita.
    private final PixelUI.PixelButton storyBtn = new PixelUI.PixelButton("LIHAT CERITA", new Color(0x8a5a2e));
    // Tombol untuk langsung bermain tanpa cerita.
    private final PixelUI.PixelButton directBtn = new PixelUI.PixelButton("LANGSUNG MAIN", new Color(0x3f9a4a));
    // Tombol untuk kembali dari pilihan alur.
    private final PixelUI.PixelButton backBtn = new PixelUI.PixelButton("KEMBALI", new Color(0x555555));

    /** Menyusun tombol aksi dan menghubungkannya ke listener presenter. */
    public ResultView() {
        // Menonaktifkan tata letak otomatis agar tombol mudah diposisikan.
        setLayout(null);
        // Menyamakan ukuran panel dengan kanvas permainan.
        setPreferredSize(new Dimension(GameWorld.W, GameWorld.H));
        // Menempatkan tombol menu utama di baris aksi.
        place(menuBtn, 200, 552, 190);
        // Menempatkan tombol ulangi di samping menu.
        place(againBtn, 405, 552, 190);
        // Menempatkan tombol keluar di sisi kanan.
        place(quitBtn, 610, 552, 190);
        // Menempatkan tombol lihat cerita pada mode pilihan.
        place(storyBtn, 170, 552, 210);
        // Menempatkan tombol langsung main pada mode pilihan.
        place(directBtn, 395, 552, 230);
        // Menempatkan tombol kembali pada mode pilihan.
        place(backBtn, 640, 552, 190);
        menuBtn.addActionListener(e -> { if (listener != null) listener.onMainMenu(); });
        quitBtn.addActionListener(e -> { if (listener != null) listener.onQuit(); });
        // Membuka pilihan alur ketika tombol ulangi ditekan.
        againBtn.addActionListener(e -> setAsk(true));
        // Menutup pilihan alur dan kembali ke tombol hasil.
        backBtn.addActionListener(e -> setAsk(false));
        storyBtn.addActionListener(e -> { if (listener != null) listener.onPlayAgain(true); });
        directBtn.addActionListener(e -> { if (listener != null) listener.onPlayAgain(false); });
        // Memulai halaman dengan tombol hasil, bukan pilihan alur.
        setAsk(false);
    }

    /** Menempatkan tombol dengan ukuran seragam. */
    private void place(JButton b, int x, int y, int w) {
        // Mengatur posisi dan ukuran tombol secara seragam.
        b.setBounds(x, y, w, 46);
        // Memasang tombol ke dalam panel hasil.
        add(b);
    }

    /** Beralih antara tombol hasil akhir dan pilihan alur permainan baru. */
    private void setAsk(boolean ask) {
        // Menyimpan status mode pilihan alur.
        askStory = ask;
        // Menyembunyikan tombol menu saat memilih alur.
        menuBtn.setVisible(!ask);
        // Menyembunyikan tombol ulangi saat memilih alur.
        againBtn.setVisible(!ask);
        // Menyembunyikan tombol keluar saat memilih alur.
        quitBtn.setVisible(!ask);
        // Menampilkan tombol cerita pada mode pilihan.
        storyBtn.setVisible(ask);
        // Menampilkan tombol langsung main pada mode pilihan.
        directBtn.setVisible(ask);
        // Menampilkan tombol kembali pada mode pilihan.
        backBtn.setVisible(ask);
        // Menggambar ulang panel setelah visibilitas tombol berubah.
        repaint();
    }

    @Override public void setListener(Listener l) { listener = l; }

    // Mengganti metode pemasangan listener dari antarmuka.
    @Override
    public void showResult(GameResult r) {
        // Menyimpan hasil permainan untuk digambar.
        result = r;
        // Mengulang animasi dari awal setiap kali hasil baru muncul.
        progress = 0;
        // Memperbarui waktu acuan animasi berkedip.
        t0 = System.nanoTime();
        // Menampilkan tombol aksi utama setelah hasil dimuat.
        setAsk(false);
    }

    @Override public void onShow() { timer.start(); }

    @Override public void onHide() { timer.stop(); }

    /** Jumlah bintang (0..3) untuk skor akhir. */
    private static int stars(int score) { return GameResult.starsForScore(score); }

    /** Menggambar satu bintang rating 5x5 sel. */
    private void star(Graphics2D g, int x, int y, boolean on) {
        String[] pat = {"..#..", "..#..", "#####", ".###.", "##.##"};
        // Mengulang setiap baris pola bintang.
        for (int j = 0; j < 5; j++)
            // Mengulang setiap kolom pola bintang.
            for (int i = 0; i < 5; i++)
                if (pat[j].charAt(i) == '#') {
                    // Mewarnai sel bintang sesuai status aktif atau tidak.
                    g.setColor(on ? PixelUI.GOLD : new Color(0x2c4a34));
                    // Menggambar satu sel bintang pada posisi yang dihitung.
                    g.fillRect(x + i * STAR_CELL, y + j * STAR_CELL, STAR_CELL, STAR_CELL);
                }
    }

    /** Menggambar seluruh isi halaman hasil, termasuk animasi skor dan rank. */
    // Mengganti metode penggambaran komponen panel.
    @Override
    protected void paintComponent(Graphics g0) {
        // Mengubah konteks grafis menjadi Graphics2D.
        Graphics2D g = (Graphics2D) g0;
        // Mengaktifkan penggambaran tajam bergaya piksel.
        PixelUI.crisp(g);
        // Menghitung waktu berjalan untuk efek berkedip.
        float t = (System.nanoTime() - t0) / 1e9f;
        // Menggambar latar tanah sebagai dasar halaman.
        g.drawImage(Ground.image(), 0, 0, null);
        // Menyiapkan lapisan gelap transparan di atas latar.
        g.setColor(new Color(10, 12, 8, 190));
        // Menutupi seluruh layar dengan lapisan gelap.
        g.fillRect(0, 0, getWidth(), getHeight());
        // Menghentikan penggambaran ketika belum ada hasil.
        if (result == null) return;
        // Menghitung kurva easing untuk animasi angka.
        float e = 1f - (1f - progress) * (1f - progress);
        // Menggambar panel utama halaman hasil.
        PixelUI.panel(g, 150, 30, 700, 600, PixelUI.PANEL);

        // Memakai huruf besar untuk judul hasil.
        g.setFont(PixelUI.font(44));
        // Menuliskan judul hasil misi di bagian atas.
        PixelUI.textCenter(g, "HASIL MISI", 500, 92, PixelUI.GOLD);
        // Menggabungkan alasan hasil dengan nama pemain.
        String headline = result.reason + "  -  " + result.username;
        // Menyesuaikan ukuran judul agar muat dalam panel.
        g.setFont(fitFont(g, headline, 15, 640));
        // Menampilkan judul hasil di bawah judul utama.
        PixelUI.textCenter(g, headline, CENTER_X, 120, PixelUI.TEXT);

        // Menghitung jumlah bintang yang diperoleh.
        int st = stars(result.score);
        // Menghitung lebar total kelompok bintang.
        int groupWidth = 3 * STAR_SIZE + 2 * STAR_GAP;
        // Menentukan posisi bintang pertama agar kelompok terpusat.
        int firstStarX = CENTER_X - groupWidth / 2;
        for (int i = 0; i < 3; i++) {
            // Menggambar setiap bintang sesuai progres animasi.
            star(g, firstStarX + i * (STAR_SIZE + STAR_GAP), 136, i < st && progress > (i + 1) / 4f);
        }

        if (result.star3RewardGranted) {
            // Memakai huruf sedang untuk label total skor.
            g.setFont(PixelUI.font(15));
            // Menuliskan label total skor.
            PixelUI.textCenter(g, "TOTAL SKOR", 300, 200, PixelUI.TEXT);
            // Memakai huruf besar untuk angka skor.
            g.setFont(PixelUI.font(50));
            // Menampilkan skor yang dianimasikan naik.
            PixelUI.textCenter(g, String.valueOf(Math.round(result.score * e)), 300, 250, PixelUI.GOLD);

            // Menentukan posisi dan ukuran kotak reward.
            int rx = 435, ry = 178, rw = 395, rh = 82;
            // Menggambar kotak highlight reward bintang tiga.
            PixelUI.panel(g, rx, ry, rw, rh, new Color(0x4a3a14));
            // Membuat efek berkedip pada bingkai reward.
            boolean blink = ((int) (t * 3)) % 2 == 0;
            // Memilih warna bingkai yang berkedip.
            g.setColor(blink ? PixelUI.GOLD : new Color(0xb8902a));
            // Menggambar bingkai reward bintang tiga.
            g.drawRect(rx + 1, ry + 1, rw - 3, rh - 3);
            // Memakai huruf kecil untuk judul reward.
            g.setFont(PixelUI.font(14));
            // Menuliskan pengumuman reward bintang tiga.
            PixelUI.textCenter(g, "REWARD BINTANG 3 DIRAIH!", rx + rw / 2, ry + 24, PixelUI.GOLD);
            // Memakai huruf lebih kecil untuk rincian bonus.
            g.setFont(PixelUI.font(11));
            // Menampilkan bonus achievement yang didapat.
            PixelUI.textCenter(g, "+" + result.star3AchievementBonus + " Bonus Achievement", rx + rw / 2, ry + 45, PixelUI.GREEN);
            // Menjelaskan buff yang berlaku pada permainan berikutnya.
            PixelUI.textCenter(g, "Buff Game Berikutnya: +1 Pasukan, +3 Air, +20 HP", rx + rw / 2, ry + 64, PixelUI.CYAN);
        } else {
            // Memakai huruf sedang untuk label skor biasa.
            g.setFont(PixelUI.font(15));
            // Menuliskan label total skor pada tata letak tengah.
            PixelUI.textCenter(g, "TOTAL SKOR", 500, 200, PixelUI.TEXT);
            // Memakai huruf besar untuk angka skor tengah.
            g.setFont(PixelUI.font(50));
            // Menampilkan skor yang dianimasikan naik.
            PixelUI.textCenter(g, String.valueOf(Math.round(result.score * e)), 500, 250, PixelUI.GOLD);
        }

        if (askStory) {
            // Memakai huruf sedang untuk pertanyaan alur baru.
            g.setFont(PixelUI.font(22));
            // Menanyakan pilihan cara memulai permainan baru.
            PixelUI.textCenter(g, "Mulai permainan baru dengan:", 500, 380, PixelUI.TEXT);
            // Memakai huruf kecil untuk keterangan tambahan.
            g.setFont(PixelUI.font(14));
            // Menjelaskan bahwa username tetap dan skor dimulai dari nol.
            PixelUI.textCenter(g, "Username tetap '" + result.username + "'. Skor sesi baru dimulai dari nol.", 500, 412, new Color(0xb9d8b0));
            // Menghentikan gambar tambahan saat mode pilihan aktif.
            return;
        }

        int[] vals = {result.destroyer, result.fire, result.animal};
        String[] labels = {"Destroyer dilumpuhkan", "Titik api dipadamkan", "Hewan diselamatkan"};
        int[] pts = {50, 10, 100};
        for (int i = 0; i < 3; i++) {
            // Menentukan posisi vertikal setiap baris statistik.
            int y = 270 + i * 54;
            // Menggambar latar baris statistik.
            PixelUI.panel(g, 200, y, 600, 48, new Color(0x1b3324));
            // Membuat pembantu piksel untuk ikon statistik.
            Pix p = new Pix(g).at(246, y + 42, false);
            // Menampilkan ikon destroyer pada baris pertama.
            if (i == 0) Sprites.destroyer(p, 0, false, false, false, t);
            // Menampilkan ikon api pada baris kedua.
            else if (i == 1) Sprites.fire(p.at(246, y + 42, false), t, 1.0f);
            // Menampilkan ikon orangutan untuk statistik hewan.
            else Sprites.orangutan(p, 0, false);
            // Memakai huruf sedang untuk nama statistik.
            g.setFont(PixelUI.font(17));
            // Menuliskan label statistik yang sesuai.
            PixelUI.text(g, labels[i], 300, y + 27, PixelUI.TEXT);
            // Memakai huruf kecil untuk nilai per unit.
            g.setFont(PixelUI.font(11));
            // Menampilkan poin per buah untuk statistik tersebut.
            PixelUI.text(g, "+" + pts[i] + " / buah", 300, y + 41, new Color(0x9fc4a0));
            // Memakai huruf besar untuk angka capaian.
            g.setFont(PixelUI.font(28));
            // Menampilkan jumlah capaian yang dianimasikan naik.
            PixelUI.textCenter(g, String.valueOf(Math.round(vals[i] * e)), 750, y + 35, i == 2 ? PixelUI.GREEN : PixelUI.GOLD);
        }
        // Menggambar bagian rank di bawah statistik.
        paintRank(g, t);
    }

    /** Memilih ukuran huruf terbesar (maksimal startSize) yang membuat teks muat dalam maxWidth piksel. */
    private static Font fitFont(Graphics2D g, String text, int startSize, int maxWidth) {
        for (int size = startSize; size > 9; size--) {
            // Membuat kandidat huruf dengan ukuran saat ini.
            Font candidate = PixelUI.font(size);
            if (g.getFontMetrics(candidate).stringWidth(text) <= maxWidth) {
                // Memakai huruf pertama yang lebarnya mencukupi.
                return candidate;
            }
        }
        // Memakai ukuran minimum jika tidak ada yang muat.
        return PixelUI.font(9);
    }

    /** Menulis teks rata kiri pada x dengan huruf yang disesuaikan agar tidak melewati batas kanan (right). */
    private static void textFitLeft(Graphics2D g, String text, int x, int y, int size, int right, Color color) {
        // Memilih ukuran huruf agar teks rata kiri muat.
        g.setFont(fitFont(g, text, size, right - x));
        // Menggambar teks rata kiri pada posisi yang diminta.
        PixelUI.text(g, text, x, y, color);
    }

    /** Menulis teks rata kanan: ujung kanan teks tepat di x. */
    private static void textFitRight(Graphics2D g, String text, int x, int y, int size, int maxWidth, Color color) {
        // Menyesuaikan huruf agar teks rata kanan muat.
        g.setFont(fitFont(g, text, size, maxWidth));
        // Menggambar teks dengan ujung kanan tepat di posisi x.
        PixelUI.text(g, text, x - g.getFontMetrics().stringWidth(text), y, color);
    }

    /** Bagian rank: progres ke rank berikutnya, atau banner NAIK PANGKAT beserta bonus. Semua teks berada di dalam kotak. */
    private void paintRank(Graphics2D g, float t) {
        // Memeriksa apakah pemain naik pangkat.
        boolean up = result.newRank != result.oldRank;
        // Menentukan posisi dan tinggi kotak rank.
        int y = 436, h = up ? 74 : 70;
        // Menghitung batas kiri dan kanan isi kotak.
        int left = BOX_X + PAD, right = BOX_X + BOX_W - PAD;
        // Mengatur kedipan aksen emas pada bingkai.
        boolean blink = ((int) (t * 3)) % 2 == 0;
        // Menggambar kotak rank dengan warna sesuai status.
        PixelUI.panel(g, BOX_X, y, BOX_W, h, up ? new Color(0x5a4a1a) : new Color(0x1b3324));
        if (up) {
            // Menampilkan banner kenaikan pangkat.
            paintRankUp(g, t, y, h, left, right, blink);
        } else {
            // Menampilkan progres menuju rank berikutnya.
            paintRankProgress(g, y, left, right);
        }
        // Menampilkan informasi skin yang baru terbuka.
        paintUnlockedSkins(g, y + h + 22, blink);
    }

    /** Rank tidak berubah: lencana, nama rank, sisa poin menuju rank berikutnya, dan bar progres. */
    private void paintRankProgress(Graphics2D g, int y, int left, int right) {
        // Mengambil rank baru yang dicapai pemain.
        Rank nr = result.newRank;
        // Mengambil seluruh daftar rank untuk mencari berikutnya.
        Rank[] ranks = Rank.values();
        // Menentukan rank berikutnya atau null jika sudah tertinggi.
        Rank next = nr.ordinal() + 1 < ranks.length ? ranks[nr.ordinal() + 1] : null;
        // Menggambar lencana rank saat ini.
        Sprites.badge(g, left, y + 11, nr.ordinal(), 4, false);
        // Menentukan awal teks di samping lencana.
        int textX = left + 62;
        // Memakai huruf sedang untuk nama rank.
        g.setFont(PixelUI.font(16));
        // Menyusun teks nama rank yang dicapai.
        String title = "Rank " + nr.title;
        // Menuliskan nama rank di dalam kotak.
        PixelUI.text(g, title, textX, y + 24, PixelUI.GOLD);
        // Mengukur lebar nama rank untuk tata letak kanan.
        int titleWidth = g.getFontMetrics().stringWidth(title);
        // Menyusun keterangan sisa poin menuju rank berikutnya.
        String remaining = next == null ? "RANK TERTINGGI" : "kurang " + (next.minScore - result.totalAchievement) + " ke " + next.title;
        // Menempatkan keterangan sisa poin di sisi kanan.
        textFitRight(g, remaining, right, y + 24, 12, right - textX - titleWidth - 16, new Color(0x9fc4a0));
        // Menyusun ringkasan total achievement dan hewan hilang.
        String total = "Total achievement: " + result.totalAchievement + (result.animalLost > 0 ? "   |   Hewan hilang: " + result.animalLost : "");
        // Menampilkan ringkasan achievement di bawah nama rank.
        textFitLeft(g, total, textX, y + 42, 12, right, PixelUI.CYAN);
        // Menghitung lebar bar progres rank.
        int barWidth = right - textX;
        // Memakai warna batas untuk bingkai bar.
        g.setColor(PixelUI.BORDER);
        // Menggambar bingkai luar bar progres.
        g.fillRect(textX - 2, y + 48, barWidth + 4, 12);
        // Memakai warna gelap untuk latar bar.
        g.setColor(new Color(0x1d3a24));
        // Menggambar latar dalam bar progres.
        g.fillRect(textX, y + 50, barWidth, 8);
        // Menghitung persentase progres menuju rank berikutnya.
        float frac = next == null ? 1f : (float) (result.totalAchievement - nr.minScore) / (next.minScore - nr.minScore);
        // Memilih warna emas atau hijau sesuai status rank.
        g.setColor(next == null ? PixelUI.GOLD : PixelUI.GREEN);
        // Menggambar isi bar sesuai persentase progres.
        g.fillRect(textX, y + 50, Math.round(barWidth * Math.max(0, Math.min(1, frac))), 8);
    }

    /** Naik pangkat: lencana lama ke lencana baru, teks bonus, dan kilau emas. */
    private void paintRankUp(Graphics2D g, float t, int y, int h, int left, int right, boolean blink) {
        // Mengambil rank baru untuk banner kenaikan.
        Rank nr = result.newRank;
        // Memakai warna emas berkedip untuk bingkai.
        g.setColor(blink ? PixelUI.GOLD : new Color(0xb8902a));
        // Menggambar bingkai luar banner kenaikan pangkat.
        g.drawRect(BOX_X + 1, y + 1, BOX_W - 3, h - 3);
        // Menambahkan bingkai kedua agar terlihat tebal.
        g.drawRect(BOX_X + 2, y + 2, BOX_W - 5, h - 5);
        for (int i = 0; i < 6; i++) {
            // Menghitung fase kilau yang bergerak.
            float a = (t * 1.5f + i * 0.37f) % 1f;
            // Menentukan posisi kilau di sepanjang banner.
            int sx = left + 2 + i * 112, sy = y + 6 + (int) (a * 20);
            // Memakai warna emas transparan untuk kilau.
            g.setColor(new Color(255, 236, 140, (int) ((1 - a) * 220)));
            // Menggambar kilau vertikal.
            g.fillRect(sx, sy - 3, 3, 7);
            // Menggambar kilau horizontal hingga membentuk bintang.
            g.fillRect(sx - 2, sy - 1, 7, 3);
        }
        // Menampilkan lencana rank lama.
        Sprites.badge(g, left, y + 13, result.oldRank.ordinal(), 4, true);
        // Memakai warna emas untuk panah kenaikan.
        g.setColor(PixelUI.GOLD);
        // Menggambar batang panah mendatar.
        g.fillRect(left + 54, y + 33, 14, 4);
        // Menggambar kepala panah vertikal.
        g.fillRect(left + 64, y + 29, 4, 12);
        // Menampilkan lencana rank baru.
        Sprites.badge(g, left + 78, y + 13, nr.ordinal(), 4, false);
        // Menentukan awal teks di samping kedua lencana.
        int textX = left + 142;
        // Menghitung lebar area teks yang tersedia.
        int width = right - textX;
        // Menuliskan pengumuman kenaikan pangkat.
        textFitLeft(g, blink ? "NAIK PANGKAT!" : "RANK " + nr.title.toUpperCase(), textX, y + 28, 17, right, PixelUI.GOLD);
        // Menjelaskan rank lama, rank baru, dan bonusnya.
        textFitLeft(g, result.oldRank.title + " -> " + nr.title + "   Bonus: " + nr.bonusText(), textX, y + 48, 12, textX + width, PixelUI.TEXT);
        // Menampilkan total achievement pada banner.
        textFitLeft(g, "Total achievement: " + result.totalAchievement, textX, y + 64, 12, right, PixelUI.CYAN);
    }

    /** Info skin yang baru terbuka, di tengah panel dan disesuaikan lebarnya. */
    private void paintUnlockedSkins(Graphics2D g, int baselineY, boolean blink) {
        if (result.unlockedSkins.isEmpty()) {
            // Keluar lebih awal jika tidak ada skin baru.
            return;
        }
        // Menyusun daftar nama skin yang terbuka.
        StringBuilder names = new StringBuilder();
        for (int i = 0; i < result.unlockedSkins.size(); i++) {
            // Menambahkan nama skin dengan pemisah koma.
            names.append(i > 0 ? ", " : "").append(result.unlockedSkins.get(i).title);
        }
        // Menyusun kalimat informasi skin baru.
        String line = "SKIN BARU TERBUKA: " + names + "  (pilih di menu SKIN)";
        // Menyesuaikan huruf agar informasi skin muat.
        g.setFont(fitFont(g, line, 14, 640));
        // Menampilkan informasi skin baru di tengah panel.
        PixelUI.textCenter(g, line, CENTER_X, baselineY, blink ? PixelUI.GREEN : PixelUI.CYAN);
    }
}
