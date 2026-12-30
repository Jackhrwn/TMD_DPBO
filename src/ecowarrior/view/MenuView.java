// Menempatkan kelas tampilan menu pada paket view.
package ecowarrior.view;

// Mengimpor model pencapaian untuk papan peringkat.
import ecowarrior.model.Achievement;
// Mengimpor data dunia untuk ukuran layar dan posisi bunker.
import ecowarrior.model.GameWorld;
// Mengimpor data pemain untuk kebutuhan panel toko.
import ecowarrior.model.PlayerData;
// Mengimpor daftar rank untuk tangga peringkat.
import ecowarrior.model.Rank;
// Mengimpor definisi skin Eco Warrior.
import ecowarrior.model.Skin;

// Mengimpor komponen Swing yang membentuk antarmuka menu.
import javax.swing.*;
// Mengimpor event dokumen untuk memantau perubahan username.
import javax.swing.event.DocumentEvent;
// Mengimpor pendengar dokumen untuk kolom username.
import javax.swing.event.DocumentListener;
// Mengimpor renderer sel agar tampilan tabel seragam.
import javax.swing.table.DefaultTableCellRenderer;
// Mengimpor model tabel untuk papan achievement.
import javax.swing.table.DefaultTableModel;
// Mengimpor header tabel agar dapat ditata.
import javax.swing.table.JTableHeader;
// Mengimpor kelas grafis dan komponen AWT.
import java.awt.*;
// Mengimpor adapter mouse untuk menangani klik.
import java.awt.event.MouseAdapter;
// Mengimpor event mouse sebagai parameter interaksi.
import java.awt.event.MouseEvent;
// Mengimpor transformasi affine untuk animasi.
import java.awt.geom.AffineTransform;
// Mengimpor tipe daftar data achievement.
import java.util.List;

// Mengimpor konstanta skala piksel dari Pix.
import static ecowarrior.view.Pix.S;

/**
 * Menu awal: menampilkan tabel achievement (dengan scroll), input username, tangga rank,
 * panel Skin Eco Warrior, Shop (skin Destroyer, hewan baru, buff), serta Credit.
 * Semua overlay ditumpuk di panel yang sama dan disembunyikan sampai dipanggil presenter.
 */
public class MenuView extends JPanel implements IMenuView {
    /** Penerima aksi pengguna dari menu (play, quit, buka overlay, beli item, dan sebagainya). */
    // Menyimpan pendengar aksi menu yang dipasang presenter.
    private Listener listener;

