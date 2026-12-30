// Menempatkan kelas teks melayang di paket model.
package ecowarrior.model;

/**
 * Teks melayang singkat di dunia permainan, misalnya "+10" atau "Tolong!".
 */
public class FloatText {
    /** Isi teks yang ditampilkan. */
    // Menyimpan pesan yang akan ditampilkan melayang.
    public String text;
    /** Posisi teks dan sisa umur tampilnya (detik). */
    // Mengatur posisi, sisa umur, dan umur awal teks.
    public float x, y, life = 1.4f, maxLife = 1.4f;
    /** Warna teks dalam format RGB. */
    // Menentukan warna teks dalam nilai RGB.
    public int rgb;

    public FloatText(String text, float x, float y, int rgb) {
        // Menyalin isi pesan dari pemanggil.
        this.text = text;
        // Menempatkan teks pada posisi horizontal kejadian.
        this.x = x;
        // Menempatkan teks pada posisi vertikal kejadian.
        this.y = y;
        // Menerapkan warna yang dipilih untuk teks.
        this.rgb = rgb;
    }
}
