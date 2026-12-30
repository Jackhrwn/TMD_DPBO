// Menempatkan kelas Sprites pada paket tampilan permainan.
package ecowarrior.view;

// Mengimpor tipe hewan untuk memilih sprite yang tepat.
import ecowarrior.model.Animal;
// Mengimpor Color untuk pewarnaan elemen grafis.
import java.awt.Color;
// Mengimpor Font untuk teks pada papan markas.
import java.awt.Font;
// Mengimpor Graphics2D sebagai konteks penggambaran.
import java.awt.Graphics2D;
// Mengimpor RenderingHints agar teks dirender tajam.
import java.awt.RenderingHints;
// Mengimpor Shape untuk menyimpan area klip potret.
import java.awt.Shape;
// Mengimpor BufferedImage sebagai wadah hasil sprite.
import java.awt.image.BufferedImage;
// Mengimpor HashMap untuk menyimpan cache sprite.
import java.util.HashMap;
// Mengimpor Map sebagai tipe cache yang dipakai.
import java.util.Map;

// Mengimpor konstanta skala piksel dari kelas Pix.
import static ecowarrior.view.Pix.S;

/**
 * Semua sprite pixel art KARHUTLA digambar secara prosedural (original, tanpa aset luar).
 * Gambar disimpan dalam cache agar sprite yang sama tidak digambar ulang setiap frame.
 */
public final class Sprites {
    private Sprites() {}

    /** Cache gambar berdasarkan kunci unik tiap sprite. */
    // Menyimpan hasil sprite berdasarkan kunci uniknya.
    private static final Map<String, BufferedImage> CACHE = new HashMap<>();

    /** Ukuran kanvas pohon dalam satuan piksel besar. */
    // Menetapkan lebar dan tinggi dasar kanvas pohon.
    public static final int TW = 24, TH = 32;

    /** Lebar tajuk, tinggi tajuk, dan tinggi batang untuk tiga tingkat pertumbuhan pohon. */
    public static final int[] CANOPY_W = {12, 16, 20}, CANOPY_H = {10, 14, 18}, TRUNK_H = {7, 9, 11};

    /**
     * Menggambar pohon sesuai ukuran (0..2), variasi bentuk, state (0 sehat, 1 terbakar, 2 hangus),
     * dan penanda tajuk yang sebagian menghitam.
     */
    public static BufferedImage tree(int size, int variant, int state, boolean scorched) {
        // Merangkum parameter pohon menjadi kunci cache.
        String key = "t" + size + variant + state + scorched;
        // Mencari gambar pohon yang sudah tersimpan.
        BufferedImage img = CACHE.get(key);
        if (img == null) {
            // Membuat kanvas pohon baru dengan latar transparan.
            img = new BufferedImage(TW * S, TH * S, BufferedImage.TYPE_INT_ARGB);
            // Membuka konteks grafis untuk melukis pohon.
            Graphics2D g = img.createGraphics();
            // Melukis pohon pada posisi tengah bawah kanvas.
            paintTree(new Pix(g).at(TW / 2 * S, (TH - 1) * S, false), size, variant, state, scorched);
            // Melepaskan sumber daya konteks grafis.
            g.dispose();
            // Menyimpan gambar pohon ke dalam cache.
            CACHE.put(key, img);
        }
        // Mengembalikan gambar pohon yang siap digunakan.
        return img;
    }

    /** Melukis batang dan tajuk pohon ke kanvas piksel; dipakai oleh {@link #tree}. */
    private static void paintTree(Pix p, int size, int variant, int state, boolean scorched) {
        // Mengambil ukuran tajuk dan batang sesuai tingkat pohon.
        int cw = CANOPY_W[size], ch = CANOPY_H[size], th = TRUNK_H[size];
        // Menentukan lebar batang dan posisi awalnya.
        int tw = size == 0 ? 2 : 3, x0 = -1;
        int[] tr = state == 2 ? new int[]{0x1a1512, 0x2e2822, 0x453c33} : new int[]{0x3f2614, 0x6b4423, 0x8a5a2e};
        // Menghitung tinggi batang, lebih pendek pada pohon hangus.
        int trunkTop = state == 2 ? th + ch * 2 / 3 : th;
        // Menggambar batang utama dengan warna kayu.
        p.r(tr[1], x0, -trunkTop, tw, trunkTop);
        // Memberi sisi terang pada batang agar tampak bervolume.
        p.r(tr[2], x0, -trunkTop, 1, trunkTop);
        // Menegaskan tepi gelap di sisi kanan batang.
        p.r(tr[0], x0 + tw - 1, -trunkTop, 1, trunkTop);
        // Membuat bayangan pendek di pangkal batang.
        p.r(tr[1], x0 - 1, -1, tw + 2, 1);
        if (state == 2) {
            // Menambahkan dahan patah di sisi kiri.
            p.r(tr[1], -4, -trunkTop + 2, 3, 1);
            // Melengkapi ujung dahan kiri yang menjulur.
            p.r(tr[1], -5, -trunkTop + 1, 1, 1);
            // Menambahkan dahan patah di sisi kanan.
            p.r(tr[1], x0 + tw, -trunkTop + 4, 3, 1);
            // Membentuk ujung dahan kanan yang terpisah.
            p.r(tr[1], x0 + tw + 3, -trunkTop + 3, 1, 1);
            // Menyisakan serpihan dahan di tengah atas.
            p.r(tr[1], -1, -trunkTop - 1, 1, 1);
            // Menggambar tumpukan arang di tanah.
            p.r(0x5a5a5a, -3, -1, 7, 1);
            // Memberi kilau abu-abu pada arang.
            p.r(0x7a7a7a, -2, -1, 3, 1);
            // Menambahkan bara oranye yang masih hidup.
            p.r(0xff6a1a, 2, -1, 1, 1);
            // Memberi titik bara terang di kiri.
            p.r(0xff9a2a, -3, -1, 1, 1);
            // Menghentikan penggambaran karena tajuk sudah hangus.
            return;
        }
        int[] pal = state == 1 ? new int[]{0x2a0e08, 0x5a1c0e, 0x8a3412, 0xc2561a, 0xf08a28}
                : scorched ? new int[]{0x2a2a1a, 0x3d4a24, 0x546a2c, 0x7a8a38, 0x9aa04a}
                : new int[]{0x163f22, 0x24602d, 0x2f7d36, 0x4a9d44, 0x74bd5a};
        // Menentukan batas bawah dan atas tajuk.
        int bottom = -(th - 3), top = bottom - ch;
        for (int j = 0; j < ch; j++) {
            // Menghitung posisi vertikal relatif baris tajuk.
            double ry = (j + 0.5 - ch / 2.0) / (ch / 2.0);
            // Menghitung lebar tajuk dengan variasi bergelombang.
            double hw = (cw / 2.0) * Math.sqrt(Math.max(0, 1 - ry * ry)) * (1 + 0.10 * Math.sin(j * 2.3 + variant * 1.7));
            // Membulatkan lebar tajuk menjadi jumlah piksel.
            int n = (int) Math.ceil(hw);
            for (int i = -n; i < n; i++) {
                // Menentukan titik tengah piksel secara horizontal.
                double cx = i + 0.5;
                // Melewati piksel yang berada di luar lengkungan.
                if (Math.abs(cx) > hw) continue;
                // Menandai piksel tepi untuk warna lebih gelap.
                boolean edge = j == 0 || j == ch - 1 || Math.abs(cx) > hw - 1;
                // Menyiapkan variabel warna piksel tajuk.
                int c;
                // Memakai warna tepi pada pinggiran tajuk.
                if (edge) c = pal[0];
                else {
                    // Menghitung bayangan dari posisi dan noise.
                    double shade = 0.55 - 0.30 * (cx / (cw / 2.0)) - 0.35 * ry + (Pix.noise(i, j, size * 7 + variant) - 0.5) * 0.55;
                    // Memilih tingkat warna hijau sesuai bayangan.
                    c = shade < 0.15 ? pal[1] : shade < 0.38 ? pal[2] : shade < 0.62 ? pal[3] : pal[4];
                }
                // Menaruh piksel tajuk pada posisi hasil perhitungan.
                p.r(c, i, top + j, 1, 1);
            }
        }
    }


