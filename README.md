# KARHUTLA (TMD DPBO)

Game desktop **pixel art 2D** berbasis **Java Swing** dengan arsitektur **MVP (Model–View–Presenter)** yang mengangkat tema penyelamatan hutan Kalimantan dari ancaman kebakaran hutan dan lahan (karhutla).

## Janji

> Saya Jaka Permana Herawan sebagai manusia yang berTuhan, saya mengerjakan evaluasi Tugas Masa Depan dalam mata kuliah Desain dan Pemrograman Berorientasi Objek untuk keberkahanNya maka saya tidak melakukan kecurangan seperti yang telah dispesifikasikan. Aamiin.

- **Pengembang:** Jaka Permana Herawan (NIM `2509371`) — Program Studi Ilmu Komputer, FPMIPA UPI
- **Mata Kuliah:** Desain dan Pemrograman Berorientasi Objek (DPBO)

---

## Penjelasan Awal Game

**KARHUTLA** menempatkan pemain sebagai komandan unit **Eco Warrior (Damkar)** yang bertugas menjaga kelestarian hutan hujan Kalimantan dari serangan kelompok pembakar hutan (**Destroyer / Arang Jaya**).

Di dalam peta permainan berukuran `1000 × 650` piksel, wilayah dibagi oleh sungai berkelok yang hanya dapat diseberangi melalui **jembatan kayu** di bagian bawah peta:
- **Bunker Destroyer (kiri bawah)** menjadi titik kemunculan para pembakar yang menyalakan titik api di hutan dan menyerang Eco Warrior.
- **Bunker Eco Warrior (kanan bawah)** menjadi markas pasukan pemadam sekaligus area pemulihan HP Eco Warrior.
- Pemain mengarahkan Eco Warrior dengan **klik mouse** untuk memadamkan api, melumpuhkan Destroyer, dan menyelamatkan satwa yang terjebak sebelum hutan hangus terbakar.

---

## Dokumentasi Game

![Dokumentasi Gameplay KARHUTLA](assets/gameplay.gif)

---

## Penjelasan Alur Permainan

Alur layar aplikasi diatur oleh `AppFlow` di dalam satu jendela `MainFrame` (`CardLayout`):

```
Menu -> Story -> Game -> Ending -> Result -> (Menu | Play Again | Quit)
```

1. **Menu Utama (`MenuView`)**
   - Menampilkan papan peringkat pemain dari database MySQL (`tachievement`: `username`, `achievement`, `destroyer`, `fire`).
   - Pemain mengisi `username` lalu menekan **PLAY** (username baru otomatis tersimpan saat bermain).
   - Tersedia tombol **SKIN** (`SkinPanel`) untuk memilih skin Eco Warrior, **SHOP** (`ShopPanel`) untuk membeli skin Destroyer, satwa baru, dan buff sesi menggunakan poin Achievement, serta **CREDIT** (`CreditPanel`).
   - Dilengkapi daftar **Rank** dan pengatur volume audio.

2. **Cerita Pembuka (`StoryView`)**
   - Cutscene pembuka sebanyak 5 panel dengan efek ketik yang memperkenalkan konflik pembakaran hutan oleh Bos Arang dan misi penyelamatan oleh Eco Warrior.
   - Pemain dapat melanjutkan dialog per panel (**LANJUT**) atau langsung masuk ke permainan lewat tombol **SKIP >>**.

3. **Permainan Inti (`GameView` + `GameEngine` + `GameLoop`)**
   - **Kontrol:**
     - **Klik kiri mouse** pada **Destroyer**, **titik api**, atau **satwa terjebak (`!`)** agar Eco Warrior terdekat bergerak ke target (melewati jembatan bila berbeda sisi sungai) dan menanganinya.
     - **`SPASI`**: Menghentikan sesi permainan, menyimpan hasil ke database, lalu kembali ke menu.
     - **`P`**: Jeda / lanjutkan permainan (*pause*).
     - **`M`**: Bisu / aktifkan suara (*mute*).
     - **`-` / `=` (`+`)**: Mengurangi / menambah volume suara.
   - **Aturan Skor & Wave:**
     - Memadamkan titik api: **+10 poin**
     - Melumpuhkan Destroyer: **+50 poin**
     - Menyelamatkan satwa: **+100 poin** (setiap **3 satwa** yang diselamatkan menambah **+1 cadangan Eco Warrior**)
     - Pergantian **Wave** terjadi setiap **90 detik** dengan peningkatan ancaman Destroyer.
   - **Kondisi Game Over:**
     - Kesehatan hutan mencapai **0%** (*Hutan telah hangus terbakar*), atau
     - Seluruh Eco Warrior gugur dan cadangan pasukan habis (*Seluruh Eco Warrior telah gugur*).

4. **Cutscene Penutup (`EndingView`)**
   - Ditampilkan setelah Game Over dalam 2 adegan: adegan kegagalan di tengah hutan terbakar dan adegan damai bersama satwa yang berhasil diselamatkan pada sesi tersebut (dapat dilewati ke layar hasil).

5. **Rekap Hasil (`ResultView`)**
   - Menampilkan skor sesi, statistik Destroyer/api/satwa, rating **0–3 bintang** (`<500`: 0 bintang, `500–1.000`: 1 bintang, `1.001–2.000`: 2 bintang, `>=2.001`: 3 bintang dengan bonus **+500 Achievement**), perubahan **Rank**, dan skin baru yang terbuka.
   - Pilihan aksi: **MAIN MENU**, **PLAY AGAIN** (*Lihat Cerita* / *Langsung Main*), atau **QUIT**.