    /** Model tabel papan achievement; sel tidak boleh diedit langsung. */
    private final DefaultTableModel model = new DefaultTableModel(new Object[]{"Username", "Achievement", "Destroyer", "Fire"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };

    /** Kolom input username pemain. */
    // Kolom input untuk menuliskan username pemain.
    private final JTextField nameField = new JTextField();

    /** Pesan status terakhir di bawah tabel. */
    // Menyimpan pesan status yang sedang ditampilkan.
    private String status = "";
    // Menandai apakah pesan status tergolong error.
    private boolean statusError;

    /** Pengatur volume suara 0..100. */
    // Penggeser volume suara dengan nilai awal tujuh puluh.
    private final JSlider volume = new JSlider(0, 100, 70);

    /** Timer untuk animasi latar menu. */
    // Timer yang memicu gambar ulang untuk animasi latar.
    private final Timer anim = new Timer(60, e -> repaint());
    // Waktu mulai animasi dalam satuan nanodetik.
    private long t0 = System.nanoTime();

    /** Data pemain yang sedang ditampilkan pada tangga rank dan pratinjau skin. */
    // Data pemain untuk pratinjau rank dan skin.
    private Achievement player;

    // Panel overlay pemilihan skin Eco Warrior.
    private final SkinPanel skinPanel = new SkinPanel();
    // Panel overlay yang menampilkan credit.
    private final CreditPanel creditPanel = new CreditPanel();
    // Panel overlay toko untuk skin, hewan, dan buff.
    private final ShopPanel shopPanel = new ShopPanel();

    /** Menyusun seluruh komponen UI menu utama (tabel achievement, input username, tombol, dan overlay). */
    public MenuView() {
        // Menghilangkan layout otomatis agar posisi komponen diatur manual.
        setLayout(null);
        // Menetapkan ukuran panel sesuai ukuran dunia permainan.
        setPreferredSize(new Dimension(GameWorld.W, GameWorld.H));

        // Membuat tabel yang menampilkan model achievement.
        JTable table = new JTable(model);
        // Mengatur tinggi setiap baris tabel.
        table.setRowHeight(26);
        // Memakai font piksel untuk isi tabel.
        table.setFont(PixelUI.font(14));
        // Menyembunyikan garis kisi tabel.
        table.setShowGrid(false);
        // Menghapus jarak antar sel tabel.
        table.setIntercellSpacing(new Dimension(0, 0));
        // Memberi latar hijau gelap pada tabel.
        table.setBackground(new Color(0x1b3324));
        // Mengatur warna teks isi tabel.
        table.setForeground(PixelUI.TEXT);
        // Menentukan warna latar baris yang dipilih.
        table.setSelectionBackground(new Color(0x3d6a45));
        // Menentukan warna teks baris yang dipilih.
        table.setSelectionForeground(PixelUI.GOLD);
        // Mencegah tabel menerima fokus keyboard.
        table.setFocusable(false);
        DefaultTableCellRenderer cell = new DefaultTableCellRenderer() {
            // Menimpa renderer sel agar tampilannya dapat diatur.
            @Override
            public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean foc, int r, int c) {
                // Meminta komponen dasar menyiapkan isi sel.
                super.getTableCellRendererComponent(t, v, sel, false, r, c);
                // Meratakan kolom username ke kiri dan kolom lain ke kanan.
                setHorizontalAlignment(c == 0 ? LEFT : RIGHT);
                // Memberi jarak tepi di dalam sel.
                setBorder(BorderFactory.createEmptyBorder(0, 12, 0, 12));
                // Mewarnai baris genap dan ganjil dengan nuansa berbeda.
                if (!sel) setBackground(r % 2 == 0 ? new Color(0x1b3324) : new Color(0x22402d));
                // Menyorot peringkat pertama pada kolom achievement.
                setForeground(r == 0 && c == 1 ? PixelUI.GOLD : PixelUI.TEXT);
                // Mengembalikan komponen renderer yang sudah diatur.
                return this;
            }
        };
        int[] widths = {260, 170, 160, 150};
        // Mematikan penyesuaian lebar otomatis agar kolom tetap.
        table.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        for (int i = 0; i < widths.length; i++) {
            // Memasang renderer khusus pada setiap kolom.
            table.getColumnModel().getColumn(i).setCellRenderer(cell);
            // Menetapkan lebar yang diinginkan untuk kolom.
            table.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
            // Menetapkan lebar minimum kolom.
            table.getColumnModel().getColumn(i).setMinWidth(widths[i]);
            // Menetapkan lebar maksimum kolom.
            table.getColumnModel().getColumn(i).setMaxWidth(widths[i]);
        }
        // Mengambil header tabel untuk pengaturan lanjutan.
        JTableHeader header = table.getTableHeader();
        // Mencegah pengguna mengubah urutan kolom.
        header.setReorderingAllowed(false);
        // Mencegah pengguna mengubah lebar kolom secara manual.
        header.setResizingAllowed(false);
        // Menetapkan tinggi header tabel.
        header.setPreferredSize(new Dimension(100, 30));
        header.setDefaultRenderer(new DefaultTableCellRenderer() {
            // Menimpa renderer header agar selaras dengan tema.
            @Override
            public Component getTableCellRendererComponent(JTable t, Object v, boolean s, boolean f, int r, int c) {
                // Menyiapkan komponen header tanpa status terpilih.
                super.getTableCellRendererComponent(t, v, false, false, r, c);
                // Memberi latar gelap pada header.
                setBackground(new Color(0x0f1f15));
                // Memakai warna emas untuk teks header.
                setForeground(PixelUI.GOLD);
                // Menyamakan font header dengan font piksel.
                setFont(PixelUI.font(14));
                // Meratakan judul kolom sesuai jenis datanya.
                setHorizontalAlignment(c == 0 ? LEFT : RIGHT);
                // Menambahkan padding kiri-kanan pada judul kolom.
                setBorder(BorderFactory.createEmptyBorder(0, 12, 0, 12));
                // Mengembalikan komponen header yang sudah diatur.
                return this;
            }
        });
        // Membungkus tabel dengan scroll vertikal yang selalu tampil.
        JScrollPane scroll = new JScrollPane(table, ScrollPaneConstants.VERTICAL_SCROLLBAR_ALWAYS, ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        // Menempatkan area scroll di atas panel menu.
        scroll.setBounds(112, 162, 776, 184);
        // Memberi bingkai tebal berwarna aksen.
        scroll.setBorder(BorderFactory.createLineBorder(PixelUI.BORDER, 4));
        // Menyamakan latar viewport dengan tabel.
        scroll.getViewport().setBackground(new Color(0x1b3324));
        // Menambahkan area scroll ke panel menu.
        add(scroll);

        // Menempatkan kolom username di bawah tabel.
        nameField.setBounds(232, 368, 330, 44);
        // Memakai font piksel besar pada input.
        nameField.setFont(PixelUI.font(20));
        // Memberi latar gelap pada kolom input.
        nameField.setBackground(new Color(0x0f1f15));
        // Mengatur warna teks yang diketik.
        nameField.setForeground(PixelUI.TEXT);
        // Mewarnai kursor input dengan emas.
        nameField.setCaretColor(PixelUI.GOLD);
        // Membuat bingkai luar tebal dengan padding dalam.
        nameField.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(PixelUI.BORDER, 3), BorderFactory.createEmptyBorder(0, 10, 0, 10)));
        // Menjalankan permainan saat Enter ditekan.
        nameField.addActionListener(e -> play());
        nameField.getDocument().addDocumentListener(new DocumentListener() {
            private void changed() { if (listener != null) listener.onUsernameChanged(nameField.getText()); }
            @Override public void insertUpdate(DocumentEvent e) { changed(); }
            @Override public void removeUpdate(DocumentEvent e) { changed(); }
            @Override public void changedUpdate(DocumentEvent e) { changed(); }
        });
        // Menambahkan kolom username ke panel menu.
        add(nameField);

        // Membuat tombol PLAY berwarna hijau.
        PixelUI.PixelButton playBtn = new PixelUI.PixelButton("PLAY", new Color(0x3f9a4a));
        // Menempatkan tombol PLAY di samping kolom input.
        playBtn.setBounds(580, 366, 150, 48);
        // Menghubungkan tombol PLAY dengan aksi mulai.
        playBtn.addActionListener(e -> play());
        // Menambahkan tombol PLAY ke panel menu.
        add(playBtn);
        // Membuat tombol QUIT berwarna merah.
        PixelUI.PixelButton quitBtn = new PixelUI.PixelButton("QUIT", new Color(0xb23a2e));
        // Menempatkan tombol QUIT di kanan tombol PLAY.
        quitBtn.setBounds(742, 366, 146, 48);
        quitBtn.addActionListener(e -> { if (listener != null) listener.onQuit(); });
        // Menambahkan tombol QUIT ke panel menu.
        add(quitBtn);

