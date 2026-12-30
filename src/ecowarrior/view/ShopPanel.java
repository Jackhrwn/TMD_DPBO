// Menempatkan panel toko pada paket tampilan permainan.
package ecowarrior.view;

// Mengimpor data skin Destroyer yang dijual di toko.
import ecowarrior.model.DestroyerSkin;
// Mengimpor data pemilik akun untuk membaca kepemilikan item.
import ecowarrior.model.PlayerData;
// Mengimpor daftar hewan yang tersedia di toko.
import ecowarrior.model.ShopAnimal;
// Mengimpor daftar buff sesi yang bisa dibeli.
import ecowarrior.model.ShopBuff;

// Mengimpor aksi abstrak untuk pintasan papan tombol.
import javax.swing.AbstractAction;
// Mengimpor panel dasar Swing sebagai induk tampilan toko.
import javax.swing.JPanel;
// Mengimpor pemetaan tombol untuk menutup toko.
import javax.swing.KeyStroke;
// Mengimpor timer animasi pratinjau item.
import javax.swing.Timer;
// Mengimpor kelas warna untuk palet pixel art.
import java.awt.Color;
// Mengimpor kelas font untuk teks bergaya retro.
import java.awt.Font;
// Mengimpor konteks grafis dasar untuk melukis panel.
import java.awt.Graphics;
// Mengimpor konteks grafis dua dimensi untuk pratinjau sprite.
import java.awt.Graphics2D;
// Mengimpor bentuk area klip saat menggambar pratinjau.
import java.awt.Shape;
// Mengimpor event aksi dari tombol dan pintasan.
import java.awt.event.ActionEvent;
// Mengimpor adapter mouse agar hanya event tertentu ditangani.
import java.awt.event.MouseAdapter;
// Mengimpor event klik mouse pada kartu item.
import java.awt.event.MouseEvent;
// Mengimpor transformasi koordinat untuk animasi sprite.
import java.awt.geom.AffineTransform;

/**
 * Panel Shop pixel art: membeli dan memakai 5 skin Destroyer, 10 hewan baru, serta 5 buff sesi
 * menggunakan poin Achievement sebagai mata uang.
 */
public class ShopPanel extends JPanel {
    /** Aksi transaksi yang diteruskan ke presenter; panel tidak menyentuh database langsung. */
    public interface ShopListener {
        // Menangani pembelian atau pemakaian skin Destroyer.
        void onBuyOrUseDestroyerSkin(String username, int skinId);
        // Menangani permintaan kembali ke skin Destroyer bawaan.
        void onResetDestroyerSkin(String username);
        // Menangani pembelian atau pengaktifan hewan baru.
        void onBuyOrToggleAnimal(String username, int animalId);
        // Menangani pembelian buff sesi tambahan.
        void onBuyBuff(String username, int buffId);
    }

    /** Jenis item yang sedang dikonfirmasi pembeliannya. */
    private enum ConfirmKind { SKIN, ANIMAL, BUFF }

    /** Ukuran panel serta geometri kartu pada tiap tab. */
    // Menetapkan ukuran kanvas panel toko.
    private static final int WIDTH = 880, HEIGHT = 500;
    // Mengatur jumlah kolom dan geometri dasar kartu.
    private static final int COLS = 5, CARD_X0 = 20, CARD_W = 160, CARD_PITCH = 170;
    // Menentukan posisi vertikal serta tinggi kartu skin.
    private static final int SKIN_Y = 98, SKIN_H = 326;
    // Mengatur tata letak dua baris kartu hewan.
    private static final int ANIMAL_Y0 = 94, ANIMAL_H = 162, ANIMAL_GAP = 10;

    // Menyimpan listener transaksi yang dipasang oleh MenuView.
    private ShopListener shopListener;
    // Menyimpan nama pemain yang sedang membuka toko.
    private String username = "";
    // Menyimpan saldo Achievement yang bisa dibelanjakan.
    private int achievement;
    // Menandai apakah username sudah terdaftar di basis data.
    private boolean registered;
    // Menyimpan data kepemilikan dan item aktif pemain.
    private PlayerData data = PlayerData.empty("");

    /** Tab aktif: 0 = Skin Destroyer, 1 = Hewan Baru, 2 = Buff. */
    // Mencatat tab toko yang sedang ditampilkan.
    private int tab = 0;

    /** Pesan umpan balik transaksi dan waktu kedaluwarsanya. */
    // Menyimpan pesan umpan balik transaksi terakhir.
    private String note = "";
    // Menandai apakah pesan terakhir merupakan kesalahan.
    private boolean noteError;
    // Menyimpan batas waktu tampilnya pesan umpan balik.
    private long noteUntil;

    /** Timer animasi pratinjau item selama panel terbuka. */
    // Menjalankan repaint berkala agar pratinjau item beranimasi.
    private final Timer tick = new Timer(80, e -> repaint());
    // Mencatat waktu mulai untuk menghitung fase animasi.
    private final long startTime = System.nanoTime();

    // Tombol untuk membuka tab skin Destroyer.
    private final PixelUI.PixelButton skinTabBtn = new PixelUI.PixelButton("SKIN DESTROYER", new Color(0x8a3a32));
    // Tombol untuk membuka tab hewan baru.
    private final PixelUI.PixelButton animalTabBtn = new PixelUI.PixelButton("HEWAN BARU", new Color(0x3a6f45));
    // Tombol untuk membuka tab buff sesi.
    private final PixelUI.PixelButton buffTabBtn = new PixelUI.PixelButton("BUFF", new Color(0x2d6d8e));
    // Tombol untuk melepas skin Destroyer yang sedang dipakai.
    private final PixelUI.PixelButton defaultSkinBtn = new PixelUI.PixelButton("LEPAS SKIN", new Color(0x555555));
    // Tombol untuk menutup panel toko.
    private final PixelUI.PixelButton closeBtn = new PixelUI.PixelButton("TUTUP", new Color(0x8a5a2e));

    /** Data item yang sedang menunggu konfirmasi pembelian. */
    // Menyimpan jenis item pada dialog konfirmasi.
    private ConfirmKind confirmKind = ConfirmKind.SKIN;
    // Menyimpan ID item yang menunggu konfirmasi.
    private int confirmItemId;
    // Menyimpan judul item yang ditampilkan di dialog.
    private String confirmTitle = "";
    // Menyimpan harga item yang akan dipotong dari saldo.
    private int confirmPrice;
    // Menyimpan overlay konfirmasi pembelian.
    private final ConfirmOverlay confirmOverlay = new ConfirmOverlay();

