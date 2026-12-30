// Menempatkan utilitas antarmuka pada paket tampilan.
package ecowarrior.view;

// Mengimpor tombol Swing sebagai dasar tombol pixel.
import javax.swing.JButton;
// Mengimpor kelas grafis dan warna dari AWT.
import java.awt.*;
// Mengimpor adapter untuk menangani hover dan klik tombol.
import java.awt.event.MouseAdapter;
// Mengimpor event mouse pada tombol.
import java.awt.event.MouseEvent;

/**
 * Elemen UI bergaya pixel art yang dipakai bersama oleh semua tampilan:
 * warna tema, font monospaced, panel bertepi tebal, dan tombol custom.
 */
public final class PixelUI {
    private PixelUI() {
        // Kelas utilitas; tidak perlu dibuat objeknya.
    }

    /** Palet warna tema. */
    // Mendefinisikan palet warna utama bertema hutan.
    public static final Color DARK = new Color(0x14231a), PANEL = new Color(0x244233), PANEL_L = new Color(0x35603f),
            // Melanjutkan palet dengan warna bingkai dan emas.
            BORDER = new Color(0x0b130d), GOLD = new Color(0xf2b632), TEXT = new Color(0xf4ecd0),
            // Melengkapi palet dengan warna teks, bahaya, dan aksen.
            RED = new Color(0xe0402a), GREEN = new Color(0x6dc255), CYAN = new Color(0x6fd5ff);

    /** Font monospaced tebal agar cocok dengan gaya pixel art. */
    public static Font font(int size) {
        // Membuat font monospaced tebal sesuai ukuran.
        return new Font(Font.MONOSPACED, Font.BOLD, size);
    }

    /** Mematikan antialiasing agar tepi pixel art tetap tajam. */
    public static void crisp(Graphics2D g) {
        // Mematikan antialiasing teks agar huruf tetap tajam.
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_OFF);
        // Mematikan antialiasing bentuk agar tepi piksel tegas.
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_OFF);
    }

    /** Menggambar panel bertepi tebal dengan sudut terpotong ala game retro. */
    public static void panel(Graphics2D g, int x, int y, int w, int h, Color fill) {
        // Memakai warna bingkai sebagai alas panel.
        g.setColor(BORDER);
        // Menggambar sisi atas dan bawah bingkai.
        g.fillRect(x + 3, y, w - 6, h);
        // Menggambar sisi kiri dan kanan bingkai.
        g.fillRect(x, y + 3, w, h - 6);
        // Mewarnai bagian dalam panel.
        g.setColor(fill);
        // Mengisi area dalam dengan warna dasar.
        g.fillRect(x + 3, y + 3, w - 6, h - 6);
        // Sorot terang di sisi atas-kiri dan bayangan di sisi bawah-kanan.
        // Memakai versi lebih terang untuk sorotan.
        g.setColor(fill.brighter());
        // Menggambar garis sorotan di sisi atas.
        g.fillRect(x + 3, y + 3, w - 6, 2);
        // Menggambar garis sorotan di sisi kiri.
        g.fillRect(x + 3, y + 3, 2, h - 6);
        // Memakai versi lebih gelap untuk bayangan.
        g.setColor(fill.darker());
        // Menggambar bayangan di sisi bawah.
        g.fillRect(x + 3, y + h - 5, w - 6, 2);
        // Menggambar bayangan di sisi kanan.
        g.fillRect(x + w - 5, y + 3, 2, h - 6);
    }

    /** Menulis teks dengan bayangan gelap di belakangnya. */
    public static void text(Graphics2D g, String s, int x, int y, Color c) {
        // Memakai warna bingkai sebagai warna bayangan teks.
        g.setColor(BORDER);
        // Menggambar bayangan teks dengan offset dua piksel.
        g.drawString(s, x + 2, y + 2);
        // Menerapkan warna teks utama.
        g.setColor(c);
        // Menggambar teks utama di atas bayangan.
        g.drawString(s, x, y);
    }

    /** Menulis teks dengan posisi horizontal di tengah {@code cx}. */
    public static void textCenter(Graphics2D g, String s, int cx, int y, Color c) {
        // Mengukur lebar teks untuk pemusatan.
        int w = g.getFontMetrics().stringWidth(s);
        // Menggambar teks dengan posisi horizontal terpusat.
        text(g, s, cx - w / 2, y, c);
    }

    /** Tombol bergaya pixel art dengan efek hover dan tekan. */
    public static class PixelButton extends JButton {
        // Menyimpan warna dasar tombol.
        private final Color base;
        // Menyimpan status hover dan tekan tombol.
        private boolean hover, down;

        public PixelButton(String label, Color base) {
            // Meneruskan label ke konstruktor JButton.
            super(label);
            // Menyimpan warna dasar untuk variasi tampilan.
            this.base = base;
            // Menonaktifkan fokus otomatis pada tombol.
            setFocusPainted(false);
            // Membuat tombol tidak dapat menerima fokus keyboard.
            setFocusable(false);
            // Menonaktifkan pengisian area bawaan Swing.
            setContentAreaFilled(false);
            // Menonaktifkan bingkai bawaan Swing.
            setBorderPainted(false);
            // Membuat latar tombol transparan.
            setOpaque(false);
            // Mengatur font bawaan tombol.
            setFont(font(16));
            // Mengubah kursor menjadi tangan saat diarahkan.
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            addMouseListener(new MouseAdapter() {
                @Override public void mouseEntered(MouseEvent e) { hover = true; repaint(); }
                @Override public void mouseExited(MouseEvent e) { hover = false; down = false; repaint(); }
                @Override public void mousePressed(MouseEvent e) { down = true; repaint(); }
                @Override public void mouseReleased(MouseEvent e) { down = false; repaint(); }
            });
        }

        // Menggambar tombol secara manual agar bergaya pixel.
        @Override
        protected void paintComponent(Graphics g0) {
            // Membuat salinan konteks grafis agar aman diubah.
            Graphics2D g = (Graphics2D) g0.create();
            // Menonaktifkan antialiasing pada salinan konteks.
            crisp(g);
            // Memilih warna sesuai status aktif, hover, atau normal.
            Color color = !isEnabled() ? Color.GRAY : hover ? base.brighter() : base;
            // Menggeser isi tombol saat sedang ditekan.
            int offset = down ? 2 : 0;
            // Bayangan tombol, lalu panel yang ikut bergeser saat ditekan.
            // Memakai warna bingkai untuk bayangan tombol.
            g.setColor(BORDER);
            // Menggambar bayangan di bawah tombol.
            g.fillRect(3, 6, getWidth() - 3, getHeight() - 6);
            // Menggambar panel tombol dengan warna terpilih.
            panel(g, 0, offset, getWidth() - 3, getHeight() - 6, color);
            // Mengatur font dari properti tombol.
            g.setFont(getFont());
            // Mengambil metrik font untuk pemusatan teks.
            FontMetrics metrics = g.getFontMetrics();
            // Menghitung posisi horizontal teks agar terpusat.
            int textX = (getWidth() - 3 - metrics.stringWidth(getText())) / 2;
            // Menghitung posisi vertikal teks mengikuti offset tombol.
            int textY = (getHeight() - 6 - metrics.getHeight()) / 2 + metrics.getAscent() + offset;
            // Menulis label tombol di atas panel.
            text(g, getText(), textX, textY, TEXT);
            // Membebaskan salinan konteks grafis.
            g.dispose();
        }
    }
}
