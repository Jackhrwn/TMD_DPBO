// Menempatkan kontrak pemutar suara di paket presentasi.
package ecowarrior.presenter;

/**
 * Kontrak pemutaran efek suara. Presenter tidak perlu tahu detail implementasi audio.
 */
public interface SoundPlayer {
    /** Memutar efek suara tertentu. */
    // Menyalakan efek suara berdasarkan jenis yang diminta.
    void play(Sfx sfx);
}