    /** Semak bundar kecil; varian 1 berbunga merah muda, varian 2 berbunga kuning. */
    public static BufferedImage bush(int variant) {
        // Membuat kunci cache khusus varian semak.
        String key = "b" + variant;
        // Mengambil gambar semak dari cache.
        BufferedImage img = CACHE.get(key);
        if (img == null) {
            // Menyiapkan kanvas semak berukuran tetap.
            img = new BufferedImage(14 * S, 9 * S, BufferedImage.TYPE_INT_ARGB);
            // Membuka konteks grafis untuk semak.
            Graphics2D g = img.createGraphics();
            // Menempatkan pena di dasar tengah semak.
            Pix p = new Pix(g).at(7 * S, 8 * S, false);
            int[] pal = {0x1d5a2a, 0x2d7d38, 0x45a043, 0x6cc255};
            // Menentukan lebar dan tinggi bidang semak.
            int w = 10 + variant, h = 6;
            for (int j = 0; j < h; j++) {
                // Menghitung posisi vertikal untuk lengkungan semak.
                double ry = (j + 0.5 - h / 2.0) / (h / 2.0);
                // Menghitung setengah lebar semak tiap baris.
                double hw = (w / 2.0) * Math.sqrt(Math.max(0, 1 - ry * ry));
                for (int i = -(int) Math.ceil(hw); i < (int) Math.ceil(hw); i++) {
                    // Mengabaikan piksel di luar bentuk semak.
                    if (Math.abs(i + 0.5) > hw) continue;
                    // Mengambil noise sebagai variasi warna daun.
                    float n = Pix.noise(i, j, variant + 3);
                    // Memilih warna daun berdasarkan posisi dan noise.
                    int c = (j == 0 || j == h - 1) ? pal[0] : n < 0.3 ? pal[1] : n < 0.8 ? pal[2] : pal[3];
                    // Menggambar piksel semak pada baris tersebut.
                    p.r(c, i, -h + j, 1, 1);
                }
            }
            if (variant == 1) { p.r(0xff8fb1, -2, -5, 1, 1); p.r(0xff8fb1, 2, -3, 1, 1); }
            if (variant == 2) { p.r(0xf6e05a, -1, -4, 1, 1); p.r(0xffffff, 3, -5, 1, 1); }
            // Menutup konteks grafis semak.
            g.dispose();
            // Menyimpan semak ke cache untuk pemakaian ulang.
            CACHE.put(key, img);
        }
        // Mengembalikan gambar semak yang sudah jadi.
        return img;
    }

    /** Batu abu-abu dengan sedikit lumut; varian menentukan lebar dan tinggi batu. */
    public static BufferedImage rock(int variant) {
        // Membuat kunci cache untuk varian batu.
        String key = "r" + variant;
        // Mengambil gambar batu dari cache.
        BufferedImage img = CACHE.get(key);
        if (img == null) {
            // Menyiapkan kanvas batu dengan latar transparan.
            img = new BufferedImage(14 * S, 10 * S, BufferedImage.TYPE_INT_ARGB);
            // Membuka konteks grafis untuk batu.
            Graphics2D g = img.createGraphics();
            // Menempatkan pena di dasar tengah batu.
            Pix p = new Pix(g).at(7 * S, 9 * S, false);
            // Menentukan lebar dan tinggi batu sesuai varian.
            int w = 9 + variant * 2, h = 6 + variant;
            for (int j = 0; j < h; j++) {
                // Menghitung posisi vertikal untuk bentuk batu.
                double ry = (j + 0.5 - h / 2.0) / (h / 2.0);
                // Menghitung setengah lebar batu dengan profil tumpul.
                double hw = (w / 2.0) * Math.pow(Math.max(0, 1 - ry * ry), 0.35);
                for (int i = -(int) Math.ceil(hw); i < (int) Math.ceil(hw); i++) {
                    // Melewati piksel di luar bentuk batu.
                    if (Math.abs(i + 0.5) > hw) continue;
                    // Menandai piksel tepi batu.
                    boolean edge = j == h - 1 || Math.abs(i + 0.5) > hw - 1;
                    // Menghitung bayangan dari arah cahaya dan noise.
                    float s = 0.5f - (float) (i + 0.5) / w * 0.6f - (float) ry * 0.3f + (Pix.noise(i, j, 9 + variant) - 0.5f) * 0.3f;
                    // Memilih warna batu berdasarkan nilai bayangan.
                    int c = edge ? 0x3a3f46 : s < 0.3 ? 0x6a7078 : s < 0.55 ? 0x8a9199 : 0xaab2ba;
                    // Menggambar piksel batu pada posisi saat ini.
                    p.r(c, i, -h + j, 1, 1);
                }
            }
            // Menambahkan sedikit lumut di permukaan batu.
            p.r(0x5a8a4a, -2, -h, 2, 1);
            // Menutup konteks grafis batu.
            g.dispose();
            // Menyimpan batu ke cache.
            CACHE.put(key, img);
        }
        // Mengembalikan gambar batu yang siap dipakai.
        return img;
    }

    /** Tumpukan abu semi-transparan yang tersisa setelah pohon atau semak terbakar. */
    public static BufferedImage ash() {
        // Mengambil gambar abu dari cache.
        BufferedImage img = CACHE.get("ash");
        if (img == null) {
            // Membuat kanvas abu dengan latar transparan.
            img = new BufferedImage(16 * S, 8 * S, BufferedImage.TYPE_INT_ARGB);
            // Membuka konteks grafis untuk abu.
            Graphics2D g = img.createGraphics();
            // Menempatkan pena di tengah bawah kanvas.
            Pix p = new Pix(g).at(8 * S, 4 * S, false);
            for (int j = -3; j < 3; j++) {
                // Menghitung lebar abu pada tiap baris.
                double hw = 7.5 * Math.sqrt(1 - (j + 0.5) * (j + 0.5) / 9.0);
                for (int i = -8; i < 8; i++) {
                    // Melewati piksel di luar tumpukan abu.
                    if (Math.abs(i + 0.5) > hw) continue;
                    // Mengambil noise untuk variasi warna abu.
                    float n = Pix.noise(i, j, 77);
                    // Menggambar piksel abu semi-transparan.
                    p.ra(n < 0.4 ? 0x14120f : n < 0.8 ? 0x25201b : 0x3a332c, 200, i, j, 1, 1);
                }
            }
            // Menutup konteks grafis abu.
            g.dispose();
            // Menyimpan gambar abu ke cache.
            CACHE.put("ash", img);
        }
        // Mengembalikan gambar abu yang sudah dibuat.
        return img;
    }


    /** Api dengan kaki di (0,0). intensity 0.5 .. 1.5 menentukan tinggi nyala. */
    public static void fire(Pix p, float t, float intensity) {
        int[] xs = {-5, -3, -1, 1, 3};
        float[] prof = {0.7f, 0.95f, 1.2f, 0.95f, 0.7f};
        for (int i = 0; i < 5; i++) {
            // Menghitung kedipan nyala berdasarkan waktu.
            float flick = 0.55f + 0.45f * (float) Math.sin(t * 9 + i * 1.9);
            // Menentukan tinggi tiap lidah api.
            int h = Math.max(2, Math.round(8 * intensity * prof[i] * flick));
            // Menggambar lapisan luar api berwarna merah.
            p.r(0xd8301a, xs[i], -h, 2, h);
            // Menambahkan lapisan api oranye.
            p.r(0xff7a1e, xs[i], -Math.max(1, Math.round(h * 0.75f)), 2, Math.max(1, Math.round(h * 0.75f)));
            // Menggambar inti kuning pada api.
            p.r(0xffd23f, xs[i], -Math.max(1, Math.round(h * 0.45f)), 2, Math.max(1, Math.round(h * 0.45f)));
            // Memberi puncak terang pada lidah tengah.
            if (i == 2) p.r(0xfff3b0, xs[i], -Math.max(1, Math.round(h * 0.2f)), 2, Math.max(1, Math.round(h * 0.2f)));
        }
        // Membuat alas bara di permukaan tanah.
        p.r(0xd8301a, -6, -1, 12, 1);
    }


    // Menyimpan warna jaket dan kulit Eco Warrior.
    private static final int JACKET = 0xe8a21a, JACKET_D = 0xb87a0e, SKIN = 0xf0c08a;

    /** Eco Warrior dengan skin standar. */
    public static void eco(Pix p, int frame, boolean moving, boolean spraying, boolean rescuing, boolean sprayPuff) {
        // Memanggil versi lengkap dengan skin bawaan.
        eco(p, frame, moving, spraying, rescuing, sprayPuff, 0);
    }

    /**
     * Palet tiap skin: {helm, kilau helm, lidah helm, pita helm, jaket, bayangan jaket, strip reflektif}.
     * Indeks sesuai urutan enum model.Skin.
     */
    public static final int[][] SKIN_COLORS = {
            {0xd62828, 0xff6a5a, 0x9b1b1b, 0xffd23f, 0xe8a21a, 0xb87a0e, 0xe8eef2},
            {0x2e7d32, 0x66bb6a, 0x1b5e20, 0xe8f5a0, 0x5f8a3a, 0x3f6128, 0xe8eef2},
            {0x1565c0, 0x64b5f6, 0x0d3c78, 0x9be7ff, 0x2a8fd0, 0x1b6a9e, 0xffffff},
            {0x202228, 0x50545e, 0x0f1014, 0xff7a1e, 0x3a3f4a, 0x262a33, 0xff9a4a},
            {0xd4a72c, 0xffe27a, 0x9a7410, 0xffffff, 0xf4f0e0, 0xc9c2a8, 0xe6b832},
            {0x6a1b9a, 0xba68c8, 0x38006b, 0xffb74d, 0x8e44ad, 0x5e2d79, 0xffe082},
            {0x00897b, 0x4db6ac, 0x004d40, 0xf48fb1, 0x26a69a, 0x00695c, 0xffffff}
    };

