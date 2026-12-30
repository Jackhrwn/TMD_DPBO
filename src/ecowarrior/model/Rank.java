// Mengelompokkan peringkat pemain ke dalam paket model.
package ecowarrior.model;

/**
 * Peringkat pemain berdasarkan total achievement. Rank yang lebih tinggi
 * memberi bonus HP, daya semprot air, dan cadangan Eco Warrior pada sesi berikutnya.
 */
public enum Rank {
    // Peringkat awal tanpa bonus untuk pemain baru.
    ROOKIE("Rookie", 0, 0, 0, 0),
    // Peringkat kedua dengan bonus HP setelah achievement menengah.
    RANGER("Ranger", 2500, 10, 0, 0),
    // Peringkat ketiga yang mulai memberi bonus serangan dan pasukan.
    GUARDIAN("Guardian", 10000, 20, 2, 1),
    // Peringkat tertinggi dengan seluruh bonus paling besar.
    LEGEND("Legend", 30000, 30, 4, 2);

    /** Nama rank yang tampil di layar. */
    // Menyimpan nama rank yang ditampilkan kepada pemain.
    public final String title;
    /** Achievement minimal untuk mencapai rank ini. */
    // Menentukan achievement minimum untuk membuka rank ini.
    public final int minScore;
    /** Bonus HP Eco Warrior. */
    // Menyimpan tambahan HP yang diberikan rank kepada Eco Warrior.
    public final int hpBonus;
    /** Bonus daya semprot air. */
    // Menyimpan tambahan daya semprot air dari rank.
    public final int dmgBonus;
    /** Bonus jumlah cadangan Eco Warrior. */
    // Menyimpan tambahan jumlah pasukan cadangan dari rank.
    public final int reserveBonus;

    Rank(String title, int minScore, int hpBonus, int dmgBonus, int reserveBonus) {
        // Menyimpan nama rank untuk ditampilkan di layar.
        this.title = title;
        // Menyimpan ambang achievement pembuka rank.
        this.minScore = minScore;
        // Menyimpan tambahan HP yang diberikan rank.
        this.hpBonus = hpBonus;
        // Menyimpan tambahan kekuatan semprotan air.
        this.dmgBonus = dmgBonus;
        // Menyimpan tambahan jumlah pasukan cadangan.
        this.reserveBonus = reserveBonus;
    }

    /** Menentukan rank tertinggi yang sudah dicapai dari total achievement. */
    public static Rank of(int achievement) {
        // Berangkat dari rank terendah sebagai nilai awal.
        Rank result = ROOKIE;
        for (Rank rank : values()) {
            // Menaikkan hasil setiap kali ambang rank terpenuhi.
            if (achievement >= rank.minScore) result = rank;
        }
        // Mengembalikan rank terbaik yang berhasil dicapai.
        return result;
    }

    /** Ringkasan bonus rank untuk ditampilkan di menu. */
    public String bonusText() {
        // Rank Rookie tidak memiliki bonus apa pun.
        if (this == ROOKIE) return "Belum ada bonus";
        // Menyusun teks ringkasan mulai dari bonus HP.
        StringBuilder text = new StringBuilder("HP +" + hpBonus);
        // Menambahkan keterangan bonus air bila tersedia.
        if (dmgBonus > 0) text.append(", Air +").append(dmgBonus);
        // Menambahkan keterangan bonus pasukan bila tersedia.
        if (reserveBonus > 0) text.append(", Pasukan +").append(reserveBonus);
        // Mengubah rangkaian teks menjadi string akhir.
        return text.toString();
    }
}
