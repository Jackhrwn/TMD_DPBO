// Menempatkan pengelola audio pada paket tampilan.
package ecowarrior.view;

// Mengimpor antarmuka kontrol audio dari presenter.
import ecowarrior.presenter.AudioControl;
// Mengimpor daftar efek suara yang tersedia.
import ecowarrior.presenter.Sfx;

// Mengimpor seluruh kelas pemrosesan audio Java Sound.
import javax.sound.sampled.*;
// Mengimpor peta berbasis enum untuk menyimpan Clip.
import java.util.EnumMap;
// Mengimpor antarmuka peta umum.
import java.util.Map;
// Mengimpor generator acak untuk sintesis noise.
import java.util.Random;

/**
 * Musik latar dan efek suara. Seluruh audio disintesis lewat kode (original, bebas lisensi),
 * sehingga tidak ada berkas audio luar. Bila perangkat audio tidak ada, game tetap berjalan tanpa suara.
 */
public class AudioManager implements AudioControl {
    /** Jalur musik yang tersedia: menu utama dan saat bermain. */
    public enum Track { MENU, GAME }

    /** Laju sampel audio sintesis (Hz). */
    // Menetapkan laju sampel untuk sintesis audio.
    private static final float SR = 22050f;

    /** Format audio PCM 16-bit mono yang dipakai semua Clip. */
    // Menyiapkan format PCM 16-bit mono bertanda.
    private static final AudioFormat FORMAT = new AudioFormat(SR, 16, 1, true, false);

    /** Clip efek suara dan musik yang sudah dimuat di awal. */
    // Menyimpan setiap efek suara yang sudah dimuat.
    private final Map<Sfx, Clip> sfx = new EnumMap<>(Sfx.class);
    // Menyimpan musik menu dan permainan.
    private final Map<Track, Clip> music = new EnumMap<>(Track.class);

    /** False bila perangkat audio tidak tersedia; game tetap berjalan tanpa suara. */
    // Menandai ketersediaan audio dan status bisu.
    private boolean available = true, muted;

    /** Volume master 0..100. */
    // Menyimpan tingkat volume master dalam persen.
    private int volume = 70;

    /** Jalur musik yang sedang diputar, atau null bila diam. */
    // Mencatat jalur musik yang sedang diputar.
    private Track current;

    /** Menyintesis seluruh efek suara dan musik; kegagalan audio tidak menghentikan game. */
    public AudioManager() {
        try {
            // Menyintesis setiap efek suara menjadi Clip.
            for (Sfx s : Sfx.values()) sfx.put(s, clip(effect(s)));
            // Menyiapkan musik menu.
            music.put(Track.MENU, clip(song(false)));
            // Menyiapkan musik permainan.
            music.put(Track.GAME, clip(song(true)));
            // Menerapkan volume awal ke seluruh Clip.
            applyVolume();
        } catch (Throwable t) {
            // Menonaktifkan audio bila inisialisasi gagal.
            available = false;
        }
    }

    /** True bila perangkat audio berhasil diinisialisasi. */
    public boolean isAvailable() { return available; }

    @Override public int getVolume() { return volume; }

    /** True bila audio sedang dibisukan. */
    public boolean isMuted() { return muted; }

    @Override public synchronized void setVolume(int v) {
        // Membatasi nilai volume pada rentang nol sampai seratus.
        volume = Math.max(0, Math.min(100, v));
        // Menerapkan volume baru ke semua Clip.
        applyVolume();
    }

    /** Mengubah status bisu lalu menerapkan ulang gain ke semua Clip. */
    public synchronized void setMuted(boolean m) {
        // Menyimpan status bisu yang dipilih pengguna.
        muted = m;
        // Menyesuaikan gain seluruh Clip.
        applyVolume();
    }

    @Override public void playMusic(boolean gameTrack) { playMusic(gameTrack ? Track.GAME : Track.MENU); }

    @Override public boolean toggleMute() { setMuted(!muted); return muted; }

    /** Memutar musik track tertentu secara berulang; track yang sama tidak di-restart. */
    public synchronized void playMusic(Track t) {
        // Mengabaikan permintaan bila audio tidak tersedia.
        if (!available) return;
        // Menghindari pengulangan track yang masih diputar.
        if (current == t && music.get(t).isRunning()) return;
        // Menghentikan musik lain sebelum berganti track.
        stopMusic();
        // Mencatat track yang menjadi musik aktif.
        current = t;
        // Mengambil Clip musik sesuai track.
        Clip c = music.get(t);
        // Memutar Clip dari posisi awal.
        c.setFramePosition(0);
        // Mengulang musik tanpa henti.
        c.loop(Clip.LOOP_CONTINUOUSLY);
    }

