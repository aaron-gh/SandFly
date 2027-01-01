## Gerakan {#gestures}

SandFly menjalankan perintah untuk setiap gerakan yang Anda buat di layar sentuh: geseran, ketukan, geseran dari tepi layar, putaran dua jari, dan lainnya. Sebagian besar gerakan dapat menjalankan perintah apa pun, dan Anda dapat mengubahnya di **Gerakan**. Bab ini menjelaskan berbagai jenis gerakan, setelan pada layar **Gerakan**, gerakan di aplikasi tertentu, dan profil gerakan.

Perintah yang dijalankan setiap gerakan secara default tercantum di [](#appendix-gestures). Penjelasan setiap perintah ada di [](#commands).

### Cara SandFly mengenali gerakan {#gestures-recognition}

Sentuhan yang diam di layar atau bergerak perlahan adalah eksplorasi sentuhan: SandFly membacakan item di bawah jari. Sentuhan yang bergerak cepat, atau ketukan, adalah gerakan. Lihat [](#reading) untuk eksplorasi sentuhan.

Di Android 13 dan lebih baru, SandFly mengenali gerakan tanpa bantuan Android. Banyak gerakan dalam bab ini memerlukan pengenalan oleh SandFly: rotor, gerakan tepi, gerakan sudut, gosok, jepit dan rentangkan, geser dan tahan, geseran tiga bagian, geseran dua tarikan, ketuk lalu geser, gerakan tahan, gerakan berbentuk sudut dua jari, ketuk tiga kali dan ketuk empat kali dengan satu jari, ketuk empat kali dengan tiga jari, ketuk dua kali dengan dua jari di bagian atas dan bawah layar, serta ketukan empat jari di separuh atas atau bawah layar. Setelan waktu pada layar **Gerakan** juga memerlukannya. Gerakan dengan dua jari atau lebih memerlukan Android 11 atau lebih baru.

Pengenalan oleh SandFly dikendalikan oleh **Setelan developer** > **Kelola gerakan di SandFly**, yang aktif secara default. Saat setelan ini nonaktif, gerakan dikenali oleh Android, sehingga gerakan dan setelan di atas tidak tersedia. Nonaktifkan lalu aktifkan kembali SandFly setelah Anda mengubah setelan ini.

### Ketukan {#gestures-taps}

- **Satu jari**: ketuk dua kali mengaktifkan item yang difokuskan, dan ketuk dua kali lalu tahan menyentuh lama item tersebut; lihat **Ketuk dua kali lalu tahan** di [](#gestures-timing). Kedua gerakan ini tidak dapat diubah. **Ketuk tiga kali** dan **Ketuk empat kali**, dalam kategori **1 jari**, tidak melakukan apa pun secara default dan berfungsi di mana saja di layar. Keduanya tidak tersedia di jam tangan.
- **Dua, tiga, dan empat jari**: ketuk, ketuk dua kali, dan ketuk tiga kali dengan masing-masing jumlah jari, serta ketuk dua kali lalu tahan. Dua dan tiga jari juga memiliki ketuk tiga kali lalu tahan, sedangkan tiga jari juga memiliki ketuk lalu tahan serta ketuk empat kali.
- **Dua jari di atas dan bawah**: **Ketuk dua kali dengan 2 jari, atas dan bawah** adalah gerakan terpisah. Selama gerakan ini memiliki perintah, ketukan dua kali dengan dua jari, satu jari di sepertiga atas layar dan jari lainnya di sepertiga bawah, menjalankan gerakan ini, bukan **Ketuk dua kali dengan 2 jari**. Atas dan bawah adalah ujung perangkat saat dipegang tegak: di ponsel, ujung speaker telinga dan ujung port pengisian daya, juga saat layar diputar menyamping.
- **Empat jari di separuh layar**: **Ketuk dengan 4 jari di separuh atas** dan **Ketuk dengan 4 jari di separuh bawah** adalah gerakan terpisah. Selama salah satunya memiliki perintah, ketukan empat jari dengan keempat jari di separuh layar tersebut menjalankan gerakan itu, bukan **Ketuk dengan 4 jari**. Ketukan empat jari dengan jari di kedua separuh layar adalah **Ketuk dengan 4 jari**.

Ketukan dengan dua, tiga, atau empat jari menjalankan perintahnya segera setelah jari diangkat. Pengecualiannya, bila gerakan lebih panjang dengan awalan ketukan yang sama memiliki perintah, seperti ketukan lanjutan, ketuk lalu tahan, atau ketuk lalu geser, SandFly menunggu ketukan berikutnya. Bila satu jari saja bergerak selama ketukan beberapa jari, sentuhan tidak lagi dihitung sebagai ketukan. Ketukan empat kali dengan tiga jari selalu langsung dijalankan.

Ketuk dua kali dengan satu jari dijalankan segera setelah jari diangkat, kecuali **Ketuk tiga kali** atau **Ketuk empat kali** memiliki perintah; SandFly lalu menunggu ketukan lanjutan, dan ketuk dua kali baru mengaktifkan item setelah waktu tunggu habis. Ketuk tiga kali hanya menunggu selama **Ketuk empat kali** memiliki perintah. Di sudut yang memiliki gerakan sudut, ketukan dihitung sebagai ketukan sudut. Lihat [](#gestures-corners).

**Waktu antara ketukan satu jari** mengatur berapa lama SandFly menunggu ketukan satu jari berikutnya. Lihat [](#gestures-timing).

### Geseran {#gestures-swipes}

Geseran menggerakkan satu jari atau lebih secara cepat melintasi layar ke satu arah. Geseran satu jari ke kiri dan ke kanan berpindah ke item sebelumnya dan berikutnya, sedangkan geseran ke atas dan ke bawah mengubah nilai kontrol pembacaan saat ini. Lihat [](#reading).

Geseran dua jari dapat menggulir aplikasi atau menjalankan perintah SandFly. Lihat [](#gestures-two-finger-swipes). Geseran tiga dan empat jari menjalankan perintah SandFly.

#### Gerakan bolak-balik dan berbentuk sudut {#gestures-two-direction}

Gerakan bolak-balik menggeser ke satu arah lalu kembali tanpa mengangkat jari, seperti **Geser ke atas lalu ke bawah**. Gerakan berbentuk sudut menggeser ke satu arah lalu berbelok tegak lurus, seperti **Geser ke bawah lalu ke kanan**. Keduanya berada di kategori **1 jari bolak-balik** dan **Gerakan berbentuk sudut dengan 1 jari** pada layar **Gerakan**.

**Gerakan berbentuk sudut dengan 2 jari** memiliki delapan gerakan sudut dengan dua jari, seperti **Geser ke atas lalu ke kanan dengan 2 jari**. Gerakan-gerakan ini secara default tidak melakukan apa pun, hanya berfungsi saat **SandFly menangani geser dua jari** aktif, dan disembunyikan saat setelan itu nonaktif. Dua jari yang digerakkan ke satu arah lalu kembali adalah gerakan gosok, sehingga tidak ada gerakan bolak-balik dua jari.

**Kenali geseran sebelum jari diangkat** menonaktifkan dan menyembunyikan gerakan satu jari bolak-balik dan sudut serta gerakan sudut dua jari. Lihat [](#gestures-swipes-before-lift).

#### Geseran tiga bagian {#gestures-three-part}

Geseran tiga bagian menggerakkan satu jari ke tiga arah tanpa mengangkatnya, setiap bagian berbelok dari arah sebelumnya, seperti **Geser ke kanan, ke atas, lalu ke kanan** atau **Geser ke atas, ke bawah, lalu ke atas**. Ke-36 gerakan ini berada di kategori **Geseran tiga bagian** pada layar **Gerakan**. Gerakan ini secara default tidak melakukan apa pun, dan geseran tiga bagian tanpa perintah tidak dikenali. Setiap bagian harus sepanjang satu bagian gerakan sudut. **Kenali geseran sebelum jari diangkat** menonaktifkan dan menyembunyikannya. Tidak tersedia di jam tangan.

#### Geser dan tahan {#gestures-swipe-and-hold}

Setiap geseran satu jari, geseran bolak-balik, dan geseran sudut memiliki versi yang diakhiri dengan jari diam di layar, seperti **Geser ke kanan dan tahan** atau **Geser ke kiri lalu ke atas dan tahan**. Geser, lalu diamkan jari Anda: perintah dijalankan saat waktu tahan berakhir, sebelum Anda mengangkat jari. Mengangkat jari lebih cepat menjadikannya geseran biasa. Setelah perintah dijalankan, jika **Jelajahi layar setelah gerakan yang berjalan sebelum jari diangkat** aktif, menggerakkan jari yang sama akan menjelajahi layar, misalnya aplikasi yang dibuka oleh perintah tersebut. Jika **Angkat untuk mengaktifkan** aktif, mengangkat jari mengaktifkan item di bawah jari. Jika perintah membuka menu lingkaran, jari bergerak di dalam menu sebagai gantinya.

**Jalankan geser dan tahan setelah jari diangkat** menjalankan perintah saat Anda mengangkat jari setelah waktu tahan berakhir, dan jari tidak menjelajahi apa pun sebelum diangkat. Menggerakkan jari setelah waktu tahan tidak mengubah gerakan. Tombol beralih ini ada di layar **Gerakan**, serta di setiap profil gerakan, setiap aplikasi di **Gerakan di aplikasi**, dan setiap aturan di **Gerakan pada item**. Di tempat-tempat itu, nilai awalnya mengikuti layar **Gerakan**. Geser dan tahan mengikuti tombol beralih milik profil, aplikasi, atau aturan yang memberinya perintah; untuk perintah dari layar **Gerakan** atau dari skrip, penentunya adalah profil gerakan yang sedang digunakan. Nonaktif secara default.

**Jelajahi layar setelah gerakan yang berjalan sebelum jari diangkat** berlaku untuk setiap gerakan, selain geseran, yang menjalankan perintahnya selagi jari masih menempel, seperti geser dan tahan atau ketuk dua kali lalu tahan yang disetel ke **Perintah yang ditetapkan**. Saat setelan ini aktif, menggerakkan jari setelah perintah dijalankan akan menjelajahi layar. Geseran yang berjalan sebelum jari diangkat, seperti dengan **Kenali geseran sebelum jari diangkat**, tidak pernah menjelajah dengan sisa sentuhannya. Saat setelan ini nonaktif, sisa sentuhan tidak melakukan apa pun hingga Anda mengangkat jari. Jika perintah membuka menu lingkaran, jari tetap bergerak di dalam menu. Tombol beralih ini ada di layar yang sama dengan **Jalankan geser dan tahan setelah jari diangkat** dan mengikuti urutan yang sama. Aktif secara default.

Saat geseran sudut atau bolak-balik berbelok, jeda yang lebih singkat daripada waktu tahan tetap menjadi bagian geseran. Jeda yang lebih lama menjadi geser dan tahan pada arah pertama, asalkan geser dan tahan arah itu memiliki perintah.

Ke-16 gerakan ini berada di bagian akhir kategori **1 jari**, **1 jari bolak-balik**, dan **Gerakan berbentuk sudut dengan 1 jari**, dan secara default tidak melakukan apa pun. Geser dan tahan tanpa perintah tidak dikenali, sehingga geseran bekerja seperti biasa hingga Anda menetapkan perintah untuk geser dan tahan. **Waktu tahan setelah geser** mengatur lama jari diam. Lihat [](#gestures-timing). Tidak tersedia di jam tangan.

#### Geseran dua tarikan {#gestures-two-stroke}

Geseran dua tarikan adalah dua geseran satu jari dengan jari diangkat di antara keduanya, seperti **Geser ke kanan, angkat, lalu geser ke atas**. Masing-masing geseran dapat berupa geseran satu arah, bolak-balik, atau sudut, seperti **Geser ke atas lalu ke kiri, angkat, lalu geser ke kanan** atau **Geser ke atas, angkat, lalu geser ke kanan lalu ke bawah**, sehingga berjumlah 256 gerakan, termasuk geseran yang sama dua kali. Semuanya secara default tidak melakukan apa pun. Di layar **Gerakan**, 16 gerakan dari geseran satu arah berada di kategori **Geseran dua tarikan**. Gerakan yang diawali geseran satu arah dan diakhiri geseran bolak-balik atau sudut berada di **Geseran dua tarikan yang diakhiri bolak-balik atau sudut**. Sisanya berada di kategori tersendiri per geseran pertama, seperti **Geseran dua tarikan diawali Geser ke atas lalu ke kiri**.

Gerakan ini hanya berfungsi saat **Waktu antara geseran dua tarikan** diatur. Lihat [](#gestures-timing). Saat bernilai **Nonaktif**, kategori geseran dua tarikan disembunyikan. Geseran kedua harus dimulai dalam batas waktu tersebut setelah geseran pertama diangkat. Setelah suatu geseran, SandFly hanya menunggu geseran kedua jika ada geseran dua tarikan yang diawali geseran tersebut dan memiliki perintah, baik di tata letak gerakan, profil gerakan yang digunakan, maupun gerakan aplikasi. Geseran lain langsung dijalankan. Jika waktunya habis, atau sentuhan berikutnya adalah ketukan, eksplorasi sentuhan, atau gerakan dengan lebih banyak jari, geseran pertama dijalankan sebagai geseran biasa.

Geseran dua tarikan yang diawali geseran bolak-balik atau sudut tidak membuat geseran satu arah menunggu geseran kedua, sehingga perintah dapat ditempatkan pada geseran dua tarikan sementara geseran satu arah tetap langsung dijalankan. Geseran bolak-balik atau sudut di dalam geseran dua tarikan yang memiliki perintah tetap dikenali meskipun geseran itu tidak memiliki perintah tersendiri. **Kenali geseran sebelum jari diangkat** menonaktifkan dan menyembunyikan geseran dua tarikan yang menggunakan geseran bolak-balik atau sudut. Tidak tersedia di jam tangan.

### Rotor {#gestures-rotor}

Untuk memilih kontrol pembacaan, putar dua jari di layar seperti memutar tombol putar: searah jarum jam ke kontrol pembacaan berikutnya, berlawanan arah jarum jam ke kontrol pembacaan sebelumnya. Lalu geser ke atas atau ke bawah untuk mengubah nilainya. Kontrol pembacaan dijelaskan di [](#commands).

Setiap langkah putaran memindahkan satu kontrol pembacaan, sehingga Anda dapat terus memutar untuk berpindah lebih jauh. **Gerakan** > **Putaran rotor per langkah**, di bawah **2 jari**, mengatur sudut tiap langkah dari 15 hingga 60 derajat. Nilai default adalah 30 derajat, seperdua belas putaran. Pilih langkah yang lebih besar jika Anda sering melewati kontrol pembacaan yang diinginkan. Menggulir dengan dua jari tidak memutar rotor.

Anda dapat menetapkan perintah lain untuk **Putar searah jarum jam dengan 2 jari** dan **Putar berlawanan arah jarum jam dengan 2 jari**.

### Gosok, jepit, dan rentangkan {#gestures-scrub-pinch-spread}

Untuk menggosok, gerakkan dua jari dengan cepat ke satu arah melintasi layar lalu kembali, masing-masing tarikan sekitar satu sentimeter. Secara default, **Gosok dengan 2 jari** menjalankan Kembali. Dua jari yang digerakkan ke satu arah saja tetap menggulir. Selama gosokan masih mungkin terjadi, pengguliran menyamping dengan dua jari dapat menunggu hingga sekitar setengah detik sebelum dimulai.

**Jepit dengan 2 jari**, **Rentangkan dengan 2 jari**, serta gerakan yang sama dengan 3 dan 4 jari tidak melakukan apa pun secara default. Jepit atau rentangkan dihitung setelah jari bergerak sekitar setengah sentimeter mendekati atau menjauhi titik tengahnya, tanpa bergeser bersama-sama atau banyak berputar. Selama jepit atau rentangkan dua jari memiliki perintah, gerakan dua jari yang lebih banyak menjepit daripada bergeser akan menunggu sebelum diteruskan ke aplikasi, sehingga aplikasi yang melakukan zoom dengan dua jari mungkin tidak dapat di-zoom hingga jepit dan rentangkan dua jari diatur ke **Tidak ditetapkan**.

Gerakan gosok, jepit, dan rentangkan tidak tersedia di jam tangan.

### Gerakan tepi {#gestures-edges}

Gerakan tepi dimulai dari ujung paling luar layar, misalnya dari bilah navigasi gerakan atau bilah status. Gerakan tepi tercantum di kategori **Tepi** pada layar **Gerakan**, dan tidak tersedia di jam tangan. Saat **Gunakan gerakan navigasi Android** aktif, semua gerakan tepi dinonaktifkan dan tidak ditampilkan di layar **Gerakan**. Lihat [](#gestures-android-navigation).

#### Menggeser masuk dari tepi {#gestures-edges-slide-in}

Geser satu jari masuk dari tepi layar:

- **Geser ke atas dari tepi bawah**: setelah sekitar 1 cm, SandFly memutar bunyi klik seperti tombol layar utama. Angkat di sana untuk membuka layar utama. Terus geser sekitar 4 cm lagi hingga klik kedua, lalu angkat di sana untuk **Geser panjang ke atas dari tepi bawah**, yang membuka aplikasi terbaru.
- **Geser ke bawah dari kiri atas** membuka notifikasi dan **Geser ke bawah dari kanan atas** membuka setelan cepat, setelah klik pertama yang sama. **Geser panjang ke bawah dari kiri atas** dan **Geser panjang ke bawah dari kanan atas**, pada klik kedua, secara default tidak melakukan apa pun.
- Ke kanan dari tepi kiri dan ke kiri dari tepi kanan. Separuh atas dan separuh bawah setiap tepi samping adalah gerakan terpisah, dan masing-masing memiliki geseran pendek dan panjang, seperti **Geser ke kanan dari tepi kiri, separuh atas**. Gerakan ini secara default tidak melakukan apa pun.

Bunyi klik hanya terdengar pada geseran yang memiliki perintah. Geseran tanpa perintah di klik pertama tetap menjadi geseran biasa hingga mencapai klik kedua. Geseran panjang tanpa perintah tidak memiliki klik kedua. Mengangkat jari sebelum klik pertama menjadikannya geseran biasa.

Menggeser kembali dari klik kedua ke klik pertama memutar satu bunyi ketukan pendek, dan menggeser kembali ke tepi memutar dua bunyi ketukan. Mengangkat jari di tepi membatalkan gerakan. Menyentuh tepi, klik pertama, dan klik kedua masing-masing memutar suara yang nadanya naik di setiap tahap. Suara dan getarannya dapat dinonaktifkan di **Suara dan getaran satu per satu**. Lihat [](#sound).

Geseran yang dimulai jauh dari tepi, atau memerlukan waktu lebih dari sekitar setengah detik untuk mencapai klik pertama, menjadi geseran biasa atau eksplorasi sentuhan. Jari yang diam di tepi selama 0,2 detik memulai eksplorasi sentuhan.

Di sudut layar, arah geseran menentukan gerakannya. Geseran yang cocok dengan dua gerakan menggunakan tepi atas atau bawah, dan geseran masuk diprioritaskan sebelum geseran menyusuri tepi.

#### Menggeser menyusuri tepi {#gestures-edges-slide-along}

Anda juga dapat menggeser satu jari menyusuri tepi: ke atas atau ke bawah di tepi kiri atau kanan, atau ke kiri atau ke kanan di tepi atas atau bawah, seperti **Geser ke atas di sepanjang tepi kiri**. Mulai tepat dari tepi dan jaga jari tetap dekat tepi. Perintah dijalankan saat Anda mengangkat jari setelah menggeser sejauh jarak ke klik pertama. Gerakan ini secara default tidak melakukan apa pun dan tidak memutar suara atau getaran tepi.

#### Menggulir menyusuri tepi {#gestures-edges-scroll}

Untuk menggulir aplikasi dengan satu jari menyusuri tepi, aktifkan **Gulir dengan satu jari di sepanjang tepi kiri**, **Gulir dengan satu jari di sepanjang tepi kanan**, **Gulir dengan satu jari di sepanjang tepi atas**, atau **Gulir dengan satu jari di sepanjang tepi bawah** di bawah **Tepi**. Semuanya nonaktif secara default. Geseran menyusuri tepi tersebut kemudian menggerakkan konten aplikasi mengikuti jari, seperti geseran dua jari: ke atas dan ke bawah di tepi kiri dan kanan, ke kiri dan ke kanan di tepi atas dan bawah.

Saat suatu tepi dipakai untuk menggulir, gerakan menyusuri tepi tersebut tidak digunakan. Geseran masuk dari tepi tetap berfungsi sebagai gerakan, begitu pula geseran ke atas dan ke bawah dari sudut.

#### Menu tepi {#gestures-edge-menus}

Tepi kiri, kanan, atas, dan bawah masing-masing dapat dijadikan menu perintah. Untuk menyiapkan menu tepi:

1. Buka **Gerakan** > **Tepi** > **Menu tepi kiri**, **Menu tepi kanan**, **Menu tepi atas**, atau **Menu tepi bawah**.
2. Aktifkan **Gunakan tepi kiri sebagai menu**, atau tombol beralih untuk tepi tersebut.
3. Pilih **Tambahkan perintah**, lalu pilih perintah dari daftar yang sama dengan daftar perintah gerakan. Perintah yang sudah ada di menu tidak dicantumkan. Daftar tetap terbuka, sehingga Anda dapat memilih perintah lain; kembali setelah selesai. Satu menu menampung hingga 20 perintah.

Setiap perintah memiliki **Ubah perintah**, **Pindahkan ke atas**, **Pindahkan ke bawah**, **Pindahkan ke paling atas**, **Pindahkan ke paling bawah**, **Pindahkan sebelum…**, dan **Hapus**. **Pindahkan sebelum…** mencantumkan item lain di menu dan memindahkan perintah tepat sebelum item yang Anda pilih. Setelah dipindahkan, SandFly mengucapkan posisi barunya, seperti "Posisi 1 dari 15".

Untuk menggunakan menu, mulai tepat dari tepi lalu geser menyusurinya: ke atas atau ke bawah di tepi kiri dan kanan, ke kiri atau ke kanan di tepi atas dan bawah. Perintah membagi panjang tepi secara merata, dari atas atau dari kiri, sehingga setiap perintah selalu berada di posisi yang sama. Saat jari mencapai suatu perintah, SandFly mengucapkan namanya disertai bunyi klik ringan, dan mengangkat jari menjalankan perintah di bawah jari. Perintah yang mengganti profil atau membuka aplikasi diawali namanya, seperti "Spanyol, profil suara" atau "Gmail", dan perintah daftar web tidak menyertakan "Tampilkan", seperti "Daftar tautan". Jika Anda menggerakkan jari menjauh dari tepi lebih dari tiga kali lebar tepi, dan setidaknya 1,5 cm, SandFly mengucapkan "Batal", dan mengangkat jari di sana tidak menjalankan apa pun; kembali ke tepi mengembalikan Anda ke daftar perintah.

Menu tepi kiri dan kanan dimulai agak jauh dari sudut, karena sudut menjadi bagian tepi atas dan bawah. Menu tepi atas dan bawah dapat dimulai di mana saja di sepanjang tepinya, termasuk sudut.

Saat suatu tepi dijadikan menu, gerakan dan pengguliran menyusuri tepi tersebut tidak digunakan. Geseran masuk dari tepi itu tetap menjadi gerakan, kecuali menu dibuka dengan menggeser masuk dari tepi, seperti dijelaskan di bawah. Geseran yang dimulai di keyboard tidak membuka menu, sehingga tombol di tepi keyboard tetap mengetik seperti biasa, juga untuk menu tepi bawah.

Untuk menggeser masuk dari tepi sebagai gantinya, aktifkan **Geser masuk dari tepi** di layar yang sama; setelan ini dapat diubah selagi tepi tersebut menjadi menu. Setiap tepi memiliki tombol beralih masing-masing, nonaktif secara default. Mulai tepat dari tepi lalu geser masuk ke arah tengah layar. Menu dimulai pada jarak ke klik pertama. Perintah membagi rata sisa lebar layar (atau tinggi layar untuk tepi atas dan bawah), dari jarak ke klik pertama hingga tepi layar di seberangnya, sehingga setiap perintah selalu berada di posisi yang sama. Menggeser kembali ke arah tepi akan menelusuri kembali perintah-perintahnya. Jika Anda menggerakkan jari menyamping dari arah geseran lebih dari tiga kali lebar tepi, dan setidaknya 1,5 cm, SandFly mengucapkan "Batal", dan mengangkat jari di sana tidak menjalankan apa pun; kembali ke arah semula mengembalikan Anda ke daftar perintah. Menu lalu menggantikan geseran masuk dari tepi tersebut, termasuk dari sudutnya, beserta gerakan dan skrip yang memakainya, seperti Layar utama dan Aplikasi terbaru dari tepi bawah atau panel notifikasi dari tepi atas. Di sudut, geseran masuk dari tepi samping yang memiliki gerakan diprioritaskan sebelum menu di sepanjang tepi atas atau bawah. Gerakan yang menggeser menyusuri tepi dan pengguliran menyusuri tepi kembali berfungsi. Jika pengguliran di sepanjang tepi itu aktif, geseran masuk yang sejak awal melenceng menyusuri tepi akan menggulir sebagai gantinya.

#### Membagi menu tepi samping menjadi dua bagian {#gestures-edge-menu-halves}

Menu tepi kiri dan kanan dapat dibagi menjadi separuh atas dan separuh bawah, masing-masing dengan perintah tersendiri:

1. Buka **Gerakan** > **Tepi** > **Menu tepi kiri** atau **Menu tepi kanan**.
2. Aktifkan **Bagi menjadi separuh atas dan separuh bawah**. Setelan ini dapat diubah selagi tepi tersebut menjadi menu.

Layar lalu menampilkan **Separuh atas** dan **Separuh bawah**, masing-masing dengan perintah dan submenunya, **Tambahkan perintah**, dan **Tambahkan submenu**. Perintah yang sebelumnya ada di menu dipindahkan ke separuh atas. Setiap separuh menampung hingga 20 item. Jika tombol beralih ini dinonaktifkan, perintah separuh bawah tetap tersimpan, tetapi hanya separuh atas yang digunakan.

Jika **Geser masuk dari tepi** aktif, geseran masuk dari separuh atas tepi menelusuri perintah separuh atas, dan geseran masuk dari separuh bawah menelusuri perintah separuh bawah. Geseran masuk dari separuh yang tidak memiliki perintah adalah gerakan tepi, seperti **Geser ke kanan dari tepi kiri, separuh bawah**. Jika **Geser masuk dari tepi** nonaktif, perintah separuh atas membagi separuh atas tepi secara merata, dan perintah separuh bawah membagi separuh bawahnya; menggeser menyusuri tepi berpindah dari satu separuh ke separuh lainnya.

**Tambahkan ke menu tepi** di layar sebuah perintah mencantumkan kedua separuh secara terpisah, seperti **Menu tepi kiri** > **Separuh atas**. Submenu yang dibuka dari salah satu separuh, atau dari tepi lainnya, memakai seluruh tepi hingga tepi itu kembali ke menu asalnya.

#### Submenu tepi {#gestures-edge-submenus}

Menu tepi dapat berisi submenu, dan submenu dapat berisi perintah serta submenu lain. Pilih **Tambahkan submenu** di layar menu lalu ketik namanya. Submenu berisi hingga 20 item dan dihitung sebagai salah satu dari 20 item menu yang memuatnya. Setiap submenu memiliki **Buka**, tindakan pemindahan yang sama seperti perintah, **Ganti nama**, dan **Hapus**. Layar submenu memiliki **Buka di tepi lainnya** (nonaktif secara default), **Tambahkan perintah**, **Tambahkan submenu**, **Ganti nama**, dan **Hapus**.

SandFly mengucapkan submenu dengan kata "menu" sebelum namanya, seperti "Menu Media". Mengangkat jari di submenu akan membukanya:

- Jika **Buka di tepi lainnya** nonaktif, item submenu menggantikan item di tepi yang sama.
- Jika **Buka di tepi lainnya** aktif, item submenu ditempatkan di tepi seberangnya: kanan untuk kiri, bawah untuk atas, dan sebaliknya. Tepi seberang tetap menampilkan item submenu walaupun tidak dijadikan menu. Tepi tempat submenu dipilih tetap menyimpan itemnya.

SandFly lalu mengucapkan submenu dan tepinya, seperti "Menu Media, tepi kanan". Item submenu membagi tepi seperti perintah menu biasa, dan dipilih dengan cara yang sama seperti menu asalnya: menggeser menyusuri tepi atau masuk dari tepi. Mengangkat jari di sebuah perintah akan menjalankannya, dan kedua tepi kembali ke menunya masing-masing. Mengangkat jari di tempat SandFly mengucapkan "Batal" mengembalikan tepi itu ke menu sebelumnya dan mengucapkan namanya. Sentuhan lain, seperti geseran atau eksplorasi sentuhan, menutup semua submenu yang terbuka. Submenu tanpa perintah tidak ditampilkan di menu.

#### Setelan tepi {#gestures-edge-settings}

Di bawah **Tepi** pada layar **Gerakan**:

- **Lebar tepi**: seberapa jauh dari tepi sentuhan dapat dimulai, dari 0,2 hingga 2 cm. Nilai default adalah 0,5 cm.
- **Jarak ke klik pertama**: seberapa jauh Anda menggeser masuk dari tepi, atau menyusurinya, menuju klik pertama, dari 0,5 hingga 2 cm. Nilai default adalah 1 cm.
- **Jarak dari klik pertama ke kedua**: seberapa jauh Anda terus menggeser menuju klik kedua, dari 1 hingga 5 cm. Nilai default adalah 4 cm.
- **Ucapkan perintah di setiap klik**: pada setiap klik saat menggeser masuk dari tepi, SandFly mengucapkan perintah yang akan dijalankan jika jari diangkat di sana, seperti "Layar utama". Nonaktif secara default.

### Gerakan sudut {#gestures-corners}

Setiap sudut layar memiliki lima gerakan satu jari, di bawah **Sudut**: ketuk, ketuk dua kali, ketuk tiga kali, ketuk dua kali lalu tahan, serta ketuk tiga kali lalu tahan, seperti **Ketuk dua kali sudut kiri atas**. Gerakan ini secara default tidak melakukan apa pun. **Gunakan gerakan navigasi Android** menonaktifkan dan menyembunyikannya. Lihat [](#gestures-android-navigation).

Sudut tanpa perintah yang ditetapkan bekerja seperti biasa. Di sudut yang memiliki perintah, ketukan yang tidak dipakai SandFly tetap menjadi ketukan biasa: ketuk dua kali tetap mengaktifkan. Ketuk dua kali hanya menunggu ketukan ketiga jika sudut tersebut memiliki perintah ketuk tiga kali. Sentuhan yang bergerak, menambah jari, atau diam tanpa gerakan tahan adalah sentuhan biasa, sehingga geseran dan gerakan tepi dari sudut tetap berfungsi. Gerakan sudut tidak dimulai di atas keyboard.

- **Ukuran sudut**: ukuran persegi di setiap sudut, dari 0,5 hingga 2 cm. Nilai default adalah **Sama dengan lebar tepi**, minimal 0,5 cm.
- **Batas waktu ketukan sudut**: berapa lama ketukan di sudut boleh tetap menempel sebelum dihitung sebagai tahan, dari 0,15 hingga 0,5 detik. Nilai default adalah **Default sistem**. Jika gerakan tahan untuk ketukan itu memiliki perintah, ketukan menjadi gerakan tahan setelah **Waktu sentuh lama**, bila waktu ini lebih singkat.

Tidak tersedia di jam tangan.

### Ketuk, lalu geser {#gestures-tap-then-swipe}

Kategori **Ketuk, lalu geser** memiliki subkategori **2 jari**, **3 jari**, dan **4 jari** berisi gerakan yang mengetuk satu, dua, atau tiga kali dengan dua, tiga, atau empat jari, lalu menggeser dengan jumlah jari yang sama, seperti **Ketuk dua kali, lalu geser ke atas dengan 2 jari**. Subkategori **Ketuk 2 jari, geser 1 jari** memuat gerakan yang mengetuk dengan dua jari lalu menggeser dengan satu jari, seperti **Ketuk dengan 2 jari, lalu geser ke atas dengan 1 jari**. Semua gerakan ini secara default tidak melakukan apa pun.

Geseran adalah sentuhan berikutnya setelah ketukan terakhir dan harus dimulai dalam 0,25 detik setelahnya. Selama salah satu gerakan ini memiliki perintah, ketukan awalannya akan menunggu geseran. Tidak tersedia di jam tangan.

### Gerakan tahan {#gestures-hold}

Gerakan tahan adalah satu jari yang ditahan di layar selagi jari lain mengetuk atau menggeser, seperti **Tahan, lalu geser ke kanan dengan 1 jari**. Jari yang ditahan tetap menempel, sehingga gerakan dapat diulang: tahan satu jari, geser ke kanan dengan jari lain, lalu geser ke kanan lagi. Kategori **Tahan, lalu lakukan gerakan** memuat gerakan berikut di subkategori **1 jari**, **2 jari**, **3 jari**, **Tepi**, dan **Sudut**:

- Dengan 1, 2, atau 3 jari: ketuk, ketuk dua kali, dan ketuk tiga kali, geseran ke atas, ke bawah, ke kiri, dan ke kanan, serta geseran bolak-balik dan sudut, seperti **Tahan, lalu geser ke atas lalu ke kiri dengan 2 jari**.
- Dengan 2 jari: **Tahan, lalu putar searah jarum jam dengan 2 jari** dan **Tahan, lalu putar berlawanan arah jarum jam dengan 2 jari**. Kedua jari berputar mengelilingi satu sama lain, seperti pada rotor. Langkah pertama terjadi setelah putaran 20 derajat, dan setiap langkah berikutnya setelah **Putaran rotor per langkah**, selama jari tetap menempel.
- Tepi: geseran masuk dari setiap tepi, dan geseran menyusuri setiap tepi, seperti **Tahan, lalu geser ke atas dari tepi bawah** dan **Tahan, lalu geser ke bawah di sepanjang tepi kanan**. Geseran dimulai di dalam zona tepi. Lihat [](#gestures-edge-settings).
- Sudut: ketuk, ketuk dua kali, dan ketuk tiga kali di setiap sudut, seperti **Tahan, lalu ketuk sudut kiri atas**. Ukuran sudutnya sama dengan ukuran untuk gerakan sudut.

Secara default, gerakan ini tidak melakukan apa pun. SandFly hanya mengenali gerakan tahan selama salah satunya memiliki perintah. Selain itu, jari yang ditahan harus sudah menempel di luar keyboard tanpa bergeser selama **Waktu antara ketukan satu jari** ditambah 0,05 detik (0,3 detik secara default) sebelum jari berikutnya menyentuh layar. Gerakan dijalankan saat jari-jarinya diangkat. Selama jari lain menempel, dan setelah gerakan dijalankan hingga jari yang ditahan bergerak sekitar 1 cm, jari yang ditahan tidak memindahkan fokus aksesibilitas, dan mengangkatnya tidak mengaktifkan apa pun.

Setiap gerakan ini juga dapat memiliki perintah untuk jari yang ditahan di separuh atau seperempat layar tertentu, di kategori **Tahan di separuh atas, lalu lakukan gerakan**, **Tahan di separuh bawah, lalu lakukan gerakan**, **Tahan di separuh kiri, lalu lakukan gerakan**, **Tahan di separuh kanan, lalu lakukan gerakan**, **Tahan di seperempat kiri atas, lalu lakukan gerakan**, **Tahan di seperempat kanan atas, lalu lakukan gerakan**, **Tahan di seperempat kiri bawah, lalu lakukan gerakan**, dan **Tahan di seperempat kanan bawah, lalu lakukan gerakan**, seperti **Tahan di separuh atas, lalu geser ke kanan dengan 1 jari**. Penentunya adalah posisi jari yang ditahan saat jari lain menyentuh layar. Perintah untuk seperempat layarnya dijalankan lebih dulu; jika tidak ada, perintah untuk separuh atas atau bawahnya, lalu separuh kiri atau kanannya, lalu perintah di **Tahan, lalu lakukan gerakan**.

Ketukan satu jari adalah ketukan terpisah, yaitu ketukan yang mengaktifkan item di bawah jari yang ditahan, kecuali **Tahan, lalu ketuk dengan 1 jari** memiliki perintah. Tidak tersedia di jam tangan.

Untuk berlatih gerakan tahan, gunakan grup **Tahan, lalu lakukan gerakan** dan **Tahan di separuh atau seperempat layar, lalu lakukan gerakan** di uji ketepatan gerakan, atau **Coba gerakan** di daftar perintah sebuah gerakan tahan. Lihat [](#gestures-trainer).

### Ketuk belakang {#gestures-back-tap}

Ketuk bagian belakang ponsel dua, tiga, atau empat kali dengan jari untuk menjalankan **Ketuk dua kali di bagian belakang**, **Ketuk tiga kali di bagian belakang**, atau **Ketuk empat kali di bagian belakang**, di bawah **Ketuk belakang** pada layar **Gerakan**. Ketiganya secara default tidak melakukan apa pun. SandFly mendeteksi ketukan dengan akselerometer. Deteksi hanya berjalan saat layar menyala, SandFly tidak dijeda, dan ketuk belakang memiliki perintah atau dipakai oleh skrip yang sedang berjalan. Ketukan saat Anda menyentuh layar tidak dihitung.

**Sensitivitas ketuk belakang** mengatur seberapa keras ketukan harus dilakukan: **Rendah** memerlukan ketukan paling keras, **Tinggi** paling ringan. Nilai default adalah **Sedang**. Naikkan jika ketukan sering terlewat, dan turunkan jika ketuk belakang terpicu saat Anda meletakkan atau membawa ponsel. Setelan ini berlaku untuk semua ketuk belakang, dan juga ditampilkan di kategori **Ketuk belakang** pada setiap profil gerakan, serta di layar aplikasi di **Gerakan di aplikasi** atau aturan di **Gerakan pada item** yang memiliki ketuk belakang.

Ketukan hanya menunggu ketukan lanjutan jika gerakan dengan lebih banyak ketukan memiliki perintah atau digunakan skrip yang sedang berjalan. Jadi, ketuk dua kali dijalankan lebih cepat jika **Ketuk tiga kali di bagian belakang** dan **Ketuk empat kali di bagian belakang** tidak memiliki perintah. Ketuk belakang tidak tersedia di jam tangan atau TV. Ketuk belakang tetap berfungsi saat sentuhan dikunci. Lihat [](#touch).

### Goyangkan {#gestures-shake}

Goyangkan ponsel dengan cepat bolak-balik untuk menjalankan **Goyangkan**, di bawah **Goyangkan** pada layar **Gerakan**. Gerakan ini secara default tidak melakukan apa pun. Satu goyangan terdiri dari setidaknya dua ayunan ke masing-masing arah dalam sekitar dua pertiga detik. Goyangan yang terus berlanjut hanya menjalankan **Goyangkan** sekali. Goyangan berikutnya baru dihitung setelah ponsel diam sejenak. SandFly mendeteksi goyangan dengan akselerometer. Deteksi hanya berjalan saat layar menyala, SandFly tidak dijeda, dan **Goyangkan** memiliki perintah atau dipakai oleh skrip yang sedang berjalan.

**Sensitivitas goyangan** mengatur seberapa kuat ponsel harus digoyangkan: **Rendah** memerlukan goyangan paling kuat, **Tinggi** paling ringan. Nilai default adalah **Sedang**. Setelan ini berlaku untuk semua goyangan, dan juga ditampilkan di kategori **Goyangkan** pada setiap profil gerakan, serta di layar aplikasi di **Gerakan di aplikasi** atau aturan di **Gerakan pada item** yang memiliki **Goyangkan**.

Goyangkan tidak tersedia di jam tangan atau TV, dan tetap berfungsi saat sentuhan dikunci.

### Gerakan sidik jari {#gestures-fingerprint}

Di ponsel yang sensor sidik jarinya melaporkan geseran, kategori **Gerakan sidik jari** memiliki **Geser ke atas pada sensor sidik jari**, **Geser ke bawah pada sensor sidik jari**, **Geser ke kiri pada sensor sidik jari**, dan **Geser ke kanan pada sensor sidik jari**. Kategori ini disembunyikan di ponsel lain. Profil gerakan tidak mengubah gerakan sidik jari.

### Layar Gerakan {#gestures-screen}

**Gerakan** di setelan SandFly berisi, dari atas:

- **Telusuri**: kolom yang tetap berada di atas selagi daftar digulir. Selagi Anda mengetik, daftar layar diganti hasil penelusuran: gerakan dengan nama atau perintah yang memuat setiap kata ketikan Anda. SandFly mengucapkan jumlah hasil. Memilih sebuah gerakan membuka daftar perintahnya. Kosongkan kolom untuk kembali melihat daftar layar. Lihat [](#getting-started-search).
- **Lakukan gerakan**: membuka daftar perintah dari gerakan yang Anda lakukan. Lihat [](#gestures-perform).
- **Berlatih gerakan**: membuka halaman tempat SandFly menyebutkan fungsi setiap gerakan yang Anda buat. Lihat [](#gestures-practice).
- **Uji ketepatan gerakan**: lihat [](#gestures-trainer).
- **Reset setelan gerakan**: lihat [](#gestures-reset).
- **Ekspor ke file** dan **Impor dari file**: lihat [](#gestures-files).
- **Tata letak gerakan** dan **SandFly menangani geser dua jari**: lihat [](#gestures-layout) dan [](#gestures-two-finger-swipes).
- Setelan waktu: lihat [](#gestures-timing).
- **Kenali geseran sebelum jari diangkat**: lihat [](#gestures-swipes-before-lift).
- **Gunakan gerakan navigasi Android**: lihat [](#gestures-android-navigation).
- **Cerminkan gerakan dalam bahasa kanan ke kiri**: lihat [](#gestures-mirror-rtl).
- **Gerakan di aplikasi**, **Gerakan pada item**, **Profil gerakan**, **Urutan gerakan**, **Tugas Cepat**, dan **Pintasan aplikasi**: lihat [](#gestures-in-apps), [](#gestures-on-items), [](#gestures-profiles), [](#gestures-order), [](#gestures-quick-tasks), dan [](#gestures-app-shortcuts).
- Kategori gerakan: **1 jari**, **1 jari bolak-balik**, **Gerakan berbentuk sudut dengan 1 jari**, **Tepi**, **Sudut**, **2 jari**, **Gerakan berbentuk sudut dengan 2 jari**, **3 jari**, **4 jari**, **Ketuk, lalu geser** (dengan **2 jari**, **3 jari**, **4 jari**, dan **Ketuk 2 jari, geser 1 jari** di dalamnya), **Tahan, lalu lakukan gerakan** dan kategori **Tahan di …, lalu lakukan gerakan** untuk setiap separuh dan seperempat layar (masing-masing dengan **1 jari**, **2 jari**, **3 jari**, **Tepi**, dan **Sudut** di dalamnya), **Gerakan sidik jari**, **Ketuk belakang**, **Goyangkan**, **Geseran tiga bagian**, **Geseran dua tarikan**, **Geseran dua tarikan yang diakhiri bolak-balik atau sudut**, serta kategori **Geseran dua tarikan diawali** untuk setiap geseran bolak-balik dan sudut.

Semua kategori diciutkan setiap kali layar dibuka. Aktifkan kategori untuk meluaskannya. Setiap gerakan dalam kategori menampilkan perintah yang dijalankannya. Saat kembali dari daftar perintah sebuah gerakan, termasuk yang dibuka dengan **Lakukan gerakan**, kategori gerakan itu diluaskan dan fokus berada pada gerakan tersebut. Saat kembali ke gerakan yang ditemukan **Telusuri**, fokus berada pada gerakan yang Anda pilih.

Di jam tangan, layar ini juga memiliki **Cadangkan gerakan untuk Vibration Watch**. Lihat [](#devices).

#### Memilih gerakan dengan melakukannya {#gestures-perform}

**Lakukan gerakan** memilih gerakan dengan melakukannya, alih-alih mencarinya di daftar. Item ini ada di bagian atas:

- **Pilih gerakan** dan **Pilih gerakan Tugas Cepat** di layar sebuah perintah di **Perintah**. SandFly lalu menawarkan untuk menetapkan gerakan itu, atau mengganti perintah yang dijalankannya. Lihat [](#commands-assign).
- **Pilih gerakan** di layar sebuah aturan di **Gerakan pada item**. Daftar kategori perintah lalu terbuka, dengan nama gerakan sebagai judulnya. Lihat [](#gestures-on-items).
- Layar **Gerakan**, layar profil gerakan, layar sebuah aplikasi di **Gerakan di aplikasi**, dan **Gerakan** > **Tugas Cepat**. Daftar perintah dari gerakan itu lalu terbuka.
- **Gerakan** di bawah **Default saat dibagikan** pada layar perintah sebuah skrip buatan. SandFly lalu menawarkan untuk menjadikannya gerakan default. Lihat [](#scripts-builder-commands).

Setelah Anda memilih **Lakukan gerakan**, dialog **Lakukan gerakan** terbuka. Lakukan gerakannya. Perintahnya tidak dijalankan.

Gerakan yang tidak ada di daftar juga tidak menjalankan perintahnya. SandFly mengucapkan "Tidak dapat menetapkan" dan nama gerakan itu, lalu menunggu gerakan berikutnya. Ketuk dua kali tetap mengaktifkan seperti biasa, sehingga Anda dapat mengaktifkan **Batal**. Dialog tertutup setelah 10 detik tanpa gerakan, dan SandFly mengucapkan "Tidak ada gerakan dalam 10 detik". Dialog juga tertutup dengan **Batal**, tombol Kembali, jendela lain yang muncul di depannya, atau layar yang mati.

Selama dialog terbuka, SandFly mengenali setiap gerakan di daftar, juga gerakan tanpa perintah, seperti gerakan tepi, jepit, geser dan tahan, ketuk belakang, dan goyangan. **Ketuk dengan 4 jari di separuh atas**, **Ketuk dengan 4 jari di separuh bawah**, dan **Ketuk dua kali dengan 2 jari, atas dan bawah** hanya dikenali selama memiliki perintah; jika tidak, gerakan itu menjadi ketukan empat jari dan ketuk dua kali dua jari. Geseran dua jari yang menggulir di aplikasi tidak dapat dilakukan di sini; pilih gerakan itu dari daftar. Gerakan sidik jari hanya dikenali selama salah satunya memiliki perintah. Di tepi yang menjadi menu tepi, menu itu terbuka dan tidak ada gerakan yang dipilih.

**Lakukan gerakan** hanya tersedia saat SandFly aktif.

#### Tata letak gerakan {#gestures-layout}

**Tata letak gerakan** memilih gerakan awal yang digunakan layar **Gerakan**:

- **Gerakan SandFly**: gerakan default SandFly.
- **Gerakan VoiceOver**: gerakan VoiceOver di iPhone, seperti ketuk dua jari untuk menjeda ucapan, ketuk dua kali dua jari untuk **Dikte, putar, atau jeda media**, geseran tiga jari untuk menggulir, dan ketuk tiga jari untuk **Ucapkan posisi**. Gerakan yang tidak dimiliki VoiceOver bernilai **Tidak ditetapkan**, dan Anda dapat memberinya perintah.
- **Gerakan BlackBerry**: gerakan yang mirip dengan gerakan BlackBerry 10 Screen Reader (BlackBerry 10 OS 10.3). Tidak semua gerakan sama. Geser ke kanan dan ke kiri berpindah menurut setelan navigasi, sedangkan geser ke atas dan ke bawah memilih setelan navigasi berikutnya dan sebelumnya, seperti karakter, kata, atau baris. Geser ke bawah lalu ke kiri menjeda ucapan, geser ke bawah lalu ke kanan memulai Tugas cepat, geser ke bawah lalu ke atas mengucapkan waktu dan tanggal, dan geser ke atas lalu ke bawah mengucapkan status. Ketuk dua jari mengucapkan judul layar, ketuk dua kali dua jari adalah **Dikte, putar, atau jeda media**, yang menjawab dan mengakhiri panggilan, dan ketuk dua kali lalu tahan dengan dua jari mengakhiri panggilan. Geser dua jari ke atas dan ke bawah menggulir mundur dan maju, dan geser dua jari ke bawah lalu ke kiri mengaktifkan atau menonaktifkan ucapan. Geser tiga jari ke bawah membaca dari atas, dan geser tiga jari ke kanan dan ke kiri menggulir ke kiri dan ke kanan. **Geser ke bawah dari kiri atas** dan **Geser ke bawah dari kanan atas** membuka setelan cepat, dan geseran panjangnya membuka notifikasi. Gerakan yang tidak dimiliki BlackBerry 10 Screen Reader bernilai **Tidak ditetapkan**, dan Anda dapat memberinya perintah. Lihat [](#gestures-quick-tasks). Gerakan ini kemungkinan terasa asing jika Anda belum pernah menggunakan BlackBerry 10. Karena itu, memilihnya akan membuka dialog **Gunakan gerakan BlackBerry?**. Pilih **Gunakan** untuk mengonfirmasi. Gerakan ini tidak ada di dialog **Pilih gerakan**.

Saat pertama kali SandFly dimulai, dialog **Pilih gerakan** terbuka agar Anda dapat memilih **Gerakan SandFly** atau **Gerakan VoiceOver**. Setiap tata letak menyimpan perubahan masing-masing, sehingga saat Anda kembali ke suatu tata letak, gerakannya pulih seperti yang Anda atur. Memilih tata letak mengaktifkan **SandFly menangani geser dua jari** untuk **Gerakan VoiceOver** dan **Gerakan BlackBerry**, dan menonaktifkannya untuk **Gerakan SandFly**. Dengan **Gerakan VoiceOver** dan **Gerakan BlackBerry**, **Layar utama** di layar kunci mengirim geseran ke atas, yang membuka kunci ponsel atau menampilkan PIN, pola, atau sandi. Gerakan di aplikasi dan profil gerakan berlaku untuk setiap tata letak.

#### Tugas cepat {#gestures-quick-tasks}

**Tugas Cepat** mirip dengan mode Quick Tasks pada BlackBerry 10 Screen Reader. SandFly mengucapkan "Tugas cepat", dan selama 3 detik gerakan di **Gerakan** > **Tugas Cepat** menjalankan perintah yang ditetapkan di sana. Secara default, gerakan berikut menjalankan perintah berikut:

| Gerakan | Perintah |
| --- | --- |
| Geser ke atas, geser ke bawah | Naikkan volume, turunkan volume |
| Geser ke kanan, geser ke kiri | Tambah kecepatan bicara, kurangi kecepatan bicara |
| Geser dua jari ke atas | Ulangi frasa yang terakhir diucapkan |
| Geser dua jari ke bawah | Eja frasa yang terakhir diucapkan |
| Ketuk dua jari | Sembunyikan atau tampilkan layar |

Setiap gerakan ini memberi tambahan 3 detik. Gerakan lain mengakhiri Tugas cepat dan menjalankan perintah biasanya. Saat waktunya habis, SandFly memutar suara **Tugas Cepat berakhir** dan ponsel bergetar. Di tata letak BlackBerry, Tugas cepat adalah geser ke bawah lalu ke kanan. Di tata letak lain, tetapkan gerakannya di layar **Gerakan**. Perintah ini ada di bawah **SandFly** pada layar **Perintah**.

**Gerakan** > **Tugas Cepat** mencantumkan gerakan dalam kategori di layar **Gerakan**, kecuali ketuk belakang, goyangan, dan gerakan sidik jari. Geseran dua jari dan gerakan **Gerakan berbentuk sudut dengan 2 jari** tetap dicantumkan walaupun **SandFly menangani geser dua jari** nonaktif. Aktifkan sebuah gerakan untuk memilih perintahnya di Tugas Cepat, atau gunakan **Lakukan gerakan** di bagian atas layar; lihat [](#gestures-perform). **Tidak ada di Tugas Cepat**, di bagian atas daftar, mengeluarkan gerakan dari Tugas Cepat. **Tidak ditetapkan** membuat gerakan tidak melakukan apa pun selama Tugas Cepat aktif. **Reset Tugas Cepat** mengembalikan gerakan default. Untuk memilih gerakan Tugas Cepat dari satu perintah, gunakan grup **Tugas Cepat** pada perintah itu di layar **Perintah**; lihat [](#commands-assign). Selama Tugas Cepat dengan geseran dua jari atau gerakan berbentuk sudut dengan 2 jari aktif, SandFly menangani geseran dua jari, walaupun **SandFly menangani geser dua jari** nonaktif; geseran dua jari yang bukan bagian dari Tugas Cepat akan mengakhirinya, seperti gerakan lain. Lihat [](#gestures-two-finger-swipes).

#### Tangani geseran dua jari di SandFly {#gestures-two-finger-swipes}

Saat **SandFly menangani geser dua jari** nonaktif, geseran dua jari diteruskan ke aplikasi dan menggulir isi aplikasi, dan keempat geseran dua jari di layar **Gerakan** menampilkan "tidak dapat disesuaikan", kecuali selama Tugas Cepat dengan geseran dua jari aktif. Lihat [](#gestures-quick-tasks). Saat setelan ini aktif, geseran dua jari menjalankan perintahnya masing-masing, dan gerakan **Gerakan berbentuk sudut dengan 2 jari** tersedia. Di halaman layar utama, **Gulir ke kiri** dan **Gulir ke kanan** mengirim geseran cepat satu jari ke aplikasi layar utama, yang memindahkan halaman lebih cepat. Setelan ini memerlukan Android 11 atau lebih baru.

Setiap profil gerakan, setiap aplikasi di **Gerakan di aplikasi**, dan setiap aturan di **Gerakan pada item** juga memiliki **SandFly menangani geser dua jari**, yang awalnya mengikuti layar **Gerakan**. SandFly menentukannya saat setiap sentuhan dimulai: yang menentukan adalah yang pertama, menurut urutan di **Urutan gerakan**, di antara profil gerakan yang digunakan, aturan yang kondisinya dipenuhi item yang difokuskan, dan aplikasi yang ditampilkan, yang tombol beralihnya disetel berlawanan dengan layar **Gerakan**. Lihat [](#gestures-order). Layar profil, aplikasi, atau aturan mencantumkan geseran dua jari dan gerakan **Gerakan berbentuk sudut dengan 2 jari** selama tombol beralihnya aktif. Tombol beralih ini memerlukan pengenalan gerakan oleh SandFly. Lihat [](#gestures-recognition). Dengan pengenalan gerakan Android, tombol beralih di layar **Gerakan** berlaku di mana saja.

Di layar kunci dan layar utama, perintah gulir mengirim geseran, apa pun gerakan yang menjalankannya. Gerakan untuk **Gulir ke atas** mengirim geseran ke atas, yang membuka kunci ponsel atau menampilkan PIN, pola, atau sandi, atau membuka daftar aplikasi. Di layar utama, gerakan untuk **Gulir ke bawah** mengirim geseran ke bawah, yang membuka panel notifikasi bila aplikasi layar utama mendukungnya, dan **Gulir ke kiri** serta **Gulir ke kanan** mengirim geseran melintasi layar jika tidak ada halaman lain untuk digulir, seperti halaman di sebelah kiri halaman pertama di One UI Home. **Gulir maju** dan **Gulir mundur** pada geseran lurus sama dengan perintah gulir searah geseran, seperti **Gulir ke atas** untuk geseran tiga jari ke atas pada tata letak gerakan VoiceOver. Daftar di aplikasi layar utama, seperti daftar aplikasi, daftar widget, dan setelannya, bergulir seperti di aplikasi lain, begitu pula daftar di layar kunci, seperti notifikasi, hingga mencapai ujungnya.

#### Setelan waktu {#gestures-timing}

- **Waktu antara ketukan satu jari**: berapa lama SandFly menunggu ketukan lanjutan sebelum memutuskan bahwa gerakan ketukan satu jari selesai, dari 0,1 hingga 2 detik. Nilai default adalah 0,25 detik. Waktu lebih singkat membuat ketukan dua kali satu jari merespons lebih cepat, tetapi ketukan dua kali yang lambat dapat terhitung sebagai dua ketukan terpisah. Dengan waktu lebih lama, dua ketukan pada item dalam rentang itu akan mengaktifkannya, dan ketukan sudut serta ketukan tunggal multijari menunggu lebih lama. Dengan waktu lebih dari 0,3 detik, ketukan tunggal memfokuskan item di bawah jari 0,25 detik setelah jari diangkat, dan ketukan kedua dalam rentang waktu itu tetap mengaktifkan item tersebut. Ketukan dengan dua jari atau lebih selalu memberi waktu setidaknya 0,25 detik antarketukan.
- **Ketukan satu jari terlama**: berapa lama jari boleh menempel pada setiap ketukan dari ketuk dua kali, ketuk tiga kali, atau ketuk dua kali lalu tahan dengan satu jari: **Default sistem**, 0,15, 0,2, atau 0,25 detik. Nilai default, **Default sistem**, adalah batas waktu ketukan Android, 0,1 detik di sebagian besar ponsel, untuk setiap ketukan kecuali yang terakhir. Ketukan terakhir boleh menempel sampai **Waktu sentuh lama**. Ketukan yang menempel lebih lama bukan ketukan, sehingga ketuk dua kali dengan ketukan itu tidak melakukan apa pun. Pilih waktu yang lebih lama jika pelatih gerakan mengatakan jari terlalu lama menempel saat mengetuk. Dengan waktu yang lebih lama, jari yang ditahan diam baru memulai eksplorasi sentuhan setelah waktu itu, kecuali di keyboard.
- **Waktu tahan setelah geser**: berapa lama jari diam setelah geseran untuk gerakan geser dan tahan, dari 0,1 hingga 0,5 detik. Nilai default adalah 0,25 detik. Lihat [](#gestures-swipe-and-hold).
- **Jalankan geser dan tahan setelah jari diangkat**: gerakan geser dan tahan dijalankan saat jari diangkat, bukan saat waktu tahan berakhir. Nonaktif secara default. Lihat [](#gestures-swipe-and-hold).
- **Jelajahi layar setelah gerakan yang berjalan sebelum jari diangkat**: menggerakkan jari setelah gerakan yang berjalan sebelum jari diangkat akan menjelajahi layar. Aktif secara default. Lihat [](#gestures-swipe-and-hold).
- **Waktu sentuh lama**: berapa lama ketukan terakhir dari gerakan ketuk lalu tahan, seperti ketuk dua kali lalu tahan dengan satu jari yang menyentuh lama item yang difokuskan, **Ketuk dua kali lalu tahan dengan 2 jari**, atau ketuk dua kali lalu tahan di sudut, tetap menempel sebelum gerakan dijalankan, dari 0,2 hingga 2 detik. Nilai default, **Default sistem**, adalah jeda sentuh lama Android. Tahan dengan 2, 3, atau 4 jari berlangsung setidaknya 0,25, 0,35, atau 0,45 detik. Menahan 2 jari selama 5 detik untuk menonaktifkan SandFly tidak berubah.
- **Ketuk dua kali lalu tahan**: fungsi ketuk dua kali lalu tahan dengan satu jari. **Sentuh lama dan seret**, default, menahan sentuhan pada item yang difokuskan selama jari menempel, sehingga menggerakkan jari akan menyeret item itu. **Perintah yang ditetapkan** menjalankan perintah gerakan tersebut, yaitu **Sentuh lama**, yang menyentuh lama item tanpa menyeret. Selama kontrol jarak jauh meneruskan input ke ponsel lain dalam mode perintah atau mode layar, ketuk dua kali lalu tahan selalu menjalankan perintah.
- **Waktu mulai gerakan**: berapa lama geseran satu jari boleh bergerak pada sentimeter pertamanya, atau 8,5 mm di jam tangan, sebelum sentuhan berubah menjadi eksplorasi sentuhan, dari 0,15 hingga 2 detik. Nilai default adalah 0,15 detik. Pilih waktu lebih lama jika geseran yang lambat sering memicu eksplorasi sentuhan.
- **Waktu antara geseran dua tarikan**: batas waktu untuk memulai geseran kedua dari geseran dua tarikan setelah geseran pertama: **Nonaktif**, 0,25, 0,5, 1, 1,5, atau 2 detik. Nilai default adalah **Nonaktif**, yang menonaktifkan geseran dua tarikan dan menyembunyikan kategorinya. Lihat [](#gestures-two-stroke).

Setelan ini memerlukan pengenalan gerakan oleh SandFly. Lihat [](#gestures-recognition). **Waktu tahan setelah geser**, **Jalankan geser dan tahan setelah jari diangkat**, **Jelajahi layar setelah gerakan yang berjalan sebelum jari diangkat**, **Waktu sentuh lama**, **Ketuk dua kali lalu tahan**, dan **Waktu antara geseran dua tarikan** tidak tersedia di jam tangan.

#### Kenali geseran sebelum jari diangkat {#gestures-swipes-before-lift}

Dengan **Kenali geseran sebelum jari diangkat** aktif, geseran satu jari menjalankan perintahnya begitu jari bergerak sejauh 1 cm, sebelum Anda mengangkatnya. Karena gerakan bolak-balik dan sudut dimulai seperti geseran tunggal, setelan ini menonaktifkan dan menyembunyikan kategori **1 jari bolak-balik**, **Gerakan berbentuk sudut dengan 1 jari**, **Geseran tiga bagian**, dan **Gerakan berbentuk sudut dengan 2 jari** serta kategori geseran dua tarikan yang memakai geseran bolak-balik dan sudut. Geseran tetap menunggu jari diangkat jika geser dan tahan pada arah tersebut memiliki perintah, atau jika gerakan tepi masih mungkin terjadi. Nonaktif secara default.

Saat setelan ini nonaktif, geseran juga dijalankan sebelum jari diangkat apabila tidak satu pun gerakan berawalan arah itu memiliki perintah: tidak ada gerakan bolak-balik atau sudut, tidak ada geser dan tahan dari keduanya, dan tidak ada geseran tiga bagian. Pada **Gerakan SandFly**, gerakan bolak-balik memiliki perintah, sedangkan pada **Gerakan VoiceOver**, tidak satu pun gerakan tersebut memiliki perintah.

Setiap profil gerakan dapat memiliki nilai setelan ini secara terpisah. Lihat [](#gestures-profiles). Tidak tersedia di jam tangan.

#### Menggunakan gerakan navigasi Android {#gestures-android-navigation}

Jika **Gunakan gerakan navigasi Android** aktif, sentuhan yang dimulai di area navigasi gerakan Android, di tepi bawah, kiri, dan kanan layar, langsung diteruskan ke Android tanpa eksplorasi sentuhan. Gerakan navigasi Android lalu berfungsi di semua aplikasi, termasuk SandFly: geser ke atas dari bawah untuk **Layar utama**, geser ke atas dari bawah lalu tahan untuk **Aplikasi terbaru**, dan geser masuk dari tepi kiri atau kanan untuk **Kembali**. Ketukan di area ini dapat mengaktifkan item di bawah jari tanpa memfokuskannya lebih dulu. Ukuran area ini ditentukan oleh Android.

Setelan ini menonaktifkan dan menyembunyikan kategori **Tepi** dan **Sudut**, serta grup tepi dan sudut di pelatih gerakan. Setelan ini berlaku apa pun mode navigasi yang dipakai Android; dengan navigasi tiga tombol, ketukan di bilah navigasi diteruskan ke Android tanpa eksplorasi sentuhan. Nonaktif secara default. Memerlukan Android 11 atau lebih baru. Tidak tersedia di jam tangan atau TV.

#### Mencerminkan gerakan dalam bahasa kanan ke kiri {#gestures-mirror-rtl}

Dengan bahasa yang ditulis dari kanan ke kiri, seperti Ibrani atau Arab, SandFly mencerminkan gerakan sebagaimana layar dicerminkan: geser ke kiri menjalankan perintah **Geser ke kanan** di layar **Gerakan**, geser ke kanan menjalankan perintah **Geser ke kiri**, dan hal yang sama berlaku untuk geser ke kiri lalu ke kanan, geser ke kanan lalu ke kiri, serta geser dan tahan dari masing-masing gerakan itu. Dengan begitu, geser ke kiri menaikkan nilai dan menggulir maju; lihat [](#reading-controls). Nonaktifkan **Gerakan** > **Cerminkan gerakan dalam bahasa kanan ke kiri** agar setiap gerakan menjalankan perintahnya sendiri, seperti pada bahasa yang ditulis dari kiri ke kanan. Aktif secara default dan tidak mengubah apa pun pada bahasa yang ditulis dari kiri ke kanan. Tidak tersedia di TV.

### Mengubah fungsi gerakan {#gestures-change}

1. Buka **Gerakan**.
2. Aktifkan kategori tempat gerakan berada, misalnya **3 jari**, untuk meluaskannya.
3. Aktifkan gerakan yang diinginkan. Daftar perintah akan terbuka.
4. Pilih perintah. **Tidak ditetapkan** membuat gerakan tidak melakukan apa pun.

Kolom **Telusuri** di bagian atas mencari perintah berdasarkan nama atau kategorinya; memilih hasil akan menetapkan perintah tersebut. Daftar diawali **Coba gerakan** dan **Tidak ditetapkan**, diikuti kategori perintah. **Coba gerakan** membuka latihan gerakan ini di uji ketepatan gerakan; Kembali membawa Anda ke daftar. Item ini hanya ditampilkan bila uji ketepatan gerakan memiliki latihan untuk gerakan ini dengan setelan saat ini. Lihat [](#gestures-trainer). Daftar perintah profil gerakan, aplikasi di **Gerakan di aplikasi**, **Tugas Cepat**, dan aturan di **Gerakan pada item** juga diawali **Coba gerakan**. Setiap kategori diciutkan saat daftar terbuka, kecuali kategori berisi perintah gerakan saat ini; kategori itu diluaskan dan fokus berada pada perintah tersebut. Untuk mencari gerakan berdasarkan perintah yang dijalankannya, gunakan **Telusuri** di bagian atas layar **Gerakan**.

Anda juga dapat memberi gerakan pada suatu perintah dari layar **Perintah**. Lihat [](#commands).

### Mereset gerakan {#gestures-reset}

**Gerakan** > **Reset setelan gerakan** mengembalikan setiap gerakan pada tata letak gerakan yang sedang digunakan ke perintah default, setelah dialog **Reset gerakan?**. Pilih **Reset** untuk mengonfirmasi. Gerakan di aplikasi, profil gerakan, dan setelan lain di layar tidak berubah.

### Mengekspor dan mengimpor gerakan {#gestures-files}

**Gerakan** > **Ekspor ke file** menyimpan setiap gerakan dari tata letak gerakan yang sedang digunakan ke file item, sebagai profil gerakan yang diberi nama sesuai tata letaknya, seperti **Gerakan SandFly**. Setiap gerakan di file itu memiliki perintahnya, sehingga file dapat dibagikan, atau diimpor sebagai profil di **Gerakan** > **Profil gerakan**.

**Gerakan** > **Impor dari file** membuka dialog **Ganti gerakan?**. Pilih **Impor dari file**, lalu pilih filenya. Gerakan dari profil gerakan pertama di file itu menggantikan gerakan dari tata letak gerakan yang sedang digunakan. Gerakan yang tidak ada di file, atau disetel ke **Default**, tidak berubah. Profil gerakan lain di file itu tidak diimpor; item lain, seperti makro, ikut diimpor. Lihat [](#profiles-item-files).

### Gerakan di aplikasi {#gestures-in-apps}

Suatu gerakan atau pintasan keyboard dapat menjalankan perintah berbeda di satu aplikasi selama aplikasi tersebut berada di depan. Di panel notifikasi, setelan cepat, dan layar kunci, gerakan milik aplikasi System UI yang berlaku. Pembesaran dan jendela System UI lain yang tidak menerima input tidak mengubah aplikasi yang berada di depan.

Untuk menambahkan gerakan bagi suatu aplikasi:

1. Buka **Gerakan** > **Gerakan di aplikasi**.
2. Pilih **Tambahkan aplikasi**, lalu pilih aplikasinya.
3. Ubah gerakan yang Anda inginkan seperti di layar **Gerakan**. Gerakan dikelompokkan dalam kategori layar **Gerakan**, yang diciutkan setiap kali layar dibuka. **Lakukan gerakan**, di bagian atas layar aplikasi, membuka daftar perintah dari gerakan yang Anda lakukan; lihat [](#gestures-perform).

Setiap gerakan di layar aplikasi awalnya bernilai **Default** dan menjalankan perintah yang ditetapkan di layar **Gerakan**. Gerakan yang disetel ke suatu perintah menjalankan perintah itu di aplikasi; **Tidak ditetapkan** membuat gerakan tidak melakukan apa pun di aplikasi. Daftar perintah diawali **Default**, yang mengeluarkan gerakan dari aplikasi. Layar aplikasi juga memiliki **Jalankan geser dan tahan setelah jari diangkat** dan **Jelajahi layar setelah gerakan yang berjalan sebelum jari diangkat** untuk gerakannya, lihat [](#gestures-swipe-and-hold), serta **SandFly menangani geser dua jari** untuk aplikasi itu, lihat [](#gestures-two-finger-swipes). Di bawah **Pintasan keyboard**, **Tambahkan pintasan keyboard** merekam tombol untuk aplikasi tersebut dengan cara yang sama. Lihat [](#keyboards). **Hapus aplikasi** menghapus semua gerakan dan pintasan keyboard aplikasi. Jika jumlahnya lebih dari satu, Anda perlu mengonfirmasi terlebih dahulu.

Perintah **Gerakan untuk aplikasi ini** membuka layar untuk aplikasi yang sedang berada di depan, sehingga Anda dapat menambahkan gerakan sambil menggunakan aplikasi.

Kategori **Makro** di layar aplikasi mencantumkan makro yang hanya berjalan di aplikasi itu; lihat [](#macros). **Tambahkan makro** meminta nama, membuat makro yang hanya berjalan di aplikasi itu, menambahkan aplikasi ke **Gerakan di aplikasi**, dan membuka layar makro. Setiap makro membuka layarnya, dan menampilkan gerakan dan pintasan keyboard yang menjalankannya selama aplikasi berada di depan: yang ada di layar aplikasi, serta yang disetel di tempat lain dan tidak diubah oleh aplikasi. Setel gerakan makro di **Gerakan dan pintasan keyboard** pada layar makro; lihat [](#commands-assign). **Hapus aplikasi** tidak menghapus makro aplikasi.

**Ekspor ke file** dan **Impor dari file** menyimpan gerakan aplikasi ke file dan membacanya kembali. Lihat [](#api-item-files). **Direktori SandFly** mencantumkan gerakan dan pintasan keyboard aplikasi yang diunggah pengguna SandFly; di layar sebuah aplikasi, daftar ini hanya memuat unggahan untuk aplikasi tersebut. **Unggah ke direktori SandFly** di layar sebuah aplikasi mengunggah gerakan dan pintasan keyboard aplikasi itu, beserta makro yang dijalankannya. Lihat [](#profiles-item-directory). Secara default, profil gerakan, skrip, dan gerakan pada item diprioritaskan sebelum gerakan di aplikasi. Lihat [](#gestures-order).

### Gerakan pada item {#gestures-on-items}

Suatu gerakan dapat menjalankan perintah berbeda selama item yang difokuskan memenuhi suatu kondisi, seperti tombol dengan ID sumber daya tertentu, item di sebuah daftar di satu aplikasi, atau item di panel notifikasi. Setiap aturan di **Gerakan** > **Gerakan pada item** memiliki kondisi, **Berlaku saat**, dan gerakan yang menjalankan perintah lain selama kondisi itu terpenuhi. Gerakan yang tidak diatur oleh aturan mana pun untuk item yang difokuskan menjalankan perintah dari gerakan di aplikasi atau dari layar **Gerakan**. Secara default, profil gerakan dan skrip diprioritaskan sebelum aturan. Lihat [](#gestures-order).

Untuk menambahkan aturan bagi suatu item:

1. Pindahkan fokus ke item tersebut.
2. Jalankan perintah **Gerakan untuk item ini**, atau buka Menu SandFly lalu pilih **Gerakan untuk item ini**. Secara default, pilihan ini nonaktif di Menu SandFly. Lihat [](#commands-edit-menu).
3. Layar aturan terbuka, dinamai sesuai deskripsi, teks, atau ID sumber daya item tersebut. Jika sudah ada aturan dengan kondisi yang sama, layar aturan lama itu yang terbuka, bukan aturan baru.
4. Di bagian **Gerakan**, pilih **Tambahkan gerakan**. Pilih salah satu kategori, yang sama dengan kategori di layar **Gerakan**, lalu pilih gerakan dari kategori itu. Cara lain: pilih **Lakukan gerakan**, lalu buat gerakan yang Anda inginkan di layar. Lihat [](#gestures-perform).
5. Pilih kategori perintah, lalu perintahnya. **Tidak ditetapkan** membuat gerakan tidak melakukan apa pun pada item tersebut. **Coba gerakan**, di bagian atas, membuka latihan gerakan ini di uji ketepatan gerakan; Kembali membawa Anda ke daftar.

Kondisi aturan baru memiliki pengujian berikut:

- **Aplikasi di depan**, dengan aplikasi item tersebut, jika item berada di jendela aplikasi. Item di panel notifikasi, bilah status, dan bilah navigasi berada di jendela System UI dan tidak mendapat pengujian ini.
- **Item yang difokuskan**, dengan ID sumber daya item tersebut sebagai ekspresi reguler yang hanya cocok dengan ID itu. Item tanpa ID sumber daya memakai deskripsi item sebagai pengganti ID, atau teksnya bila deskripsi juga tidak ada.
- **Fokus ada di dalam item**, dengan ID sumber daya daftar tempat item itu berada, jika item berada di daftar yang memiliki ID sumber daya.

Untuk menambahkan aturan tanpa item, buka **Gerakan** > **Gerakan pada item**, pilih **Tambahkan aturan**, lalu ketik nama, atau biarkan nama yang disarankan. Lalu pilih **Berlaku saat** dan tambahkan pengujian.

Layar aturan memiliki:

- **Berlaku saat**: kondisinya. Pengujiannya dapat berupa **Item yang difokuskan**, **Fokus ada di dalam item**, **Aplikasi di depan**, **Keyboard ditampilkan**, dan **Layar terkunci**, serta ditambahkan dan diubah seperti di makro. Lihat [](#macros-conditions). Aturan tanpa pengujian tidak berlaku di mana pun.
- **Ganti nama**, **Pindahkan ke atas**, **Pindahkan ke bawah**, dan **Hapus aturan**.
- **Jalankan geser dan tahan setelah jari diangkat** dan **Jelajahi layar setelah gerakan yang berjalan sebelum jari diangkat** untuk gerakan aturan tersebut. Lihat [](#gestures-swipe-and-hold).
- **SandFly menangani geser dua jari** selama kondisinya terpenuhi. Lihat [](#gestures-two-finger-swipes).
- **Gerakan**: **Tambahkan gerakan**, dan setiap gerakan aturan beserta perintahnya. Aktifkan sebuah gerakan untuk **Pilih perintah** dan **Hapus**.

Jumlah aturan paling banyak 100. Jika beberapa aturan untuk item yang difokuskan memiliki gerakan yang sama, penentunya adalah aturan yang lebih tinggi di daftar. Untuk menemukan ID sumber daya sebuah item dan item di sekitarnya, gunakan **Periksa item yang difokuskan**. Lihat [](#macros-inspect). Agar aturan untuk tombol bilah navigasi hanya berlaku di bilah navigasi, tambahkan **Fokus ada di dalam item** dengan ID sumber daya bilah tersebut, di **Cocokkan di** > **ID sumber daya**.

### Profil gerakan {#gestures-profiles}

Profil gerakan adalah kumpulan gerakan yang menjalankan perintah lain selama profil tersebut digunakan. **Default** berarti tidak menggunakan profil.

SandFly menyertakan tiga profil gerakan, **Navigasi menurut teks**, **Navigasi objek**, dan **Kontrol pembacaan**, kecuali di jam tangan dan TV. Anda dapat mengubah atau menghapusnya; SandFly tidak menambahkan kembali profil yang sudah dihapus. Pada ketiga profil ini, **Kenali geseran sebelum jari diangkat** dinonaktifkan.

| Gerakan | Navigasi menurut teks | Navigasi objek | Kontrol pembacaan |
| --- | --- | --- | --- |
| Geser ke kanan atau ke kiri | Karakter berikutnya atau sebelumnya | Pindah ke objek pertama di dalamnya, atau ke objek yang memuatnya | Turunkan atau majukan kontrol pembacaan, atau naikkan atau mundurkan kontrol pembacaan |
| Geser ke bawah atau ke atas | Baris berikutnya atau sebelumnya | Pindah ke objek berikutnya atau sebelumnya | Kontrol pembacaan berikutnya atau sebelumnya |
| Geser ke kanan lalu ke kiri, atau ke kiri lalu ke kanan | Kata berikutnya atau sebelumnya | Default | Default |
| Geser ke kanan lalu ke bawah, atau ke kiri lalu ke atas | Paragraf berikutnya atau sebelumnya | Default | Default |
| Geser ke atas lalu ke bawah, atau ke bawah lalu ke atas | Awal atau akhir teks | Default | Default |
| Geser ke atas lalu ke kanan | Mulai atau akhiri mode pemilihan | Default | Default |
| Geser ke kanan lalu ke atas | Salin | Default | Default |
| Geser ke kiri lalu ke bawah | Gunakan profil gerakan Default | Gunakan profil gerakan Default | Gunakan profil gerakan Default |

Dengan **Kontrol pembacaan**, geser ke bawah atau ke atas untuk memilih kontrol pembacaan, seperti **Karakter** atau **Kecepatan bicara**, lalu geser ke kanan atau ke kiri untuk berpindah menurut kontrol itu atau mengubahnya. Geseran ke kanan menaikkan nilai dan geseran ke kiri menurunkannya; lihat [](#reading-controls). Untuk berpindah antaritem di profil ini, tambahkan **Navigasi default** ke kontrol pembacaan; lihat [](#reading-kinds).

Di profil gerakan, perintah yang berpindah per karakter, kata, baris, kalimat, atau paragraf tetap berada di item yang difokuskan: setelah melewati awal atau akhir teksnya, setiap geseran memutar suara **Tindakan selesai atau sudah di akhir**. Untuk berpindah ke item lain, gunakan profil gerakan lain atau sentuh layar. Teks yang tidak dapat dijelajahi SandFly berlanjut ke item berikutnya atau sebelumnya, seperti pada kontrol pembacaan.

Untuk menambahkan profil gerakan:

1. Buka **Gerakan** > **Profil gerakan**.
2. Pilih **Tambahkan profil gerakan**, lalu ketik nama, atau biarkan nama yang disarankan.
3. Buka profil tersebut, lalu ubah gerakan yang Anda inginkan seperti di layar **Gerakan**. **Lakukan gerakan**, di bagian atas layar profil, membuka daftar perintah dari gerakan yang Anda lakukan; lihat [](#gestures-perform).

Setiap gerakan dalam profil awalnya bernilai **Default** dan menjalankan perintah yang sama seperti tanpa profil: perintahnya di layar **Gerakan**, di **Gerakan di aplikasi**, di **Gerakan pada item**, atau di skrip. Gerakan yang ditetapkan ke suatu perintah akan menjalankan perintah itu, secara default mendahului skrip, gerakan pada item, dan gerakan di aplikasi; lihat [](#gestures-order). Daftar perintah menampilkan **Default** di urutan pertama.

Layar **Profil gerakan** juga memiliki **Impor dari file**, **Ekspor ke file**, yang menyimpan semua profil, dan **Direktori SandFly**, yang berisi profil gerakan yang diunggah pengguna SandFly. Lihat [](#profiles-item-files). Layar profil juga memiliki **Ganti nama**, **Pindahkan ke atas**, **Pindahkan ke bawah**, **Ekspor ke file**, **Unggah ke direktori SandFly**, dan **Hapus profil gerakan**, serta tombol beralih **Kenali geseran sebelum jari diangkat**, **Jalankan geser dan tahan setelah jari diangkat**, **Jelajahi layar setelah gerakan yang berjalan sebelum jari diangkat**, dan **SandFly menangani geser dua jari** tersendiri yang mengikuti layar **Gerakan** hingga Anda mengubahnya.

Untuk mengubah profil yang sedang digunakan:

- **Gerakan** > **Profil gerakan** > **Profil gerakan yang digunakan**.
- Item **Profil gerakan** di Menu SandFly dan kontrol pembacaan **Profil gerakan**, yang ditampilkan selama ada profil. Kontrol pembacaan ini nonaktif secara default.
- Perintah **Pilih profil gerakan**, **Profil gerakan berikutnya**, dan **Profil gerakan sebelumnya**, serta **Gunakan profil gerakan** untuk setiap profil dan **Default**. Anda dapat menetapkannya ke gerakan, termasuk gerakan di dalam profil, dan ke pintasan keyboard.

SandFly mengucapkan nama profil saat berganti. Berikutnya dan sebelumnya menelusuri **Default** lalu profil-profil sesuai urutannya di layar **Profil gerakan**. Profil tidak mengubah gerakan sidik jari atau pintasan keyboard. Profil setelan, yang mengubah setelan lainnya, dijelaskan di [](#profiles).

### Urutan gerakan {#gestures-order}

Ada empat sumber perintah gerakan: profil gerakan yang digunakan, skrip yang sedang berjalan, **Gerakan pada item**, dan **Gerakan di aplikasi**. Jika lebih dari satu sumber memberi perintah untuk gerakan yang sama, perintah dari sumber paling atas di **Gerakan** > **Urutan gerakan** yang dijalankan. Layar **Gerakan** berada setelah semuanya. Urutan default adalah **Profil gerakan**, **Skrip**, **Gerakan pada item**, **Gerakan di aplikasi**.

Setiap item memiliki **Pindahkan ke atas**, **Pindahkan ke bawah**, **Pindahkan ke paling atas**, **Pindahkan ke paling bawah**, dan **Pindahkan sebelum…**, dan dapat diseret. Gerakan yang ditetapkan untuk **Aktifkan atau nonaktifkan semua skrip** tidak diberikan ke skrip.

### Daftar gerakan {#gestures-list}

Perintah **Daftar gerakan** membuka daftar gerakan yang menjalankan perintah, dikelompokkan sesuai kategori di layar **Gerakan**, masing-masing dengan perintahnya, seperti "Geser ke atas lalu ke kanan: Baca dari atas". Saat profil gerakan digunakan, gerakan dari profil itu menggantikan gerakan di layar **Gerakan**, dan judul daftar menyebutkan nama profilnya. Perintah **Daftar gerakan di aplikasi ini** hanya mencantumkan gerakan milik aplikasi di depan di **Gerakan di aplikasi**, termasuk gerakan yang disetel ke **Tidak ditetapkan**; jika aplikasi tidak memilikinya, SandFly mengucapkan "Tidak ada gerakan di aplikasi ini". Aktifkan sebuah gerakan di salah satu daftar untuk menutup daftar dan menjalankan perintahnya di aplikasi. Kedua perintah ada di kategori **SandFly** dan tidak memiliki gerakan secara default.

### Pintasan aplikasi {#gestures-app-shortcuts}

Kategori perintah **Pintasan aplikasi** mencantumkan pintasan yang muncul saat Anda menyentuh lama ikon aplikasi di layar utama, seperti pesan baru, serta pintasan yang Anda tambahkan di layar **Pintasan aplikasi**. Pintasan yang ditambahkan aplikasi saat berjalan, seperti percakapan terbaru, dan pintasan yang hanya boleh dibuka oleh aplikasi layar utama hanya dicantumkan di Android 12 atau lebih baru, dengan Shizuku yang dijalankan lewat adb atau debugging nirkabel, atau dengan root. Daftar perintah memuat ulang pintasan setiap kali dibuka. Anda dapat menetapkannya ke gerakan, menu tepi, dan pintasan keyboard.

Untuk menambahkan pintasan yang dibuat aplikasi bagi layar utama, seperti kontak atau makro dari aplikasi lain:

1. Buka **Gerakan** > **Pintasan aplikasi**.
2. Pilih **Tambahkan pintasan aplikasi**, lalu pilih jenis pintasannya.
3. Selesaikan layar yang dibuka oleh aplikasi tersebut.

Pintasan ditambahkan ke daftar, tempat Anda dapat mengganti nama atau menghapusnya. Lihat [](#commands) untuk perintah yang membuka aplikasi dan pintasan.

### Berlatih gerakan {#gestures-practice}

**Gerakan** > **Berlatih gerakan** membuka halaman tempat Anda dapat mencoba gerakan apa pun. SandFly menyebutkan fungsi gerakan tersebut tanpa menjalankannya. Perintah **Berlatih gerakan** membuka halaman yang sama.

### Uji ketepatan gerakan {#gestures-trainer}

**Gerakan** > **Uji ketepatan gerakan** dan **Bantuan & masukan** > **Uji ketepatan gerakan** mengukur gerakan Anda berdasarkan batas yang dipakai SandFly dengan setelan Anda. Fitur ini memerlukan Android 13 atau lebih baru, dan tidak tersedia di jam tangan atau TV.

1. Pilih grup, misalnya **Satu jari**, **Menu tepi**, atau **Ketuk belakang**.
2. Baca penjelasan gerakannya, lalu pilih **Mulai**.
3. Lakukan gerakan itu 3 kali. Hasil setiap percobaan diucapkan.

Selama percobaan berlangsung, setiap sentuhan dihitung sebagai percobaan, dan gerakan tidak menjalankan perintah apa pun. Jika Android membatalkan sentuhan sebelum jari diangkat, misalnya karena sentuhan dianggap telapak tangan, sentuhan itu tidak dihitung sebagai gerakan, dan hasil percobaan menyebutkannya. Setelah percobaan terakhir, layar mencantumkan ukuran setiap percobaan, apa yang perlu diubah, dan setelan yang mengubah batasnya, masing-masing dengan tombol. **Ulangi** mengulang percobaan, **Latihan berikutnya** berpindah ke gerakan berikutnya, dan **Daftar isi** mencantumkan latihan dalam grup tersebut.

**Statistik**, di hasil dan daftar grup, mencantumkan percobaan yang dilakukan sejak uji ketepatan gerakan dibuka, menurut jenis gerakan dan jumlah jari: jumlah percobaan dan percobaan yang dikenali, serta waktu terpendek, median, dan terpanjang dari jari pertama menyentuh layar hingga jari terakhir diangkat. Untuk gerakan yang terdiri dari beberapa sentuhan, seperti ketuk dua kali, statistik ini juga memberikan waktu setiap sentuhan. Statistik dihapus saat uji ketepatan gerakan ditutup.

**Tahan, lalu lakukan gerakan** memiliki latihan untuk setiap gerakan tahan dengan jari ditahan di mana saja. **Tahan di separuh atau seperempat layar, lalu lakukan gerakan** memiliki satu latihan untuk setiap separuh dan seperempat layar: ketukan dengan satu jari selama jari ditahan di sana. **Coba gerakan** pada gerakan tahan di separuh atau seperempat layar membuka grup ini, dengan gerakan tersebut sebagai pengganti ketukan di separuh atau seperempat yang sesuai. Di uji ketepatan gerakan, SandFly mengenali gerakan tahan dari latihan meskipun gerakan itu tidak memiliki perintah. Hasil percobaan menyebutkan tiga kesalahan: jari lain menyentuh layar terlalu cepat setelah jari yang ditahan, jari yang ditahan diangkat sebelum jari lain selesai, atau jari yang ditahan berada di separuh atau seperempat lain.

Grup tidak menyertakan gerakan yang dinonaktifkan setelan Anda, dan menyebutkan nama setelan penyebabnya. Grup **Menu tepi** melatih menu tepi kiri dan kanan. Tepi yang tidak memiliki menu tepi dilatih dengan item contoh, yang tidak menjalankan perintah apa pun. Menu tepi dengan **Geser masuk dari tepi** aktif dilatih dengan menggeser masuk dari tepi, dan **Geseran dari tepi** tidak menyertakan geseran masuk dari tepi tersebut.
