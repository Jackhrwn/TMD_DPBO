// Menempatkan kelas dalam paket model permainan.
package ecowarrior.model;

// Mengimpor Collections untuk membungkus koleksi read-only.
import java.util.Collections;
// Mengimpor LinkedHashMap agar urutan buff stabil.
import java.util.LinkedHashMap;
// Mengimpor LinkedHashSet untuk koleksi unik berurutan.
import java.util.LinkedHashSet;
// Mengimpor Map sebagai tipe peta stok buff.
import java.util.Map;
// Mengimpor Set untuk himpunan id kepemilikan.
import java.util.Set;

/**
 * Data pemain di luar tabel {@code tachievement}, disimpan lokal lewat {@link LocalPlayerDataStore}.
 * Berisi jumlah hewan terselamatkan, skin Eco Warrior, kepemilikan dan pilihan Shop
 * (skin Destroyer, hewan baru, stok buff), serta token hadiah Bintang 3.
 *
 * <p>Objek ini immutable: setiap perubahan menghasilkan instance baru melalui metode {@code with...}.</p>
 */
public class PlayerData {
    // Menyimpan nama pengguna sebagai identitas data.
    public final String username;
    // Menyimpan jumlah hewan yang telah diselamatkan.
    public final int animal;
    // Menyimpan id skin Eco Warrior pilihan pemain.
    public final int skin;
    // Menyimpan id skin Destroyer yang sedang dipakai.
    public final int destroyerSkin;
    // Mencatat skin Destroyer yang sudah dimiliki.
    public final Set<Integer> ownedDestroyerSkins;
    // Mencatat hewan Shop yang sudah dibeli.
    public final Set<Integer> ownedAnimals;
    // Menyimpan hewan Shop yang diaktifkan.
    public final Set<Integer> activeAnimals;
    // Menyimpan jumlah token hadiah Bintang 3.
    public final int star3Buffs;
    // Menyimpan stok buff Shop berdasarkan id.
    public final Map<Integer, Integer> shopBuffs;

    // Membuka konstruktor tanpa data stok buff.
    public PlayerData(String username, int animal, int skin, int destroyerSkin,
                      // Melengkapi parameter kepemilikan dan hewan aktif.
                      Set<Integer> ownedDestroyerSkins, Set<Integer> ownedAnimals,
                      Set<Integer> activeAnimals, int star3Buffs) {
        // Mendelegasikan ke konstruktor lengkap dengan peta buff kosong.
        this(username, animal, skin, destroyerSkin, ownedDestroyerSkins, ownedAnimals, activeAnimals, star3Buffs, Map.of());
    }

    // Membuka konstruktor lengkap dengan stok buff Shop.
    public PlayerData(String username, int animal, int skin, int destroyerSkin,
                      // Meneruskan daftar kepemilikan serta hewan yang aktif.
                      Set<Integer> ownedDestroyerSkins, Set<Integer> ownedAnimals,
                      // Menerima peta buff Shop yang akan dibersihkan.
                      Set<Integer> activeAnimals, int star3Buffs,
                      Map<Integer, Integer> shopBuffs) {
        // Menyimpan username tanpa perubahan.
        this.username = username;
        // Memastikan jumlah hewan tidak negatif.
        this.animal = Math.max(0, animal);
        // Memastikan id skin Eco Warrior tidak negatif.
        this.skin = Math.max(0, skin);
        // Memastikan id skin Destroyer tidak negatif.
        this.destroyerSkin = Math.max(0, destroyerSkin);
        // Menyalin kepemilikan skin Destroyer menjadi read-only.
        this.ownedDestroyerSkins = Collections.unmodifiableSet(new LinkedHashSet<>(ownedDestroyerSkins));
        // Menyalin kepemilikan hewan menjadi read-only.
        this.ownedAnimals = Collections.unmodifiableSet(new LinkedHashSet<>(ownedAnimals));
        // Menyalin hewan aktif menjadi read-only.
        this.activeAnimals = Collections.unmodifiableSet(new LinkedHashSet<>(activeAnimals));
        // Memastikan token Bintang 3 tidak negatif.
        this.star3Buffs = Math.max(0, star3Buffs);
        // Buang entri buff yang tidak valid agar data yang disimpan selalu bersih.
        // Menyiapkan peta baru untuk menampung buff yang valid.
        Map<Integer, Integer> cleanBuffs = new LinkedHashMap<>();
        if (shopBuffs != null) {
            for (Map.Entry<Integer, Integer> entry : shopBuffs.entrySet()) {
                if (entry.getKey() != null && entry.getValue() != null && entry.getValue() > 0) {
                    // Menyimpan hanya entri buff dengan id dan jumlah valid.
                    cleanBuffs.put(entry.getKey(), entry.getValue());
                }
            }
        }
        // Menyimpan peta buff sebagai koleksi read-only.
        this.shopBuffs = Collections.unmodifiableMap(cleanBuffs);
    }