    /** Menyusun tab, tombol, overlay konfirmasi, dan binding ESC. */
    public ShopPanel() {
        // Menonaktifkan layout manager karena posisi diatur manual.
        setLayout(null);
        // Membuat latar panel transparan agar digambar sendiri.
        setOpaque(false);
        // Mengizinkan panel menerima fokus untuk pintasan tombol.
        setFocusable(true);

        // Mengatur ukuran font tombol tab skin.
        skinTabBtn.setFont(PixelUI.font(12));
        // Menempatkan tombol tab skin di kanan atas.
        skinTabBtn.setBounds(408, 10, 174, 34);
        // Berpindah ke tab skin saat tombol ditekan.
        skinTabBtn.addActionListener(e -> switchTab(0));
        // Menambahkan tombol tab skin ke panel.
        add(skinTabBtn);

        // Mengatur ukuran font tombol tab hewan.
        animalTabBtn.setFont(PixelUI.font(12));
        // Menempatkan tombol tab hewan di samping tab skin.
        animalTabBtn.setBounds(590, 10, 146, 34);
        // Berpindah ke tab hewan saat tombol ditekan.
        animalTabBtn.addActionListener(e -> switchTab(1));
        // Menambahkan tombol tab hewan ke panel.
        add(animalTabBtn);

        // Mengatur ukuran font tombol tab buff.
        buffTabBtn.setFont(PixelUI.font(12));
        // Menempatkan tombol tab buff di kanan atas.
        buffTabBtn.setBounds(744, 10, 114, 34);
        // Berpindah ke tab buff saat tombol ditekan.
        buffTabBtn.addActionListener(e -> switchTab(2));
        // Menambahkan tombol tab buff ke panel.
        add(buffTabBtn);

        // Mengatur ukuran font tombol pelepas skin.
        defaultSkinBtn.setFont(PixelUI.font(11));
        // Menempatkan tombol pelepas skin di bawah tab.
        defaultSkinBtn.setBounds(726, 52, 130, 28);
        defaultSkinBtn.addActionListener(e -> {
            // Meminta presenter melepas skin bila akun terdaftar.
            if (registered && shopListener != null) shopListener.onResetDestroyerSkin(username);
        });
        // Menambahkan tombol pelepas skin ke panel.
        add(defaultSkinBtn);

        // Menempatkan tombol tutup di sudut kanan bawah.
        closeBtn.setBounds(720, 444, 140, 42);
        // Menyembunyikan panel saat tombol tutup ditekan.
        closeBtn.addActionListener(e -> setVisible(false));
        // Menambahkan tombol tutup ke panel.
        add(closeBtn);

        // Overlay konfirmasi dipasang paling atas agar menutup kartu di belakangnya.
        // Membuat overlay konfirmasi menutupi seluruh panel.
        confirmOverlay.setBounds(0, 0, WIDTH, HEIGHT);
        // Menyembunyikan overlay sampai ada pembelian yang dikonfirmasi.
        confirmOverlay.setVisible(false);
        // Menempatkan overlay di lapisan paling atas.
        add(confirmOverlay, 0);

        // Mendaftarkan tombol ESCAPE sebagai pintasan menutup toko.
        getInputMap(WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke("ESCAPE"), "closeShop");
        getActionMap().put("closeShop", new AbstractAction() {
            @Override public void actionPerformed(ActionEvent e) {
                if (confirmOverlay.isVisible()) {
                    // Menyembunyikan dialog konfirmasi bila sedang terbuka.
                    confirmOverlay.setVisible(false);
                } else {
                    // Menutup seluruh panel toko bila tidak ada dialog.
                    setVisible(false);
                }
            }
        });

        addMouseListener(new MouseAdapter() {
            // Merespons klik mouse di area panel toko.
            @Override
            public void mousePressed(MouseEvent e) {
                // Meminta fokus agar pintasan keyboard tetap bekerja.
                requestFocusInWindow();
                // Meneruskan klik kartu hanya jika dialog konfirmasi tertutup.
                if (!confirmOverlay.isVisible()) handleCardClick(e.getX(), e.getY());
            }
        });
    }

    /** Overlay harus digambar berurutan agar tidak tertimpa komponen lain. */
    // Mengizinkan overlay digambar tanpa optimasi urutan.
    @Override
    public boolean isOptimizedDrawingEnabled() {
        // Mengembalikan false agar overlay selalu dilukis belakangan.
        return false;
    }

    /** Mendaftarkan listener transaksi dari MenuView. */
    public void setShopListener(ShopListener listener) {
        // Menyimpan listener yang akan menerima aksi transaksi.
        this.shopListener = listener;
    }

    /** Membuka atau memperbarui isi panel Shop sesuai data pemain terkini. */
    public void open(String username, int achievement, PlayerData data, boolean registered) {
        // Menormalkan username kosong agar aman digunakan.
        this.username = username == null ? "" : username;
        // Membatasi saldo Achievement agar tidak bernilai negatif.
        this.achievement = Math.max(0, achievement);
        // Memakai data pemain yang diberikan atau data kosong sebagai cadangan.
        this.data = data == null ? PlayerData.empty(this.username) : data;
        // Menyimpan status pendaftaran pemain.
        this.registered = registered;
        // Menutup dialog konfirmasi setiap kali toko dibuka.
        confirmOverlay.setVisible(false);
        // Memperbarui visibilitas kontrol sesuai tab aktif.
        updateControls();
        // Menampilkan panel toko.
        setVisible(true);
        // Meminta ulang penggambaran isi panel.
        repaint();
    }

    /** Menampilkan pesan umpan balik (sukses/gagal transaksi) di bagian bawah Shop selama 3 detik. */
    public void notifyFeedback(String message, boolean error) {
        // Menyimpan pesan yang akan ditampilkan ke pemain.
        this.note = message;
        // Mencatat jenis pesan untuk pemilihan warna.
        this.noteError = error;
        // Memberi waktu tampil tiga detik sejak sekarang.
        this.noteUntil = System.currentTimeMillis() + 3000;
        // Menggambar ulang panel agar pesan langsung terlihat.
        repaint();
    }

