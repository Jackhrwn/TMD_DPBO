// Menentukan paket antarmuka tampilan permainan.
package ecowarrior.view;

// Mengimpor Animal agar tipe hewan yang diselamatkan dapat disebutkan.
import ecowarrior.model.Animal;

// Mengimpor List sebagai wadah daftar hewan.
import java.util.List;

/**
 * Kontrak layar Ending Story, yaitu cutscene setelah permainan berakhir
 * dan sebelum halaman hasil ditampilkan.
 */
public interface IEndingView extends IScreen {
    interface Listener {
        /** Dipanggil saat cutscene selesai atau dilewati menuju halaman Result. */
        // Memberi tahu pendengar bahwa cutscene telah selesai.
        void onEndingDone();
    }

    // Mendaftarkan penerima panggilan balik untuk layar ending.
    void setListener(Listener listener);

    /** Menyiapkan username dan daftar hewan yang berhasil diselamatkan pada sesi ini. */
    // Menyimpan username dan daftar hewan yang diselamatkan.
    void setEndingData(String username, List<Animal.Type> rescuedAnimals);
}
