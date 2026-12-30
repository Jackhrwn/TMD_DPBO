// Menempatkan kontrak audio di paket presentasi.
package ecowarrior.presenter;

/**
 * Kontrol audio yang dibutuhkan presenter: musik latar, volume, dan mute.
 * Efek suara diwarisi dari {@link SoundPlayer}.
 */
public interface AudioControl extends SoundPlayer {
    /** Memutar musik menu ({@code false}) atau musik permainan ({@code true}). */
    // Memilih lagu sesuai layar yang sedang aktif.
    void playMusic(boolean gameTrack);

    /** Menghentikan musik yang sedang diputar. */
    // Menghentikan lagu agar tidak terus berbunyi.
    void stopMusic();

    /** Mengatur volume 0..100. */
    // Menetapkan tingkat kerasnya audio.
    void setVolume(int percent);

    /** Volume saat ini (0..100). */
    // Membaca tingkat volume yang sedang berlaku.
    int getVolume();

    /** Membalik status mute dan mengembalikan status terbaru. */
    // Mengubah kondisi senyap dan melaporkan hasilnya.
    boolean toggleMute();
}
