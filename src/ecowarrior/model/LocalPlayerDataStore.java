// Menempatkan kelas dalam paket model permainan.
package ecowarrior.model;

// Mengimpor IOException untuk menangani kegagalan baca/tulis.
import java.io.IOException;
// Mengimpor InputStreamReader untuk membaca file teks.
import java.io.InputStreamReader;
// Mengimpor OutputStreamWriter untuk menulis file teks.
import java.io.OutputStreamWriter;
// Mengimpor StandardCharsets agar encoding selalu UTF-8.
import java.nio.charset.StandardCharsets;
// Mengimpor Files untuk operasi berkas NIO.
import java.nio.file.Files;
// Mengimpor Path sebagai representasi lokasi berkas.
import java.nio.file.Path;
// Mengimpor Paths untuk membentuk lokasi berkas.
import java.nio.file.Paths;
// Mengimpor StandardCopyOption untuk pemindahan berkas aman.
import java.nio.file.StandardCopyOption;
// Mengimpor Base64 untuk mengodekan username menjadi prefix.
import java.util.Base64;
// Mengimpor HashMap untuk peta hasil pemuatan.
import java.util.HashMap;
// Mengimpor Locale agar normalisasi huruf konsisten.
import java.util.Locale;
// Mengimpor Map sebagai tipe peta data pemain.
import java.util.Map;
// Mengimpor Properties untuk format penyimpanan kunci-nilai.
import java.util.Properties;

/**
 * Penyimpanan lokal data tambahan pemain (hewan, skin, kepemilikan Shop, buff)
 * dalam file {@code .properties}. Dengan demikian skema MySQL tetap hanya
 * berisi tabel {@code tachievement} sesuai ketentuan TMD.
 */
public final class LocalPlayerDataStore {
    // Menyimpan lokasi berkas penyimpanan yang dipakai.
    private final Path file;

    public LocalPlayerDataStore() {
        // Memakai lokasi berkas bawaan.
        this(defaultPath());
    }

    public LocalPlayerDataStore(Path file) {
        // Menggunakan lokasi berkas yang diberikan.
        this.file = file;
    }

    /** Lokasi file bawaan: {@code .ecowarrior/player_data.properties} di folder pengguna. */
    public static Path defaultPath() {
        // Membaca lokasi penyimpanan khusus dari properti JVM.
        String custom = System.getProperty("ecowarrior.save");
        // Memakai lokasi khusus bila diisi.
        if (custom != null && !custom.trim().isEmpty()) return Paths.get(custom.trim());
        // Menyusun lokasi bawaan di folder pengguna.
        return Paths.get(System.getProperty("user.home"), ".ecowarrior", "player_data.properties");
    }

    /** Path file penyimpanan lokal yang sedang digunakan. */
    public Path getFile() {
        // Mengembalikan lokasi berkas yang aktif.
        return file;
    }

    /** Memuat data tambahan satu pemain (username tidak peka huruf besar/kecil). */
    public synchronized PlayerData load(String username) {
        // Mengembalikan data kosong bila username tidak valid.
        if (username == null || username.trim().isEmpty()) return PlayerData.empty("");
        // Memuat seluruh properti dari berkas.
        Properties properties = readProperties();
        // Menghitung prefix unik untuk username tersebut.
        String prefix = prefixOf(username);
        // Memeriksa apakah pemain belum memiliki data tersimpan.
        if (!properties.containsKey(prefix + ".username") && !properties.containsKey(prefix + ".animal")
                && !properties.containsKey(prefix + ".skin") && !properties.containsKey(prefix + ".shopBuffs")) {
            // Memberikan data bawaan untuk pemain baru.
            return PlayerData.empty(username);
        }
        // Mengubah properti pemain menjadi objek data.
        return fromProperties(properties, prefix, username);
    }

