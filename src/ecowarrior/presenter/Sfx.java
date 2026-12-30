// Menempatkan daftar efek suara di paket presentasi.
package ecowarrior.presenter;

/** Jenis efek suara yang disintesis oleh {@code AudioManager}. */
public enum Sfx {
    // Mendefinisikan efek suara untuk aksi umum permainan.
    CLICK, SPRAY, HIT, FIRE_OUT, IGNITE, RESCUE, SCORE,
    // Mendefinisikan efek suara untuk kejadian khusus permainan.
    DESTROYER_DOWN, EW_DOWN, ALERT, SPAWN, GAME_OVER, THROW
}
