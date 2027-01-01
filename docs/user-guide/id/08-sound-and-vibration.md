## Suara, getaran, dan output audio {#sound}

SandFly memutar suara dan getaran untuk berbagai tindakan dan peristiwa, seperti memindahkan fokus, mengaktifkan item, menggulir, dan membuka jendela. **Suara dan getaran** di setelan SandFly mengaktifkan dan menonaktifkan suara serta getaran, mengatur volume dan kekuatannya, serta memuat tema suara dan suara kontrol. **Output audio** mengatur tempat ucapan dan suara diputar, pada volume mana, serta apa yang terjadi pada audio lain dan panggilan saat SandFly aktif.

Mesin ucapan, suara, kecepatan bicara, volume ucapan, dan efek ucapan dibahas di [](#speech). Tombol volume dan **Umpan balik perubahan volume** dibahas di [](#buttons).

### Mengaktifkan atau menonaktifkan suara {#sound-feedback}

Grup **Suara** di **Suara dan getaran** memiliki setelan berikut:

- **Respons suara**: memutar suara SandFly. Aktif secara default. Jika nonaktif, getaran tetap berfungsi.
- **Volume respons suara**: volume suara SandFly, dari 5 hingga 100 persen dengan kelipatan 5. Nilai default adalah 50 persen. Aktifkan penggeser untuk memasukkan persentase yang tepat.
- **Tema suara**: membuka tema suara terinstal, suara kontrol, dan audio 3D. Lihat [](#sound-themes).
- **Suara dialog dan pop-up menggantikan Perubahan jendela**: saat tema suara memutar **Dialog terbuka**, **Pop-up terbuka**, atau **Pop-up tertutup** untuk jendela baru, suara **Perubahan jendela** tidak diputar untuk jendela itu. Getaran **Perubahan jendela** tetap diputar. Nonaktif secara default. Lihat [](#sound-themes-event-sounds).

Perintah **Aktifkan atau nonaktifkan respons suara (earcon)**, di grup perintah **Ucapan**, mengaktifkan atau menonaktifkan **Respons suara**. Perintah ini memiliki pintasan keyboard default. Lihat [](#appendix-keyboard-shortcuts).

Untuk menonaktifkan satu suara saja dan membiarkan sisanya aktif, lihat [](#sound-individual).

### Mengubah getaran {#sound-vibration}

Grup **Getaran** di **Suara dan getaran** memiliki setelan berikut. Pada perangkat tanpa motor getar, grup ini tidak ditampilkan.

- **Respons getar**: memutar getaran SandFly. Aktif secara default. Jika nonaktif, suara tetap diputar.
- **Kekuatan getaran**: seberapa kuat getarannya, dari 1 hingga 200 persen. Nilai default adalah 100 persen. Aktifkan penggeser untuk memasukkan persentase yang tepat. Setelan ini hanya ditampilkan pada perangkat yang motor getarnya dapat mengatur kekuatan.
- **Jenis getaran**: cara getaran diputar. Daftar hanya menampilkan jenis yang didukung motor getar perangkat, dan setelan disembunyikan jika hanya tersedia satu jenis. Sebelum Anda memilih jenis, SandFly menggunakan jenis pertama dalam daftar.
  - **Efek haptik**: efek terkomposisi seperti klik dan ketukan halus, pada Android 11 dan lebih baru dengan motor getar yang mendukungnya.
  - **Denyut**: getaran dengan kekuatan bervariasi, pada motor getar yang dapat mengatur kekuatan.
  - **Hidup dan mati**: motor getar menyala dan mati pada kekuatan penuh. Setiap motor getar mendukung jenis ini.
  - **Klik kuat**: setiap getaran diputar sebagai klik kuat bawaan Android, menggantikan polanya. Getaran yang nonaktif tetap nonaktif. **Kekuatan getaran** tidak berlaku. Pada Android 10 dan lebih baru.

Jika getaran terasa lemah dengan **Efek haptik**, pilih **Denyut** lalu naikkan **Kekuatan getaran**.

Getaran SandFly diputar sebagai getaran aksesibilitas, sehingga intensitas getaran respons sentuhan di setelan Android juga mengubah kekuatannya.

Perintah **Respons getar**, di grup perintah **Ucapan**, mengaktifkan atau menonaktifkan **Respons getar**. Lihat [](#commands).

### Suara dan getaran {#sound-events}

Setiap suara memiliki getaran khusus. Getaran ini diputar bersamaan dengan suara, dan tetap diputar meski **Respons suara** nonaktif. Anda dapat menonaktifkan semua suara dan tetap membedakan tindakan melalui getaran. Beberapa getaran, seperti getaran pengumuman dan getaran keyboard braille, bergetar tanpa suara.

Berikut daftar suara dengan nama seperti di **Suara dan getaran satu per satu** dan di daftar suara tema:

| Suara | Diputar saat |
| --- | --- |
| **Fokus pada item** | Fokus berpindah ke suatu item. |
| **Fokus pada item yang dapat diaktifkan** | Fokus berpindah ke item yang dapat diaktifkan. |
| **Tindakan tersedia** | Fokus berpindah ke item yang memiliki tindakan dari aplikasinya, seperti Balas pada pesan chat. Lihat [](#sound-actions-available). |
| **Menyentuh area kosong** | Jari Anda menyentuh bagian layar tanpa item. |
| **Klik** | Suatu item diaktifkan. Tombol keyboard di layar tidak memutar suara atau getaran klik. |
| **Sentuh lama** | Suatu item disentuh lama. |
| **Tarik dimulai**, **Item yang ditarik dilepas**, dan **Tarik dibatalkan** | Aplikasi memulai, melepas, atau membatalkan tarikan, saat **Panjang respons** > **Umumkan tarik lalu lepas** disetel ke **Putar suara** atau **Putar suara dan ucapkan**. Hanya aplikasi yang memakai tarik lalu lepas Android yang melaporkannya, di Android 12L dan yang lebih baru. Tidak ada getaran bawaan. |
| **Gulir** | Daftar digulir. |
| **Kemajuan berubah** | Bilah progres yang diikuti SandFly, seperti bilah progres yang difokuskan, bergerak maju. Nadanya makin tinggi seiring progres. Diputar paling sering setiap 250 milidetik. Tidak ada getaran bawaan. |
| **Masuk ke daftar** dan **Keluar dari daftar** | Fokus masuk ke atau keluar dari daftar. |
| **Tindakan selesai atau sudah di akhir** | Tindakan selesai, atau fokus mencapai akhir daftar. |
| **Perubahan jendela** | Jendela atau layar baru terbuka. |
| **Kontrol pembacaan berikutnya** dan **Kontrol pembacaan sebelumnya** | Kontrol pembacaan lain dipilih. |
| **Gerakan tepi bawah**, **Gerakan tepi tengah**, dan **Gerakan tepi atas** | Tahap-tahap gerakan tepi. Tidak tersedia di jam tangan. |
| **Kursor dipindahkan** | Berpindah per karakter, kata, baris, atau paragraf memindahkan kursor di kolom teks yang sedang Anda edit. |
| **Pindah ke baris berikutnya** dan **Pindah ke baris sebelumnya** | Geseran memindahkan fokus ke item di baris bawah atau atasnya. |
| **Kembali ke awal** | Geseran melewati item terakhir ke item pertama, atau melewati item pertama ke item terakhir. Lihat [](#reading-wrap). |
| **Tugas agen dimulai**, **Tugas agen selesai**, **Pertanyaan agen**, **Agen berhenti pada tindakan sensitif**, dan **Tugas agen gagal** | Agen SandFly Pro. Hanya di versi dengan SandFly Pro. Lihat [](#pro). |
| **Salah eja** | Kata yang salah eja. |
| **Tautan** | Tautan di dalam teks. |
| **Teks berformat** | Teks berformat, seperti tebal. |
| **Kolom sandi** | Fokus berpindah ke kolom sandi. Diputar bersama suara fokus. Tidak ada getaran bawaan. |
| **Kolom wajib** | Fokus berpindah ke kolom yang ditandai wajib oleh aplikasi, di Android 16 dan yang lebih baru. Diputar bersama suara fokus. Tidak ada getaran bawaan. |
| **Emoji** | Setelah emoji, saat **Panjang respons** > **Setelah nama emoji** disetel ke **Putar suara**. Tidak ada getaran bawaan; tema suara dapat memberinya getaran. Lihat [](#verbosity-emoji). |
| **Layar mati** dan **Layar menyala** | Layar mati atau menyala, dalam semua mode pendering. **Layar mati** diputar saat **Panjang respons** > **Layar aktif dan mati** > **Layar mati** disetel ke **Putar suara** atau **Putar suara dan ucapkan**. **Layar menyala** diputar saat layar menyala, sebelum kunci ponsel dibuka. Tidak tersedia di jam tangan. Lihat [](#verbosity-screen-on-off). |
| **Buka kunci** | Kunci ponsel dibuka, saat **Panjang respons** > **Layar aktif dan mati** > **Kunci perangkat dibuka** disetel ke **Putar suara** atau **Putar suara dan ucapkan**. Tidak ada suara atau getaran bawaan; tema suara dapat memberinya keduanya. Tidak tersedia di jam tangan. |
| **Layar disembunyikan** dan **Layar ditampilkan** | Layar disembunyikan, atau ditampilkan kembali. Lihat [](#display). |
| **Memuat** | Deskripsi atau hasil lain sedang dimuat. |
| **Model AI di perangkat sedang dimuat** | Model AI di perangkat sedang dimuat. |
| **Mode penjelajahan aktif** dan **Mode penjelajahan nonaktif** | Mode penjelajahan aktif atau nonaktif, saat **Panjang respons** > **Umumkan mode penjelajahan aktif atau nonaktif** disetel ke **Putar suara** atau **Putar suara dan ucapkan**. Lihat [](#web). |
| **Keyboard dibuka** dan **Keyboard ditutup** | Keyboard di layar terbuka atau tertutup, saat **Panjang respons** > **Umumkan saat keyboard muncul atau disembunyikan** disetel ke **Putar suara** atau **Putar suara dan ucapkan**. |
| **Notifikasi SandFly** | SandFly mengirim notifikasi pada saluran notifikasi tanpa suara. |
| **Notifikasi ditutup** dan **Semua notifikasi dihapus** | Anda menutup notifikasi, atau semua notifikasi dengan **Hapus semua** di panel notifikasi. Memerlukan akses notifikasi untuk SandFly. Notifikasi yang dihapus oleh aplikasinya atau oleh ketukan tidak memutar apa pun. Tidak ada getaran bawaan. |
| **Baterai penuh** | Baterai terisi penuh, saat **Panjang respons** > **Umumkan saat baterai penuh** disetel ke **Putar suara** atau **Putar suara dan ucapkan**. Lihat [](#verbosity-announcements). |
| **Pengisian daya dimulai** dan **Pengisian daya dihentikan** | Pengisi daya dihubungkan atau diputus, saat **Panjang respons** > **Umumkan pengisian daya dimulai atau dihentikan** disetel ke **Putar suara** atau **Putar suara dan ucapkan**. Tidak ada getaran bawaan. Lihat [](#verbosity-announcements). |
| **Baterai lemah** | Tingkat baterai turun ke batas peringatan baterai lemah ponsel. Tidak ada getaran bawaan. |
| **Tugas Cepat berakhir** | Tugas Cepat berakhir karena tidak ada gerakan Tugas Cepat yang dilakukan tepat waktu. Diputar bersama getaran klik. Lihat [](#gestures-quick-tasks). |
| **Menu lingkaran** | Item-item menu lingkaran, berupa delapan nada. |
| **Penampil braille terhubung**, **Penampil braille terputus**, **Perintah braille gagal**, **Gulir otomatis braille aktif**, **Gulir otomatis braille nonaktif**, dan **Keyboard braille dikalibrasi** | Penampil braille dan keyboard braille. Lihat [](#braille). |
| **Suara kontrol: tombol** hingga **Suara kontrol: item hierarki** | Suara kontrol, satu untuk setiap jenis kontrol. Lihat [](#sound-control-sounds). |

#### Suara navigasi {#sound-navigation-sounds}

SandFly tidak memutar suara saat gerakan dimulai atau berakhir. Sebagai gantinya, suara-suara berikut memberi umpan balik selama navigasi:

- **Kontrol pembacaan berikutnya** dan **Kontrol pembacaan sebelumnya** diputar saat Anda memilih kontrol pembacaan lain dengan gerakan, menu lingkaran, pintasan keyboard, atau keyboard braille.
- Suara gerakan tepi diputar saat jari menyentuh tepi tempat gerakan tepi dimulai (**Gerakan tepi bawah**, berupa ketukan rendah), saat gerakan mencapai tahap pertama (**Gerakan tepi tengah**), dan saat mencapai tahap kedua (**Gerakan tepi atas**). Menggeser kembali ke belakang memutar suara tahap yang dituju jari. Mengangkat jari tidak memutar suara apa pun. Untuk gerakan tepi, lihat [](#gestures).
- **Pindah ke baris berikutnya** diputar saat geseran maju memindahkan fokus ke item pada baris di bawah item yang difokuskan, dan **Pindah ke baris sebelumnya** saat geseran mundur memindahkan fokus ke item pada baris di atasnya. Setiap item daftar merupakan satu baris tersendiri. Item yang berdampingan, seperti ikon di layar utama atau sel dalam tabel, berada pada baris yang sama. Suara ini diputar bersamaan dengan suara fokus, dan getarannya menggantikan getaran fokus. Suara ini tidak diputar saat fokus berpindah ke jendela lain.
- **Kembali ke awal** diputar saat geseran, atau perpindahan per judul, tautan, atau kontrol, melewati item terakhir ke item pertama atau melewati item pertama ke item terakhir, saat **Navigasi** > **Kembali ke awal** aktif. Suara ini diputar bersamaan dengan suara fokus sebagai pengganti **Pindah ke baris berikutnya**, dan getarannya menggantikan getaran fokus. Suara ini tidak diputar saat halaman web kembali ke awal secara otomatis.

#### Suara Tindakan tersedia {#sound-actions-available}

Suara **Tindakan tersedia** diputar pada item dengan tindakan dari aplikasinya, selain tindakan standar, seperti Balas dan Teruskan pada pesan chat di aplikasi perpesanan. Mengaktifkan, menyentuh lama, menggulir, meluaskan, dan tindakan standar lainnya tidak dihitung, sehingga tombol biasa tidak memutar suara **Tindakan tersedia**. Tombol keyboard di layar juga tidak dihitung. Tindakan dari aplikasi ada di kontrol pembacaan **Tindakan** dan di menu SandFly.

Suara ini tidak memiliki getaran bawaan. Tema suara dapat memberinya getaran.

**Panjang respons** > **Tindakan tersedia** mengatur kapan suara ini diputar:

- **Putar suara saat difokuskan**: setelah suara fokus. Setelan default. Getaran yang diberikan tema untuk suara ini diputar menggantikan getaran fokus.
- **Putar suara setelah ucapan**: setelah deskripsi item selesai diucapkan sampai akhir. Jika Anda berpindah sebelum ucapan selesai, suara tidak diputar. Saat ucapan nonaktif atau dibisukan oleh skrip, suara diputar setelah suara fokus.
- **Ucapkan**: SandFly mengucapkan "Tindakan tersedia" setelah item, dan suara tidak diputar. Lihat [](#verbosity-items).
- **Nonaktif**: suara tidak diputar dan tidak ada yang diucapkan.

#### Ketukan saat menggulir {#sound-scroll-ticks}

Saat Anda menggulir daftar dengan dua jari, SandFly memutar ketukan ringan untuk setiap item yang terlewati, sehingga seretan lambat berdetak pelan dan seretan cepat berdetak cepat. Di daftar yang tidak melaporkan itemnya, ketukan diputar setiap 48 dp pergeseran. Ketukan pertama diputar segera setelah seretan mencapai aplikasi. Suara gulir diputar bersamaan dengan ketukan, paling sering setiap 250 milidetik, dan nadanya makin tinggi dari atas daftar ke bawah. Guliran yang dilakukan SandFly hanya memutar suara gulir.

Selama media diputar, guliran yang tidak dilakukan jari tidak memutar suara gulir. Selama aplikasi memutar audio lain, seperti pesan suara, atau merekam dari mikrofon di luar panggilan, guliran yang dilakukan aplikasi itu sendiri tidak memutar suara gulir; guliran dari perintah SandFly tetap memutarnya. Selama tombol yang memulai perekaman ditahan dengan ketuk dua kali lalu tahan, guliran tidak memutar suara.

### Menonaktifkan suara dan getaran satu per satu {#sound-individual}

**Suara dan getaran** > **Suara dan getaran satu per satu** memiliki tombol beralih untuk setiap suara di bawah **Suara**, dan untuk setiap getaran di bawah **Getaran**. Semua tombol beralih aktif secara default. Menonaktifkan suara tidak mematikan getarannya, dan menonaktifkan getaran tidak mematikan suaranya. **Respons suara** dan **Respons getar** tetap dapat menonaktifkan semua suara atau semua getaran sekaligus.

Untuk mendengarkan suara atau merasakan getaran sebelum mengubah tombol beralihnya:

1. Pindahkan fokus ke tombol beralih tersebut.
2. Buka menu tindakan.
3. Pilih **Pratinjau**.

Mengubah tombol beralih tidak memutar suara atau getaran.

Daftar **Getaran** juga memiliki tombol beralih untuk getaran tanpa suara: **Pengumuman**, **Gerakan tepi bergeser kembali**, serta getaran keyboard braille, seperti **Keyboard braille: mengetik karakter** dan **Keyboard braille: tidak ada yang bisa dihapus**. Tombol beralih getaran juga menonaktifkan getaran pengganti dari tema suara.

### Tema suara {#sound-themes}

Tema suara adalah sekumpulan suara dan getaran yang menggantikan bawaan SandFly. Setiap tema juga memiliki setelan **Suara dan getaran kontrol**, **Audio 3D**, dan **Tetap ucapkan jenis kontrol** tersendiri. Suara bawaan adalah tema **SandFly**, dan tema ini tidak dapat dihapus.

**Suara dan getaran** > **Tema suara** memiliki bagian berikut:

- **Buat tema baru**: membuat tema baru. Lihat [](#sound-themes-create).
- **Tema terinstal**: setiap tema yang terinstal. Tema yang sedang dipakai menampilkan "Digunakan" pada ringkasannya. Pilih sebuah tema untuk membuka setelannya. Lihat [](#sound-themes-manage).
- **Instal tema**: **Dari file**, **Dari tautan**, **Direktori SandFly**, dan **Dari sebuah sumber**. Lihat [](#sound-themes-install).
- **Pembaruan**: **Perbarui tema suara secara otomatis**, **Periksa pembaruan**, dan pembaruan yang menunggu. Lihat [](#sound-themes-updates).

#### Menginstal tema suara {#sound-themes-install}

File tema berbentuk file ZIP. Instal tema dengan salah satu cara berikut:

- **Dari file**: pilih file tema melalui pemilih file sistem.
- **Dari tautan**: masukkan atau tempel tautan ke file tema, atau ke repositori GitHub yang berisi tema, lalu pilih **Instal**. Tautan harus diawali `https`.
- **Direktori SandFly**: tema yang diunggah pengguna SandFly. Pilih sebuah tema, lalu **Instal**, **Ulasan** (lihat [](#scripts-directory-reviews)), atau **Laporkan** untuk mengirim alasan ke developer SandFly. **Telusuri** mencari tema menurut nama, penulis, atau pengunggah. **Kategori**, **Urutkan menurut**, masuk ke akun, unggahan, kategori unggahan, **Unggahan Anda**, dan **Notifikasi ulasan** bekerja seperti pada skrip; lihat [](#scripts-directory).
- **Dari sebuah sumber**: daftar repositori di GitHub, GitLab, Codeberg, Gitea, atau Bitbucket. Pilih **Tambahkan sumber** dan masukkan alamat repositori, seperti `github.com/owner/repository`. Pilih sebuah sumber untuk melihat file temanya. Memilih file tema akan menginstal tema tersebut. Daftar ini diawali dengan repositori tema SandFly. **Hapus sumber** menghapus sumber dari daftar. Tema yang sudah diinstal dari sumber itu tetap terinstal.
- Buka file tema dengan SandFly dari pengelola file atau unduhan browser, atau bagikan file tema atau tautan ke SandFly dari aplikasi lain, lalu pilih **Instal tema suara**.

Sebelum menginstal, SandFly menampilkan penulis, deskripsi, jumlah suara dan getaran, lisensi, serta file apa pun yang dilewati. **Instal dan gunakan** menginstal tema sekaligus memakainya. **Instal** hanya menginstal tema, dan tema saat ini tetap dipakai. Tema baru menggantikan tema terinstal yang bernama sama.

Catatan: Jam tangan tidak memiliki pemilih file. Di jam tangan, instal tema melalui tautan. **Dari sebuah sumber** hanya tersedia di ponsel.

#### Memilih dan mengelola tema {#sound-themes-manage}

1. Buka **Suara dan getaran** > **Tema suara**.
2. Di bawah **Tema terinstal**, pilih sebuah tema. Setelannya terbuka:
   - **Gunakan tema ini**: beralih ke tema ini beserta setelan suara kontrolnya. Tidak ditampilkan untuk tema yang sedang digunakan.
   - **Suara dan getaran kontrol**, **Audio 3D**, dan **Tetap ucapkan jenis kontrol**: setelan suara kontrol tema ini. Lihat [](#sound-control-sounds).
   - **Suara**: suara dalam tema ini. Lihat [](#sound-themes-replace).
   - **Tentang tema ini**: menampilkan penulis, deskripsi, jumlah suara dan getaran, lisensi, dan situs web.
   - **Simpan sebagai file tema**: menyimpan tema sebagai file ZIP yang dapat Anda bagikan.
   - **Tetapkan versi**: menetapkan versi di `theme.json` tema, seperti `1.2`.
   - **Unggah ke direktori SandFly**: mengunggah tema. Tema tanpa versi meminta versi lebih dulu. Tema dikenali dari namanya: akun pertama yang mengunggah sebuah nama menjadi pemiliknya, dan setiap unggahan memerlukan versi yang lebih tinggi. Tema dengan suara yang sama dengan tema yang sudah ada di direktori ditolak, walaupun namanya berbeda.
   - **Hapus**: menghapus tema. Tidak tersedia untuk tema **SandFly**.

Anda dapat mengubah setelan tema yang tidak sedang digunakan dan mendengarkan suaranya, tanpa mengganti tema yang sedang digunakan. Menu tindakan setiap tema di daftar memiliki **Gunakan tema ini**, **Suara**, **Simpan sebagai file tema**, dan **Hapus**.

#### Memperbarui tema suara {#sound-themes-updates}

Sekali sehari, SandFly memeriksa versi baru tema yang diinstal dari direktori SandFly atau dari sebuah sumber. Sebuah tema lebih baru jika `version` di `theme.json`-nya lebih tinggi. Untuk memeriksa sekarang, buka **Tema suara** > **Periksa pembaruan**.

Jika **Perbarui tema suara secara otomatis** aktif, SandFly menginstal versi baru tanpa bertanya. Tema yang sedang digunakan tetap digunakan, dengan setelan dari versi baru. Jika setelan ini nonaktif, versi baru dicantumkan di bawah **Pembaruan**; pilih salah satunya untuk membuka dialog instal. Tema yang diinstal dari file atau tautan tidak diperbarui.

#### Mengganti satu suara {#sound-themes-replace}

Anda dapat mengganti suara mana pun dari sebuah tema dengan file suara lain. Untuk mengganti suara tanpa menginstal tema, gunakan tema **SandFly**.

1. Buka **Suara dan getaran** > **Tema suara**.
2. Pilih sebuah tema, lalu **Suara**.
3. Pilih sebuah suara. Judul dialog menampilkan nama suara dan nama filenya, seperti "Klik (tick)".
4. Pilih salah satu opsi berikut:
   - **Pilih file suara**: membuka pemilih file. Ukuran file suara maksimal 5 MB, dalam format WAV, OGG, MP3, atau FLAC.
   - **Pilih dari folder**: menampilkan daftar file suara dan subfolder dari sebuah folder. Saat pertama kali dipakai, pemilih folder terbuka agar Anda dapat memilih foldernya. Lihat [](#sound-themes-folder).
   - **Ganti folder**: membuka pemilih folder untuk memilih folder lain bagi **Pilih dari folder**. Ditampilkan setelah folder dipilih.
   - **Dengarkan**: memutar suara tersebut.
   - **Tanpa suara**: tidak memutar suara untuk peristiwa tersebut.
   - **Gunakan suara SandFly**: kembali ke suara bawaan.

Ringkasan setiap suara menampilkan **Suara SandFly**, **Suara tema**, atau **Tanpa suara**. **Buka kunci** tidak memiliki suara bawaan, jadi menampilkan **Tanpa suara** sampai Anda memilih file suaranya. Tindakan yang sama tersedia di menu tindakan setiap suara, yaitu **Dengarkan**, **Setel ke tanpa suara**, **Gunakan suara SandFly**, dan **Pilih file suara**. **Gunakan suara SandFly untuk semua** menghapus semua suara tema dan memakai suara bawaan.

Daftar suara ini juga memuat suara di luar **Suara dan getaran satu per satu**: **Perubahan volume**, diputar pada setiap langkah perubahan volume saat **Umpan balik perubahan volume** disetel ke nada (lihat [](#buttons)), dan suara pengetikan keyboard braille, diputar saat **Suara pengetikan** aktif di setelan keyboard braille (lihat [](#braille)).

#### Suara untuk peristiwa lainnya {#sound-themes-event-sounds}

Di bawah suara bawaan, **Suara** mencantumkan peristiwa tanpa suara bawaan. Peristiwa ini hanya memutar suara pilihan Anda atau suara dari tema, sehingga tidak ada yang berubah sebelum Anda memilih suaranya. Ringkasannya menampilkan **Tanpa suara** atau **Suara tema**. **Tanpa suara** menghapus suaranya. Peristiwa ini tidak memiliki getaran dan tidak memiliki tombol beralih di **Suara dan getaran satu per satu**.

- **Mengetik**: **Karakter diketik**, **Huruf kapital diketik**, **Spasi diketik**, **Baris baru diketik**, **Karakter diketik di kolom sandi**, dan **Karakter dihapus**. Suara ini diputar untuk setiap keyboard, baik di layar maupun fisik, kecuali keyboard braille, karena keyboard braille memiliki suara pengetikan khusus. Kata yang diganti keyboard, seperti koreksi atau saran, tidak memutar suara pengetikan. Selama **Karakter diketik di kolom sandi** diputar, SandFly tidak mengucapkan "butir" untuk setiap karakter yang diketik di kolom sandi.
- **Pengeditan teks**: **Teks dihapus**, saat lebih dari satu karakter dihapus sekaligus, serta **Teks dipotong**, **Teks disalin**, dan **Teks ditempel**, untuk perintah **Potong**, **Salin**, dan **Tempel** SandFly.
- **Berpindah dalam teks**: **Pindah per karakter**, **Pindah per kata**, **Pindah per baris**, dan **Pindah per paragraf**. Di kolom teks yang sedang diedit, suara ini diputar sebagai pengganti **Kursor dipindahkan**.
- **Item yang difokuskan**: **Judul**, **Teks tebal** dan **Teks miring** (teks yang memiliki bagian tebal atau miring), **Item nonaktif**, **Dicentang** dan **Tidak dicentang** (kotak centang dan tombol pilihan), **Tombol beralih aktif** dan **Tombol beralih nonaktif** (tombol beralih dan tombol pengalih), serta **Item pertama dalam daftar** dan **Item terakhir dalam daftar**. Suara ini diputar bersamaan dengan suara fokus. **Dicentang**, **Tidak dicentang**, **Tombol beralih aktif**, dan **Tombol beralih nonaktif** juga diputar saat klik mengubah statusnya, dan saat ubin setelan cepat melaporkan status barunya setelah diklik. Item terakhir dalam daftar hanya dihitung jika aplikasi memberikan jumlah itemnya.
- **Perubahan layar**: **Dialog terbuka**, **Pop-up terbuka** dan **Pop-up tertutup**, untuk menu pop-up, daftar tarik-turun, dan opsi aplikasi di layar utama, **Diluaskan** dan **Diciutkan**, saat klik meluaskan atau menciutkan item, serta **Progres selesai**, saat bilah progres yang diikuti SandFly mencapai 100%. **Pop-up tertutup** hanya diputar untuk pop-up yang memiliki jendela terpisah. Pop-up keyboard di layar tidak memutar keduanya. Saat **Suara dan getaran** > **Suara dialog dan pop-up menggantikan Perubahan jendela** aktif, perubahan jendela yang memutar **Dialog terbuka**, **Pop-up terbuka**, atau **Pop-up tertutup** tidak memutar suara **Perubahan jendela**.
- **SandFly**: **SandFly aktif** dan **SandFly nonaktif**, **Ucapan aktif** dan **Ucapan nonaktif** (perintah **Aktifkan atau nonaktifkan ucapan**), **Sentuhan langsung aktif** dan **Sentuhan langsung nonaktif**, **Terjemahan otomatis aktif** dan **Terjemahan otomatis nonaktif** (kontrol pembacaan **Terjemahan otomatis**), serta **Ucapan diterjemahkan**, saat terjemahan otomatis menerjemahkan ucapan atau notifikasi.

#### Memilih suara dari folder {#sound-themes-folder}

**Pilih dari folder** menampilkan isi satu folder di ponsel. Pilih sebuah suara, lalu **Pilih dari folder**. Pertama kali, pilih folder di pemilih folder.

Daftar menampilkan subfolder terlebih dahulu, lalu file suara, masing-masing diurutkan menurut nama. Hingga 2.000 entri ditampilkan per folder.

- File diputar saat mendapat fokus aksesibilitas, dan berhenti saat fokus berpindah dari file itu.
- Pilih sebuah file untuk menggunakannya sebagai suara tersebut.
- Pilih sebuah subfolder untuk menampilkan isinya. **Folder induk** atau Kembali membawa Anda ke folder di atasnya.

Jika folder dihapus atau SandFly tidak dapat lagi membacanya, pemilih folder akan terbuka kembali.

#### Membuat tema suara {#sound-themes-create}

1. Buka **Suara dan getaran** > **Tema suara**.
2. Pilih **Buat tema baru**.
3. Masukkan **Nama**. Nama harus berbeda dari nama tema yang sudah terinstal. **Deskripsi**, **Penulis**, **Versi**, dan **Situs web** bersifat opsional.
4. Pilih **Oke**. Tema terbuka dalam bentuk daftar suaranya.
5. Atur **Suara dan getaran kontrol**, **Audio 3D**, dan **Tetap ucapkan jenis kontrol**, lalu pilih file suara untuk setiap suara yang ingin Anda ganti.
6. Pilih **Simpan** untuk menyimpan tema dan langsung menggunakannya. Pilih **Simpan sebagai file tema** untuk menyimpan tema sebagai file ZIP tanpa menggunakannya.

Untuk keluar tanpa menyimpan, kembali lalu pilih **Buang**. **Lanjutkan mengedit** membawa Anda kembali ke tema. Jika Anda tidak mengubah **Suara dan getaran kontrol** dan tema yang disimpan berisi suara kontrol, setelan ini diaktifkan secara otomatis.

#### File tema {#sound-themes-files}

File tema adalah file ZIP berisi file `theme.json` dan file suara dalam satu folder. Folder ini boleh berada di dalam folder lain di file ZIP, seperti pada file ZIP buatan GitHub dari sebuah repositori. Karena itu, repositori GitHub dengan `theme.json` dan file suara di tingkat teratas langsung valid sebagai tema. File ZIP berisi suara tanpa `theme.json` juga dapat diinstal, dengan nama file sebagai nama tema.

- Namai setiap file suara sesuai suara yang digantikannya, diikuti ekstensi formatnya, seperti `focus.wav` atau `tick.ogg`. Dialog setiap suara di **Suara** menampilkan nama filenya. Tema hanya perlu menyertakan suara yang ingin diubah.
- Format WAV, OGG, MP3, FLAC, M4A, AAC, dan Opus didukung, masing-masing hingga 5 MB dan maksimal 50 MB untuk keseluruhan tema. File yang tidak dapat diputar Android dilewati saat instalasi.
- `theme.json` dapat mengatur nama, penulis, deskripsi, lisensi, dan situs web tema, setelan suara kontrolnya, suara yang disetel tanpa suara, serta getaran. Satu getaran dapat memiliki hingga tiga bentuk untuk ketiga jenis getaran.
- File lisensi dan readme, seperti `LICENSE.txt` atau `README.md`, disimpan bersama tema. File lainnya dilewati.

Untuk format file lengkap beserta seluruh nama suara dan getaran, lihat [Tema suara](https://github.com/aaron-gh/SandFly/blob/master/themes.md).

### Suara dan getaran kontrol {#sound-control-sounds}

Saat suara kontrol aktif, kontrol yang difokuskan memutar suara dan getaran sesuai jenisnya, menggantikan suara dan getaran fokus. SandFly juga tidak mengucapkan jenis kontrol, seperti "tombol". Ada suara untuk tombol, kotak centang (termasuk tombol beralih dan tombol pengalih), tombol pilihan, kolom teks, daftar tarik-turun, penggeser, bilah progres, gambar, jam, tab, item menu, dan item daftar. Di halaman web, ada juga suara untuk tautan dan item hierarki.

Untuk mengaktifkan suara kontrol:

1. Buka **Suara dan getaran** > **Tema suara**.
2. Pilih tema yang sedang digunakan, lalu aktifkan **Suara dan getaran kontrol**. Setelan ini nonaktif secara default.

Setelan setiap tema:

- **Suara dan getaran kontrol**: memutar suara dan getaran kontrol.
- **Audio 3D**: kapan suara kontrol diputar sesuai posisi kontrol di layar. Lihat [](#sound-3d-audio).
- **Tetap ucapkan jenis kontrol**: tetap mengucapkan jenis kontrol setelah suaranya diputar. Aktif secara default untuk tema **SandFly**, dan nonaktif untuk tema lain kecuali tema menentukan lain.

Item yang bukan kontrol, seperti satu baris di Setelan, memutar suara kontrol pertama di dalamnya, seperti tombol beralih baris tersebut. Jika tidak ada kontrol di dalamnya, item memutar suara sesuai jenisnya, seperti item daftar. Tombol keyboard di layar tetap menggunakan suara fokus. Getaran kontrol tetap bergetar meski **Respons suara** nonaktif, sehingga Anda dapat membedakan kontrol lewat getaran. Jenis kontrol yang suaranya dinonaktifkan di **Suara dan getaran satu per satu**, atau disetel tanpa suara oleh tema, memutar suara fokus, dan SandFly mengucapkan jenis kontrolnya.

Setiap tema menyimpan setelan suara kontrol masing-masing, jadi mengganti tema juga mengganti setelan suara kontrol.

#### Audio 3D {#sound-3d-audio}

Suara kontrol diputar dari posisi kontrol di layar: dari sebelah kiri untuk kontrol di sisi kiri, dan lebih tinggi untuk kontrol di dekat bagian atas. Dengan audio 3D, suara memakai pengukuran cara kepala menerima suara dari berbagai arah. Tanpa audio 3D, suara hanya berpindah antara kiri dan kanan.

**Audio 3D** memiliki pilihan berikut:

- **Dengan headphone**: default. Audio 3D diputar saat audio SandFly dikirim ke headphone berkabel atau USB, headset atau headphone Bluetooth, atau alat bantu dengar. Di Android 13 dan lebih baru, SandFly memeriksa tujuan pemutaran audionya, sehingga speaker Bluetooth atau sistem mobil yang terhubung tetapi tidak memutar audio SandFly tidak dihitung. Di versi lebih lama, semua headphone yang terhubung dihitung.
- **Selalu**: audio 3D juga diputar di speaker ponsel.
- **Tidak pernah, hanya kiri dan kanan**: suara hanya berpindah antara kiri dan kanan.
- **Dengan headphone, di tengah jika tanpa headphone**: audio 3D saat memakai headphone, seperti **Dengan headphone**. Di speaker ponsel dan output lainnya, suara diputar dari tengah, tanpa berpindah antara kiri dan kanan.

### Setelan output audio {#sound-audio-output}

**Output audio** di setelan SandFly memiliki setelan berikut:

- **Perangkat output audio**: tempat ucapan dan suara diputar. Lihat [](#sound-output-device).
- **Ubah output dengan perangkat ini**: perangkat output yang memindahkan audio SandFly ke output lain saat terhubung. Lihat [](#sound-speaker-devices).
- **Output dengan perangkat ini**: tempat audio SandFly diputar saat salah satu perangkat output tersebut terhubung. Lihat [](#sound-speaker-devices).
- **Speaker saat jauh dari telinga**: mengalihkan panggilan antara speaker telinga dan speaker. Lihat [](#sound-calls).
- **Pertahankan ucapan di ponsel saat mentransmisikan layar**: lihat [](#sound-casting).
- **Reset audio aksesibilitas setelah panggilan**: lihat [](#sound-calls).
- **Saluran audio SandFly**: volume yang digunakan oleh ucapan dan suara. Lihat [](#sound-speech-volume).
- **Pengecilan volume audio**: lihat [](#sound-ducking).
- **Tingkat pengecilan volume audio**: lihat [](#sound-ducking).
- **Jaga perangkat Bluetooth tetap aktif** dan **Tingkat derau untuk menjaga tetap aktif**: lihat [](#sound-bluetooth-keep-awake).
- **Audio latensi rendah**: lihat [](#sound-low-latency).

### Memilih perangkat output audio {#sound-output-device}

**Output audio** > **Perangkat output audio** menentukan tempat ucapan dan suara SandFly diputar:

- **Default sistem**: default. Android yang memilih outputnya.
- **Speaker ponsel**: speaker ponsel, termasuk saat headphone Bluetooth atau berkabel sedang terhubung.
- Perangkat terhubung berdasarkan namanya, seperti perangkat Bluetooth, berkabel, USB, atau alat bantu dengar. Daftar ini menampilkan perangkat yang terhubung saat ini.

Perangkat Bluetooth yang Anda pilih menerima audio melalui perutean Android, sama seperti **Default sistem**, sehingga perangkat tidak beralih ke mode panggilan. Jika Android merutekan audio ke perangkat lain sementara perangkat Bluetooth pilihan Anda terhubung, audio tetap diputar di perangkat lain tersebut. Perangkat berkabel, USB, dan alat bantu dengar menerima audio secara langsung.

Pilihan tetap tersimpan saat perangkat tersambung atau terputus dan saat aplikasi lain mulai memutar audio. Saat perangkat pilihan tidak terhubung, setelan menampilkan namanya diikuti "(terputus)", dan audio mengikuti perutean Android hingga perangkat terhubung kembali. Selama panggilan telepon, dan saat aplikasi lain menggunakan mikrofon untuk panggilan atau asisten suara, Android yang memilih outputnya.

Kontrol pembacaan **Perangkat output audio** mengubah setelan ini dengan geser ke atas atau ke bawah. Lihat [](#sound-reading-controls).

### Mengubah output dengan perangkat tertentu {#sound-speaker-devices}

**Output audio** > **Ubah output dengan perangkat ini** mencantumkan output Bluetooth, berkabel, dan USB yang terhubung sekarang atau pernah terhubung saat SandFly aktif. Saat perangkat yang Anda centang terhubung, SandFly memutar ucapan dan suara di output yang disetel pada **Output dengan perangkat ini**, apa pun pilihan pada **Perangkat output audio**. Misalnya, centang speaker Bluetooth agar ucapan tetap terdengar di ponsel sementara musik diputar di speaker, dan biarkan earbud tidak dicentang agar ucapan tetap masuk ke earbud.

Perangkat dicantumkan berdasarkan namanya, sehingga dua perangkat bernama sama menjadi satu pilihan. Sebelum ada perangkat yang terhubung, setelan menampilkan "Belum ada perangkat Bluetooth atau kabel yang terhubung".

**Output audio** > **Output dengan perangkat ini** mengatur tempat ucapan dan suara diputar saat perangkat yang dicentang terhubung:

- **Speaker ponsel**: default.
- **Headphone berkabel**: headphone berkabel atau USB, atau perangkat audio USB. Misalnya, centang speaker Bluetooth lalu pilih **Headphone berkabel** agar ucapan terdengar di earphone berkabel sementara musik diputar di speaker.
- Perangkat terhubung berdasarkan namanya. Daftar ini menampilkan perangkat yang terhubung saat ini, kecuali perangkat yang dicentang dan perangkat berkabel.

Saat output yang dipilih tidak terhubung, ucapan dan suara diputar di speaker ponsel. Perangkat Bluetooth yang Anda pilih menerima audio melalui perutean Android, sama seperti pada **Perangkat output audio**. Setelan ini tidak tersedia hingga ada perangkat yang dicentang di **Ubah output dengan perangkat ini**.

### Memilih saluran audio SandFly {#sound-speech-volume}

**Output audio** > **Saluran audio SandFly** mengatur volume yang digunakan oleh ucapan dan suara SandFly:

- **Volume aksesibilitas**: default.
- **Volume media**.
- **Volume dering**: ucapan diputar sebagai nada dering. Ucapan tetap di ponsel saat media ditransmisikan ke perangkat lain, dapat diputar di speaker ponsel saat headphone terhubung, dan menjadi senyap saat pendering disetel senyap.
- **Volume panggilan, speaker telinga**: ucapan diputar seperti panggilan, melalui speaker telinga saat tidak ada headset yang terhubung.

Saat **Perangkat output audio** mengirim audio ke speaker ponsel atau ke perangkat berkabel, USB, atau alat bantu dengar, ucapan menggunakan volume aksesibilitas.

Saat ucapan tidak menggunakan volume aksesibilitas, Android memutar suara aksesibilitas aplikasi lain, seperti nada pengetikan suara, dengan volume media.

Kontrol pembacaan **Saluran audio SandFly** beralih di antara volume-volume ini, dan kontrol pembacaan **Volume aksesibilitas** mengubah volume aksesibilitas. Lihat [](#sound-reading-controls).

Perintah **Ucapan di speaker telinga**, di kategori perintah **Ucapan**, mengubah **Saluran audio SandFly** ke **Volume panggilan, speaker telinga**, lalu kembali ke volume sebelumnya, atau ke **Volume aksesibilitas** jika volume sebelumnya tidak diketahui. SandFly mengumumkan volume tujuan peralihan. Perintah ini tidak memiliki gerakan secara default; lihat [](#gestures-change). Perintah ini hanya mengubah tempat ucapan dan suara SandFly diputar, bukan audio aplikasi lain.

### Mengecilkan audio lain saat SandFly berbicara {#sound-ducking}

**Output audio** > **Pengecilan volume audio** mengecilkan volume audio lain, seperti musik, saat SandFly berbicara. Setelan ini aktif secara default. Kontrol pembacaan **Pengecilan volume audio** dan perintah **Pengecilan volume audio**, di grup perintah **Ucapan**, mengaktifkan dan menonaktifkannya.

**Output audio** > **Tingkat pengecilan volume audio** mengatur seberapa jauh audio lain dikecilkan:

- **Default sistem** (default): Android mengecilkan audio lain sebesar nilai tetapnya sendiri. Beberapa aplikasi menjeda audio sebagai gantinya.
- **Volume media 90%** hingga **Volume media 5%**: selama media diputar dan SandFly berbicara, SandFly mengecilkan volume media ke persentase itu dari volumenya, lalu mengembalikannya 0,5 detik setelah ucapan berakhir. Volume media tetap minimal satu langkah. Jika Anda atau aplikasi mengubah volume media selama volume dikecilkan, volume baru itu dipertahankan. Jika SandFly berhenti selama volume dikecilkan, SandFly mengembalikan volume saat dimulai lagi, kecuali volumenya sudah berubah. Selama **Saluran audio SandFly** disetel ke **Volume media**, pengecilan volume Android yang dipakai, karena mengecilkan volume media juga akan mengecilkan ucapan. Lihat [](#sound-speech-volume).

Agar audio lain tetap pada volumenya, nonaktifkan **Pengecilan volume audio**.

Audio lain tetap pada volumenya saat ucapan SandFly diputar di output lain, misalnya ucapan di speaker ponsel saat musik diputar di speaker Bluetooth. Lihat [](#sound-output-device) dan [](#sound-speaker-devices).

### Audio latensi rendah {#sound-low-latency}

**Output audio** > **Audio latensi rendah** memutar suara dan ucapan SandFly melalui jalur audio tercepat di perangkat sehingga mulai terdengar lebih cepat. Setelan ini aktif secara default di ponsel dan tablet, serta nonaktif secara default di jam tangan. Jika ucapan atau suara terputus-putus atau terdengar tidak normal, nonaktifkan setelan ini.

- Ucapan menggunakan jalur cepat di Android 11 dan lebih baru. Di versi lebih lama, hanya suara yang menggunakannya.
- Ucapan diputar dengan cara biasa selama panggilan, sesaat setelah panggilan dimulai atau berakhir, saat aplikasi merekam dengan mikrofon, serta pada mesin ucapan yang memutar audionya tanpa melalui SandFly. Selama panggilan berdering, ucapan menggunakan jalur cepat, sehingga tidak diputar di speaker telinga.
- Melanjutkan ucapan dari tengah kata setelah jeda memerlukan **Audio latensi rendah**. Lihat [](#speech-pause). Jika **Audio latensi rendah** nonaktif, efek ucapan hanya berfungsi pada perangkat yang mendukungnya sebagai efek audio. Lihat [](#voice-effects).

### Menjaga perangkat Bluetooth tetap aktif {#sound-bluetooth-keep-awake}

Beberapa headphone dan speaker Bluetooth mematikan audionya setelah beberapa saat tanpa suara, sehingga awal ucapan berikutnya terpotong selama audionya menyala kembali. **Output audio** > **Jaga perangkat Bluetooth tetap aktif** memutar trek yang hampir senyap saat ucapan SandFly diputar di perangkat Bluetooth, sehingga audio perangkat tetap menyala:

- **Nonaktif**: default.
- **30 detik**, **1 menit**, **5 menit**, atau **15 menit**: trek diputar selama waktu tersebut setelah ucapan atau suara SandFly terakhir. Ucapan atau suara berikutnya memutar trek kembali.
- **Selalu saat terhubung**: trek diputar sepanjang waktu selama audio SandFly diarahkan ke perangkat Bluetooth yang terhubung.

Trek diputar sebagai audio media, pada volume media. Trek berhenti saat media dipindahkan ke output lain, selama panggilan, dan saat aplikasi merekam dengan mikrofon. Trek ini tidak mengecilkan audio lain. SandFly tidak menganggapnya sebagai media yang sedang diputar: kondisi **Pemutaran media** pada aturan, **Saat media diputar** untuk notifikasi, dan tombol volume berfungsi seperti tanpa trek ini. Android dan aplikasi lain menganggapnya sebagai media yang sedang diputar, sehingga saat layar mati, tombol volume mengubah volume media selama trek diputar.

**Output audio** > **Tingkat derau untuk menjaga tetap aktif** menentukan apa yang diputar trek: **Senyap**, default, atau derau pelan pada -90 hingga -50 dBFS. Beberapa perangkat menganggap audio yang sangat pelan sebagai senyap dan tetap mematikan audionya. Untuk perangkat seperti itu, pilih tingkat yang lebih tinggi. Mulailah dari -90 dBFS dan pilih tingkat berikutnya hingga ucapan terdengar dari awal. Setelan ini ditampilkan selama **Jaga perangkat Bluetooth tetap aktif** tidak **Nonaktif**.

Selama trek diputar, ponsel menjaga koneksi audionya ke perangkat tetap terbuka. Headphone yang terhubung ke dua perangkat sekaligus tetap terhubung ke ponsel dan mungkin tidak beralih ke audio dari perangkat lainnya. Koneksi yang terbuka ini menggunakan lebih banyak baterai di ponsel dan di perangkat, terutama dengan **Selalu saat terhubung**.

### Mempertahankan ucapan di ponsel saat mentransmisikan layar {#sound-casting}

**Output audio** > **Pertahankan ucapan di ponsel saat mentransmisikan layar** mencegah transmisi layar dan pencerminan layar mengirim ucapan serta suara SandFly ke TV atau speaker. Rekaman layar pun tidak menyertakan audio SandFly. Setelan ini nonaktif secara default. Memerlukan Android 10 atau lebih baru.

### Panggilan {#sound-calls}

**Output audio** memiliki dua setelan untuk panggilan.

**Speaker saat jauh dari telinga** mengalihkan panggilan ke speaker saat Anda menjauhkan ponsel dari telinga, dan kembali ke speaker telinga saat ponsel didekatkan ke telinga. Setelan ini nonaktif secara default dan memerlukan Android 12 atau lebih baru. Fitur ini hanya bekerja saat SandFly aktif dan tidak dijeda, dan hanya memindahkan panggilan antara speaker telinga dan speaker: headset Bluetooth dan berkabel tetap digunakan. Panggilan yang dimulai saat ponsel jauh dari telinga langsung dialihkan ke speaker.

Setelan ini memerlukan izin yang tidak diberikan Android kepada pembaca layar. Sebelum izin diberikan, ringkasan setelan menampilkan perintah pemberi izin. Berikan izin dengan salah satu cara berikut:

- Saat Shizuku berjalan, aktifkan setelan ini. SandFly memberikan izin melalui Shizuku. Lihat [](#updates).
- Jalankan perintah dari ringkasan dengan adb. Untuk menyalinnya, buka menu tindakan pada setelan ini, lalu pilih **Salin perintah**. Setelah itu kembali ke **Output audio**. Tanpa Shizuku, tombol beralih tidak tersedia hingga izin diberikan.

SandFly menggunakan sensor jarak untuk mendeteksi ponsel di dekat telinga Anda.

**Reset audio aksesibilitas setelah panggilan** mengembalikan audio SandFly dari speaker telinga saat Android membiarkan audio aksesibilitas tertinggal di speaker telinga setelah panggilan berakhir, seperti panggilan di aplikasi perpesanan. Setelan ini nonaktif secara default, memerlukan Android 13 atau lebih baru, dan dijalankan melalui Shizuku atau root. Mengaktifkannya akan meminta Shizuku mengizinkan SandFly. Tanpa Shizuku, ringkasannya menampilkan perintah adb untuk menyetel ulang audio satu kali. Untuk menyalinnya, buka menu tindakan pada setelan ini, lalu pilih **Salin perintah**. Perintah ini tidak berfungsi di semua perangkat.

### Kontrol pembacaan untuk suara dan volume {#sound-reading-controls}

Kontrol pembacaan berikut mengubah setelan suara dan volume dengan geser ke atas atau ke bawah. Tambahkan melalui **Kontrol pembacaan**. Lihat [](#commands).

- **Perangkat output audio**: beralih di antara pilihan pada **Perangkat output audio**.
- **Saluran audio SandFly**: beralih di antara pilihan pada **Saluran audio SandFly**.
- **Pengecilan volume audio**: mengaktifkan atau menonaktifkan **Pengecilan volume audio**.
- **Volume aksesibilitas**: menaikkan atau menurunkan volume aksesibilitas.
- **Volume media**, **Volume panggilan**, **Volume dering**, **Volume notifikasi**, dan **Volume alarm**: menaikkan atau menurunkan masing-masing volume satu langkah dan mengucapkan nilai volume barunya. Mengubah volume dering atau notifikasi ke atau dari mode senyap memerlukan **Akses Jangan Ganggu**.
- **Mode suara**: menyetel pendering ke suara, getar, atau bisu. Mengaktifkan atau menonaktifkan mode bisu memerlukan **Akses Jangan Ganggu**.

Perintah **Aktifkan atau nonaktifkan Jangan Ganggu**, di **Tindakan sistem**, mengaktifkan atau menonaktifkan Jangan Ganggu dan mengucapkan "Jangan Ganggu aktif" atau "Jangan Ganggu nonaktif". Perintah ini tidak memiliki gerakan secara default dan memerlukan **Akses Jangan Ganggu**. Tanpa akses ini, SandFly membuka setelan tempat Anda dapat memberikannya. Lihat [](#commands).
