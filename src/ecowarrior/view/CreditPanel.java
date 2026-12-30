// Menempatkan kelas panel credit pada paket tampilan.
package ecowarrior.view;

// Mengimpor aksi abstrak untuk pintasan penutupan panel.
import javax.swing.AbstractAction;
// Mengimpor panel Swing sebagai kelas dasar tampilan credit.
import javax.swing.JPanel;
// Mengimpor pemetaan tombol ESC untuk menutup panel.
import javax.swing.KeyStroke;
// Mengimpor timer untuk animasi bintang dan ikon.
import javax.swing.Timer;
// Mengimpor kelas warna untuk palet pixel art.
import java.awt.Color;
// Mengimpor kelas font untuk tipografi panel.
import java.awt.Font;
// Mengimpor konteks grafis dasar.
import java.awt.Graphics;
// Mengimpor konteks grafis dua dimensi.
import java.awt.Graphics2D;
// Mengimpor event aksi dari tombol dan pintasan.
import java.awt.event.ActionEvent;
// Mengimpor adapter mouse untuk menahan klik di panel.
import java.awt.event.MouseAdapter;

/**
 * Panel Credit: daftar pihak yang terlibat dalam pembuatan game.
 * Isinya hanya informasi statis, jadi tidak membutuhkan presenter. Panel ditumpuk di atas menu
 * (di dalam window yang sama) dan ditutup dengan tombol KEMBALI atau tombol ESC.
 */
public class CreditPanel extends JPanel {
    /** Data pengembang yang tampil di kartu pertama. */
    // Menyimpan nama pengembang yang tampil di kartu pertama.
    private static final String DEVELOPER_NAME = "Jaka Permana Herawan";
    // Menyimpan nomor induk mahasiswa pengembang.
    private static final String DEVELOPER_NIM = "2509371";

    /** Ukuran panel dan tata letak kartu credit. */
    // Menetapkan ukuran kanvas panel credit.
    private static final int WIDTH = 800, HEIGHT = 420;
    // Mengatur posisi, ukuran, dan jarak kartu credit.
    private static final int CARD_X = 30, CARD_W = 740, CARD_H = 58, CARD_GAP = 6, CARD_Y0 = 84;

    /** Satu pihak yang terlibat: peran, nama, keterangan, dan nomor ikon. */
    private static final class Entry {
        // Menyimpan peran, nama, dan keterangan pihak.
        final String role, name, detail;
        // Menyimpan nomor ikon pendukung kartu.
        final int icon;

        Entry(String role, String name, String detail, int icon) {
            // Menyalin peran ke bidang objek entry.
            this.role = role;
            // Menyalin nama pihak ke bidang objek entry.
            this.name = name;
            // Menyalin keterangan tambahan ke bidang objek entry.
            this.detail = detail;
            // Menyimpan nomor ikon untuk penggambaran.
            this.icon = icon;
        }
    }

    /** Isi kartu credit: pengembang, dosen, asisten AI, dan teknologi/aset. */
    private final Entry[] entries = {
            // Mengisi kartu pengembang beserta asal program studinya.
            new Entry("PENGEMBANG", DEVELOPER_NAME, "NIM " + DEVELOPER_NIM + "  -  Program Studi Ilmu Komputer, FPMIPA UPI", 0),
            // Mengisi kartu dosen pengampu mata kuliah.
            new Entry("DOSEN PENGAMPU", "Rosa Ariani Sukamto, M.T.", "Desain dan Pemrograman Berorientasi Objek  -  Universitas Pendidikan Indonesia", 1),
            // Mengisi kartu keterangan penggunaan asisten AI.
            new Entry("ASISTEN PENGEMBANGAN AI", "Claude (Anthropic)", "Pendamping penulisan kode. Sesuai TMD, pengembang bertanggung jawab penuh atas hasilnya.", 2),
            // Mengisi kartu teknologi dan aset pendukung game.
            new Entry("TEKNOLOGI DAN ASET", "Java Swing, MySQL, Connector/J 26.7.0", "Pixel art dan musik dibuat lewat kode. Inspirasi gaya: Citampi Stories (Ikan Asin Production).", 3)
    };

    /** Timer animasi bintang dan ikon selama panel terlihat. */
    // Menyediakan timer yang memicu penggambaran ulang berkala.
    private final Timer tick = new Timer(80, e -> repaint());
    // Mencatat waktu mulai untuk animasi berbasis waktu.
    private final long startTime = System.nanoTime();