    /** Warna lambang dada khusus skin (0 = tanpa lambang). Indeks sesuai urutan enum model.Skin. */
    private static final int[] SKIN_EMBLEM = {0, 0, 0, 0, 0, 0xffe082, 0xf48fb1};

    /**
     * Menggambar Eco Warrior dengan palet skin tertentu. Posisi kaki di (0,0); frame dan status
     * menentukan animasi jalan serta pose menyemprot/menyelamatkan.
     */
    public static void eco(Pix p, int frame, boolean moving, boolean spraying, boolean rescuing, boolean sprayPuff, int skin) {
        // Memilih palet warna sesuai skin aktif.
        int[] c = SKIN_COLORS[Math.max(0, Math.min(SKIN_COLORS.length - 1, skin))];
        // Memberi nama tiap warna palet agar ringkas.
        final int HELM = c[0], HELM_L = c[1], HELM_D = c[2], BAND = c[3], JACKET = c[4], JACKET_D = c[5], REFLECT = c[6];
        // Menentukan frame animasi; diam memakai frame nol.
        int f = moving ? frame & 3 : 0;
        // Menandai kaki yang terangkat pada fase langkah.
        int l1 = f == 1 ? 1 : 0, l2 = f == 3 ? 1 : 0;
        // Mengangkat badan sedikit saat melangkah.
        int u = (moving && (f == 1 || f == 3)) ? -1 : 0;
        // Menggambar bayangan di bawah karakter.
        p.ra(0x000000, 70, -6, -1, 12, 2);
        // Menggambar kaki kiri bagian celana.
        p.r(0x2a3350, -3, -6, 2, 5 - l1);
        // Menggambar kaki kanan bagian celana.
        p.r(0x2a3350, 1, -6, 2, 5 - l2);
        // Menambahkan sepatu kiri yang terangkat.
        p.r(0x151515, -3, -1 - l1, 3, 1);
        // Menambahkan sepatu kanan yang terangkat.
        p.r(0x151515, 1, -1 - l2, 3, 1);
        // Menggambar lengan kiri berwarna biru.
        p.r(0x3f6fa8, -7, -12 + u, 3, 6);
        // Memberi kilau terang pada lengan kiri.
        p.r(0x7fb6e8, -7, -12 + u, 1, 6);
        // Menambahkan bayangan di sisi dalam lengan.
        p.r(0x2c4f7c, -5, -12 + u, 1, 6);
        // Menggambar badan jaket utama.
        p.r(JACKET, -4, -12 + u, 8, 6);
        // Memberi bayangan pada sisi kanan jaket.
        p.r(JACKET_D, 3, -12 + u, 1, 6);
        // Menambahkan strip reflektif di jaket.
        p.r(REFLECT, -4, -9 + u, 8, 1);
        if (skin > 0 && skin < SKIN_EMBLEM.length && SKIN_EMBLEM[skin] != 0) {
            // Menggambar bagian atas lambang dada.
            p.r(SKIN_EMBLEM[skin], 1, -12 + u, 1, 1);
            // Membentuk bagian tengah lambang dada.
            p.r(SKIN_EMBLEM[skin], 0, -11 + u, 3, 1);
            // Melengkapi bagian bawah lambang dada.
            p.r(SKIN_EMBLEM[skin], 1, -10 + u, 1, 1);
        }
        // Menggambar sabuk gelap di pinggang.
        p.r(0x2a2a2a, -4, -6 + u, 8, 1);
        // Menggambar wajah dengan warna kulit.
        p.r(SKIN, -3, -15 + u, 6, 3);
        // Menambahkan mata kiri.
        p.r(0x1a1a1a, 0, -14 + u, 1, 1);
        // Menambahkan mata kanan.
        p.r(0x1a1a1a, 2, -14 + u, 1, 1);
        // Menggambar helm utama karakter.
        p.r(HELM, -4, -19 + u, 8, 4);
        // Memberi kilau pada sisi kiri helm.
        p.r(HELM_L, -3, -19 + u, 3, 1);
        // Menambahkan pita warna pada helm.
        p.r(BAND, -4, -17 + u, 8, 1);
        // Membentuk bayangan tepi bawah helm.
        p.r(HELM_D, 1, -15 + u, 5, 1);
        // Menaruh lampu kecil di sisi helm.
        p.r(0xfff6c0, 3, -18 + u, 1, 1);
        if (spraying) {
            // Menggambar lengan kanan saat menyemprot.
            p.r(JACKET, 3, -11 + u, 4, 2);
            // Menambahkan gagang nosel berwarna gelap.
            p.r(0x333333, 6, -11 + u, 1, 2);
            // Menggambar ujung logam nosel.
            p.r(0xaab4bd, 7, -11 + u, 3, 1);
            // Menambahkan gumpalan kabut air bila aktif.
            if (sprayPuff) p.r(0x9fe3ff, 10, -11 + u, 2, 1);
        } else if (rescuing) {
            // Mengulurkan lengan untuk menyelamatkan hewan.
            p.r(JACKET, 3, -10 + u, 4, 2);
            // Menambahkan tangan di ujung lengan.
            p.r(SKIN, 7, -10 + u, 1, 2);
            // Memberi tetesan air di dekat tangan.
            p.r(0x6fd5ff, 8, -11 + u, 1, 1);
        } else {
            // Menggambar lengan kanan dalam posisi santai.
            p.r(JACKET_D, 3, -11 + u, 2, 4);
            // Menambahkan sarung tangan di ujung lengan.
            p.r(0x333333, 3, -7 + u, 2, 1);
        }
    }

    /**
     * Potret kecil Eco Warrior (kepala dan dada) di dalam kotak size x size piksel layar.
     * Ukurannya mengikuti kotak, bukan sprite penuh, sehingga tidak menutupi elemen di sekitarnya.
     */
    public static void ecoPortrait(Graphics2D g, int x, int y, int size, int skin) {
        // Menyimpan area klip lama untuk dipulihkan.
        Shape oldClip = g.getClip();
        // Membatasi lukisan pada kotak potret.
        g.setClip(x, y, size, size);
        // Mengisi latar potret dengan hijau gelap.
        g.setColor(new Color(0x2f5a3a));
        // Melukis latar kotak potret.
        g.fillRect(x, y, size, size);
        // Menempatkan karakter agar kepala berada di tengah.
        Pix pen = new Pix(g).at(x + size / 2 + 5, y + 19 * S, false);
        // Menggambar Eco Warrior tanpa animasi.
        eco(pen, 0, false, false, false, false, skin);
        // Memulihkan area klip seperti semula.
        g.setClip(oldClip);
    }

    /**
     * Palet skin Destroyer: {baju, bayangan baju, celana, topi, aksen topi, kacamata, jeriken, rantai}.
     * Indeks 0 = bawaan, indeks 1..5 = 5 skin Destroyer dari Shop.
     */
    public static final int[][] DESTROYER_SKINS = {
            {0xf6f6f2, 0xc7cbd2, 0x16161c, 0x20202a, 0xc62d2d, 0x111111, 0xc62d2d, 0xe6c14a},
            {0xb71c1c, 0x7f0000, 0x1e1818, 0xd84315, 0xffab00, 0xff6d00, 0xff9100, 0xffd54f},
            {0x4a148c, 0x311b92, 0x151524, 0x1c1c2e, 0x00e5ff, 0x00e5ff, 0xd500f9, 0x64ffda},
            {0x455a64, 0x263238, 0x1c2428, 0x37474f, 0x90a4ae, 0x80deea, 0x78909c, 0xcfd8dc},
            {0x1c1c20, 0x0c0c0e, 0x141418, 0xe6b832, 0xfff0a0, 0xb71c1c, 0xd84315, 0xffd740},
            {0x2b1b1e, 0x1a0e10, 0x181214, 0x3a2024, 0xff5722, 0xffc107, 0xff3d00, 0xffab40}
    };

    /** Destroyer dengan skin bawaan. */
    public static void destroyer(Pix p, int frame, boolean moving, boolean igniting, boolean throwing, float t) {
        // Meneruskan pemanggilan dengan skin Destroyer bawaan.
        destroyer(p, frame, moving, igniting, throwing, t, 0);
    }

