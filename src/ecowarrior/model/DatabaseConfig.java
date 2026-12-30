// Menempatkan pengaturan koneksi database di paket model.
package ecowarrior.model;

/**
 * Pengaturan koneksi MySQL. Nilai bawaan dapat diubah langsung di sini
 * atau ditimpa lewat opsi JVM, misalnya:
 * {@code -Ddb.user=root -Ddb.pass=rahasia}.
 */
public final class DatabaseConfig {
    /** Alamat server MySQL. */
    // Menentukan lokasi server database yang dipakai aplikasi.
    public static final String HOST = setting("db.host", "localhost");
    /** Port MySQL (bawaan MySQL/XAMPP: 3306). */
    // Menyimpan port layanan MySQL untuk penyusunan URL.
    public static final String PORT = setting("db.port", "3306");
    /** Nama database yang sudah diimpor. */
    // Menetapkan nama database yang menyimpan data permainan.
    public static final String NAME = setting("db.name", "dbecowarrior");
    /** Username MySQL (bawaan XAMPP: root). */
    // Menyimpan akun MySQL untuk proses autentikasi.
    public static final String USER = setting("db.user", "root");
    /** Password MySQL (bawaan XAMPP: kosong). */
    // Menampung kata sandi akun MySQL terkait.
    public static final String PASSWORD = setting("db.pass", "");

    private DatabaseConfig() {
        // Kelas konstanta; tidak perlu dibuat objeknya.
    }

    /** Membaca opsi JVM, atau memakai nilai bawaan bila tidak diberikan. */
    private static String setting(String key, String defaultValue) {
        // Memakai nilai bawaan ketika properti tidak diatur.
        return System.getProperty(key, defaultValue);
    }

    /** Menyusun alamat JDBC lengkap menuju database. */
    public static String jdbcUrl() {
        // Membaca URL kustom bila pengguna menimpanya lewat JVM.
        String custom = System.getProperty("db.url");
        // Langsung memakai URL kustom tanpa merakit ulang.
        if (custom != null) return custom;
        // Merakit alamat JDBC dari host, port, dan nama database.
        return "jdbc:mysql://" + HOST + ":" + PORT + "/" + NAME
                // Server lokal tidak memakai SSL.
                + "?sslMode=DISABLED"
                // Diperlukan untuk login MySQL 8 tanpa SSL.
                + "&allowPublicKeyRetrieval=true"
                // Batas waktu koneksi agar game tidak menggantung saat MySQL mati.
                + "&connectTimeout=4000";
    }
}