    /** Memuat seluruh entri pemain yang tersimpan ke peta dengan key username huruf kecil. */
    public synchronized Map<String, PlayerData> loadAll() {
        // Membaca isi berkas properti terlebih dahulu.
        Properties properties = readProperties();
        // Menyiapkan wadah hasil untuk seluruh pemain.
        Map<String, PlayerData> result = new HashMap<>();
        for (String key : properties.stringPropertyNames()) {
            // Mencari pemisah antara prefix dan nama field.
            int dot = key.indexOf('.');
            // Melewati kunci yang tidak memiliki prefix.
            if (dot <= 0) continue;
            // Mengambil prefix username dari kunci properti.
            String prefix = key.substring(0, dot);
            // Melewati pemain yang sudah diproses.
            if (result.containsKey(prefix)) continue;
            // Membaca username asli dari properti.
            String exact = properties.getProperty(prefix + ".username", "");
            // Menebak username dari prefix bila tidak tersimpan.
            if (exact.isEmpty()) exact = decodePrefix(prefix);
            // Melewati entri yang tidak dapat dikenali.
            if (exact.isEmpty()) continue;
            // Menyusun data pemain dari properti terkait.
            PlayerData data = fromProperties(properties, prefix, exact);
            // Menyimpan data dengan kunci username huruf kecil.
            result.put(exact.toLowerCase(Locale.ROOT), data);
        }
        // Mengembalikan seluruh data pemain yang berhasil dimuat.
        return result;
    }

    /** Menyimpan seluruh data tambahan pemain ke file lokal secara aman. */
    public synchronized void save(PlayerData data) {
        // Mengabaikan data pemain yang tidak valid.
        if (data == null || data.username == null || data.username.trim().isEmpty()) return;
        // Memuat properti yang sudah ada agar data lain tetap aman.
        Properties properties = readProperties();
        // Membentuk prefix kunci untuk data pemain ini.
        String prefix = prefixOf(data.username);
        // Menyimpan username asli.
        properties.setProperty(prefix + ".username", data.username);
        // Menyimpan jumlah hewan terselamatkan.
        properties.setProperty(prefix + ".animal", Integer.toString(data.animal));
        // Menyimpan id skin Eco Warrior.
        properties.setProperty(prefix + ".skin", Integer.toString(data.skin));
        // Menyimpan id skin Destroyer.
        properties.setProperty(prefix + ".destroyerSkin", Integer.toString(data.destroyerSkin));
        // Menyimpan daftar skin Destroyer yang dimiliki.
        properties.setProperty(prefix + ".ownedDestroyerSkins", PlayerData.joinIds(data.ownedDestroyerSkins));
        // Menyimpan daftar hewan yang dimiliki.
        properties.setProperty(prefix + ".ownedAnimals", PlayerData.joinIds(data.ownedAnimals));
        // Menyimpan daftar hewan yang aktif.
        properties.setProperty(prefix + ".activeAnimals", PlayerData.joinIds(data.activeAnimals));
        // Menyimpan jumlah token Bintang 3.
        properties.setProperty(prefix + ".star3Buffs", Integer.toString(data.star3Buffs));
        // Menyimpan stok buff Shop dalam bentuk teks.
        properties.setProperty(prefix + ".shopBuffs", PlayerData.joinBuffs(data.shopBuffs));
        // Menulis seluruh properti kembali ke berkas.
        writeProperties(properties);
    }

    /** Menambah jumlah hewan terselamatkan pemain. */
    public synchronized void addAnimal(String username, int delta) {
        // Mengabaikan penambahan dengan nilai tidak positif.
        if (delta <= 0) return;
        // Memuat data terbaru sebelum menambah hewan.
        PlayerData current = load(username);
        // Menyimpan data dengan jumlah hewan yang bertambah.
        save(current.withAnimal(current.animal + delta));
    }

    /** Menyimpan id skin Eco Warrior pilihan pemain. */
    public synchronized void setSkin(String username, int skin) {
        // Memuat data terbaru sebelum mengganti skin.
        PlayerData current = load(username);
        // Menyimpan data dengan skin yang dipilih.
        save(current.withSkin(skin));
    }

    /** Membaca file properties; file yang belum ada dianggap kosong. */
    private Properties readProperties() {
        // Menyiapkan objek properti kosong.
        Properties properties = new Properties();
        // Mengembalikan properti kosong bila berkas belum ada.
        if (!Files.exists(file)) return properties;
        try (InputStreamReader in = new InputStreamReader(Files.newInputStream(file), StandardCharsets.UTF_8)) {
            // Membaca seluruh pasangan kunci-nilai dari berkas.
            properties.load(in);
        } catch (IOException e) {
            // Melaporkan kegagalan pembacaan beserta lokasinya.
            throw new IllegalStateException("Gagal membaca penyimpanan lokal (" + file + "): " + e.getMessage(), e);
        }
        // Mengembalikan properti hasil pembacaan.
        return properties;
    }