    /** Destroyer dengan pilihan skin (0 = standar, 1..5 = skin Shop). */
    public static void destroyer(Pix p, int frame, boolean moving, boolean igniting, boolean throwing, float t, int skin) {
        // Membatasi indeks skin agar tetap valid.
        int skinIdx = Math.max(0, Math.min(DESTROYER_SKINS.length - 1, skin));
        // Mengambil palet warna skin terpilih.
        int[] c = DESTROYER_SKINS[skinIdx];
        // Memberi nama warna palet Destroyer.
        final int SHIRT = c[0], SHIRT_D = c[1], PANTS = c[2], HAT = c[3], HAT_ACC = c[4], GLASSES = c[5], CAN = c[6], CHAIN = c[7];
        // Menentukan frame animasi saat berjalan.
        int f = moving ? frame & 3 : 0;
        // Menandai kaki yang terangkat pada fase langkah.
        int l1 = f == 1 ? 1 : 0, l2 = f == 3 ? 1 : 0;
        // Mengangkat badan sedikit ketika berjalan.
        int u = (moving && (f == 1 || f == 3)) ? -1 : 0;
        // Menggambar bayangan di bawah Destroyer.
        p.ra(0x000000, 70, -6, -1, 12, 2);
        // Menggambar kaki kiri bagian celana.
        p.r(PANTS, -3, -6, 2, 5 - l1);
        // Menggambar kaki kanan bagian celana.
        p.r(PANTS, 1, -6, 2, 5 - l2);
        // Menambahkan sepatu kiri.
        p.r(0x3a3a44, -3, -1 - l1, 3, 1);
        // Menambahkan sepatu kanan.
        p.r(0x3a3a44, 1, -1 - l2, 3, 1);
        // Menggambar jeriken di sisi kiri.
        p.r(CAN, -7, -9 + u, 3, 4);
        // Memberi tutup merah pada jeriken.
        p.r(0x8a1a1a, -6, -10 + u, 1, 1);
        // Menggambar badan kaus Destroyer.
        p.r(SHIRT, -4, -12 + u, 8, 6);
        // Menambahkan bayangan pada sisi kanan kaus.
        p.r(SHIRT_D, 3, -12 + u, 1, 6);
        // Menampilkan sedikit kulit di leher.
        p.r(0xd9a066, -1, -12 + u, 2, 1);
        // Menggambar rantai di dada.
        p.r(CHAIN, -1, -11 + u, 2, 1);
        if (skinIdx == 5) {
            // Menambahkan aksen oranye untuk skin khusus.
            p.r(0xff5722, 0, -10 + u, 2, 2);
        }
        // Menyelesaikan bagian pinggang celana.
        p.r(PANTS, -4, -6 + u, 8, 1);
        // Memberi detail rantai di pinggang.
        p.r(CHAIN, 0, -6 + u, 1, 1);
        // Menggambar wajah Destroyer.
        p.r(0xd9a066, -3, -15 + u, 6, 3);
        // Menambahkan kacamata gelap.
        p.r(GLASSES, -1, -14 + u, 4, 1);
        // Menggambar mulut dengan warna cokelat.
        p.r(0x8a4b2a, 1, -12 + u, 2, 1);
        // Menggambar topi utama Destroyer.
        p.r(HAT, -4, -18 + u, 8, 3);
        // Membentuk bagian depan topi.
        p.r(HAT, 1, -15 + u, 6, 1);
        // Menambahkan aksen warna pada topi.
        p.r(HAT_ACC, 2, -17 + u, 1, 1);
        if (skinIdx == 4) {
            // Menambah garis aksen pertama pada topi.
            p.r(HAT_ACC, -4, -19 + u, 2, 1);
            // Menambah garis aksen kedua pada topi.
            p.r(HAT_ACC, -1, -19 + u, 2, 1);
            // Menambah garis aksen ketiga pada topi.
            p.r(HAT_ACC, 2, -19 + u, 2, 1);
        } else if (skinIdx == 5) {
            // Memberi pita lebar pada topi skin khusus.
            p.r(HAT_ACC, -3, -18 + u, 6, 1);
        }
        if (igniting) {
            // Menggambar lengan yang mengarah ke jeriken.
            p.r(SHIRT, 3, -10 + u, 4, 2);
            // Menambahkan tangan di dekat jeriken.
            p.r(0xd9a066, 7, -10 + u, 1, 2);
            // Menggambar gagang obor.
            p.r(0x6b4423, 8, -10 + u, 4, 1);
            // Menghitung variasi nyala obor dari waktu.
            int fl = ((int) (t * 12)) % 2;
            // Menggambar lidah api obor yang berkedip.
            p.r(0xff8a1e, 12, -12 + u - fl, 2, 3 + fl);
            // Memberi inti terang pada api obor.
            p.r(0xffd84a, 12, -11 + u, 1, 1);
        } else if (throwing) {
            // Mengangkat lengan untuk melempar bom.
            p.r(SHIRT, 3, -14 + u, 2, 4);
            // Menambahkan tangan yang memegang bom.
            p.r(0xd9a066, 4, -16 + u, 2, 2);
            // Menggambar badan bom hijau.
            p.r(0x3aa655, 5, -19 + u, 2, 3);
            // Menambahkan nyala pada sumbu bom.
            p.r(0xff8a1e, 5, -21 + u, 2, 2);
        } else {
            // Menggambar lengan kanan dalam posisi diam.
            p.r(SHIRT_D, 3, -11 + u, 2, 4);
            // Menambahkan sarung tangan di ujung lengan.
            p.r(0xd9a066, 3, -7 + u, 2, 1);
        }
    }

    /** Karakter tumbang (Eco Warrior gugur atau Destroyer lumpuh). */
    public static void lying(Pix p, boolean eco, float t) {
        // Menggambar bayangan panjang di bawah tubuh.
        p.ra(0x000000, 70, -9, -1, 18, 2);
        // Menggambar kaki celana karakter tumbang.
        p.r(eco ? 0x2a3350 : 0x16161c, 3, -3, 5, 3);
        // Menambahkan sepatu di ujung kaki.
        p.r(eco ? 0x151515 : 0x3a3a44, 8, -3, 1, 3);
        // Menggambar badan sesuai karakter.
        p.r(eco ? JACKET : 0xf6f6f2, -5, -4, 8, 4);
        // Menambahkan strip reflektif untuk Eco Warrior.
        if (eco) p.r(0xe8eef2, -1, -4, 1, 4);
        // Menggambar kepala di sisi kiri tubuh.
        p.r(eco ? SKIN : 0xd9a066, -8, -4, 3, 3);
        // Menambahkan helm atau topi sesuai karakter.
        p.r(eco ? 0xd62828 : 0x20202a, -9, -5, 3, 2);
        // Memberi satu mata kecil pada wajah.
        p.r(0x111111, -7, -3, 1, 1);
    }


    /** Orangutan berbulu oranye dengan lengan panjang dan wajah gelap. */
    public static void orangutan(Pix p, int frame, boolean moving) {
        // Menentukan gerakan naik-turun saat berjalan.
        int b = moving && (frame & 1) == 1 ? 1 : 0;
        // Menggambar bayangan orangutan.
        p.ra(0x000000, 70, -6, -1, 12, 2);
        // Menggambar kaki kiri.
        p.r(0x93440f, -3, -3, 2, 3);
        // Menggambar kaki kanan.
        p.r(0x93440f, 2, -3, 2, 3);
        // Menggambar lengan kiri yang panjang.
        p.r(0x93440f, -7, -8 - b, 2, 8 - b);
        // Menggambar lengan kanan sesuai fase langkah.
        p.r(0x93440f, 5, -8 - b, 2, 8 - (moving && b == 0 ? 2 : 0));
        // Menggambar badan berbulu oranye.
        p.r(0xc9651c, -5, -9 - b, 10, 7);
        // Memberi warna lebih terang pada dada.
        p.r(0xe08a3a, -3, -7 - b, 5, 4);
        // Menggambar kepala orangutan.
        p.r(0xc9651c, 0, -14 - b, 6, 6);
        // Menambahkan bulu gelap di atas kepala.
        p.r(0x93440f, 0, -15 - b, 5, 1);
        // Menggambar wajah dengan kulit terang.
        p.r(0xe8b480, 2, -12 - b, 4, 4);
        // Menambahkan mata kiri.
        p.r(0x222222, 3, -11 - b, 1, 1);
        // Menambahkan mata kanan.
        p.r(0x222222, 5, -11 - b, 1, 1);
        // Menggambar moncong atau mulut.
        p.r(0x7a4a2a, 3, -9 - b, 2, 1);
    }

    /** Bekantan dengan hidung besar khas dan ekor panjang. */
    public static void bekantan(Pix p, int frame, boolean moving) {
        // Menentukan naik-turun tubuh saat berjalan.
        int b = moving && (frame & 1) == 1 ? 1 : 0;
        // Menggambar bayangan bekantan.
        p.ra(0x000000, 70, -7, -1, 14, 2);
        // Menggambar ekor panjang di sisi kiri.
        p.r(0xbdbdb0, -9, -9, 1, 6);
        // Melengkungkan ujung ekor.
        p.r(0xbdbdb0, -8, -4, 3, 1);
        // Menggambar kaki kiri.
        p.r(0x8a5f33, -3, -3, 2, 3);
        // Menggambar kaki kanan.
        p.r(0x8a5f33, 2, -3, 2, 3);
        // Menggambar badan bekantan.
        p.r(0xb98550, -5, -9 - b, 10, 6);
        // Memberi warna terang pada perut.
        p.r(0xe6cfa0, -2, -6 - b, 5, 3);
        // Menggambar lengan kanan.
        p.r(0x8a5f33, 4, -8 - b, 2, 5);
        // Menggambar kepala bekantan.
        p.r(0xa5532b, 3, -13 - b, 5, 5);
        // Menambahkan bulu gelap di atas kepala.
        p.r(0x7a3a1c, 3, -14 - b, 5, 1);
        // Menggambar hidung besar khas bekantan.
        p.r(0xe3a07a, 7, -11 - b, 3, 3);
        // Menambahkan satu mata.
        p.r(0x222222, 5, -12 - b, 1, 1);
    }

