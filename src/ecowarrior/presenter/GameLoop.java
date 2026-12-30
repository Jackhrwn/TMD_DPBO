// Menempatkan loop animasi di paket presentasi.
package ecowarrior.presenter;

// Mengimpor Consumer sebagai tipe callback per frame.
import java.util.function.Consumer;

/**
 * Thread animasi utama dengan target sekitar 60 FPS.
 * Setiap iterasi menghitung selang waktu {@code dt}, memanggil callback {@code step},
 * lalu tidur sekira 16 ms agar CPU tidak bekerja terlalu keras.
 *
 * <p>{@link #stop()} menunggu thread benar-benar selesai supaya tidak ada loop lama
 * yang masih berjalan saat pemain memulai sesi baru (Play Again).</p>
 */
public class GameLoop implements Runnable {
    /** Callback yang dijalankan setiap frame; menerima selang waktu dalam detik. */
    // Menyimpan fungsi langkah yang dipanggil tiap frame.
    private final Consumer<Float> step;
    /** Penanda loop masih berjalan. */
    // Menjadi saklar agar thread berhenti dengan rapi.
    private volatile boolean running;
    /** Thread yang menjalankan loop. */
    // Menyimpan pegangan thread untuk dihentikan dan ditunggu.
    private Thread thread;

    public GameLoop(Consumer<Float> step) {
        // Menyimpan callback langkah dari pemanggil.
        this.step = step;
    }

    /** Menjalankan loop pada thread baru bila belum berjalan. */
    public synchronized void start() {
        // Mencegah thread ganda bila loop sudah berjalan.
        if (running) return;
        // Menandai loop akan berjalan.
        running = true;
        // Membuat thread baru dengan nama yang mudah dikenali.
        thread = new Thread(this, "EcoWarrior-GameLoop");
        // Menjadikan thread daemon agar tidak menahan aplikasi.
        thread.setDaemon(true);
        // Memulai eksekusi loop pada thread tersebut.
        thread.start();
    }

    /** Menghentikan loop dan menunggu thread selesai (maksimal sekitar 1 detik). */
    public void stop() {
        // Meminta loop berhenti pada iterasi berikutnya.
        running = false;
        // Menyiapkan referensi thread untuk ditunggu.
        Thread currentThread;
        synchronized (this) {
            // Membaca referensi thread di dalam kunci.
            currentThread = thread;
        }
        if (currentThread != null && currentThread != Thread.currentThread()) {
            try {
                // Menunggu thread selesai dengan batas satu detik.
                currentThread.join(1000);
            } catch (InterruptedException e) {
                // Memulihkan status interupsi thread pemanggil.
                Thread.currentThread().interrupt();
            }
        }
    }

    /** True bila loop masih aktif. */
    public boolean isRunning() {
        // Mengembalikan status aktif loop.
        return running;
    }

    // Menjadi titik masuk thread animasi.
    @Override
    public void run() {
        // Mencatat waktu awal untuk menghitung selang frame.
        long last = System.nanoTime();
        while (running) {
            // Mengambil waktu sekarang sebelum memperbarui frame.
            long now = System.nanoTime();
            // Batasi dt maksimal 50 ms agar gerakan tidak melompat saat frame tersendat.
            // Mengubah selisih waktu menjadi detik agar gerakan stabil.
            float dt = Math.min(0.05f, (now - last) / 1e9f);
            // Menyimpan waktu sekarang untuk frame berikutnya.
            last = now;
            try {
                // Menjalankan logika permainan untuk frame ini.
                step.accept(dt);
            } catch (RuntimeException e) {
                // Mencatat kesalahan agar loop tetap berjalan.
                e.printStackTrace();
            }
            // Menghitung waktu yang sudah dipakai memproses frame.
            long spentMillis = (System.nanoTime() - now) / 1_000_000L;
            // Menentukan sisa waktu tidur untuk target 60 FPS.
            long sleepMillis = 16 - spentMillis;
            if (sleepMillis > 0) {
                try {
                    // Memberi jeda agar frame berikutnya tidak terlalu cepat.
                    Thread.sleep(sleepMillis);
                } catch (InterruptedException e) {
                    // Keluar dari loop bila thread diinterupsi.
                    return;
                }
            }
        }
    }
}