    /** Menjalankan animasi hanya saat Shop terlihat dan menutup konfirmasi saat disembunyikan. */
    // Menyesuaikan perilaku saat visibilitas panel berubah.
    @Override
    public void setVisible(boolean v) {
        // Meneruskan perubahan visibilitas ke komponen induk.
        super.setVisible(v);
        if (v) {
            // Menjalankan animasi saat panel mulai terlihat.
            tick.start();
            // Meminta fokus agar ESCAPE langsung berfungsi.
            requestFocusInWindow();
        } else {
            // Menutup dialog konfirmasi saat panel disembunyikan.
            confirmOverlay.setVisible(false);
            // Menghentikan timer animasi agar tidak membuang tenaga.
            tick.stop();
        }
    }

    /** Berpindah tab dan menyegarkan kontrol yang bergantung pada tab. */
    private void switchTab(int nextTab) {
        // Menyimpan tab yang dipilih pemain.
        this.tab = nextTab;
        // Menyesuaikan kontrol yang bergantung pada tab.
        updateControls();
        // Menggambar ulang isi panel.
        repaint();
    }

    /** Menampilkan tombol "LEPAS SKIN" hanya saat relevan. */
    private void updateControls() {
        // Menampilkan tombol lepas skin hanya pada tab skin dan bila relevan.
        defaultSkinBtn.setVisible(tab == 0 && registered && data.destroyerSkin > 0);
    }

    /** Menentukan kartu mana yang diklik pemain: pakai ulang gratis jika sudah dimiliki, atau minta konfirmasi beli. */
    private void handleCardClick(int mx, int my) {
        // Mengabaikan klik di luar kolom kartu.
        if (mx < CARD_X0) return;
        // Menghitung indeks kolom dari posisi horizontal klik.
        int col = (mx - CARD_X0) / CARD_PITCH;
        // Menghitung posisi dalam kolom untuk memvalidasi batas kartu.
        int inCol = (mx - CARD_X0) % CARD_PITCH;
        // Mengabaikan klik yang jatuh di celah antarkartu.
        if (col < 0 || col >= COLS || inCol > CARD_W) return;

        if (tab == 0) {
            // Mengabaikan klik di luar tinggi kartu skin.
            if (my < SKIN_Y || my > SKIN_Y + SKIN_H) return;
            // Mengambil seluruh daftar skin Destroyer.
            DestroyerSkin[] skins = DestroyerSkin.values();
            // Mengabaikan kolom yang tidak memiliki skin.
            if (col >= skins.length) return;
            if (!registered) {
                // Memberi tahu pemain bahwa akun belum terdaftar.
                notifyFeedback("Username belum terdaftar. Klik PLAY sekali agar bisa berbelanja.", true);
                // Menghentikan proses pembelian pada akun tamu.
                return;
            }
            // Mengambil skin yang sesuai dengan kolom yang diklik.
            DestroyerSkin s = skins[col];
            if (data.ownedDestroyerSkins.contains(s.id)) {
                // Meneruskan permintaan pemakaian skin ke presenter.
                if (shopListener != null) shopListener.onBuyOrUseDestroyerSkin(username, s.id);
            } else if (achievement < s.price) {
                // Menampilkan kekurangan Achievement kepada pemain.
                notifyFeedback("Achievement tidak cukup! Butuh " + s.price + " (kurang " + (s.price - achievement) + ").", true);
            } else {
                // Membuka konfirmasi pembelian skin.
                askConfirm(ConfirmKind.SKIN, s.id, s.title, s.price);
            }
        } else if (tab == 1) {
            // Menyiapkan indeks baris hewan yang diklik.
            int row = -1;
            // Mendeteksi klik pada baris pertama kartu hewan.
            if (my >= ANIMAL_Y0 && my <= ANIMAL_Y0 + ANIMAL_H) row = 0;
            // Mendeteksi klik pada baris kedua kartu hewan.
            else if (my >= ANIMAL_Y0 + ANIMAL_H + ANIMAL_GAP && my <= ANIMAL_Y0 + 2 * ANIMAL_H + ANIMAL_GAP) row = 1;
            // Mengabaikan klik di luar kedua baris hewan.
            if (row < 0) return;
            // Mengubah baris dan kolom menjadi indeks hewan.
            int idx = row * COLS + col;
            // Mengambil seluruh daftar hewan yang dijual.
            ShopAnimal[] animals = ShopAnimal.values();
            // Mengabaikan indeks hewan yang tidak valid.
            if (idx < 0 || idx >= animals.length) return;
            if (!registered) {
                // Memberi tahu bahwa akun harus terdaftar lebih dahulu.
                notifyFeedback("Username belum terdaftar. Klik PLAY sekali agar bisa berbelanja.", true);
                // Menghentikan pembelian pada akun tamu.
                return;
            }
            // Mengambil hewan yang sesuai dengan kartu.
            ShopAnimal a = animals[idx];
            if (data.ownedAnimals.contains(a.id)) {
                // Meneruskan permintaan toggle hewan ke presenter.
                if (shopListener != null) shopListener.onBuyOrToggleAnimal(username, a.id);
            } else if (achievement < a.price) {
                // Menampilkan selisih poin yang masih kurang.
                notifyFeedback("Achievement tidak cukup! Butuh " + a.price + " (kurang " + (a.price - achievement) + ").", true);
            } else {
                // Membuka konfirmasi pembelian hewan.
                askConfirm(ConfirmKind.ANIMAL, a.id, a.title, a.price);
            }
        } else {
            // Mengabaikan klik di luar tinggi kartu buff.
            if (my < SKIN_Y || my > SKIN_Y + SKIN_H) return;
            // Mengambil seluruh daftar buff sesi.
            ShopBuff[] buffs = ShopBuff.values();
            // Mengabaikan kolom yang tidak memiliki buff.
            if (col >= buffs.length) return;
            if (!registered) {
                // Memberi tahu bahwa akun belum terdaftar.
                notifyFeedback("Username belum terdaftar. Klik PLAY sekali agar bisa berbelanja.", true);
                // Menghentikan pembelian buff pada akun tamu.
                return;
            }
            // Mengambil buff yang sesuai dengan kolom.
            ShopBuff b = buffs[col];
            if (achievement < b.price) {
                // Menampilkan kekurangan poin Achievement.
                notifyFeedback("Achievement tidak cukup! Butuh " + b.price + " (kurang " + (b.price - achievement) + ").", true);
            } else {
                // Membuka konfirmasi pembelian buff.
                askConfirm(ConfirmKind.BUFF, b.id, "Buff " + b.title, b.price);
            }
        }
    }