    /** Burung enggang yang terbang; sayap mengepak mengikuti waktu {@code t}. */
    public static void enggang(Pix p, float t) {
        // Menentukan fase kepakan sayap.
        int fl = ((int) (t * 8)) & 1;
        // Menggambar bayangan burung.
        p.ra(0x000000, 50, -5, -1, 10, 2);
        // Menetapkan ketinggian acuan tubuh.
        int h = 10;
        // Menggambar bulu ekor berwarna putih.
        p.r(0xf4f4f4, -9, -13 - h + 8, 5, 3);
        // Memberi garis gelap pada ekor.
        p.r(0x1c1c22, -7, -13 - h + 8, 1, 3);
        // Menggambar badan burung berwarna gelap.
        p.r(0x1c1c22, -4, -14 - h + 8, 8, 5);
        // Menggambar kepala berwarna putih.
        p.r(0xf4f4ee, 3, -18 - h + 8, 4, 4);
        // Menggambar paruh kuning.
        p.r(0xf2b21a, 7, -17 - h + 8, 5, 2);
        // Menambahkan mahkota merah pada paruh.
        p.r(0xe2481e, 7, -19 - h + 8, 4, 2);
        // Menambahkan mata burung.
        p.r(0x111111, 5, -17 - h + 8, 1, 1);
        // Menggambar sayap terangkat.
        if (fl == 0) p.r(0x2a2a33, -3, -20 - h + 8, 5, 6);
        // Menggambar sayap saat mengepak ke bawah.
        else p.r(0x2a2a33, -5, -12 - h + 8, 9, 3);
    }

    /** Macan dahan dengan corak awan khas dan ekor panjang. */
    public static void macanDahan(Pix p, int frame, boolean moving) {
        // Menentukan fase langkah macan dahan.
        int a = moving ? frame & 1 : 0;
        // Menggambar bayangan tubuh.
        p.ra(0x000000, 70, -9, -1, 18, 2);
        // Menggambar pangkal ekor panjang.
        p.r(0xc9b27a, -14, -9, 6, 2);
        // Memberi corak gelap pada ekor.
        p.r(0x4a3d28, -12, -9, 1, 2);
        // Melengkungkan ujung ekor.
        p.r(0xc9b27a, -15, -10, 2, 2);
        // Menggambar kaki depan yang melangkah.
        p.r(0xb09a64, -7, -3 - a, 2, 3 + a);
        // Menggambar kaki depan kedua.
        p.r(0xb09a64, -3, -3, 2, 3);
        // Menggambar kaki belakang yang melangkah.
        p.r(0xb09a64, 2, -3 - (1 - a), 2, 3 + (1 - a));
        // Menggambar kaki belakang kedua.
        p.r(0xb09a64, 5, -3, 2, 3);
        // Menggambar badan macan dahan.
        p.r(0xc9b27a, -8, -8, 14, 5);
        // Memberi warna terang pada perut.
        p.r(0xe6d8b0, -7, -4, 12, 1);
        // Menambahkan corak awan pertama.
        p.r(0x4a3d28, -6, -8, 3, 2);
        // Menambahkan corak awan kedua.
        p.r(0x4a3d28, -1, -7, 3, 2);
        // Menambahkan corak awan ketiga.
        p.r(0x4a3d28, 3, -8, 2, 2);
        // Menggambar kepala macan dahan.
        p.r(0xc9b27a, 6, -11, 6, 5);
        // Menggambar telinga kiri.
        p.r(0xc9b27a, 6, -12, 2, 1);
        // Menggambar telinga kanan.
        p.r(0xc9b27a, 10, -12, 2, 1);
        // Menambahkan garis gelap di wajah.
        p.r(0x4a3d28, 7, -10, 1, 2);
        // Menambahkan mata.
        p.r(0x222222, 9, -9, 1, 1);
        // Menggambar hidung merah muda.
        p.r(0xe28b8b, 11, -8, 1, 1);
    }

    /** Menggambar sprite seluruh jenis hewan (4 bawaan + 10 hewan baru dari Shop). */
    /**
     * Menggambar sprite seluruh jenis hewan (4 bawaan + 10 hewan baru dari Shop).
     * Metode ini menjadi titik masuk tunggal agar pemanggil tidak perlu memilih metode per hewan.
     */
    public static void animal(Pix p, Animal.Type type, int frame, boolean moving, float t) {
        switch (type) {
            // Menggambar sprite orangutan.
            case ORANGUTAN: orangutan(p, frame, moving); break;
            // Menggambar sprite bekantan.
            case BEKANTAN: bekantan(p, frame, moving); break;
            // Menggambar enggang dengan animasi sayap.
            case ENGGANG: enggang(p, t); break;
            // Menggambar sprite macan dahan.
            case MACAN_DAHAN: macanDahan(p, frame, moving); break;
            // Menggambar sprite beruang madu.
            case BERUANG_MADU: beruangMadu(p, frame, moving); break;
            // Menggambar sprite trenggiling.
            case TRENGGILING: trenggiling(p, frame, moving); break;
            // Menggambar sprite kukang.
            case KUKANG: kukang(p, frame, moving); break;
            // Menggambar sprite rusa sambar.
            case RUSA_SAMBAR: rusaSambar(p, frame, moving); break;
            // Menggambar sprite tapir.
            case TAPIR: tapir(p, frame, moving); break;
            // Menggambar sprite tarsius.
            case TARSIUS: tarsius(p, frame, moving); break;
            // Menggambar kuau raja dengan animasi sayap.
            case KUAU_RAJA: kuauRaja(p, t); break;
            // Menggambar sprite kancil.
            case KANCIL: kancil(p, frame, moving); break;
            // Menggambar sprite owa.
            case OWA: owa(p, frame, moving); break;
            // Memakai badak untuk tipe hewan lainnya.
            default: badak(p, frame, moving); break;
        }
    }

    /** Beruang madu hitam dengan tanda kuning di dada. */
    public static void beruangMadu(Pix p, int frame, boolean moving) {
        // Menentukan naik-turun tubuh saat berjalan.
        int b = moving && (frame & 1) == 1 ? 1 : 0;
        // Menggambar bayangan beruang madu.
        p.ra(0x000000, 70, -7, -1, 14, 2);
        // Menggambar kaki kiri.
        p.r(0x1a1a22, -4, -3, 2, 3);
        // Menggambar kaki kanan yang melangkah.
        p.r(0x1a1a22, 2, -3 - b, 2, 3 + b);
        // Menggambar badan beruang.
        p.r(0x1e2028, -6, -10 - b, 11, 7);
        // Menggambar tanda kuning di dada.
        p.r(0xf2b632, 1, -8 - b, 4, 2);
        // Melengkapi bentuk tanda dada.
        p.r(0xf2b632, 2, -6 - b, 2, 1);
        // Menggambar kepala beruang.
        p.r(0x1e2028, 3, -14 - b, 6, 6);
        // Menggambar telinga kiri.
        p.r(0x1a1a22, 3, -15 - b, 2, 2);
        // Menggambar telinga kanan.
        p.r(0x1a1a22, 7, -15 - b, 2, 2);
        // Menggambar moncong berwarna cokelat terang.
        p.r(0xd49a62, 6, -11 - b, 4, 3);
        // Menambahkan mata.
        p.r(0x111111, 9, -11 - b, 1, 1);
        // Memberi kilau putih pada mata.
        p.r(0xffffff, 7, -13 - b, 1, 1);
    }

    /** Trenggiling bersisik cokelat dengan ekor lebar. */
    public static void trenggiling(Pix p, int frame, boolean moving) {
        // Menentukan fase langkah trenggiling.
        int b = moving && (frame & 1) == 1 ? 1 : 0;
        // Menggambar bayangan tubuh.
        p.ra(0x000000, 70, -9, -1, 18, 2);
        // Menggambar ekor lebar di sisi kiri.
        p.r(0x8a5a2e, -13, -5, 6, 3);
        // Memberi garis gelap pada ekor.
        p.r(0x5c3a1a, -11, -5, 1, 2);
        // Menggambar kaki kiri.
        p.r(0x5c3a1a, -4, -2, 2, 2);
        // Menggambar kaki kanan yang melangkah.
        p.r(0x5c3a1a, 2, -2 - b, 2, 2);
        // Menggambar badan bersisik.
        p.r(0xa6723e, -7, -8 - b, 11, 6);
        // Memberi warna terang pada punggung.
        p.r(0xc48f50, -5, -9 - b, 7, 2);
        // Menambahkan garis sisik pertama.
        p.r(0x5c3a1a, -4, -8 - b, 1, 5);
        // Menambahkan garis sisik kedua.
        p.r(0x5c3a1a, -1, -8 - b, 1, 5);
        // Menambahkan garis sisik ketiga.
        p.r(0x5c3a1a, 2, -8 - b, 1, 5);
        // Menggambar kepala dan moncong.
        p.r(0x8a5a2e, 4, -6 - b, 5, 3);
        // Menambahkan mata.
        p.r(0x1a1a1a, 6, -6 - b, 1, 1);
    }