    /** Menyiapkan tombol KEMBALI, tombol ESC, dan penahan klik agar tidak menembus overlay. */
    public CreditPanel() {
        // Mengatur tata letak manual agar posisi tombol presisi.
        setLayout(null);
        // Membuat latar panel transparan.
        setOpaque(false);
        // Mengaktifkan panel agar dapat menerima fokus.
        setFocusable(true);
        addMouseListener(new MouseAdapter() {});
        // Membuat tombol kembali berwarna cokelat.
        PixelUI.PixelButton back = new PixelUI.PixelButton("KEMBALI", new java.awt.Color(0x8a5a2e));
        // Menempatkan tombol kembali di tengah bawah panel.
        back.setBounds((WIDTH - 140) / 2, 364, 140, 46);
        // Menyembunyikan panel saat tombol kembali ditekan.
        back.addActionListener(e -> setVisible(false));
        // Memasang tombol kembali ke dalam panel.
        add(back);
        // Mendaftarkan tombol ESC sebagai pintasan menutup panel.
        getInputMap(WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke("ESCAPE"), "closeCredit");
        getActionMap().put("closeCredit", new AbstractAction() {
            // Menangani aksi penutupan dari papan ketik.
            @Override
            public void actionPerformed(ActionEvent e) {
                // Menyembunyikan panel credit dari layar.
                setVisible(false);
            }
        });
    }

    /** Menjalankan animasi hanya saat panel terlihat. */
    // Menyesuaikan animasi dengan status tampil panel.
    @Override
    public void setVisible(boolean visible) {
        // Meneruskan perubahan visibilitas ke kelas induk.
        super.setVisible(visible);
        if (visible) {
            // Menjalankan animasi saat panel mulai tampil.
            tick.start();
            // Meminta fokus agar tombol ESC langsung aktif.
            requestFocusInWindow();
        } else {
            // Menghentikan animasi ketika panel disembunyikan.
            tick.stop();
        }
    }

    /** Menggambar latar panel, judul, kartu credit, dan ucapan penutup. */
    // Menggambar ulang seluruh isi panel credit.
    @Override
    protected void paintComponent(Graphics g0) {
        // Memakai konteks grafis dua dimensi.
        Graphics2D g = (Graphics2D) g0;
        // Mematikan penghalusan agar pixel tetap tajam.
        PixelUI.crisp(g);
        // Menghitung waktu berjalan untuk animasi.
        float t = (System.nanoTime() - startTime) / 1e9f;
        // Melukis latar hijau gelap bertema hutan.
        PixelUI.panel(g, 0, 0, WIDTH, HEIGHT, new Color(0x1a2e22));
        // Menggambar judul beserta bintang berkedip.
        paintTitle(g, t);
        for (int i = 0; i < entries.length; i++) {
            // Menggambar setiap kartu sesuai urutan dan posisinya.
            paintCard(g, entries[i], CARD_Y0 + i * (CARD_H + CARD_GAP), t);
        }
        // Memakai font kecil untuk kalimat penutup.
        g.setFont(PixelUI.font(13));
        // Menulis ucapan terima kasih di bagian bawah.
        PixelUI.textCenter(g, "Terima kasih telah ikut menjaga hutan Indonesia!", WIDTH / 2, 352, PixelUI.GOLD);
    }

    /** Judul CREDIT di tengah atas, diapit dua bintang yang berkedip bergantian. */
    private void paintTitle(Graphics2D g, float t) {
        // Memakai font besar untuk judul utama.
        g.setFont(PixelUI.font(34));
        // Menulis judul CREDIT di tengah atas.
        PixelUI.textCenter(g, "CREDIT", WIDTH / 2, 46, PixelUI.GOLD);
        // Menghitung setengah lebar judul untuk posisi bintang.
        int half = g.getFontMetrics().stringWidth("CREDIT") / 2;
        // Menentukan bintang mana yang menyala lebih dahulu.
        boolean first = ((int) (t * 2)) % 2 == 0;
        // Menggambar bintang di sisi kiri judul.
        drawStar(g, WIDTH / 2 - half - 50, 22, first);
        // Menggambar bintang di sisi kanan dengan fase berlawanan.
        drawStar(g, WIDTH / 2 + half + 20, 22, !first);
        // Mengganti ke font kecil untuk subjudul.
        g.setFont(PixelUI.font(13));
        // Menulis subjudul tema kebakaran hutan dan lahan.
        PixelUI.textCenter(g, "KARHUTLA  -  Kebakaran Hutan dan Lahan", WIDTH / 2, 70, new Color(0xb9d8b0));
    }

    /** Bintang pixel 5 x 5 sel (sel 6 px), terang bila on = true. */
    private void drawStar(Graphics2D g, int x, int y, boolean on) {
        String[] pattern = {"..#..", "..#..", "#####", ".###.", "##.##"};
        for (int row = 0; row < 5; row++) {
            for (int col = 0; col < 5; col++) {
                if (pattern[row].charAt(col) == '#') {
                    // Memilih warna emas saat menyala atau hijau redup.
                    g.setColor(on ? PixelUI.GOLD : new Color(0x3d5a45));
                    // Mengisi satu sel pixel pada kanvas.
                    g.fillRect(x + col * 6, y + row * 6, 6, 6);
                }
            }
        }
    }