    /** Membuka dialog konfirmasi sebelum memotong poin Achievement pemain. */
    private void askConfirm(ConfirmKind kind, int itemId, String title, int price) {
        // Menyimpan jenis item yang akan dikonfirmasi.
        this.confirmKind = kind;
        // Menyimpan ID item yang akan dibeli.
        this.confirmItemId = itemId;
        // Menyimpan judul item untuk ditampilkan.
        this.confirmTitle = title;
        // Menyimpan harga yang akan dipotong.
        this.confirmPrice = price;
        // Menampilkan overlay konfirmasi.
        confirmOverlay.setVisible(true);
        // Memberi fokus pada overlay agar tombol dapat digunakan.
        confirmOverlay.requestFocusInWindow();
    }

    /** Menggambar header, tab aktif, kartu item, catatan transaksi, dan tombol tutup. */
    // Menggambar seluruh isi panel toko.
    @Override
    protected void paintComponent(Graphics g0) {
        // Mengubah konteks grafis menjadi Graphics2D.
        Graphics2D g = (Graphics2D) g0;
        // Menonaktifkan antialiasing agar tepi pixel tetap tajam.
        PixelUI.crisp(g);
        // Menghitung waktu berjalan untuk fase animasi.
        float t = (System.nanoTime() - startTime) / 1e9f;

        // Latar utama Shop
        // Menggambar latar panel toko.
        PixelUI.panel(g, 0, 0, WIDTH, HEIGHT, new Color(0x1a2e22));

        // Header judul & saldo Achievement
        // Mengatur font judul toko.
        g.setFont(PixelUI.font(22));
        // Menulis judul toko di bagian atas.
        PixelUI.text(g, "SHOP ECO WARRIOR", 22, 32, PixelUI.GOLD);
        // Mengatur font teks saldo.
        g.setFont(PixelUI.font(13));
        // Menyusun teks saldo sesuai status pendaftaran.
        String bal = registered
                // Menampilkan nama pemain dan saldo Achievement bila terdaftar.
                ? username + "  |  Saldo Achievement: " + achievement + " poin"
                // Menampilkan ajakan mendaftar bagi pemain tamu.
                : username + " (belum terdaftar)  |  Mainkan 1x untuk mengumpulkan poin";
        // Menulis teks saldo dengan warna berbeda untuk akun tamu.
        PixelUI.text(g, bal, 22, 60, registered ? PixelUI.CYAN : new Color(0xffb36a));

        // Sub-keterangan tab
        // Mengatur font keterangan tab.
        g.setFont(PixelUI.font(11));
        // Memilih keterangan sesuai tab yang aktif.
        String sub = tab == 0
                // Menjelaskan cara kerja skin Destroyer.
                ? "5 Skin Destroyer: beli sekali, skin aktif dipakai Destroyer di game."
                // Memeriksa apakah tab hewan sedang dipilih.
                : tab == 1
                // Menjelaskan cara kerja hewan baru.
                ? "10 Hewan Baru: beli sekali, hewan AKTIF ikut muncul di hutan."
                // Menjelaskan cara kerja buff sesi.
                : "5 Buff Sesi: stok bisa ditumpuk, otomatis aktif 1 stok saat mulai main.";
        // Menulis keterangan tab di bawah header.
        PixelUI.text(g, sub, 22, 80, new Color(0xb9d8b0));

        // Menggambar kartu skin saat tab skin aktif.
        if (tab == 0) paintDestroyerSkins(g, t);
        // Menggambar kartu hewan saat tab hewan aktif.
        else if (tab == 1) paintShopAnimals(g, t);
        // Menggambar kartu buff saat tab buff aktif.
        else paintShopBuffs(g, t);

        // Catatan footer di kiri tombol TUTUP
        // Mengatur font pesan footer.
        g.setFont(PixelUI.font(12));
        // Memilih pesan berdasarkan masa tampil dan tab aktif.
        String msg = System.currentTimeMillis() < noteUntil
                // Menampilkan pesan umpan balik yang masih berlaku.
                ? note
                // Memeriksa apakah tab buff sedang dipilih.
                : tab == 2
                // Menjelaskan bahwa stok buff aktif pada sesi berikutnya.
                ? "Klik kartu buff untuk membeli dengan Achievement (stok aktif di sesi berikutnya)."
                // Menjelaskan aksi umum pada kartu item.
                : "Klik kartu untuk membeli dengan Achievement, memasang skin, atau aktif/nonaktif hewan.";
        // Memilih warna pesan sesuai jenisnya.
        Color msgCol = System.currentTimeMillis() < noteUntil
                // Memilih warna merah atau hijau sesuai jenis pesan.
                ? (noteError ? new Color(0xff7a66) : PixelUI.GREEN)
                // Memakai warna hijau redup saat tidak ada pesan.
                : new Color(0x9fc4a0);
        // Menyesuaikan ukuran font agar pesan muat di area footer.
        g.setFont(fit(g, msg, 12, 680));
        // Menulis pesan footer di bagian bawah panel.
        PixelUI.text(g, msg, 22, 470, msgCol);
    }