    /** Kukang mungil berbulu abu-cokelat dengan mata besar. */
    public static void kukang(Pix p, int frame, boolean moving) {
        // Menentukan naik-turun tubuh saat berjalan.
        int b = moving && (frame & 1) == 1 ? 1 : 0;
        // Menggambar bayangan kukang.
        p.ra(0x000000, 70, -6, -1, 12, 2);
        // Menggambar kaki kiri.
        p.r(0x8a6d52, -3, -3, 2, 3);
        // Menggambar kaki kanan yang melangkah.
        p.r(0x8a6d52, 2, -3 - b, 2, 3);
        // Menggambar badan berbulu terang.
        p.r(0xd4be9e, -4, -8 - b, 8, 6);
        // Menambahkan garis gelap di punggung.
        p.r(0x5c422c, -4, -9 - b, 6, 1);
        // Menggambar kepala kukang.
        p.r(0xe6d4b8, 1, -13 - b, 6, 5);
        // Menandai lingkaran mata kiri.
        p.r(0x5c422c, 2, -12 - b, 2, 2);
        // Menandai lingkaran mata kanan.
        p.r(0x5c422c, 5, -12 - b, 2, 2);
        // Menambahkan mata kiri.
        p.r(0x111111, 3, -11 - b, 1, 1);
        // Menambahkan mata kanan.
        p.r(0x111111, 6, -11 - b, 1, 1);
        // Menggambar hidung merah muda.
        p.r(0xe28b8b, 4, -9 - b, 1, 1);
    }

    /** Rusa sambar bertanduk bercabang dengan bulu cokelat. */
    public static void rusaSambar(Pix p, int frame, boolean moving) {
        // Menentukan fase langkah rusa sambar.
        int a = moving ? frame & 1 : 0;
        // Menggambar bayangan tubuh.
        p.ra(0x000000, 70, -8, -1, 16, 2);
        // Menggambar kaki depan yang melangkah.
        p.r(0x6e4427, -6, -4 - a, 2, 4 + a);
        // Menggambar kaki depan kedua.
        p.r(0x6e4427, -2, -4, 2, 4);
        // Menggambar kaki belakang yang melangkah.
        p.r(0x6e4427, 2, -4 - (1 - a), 2, 4 + (1 - a));
        // Menggambar kaki belakang kedua.
        p.r(0x6e4427, 5, -4, 2, 4);
        // Menggambar badan rusa.
        p.r(0x9a6234, -7, -9, 13, 5);
        // Memberi bercak terang di bagian belakang.
        p.r(0xf4eee0, -8, -9, 2, 2);
        // Menggambar leher menjulang.
        p.r(0x9a6234, 4, -14, 3, 6);
        // Menggambar kepala rusa.
        p.r(0xa86f3e, 5, -15, 6, 4);
        // Menggambar tanduk utama.
        p.r(0xdecba8, 5, -19, 1, 4);
        // Menambahkan cabang tanduk pertama.
        p.r(0xdecba8, 4, -18, 3, 1);
        // Menambahkan cabang tanduk kedua.
        p.r(0xdecba8, 7, -18, 1, 3);
        // Menambahkan mata.
        p.r(0x1a1a1a, 8, -14, 1, 1);
        // Menggambar hidung gelap.
        p.r(0x2a1a10, 10, -13, 1, 1);
    }

    /** Tapir berbadan putih-hitam dengan moncong memanjang. */
    public static void tapir(Pix p, int frame, boolean moving) {
        // Menentukan fase langkah tapir.
        int a = moving ? frame & 1 : 0;
        // Menggambar bayangan tubuh.
        p.ra(0x000000, 70, -8, -1, 16, 2);
        // Menggambar kaki depan yang melangkah.
        p.r(0x202226, -6, -4 - a, 2, 4 + a);
        // Menggambar kaki depan kedua.
        p.r(0x202226, -2, -4, 2, 4);
        // Menggambar kaki belakang yang melangkah.
        p.r(0x202226, 3, -4 - (1 - a), 2, 4 + (1 - a));
        // Menggambar badan berwarna putih.
        p.r(0xf2f2ec, -7, -10, 8, 6);
        // Memberi pola gelap di bagian depan.
        p.r(0x202226, -7, -10, 2, 6);
        // Memberi pola gelap di bagian belakang.
        p.r(0x202226, 1, -10, 5, 6);
        // Menggambar kepala tapir.
        p.r(0x202226, 5, -11, 5, 4);
        // Menggambar moncong memanjang.
        p.r(0x3a3d45, 10, -9, 2, 2);
        // Menambahkan mata.
        p.r(0xf2f2ec, 6, -12, 1, 1);
        // Memberi kilau putih pada mata.
        p.r(0xffffff, 7, -10, 1, 1);
    }

    /** Tarsius bermata kuning besar dengan ekor panjang. */
    public static void tarsius(Pix p, int frame, boolean moving) {
        // Menentukan lompatan kecil saat berjalan.
        int b = moving && (frame & 1) == 1 ? 2 : 0;
        // Menggambar bayangan tarsius.
        p.ra(0x000000, 60, -5, -1, 10, 2);
        // Menggambar ekor mendatar.
        p.r(0x8a7560, -10, -6 - b, 5, 1);
        // Melengkungkan ekor ke atas.
        p.r(0x8a7560, -11, -9 - b, 1, 4);
        // Menggambar kaki kiri.
        p.r(0x7c6752, -3, -3, 2, 3);
        // Menggambar kaki kanan.
        p.r(0x7c6752, 2, -3, 2, 3);
        // Menggambar badan tarsius.
        p.r(0xa69078, -4, -7 - b, 7, 5);
        // Menggambar kepala bulat.
        p.r(0xb8a288, -1, -12 - b, 6, 5);
        // Menggambar telinga kiri.
        p.r(0x9a8268, -2, -13 - b, 2, 2);
        // Menggambar telinga kanan.
        p.r(0x9a8268, 4, -13 - b, 2, 2);
        // Menggambar mata kuning kiri.
        p.r(0xf2b632, 0, -11 - b, 2, 2);
        // Menggambar mata kuning kanan.
        p.r(0xf2b632, 3, -11 - b, 2, 2);
        // Menambahkan pupil kiri.
        p.r(0x111111, 1, -11 - b, 1, 1);
        // Menambahkan pupil kanan.
        p.r(0x111111, 4, -11 - b, 1, 1);
    }

    /** Burung kuau raja yang terbang dengan ekor berwarna-warni. */
    public static void kuauRaja(Pix p, float t) {
        // Menentukan fase kepakan sayap.
        int fl = ((int) (t * 8)) & 1;
        // Menggambar bayangan burung.
        p.ra(0x000000, 50, -6, -1, 12, 2);
        // Menetapkan ketinggian acuan tubuh.
        int h = 10;
        // Menggambar ekor berwarna cokelat.
        p.r(0x8a4b2a, -13, -12 - h + 8, 9, 3);
        // Memberi aksen biru pada ekor.
        p.r(0x2fd0c8, -11, -11 - h + 8, 2, 1);
        // Menambahkan aksen emas pada ekor.
        p.r(0xf2b632, -8, -11 - h + 8, 2, 1);
        // Menggambar badan kuau raja.
        p.r(0xa65a32, -4, -14 - h + 8, 8, 5);
        // Menggambar kepala berwarna biru.
        p.r(0x2d6cb5, 3, -18 - h + 8, 4, 4);
        // Menambahkan jambul di atas kepala.
        p.r(0x52a8ff, 2, -20 - h + 8, 3, 2);
        // Menggambar paruh kuning.
        p.r(0xf2d06b, 7, -17 - h + 8, 3, 2);
        // Menambahkan mata.
        p.r(0x111111, 5, -17 - h + 8, 1, 1);
        // Menggambar sayap terangkat.
        if (fl == 0) p.r(0xc47a44, -3, -20 - h + 8, 5, 6);
        // Menggambar sayap saat mengepak turun.
        else p.r(0xc47a44, -4, -12 - h + 8, 8, 3);
    }

    /** Kancil kecil berbulu cokelat kemerahan dengan perut putih. */
    public static void kancil(Pix p, int frame, boolean moving) {
        // Menentukan fase langkah kancil.
        int a = moving ? frame & 1 : 0;
        // Menggambar bayangan tubuh.
        p.ra(0x000000, 65, -6, -1, 12, 2);
        // Menggambar kaki depan yang melangkah.
        p.r(0x8a4222, -5, -3 - a, 1, 3 + a);
        // Menggambar kaki depan kedua.
        p.r(0x8a4222, -2, -3, 1, 3);
        // Menggambar kaki belakang yang melangkah.
        p.r(0x8a4222, 2, -3 - (1 - a), 1, 3 + (1 - a));
        // Menggambar kaki belakang kedua.
        p.r(0x8a4222, 4, -3, 1, 3);
        // Menggambar badan kancil.
        p.r(0xb85c2c, -6, -7, 11, 4);
        // Memberi warna terang pada perut.
        p.r(0xf4ead5, -5, -4, 9, 1);
        // Menggambar kepala kancil.
        p.r(0xc66b38, 3, -11, 5, 4);
        // Menambahkan mata.
        p.r(0x111111, 6, -10, 1, 1);
        // Menggambar hidung gelap.
        p.r(0x222222, 8, -9, 1, 1);
        // Menambahkan telinga.
        p.r(0x8a4222, 3, -12, 1, 1);
    }

