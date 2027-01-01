## Makra {#macros}

Makro to nazwana lista kroków, które SandFly wykonuje po kolei. Kroki mogą uruchamiać polecenia, stukać w elementy, wpisywać tekst, czekać, sprawdzać ekran oraz powtarzać lub pomijać inne kroki. Każde makro jest poleceniem. Możesz je uruchomić gestem, skrótem klawiszowym, pozycją menu, poleceniem głosowym lub skrótem na ekranie głównym.

Makra tworzysz na ekranie **Makra** w ustawieniach SandFly. Możesz dodawać kroki albo nagrywać swoje czynności. Na zegarkach w makrach nie ma kroków, które wymagają kompilacji na telefon. Zobacz [](#devices-watch-settings). Więcej możliwości dają skrypty, opisane w [](#scripts).

### Utwórz makro {#macros-add}

1. W ustawieniach SandFly wybierz **Makra**.
2. Wybierz **Dodaj makro** i wpisz nazwę. SandFly otworzy ekran nowego makra.
3. Wybierz **Dodaj krok**, a potem rodzaj kroku. Uzupełnij pola określające, co ma się wykonać. Zobacz [](#macros-steps).
4. Powtarzaj krok trzeci dla kolejnych czynności.
5. Aby wypróbować makro, wybierz **Uruchom teraz**.
6. Aby uruchamiać makro gestem lub skrótem, wybierz **Gesty i skrót klawiszowy**. Zobacz [](#commands-assign).

Jeśli chcesz nagrać kroki, wykonując je samodzielnie, zobacz [](#macros-record).

Aby utworzyć makro działające tylko w aplikacji na pierwszym planie, otwórz menu SandFly i wybierz **Dodaj makro dla tej aplikacji** albo użyj polecenia o tej samej nazwie. SandFly otworzy w **Makra** listę makr tej aplikacji i poprosi o nazwę nowego makra. Pozycja nie jest widoczna na ekranie blokady ani wtedy, gdy SandFly jest na pierwszym planie. **Dodaj makro** w kategorii **Makra** na ekranie aplikacji w **Gesty** > **Gesty w aplikacjach** robi to samo dla tej aplikacji. Zobacz [](#gestures-in-apps).

### Ekran Makra {#macros-screen}

Na ekranie **Makra** znajdziesz poniższe pozycje.

- **Dodaj makro** tworzy makro dostępne we wszystkich aplikacjach.
- **Dodaj folder** tworzy folder na makra i go otwiera. Zobacz [](#macros-folders).
- **Dodaj aplikację** pozwala wybrać aplikację i otworzyć listę jej makr. Wybierz tam **Dodaj makro**, aby utworzyć makro działające tylko w tej aplikacji.
- **Importuj z pliku** wczytuje makra z pliku. **Eksportuj do pliku** zapisuje wszystkie makra. Na liście makr aplikacji zapisuje tylko makra tej aplikacji. Zobacz [](#api-item-files).
- **Katalog SandFly** zawiera makra opublikowane przez użytkowników SandFly. Zobacz [](#profiles-item-directory).
- **Wyświetlaj jako** pokazuje foldery, aplikacje i makra na ekranach makr jako **Lista** lub **Siatka**. Domyślnie jako lista. W siatce są to komórki, a nagłówki i czynności zajmują całą szerokość ekranu.
- **Kolumny** określa liczbę komórek w wierszu, gdy **Wyświetlaj jako** ma wartość **Siatka**: **Automatycznie** lub od 2 do 6. **Automatycznie** (domyślnie) daje dwie kolumny, a na ekranach o szerokości co najmniej 600 dp trzy.
- **Foldery** pokazują foldery makr dla wszystkich aplikacji wraz z liczbą makr w każdym z nich.
- **Wszystkie aplikacje** pokazują makra działające w każdej aplikacji, które nie są w folderze.
- **Aplikacje** pokazują aplikacje mające makra wraz z ich liczbą. Wybierz aplikację, aby otworzyć jej listę makr.

Lista makr aplikacji zawiera **Dodaj makro**, **Dodaj folder**, **Eksportuj do pliku**, foldery makr tej aplikacji oraz jej makra, które nie są w folderze.

Każde makro na liście ma czynności ułatwień dostępu **Przenieś w górę**, **Przenieś w dół**, **Przenieś na początek**, **Przenieś na koniec** i **Przenieś przed…**, które przenoszą je na tej liście. **Przenieś przed…** wyświetla pozostałe makra z listy i przenosi makro tuż przed wybrane. Przeniesione makro trafia tuż przed lub za makro, które mija, także w menu **Czynności**, w menu swojego folderu i w kategorii **Makra** w ustawieniach **Polecenia**.

Makra są też zapisywane w kopiach zapasowych ustawień. Zobacz [](#profiles).

#### Foldery {#macros-folders}

Foldery porządkują makra na liście. Makra dla wszystkich aplikacji i makra każdej aplikacji mają własne foldery. Gesty, skróty klawiszowe, polecenia głosowe, menu i skróty na ekranie głównym uruchamiają makro w folderze tak samo jak wcześniej. Folder jest też poleceniem, które otwiera menu zawartych w nim makr. Zobacz [](#macros-folder-command).

Aby umieścić makro w folderze, wybierz **Folder** na ekranie makra, a potem folder. **Bez folderu** wyjmuje makro z folderu, a **Dodaj folder** tworzy folder i umieszcza w nim makro. Zmiana opcji **Aplikacja** makra wyjmuje je z folderu.

Na ekranie folderu znajdziesz poniższe pozycje.

- **Dodaj makro** tworzy makro w folderze.
- **Eksportuj do pliku** zapisuje makra z folderu. Zobacz [](#api-item-files).
- **Gesty i skrót klawiszowy** pokazują gesty, skrót klawiszowy i menu, które otwierają menu folderu. Zobacz [](#macros-folder-command).
- **Wyświetlaj menu jako** pokazuje menu folderu jako **Lista** lub **Siatka**. Przy wartości **Siatka** pod tą opcją pojawia się **Kolumny**, które określa liczbę kolumn. Zobacz [](#commands-menu-grid).
- **Zmień nazwę** zmienia nazwę folderu. Zmiana nazwy na nazwę innego folderu z tej samej listy przenosi makra do tamtego folderu. Gesty, klawisze i menu folderu, którego nazwę zmieniono, są usuwane.
- **Usuń folder** usuwa folder po potwierdzeniu. Makra nie są usuwane, tylko wyjmowane z folderu. Gesty, klawisze i menu otwierające folder są usuwane.
- Makra w folderze.

Foldery są zapisywane w plikach elementów, kopiach zapasowych ustawień i synchronizacji ustawień. Makro zaimportowane z pliku bez folderu pozostaje w folderze makra, które zastępuje. Publikacje w katalogu SandFly nie zawierają folderów.

#### Uruchom makro z folderu {#macros-folder-command}

Każdy folder jest poleceniem w grupie **Makra**: **Folder makr** i nazwa folderu, a w przypadku folderów aplikacji także nazwa aplikacji. Polecenie otwiera menu makr z folderu w kolejności z ekranu folderu. Wybranie makra je uruchamia. Przy folderze bez makr SandFly odczytuje „Brak elementów menu.”.

Aby przypisać gest lub skrót klawiszowy do folderu:

1. W ustawieniach SandFly wybierz **Makra**, a potem folder. W przypadku folderu aplikacji najpierw wybierz aplikację.
2. Wybierz **Gesty i skrót klawiszowy**.
3. Wybierz **Dodaj gest** albo **Skrót klawiszowy**. Zobacz [](#commands-assign).

Na tym samym ekranie **Dodaj do menu SandFly** i **Dodaj do menu krawędzi** dodają folder do menu. W menu SandFly i we własnych menu folder jest podmenu ze swoimi makrami. Folder jest też w grupie **Makra** na ekranie **Polecenia** oraz na listach poleceń menu, własnych opcji sterowania czytaniem i poleceń głosowych.

Menu pokazuje makra z folderu w chwili otwarcia, więc zawiera także makra dodane później. Zmiana nazwy folderu zachowuje jego gesty, klawisze i menu.

### Ekran makra {#macros-macro-screen}

Na ekranie konkretnego makra znajdziesz te opcje.

- **Uruchom teraz** wykonuje makro. Gdy SandFly jest wyłączony, pojawia się komunikat o jego wyłączeniu.
- **Dodaj krok** dodaje czynność. Poniżej pojawia się miejsce wstawienia, np. **Na końcu**, **Na początku** albo za wybranym krokiem. Nowy krok trafia po ostatnio dodanym. Dzięki temu kroki dodane po **Jeśli** lub po początku powtarzania trafiają do jego wnętrza.
- **Nagraj kroki** dodaje nagrane działania w tym samym miejscu co **Dodaj krok**. Zobacz [](#macros-record).
- **Uruchamiaj tylko wtedy, gdy** pozwala ustawić warunek uruchomienia makra. Domyślnie wybrano **Zawsze**. Jeśli warunek jest niespełniony, makro się nie wykona, a **Uruchom teraz** odczyta informację o niespełnionym warunku. Zobacz [](#macros-conditions).
- **Aplikacja** wskazuje aplikację, w której makro ma działać. Domyślna wartość to **Wszystkie aplikacje**. Makro przypisane do aplikacji działa tylko na jej pierwszym planie. Jeśli wybierzesz **Uruchom teraz** poza nią, SandFly poinformuje, w której aplikacji działa makro.
- **Folder** wskazuje folder, w którym jest makro, albo **Bez folderu**. Zobacz [](#macros-folders).
- **Uruchamiaj po podłączeniu urządzenia audio** i **Uruchamiaj po odłączeniu urządzenia audio** uruchamiają makro po podłączeniu lub odłączeniu urządzenia audio: **Dowolne urządzenie**, **Urządzenie Bluetooth**, **Słuchawki przewodowe** (również urządzenia audio USB) albo jedno urządzenie według nazwy. Lista zawiera urządzenia podłączone teraz i wcześniej. Domyślnie **Wyłączony**. Zobacz [](#macros-audio-devices).
- **Pokazuj w czynnościach** dodaje makro do menu **Czynności** i do elementu **Czynności** w sterowaniu czytaniem. Pojawia się po czynnościach aplikacji dla każdego jej elementu lub w każdej aplikacji przy ustawieniu **Wszystkie aplikacje**. Wybierz makro na liście, aby je uruchomić. Domyślnie opcja jest wyłączona.
- **Pokazuj w czynnościach tylko, gdy** pojawia się po włączeniu **Pokazuj w czynnościach**. Pozwala określić warunek, który musi spełnić element, aby pojawiło się makro. Jeśli ustawisz warunek, makro liczy się jako czynność elementu dla opcji **Automatycznie zmieniaj opcję sterowania czytaniem**. SandFly wybierze wtedy **Czynności** przy tym elemencie. Bez warunku makro nie wywołuje tej zmiany.
- **Zatrzymuj bez komunikatu, gdy nie znaleziono elementu lub upłynął limit czasu** zatrzymuje makro bez komunikatu, gdy nie znaleziono elementu kroku lub upłynął czas kroku **Czekaj, aż**. Domyślnie opcja jest wyłączona.
- **Kroki** pokazują czynności w kolejności wykonania. Kroki w warunku **Jeśli** lub w pętli są wcięte.
- **Gesty i skrót klawiszowy** pokazują gesty, strzałki, komórki brajlowskie oraz skrót uruchamiające makro.
- **Dodaj do ekranu głównego** tworzy skrót uruchamiający makro na ekranie, z którego je otworzysz. Zmiana nazwy makra zmienia nazwę skrótu, a usunięcie makra go wyłącza. Skróty zależą od obsługi w aplikacji ekranu głównego.
- **Zmień nazwę**, **Eksportuj do pliku**, **Opublikuj w katalogu SandFly** i **Usuń makro**. Publikacja zawiera makra uruchamiane przez to makro. Zobacz [](#profiles-item-directory).

Po wybraniu kroku możesz użyć **Edytuj**, **Dodaj krok po tym kroku**, **Przenieś w górę**, **Przenieś w dół**, **Przenieś na początek**, **Przenieś na koniec**, **Przenieś przed…** i **Usuń**. Te same pozycje znajdziesz w czynnościach ułatwień dostępu kroku. **Przenieś przed…** pokazuje pozostałe kroki i przenosi krok tuż przed wybrany. Usunięcie **Jeśli** lub początku pętli usuwa powiązane kroki **W przeciwnym razie, jeśli**, **W przeciwnym razie** i krok kończący. Kroki znajdujące się w środku zostają. Makro może mieć najwyżej 200 kroków.

Jeśli w makrze brakuje pasującego kroku kończącego, np. po **Jeśli** nie ma **Koniec warunku**, SandFly wskazuje krok i problem pod nagłówkiem **Kroki**. Makra z takim błędem nie można uruchomić.

### Kroki {#macros-steps}

Pod **Dodaj krok** znajdziesz poniższe rodzaje kroków.

- **Uruchom polecenie** wykonuje dowolne polecenie poza innym makrem. Wybierz grupę i polecenie.
- **Kliknij element** aktywuje pierwszy element ekranu, którego tekst lub opis zawiera podany fragment, niezależnie od wielkości liter. Pierwszeństwo ma element pasujący w całości. SandFly czeka, aż element się pojawi. Czas ustawisz w polu **Czas oczekiwania na element (sekundy)**. Domyślnie są to trzy sekundy.
- **Kliknij w podanym miejscu** stuka w ekran na współrzędnych X i Y, podanych w pikselach od lewego górnego rogu. Wymaga Androida 11 lub nowszego.
- **Dotknij i przytrzymaj element** przytrzymuje środek elementu przez **Czas przytrzymania (sekundy)**, domyślnie jedną sekundę. Potem unosi palec w miejscu albo przesuwa go w górę, w dół, w lewo lub w prawo o odległość podaną w dp. Przydaje się np. do przycisku nagrywania wiadomości głosowej, który działa w trakcie przytrzymania. Wymaga Androida 11 lub nowszego.
- **Przenieś fokus na element** szuka go tak jak **Kliknij element**. Przenosi na niego fokus ułatwień dostępu, więc SandFly go odczytuje.
- **Odczytaj element** szuka go tak jak **Kliknij element** i odczytuje jego nazwę bez przenoszenia fokusu.
- **Wykonaj długie kliknięcie lub przewiń** przytrzymuje albo przewija element do przodu lub do tyłu określoną liczbę razy. Jeśli sam element nie obsługuje czynności, SandFly korzysta z najbliższego elementu, który ją obsługuje, np. suwaka. Przewinięcie bez tekstu elementu przewija największą listę na ekranie.
- **Odczytaj tekst** odczytuje podany tekst.
- **Wpisz tekst** wpisuje tekst w miejscu kursora w polu edycji, na którym jest fokus. Po włączeniu **Zastąp tekst w polu** nowy tekst zastępuje zawartość pola.
- **Otwórz aplikację** uruchamia wybraną aplikację.
- **Więcej kroków** pokazuje kroki działające poza ekranem. Zobacz [](#macros-more-steps).
- **Czekaj** wstrzymuje wykonanie na podaną liczbę sekund, najwyżej 600.
- **Czekaj, aż** czeka na spełnienie warunku. W polu **Czas oczekiwania (sekundy)** domyślnie ustawiono dziesięć sekund. Gdy czas minie, makro się zatrzymuje.
- **Jeśli**, **W przeciwnym razie, jeśli**, **W przeciwnym razie** i **Koniec warunku** wykonują kroki pierwszej gałęzi z pasującym warunkiem. Zobacz [](#macros-if).
- **Powtarzaj**, **Powtarzaj, dopóki**, **Koniec powtarzania** i **Wyjdź z pętli** służą do ponownego wykonywania kroków. Zobacz [](#macros-repeat).
- **Zatrzymaj makro** kończy wykonywanie makra.

Jeśli krok się nie powiedzie, SandFly odczytuje „Zatrzymano makro. Nie udało się wykonać kroku:” i krok, a makro się zatrzymuje. Jeśli nie znaleziono elementu kroku, SandFly odczytuje „Zatrzymano makro. Nie znaleziono elementu:” i tekst elementu. Gdy upłynie czas kroku **Czekaj, aż**, SandFly odczytuje „Zatrzymano makro. Upłynął czas oczekiwania:” i krok. Przy włączonym **Zatrzymuj bez komunikatu, gdy nie znaleziono elementu lub upłynął limit czasu** w tych dwóch przypadkach makro zatrzymuje się bez komunikatu.

#### Znajdź element {#macros-find-items}

Kroki i warunki, które szukają elementu, mają poniższe pola.

- **Tekst elementu** określa szukany tekst.
- **Wyrażenie regularne** interpretuje **Tekst elementu** jako wzorzec, który może pasować w dowolnym miejscu tekstu, niezależnie od wielkości liter. Powtarzana grupa nie może zawierać innego powtórzenia ani operatora `|`. Przykład niedozwolonego wzorca to `(a+)+`. Zobacz [](#speech-regular-expressions).
- **Szukaj w** określa, gdzie szukać. Dostępne są **Dowolny tekst** (domyślnie), **Tekst**, **Opis**, **Podpowiedź**, **Stan**, **Dymek podpowiedzi** oraz **Identyfikator zasobu**. Identyfikator pasuje z nazwą pakietu lub bez niej, np. `send` pasuje do `com.example:id/send`.
- **Typ elementu** jest dostępny poza warunkiem **Fokus w elemencie lub jego zawartości**. Do wyboru są **Dowolny typ** (domyślnie), **Klikalny**, **Klikalny z przytrzymaniem**, **Edytowalny**, **Przewijalny**, **Regulowany**, **Z możliwością zaznaczenia**, **Zaznaczony**, **Wybrany**, **Nagłówek** i **Dostępny**. Jeśli ustawisz **Klikalny**, krok **Kliknij element** wybierze przycisk spośród przycisku i nagłówka z tym samym tekstem. Przy ustawianiu warunku wybór typu pojawia się po wpisaniu tekstu.

Polecenie **Sprawdź element z fokusem** pokazuje wartości poszczególnych pól i typy elementu. Zobacz [](#macros-inspect).

#### Więcej kroków {#macros-more-steps}

- **Odtwórz dźwięk** odtwarza jeden z dźwięków SandFly.
- **Uruchom wibrację** wywołuje wibrację, a **Odtwórz ton** odtwarza ton.
- **Kopiuj tekst** zapisuje podany tekst w schowku.
- **Otwórz link** otwiera adres.
- **Otwórz ekran ustawień Androida** otwiera stronę ustawień Androida, np. Wi-Fi, Bluetooth lub baterii.
- **Udostępnij tekst** otwiera panel udostępniania z podanym tekstem.
- **Ustaw głośność** ustawia procentową głośność wybranego rodzaju dźwięku, np. multimediów, dzwonka lub ułatwień dostępu.
- **Ustaw tryb dzwonka** ustawia tryb zwykły, wibracje lub tryb cichy.
- **Ustawienie urządzenia** zmienia jedną z opcji w szybkich ustawieniach SandFly, takich jak Wi-Fi, latarka, Nie przeszkadzać lub jasność. Dla przełącznika wybierz **Włącz**, **Wyłącz** albo **Włącz lub wyłącz**. Dla suwaka podaj liczbę, wartość procentową (np. 50%) albo +1 lub -1. Przy wyborze z listy podaj opcję albo wybierz następną. Zobacz [](#display).
- **Klawisz multimediów** wykonuje **Odtwórz lub wstrzymaj**, **Odtwórz**, **Wstrzymaj**, **Następny utwór**, **Poprzedni utwór**, **Zatrzymaj**, **Przewiń do tyłu** lub **Przewiń do przodu**.
- **Ustaw minutnik** ustawia odliczanie w sekundach, do 86 400, z opcjonalną etykietą.
- **Ustaw budzik** ustawia godzinę, np. 08:30, z opcjonalną etykietą.
- **Zadzwoń** wybiera numer telefonu.
- **Przygotuj wiadomość SMS** przygotowuje wiadomość do podanego numeru.
- **Otwórz aparat** otwiera aparat do zrobienia zdjęcia lub nagrania filmu.
- **Naciśnij klawisze** wykonuje naciśnięcia takie jak `tab enter`. Wymaga Shizuku. Zobacz [](#updates-shizuku).
- **Pokaż komunikat** wyświetla okno z tekstem i czeka na jego zamknięcie.
- **Ustaw wartość zmiennej** zapisuje podany tekst pod wybraną nazwą.
- **Pobierz tekst z adresu** zapisuje tekst z adresu HTTPS jako wartość.
- **Przetłumacz tekst** tłumaczy podany tekst na język urządzenia i zapisuje go jako wartość. Zobacz [](#translation).
- **Zapytaj AI** wysyła tekst, np. `Streść to: {clipboard}`, do używanej usługi AI i zapisuje odpowiedź jako wartość. Wysyła tylko tekst, bez zrzutu ekranu. Przy SandFly Pro zapytanie wlicza się do miesięcznego limitu. Gdy nie ma usługi AI lub zapytanie się nie powiedzie, makro się zatrzymuje. Zobacz [](#descriptions-ai-services).

Nazwy wartości mogą zawierać litery, cyfry, kropki, łączniki i znaki podkreślenia. Wartości są wspólne dla wszystkich makr i pozostają zapisane między uruchomieniami.

W treści kroków **Odczytaj tekst**, **Wpisz tekst** i wymienionych powyżej możesz użyć zapisanej wartości jako `{name}`. Każde uruchomienie ma też dostęp do gotowych wartości. `{item}` zawiera tekst elementu, na którym jest fokus, `{clipboard}` zawartość schowka, `{time}` godzinę, `{date}` datę, a `{battery}` poziom baterii, a `{audio}` nazwy podłączonych urządzeń audio, np. słuchawek Bluetooth, rozdzielone przecinkami. Wartości takie jak `{device.wifi}` podają stan wybranego ustawienia urządzenia.

Aby dodać wartość do tekstu, wybierz **Wstaw wartość** pod polem tekstowym, a potem wartość. Na początku listy są wartości zapisywane przez Twoje kroki. SandFly wpisuje nazwę wartości w nawiasach klamrowych w miejscu kursora. Tekst może mieć do 10 000 znaków, podobnie jak wartość.

### Warunki {#macros-conditions}

Warunek składa się z jednej lub kilku kontroli. Mają go kroki **Jeśli**, **W przeciwnym razie, jeśli**, **Powtarzaj, dopóki** i **Czekaj, aż** oraz ustawienia **Uruchamiaj tylko wtedy, gdy** i **Pokazuj w czynnościach tylko, gdy**. Wybierz krok lub ustawienie, aby otworzyć ekran warunku.

Na ekranie znajdziesz **Dodaj warunek** i listę **Warunki**. Dla **Czekaj, aż** dostępne jest też pole **Czas oczekiwania (sekundy)**. Warunek z pustą listą jest zawsze spełniony.

Możesz użyć następujących kontroli.

- **Element na ekranie** sprawdza, czy na ekranie jest element o podanym tekście i opcjonalnie wybranym typie. Zobacz [](#macros-find-items).
- **Element z fokusem** sprawdza, czy element, na którym jest fokus ułatwień dostępu, lub któryś z elementów w jego środku ma podany tekst, typ lub obie cechy. Tekst możesz zostawić pusty.
- **Fokus w elemencie lub jego zawartości** sprawdza, czy fokus jest na wskazanym elemencie lub w jego wnętrzu. Możesz np. wskazać odtwarzacz wideo według identyfikatora zasobu.
- **Aplikacja na pierwszym planie** sprawdza, czy wybrana aplikacja jest na pierwszym planie.
- **Klawiatura widoczna** sprawdza, czy widać klawiaturę ekranową.
- **Ekran zablokowany** sprawdza, czy widać ekran blokady.
- **Wartość zmiennej** sprawdza, czy zapisana wartość zawiera tekst z pola **Zawiera**. Jeśli pole zostawisz puste, sprawdza, czy wartość jest ustawiona. Nazwą może być też jedna z wartości dostępnych przy każdym uruchomieniu, bez nawiasów klamrowych, np. `battery`, `audio` lub `device.bluetooth`. Ustawienie urządzenia będące przełącznikiem ma wartość `on` lub `off`, więc `device.bluetooth` oznacza, czy Bluetooth jest włączony, a nie czy podłączono urządzenie. Wartość `audio` jest ustawiona, gdy podłączono urządzenie audio. Po włączeniu **Wyrażenie regularne** wpisany tekst jest wyrażeniem regularnym, które może pasować w dowolnym miejscu wartości, niezależnie od wielkości liter. Zobacz [](#speech-regular-expressions).

Jeśli na liście jest już kontrola, po wybraniu **Dodaj warunek** wybierasz **Połącz spójnikiem „i”** lub **Połącz spójnikiem „lub”**. Wybierz kontrolę na liście, aby zobaczyć poniższe opcje.

- **Edytuj** pozwala zmienić jej ustawienia.
- **Zmień na** odwraca kontrolę. Zmienia np. klawiaturę widoczną na **Klawiatura ukryta**, a zablokowany ekran na **Ekran odblokowany**. W ten sam sposób ustawisz **Brak elementu na ekranie** albo **Aplikacja nie na pierwszym planie**.
- **Połącz spójnikiem „i”** lub **Połącz spójnikiem „lub”** zmienia połączenie dla każdej kontroli poza pierwszą.
- **Przenieś w górę**, **Przenieś w dół**, **Przenieś na początek**, **Przenieś na koniec**, **Przenieś przed…** i **Usuń** pozwalają zmienić kolejność lub usunąć pozycję.

Spójnik „i” ma pierwszeństwo przed „lub”. Wystarczy, że będą spełnione wszystkie kontrole w jednej z grup oddzielonych przez „lub”. Lista może mieć najwyżej 20 kontroli.

#### Jeśli {#macros-if}

Wybierz **Dodaj krok** > **Jeśli** i ustaw warunek. SandFly wstawi **Jeśli** wraz z **Koniec warunku**. Kolejne dodawane kroki trafią między nie. **W przeciwnym razie, jeśli** dodaje osobną gałąź z warunkiem. **W przeciwnym razie** dodaje gałąź wykonywaną, gdy żaden wcześniejszy warunek nie pasuje. Jeśli dodasz jeden z tych kroków tuż po **Koniec warunku**, SandFly wstawi go przed krokiem kończącym.

#### Powtarzanie {#macros-repeat}

- **Powtarzaj** wykonuje kroki do **Koniec powtarzania** określoną liczbę razy, od 1 do 1000.
- **Powtarzaj, dopóki** wykonuje kroki do **Koniec powtarzania**, póki warunek jest spełniony. Przy jednym uruchomieniu makra może to zrobić do 1000 razy. Po 1000 powtórzeniach SandFly odczytuje „Zatrzymano makro. Osiągnięto limit 1000 powtórzeń:” i krok, a makro się zatrzymuje. Jeśli w **Powtarzaj, dopóki** nie powiedzie się krok z elementem, a warunek nie jest już spełniony, pętla się kończy i makro przechodzi do kroku po **Koniec powtarzania**.
- **Wyjdź z pętli** przechodzi do pierwszego kroku za **Koniec powtarzania** bieżącej pętli.

Po wstawieniu pętli przez **Dodaj krok** SandFly dodaje od razu **Koniec powtarzania**. Następne dodawane kroki trafią do wnętrza pętli.

Aby przewijać listę do znalezienia elementu, a potem go otworzyć, wykonaj te kroki.

1. Dodaj **Powtarzaj, dopóki**. Wybierz **Element na ekranie**, podaj tekst elementu i użyj **Zmień na**, aby ustawić **Brak elementu na ekranie**.
2. Dodaj **Wykonaj długie kliknięcie lub przewiń** z działaniem **Przewiń do przodu**. Zostaw tekst elementu pusty.
3. Za krokiem **Koniec powtarzania** dodaj **Kliknij element** z tekstem szukanego elementu.

### Nagraj makro {#macros-record}

SandFly może zapisać czynności wykonywane przez Ciebie w aplikacjach jako kroki makra.

Aby nagrać nowe makro:

1. Otwórz ekran, na którym makro ma się zaczynać.
2. Użyj polecenia **Nagraj makro** z grupy **Makra**. Najpierw przypisz je do gestu lub dodaj do menu SandFly. Zobacz [](#commands-assign) i [](#commands-edit-menu).
3. SandFly utworzy makro o nazwie „Makro nagrane” z datą i godziną oraz pokaże powiadomienie **Nagrywanie kroków makra**.
4. Wykonaj czynności, które chcesz nagrać.
5. Aby zakończyć, użyj ponownie **Nagraj makro**, użyj **Zatrzymaj makro** albo otwórz powiadomienie. SandFly otworzy ekran makra i pokaże nagrane kroki.
6. Wybierz **Zapisz**, aby dodać kroki, **Nagraj ponownie**, aby zacząć od nowa, albo **Anuluj**, aby usunąć makro.

Jeśli chcesz nagrać kroki do istniejącego makra, wybierz **Nagraj kroki** na jego ekranie. SandFly wróci do aplikacji otwartej przed ustawieniami albo otworzy aplikację przypisaną do makra, a następnie zacznie nagrywać. Kroki trafią do tego samego miejsca co przy użyciu **Dodaj krok**.

SandFly nagrywa naciśnięcia i przytrzymania elementów dotykiem lub za pomocą SandFly, przewijanie, wpisywany tekst i otwieranie aplikacji z ekranu głównego. Zapisuje też polecenia **Wstecz**, **Ekran główny**, **Przegląd SandFly**, **Powiadomienia**, **Szybkie ustawienia**, **Wszystkie aplikacje**, **Zaznacz wszystko**, **Kopiuj**, **Wytnij** i **Wklej**. Jeśli użyjesz powiadomień, szybkich ustawień, przeglądu lub listy wszystkich aplikacji tylko po to, żeby zakończyć nagrywanie, polecenie zostanie pominięte. SandFly pomija też tekst wpisywany w polach haseł i czynności na własnych ekranach.

Przy tworzeniu kroków SandFly uwzględnia przebieg nagrania.

- Seria przewinięć listy zakończona naciśnięciem elementu zamienia się w **Powtarzaj, dopóki**. Pętla przewija listę do chwili pojawienia się elementu. Po niej następuje naciśnięcie.
- Czynność lub sekwencja powtórzona kilka razy staje się krokiem **Powtarzaj**. Jeśli po ostatnim powtórzeniu zniknął pierwszy naciskany element, SandFly wstawia **Powtarzaj, dopóki** i sprawdza, czy ten element jeszcze jest na ekranie.
- Naciśnięcie zmieniające stan przełącznika lub pola wyboru wykonuje się, gdy ma ono stan przeciwny do ustawionego w nagraniu.
- Naciśnięcie na ekranie głównym, które otworzyło aplikację, staje się krokiem **Otwórz aplikację**.
- Jeśli pierwsza czynność odbyła się w aplikacji widocznej na początku, makro ją najpierw otworzy, gdy nie jest już na pierwszym planie.

Nagrane kroki szukają pełnego tekstu elementów za pomocą wyrażeń regularnych. Po nagraniu możesz je edytować, aby szukały tylko fragmentu tekstu.

### Uruchom makro {#macros-run}

- Użyj przypisanego gestu, skrótu klawiszowego, strzałki lub komórki brajlowskiej. Zobacz [](#commands-assign).
- Wybierz makro w menu. Dodasz je z grupy **Makra** do menu SandFly, własnego menu lub własnego sterowania czytaniem. Zobacz [](#commands).
- Wybierz makro w menu **Czynności** lub w pozycji **Czynności** sterowania czytaniem, jeśli włączono **Pokazuj w czynnościach**.
- Użyj skrótu na ekranie głównym dodanego przez **Dodaj do ekranu głównego**.
- Użyj polecenia głosowego. Powiedz nazwę makra albo „uruchom makro” i jego nazwę. Możesz też przypisać własny zwrot. Zobacz [](#voice-commands).
- Podłącz lub odłącz urządzenie audio przy włączonym **Uruchamiaj po podłączeniu urządzenia audio** lub **Uruchamiaj po odłączeniu urządzenia audio**. Zobacz [](#macros-audio-devices).
- Wybierz **Uruchom teraz** na ekranie makra.

W grupie **Makra** na listach poleceń, np. przy dodawaniu gestu, skrótu klawiszowego lub klawiszy monitora brajlowskiego, makra są pogrupowane według folderów i aplikacji w tej kolejności:

- Każdy folder makr dla wszystkich aplikacji, o nazwie **Folder makr** i nazwie folderu.
- **Wszystkie aplikacje**: makra dla wszystkich aplikacji, które nie są w folderze.
- Dla każdej aplikacji: każdy jej folder, o nazwie **Folder makr**, nazwie folderu i nazwie aplikacji, a potem aplikacja z makrami, które nie są w folderze.
- **Makra**: polecenia folderów, **Zatrzymaj makro** i **Nagraj makro**.

Uruchomienie kolejnego makra zatrzymuje wykonywane makro. Polecenie **Zatrzymaj makro** zatrzymuje wykonywane makro. Usunięcie makra usuwa jego przypisania do gestów, klawiszy i menu.

### Uruchamiaj makro po podłączeniu urządzenia audio {#macros-audio-devices}

Aby uruchomić makro po podłączeniu słuchawek, np. makro z krokiem **Odczytaj tekst**, który odczytuje `{battery}`, i krokiem uruchamiającym polecenie **Odczytaj powiadomienia**:

1. Otwórz makro.
2. Wybierz **Uruchamiaj po podłączeniu urządzenia audio**.
3. Wybierz **Dowolne urządzenie**, **Urządzenie Bluetooth**, **Słuchawki przewodowe** lub nazwę urządzenia.

Makro uruchamia się około 1,5 sekundy po podłączeniu urządzenia, przy włączonym lub wyłączonym ekranie, także przy zablokowanym telefonie. Urządzenie, które w tym czasie się odłączy i ponownie podłączy, nie uruchamia makra. Makro nie uruchamia się dla urządzeń podłączonych w chwili uruchomienia SandFly, gdy SandFly jest wstrzymany ani gdy działa inne makro. Nadal obowiązują **Uruchamiaj tylko wtedy, gdy** i **Aplikacja**. Gdy jedno urządzenie uruchamia kilka makr, są one wykonywane po kolei.

Uruchomienie w ten sposób ma te wartości: `{audio.device}`, nazwa urządzenia; `{audio.type}`, `bluetooth` lub `wired`; oraz `{audio.connected}`, `on` po podłączeniu i `off` po odłączeniu.

### Sprawdzaj elementy na potrzeby makr {#macros-inspect}

Polecenie **Sprawdź element z fokusem** z grupy **Ustawienia programisty** otwiera okno **Szczegóły elementu**. W oknie znajdziesz poniższe sekcje.

- **Teksty** pokazują tekst, opis, podpowiedź i stan elementu pod tymi samymi nazwami co pole **Szukaj w**.
- **Typy elementu** podają pasujące typy, np. **Klikalny** lub **Nagłówek**.
- **Elementy wewnątrz** pokazują teksty elementów zawartych w bieżącym elemencie.
- **Szczegóły dla skryptów** pokazują identyfikator zasobu, rolę, klasę i inne dane używane przez skrypty.
- **Właściwości** pokazują stany, np. zaznaczony, możliwy do zaznaczenia fokusem lub hasło; czynności z etykietami nadanymi przez aplikację; wiersz i kolumnę na liście lub w tabeli; granice na ekranie; typ i tytuł okna; liczbę elementów bezpośrednio wewnątrz; oraz głębokość, czyli liczbę elementów, w których znajduje się element.
- **Aplikacja** pokazuje aplikację, aktywność i okno.

Aktywuj wiersz, aby skopiować jego wartość. **Kopiuj wszystko** kopiuje wszystkie dane w postaci tekstu. W kompilacjach ze skryptami **Dodaj regułę dla tego elementu** otwiera w kreatorze regułę dla tego elementu. Zobacz [](#scripts).

**Kopiuj szczegóły elementu** kopiuje te same dane bez otwierania okna i odczytuje „Skopiowano szczegóły elementu”. **Kopiuj drzewo ekranu** kopiuje wszystkie elementy jako tekst, po jednym w wierszu. Każdy wiersz zawiera klasę, identyfikator, rolę, stany i teksty przydatne przy pisaniu skryptów.

Polecenia **Sprawdź element z fokusem**, **Kopiuj szczegóły elementu** i **Kopiuj drzewo ekranu** możesz dodać do menu SandFly. Domyślnie nie są tam dostępne. Aby sprawdzić element, przenieś na niego fokus, otwórz menu SandFly i wybierz **Sprawdź element z fokusem**. Okno pokaże element, na którym był fokus przed otwarciem menu.
