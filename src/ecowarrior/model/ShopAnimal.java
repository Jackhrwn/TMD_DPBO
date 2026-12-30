// Mendaftarkan hewan yang dapat dibeli di Shop dalam paket model.
package ecowarrior.model;

/**
 * Sepuluh hewan tambahan yang dapat dibeli di Shop dan kemudian muncul di hutan.
 */
public enum ShopAnimal {
    // Beruang madu, hewan termurah di Shop.
    BERUANG_MADU(0, "Beruang Madu", 1100, Animal.Type.BERUANG_MADU),
    // Trenggiling dengan harga sedikit lebih tinggi.
    TRENGGILING(1, "Trenggiling", 1350, Animal.Type.TRENGGILING),
    // Kukang sebagai pilihan hewan ketiga.
    KUKANG(2, "Kukang", 1600, Animal.Type.KUKANG),
    // Rusa sambar berukuran lebih besar.
    RUSA_SAMBAR(3, "Rusa Sambar", 1900, Animal.Type.RUSA_SAMBAR),
    // Tapir yang dapat dibeli setelah menabung.
    TAPIR(4, "Tapir", 2200, Animal.Type.TAPIR),
    // Tarsius dengan harga menengah.
    TARSIUS(5, "Tarsius", 2500, Animal.Type.TARSIUS),
    // Kuau raja yang berpenampilan megah.
    KUAU_RAJA(6, "Kuau Raja", 2900, Animal.Type.KUAU_RAJA),
    // Kancil yang lincah dan mulai mahal.
    KANCIL(7, "Kancil", 3300, Animal.Type.KANCIL),
    // Owa Kalimantan dengan harga tinggi.
    OWA(8, "Owa Kalimantan", 3800, Animal.Type.OWA),
    // Badak Kalimantan sebagai hewan Shop termahal.
    BADAK(9, "Badak Kalimantan", 4500, Animal.Type.BADAK);

    /** Id hewan di Shop. */
    // Menyimpan id unik hewan untuk pencarian data.
    public final int id;
    /** Nama hewan di Shop. */
    // Menyimpan nama hewan yang tampil di Shop.
    public final String title;
    /** Harga dalam achievement. */
    // Menyimpan harga hewan dalam satuan achievement.
    public final int price;
    /** Jenis hewan yang dimunculkan di dunia permainan. */
    // Menentukan jenis hewan yang dimunculkan di hutan.
    public final Animal.Type animalType;

    ShopAnimal(int id, String title, int price, Animal.Type animalType) {
        // Menyimpan id unik hewan untuk pencarian.
        this.id = id;
        // Menyimpan nama hewan yang tampil di Shop.
        this.title = title;
        // Menyimpan harga hewan dalam achievement.
        this.price = price;
        // Menyimpan jenis hewan yang muncul di hutan.
        this.animalType = animalType;
    }

    /** Mencari hewan Shop berdasarkan id, atau null bila id tidak dikenal. */
    public static ShopAnimal byId(int id) {
        for (ShopAnimal animal : values()) {
            // Mengembalikan hewan yang id-nya cocok.
            if (animal.id == id) return animal;
        }
        // Mengembalikan null bila tidak ada id yang cocok.
        return null;
    }
}
