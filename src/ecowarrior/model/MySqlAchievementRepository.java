// Menempatkan kelas dalam paket model permainan.
package ecowarrior.model;

// Mengimpor Connection untuk koneksi JDBC.
import java.sql.Connection;
// Mengimpor DriverManager untuk membuka koneksi database.
import java.sql.DriverManager;
// Mengimpor PreparedStatement untuk query berparameter.
import java.sql.PreparedStatement;
// Mengimpor ResultSet untuk membaca hasil query.
import java.sql.ResultSet;
// Mengimpor SQLException untuk menangani kesalahan database.
import java.sql.SQLException;
// Mengimpor Statement untuk query tanpa parameter.
import java.sql.Statement;
// Mengimpor ArrayList untuk menampung hasil query.
import java.util.ArrayList;
// Mengimpor List sebagai tipe daftar achievement.
import java.util.List;
// Mengimpor Locale untuk normalisasi huruf username.
import java.util.Locale;
// Mengimpor Map untuk memetakan data lokal pemain.
import java.util.Map;

/**
 * Implementasi {@link AchievementRepository} dengan MySQL.
 *
 * <p>Tabel {@code tachievement} dibaca dan diubah murni sesuai spesifikasi TMD
 * (username, destroyer, fire, achievement) tanpa menambah tabel atau mengubah skema.
 * Data tambahan (hewan, skin, kepemilikan Shop, buff) disimpan lokal melalui
 * {@link LocalPlayerDataStore}.</p>
 */
public class MySqlAchievementRepository implements AchievementRepository {
    /** Kolom wajib TMD yang dipakai di setiap query. */
    // Menyimpan daftar kolom wajib dari spesifikasi TMD.
    private static final String SELECT_TMD = "username, achievement, destroyer, fire";

    // Menyimpan penyimpanan lokal untuk data tambahan pemain.
    private final LocalPlayerDataStore localStore;

    /** Membuka koneksi, memeriksa tabel {@code tachievement}, lalu siap dipakai. */
    public MySqlAchievementRepository() {
        // Memakai penyimpanan lokal bawaan.
        this(new LocalPlayerDataStore());
    }

    public MySqlAchievementRepository(LocalPlayerDataStore localStore) {
        // Menyimpan penyimpanan lokal yang diberikan.
        this.localStore = localStore;
        // Memastikan driver MySQL tersedia.
        loadDriver();
        try (Connection connection = open()) {
            // Memeriksa struktur tabel tachievement.
            verifyTmdTable(connection);
            // Menampilkan informasi koneksi yang berhasil.
            System.out.println("[DB] Terhubung ke database " + DatabaseConfig.NAME + " (" + DatabaseConfig.HOST + ":" + DatabaseConfig.PORT + ")");
        } catch (SQLException e) {
            // Menghentikan inisialisasi bila koneksi gagal.
            throw new IllegalStateException(explain(e), e);
        }
    }

    // ---------------------------------------------------------------- koneksi dan verifikasi

    /** Memastikan driver MySQL Connector/J tersedia di classpath. */
    private static void loadDriver() {
        try {
            // Memuat kelas driver MySQL Connector/J.
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            // Memberi petunjuk penambahan driver yang hilang.
            throw new IllegalStateException("Driver MySQL tidak ditemukan. Tambahkan lib/mysql-connector-j-26.7.0.jar sebagai Library project.", e);
        }
    }

    /** Membuka koneksi baru sesuai pengaturan di {@link DatabaseConfig}. */
    private static Connection open() throws SQLException {
        // Membuka koneksi menggunakan konfigurasi database.
        return DriverManager.getConnection(DatabaseConfig.jdbcUrl(), DatabaseConfig.USER, DatabaseConfig.PASSWORD);
    }

    /** Memastikan tabel {@code tachievement} ada dan memiliki kolom yang dibutuhkan (tanpa DDL). */
    private static void verifyTmdTable(Connection connection) throws SQLException {
        // Menyusun query ringan untuk menguji kolom tabel.
        String probe = "SELECT " + SELECT_TMD + " FROM tachievement WHERE 1 = 0";
        try (Statement statement = connection.createStatement(); ResultSet ignored = statement.executeQuery(probe)) {
            // Query berhasil berarti tabel dan kolom sudah sesuai.
        }
    }

    // ---------------------------------------------------------------- operasi tabel tachievement

