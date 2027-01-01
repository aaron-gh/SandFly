## Tombol volume dan sensor {#buttons}

**Tombol volume** di setelan SandFly mengatur fungsi tombol volume saat SandFly aktif, yaitu menyesuaikan penggeser, menggerakkan kursor, berpindah di dalam teks, dan menjalankan perintah. Layar ini juga mengatur umpan balik saat volume berubah. Bagian terakhir bab ini mencantumkan fitur yang menggunakan sensor ponsel.

### Tombol volume dan volume ucapan {#buttons-speech-volume}

Untuk mengubah volume ucapan dari layar mana pun, tahan satu jari di layar lalu tekan tombol naikkan volume atau turunkan volume. Menahan tombol dapat menjalankan perintah. Lihat [](#buttons-commands). Tombol volume juga mengubah volume ucapan selama pembacaan berkelanjutan. Volume ucapan dan setelan volume lainnya dijelaskan di [](#sound).

Menekan kedua tombol volume secara bersamaan membuka kunci sentuhan saat sentuhan terkunci. Lihat [](#touch-lock). Saat sentuhan tidak terkunci, tindakan ini menjalankan perintah yang ditetapkan pada **Tekan tombol naikkan dan turunkan volume bersamaan**, bila ada. Lihat [](#buttons-commands). Menahan kedua tombol untuk pintasan aksesibilitas Android tidak menjalankan perintah SandFly apa pun.

### Menyesuaikan penggeser dan menggerakkan kursor {#buttons-sliders-cursor}

- **Tombol volume menyesuaikan penggeser**: saat penggeser memiliki fokus, tombol naikkan volume dan turunkan volume mengubah nilai penggeser, bukan mengubah volume, dan SandFly mengucapkan nilai baru. Tahan tombol untuk terus mengubah nilai. Nonaktif secara default.
- **Tombol volume menggerakkan kursor**: saat kolom teks memiliki fokus, tombol naikkan volume menggerakkan kursor mundur satu karakter, sedangkan tombol turunkan volume menggerakkannya maju satu karakter. SandFly mengucapkan karakter di posisi kursor. Nonaktif secara default.
- **Tombol volume berpindah dalam teks**: selama kontrol pembacaan adalah **Karakter**, **Kata**, **Baris**, **Kalimat**, atau **Paragraf**, tombol naikkan volume berpindah ke karakter, kata, baris, kalimat, atau paragraf sebelumnya dan tombol turunkan volume ke yang berikutnya, seperti geser ke atas dan ke bawah dengan kontrol pembacaan itu. Di kolom teks, ini memindahkan kursor. Hal yang sama berlaku saat Anda berpindah di dalam teks sebuah item menurut setelan navigasi, seperti dengan **Berikutnya menurut setelan navigasi** di keyboard. Dengan kontrol pembacaan lain, tombol volume mengubah volume. Nonaktif secara default.

Saat penggeser memiliki fokus, **Tombol volume menyesuaikan penggeser** didahulukan; di kolom teks, **Tombol volume berpindah dalam teks** didahulukan sebelum **Tombol volume menggerakkan kursor**.

Jika tombol juga memiliki perintah untuk salah satu penekanannya (lihat [](#buttons-commands)), penekanan dengan perintah menjalankan perintahnya. Penekanan tanpa perintah menyesuaikan penggeser, berpindah di dalam teks, atau menggerakkan kursor setelah penekanan selesai, bukan mengubah volume.

Saat fokus berada pada item lain, atau saat layar mati, tombol volume mengubah volume seperti biasa. Dengan satu jari di layar atau selama pembacaan berkelanjutan, tombol volume tetap mengubah volume ucapan.

### Menjalankan perintah dengan tombol volume {#buttons-commands}

Setiap tombol volume dapat menjalankan perintah untuk tekan dua kali, tekan tiga kali, tekan lama, dan tekan lama dengan satu jari di layar: **Tekan dua kali tombol naikkan volume**, **Tekan tiga kali tombol naikkan volume**, **Tekan lama tombol naikkan volume**, **Tekan dua kali tombol turunkan volume**, **Tekan tiga kali tombol turunkan volume**, **Tekan lama tombol turunkan volume**, **Tekan lama tombol naikkan volume sambil menyentuh layar**, dan **Tekan lama tombol turunkan volume sambil menyentuh layar**. Semuanya belum ditetapkan secara default.

Untuk menetapkan perintah ke suatu penekanan:

1. Buka **Tombol volume**.
2. Pilih jenis penekanan, seperti **Tekan dua kali tombol turunkan volume**.
3. Pilih perintah dari daftar. Daftar ini sama dengan daftar perintah gerakan. Lihat [](#commands).

Tombol tanpa perintah sama sekali langsung mengubah volume seperti biasa. Jika tombol memiliki perintah tekan dua kali atau tiga kali, penekanan sekali baru mengubah volume 0,3 detik setelah Anda melepaskan tombol, asalkan tidak ada penekanan berikutnya. Saat tombol memiliki perintah tekan lama, menahan tombol menjalankan perintah tekan lama, bukan mengubah volume berulang kali.

**Tekan tombol naikkan dan turunkan volume bersamaan** menjalankan perintahnya, seperti **Kunci atau buka kunci sentuhan**, saat Anda menekan kedua tombol volume dengan selisih paling lama seperempat detik dan melepaskan salah satunya dalam satu detik. Belum ditetapkan secara default. Saat sentuhan terkunci, kedua tombol membuka kunci sentuhan sebagai gantinya. Menahan kedua tombol lebih lama, seperti untuk pintasan aksesibilitas Android, tidak menjalankan apa pun. Tombol yang ditekan lebih dulu berfungsi seperti saat ditekan tanpa tombol lain. Jika tombol pertama tidak memiliki perintah, volume berubah satu langkah. Perintah ini hanya berjalan saat layar menyala atau saat layar kunci tampil di layar selalu aktif, dan tidak berjalan saat SandFly dijeda, selama panggilan, selama pembacaan berkelanjutan, atau saat ada jari di layar.

**Durasi tekan lama tombol volume** mengatur berapa lama Anda harus menahan tombol agar dihitung sebagai tekan lama: **Default sistem**, atau dari 0,3 hingga 1 detik.

**Tekan lama tombol naikkan volume sambil menyentuh layar** dan **Tekan lama tombol turunkan volume sambil menyentuh layar** menjalankan perintahnya saat Anda menahan satu jari di layar dan menahan tombol volume, misalnya **Tambah kecepatan bicara** dan **Kurangi kecepatan bicara**. Setiap tekan lama menjalankan perintah satu kali. Penekanan yang lebih singkat mengubah volume ucapan, seperti saat ada satu jari di layar. Setelah perintah dijalankan, mengangkat jari tidak mengaktifkan apa pun dan tidak mengetik apa pun. Selama panggilan, keduanya hanya berjalan jika **Perintah tombol volume saat panggilan** aktif.

Dalam kondisi berikut, penekanan tidak menjalankan perintah, dan tombol mengubah volume seperti biasa:

- Saat layar mati, kecuali saat layar kunci tampil di layar selalu aktif (always-on display), atau saat **Pintasan tombol volume saat layar mati** aktif. Lihat [](#buttons-screen-off).
- Selama panggilan telepon, atau saat aplikasi memutar audio panggilan, kecuali **Perintah tombol volume saat panggilan** aktif.
- Saat asisten suara seperti Gemini berbicara dengan volume asisten, yang hanya dapat diubah oleh Android.
- Saat ada jari di layar, kecuali untuk tekan lama sambil menyentuh layar, atau selama pembacaan berkelanjutan.
- Saat aplikasi Shortcut Menu ditampilkan, atau aplikasi yang dicentang di **Abaikan tombol volume di aplikasi**. Lihat [](#buttons-ignored-apps).

**Perintah tombol volume saat panggilan**: selama panggilan telepon, atau saat aplikasi seperti WhatsApp atau Telegram memutar audio panggilan, tekan dua kali, tekan tiga kali, dan tekan lama menjalankan perintahnya. Tekan sekali, dan tekanan yang tidak membentuk perintah, mengubah volume panggilan. Jika tombol memiliki perintah tekan dua kali atau tekan tiga kali, volume berubah 0,3 detik setelah Anda melepas tombol. **Tekan tombol naikkan volume** dan **Tekan tombol turunkan volume** tidak berjalan selama panggilan. Tombol tanpa perintah tekan dua kali, tekan tiga kali, atau tekan lama langsung mengubah volume panggilan. Nonaktif secara default. Saat layar mati selama panggilan, misalnya saat ponsel di dekat telinga, tombol mengubah volume seperti biasa.

Di sebagian besar ponsel, saat panggilan telepon berdering, Android menggunakan setiap penekanan tombol volume untuk membisukan nada dering, sehingga penekanan tidak sampai ke SandFly. Untuk menjawab panggilan telepon, tetapkan **Jawab panggilan** ke sebuah gerakan. Lihat [](#commands-assign). Di ponsel yang penekanannya sampai ke SandFly, saat panggilan telepon berdering, hanya tombol volume dengan perintah **Jawab panggilan**, **Akhiri panggilan**, atau **Ucapkan penelepon** pada salah satu penekanannya yang menjalankan perintah.

#### Perintah saat layar terkunci {#buttons-commands-locked}

Kategori **Saat layar terkunci** di layar **Tombol volume** memiliki rangkaian penekanan kedua: **Tekan tombol naikkan volume**, **Tekan dua kali tombol naikkan volume**, **Tekan tiga kali tombol naikkan volume**, **Tekan lama tombol naikkan volume**, penekanan yang sama untuk tombol turunkan volume, dan **Tekan tombol naikkan dan turunkan volume bersamaan**. Saat layar kunci tampil, penekanan dengan perintah di kategori ini menjalankan perintahnya. Penekanan tanpa perintah di kategori ini menjalankan perintah dari rangkaian di atas. Penekanan pertama sebuah tombol menentukan rangkaian mana yang berlaku hingga penekanannya berakhir. Semuanya belum ditetapkan secara default, sehingga tombol volume berfungsi sama saat terkunci maupun tidak hingga Anda menetapkan perintah. **Tekan tombol naikkan volume** dan **Tekan tombol turunkan volume** hanya muncul saat **SandFly menangani setiap penekanan tombol volume** aktif. Saat **Pintasan tombol volume saat layar mati** aktif, penekanan saat layar mati juga menggunakan rangkaian ini, kecuali **Tekan tombol naikkan dan turunkan volume bersamaan**, yang tidak berjalan saat layar mati. Saat sentuhan terkunci, kedua tombol volume membuka kunci sentuhan, bukan menjalankan **Tekan tombol naikkan dan turunkan volume bersamaan**. Kondisi di atas, saat penekanan tidak menjalankan perintah, juga berlaku untuk rangkaian ini.

### Mencegah penekanan tombol volume diteruskan ke Android {#buttons-take-all}

- **SandFly menangani setiap penekanan tombol volume**: saat layar menyala, setiap penekanan tombol volume masuk ke SandFly. Penekanan dengan perintah menjalankan perintahnya, sedangkan penekanan lain, termasuk menahan tombol, tidak mengubah volume. Saat setelan ini aktif, setelan **Tekan tombol naikkan volume** dan **Tekan tombol turunkan volume** muncul. Keduanya menetapkan perintah untuk sekali tekan. Nonaktif secara default.
- **Sembunyikan panel volume**: saat layar menyala, penekanan tanpa perintah akan mengubah volume tanpa menampilkan panel volume Android. Nonaktif secara default. Jika kedua setelan aktif, penekanan tanpa perintah tidak mengubah volume.

Kedua setelan ini tetap membiarkan tombol ditangani Android saat layar mati, selama panggilan telepon atau saat aplikasi memutar audio panggilan, saat asisten suara berbicara dengan volume asisten, saat panggilan berdering, saat SandFly dijeda, dan saat kedua tombol volume ditahan. Penyesuaian penggeser, pergerakan kursor, dan volume ucapan dengan satu jari di layar tetap berfungsi.

### Abaikan tombol volume di aplikasi {#buttons-ignored-apps}

**Abaikan tombol volume di aplikasi** mencantumkan aplikasi, masing-masing dengan kotak centang. Saat aplikasi yang dicentang berada di depan, SandFly menyerahkan setiap penekanan dan pelepasan tombol volume kepada Android. Penekanan tidak menjalankan perintah, tidak mengubah volume ucapan meskipun ada jari di layar, serta tidak menyesuaikan penggeser, berpindah di dalam teks, atau menggerakkan kursor. **SandFly menangani setiap penekanan tombol volume** dan **Sembunyikan panel volume** tidak berlaku. Gunakan setelan ini untuk aplikasi yang langsung menangani tombol volume, seperti pembaca layar lain. Menekan kedua tombol volume tetap membuka kunci sentuhan saat sentuhan terkunci (lihat [](#touch-lock)), dan **Tekanan tombol volume untuk melanjutkan** tetap melanjutkan SandFly saat dijeda (lihat [](#pause-resume)). Tidak ada aplikasi yang dicentang secara default.

### Pintasan tombol volume saat layar mati {#buttons-screen-off}

Saat **Pintasan tombol volume saat layar mati** aktif, penekanan tombol volume yang memiliki perintah tetap menjalankan perintahnya saat layar mati. Perintah dari **Saat layar terkunci** didahulukan jika sudah ditetapkan. Lihat [](#buttons-commands-locked). Penekanan tanpa perintah mengubah volume. Setelan ini memerlukan Shizuku dan tidak ditampilkan jika SandFly menggunakan root, bukan Shizuku, atau di jam tangan. Lihat [](#updates-shizuku). Saat Anda pertama kali mengaktifkannya, Shizuku meminta Anda mengizinkan SandFly. Nonaktif secara default.

### Tombol bisukan {#buttons-mute-key}

Di ponsel yang memiliki tombol bisukan, seperti Zinwa Q25, **Tombol volume** memiliki dua setelan tambahan:

- **Tahan tombol bisukan untuk mendikte di kolom teks**: saat kolom teks memiliki fokus input, keyboard tampil atau terhubung, dan tidak ada panggilan aktif, menahan tombol bisukan menjalankan **Dikte**. Perekaman dimulai saat Anda menekan tombol dan berhenti saat Anda melepaskannya, lalu SandFly mengetikkan teksnya. Menekan tombol ini selama dikte ke kolom teks berlangsung menghentikan dikte. Aktif secara default. Lihat [](#typing-dictate).
- **Saat tombol bisukan ditekan**: perintah yang dijalankan saat Anda menekan tombol bisukan di tempat lain. Daftarnya sama dengan daftar perintah gerakan. Tidak ditetapkan secara default.

Jika kedua setelan tidak mengambil penekanan tombol bisukan, penekanan diteruskan ke peta tombol, lalu ke Android. Di peta tombol ponsel berkeyboard dan di peta tombol kustom, tombol bisukan dapat menjadi pintasan keyboard tersendiri. Lihat [](#keyboards-keymaps).

### Volume ucapan saat SandFly berbicara {#buttons-samsung}

Di luar pembacaan berkelanjutan, dan tanpa jari di layar, tombol volume mengubah volume yang sama, misalnya volume media, baik saat SandFly berbicara maupun diam.

Agar tombol volume mengubah volume ucapan saat SandFly berbicara, aktifkan **Tombol volume mengubah volume ucapan saat SandFly berbicara**. Penekanan berturut-turut dalam satu detik mengubah volume yang sama. Nonaktif secara default.

Ponsel Samsung, dan beberapa ponsel lain, mengubah volume ucapan jika Anda menekan tombol volume saat SandFly berbicara atau dalam satu detik setelahnya. SandFly menahan penekanan ini agar tidak sampai ke Android, lalu mengubah volume media sebagai gantinya, atau volume dering jika One UI memakainya. Jika setelan ini aktif, SandFly melakukannya hanya setelah ucapan selesai. Saat aplikasi memutar media dan SandFly memiliki akses notifikasi, atau saat asisten suara berbicara dengan volume asisten, penekanan diteruskan ke Android dan mengubah volume aplikasi itu. Di aplikasi kamera, penekanan diteruskan ke aplikasi kamera untuk mengambil foto atau mulai merekam. Penekanan tombol volume yang memiliki perintah di **Tombol volume** tetap menjalankan perintahnya di semua aplikasi.

### Umpan balik perubahan volume {#buttons-feedback}

**Umpan balik perubahan volume** mengatur apa yang diputar SandFly saat sebuah volume berubah:

- **Nonaktif**.
- **Nada**: nada singkat pada setiap langkah perubahan, diputar dengan volume yang sedang diubah.
- **Ucapan**: setelah langkah terakhir, SandFly mengucapkan tingkat baru dan jenis volume yang berubah, seperti "60 persen, volume Musik". Ini adalah setelan default. Jika volume yang sama berubah lagi dalam 3 detik, hanya tingkatnya yang diucapkan, seperti "50 persen". Namanya diucapkan lagi untuk volume lain atau setelah jeda.
- **Nada dan ucapan**.

Jika nada digunakan, **Bisukan nada saat media diputar** mematikan nada saat aplikasi memutar media. Jika ucapan digunakan, **Bisukan ucapan saat media diputar** mematikan pengumuman saat aplikasi memutar media, dan **Hentikan ucapan untuk mengumumkan volume** menghentikan ucapan yang sedang berlangsung agar volume dapat diumumkan. Kedua setelan media nonaktif secara default, sedangkan **Hentikan ucapan untuk mengumumkan volume** aktif.

Jika ucapan digunakan, **Ucapkan perubahan volume saat layar terkunci** mengumumkan volume selama layar kunci ditampilkan. Jika nonaktif, perubahan volume di layar kunci tidak diumumkan; nada tetap diputar jika dipilih. Aktif secara default.

Jika ucapan digunakan, **Ubah volume ucapan tanpa pengumuman saat SandFly berbicara** menghilangkan pengumuman saat tombol volume mengubah volume ucapan selama SandFly berbicara atau masih memiliki ucapan dalam antrean. Dengan begitu, ucapan berlanjut dengan volume baru. Penekanan berturut-turut dalam satu detik dihitung sebagai satu rangkaian, dan seluruh rangkaian tetap tidak diumumkan meskipun ucapan sudah selesai. Nada tetap diputar jika dipilih. Penekanan saat ada jari di layar, penekanan saat SandFly tidak berbicara, dan perubahan dari panel volume atau aplikasi tetap diumumkan. Di luar pembacaan berkelanjutan, tombol volume mengubah volume ucapan saat SandFly berbicara hanya jika **Tombol volume mengubah volume ucapan saat SandFly berbicara** aktif. Nonaktif secara default.

Perubahan volume oleh SandFly, seperti melalui perintah volume, tidak diberi umpan balik. Perubahan volume oleh aplikasi lain tetap diberi umpan balik. Selama panggilan telepon, dan saat panggilan berdering, tidak ada nada maupun pengumuman. Tidak ada nada selama panggilan aplikasi atau saat SandFly dijeda.

### Sensor {#buttons-sensors}

Fitur berikut menggunakan sensor ponsel. Masing-masing diatur di layar yang disebutkan di sini.

- **Ketuk belakang**: dua, tiga, atau empat ketukan di bagian belakang ponsel menjalankan perintah. Atur di **Gerakan** > **Ketuk belakang**. Lihat [](#gestures-back-tap).
- **Goyangkan**: menggoyangkan ponsel menjalankan perintah. Atur di **Gerakan** > **Goyangkan**. Lihat [](#gestures-shake).
- **Tutupi sensor jarak untuk menghentikan ucapan**: menutupi sensor jarak menghentikan ucapan. Nonaktif secara default. Atur di **Ucapan** > **Tutupi sensor jarak untuk menghentikan ucapan**. Lihat [](#speech-stop).
- **Kunci sentuhan secara otomatis** > **Saat sensor jarak tertutup**: sentuhan dikunci saat sesuatu menutupi sensor jarak. **Saat sensor jarak tertutup selama panggilan** melakukan hal yang sama, tetapi hanya selama panggilan. Lihat [](#touch-lock).
- **Goyangkan untuk berhenti** dan **Lambaikan tangan untuk berhenti**: menggoyangkan ponsel, atau menggerakkan tangan di atas sensor jarak, menghentikan pembacaan notifikasi. Atur di **Notifikasi** > **Berhenti membaca**. Lihat [](#notifications-stop).
- **Speaker saat jauh dari telinga**: panggilan berpindah ke speaker saat Anda menjauhkan ponsel dari telinga, dan kembali ke speaker telinga saat Anda mendekatkannya ke telinga. Atur di **Output audio** > **Speaker saat jauh dari telinga**. Memerlukan Android 12 atau lebih baru. Lihat [](#sound-calls).
