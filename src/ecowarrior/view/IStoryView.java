// Menempatkan antarmuka layar cerita pada paket view.
package ecowarrior.view;

/**
 * Kontrak layar cerita pembuka.
 */
public interface IStoryView extends IScreen {
    /** Callback saat cerita selesai atau dilewati. */
    interface Listener {
        /** {@code skipped = true} bila pemain menekan tombol lewati. */
        // Menerima status apakah cerita dilewati pemain.
        void onStoryDone(boolean skipped);
    }

    // Mendaftarkan pendengar untuk menerima sinyal selesai.
    void setListener(Listener listener);

    /** Menentukan skin Eco Warrior yang tampil pada adegan cerita. */
    // Menetapkan skin Eco Warrior pada ilustrasi cerita.
    void setSkin(int skinId);

    /** Menentukan skin Destroyer yang tampil pada adegan cerita. */
    // Menetapkan skin Destroyer pada ilustrasi cerita.
    void setDestroyerSkin(int destroyerSkinId);
}