    // Menandai implementasi pengambilan seluruh data achievement.
    @Override
    public List<Achievement> findAll() {
        // Menyiapkan wadah hasil query.
        List<Achievement> rows = new ArrayList<>();
        // Menyusun query dengan urutan peringkat.
        String sql = "SELECT " + SELECT_TMD + " FROM tachievement ORDER BY achievement DESC, username";
        // Memuat seluruh data tambahan pemain dari penyimpanan lokal.
        Map<String, PlayerData> extraMap = localStore.loadAll();
        // Membuka koneksi, statement, dan hasil query secara otomatis.
        try (Connection connection = open();
             // Menyiapkan statement untuk menjalankan query.
             Statement statement = connection.createStatement();
             ResultSet result = statement.executeQuery(sql)) {
            while (result.next()) {
                // Membaca username dari baris hasil.
                String username = result.getString("username");
                // Mengambil data lokal yang cocok dengan username.
                PlayerData extra = extraMap.get(username.toLowerCase(Locale.ROOT));
                // Memakai nol bila data lokal tidak ditemukan.
                int animal = extra == null ? 0 : extra.animal;
                // Memakai skin bawaan bila data lokal tidak ada.
                int skin = extra == null ? 0 : extra.skin;
                // Menambahkan baris achievement lengkap ke hasil.
                rows.add(new Achievement(username, result.getInt("achievement"), result.getInt("destroyer"), result.getInt("fire"), animal, skin));
            }
        } catch (SQLException e) {
            // Menerjemahkan kesalahan query menjadi pesan yang jelas.
            throw new IllegalStateException(explain(e), e);
        }
        // Mengembalikan seluruh achievement yang ditemukan.
        return rows;
    }

    // Menandai implementasi pencarian satu pemain.
    @Override
    public Achievement find(String username) {
        // Menyusun query pencarian berdasarkan username.
        String sql = "SELECT " + SELECT_TMD + " FROM tachievement WHERE username = ?";
        try (Connection connection = open(); PreparedStatement statement = connection.prepareStatement(sql)) {
            // Mengisi parameter username pada query.
            statement.setString(1, username);
            try (ResultSet result = statement.executeQuery()) {
                // Mengembalikan null bila pemain tidak ditemukan.
                if (!result.next()) return null;
                // Membaca username persis dari database.
                String exactUser = result.getString("username");
                // Memuat data tambahan pemain tersebut.
                PlayerData extra = localStore.load(exactUser);
                // Menyusun achievement dengan data lokal.
                return new Achievement(exactUser, result.getInt("achievement"), result.getInt("destroyer"), result.getInt("fire"), extra.animal, extra.skin);
            }
        } catch (SQLException e) {
            // Menerjemahkan kesalahan pencarian menjadi pesan jelas.
            throw new IllegalStateException(explain(e), e);
        }
    }

    // Menandai implementasi pembuatan pengguna baru.
    @Override
    public void ensureUser(String username) {
        // Berhenti bila pengguna sudah terdaftar.
        if (find(username) != null) return;
        // Membuka koneksi dan menyiapkan perintah insert.
        try (Connection connection = open();
             PreparedStatement statement = connection.prepareStatement("INSERT INTO tachievement (username, destroyer, fire, achievement) VALUES (?, 0, 0, 0)")) {
            // Mengisi username pada perintah insert.
            statement.setString(1, username);
            // Menjalankan penyisipan baris awal.
            statement.executeUpdate();
        } catch (SQLException e) {
            // Menerjemahkan kegagalan insert menjadi pesan jelas.
            throw new IllegalStateException(explain(e), e);
        }
    }

    // Menandai implementasi penambahan hasil permainan.
    @Override
    public void addResult(String username, int destroyer, int fire, int animal, int score) {
        // Menyusun query penambahan statistik TMD.
        String sqlTmd = "UPDATE tachievement SET destroyer = destroyer + ?, fire = fire + ?, achievement = achievement + ? WHERE username = ?";
        try (Connection connection = open(); PreparedStatement statement = connection.prepareStatement(sqlTmd)) {
            // Menambahkan jumlah Destroyer yang dilumpuhkan.
            statement.setInt(1, destroyer);
            // Menambahkan jumlah api yang dipadamkan.
            statement.setInt(2, fire);
            // Menambahkan skor achievement pemain.
            statement.setInt(3, score);
            // Menentukan pemain yang datanya diperbarui.
            statement.setString(4, username);
            // Menjalankan pembaruan statistik.
            statement.executeUpdate();
        } catch (SQLException e) {
            // Menerjemahkan kesalahan pembaruan menjadi pesan jelas.
            throw new IllegalStateException(explain(e), e);
        }
        // Menyimpan jumlah hewan secara lokal bila ada.
        if (animal > 0) localStore.addAnimal(username, animal);
    }