    /** Owa berbulu abu dengan wajah putih dan lengan sangat panjang. */
    public static void owa(Pix p, int frame, boolean moving) {
        // Menentukan naik-turun tubuh saat berjalan.
        int b = moving && (frame & 1) == 1 ? 1 : 0;
        // Menggambar bayangan owa.
        p.ra(0x000000, 70, -6, -1, 12, 2);
        // Menggambar kaki kiri.
        p.r(0x525a62, -3, -3, 2, 3);
        // Menggambar kaki kanan.
        p.r(0x525a62, 2, -3, 2, 3);
        // Menggambar lengan kiri yang sangat panjang.
        p.r(0x646e78, -6, -9 - b, 2, 9 - b);
        // Menggambar lengan kanan sesuai langkah.
        p.r(0x646e78, 5, -9 - b, 2, 9 - (moving && b == 0 ? 2 : 0));
        // Menggambar badan berbulu abu.
        p.r(0x84909a, -4, -10 - b, 9, 7);
        // Menggambar wajah putih.
        p.r(0xe8eef2, 0, -15 - b, 6, 5);
        // Menambahkan topeng gelap di wajah.
        p.r(0x222228, 1, -14 - b, 4, 3);
        // Menambahkan mata kiri.
        p.r(0xffffff, 2, -13 - b, 1, 1);
        // Menambahkan mata kanan.
        p.r(0xffffff, 4, -13 - b, 1, 1);
    }

    /** Badak bercula satu berbadan abu-abu kekar. */
    public static void badak(Pix p, int frame, boolean moving) {
        // Menentukan fase langkah badak.
        int a = moving ? frame & 1 : 0;
        // Menggambar bayangan tubuh.
        p.ra(0x000000, 75, -9, -1, 18, 2);
        // Menggambar kaki depan yang melangkah.
        p.r(0x4a5058, -7, -4 - a, 3, 4 + a);
        // Menggambar kaki depan kedua.
        p.r(0x4a5058, -3, -4, 3, 4);
        // Menggambar kaki belakang yang melangkah.
        p.r(0x4a5058, 3, -4 - (1 - a), 3, 4 + (1 - a));
        // Menggambar badan kekar.
        p.r(0x68707a, -8, -11, 14, 7);
        // Menambahkan lipatan kulit pertama.
        p.r(0x505860, -3, -11, 1, 7);
        // Menambahkan lipatan kulit kedua.
        p.r(0x505860, 2, -11, 1, 7);
        // Menggambar kepala badak.
        p.r(0x68707a, 5, -11, 6, 5);
        // Menggambar cula utama.
        p.r(0xdcd8c8, 9, -14, 2, 3);
        // Melengkungkan ujung cula.
        p.r(0xdcd8c8, 10, -15, 1, 1);
        // Menambahkan telinga.
        p.r(0x505860, 5, -12, 2, 1);
        // Menambahkan mata.
        p.r(0x111111, 8, -10, 1, 1);
    }


    private static final String[] SHIELD = {
            // Menyusun baris pola perisai untuk lencana rank.
            "..########..", ".##########.", "############", "############", "############", "############",
            ".##########.", ".##########.", "..########..", "...######...", "....####....", ".....##....."};
    private static final int[][] BADGE_COLORS = {
            {0x5a3818, 0xa0703c, 0xd49a62},
            {0x2f3f4c, 0x7ca0b8, 0xc4e0f0},
            {0x7a5a0c, 0xe6b832, 0xfff0a0},
            {0x2f2272, 0x7b5cff, 0xb8f0ff}
    };

    /** Lencana rank (perisai 12x12 sel) dengan jumlah bintang sesuai tingkat. s = ukuran sel dalam piksel layar. */
    public static void badge(Graphics2D g, int x, int y, int tier, int s, boolean dim) {
        // Memilih palet warna perisai sesuai tingkat.
        int[] pal = BADGE_COLORS[Math.max(0, Math.min(3, tier))];
        for (int r = 0; r < 12; r++) {
            for (int c = 0; c < 12; c++) {
                // Melewati sel yang tidak termasuk pola.
                if (SHIELD[r].charAt(c) != '#') continue;
                // Memeriksa apakah sel berada di tepi perisai.
                boolean edge = r == 0 || c == 0 || c == 11 || r == 11
                        // Melanjutkan pengecekan tetangga kiri dan atas.
                        || SHIELD[r - 1].charAt(c) != '#' || SHIELD[r].charAt(c - 1) != '#'
                        // Memeriksa tetangga kanan dan bawah.
                        || (r < 11 && SHIELD[r + 1].charAt(c) != '#') || SHIELD[r].charAt(c + 1) != '#';
                // Menentukan warna sel berdasarkan posisi.
                int col = edge ? pal[0] : (c + r < 7 ? pal[2] : pal[1]);
                // Meredupkan perisai bila lencana tidak aktif.
                if (dim) col = Pix.mix(col, 0x303a34, 0.65f);
                // Menerapkan warna sel sebelum digambar.
                g.setColor(new Color(col));
                // Menggambar satu sel perisai.
                g.fillRect(x + c * s, y + r * s, s, s);
            }
        }
        // Menghitung jumlah bintang dan posisi awalnya.
        int n = tier + 1, w = 3 * n - 1, start = (12 - w) / 2;
        for (int i = 0; i < n; i++) {
            // Memilih warna bintang sesuai tingkat.
            g.setColor(new Color(dim ? 0x6a766e : (tier == 3 ? 0xffffff : 0xfff6c0)));
            // Menggambar satu bintang pada perisai.
            g.fillRect(x + (start + i * 3) * s, y + 4 * s, 2 * s, 2 * s);
        }
    }


    /** Sisi kanvas persegi untuk ilustrasi bunker markas. */
    // Menetapkan ukuran kanvas ilustrasi markas.
    public static final int BUNKER_PX = 150;

