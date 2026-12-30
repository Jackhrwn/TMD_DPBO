// Menempatkan kelas data profil pemain di paket model.
package ecowarrior.model;

/**
 * Data profil pemain hasil gabungan tabel {@code tachievement} di MySQL
 * dan data tambahan dari {@link LocalPlayerDataStore}.
 *
 * <p>{@code username}, {@code achievement}, {@code destroyer}, dan {@code fire}
 * berasal dari tabel TMD; {@code animal} dan {@code skin} berasal dari penyimpanan lokal
 * agar skema database tetap sesuai ketentuan tugas.</p>
 */
public class Achievement {
    /** Username unik pemain. */
    // Menyimpan nama pemain sebagai identitas utama profil.
    public final String username;
    /** Statistik kumulatif: achievement, Destroyer dilumpuhkan, api dipadamkan, dan hewan diselamatkan. */
    // Merangkum empat angka statistik dalam satu deklarasi ringkas.
    public final int achievement, destroyer, fire, animal;
    /** Id skin Eco Warrior yang sedang dipakai. */
    // Mencatat pilihan skin agar tampilan karakter konsisten.
    public final int skin;

    public Achievement(String username, int achievement, int destroyer, int fire, int animal, int skin) {
        // Mengisi nama pemain dari argumen konstruktor.
        this.username = username;
        // Menyimpan total achievement yang sudah dikumpulkan.
        this.achievement = achievement;
        // Menyimpan jumlah Destroyer yang berhasil dilumpuhkan.
        this.destroyer = destroyer;
        // Menyimpan jumlah titik api yang sudah dipadamkan.
        this.fire = fire;
        // Menyimpan jumlah hewan yang berhasil diselamatkan.
        this.animal = animal;
        // Menetapkan skin yang dipakai pemain saat ini.
        this.skin = skin;
    }
}
