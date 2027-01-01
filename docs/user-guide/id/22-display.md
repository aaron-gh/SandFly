## Tampilan, aplikasi terbaru, dan setelan cepat {#display}

**Tampilan** di setelan SandFly mengatur indikator fokus, animasi layar, kecerahan layar saat SandFly nonaktif, dan wallpaper SandFly. Bab ini juga membahas cara menyembunyikan layar, kecerahan layar, daftar aplikasi terbaru SandFly (**Aplikasi terbaru**), layar terpisah, dan panel setelan cepat SandFly (**Setelan cepat**).

### Mengubah indikator fokus {#display-focus-indicator}

Indikator fokus adalah bingkai yang digambar SandFly di sekeliling item yang memiliki fokus aksesibilitas. Setelannya berada di **Tampilan** > **Indikator fokus**, pada Android 12 dan lebih baru:

- **Tampilkan indikator fokus**: menggambar bingkai. Aktif secara default.
- **Batas tebal**: menggambar bingkai yang lebih lebar.
- **Warna**: warna bingkai: **Default**, **Merah**, **Oranye**, **Kuning**, **Hijau**, **Biru**, atau **Abu-abu**.

Perintah **Tampilkan indikator fokus**, di kelompok perintah **SandFly**, mengaktifkan atau menonaktifkan indikator fokus. Lihat [](#commands).

### Mematikan animasi {#display-animations}

**Tampilan** > **Matikan animasi** mematikan animasi jendela di seluruh ponsel, sehingga SandFly dapat membacakan layar baru lebih cepat. Setelan ini aktif secara default. SandFly mematikan animasi di Android 13 dan lebih baru, lalu mengembalikannya seperti semula saat Anda menonaktifkan setelan ini atau menonaktifkan SandFly.

### Menyembunyikan layar {#display-hide-screen}

Fitur sembunyikan layar membuat tampilan layar menjadi hitam, termasuk bilah navigasi, agar orang di sekitar Anda tidak dapat melihat isinya. SandFly dan aplikasi tetap berjalan seperti biasa.

Untuk menyembunyikan layar:

1. Buka menu SandFly. Lihat [](#commands).
2. Pilih **Sembunyikan atau tampilkan layar**.
3. Di dialog **Sembunyikan layar?**, pilih **Oke**.

SandFly mengucapkan "Layar disembunyikan" dan memutar suara. Untuk menampilkan layar kembali, pilih lagi **Sembunyikan atau tampilkan layar** di menu SandFly. SandFly mengucapkan "Menampilkan layar".

Anda juga dapat menyembunyikan dan menampilkan layar dengan:

- Perintah **Sembunyikan atau tampilkan layar**, di kelompok perintah **SandFly**, yang dapat Anda tetapkan ke gerakan atau pintasan keyboard. Lihat [](#commands).
- Kontrol pembacaan **Sembunyikan layar**, nonaktif secara default. Aktifkan di **Kontrol pembacaan**, lalu geser ke atas atau ke bawah untuk menyembunyikan atau menampilkan layar.

Agar dialog tidak muncul setiap kali, matikan **Selalu tampilkan peringatan ini** di dialog tersebut. SandFly kemudian hanya mengucapkan "Layar disembunyikan", tanpa petunjuk cara menampilkan layar kembali.

Saat layar disembunyikan, SandFly menurunkan kecerahan tampilan ke tingkat terendah.

Catatan: Layar tetap tersembunyi setelah SandFly dimulai ulang, kecuali SandFly dinonaktifkan kurang dari 10 detik setelah layar disembunyikan; saat dimulai berikutnya, SandFly menonaktifkan fitur sembunyikan layar dan mengucapkan "Sembunyikan layar nonaktif. SandFly dinonaktifkan tepat setelah layar disembunyikan." Fitur sembunyikan layar tidak tersedia saat ponsel terkunci. Sebelum Android 14, deskripsi gambar tidak tersedia saat layar disembunyikan.

Untuk mengubah suara saat menyembunyikan dan menampilkan layar, lihat [](#sound). Agar SandFly mengucapkan "Layar disembunyikan" saat layar menyala, lihat [](#verbosity).

### Membiarkan layar tetap menyala {#display-keep-screen-on}

Perintah **Biarkan layar menyala atau izinkan waktu tunggu layar**, di kelompok perintah **SandFly**, mencegah layar mati setelah waktu tunggu layar Android, atau mengaktifkan kembali waktu tunggu tersebut. SandFly mengucapkan "Layar tetap menyala" atau "Waktu tunggu layar diizinkan". Tetapkan perintah ini ke gerakan, pintasan keyboard, tekanan tombol volume, Tugas Cepat, atau menu SandFly; lihat [](#commands).

Selama layar dibiarkan menyala, tombol daya tetap mematikan layar. Di layar kunci, layar mati sesuai waktu tunggu seperti biasa; setelah Anda membuka kunci perangkat, layar kembali dibiarkan menyala, sampai Anda menjalankan perintah ini kembali, menjeda SandFly, atau mematikan SandFly. Perintah ini tidak memerlukan izin.

### Mengubah kecerahan layar {#display-brightness}

Kontrol pembacaan **Kecerahan** mengubah kecerahan layar sistem, bahkan saat layar sedang disembunyikan. Kontrol ini aktif secara default di **Kontrol pembacaan**.

1. Geser ke atas atau ke bawah untuk memilih kontrol pembacaan hingga SandFly mengucapkan "Kecerahan". Lihat [](#reading).
2. Geser ke atas untuk membuat layar lebih terang, atau geser ke bawah untuk membuatnya lebih redup.

Setiap langkah mengubah kecerahan sebesar 10 persen dari penggeser kecerahan sistem, dan SandFly menyebutkan tingkat yang baru, misalnya "Kecerahan 40 persen." SandFly memerlukan izin **Ubah setelan sistem** untuk mengubah kecerahan, Pada kali pertama, SandFly membuka layar Android tempat Anda memberi izin tersebut. Saat kecerahan adaptif aktif, SandFly mengucapkan "Nonaktifkan kecerahan adaptif untuk mengubah kecerahan."

Jika kecerahan di bawah 10 persen, SandFly menaikkannya saat Anda menonaktifkan atau menjeda SandFly, agar layar dapat dilihat, lalu mengembalikannya saat SandFly berjalan lagi. Tingkat yang dinaikkan adalah tingkat layar sebelum kontrol pembacaan **Kecerahan** atau penggeser kecerahan di setelan cepat SandFly terakhir kali menurunkannya, atau jika tidak ada, separuh penggeser kecerahan sistem. Jika Anda mengubah kecerahan saat SandFly nonaktif, SandFly membiarkan tingkat pilihan Anda. Agar kecerahan tetap seperti semula, nonaktifkan **Tampilan** > **Naikkan kecerahan saat SandFly nonaktif atau dijeda**. Aktif secara default. Tidak ada yang berubah saat kecerahan adaptif aktif, atau tanpa izin **Ubah setelan sistem**.

### Menggunakan SandFly sebagai wallpaper {#display-wallpaper}

Beberapa ponsel, seperti ponsel Vivo, menghentikan SandFly di latar belakang meskipun sudah dikecualikan dari pengoptimalan baterai. Android menjaga wallpaper aktif tetap berjalan, dan memulainya ulang jika berhenti. Wallpaper animasi SandFly berjalan di dalam SandFly, sehingga di ponsel tersebut SandFly tetap berjalan selama menjadi wallpaper.

1. Buka **Tampilan** > **Gunakan SandFly sebagai wallpaper**.
2. Pada layar wallpaper Android yang terbuka, tetapkan sebagai wallpaper.

Selama SandFly menjadi wallpaper, setelan ini menampilkan "SandFly adalah wallpaper". Wallpaper SandFly berwarna hitam. Untuk menampilkan gambar sebagai gantinya, buka **Tampilan** > **Gambar wallpaper** lalu pilih gambar. SandFly mengucapkan "Gambar wallpaper disetel", atau "Tidak dapat menggunakan gambar ini".

Setelan ini hanya tersedia di ponsel dan tablet.

### Aplikasi terbaru SandFly {#display-overview}

Aplikasi terbaru SandFly menampilkan daftar aplikasi terbaru dalam satu kolom atau kisi yang dibacakan SandFly secara berurutan. Daftar ini terbuka menggantikan aplikasi terbaru sistem saat Anda mengaktifkan **Aplikasi terbaru** > **Gunakan aplikasi terbaru SandFly**. Setelan ini nonaktif secara default.

Dengan Shizuku atau root, aplikasi terbaru SandFly mencantumkan aplikasi terbaru dari sistem. Lihat [](#updates). Tanpa keduanya, daftar ini mencantumkan 20 aplikasi terakhir yang muncul di depan sejak SandFly dimulai, dan membuka aplikasi yang Anda pilih. Aplikasi yang tidak memiliki ikon di layar utama tidak ada di daftar ini, dan aplikasi di profil kerja terbuka di profil pribadi. SandFly menyimpan daftar ini di perangkat, hanya di memori, dan menghapusnya saat Anda mematikan SandFly. Selama daftar berisi kurang dari dua aplikasi, aplikasi terbaru sistem yang terbuka, dan SandFly mengucapkan "Shizuku tidak berjalan" atau "Shizuku tidak mengizinkan SandFly". Di layar kunci, aplikasi terbaru sistem yang terbuka.

Setelan lainnya di **Aplikasi terbaru** adalah:

- **Aplikasi terbaru di bagian bawah**: menempatkan aplikasi terbaru di bagian paling akhir, dan membuka daftar yang sudah digulir ke paling bawah. Nonaktif secara default.
- **Kolom**: 1 menampilkan daftar. 2, 3, atau 4 menampilkan kisi dengan jumlah kolom tersebut. Nilai default adalah 1.

Setelan ini tidak tersedia di TV.

#### Menggunakan aplikasi terbaru {#display-overview-use}

Saat **Gunakan aplikasi terbaru SandFly** aktif, perintah **Aplikasi terbaru**, di **Tindakan sistem**, membuka aplikasi terbaru SandFly alih-alih aplikasi terbaru sistem. Aplikasi terbaru SandFly juga terbuka di atas aplikasi terbaru sistem saat Anda membuka aplikasi terbaru sistem melalui gerakan navigasi atau tombol Aplikasi Terbaru.

Di dalam daftar aplikasi terbaru:

- Ketuk dua kali sebuah aplikasi untuk beralih ke aplikasi tersebut.
- Buka menu Tindakan pada sebuah aplikasi untuk **Tutup**, **Layar terpisah**, dan **Info aplikasi**. **Layar terpisah** menampilkan aplikasi pilihan di samping aplikasi yang terbuka sebelum daftar aplikasi terbaru. **Info aplikasi** membuka halaman Info aplikasi Android untuk aplikasi pilihan.
- Pada keyboard fisik, tekan Delete untuk menutup aplikasi yang difokuskan.
- **Tutup semua**, di kiri bawah, menutup semua aplikasi terbaru.
- **Aplikasi terbaru sistem**, di kanan bawah, membuka aplikasi terbaru sistem.

**Tutup**, **Layar terpisah**, tombol Delete, dan **Tutup semua** memerlukan Shizuku atau root.

Saat daftar aplikasi terbaru terbuka, jalankan **Aplikasi terbaru** kembali untuk beralih ke aplikasi sebelumnya. Perintah **Aplikasi terbaru sistem** membuka aplikasi terbaru sistem meskipun **Gunakan aplikasi terbaru SandFly** aktif.

#### Beralih antaraplikasi terbaru {#display-switch-apps}

Perintah berikut berada di **Tindakan sistem**, belum ditetapkan secara default. Lihat [](#commands).

- **Aplikasi sebelumnya**: membuka aplikasi yang digunakan sebelum aplikasi saat ini. Jalankan berulang kali untuk mundur lebih jauh. SandFly mengucapkan nama setiap aplikasi, dan "Tidak ada aplikasi sebelumnya" di akhir daftar.
- **Aplikasi berikutnya**: kembali maju setelah **Aplikasi sebelumnya**. SandFly mengucapkan "Tidak ada aplikasi berikutnya" di aplikasi paling baru.
- **Buka aplikasi terakhir**: beralih ke aplikasi yang digunakan sebelum aplikasi saat ini. Jalankan kembali untuk beralih ke aplikasi semula.

Urutan aplikasi tetap sama sampai Anda membuka layar utama atau membuka aplikasi dengan cara lain. Aplikasi di depan lalu menjadi aplikasi paling baru.

Tanpa Shizuku atau root, perintah ini memakai daftar aplikasi yang dijelaskan di [](#display-overview). Jika daftar itu tidak memiliki aplikasi sebelumnya, seperti setelah SandFly dimulai, **Aplikasi sebelumnya** dan **Buka aplikasi terakhir** membuka aplikasi terbaru sistem dan beralih ke aplikasi sebelumnya dari sana.

**Aplikasi sebelumnya** bernama **Aplikasi lebih lama** di beberapa versi, dan **Aplikasi berikutnya** bernama **Aplikasi lebih baru**. Gerakan, pintasan keyboard, dan perintah suara yang memakai nama ini tetap berfungsi.

Saat **Gunakan aplikasi terbaru SandFly** aktif dan Shizuku berjalan, Alt+Tab pada keyboard fisik dapat beralih aplikasi tanpa membuka jendela:

1. Tahan Alt lalu tekan Tab. SandFly menyebutkan nama aplikasi sebelum aplikasi saat ini.
2. Tekan Tab berulang kali untuk berpindah ke aplikasi yang lebih lama, atau Shift+Tab untuk kembali ke aplikasi yang lebih baru.
3. Lepaskan Alt untuk beralih ke aplikasi yang disebutkan SandFly. Untuk tetap di aplikasi saat ini, tekan Escape sebelum Anda melepaskan Alt.

Alt+Tab tidak tersedia jika Alt ditetapkan sebagai tombol SandFly. Lihat [](#keyboards).

Layar SandFly, seperti setelan SandFly, dikeluarkan dari daftar aplikasi terbaru saat Anda membuka layar utama setelah menggunakan aplikasi lain. Di banyak ponsel, **Tutup semua** di aplikasi terbaru sistem mengakhiri setiap aplikasi yang ditutupnya, sehingga SandFly berhenti sampai Android memulainya kembali. Layar SandFly tetap ada jika merupakan aplikasi terakhir yang digunakan, begitu juga jendela yang dibuka skrip dan layar pengeditan teks, seperti balasan notifikasi. Tidak berlaku di jam tangan dan TV.

#### Layar terpisah {#display-split-screen}

Untuk membuka dua aplikasi dalam layar terpisah, gunakan **Layar terpisah** di menu Tindakan milik aplikasi pada aplikasi terbaru SandFly. Lihat [](#display-overview-use).

Saat layar terpisah ditampilkan, menu SandFly memiliki item **Layar terpisah**, berisi **Pindah ke pemisah** serta tindakan pemisah seperti ukurannya dan menukar posisi aplikasi. Perintah **Layar terpisah**, di **Tindakan sistem**, membuka menu yang sama, dan mengucapkan "Tidak dalam layar terpisah" saat layar terpisah tidak aktif. Dalam layar terpisah, tombol Kembali dan tombol yang diketikkan dikirim ke aplikasi tempat terakhir kali Anda memindahkan fokus.

### Panel setelan cepat SandFly {#display-quick-settings}

Panel setelan cepat SandFly adalah kisi berisi tombol beralih, penggeser, dan tombol yang dapat Anda pilih dan atur susunannya. Panel ini terbuka menggantikan setelan cepat sistem saat Anda mengaktifkan **Setelan cepat** > **Gunakan setelan cepat SandFly**. Setelan ini nonaktif secara default.

#### Menggunakan panel setelan cepat {#display-quick-settings-use}

Perintah **Setelan Cepat**, di **Tindakan sistem**, membuka panel ini. Tombol **Setelan cepat** di daftar notifikasi SandFly juga membukanya. Lihat [](#notifications). Di layar kunci, setelan cepat sistem yang terbuka sebagai gantinya.

Di dalam panel:

- SandFly menyebutkan baris dan kolom setiap item, namanya, dan statusnya, seperti jaringan Wi-Fi yang terhubung.
- Ketuk dua kali tombol beralih untuk mengaktifkan atau menonaktifkannya. Ketuk dua kali item dengan beberapa pilihan nilai, seperti **Mode suara** atau **Batas waktu layar**, untuk berpindah ke nilai berikutnya.
- Geser ke atas atau ke bawah pada penggeser, seperti **Kecerahan** atau **Volume media**, untuk menggerakkannya satu langkah.
- Ketuk dua kali lalu tahan sebuah item, atau gunakan tindakan **Buka setelan**, untuk membuka setelan Android yang terkait.
- **Edit** membuka layar untuk memilih item. Lihat [](#display-quick-settings-edit).
- **Setelan cepat sistem** membuka setelan cepat sistem.

Perintah **Setelan cepat sistem** membuka setelan cepat sistem meskipun **Gunakan setelan cepat SandFly** aktif.

Android hanya mengizinkan sistem dan shell mengubah beberapa setelan tertentu. Saat Shizuku berjalan, SandFly dapat langsung mengaktifkan dan menonaktifkan Wi-Fi, Bluetooth, data seluler, hotspot, mode pesawat, lokasi, NFC, penghemat baterai, tema gelap, penghemat data, serta akses mikrofon dan kamera, serta memberi dirinya izin yang diperlukan kontrol lain. Tanpa Shizuku, tombol beralih ini membuka halaman setelan Android terkait. Lihat [](#updates).

SandFly mengaktifkan ubin aplikasi dan ubin sistem di setelan cepat sistem: SandFly membuka setelan cepat sistem, mengaktifkan ubin, menutup setelan cepat tanpa membacakannya, lalu menyebutkan status baru ubin. Tanpa Shizuku, ubin hanya berfungsi jika ada di setelan cepat sistem, dan SandFly mengucapkan "<nama> tidak ada dalam setelan cepat sistem" jika tidak dapat menemukan ubin tersebut. Saat Shizuku berjalan, SandFly terlebih dahulu menambahkan ubin aplikasi yang belum ada ke setelan cepat sistem. Ubin yang tidak ditemukan di setelan cepat sistem diaktifkan melalui Shizuku.

#### Memilih item yang ditampilkan di panel {#display-quick-settings-edit}

Buka **Setelan cepat** > **Panel setelan cepat**, atau pilih **Edit** di dalam panel. Layar ini mencantumkan item di panel, masing-masing beserta baris dan kolomnya.

- **Tambahkan kontrol**: mencantumkan kontrol SandFly yang belum ada di panel: Wi-Fi, Bluetooth, data seluler, hotspot, mode pesawat, penghemat data, Jangan Ganggu, mode suara, senter, kecerahan senter, lokasi, putar otomatis, penghemat baterai, tema gelap, Cahaya Malam, Ekstra redup, inversi warna, koreksi warna, NFC, akses mikrofon, akses kamera, kecerahan, kecerahan adaptif, batas waktu layar, ukuran font, ukuran tampilan, media, output media, volume media, volume panggilan, volume dering, volume notifikasi, volume alarm, volume aksesibilitas, volume sistem, alarm berikutnya, baterai, Setelan, dan menu daya. Kontrol yang tidak dimiliki ponsel tidak dicantumkan.
- **Tambahkan ubin aplikasi**: mencantumkan ubin setelan cepat yang disediakan aplikasi terinstal.
- **Tambahkan ubin sistem**: mencantumkan ubin dari setelan cepat sistem. Ubin sistem yang sudah memiliki kontrol SandFly, seperti Hotspot, ditambahkan sebagai kontrol tersebut. Jika Shizuku berjalan, SandFly memberi dirinya akses DUMP dan akses penggunaan, lalu membaca daftar ubin dari sistem. Tanpa Shizuku, SandFly mencari ubin di setelan cepat sistem; proses ini memerlukan beberapa detik.
- **Jumlah kolom**: jumlah kolom dalam kisi, dari 1 hingga 4. Nilai default adalah 2.

Untuk memindahkan atau menghapus item, ketuk dua kali item tersebut, atau gunakan tindakannya:

- **Pindahkan**: mencantumkan sel-sel kisi. Item menempati sel yang Anda pilih, dan item di antaranya bergeser satu sel untuk memberi ruang. SandFly menyebutkan berapa banyak item yang berpindah.
- **Hapus**: menghapus item dari panel.

Secara default, panel berisi Wi-Fi, Bluetooth, data seluler, mode pesawat, Jangan Ganggu, mode suara, senter, lokasi, putar otomatis, penghemat baterai, kecerahan, volume media, volume dering, volume aksesibilitas, media, dan baterai.