        // Menempatkan penggeser volume di bagian bawah menu.
        volume.setBounds(250, 598, 150, 30);
        // Membuat latar penggeser transparan.
        volume.setOpaque(false);
        // Mencegah penggeser mengambil fokus keyboard.
        volume.setFocusable(false);
        volume.addChangeListener(e -> { if (listener != null) listener.onVolume(volume.getValue()); });
        // Menambahkan penggeser volume ke panel menu.
        add(volume);

        // Membuat tombol SKIN berwarna ungu.
        PixelUI.PixelButton skinBtn = new PixelUI.PixelButton("SKIN", new Color(0x7a4fb0));
        // Menempatkan tombol SKIN di dekat penggeser volume.
        skinBtn.setBounds(440, 592, 140, 44);
        skinBtn.addActionListener(e -> { if (listener != null) listener.onOpenSkins(nameField.getText()); });
        // Menambahkan tombol SKIN ke panel menu.
        add(skinBtn);

        // Membuat tombol SHOP berwarna oranye.
        PixelUI.PixelButton shopBtn = new PixelUI.PixelButton("SHOP", new Color(0xc98a1e));
        // Memakai font lebih kecil pada tombol SHOP.
        shopBtn.setFont(PixelUI.font(14));
        // Menempatkan tombol SHOP di sudut kanan atas.
        shopBtn.setBounds(758, 14, 110, 40);
        shopBtn.addActionListener(e -> {
            // Menyembunyikan panel skin sebelum membuka toko.
            skinPanel.setVisible(false);
            // Menyembunyikan panel credit agar tidak bertumpuk.
            creditPanel.setVisible(false);
            // Meminta presenter membuka toko untuk username aktif.
            if (listener != null) listener.onOpenShop(nameField.getText());
        });
        // Menambahkan tombol SHOP ke panel menu.
        add(shopBtn);

        shopPanel.setShopListener(new ShopPanel.ShopListener() {
            @Override public void onBuyOrUseDestroyerSkin(String username, int skinId) {
                // Meneruskan pembelian atau pemakaian skin Destroyer.
                if (listener != null) listener.onBuyOrUseDestroyerSkin(username, skinId);
            }
            @Override public void onResetDestroyerSkin(String username) {
                // Meneruskan permintaan reset skin Destroyer.
                if (listener != null) listener.onResetDestroyerSkin(username);
            }
            @Override public void onBuyOrToggleAnimal(String username, int animalId) {
                // Meneruskan pembelian atau pengaktifan hewan.
                if (listener != null) listener.onBuyOrToggleAnimal(username, animalId);
            }
            @Override public void onBuyBuff(String username, int buffId) {
                // Meneruskan pembelian buff ke presenter.
                if (listener != null) listener.onBuyBuff(username, buffId);
            }
        });

