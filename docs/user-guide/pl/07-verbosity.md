## Szczegółowość {#verbosity}

Na ekranie **Szczegółowość** w ustawieniach SandFly możesz wybrać, co SandFly czyta o elementach, tekście, symbolach, tabelach i zmianach na ekranie. Tutaj ustawisz też, kiedy ograniczać odczyt w aplikacjach z własną mową. Ustawienia są podzielone na **Elementy**, **Tekst i symbole**, **Tabele**, **Komunikaty** i **Aplikacje z własną mową**.

Ustawienia wymowy, w tym odczyt fonetyczny i słownik mowy, znajdziesz na ekranie **Mowa**. Zobacz [](#speech). Echo klawiatury ustawisz na ekranie **Pisanie**. Zobacz [](#typing).

Ten ekran otwiera polecenie **Szczegółowość**. Możesz je też dodać do menu SandFly. Zobacz [](#commands).

### Elementy {#verbosity-items}

W grupie **Elementy** wybierzesz, jakie informacje SandFly podaje o każdym elemencie.

- **Odczytuj wskazówki użytkowania** odczytuje po opisie elementu podpowiedź obsługi, np. „Kliknij dwukrotnie, aby aktywować”. Domyślnie opcja jest włączona.
- **Odczytuj typ elementu** podaje jego typ, np. „Przycisk” lub „Pole wyboru”. Domyślnie opcja jest włączona.
- **Odczytywanie typu elementu bez pauzy** odczytuje nazwę i typ ze spacją między nimi, bez dodatkowej pauzy. Domyślnie opcja jest wyłączona.
- **Odczytywane typy elementów** to typy, które podaje **Odczytuj typ elementu**, np. **Przycisk**, **Link**, **Nagłówek** i **Karta**. Typ elementu z niezaznaczonym typem nie jest odczytywany, ale nazwa, stan i wskazówka użytkowania są. **Inne typy** obejmuje typy, które aplikacje nadają elementom, a których nie ma na liście. Domyślnie zaznaczone są wszystkie typy. Dostępne, gdy włączono **Odczytuj typ elementu**.
- **Dostępne czynności** dotyczy elementu z czynnościami aplikacji, np. z odpowiedzią na wiadomość. Możesz wybrać **Odtwórz dźwięk przy fokusie** (domyślnie), **Odtwórz dźwięk po odczytaniu**, **Odczytuj** lub **Wyłączone**. **Odczytuj** odczytuje „Dostępne czynności” po elemencie, bez dźwięku. Przy **Odtwórz dźwięk przy fokusie** lub **Odtwórz dźwięk po odczytaniu** SandFly odczytuje „Dostępne czynności” także wtedy, gdy dźwięk nie jest odtwarzany: przy wyłączonym **Sygnał dźwiękowy**, przy dźwięku wyłączonym w **Poszczególne dźwięki i wibracje** lub gdy motyw dźwiękowy nie ma dla niego pliku. Działa niezależnie od ustawienia **Odczytuj wskazówki użytkowania**. Jeśli wskazówki są włączone, podają tylko gest otwierający czynności, np. stuknięcie dwoma palcami. Zobacz [](#sound-actions-available).
- **Odczytuj położenie kursora** podaje położenie kursora, gdy pole tekstowe otrzymuje fokus wprowadzania lub zostaje aktywowane: „Kursor na początku”, „Kursor na końcu” lub „Kursor przed” następnym słowem lub znakiem. W polu hasła SandFly podaje zamiast tego numer znaku, np. „Kursor przy znaku 3 z 8”. Domyślnie opcja jest wyłączona.
- **Odczytywanie informacji o listach** podaje pozycję na liście i szczegóły listy. Domyślnie opcja jest włączona.
- **Odczytywanie informacji o siatkach i tabelach** podaje wiersze i kolumny w siatkach, tabelach i widokach stron ułożonych w wierszach i kolumnach, np. w folderze na ekranie głównym. Domyślnie opcja jest włączona. Tylko wtedy działają ustawienia z grupy **Tabele**. Zobacz [](#verbosity-tables).
- **Kolejność odczytywania informacji o elemencie** ustawia kolejność odczytywania nazwy, opisu, typu i stanu elementu. Zobacz [](#verbosity-item-order).
- **Odczytuj identyfikatory elementów** podaje identyfikatory przycisków bez etykiet. Domyślnie opcja jest wyłączona.
- **Odczytuj tylko cyfrę na klawiszach klawiatury numerycznej** odczytuje klawisze klawiatury numerycznej aplikacji Telefon Samsunga i Google, także w trakcie połączeń, jako samą cyfrę, np. „2” dla klawisza z etykietą „2 ABC”. Domyślnie opcja jest wyłączona.

#### Zmień kolejność odczytywania informacji o elemencie {#verbosity-item-order}

Ekran **Szczegółowość** > **Kolejność odczytywania informacji o elemencie** pokazuje **Stan**, **Nazwa**, **Opis** i **Typ** w kolejności odczytu. Domyślny porządek to **Stan, nazwa, opis, typ**.

Kolejność możesz zmienić na dwa sposoby.

- Naciśnij i przytrzymaj pozycję, po czym przeciągnij ją w górę lub w dół. Przy włączonym SandFly stuknij dwa razy, przytrzymaj i przeciągnij.
- Użyj czynności **Przenieś w górę**, **Przenieś w dół**, **Przenieś na początek**, **Przenieś na koniec** lub **Przenieś przed…**. **Przenieś przed…** wyświetla pozostałe szczegóły i przenosi szczegół tuż przed wybrany.

SandFly podaje pozycję podczas podnoszenia, przesuwania i odkładania szczegółu.

Ta kolejność dotyczy także wierszy z polem wyboru lub przełącznikiem bez własnego tekstu. SandFly odczytuje taki wiersz jako jeden element z tekstem wiersza w roli nazwy. Ustawienie obejmuje też przyciski i karty, których etykieta jest osobnym elementem w środku.

**Opis** to tekst takiego wiersza, przycisku lub karty po pierwszym tekście, np. podsumowanie pod tytułem wiersza ustawień. Pierwszy tekst jest nazwą. Na przykład przy kolejności **Nazwa, stan, opis, typ** przełącznik w ustawieniach jest odczytywany jako tytuł, stan, podsumowanie i „przełącznik”. Inne elementy oraz elementy na stronach internetowych są odczytywane z opisem jako częścią nazwy.

### Tekst i symbole {#verbosity-text}

W grupie **Tekst i symbole** ustawisz czytanie tekstu, interpunkcji, wielkich liter i emoji.

- **Odczytuj znaki interpunkcyjne i symbole** ma cztery poziomy. **Wszystkie** czyta każdy znak przestankowy i symbol. **Większość** czyta większość symboli, np. & i @, a zwykłą interpunkcję, taką jak przecinki i apostrofy, zostawia syntezatorowi. **Niektóre** to opcja domyślna. Syntezator decyduje wtedy, jak czytać interpunkcję i symbole. **Brak** pomija te znaki w mowie, z wyjątkiem znaku czytanego osobno, np. przy nawigacji znak po znaku. Apostrofy i łączniki wewnątrz słów, separatory wewnątrz liczb i znaki przestankowe na końcu słów pozostają do odczytu przez syntezator. **Więcej informacji** na liście otwiera stronę o poziomach interpunkcji.
- Opcja **Odczytuj symbole zmieniające znaczenie** pojawia się przy poziomie **Brak**. Pozostawia syntezatorowi plus lub minus bezpośrednio przed liczbą, znaki stopnia, procentu, promila i walut, a także + − × ÷ = < > między liczbami. Domyślnie opcja jest wyłączona.
- **Czytaj LaTeX jako wzory matematyczne** odczytuje LaTeX w tekście jako wzory, np. `$x^2$` jako „x do kwadratu”. Domyślnie opcja jest włączona. Zobacz [](#reading-math).
- W opcji **Wielkie litery** wybierz **Nic nie rób**, **Powiedz „wielkie”** (domyślnie), **Zmień wysokość głosu** lub **Odtwórz dźwięk**. Jeśli wybierzesz coś innego niż **Powiedz „wielkie”**, pojedynczą wielką literę SandFly przekaże syntezatorowi jako małą. **Przeliteruj ostatnią wypowiedź** zmienia wysokość głosu lub odtwarza dźwięk przy każdej literowanej wielkiej literze, a przy pozostałych literach nie.
- **Emoji**, **Podawaj liczbę powtórzonych emoji** i **Po nazwach emoji** są opisane w [](#verbosity-emoji).
- **Podawaj liczbę powtórzonych symboli** określa, ile razy symbol musi się powtórzyć, żeby SandFly podał liczbę zamiast każdego symbolu: **Wyłączone**, **2 lub więcej**, **3 lub więcej**, **4 lub więcej** (domyślnie) lub **5 lub więcej**.
- **Informuj o formatowaniu tekstu** i **Opcje formatowania tekstu** są opisane w [](#verbosity-text-formatting).

Poziom interpunkcji zmienisz pozycją **Odczytuj znaki interpunkcyjne i symbole** w sterowaniu czytaniem lub skrótem **Przełącz poziom interpunkcji**. Jeśli chcesz zastępować symbole wybranymi słowami, użyj **Mowa** > **Słownik symboli**. Zobacz [](#speech-symbol-dictionary).

#### Emoji {#verbosity-emoji}

Niektóre syntezatory odczytują emoji niewyraźnie, nadają im własne nazwy lub je pomijają. Wybierz **Szczegółowość** > **Emoji**, aby ustawić sposób odczytu.

- **Odczytywane przez syntezator mowy** to opcja domyślna. SandFly przekazuje emoji do syntezatora w oryginalnej postaci.
- **Odczytywane przez SandFly** zastępuje każde emoji jego nazwą z Unicode CLDR w języku, w którym jest odczytywany tekst: w języku oznaczonym przez aplikację, wykrytym przez SandFly lub wybranym w SandFly, jeśli syntezator ma głos dla tego języka, a w przeciwnym razie w języku syntezatora. Odcień skóry, rodzina, flaga i klawisz są odczytywane jako jedno emoji z jedną nazwą. Emoji bez nazwy SandFly przekazuje syntezatorowi. Gdy nazwy brakuje tylko w danym języku, używa angielskiej.
- **Nie odczytuj** pomija emoji w tekście. Jeśli tekst składa się wyłącznie z emoji, np. przycisk reakcji, SandFly odczytuje nazwę.

Od opcji **Emoji** zależą jeszcze dwa ustawienia.

- **Podawaj liczbę powtórzonych emoji** działa przy **Odczytywane przez SandFly**. Powtarzające się obok siebie emoji czyta raz z podaniem liczby, np. „3 uśmiechnięte buźki”. Do wyboru są **Wyłączone** (domyślnie) oraz progi od **2 lub więcej** do **6 lub więcej**.
- **Po nazwach emoji** określa, co następuje po każdym emoji. Niedostępne przy **Nie odczytuj**.
  - **Nic** to opcja domyślna.
  - **Wypowiadaj „emoji”** odczytuje „emoji” po każdym emoji, np. „uśmiechnięta buźka emoji”.
  - **Odtwórz dźwięk** odtwarza dźwięk **Emoji** po każdym emoji albo raz po kilku emoji stojących obok siebie. Emoji są wtedy wypowiadane jako osobne wypowiedzi, oddzielnie od otaczającego tekstu. Motyw dźwiękowy może zastąpić ten dźwięk, a w **Poszczególne dźwięki i wibracje** możesz go wyłączyć. Zobacz [](#sound-events).

Przy **Odczytywane przez SandFly** nawigacja po znakach podaje nazwę całego emoji raz, a nawigacja po słowach zatrzymuje się na emoji. Przy **Nie odczytuj** nawigacja po słowach je pomija. Kopiowanie lub literowanie ostatniej wypowiedzi daje same emoji w oryginalnej postaci.

Ustawienie możesz zmieniać poleceniem **Emoji** i pozycją **Emoji** w sterowaniu czytaniem. Głos i szybkość odczytu emoji ustawisz na ekranie **Mowa**. Zobacz [](#speech-emoji).

#### Formatowanie tekstu {#verbosity-text-formatting}

Opcja **Szczegółowość** > **Informuj o formatowaniu tekstu** oznajmia podczas czytania zmiany formatowania, np. początek pogrubienia lub kursywy. Domyślnie jest wyłączona.

Po włączeniu **Informuj o formatowaniu tekstu** pojawia się **Szczegółowość** > **Opcje formatowania tekstu** z poniższymi ustawieniami.

- W opcji **Styl powiadomienia** wybierz **Mowa i dźwięk** (domyślnie), **Tylko mowa** lub **Tylko dźwięk**. Przy mowie usłyszysz np. „początek pogrubienia, tytuł, koniec pogrubienia”.
- W sekcji **Powiadomienia o formatowaniu tekstu** wybierz zgłaszane zmiany. Domyślnie włączone są **Pogrubienie**, **Kursywa**, **Podkreślenie**, **Przekreślenie**, **Nazwa koloru tekstu**, **Rozmiar tekstu** i **Rodzina czcionek**. **Wartość szesnastkowa koloru tekstu** jest domyślnie wyłączona.

Odczyt formatowania możesz włączać i wyłączać także poleceniem **Informuj o formatowaniu tekstu** lub pozycją o tej nazwie w sterowaniu czytaniem. W grupie **Czytanie** polecenie **Opisz formatowanie tekstu** podaje formatowanie tekstu, na którym jest fokus.

### Tabele {#verbosity-tables}

Ustawienia z grupy **Tabele** działają po włączeniu **Odczytywanie informacji o siatkach i tabelach**.

- **Odczytuj numery wierszy i kolumn** podaje numery przy komórkach tabeli. Domyślnie opcja jest włączona. Wyłącz ją, jeśli chcesz słyszeć same nazwane nagłówki.
- W opcji **Odczytuj nagłówki kolumn** wybierz **Po zawartości komórki** (domyślnie), aby najpierw słyszeć treść, a potem nagłówki lub numery wiersza i kolumny. **Przed zawartością komórki** podaje je wcześniej i na komórce nagłówkowej odczytuje „Nagłówek kolumny” lub „Nagłówek wiersza”. Dotyczy to także siatek. Na przykład w siatce zdjęć usłyszysz najpierw numer wiersza i kolumny. **Nie odczytuj** pomija nagłówki kolumn. Numery kolumn nadal są czytane, jeśli włączono **Odczytuj numery wierszy i kolumn**.

### Komunikaty {#verbosity-announcements}

W grupie **Komunikaty** wybierzesz, co SandFly mówi, gdy na urządzeniu coś się zmienia.

- W opcji **Nazwy okien** wartość **Zawsze** podaje nazwę przy otwarciu okna i po przeniesieniu fokusu z innego okna, przed odczytaniem pierwszego elementu. Domyślne **Zawsze, do rozpoczęcia odczytu pierwszego elementu** działa tak samo, ale odczyt pierwszego elementu nowego okna przerywa nazwę. **Tylko wtedy, gdy okno się otworzy** nie podaje nazwy po przeniesieniu fokusu do okna. **Nigdy** pomija nazwy.
- **Nazwy okien tylko przy zmianie aplikacji** pomija nazwę okna, jeśli okno należy do tej samej aplikacji co ostatnio odczytana nazwa okna, np. przy przechodzeniu między ekranami jednej aplikacji.
- **Zawsze odczytuj liczbę elementów z listy** podaje widoczne pozycje po każdym przewinięciu. Domyślnie opcja jest wyłączona. Wtedy SandFly nie podaje pozycji listy podczas przewijania.
- **Odczytywanie nowych elementów list** to listy, których nowe elementy SandFly odczytuje w chwili dodania. Zobacz [](#reading-new-list-items).
- W opcji **Informuj o pełnym naładowaniu** wartość **Odtwórz dźwięk** raz odtwarza dźwięk **Pełne naładowanie**, a **Odczytuj** raz mówi „Bateria w pełni naładowana”, gdy bateria jest pełna, a ładowarka jest podłączona. Domyślnie wybrane jest **Wyłączone**.
- W opcji **Informuj o rozpoczęciu lub zakończeniu ładowania** po podłączeniu lub odłączeniu ładowarki wartość **Odtwórz dźwięk** odtwarza dźwięk **Rozpoczęcie ładowania** lub **Zakończenie ładowania**, a **Odczytuj** (domyślnie) odczytuje „Rozpoczęcie ładowania” lub „Zakończenie ładowania” i poziom baterii. W trakcie połączenia nic nie jest odtwarzane ani odczytywane.
- **Poziom baterii** odczytuje stan baterii podczas ładowania i poza nim: przy każdym osiągnięciu wielokrotności 5% lub 10%, co 15 minut, 30 minut lub godzinę albo, przy **Przy wybranych poziomach**, przy każdym osiągnięciu poziomu wybranego w **Ogłaszane poziomy baterii**. Przy wyłączonym ekranie nic nie jest odczytywane: poziom osiągnięty lub odstęp czasu zakończony przy wyłączonym ekranie jest odczytywany po włączeniu ekranu. Domyślnie opcja jest wyłączona.
- **Ogłaszane poziomy baterii** jest widoczne, gdy **Poziom baterii** ma wartość **Przy wybranych poziomach**. To poziomy od 5% do 95% co 5%, przy których SandFly odczytuje poziom baterii, zarówno przy rozładowywaniu, jak i podczas ładowania. Domyślnie żaden nie jest wybrany.
- W opcji **Głos ogłaszania poziomu baterii** wybierz **Głos powiadomień**, **Głos SandFly** (domyślnie) lub jeden z profili głosowych. Zobacz [](#notifications-voice).
- **Ogłaszaj, kto dzwoni** określa, jak często SandFly podaje dzwoniącego, gdy dzwoni telefon lub połączenie aplikacji, np. WhatsApp. **Jeden raz** (domyślnie) podaje go po nadejściu powiadomienia o połączeniu. **Dwa razy**, **Trzy razy**, **Cztery razy** i **Pięć razy** podają go tyle razy łącznie, wliczając powiadomienie o połączeniu. **Powtarzaj podczas dzwonienia** powtarza go, dopóki połączenie dzwoni. Powtórzenia następują co 5 sekund, po zakończeniu bieżącej mowy, i kończą się po odebraniu, odrzuceniu lub zakończeniu połączenia. Przy połączeniach aplikacji powtórzenia wymagają dostępu SandFly do powiadomień. Zobacz [](#notifications-access). **Wyłączone** pozostawia powiadomienie o połączeniu nieodczytane, a polecenie **Odczytaj, kto dzwoni** podaje dzwoniącego na żądanie. Zobacz [](#commands-calls).
- **Głos przy ogłaszaniu rozmówcy** to głos, który podaje dzwoniącego: **Głos SandFly** (domyślnie) lub profil głosowy. Dotyczy komunikatu po nadejściu powiadomienia o połączeniu, powtórzeń podczas dzwonienia i polecenia **Odczytaj, kto dzwoni**. Obowiązują wyłączona lub wyciszona mowa, filtr mowy, słownik i historia mowy. Przy **Głos SandFly**, gdy profil czyta powiadomienie, oraz gdy jest to profil, którym mówi SandFly, **Odczytaj, kto dzwoni** jest odczytywane głosem ustawionym w **Mowa** > **Głos komunikatów poleceń i edycji tekstu**, a komunikat i powtórzenia głosem SandFly. **Kanał audio rozmówcy** obowiązuje dla każdego głosu. Zobacz [](#speech-voice-profiles) i [](#speech-command-feedback).
- **Kanał audio rozmówcy** to głośność, z jaką podawany jest dzwoniący, głosem SandFly i profilem głosowym: **Taki jak kanał audio SandFly** (domyślnie) albo głośność ułatwień dostępu, multimediów lub dzwonka. Przy głośności dzwonka dzwoniący jest podawany tak głośno jak dzwonek, nawet przy cichej mowie. Android może go wyciszyć, gdy telefon jest w trybie cichym lub wibracji. Ustawienie obowiązuje też wtedy, gdy dzwoniącego podaje głos SandFly zamiast profilu, np. gdy profil czyta powiadomienie lub nie uruchamia się na czas. W trakcie rozmowy, także przy **Odczytaj, kto dzwoni** i przy powiadomieniu o połączeniu, które nadejdzie w trakcie rozmowy, dzwoniący jest podawany na kanale **Kanał audio SandFly**.
- **Odczytuj czas trwania połączenia** podaje długość połączenia po jego zakończeniu, liczoną od odebrania lub wybrania numeru. Połączenia nieodebrane są pomijane. Domyślnie opcja jest wyłączona.
- W opcji **Informowanie o pokazaniu lub ukryciu klawiatury** wartość **Odtwórz dźwięk** odtwarza dźwięki **Wyświetlenie klawiatury** i **Ukrycie klawiatury**, a **Odczytuj** (domyślnie) odczytuje „Pokazuję okno” z nazwą klawiatury lub „klawiatura ukryta”.
- Przy włączonym **Pokazanie klawiatury przerywa mowę** komunikat „Pokazuję okno” z nazwą klawiatury przerywa bieżącą mowę, np. opis właśnie aktywowanego pola tekstowego, zamiast następować po niej. „klawiatura ukryta” działa bez zmian. Dostępne, gdy **Informowanie o pokazaniu lub ukryciu klawiatury** ma wartość **Odczytuj** lub **Odtwórz dźwięk i odczytuj**. Domyślnie opcja jest wyłączona.
- W opcji **Informuj o przeciąganiu i upuszczaniu**, gdy aplikacja rozpoczyna, upuszcza lub anuluje przeciąganie, wartość **Odtwórz dźwięk** odtwarza dźwięk **Rozpoczęcie przeciągania**, **Upuszczenie przeciąganego elementu** lub **Anulowanie przeciągania**, a **Odczytuj** (domyślnie) odczytuje „Rozpoczęto przeciąganie”, „Upuszczono przeciągany element” lub „Anulowano przeciąganie”. Zgłaszają to tylko aplikacje, które używają przeciągania i upuszczania Androida, w Androidzie 12L i nowszych.
- **Informuj o włączeniu lub wyłączeniu trybu przeglądania** dotyczy włączania i wyłączania trybu przeglądania przez **Inteligentny tryb przeglądania**, przez **Włącz lub wyłącz tryb przeglądania** oraz wtedy, gdy Escape kończy edycję pola tekstowego lub obsługę kontrolki w treści internetowej. **Odtwórz dźwięk** odtwarza dźwięki **Tryb przeglądania włączony** i **Tryb przeglądania wyłączony**, a **Odczytuj** (domyślnie) odczytuje „Tryb przeglądania włączony” i „Tryb przeglądania wyłączony”. Zobacz [](#keyboards-browse-mode).
- **Włączanie i wyłączanie ekranu** określa komunikaty przy wygaszaniu, wybudzaniu i odblokowaniu. Zobacz [](#verbosity-screen-on-off).
- W opcji **Format godziny** wybierz **Użyj formatu godziny urządzenia** (domyślnie), **12-godzinny** lub **24-godzinny**.
- **Odczytuj godzinę z sekundami** jest domyślnie wyłączone.
- **Odczytuj sekundy także po włączeniu ekranu** pozwala podać sekundy przy wybudzeniu urządzenia, gdy włączono **Odczytuj godzinę z sekundami**. Domyślnie opcja jest włączona.
- **Odczytywanie stanu urządzenia** ustala zawartość polecenia **Odczytaj stan urządzenia**. Zobacz [](#verbosity-status-readout).

**Informuj o pełnym naładowaniu**, **Informuj o rozpoczęciu lub zakończeniu ładowania**, **Informowanie o pokazaniu lub ukryciu klawiatury**, **Informuj o przeciąganiu i upuszczaniu** i **Informuj o włączeniu lub wyłączeniu trybu przeglądania** mają też wartość **Odtwórz dźwięk i odczytuj**, która odtwarza dźwięk i odczytuje komunikat. Przy **Odtwórz dźwięk** komunikat jest też odczytywany, gdy jego dźwięk nie jest odtwarzany: przy wyłączonym **Sygnał dźwiękowy**, przy dźwięku wyłączonym w **Poszczególne dźwięki i wibracje** lub gdy motyw dźwiękowy nie ma dla niego pliku.

W sekcji **Powiedz bieżącą datę i godzinę** znajdują się ustawienia polecenia o tej nazwie:

- **Tekst przed odczytem godziny** i **Tekst po odczycie godziny** to tekst, który SandFly odczytuje przed godziną i datą oraz po nich, np. „Jest”. Domyślnie puste.
- **Dźwięk** to dźwięk odtwarzany z godziną i datą: **Bez dźwięku** (domyślnie) lub jeden z dźwięków z listy **Dźwięk i wibracje** > **Poszczególne dźwięki i wibracje**. Wybranie dźwięku odtwarza go. Obowiązują motyw dźwiękowy i przełącznik tego dźwięku na tamtej liście.

#### Włączanie i wyłączanie ekranu {#verbosity-screen-on-off}

W menu **Szczegółowość** > **Włączanie i wyłączanie ekranu** są trzy grupy. To **Przy wyłączaniu ekranu**, **Przy włączaniu ekranu** i **Przy odblokowywaniu telefonu**. W składanym telefonie wybudzenie zewnętrznego ekranu liczy się jako włączenie ekranu. Jeśli od razu otworzysz telefon, komunikat nie będzie powtórzony. Grupy mają te same ustawienia poza pierwszymi trzema i **Widżety aplikacji**.

- **Ekran wyłączony** jest dostępny tylko w grupie **Przy wyłączaniu ekranu**. **Odtwórz dźwięk** odtwarza dźwięk **Ekran wyłączony**, a **Odczytuj** (domyślnie) odczytuje „Ekran wyłączony”.
- **Tryb dzwonka** jest dostępny tylko w grupie **Przy wyłączaniu ekranu**. Podaje, czy włączono wibracje lub tryb cichy. Domyślnie opcja jest włączona.
- **Urządzenie odblokowane** jest dostępne tylko w grupie **Przy odblokowywaniu telefonu**. **Odtwórz dźwięk** odtwarza dźwięk **Odblokowanie**, który zapewnia tylko temat dźwiękowy, a **Odczytuj** (domyślnie) odczytuje „Urządzenie zostało odblokowane”.
- **Godzina** jest domyślnie włączona przy włączaniu ekranu i wyłączona w dwóch pozostałych grupach.
- **Liczba powiadomień** jest domyślnie włączona przy włączaniu ekranu i wyłączona w dwóch pozostałych grupach.
- W ustawieniu **Bateria** wybierz **Wyłączone** (domyślnie), **Zawsze** albo **Tylko podczas ładowania**.
- **Niski poziom baterii** podaje poziom po spadku poniżej wybranego progu. Dostępne są **Wyłączone** (domyślnie), **Poniżej 10%**, **Poniżej 15%**, **Poniżej 20%**, **Poniżej 30%** i **Poniżej 50%**.
- **Ukrycie ekranu** podaje informację tylko przy ukrytym ekranie. Domyślnie opcja jest wyłączona. Zobacz [](#display).
- **Wi-Fi** podaje nazwę sieci i siłę sygnału. Domyślnie opcja jest wyłączona.
- **Sieć komórkowa** podaje operatora, rodzaj sieci i siłę sygnału. Domyślnie opcja jest wyłączona.
- **Dzwonek i tryb Nie przeszkadzać** odczytuje informację tylko wtedy, gdy dzwonek jest wyciszony lub działa tryb Nie przeszkadzać. Domyślnie opcja jest wyłączona.
- **Tryb samolotowy** odczytuje informację tylko przy włączonym trybie samolotowym. Domyślnie opcja jest wyłączona.
- **Widżety aplikacji** jest dostępne tylko w grupie **Przy włączaniu ekranu**, po pozostałych pozycjach, także na ekranie blokady. Odczytuje widżety wybrane w **Szczegółowość** > **Odczytywanie stanu urządzenia** > **Widżety w odczytywaniu stanu urządzenia**, każdy z nazwą, z tekstem, który aplikacja przekazała mu ostatnio; SandFly nie może wymusić aktualizacji. Gdy widżet ma listę wczytywaną przez aplikację, widżety są odczytywane po reszcie komunikatu, w ciągu 2,5 sekundy. Domyślnie opcja jest wyłączona. Zobacz [](#reading-app-widgets).

**Ekran wyłączony** i **Urządzenie odblokowane** mają też wartość **Odtwórz dźwięk i odczytuj**, która odtwarza dźwięk i odczytuje „Ekran wyłączony” lub „Urządzenie zostało odblokowane”. Przy **Odtwórz dźwięk** dla **Ekran wyłączony** lub **Urządzenie odblokowane** SandFly odczytuje „Ekran wyłączony” lub „Urządzenie zostało odblokowane” także wtedy, gdy dźwięk nie jest odtwarzany: przy wyłączonym **Sygnał dźwiękowy**, przy dźwięku wyłączonym w **Poszczególne dźwięki i wibracje** lub gdy motyw dźwiękowy nie ma dla niego pliku.

Powyżej grup znajdziesz **Odczytuj komunikaty ekranu podczas odtwarzania multimediów**. Pozwala odczytywać komunikat o wyłączeniu ekranu i odblokowaniu w trakcie odtwarzania. Domyślnie opcja jest wyłączona. Komunikat o włączeniu ekranu słychać podczas odtwarzania bez względu na to ustawienie.

#### Odczytywanie stanu urządzenia {#verbosity-status-readout}

Ekran **Szczegółowość** > **Odczytywanie stanu urządzenia** pokazuje informacje podawane przez polecenie **Odczytaj stan urządzenia** w kolejności odczytu. To **Godzina**, **Dzień tygodnia**, **Data**, **Numer tygodnia**, **Bateria**, **Wi-Fi**, **Sieć komórkowa**, **Sieć danych**, **Dzwonek i tryb Nie przeszkadzać**, **Tryb samolotowy**, **Ukrycie ekranu** i **Widżety aplikacji**. **Dzień tygodnia**, **Data**, **Numer tygodnia**, **Sieć danych** i **Widżety aplikacji** są domyślnie wyłączone, pozostałe włączone. **Numer tygodnia** jest liczony według zasad języka i regionu urządzenia, np. tygodnie ISO w większości krajów Europy. **Sieć danych** podaje sieć, przez którą Android przesyła dane, np. „Dane przez sieć komórkową”, gdy jest też połączenie Wi-Fi. Przy połączeniu VPN podaje sieć, przez którą działa VPN. Zwykły stan, np. to, że dzwonek jest włączony, jest pomijany.

**Widżety aplikacji** odczytuje widżety dodane w **Widżety aplikacji** w ustawieniach SandFly, każdy z nazwą, np. „Autobus: 12:05”. Gdy ta pozycja jest włączona albo włączone są **Widżety aplikacji** w **Włączanie i wyłączanie ekranu** > **Przy włączaniu ekranu**, pozycja **Widżety w odczytywaniu stanu urządzenia** tuż pod nią określa, które widżety odczytują oba miejsca. Dopóki tego nie zmienisz, wybrane są wszystkie. **Odczytaj stan urządzenia** czeka na widżety, do 2,5 sekundy w przypadku widżetów z listami wczytywanymi przez aplikację. Zobacz [](#reading-app-widgets).

- Wybierz pozycję, żeby ją włączyć lub wyłączyć.
- Użyj czynności **Przenieś w górę**, **Przenieś w dół**, **Przenieś na początek**, **Przenieś na koniec** lub **Przenieś przed…**, żeby zmienić kolejność. **Przenieś przed…** wyświetla pozostałe pozycje i przenosi pozycję tuż przed wybraną.

Ekran **Odczytywanie stanu urządzenia** jest niedostępny na telewizorach.

### Aplikacje z własną mową {#verbosity-own-speech}

Niektóre aplikacje i klawiatury mają własną mowę. Na przykład asystent czyta odpowiedź w trakcie przenoszenia fokusu ułatwień dostępu na kolejne fragmenty, a klawiatura może sama czytać klawisze. W grupie **Aplikacje z własną mową** możesz ograniczyć mowę SandFly, żeby nie słyszeć tej samej treści dwa razy. Nadal działa przenoszenie fokusu oraz odtwarzanie dźwięków i wibracji. SandFly zawsze czyta swoje ekrany.

- W opcji **Odczytuj elementy tylko po przeniesieniu fokusu przez użytkownika** wybierz **Wyłączone** (domyślnie), **We wszystkich aplikacjach** lub **W wybranych aplikacjach**. Gdy opcja działa, SandFly czyta elementy, na które przenosisz fokus dotykiem, gestem, klawiszami, monitorem brajlowskim, poleceniem lub makrem. Pomija fokus przeniesiony przez aplikację lub skrypt, komunikaty, zmiany obszarów dynamicznych, nazwy okien i komunikaty o zmianie okna. Dotyczy to też fokusu przeniesionego przez SandFly po zmianie okna, przewinięciu lub w ślad za fokusem wprowadzania.
- **Wybrane aplikacje** to lista dostępna po ustawieniu wartości **W wybranych aplikacjach**. Wybierz **Dodaj aplikację**, żeby dodać pozycję, lub wybierz już dodaną aplikację, żeby ją usunąć.
- **Odczytuj elementy tylko po przeniesieniu fokusu przez użytkownika podczas odtwarzania dźwięku asystenta lub rozmowy** stosuje tę zasadę we wszystkich aplikacjach w trakcie odtwarzania dźwięku asystenta lub rozmowy przez inną aplikację oraz gdy wyświetlane jest okno asystenta, np. Gemini nad aplikacją lub nad ekranem blokady. Ekran domyślnej aplikacji asystenta, np. Gemini w aplikacji Google, liczy się jako okno asystenta nad ekranem blokady, a po odblokowaniu tylko wtedy, gdy jest aktywnym oknem i jakaś aplikacja nagrywa dźwięk. Pomijane są wtedy także komunikaty po włączeniu ekranu i odblokowaniu, a mowa zatrzymuje się po otwarciu okna asystenta. Fokus przenoszony przez Ciebie nadal jest odczytywany. Domyślnie opcja jest wyłączona.
- Jeśli wyświetlana klawiatura jest na liście **Klawiatury z własną mową**, SandFly pomija jej klawisze, wpisywany i usuwany tekst oraz ruch kursora w polu edycji. Gesty i polecenia działają dalej. Nadal słyszysz tekst podczas nawigacji za pomocą sterowania czytaniem. Aby dodać klawiaturę, wybierz **Dodaj klawiaturę**.

SandFly pomija komunikaty, zmiany obszarów dynamicznych, zmiany okien, toasty i powiadomienia usługi `com.oplus.viewtalk` na telefonach realme i OPPO. To usługa ułatwień dostępu, która przekazuje opisy obrazów, np. „Obraz może zawierać…”.

Pozycja **Odczytuj elementy tylko po przeniesieniu fokusu przez użytkownika** w sterowaniu czytaniem zmienia pierwsze ustawienie z tej grupy. Polecenie o tej samej nazwie wyłącza je. Przy ponownym włączeniu wybiera **W wybranych aplikacjach**, jeśli lista zawiera aplikacje, albo **We wszystkich aplikacjach**, jeśli jest pusta. Pozycja nie należy do domyślnego sterowania czytaniem. Zobacz [](#commands).
