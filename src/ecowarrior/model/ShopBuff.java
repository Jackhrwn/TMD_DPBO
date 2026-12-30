// Menyediakan daftar buff Shop di dalam paket model.
package ecowarrior.model;

/**
 * Buff sekali pakai yang dibeli di Shop. Setiap pembelian menambah stok satu,
 * dan stok otomatis dikonsumsi saat sesi permainan berikutnya dimulai.
 */
public enum ShopBuff {
    // Menambah HP awal dan HP maksimum Eco Warrior.
    HP_BOOST(0, "Perisai Eco", 1200, "+30 HP Eco Warrior", "HP awal & maks +30"),
    // Memperbesar daya semprot air.
    WATER_POWER(1, "Meriam Air", 1400, "+5 Daya Semprot Air", "Semprotan air +5 dmg"),
    // Menambah jumlah pasukan cadangan.
    EXTRA_RESERVE(2, "Bala Bantuan", 1600, "+2 Cadangan Pasukan", "Pasukan cadangan +2"),
    // Meningkatkan kecepatan gerak pemain.
    SPEED_BOOST(3, "Sepatu Kilat", 1850, "+25% Kecepatan Gerak", "Gerak 25% lebih cepat"),
    // Mengurangi kerusakan dan penyebaran api.
    FOREST_SHIELD(4, "Pelindung Hutan", 2200, "-40% Kerusakan Api", "Api lambat & rusak -40%");

    /** Id buff di Shop. */
    // Menyimpan id unik buff untuk pencarian data.
    public final int id;
    /** Nama buff. */
    // Menyimpan nama buff yang tampil di Shop.
    public final String title;
    /** Harga dalam achievement. */
    // Menyimpan harga buff dalam satuan achievement.
    public final int price;
    /** Ringkasan efek singkat. */
    // Menyimpan ringkasan singkat efek buff.
    public final String shortEffect;
    /** Penjelasan efek lengkap. */
    // Menyimpan penjelasan lengkap efek buff.
    public final String description;

    ShopBuff(int id, String title, int price, String shortEffect, String description) {
        // Menyimpan id unik buff untuk pencarian.
        this.id = id;
        // Menyimpan nama buff yang tampil di Shop.
        this.title = title;
        // Menyimpan harga buff dalam achievement.
        this.price = price;
        // Menyimpan ringkasan efek singkat.
        this.shortEffect = shortEffect;
        // Menyimpan penjelasan efek lengkap.
        this.description = description;
    }

    /** Mencari buff berdasarkan id, atau null bila id tidak dikenal. */
    public static ShopBuff byId(int id) {
        for (ShopBuff buff : values()) {
            // Mengembalikan buff yang id-nya cocok.
            if (buff.id == id) return buff;
        }
        // Mengembalikan null bila id tidak ditemukan.
        return null;
    }
}