### Sistem Progresi (Rank, Skin, dan Shop)
- **Rank (`Rank.java`):**
  - `Rookie` (0): Belum ada bonus
  - `Ranger` (2.500): HP +10
  - `Guardian` (10.000): HP +20, Air +2, Pasukan +1
  - `Legend` (30.000): HP +30, Air +4, Pasukan +2
- **Skin Eco Warrior (`Skin.java`):** Terbuka otomatis sesuai total Achievement: `Standar` (0), `Penjaga Rimba` (500), `Samudra` (1.500), `Elit Malam` (3.500), `Legenda Emas` (6.000), `Senja Ungu` (8.000), `Aurora Tosca` (12.000).
- **Shop (`ShopPanel.java`):** Menyediakan 5 **Skin Destroyer** (`DestroyerSkin`), 10 **Hewan Baru** (`ShopAnimal`), dan 5 **Buff Sekali Pakai** (`ShopBuff`: *Perisai Eco*, *Meriam Air*, *Bala Bantuan*, *Sepatu Kilat*, *Pelindung Hutan*).

---

## Struktur Folder

```text
TMD_DPBO/
├── assets/
│   └── gameplay.gif                  # Dokumentasi gameplay dalam bentuk GIF
├── database/
│   └── dbecowarrior.sql              # Skema database MySQL (dbecowarrior.tachievement)
├── lib/
│   └── mysql-connector-j-26.7.0.jar  # Driver JDBC MySQL
├── src/
│   └── ecowarrior/
│       ├── Main.java                 # Titik masuk aplikasi & koneksi awal database
│       ├── model/                    # Entitas, state dunia, dan akses data
│       │   ├── Achievement.java
│       │   ├── AchievementRepository.java
│       │   ├── Animal.java
│       │   ├── DatabaseConfig.java
│       │   ├── Decor.java
│       │   ├── Destroyer.java
│       │   ├── DestroyerSkin.java
│       │   ├── EcoWarrior.java
│       │   ├── Entity.java
│       │   ├── Fire.java
│       │   ├── FloatText.java
│       │   ├── GameWorld.java
│       │   ├── LocalPlayerDataStore.java
│       │   ├── Mobile.java
│       │   ├── MySqlAchievementRepository.java
│       │   ├── Particle.java
│       │   ├── PlayerData.java
│       │   ├── Projectile.java
│       │   ├── Rank.java
│       │   ├── ShopAnimal.java
│       │   ├── ShopBuff.java
│       │   ├── Skin.java
│       │   └── Tree.java
│       ├── presenter/                # Logika permainan, loop animasi, dan alur layar
│       │   ├── AppFlow.java
│       │   ├── AudioControl.java
│       │   ├── GameEngine.java
│       │   ├── GameLoop.java
│       │   ├── GamePresenter.java
│       │   ├── GameResult.java
│       │   ├── MenuPresenter.java
│       │   ├── Sfx.java
│       │   └── SoundPlayer.java
│       └── view/                     # Antarmuka Swing, sprite pixel art, dan audio
│           ├── AudioManager.java
│           ├── CreditPanel.java
│           ├── EndingView.java
│           ├── GameView.java
│           ├── Ground.java
│           ├── IEndingView.java
│           ├── IGameView.java
│           ├── IMenuView.java
│           ├── IResultView.java
│           ├── IScreen.java
│           ├── IStoryView.java
│           ├── MainFrame.java
│           ├── MenuView.java
│           ├── Pix.java
│           ├── PixelUI.java
│           ├── ResultView.java
│           ├── ShopPanel.java
│           ├── SkinPanel.java
│           ├── Sprites.java
│           └── StoryView.java
└── README.md
```

---

## Prasyarat & Cara Menjalankan

### Prasyarat
- **JDK 11 atau lebih baru** (tersedia `javac` dan `java` di `PATH`).
- **MySQL** (XAMPP/Laragon/MySQL Server) aktif di port `3306`.
- Impor database `database/dbecowarrior.sql`:
  - **phpMyAdmin:** buka `http://localhost/phpmyadmin` > **Import** > pilih `database/dbecowarrior.sql` > **Go**.
  - **Command line:** `mysql -u root -p < database/dbecowarrior.sql`
- Data tambahan pemain di luar tabel `tachievement` (skin, satwa Shop, dan buff) disimpan lokal pada `~/.ecowarrior/player_data.properties` oleh `LocalPlayerDataStore`.

### Compile & Run (Command Line)

**PowerShell (Windows):**
```powershell
New-Item -ItemType Directory -Force -Path out | Out-Null
$sources = Get-ChildItem -Recurse -File src -Filter *.java | ForEach-Object { $_.FullName }
javac -encoding UTF-8 -cp "lib/mysql-connector-j-26.7.0.jar" -d out $sources
java -cp "out;lib/mysql-connector-j-26.7.0.jar" ecowarrior.Main
```

**Command Prompt (CMD):**
```bat
if not exist out mkdir out
dir /s /b src\*.java > sources.txt
javac -encoding UTF-8 -cp "lib\mysql-connector-j-26.7.0.jar" -d out @sources.txt
java -cp "out;lib\mysql-connector-j-26.7.0.jar" ecowarrior.Main
```

**Linux / macOS (bash):**
```bash
mkdir -p out
javac -encoding UTF-8 -cp "lib/mysql-connector-j-26.7.0.jar" -d out $(find src -name "*.java")
java -cp "out:lib/mysql-connector-j-26.7.0.jar" ecowarrior.Main
```

Jika konfigurasi MySQL berbeda dari bawaan (`localhost:3306`, user `root`, password kosong), timpa lewat opsi JVM atau ubah `src/ecowarrior/model/DatabaseConfig.java`:
```powershell
java -Ddb.host=localhost -Ddb.port=3306 -Ddb.user=root -Ddb.pass= -cp "out;lib/mysql-connector-j-26.7.0.jar" ecowarrior.Main
```
