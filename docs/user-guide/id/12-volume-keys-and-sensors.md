## Tombol volume dan sensor {#buttons}

**Tombol volume** di setelan SandFly mengatur fungsi tombol volume saat SandFly aktif, yaitu menyesuaikan penggeser, menggerakkan kursor, dan menjalankan perintah. Layar ini juga mengatur umpan balik saat volume berubah. Bagian terakhir bab ini mencantumkan fitur yang menggunakan sensor ponsel.

### Tombol volume dan volume ucapan {#buttons-speech-volume}

Untuk mengubah volume ucapan dari layar mana pun, tahan satu jari di layar lalu tekan tombol naikkan volume atau turunkan volume. Jika tombol ditahan, tombol dapat menjalankan perintah. Lihat [](#buttons-commands). Tombol volume juga mengubah volume ucapan selama pembacaan berkelanjutan. Volume ucapan dan setelan volume lainnya dijelaskan di [](#sound).

Menekan kedua tombol volume secara bersamaan membuka kunci sentuhan saat sentuhan terkunci. Lihat [](#touch-lock). Jika sentuhan tidak terkunci, tindakan ini menjalankan perintah **Tekan tombol naikkan dan turunkan volume bersamaan**, jika ada. Lihat [](#buttons-commands). Menahan kedua tombol untuk pintasan aksesibilitas Android tidak menjalankan perintah SandFly apa pun.

### Menyesuaikan penggeser dan menggerakkan kursor {#buttons-sliders-cursor}

- **Tombol volume menyesuaikan penggeser**: saat penggeser memiliki fokus, tombol naikkan volume dan turunkan volume mengubah nilai penggeser, bukan mengubah volume, dan SandFly mengucapkan nilai baru. Tahan tombol untuk terus mengubah nilai. Nonaktif secara default.
- **Tombol volume menggerakkan kursor**: saat kolom teks memiliki fokus, tombol naikkan volume menggerakkan kursor mundur satu karakter, sedangkan tombol turunkan volume menggerakkannya maju satu karakter. SandFly mengucapkan karakter tersebut. Nonaktif secara default.

Jika tombol juga memiliki perintah untuk salah satu penekanannya (lihat [](#buttons-commands)), penekanan itu menjalankan perintah tersebut, dan penekanan tanpa perintah menyesuaikan penggeser atau menggerakkan kursor setelah selesai, bukan mengubah volume.

Saat fokus berada pada item lain, atau saat layar mati, tombol volume mengubah volume seperti biasa. Dengan satu jari di layar atau selama pembacaan berkelanjutan, tombol volume tetap mengubah volume ucapan.

### Menjalankan perintah dengan tombol volume {#buttons-commands}

Setiap tombol volume dapat menjalankan perintah untuk tekan dua kali, tekan tiga kali, tekan lama, dan tekan lama dengan satu jari di layar: **Tekan dua kali tombol naikkan volume**, **Tekan tiga kali tombol naikkan volume**, **Tekan lama tombol naikkan volume**, **Tekan dua kali tombol turunkan volume**, **Tekan tiga kali tombol turunkan volume**, **Tekan lama tombol turunkan volume**, **Tekan lama tombol naikkan volume sambil menyentuh layar**, dan **Tekan lama tombol turunkan volume sambil menyentuh layar**. Semuanya belum ditetapkan secara default.

Untuk menetapkan perintah ke suatu penekanan:

1. Buka **Tombol volume**.
2. Pilih jenis penekanan, seperti **Tekan dua kali tombol turunkan volume**.
3. Pilih perintah dari daftar, yang sama seperti daftar untuk gerakan. Lihat [](#commands).

Tombol yang tidak memiliki perintah sama sekali langsung mengubah volume seperti biasa. Jika tombol memiliki perintah tekan dua kali atau tiga kali, penekanan sekali baru mengubah volume 0,3 detik setelah Anda melepaskan tombol, asalkan tidak ada penekanan berikutnya. Saat tombol memiliki perintah tekan lama, menahannya akan menjalankan perintah tersebut, bukan mengubah volume berulang kali.

**Tekan tombol naikkan dan turunkan volume bersamaan** menjalankan perintahnya, seperti **Kunci atau buka kunci sentuhan**, saat Anda menekan kedua tombol volume dengan selisih paling lama seperempat detik dan melepaskan salah satunya dalam satu detik. Belum ditetapkan secara default. Saat sentuhan terkunci, kedua tombol membuka kunci sentuhan sebagai gantinya. Menahan kedua tombol lebih lama, seperti untuk pintasan aksesibilitas Android, tidak menjalankan apa pun. Penekanan tombol pertama diperlakukan seperti saat ditekan sendiri: jika tombol itu tidak memiliki perintah, volume berubah satu langkah. Perintah ini hanya berjalan saat layar menyala atau saat layar kunci tampil di layar selalu aktif, dan tidak berjalan saat SandFly dijeda, selama panggilan, selama pembacaan berkelanjutan, atau saat ada jari di layar.

**Durasi tekan lama tombol volume** mengatur berapa lama Anda harus menahan tombol agar dihitung sebagai tekan lama: **Default sistem**, atau dari 0,3 hingga 1 detik.

**Tekan lama tombol naikkan volume sambil menyentuh layar** dan **Tekan lama tombol turunkan volume sambil menyentuh layar** menjalankan perintahnya saat Anda menahan satu jari di layar dan menahan tombol volume, misalnya **Tambah kecepatan bicara** dan **Kurangi kecepatan bicara**. Perintah dijalankan satu kali untuk setiap tekan lama. Penekanan yang lebih singkat mengubah volume ucapan, seperti saat ada satu jari di layar. Setelah perintah dijalankan, mengangkat jari tidak mengaktifkan apa pun dan tidak mengetik apa pun. Selama panggilan, keduanya hanya berjalan jika **Perintah tombol volume saat panggilan** aktif.

Dalam kondisi berikut, penekanan tidak menjalankan perintah, dan tombol mengubah volume seperti biasa:

- Saat layar mati, kecuali jika layar kunci tampil di layar selalu aktif (always-on display), atau jika **Pintasan tombol volume saat layar mati** aktif. Lihat [](#buttons-screen-off).
- Selama panggilan telepon, atau saat aplikasi memutar audio panggilan, kecuali **Perintah tombol volume saat panggilan** aktif.
- Saat asisten suara seperti Gemini berbicara dengan volume asisten, yang hanya dapat diubah oleh Android.
- Saat ada jari di layar, kecuali untuk tekan lama sambil menyentuh layar, atau selama pembacaan berkelanjutan.
- Saat aplikasi Shortcut Menu ditampilkan, atau aplikasi yang dicentang di **Abaikan tombol volume di aplikasi**. Lihat [](#buttons-ignored-apps).

**Perintah tombol volume saat panggilan**: selama panggilan telepon, atau saat aplikasi seperti WhatsApp atau Telegram memutar audio panggilan, tekan dua kali, tekan tiga kali, dan tekan lama menjalankan perintahnya. Tekan sekali, dan tekanan yang tidak membentuk perintah, mengubah volume panggilan, 0,3 detik setelah Anda melepas tombol jika tombol itu memiliki perintah tekan dua kali atau tekan tiga kali. **Tekan tombol naikkan volume** dan **Tekan tombol turunkan volume** tidak berjalan selama panggilan. Tombol tanpa perintah tekan dua kali, tekan tiga kali, atau tekan lama langsung mengubah volume panggilan. Nonaktif secara default. Saat layar mati selama panggilan, misalnya saat ponsel di dekat telinga, tombol mengubah volume seperti biasa.

Di sebagian besar ponsel, saat panggilan telepon berdering, Android menggunakan setiap penekanan tombol volume untuk membisukan nada dering, dan penekanan itu tidak sampai ke SandFly. Untuk menjawab panggilan telepon, tetapkan **Jawab panggilan** ke sebuah gerakan. Lihat [](#commands-assign). Di ponsel yang penekanannya sampai ke SandFly, hanya tombol volume yang memiliki perintah **Jawab panggilan**, **Akhiri panggilan**, atau **Ucapkan penelepon** pada salah satu penekanannya yang menjalankan perintah saat panggilan telepon berdering.

#### Perintah saat layar terkunci {#buttons-commands-locked}

Kategori **Saat layar terkunci** di layar **Tombol volume** memiliki rangkaian penekanan kedua: **Tekan tombol naikkan volume**, **Tekan dua kali tombol naikkan volume**, **Tekan tiga kali tombol naikkan volume**, **Tekan lama tombol naikkan volume**, penekanan yang sama untuk tombol turunkan volume, dan **Tekan tombol naikkan dan turunkan volume bersamaan**. Saat layar kunci tampil, penekanan yang memiliki perintah di sana menjalankan perintah itu, sedangkan penekanan yang belum ditetapkan di sana menjalankan perintahnya dari rangkaian di atas. Penekanan pertama sebuah tombol menentukan rangkaian mana yang berlaku hingga penekanannya berakhir. Semuanya belum ditetapkan secara default, sehingga tombol volume berfungsi sama saat terkunci maupun tidak hingga Anda menetapkan perintah. **Tekan tombol naikkan volume** dan **Tekan tombol turunkan volume** hanya muncul saat **SandFly menangani setiap penekanan tombol volume** aktif. Saat **Pintasan tombol volume saat layar mati** aktif, penekanan saat layar mati juga menggunakan rangkaian ini, kecuali **Tekan tombol naikkan dan turunkan volume bersamaan**, yang tidak berjalan saat layar mati. Saat sentuhan terkunci, kedua tombol volume membuka kunci sentuhan, bukan menjalankan **Tekan tombol naikkan dan turunkan volume bersamaan**. Kondisi di atas, saat penekanan tidak menjalankan perintah, juga berlaku untuk rangkaian ini.

### Mencegah penekanan tombol volume diteruskan ke Android {#buttons-take-all}

- **SandFly menangani setiap penekanan tombol volume**: saat layar menyala, setiap penekanan tombol volume masuk ke SandFly. Penekanan yang memiliki perintah menjalankan perintah itu, sedangkan penekanan lain, termasuk menahan tombol, tidak mengubah volume. Saat setelan ini aktif, setelan **Tekan tombol naikkan volume** dan **Tekan tombol turunkan volume** muncul. Keduanya menetapkan perintah untuk sekali tekan. Nonaktif secara default.
- **Sembunyikan panel volume**: saat layar menyala, penekanan tanpa perintah akan mengubah volume tanpa menampilkan panel volume Android. Nonaktif secara default. Jika kedua setelan aktif, penekanan tanpa perintah tidak mengubah volume.

Kedua setelan tersebut tetap membiarkan tombol ditangani Android saat layar mati, selama panggilan telepon atau saat aplikasi memutar audio panggilan, saat asisten suara berbicara dengan volume asisten, saat panggilan berdering, saat SandFly dijeda, dan saat kedua tombol volume ditahan. Penyesuaian penggeser, pergerakan kursor, dan volume ucapan dengan satu jari di layar tetap berfungsi.

### Abaikan tombol volume di aplikasi {#buttons-ignored-apps}

**Abaikan tombol volume di aplikasi** mencantumkan aplikasi, masing-masing dengan kotak centang. Saat aplikasi yang dicentang berada di depan, SandFly menyerahkan setiap penekanan dan pelepasan tombol volume kepada Android. Penekanan tidak menjalankan perintah, tidak mengubah volume ucapan meskipun ada jari di layar, serta tidak menyesuaikan penggeser atau menggerakkan kursor. **SandFly menangani setiap penekanan tombol volume** dan **Sembunyikan panel volume** tidak berlaku. Gunakan setelan ini untuk aplikasi yang menggunakan tombol volume sendiri, seperti pembaca layar lain. Menekan kedua tombol volume tetap membuka kunci sentuhan saat sentuhan terkunci (lihat [](#touch-lock)), dan **Tekanan tombol volume untuk melanjutkan** tetap melanjutkan SandFly saat dijeda (lihat [](#pause-resume)). Tidak ada aplikasi yang dicentang secara default.

### Pintasan tombol volume saat layar mati {#buttons-screen-off}

Jika **Pintasan tombol volume saat layar mati** aktif, penekanan tombol volume yang memiliki perintah tetap menjalankannya saat layar mati, dengan perintah dari **Saat layar terkunci** jika ditetapkan. Lihat [](#buttons-commands-locked). Penekanan tanpa perintah mengubah volume. Setelan ini memerlukan Shizuku. Setelan ini tidak ditampilkan jika SandFly menggunakan root, bukan Shizuku, dan tidak ditampilkan di jam tangan. Lihat [](#updates-shizuku). Saat Anda pertama kali mengaktifkannya, Shizuku meminta Anda mengizinkan SandFly. Nonaktif secara default.

### Tombol bisukan {#buttons-mute-key}

Di ponsel yang memiliki tombol bisukan, seperti Zinwa Q25, **Tombol volume** memiliki dua setelan tambahan:

- **Tahan tombol bisukan untuk mendikte di kolom teks**: saat kolom teks memiliki fokus input, keyboard tampil atau terhubung, dan tidak ada panggilan aktif, menahan tombol bisukan menjalankan **Dikte**. Perekaman dimulai saat Anda menekan tombol dan berhenti saat Anda melepaskannya, lalu SandFly mengetikkan teksnya. Menekan tombol ini selama dikte ke kolom teks berlangsung akan menghentikan dikte tersebut. Aktif secara default. Lihat [](#typing-dictate).
- **Saat tombol bisukan ditekan**: perintah yang dijalankan saat Anda menekan tombol bisukan di tempat lain. Daftarnya sama seperti untuk gerakan. Tidak ditetapkan secara default.

Jika tidak ada setelan yang mengambil penekanan tersebut, penekanan diteruskan ke peta tombol, lalu ke Android. Di peta tombol ponsel berkeyboard dan di peta tombol kustom, tombol bisukan dapat menjadi pintasan keyboard tersendiri. Lihat [](#keyboards-keymaps).

### Volume ucapan saat SandFly berbicara {#buttons-samsung}

Di luar pembacaan berkelanjutan, dan tanpa jari di layar, tombol volume mengubah volume yang sama saat SandFly berbicara seperti saat SandFly diam, seperti volume media.

Agar tombol volume mengubah volume ucapan saat SandFly berbicara, aktifkan **Tombol volume mengubah volume ucapan saat SandFly berbicara**. Penekanan yang berturut-turut dalam satu detik mengubah volume yang sama. Nonaktif secara default.

Ponsel Samsung, dan beberapa ponsel lain, mengubah volume ucapan jika Anda menekan tombol volume saat SandFly berbicara atau dalam satu detik setelahnya. SandFly menahan penekanan ini agar tidak sampai ke Android, lalu mengubah volume media sebagai gantinya, atau volume dering jika One UI memakainya. Jika setelan ini aktif, SandFly melakukannya hanya setelah ucapan selesai. Saat aplikasi memutar media dan SandFly memiliki akses notifikasi, atau saat asisten suara berbicara dengan volume asisten, penekanan tersebut diteruskan ke Android dan mengubah volume aplikasi itu. Di aplikasi kamera, penekanan tersebut diteruskan ke aplikasi, yang menggunakannya untuk mengambil foto atau mulai merekam. Penekanan tombol volume yang memiliki perintah di **Tombol volume** tetap menjalankan perintahnya di semua aplikasi.

### Umpan balik perubahan volume {#buttons-feedback}

**Umpan balik perubahan volume** mengatur apa yang diputar SandFly saat sebuah volume berubah:

- **Nonaktif**.
- **Nada**: nada singkat pada setiap langkah perubahan, diputar dengan volume yang sedang diubah.
- **Ucapan**: setelah langkah terakhir, SandFly mengucapkan jenis volume yang berubah dan tingkat barunya, seperti "Volume media disetel ke 60 persen". Ini adalah setelan default.
- **Nada dan ucapan**.

Jika nada digunakan, **Bisukan nada saat media diputar** mematikan nada saat aplikasi memutar media. Jika ucapan digunakan, **Bisukan ucapan saat media diputar** mematikan pengumuman saat aplikasi memutar media, dan **Hentikan ucapan untuk mengumumkan volume** menghentikan ucapan yang sedang berlangsung agar volume dapat diumumkan. Kedua setelan untuk media tersebut nonaktif secara default, sedangkan **Hentikan ucapan untuk mengumumkan volume** aktif.

Jika ucapan digunakan, **Ubah volume ucapan tanpa pengumuman saat SandFly berbicara** menghilangkan pengumuman saat tombol volume mengubah volume ucapan selama SandFly berbicara atau masih memiliki ucapan dalam antrean. Dengan begitu, ucapan berlanjut dengan volume baru. Penekanan yang berturut-turut dalam satu detik dihitung sebagai satu rangkaian, dan rangkaian itu tetap tidak diumumkan meskipun ucapan sudah selesai. Nada tetap diputar jika dipilih. Penekanan saat ada jari di layar, penekanan saat SandFly tidak berbicara, dan perubahan dari panel volume atau aplikasi tetap diumumkan. Di luar pembacaan berkelanjutan, tombol volume mengubah volume ucapan saat SandFly berbicara hanya jika **Tombol volume mengubah volume ucapan saat SandFly berbicara** aktif. Nonaktif secara default.

Perubahan volume yang dilakukan SandFly sendiri, seperti melalui perintah volume, tidak diberi umpan balik. Perubahan volume yang dilakukan aplikasi lain tetap diberi umpan balik. Tidak ada nada selama panggilan atau saat SandFly dijeda.

### Sensor {#buttons-sensors}

Fitur berikut menggunakan sensor ponsel. Masing-masing diatur di layar yang disebutkan di sini.

- **Ketuk belakang**: dua, tiga, atau empat ketukan di bagian belakang ponsel menjalankan perintah. Atur di **Gerakan** > **Ketuk belakang**. Lihat [](#gestures-back-tap).
- **Goyangkan**: menggoyangkan ponsel menjalankan perintah. Atur di **Gerakan** > **Goyangkan**. Lihat [](#gestures-shake).
- **Tutupi sensor jarak untuk menghentikan ucapan**: menutupi sensor jarak menghentikan ucapan. Nonaktif secara default. Atur di **Ucapan** > **Tutupi sensor jarak untuk menghentikan ucapan**. Lihat [](#speech-stop).
- **Kunci sentuhan secara otomatis** > **Saat sensor jarak tertutup**: sentuhan dikunci saat sesuatu menutupi sensor jarak. **Saat sensor jarak tertutup selama panggilan** melakukan hal yang sama, tetapi hanya selama panggilan. Lihat [](#touch-lock).
- **Goyangkan untuk berhenti** dan **Lambaikan tangan untuk berhenti**: menggoyangkan ponsel, atau menggerakkan tangan di atas sensor jarak, menghentikan pembacaan notifikasi. Atur di **Notifikasi** > **Berhenti membaca**. Lihat [](#notifications-stop).
- **Speaker saat jauh dari telinga**: panggilan berpindah ke speaker saat Anda menjauhkan ponsel dari telinga, dan kembali ke speaker telinga saat Anda mendekatkannya ke telinga. Atur di **Output audio** > **Speaker saat jauh dari telinga**. Memerlukan Android 12 atau yang lebih baru. Lihat [](#sound-calls).
