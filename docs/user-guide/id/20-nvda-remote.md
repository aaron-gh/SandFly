## NVDA Remote {#nvda-remote}

NVDA Remote menghubungkan SandFly ke NVDA di komputer Windows melalui server relai NVDA Remote, sama seperti Remote Access NVDA dan add-on NVDA Remote. NVDA di komputer dapat mengontrol ponsel, atau ponsel dapat mengontrol komputer. Setelannya ada di **NVDA Remote** pada setelan utama SandFly. NVDA Remote tidak tersedia di jam tangan.

NVDA Remote bekerja antara ponsel ini dan NVDA. Fitur ini tidak menghubungkan dua ponsel; untuk itu, lihat [](#pro-remote).

### Menghubungkan ke komputer {#nvda-remote-connect}

1. Di komputer, hubungkan Remote Access NVDA atau add-on NVDA Remote ke server relai dengan kata sandi saluran. Untuk mengontrol ponsel dari komputer, pilih mode yang mengontrol komputer lain. Untuk mengontrol komputer dari ponsel, pilih mode yang mengizinkan komputer dikontrol.
2. Di ponsel, buka **NVDA Remote**.
3. Setel **Server relai** dan **Port** ke server dan port yang digunakan NVDA.
4. Setel **Kata sandi saluran** ke kata sandi yang digunakan NVDA.
5. Setel **Mode** ke **Komputer mengontrol ponsel ini** atau **Ponsel ini mengontrol komputer**.
6. Pilih **Hubungkan**.

SandFly mengucapkan "Menghubungkan ke NVDA Remote", lalu "Terhubung ke NVDA Remote" saat SandFly sudah berada di saluran, dan "Komputer terhubung" saat NVDA dengan mode lain berada di saluran. Saat NVDA meninggalkan saluran, SandFly mengucapkan "Komputer terputus". Jika kata sandi saluran belum disetel, SandFly mengucapkan "Tidak ada kata sandi saluran. Setel kata sandi di setelan NVDA Remote" dan tidak terhubung.

Selama NVDA Remote berjalan, sebuah notifikasi menampilkan statusnya, dengan tombol **Putuskan koneksi**. Untuk mengakhiri sesi, pilih **Putuskan koneksi** di notifikasi atau di **NVDA Remote**.

Jika komputer menjalankan server relai melalui NVDA, caranya sama: setel **Server relai** ke alamat komputer dan **Port** ke port server tersebut.

Saat server relai mengirim pesan, SandFly mengucapkannya setelah "Pesan server". Setiap pesan baru diucapkan sekali. Pesan yang ditandai server agar selalu ditampilkan diucapkan setiap kali dikirim.

Perintah **Hubungkan atau putuskan NVDA Remote**, **Hubungkan dengan link NVDA Remote**, **Alihkan input NVDA Remote antara ponsel dan komputer**, dan **Aktifkan atau nonaktifkan tombol gerakan NVDA Remote** ada di kategori **SandFly** pada **Perintah**. Perintah-perintah ini tidak memiliki gerakan atau tombol secara default. Lihat [](#commands).

### Menghubungkan dengan link {#nvda-remote-link}

NVDA dapat menyalin link ke koneksinya, seperti `nvdaremote://nvdaremote.com:6837?key=abc&mode=follower`, untuk dikirim ke orang yang akan terhubung. **Hubungkan dengan link NVDA Remote** mencari link seperti itu di teks item yang difokuskan, seperti pesan, atau jika tidak ada, di papan klip, lalu terhubung dengan server relai, port, kata sandi saluran, dan mode dari link itu. Link tidak disimpan: setelan **NVDA Remote** tetap seperti semula. Sesi yang sedang berjalan diakhiri terlebih dahulu. Tanpa link yang valid, SandFly mengucapkan "Tidak ada link NVDA Remote di item yang difokuskan atau di papan klip".

Jika mode link memungkinkan komputer mengontrol ponsel ini, SandFly terlebih dahulu menanyakan "Izinkan" beserta server relai, "mengontrol ponsel ini?". **Ya** menghubungkan; **Tidak** tidak menghubungkan apa pun. Link yang memungkinkan ponsel ini mengontrol komputer terhubung tanpa bertanya.

### Setelan NVDA Remote {#nvda-remote-settings}

- **Hubungkan**: menghubungkan dengan setelan di bawah. Selama NVDA Remote berjalan, item ini menjadi **Putuskan koneksi**.
- **Server relai**: nama host atau alamat server relai. Nilai default adalah `nvdaremote.com`.
- **Port**: port server relai. Nilai default adalah 6837.
- **Kata sandi saluran**: kata sandi saluran, sama seperti di NVDA. Kata sandi hanya disimpan di ponsel ini: setelan yang diekspor, sinkronisasi setelan, dan profil setelan tidak menyertakannya.
- **Mode**: **Komputer mengontrol ponsel ini** atau **Ponsel ini mengontrol komputer**. Nilai default adalah **Komputer mengontrol ponsel ini**.
- **Profil koneksi**: koneksi tersimpan, masing-masing dengan server relai, port, kata sandi saluran, dan modenya sendiri. Lihat [](#nvda-remote-profiles).
- **Gunakan tombol gerakan**: mengaktifkan atau menonaktifkan tombol gerakan selama ponsel ini mengontrol komputer. Lihat [](#nvda-remote-gesture-keys).
- **Tombol gerakan**: tombol yang dikirim setiap gerakan ke komputer selama tombol gerakan aktif.
- **Hubungkan saat SandFly dimulai**: menghubungkan saat SandFly dimulai, jika kata sandi saluran sudah disetel. Nonaktif secara default.

Perubahan pada setelan koneksi berlaku saat NVDA Remote terhubung berikutnya.

### Profil koneksi {#nvda-remote-profiles}

Profil koneksi menyimpan setelan beberapa komputer atau server. Di **NVDA Remote** > **Profil koneksi**, **Tambahkan profil koneksi** menambahkan profil dengan server relai, port, kata sandi saluran, dan mode dari layar **NVDA Remote**. Pilih sebuah profil untuk mengubah **Server relai**, **Port**, **Kata sandi saluran**, dan **Mode**-nya, untuk **Ganti nama** atau **Hapus**, atau untuk **Hubungkan** dengannya.

Jika ada profil koneksi, **Hubungkan** di layar **NVDA Remote** menanyakan koneksi mana yang dibuat: **Default**, yaitu setelan layar **NVDA Remote**, atau sebuah profil. **Hubungkan** menampilkan koneksi yang terakhir dipilih. **Hubungkan atau putuskan NVDA Remote** dan **Hubungkan saat SandFly dimulai** juga memakainya. Kata sandi saluran profil hanya disimpan di ponsel ini, seperti kata sandi saluran layar **NVDA Remote**: setelan yang diekspor, sinkronisasi setelan, dan profil setelan memuat profil tanpa kata sandinya.

### Keamanan {#nvda-remote-security}

SandFly terhubung ke server relai dengan TLS. Jika Android memercayai sertifikat server untuk namanya, SandFly terhubung. Jika tidak, SandFly tidak mengirim apa pun dan menampilkan **Sertifikat tidak tepercaya** beserta sidik jari SHA-256 sertifikat. **Percayai dan hubungkan** menyimpan sidik jari untuk server dan port tersebut, lalu menghubungkan. Koneksi berikutnya ke server yang sama langsung terhubung selama sidik jari sertifikat tidak berubah; sertifikat yang berbeda memunculkan dialog kembali.

Server relai dapat membaca apa yang diteruskannya: ucapan, tombol, dan teks papan klip sampai ke server sebagai teks biasa. Gunakan server relai yang Anda percayai.

Saat koneksi terputus, SandFly mengucapkan "Koneksi NVDA Remote terputus. Menghubungkan ulang" lalu mencoba terhubung kembali: mula-mula setelah paling lama 1 detik, lalu dengan jeda yang makin panjang hingga 5 menit, serta segera saat ponsel berganti jaringan. Kesalahan dari server relai mengakhiri sesi, dan SandFly mengucapkan "NVDA Remote terputus. Kesalahan server" beserta kesalahannya. Kesalahan yang dikirim klien lain melalui server tidak mengakhiri sesi.

### Komputer mengontrol ponsel ini {#nvda-remote-controlled}

Saat NVDA mengirim tombolnya ke ponsel, setiap tombol berfungsi seperti tombol keyboard di ponsel. Pintasan keyboard SandFly berfungsi dengan peta tombol yang dipilih di **Pintasan keyboard**. Tombol yang tidak digunakan SandFly masuk ke kolom teks yang memiliki fokus input:

- Di Android 13 dan lebih baru, setiap tombol kecuali Escape masuk ke kolom teks, sehingga tombol panah, Backspace, Delete, Enter, dan pintasan seperti Ctrl+A berfungsi di sana.
- Di Android 12 dan versi sebelumnya, hanya karakter, Backspace, Delete, dan Enter yang berfungsi di kolom teks.
- Di luar kolom teks, Enter mengaktifkan item yang difokuskan SandFly.

Tombol yang tidak digunakan SandFly menjalankan Kembali dan Layar utama seperti pada keyboard yang terhubung ke ponsel:

- Escape dan Windows+Backspace kembali.
- Alt+Escape dan Windows+Enter membuka Layar utama.
- Di Android 13 dan lebih baru, aplikasi yang menerima tombol tanpa kolom teks, seperti terminal, menerima Escape sebagai gantinya.

Karakter diketik seperti pada keyboard AS.

Ucapan SandFly dikirim ke NVDA, lalu NVDA mengucapkannya dengan suara NVDA. SandFly juga tetap berbicara di ponsel. Teks papan klip yang dikirim NVDA menggantikan isi papan klip ponsel, dan SandFly mengucapkan "Papan klip diisi dari komputer".

Tombol dari NVDA hanya menjalankan sebagian perintah SandFly. Perintah dianggap dijalankan dari NVDA dalam dua keadaan: tombol dari NVDA menjalankannya, atau perintah berjalan dalam 2 detik setelah tombol dari NVDA tanpa ada yang menyentuh ponsel atau memakai keyboard ponsel di antaranya. Contohnya item menu yang diaktifkan dengan Enter. NVDA dapat menjalankan:

- Perintah di kategori **Navigasi**, **Setelan navigasi**, **Navigasi objek**, **Tinjauan layar**, **Geseran pada item**, **Aktivasi**, **Gulir**, **Navigasi menurut teks**, **Navigasi menurut elemen**, **Tabel**, **Web**, **Membaca**, **Pengeditan teks**, **Tindakan sistem**, **Media dan volume**, dan **Notifikasi**, kecuali perintah di dalamnya yang mengubah setelan, menambahkan label, menerjemahkan, merekam audio, memulai perintah suara, mengunci layar, memulai ulang atau mematikan ponsel, atau membuka tombol aksesibilitas, pembesaran, atau inversi warna.
- **Jeda atau lanjutkan ucapan**.

Perintah lainnya ditolak, dan SandFly mengucapkan "Tidak tersedia dari NVDA Remote": perintah yang mengubah setelan SandFly, skrip, makro, menu kustom, profil gerakan, profil setelan, dan profil suara, ubin Setelan Cepat, pintasan aplikasi dan perintah lain yang menggunakan Shizuku, deskripsi, braille, perintah developer, menjeda dan menonaktifkan SandFly, serta perintah NVDA Remote. Skrip tidak menerima tombol dari NVDA.

### Ponsel ini mengontrol komputer {#nvda-remote-controls}

Saat komputer berada di saluran, input dikirim ke komputer. Tombol keyboard yang terhubung ke ponsel dikirim ke NVDA sebagai tombol keyboard Windows, sehingga perintah keyboard NVDA berfungsi, dengan tombol NVDA yang disetel di komputer. Tombol fisik ponsel, seperti tombol volume, Kembali, Layar utama, dan tombol daya, tetap di ponsel.

Perintah berikut, dari gerakan, tombol, atau penampil braille, mengirim tombol ke komputer:

| Perintah | Tombol |
| --- | --- |
| **Item berikutnya** | Panah Bawah |
| **Item sebelumnya** | Panah Atas |
| **Berikutnya menurut setelan navigasi** | Panah Kanan |
| **Sebelumnya menurut setelan navigasi** | Panah Kiri |
| **Penampung berikutnya** | Tab |
| **Penampung sebelumnya** | Shift+Tab |
| **Aktifkan** | Enter |
| **Sentuh lama** | Applications |
| **Kembali** | Escape |
| **Layar utama** | Windows |
| **Gulir maju** | Page Down |
| **Gulir mundur** | Page Up |
| **Fokus pada item pertama di layar** | Ctrl+Home |
| **Fokus pada item terakhir di layar** | Ctrl+End |
| **Jeda atau lanjutkan ucapan** | Ctrl |

Perintah lain berjalan di ponsel, begitu juga perintah yang dijalankan skrip dan makro.

Apa yang diucapkan NVDA juga diucapkan SandFly. Saat NVDA mengganti bahasa, SandFly mengucapkan bagian itu dalam bahasa yang sama, asalkan mesin ucapan memiliki suara untuk bahasa tersebut. Teks yang dieja NVDA dieja per karakter. Bunyi bip NVDA, seperti bip bilah progres, diputar di ponsel.

**Alihkan input NVDA Remote antara ponsel dan komputer** menahan tombol dan gerakan di ponsel, atau mengirimnya kembali ke komputer, dan SandFly mengucapkan "Input ke ponsel" atau "Input ke komputer". Tombol yang sedang ditahan di komputer dilepaskan saat input beralih ke ponsel. Pintasan keyboard perintah NVDA Remote tetap di ponsel, begitu juga tombol SandFly bila dipakai dalam salah satu pintasan tersebut. Dalam mode lain, perintah ini mengucapkan "Hanya tersedia saat ponsel ini mengontrol komputer".

#### Tombol gerakan {#nvda-remote-gesture-keys}

Saat tombol gerakan aktif, gerakan mengirim tombol ke komputer, sehingga NVDA dapat digunakan tanpa keyboard. Setiap gerakan yang memiliki tombol di **NVDA Remote** > **Tombol gerakan** mengirim tombol itu alih-alih menjalankan perintahnya. Gerakan tanpa tombol menjalankan perintahnya seperti sebelumnya. Secara default:

| Gerakan | Tombol |
| --- | --- |
| Geser ke kanan | Panah Kanan |
| Geser ke kiri | Panah Kiri |
| Geser ke atas | Panah Atas |
| Geser ke bawah | Panah Bawah |
| Ketuk dua kali | Enter |
| Geser ke kanan dengan dua jari | Tab |
| Geser ke kiri dengan dua jari | Shift+Tab |
| Ketuk dengan dua jari | Escape |

Untuk mengaktifkan atau menonaktifkan tombol gerakan, jalankan **Aktifkan atau nonaktifkan tombol gerakan NVDA Remote**, atau pilih **Gunakan tombol gerakan** di **NVDA Remote**. SandFly mengucapkan "Tombol gerakan aktif" atau "Tombol gerakan nonaktif". Mengaktifkan tombol gerakan juga mengirim input ke komputer. Selama input diarahkan ke ponsel, gerakan menjalankan perintahnya di ponsel. Tombol gerakan nonaktif saat komputer meninggalkan saluran, saat koneksi terputus, dan saat NVDA Remote diputus.

Gerakan yang menjalankan perintah NVDA Remote selalu menjalankannya di ponsel, juga jika gerakan itu memiliki tombol di **Tombol gerakan**. Untuk menonaktifkan tombol gerakan dengan gerakan, tetapkan gerakan ke **Aktifkan atau nonaktifkan tombol gerakan NVDA Remote** sebelum mengaktifkannya. Tanpa gerakan untuk perintah NVDA Remote, tombol gerakan tetap nonaktif, dan SandFly mengucapkan "Tetapkan gerakan ke Aktifkan atau nonaktifkan tombol gerakan NVDA Remote terlebih dahulu".

**Tombol gerakan** mencantumkan gerakan dalam kategori layar **Gerakan**, kecuali ketuk belakang, guncang, dan gerakan sidik jari. Pilih gerakan, lalu tombol, lalu tombol pengubah yang ditekan bersamanya: **NVDA**, **Ctrl**, **Alt**, **Shift**, dan **Windows**. Misalnya, **NVDA** dengan **Panah Bawah** adalah "baca semua" NVDA pada tata letak desktop. **NVDA** dikirim sebagai Insert. Tombol numpad dikirim seperti saat Num Lock nonaktif, sebagaimana tata letak desktop NVDA menggunakannya. **Tidak ditetapkan** menghapus tombol dari gerakan. **Lakukan gerakan** membuka gerakan yang Anda lakukan, dan **Reset tombol gerakan** mengembalikan tombol default gerakan. Selama tombol gerakan aktif, geseran dua jari yang memiliki tombol diambil dari aplikasi, juga di tempat **SandFly menangani geser dua jari** nonaktif.

### Batasan {#nvda-remote-limitations}

- NVDA Remote dan kontrol jarak jauh SandFly Pro tidak berjalan bersamaan. Selama kontrol jarak jauh, NVDA Remote tidak terhubung dan SandFly mengucapkan "Tidak tersedia saat kontrol jarak jauh berjalan". Saat kontrol jarak jauh dimulai, NVDA Remote terputus.
- Braille tidak dikirim: teks penampil braille NVDA tidak sampai ke ponsel, dan teks braille SandFly tidak sampai ke NVDA.
- Suara dan getaran SandFly tidak dikirim ke NVDA. File suara NVDA, seperti suara mode penjelajahan, tidak diputar di ponsel.
- Sentuhan di layar ponsel tidak dikirim ke komputer sebagai sentuhan. Gerakan hanya mengirim tombol melalui perintah di atas dan tombol gerakan.
- Menjeda ucapan di komputer menghentikan ucapan di ponsel.
- Ctrl+Alt+Delete dari NVDA tidak melakukan apa pun di ponsel.
- Ponsel tidak menjalankan server relai.
