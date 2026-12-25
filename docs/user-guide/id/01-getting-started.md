## Memulai {#getting-started}

SandFly adalah pembaca layar untuk Android. SandFly membacakan apa yang ada di layar dengan text-to-speech, memutar suara dan getaran, serta mengubah cara kerja gerakan sentuh agar Anda dapat menggunakan perangkat tanpa melihat layar. SandFly juga dapat menampilkan layar di penampil braille serta menerima masukan dari keyboard braille di layar atau keyboard fisik.

### Perangkat dan versi Android {#getting-started-devices}

SandFly berjalan di:

- Ponsel dan tablet dengan Android 8 atau lebih baru.
- Jam tangan Wear OS. Lihat [](#devices-watch).
- Android TV dan Google TV. Lihat [](#devices-tv).

Beberapa fitur memerlukan versi Android yang lebih baru, dan beberapa memerlukan Shizuku atau root. Shizuku dan root memberi SandFly izin yang hanya diberikan Android melalui adb. Bagian panduan tentang fitur-fitur ini menyebutkan persyaratannya. Lihat [](#updates-shizuku). SandFly Pro adalah langganan yang menambahkan fitur AI. Lihat [](#pro).

### Menginstal SandFly {#getting-started-install}

SandFly diterbitkan sebagai file APK di [halaman rilis SandFly](https://github.com/aaron-gh/SandFly/releases/latest). `sandfly.apk` untuk ponsel, tablet, dan TV, sedangkan `sandfly-wear.apk` untuk jam tangan.

Build pengembangan dan rilis setelah 0.8.0 juga memiliki APK yang lebih kecil untuk setiap jenis prosesor (ABI): `sandfly-arm64-v8a.apk`, `sandfly-armeabi-v7a.apk`, dan `sandfly-x86_64.apk`, serta `sandfly-wear-` diikuti nama yang sama untuk jam tangan. Sebagian besar ponsel menggunakan arm64-v8a. APK untuk ABI lain tidak dapat diinstal.

Untuk menginstal SandFly di ponsel atau tablet:

1. Di ponsel, buka [rilis terbaru](https://github.com/aaron-gh/SandFly/releases/latest) di browser.
2. Unduh `sandfly.apk`.
3. Buka file yang telah diunduh.
4. Jika Android meminta izin, izinkan browser atau pengelola file untuk menginstal aplikasi, lalu kembali dan buka ulang file yang diunduh.
5. Pilih **Instal**.

SandFly terinstal sebagai aplikasi terpisah dengan setelan tersendiri, berdampingan dengan pembaca layar lain di perangkat. Setelah terinstal, SandFly menginstal pembaruannya secara mandiri. Lihat [](#updates).

Catatan: Di Android 13 dan lebih baru, Android dapat memblokir layanan aksesibilitas yang diinstal dari browser atau pengelola file. Jika SandFly tidak dapat diaktifkan di setelan aksesibilitas, buka info aplikasi SandFly di setelan Android, buka menu **Lainnya**, lalu pilih **Izinkan setelan yang dibatasi**. Nama item ini bisa berbeda di beberapa ponsel.

#### Menginstal dari komputer {#getting-started-install-computer}

Halaman [sandfly.dev/install](https://sandfly.dev/install) menginstal SandFly melalui kabel USB dari Chrome atau Edge di komputer, atau dari Chrome di ponsel Android lain dengan adaptor USB OTG. Halaman ini memerlukan **Proses debug USB** yang aktif di **Opsi developer** ponsel; langkah-langkahnya dijelaskan di sana. Halaman ini memiliki opsi berikut (namanya berbahasa Inggris):

- **Install SandFly**, dengan **Stable release** (rilis stabil) atau **Development build** (build pengembangan). Aktif secara default.
- **Remove a newer installed version**: diperlukan untuk beralih dari build pengembangan ke rilis stabil. Opsi ini menghapus setelan dan file unduhan SandFly; untuk menyimpan setelan, ekspor setelan terlebih dahulu. Lihat [](#profiles-export).
- **Grant adb permissions**: memberikan izin yang hanya dapat diberikan Android melalui adb, seperti mengubah setelan aman. Aktif secara default. Lihat [](#updates-adb).
- **Turn on SandFly and turn off other screen readers**: mengaktifkan SandFly dan menonaktifkan pembaca layar lain.
- **Appear installed from Google Play**: sama dengan setelan **Tampak terinstal dari Google Play**. Lihat [](#updates-play-installer).
- **Volume keys shortcut**: **Unchanged** (tidak diubah, default), **SandFly**, atau **Shortcut Menu**, yang menginstal Shortcut Menu, menu untuk mengaktifkan dan menonaktifkan pembaca layar.
- **Turn off USB debugging** dan **Turn off Developer options** setelah penginstalan selesai. Aktif secara default.

Pilih **Connect and install**, lalu izinkan proses debug USB di ponsel.

### Mengaktifkan SandFly {#getting-started-turn-on}

Nonaktifkan pembaca layar lain sebelum Anda mengaktifkan SandFly. Dua pembaca layar yang aktif bersamaan akan sama-sama membacakan layar dan sama-sama menangani gerakan.

1. Buka aplikasi **Setelan** Android.
2. Buka **Aksesibilitas**. Di beberapa ponsel, SandFly berada di subbagian seperti **Aplikasi terinstal** atau **Aplikasi yang didownload**.
3. Pilih **SandFly**.
4. Aktifkan tombol beralih, lalu konfirmasi.

SandFly mengucapkan "SandFly aktif". Pada saat pertama kali, SandFly membuka dialog tata letak gerakan dan tutorial. Lihat [](#getting-started-first-start).

#### Mengaktifkan dan menonaktifkan SandFly dengan pintasan aksesibilitas {#getting-started-shortcut}

Android dapat mengaktifkan dan menonaktifkan SandFly dengan pintasan aksesibilitas, seperti menahan kedua tombol volume selama beberapa detik, atau tombol aksesibilitas. Untuk mengaturnya, buka **Setelan** > **Aksesibilitas** > **SandFly** di setelan Android dan aktifkan pintasan untuk SandFly. Pintasan yang tersedia bergantung pada versi Android dan ponsel.

### Yang terjadi pada saat pertama kali {#getting-started-first-start}

Saat pertama kali SandFly diaktifkan, layar berikut terbuka secara berurutan:

1. Dialog **Pilih gerakan**, di perangkat dengan layar sentuh. Lihat [](#getting-started-gesture-layout).
2. Tutorial SandFly. Lihat [](#getting-started-tutorial).

Jika Anda sebelumnya menggunakan versi SandFly yang lebih lama, SandFly membuka halaman fitur baru dari pembaruan, bukan tutorial. Lihat [](#getting-started-new-features).

Jika Backtalk Aaron terinstal, SandFly terlebih dahulu menyalin setelan dan label khusus Backtalk Aaron. Lihat [](#getting-started-backtalk).

#### Memilih tata letak gerakan {#getting-started-gesture-layout}

Dialog **Pilih gerakan** memiliki dua tombol:

- **Gerakan SandFly**: gerakan default SandFly. Geseran dua jari diteruskan ke aplikasi dan menggulir isi aplikasi.
- **Gerakan VoiceOver**: gerakan yang menyerupai VoiceOver di iPhone. Geseran dua jari menjalankan perintah SandFly, seperti membaca dari bagian atas layar.

Menutup dialog tanpa memilih akan memilih gerakan SandFly. Jika Anda keluar dari dialog dengan Layar utama, dialog terbuka kembali saat SandFly dimulai berikutnya. Setelah Anda memilih, tutorial terbuka dan mengajarkan gerakan dari tata letak pilihan Anda.

Untuk mengubah tata letak nanti, buka **Gerakan** > **Tata letak gerakan**. Lihat [](#gestures).

#### Tutorial SandFly {#getting-started-tutorial}

Tutorial SandFly mengajarkan gerakan dasar melalui pelajaran yang Anda praktikkan langsung di layar. Tutorial ini terbuka saat pertama kali SandFly diaktifkan. Untuk membukanya nanti, buka **Bantuan & masukan** > **Tutorial SandFly**, atau gunakan perintah **Buka tutorial**.

Tutorial ini memiliki 16 pelajaran dalam lima bab:

- **Dasar-dasar**: Selamat datang, Jelajahi dengan sentuhan, Berpindah antaritem, Mengaktifkan item, Menjeda ucapan.
- **Membaca**: Kontrol pembacaan, Judul, Membaca terus-menerus.
- **Kontrol dan teks**: Menggulir daftar, Penggeser, Tindakan, Mengetik.
- **Berpindah-pindah**: Kembali, Layar utama, dan notifikasi, Menu SandFly, Perintah yang berguna.
- **Latihan**: Latihan gerakan.

Setiap pelajaran memberikan satu instruksi, menunggu sampai Anda menjalankan instruksi dengan gerakan, lalu memberikan instruksi berikutnya. Instruksi adalah item pertama setelah nama pelajaran. SandFly mengucapkan setiap instruksi, juga saat audio lain sedang diputar. Jika tidak ada gerakan atau sentuhan selama 25 detik, SandFly mengulang instruksi, paling banyak tiga kali. Instruksi menyebutkan gerakan yang ditetapkan untuk setiap tindakan di setelan gerakan Anda. Jika suatu tindakan tidak memiliki gerakan, instruksi menyebutkannya, dan **Lewati langkah** melanjutkan ke langkah berikutnya.

Saat suatu pelajaran selesai, SandFly menyebutkan gerakan mana yang memulai pelajaran berikutnya dan memindahkan fokus ke **Pelajaran berikutnya**, diikuti nama pelajaran tersebut. Pelajaran terakhir memiliki **Selesaikan tutorial**.

Di dalam pelajaran, gerakan seperti Kembali, Layar utama, aplikasi terbaru, dan notifikasi tidak mengeluarkan Anda dari tutorial. Sebagai gantinya, SandFly mengucapkan tindakan gerakan tersebut. Menonaktifkan ucapan dan menjeda SandFly bekerja dengan cara yang sama. Kembali tetap menutup keyboard dan menu. Untuk memilih pelajaran lain atau keluar dari tutorial, gunakan **Daftar isi**. Daftar isi mencantumkan semua pelajaran, menandai pelajaran yang sudah selesai, dan dapat membuka pelajaran mana pun. **Tutup tutorial** di dalam **Daftar isi** menutup tutorial.

SandFly membuka tutorial secara otomatis hanya saat pertama kali dimulai. Saat Anda membuka tutorial kembali, tutorial dilanjutkan dari pelajaran terakhir Anda. Jika pelajaran tersebut sudah selesai, tutorial dimulai dari pelajaran berikutnya.

Di **Latihan gerakan**, SandFly mengucapkan nama setiap gerakan dan perintahnya tanpa menjalankan perintah. Berpindah ke item berikutnya atau sebelumnya dan mengaktifkan item tetap berfungsi agar Anda dapat mencapai **Akhiri latihan**. Untuk membuka pelajaran ini secara langsung, gunakan **Bantuan & masukan** > **Berlatih gerakan**, atau **Berlatih gerakan** di bagian atas layar **Gerakan**.

Catatan: Tutorial hanya menerima gerakan yang dikenali oleh SandFly. Jika **Kelola gerakan di SandFly** nonaktif di **Setelan developer**, gerakan dikenali oleh Android, dan gerakan navigasi Android dapat mengeluarkan Anda dari tutorial. Pelajaran tentang penggeser dan tindakan memerlukan **Kontrol pembacaan** > **Ubah kontrol pembacaan secara otomatis**, yang aktif secara default.

#### Tutorial keyboard {#getting-started-keyboard-tutorial}

Pada perangkat dengan keyboard fisik dan tanpa layar sentuh, SandFly membuka **Tutorial keyboard SandFly**, bukan tutorial gerakan, saat pertama kali dimulai. Tutorial ini mengajarkan pintasan keyboard dari peta tombol Anda dalam 15 pelajaran, termasuk **Daftar pintasan keyboard**, **Mode penjelajahan** untuk halaman web, dan **Latihan keyboard**. Saat perangkat memiliki layar sentuh sekaligus keyboard fisik, **Tutorial SandFly** membuka dialog berisi **Tutorial gerakan sentuh** dan **Tutorial keyboard**. Lihat [](#keyboards).

Jam tangan dan TV memiliki tutorial khusus. Lihat [](#devices).

#### Halaman fitur baru {#getting-started-new-features}

Setelah pembaruan yang menambahkan fitur, SandFly membuka halaman penjelasan fitur baru saat SandFly dimulai berikutnya. Untuk membacanya kembali, pilih **Fitur-fitur baru di SandFly** di bagian atas layar utama setelan SandFly.

### Gerakan dasar {#getting-started-basics}

Berikut adalah gerakan dari tata letak SandFly. Tata letak VoiceOver menetapkan sebagian gerakan secara berbeda. Untuk melihat semua gerakan default, lihat [](#appendix-gestures). Untuk mengubah gerakan, lihat [](#gestures).

- **Jelajahi dengan sentuhan**: Gerakkan satu jari di layar. SandFly membacakan item di bawah jari Anda.
- **Pindah ke item berikutnya atau sebelumnya**: Geser ke kanan atau geser ke kiri.
- **Aktifkan item**: Ketuk dua kali di mana saja di layar. Ketuk dua kali lalu tahan untuk menyentuh lama item.
- **Gulir**: Geser ke atas atau ke bawah dengan dua jari. SandFly juga menggulir daftar saat Anda menggeser melewati item terakhir di layar.
- **Hentikan ucapan**: Ketuk dengan dua jari. Ketuk lagi dengan dua jari untuk melanjutkan. Ketuk dua kali dengan tiga jari untuk menonaktifkan atau mengaktifkan ucapan.
- **Kontrol pembacaan**: Geser ke bawah dengan tiga jari, atau putar dua jari searah jarum jam di layar, untuk memilih kontrol pembacaan berikutnya, seperti **Kata**, **Judul**, atau **Kecepatan bicara**. Geser ke atas dengan tiga jari, atau putar dua jari berlawanan arah jarum jam, untuk kontrol pembacaan sebelumnya. Lalu geser ke bawah atau ke atas untuk berpindah menurut item yang dipilih atau mengubah setelan yang dipilih. Lihat [](#reading).
- **Menu SandFly**: Ketuk dengan tiga jari, geser ke atas lalu ke kanan, atau geser ke bawah lalu ke kanan. Lihat [](#commands).
- **Kembali**: Geser ke bawah lalu ke kiri, atau gosok dengan dua jari.
- **Layar utama**: Geser ke atas lalu ke kiri, atau geser ke atas dari tepi bawah.
- **Aplikasi terbaru**: Geser ke kiri lalu ke atas.
- **Notifikasi**: Geser ke kanan lalu ke bawah.
- **Telusuri layar**: Geser ke kiri lalu ke bawah.

Untuk cara SandFly membaca dan cara berpindah melalui teks, daftar, dan halaman web, lihat [](#reading) dan [](#web).

### Membuka setelan SandFly {#getting-started-settings}

Untuk membuka setelan SandFly, lakukan salah satu langkah berikut:

- Buka **SandFly** di daftar aplikasi perangkat. Ikon aplikasi membuka setelan baik saat SandFly aktif maupun nonaktif, sehingga Anda dapat mengubah setelan sebelum mengaktifkan SandFly.
- Pilih **Setelan SandFly** di menu SandFly.
- Di setelan Android, buka **Aksesibilitas** > **SandFly** > **Setelan**.

Layar setelan utama mencantumkan layar setelan berikut: Ucapan, Panjang respons, Suara dan getaran, Output audio, Sentuhan, Gerakan, Pintasan keyboard, Tombol volume, Perintah, Kontrol pembacaan, Menu SandFly, Menu kustom, Makro, Perintah suara, Navigasi, Mengetik, Braille, Tampilan, Notifikasi, Terjemahan, Deskripsi gambar dan layar, Layanan AI, SandFly Pro, Remote control, NVDA Remote, Skrip, Label khusus, Penanda tempat, Kisi layar, Setelan cepat, Aplikasi terbaru, Jeda dan nonaktifkan, Profil setelan, Cadangkan dan pulihkan, Update dan penginstalan, Shizuku dan root, Bantuan & masukan, dan Setelan developer. Beberapa layar tidak ditampilkan di jam tangan dan TV, atau di perangkat tanpa perangkat keras yang diperlukan suatu fitur.

**Setelan aksesibilitas Android**, setelah **Shizuku dan root**, membuka **Aksesibilitas** di setelan Android. Kembali akan membawa Anda ke setelan SandFly.

#### Menelusuri setelan {#getting-started-search}

Kolom **Telusuri** di bagian atas layar setelan utama mencari setelan dan perintah di setiap layar setelan. Kolom ini tetap di tempatnya selagi daftar digulir.

1. Ketuk dua kali **Telusuri** lalu ketik satu kata atau lebih.
2. Pilih salah satu hasil.

Selagi Anda mengetik, daftar di bawah kolom menampilkan hasil sebagai ganti layar setelan, dan SandFly mengucapkan jumlah hasil yang ditemukan. Tombol **Telusuri** pada keyboard menutup keyboard. Kosongkan kolom untuk kembali melihat layar setelan.

Setiap hasil memuat semua kata yang Anda ketik di judul atau deskripsinya, termasuk di dalam sebuah kata. Huruf besar/kecil dan aksen diabaikan. Hasil dengan judul paling cocok muncul lebih dulu, dengan urutan: judul yang sama persis dengan ketikan Anda, judul berawalan teks ketikan, judul berisi setiap kata sebagai kata utuh, judul berisi setiap kata di dalam sebuah kata, lalu hasil dengan kata-kata di deskripsi. Kata dengan empat huruf atau lebih juga ditemukan meskipun salah ketik, seperti satu huruf yang salah, hilang, berlebih, atau tertukar (dua huruf pada kata dengan delapan huruf atau lebih); hasil ini muncul paling akhir. Setiap hasil menampilkan judulnya serta layar dan kategori yang mengarah ke sana, seperti **Ucapan** > **Menghentikan ucapan**. Memilih setelan akan membuka layarnya dan memfokuskan setelan itu. Memilih perintah akan membukanya di **Perintah**. Saat kembali ke layar setelan utama, fokus berada pada hasil yang Anda pilih.

**Gerakan**, **Pintasan keyboard**, **Perintah**, daftar perintah untuk sebuah gerakan, dan daftar **Tambahkan perintah** pada menu masing-masing memiliki kolom **Telusuri** dengan cara kerja yang sama. Di **Gerakan** dan **Pintasan keyboard**, kolom ini mencari gerakan atau pintasan berdasarkan nama atau perintahnya.

### Panduan pengguna {#getting-started-user-guide}

Panduan ini dibuka dari **Bantuan & masukan** > **Panduan pengguna** di setelan SandFly. Panduan diawali daftar isi, dan tautan di dalam teks mengarah ke bagian yang disebutkannya. Panduan ditampilkan dalam bahasa SandFly. Bab yang belum diterjemahkan ke bahasa SandFly ditampilkan dalam bahasa Inggris.

Sebagian besar layar setelan SandFly memiliki **Bantuan** di bilah aplikasi, setelah judul layar. **Bantuan** membuka bagian panduan tentang layar yang sedang terbuka. Tautan di bagian itu membuka bagian lain yang dirujuknya, dan **Kembali ke daftar isi** membuka seluruh panduan.

### Pindah dari Backtalk Aaron {#getting-started-backtalk}

SandFly menggantikan Backtalk Aaron, yang tidak lagi menerima pembaruan. Build terakhir Backtalk Aaron menawarkan SandFly sebagai pembaruan, dengan notifikasi atau dialog **Backtalk Aaron sekarang menjadi SandFly**.

1. Di Backtalk Aaron, ketuk notifikasi pembaruan, atau pilih **Periksa pembaruan**, lalu **Instal**.
2. SandFly terinstal berdampingan dengan Backtalk Aaron, dan setelan aksesibilitas Android terbuka.
3. Aktifkan SandFly. SandFly menyalin setelan dan label khusus dari Backtalk Aaron, lalu Backtalk Aaron nonaktif secara otomatis.
4. Ketuk notifikasi **Setelan disalin dari Backtalk Aaron** untuk menghapus instalan Backtalk Aaron.

SandFly menerima rilis stabil. Untuk mendapatkan build pengembangan juga, aktifkan **Update dan penginstalan** > **Build pengembangan**. Lihat [](#updates-channels).

Model AI di perangkat tidak ikut disalin. Unduh kembali model tersebut di SandFly. Lihat [](#descriptions). Jika Anda menggunakan keyboard braille, aktifkan kembali keyboard braille untuk SandFly. Lihat [](#braille).

Jika Anda menggunakan pintasan aksesibilitas, berikan SandFly izin untuk mengubah setelan aman sebelum Anda mengaktifkan SandFly. SandFly kemudian memindahkan pintasan aksesibilitas dan keyboard braille dari Backtalk Aaron ke SandFly. Dari komputer, jalankan:

```
adb shell pm grant io.github.aaron_gh.sandfly android.permission.WRITE_SECURE_SETTINGS
```

Tanpa izin ini, atur kembali pintasan untuk SandFly di setelan aksesibilitas Android.

Untuk menggunakan file setelan yang diekspor dari Backtalk, lihat [](#profiles).
