// Menempatkan kuas pixel art pada paket tampilan.
package ecowarrior.view;

// Mengimpor kelas warna untuk operasi piksel.
import java.awt.Color;
// Mengimpor konteks grafis untuk menggambar sprite.
import java.awt.Graphics2D;

/**
 * Kuas pixel art sederhana. Semua sprite digambar sebagai kotak berukuran
 * {@link #S} x {@link #S} piksel layar, sehingga ukuran piksel konsisten
 * di seluruh permainan. Mendukung cermin horizontal dan efek kilat putih.
 */
public final class Pix {
    /** Ukuran satu piksel besar di layar. */
    // Menetapkan ukuran satu piksel besar di layar.
    public static final int S = 3;

    // Menyimpan konteks grafis yang dipakai kuas.
    private final Graphics2D g;
    /** Titik asal (origin) gambar dan status cermin/kilat. */
    // Menyimpan titik asal gambar dalam satuan piksel sprite.
    private int ox, oy;
    // Menyimpan status cermin dan efek kilat.
    private boolean flip, flash;

    public Pix(Graphics2D g) {
        // Menyimpan konteks grafis yang diberikan.
        this.g = g;
    }

    /** Menentukan titik asal gambar, arah cermin, dan mereset efek kilat. */
    public Pix at(int x, int y, boolean flip) {
        // Menyimpan koordinat asal horizontal.
        this.ox = x;
        // Menyimpan koordinat asal vertikal.
        this.oy = y;
        // Menyimpan status cermin horizontal.
        this.flip = flip;
        // Mematikan efek kilat saat titik asal diganti.
        this.flash = false;
        // Mengembalikan kuas agar pemanggilan bisa dirantai.
        return this;
    }

    /** Menyalakan atau mematikan efek kilat putih. */
    public Pix flash(boolean f) {
        // Memperbarui status efek kilat.
        this.flash = f;
        // Mengembalikan kuas untuk pemakaian berantai.
        return this;
    }

    /** Graphics2D yang dipakai kuas ini. */
    public Graphics2D g() {
        // Mengembalikan konteks grafis milik kuas.
        return g;
    }

    /** Menggambar satu kotak piksel besar dengan warna RGB penuh. */
    public void r(int rgb, int x, int y, int w, int h) {
        // Mendelegasikan penggambaran dengan alpha penuh.
        ra(rgb, 255, x, y, w, h);
    }

    /** Menggambar kotak piksel besar dengan alpha tertentu, mendukung cermin dan kilat. */
    public void ra(int rgb, int alpha, int x, int y, int w, int h) {
        // Mencampur warna dengan putih saat efek kilat aktif.
        if (flash) rgb = mix(rgb, 0xffffff, 0.7f);
        // Membalik koordinat horizontal bila mode cermin aktif.
        int rx = flip ? -x - w : x;
        // Membentuk warna RGBA dari nilai RGB dan alpha.
        g.setColor(new Color((rgb >> 16) & 255, (rgb >> 8) & 255, rgb & 255, alpha));
        // Menggambar kotak piksel pada posisi yang sudah diskalakan.
        g.fillRect(ox + rx * S, oy + y * S, w * S, h * S);
    }

    /** Mencampur dua warna RGB; {@code t = 0} menghasilkan {@code a}, {@code t = 1} menghasilkan {@code b}. */
    public static int mix(int a, int b, float t) {
        // Menghitung komponen merah hasil interpolasi.
        int r = (int) (((a >> 16) & 255) * (1 - t) + ((b >> 16) & 255) * t);
        // Menghitung komponen hijau hasil interpolasi.
        int g = (int) (((a >> 8) & 255) * (1 - t) + ((b >> 8) & 255) * t);
        // Menghitung komponen biru hasil interpolasi.
        int bPart = (int) ((a & 255) * (1 - t) + (b & 255) * t);
        // Menggabungkan komponen menjadi nilai RGB.
        return (r << 16) | (g << 8) | bPart;
    }

    /** Membulatkan posisi ke kelipatan ukuran piksel besar agar gambar tetap tajam. */
    public static int snap(float v) {
        // Membulatkan nilai ke kelipatan ukuran piksel.
        return Math.round(v / S) * S;
    }

    /** Derau deterministik 0..1 dari koordinat dan seed. */
    public static float noise(int i, int j, int s) {
        // Menyusun hash awal dari koordinat dan seed.
        int h = i * 374761393 + j * 668265263 + s * 1274126177;
        // Mengacak hash agar sebarannya lebih merata.
        h = (h ^ (h >>> 13)) * 1274126177;
        // Mengubah hash menjadi nilai pecahan nol sampai satu.
        return ((h ^ (h >>> 16)) & 0xffff) / 65535f;
    }
}
