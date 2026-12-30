// Menempatkan antarmuka tampilan permainan pada paket view.
package ecowarrior.view;

// Mengimpor dunia permainan yang akan ditampilkan.
import ecowarrior.model.GameWorld;

/**
 * Kontrak tampilan permainan. View hanya menggambar state {@link GameWorld}
 * dan meneruskan input pemain ke presenter.
 */
public interface IGameView {
    /** Input pemain selama permainan berlangsung. */
    interface Listener {
        /** Klik kiri pada koordinat dunia. */
        // Meneruskan klik kiri pada koordinat dunia ke presenter.
        void onClick(float x, float y);

        /** Tombol SPASI: hentikan sesi dan kembali ke menu. */
        // Menghentikan permainan dan kembali ke menu.
        void onSpace();

        /** Tombol P: jeda atau lanjutkan. */
        // Menjeda atau melanjutkan permainan.
        void onTogglePause();

        /** Tombol M: hidupkan atau matikan suara. */
        // Menghidupkan atau mematikan suara.
        void onToggleMute();

        /** Tombol -/+: ubah volume sebesar {@code delta}. */
        // Mengubah volume suara sebesar nilai delta.
        void onVolume(int delta);
    }

    // Mendaftarkan pendengar input permainan.
    void setListener(Listener listener);

    /** Mengikat dunia yang akan digambar oleh view ini. */
    // Mengikat dunia yang akan digambar oleh view.
    void bind(GameWorld world);

    /** Meminta view menggambar ulang. */
    // Meminta tampilan menggambar ulang dunia.
    void refresh();

    /** Menampilkan pesan singkat di layar permainan. */
    // Menampilkan pesan singkat di layar permainan.
    void toast(String message);
}
