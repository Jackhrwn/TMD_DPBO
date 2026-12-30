// Menentukan paket tempat kelas latar peta ini berada.
package ecowarrior.view;

// Mengimpor GameWorld untuk mengambil ukuran peta dan posisi area penting.
import ecowarrior.model.GameWorld;

// Mengimpor Color untuk menyusun palet warna latar.
import java.awt.Color;
// Mengimpor Graphics2D sebagai kanvas gambar latar.
import java.awt.Graphics2D;
// Mengimpor Rectangle untuk menandai area jalan dan bunker.
import java.awt.Rectangle;
// Mengimpor BufferedImage sebagai wadah hasil gambar yang di-cache.
import java.awt.image.BufferedImage;
// Mengimpor Random untuk menghasilkan variasi acak yang konsisten.
import java.util.Random;

// Mengimpor konstanta skala piksel S secara statis.
import static ecowarrior.view.Pix.S;

/**
 * Menggambar latar peta statis: rumput hutan, sungai berkelok, jembatan,
 * jalan tanah, bunker, serta taburan rumput liar dan bunga.
 * Hasil gambar disimpan di cache karena tidak berubah selama permainan.
 */
public final class Ground {
    private Ground() {
        // Kelas utilitas; tidak perlu dibuat objeknya.
    }

    // Menyimpan hasil gambar latar agar tidak dibuat berulang kali.
    private static BufferedImage cache;

    /** Mengembalikan gambar latar; dibuat sekali lalu dipakai ulang. */
    public static BufferedImage image() {
        // Memakai cache bila gambar latar sudah pernah dibuat.
        if (cache != null) return cache;
        // Menyiapkan kanvas baru seukuran dunia permainan.
        BufferedImage img = new BufferedImage(GameWorld.W, GameWorld.H, BufferedImage.TYPE_INT_RGB);
        // Membuat konteks grafis untuk melukis ke kanvas tersebut.
        Graphics2D g = img.createGraphics();

        // Rumput: campuran beberapa warna hijau dengan derau agar tidak tampak rata.
        int[] grass = {0x3f8f45, 0x4a9d4c, 0x56ab52, 0x62b95a};
        for (int ty = 0; ty < GameWorld.H; ty += 6) {
            for (int tx = 0; tx < GameWorld.W; tx += 6) {
                // Menghitung pola gelombang untuk variasi warna rumput.
                float n = (float) (Math.sin(tx * 0.013 + 1.3) + Math.sin(ty * 0.017 + 0.4) + Math.sin((tx + ty) * 0.009)) / 3f;
                // Menambahkan derau halus agar tekstur tidak berulang.
                float j = Pix.noise(tx / 6, ty / 6, 5);
                // Memilih indeks warna rumput berdasarkan pola dan derau.
                int c = n > 0.35f ? (j < 0.7 ? 2 : 3) : n < -0.3f ? (j < 0.7 ? 0 : 1) : (j < 0.15 ? 0 : j > 0.9 ? 2 : 1);
                // Menerapkan warna rumput terpilih.
                g.setColor(new Color(grass[c]));
                // Mengisi satu petak rumput berukuran enam piksel.
                g.fillRect(tx, ty, 6, 6);
            }
        }

        // Sungai berkelok: tepi pasir, air, bagian tengah yang lebih gelap, dan kilau air.
        Random r = new Random(7);
        for (int y = 0; y < GameWorld.H; y += 3) {
            // Menghitung posisi tengah sungai pada baris tersebut.
            int cx = Math.round(GameWorld.riverX(y));
            // Menggambar tepi pasir sungai.
            g.setColor(new Color(0xcdb878));
            // Melukis lapisan pasir di sepanjang tepi sungai.
            g.fillRect(cx - 46, y, 92, 3);
            // Menggambar badan air dengan warna biru terang.
            g.setColor(new Color(0x4aa3dc));
            // Melukis badan air di antara kedua tepi pasir.
            g.fillRect(cx - 38, y, 76, 3);
            // Menambahkan bagian air yang lebih gelap di tengah.
            g.setColor(new Color(0x2f7fc4));
            // Menambahkan arus tengah yang berwarna lebih gelap.
            g.fillRect(cx - 26, y, 52, 3);
            if (r.nextFloat() < 0.35f) {
                // Memilih warna putih kebiruan untuk kilau air.
                g.setColor(new Color(0xbfe6ff));
                // Menggambar kilau pendek di permukaan air.
                g.fillRect(cx - 30 + r.nextInt(60), y, 6 + r.nextInt(2) * 3, 3);
            }
        }

        // Alas bunker di kedua sisi peta.
        g.setColor(new Color(0x3a3d46));
        // Menggambar alas gelap di bawah bunker Destroyer.
        g.fillRect(GameWorld.D_BUNKER.x - 4, GameWorld.D_BUNKER.y + 20, GameWorld.D_BUNKER.width + 8, GameWorld.D_BUNKER.height);
        // Memakai warna abu terang untuk alas bunker Eco.
        g.setColor(new Color(0x8b95a1));
        // Menggambar alas tersebut di sisi kanan peta.
        g.fillRect(GameWorld.E_BUNKER.x - 4, GameWorld.E_BUNKER.y + 20, GameWorld.E_BUNKER.width + 8, GameWorld.E_BUNKER.height);

        // Jalan tanah utama dan dua jalur menuju hutan.
        dirt(g, GameWorld.ROAD_H, r);
        // Menggambar jalur tanah di sisi kiri hutan.
        dirt(g, GameWorld.TRAIL_L, r);
        // Menggambar jalur tanah di sisi kanan hutan.
        dirt(g, GameWorld.TRAIL_R, r);

        // Jembatan kayu di atas sungai.
        int bx = Math.round(GameWorld.riverX(585));
        // Menyimpan posisi dan tinggi jalan untuk papan jembatan.
        int by = GameWorld.ROAD_H.y, bh = GameWorld.ROAD_H.height;
        for (int x = bx - 52; x < bx + 52; x += 6) {
            // Memilih warna papan kayu secara bergantian.
            g.setColor(new Color(((x / 6) & 1) == 0 ? 0x8a5a2e : 0x74481f));
            // Menggambar satu papan jembatan selebar enam piksel.
            g.fillRect(x, by, 6, bh);
        }
        // Memakai warna cokelat tua untuk rangka jembatan.
        g.setColor(new Color(0x4a2f18));
        // Menggambar rangka atas jembatan.
        g.fillRect(bx - 52, by - 3, 104, 6);
        // Menggambar rangka bawah jembatan.
        g.fillRect(bx - 52, by + bh - 3, 104, 6);
        for (int x = bx - 52; x <= bx + 46; x += 26) {
            // Menggambar tiang penyangga di sisi atas jembatan.
            g.fillRect(x, by - 9, 6, 12);
            // Menggambar tiang penyangga di sisi bawah jembatan.
            g.fillRect(x, by + bh - 3, 6, 12);
        }

        // Rumput liar dan bunga di area yang bebas bangunan/jalan/sungai.
        Random rr = new Random(11);
        for (int i = 0; i < 320; i++) {
            // Memilih koordinat acak di dalam area peta.
            int x = 10 + rr.nextInt(GameWorld.W - 20), y = 40 + rr.nextInt(GameWorld.H - 60);
            // Melewati titik yang tertutup sungai, bunker, atau jalan.
            if (!freeSpot(x, y)) continue;
            // Menyelaraskan koordinat agar hasil gambar tetap tajam.
            int px = Pix.snap(x), py = Pix.snap(y);
            if (i % 4 == 0) {
                int[] cols = {0xf6e05a, 0xffffff, 0xff8fb1, 0xc58cff};
                // Memilih warna kelopak bunga secara acak.
                g.setColor(new Color(cols[rr.nextInt(4)]));
                // Menggambar kelopak bunga berukuran satu piksel.
                g.fillRect(px, py, S, S);
                // Memakai warna hijau untuk tangkai bunga.
                g.setColor(new Color(0x2f7a39));
                // Menggambar tangkai tepat di bawah kelopak.
                g.fillRect(px, py + S, S, S);
            } else {
                // Memakai warna hijau untuk helai rumput liar.
                g.setColor(new Color(0x2f7a39));
                // Menggambar helai rumput tegak.
                g.fillRect(px, py, S, 2 * S);
                // Menambahkan helai rumput kedua yang sedikit bergeser.
                g.fillRect(px + 2 * S, py + S, S, S);
                // Memakai hijau muda untuk bagian ujung rumput.
                g.setColor(new Color(0x7fd06a));
                // Menggambar ujung rumput yang lebih terang.
                g.fillRect(px + S, py - S, S, 3 * S);
            }
        }

        // Melepas konteks grafis karena gambar sudah selesai.
        g.dispose();
        // Menyimpan hasil gambar ke cache untuk pemakaian berikutnya.
        cache = img;
        // Mengembalikan gambar latar yang baru dibuat.
        return img;
    }