    /** Menggambar 5 kartu skin Destroyer beserta pratinjau animasi pixel art masing-masing skin. */
    private void paintDestroyerSkins(Graphics2D g, float t) {
        // Mengambil daftar skin yang tersedia.
        DestroyerSkin[] skins = DestroyerSkin.values();
        for (int i = 0; i < skins.length; i++) {
            // Mengambil data skin pada indeks saat ini.
            DestroyerSkin s = skins[i];
            // Menghitung posisi kartu dan titik tengahnya.
            int cx = CARD_X0 + i * CARD_PITCH, cy = SKIN_Y, mid = cx + CARD_W / 2;
            // Menandai skin yang sudah dimiliki pemain.
            boolean owned = registered && data.ownedDestroyerSkins.contains(s.id);
            // Menandai skin yang sedang dipakai.
            boolean equipped = owned && data.destroyerSkin == s.id;
            // Menentukan apakah skin masih bisa dibeli.
            boolean canBuy = registered && !owned && achievement >= s.price;

            // Memilih warna latar kartu sesuai status skin.
            Color cardBg = equipped ? new Color(0x5a4a1a) : owned ? PixelUI.PANEL : new Color(0x222a25);
            // Menggambar panel kartu skin.
            PixelUI.panel(g, cx, cy, CARD_W, SKIN_H, cardBg);
            if (equipped) {
                // Memakai warna emas untuk penanda skin aktif.
                g.setColor(PixelUI.GOLD);
                // Menggambar bingkai luar kartu skin aktif.
                g.drawRect(cx + 1, cy + 1, CARD_W - 3, SKIN_H - 3);
                // Menggambar bingkai dalam kartu skin aktif.
                g.drawRect(cx + 2, cy + 2, CARD_W - 5, SKIN_H - 5);
            }

            // Kotak pratinjau Destroyer (dibatasi clip agar sprite tidak keluar kotak kartu)
            // Mewarnai dasar kotak pratinjau skin.
            g.setColor(new Color(0x28362c));
            // Mengisi kotak pratinjau dengan warna hijau gelap.
            g.fillRect(cx + 10, cy + 12, CARD_W - 20, 148);
            // Menyimpan area klip lama sebelum pratinjau digambar.
            Shape oldClip = g.getClip();
            // Membatasi gambar agar tidak keluar dari kotak pratinjau.
            g.setClip(cx + 10, cy + 12, CARD_W - 20, 148);
            // Menyimpan transformasi grafis sebelumnya.
            AffineTransform old = g.getTransform();
            // Memindahkan titik asal gambar ke tengah bawah pratinjau.
            g.translate(mid, cy + 134);
            // Memperbesar sprite agar terlihat jelas.
            g.scale(2.0, 2.0);
            // Menggambar Destroyer dengan animasi berjalan.
            Sprites.destroyer(new Pix(g).at(0, 0, false), (int) (t * 5), true, false, false, t, s.id);
            // Mengembalikan transformasi grafis semula.
            g.setTransform(old);
            // Mengembalikan area klip semula.
            g.setClip(oldClip);

            // Menyesuaikan font judul skin dengan lebar kartu.
            g.setFont(fit(g, s.title, 13, CARD_W - 14));
            // Menulis judul skin di tengah kartu.
            PixelUI.textCenter(g, s.title, mid, cy + 184, owned ? PixelUI.TEXT : new Color(0xc2ccc5));

            // Menyesuaikan font deskripsi skin.
            g.setFont(fit(g, s.description, 10, CARD_W - 14));
            // Menulis deskripsi singkat skin.
            PixelUI.textCenter(g, s.description, mid, cy + 204, new Color(0xb9d8b0));

            // Mengatur font teks harga.
            g.setFont(PixelUI.font(12));
            // Menyusun teks harga atau status kepemilikan.
            String priceText = owned ? "SUDAH DIBELI" : s.price + " Ach";
            // Memilih warna harga sesuai kemampuan membeli.
            Color priceCol = owned ? PixelUI.GREEN : canBuy ? PixelUI.GOLD : new Color(0xff8a7a);
            // Menulis harga di bawah deskripsi.
            PixelUI.textCenter(g, priceText, mid, cy + 236, priceCol);

            // Lencana aksi
            // Menentukan label aksi sesuai status skin.
            String action = equipped ? "DIPAKAI" : owned ? "KLIK: PAKAI" : canBuy ? "KLIK: BELI" : "TERKUNCI";
            // Memilih warna latar lencana aksi.
            Color badgeBg = equipped ? new Color(0x8a6a18) : owned ? new Color(0x2d6b38) : canBuy ? new Color(0x2b6e7d) : new Color(0x4a2929);
            // Memilih warna teks lencana aksi.
            Color badgeText = equipped ? PixelUI.GOLD : owned ? PixelUI.TEXT : canBuy ? PixelUI.TEXT : new Color(0xff9a8a);
            // Menggambar panel lencana aksi.
            PixelUI.panel(g, cx + 14, cy + 266, CARD_W - 28, 34, badgeBg);
            // Mengatur font lencana aksi.
            g.setFont(PixelUI.font(12));
            // Menulis label aksi di tengah lencana.
            PixelUI.textCenter(g, action, mid, cy + 288, badgeText);
        }
    }

    /** Menggambar 10 kartu hewan baru dalam 2 baris beserta status AKTIF/NONAKTIF di hutan. */
    private void paintShopAnimals(Graphics2D g, float t) {
        // Mengambil daftar hewan yang dijual.
        ShopAnimal[] animals = ShopAnimal.values();
        for (int i = 0; i < animals.length; i++) {
            // Mengambil data hewan pada indeks saat ini.
            ShopAnimal a = animals[i];
            // Menghitung kolom kartu hewan.
            int col = i % COLS;
            // Menghitung baris kartu hewan.
            int row = i / COLS;
            // Menentukan posisi horizontal kartu.
            int cx = CARD_X0 + col * CARD_PITCH;
            // Menentukan posisi vertikal kartu.
            int cy = ANIMAL_Y0 + row * (ANIMAL_H + ANIMAL_GAP);
            // Menghitung titik tengah kartu.
            int mid = cx + CARD_W / 2;

            // Menandai hewan yang sudah dimiliki.
            boolean owned = registered && data.ownedAnimals.contains(a.id);
            // Menandai hewan yang sedang aktif di hutan.
            boolean active = owned && data.activeAnimals.contains(a.id);
            // Menentukan apakah hewan masih bisa dibeli.
            boolean canBuy = registered && !owned && achievement >= a.price;

            // Memilih warna latar kartu sesuai status hewan.
            Color cardBg = active ? new Color(0x264d36) : owned ? PixelUI.PANEL : new Color(0x222a25);
            // Menggambar panel kartu hewan.
            PixelUI.panel(g, cx, cy, CARD_W, ANIMAL_H, cardBg);
            if (active) {
                // Memakai warna hijau untuk penanda hewan aktif.
                g.setColor(PixelUI.GREEN);
                // Menggambar bingkai kartu hewan aktif.
                g.drawRect(cx + 1, cy + 1, CARD_W - 3, ANIMAL_H - 3);
            }

            // Kotak pratinjau hewan (skala pas & clip agar tidak melebihi batas kartu)
            // Mewarnai dasar kotak pratinjau hewan.
            g.setColor(new Color(0x2f5a3a));
            // Mengisi kotak pratinjau hewan.
            g.fillRect(cx + 10, cy + 8, CARD_W - 20, 68);
            // Menyimpan area klip lama.
            Shape oldClip = g.getClip();
            // Membatasi sprite agar tetap di dalam kotak.
            g.setClip(cx + 10, cy + 8, CARD_W - 20, 68);
            // Menyimpan transformasi sebelum sprite hewan digambar.
            AffineTransform old = g.getTransform();
            // Menentukan posisi horizontal sprite terbang atau darat.
            int previewX = a.animalType.flying ? mid + 4 : mid;
            // Menentukan posisi vertikal sprite sesuai jenisnya.
            int previewY = a.animalType.flying ? cy + 75 : cy + 70;
            // Memindahkan titik asal ke posisi pratinjau.
            g.translate(previewX, previewY);
            // Menggambar hewan dengan animasi berjalan.
            Sprites.animal(new Pix(g).at(0, 0, false), a.animalType, (int) (t * 5), true, t);
            // Mengembalikan transformasi setelah sprite hewan.
            g.setTransform(old);
            // Mengembalikan area klip setelah pratinjau hewan.
            g.setClip(oldClip);

            // Menyesuaikan font judul hewan.
            g.setFont(fit(g, a.title, 12, CARD_W - 12));
            // Menulis nama hewan di tengah kartu.
            PixelUI.textCenter(g, a.title, mid, cy + 92, owned ? PixelUI.TEXT : new Color(0xc2ccc5));

            // Mengatur font teks harga hewan.
            g.setFont(PixelUI.font(11));
            // Menyusun label harga atau status kepemilikan hewan.
            String priceText = owned ? "DIMILIKI" : "Harga: " + a.price + " Ach";
            // Memilih warna harga sesuai saldo pemain.
            Color priceCol = owned ? PixelUI.GREEN : canBuy ? PixelUI.GOLD : new Color(0xff8a7a);
            // Menulis harga hewan pada kartu.
            PixelUI.textCenter(g, priceText, mid, cy + 110, priceCol);

            // Menentukan label aksi untuk hewan.
            String action = active ? "AKTIF (OFF)" : owned ? "NONAKTIF (ON)" : canBuy ? "BELI " + a.price : "TERKUNCI";
            // Memilih warna latar lencana hewan.
            Color badgeBg = active ? new Color(0x2d6b38) : owned ? new Color(0x3a4a52) : canBuy ? new Color(0x2b6e7d) : new Color(0x4a2929);
            // Memilih warna teks lencana hewan.
            Color badgeText = active ? PixelUI.TEXT : owned ? new Color(0xcbd5dc) : canBuy ? PixelUI.TEXT : new Color(0xff9a8a);
            // Menggambar panel lencana hewan.
            PixelUI.panel(g, cx + 12, cy + 122, CARD_W - 24, 28, badgeBg);
            // Mengatur font lencana hewan.
            g.setFont(PixelUI.font(11));
            // Menulis label aksi hewan.
            PixelUI.textCenter(g, action, mid, cy + 141, badgeText);
        }
    }

