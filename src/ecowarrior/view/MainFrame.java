// Menempatkan jendela utama pada paket tampilan.
package ecowarrior.view;

// Mengimpor pengatur alur layar.
import ecowarrior.presenter.AppFlow;

// Mengimpor komponen Swing yang dibutuhkan.
import javax.swing.*;
// Mengimpor pengelola tata letak kartu.
import java.awt.CardLayout;
// Mengimpor adapter event jendela.
import java.awt.event.WindowAdapter;
// Mengimpor event penutupan jendela.
import java.awt.event.WindowEvent;
// Mengimpor peta berbasis enum untuk layar.
import java.util.EnumMap;
// Mengimpor antarmuka peta umum.
import java.util.Map;

/**
 * Satu-satunya jendela aplikasi. Perpindahan layar memakai {@link CardLayout},
 * bukan membuka jendela baru, sehingga fokus dan status aplikasi tetap terjaga.
 */
public class MainFrame extends JFrame implements AppFlow.Navigator {
    /** Layar-layar utama aplikasi. */
    // Menyimpan layar menu utama.
    public final MenuView menu = new MenuView();
    // Menyimpan layar cerita pembuka.
    public final StoryView story = new StoryView();
    // Menyimpan layar permainan.
    public final GameView game = new GameView();
    // Menyimpan layar cutscene ending.
    public final EndingView ending = new EndingView();
    // Menyimpan layar rekap hasil.
    public final ResultView result = new ResultView();

    // Mengelola perpindahan kartu layar.
    private final CardLayout cards = new CardLayout();
    // Menjadi wadah utama seluruh layar.
    private final JPanel root = new JPanel(cards);
    /** Pemetaan nama layar ke komponennya untuk memanggil siklus onShow/onHide. */
    // Memetakan setiap layar ke komponennya.
    private final Map<AppFlow.Screen, IScreen> screens = new EnumMap<>(AppFlow.Screen.class);
    /** Layar yang sedang tampil. */
    // Mencatat layar yang sedang tampil.
    private AppFlow.Screen current;
    /** Aksi saat jendela ditutup; dapat diganti oleh {@link #setOnClose(Runnable)}. */
    // Menyimpan aksi bawaan saat jendela ditutup.
    private Runnable onClose = () -> System.exit(0);

    /** Membangun jendela utama beserta seluruh layar CardLayout. */
    public MainFrame() {
        // Memberi judul jendela permainan.
        super("KARHUTLA");
        // Mendaftarkan layar menu pada CardLayout.
        root.add(menu, AppFlow.Screen.MENU.name());
        // Mendaftarkan layar cerita pada CardLayout.
        root.add(story, AppFlow.Screen.STORY.name());
        // Mendaftarkan layar permainan pada CardLayout.
        root.add(game, AppFlow.Screen.GAME.name());
        // Mendaftarkan layar ending pada CardLayout.
        root.add(ending, AppFlow.Screen.ENDING.name());
        // Mendaftarkan layar hasil pada CardLayout.
        root.add(result, AppFlow.Screen.RESULT.name());
        // Memetakan layar menu untuk pemanggilan siklus.
        screens.put(AppFlow.Screen.MENU, menu);
        // Memetakan layar cerita untuk pemanggilan siklus.
        screens.put(AppFlow.Screen.STORY, story);
        // Memetakan layar ending untuk pemanggilan siklus.
        screens.put(AppFlow.Screen.ENDING, ending);
        // Memetakan layar hasil untuk pemanggilan siklus.
        screens.put(AppFlow.Screen.RESULT, result);
        // Menetapkan panel akar sebagai isi jendela.
        setContentPane(root);
        // Penutupan jendela ditangani sendiri agar progres permainan dapat disimpan.
        // Menangani penutupan jendela secara manual.
        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            @Override public void windowClosing(WindowEvent e) { onClose.run(); }
        });
        // Mencegah perubahan ukuran jendela.
        setResizable(false);
        // Menyesuaikan ukuran jendela dengan isi.
        pack();
        // Meletakkan jendela di tengah layar.
        setLocationRelativeTo(null);
    }

    /** Menentukan aksi yang dijalankan saat jendela ditutup. */
    public void setOnClose(Runnable runnable) {
        // Menyimpan aksi penutupan yang baru.
        onClose = runnable;
    }

    /** Berpindah layar sambil memanggil {@code onHide}/{@code onShow} pada layar terkait. */
    // Mengganti layar sesuai permintaan presenter.
    @Override
    public void show(AppFlow.Screen screen) {
        // Menyembunyikan layar sebelumnya bila terdaftar.
        if (current != null && screens.containsKey(current)) screens.get(current).onHide();
        // Mencatat layar yang sekarang aktif.
        current = screen;
        // Menampilkan kartu layar melalui CardLayout.
        cards.show(root, screen.name());
        // Memberi tahu layar baru bahwa dirinya tampil.
        if (screens.containsKey(screen)) screens.get(screen).onShow();
        // Layar game perlu fokus agar input keyboard langsung diterima.
        // Meminta fokus untuk layar game setelah tampil.
        if (screen == AppFlow.Screen.GAME) SwingUtilities.invokeLater(game::requestFocusInWindow);
        // Menggambar ulang panel akar.
        root.repaint();
    }

    /** Menutup aplikasi dan melepas sumber daya jendela. */
    // Menutup aplikasi dan melepas sumber daya.
    @Override
    public void exit() {
        // Melepas sumber daya jendela.
        dispose();
        // Mengakhiri proses aplikasi.
        System.exit(0);
    }
}