    @Override public synchronized void stopMusic() {
        // Berhenti diam-diam bila audio tidak tersedia.
        if (!available) return;
        // Menghentikan semua musik yang sedang berbunyi.
        for (Clip c : music.values()) if (c.isRunning()) c.stop();
        // Mengosongkan penanda track aktif.
        current = null;
    }

    // Menangani permintaan efek suara dari presenter.
    @Override
    public void play(Sfx s) {
        // Melewati pemutaran saat audio mati atau dibisukan.
        if (!available || muted || volume == 0) return;
        // Mengambil Clip sesuai jenis efek.
        Clip c = sfx.get(s);
        // Membatalkan bila efek belum tersedia.
        if (c == null) return;
        synchronized (this) {
            // Menghentikan efek sebelumnya agar tidak bertumpuk.
            if (c.isRunning()) c.stop();
            // Mengembalikan posisi pemutaran ke awal.
            c.setFramePosition(0);
            // Memulai pemutaran efek suara.
            c.start();
        }
    }


    /** Menerapkan volume master ke efek suara dan musik (musik dibuat lebih pelan). */
    private void applyVolume() {
        // Berhenti bila audio tidak dapat dipakai.
        if (!available) return;
        // Menghitung gain berdasarkan volume dan status bisu.
        float v = muted ? 0f : volume / 100f;
        // Menerapkan gain penuh ke efek suara.
        for (Clip c : sfx.values()) gain(c, v);
        // Membuat musik lebih pelan dari efek suara.
        for (Clip c : music.values()) gain(c, v * 0.55f);
    }

    /** Mengubah gain linear 0..1 menjadi desibel pada kontrol MASTER_GAIN. */
    private static void gain(Clip c, float v) {
        // Melewati Clip yang tidak mendukung kontrol gain.
        if (!c.isControlSupported(FloatControl.Type.MASTER_GAIN)) return;
        // Mengambil kontrol gain utama dari Clip.
        FloatControl fc = (FloatControl) c.getControl(FloatControl.Type.MASTER_GAIN);
        // Mengubah gain linear menjadi desibel.
        float db = v <= 0.0001f ? fc.getMinimum() : (float) (20 * Math.log10(v));
        // Membatasi desibel agar tetap dalam jangkauan Clip.
        fc.setValue(Math.max(fc.getMinimum(), Math.min(fc.getMaximum(), db)));
    }

    /** Mengubah sampel float menjadi PCM 16-bit ternormalisasi lalu membungkusnya menjadi Clip. */
    private static Clip clip(float[] samples) throws LineUnavailableException {
        // Menyiapkan buffer PCM dua byte per sampel.
        byte[] pcm = new byte[samples.length * 2];
        // Menetapkan nilai puncak awal yang kecil.
        float peak = 0.001f;
        // Menelusuri sampel untuk menemukan puncak.
        for (float s : samples) peak = Math.max(peak, Math.abs(s));
        // Menentukan faktor normalisasi agar tidak kliping.
        float norm = Math.min(1f, 0.85f / peak);
        for (int i = 0; i < samples.length; i++) {
            // Mengubah sampel float menjadi bilangan 16-bit.
            int v = (int) (samples[i] * norm * 32767);
            // Menyimpan byte rendah hasil konversi.
            pcm[2 * i] = (byte) (v & 255);
            // Menyimpan byte tinggi hasil konversi.
            pcm[2 * i + 1] = (byte) ((v >> 8) & 255);
        }
        // Meminta Clip baru dari sistem audio.
        Clip c = AudioSystem.getClip();
        // Mengisi Clip dengan data PCM.
        c.open(FORMAT, pcm, 0, pcm.length);
        // Mengembalikan Clip kepada pemanggil.
        return c;
    }


    /** Membuat buffer kosong sepanjang durasi tertentu (detik). */
    private static float[] buf(double sec) { return new float[(int) (sec * SR)]; }