    /** Data bawaan untuk pemain baru atau pemain tanpa entri tambahan. */
    public static PlayerData empty(String username) {
        // Membuat data awal kosong untuk pemain baru.
        return new PlayerData(username, 0, 0, 0, Set.of(), Set.of(), Set.of(), 0, Map.of());
    }

    /** Jumlah stok buff tertentu yang dimiliki pemain. */
    public int buffCount(int buffId) {
        // Mengambil stok buff atau nol bila belum dimiliki.
        return shopBuffs.getOrDefault(buffId, 0);
    }

    /** Salinan data dengan jumlah hewan terselamatkan yang baru. */
    public PlayerData withAnimal(int newAnimal) {
        // Membuat salinan dengan jumlah hewan yang diperbarui.
        return new PlayerData(username, newAnimal, skin, destroyerSkin, ownedDestroyerSkins, ownedAnimals, activeAnimals, star3Buffs, shopBuffs);
    }

    /** Salinan data dengan skin Eco Warrior yang baru. */
    public PlayerData withSkin(int newSkin) {
        // Membuat salinan dengan skin Eco Warrior baru.
        return new PlayerData(username, animal, newSkin, destroyerSkin, ownedDestroyerSkins, ownedAnimals, activeAnimals, star3Buffs, shopBuffs);
    }

    /** Salinan data dengan skin Destroyer yang baru. */
    public PlayerData withDestroyerSkin(int newDestroyerSkin) {
        // Membuat salinan dengan skin Destroyer baru.
        return new PlayerData(username, animal, skin, newDestroyerSkin, ownedDestroyerSkins, ownedAnimals, activeAnimals, star3Buffs, shopBuffs);
    }

    /** Salinan data dengan daftar skin Destroyer yang dimiliki dan skin aktif yang baru. */
    public PlayerData withOwnedDestroyerSkins(Set<Integer> owned, int activeSkin) {
        // Membuat salinan dengan kepemilikan dan skin Destroyer baru.
        return new PlayerData(username, animal, skin, activeSkin, owned, ownedAnimals, activeAnimals, star3Buffs, shopBuffs);
    }

    /** Salinan data dengan daftar hewan yang dimiliki dan hewan yang aktif. */
    public PlayerData withAnimals(Set<Integer> owned, Set<Integer> active) {
        // Membuat salinan dengan daftar hewan dimiliki dan aktif.
        return new PlayerData(username, animal, skin, destroyerSkin, ownedDestroyerSkins, owned, active, star3Buffs, shopBuffs);
    }

    /** Salinan data dengan jumlah token hadiah Bintang 3 yang baru. */
    public PlayerData withStar3Buffs(int count) {
        // Membuat salinan dengan jumlah token Bintang 3 baru.
        return new PlayerData(username, animal, skin, destroyerSkin, ownedDestroyerSkins, ownedAnimals, activeAnimals, count, shopBuffs);
    }

    /** Salinan data dengan peta stok buff yang baru. */
    public PlayerData withShopBuffs(Map<Integer, Integer> buffs) {
        // Membuat salinan dengan peta buff yang baru.
        return new PlayerData(username, animal, skin, destroyerSkin, ownedDestroyerSkins, ownedAnimals, activeAnimals, star3Buffs, buffs);
    }

