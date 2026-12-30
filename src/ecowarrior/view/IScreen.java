// Menyediakan paket untuk antarmuka layar permainan.
package ecowarrior.view;

/**
 * Siklus hidup layar. Timer animasi hanya perlu berjalan selama layar tampil,
 * sehingga setiap layar dapat menghentikan animasinya di {@link #onHide()}.
 */
public interface IScreen {
    /** Dipanggil saat layar mulai ditampilkan. */
    default void onShow() {}

    /** Dipanggil saat layar disembunyikan. */
    default void onHide() {}
}
