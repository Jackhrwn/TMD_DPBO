// Mengelompokkan skin Eco Warrior ke dalam paket model.
package ecowarrior.model;

// Mengimpor kelas daftar dinamis untuk menampung skin baru.
import java.util.ArrayList;
// Mengimpor antarmuka List sebagai tipe daftar skin.
import java.util.List;

/**
 * Skin Eco Warrior yang terbuka otomatis saat total achievement mencapai {@code minScore}.
 * Nomor id mengikuti urutan enum dan disimpan di data lokal pemain, sehingga skin baru
 * hanya boleh ditambahkan di bagian paling bawah agar data lama tetap cocok.
 * Warna gambar didefinisikan di view pada {@code Sprites.SKIN_COLORS} dengan urutan yang sama.
 */
public enum Skin {
    // Skin bawaan yang selalu tersedia.
    STANDAR("Standar", 0, "Damkar klasik"),
    // Skin hijau yang terbuka pada achievement 500.
    PENJAGA_RIMBA("Penjaga Rimba", 500, "Hijau rimba"),
    // Skin bernuansa biru setelah achievement 1500.
    SAMUDRA("Samudra", 1500, "Biru pasukan air"),
    // Skin gelap untuk pemain achievement 3500.
    ELIT_MALAM("Elit Malam", 3500, "Hitam elit"),
    // Skin mewah berwarna putih emas.
    LEGENDA_EMAS("Legenda Emas", 6000, "Putih emas"),
    // Skin ungu senja pada achievement 8000.
    SENJA_UNGU("Senja Ungu", 8000, "Ungu senja"),
    // Skin terakhir dengan warna tosca aurora.
    AURORA_TOSCA("Aurora Tosca", 12000, "Tosca aurora");

    /** Nama skin yang tampil di menu. */
    // Menyimpan nama skin yang tampil di menu.
    public final String title;
    /** Achievement minimal agar skin terbuka. */
    // Menentukan achievement minimum agar skin terbuka.
    public final int minScore;
    /** Keterangan singkat skin. */
    // Menyimpan keterangan singkat tentang skin.
    public final String description;

    Skin(String title, int minScore, String description) {
        // Menyimpan nama skin untuk menu.
        this.title = title;
        // Menyimpan ambang achievement pembuka skin.
        this.minScore = minScore;
        // Menyimpan keterangan singkat tentang skin.
        this.description = description;
    }

    /** Nomor urut skin yang disimpan di penyimpanan pemain. */
    public int id() {
        // Memakai urutan enum sebagai id yang disimpan.
        return ordinal();
    }

    /** True bila achievement pemain sudah memenuhi syarat skin ini. */
    public boolean isUnlocked(int achievement) {
        // Membandingkan achievement dengan ambang skin.
        return achievement >= minScore;
    }

    /** Mengambil skin dari id tersimpan; id tidak valid atau masih terkunci kembali ke Standar. */
    public static Skin usable(int id, int achievement) {
        // Mengambil seluruh skin yang tersedia.
        Skin[] all = values();
        // Menolak id di luar jangkauan atau skin yang belum terbuka.
        if (id < 0 || id >= all.length || !all[id].isUnlocked(achievement)) return STANDAR;
        // Mengembalikan skin yang sesuai dengan id pemain.
        return all[id];
    }

    /** Daftar skin yang baru terbuka saat achievement naik dari {@code before} ke {@code after}. */
    public static List<Skin> newlyUnlocked(int before, int after) {
        // Menyiapkan wadah untuk skin yang baru terbuka.
        List<Skin> list = new ArrayList<>();
        for (Skin skin : values()) {
            // Mencatat skin yang terkunci sebelum naik dan terbuka sesudahnya.
            if (!skin.isUnlocked(before) && skin.isUnlocked(after)) list.add(skin);
        }
        // Mengembalikan daftar skin yang baru didapat.
        return list;
    }
}
