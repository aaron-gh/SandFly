## Menjelajahi dan membaca layar {#reading}

SandFly membacakan item yang sedang menerima fokus SandFly. Anda memindahkan fokus dengan menyentuh layar, menggeser, atau menggunakan keyboard atau penampil braille, lalu SandFly membacakan setiap item yang dituju. Bab ini menjelaskan cara berpindah di layar, membaca teks per bagian, membaca terus-menerus, dan menggulir, serta mencantumkan setelan pada layar **Navigasi**.

Gerakan dalam bab ini berasal dari tata letak gerakan default, yaitu **Gerakan SandFly**. Jika **Gerakan** > **Tata letak gerakan** diatur ke **Gerakan VoiceOver**, beberapa gerakan akan berbeda. Untuk melihat semua gerakan default, lihat [](#appendix-gestures). Untuk mengubah gerakan, lihat [](#gestures).

### Fokus SandFly {#reading-focus}

Fokus SandFly adalah item yang dibacakan dan ditindaklanjuti oleh SandFly. Sebuah kotak persegi panjang di layar menunjukkan posisinya. Untuk mengubah tampilannya, lihat [](#display).

Fokus SandFly terpisah dari fokus masukan, yaitu item yang menerima ketikan dari keyboard. Kolom teks, dan sebagian konten web, dapat memiliki fokus masukan sementara fokus SandFly berada di tempat lain.

Sebuah item dapat berupa tombol, baris teks, baris daftar, gambar, atau apa pun yang ditampilkan aplikasi. Aplikasi menentukan bagaimana layarnya dibagi menjadi item. Saat sebuah item berisi teks lain di dalamnya, SandFly membacakan semuanya sebagai satu item, kecuali **Navigasi** > **Fokuskan teks di dalam item secara terpisah** disetel ke pilihan selain **Nonaktif**. Tombol tanpa label di dalam sebuah item dilewati, kecuali **Navigasi** > **Fokuskan tombol tanpa label di dalam item** aktif. Lihat [](#reading-navigation-settings).

Sebagian item, seperti jawaban panjang di ChatGPT, lebih tinggi dari layar dan memuat judul, tetapi tidak memiliki teks, status, atau tindakan di luar isinya. Item seperti ini dibacakan sebagai dokumen: judul dan paragraf di dalamnya mendapat fokus sesuai urutannya. Mengaktifkan sebuah paragraf akan mengaktifkan seluruh item.

### Jelajahi dengan sentuhan {#reading-explore}

Sentuh layar dan gerakkan jari Anda. SandFly memfokuskan dan membacakan item di bawah jari Anda. Saat jari Anda bergerak di atas bagian layar yang kosong, SandFly memutar suara.

Setelah Anda menyentuh layar, SandFly menunggu sebentar sebelum memfokuskan item di bawah jari Anda agar dapat membedakan gerakan dari sentuhan. Untuk mengubah waktu tunggu ini, buka **Sentuhan** > **Penundaan fokus**. Nilai default adalah 0,1 detik. Setelan sentuhan dijelaskan di [](#touch).

- Menyentuh area di antara ikon-ikon layar utama tidak membacakan halaman, seperti "Layar utama 1 dari 2". Halaman tetap dapat dicapai dengan menggeser.
- Jendela picture-in-picture, seperti video yang diputar di atas layar utama, diperlakukan sebagai satu item dengan nama aplikasi, diikuti "picture in picture". Kontrol di dalam jendela menjadi tindakan item tersebut. Sentuhan tetap dapat mencapai setiap kontrol.

### Berpindah antaritem {#reading-move}

- Untuk pindah ke item berikutnya, geser ke kanan.
- Untuk pindah ke item sebelumnya, geser ke kiri.

Item dibacakan sesuai urutan yang diberikan aplikasi, biasanya dari kiri atas ke kanan bawah. Saat item berikutnya berada di luar layar dalam sebuah daftar, SandFly menggulir daftar. Lihat [](#reading-scroll).

Geseran tidak berpindah ke bilah status atau bilah navigasi. Anda mencapainya dengan sentuhan atau dengan kontrol pembacaan **Jendela**. Geseran dari aplikasi juga tidak berpindah ke keyboard di layar. Lihat [](#typing).

Di ujung layar, geseran melewati item terakhir berhenti di sana dan memutar suara. Geseran berikutnya pindah ke item pertama. Untuk mengubah perilaku ini, lihat [](#reading-wrap).

Perintah berikut memindahkan fokus ke ujung layar. Keduanya tidak memiliki gerakan secara default:

- **Fokus pada item pertama di layar**
- **Fokus pada item terakhir di layar**

Untuk menetapkan gerakan atau pintasan keyboard ke suatu perintah, lihat [](#commands).

#### Kembali ke awal {#reading-wrap}

Dengan **Navigasi** > **Kembali ke awal** aktif (setelan default), geseran melewati item terakhir akan pindah ke item pertama, dan geseran melewati item pertama akan pindah ke item terakhir. Item tujuan dibacakan dengan suara **Kembali ke awal**. Lihat [](#sound-navigation-sounds).

- **Navigasi** > **Berhenti di item terakhir sebelum kembali ke awal**: Geseran pertama melewati item terakhir atau pertama berhenti di sana dengan suara ujung, dan baru geseran berikutnya yang kembali ke awal atau akhir. Aktif secara default. Setelan ini tidak berpengaruh saat **Kembali ke awal** nonaktif.
- Saat **Kembali ke awal** nonaktif, setiap geseran atau penekanan tombol melewati item pertama atau terakhir membacakan ulang item pertama atau terakhir disertai suara ujung. Berpindah menurut judul, tautan, atau kontrol di aplikasi juga berhenti di ujung. Halaman web tetap dapat kembali ke awal karena diatur oleh halaman tersebut.

**Kembali ke awal** juga tersedia sebagai kontrol pembacaan. Tambahkan kontrol ini di layar **Kontrol pembacaan** agar Anda dapat mengaktifkan atau menonaktifkan fitur kembali ke awal dengan geseran ke atas atau ke bawah. Lihat [](#reading-controls).

**Navigasi** > **Kembali ke awal di kontrol pembacaan** mengatur apakah kontrol pembacaan yang berisi daftar nilai berputar dari nilai terakhir kembali ke nilai pertama. Contohnya **Mesin ucapan**, **Perangkat output audio**, **Tindakan**, **Alamat dan nomor**, dan **Mode suara**. Saat nonaktif, menggeser melewati nilai pertama atau terakhir membacakan ulang nilai tersebut dengan suara ujung. Selama belum Anda ubah, setelan ini mengikuti **Kembali ke awal**. Setelah Anda mengaturnya, item dan nilai dapat berperilaku berbeda.

### Mengaktifkan item {#reading-activate}

- Untuk mengaktifkan item yang difokuskan, ketuk dua kali di mana saja di layar. Ini adalah perintah **Aktifkan**.
- Untuk menyentuh lama item yang difokuskan, sama seperti sentuh lama tanpa SandFly, ketuk dua kali lalu tahan. Ini adalah perintah **Sentuh lama**.

Ketuk dua kali lalu tahan akan menahan sentuhan pada item selama jari Anda tetap menempel di layar. **Sentuh lama** yang dijalankan dari gerakan lain, tombol, atau menu akan melakukan klik lama pada item, kecuali pada item di aplikasi layar utama. Di sana, perintah ini menahan sentuhan pada item selama waktu sentuh lama, sehingga tindakan cepat aplikasi tetap terbuka.

Saat kontrol pembacaan **Tindakan** dipilih, ketukan dua kali menjalankan tindakan yang dipilih di dalamnya. Lihat [](#reading-controls).

Saat **Mengetik** > **Ketuk dua kali memindahkan kursor ke awal atau akhir** aktif, ketuk dua kali pada kolom teks yang sedang Anda ketik memindahkan kursor ke awal atau akhir teks. Lihat [](#typing-double-tap-cursor).

**Aktifkan** melakukan hal yang sama seperti ketuk dua kali dalam semua kasus ini, apa pun gerakan, pintasan keyboard, perintah suara, penampil braille, atau skrip yang menjalankannya.

**Aktifkan dengan ketukan** mengetuk bagian tengah item yang difokuskan di layar, berguna bagi item yang hanya merespons jari di layar. Perintah ini tidak memiliki gerakan secara default dan memerlukan Android 11 atau lebih baru. Di versi yang lebih lama, item diaktifkan seperti biasa.

Untuk mengaktifkan item dengan mengangkat jari atau dengan satu ketukan, lihat [](#touch).

### Kontrol pembacaan {#reading-controls}

Kontrol pembacaan menentukan apa yang terjadi saat Anda menggeser ke atas atau ke bawah. Sebagian besar kontrol pembacaan berpindah berdasarkan jenis item atau bagian teks, seperti **Judul** atau **Kata**. Sebagian lagi mengubah setelan, seperti **Kecepatan bicara**.

- Untuk memilih kontrol pembacaan berikutnya, geser ke bawah lalu ke atas, geser ke kanan atau ke bawah dengan tiga jari, atau putar searah jarum jam dengan dua jari.
- Untuk memilih kontrol pembacaan sebelumnya, geser ke atas lalu ke bawah, geser ke kiri atau ke atas dengan tiga jari, atau putar berlawanan arah jarum jam dengan dua jari.
- Untuk memilih kontrol pembacaan pertama dari daftar yang digunakan, tetapkan gerakan atau pintasan keyboard ke **Kontrol pembacaan pertama**. Secara default, perintah ini tidak memiliki gerakan atau pintasan.
- Untuk berpindah menurut kontrol pembacaan yang dipilih, geser ke bawah (maju) atau ke atas (mundur). Keduanya adalah perintah **Turunkan atau majukan kontrol pembacaan** dan **Naikkan atau mundurkan kontrol pembacaan**.
- Dengan profil gerakan **Kontrol pembacaan**, geser ke bawah dan ke atas memilih kontrol pembacaan berikutnya dan sebelumnya, sedangkan geser ke kanan dan ke kiri berpindah menurut kontrol itu. Lihat [](#gestures-profiles).
- Pada kontrol pembacaan yang mengubah nilai, seperti **Sesuaikan penggeser**, **Sesuaikan nilai**, dan **Kecepatan bicara**, arah geseran menentukan perubahannya, apa pun perintah yang dijalankan geseran: geseran ke atas atau ke kanan menaikkan nilai, sedangkan geseran ke bawah atau ke kiri menurunkannya. Ini berlaku untuk geseran lurus dengan satu hingga empat jari. Dengan bahasa yang ditulis dari kanan ke kiri, geseran ke kiri menaikkan nilai dan geseran ke kanan menurunkannya, kecuali **Gerakan** > **Cerminkan gerakan dalam bahasa kanan ke kiri** nonaktif. Dengan gerakan lain, pintasan keyboard, dan perintah penampil braille, **Naikkan atau mundurkan kontrol pembacaan** menaikkan nilai dan **Turunkan atau majukan kontrol pembacaan** menurunkannya.
- Kontrol pembacaan **Gulir** juga mengikuti arah geseran lurus: geseran ke atas atau ke kanan menggulir maju, sedangkan geseran ke bawah atau ke kiri menggulir mundur. Dengan bahasa yang ditulis dari kanan ke kiri, geseran ke kiri menggulir maju dan geseran ke kanan menggulir mundur, kecuali **Cerminkan gerakan dalam bahasa kanan ke kiri** nonaktif. Dengan gerakan lain, pintasan keyboard, dan perintah penampil braille, **Naikkan atau mundurkan kontrol pembacaan** menggulir maju dan **Turunkan atau majukan kontrol pembacaan** menggulir mundur.

SandFly membacakan nama setiap kontrol pembacaan saat Anda memilihnya. Menggeser ke kanan dan ke kiri tetap berpindah antaritem apa pun kontrol pembacaan yang dipilih, kecuali saat menggunakan **Baris dan kolom** di dalam tabel.

Kontrol pembacaan khusus, seperti **Tindakan** pada item yang memiliki tindakan atau **Baris dan kolom** di dalam tabel, hanya muncul di daftar pada tempat yang sesuai. **Kontrol pembacaan** > **Ubah kontrol pembacaan secara otomatis** (aktif secara default) memilih kontrol pembacaan khusus ini saat fokus berpindah ke item yang memakainya, seperti **Tindakan**, **Sesuaikan penggeser**, **Sesuaikan nilai**, atau **Periksa tata bahasa**. Saat fokus meninggalkan item itu, SandFly kembali memilih kontrol pembacaan sebelumnya. Nonaktifkan setelan ini agar kontrol pembacaan pilihan Anda tetap dipertahankan. Di dalam tabel, **Baris dan kolom** dipilih secara otomatis seperti ini hanya saat **Navigasi** > **Beralih ke navigasi tabel dalam tabel** aktif.

Layar **Kontrol pembacaan** mengatur kontrol pembacaan mana saja yang ada dalam daftar dan urutannya. Layar ini juga memuat daftar kontrol pembacaan, kontrol pembacaan kustom, dan huruf untuk **Tulis huruf kontrol pembacaan**, yaitu perintah untuk memilih kontrol pembacaan melalui huruf yang Anda tulis di layar, misalnya H untuk **Judul**. Semua ini dijelaskan di [](#commands).

Secara default, daftar memuat kontrol pembacaan navigasi berikut: **Karakter**, **Kata**, **Baris**, **Paragraf**, **Judul**, **Tautan**, **Kontrol**, **Penelusuran layar**, dan, di dalam tabel, **Baris dan kolom**. Anda dapat menambahkan kontrol pembacaan lain di layar **Kontrol pembacaan**.

#### Membaca teks per bagian {#reading-text}

Kontrol pembacaan berikut berpindah menyusuri teks pada item yang difokuskan, lalu berlanjut ke item berikutnya atau sebelumnya:

- **Karakter**: per karakter.
- **Kata**: per kata.
- **Baris**: per baris.
- **Kalimat**: per kalimat. Kalimat berakhir pada tanda baca akhir kalimat, termasuk tanda baca bahasa Tionghoa 。！？, dan pada akhir baris. Di halaman web, kalimat yang berlanjut ke item lain, seperti tautan di dalamnya, dibacakan per bagian. Tidak ada dalam daftar secara default, dan tidak tersedia dalam mode pemilihan. Perintah **Kalimat berikutnya** dan **Kalimat sebelumnya**, di kategori **Navigasi menurut teks**, berpindah per kalimat tanpa kontrol pembacaan.
- **Paragraf**: per paragraf.

Di kolom teks yang sedang diedit, kontrol pembacaan ini menggerakkan kursor, dan geseran tetap berada di dalam kolom. Untuk mengedit teks, lihat [](#typing). Gerakan dari profil gerakan, seperti **Navigasi menurut teks**, juga tetap berada di dalam teks item yang difokuskan. Lihat [](#gestures-profiles).

SandFly juga dapat menyusuri teks yang digambar langsung oleh aplikasi tanpa dukungan navigasi bagi pembaca layar, seperti pesan di Telegram. Dalam teks jenis ini, baris berakhir di jeda baris.

#### Berpindah berdasarkan jenis item {#reading-kinds}

Kontrol pembacaan berikut berpindah ke item berikutnya atau sebelumnya dari satu jenis tertentu. Geser ke bawah untuk berikutnya dan geser ke atas untuk sebelumnya.

- **Navigasi default**: per item, sama seperti menggeser ke kanan dan ke kiri. Tidak ada dalam daftar secara default.
- **Judul**, **Tautan**, dan **Kontrol**: judul, tautan, dan item yang dapat digunakan, seperti tombol dan kolom teks. Ketiganya berfungsi di aplikasi maupun halaman web. Dengan **Tautan**, geseran ke bawah dari item yang memiliki tautan berpindah lebih dulu ke tautan pertama di dalam item, baru kemudian ke item berikutnya.
- **Jendela**: jendela lain di layar, seperti kontrol volume atau bilah navigasi. Tidak ada dalam daftar secara default.
- **Penampung**: keluar dari penampung saat ini ke penampung berikutnya atau sebelumnya. Penampung mencakup daftar, kisi, tampilan gulir, bilah alat, bilah tab, bilah navigasi, bilah penelusuran, dan panel. Bilah di dalam bilah, seperti bilah penelusuran di dalam bilah alat, dihitung sebagai satu. Mundur memindahkan fokus ke awal penampung sebelumnya, kecuali di halaman web. Tidak ada dalam daftar secara default.
- **Navigasi vertikal**: item di bawah atau di atas. Lihat [](#reading-vertical).
- **Penanda tempat**: item yang Anda tandai di layar. Lihat [](#reading-place-markers). Tidak ada di daftar secara default.
- **Penelusuran layar**: hasil dari penelusuran layar terakhir. Lihat [](#reading-search).
- **Gulir**: menggulir daftar maju saat Anda menggeser ke atas atau ke kanan, dan mundur saat Anda menggeser ke bawah atau ke kiri. Jika daftar tidak merespons pengguliran, SandFly mengirim geseran sebagai gantinya. Tidak ada dalam daftar secara default.

Kontrol pembacaan di bawah **Navigasi elemen** dan **Tingkat judul** pada layar **Kontrol pembacaan**, seperti **Penunjuk**, **Tombol**, **Kolom teks**, **Daftar**, dan **Tabel**, berpindah berdasarkan elemen halaman web, dan juga berfungsi di aplikasi. Lihat [](#web).

**Kontrol pembacaan** > **Tautan dan Kontrol hanya di konten web** (nonaktif secara default) menyembunyikan **Tautan** dan **Kontrol** dari daftar di luar konten web. Gerakan dan pintasan keyboard ke tautan atau kontrol berikutnya maupun sebelumnya tetap berfungsi di mana saja.

#### Berpindah menurut teks atau elemen tanpa kontrol pembacaan {#reading-navigation-commands}

Anda dapat menetapkan gerakan atau pintasan keyboard untuk berpindah ke karakter, kata, baris, paragraf, judul, tautan, kontrol, penunjuk, tombol, kotak centang, tombol radio, kolom teks, kotak kombo, item yang dapat difokuskan, grafik, daftar, item daftar, tabel, tautan yang sudah dikunjungi, tautan yang belum dikunjungi, atau judul pada tingkat tertentu berikutnya atau sebelumnya. Perpindahan ini tidak mengubah kontrol pembacaan yang dipilih. Di daftar perintah gerakan, semuanya berada di bawah **Navigasi menurut teks** dan **Navigasi menurut elemen**. Lihat [](#gestures).

### Penggeser {#reading-sliders}

**Sesuaikan penggeser** menggeser penggeser satu langkah setiap kali, dengan geseran, pintasan keyboard, perintah penampil braille, atau tombol volume jika **Tombol volume menyesuaikan penggeser** aktif. Layar **Navigasi** memiliki setelan berikut di bawah **Penggeser**:

- **Langkah penggeser**: **Sesuai setelan aplikasi** (default; penggeser Android standar bergeser 5% dari rentangnya), **1%**, atau **Langkah terkecil dari rentang**: 1 pada penggeser bilangan bulat, 1% pada penggeser lainnya. **1%** dan **Langkah terkecil dari rentang** berlaku untuk penggeser yang nilainya dapat disetel SandFly; penggeser lainnya memakai langkah dari aplikasi.
- **Lewati langkah yang tidak mengubah nilai**: jika satu langkah tidak mengubah nilai yang diucapkan, SandFly terus melangkah ke arah yang sama sampai nilainya berubah, penggeser mencapai ujung rentangnya, atau sudah 200 langkah. Sentuhan atau perpindahan fokus menghentikan proses ini. Nonaktif secara default.

**Masukkan nilai**, di tindakan penggeser yang nilainya dapat disetel SandFly, membuka kolom untuk nilai di antara nilai terendah dan tertinggi yang ditampilkan. Pada penggeser yang diucapkan sebagai persentase, seperti penggeser volume yang diucapkan sebagai 30%, kolom ini menampilkan persentase tersebut dan menerima persentase dari 0 sampai 100, seperti 30 atau 12,5.

### Membaca terus-menerus {#reading-continuous}

SandFly dapat membacakan setiap item satu per satu dan menggulir daftar sambil membaca:

- **Baca dari atas**: membaca mulai dari item pertama di layar.
- **Baca dari item yang difokuskan**: membaca mulai dari item yang difokuskan. Perintah ini ada di menu SandFly secara default.
- **Baca dari item yang difokuskan menurut kontrol pembacaan**: membaca mulai dari item yang difokuskan, lalu hanya membacakan item sesuai kontrol pembacaan yang dipilih, misalnya setiap judul atau setiap tautan. Kontrol pembacaan yang tidak berpindah antaritem sejenis akan membacakan semua item.

Perintah-perintah ini berada di kategori perintah **Membaca** dan tidak memiliki gerakan secara default. Anda dapat menjalankannya dari menu SandFly yang dibuka dengan ketukan tiga jari, atau menetapkannya ke gerakan maupun pintasan keyboard. Lihat [](#commands).

Saat SandFly membaca terus-menerus:

- Geser ke kanan atau ke kiri untuk melompat ke item berikutnya atau kembali ke item sebelumnya. Pembacaan berlanjut dari sana.
- Tekan tombol volume untuk mengubah volume ucapan.
- Untuk menghentikan pembacaan, sentuh layar atau gunakan gerakan lain.

Saat pertama kali Anda memulai pembacaan terus-menerus, SandFly menampilkan **Cara kerja pembacaan berkelanjutan**. Untuk menampilkannya setiap kali, pilih **Selalu tampilkan pesan ini**.

SandFly menjaga layar tetap menyala saat membaca. Lihat [](#speech-stop).

### Menggulir {#reading-scroll}

Saat item berikutnya berada di luar layar, geseran ke kanan dan ke kiri menggulir daftar secara otomatis. Anda juga dapat menggulir secara manual:

- Untuk menggulir maju, geser ke kanan lalu ke kiri. Ini adalah **Gulir maju**.
- Untuk menggulir mundur, geser ke kiri lalu ke kanan. Ini adalah **Gulir mundur**. Di bagian atas daftar, **Gulir mundur** menarik daftar ke bawah. Di sebagian besar aplikasi, tarikan ini menyegarkan daftar. Tarikan memerlukan Android 13 atau lebih baru.
- Untuk menggulir aplikasi secara langsung, seret dua jari di layar, seperti saat Anda menyeret satu jari tanpa SandFly.

Di tata letak gerakan default, geseran dua jari diteruskan ke aplikasi, lalu aplikasi menggulir isinya. Jika **Gerakan** > **SandFly menangani geser dua jari** aktif, seperti pada tata letak gerakan VoiceOver, geseran dua jari menjalankan perintah sebagai gantinya, secara default **Gulir ke atas**, **Gulir ke bawah**, **Gulir ke kiri**, dan **Gulir ke kanan**. Perintah-perintah ini menggerakkan konten searah geseran. Penggeser, pemilih angka, pemilih tanggal, dan pemilih waktu hanya diubah oleh perintah ini saat kontrol tersebut difokuskan. Jika tidak ada item di layar yang dapat digulir ke samping, **Gulir ke kiri** dan **Gulir ke kanan** mengirim geseran satu jari ke pager di sekitar item yang difokuskan, seperti tab folder di Solid Explorer, atau, jika fokus tidak berada di dalam pager, ke satu-satunya pager di layar. Keempat perintah ini memerlukan Android 11 atau lebih baru, dan tidak tersedia di jam tangan.

Di tampilan PDF yang tidak menyediakan tindakan gulir, seperti penampil PDF Google Drive dan aplikasi lain yang memakai pustaka penampil PDF Android, **Gulir maju**, **Gulir mundur**, **Gulir ke atas**, **Gulir ke bawah**, **Gulir ke kiri**, dan **Gulir ke kanan** mengirim geseran satu jari di atas tampilan PDF: ke atas untuk **Gulir maju** dan **Gulir ke atas**, ke bawah untuk **Gulir mundur** dan **Gulir ke bawah**, serta ke kiri atau ke kanan untuk **Gulir ke kiri** dan **Gulir ke kanan**. Geseran melintasi sebagian besar tampilan, sehingga dokumen bergeser hampir satu layar. Memerlukan Android 13 atau lebih baru.

Jika daftar vertikal tidak bergerak saat Anda menjalankan **Gulir maju** atau **Gulir mundur**, SandFly mengirim geseran ke atas atau ke bawah di atas daftar, seperti kontrol pembacaan **Gulir**. Geseran pengganti ini tidak dikirim di layar utama atau layar kunci, dan memerlukan Android 13 atau lebih baru.

Di ponsel, jika guliran dua jari memindahkan item yang difokuskan keluar dari tampilan, SandFly dapat memindahkan fokus ke item yang terlihat di daftar yang sama. Saat Anda menjalankan **Gulir maju** atau **Gulir mundur** dari item daftar, fokus ikut berpindah bersama daftar.

Jika tidak ada yang dapat digulir ke arah tersebut di layar, seperti di akhir daftar, **Gulir maju**, **Gulir mundur**, dan keempat perintah ini memutar suara **Tindakan selesai atau sudah di akhir**. Di bagian atas daftar, **Gulir mundur** dan **Gulir ke bawah** menarik daftar ke bawah sebagai gantinya, tanpa suara. Dari penampil braille, **Gulir maju** dan **Gulir mundur** memutar suara **Perintah braille gagal** sebagai gantinya.

Perintah berikut, di kategori **Gulir**, tidak memiliki gerakan secara default:

- **Gulir ke paling atas** dan **Gulir ke paling bawah** menggulir daftar yang difokuskan ke awal atau akhir daftar, halaman demi halaman, lalu memfokuskan item pertama atau terakhir. Sentuhan, gerakan, atau penekanan tombol akan menghentikan pengguliran. Tidak tersedia di jam tangan.
- **Segarkan** menggulir daftar ke bagian atas lalu menariknya ke bawah. Memerlukan Android 13 atau lebih baru.
- **Perbesar** dan **Perkecil** merentangkan atau menjepit dua jari pada item yang difokuskan, atau di tengah layar jika tidak ada fokus, seperti pada peta, foto, dan sebagian layar utama. Jari bergerak di sepanjang sisi item yang lebih panjang, berjarak setidaknya 3 cm dan tetap di dalam layar. Perintah ini memerlukan Android 11 atau lebih baru.

Saat Anda menggulir dengan dua jari, SandFly memutar suara gulir dan getaran ringan untuk setiap item yang terlewati. Nada suara gulir semakin tinggi dari bagian atas daftar ke bagian bawah. Pengguliran otomatis oleh SandFly untuk mencapai item berikutnya tidak bersuara. Untuk setelan suara dan getaran, lihat [](#sound).

#### Menggulir saat menggeser {#reading-scroll-swipes}

Setelan berikut pada layar **Navigasi** mengubah cara geseran menggulir daftar:

- **Gulir lebih awal ke item berikutnya**: Saat item yang difokuskan adalah item terakhir dari daftar di layar, SandFly menggulir daftar maju selagi membacakan item terakhir, sampai item berikutnya tampak di layar. Dengan begitu, geseran berikutnya tidak perlu menunggu pengguliran. Fokus tetap di item terakhir, dan pengguliran ini tidak bersuara. Setelah Anda berpindah mundur, SandFly menggulir mundur sebagai gantinya. SandFly tidak menggulir lebih awal di kolom teks, konten web, atau selama pembacaan terus-menerus, dan berhenti saat Anda menyentuh layar, menekan tombol, atau jendela berubah. Aktif secara default.
- **Ucapkan item berikutnya saat menggulir**: Saat geseran harus menggulir daftar untuk mencapai item berikutnya, SandFly langsung memfokuskan dan membacakan item berikutnya saat item itu muncul di layar, selagi daftar masih bergerak. Di tepi tampilan gulir Android, SandFly dapat langsung melanjutkan begitu memastikan pengguliran sudah mencapai akhir. Nonaktifkan setelan ini agar SandFly menunggu sampai daftar melambat. Aktif secara default.
- **Ucapkan item sebelum digulir hingga terlihat**: Saat geseran pindah ke item yang hanya terlihat sebagian di layar, SandFly langsung membacakannya tanpa menunggu daftar digulir, termasuk bagian yang masih di luar tepi daftar. Nonaktif secara default. Beberapa aplikasi menyimpan teks tersembunyi di luar item, bukan benar-benar menyembunyikannya, sehingga teks itu ikut dibacakan.

### Daftar dan tabel {#reading-lists-tables}

Saat fokus masuk atau keluar dari daftar, SandFly membacakan informasi daftar, seperti posisi item. **Panjang respons** > **Ucapkan informasi daftar**, **Ucapkan informasi kisi dan tabel**, dan **Selalu ucapkan jumlah item daftar** mengatur apa yang dibacakan. Lihat [](#verbosity).

Kontrol pembacaan **Item daftar** serta gerakan dan pintasan keyboard item daftar berpindah ke item berikutnya atau sebelumnya dalam daftar yang difokuskan. Semuanya melewati tombol dan bagian lain di dalam setiap item, seperti tombol Bagikan pada sebuah postingan, dan menggulir daftar saat item berikutnya berada di luar layar. Setelah item terakhir, fokus berlanjut ke daftar berikutnya. Di luar daftar, semuanya berpindah ke item daftar berikutnya di layar.

#### Menavigasi tabel {#reading-tables}

Di dalam tabel, kontrol pembacaan **Baris dan kolom** berpindah per sel:

- Geser ke bawah atau ke atas untuk pindah ke baris berikutnya atau sebelumnya.
- Geser ke kanan atau ke kiri untuk pindah ke kolom berikutnya atau sebelumnya.

Saat **Baris dan kolom** dipilih, geser ke kanan dan geser ke kiri selalu berpindah per kolom, apa pun perintah yang ditetapkan oleh profil gerakan, gerakan di aplikasi, atau skrip pada kedua gerakan tersebut. Saat fokus keluar dari tabel, SandFly kembali memilih kontrol pembacaan sebelumnya.

Kontrol pembacaan **Baris** dan **Kolom** hanya berpindah per baris atau hanya per kolom dengan geseran ke bawah dan ke atas. Keduanya tidak ada dalam daftar secara default. **Baris berikutnya**, **Baris sebelumnya**, **Kolom berikutnya**, dan **Kolom sebelumnya** juga merupakan perintah di kategori **Tabel** yang dapat Anda tetapkan ke gerakan.

**Navigasi** > **Beralih ke navigasi tabel dalam tabel**, yang nonaktif secara default, memilih **Baris dan kolom** saat fokus memasuki tabel.

Kontrol pembacaan tabel hanya muncul dalam daftar saat fokus berada di dalam tabel. Di Google Sheets, SandFly memperlakukan kisi sel sebagai tabel, sehingga kontrol pembacaan dan perintah tabel berpindah antarsel, dan tindakan pada sebuah sel mencakup **Edit sel** dan **Sisipkan rumus**.

Apakah SandFly membacakan nomor baris dan kolom serta header kolom bersama setiap sel diatur oleh **Panjang respons** > **Ucapkan nomor baris dan kolom** dan **Baca header kolom**. Lihat [](#verbosity). Perintah keyboard yang membacakan header baris dan kolom dijelaskan di [](#keyboards).

#### Membaca item baru di daftar {#reading-new-list-items}

SandFly dapat membacakan item yang ditambahkan aplikasi ke sebuah daftar selagi Anda melakukan hal lain, seperti pesan, hadiah, dan orang yang bergabung di chat siaran langsung TikTok.

1. Pindahkan fokus ke sebuah item di daftar.
2. Buka Menu SandFly lalu pilih **Baca item baru dalam daftar ini**.

Setelah itu, SandFly membacakan setiap item baru di daftar ini setiap kali aplikasinya menampilkan daftar, juga setelah aplikasi atau ponsel dimulai ulang. Untuk berhenti, fokuskan sebuah item di daftar, buka Menu SandFly, lalu pilih **Berhenti membaca item baru dalam daftar ini**.

Pilihan ini hanya muncul di Menu SandFly saat item yang difokuskan berada di dalam daftar atau merupakan daftar. Untuk mengeluarkannya dari menu, hapus pilihan ini di **Menu SandFly**. Lihat [](#commands-edit-menu).

Perintah **Baca item baru dalam daftar ini**, di kategori **Membaca**, melakukan hal yang sama pada daftar tempat item yang difokuskan berada: perintah ini mengaktifkan pembacaan item baru, atau menonaktifkannya bila pembacaan sudah aktif. Di luar daftar, perintah ini mengucapkan **Tidak berada di daftar**. Secara default, perintah ini tidak memiliki gerakan atau pintasan keyboard.

- Item baru dibacakan setelah ucapan yang sedang berlangsung, satu per satu dan paling banyak dua item setiap detik. Jika item baru datang lebih cepat daripada kemampuan SandFly membacakannya, item terlama dalam antrean dilewati sehingga antrean paling banyak berisi lima item.
- Memindahkan fokus atau ucapan lain yang Anda picu akan menghentikan item yang sedang dibacakan; item baru berikutnya dibacakan setelahnya.
- SandFly membandingkan baris di layar dengan baris sebelumnya. Daftar yang menambahkan item di akhir maupun di atas sama-sama berfungsi. Item yang teksnya berubah, seperti penghitung hadiah, tidak dibacakan ulang.
- Baris yang muncul karena Anda menggulir daftar tidak dibacakan.

**Panjang respons** > **Baca item baru dalam daftar** mencantumkan setiap daftar yang item barunya dibacakan, beserta nama aplikasinya. Untuk menghentikan pembacaan di sebuah daftar, ketuk dua kali daftar itu lalu pilih **Hapus**, atau gunakan **Hapus** di **Tindakan** daftar. **Hapus semua daftar**, di bagian akhir, menghapus semua daftar.

#### Memantau item yang difokuskan {#reading-monitor-item}

Perintah **Aktifkan atau nonaktifkan pemantauan item yang difokuskan**, di kategori **Membaca**, memantau item yang difokuskan, seperti bilah progres atau teks status. SandFly mengucapkan **Pemantauan item aktif**, dan sejak saat itu membacakan teks item tersebut setiap kali berubah, juga setelah fokus pindah ke item lain. Untuk berhenti, jalankan perintah ini kembali. SandFly mengucapkan **Pemantauan item nonaktif**. Secara default, perintah ini tidak memiliki gerakan atau pintasan keyboard. Lihat [](#gestures-change).

- SandFly membacakan teks, deskripsi konten, dan deskripsi status item yang dipantau serta item di dalamnya, seperti persentase bilah progres.
- Perubahan dibacakan setelah ucapan yang sedang berlangsung, paling banyak dua kali setiap detik. Jika teks kembali berubah sebelum dibacakan, hanya teks terbaru yang dibacakan.
- Hanya satu item yang dipantau dalam satu waktu. Jika item atau jendelanya tidak lagi ada di layar, pemantauan berhenti dan SandFly mengucapkan **Item yang dipantau hilang. Pemantauan item nonaktif**. Pemantauan juga berhenti saat SandFly dijeda.
- Jika tidak ada item yang difokuskan, perintah ini mengucapkan **Tidak ada item yang difokuskan**.

### Jendela, penampung, dan item di bawah {#reading-windows}

- Untuk pindah ke jendela berikutnya, geser ke bawah dengan empat jari. Untuk pindah ke jendela sebelumnya, geser ke atas dengan empat jari. Ini adalah **Jendela berikutnya** dan **Jendela sebelumnya**.
- Untuk pindah ke penampung berikutnya, geser ke kanan dengan empat jari. Untuk pindah ke penampung sebelumnya, geser ke kiri dengan empat jari. Ini adalah **Penampung berikutnya** dan **Penampung sebelumnya**, yang berhenti di penampung yang sama seperti kontrol pembacaan **Penampung**.

**Navigasi** > **Pindah dari bilah status dan bilah navigasi ke jendela lain**, yang nonaktif secara default: Saat fokus berada di bilah status atau bilah navigasi, misalnya setelah Anda menyentuhnya, menggeser melewati item pertama atau terakhir di bilah akan berpindah ke aplikasi. Saat nonaktif, geseran berputar di dalam bilah saja.

#### Navigasi vertikal {#reading-vertical}

Kontrol pembacaan **Navigasi vertikal** berpindah ke item di bawah saat Anda menggeser ke bawah dan ke item di atas saat Anda menggeser ke atas. Kontrol ini melewati item lain pada baris yang sama, seperti tombol di samping judul video atau nama file, dan tetap berada pada kolom item yang difokuskan: dari sebuah tombol pada papan tombol angka, fokus pindah ke tombol tepat di bawah atau di atasnya. Di dalam daftar, fokus tetap berada di dalam daftar. Jika tidak ada baris di bawah atau di atas di layar, SandFly menggulir daftar satu halaman. Di ujung daftar, atau di luar daftar, fokus pindah ke item di bawah atau di atas di layar, dan memutar suara ujung jika tidak ada item lain.

Perintah **Pindah ke item di bawah** dan **Pindah ke item di atas** berpindah dengan cara yang sama lewat gerakan atau pintasan keyboard, tanpa kontrol pembacaan. **Pindah ke item di sebelah kiri** dan **Pindah ke item di sebelah kanan** pindah ke item terdekat di layar ke arah tersebut. Tidak satu pun memiliki gerakan secara default.

#### Penanda tempat {#reading-place-markers}

Penanda tempat menandai item di layar yang ingin Anda datangi kembali, seperti judul di halaman web, kolom pesan di chat, atau satu pesan. Setiap layar aplikasi memiliki set penanda terpisah, bernomor 1 sampai 10. Layar adalah activity aplikasi, sehingga di beberapa aplikasi, seperti WhatsApp, semua chat berbagi satu set berisi 10 penanda. Di halaman web dalam browser, setiap halaman memiliki set penanda terpisah.

Perintahnya ada di kategori **Penanda tempat**. Secara default, tidak ada perintah penanda yang memiliki gerakan atau pintasan keyboard.

- **Pasang penanda** menandai item yang difokuskan dengan nomor pertama yang masih kosong. Jika ke-10 nomor sudah terpakai, perintah ini memindahkan penanda yang paling lama tidak Anda gunakan dan mengucapkan item yang sebelumnya ditandainya. Pada item yang sudah memiliki penanda, perintah ini mengucapkan nomornya.
- **Pasang penanda 1** sampai **Pasang penanda 10** menandai item yang difokuskan dengan nomor itu. Jika nomor itu sudah dipakai, penandanya pindah ke item ini. Jika item ini sudah memiliki penanda bernomor lain, nomornya diganti dengan nomor baru.
- **Menuju penanda 1** sampai **Menuju penanda 10** berpindah ke penanda dengan nomor itu.
- **Penanda berikutnya** dan **Penanda sebelumnya** berpindah ke penanda berikutnya atau sebelumnya di layar. Di dalam daftar, keduanya menggulir ke penanda yang lebih ke bawah atau ke atas jika daftar memberi nomor pada barisnya.
- **Kembali dari penanda** kembali ke item tempat Anda berada sebelum melompat ke penanda. Lihat [](#reading-place-markers-return).
- **Hapus penanda** menghapus penanda item yang difokuskan, dan **Hapus semua penanda di layar ini** menghapus semua penanda di layar saat ini.
- **Kelola penanda tempat** mencantumkan penanda di setiap layar agar Anda dapat menghapusnya. Lihat [](#reading-place-markers-manage).

Kontrol pembacaan **Penanda tempat** berpindah ke penanda berikutnya saat Anda menggeser ke bawah dan ke penanda sebelumnya saat menggeser ke atas, sesuai urutan di layar, dan memutar suara akhir jika tidak ada penanda lain. Aktifkan kontrol ini di **Kontrol pembacaan**.

Penanda tetap tersimpan saat aplikasi atau ponsel dimulai ulang. SandFly menemukan kembali item sebuah penanda dari posisinya di layar dan teksnya, sehingga penanda tetap ditemukan setelah layar berputar atau ponsel dibuka lipatannya, dan setelah halaman web dimuat ulang, selama item itu dan item di sekitarnya masih sama. Jika item berada di dalam daftar dan tidak ada di layar, SandFly menggulir daftar ke item itu. Daftar yang dapat melompat ke sebuah baris akan melompat ke baris tempat item itu berada. Jika daftar tidak dapat melompat, SandFly menggulir satu halaman setiap kali sambil memutar suara pelan per halaman, paling jauh 10 halaman dari posisi awal daftar. Jika daftar memberi nomor pada barisnya, SandFly menggulir ke arah baris item; jika tidak, SandFly menggulir ke atas, lalu ke bawah. SandFly tidak menggulir per halaman menuju baris yang berjarak lebih dari 10 halaman, dan sama sekali tidak menggulir ke baris di luar akhir daftar. Sentuh layar atau tekan tombol untuk berhenti. Jika item tidak ada, SandFly mengucapkan bahwa penanda tidak ditemukan, mengembalikan daftar ke posisi semula, dan membiarkan penanda serta fokus seperti sebelumnya. Fokus hanya berpindah ke item yang cocok dengan satu node: pesan dengan teks yang sama di chat lain tidak dianggap sebagai pesan yang ditandai, dan jika dua item sama-sama cocok, tidak ada item yang difokuskan.

Penanda menyimpan teks item yang ditandainya, tetapi tidak menyimpan apa yang diketik di kolom teks atau apa pun dari kolom sandi. Penanda tidak disertakan dalam cadangan setelan atau profil setelan, dan tidak dapat digunakan saat ponsel terkunci. Tepat setelah SandFly dimulai, layar aplikasi belum dikenali sampai aplikasi berganti jendela, dan di browser, halaman belum dikenali sampai bilah alamat menampilkan alamatnya. Sampai saat itu, SandFly mengucapkan **Layar tidak dikenali** saat Anda memasang atau menghapus penanda.

#### Mengelola penanda tempat {#reading-place-markers-manage}

**Penanda tempat**, di setelan SandFly, mencantumkan layar yang memiliki penanda. Perintah **Kelola penanda tempat**, di kategori **Penanda tempat**, membuka daftar yang sama, dengan layar tempat perintah dijalankan di urutan pertama sebagai **Layar ini**. Layar lainnya menyusul, dimulai dari yang paling baru digunakan. Setiap layar menampilkan nama aplikasi, nama layar, dan jumlah penanda. Nama layar adalah judul jendela, atau judul halaman di browser, saat penanda terakhir kali dipasang di layar itu. Jika tidak ada judul, namanya adalah nama layar aplikasi, seperti **Conversation**, atau **Halaman** di browser.

- Ketuk dua kali sebuah layar untuk mencantumkan penanda di layar itu, dengan nomor dan teks setiap penanda. Penanda pada item tanpa teks menampilkan perannya, seperti **Tombol**.
- Ketuk dua kali sebuah penanda lalu pilih **Hapus penanda** untuk menghapusnya. **Hapus penanda** juga ada di **Tindakan** setiap penanda.
- **Hapus semua penanda di layar ini** menghapus penanda sebuah layar. Jika penandanya lebih dari satu, Anda perlu mengonfirmasi terlebih dahulu. Perintah ini ada di akhir daftar penanda layar dan di **Tindakan** setiap layar dalam daftar.
- **Hapus semua penanda**, di akhir daftar, menghapus penanda di setiap layar setelah Anda mengonfirmasi.

Daftar ini tidak dapat dibuka saat ponsel terkunci.

#### Kembali dari penanda {#reading-place-markers-return}

**Kembali dari penanda**, di kategori **Penanda tempat**, kembali ke item tempat Anda berada saat melompat ke penanda dengan **Menuju penanda**, **Penanda berikutnya**, **Penanda sebelumnya**, atau kontrol pembacaan **Penanda tempat**: posisi untuk kembali.

- Melompat dari satu penanda ke penanda lain tidak mengubah posisi untuk kembali, sehingga **Kembali dari penanda** membawa Anda kembali ke tempat Anda memulai.
- Setelah Anda kembali, item yang Anda tinggalkan menjadi posisi untuk kembali, sehingga perintah yang sama membawa Anda kembali ke penanda.
- Hanya ada satu posisi untuk kembali, di layar tempat lompatan terakhir. Di layar lain, SandFly mengucapkan **Tidak ada posisi untuk kembali di layar ini**.
- SandFly menemukan posisi untuk kembali seperti menemukan penanda, dengan menggulir daftar ke posisi itu. Jika posisi itu tidak ada, SandFly mengucapkan **Posisi untuk kembali tidak ditemukan** dan membiarkan fokus di tempatnya.

Posisi untuk kembali tidak disimpan permanen dan hilang saat SandFly dimatikan.

### Fokus saat layar berubah {#reading-screen-changes}

Saat jendela baru terbuka, atau saat Anda kembali ke layar sebelumnya, SandFly memindahkan fokus ke dalamnya: ke item tempat Anda berada sebelumnya, ke kolom teks dengan kursor, atau ke item pertama. Ini juga berlaku untuk menu dan dialog SandFly.

Setelah Anda mengaktifkan item dalam daftar, seperti folder di pengelola file atau halaman di Setelan, lalu kembali, fokus kembali ke item tersebut jika daftar menampilkannya dalam waktu dua detik. Fitur ini juga berfungsi di aplikasi yang mengubah isi daftar tanpa membuka jendela baru.

Untuk membiarkan fokus tetap di tempatnya, nonaktifkan **Navigasi** > **Pindahkan fokus ke jendela baru**. SandFly kemudian hanya membacakan nama jendela, dan geseran berikutnya pindah ke item pertama. Fokus hanya mengikuti fokus masukan saat Anda memindahkan fokus masukan dengan tombol, seperti tombol panah atau Tab. Di TV, fokus selalu berpindah ke jendela baru.

Saat item yang difokuskan menghilang, seperti iklan yang menciut atau baris daftar yang dihapus, SandFly memfokuskan item yang kini berada di posisinya. Pembacaan berlanjut dari sana.

### Menelusuri layar {#reading-search}

Penelusuran layar mencari item di layar berdasarkan teksnya.

1. Geser ke kiri lalu ke bawah. Ini adalah perintah **Penelusuran layar**, di kategori **SandFly**.
2. Ketik kata di kolom penelusuran. SandFly mencantumkan item yang cocok dan membacakan jumlah kecocokan.
3. Ketuk dua kali hasil untuk memindahkan fokus ke item tersebut.

Jendela penelusuran juga memiliki **Layar berikutnya**, **Layar sebelumnya**, **Hapus masukan**, dan **Tutup penelusuran**. **Layar berikutnya** dan **Layar sebelumnya** menggulir layar di belakang jendela agar lebih banyak isi daftar dapat ditelusuri.

Setelah penelusuran, kontrol pembacaan **Penelusuran layar** berpindah di antara hasil: geser ke bawah untuk hasil berikutnya dan geser ke atas untuk hasil sebelumnya. Penelusuran layar tidak tersedia di jam tangan.

### Alamat dan nomor {#reading-addresses}

Kontrol pembacaan **Alamat dan nomor** mencantumkan alamat web, alamat email, nomor telepon, dan kode 4 hingga 8 digit dalam teks item yang difokuskan, termasuk saat aplikasi tidak menjadikannya tautan, seperti pada pesan obrolan atau notifikasi berisi kode sekali pakai.

1. Di layar **Kontrol pembacaan**, tambahkan **Alamat dan nomor**. Kontrol pembacaan ini nonaktif secara default.
2. Fokuskan item, lalu pilih **Alamat dan nomor**.
3. Geser ke atas atau ke bawah hingga SandFly membacakan alamat atau nomor yang Anda inginkan.
4. Ketuk dua kali. Alamat web akan terbuka, alamat email membuka email baru, nomor telepon terbuka di aplikasi telepon (**Telepon** diikuti nomornya), dan kode akan disalin (**Salin** diikuti kodenya).

**Alamat dan nomor** juga merupakan item di menu SandFly dan perintah di kategori **Aktivasi**. **Kontrol pembacaan** > **Alamat dan nomor yang disertakan** mengaktifkan atau menonaktifkan setiap jenis: **Alamat web**, **Alamat email**, **Nomor telepon**, dan **Kode**.

Nomor telepon ditemukan oleh pengklasifikasi teks Android, yang juga mendeteksi tanggal, waktu, alamat jalan, dan nomor penerbangan. Digit di dalam jenis data ini, serta digit yang menempel pada kata, nama pengguna, waktu, atau jumlah, tidak dicantumkan sebagai kode. Angka lain sepanjang 4 hingga 8 digit, seperti tahun dalam judul berita, dicantumkan sebagai kode. Teks dipindai saat Anda menggeser kontrol pembacaan atau membuka menu SandFly. Pemindaian dapat memakan waktu hingga satu detik. Di Android 8, dan saat pengklasifikasi teks tidak merespons dalam satu detik, hanya alamat web dan email yang dicantumkan.

### Matematika {#reading-math}

SandFly membacakan matematika di aplikasi apa pun:

- **Persamaan di halaman web**: MathML di Chrome, WebView, dan aplikasi yang menampilkan halaman web, termasuk halaman MathJax dan KaTeX. Sebuah persamaan adalah satu item, dibacakan sebagai matematika dan diikuti "matematika", seperti "x kuadrat ditambah 1 sama dengan 0, matematika".
- **LaTeX dalam teks**: LaTeX di antara tanda `$`, tanda `$$`, `\(` dan `\)`, atau `\[` dan `\]`, atau dalam lingkungan seperti `\begin{equation}`, dalam teks item apa pun, seperti jawaban obrolan AI. **Panjang respons** > **Baca LaTeX sebagai matematika** menonaktifkan fitur ini. Berpindah per karakter di kolom teks membacakan karakternya.

Notasi sains juga dibacakan:

- **Kimia**, dari `\ce{…}` LaTeX: "2 H 2 plus O 2 menghasilkan 2 H 2 O", muatan seperti "S O 4 2 minus", wujud zat seperti "larutan", dan panah kesetimbangan.
- **Satuan** setelah angka, dari `\SI{…}{…}`, `\qty`, `\si`, `\unit`, `\mathrm{m/s^2}`, atau teks yang diketik seperti 9.8 m/s²: "9,8 meter per detik kuadrat".
- **Vektor**: huruf tebal ("v tebal"), panah ("vektor v"), topi ("i topi"), "dot" dan "cross" di antara vektor, serta "panjang vektor" di antara garis tegak.
- **Fisika**: turunan, seperti "turunan y terhadap x" dan "turunan parsial kedua f terhadap x", `\dv`, `\pdv`, `\abs`, `\norm`, dan `\braket` dari paket physics, notasi Dirac ("bra psi", "ket psi"), serta nuklida ("C 14, nomor atom 6").
- **Biologi**: sekuens DNA, RNA, dan protein dalam teks, sepanjang 12 basa atau 20 asam amino atau lebih. Lihat [](#reading-math-explore).

Bagian pendek dibacakan dalam bentuk singkat, seperti "x kuadrat", "a per b", dan "akar kuadrat x". Bagian yang lebih panjang diakhiri dengan "akhir pecahan", "akhir akar", "akhir pangkat", "akhir subskrip", atau "akhir nilai mutlak". Matriks dibacakan baris demi baris, seperti "matriks 2 kali 2; baris 1; a, b; baris 2; c, d"; matriks yang lebih besar atau berentri panjang menyebutkan kolom setiap entri. Fungsi yang didefinisikan per kasus dibacakan sebagai "2 kasus; kasus 1; x jika x lebih besar dari atau sama dengan 0; kasus 2; …". Di penampil braille, persamaan dan LaTeX ditampilkan dalam **Kode braille matematika**. Penampil braille hanya memiliki satu baris, sehingga matriks ditampilkan baris demi baris, setiap baris di antara kurung besar. Dalam UEB, baris dipisahkan oleh titik 4-5-6 dan spasi. Lihat [](#braille-displays-settings).

#### Menjelajahi matematika {#reading-math-explore}

**Jelajahi matematika** berpindah di antara bagian-bagian persamaan dalam item yang difokuskan, seperti MathCAT di NVDA. Pilih **Matematika dan sains** > **Jelajahi matematika** di menu SandFly, atau gunakan perintah **Jelajahi matematika** dari grup **Membaca** di **Perintah**. SandFly mengucapkan "Penjelajah matematika" dan bagian pertama.

- Geser ke kanan atau ke kiri: bagian berikutnya atau sebelumnya pada tingkat yang sama, seperti suku berikutnya dari sebuah penjumlahan. Setelah bagian terakhir dari pecahan, akar, atau bagian lain, penjelajah keluar dari bagian itu dan berlanjut, seperti "keluar dari pembilang, di penyebut, 2".
- Geser ke bawah: masuk ke bagian saat ini, seperti "di pembilang, x plus 1". Angka atau nama yang terdiri dari beberapa karakter, seperti 365 atau sin, dimasuki karakter demi karakter.
- Geser ke atas: kembali keluar ke bagian yang melingkupinya.
- Ketuk dua kali: membacakan seluruh persamaan.

Sebuah bagian dibacakan beserta tempatnya saat Anda masuk ke dalamnya: "di pembilang", "di penyebut", "di basis", "di pangkat", "di subskrip", "di radikan", "di indeks", "di batas bawah", "di batas atas", "di bawah" atau "di atas", serta "di baris" dan "di kolom" dalam matriks. Di kedua ujung persamaan, SandFly mengucapkan "awal matematika" atau "akhir matematika"; pada bagian yang tidak berisi apa pun di dalamnya, "sudah diperbesar sepenuhnya"; dan pada seluruh persamaan, "sudah diperkecil sepenuhnya". Gerakan lain apa pun, atau memindahkan fokus ke item lain, mengakhiri penjelajah.

Di penampil braille, seluruh persamaan ditampilkan dalam **Kode braille matematika** selama Anda menjelajah, dengan titik 7 dan 8 di bawah sel pertama dan terakhir dari bagian saat ini.

Dengan keyboard fisik, seperti MathCAT di NVDA:

- Panah Kanan dan Panah Kiri: bagian berikutnya atau sebelumnya.
- Panah Bawah: masuk ke bagian saat ini. Panah Atas: kembali keluar.
- Home dan End: bagian pertama atau terakhir pada tingkat yang sama.
- Enter: lokasi bagian saat ini, seperti "di pembilang, x".
- Spasi: membacakan ulang bagian saat ini.
- Shift+Spasi: sama seperti ketuk dua kali.
- Escape: mengakhiri penjelajah.

Penjelajah hanya mengambil alih tombol-tombol ini bila ditekan tanpa Ctrl, Alt, atau tombol SandFly; pintasan keyboard lain tetap berfungsi seperti biasa. Dengan penampil braille:

- Item berikutnya dan item sebelumnya: bagian berikutnya atau sebelumnya.
- Baris berikutnya dan baris sebelumnya: masuk ke bagian saat ini, atau kembali keluar.
- Atas dan bawah: bagian pertama atau terakhir pada tingkat yang sama.
- Aktifkan (titik 8 secara default): sama seperti ketuk dua kali.
- Tekan lama (Spasi dengan titik 3 5 6 secara default): lokasi bagian saat ini.
- Tombol routing: berpindah ke bagian persamaan di bawahnya.
- Kembali: mengakhiri penjelajah.

Menggeser tampilan berpindah di sepanjang persamaan. Gerakan, tombol, atau perintah penampil lain mengakhiri penjelajah, lalu menjalankan fungsi biasanya. Tombol dan perintah yang sama juga berfungsi di dalam diagram dan sekuens; titik atau kodon saat ini ditampilkan di penampil dalam bentuk kata.

Pada item yang berisi sekuens DNA, RNA, atau protein dan tidak berisi matematika, **Matematika dan sains** memiliki **Jelajahi sekuens**: geser ke kanan atau ke kiri berpindah kodon demi kodon, seperti "kodon 1, A T G, metionin", atau asam amino demi asam amino dalam protein; geser ke bawah masuk ke dalam kodon basa demi basa, dan ketuk dua kali memberikan jenis, panjang, jumlah kodon, dan kandungan GC.

Pada item yang berisi teks, penjelajah membacakan LaTeX di dalam teks. Jika tidak ada LaTeX, penjelajah membacakan bagian teks berisi simbol matematika, seperti x² + 2x + 1 = 0, tanpa kata-kata di sekitarnya.

#### Menyalin matematika {#reading-math-copy}

**Matematika dan sains** di menu SandFly juga memiliki **Salin sebagai LaTeX**, **Salin sebagai braille Nemeth**, dan **Salin sebagai teks biasa**, seperti x² + √2. Item **Matematika dan sains** muncul saat item yang difokuskan berisi matematika atau sekuens. Untuk menulis matematika, lihat [](#typing-math).

### Diagram {#reading-charts}

**Jelajahi diagram** berpindah di antara data sebuah diagram. Pilih **Matematika dan sains** > **Jelajahi diagram** di menu SandFly, atau gunakan perintah **Jelajahi diagram** dari grup **Membaca** di **Perintah**. SandFly menemukan data di:

- tabel angka, dengan label di kolom pertama dan satu seri di setiap kolom angka;
- diagram dengan label nilai pada batang, titik, atau juringnya, seperti label dari pustaka diagram aksesibel (misalnya Highcharts) di halaman web;
- daftar nilai berlabel dalam teks, seperti "Jan: 32, Feb: 40, Mar: 28";
- deskripsi item yang dinamai sebagai diagram, dengan nilai dalam daftar seperti "Terjaga 19%, REM 6%, Ringan 50%, Nyenyak 23%", seperti di Samsung Health;
- diagram berupa gambar, atau item aplikasi yang deskripsinya diawali "Chart" atau ID sumber dayanya menyebut diagram, selama deskripsinya tidak memuat data: data dibaca oleh layanan AI deskripsi gambar jika AI di perangkat merespons atau **Deskripsikan gambar** diizinkan mengirim gambar ke layanan AI. SandFly memutar nada progres selama menunggu.

SandFly mengucapkan "Penjelajah diagram" dan isi diagram: jenisnya, judulnya, jumlah batang, titik, atau juring, nilai terendah dan tertinggi beserta labelnya, dan apakah nilainya naik, turun, atau tidak menunjukkan tren yang jelas; untuk diagram lingkaran, juring terbesar dan porsinya. Lalu:

- Geser ke kanan atau ke kiri: titik berikutnya atau sebelumnya, seperti "Feb, 40", dengan nada yang tingginya naik sesuai nilainya, dari 220 Hz untuk nilai terendah diagram hingga 1760 Hz untuk nilai tertinggi. Pada diagram garis, perubahan dari titik sebelumnya menyusul, seperti "naik 8"; pada diagram lingkaran, porsi juring, seperti "25 persen".
- Geser ke bawah atau ke atas: seri berikutnya atau sebelumnya, pada titik yang sama, seperti "seri 2 dari 3, Osaka".
- Ketuk dua kali: memutar seri sebagai grafik audio, satu nada per titik.

Gerakan lain apa pun, atau memindahkan fokus ke item lain, mengakhiri penjelajah. Item **Matematika dan sains** menawarkan **Jelajahi diagram** jika item yang difokuskan berisi data diagram, merupakan gambar yang dinamai sebagai diagram, seperti "Diagram batang penjualan", atau merupakan diagram suatu aplikasi, seperti "Chart, Blood oxygen"; perintahnya mencoba gambar apa pun.

### Menyalin teks dari layar {#reading-copy-text}

**Salin teks dari layar** membuka jendela yang menampilkan teks di layar sebagai daftar kotak centang. Perintah ini ada di kategori **Pengeditan teks** dan tidak memiliki gerakan secara default.

Jendela ini mencantumkan teks di layar. Jika layar memiliki daftar atau halaman yang dapat digulir, jendela ini memiliki **Gulir ke atas** di atas daftar dan **Gulir ke bawah** di bawahnya. Keduanya menggulir daftar di layar satu halaman melewati teks yang sudah dicantumkan, lalu menambahkan teks halaman itu. SandFly mengucapkan jumlah bagian yang ditambahkan, seperti "5 item ditambahkan". Bagian yang dicentang tetap dicentang. Saat daftar berada di awal atau akhirnya, SandFly mengucapkan "Tidak ada teks lagi". Saat jendela ditutup, daftar digulir kembali ke posisi semula.

1. Jalankan **Salin teks dari layar**.
2. Di bawah **Granularitas**, pilih cara teks dibagi: **Alamat dan nomor**, **Karakter**, **Kata**, atau **Paragraf**. **Kata** dipilih terlebih dahulu.
3. Centang bagian yang Anda inginkan. Untuk mencentang suatu rentang, ketuk dua kali lalu tahan bagian pertama, kemudian bagian terakhir, atau gunakan tindakan **Mulai pemilihan** dan **Akhiri pemilihan**. **Pilih semua** mencentang setiap bagian.
4. Pilih **Salin**. Bagian yang dicentang disalin secara berurutan: kata dengan spasi di antaranya, karakter tanpa pemisah, paragraf dengan baris kosong di antaranya, serta alamat dan nomor satu per baris.

**Alamat dan nomor** mencantumkan setiap alamat web, alamat email, nomor telepon, dan kode di layar persis seperti tertulis, sehingga Anda dapat menyalin nomor telepon alih-alih meneleponnya. Opsi ini hanya muncul jika layar memuat alamat atau nomor, dan mencantumkan semua jenis, apa pun setelan **Alamat dan nomor yang disertakan**. Pencariannya dapat membuat jendela terbuka hingga satu detik lebih lama.

Jendela ini menampung paling banyak 1.000 bagian. Jika teks lebih panjang, SandFly membacakan "Daftar dipotong pada" diikuti jumlah bagiannya. Untuk cara lain menyalin teks, lihat [](#typing).

### Membaca widget aplikasi {#reading-app-widgets}

**Widget aplikasi**, di setelan SandFly, menambahkan widget dari aplikasi lain, seperti prakiraan cuaca, keberangkatan berikutnya dari sebuah halte, atau progres unduhan, sehingga SandFly membacakan teksnya tanpa membuka layar utama. Widget ini tidak ditampilkan di layar.

- **Tambahkan widget** mencantumkan aplikasi yang memiliki widget, lalu widget dari aplikasi yang Anda pilih. Pertama kali, Android menanyakan apakah SandFly diizinkan membuat widget dan mengakses datanya. Widget yang memiliki setelan, seperti kota pada widget cuaca, membuka setelannya sebelum ditambahkan.
- Setiap widget diberi nama menurut aplikasinya dan widget itu, seperti "Cuaca: Prakiraan". Widget memiliki tindakan **Tampilkan teks**, yang menampilkan teksnya dalam dialog, **Setelan widget**, untuk widget yang setelannya dapat diubah setelah ditambahkan, **Ganti nama**, dan **Hapus**. Memilih widget mencantumkan tindakan yang sama.
- "Widget tidak tersedia" di bawah sebuah widget berarti aplikasinya tidak menampilkan widget itu sekarang. Widget yang aplikasinya dihapus instalannya hilang dari daftar.

Setiap widget memiliki perintah **Baca widget**, seperti **Baca widget: Cuaca: Prakiraan**, di kategori **Widget aplikasi**, tanpa gerakan atau pintasan keyboard sampai Anda menetapkannya. Perintah ini membacakan teks yang ditampilkan widget, sesuai urutan tampilan di widget, seperti "Halte A, 12.05, Jalur 4", serta deskripsi ikon yang tidak memiliki teks. Daftar di dalam widget dibacakan hingga 30 item pertamanya. Widget dengan daftar yang dimuat oleh aplikasinya dapat memerlukan waktu hingga 2,5 detik. Jika widget tidak menampilkan teks, SandFly mengucapkan "Tidak ada teks di widget"; jika widget tidak dapat dibaca, "Widget tidak tersedia".

Untuk menambahkan widget ke **Ucapkan status**, aktifkan **Widget aplikasi** di **Panjang respons** > **Pembacaan status**. Lihat [](#verbosity-status-readout).

Skrip membaca widget dengan `sf.widgets`. Lihat [](#api-scripting).

Widget menampilkan apa yang terakhir dikirim aplikasinya; aplikasi yang hanya sesekali memperbarui widgetnya juga menampilkan informasi yang lebih lama di sana. **Widget aplikasi** tidak ditampilkan di jam tangan dan TV.

### Setelan navigasi {#reading-navigation-settings}

Layar **Navigasi** di setelan SandFly memiliki setelan berikut:

- **Kembali ke awal**: Menggeser melewati item terakhir pindah ke item pertama, dan melewati item pertama pindah ke item terakhir. Aktif secara default. Lihat [](#reading-wrap).
- **Berhenti di item terakhir sebelum kembali ke awal**: Geseran pertama melewati ujung berhenti di sana. Geseran berikutnya baru kembali ke awal atau akhir. Aktif secara default.
- **Kembali ke awal di kontrol pembacaan**: Nilai kontrol pembacaan berputar dari nilai terakhir kembali ke nilai pertama. Mengikuti **Kembali ke awal** hingga Anda mengubahnya.
- **Pindah dari bilah status dan bilah navigasi ke jendela lain**: Geseran melewati ujung bilah sistem berpindah ke aplikasi. Nonaktif secara default. Lihat [](#reading-windows).
- **Pindahkan fokus ke jendela baru**: Fokus pindah ke jendela yang terbuka. Aktif secara default. Lihat [](#reading-screen-changes).
- **Ucapkan item sebelum digulir hingga terlihat**: Item yang sebagian berada di luar layar dibacakan sebelum daftar digulir. Nonaktif secara default. Lihat [](#reading-scroll-swipes).
- **Gulir lebih awal ke item berikutnya**: Daftar digulir lebih awal selagi item terakhir di layar dibacakan. Aktif secara default.
- **Ucapkan item berikutnya saat menggulir**: Item berikutnya dibacakan segera setelah muncul di layar. Aktif secara default.
- **Fokuskan teks di dalam item secara terpisah**: teks dan status mana di dalam sebuah item yang mendapat fokus tersendiri, sehingga Anda dapat menjangkaunya dengan geseran dan sentuhan. Mengaktifkan potongan teks di dalam sebuah item akan mengaktifkan item itu. Perintah **Fokuskan teks di dalam item secara terpisah**, di kategori **Navigasi**, berpindah di antara pilihan dan membacakan pilihan yang dipilih.
  - **Nonaktif**, default: item dibacakan sebagai satu kesatuan.
  - **Hanya teks yang tidak ada di label item**: potongan teks atau status mendapat fokus tersendiri hanya jika item belum mengucapkannya, seperti saat aplikasi memberi item label yang tidak memuat teks yang ditampilkan di dalamnya. Huruf besar kecil, tanda baca, dan spasi diabaikan saat membandingkan. Item induk tetap mendapat fokus.
  - **Selalu**: setiap potongan teks dan setiap status mendapat fokus tersendiri. Item induk tetap mendapat fokus hanya jika item tersebut memiliki teks, status, atau tindakan di luar isinya.
- **Fokuskan tombol tanpa label di dalam item**: tombol tanpa label di dalam item lain, seperti gambar tanpa label yang dijadikan dapat diklik oleh aplikasi di dalam baris yang juga dapat diklik, mendapat fokus tersendiri, sehingga Anda dapat menjangkaunya dengan geseran dan sentuhan. Tombol ini dibacakan seperti tombol tanpa label lainnya, dan dapat diberi label khusus. Lihat [](#scripts-labels). Nonaktif secara default. Tombol berlabel di dalam item selalu mendapat fokus tersendiri.
- **Beralih ke navigasi tabel dalam tabel**: **Baris dan kolom** dipilih saat fokus memasuki tabel. Nonaktif secara default. Lihat [](#reading-tables).
- **Mode penjelajahan cerdas** dan **Ingat mode penjelajahan di setiap aplikasi**: Lihat [](#web).
- **Langkah penggeser** dan **Lewati langkah yang tidak mengubah nilai**, di bawah **Penggeser**: Lihat [](#reading-sliders).
- **Bacakan kutipan balasan Telegram bersama pesannya**, di bawah **Aplikasi**: Lihat [](#reading-telegram).

#### Telegram {#reading-telegram}

Di Telegram dan aplikasi turunan Telegram, seperti Nekogram:

- Dengan **Navigasi** > **Bacakan kutipan balasan Telegram bersama pesannya** aktif (setelan default), SandFly membacakan kutipan pesan yang dibalas bersama pesan balasannya, setelah waktu, sebagai "membalas" diikuti pengirim dan teksnya. Kutipan tidak mendapat fokus tersendiri. Untuk melihat pesan yang dikutip, gunakan **Buka pesan yang dikutip** di tindakan pesan. Nonaktifkan setelan ini agar kutipan menjadi item tersendiri. Saat setelan ini nonaktif, **Buka pesan yang dikutip** tidak tersedia.
- Tombol Bagikan di samping setiap pesan dalam saluran tidak difokuskan saat Anda menggeser atau menyentuh layar. Tombol ini berada di tindakan pesan, dengan nama yang diberikan Telegram, seperti **Bagikan**.