    /** wave: 0 sinus, 1 segitiga, 2 kotak. sustain=true memakai envelope pad (naik pelan, turun di akhir). */
    private static void tone(float[] b, double t0, double dur, double f0, double f1, double vol, int wave, double decay, boolean pad) {
        // Menghitung indeks awal dan jumlah sampel nada.
        int s0 = (int) (t0 * SR), n = (int) (dur * SR);
        // Memulai fase gelombang dari nol.
        double phase = 0;
        for (int i = 0; i < n && s0 + i < b.length; i++) {
            // Menghitung waktu lokal dan posisi relatif.
            double t = i / SR, k = t / dur;
            // Menginterpolasi frekuensi dari awal ke akhir.
            double f = f0 + (f1 - f0) * k;
            // Memajukan fase sesuai frekuensi sesaat.
            phase += 2 * Math.PI * f / SR;
            // Memilih bentuk gelombang sesuai kode.
            double w = wave == 0 ? Math.sin(phase) : wave == 1 ? (2 / Math.PI) * Math.asin(Math.sin(phase)) : Math.signum(Math.sin(phase)) * 0.6;
            // Menambahkan harmonisa untuk suara lebih kaya.
            if (wave == 3) w = Math.sin(phase) + 0.4 * Math.sin(2 * phase) + 0.2 * Math.sin(3 * phase);
            // Menghitung envelope agar nada tidak terpotong kasar.
            double env = pad ? Math.min(1, t / 0.6) * Math.min(1, (dur - t) / 0.5) : Math.min(1, t / 0.005) * Math.exp(-decay * t) * Math.min(1, (dur - t) / 0.02);
            // Menambahkan sampel nada ke buffer utama.
            b[s0 + i] += (float) (w * env * vol);
        }
    }

    /** Menambahkan noise low-pass dengan seed tertentu (dipakai untuk angin, api, dan pukulan). */
    private static void noise(float[] b, double t0, double dur, double vol, double decay, double lp0, double lp1, long seed) {
        // Membuat generator acak dengan seed tetap.
        Random r = new Random(seed);
        // Menghitung titik awal dan panjang noise.
        int s0 = (int) (t0 * SR), n = (int) (dur * SR);
        // Memulai filter low-pass dari nol.
        double y = 0;
        for (int i = 0; i < n && s0 + i < b.length; i++) {
            // Menghitung posisi relatif dan koefisien filter.
            double k = (double) i / n, a = lp0 + (lp1 - lp0) * k;
            // Memperhalus noise dengan filter low-pass.
            y += a * ((r.nextDouble() * 2 - 1) - y);
            // Menambahkan noise yang meredup ke buffer.
            b[s0 + i] += (float) (y * vol * Math.exp(-decay * i / SR) * Math.min(1, (n - i) / (0.02 * SR)));
        }
    }

    /** Merakit sampel untuk setiap jenis efek suara. */
    private static float[] effect(Sfx s) {
        // Menyiapkan buffer untuk sampel efek.
        float[] b;
        switch (s) {
            // Menyusun bunyi klik singkat.
            case CLICK: b = buf(0.08); tone(b, 0, 0.08, 880, 1200, 0.5, 0, 25, false); break;
            // Menyusun bunyi semprotan.
            case SPRAY: b = buf(0.16); noise(b, 0, 0.16, 0.45, 8, 0.45, 0.25, 1); break;
            // Menyusun bunyi pukulan.
            case HIT: b = buf(0.1); noise(b, 0, 0.1, 0.4, 20, 0.6, 0.3, 2); tone(b, 0, 0.1, 320, 200, 0.3, 0, 20, false); break;
            // Menyusun bunyi api yang padam.
            case FIRE_OUT: b = buf(0.7); noise(b, 0, 0.7, 0.6, 4, 0.5, 0.08, 3); break;
            // Menyusun bunyi penyalaan api.
            case IGNITE: b = buf(0.6); noise(b, 0, 0.6, 0.25, 3, 0.15, 0.4, 4);
                // Menambahkan empat belas letupan kecil.
                for (int i = 0; i < 14; i++) noise(b, i * 0.04, 0.012, 0.7, 0, 0.9, 0.9, 20 + i); break;
            // Menyusun bunyi penyelamatan hewan.
            case RESCUE: b = buf(0.6);
                double[] n = {523.25, 659.25, 783.99, 1046.5};
                // Memainkan nada kemenangan berurutan.
                for (int i = 0; i < 4; i++) tone(b, i * 0.09, 0.3, n[i], n[i], 0.4, 3, 7, false); break;
            // Menyusun bunyi perolehan skor.
            case SCORE: b = buf(0.3); tone(b, 0, 0.12, 880, 880, 0.4, 0, 10, false); tone(b, 0.1, 0.2, 1318, 1318, 0.4, 0, 9, false); break;
            // Menyusun bunyi Destroyer yang tumbang.
            case DESTROYER_DOWN: b = buf(0.4); tone(b, 0, 0.4, 520, 130, 0.35, 2, 4, false); break;
            // Menyusun bunyi Eco Warrior yang tumbang.
            case EW_DOWN: b = buf(0.7); tone(b, 0, 0.7, 420, 80, 0.5, 1, 3, false); break;
            // Menyusun bunyi peringatan bahaya.
            case ALERT: b = buf(0.3); tone(b, 0, 0.1, 740, 740, 0.3, 2, 8, false); tone(b, 0.14, 0.1, 740, 740, 0.3, 2, 8, false); break;
            // Menyusun bunyi kemunculan musuh.
            case SPAWN: b = buf(0.2); tone(b, 0, 0.2, 300, 640, 0.3, 0, 6, false); break;
            // Menyusun bunyi pelemparan.
            case THROW: b = buf(0.25); noise(b, 0, 0.25, 0.3, 5, 0.1, 0.5, 5); break;
            // Menyusun bunyi bawaan untuk efek lain.
            default: b = buf(1.4);
                double[] g = {329.63, 261.63, 220.0, 164.81};
                // Memainkan progresi nada menurun.
                for (int i = 0; i < 4; i++) tone(b, i * 0.32, 0.55, g[i], g[i], 0.45, 1, 3, false);
        }
        // Mengembalikan buffer efek yang selesai dirakit.
        return b;
    }