        // Membuat tombol CREDIT berwarna biru kehijauan.
        PixelUI.PixelButton creditBtn = new PixelUI.PixelButton("CREDIT", new Color(0x2f7a8a));
        // Memakai font kecil agar tulisan muat.
        creditBtn.setFont(PixelUI.font(14));
        // Menempatkan tombol CREDIT di sudut kanan atas.
        creditBtn.setBounds(878, 14, 108, 40);
        creditBtn.addActionListener(e -> {
            // Menyembunyikan panel skin saat credit dibuka.
            skinPanel.setVisible(false);
            // Menyembunyikan panel toko saat credit dibuka.
            shopPanel.setVisible(false);
            // Menampilkan panel credit.
            creditPanel.setVisible(true);
        });
        // Menambahkan tombol CREDIT ke panel menu.
        add(creditBtn);
        // Memasang overlay toko dengan posisi dan ukuran tetap.
        addOverlay(shopPanel, 60, 75, 880, 500);
        // Memasang overlay credit di tengah menu.
        addOverlay(creditPanel, 100, 120, 800, 420);
        // Memasang overlay skin di tengah menu.
        addOverlay(skinPanel, 100, 120, 800, 420);
    }

    /** Memasang panel overlay di lapisan teratas dan mengembalikan fokus ke kolom username saat ditutup. */
    private void addOverlay(JComponent overlay, int x, int y, int w, int h) {
        // Menetapkan posisi dan ukuran overlay.
        overlay.setBounds(x, y, w, h);
        // Menyembunyikan overlay sampai diminta presenter.
        overlay.setVisible(false);
        overlay.addComponentListener(new java.awt.event.ComponentAdapter() {
            // Menanggapi saat overlay disembunyikan.
            @Override
            public void componentHidden(java.awt.event.ComponentEvent e) {
                SwingUtilities.invokeLater(() -> {
                    if (isShowing() && !creditPanel.isVisible() && !skinPanel.isVisible() && !shopPanel.isVisible()) {
                        // Mengembalikan fokus ke kolom username.
                        nameField.requestFocusInWindow();
                    }
                });
            }
        });
        // Menambahkan overlay pada lapisan paling atas.
        add(overlay, 0);
    }

    /** Memastikan Swing menggambar panel bertumpuk berurutan agar caret input tidak tembus overlay. */
    // Menimpa pemeriksaan optimasi gambar panel bertumpuk.
    @Override
    public boolean isOptimizedDrawingEnabled() {
        // Menonaktifkan optimasi agar overlay digambar berurutan.
        return false;
    }

    /** Meneruskan aksi Play saat tombol ditekan atau Enter ditekan di kolom username. */
    private void play() {
        // Mengabaikan aksi play bila overlay masih terbuka.
        if (skinPanel.isVisible() || creditPanel.isVisible() || shopPanel.isVisible()) return;
        // Meneruskan username ke presenter untuk mulai bermain.
        if (listener != null) listener.onPlay(nameField.getText());
    }

    @Override public void setListener(Listener l) { listener = l; }

    /** Mengisi ulang tabel papan achievement (4 kolom TMD) lalu menyegarkan info pemain terpilih. */
    // Menimpa kontrak view untuk menampilkan achievement.
    @Override
    public void showAchievements(List<Achievement> rows) {
        // Mengosongkan tabel sebelum diisi data terbaru.
        model.setRowCount(0);
        if (rows.isEmpty()) model.addRow(new Object[]{"(belum ada data - jadilah yang pertama!)", "-", "-", "-"});
        // Menelusuri setiap baris achievement yang diterima.
        for (Achievement a : rows)
            model.addRow(new Object[]{a.username, a.achievement, a.destroyer, a.fire});
        // Meminta presenter memperbarui info pemain aktif.
        if (listener != null) listener.onUsernameChanged(nameField.getText());
    }

    /** Menampilkan pesan status atau peringatan validasi di menu utama. */
    // Menimpa kontrak view untuk menampilkan status.
    @Override
    public void showStatus(String message, boolean error) {
        // Menyimpan pesan agar dapat digambar ulang.
        status = message;
        // Mencatat jenis pesan untuk pemilihan warna.
        statusError = error;
        // Meminta panel menggambar ulang pesan status.
        repaint();
    }

    @Override public void setVolume(int v) { volume.setValue(v); }

    /** Memperbarui data pemain yang sedang diketik untuk preview rank dan skin Eco Warrior. */
    // Menimpa kontrak view untuk memperbarui info pemain.
    @Override
    public void showPlayerInfo(Achievement p) {
        // Menyimpan data pemain terbaru.
        player = p;
        // Menggambar ulang tangga rank dan pratinjau skin.
        repaint();
    }

    /** Membuka panel pemilihan skin Eco Warrior dan menutup overlay lain. */
    // Menimpa kontrak view untuk membuka panel skin.
    @Override
    public void showSkins(String username, int achievement, int selectedSkin, boolean registered) {
        // Menutup panel credit agar tidak menutupi skin.
        creditPanel.setVisible(false);
        // Menutup panel toko sebelum skin ditampilkan.
        shopPanel.setVisible(false);
        // Membuka panel skin dengan data pemain terkini.
        skinPanel.open(username, achievement, selectedSkin, registered);
    }

    /** Membuka panel Shop (skin Destroyer, hewan baru, dan buff) sambil menutup overlay lain. */
    // Menimpa kontrak view untuk membuka panel toko.
    @Override
    public void showShop(String username, int achievement, PlayerData data, boolean registered) {
        // Menutup panel credit saat toko dibuka.
        creditPanel.setVisible(false);
        // Menutup panel skin saat toko dibuka.
        skinPanel.setVisible(false);
        // Membuka toko dengan data pemain dan status daftar.
        shopPanel.open(username, achievement, data, registered);
    }

    // Menimpa kontrak view untuk umpan balik toko.
    @Override
    public void showShopFeedback(String message, boolean error) {
        // Menampilkan pesan hasil pembelian di panel toko.
        shopPanel.notifyFeedback(message, error);
    }

    @Override public void onShow() { t0 = System.nanoTime(); anim.start(); nameField.requestFocusInWindow(); }

    @Override public void onHide() { anim.stop(); skinPanel.setVisible(false); creditPanel.setVisible(false); shopPanel.setVisible(false); }


    // Menimpa penggambaran panel untuk menggambar menu.
    @Override
    protected void paintComponent(Graphics g0) {
        // Mengubah konteks grafis menjadi Graphics2D.
        Graphics2D g = (Graphics2D) g0;
        // Mengaktifkan penggambaran tajam khas piksel.
        PixelUI.crisp(g);
        // Menghitung waktu berjalan untuk animasi.
        float t = (System.nanoTime() - t0) / 1e9f;
        // Menggambar tanah sebagai latar menu.
        g.drawImage(Ground.image(), 0, 0, null);
        // Menyiapkan lapisan gelap transparan.
        g.setColor(new Color(5, 25, 10, 110));
        // Menutup seluruh area dengan lapisan gelap.
        g.fillRect(0, 0, getWidth(), getHeight());

        int[][] trees = {{50, 215, 2}, {52, 352, 1}, {50, 470, 2}, {950, 215, 1}, {948, 352, 2}, {950, 470, 1}};
        // Menggambar pepohonan di sisi kiri dan kanan.
        for (int[] tr : trees) g.drawImage(Sprites.tree(tr[2], tr[0] % 3, 0, false), Pix.snap(tr[0]) - 12 * S, Pix.snap(tr[1]) - 31 * S, null);

        // Menggambar bunker Destroyer di latar menu.
        g.drawImage(Sprites.bunkerDestroyer(), GameWorld.D_BUNKER.x, GameWorld.D_BUNKER.y, null);
        // Menggambar bunker Eco Warrior di latar menu.
        g.drawImage(Sprites.bunkerEco(), GameWorld.E_BUNKER.x, GameWorld.E_BUNKER.y, null);
        // Menentukan fase kedip lampu bunker.
        boolean on = ((int) (t * 3)) % 2 == 0;
        // Memilih warna lampu merah atau biru.
        g.setColor(on ? new Color(255, 60, 40, 220) : new Color(70, 140, 255, 220));
        // Menggambar lampu indikator bunker Eco.
        g.fillRect(GameWorld.E_BUNKER.x + 41 * S, GameWorld.E_BUNKER.y, 4 * S, 2 * S);

        for (int i = 0; i < 16; i++) {
            // Menghitung kecerahan kunang-kunang.
            float a = 0.5f + 0.5f * (float) Math.sin(t * 2 + i * 1.7);
            // Mengatur warna kunang-kunang dengan alpha dinamis.
            g.setColor(new Color(255, 240, 120, (int) (a * 220)));
            // Menggambar satu titik kunang-kunang yang bergerak.
            g.fillRect(Pix.snap(80 + (i * 61) % 840 + (float) Math.sin(t * 0.6 + i) * 30), Pix.snap(140 + (i * 83) % 330 + (float) Math.cos(t * 0.5 + i) * 20), S, S);
        }

        // Memakai font besar untuk judul menu.
        g.setFont(PixelUI.font(74));
        // Memisahkan judul menjadi dua bagian berwarna.
        String a = "KAR", b = "HUTLA";
        // Mengukur lebar masing-masing bagian judul.
        int wa = g.getFontMetrics().stringWidth(a), wb = g.getFontMetrics().stringWidth(b);
        // Menghitung posisi tengah dan simpangan judul.
        int x = (getWidth() - wa - wb) / 2, y = 88 + (int) (Math.sin(t * 2) * 3) / S * S;
        // Mengatur warna bayangan judul.
        g.setColor(PixelUI.BORDER);
        // Menggambar bayangan judul sedikit bergeser.
        g.drawString(a + b, x + 5, y + 5);
        // Mengatur warna emas untuk bagian pertama judul.
        g.setColor(PixelUI.GOLD);
        // Menggambar bagian pertama judul.
        g.drawString(a, x, y);
        // Mengatur warna hijau untuk bagian kedua judul.
        g.setColor(new Color(0x6dd25a));
        // Menggambar bagian kedua setelah bagian pertama.
        g.drawString(b, x + wa, y);
        // Memakai font kecil untuk tagline.
        g.setFont(PixelUI.font(15));
        // Menampilkan tagline misi di tengah layar.
        PixelUI.textCenter(g, "Selamatkan hutan Kalimantan  -  padamkan api, lumpuhkan pembakar, lindungi satwa", getWidth() / 2, 122, PixelUI.TEXT);

        // Menggambar panel latar papan peringkat.
        PixelUI.panel(g, 100, 132, 800, 226, PixelUI.PANEL);
        // Memakai font judul panel.
        g.setFont(PixelUI.font(16));
        // Menulis judul papan peringkat.
        PixelUI.text(g, "PAPAN PERINGKAT", 122, 154, PixelUI.GOLD);
        // Menulis label kolom username.
        PixelUI.text(g, "USERNAME", 112, 397, PixelUI.TEXT);

        if (!status.isEmpty()) {
            // Memakai font kecil untuk pesan status.
            g.setFont(PixelUI.font(14));
            // Menampilkan pesan status sesuai jenisnya.
            PixelUI.textCenter(g, status, getWidth() / 2, 436, statusError ? new Color(0xff7a66) : PixelUI.GREEN);
        }
        // Menggambar tangga rank dan progres pemain.
        paintRankLadder(g, t);

        // Memakai font kecil untuk label volume.
        g.setFont(PixelUI.font(13));
        // Menulis label SUARA di samping penggeser.
        PixelUI.text(g, "SUARA", 190, 617, PixelUI.TEXT);
        // Menentukan id skin aktif untuk pratinjau.
        int skinId = player == null ? 0 : Skin.usable(player.skin, player.achievement).id();
        // Menggambar kotak latar pratinjau skin.
        PixelUI.panel(g, 592, 592, 44, 44, PixelUI.PANEL);
        // Menggambar potret Eco Warrior dengan skin aktif.
        Sprites.ecoPortrait(g, 595, 595, 38, skinId);
        // Memakai font sangat kecil untuk keterangan.
        g.setFont(PixelUI.font(11));
        // Menulis label skin aktif.
        PixelUI.text(g, "Skin aktif", 646, 608, new Color(0x9fc4a0));
        // Memakai font kecil untuk nama skin.
        g.setFont(PixelUI.font(12));
        // Menampilkan nama skin yang sedang dipakai.
        PixelUI.text(g, Skin.values()[skinId].title, 646, 625, PixelUI.TEXT);
    }

    /** Tangga rank: lencana, syarat skor, dan bonus tiap tingkat; rank pemain disorot, progres ke rank berikutnya ditampilkan. */
    private void paintRankLadder(Graphics2D g, float t) {
        // Mengambil seluruh tingkat rank yang tersedia.
        Rank[] ranks = Rank.values();
        // Menentukan rank pemain saat ini.
        Rank mine = player == null ? null : Rank.of(player.achievement);
        // Memakai font kecil untuk isi tangga rank.
        g.setFont(PixelUI.font(13));
        // Menulis judul tangga rank.
        PixelUI.text(g, "RANK  -  makin tinggi, makin kuat", 175, 456, PixelUI.GOLD);
        for (int i = 0; i < ranks.length; i++) {
            // Mengambil data rank pada indeks tertentu.
            Rank r = ranks[i];
            // Menghitung posisi kartu rank.
            int cx = 175 + i * 166, cy = 464;
            // Menandai kartu milik pemain.
            boolean current = r == mine;
            // Menandai rank yang sudah tercapai.
            boolean reached = mine != null && mine.ordinal() >= i;
            // Menggambar kartu dengan warna sesuai status.
            PixelUI.panel(g, cx, cy, 152, 84, current ? new Color(0x5a4a1a) : PixelUI.PANEL);
            if (current) {
                // Mengatur warna emas untuk sorotan rank aktif.
                g.setColor(PixelUI.GOLD);
                // Menggambar garis sorotan luar kartu aktif.
                g.drawRect(cx + 1, cy + 1, 149, 81);
                // Menggambar garis sorotan dalam kartu aktif.
                g.drawRect(cx + 2, cy + 2, 147, 79);
            }
            // Menggambar lencana rank sesuai tingkatnya.
            Sprites.badge(g, cx + 10, cy + 14, i, 4, mine != null && !reached);
            // Memakai font judul untuk nama rank.
            g.setFont(PixelUI.font(14));
            // Menulis nama rank pada kartu.
            PixelUI.text(g, r.title, cx + 66, cy + 22, current ? PixelUI.GOLD : PixelUI.TEXT);
            // Memakai font kecil untuk syarat poin.
            g.setFont(PixelUI.font(11));
            // Menulis syarat skor atau label mulai.
            PixelUI.text(g, r.minScore == 0 ? "mulai" : r.minScore + " poin", cx + 66, cy + 37, PixelUI.CYAN);
            // Mengambil daftar bonus rank.
            String[] bonus = bonusLines(r);
            // Menulis setiap bonus pada kartu rank.
            for (int k = 0; k < bonus.length; k++) PixelUI.text(g, bonus[k], cx + 66, cy + 52 + k * 12, new Color(0xb9d8b0));
            // Menampilkan penanda KAMU yang berkedip.
            if (current) PixelUI.text(g, "KAMU", cx + 14, cy + 78, ((int) (t * 2)) % 2 == 0 ? PixelUI.GOLD : PixelUI.TEXT);
        }
        // Memakai font kecil untuk keterangan progres.
        g.setFont(PixelUI.font(12));
        if (player == null) {
            // Menampilkan ajakan mengetik username.
            PixelUI.textCenter(g, "Ketik username untuk melihat rank dan progresmu", 500, 573, new Color(0x9fc4a0));
            // Menghentikan penggambaran tangga rank.
            return;
        }
        // Menentukan rank berikutnya bila masih ada.
        Rank next = mine.ordinal() + 1 < ranks.length ? ranks[mine.ordinal() + 1] : null;
        // Menghitung lebar dan posisi bilah progres.
        int bw = 360, bx = 500 - bw / 2;
        // Menyusun teks info rank dan target poin.
        String info = next == null ? player.username + "  -  RANK TERTINGGI! (" + player.achievement + " poin)"
                // Menyambung info untuk pemain yang belum tertinggi.
                : player.username + "  -  " + player.achievement + " / " + next.minScore + " poin menuju " + next.title;
        // Menampilkan teks info progres di tengah.
        PixelUI.textCenter(g, info, 500, 568, PixelUI.TEXT);
        // Mengatur warna bingkai bilah progres.
        g.setColor(PixelUI.BORDER);
        // Menggambar bingkai bilah progres.
        g.fillRect(bx - 2, 574, bw + 4, 12);
        // Mengatur warna latar dalam bilah.
        g.setColor(new Color(0x1d3a24));
        // Menggambar latar bilah progres.
        g.fillRect(bx, 576, bw, 8);
        // Menghitung persentase progres menuju rank berikutnya.
        float frac = next == null ? 1f : (float) (player.achievement - mine.minScore) / (next.minScore - mine.minScore);
        // Memilih warna bilah sesuai status rank.
        g.setColor(next == null ? PixelUI.GOLD : PixelUI.GREEN);
        // Menggambar isi bilah sesuai persentase.
        g.fillRect(bx, 576, Math.round(bw * Math.max(0, Math.min(1, frac))), 8);
    }

    /** Memecah bonus rank menjadi baris-baris pendek untuk kartu tangga rank. */
    static String[] bonusLines(Rank r) {
        // Menyiapkan daftar baris bonus rank.
        java.util.List<String> l = new java.util.ArrayList<>();
        // Menambahkan bonus HP bila tersedia.
        if (r.hpBonus > 0) l.add("HP +" + r.hpBonus);
        // Menambahkan bonus kekuatan air bila tersedia.
        if (r.dmgBonus > 0) l.add("Air +" + r.dmgBonus);
        // Menambahkan bonus pasukan bila tersedia.
        if (r.reserveBonus > 0) l.add("Pasukan +" + r.reserveBonus);
        // Menulis label tanpa bonus bila kosong.
        if (l.isEmpty()) l.add("Tanpa bonus");
        // Mengubah daftar menjadi array string.
        return l.toArray(new String[0]);
    }


    /** Panel pemilihan skin (overlay di dalam window yang sama): terkunci/terbuka/dipakai, klik untuk memilih. */
    private class SkinPanel extends JPanel {
        /** Ukuran dan jarak kartu skin di dalam overlay. */
        // Menyimpan ukuran kartu dan jarak antar kartu skin.
        private static final int CARD_W = 104, CARD_PITCH = 110, CARD_X0 = 18, CARD_Y = 70, CARD_H = 270;

        // Menyimpan username pemilik panel skin.
        private String username = "";
        // Menyimpan achievement, skin terpilih, dan status daftar.
        private int achievement, selected;
        // Mencatat apakah username sudah terdaftar.
        private boolean registered;

        /** Pesan sementara saat kartu terkunci atau username belum terdaftar. */
        // Menyimpan pesan sementara untuk pengguna.
        private String note = "";
        // Menentukan batas waktu tampilnya pesan.
        private long noteUntil;

        /** Timer animasi ringan selama overlay terbuka. */
        // Timer kecil untuk animasi selama panel terbuka.
        private final Timer tick = new Timer(80, e -> repaint());

        /** Menyiapkan tombol tutup dan deteksi klik pada kartu skin. */
        SkinPanel() {
            // Menghilangkan layout otomatis pada panel skin.
            setLayout(null);
            // Membuat latar panel transparan.
            setOpaque(false);
            // Mengizinkan panel menerima fokus.
            setFocusable(true);
            // Membuat tombol tutup berwarna cokelat.
            PixelUI.PixelButton close = new PixelUI.PixelButton("TUTUP", new Color(0x8a5a2e));
            // Menempatkan tombol tutup di bawah kartu.
            close.setBounds(330, 362, 140, 44);
            // Menyembunyikan panel saat tombol tutup ditekan.
            close.addActionListener(e -> setVisible(false));
            // Menambahkan tombol tutup ke panel skin.
            add(close);
            addMouseListener(new MouseAdapter() {
                // Menimpa penanganan klik mouse pada kartu skin.
                @Override
                public void mousePressed(MouseEvent e) {
                    // Menghitung indeks kartu dari posisi klik.
                    int i = (e.getX() - CARD_X0) / CARD_PITCH;
                    // Menghitung posisi klik di dalam kartu.
                    int inCard = (e.getX() - CARD_X0) % CARD_PITCH;
                    // Mengabaikan klik di luar area kartu.
                    if (e.getX() < CARD_X0 || i >= Skin.values().length || inCard > CARD_W || e.getY() < CARD_Y || e.getY() > CARD_Y + CARD_H) return;
                    // Mengambil data skin sesuai kartu yang diklik.
                    Skin s = Skin.values()[i];
                    if (!s.isUnlocked(achievement)) {
                        // Memberi tahu syarat skin yang masih terkunci.
                        flash("Terkunci: butuh " + s.minScore + " achievement (kurang " + (s.minScore - achievement) + ")");
                    } else if (!registered) {
                        // Mengingatkan pemain agar mendaftarkan username.
                        flash("Username belum terdaftar. Tekan PLAY sekali agar tersimpan.");
                    } else if (listener != null) {
                        // Meneruskan pilihan skin ke presenter.
                        listener.onSelectSkin(username, i);
                    }
                }
            });
        }

        // Menimpa perilaku tampil-sembunyi panel.
        @Override
        public void setVisible(boolean v) {
            // Meneruskan perubahan visibilitas ke komponen induk.
            super.setVisible(v);
            if (v) { tick.start(); requestFocusInWindow(); } else tick.stop();
        }

        /** Menampilkan pesan singkat di bagian bawah overlay. */
        private void flash(String s) {
            // Menyimpan pesan singkat yang akan ditampilkan.
            note = s;
            // Menetapkan pesan berlaku dua setengah detik.
            noteUntil = System.currentTimeMillis() + 2500;
            // Meminta panel menggambar ulang pesan.
            repaint();
        }

        /** Membuka overlay dengan data pemain terbaru. */
        void open(String user, int ach, int sel, boolean reg) {
            // Menyimpan username yang sedang dibuka.
            username = user;
            // Menyimpan achievement pemain.
            achievement = ach;
            // Menyimpan skin yang sedang dipakai.
            selected = sel;
            // Menyimpan status pendaftaran pemain.
            registered = reg;
            // Menampilkan panel skin.
            setVisible(true);
            // Menggambar ulang isi panel.
            repaint();
        }

        // Menimpa penggambaran panel skin.
        @Override
        protected void paintComponent(Graphics g0) {
            // Mengubah konteks grafis menjadi Graphics2D.
            Graphics2D g = (Graphics2D) g0;
            // Mengaktifkan penggambaran tajam.
            PixelUI.crisp(g);
            // Menghitung waktu animasi berjalan.
            float t = (System.nanoTime() - t0) / 1e9f;
            // Menggambar latar panel skin.
            PixelUI.panel(g, 0, 0, 800, 420, new Color(0x1a2e22));
            // Memakai font judul panel skin.
            g.setFont(PixelUI.font(22));
            // Menulis judul panel skin.
            PixelUI.text(g, "SKIN ECO WARRIOR", 22, 32, PixelUI.GOLD);
            // Memakai font kecil untuk info pemain.
            g.setFont(PixelUI.font(13));
            // Menampilkan username dan achievement pemain.
            PixelUI.text(g, username + "  |  Achievement: " + achievement, 22, 54, PixelUI.TEXT);
            // Mengambil seluruh daftar skin.
            Skin[] all = Skin.values();
            // Menentukan skin yang benar-benar dipakai.
            int used = Skin.usable(selected, achievement).id();
            for (int i = 0; i < all.length; i++) {
                // Mengambil data skin pada indeks tertentu.
                Skin s = all[i];
                // Menentukan status terbuka dan sedang dipakai.
                boolean open = s.isUnlocked(achievement), inUse = open && i == used;
                // Menghitung posisi kartu dan titik tengahnya.
                int cx = CARD_X0 + i * CARD_PITCH, cy = CARD_Y, mid = cx + CARD_W / 2;
                // Menggambar kartu sesuai statusnya.
                PixelUI.panel(g, cx, cy, CARD_W, CARD_H, inUse ? new Color(0x5a4a1a) : open ? PixelUI.PANEL : new Color(0x222a25));
                if (inUse) {
                    // Mengatur warna emas untuk sorotan skin aktif.
                    g.setColor(PixelUI.GOLD);
                    // Menggambar garis sorotan luar kartu aktif.
                    g.drawRect(cx + 1, cy + 1, CARD_W - 3, CARD_H - 3);
                    // Menggambar garis sorotan dalam kartu aktif.
                    g.drawRect(cx + 2, cy + 2, CARD_W - 5, CARD_H - 5);
                }
                // Mengatur warna latar pratinjau skin.
                g.setColor(new Color(0x2f5a3a));
                // Menggambar kotak latar pratinjau.
                g.fillRect(cx + 8, cy + 10, CARD_W - 16, 128);
                // Menyimpan transformasi sebelum diskalakan.
                AffineTransform old = g.getTransform();
                // Memindahkan titik gambar ke tengah kartu.
                g.translate(mid, cy + 130);
                // Memperbesar gambar skin dua kali.
                g.scale(2, 2);
                // Menggambar karakter Eco Warrior dengan skin terkait.
                Sprites.eco(new Pix(g).at(0, 0, false), (int) (t * 4), false, false, false, false, i);
                // Mengembalikan transformasi grafis semula.
                g.setTransform(old);
                if (!open) {
                    // Menyiapkan lapisan gelap untuk skin terkunci.
                    g.setColor(new Color(10, 14, 12, 170));
                    // Menutup pratinjau dengan lapisan gelap.
                    g.fillRect(cx + 8, cy + 10, CARD_W - 16, 128);
                    // Menggambar ikon gembok di atas skin terkunci.
                    lock(g, mid, cy + 76);
                }
                // Memakai font kecil untuk nama skin.
                g.setFont(PixelUI.font(12));
                // Menulis nama skin sesuai statusnya.
                PixelUI.textCenter(g, s.title, mid, cy + 162, open ? PixelUI.TEXT : new Color(0x8a948e));
                // Memakai font sangat kecil untuk deskripsi.
                g.setFont(PixelUI.font(10));
                // Menulis deskripsi singkat skin.
                PixelUI.textCenter(g, s.description, mid, cy + 178, new Color(0xb9d8b0));
                // Memakai font kecil untuk syarat poin.
                g.setFont(PixelUI.font(11));
                // Menulis syarat poin atau label awal.
                PixelUI.textCenter(g, s.minScore == 0 ? "Awal" : s.minScore + " poin", mid, cy + 196, PixelUI.CYAN);
                // Memakai font kecil untuk status pemakaian.
                g.setFont(PixelUI.font(12));
                // Menampilkan label DIPAKAI pada skin aktif.
                if (inUse) PixelUI.textCenter(g, "DIPAKAI", mid, cy + 236, PixelUI.GOLD);
                // Menampilkan ajakan memakai atau label terbuka.
                else if (open) PixelUI.textCenter(g, registered ? "KLIK: PAKAI" : "TERBUKA", mid, cy + 236, PixelUI.GREEN);
                // Menampilkan label terkunci pada skin belum terbuka.
                else PixelUI.textCenter(g, "TERKUNCI", mid, cy + 236, new Color(0xff7a66));
            }
            // Memakai font kecil untuk pesan bawah.
            g.setFont(PixelUI.font(12));
            // Menampilkan pesan sementara bila masih berlaku.
            if (System.currentTimeMillis() < noteUntil) PixelUI.textCenter(g, note, 400, 352, new Color(0xffb36a));
            // Memberi petunjuk khusus untuk username baru.
            else if (!registered) PixelUI.textCenter(g, "Username baru: skin lain terbuka seiring achievement bertambah.", 400, 352, new Color(0x9fc4a0));
            // Menjelaskan bahwa skin terbuka otomatis.
            else PixelUI.textCenter(g, "Skin terbuka otomatis saat achievement tercapai.", 400, 352, new Color(0x9fc4a0));
        }

        /** Menggambar ikon gembok di tengah kartu skin yang belum terbuka. */
        private void lock(Graphics2D g, int cx, int cy) {
            // Mengatur warna abu-abu untuk badan gembok.
            g.setColor(new Color(0xc9ccd2));
            // Menggambar tiang gembok sebelah kiri.
            g.fillRect(cx - 12, cy - 18, 6, 14);
            // Menggambar tiang gembok sebelah kanan.
            g.fillRect(cx + 6, cy - 18, 6, 14);
            // Menggambar lengkungan atas gembok.
            g.fillRect(cx - 12, cy - 24, 24, 6);
            // Mengatur warna emas untuk badan gembok.
            g.setColor(new Color(0xe6b832));
            // Menggambar badan gembok.
            g.fillRect(cx - 18, cy - 6, 36, 28);
            // Mengatur warna gelap untuk lubang kunci.
            g.setColor(new Color(0x7a5a0c));
            // Menggambar lubang kunci pada gembok.
            g.fillRect(cx - 3, cy + 3, 6, 10);
        }
    }
}