    /**
     * Menulis ke file sementara (.tmp) lalu memindahkannya ke file utama,
     * sehingga data lama tidak rusak bila penulisan gagal di tengah jalan.
     */
    private void writeProperties(Properties properties) {
        try {
            // Mengambil folder induk dari lokasi berkas.
            Path parent = file.getParent();
            // Membuat folder penyimpanan bila belum tersedia.
            if (parent != null) Files.createDirectories(parent);
            // Menentukan berkas sementara di folder yang sama.
            Path temporary = file.resolveSibling(file.getFileName().toString() + ".tmp");
            try (OutputStreamWriter out = new OutputStreamWriter(Files.newOutputStream(temporary), StandardCharsets.UTF_8)) {
                // Menulis properti ke berkas sementara dengan komentar header.
                properties.store(out, "KARHUTLA EcoWarrior local player data (di luar tabel tachievement)");
            }
            try {
                // Memindahkan berkas sementara secara atomik menggantikan berkas lama.
                Files.move(temporary, file, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
            } catch (IOException fallback) {
                // Mencoba pemindahan biasa bila atomic move tidak didukung.
                Files.move(temporary, file, StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (IOException e) {
            // Melaporkan kegagalan penyimpanan beserta lokasinya.
            throw new IllegalStateException("Gagal menyimpan penyimpanan lokal (" + file + "): " + e.getMessage(), e);
        }
    }

    /** Membaca seluruh field {@link PlayerData} milik satu username dari properties. */
    private static PlayerData fromProperties(Properties properties, String prefix, String fallbackUser) {
        // Membaca username asli atau memakai nilai cadangan.
        String exactUser = properties.getProperty(prefix + ".username", fallbackUser);
        // Menyusun objek data dari seluruh nilai properti.
        return new PlayerData(
                // Mengisi username hasil pembacaan.
                exactUser,
                // Mengisi jumlah hewan terselamatkan.
                parseInt(properties.getProperty(prefix + ".animal")),
                // Mengisi id skin Eco Warrior.
                parseInt(properties.getProperty(prefix + ".skin")),
                // Mengisi id skin Destroyer.
                parseInt(properties.getProperty(prefix + ".destroyerSkin")),
                // Mengisi daftar skin Destroyer yang dimiliki.
                PlayerData.parseIds(properties.getProperty(prefix + ".ownedDestroyerSkins", "")),
                // Mengisi daftar hewan yang dimiliki.
                PlayerData.parseIds(properties.getProperty(prefix + ".ownedAnimals", "")),
                // Mengisi daftar hewan yang aktif.
                PlayerData.parseIds(properties.getProperty(prefix + ".activeAnimals", "")),
                // Mengisi jumlah token Bintang 3.
                parseInt(properties.getProperty(prefix + ".star3Buffs")),
                // Mengisi stok buff Shop hasil penguraian.
                PlayerData.parseBuffs(properties.getProperty(prefix + ".shopBuffs", ""))
        // Menyelesaikan pembuatan objek data pemain.
        );
    }

    private static int parseInt(String value) {
        // Mengembalikan nol bila nilai kosong.
        if (value == null || value.trim().isEmpty()) return 0;
        try {
            // Mengembalikan nilai bulat yang tidak negatif.
            return Math.max(0, Integer.parseInt(value.trim()));
        } catch (NumberFormatException ignored) {
            // Memakai nol bila nilai bukan bilangan bulat.
            return 0;
        }
    }

    /** Mengodekan username menjadi prefix Base64URL agar spasi/titik tidak bentrok di key properties. */
    private static String prefixOf(String username) {
        // Menormalkan username sebelum dikodekan.
        String normalized = username.trim().toLowerCase(Locale.ROOT);
        // Mengubah username menjadi prefix Base64URL.
        return Base64.getUrlEncoder().withoutPadding().encodeToString(normalized.getBytes(StandardCharsets.UTF_8));
    }

    private static String decodePrefix(String prefix) {
        try {
            // Mengembalikan username hasil decode prefix.
            return new String(Base64.getUrlDecoder().decode(prefix), StandardCharsets.UTF_8);
        } catch (IllegalArgumentException ignored) {
            // Memakai string kosong bila prefix tidak valid.
            return "";
        }
    }
}