    /** Salinan data dengan satu stok buff tambahan. */
    public PlayerData addShopBuff(int buffId) {
        // Menyalin peta buff agar data lama tidak berubah.
        Map<Integer, Integer> next = new LinkedHashMap<>(shopBuffs);
        // Menambah satu stok untuk buff yang dipilih.
        next.put(buffId, buffCount(buffId) + 1);
        // Mengembalikan data dengan peta buff hasil perubahan.
        return withShopBuffs(next);
    }

    /** Mengubah string stok buff ("0:2,1:1") menjadi peta id -> jumlah stok. */
    public static Map<Integer, Integer> parseBuffs(String csv) {
        // Menyiapkan peta hasil penguraian.
        Map<Integer, Integer> out = new LinkedHashMap<>();
        // Mengembalikan peta kosong bila input tidak berisi data.
        if (csv == null || csv.trim().isEmpty()) return out;
        for (String part : csv.split(",")) {
            // Membuang spasi di sekitar setiap entri.
            String trimmed = part.trim();
            // Mencari posisi pemisah antara id dan jumlah.
            int separator = trimmed.indexOf(':');
            // Melewati entri yang tidak memiliki format id:jumlah.
            if (separator <= 0 || separator >= trimmed.length() - 1) continue;
            try {
                // Mengurai id buff menjadi bilangan bulat.
                int id = Integer.parseInt(trimmed.substring(0, separator).trim());
                // Mengurai jumlah stok buff menjadi bilangan bulat.
                int count = Integer.parseInt(trimmed.substring(separator + 1).trim());
                // Menyimpan entri hanya bila jumlahnya positif.
                if (count > 0) out.put(id, count);
            } catch (NumberFormatException ignored) {
                // Abaikan entri yang tidak valid.
            }
        }
        // Mengembalikan peta buff hasil penguraian.
        return out;
    }

    /** Mengubah peta id -> jumlah stok buff menjadi string untuk disimpan. */
    public static String joinBuffs(Map<Integer, Integer> buffs) {
        // Mengembalikan string kosong bila tidak ada buff.
        if (buffs == null || buffs.isEmpty()) return "";
        // Menyiapkan pembangun string untuk format penyimpanan.
        StringBuilder builder = new StringBuilder();
        for (Map.Entry<Integer, Integer> entry : buffs.entrySet()) {
            // Melewati entri dengan jumlah kosong atau tidak positif.
            if (entry.getValue() == null || entry.getValue() <= 0) continue;
            // Menambahkan pemisah antarentri setelah entri pertama.
            if (builder.length() > 0) builder.append(',');
            // Menulis pasangan id dan jumlah stok.
            builder.append(entry.getKey()).append(':').append(entry.getValue());
        }
        // Menghasilkan representasi teks dari peta buff.
        return builder.toString();
    }

    /** Mengubah string CSV id ("1,3,5") menjadi himpunan integer terurut. */
    public static Set<Integer> parseIds(String csv) {
        // Menyiapkan himpunan hasil penguraian.
        Set<Integer> out = new LinkedHashSet<>();
        // Mengembalikan himpunan kosong bila input kosong.
        if (csv == null || csv.trim().isEmpty()) return out;
        for (String part : csv.split(",")) {
            // Membersihkan spasi pada setiap potongan id.
            String trimmed = part.trim();
            // Melewati potongan yang kosong.
            if (trimmed.isEmpty()) continue;
            try {
                // Menambahkan id yang berhasil diurai.
                out.add(Integer.parseInt(trimmed));
            } catch (NumberFormatException ignored) {
                // Abaikan entri yang tidak valid.
            }
        }
        // Mengembalikan himpunan id hasil penguraian.
        return out;
    }

    /** Mengubah himpunan integer menjadi string CSV untuk disimpan. */
    public static String joinIds(Set<Integer> ids) {
        // Mengembalikan string kosong bila himpunan kosong.
        if (ids == null || ids.isEmpty()) return "";
        // Menyiapkan pembangun string CSV.
        StringBuilder builder = new StringBuilder();
        for (Integer id : ids) {
            // Menambahkan koma sebelum id berikutnya.
            if (builder.length() > 0) builder.append(',');
            // Menulis id ke dalam string CSV.
            builder.append(id);
        }
        // Menghasilkan teks CSV dari himpunan id.
        return builder.toString();
    }
}
