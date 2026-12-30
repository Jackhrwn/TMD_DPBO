// Menempatkan daftar skin Destroyer di paket model.
package ecowarrior.model;

/**
 * Lima skin Destroyer yang dapat dibeli di Shop menggunakan achievement.
 * Id 0 selalu berarti tampilan Destroyer bawaan (tanpa skin Shop).
 */
public enum DestroyerSkin {
    // Menawarkan skin Pyro Merah pada harga termurah.
    PYRO_MERAH(1, "Pyro Merah", 1200, "Jaket merah bara"),
    // Menyediakan Preman Neon dengan harga sedikit lebih tinggi.
    PREMAN_NEON(2, "Preman Neon", 1600, "Ungu neon siber"),
    // Menempatkan Kapten Asap di kelas menengah Shop.
    KAPTEN_ASAP(3, "Kapten Asap", 2100, "Abu baja bermasker"),
    // Menjual Raja Arang sebagai skin yang lebih mahal.
    RAJA_ARANG(4, "Raja Arang", 2700, "Jubah arang bermahkota"),
    // Menjadikan Bos Vulkanik skin termahal di koleksi.
    BOS_VULKANIK(5, "Bos Vulkanik", 3500, "Armor magma menyala");

    /** Id skin yang disimpan di data pemain. */
    // Menyimpan nomor unik untuk pencarian skin.
    public final int id;
    /** Nama skin di Shop. */
    // Menampilkan nama skin kepada pemain.
    public final String title;
    /** Harga dalam achievement. */
    // Menentukan biaya pembelian skin di Shop.
    public final int price;
    /** Keterangan singkat skin. */
    // Memberi gambaran singkat tampilan skin.
    public final String description;

    DestroyerSkin(int id, String title, int price, String description) {
        // Mencatat id sebagai kunci pencarian skin.
        this.id = id;
        // Menyimpan judul yang tampil di daftar Shop.
        this.title = title;
        // Menetapkan harga pembelian sesuai tingkatan skin.
        this.price = price;
        // Menyimpan teks penjelas tentang tampilan skin.
        this.description = description;
    }

    /** Mencari skin berdasarkan id (1..5), atau null untuk id 0/tidak dikenal. */
    public static DestroyerSkin byId(int id) {
        for (DestroyerSkin skin : values()) {
            // Mengembalikan skin begitu id yang diminta ditemukan.
            if (skin.id == id) return skin;
        }
        // Menandakan id tidak valid atau skin tidak tersedia.
        return null;
    }
}