    /** Menggambar 5 kartu buff sesi beserta jumlah stok yang masih siap dipakai di sesi berikutnya. */
    private void paintShopBuffs(Graphics2D g, float t) {
        // Mengambil daftar buff sesi.
        ShopBuff[] buffs = ShopBuff.values();
        for (int i = 0; i < buffs.length; i++) {
            // Mengambil data buff pada indeks saat ini.
            ShopBuff b = buffs[i];
            // Menghitung letak kartu buff beserta titik tengahnya.
            int cx = CARD_X0 + i * CARD_PITCH, cy = SKIN_Y, mid = cx + CARD_W / 2;
            // Membaca jumlah stok buff yang dimiliki.
            int stock = registered ? data.buffCount(b.id) : 0;
            // Menandai apakah pemain masih memiliki stok.
            boolean hasStock = stock > 0;
            // Menentukan apakah buff masih bisa dibeli.
            boolean canBuy = registered && achievement >= b.price;

            // Memilih warna latar kartu sesuai stok.
            Color cardBg = hasStock ? new Color(0x1f4752) : new Color(0x222a25);
            // Menggambar panel kartu buff.
            PixelUI.panel(g, cx, cy, CARD_W, SKIN_H, cardBg);
            if (hasStock) {
                // Memakai warna cyan untuk penanda stok.
                g.setColor(PixelUI.CYAN);
                // Menggambar bingkai kartu yang memiliki stok.
                g.drawRect(cx + 1, cy + 1, CARD_W - 3, SKIN_H - 3);
            }

            // Kotak pratinjau ikon pixel art buff
            // Mewarnai dasar kotak pratinjau buff.
            g.setColor(new Color(0x182c36));
            // Mengisi kotak pratinjau buff.
            g.fillRect(cx + 10, cy + 12, CARD_W - 20, 148);
            // Menggambar ikon buff dengan animasi mengambang.
            drawBuffIcon(g, b, mid, cy + 86, t);

            // Lencana stok di kanan atas kotak pratinjau bila memiliki stok
            if (hasStock) {
                // Menggambar panel kecil untuk lencana stok.
                PixelUI.panel(g, cx + 14, cy + 16, 72, 22, new Color(0x265e40));
                // Mengatur font lencana stok.
                g.setFont(PixelUI.font(10));
                // Menulis jumlah stok di lencana.
                PixelUI.textCenter(g, "STOK: " + stock, cx + 50, cy + 31, PixelUI.GOLD);
            }

            // Menyesuaikan font judul buff.
            g.setFont(fit(g, b.title, 13, CARD_W - 14));
            // Menulis judul buff di tengah kartu.
            PixelUI.textCenter(g, b.title, mid, cy + 184, hasStock ? PixelUI.GOLD : PixelUI.TEXT);

            // Memilih keterangan untuk tab hewan.
            g.setFont(fit(g, b.shortEffect, 11, CARD_W - 14));
            // Menulis efek singkat buff.
            PixelUI.textCenter(g, b.shortEffect, mid, cy + 204, PixelUI.CYAN);

            // Menyesuaikan font deskripsi buff.
            g.setFont(fit(g, b.description, 10, CARD_W - 14));
            // Menulis deskripsi lengkap buff.
            PixelUI.textCenter(g, b.description, mid, cy + 222, new Color(0xb9d8b0));

            // Mengatur font harga buff.
            g.setFont(PixelUI.font(12));
            // Menyusun teks harga buff.
            String priceText = b.price + " Ach";
            // Memilih warna harga sesuai saldo.
            Color priceCol = canBuy ? PixelUI.GOLD : new Color(0xff8a7a);
            // Menulis harga buff pada kartu.
            PixelUI.textCenter(g, priceText, mid, cy + 248, priceCol);

            // Menentukan label aksi pembelian buff.
            String action = canBuy ? (hasStock ? "BELI LAGI" : "KLIK: BELI") : "TERKUNCI";
            // Memilih warna latar lencana buff.
            Color badgeBg = canBuy ? new Color(0x2b6e7d) : new Color(0x4a2929);
            // Memilih warna teks lencana buff.
            Color badgeText = canBuy ? PixelUI.TEXT : new Color(0xff9a8a);
            // Menggambar panel lencana buff.
            PixelUI.panel(g, cx + 14, cy + 266, CARD_W - 28, 34, badgeBg);
            // Mengatur font lencana buff.
            g.setFont(PixelUI.font(12));
            // Menulis label aksi buff.
            PixelUI.textCenter(g, action, mid, cy + 288, badgeText);
        }
    }