    /** Markas Destroyer: bunker gelap dengan papan nama "ARANG JAYA" dan karung arang. */
    public static BufferedImage bunkerDestroyer() {
        // Mengambil gambar bunker Destroyer dari cache.
        BufferedImage img = CACHE.get("bd");
        // Memakai gambar lama bila sudah tersedia.
        if (img != null) return img;
        // Membuat kanvas baru untuk bunker Destroyer.
        img = new BufferedImage(BUNKER_PX, BUNKER_PX, BufferedImage.TYPE_INT_ARGB);
        // Membuka konteks grafis bunker.
        Graphics2D g = img.createGraphics();
        // Menempatkan pena pada sudut kanvas.
        Pix p = new Pix(g).at(0, 0, false);
        // Menggambar alas tanah bunker.
        p.r(0x2b2d33, 0, 44, 50, 6);
        // Memberi garis terang pada alas.
        p.r(0x383b44, 0, 44, 50, 1);
        // Menggambar dinding luar bunker.
        p.r(0x15151a, 3, 13, 44, 32);
        // Mengisi dinding dengan warna abu gelap.
        p.r(0x3a3e4a, 4, 14, 42, 30);
        // Menambahkan garis horizontal pada dinding.
        for (int y = 16; y < 44; y += 4) p.r(0x30333d, 4, y, 42, 1);
        // Memberi bayangan pada sisi kanan dinding.
        p.r(0x2a2c35, 40, 14, 6, 30);
        // Menggambar rangka atap.
        p.r(0x15151a, 1, 8, 48, 6);
        // Mengisi bidang atap.
        p.r(0x5a606e, 2, 9, 46, 4);
        // Memberi kilau pada tepi atap.
        p.r(0x7c8494, 2, 9, 46, 1);
        // Menambahkan garis emas di bawah atap.
        p.r(0xd4a72c, 2, 13, 46, 1);
        // Menggambar tiang antena.
        p.r(0x15151a, 40, 1, 1, 8);
        // Memberi lampu merah di puncak antena.
        p.r(0xc62d2d, 40, 0, 1, 1);
        // Menggambar ventilasi kecil.
        p.r(0x8a909c, 34, 4, 5, 2);
        // Menggambar pilar kiri.
        p.r(0x6b7180, 3, 14, 2, 30);
        // Menggambar pilar kanan.
        p.r(0x6b7180, 45, 14, 2, 30);
        // Memberi aksen emas pada pilar kiri.
        p.r(0xd4a72c, 3, 14, 2, 1);
        // Memberi aksen emas pada pilar kanan.
        p.r(0xd4a72c, 45, 14, 2, 1);
        // Menggambar bingkai papan nama.
        p.r(0x15151a, 13, 17, 24, 7);
        // Mengisi papan nama dengan warna emas.
        p.r(0xd4a72c, 14, 18, 22, 5);
        // Menggambar jendela kiri.
        p.r(0x0b0c10, 6, 26, 8, 4);
        // Menyalakan jendela kiri dengan merah.
        p.r(0x8b1a1a, 7, 27, 6, 2);
        // Menggambar jendela kanan.
        p.r(0x0b0c10, 36, 26, 8, 4);
        // Menyalakan jendela kanan dengan merah.
        p.r(0x8b1a1a, 37, 27, 6, 2);
        // Menggambar bingkai pintu.
        p.r(0x15151a, 19, 27, 12, 17);
        // Menggambar daun pintu kiri.
        p.r(0xc89b2a, 20, 28, 5, 16);
        // Menggambar daun pintu kanan.
        p.r(0xb08820, 26, 28, 5, 16);
        // Menambahkan garis kayu pada pintu kiri.
        p.r(0x8a6a14, 21, 31, 3, 1);
        // Menambahkan garis kayu pada pintu kanan.
        p.r(0x8a6a14, 27, 31, 3, 1);
        // Menambahkan garis kayu bawah pada pintu kiri.
        p.r(0x8a6a14, 21, 36, 3, 1);
        // Menambahkan garis kayu bawah pada pintu kanan.
        p.r(0x8a6a14, 27, 36, 3, 1);
        // Menggambar pegangan pintu kiri.
        p.r(0x15151a, 24, 36, 1, 2);
        // Menggambar pegangan pintu kanan.
        p.r(0x15151a, 26, 36, 1, 2);
        // Membuat ambang pintu.
        p.r(0x6b7180, 17, 43, 16, 2);
        // Menaruh karung di sisi kiri.
        sack(p, 9, 38);
        // Menaruh karung di tengah kanan.
        sack(p, 36, 38);
        // Menaruh karung tambahan di depan.
        sack(p, 40, 40);
        // Mengatur font teks papan nama.
        g.setFont(new Font(Font.MONOSPACED, Font.BOLD, 9));
        // Mematikan anti-aliasing agar teks tajam.
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_OFF);
        // Menerapkan warna gelap pada teks.
        g.setColor(new Color(0x15151a));
        // Menulis nama markas pada papan.
        g.drawString("ARANG JAYA", 14 * S + 6, 22 * S - 1);
        // Menutup konteks grafis bunker.
        g.dispose();
        // Menyimpan bunker ke cache.
        CACHE.put("bd", img);
        // Mengembalikan gambar bunker Destroyer.
        return img;
    }

    /** Karung arang kecil sebagai properti di depan bunker Destroyer. */
    private static void sack(Pix p, int x, int y) {
        // Menggambar badan karung.
        p.r(0x5a4020, x, y, 5, 6);
        // Memberi warna terang pada bagian tengah karung.
        p.r(0x8a6a3a, x + 1, y + 1, 3, 5);
        // Menambahkan garis atas karung.
        p.r(0xb08a50, x + 1, y + 1, 3, 1);
        // Menggambar label hijau pada karung.
        p.r(0x2f9e44, x + 2, y + 2, 1, 3);
        // Membuat simpul karung di bagian atas.
        p.r(0x5a4020, x + 2, y - 1, 1, 1);
    }

    /** Markas Eco Warrior: pos pemadam kebakaran merah putih dengan papan "DAMKAR". */
    public static BufferedImage bunkerEco() {
        // Mengambil gambar bunker Eco dari cache.
        BufferedImage img = CACHE.get("be");
        // Memakai gambar lama bila sudah tersedia.
        if (img != null) return img;
        // Membuat kanvas baru untuk bunker Eco.
        img = new BufferedImage(BUNKER_PX, BUNKER_PX, BufferedImage.TYPE_INT_ARGB);
        // Membuka konteks grafis bunker.
        Graphics2D g = img.createGraphics();
        // Menempatkan pena pada sudut kanvas.
        Pix p = new Pix(g).at(0, 0, false);
        // Menggambar alas tanah bunker.
        p.r(0x7b8590, 0, 44, 50, 6);
        // Memberi garis terang pada alas.
        p.r(0xa6b0ba, 0, 44, 50, 1);
        // Menggambar dinding luar bunker.
        p.r(0x3a1410, 3, 13, 44, 32);
        // Mengisi dinding dengan merah bata.
        p.r(0xb23a2e, 4, 14, 42, 30);
        for (int y = 16; y < 44; y += 3) {
            // Menambahkan garis horizontal bata.
            p.r(0x8f2c24, 4, y, 42, 1);
            // Menambahkan garis vertikal bata.
            for (int x = ((y / 3) % 2) * 3; x < 42; x += 6) p.r(0x8f2c24, 4 + x, y + 1, 1, 2);
        }
        // Menggambar rangka atap.
        p.r(0x3a1410, 1, 8, 48, 6);
        // Mengisi bidang atap dengan putih.
        p.r(0xf2f2f2, 2, 9, 46, 4);
        // Menambahkan garis merah pada atap.
        p.r(0xd63a2a, 2, 11, 46, 1);
        // Menggambar rumah lampu.
        p.r(0x3a1410, 38, 0, 10, 9);
        // Mengisi lampu dengan warna terang.
        p.r(0xd0d6dc, 39, 1, 8, 8);
        // Menambahkan tutup lampu.
        p.r(0x333333, 41, 0, 4, 2);
        // Menggambar bingkai pintu.
        p.r(0x3a1410, 6, 29, 6, 15);
        // Mengisi daun pintu dengan biru.
        p.r(0x2d5a8a, 7, 30, 4, 14);
        // Menggambar bingkai jendela kiri.
        p.r(0x3a1410, 6, 20, 6, 6);
        // Mengisi kaca jendela kiri.
        p.r(0x9ad4f0, 7, 21, 4, 4);
        // Memberi kilau pada kaca kiri.
        p.r(0xcdeefa, 7, 21, 1, 1);
        // Menggambar bingkai jendela kanan.
        p.r(0x3a1410, 38, 20, 6, 6);
        // Mengisi kaca jendela kanan.
        p.r(0x9ad4f0, 39, 21, 4, 4);
        // Memberi kilau pada kaca kanan.
        p.r(0xcdeefa, 39, 21, 1, 1);
        // Menggambar bingkai garasi.
        p.r(0x3a1410, 13, 21, 24, 24);
        // Mengisi pintu garasi.
        p.r(0x2a2e34, 14, 22, 22, 22);
        // Menambahkan panel merah bawah.
        p.r(0xd63a2a, 16, 31, 18, 9);
        // Memberi garis putih pada pintu.
        p.r(0xf2f2f2, 16, 35, 18, 1);
        // Menggambar jendela kecil di pintu.
        p.r(0x9ad4f0, 29, 32, 4, 3);
        // Menambahkan gagang pintu atas.
        p.r(0xaab4bd, 17, 29, 14, 1);
        // Menambahkan gagang pintu bawah.
        p.r(0xaab4bd, 17, 28, 1, 2);
        // Menggambar roda kiri.
        p.r(0x111111, 18, 39, 4, 4);
        // Menggambar roda kanan.
        p.r(0x111111, 28, 39, 4, 4);
        // Memberi as roda kiri.
        p.r(0x888888, 19, 40, 2, 2);
        // Memberi as roda kanan.
        p.r(0x888888, 29, 40, 2, 2);
        // Menambahkan panel atas pada dinding.
        p.r(0xaab4bd, 14, 22, 22, 6);
        // Memberi garis panel pertama.
        p.r(0x7c868f, 14, 24, 22, 1);
        // Memberi garis panel kedua.
        p.r(0x7c868f, 14, 26, 22, 1);
        // Menggambar bingkai papan nama.
        p.r(0x0f3a18, 12, 15, 26, 6);
        // Mengisi papan nama dengan hijau.
        p.r(0x2e7d32, 13, 16, 24, 4);
        // Menggambar tiang bendera.
        p.r(0x555555, 6, 0, 1, 9);
        // Menggambar bendera hijau.
        p.r(0x2e9d3f, 7, 1, 6, 4);
        // Menambahkan lambang putih pada bendera.
        p.r(0xffffff, 9, 2, 2, 2);
        // Menggambar badan hidran.
        p.r(0xd63a2a, 41, 38, 4, 6);
        // Menambahkan lengan hidran.
        p.r(0xd63a2a, 40, 40, 6, 2);
        // Memberi tutup hidran.
        p.r(0xaa2a1e, 41, 37, 4, 1);
        // Menggambar kotak peralatan.
        p.r(0xf2c230, 3, 40, 5, 4);
        // Memberi detail pada kotak.
        p.r(0xb08a10, 4, 41, 3, 2);
        // Mengatur font teks papan nama.
        g.setFont(new Font(Font.MONOSPACED, Font.BOLD, 9));
        // Mematikan anti-aliasing agar teks tajam.
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_OFF);
        // Menerapkan warna putih pada teks.
        g.setColor(Color.WHITE);
        // Menulis nama markas pada papan.
        g.drawString("DAMKAR", 13 * S + 21, 20 * S - 4);
        // Menutup konteks grafis bunker.
        g.dispose();
        // Menyimpan bunker ke cache.
        CACHE.put("be", img);
        // Mengembalikan gambar bunker Eco.
        return img;
    }
}