    /** True bila titik bukan bagian sungai, bunker, atau jalan. */
    private static boolean freeSpot(int x, int y) {
        // Menolak titik yang terlalu dekat dengan aliran sungai.
        if (Math.abs(x - GameWorld.riverX(y)) < 50) return false;
        Rectangle[] areaTerlarang = {GameWorld.D_BUNKER, GameWorld.E_BUNKER, GameWorld.ROAD_H, GameWorld.TRAIL_L, GameWorld.TRAIL_R};
        for (Rectangle rc : areaTerlarang) {
            // Menolak titik yang berada di dalam area bangunan atau jalan.
            if (rc.contains(x, y)) return false;
        }
        // Mengizinkan titik yang tidak terkena area terlarang.
        return true;
    }

    /** Menggambar satu petak jalan tanah beserta butiran pasirnya. */
    private static void dirt(Graphics2D g, Rectangle rc, Random r) {
        // Memakai warna cokelat tua untuk tepi jalan.
        g.setColor(new Color(0x7a5636));
        // Menggambar tepi jalan yang sedikit lebih lebar.
        g.fillRect(rc.x - 3, rc.y - 3, rc.width + 6, rc.height + 6);
        // Mengisi badan jalan dengan warna tanah lebih terang.
        g.setColor(new Color(0xa9825a));
        // Menggambar badan jalan sesuai ukuran area.
        g.fillRect(rc.x, rc.y, rc.width, rc.height);
        for (int i = 0; i < rc.width * rc.height / 60; i++) {
            // Memilih warna butiran pasir secara acak.
            g.setColor(new Color(r.nextBoolean() ? 0x8e6b46 : 0xc29a6c));
            // Menempatkan butiran pasir di dalam area jalan.
            g.fillRect(rc.x + r.nextInt(rc.width - 3), rc.y + r.nextInt(rc.height - 3), 3, 3);
        }
    }
}