    /** Menggambar ikon pixel art untuk masing-masing buff di kartu Shop. */
    private static void drawBuffIcon(Graphics2D g, ShopBuff b, int cx, int cy, float t) {
        // Menghitung gerakan naik-turun ikon buff.
        int bob = (int) Math.round(Math.sin(t * 3.5f + b.id) * 3);
        // Menentukan posisi vertikal ikon setelah animasi.
        int oy = cy + bob;
        int ps = 4; // ukuran satu sel pixel art
        // Menyiapkan array pola piksel untuk ikon.
        String[] pat;
        // Menyiapkan warna utama dan warna aksen.
        Color primary, accent;
        switch (b) {
            case HP_BOOST: // Perisai + hati merah/emas
                pat = new String[]{
                        // Menggambar lengkungan atas perisai.
                        ".########.",
                        // Mengisi badan atas perisai.
                        "##########",
                        // Menambahkan dua hati merah di sisi perisai.
                        "#RR####RR#",
                        // Membentuk bagian tengah kedua hati.
                        "RRRR##RRRR",
                        // Menyatukan kedua hati di dalam perisai.
                        "RRRRRRRRRR",
                        // Meruncingkan bagian bawah hati.
                        ".RRRRRRRR.",
                        // Menutup ujung hati dengan warna aksen.
                        "..RRRRRR..",
                        // Menyempitkan perisai menuju ujung bawah.
                        "...####...",
                        // Menutup perisai dengan satu titik bawah.
                        "....##...."
                };
                // Memakai hijau sebagai warna dasar perisai.
                primary = new Color(0x3f9a4a);
                // Memakai merah muda untuk kedua hati.
                accent = new Color(0xff5b6b);
                // Mengakhiri pola perisai.
                break;
            case WATER_POWER: // Tetesan air besar berkilau
                pat = new String[]{
                        // Menggambar ujung atas tetesan air.
                        "....##....",
                        // Melebarkan badan atas tetesan.
                        "...####...",
                        // Membentuk bagian tengah tetesan.
                        "..######..",
                        // Menambahkan kilau terang di sisi kiri.
                        ".##LL####.",
                        // Meneruskan kilau hingga tengah tetesan.
                        "###LL#####",
                        // Mengisi badan bawah tetesan.
                        "##########",
                        // Mempertebal dasar tetesan air.
                        "##########",
                        // Mulai membulatkan dasar tetesan.
                        ".########.",
                        // Menutup dasar tetesan dengan lengkungan.
                        "..######.."
                };
                // Memakai biru cerah sebagai warna air.
                primary = new Color(0x38b6ff);
                // Memakai putih kebiruan untuk kilau.
                accent = new Color(0xd6f4ff);
                // Mengakhiri pola tetesan air.
                break;
            case EXTRA_RESERVE: // Topi pasukan + lambang '+' emas
                pat = new String[]{
                        // Menggambar bagian atas topi pasukan.
                        "...####...",
                        // Melebarkan mahkota topi.
                        "..######..",
                        // Membentuk pinggiran topi.
                        ".########.",
                        // Mengisi dasar topi secara penuh.
                        "##########",
                        // Menambahkan batang vertikal lambang tambah.
                        "....GG....",
                        // Membentuk garis horizontal lambang tambah.
                        "..GGGGGG..",
                        // Menutup batang bawah lambang tambah.
                        "....GG....",
                        // Menggambar tali topi di sisi kiri dan kanan.
                        "..##..##..",
                        // Melanjutkan tali topi hingga bawah.
                        "..##..##.."
                };
                // Memakai hijau sebagai warna topi.
                primary = new Color(0x52a648);
                // Memakai putih kebiruan untuk lambang tambah.
                accent = new Color(0xd6f4ff);
                // Mengakhiri pola topi pasukan.
                break;
            case SPEED_BOOST: // Petir kecepatan gerak
                pat = new String[]{
                        // Menggambar ujung atas petir.
                        "....#####.",
                        // Menurunkan sayap kiri petir.
                        "...#####..",
                        // Membentuk bagian tengah petir.
                        "..#####...",
                        // Melebarkan sambaran petir.
                        ".#######..",
                        // Mengisi bagian tengah petir.
                        "#########.",
                        // Memulai ujung bawah petir.
                        "...#####..",
                        // Meruncingkan sambaran ke kiri.
                        "..####....",
                        // Menyempitkan ujung petir.
                        ".###......",
                        // Menutup petir dengan titik tajam.
                        "##........"
                };
                // Memakai kuning cerah untuk petir.
                primary = new Color(0xffc933);
                // Memakai kuning muda sebagai kilau.
                accent = new Color(0xfff59d);
                // Mengakhiri pola petir.
                break;
            default: // Pelindung Hutan: pohon dalam aura perisai cyan/hijau
                pat = new String[]{
                        // Menggambar puncak pohon pelindung.
                        "...####...",
                        // Melebarkan tajuk pohon.
                        "..######..",
                        // Menambahkan kilau pada tajuk pohon.
                        ".###LL###.",
                        // Mengisi tajuk pohon secara penuh.
                        "##########",
                        // Mulai meruncingkan tajuk.
                        ".########.",
                        // Menggambar batang pohon.
                        "...TTTT...",
                        // Melanjutkan batang pohon ke bawah.
                        "...TTTT...",
                        // Menggambar aura perisai di bawah pohon.
                        ".CCCCCCCC.",
                        // Menutup aura perisai dengan lengkungan.
                        "..CCCCCC.."
                };
                // Memakai hijau untuk dedaunan pohon.
                primary = new Color(0x4ecb5c);
                // Memakai cyan untuk aura pelindung.
                accent = new Color(0x7be0ff);
                // Mengakhiri pola pelindung hutan.
                break;
        }
        // Menghitung jumlah baris pola.
        int rows = pat.length;
        // Menghitung jumlah kolom pola.
        int cols = pat[0].length();
        // Menghitung posisi horizontal awal ikon.
        int x0 = cx - (cols * ps) / 2;
        // Menghitung posisi vertikal awal ikon.
        int y0 = oy - (rows * ps) / 2;
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                // Membaca karakter pola pada posisi saat ini.
                char ch = pat[r].charAt(c);
                // Melewati sel kosong yang tidak perlu digambar.
                if (ch == '.') continue;
                // Menyiapkan warna untuk sel yang akan digambar.
                Color col;
                // Memakai warna aksen untuk karakter tertentu.
                if (ch == 'R' || ch == 'L' || ch == 'C') col = accent;
                // Memakai emas untuk lambang tambah.
                else if (ch == 'G') col = new Color(0xffe14d);
                // Memakai cokelat untuk batang pohon.
                else if (ch == 'T') col = new Color(0x8b5a2b);
                // Memakai warna utama untuk sel lainnya.
                else col = primary;
                // Menerapkan warna sel.
                g.setColor(col);
                // Menggambar satu sel piksel pada kanvas.
                g.fillRect(x0 + c * ps, y0 + r * ps, ps, ps);
            }
        }
    }

    /** Memilih huruf terbesar yang masih muat dalam lebar tertentu. */
    private static Font fit(Graphics2D g, String text, int startSize, int maxWidth) {
        for (int size = startSize; size > 7; size--) {
            // Membuat kandidat font pada ukuran saat ini.
            Font candidate = PixelUI.font(size);
            // Memakai font jika lebar teks masih muat.
            if (g.getFontMetrics(candidate).stringWidth(text) <= maxWidth) return candidate;
        }
        // Memakai ukuran terkecil bila tidak ada yang muat.
        return PixelUI.font(7);
    }

    /** Modal konfirmasi pixel art sebelum membeli item di Shop (skin Destroyer, hewan baru, atau buff). */
    private final class ConfirmOverlay extends JPanel {
        /** Menyiapkan tombol YA, BELI / BATAL dan menahan klik agar tidak menembus kartu. */
        ConfirmOverlay() {
            // Menonaktifkan layout manager overlay.
            setLayout(null);
            // Membuat latar overlay transparan.
            setOpaque(false);
            // Mengizinkan overlay menerima fokus.
            setFocusable(true);

            // Membuat tombol konfirmasi pembelian.
            PixelUI.PixelButton yesBtn = new PixelUI.PixelButton("YA, BELI", new Color(0x3f9a4a));
            // Mengatur font tombol konfirmasi.
            yesBtn.setFont(PixelUI.font(13));
            // Menempatkan tombol konfirmasi di dalam dialog.
            yesBtn.setBounds(286, 294, 144, 42);
            yesBtn.addActionListener(e -> {
                // Menyembunyikan dialog setelah tombol ditekan.
                setVisible(false);
                // Berhenti bila listener transaksi belum terpasang.
                if (shopListener == null) return;
                // Membeli atau memakai skin sesuai jenis konfirmasi.
                if (confirmKind == ConfirmKind.SKIN) shopListener.onBuyOrUseDestroyerSkin(username, confirmItemId);
                // Membeli atau mengaktifkan hewan sesuai konfirmasi.
                else if (confirmKind == ConfirmKind.ANIMAL) shopListener.onBuyOrToggleAnimal(username, confirmItemId);
                // Membeli buff sesuai konfirmasi.
                else shopListener.onBuyBuff(username, confirmItemId);
            });
            // Menambahkan tombol konfirmasi ke overlay.
            add(yesBtn);

            // Membuat tombol batal.
            PixelUI.PixelButton noBtn = new PixelUI.PixelButton("BATAL", new Color(0xb23a2e));
            // Mengatur font tombol batal.
            noBtn.setFont(PixelUI.font(13));
            // Menempatkan tombol batal di samping tombol beli.
            noBtn.setBounds(450, 294, 144, 42);
            // Menutup dialog saat tombol batal ditekan.
            noBtn.addActionListener(e -> setVisible(false));
            // Menambahkan tombol batal ke overlay.
            add(noBtn);

            // Tahan seluruh klik mouse agar tidak tembus ke kartu Shop di belakang
            addMouseListener(new MouseAdapter() {});
        }

        /** Menggambar latar gelap, kotak dialog, dan rincian item yang akan dibeli. */
        // Menggambar latar dialog dan rincian item.
        @Override
        protected void paintComponent(Graphics g0) {
            // Menyiapkan konteks grafis untuk melukis dialog.
            Graphics2D g = (Graphics2D) g0;
            // Menonaktifkan antialiasing agar dialog tetap tajam.
            PixelUI.crisp(g);
            // Memakai warna hitam transparan untuk latar.
            g.setColor(new Color(0, 0, 0, 175));
            // Menutupi seluruh panel dengan lapisan gelap.
            g.fillRect(0, 0, ShopPanel.WIDTH, ShopPanel.HEIGHT);

            // Menentukan posisi dan ukuran kotak dialog.
            int bx = 200, by = 136, bw = 480, bh = 220;
            // Menggambar panel dialog konfirmasi.
            PixelUI.panel(g, bx, by, bw, bh, new Color(0x1b3324));
            // Memakai warna emas untuk bingkai dialog.
            g.setColor(PixelUI.GOLD);
            // Menggambar bingkai luar dialog.
            g.drawRect(bx + 1, by + 1, bw - 3, bh - 3);

            // Menentukan titik tengah dialog.
            int cx = ShopPanel.WIDTH / 2;
            // Mengatur font judul konfirmasi.
            g.setFont(PixelUI.font(16));
            // Menulis judul dialog konfirmasi.
            PixelUI.textCenter(g, "KONFIRMASI PEMBELIAN", cx, by + 32, PixelUI.GOLD);

            // Mengatur font pertanyaan konfirmasi.
            g.setFont(PixelUI.font(13));
            // Menulis pertanyaan konfirmasi.
            PixelUI.textCenter(g, "Apakah Anda yakin ingin membeli:", cx, by + 68, PixelUI.TEXT);

            // Menyesuaikan font rincian item agar muat.
            g.setFont(fit(g, confirmTitle + " (" + confirmPrice + " Achievement)?", 14, bw - 36));
            // Menulis nama item dan harganya.
            PixelUI.textCenter(g, confirmTitle + " (" + confirmPrice + " Achievement)?", cx, by + 96, PixelUI.CYAN);

            // Mengatur font keterangan sisa saldo.
            g.setFont(PixelUI.font(11));
            // Menghitung sisa Achievement setelah pembelian.
            int after = Math.max(0, achievement - confirmPrice);
            // Menulis perkiraan sisa saldo di dialog.
            PixelUI.textCenter(g, "Sisa Achievement setelah beli: " + after + " poin", cx, by + 124, new Color(0xb9d8b0));
        }
    }
}