    // Menandai implementasi penyimpanan skin Eco Warrior.
    @Override
    public void setSkin(String username, int skin) {
        // Mendelegasikan penyimpanan skin ke data lokal.
        localStore.setSkin(username, skin);
    }

    // Menandai implementasi pengurangan achievement.
    @Override
    public boolean spendAchievement(String username, int amount) {
        // Menganggap pembelian gratis selalu berhasil.
        if (amount <= 0) return true;
        // Kondisi achievement >= amount membuat pengurangan gagal bila saldo tidak cukup.
        // Menyusun query pengurangan dengan syarat saldo cukup.
        String sql = "UPDATE tachievement SET achievement = achievement - ? WHERE username = ? AND achievement >= ?";
        try (Connection connection = open(); PreparedStatement statement = connection.prepareStatement(sql)) {
            // Mengisi jumlah achievement yang dipotong.
            statement.setInt(1, amount);
            // Menentukan pemain yang saldonya dipotong.
            statement.setString(2, username);
            // Menjadi syarat minimum saldo pada query.
            statement.setInt(3, amount);
            // Berhasil bila ada baris yang terpengaruh.
            return statement.executeUpdate() > 0;
        } catch (SQLException e) {
            // Menerjemahkan kesalahan pengurangan menjadi pesan jelas.
            throw new IllegalStateException(explain(e), e);
        }
    }

    // Menandai implementasi penambahan achievement bonus.
    @Override
    public void addAchievement(String username, int bonus) {
        // Mengabaikan bonus yang tidak positif.
        if (bonus <= 0) return;
        // Menyusun query penambahan achievement.
        String sql = "UPDATE tachievement SET achievement = achievement + ? WHERE username = ?";
        try (Connection connection = open(); PreparedStatement statement = connection.prepareStatement(sql)) {
            // Mengisi jumlah bonus yang ditambahkan.
            statement.setInt(1, bonus);
            // Menentukan pemain penerima bonus.
            statement.setString(2, username);
            // Menjalankan pembaruan achievement.
            statement.executeUpdate();
        } catch (SQLException e) {
            // Menerjemahkan kesalahan bonus menjadi pesan jelas.
            throw new IllegalStateException(explain(e), e);
        }
    }

    // data tambahan lokal

    // Menandai implementasi pengambilan data tambahan pemain.
    @Override
    public PlayerData getPlayerData(String username) {
        // Memuat data tambahan dari penyimpanan lokal.
        return localStore.load(username);
    }

    // Menandai implementasi penyimpanan data tambahan.
    @Override
    public void savePlayerData(PlayerData data) {
        // Mendelegasikan penyimpanan ke data lokal.
        localStore.save(data);
    }

    // bantuan pesan kesalahan

    /** Menerjemahkan kode kesalahan MySQL menjadi petunjuk yang mudah dipahami pemain. */
    private static String explain(SQLException e) {
        // Mengambil kode status SQL bila tersedia.
        String state = e.getSQLState() == null ? "" : e.getSQLState();
        // Menyiapkan variabel pesan kesalahan.
        String reason;
        if (e.getErrorCode() == 1049) {
            // Menjelaskan bahwa database belum dibuat.
            reason = "Database '" + DatabaseConfig.NAME + "' belum ada. Impor database dbecowarrior lebih dulu (phpMyAdmin > Import).";
        } else if (e.getErrorCode() == 1045) {
            // Menjelaskan kemungkinan kredensial yang salah.
            reason = "Username atau password MySQL salah. Periksa USER dan PASSWORD di model/DatabaseConfig.java.";
        } else if (e.getErrorCode() == 1146 || e.getErrorCode() == 1054) {
            // Menjelaskan bahwa tabel tidak sesuai.
            reason = "Tabel tachievement di database '" + DatabaseConfig.NAME + "' belum sesuai. Impor ulang database/dbecowarrior.sql.";
        } else if (state.startsWith("08")) {
            // Menjelaskan kegagalan koneksi ke server.
            reason = "MySQL tidak dapat dihubungi di " + DatabaseConfig.HOST + ":" + DatabaseConfig.PORT + ". Nyalakan MySQL (XAMPP > Start) dan periksa HOST/PORT.";
        } else {
            // Memberikan pesan umum untuk kesalahan lain.
            reason = "Kesalahan database.";
        }
        // Menggabungkan petunjuk dengan detail teknis.
        return reason + "\n\nDetail teknis: " + e.getMessage();
    }
}
