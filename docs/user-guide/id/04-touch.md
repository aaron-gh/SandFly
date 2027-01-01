## Sentuhan {#touch}

**Sentuhan** di setelan SandFly mengatur cara sentuhan di layar memfokuskan dan mengaktifkan item, kapan sentuhan dikunci, serta aplikasi mana yang menerima sentuhan secara langsung. Gerakan dijelaskan di [](#gestures), dan membaca layar dengan sentuhan di [](#reading).

### Memfokuskan dan mengaktifkan item {#touch-activation}

Secara default, SandFly memfokuskan dan membacakan item yang Anda sentuh, lalu ketukan dua kali di mana saja di layar mengaktifkan item yang difokuskan. Setelan di bagian ini mengubah perilaku default tersebut.

#### Penundaan fokus {#touch-focus-delay}

**Sentuhan** > **Penundaan fokus** mengatur berapa lama jari diam di atas suatu item sebelum SandFly memfokuskan dan membacakannya, dari **Tanpa penundaan** (0,01 detik) hingga 2 detik. Nilai default adalah 0,1 detik. Penundaan yang lebih singkat membuat SandFly berbicara lebih cepat setelah Anda menyentuh layar. Geseran yang mulai bergerak dalam waktu penundaan tetap menjadi geseran; dengan 0,05 detik atau kurang, gerakan 0,4 mm dalam waktu penundaan sudah dihitung. Penundaan singkat ini tidak pernah lebih singkat dari waktu layar sentuh melaporkan gerakan jari geseran. SandFly mempelajari waktu ini dari geseran yang dikenalinya; di beberapa ponsel, waktunya sekitar 0,05 detik. Memilih penundaan di bawah 0,1 detik mengaktifkan **Satu ketukan untuk mengaktifkan** dan **Ketuk dua kali setelah geseran**, setelah peringatan, karena ketukan langsung memfokuskan item di bawah jari. Jika Anda kembali memilih 0,1 detik atau lebih, SandFly menonaktifkan setelan yang tadi diaktifkannya, kecuali setelan yang sudah Anda ubah secara manual sejak saat itu. Saat **Satu ketukan untuk mengaktifkan** kembali nonaktif, ketukan hanya memfokuskan item di bawah jari dan dua ketukan cepat dihitung sebagai dua ketukan, sehingga item diaktifkan dengan gerakan lain, seperti ketukan sudut; di keyboard, berlaku metode pengetikan. Memerlukan Android 13 atau lebih baru.

**Penundaan fokus** juga merupakan kontrol pembacaan, yang nonaktif secara default. Lihat [](#commands).

#### Satu ketukan untuk mengaktifkan {#touch-single-tap}

Dengan **Sentuhan** > **Satu ketukan untuk mengaktifkan** aktif, satu ketukan pada item yang difokuskan mengaktifkannya. Setelan ini nonaktif secara default. Fitur ini memerlukan jelajahi dengan sentuhan, dan tidak tersedia di TV.

Dengan **Penundaan fokus** 0,1 detik atau lebih, ketukan itu menunggu ketukan kedua selama **Waktu antara ketukan satu jari** terlebih dahulu. Ketukan pada item lain memfokuskan item tersebut, dan ketuk dua kali di mana saja di layar menjalankan perintah ketuk dua kali, seperti saat **Satu ketukan untuk mengaktifkan** nonaktif.

Dengan **Penundaan fokus** yang lebih singkat, satu ketukan pada atau di dekat item yang difokuskan menjalankan perintah ketuk dua kali saat jari diangkat. Jari yang ditahan diam di sana selama waktu sentuh lama Android menjalankan perintah ketuk dua kali lalu tahan. Ketukan kedua dalam **Waktu antara ketukan satu jari** tidak melakukan apa-apa, sehingga ketuk dua kali karena kebiasaan tetap menjalankan perintah satu kali. Ketukan di tempat lain dibacakan saat jari diangkat, tanpa menunggu ketukan kedua, kecuali jika **Ketuk dua kali setelah geseran** aktif. Setelan berikut hanya berlaku dengan **Penundaan fokus** kurang dari 0,1 detik:

- **Jarak satu ketukan**: seberapa jauh dari item yang difokuskan ketukan masih dihitung: **Di item**, 0,5 cm, 1 cm, 1,5 cm, atau 2 cm. Nilai default adalah 0,5 cm. Di sekitar item yang menutupi lebih dari separuh layar, hanya ketukan pada item yang dihitung. Ketukan pada item lain dalam jarak tersebut, atau pada kontrol di dalam item yang difokuskan, memfokuskan item yang diketuk. Hanya item yang Anda fokuskan yang dihitung, bukan item yang difokuskan SandFly atau aplikasi, seperti item pertama di layar baru. Item tersebut juga hanya dihitung selama masih menampilkan item yang sama.
- **Satu ketukan hanya dalam waktu antara ketukan**: ketukan hanya dihitung dalam **Waktu antara ketukan satu jari** setelah sentuhan sebelumnya; ketukan yang lebih lambat memfokuskan item di bawah jari. Setelan ini nonaktif secara default.
- **Ketuk dua kali setelah geseran**: setelah geseran atau perintah memfokuskan sebuah item, atau geseran satu jari berpindah di dalam item yang difokuskan, seperti per kata atau baris, ketuk dua kali di mana saja di layar menjalankan perintah ketuk dua kali pada item itu. Dalam keadaan ini, ketukan pada item atau jauh darinya menunggu kemungkinan ketukan kedua sebelum dijelajahi, sehingga satu ketukan tidak mengaktifkan item; jari yang ditahan diam di atas item tetap menjalankan perintah ketuk dua kali lalu tahan. Jari yang ditahan di tempat lain baru dijelajahi setelah menempel lebih lama dari sebuah ketukan, walaupun **Penundaan fokus** lebih singkat. Keadaan ini berakhir saat Anda menyentuh sebuah item. Nonaktif secara default, dan aktif dengan **Penundaan fokus** di bawah 0,1 detik.
- **Berhenti menunggu ketuk dua kali setelah**: mengakhiri **Ketuk dua kali setelah geseran** 1, 2, 3, atau 5 detik setelah geseran atau perintah, walaupun Anda belum menyentuh item. Nilai default adalah **Nonaktif**.

#### Angkat untuk mengaktifkan {#touch-lift-to-activate}

Dengan angkat untuk mengaktifkan, mengangkat jari setelah menyentuh item akan mengaktifkan item tersebut, seperti tombol keyboard di layar yang mengetik saat jari diangkat. **Sentuhan** > **Angkat untuk mengaktifkan** memiliki tiga pilihan:

- **Nonaktif**: setelan default.
- **Hanya di bilah navigasi**: hanya tombol Kembali, Layar utama, dan Aplikasi terbaru.
- **Seluruh layar**: setiap item.

**Angkat untuk mengaktifkan** juga merupakan kontrol pembacaan, yang nonaktif secara default, sehingga Anda dapat mengubahnya dengan geseran ke atas atau ke bawah. Lihat [](#commands).

#### Membatalkan aktivasi angkat {#touch-lift-cancel}

Saat **Angkat untuk mengaktifkan** aktif, ada dua cara mengangkat jari tanpa mengaktifkan item:

- Geser jari keluar ke tepi bawah layar. Mengangkat jari di area 3,5 mm paling bawah layar tidak mengaktifkan apa pun, termasuk tombol keyboard yang mengetik saat jari diangkat. SandFly memutar suara dan getaran saat jari mencapai tepi bawah.
- Tahan jari pada item. **Sentuhan** > **Tahan untuk membatalkan** mengatur durasinya: **1 detik**, **2 detik**, **3 detik**, atau **5 detik**. Setelah jari ditahan selama durasi itu pada satu item, mengangkat jari tidak mengaktifkan apa pun, dan SandFly memutar suara serta getaran yang sama. Nilai default adalah **Nonaktif**. Pada tombol keyboard yang mengetik saat jari diangkat, menahan jari tetap menjalankan fungsi sentuh lama tombol itu.

#### Ketuk untuk mengaktifkan {#touch-tap-to-activate}

Dengan **Sentuhan** > **Ketuk untuk mengaktifkan** aktif, ketukan cepat yang diangkat sebelum item di bawah jari sempat difokuskan langsung mengaktifkan item itu. Jika fokus berpindah dalam 3 detik terakhir, ketukan menunggu ketukan kedua lebih dulu, sehingga ketuk dua kali tetap mengaktifkan item yang difokuskan. Setelan ini nonaktif secara default.

#### Tombol bilah navigasi {#touch-navigation-bar}

Dengan **Sentuhan** > **Ketuk untuk mengaktifkan tombol bilah navigasi** aktif, sentuhan di bilah navigasi langsung diteruskan ke Android: satu ketukan menekan tombol, dan menahan Layar utama akan menahannya. Setelan ini nonaktif secara default dan memerlukan Android 11 atau lebih baru. Saat aktif, **Angkat untuk mengaktifkan** tidak berlaku pada bilah navigasi.

SandFly tidak membacakan tombol saat Anda menyentuhnya, tetapi mengucapkan tombol yang ditekan oleh ketukan, seperti "Kembali" atau "Layar utama". Untuk menghentikan ucapan ini, nonaktifkan **Sentuhan** > **Ucapkan tombol bilah navigasi**, yang aktif secara default.

#### Aktifkan dengan ketukan {#touch-activate-with-tap}

Beberapa kontrol mengabaikan aktivasi yang dikirim SandFly dan hanya bereaksi terhadap jari di layar. Perintah **Aktifkan dengan ketukan** (tidak ditetapkan secara default) mengetuk bagian tengah item yang difokuskan sebagai ganti aktivasi biasa. Tetapkan perintah ini ke gerakan atau pintasan keyboard. Lihat [](#gestures). Skrip juga dapat mengetuk item pilihan dengan cara ini setiap kali item diaktifkan. Lihat [](#scripts). Keduanya memerlukan Android 11 atau lebih baru. Di versi yang lebih lama, item diaktifkan seperti biasa.

Jika aplikasi tidak bereaksi saat item diaktifkan, aktifkan aplikasi itu di **Sentuhan** > **Ketuk dua kali mengetuk layar**, atau buka aplikasinya lalu jalankan perintah **Ketuk dua kali mengetuk layar di aplikasi ini** (tidak ditetapkan secara default). Setelah itu, SandFly mengetuk item yang Anda aktifkan di aplikasi tersebut. Jika aplikasi memberi item tindakan aktivasi bernama, seperti Putar pada pesan suara Telegram, SandFly memakai tindakan aplikasi itu dan baru mengetuk item saat aplikasi tidak menjalankannya. Perintah ini mengucapkan "Ketuk dua kali mengetuk layar aktif" atau "Ketuk dua kali mengetuk layar nonaktif", atau "Tidak ada aplikasi di depan" saat tidak ada aplikasi di depan. Fitur ini juga memerlukan Android 11 atau lebih baru, dan tidak tersedia di jam tangan atau TV.

#### Menggeser pada item yang difokuskan {#touch-swipe-on-item}

Perintah berikut, di kategori **Geseran pada item** dan tidak ditetapkan secara default, mengirim geseran satu jari ke aplikasi, dimulai dari bagian tengah item yang difokuskan:

- **Geser ke atas pada item**, **Geser ke bawah pada item**, **Geser ke kiri pada item**, dan **Geser ke kanan pada item** menggeser ke arah tersebut, seperti saat menggeser pesan untuk membalasnya.
- **Tahan lalu geser ke atas pada item**, **Tahan lalu geser ke bawah pada item**, **Tahan lalu geser ke kiri pada item**, dan **Tahan lalu geser ke kanan pada item** menyentuh item, menahan sentuhan selama waktu sentuh lama Android, lalu menggeser tanpa mengangkat jari. Misalnya, fokuskan tombol pesan suara di WhatsApp lalu jalankan **Tahan lalu geser ke atas pada item** untuk merekam dengan perekaman terkunci.

**Geser ke atas pada layar**, **Geser ke bawah pada layar**, **Geser ke kiri pada layar**, dan **Geser ke kanan pada layar**, di kategori yang sama, mengirim geseran yang sama dari bagian tengah area layar milik aplikasi, apa pun yang difokuskan. Di aplikasi yang menampilkan satu video dalam satu waktu, seperti TikTok, YouTube Shorts, dan Instagram Reels, **Geser ke atas pada layar** dan **Geser ke bawah pada layar** berpindah ke video berikutnya atau sebelumnya. Agar perintah ini berjalan dengan geseran satu jari di aplikasi video tersebut, tetapkan geserannya di **Gerakan** > **Gerakan di aplikasi**. Lihat [](#gestures-in-apps).

Geseran menempuh separuh lebar atau tinggi layar (sepertiga pada perintah tahan lalu geser), cukup cepat agar aplikasi menganggapnya sebagai sentakan, dan berhenti 5 mm dari tepi layar. Di aplikasi video tersebut, **Geser ke atas pada item** dan **Geser ke bawah pada item** hanya mengganti video jika fokus berada pada item video, seperti deskripsi video, bukan pada tab di bilah tab aplikasi. Pada perintah untuk item, SandFly mengucapkan "Tidak ada item yang difokuskan" saat tidak ada fokus, dan "Tidak tersedia" saat item berada di tepi layar ke arah geseran. Semua perintah ini memerlukan Android 11 atau lebih baru.

#### Ucapan saat Anda menyentuh layar {#touch-speech}

Secara default, menyentuh layar menghentikan ucapan. Agar ucapan tetap berlanjut hingga sentuhan memfokuskan suatu item, nonaktifkan **Ucapan** > **Menghentikan ucapan** > **Hentikan ucapan saat menyentuh layar**. Saat setelan ini nonaktif, gerakan yang menjalankan perintah tetap menghentikan ucapan, kecuali perintah yang menyesuaikan ucapan atau audio, seperti volume, kecepatan bicara, tinggi nada, jeda atau lanjutkan, serta memilih atau menyesuaikan kontrol pembacaan yang mengubah ucapan atau audio. Ketuk dua kali menghentikan ucapan saat ketukan kedua menyentuh layar, sebelum ketuk dua kali selesai; ketuk dua kali lalu tahan juga menghentikan ucapan saat itu. Jika ketuk tiga kali menjalankan perintah yang menyesuaikan ucapan atau audio, ketuk dua kali baru menghentikan ucapan saat gerakan itu selesai. Saat **Sentuhan** > **Satu ketukan untuk mengaktifkan** aktif dan **Penundaan fokus** kurang dari 0,1 detik, hanya ketuk dua kali setelah geseran yang menghentikan ucapan dengan cara ini. Menghentikan ucapan pada ketukan kedua memerlukan Android 13 atau lebih baru dan **Setelan developer** > **Kelola gerakan di SandFly**. Lihat [](#speech).

### Mengunci sentuhan {#touch-lock}

Saat sentuhan dikunci, sentuhan dan gerakan di layar tidak melakukan apa pun, dan tidak ada yang diteruskan ke aplikasi. Tombol fisik, perintah tombol volume, gerakan sidik jari, ketuk belakang, dan goyangan tetap berfungsi. Perintah yang menyentuh layar, seperti **Aktifkan dengan ketukan**, **Tahan sentuhan pada item yang difokuskan**, perintah geser pada item dan geser pada layar, serta sentuhan di makro, tetap diteruskan ke aplikasi. Kunci sentuhan memerlukan Android 13 atau lebih baru serta **Setelan developer** > **Kelola gerakan di SandFly**.

Untuk mengunci atau membuka kunci sentuhan, gunakan perintah **Kunci atau buka kunci sentuhan**. SandFly mengucapkan "Sentuhan dikunci" atau "Kunci sentuhan dibuka". Tetapkan perintah ini ke penekanan tombol volume, pintasan keyboard, atau ketuk belakang, agar Anda dapat membuka kunci sentuhan tanpa menggunakan layar. Lihat [](#buttons) dan [](#gestures-back-tap). Menekan kedua tombol volume bersamaan selalu membuka kunci sentuhan. Agar kedua tombol volume juga dapat mengunci sentuhan, tetapkan **Kunci atau buka kunci sentuhan** ke **Tekan tombol naikkan dan turunkan volume bersamaan** di **Tombol volume**. Lihat [](#buttons-commands).

**Sentuhan** > **Kunci sentuhan secara otomatis** mengunci sentuhan tanpa menjalankan perintah:

- **Tidak pernah**: setelan default.
- **Saat layar menyala**: setiap kali layar menyala. Buka kunci dengan perintah atau kedua tombol volume.
- **Di layar kunci**: hingga Anda membuka kunci ponsel.
- **Saat sensor jarak tertutup**: saat layar menyala dan sesuatu menutupi sensor jarak, seperti telinga atau saku.
- **Saat sensor jarak tertutup selama panggilan**: saat layar menyala dan sesuatu menutupi sensor jarak selama panggilan yang sudah dijawab, sedang dipanggil, atau ditahan. Panggilan yang masih berdering tidak mengunci sentuhan. SandFly hanya memakai sensor jarak selama panggilan. Pilihan ini memerlukan izin Telepon.

SandFly tidak mengucapkan apa pun saat sentuhan dikunci secara otomatis.

**Sentuhan** > **Sentuhan saat sentuhan dikunci** mengatur respons saat Anda menyentuh layar selama sentuhan dikunci: **Tidak ada** (default), **Suara**, atau **Getaran**.

Skrip juga dapat mengunci sentuhan hingga 10 detik. Lihat [](#scripts).

### Ketuk untuk memindahkan fokus {#touch-tap-to-move-focus}

Selama ketuk untuk memindahkan fokus aktif, ketukan satu jari di mana saja di layar menjalankan perintah geser ke kanan dengan satu jari, seperti **Item berikutnya**. Setelah geser ke kiri, ketukan menjalankan perintah geser ke kiri, seperti **Item sebelumnya**, sampai Anda kembali geser ke kanan. Ketukan memindahkan fokus setelah waktu untuk ketukan kedua lewat, sehingga ketuk dua kali tetap menjalankan perintah ketuk dua kali. Jari yang ditahan atau digerakkan di layar tetap memfokuskan item di bawah jari. Ketukan di keyboard mengetik atau memfokuskan tombol seperti biasa.

Untuk mengaktifkan atau menonaktifkan fitur ini, gunakan perintah **Aktifkan atau nonaktifkan ketuk untuk memindahkan fokus**, di kategori **SandFly**. Secara default, perintah ini tidak memiliki gerakan. SandFly mengucapkan "Ketuk untuk memindahkan fokus aktif" atau "Ketuk untuk memindahkan fokus nonaktif". **Satu ketukan untuk mengaktifkan** dan **Ketuk untuk mengaktifkan** tidak berlaku selama fitur ini aktif. Fitur ini selalu nonaktif saat SandFly dimulai, dan memerlukan Android 13 atau lebih baru serta **Setelan developer** > **Kelola gerakan di SandFly**.

### Menonaktifkan Jelajahi dengan sentuhan {#touch-explore-by-touch-off}

Perintah **Aktifkan atau nonaktifkan Jelajahi dengan sentuhan**, di kategori **SandFly**, menonaktifkan Jelajahi dengan sentuhan tanpa dialog konfirmasi, dan mengaktifkannya kembali. Selama nonaktif, SandFly tetap berbicara, sentuhan diteruskan ke aplikasi seperti saat tidak ada pembaca layar yang aktif, dan gerakan sentuh tidak melakukan apa pun. Tombol, perintah tombol volume, gerakan sidik jari, ketuk belakang, dan goyangan tetap berfungsi, jadi tetapkan perintah ini ke tekanan tombol volume atau pintasan keyboard agar Anda dapat mengaktifkan kembali Jelajahi dengan sentuhan; lihat [](#buttons). Jelajahi dengan sentuhan kembali aktif saat SandFly dimatikan lalu dinyalakan. Setelan **Jelajahi dengan sentuhan** di **Setelan developer** tidak berubah. Perintah ini tidak tersedia di jam tangan atau TV.

### Sentuhan langsung {#touch-direct-touch}

Beberapa aplikasi, seperti gim audio, perlu menerima sentuhan persis seperti yang Anda lakukan, tetapi jelajahi dengan sentuhan menangkap ketukan dan geseran lebih dulu. Dengan sentuhan langsung, SandFly meneruskan sentuhan apa adanya ke aplikasi yang Anda pilih, sambil tetap aktif dan berbicara. Sentuhan langsung memerlukan Android 11 atau lebih baru serta tidak tersedia di jam tangan atau TV.

#### Mengaktifkan sentuhan langsung untuk aplikasi {#touch-direct-touch-apps}

1. Buka **Sentuhan** > **Sentuhan langsung**.
2. Di bawah **Aplikasi**, aktifkan setiap aplikasi yang akan menerima sentuhan langsung.

Saat aplikasi yang Anda pilih berada di depan, SandFly mengucapkan "Sentuhan langsung aktif", dan saat sentuhan kembali ke SandFly, "Sentuhan langsung nonaktif".

Layar **Sentuhan langsung** memiliki:

- **Sentuhan langsung**: mengaktifkan atau menonaktifkan fitur untuk semua aplikasi. Aktif secara default.
- **Ucapkan saat sentuhan langsung berubah**: aktif secara default.
- **Bergetar saat sentuhan langsung berubah**: nonaktif secara default.
- **Cadangkan setelan** dan **Pulihkan setelan**: menyimpan setelan sentuhan langsung ke file dan memuatnya kembali, misalnya di perangkat lain.
- **Aplikasi**: daftar aplikasi dan keyboard di layar, masing-masing dengan kotak centang.

**Telusuri aplikasi**, di bagian atas layar, mengganti isi daftar dengan aplikasi yang nama atau salah satu kata berikutnya dalam namanya diawali teks yang Anda ketik. Setiap aplikasi tetap memiliki kotak centang dan tindakan.

Perintah **Aktifkan atau nonaktifkan sentuhan langsung untuk aplikasi ini** menambahkan aplikasi di depan ke daftar atau menghapusnya dari daftar. Saat menambahkan aplikasi, perintah ini juga mengaktifkan **Sentuhan langsung**. Tetapkan perintah ini ke penekanan tombol volume. Dengan begitu, pendamping yang dapat melihat bisa memakai aplikasi yang tidak bekerja dengan SandFly sementara SandFly tetap berbicara, dan Anda dapat menonaktifkan sentuhan langsung tanpa menyentuh layar. Jika SandFly atau panel notifikasi sedang berada di depan, SandFly mengucapkan "Tidak ada aplikasi untuk sentuhan langsung".

Untuk menonaktifkan dan mengaktifkan kembali sentuhan langsung tanpa meninggalkan aplikasi, tambahkan ubin **Sentuhan langsung** ke setelan cepat.

#### Saat SandFly mengambil alih sentuhan kembali {#touch-direct-touch-return}

Sentuhan kembali ke SandFly saat dialog terbuka, aplikasi lain terbuka di atasnya, panel notifikasi atau setelan cepat menutupi separuh layar atau lebih, kolom teks difokuskan, atau layar mati. Sentuhan kembali ke aplikasi setelah keadaan tersebut berakhir. Keyboard di layar selalu ditangani SandFly, sehingga Anda dapat menjelajahinya sementara bagian layar lainnya memakai sentuhan langsung.

#### Pengetikan langsung {#touch-direct-typing}

Jika aplikasi menampilkan keyboard bawaan aplikasi, aktifkan pengetikan langsung: di daftar **Aplikasi**, buka tindakan aplikasi tersebut lalu pilih **Aktifkan pengetikan langsung**. Setelah itu, area keyboard juga menerima sentuhan langsung, dan aplikasi di daftar menampilkan "Pengetikan langsung aktif". Untuk mematikannya, pilih **Nonaktifkan pengetikan langsung**.

#### Keyboard yang berbicara {#touch-direct-touch-keyboards}

Keyboard dengan ucapan bawaan, seperti aplikasi keyboard braille, perlu menerima sentuhan langsung di setiap aplikasi. Aktifkan keyboard tersebut di daftar **Aplikasi**. Saat keyboard tersebut tampil, sentuhan di atasnya langsung diteruskan ke keyboard di aplikasi mana pun, sementara bagian layar lainnya tetap ditangani SandFly. Keyboard yang menggambar tombol di overlay aksesibilitas dan memiliki layanan aksesibilitas aktif tetap mendapatkan area sentuh yang ditetapkannya, walaupun tidak ada di daftar.

#### Aplikasi yang memilih area sentuhan langsung {#touch-direct-touch-areas}

Aplikasi dapat menyatakan bahwa dirinya memerlukan sentuhan langsung. SandFly mengaktifkan aplikasi tersebut di daftar saat aplikasi pertama kali tampil di depan. Anda dapat menonaktifkannya di daftar **Aplikasi**. Aplikasi juga dapat mengambil sentuhan langsung hanya pada bagian tertentu layarnya, seperti papan permainan, sementara jelajahi dengan sentuhan tetap bekerja di bagian lain, serta menghentikan sentuhan langsung yang dimintanya. Semua ini hanya berlaku selama aplikasi diaktifkan di daftar **Aplikasi**. Bagi developer, antarmukanya dijelaskan di [](#api-direct-touch).

### Kisi layar {#touch-screen-grid}

Beberapa aplikasi, seperti gim, menggambar kontrolnya dengan cara yang tidak dapat dibaca SandFly, sehingga eksplorasi sentuhan tidak menemukan apa pun di layarnya. Kisi layar membagi layar menjadi sel yang dapat Anda jelajahi dan ketuk, serta menyimpan titik bernama untuk setiap layar aplikasi. Fitur ini memerlukan Android 11 atau lebih baru dan tidak tersedia di jam tangan atau TV.

#### Menggunakan kisi layar {#touch-screen-grid-use}

1. Tetapkan perintah **Kisi layar**, di kategori **Aktivasi**, ke gerakan, pintasan keyboard, atau tekanan tombol volume. Secara default, perintah ini tidak ditetapkan ke mana pun. Lihat [](#commands-assign).
2. Buka aplikasi lalu jalankan **Kisi layar**. SandFly mengucapkan "Kisi layar" dan memindahkan fokus ke sel pertama.

- Setiap sel dibacakan sebagai baris dan kolomnya, seperti "Baris 3, kolom 2", diikuti nama titik tersimpan di dalamnya. Jelajahi dengan sentuhan, atau geser untuk berpindah sel demi sel, dari kiri ke kanan dan dari atas ke bawah.
- Ketuk dua kali sebuah sel untuk menutup kisi dan mengetuk layar di tengah sel itu, sehingga Anda dapat menjelajahi apa yang ditampilkan aplikasi berikutnya.
- Untuk menyimpan sebuah sel sebagai titik layar, fokuskan sel, buka Menu SandFly, lalu pilih **Beri nama titik ini**. Masukkan nama lalu pilih **Oke**. SandFly menyimpan titik tengah sel untuk layar aplikasi di bawah kisi. Jika titik tengah sel sudah tersimpan sebagai titik di layar tersebut, nama lamanya sudah terisi dan nama baru menggantikannya. **Beri nama titik ini** ada di Menu SandFly hanya pada sel kisi. Item ini juga merupakan perintah di kategori **Aktivasi**.
- Untuk menutup kisi, gunakan gerakan **Kembali**, tekan Kembali atau Escape, atau jalankan kembali **Kisi layar**. SandFly mengucapkan "Kisi layar ditutup".

Kisi menutupi seluruh layar, termasuk bilah status dan bilah navigasi. Kisi hanya menggambar garis tipis dan tembus pandang di antara sel, sehingga aplikasi tetap terlihat di bawahnya dan orang yang dapat melihat bisa memberi tahu Anda di sel mana sebuah kontrol berada. Baris, kolom, dan nama titik diucapkan, tidak ditampilkan. Kisi tertutup saat aplikasi lain muncul di depan, layar mati, panggilan dimulai, atau SandFly dijeda atau dimatikan.

Saat keyboard di layar ditampilkan, **Kisi layar** menyembunyikannya sebelum kisi terbuka, dan **Titik tersimpan** menyembunyikannya sebelum ketukan, seperti tombol Kembali. Aplikasi dapat memindahkan kontrolnya selagi keyboard ditampilkan, sehingga titik disimpan dan diketuk dengan keyboard tersembunyi. Jendela keyboard yang tingginya kurang dari seperenam layar, seperti bilah alat yang ditampilkan saat memakai keyboard fisik, tetap ditampilkan.

#### Mengetuk titik tersimpan {#touch-screen-grid-tap-point}

Perintah **Titik tersimpan**, di kategori **Aktivasi**, membuka menu titik tersimpan dari layar di depan. Pilih sebuah titik untuk mengetuk layar di sana; SandFly mengucapkan nama titik itu diikuti "diketuk", seperti "Putar diketuk". Selama kisi terbuka, menu berisi titik dari layar di bawah kisi, dan memilih sebuah titik menutup kisi sebelum ketukan. Jika aplikasi tidak memiliki titik, SandFly mengucapkan "Tidak ada titik tersimpan di aplikasi ini"; jika layar tidak memilikinya, "Tidak ada titik tersimpan".

Setiap layar aplikasi, seperti layar utama aplikasi dan layar chat, memiliki kumpulan titik masing-masing. Titik yang disimpan saat SandFly tidak mengenali layar, seperti di aplikasi yang sudah terbuka sebelum SandFly dimulai, ditampilkan di semua layar aplikasi tersebut, kecuali di layar yang sudah memiliki titik di tempat yang sama. Aplikasi yang menampilkan semua layarnya dalam satu jendela, seperti banyak gim, memiliki satu kumpulan titik.

Titik disimpan sebagai bagian dari lebar dan tinggi layar, sehingga berada di tempat yang sama di layar setelah layar berputar atau ponsel dibuka lipatannya. Aplikasi yang menata kontrolnya secara berbeda pada layar dengan bentuk lain memerlukan titik terpisah untuk bentuk layar tersebut.

Untuk mengetuk sebuah titik dari makro, tambahkan langkah **Ketuk di posisi** dengan posisi yang ditampilkan untuk titik itu di **Titik tersimpan**. Lihat [](#macros-steps).

#### Setelan kisi layar {#touch-screen-grid-settings}

Buka **Kisi layar** di setelan SandFly:

- **Kolom**: 2 sampai 10. Nilai default adalah 4.
- **Baris**: 2 sampai 20. Nilai default adalah 8.
- **Titik tersimpan**: titik tersimpan setiap aplikasi. Lihat [](#touch-screen-grid-saved-points).

#### Mengelola titik tersimpan {#touch-screen-grid-saved-points}

**Kisi layar** > **Titik tersimpan** mencantumkan titik tersimpan di bawah nama setiap aplikasi: pertama titik untuk semua layar, lalu titik untuk setiap layar. Setiap titik menampilkan nama titik, nama layar, dan posisinya di layar ini dalam piksel, seperti "Main, Ketuk di 540, 1200". Ketuk dua kali sebuah titik lalu pilih **Ganti nama** atau **Hapus**. Keduanya juga ada di **Tindakan** setiap titik.

Setiap aplikasi menyimpan hingga 100 titik untuk semua layarnya, dan titik disimpan paling banyak di 200 aplikasi; aplikasi yang paling lama tidak mendapat titik baru dihapus lebih dulu. Titik tersimpan disertakan dalam cadangan setelan, dan profil setelan tidak mengubahnya.

### Memperbaiki eksplorasi sentuhan yang macet {#touch-stuck}

Di beberapa ponsel, setelah sentuhan dengan beberapa jari, Android dapat menghentikan eksplorasi sentuhan untuk semua pembaca layar hingga ponsel dimulai ulang. Geseran dan ketukan tetap berfungsi, tetapi menggerakkan jari di layar tidak membacakan apa pun.

**Sentuhan** > **Perbaiki eksplorasi sentuhan yang macet**, yang aktif secara default, mendeteksi masalah ini dari sentuhan eksplorasi yang tidak menemukan item. Untuk memperbaikinya, SandFly memerlukan izin DUMP:

- Saat Shizuku berjalan, SandFly memberikan izin tersebut saat dimulai dan saat Anda mengaktifkan setelan ini. Pertama kali, Shizuku meminta Anda mengizinkan SandFly. Lihat [](#updates).
- Tanpa Shizuku, berikan izin DUMP sekali melalui adb. Selama izin belum diberikan, setelan ini menampilkan perintah adb, dan tindakan **Salin perintah** menyalin perintah itu:

```
adb shell pm grant io.github.aaron_gh.sandfly android.permission.DUMP
```

Dengan izin DUMP, SandFly mengucapkan "Memperbaiki eksplorasi sentuhan", mengakhiri sentuhan yang ditinggalkan Android dalam keadaan menempel, lalu mengucapkan "Eksplorasi sentuh diperbaiki". Sentuhan selama proses perbaikan langsung diteruskan ke aplikasi. Cara ini berfungsi pada ponsel yang mencantumkan sentuhan yang menempel di `dumpsys input`, seperti ponsel Samsung.

Tanpa izin DUMP, atau di ponsel lain, SandFly hanya dapat memberi tahu bahwa eksplorasi sentuhan mungkin macet dan Anda perlu memulai ulang ponsel. Menjelajahi area tanpa item yang bisa dibaca, seperti gim, juga tidak menemukan item, sehingga peringatan ini dapat muncul secara keliru paling sering sekali setiap 10 menit.

Jika layar mati selama sentuhan, Android dapat tetap menganggap jari yang sudah diangkat masih menempel, sehingga hanya eksplorasi sentuhan yang berfungsi: gerakan dan ketuk dua kali tidak melakukan apa pun. SandFly mendeteksi masalah ini saat layar mati selama sentuhan, atau saat dua sentuhan berturut-turut berakhir sebagai eksplorasi sentuhan, lalu menonaktifkan dan mengaktifkan kembali eksplorasi sentuhan. Sentuhan yang berakhir karena jari berikutnya menyentuh layar, seperti saat mengetik cepat, tidak dihitung. Pemulihan ini tidak bergantung pada **Perbaiki eksplorasi sentuhan yang macet** atau izin DUMP.

### Mereset semua setelan penundaan {#touch-reset-delays}

**Sentuhan** > **Reset semua setelan penundaan** mengembalikan setelan berikut ke nilai default, setelah dialog **Reset setelan penundaan?**:

- **Sentuhan** > **Satu ketukan untuk mengaktifkan** dan **Penundaan fokus**.
- **Tampilan** > **Matikan animasi**.
- **Mengetik** > **Metode pengetikan**, **Penundaan sentuh lama saat mengetik**, **Penundaan fokus pengetikan**, dan **Bacakan tombol keyboard lebih cepat**.
- **Navigasi** > **Ucapkan item sebelum digulir hingga terlihat**.
- Apakah kontrol pembacaan **Penundaan fokus** dan **Penundaan fokus pengetikan** ditampilkan.

Lihat [](#typing) untuk setelan pengetikan.
