## NVDA Remote {#nvda-remote}

NVDA Remote menghubungkan SandFly ke NVDA di komputer Windows melalui server relai NVDA Remote, sama seperti Remote Access NVDA dan add-on NVDA Remote. NVDA di komputer dapat mengontrol ponsel, atau ponsel dapat mengontrol komputer. Setelannya ada di **NVDA Remote** pada setelan utama SandFly. NVDA Remote tidak tersedia di jam tangan.

NVDA Remote bekerja antara ponsel ini dan NVDA. Fitur ini tidak menghubungkan dua ponsel; untuk itu, lihat [](#pro-remote).

### Menghubungkan ke komputer {#nvda-remote-connect}

1. Di komputer, hubungkan Remote Access NVDA atau add-on NVDA Remote ke server relai dengan sebuah kata sandi saluran. Untuk mengontrol ponsel dari komputer, pilih mode yang mengontrol komputer lain. Untuk mengontrol komputer dari ponsel, pilih mode yang mengizinkan komputer dikontrol.
2. Di ponsel, buka **NVDA Remote**.
3. Setel **Server relai** dan **Port** ke server dan port yang digunakan NVDA.
4. Setel **Kata sandi saluran** ke kata sandi yang digunakan NVDA.
5. Setel **Mode** ke **Komputer mengontrol ponsel ini** atau **Ponsel ini mengontrol komputer**.
6. Pilih **Hubungkan**.

SandFly mengucapkan "Menghubungkan ke NVDA Remote", lalu "Terhubung ke NVDA Remote" saat SandFly sudah berada di saluran, dan "Komputer terhubung" saat NVDA dengan mode yang lain berada di saluran. Saat NVDA meninggalkan saluran, SandFly mengucapkan "Komputer terputus". Jika kata sandi saluran belum disetel, SandFly mengucapkan "Tidak ada kata sandi saluran. Setel kata sandi di setelan NVDA Remote" dan tidak terhubung.

Selama NVDA Remote berjalan, sebuah notifikasi menampilkan statusnya, dengan tombol **Putuskan koneksi**. Untuk mengakhiri sesi, pilih **Putuskan koneksi** di notifikasi atau di **NVDA Remote**.

Komputer yang menjalankan servernya sendiri di NVDA berfungsi dengan cara yang sama: setel **Server relai** ke alamat komputer tersebut dan **Port** ke port servernya.

Saat server relai mengirim pesan, SandFly mengucapkannya setelah "Pesan server", sekali untuk setiap pesan baru dari server tersebut, atau setiap kali jika server menandai pesan itu agar selalu ditampilkan.

Perintah **Hubungkan atau putuskan NVDA Remote** dan **Alihkan input NVDA Remote antara ponsel dan komputer** ada di kategori **SandFly** pada **Perintah**. Keduanya tidak memiliki gerakan atau tombol secara default. Lihat [](#commands).

### Setelan NVDA Remote {#nvda-remote-settings}

- **Hubungkan**: menghubungkan dengan setelan di bawah. Selama NVDA Remote berjalan, item ini menjadi **Putuskan koneksi**.
- **Server relai**: nama host atau alamat server relai. Nilai default adalah `nvdaremote.com`.
- **Port**: port server relai. Nilai default adalah 6837.
- **Kata sandi saluran**: kata sandi saluran, sama seperti di NVDA. Kata sandi hanya disimpan di ponsel ini: setelan yang diekspor, sinkronisasi setelan, dan profil setelan tidak menyertakannya.
- **Mode**: **Komputer mengontrol ponsel ini** atau **Ponsel ini mengontrol komputer**. Nilai default adalah **Komputer mengontrol ponsel ini**.
- **Hubungkan saat SandFly dimulai**: menghubungkan saat SandFly dimulai, jika kata sandi saluran sudah disetel. Nonaktif secara default.

Perubahan berlaku saat NVDA Remote terhubung berikutnya.

### Keamanan {#nvda-remote-security}

SandFly terhubung ke server relai dengan TLS. Jika Android memercayai sertifikat server untuk namanya, SandFly terhubung. Jika tidak, SandFly tidak mengirim apa pun dan menampilkan **Sertifikat tidak tepercaya** beserta sidik jari SHA-256 sertifikat tersebut. **Percayai dan hubungkan** menyimpan sidik jari untuk server dan port itu, lalu menghubungkan. Koneksi berikutnya ke server itu langsung terhubung selama sertifikatnya memiliki sidik jari yang sama; sertifikat yang berbeda menampilkan dialog itu lagi.

Server relai dapat membaca apa yang diteruskannya: ucapan, tombol, dan teks papan klip sampai ke server sebagai teks biasa. Gunakan server relai yang Anda percayai.

Saat koneksi terputus, SandFly mengucapkan "Koneksi NVDA Remote terputus. Menghubungkan ulang" lalu menghubungkan lagi: mula-mula setelah paling lama 1 detik, lalu dengan jeda yang makin panjang hingga 5 menit, serta segera saat ponsel berganti jaringan. Kesalahan dari server relai mengakhiri sesi, dan SandFly mengucapkan "NVDA Remote terputus. Kesalahan server" beserta kesalahannya. Kesalahan yang dikirim klien lain melalui server tidak mengakhiri sesi.

### Komputer mengontrol ponsel ini {#nvda-remote-controlled}

Saat NVDA mengirim tombolnya ke ponsel, setiap tombol berfungsi seperti tombol keyboard di ponsel. Pintasan keyboard SandFly berfungsi dengan peta tombol yang dipilih di **Pintasan keyboard**. Tombol yang tidak digunakan SandFly masuk ke kolom teks yang memiliki fokus input:

- Di Android 13 dan yang lebih baru, setiap tombol kecuali Escape masuk ke kolom teks, sehingga tombol panah, Backspace, Delete, Enter, dan pintasan seperti Ctrl+A berfungsi di sana.
- Di Android 12 dan versi sebelumnya, hanya karakter, Backspace, Delete, dan Enter yang berfungsi di kolom teks.
- Di luar kolom teks, Enter mengaktifkan item yang difokuskan SandFly.

Tombol yang tidak digunakan SandFly menjalankan Kembali dan Layar utama seperti pada keyboard yang terhubung ke ponsel:

- Escape dan Windows+Backspace kembali.
- Alt+Escape dan Windows+Enter membuka Layar utama.
- Di Android 13 dan yang lebih baru, aplikasi yang menerima tombol tanpa kolom teks, seperti terminal, menerima Escape sebagai gantinya.

Karakter diketik seperti pada keyboard AS.

Yang diucapkan SandFly dikirim ke NVDA, yang mengucapkannya dengan suaranya sendiri. SandFly tetap berbicara di ponsel juga. Teks papan klip yang dikirim NVDA menggantikan isi papan klip ponsel, dan SandFly mengucapkan "Papan klip diisi dari komputer".

Tombol dari NVDA hanya menjalankan sebagian perintah SandFly. Sebuah perintah dianggap dijalankan dari NVDA jika tombol dari NVDA yang menjalankannya, atau jika perintah berjalan dalam 2 detik setelah tombol dari NVDA dan sejak itu tidak ada yang menyentuh ponsel atau menggunakan keyboard ponsel, seperti item menu yang diaktifkan dengan Enter. NVDA dapat menjalankan:

- Perintah di kategori **Navigasi**, **Setelan navigasi**, **Navigasi objek**, **Tinjauan layar**, **Geseran pada item**, **Aktivasi**, **Gulir**, **Navigasi menurut teks**, **Navigasi menurut elemen**, **Tabel**, **Web**, **Membaca**, **Pengeditan teks**, **Tindakan sistem**, **Media dan volume**, dan **Notifikasi**, kecuali perintah di dalamnya yang mengubah setelan, menambahkan label, menerjemahkan, merekam audio, memulai perintah suara, mengunci layar, memulai ulang atau mematikan ponsel, atau membuka tombol aksesibilitas, pembesaran, atau inversi warna.
- **Jeda atau lanjutkan ucapan**.

Perintah lainnya ditolak, dan SandFly mengucapkan "Tidak tersedia dari NVDA Remote": perintah yang mengubah setelan SandFly, skrip, makro, menu kustom, profil gerakan, profil setelan, dan profil suara, ubin Setelan Cepat, pintasan aplikasi dan perintah lain yang menggunakan Shizuku, deskripsi, braille, perintah developer, menjeda dan menonaktifkan SandFly, serta perintah NVDA Remote. Skrip tidak menerima tombol dari NVDA.

### Ponsel ini mengontrol komputer {#nvda-remote-controls}

Saat komputer berada di saluran, input dikirim ke komputer. Tombol keyboard yang terhubung ke ponsel dikirim ke NVDA sebagai tombol keyboard Windows, sehingga perintah keyboard NVDA berfungsi, dengan tombol NVDA yang disetel di komputer. Tombol ponsel itu sendiri, seperti tombol volume, Kembali, Layar utama, dan tombol daya, tetap di ponsel.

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

Apa yang diucapkan NVDA juga diucapkan SandFly. Jika NVDA mengganti bahasa, SandFly mengucapkan bagian itu dalam bahasa tersebut, jika mesin ucapan memiliki suara untuk bahasa itu. Teks yang dieja NVDA dieja per karakter. Bunyi bip NVDA, seperti bip bilah progres, diputar di ponsel.

**Alihkan input NVDA Remote antara ponsel dan komputer** menahan tombol dan gerakan di ponsel, atau mengirimnya lagi ke komputer, dan SandFly mengucapkan "Input ke ponsel" atau "Input ke komputer". Tombol yang sedang ditahan di komputer dilepaskan saat input beralih ke ponsel. Pintasan keyboard perintah NVDA Remote tetap di ponsel, begitu juga tombol SandFly jika salah satu pintasan tersebut menggunakannya. Dalam mode yang lain, perintah ini mengucapkan "Hanya tersedia saat ponsel ini mengontrol komputer".

### Batasan {#nvda-remote-limitations}

- NVDA Remote dan kontrol jarak jauh SandFly Pro tidak berjalan bersamaan. Selama kontrol jarak jauh, NVDA Remote tidak terhubung dan SandFly mengucapkan "Tidak tersedia saat kontrol jarak jauh berjalan". Saat kontrol jarak jauh dimulai, NVDA Remote terputus.
- Braille tidak dikirim: teks penampil braille NVDA tidak sampai ke ponsel, dan teks braille SandFly tidak sampai ke NVDA.
- Suara dan getaran SandFly tidak dikirim ke NVDA. File suara NVDA, seperti suara mode penjelajahan, tidak diputar di ponsel.
- Sentuhan di layar ponsel tidak dikirim ke komputer.
- Menjeda ucapan di komputer menghentikan ucapan di ponsel.
- Ctrl+Alt+Delete dari NVDA tidak melakukan apa pun di ponsel.
- Ponsel tidak menjalankan server relai sendiri.