    /** Satu kartu: ikon di kiri, lalu peran, nama, dan keterangan. Teks disesuaikan agar muat dalam kartu. */
    private void paintCard(Graphics2D g, Entry entry, int y, float t) {
        // Menggambar kotak latar kartu.
        PixelUI.panel(g, CARD_X, y, CARD_W, CARD_H, PixelUI.PANEL);
        // Menentukan titik awal area ikon di kiri kartu.
        int iconX = CARD_X + 10, iconY = y + 6;
        // Menyiapkan warna hijau untuk kotak ikon.
        g.setColor(new Color(0x2f5a3a));
        // Mengisi kotak ikon dengan warna dasar.
        g.fillRect(iconX, iconY, 46, 46);
        // Menggambar ikon sesuai jenis pihak.
        paintIcon(g, entry.icon, iconX, iconY, t);
        // Menghitung posisi teks dan lebar maksimumnya.
        int textX = CARD_X + 70, maxWidth = CARD_X + CARD_W - 14 - textX;
        // Memakai font kecil untuk label peran.
        g.setFont(PixelUI.font(12));
        // Menulis peran pihak dengan warna emas.
        PixelUI.text(g, entry.role, textX, y + 18, PixelUI.GOLD);
        // Menyesuaikan font nama agar muat di kartu.
        g.setFont(fit(g, entry.name, 16, maxWidth));
        // Menulis nama pihak dengan warna teks utama.
        PixelUI.text(g, entry.name, textX, y + 37, PixelUI.TEXT);
        // Menyesuaikan font keterangan agar muat di kartu.
        g.setFont(fit(g, entry.detail, 11, maxWidth));
        // Menulis keterangan dengan warna hijau lembut.
        PixelUI.text(g, entry.detail, textX, y + 52, new Color(0x9fc4a0));
    }

    /** Ikon tiap pihak: 0 Eco Warrior, 1 lencana emas, 2 chip AI, 3 api. */
    private void paintIcon(Graphics2D g, int icon, int x, int y, float t) {
        if (icon == 0) {
            // Menggambar potret Eco Warrior untuk pengembang.
            Sprites.ecoPortrait(g, x + 4, y + 4, 38, 0);
        } else if (icon == 1) {
            // Menggambar lencana emas untuk dosen pengampu.
            Sprites.badge(g, x + 5, y + 5, 2, 3, false);
        } else if (icon == 2) {
            // Menyiapkan warna logam untuk chip AI.
            g.setColor(new Color(0xaab4bd));
            for (int i = 0; i < 4; i++) {
                // Menggambar pin bagian atas chip.
                g.fillRect(x + 9 + i * 8, y + 5, 4, 5);
                // Menggambar pin bagian bawah chip.
                g.fillRect(x + 9 + i * 8, y + 36, 4, 5);
                // Menggambar pin sisi kiri chip.
                g.fillRect(x + 5, y + 9 + i * 8, 5, 4);
                // Menggambar pin sisi kanan chip.
                g.fillRect(x + 36, y + 9 + i * 8, 5, 4);
            }
            // Memakai warna gelap untuk badan chip.
            g.setColor(new Color(0x3a4a58));
            // Mengisi badan chip berbentuk persegi.
            g.fillRect(x + 10, y + 10, 26, 26);
            // Membuat inti chip berkedip biru.
            g.setColor(((int) (t * 3)) % 2 == 0 ? PixelUI.CYAN : new Color(0x2f7f9a));
            // Mengisi inti chip yang menyala.
            g.fillRect(x + 17, y + 17, 12, 12);
        } else {
            // Menggambar api untuk pihak teknologi dan aset.
            Sprites.fire(new Pix(g).at(x + 23, y + 41, false), t, 1.0f);
        }
    }

    /** Memilih huruf terbesar (maksimal startSize) yang membuat teks muat dalam maxWidth piksel. */
    private static Font fit(Graphics2D g, String text, int startSize, int maxWidth) {
        for (int size = startSize; size > 9; size--) {
            // Menyiapkan font kandidat pada ukuran saat ini.
            Font candidate = PixelUI.font(size);
            if (g.getFontMetrics(candidate).stringWidth(text) <= maxWidth) {
                // Mengembalikan font pertama yang memenuhi lebar.
                return candidate;
            }
        }
        // Memakai ukuran terkecil bila tidak ada yang muat.
        return PixelUI.font(9);
    }
}