    /** Lagu latar bertema hutan: pad lembut, arpeggio petik, dan kicauan burung. tense=true untuk saat bermain. */
    private static float[] song(boolean tense) {
        // Menentukan tempo dan panjang birama.
        double bpm = tense ? 100 : 72, beat = 60 / bpm, bar = beat * 4;
        // Memilih progresi akor sesuai suasana.
        double[][] chords = tense
                ? new double[][]{{220, 261.63, 329.63}, {174.61, 220, 261.63}, {146.83, 174.61, 220}, {164.81, 207.65, 246.94}}
                : new double[][]{{220, 261.63, 329.63}, {174.61, 220, 261.63}, {261.63, 329.63, 392}, {196, 246.94, 293.66}};
        double[] pent = {440, 523.25, 587.33, 659.25, 783.99, 880};
        // Menetapkan jumlah birama yang dirakit.
        int bars = 8;
        // Menyiapkan buffer sepanjang durasi lagu.
        float[] b = buf(bar * bars);
        // Memilih seed acak untuk variasi kicauan.
        Random r = new Random(tense ? 9 : 5);
        for (int i = 0; i < bars; i++) {
            // Menghitung waktu mulai birama ini.
            double t0 = i * bar;
            // Memilih akor sesuai urutan birama.
            double[] c = chords[i % 4];
            // Menambahkan nada akor dengan envelope pad.
            for (double f : c) tone(b, t0, bar + 0.3, f, f, 0.07, 0, 0, true);
            // Mengatur volume bass sesuai suasana.
            double bassVol = tense ? 0.16 : 0.11;
            // Menambahkan pola bass pada ketukan.
            for (int k = 0; k < (tense ? 4 : 2); k++) tone(b, t0 + k * (tense ? beat : 2 * beat), beat * (tense ? 0.8 : 1.8), c[0] / 2, c[0] / 2, bassVol, 0, 2.5, false);
            // Menentukan jumlah langkah arpeggio.
            int steps = tense ? 16 : 8;
            for (int k = 0; k < steps; k++) {
                // Memilih nada arpeggio dari akor aktif.
                double f = c[(k * 2 % 3 + (k % 4 == 3 ? 1 : 0)) % 3] * 2;
                // Menambahkan nada arpeggio pendek.
                tone(b, t0 + k * bar / steps, 0.4, f, f, tense ? 0.06 : 0.075, 3, 7, false);
            }
            if (!tense) {
                for (int k = 0; k < 2; k++) if (r.nextFloat() < 0.65) {
                    // Memilih nada dari tangga pentatonik.
                    double f = pent[r.nextInt(pent.length)];
                    // Menambahkan nada panjang sebagai hiasan.
                    tone(b, t0 + k * 2 * beat, 1.2, f, f, 0.1, 3, 3, false);
                }
                if (r.nextFloat() < 0.6) {
                    // Menentukan waktu kicauan burung.
                    double bt = t0 + beat * (0.5 + r.nextInt(3));
                    // Menambahkan tiga nada tinggi menyerupai kicauan.
                    for (int k = 0; k < 3; k++) tone(b, bt + k * 0.11, 0.09, 2600 + k * 300, 3400 + k * 300, 0.035, 0, 12, false);
                }
            } else {
                for (int k = 0; k < 4; k++) {
                    // Menambahkan pukulan bass dramatis.
                    tone(b, t0 + k * beat, 0.16, 130, 42, 0.3, 0, 10, false);
                    // Menambahkan desis pendek layaknya perkusi.
                    noise(b, t0 + k * beat + beat / 2, 0.05, 0.05, 20, 0.9, 0.9, 40 + i * 4 + k);
                }
            }
        }
        // Mengembalikan buffer lagu yang selesai dirakit.
        return b;
    }
}
