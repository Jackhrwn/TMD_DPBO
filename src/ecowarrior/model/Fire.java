// Menempatkan kelas api di paket model permainan.
package ecowarrior.model;

/**
 * Titik api yang menyala pada satu pohon. Api dapat dipadamkan dengan air,
 * menyebar ke pohon terdekat, dan menghanguskan pohon bila dibiarkan.
 */
public class Fire extends Entity {
    /** Pohon tempat api menyala. */
    // Mengikat api pada pohon yang menjadi sumbernya.
    public Tree tree;
    /** HP api; habis berarti api padam. */
    // Menetapkan nyawa api beserta batas maksimumnya.
    public float hp = 30, maxHp = 30;
    /** Umur api, waktu menyala, jeda penyebaran, dan kilat saat terkena air. */
    // Menyimpan data waktu dan efek visual selama api hidup.
    public float age, burnTimer, spreadTimer, hitFlash;

    public Fire(Tree tree) {
        // Menyimpan pohon yang akan terbakar.
        this.tree = tree;
        // Menempatkan api tepat di posisi horizontal pohon.
        this.x = tree.x;
        // Menggeser api sedikit ke bawah agar menyatu dengan pohon.
        this.y = tree.y + 2;
        // Memberi jeda awal sebelum api dapat menyebar.
        this.spreadTimer = 4f;
    }

    /** Kekuatan visual api (0.7..1.5), makin besar seiring umurnya. */
    public float intensity() {
        // Membatasi hasil agar intensitas tetap dalam rentang wajar.
        return Math.min(1.5f, 0.7f + age / 25f);
    }
}
