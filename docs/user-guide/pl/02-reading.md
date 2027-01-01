## Czytanie ekranu i nawigacja {#reading}

SandFly odczytuje element, na którym jest fokus. Możesz przenosić fokus dotykiem, przesunięciami palca, klawiaturą lub monitorem brajlowskim. Gdy fokus przejdzie na inny element, usłyszysz jego treść. W tym rozdziale znajdziesz sposoby poruszania się po ekranie, czytania fragmentami i bez przerw oraz przewijania. Na końcu opisano opcje z ekranu **Nawigacja**.

Gesty w tym rozdziale dotyczą domyślnego układu **Gesty SandFly**. Jeśli w **Gesty** > **Układ gestów** wybierzesz **Gesty VoiceOver**, niektóre gesty będą inne. Pełną listę domyślnych przypisań znajdziesz w [](#appendix-gestures). Sposób zmiany przypisań opisano w [](#gestures).

### Fokus SandFly {#reading-focus}

Fokus wskazuje, który element SandFly odczyta lub aktywuje. Na ekranie widać wokół niego ramkę. Jej wygląd możesz zmienić w [ustawieniach wyświetlania](#display).

Android osobno wskazuje element, do którego trafia tekst z klawiatury. Pole tekstowe lub element na stronie internetowej może przyjmować tekst także wtedy, gdy fokus SandFly jest gdzie indziej.

Elementem może być przycisk, wiersz tekstu, pozycja listy, obraz lub dowolna inna część ekranu. Podział zależy od aplikacji. Zazwyczaj SandFly czyta całą treść zagnieżdżoną w danym elemencie jako jedną pozycję. Żeby przechodzić osobno po fragmentach tekstu, ustaw **Nawigacja** > **Ustawiaj osobny fokus na tekstach wewnątrz elementów** na wartość inną niż **Wyłączone**. Przyciski bez etykiet wewnątrz elementu SandFly pomija, chyba że włączysz **Nawigacja** > **Ustawiaj fokus na przyciskach bez etykiet wewnątrz elementów**. Zobacz [](#reading-navigation-settings).

Element wyższy niż ekran, który zawiera nagłówki i nie ma własnego tekstu, stanu ani czynności, na przykład długa odpowiedź w ChatGPT, jest czytany jak dokument: jego nagłówki i akapity dostają fokus w kolejności, w jakiej występują w elemencie. Aktywowanie akapitu aktywuje cały element.

### Czytaj dotykiem {#reading-explore}

Przyłóż palec do ekranu i przesuń go. SandFly przenosi fokus na element pod palcem i go odczytuje. Gdy trafisz na puste miejsce, usłyszysz dźwięk.

Po dotknięciu ekranu SandFly chwilę czeka, żeby odróżnić dotyk od początku gestu. Domyślnie trwa to 0,1 sekundy. Czas ustawisz w **Dotyk** > **Opóźnienie fokusu**. Zobacz [](#touch).

- Między ikonami na ekranie głównym SandFly nie czyta numeru strony, na przykład „Ekran główny 1 z 2”. Do tego komunikatu możesz dojść przesunięciem palca w lewo lub w prawo.
- Pływające okno, na przykład film odtwarzany nad ekranem głównym, jest jednym elementem. SandFly odczytuje nazwę aplikacji i informację, że to obraz w obrazie. Przyciski okna znajdziesz w czynnościach elementu. Możesz również dotknąć każdego z nich osobno.

### Przechodź między elementami {#reading-move}

- Przesuń palcem w prawo, żeby przejść do następnego elementu.
- Przesuń palcem w lewo, żeby wrócić do poprzedniego.

Kolejność odczytu ustala aplikacja. Zwykle SandFly przechodzi od lewego górnego rogu w stronę prawego dolnego. Jeśli następny element listy jest poza ekranem, SandFly przewinie listę. Zobacz [](#reading-scroll).

Do paska stanu i paska nawigacji możesz dojść dotykiem lub wybierając **Okna** w sterowaniu czytaniem. Z aplikacji nie przejdziesz do tych pasków zwykłym przesunięciem palca. Gest w prawo lub w lewo nie przeniesie Cię też z aplikacji na klawiaturę ekranową. Zobacz [](#typing).

Po przesunięciu za ostatni element domyślnie usłyszysz dźwięk końca, a fokus zostanie na tym elemencie. Powtórz gest, żeby przejść na początek. Zobacz [](#reading-wrap).

Do krańców ekranu prowadzą dwa polecenia.

- **Przejdź do pierwszego elementu na ekranie**
- **Przejdź do ostatniego elementu na ekranie**

Domyślnie nie mają gestów. Możesz [przypisać gest lub skrót klawiszowy](#commands).

#### Przechodzenie między końcem a początkiem {#reading-wrap}

Przełącznik **Nawigacja** > **Zawijanie** jest domyślnie włączony. Pozwala przejść od ostatniego elementu do pierwszego i od pierwszego do ostatniego. Element jest wtedy odczytywany z dźwiękiem **Zawijanie**. Zobacz [](#sound-navigation-sounds).

- Przy domyślnie włączonej opcji **Zatrzymuj na skrajnym elemencie przed zawinięciem** pierwsza próba przejścia za koniec lub przed początek zatrzyma fokus i odtworzy dźwięk. Dopiero następny gest przejdzie na drugi koniec. To ustawienie działa, gdy włączone jest **Zawijanie**.
- Gdy wyłączysz **Zawijanie**, przy każdej próbie przekroczenia końca lub początku usłyszysz ponownie dany element i dźwięk końca. Dotyczy to również przechodzenia po nagłówkach, linkach i elementach sterujących w aplikacji. Sama strona internetowa może nadal zawijać nawigację.

Możesz dodać **Zawijanie** na ekranie **Sterowanie czytaniem**, żeby przełączać je gestem w górę lub w dół. Zobacz [sterowanie czytaniem](#reading-controls).

Osobna opcja **Nawigacja** > **Zawijanie wartości opcji sterowania czytaniem** dotyczy list wartości, na przykład w **Syntezator mowy**, **Urządzenie odtwarzające**, **Czynności**, **Adresy i numery** i **Tryb dźwięku**. Po wyłączeniu SandFly ponownie odczyta skrajną wartość i odegra dźwięk przy próbie przejścia dalej. Dopóki nie zmienisz tego ustawienia osobno, obowiązuje wartość z opcji **Zawijanie**.

### Aktywuj element {#reading-activate}

- Stuknij dwa razy w dowolnym miejscu. Polecenie **Aktywuj** zadziała na elemencie, na którym jest fokus.
- Aby wykonać długie naciśnięcie, stuknij dwa razy i po drugim stuknięciu przytrzymaj palec. To polecenie **Naciśnij i przytrzymaj**.

Dwukrotne stuknięcie z przytrzymaniem przytrzymuje dotyk na elemencie tak długo, jak palec pozostaje na ekranie. **Naciśnij i przytrzymaj** uruchomione innym gestem, klawiszem lub z menu wykonuje zamiast tego długie kliknięcie elementu. Wyjątkiem jest element aplikacji ekranu głównego: na nim SandFly przytrzymuje dotyk przez czas długiego naciśnięcia, żeby szybkie czynności aplikacji pozostały otwarte.

Jeśli wybierzesz czynność w opcji [**Czynności**](#reading-controls), dwukrotne stuknięcie wykona tę czynność.

Gdy włączysz **Pisanie** > **Dwukrotne kliknięcie przenosi kursor na początek lub koniec**, dwukrotne stuknięcie pola tekstowego, w którym piszesz, przenosi kursor na początek lub koniec tekstu. Zobacz [](#typing-double-tap-cursor).

We wszystkich tych przypadkach **Aktywuj** robi to samo co dwukrotne stuknięcie, niezależnie od tego, czy uruchamia je gest, skrót klawiszowy, polecenie głosowe, monitor brajlowski czy skrypt.

Polecenie **Aktywuj dotknięciem** stuka w środek elementu. Przydaje się, gdy element reaguje tylko na dotknięcie ekranu. Domyślnie polecenie nie ma gestu. Wymaga Androida 11 lub nowszego. Na starszych urządzeniach aktywacja działa jak zwykle.

Aktywację jednym stuknięciem lub uniesieniem palca opisano w [rozdziale o dotyku](#touch).

### Sterowanie czytaniem {#reading-controls}

Opcja sterowania czytaniem określa, co zrobi przesunięcie jednym palcem w dół lub w górę. Wybierz na przykład **Słowa**, żeby przechodzić po słowach, **Nagłówki**, żeby przeskakiwać po sekcjach, albo **Szybkość mowy**, żeby zmieniać tempo.

- Aby wybrać następną opcję, przesuń palec w dół i z powrotem w górę. Możesz też przesunąć trzy palce w prawo lub w dół albo obrócić dwa palce zgodnie z ruchem wskazówek zegara.
- Aby wrócić do poprzedniej opcji, przesuń palec w górę i z powrotem w dół. Możesz też przesunąć trzy palce w lewo lub w górę albo obrócić dwa palce w przeciwną stronę.
- Jeśli chcesz przechodzić prosto do pierwszej opcji na używanej liście, przypisz gest lub skrót do **Pierwszy element sterowania czytaniem**. Domyślnie polecenie nie ma przypisania.
- Żeby użyć wybranej opcji, przesuń palec w dół, jeśli chcesz iść dalej, lub w górę, jeśli chcesz się cofnąć. Polecenia noszą nazwy **Przenieś element sterowania czytaniem w dół lub do przodu** i **Przenieś element sterowania czytaniem w górę lub do tyłu**.
- W profilu gestów **Sterowanie czytaniem** przesunięcia w dół i w górę wybierają następną i poprzednią opcję sterowania czytaniem, a przesunięcia w prawo i w lewo przechodzą według niej. Zobacz [](#gestures-profiles).
- W opcjach, które zmieniają wartość, takich jak **Dostosuj suwak**, **Dostosuj wartość** i **Szybkość mowy**, kierunek przesunięcia określa zmianę, niezależnie od tego, które z dwóch poleceń uruchamia gest: przesunięcie w górę lub w prawo zwiększa wartość, a w dół lub w lewo ją zmniejsza. Dotyczy to prostych przesunięć od jednego do czterech palców. W języku zapisywanym od prawej do lewej przesunięcie w lewo zwiększa wartość, a w prawo ją zmniejsza, chyba że opcja **Gesty** > **Odbijaj gesty w językach pisanych od prawej do lewej** jest wyłączona. Przy innych gestach, skrótach klawiszowych i poleceniach monitora brajlowskiego **Przenieś element sterowania czytaniem w górę lub do tyłu** zwiększa wartość, a **Przenieś element sterowania czytaniem w dół lub do przodu** ją zmniejsza.
- Opcja **Przewijanie** również działa według kierunku prostego przesunięcia: przesunięcie w górę lub w prawo przewija do przodu, a w dół lub w lewo wstecz. W języku zapisywanym od prawej do lewej przesunięcie w lewo przewija do przodu, a w prawo wstecz, chyba że opcja **Odbijaj gesty w językach pisanych od prawej do lewej** jest wyłączona. Przy innych gestach, skrótach klawiszowych i poleceniach monitora brajlowskiego **Przenieś element sterowania czytaniem w górę lub do tyłu** przewija do przodu, a **Przenieś element sterowania czytaniem w dół lub do przodu** wstecz.

Po zmianie SandFly odczytuje nazwę wybranej opcji. Gesty w lewo i w prawo nadal przechodzą po zwykłych elementach. W tabeli możesz im nadać inne znaczenie przez **Wiersze i kolumny**.

Opcje takie jak **Czynności** i **Wiersze i kolumny** pojawiają się tylko wtedy, gdy pasują do danego elementu. Domyślnie SandFly sam je wybiera po przeniesieniu fokusu. Dotyczy to między innymi **Czynności**, **Dostosuj suwak**, **Dostosuj wartość** i **Korekta**. Po opuszczeniu elementu SandFly wróci do poprzedniej opcji. Aby samemu decydować o zmianie, wyłącz **Sterowanie czytaniem** > **Automatycznie zmieniaj opcję sterowania czytaniem**. W tabelach automatyczna zmiana na **Wiersze i kolumny** wymaga także **Nawigacja** > **W tabelach przełączaj na nawigację po tabeli**.

Na ekranie **Sterowanie czytaniem** wybierasz opcje i ich kolejność. Możesz tam przygotować osobne listy, dodać własne opcje i ustawić litery rozpoznawane przez polecenie **Napisz literę opcji sterowania czytaniem**. Możesz na przykład napisać na ekranie H, żeby wybrać **Nagłówki**. Szczegóły znajdziesz w [rozdziale o poleceniach](#commands).

Domyślnie na liście są **Znaki**, **Słowa**, **Wiersze**, **Akapity**, **Nagłówki**, **Linki**, **Kontrolki** oraz **Wyszukiwanie zawartości ekranu**. W tabeli pojawiają się też **Wiersze i kolumny**. Pozostałe pozycje możesz dodać w ustawieniach.

#### Czytaj tekst fragmentami {#reading-text}

Wybierz, jak duży fragment SandFly ma czytać po przesunięciu w górę lub w dół. Po dojściu do początku lub końca tekstu SandFly przejdzie do sąsiedniego elementu.

- **Znaki** pozwalają czytać po znaku.
- **Słowa** pozwalają czytać po słowie.
- **Wiersze** pozwalają czytać po wierszu.
- **Zdania** kończą się na znaku kończącym zdanie, w tym na znakach 。！？, albo na końcu wiersza. SandFly może przeczytać zdanie ze strony internetowej w kilku częściach, na przykład gdy w środku jest osobny link. Pozycję **Zdania** trzeba dodać do listy. Jest niedostępna w trybie zaznaczania. Polecenia **Następne zdanie** i **Poprzednie zdanie** z kategorii **Nawigacja według tekstu** przechodzą po zdaniach bez tej opcji.
- **Akapity** pozwalają czytać po akapicie.

Jeśli edytujesz pole tekstowe, te opcje przenoszą kursor, a przesunięcia pozostają w obrębie pola. Zobacz [edycję tekstu](#typing). Gesty profilu gestów, takiego jak **Nawigacja według tekstu**, również pozostają w tekście elementu z fokusem. Zobacz [](#gestures-profiles).

SandFly przechodzi też po tekście, który aplikacja rysuje sama i po którym nie pozwala przechodzić czytnikom ekranu, na przykład po wiadomościach w Telegramie. W takim tekście wiersz kończy się na podziale wiersza.

#### Przechodź po wybranym rodzaju elementów {#reading-kinds}

Przesuń palec w dół, żeby przejść do następnego elementu danego rodzaju, lub w górę, żeby wrócić do poprzedniego.

- **Domyślna nawigacja** przechodzi po kolei przez wszystkie elementy. Działa jak przesuwanie w prawo i w lewo. Początkowo nie ma tej opcji na liście.
- **Nagłówki**, **Linki** i **Kontrolki** służą do przechodzenia odpowiednio po nagłówkach, linkach oraz elementach takich jak przyciski i pola tekstowe. Działają w aplikacjach i na stronach internetowych. Przy opcji **Linki** przesunięcie w dół z elementu, który zawiera linki, przechodzi najpierw do jego pierwszego linku, a dopiero potem do kolejnych elementów.
- **Okna** prowadzą do innych okien, na przykład panelu głośności lub paska nawigacji. Tę opcję możesz dodać ręcznie.
- **Kontenery** pozwalają przejść do sąsiedniej grupy, na przykład listy, siatki, obszaru przewijania, paska narzędzi, kart, wyszukiwania, nawigacji lub panelu. Pasek wyszukiwania w pasku narzędzi liczy się razem z nim. Ruch wstecz prowadzi na początek poprzedniego kontenera, z wyjątkiem stron internetowych. Opcję trzeba dodać do listy.
- **Nawigacja pionowa** szuka elementu [poniżej lub powyżej](#reading-vertical).
- **Znaczniki miejsc** prowadzą do elementów oznaczonych przez Ciebie na ekranie. Zobacz [](#reading-place-markers). Domyślnie tej opcji nie ma na liście.
- **Wyszukiwanie zawartości ekranu** pozwala przejść po wynikach [ostatniego wyszukiwania](#reading-search).
- W opcji **Przewijanie** przesunięcie w górę lub w prawo przewija listę do przodu, a w dół lub w lewo wstecz. Jeśli lista nie reaguje na polecenie przewijania, SandFly wysyła do niej przesunięcie. Domyślnie tej opcji nie ma na liście.

Na ekranie **Sterowanie czytaniem** w kategoriach **Nawigacja po elementach** i **Poziomy nagłówków** znajdziesz między innymi **Punkty orientacyjne**, **Przyciski**, **Pola edycji**, **Listy** i **Tabele**. Te opcje działają na [stronach internetowych](#web) i w aplikacjach.

Gdy włączysz **Sterowanie czytaniem** > **Linki i kontrolki tylko w treściach internetowych**, poza treścią WWW z listy znikną **Linki** i **Kontrolki**. Gesty i skróty prowadzące do następnego lub poprzedniego linku albo elementu sterującego nadal działają w aplikacjach. Opcja jest domyślnie wyłączona.

#### Przejdź po tekście lub elementach bez zmiany sterowania czytaniem {#reading-navigation-commands}

Wybierając polecenie dla [gestu](#gestures) lub skrótu, otwórz **Nawigacja według tekstu** albo **Nawigacja według elementu**. Możesz przechodzić do następnego lub poprzedniego znaku, słowa, wiersza, akapitu albo rodzaju elementu.

Do wyboru są między innymi nagłówki, także określonego poziomu, linki, linki odwiedzone i nieodwiedzone, elementy sterujące, punkty orientacyjne, przyciski, pola wyboru, przyciski opcji, pola edycji, pola kombi, elementy przyjmujące fokus, grafiki, listy, pozycje listy i tabele. Użycie polecenia zostawia wybraną opcję sterowania czytaniem.

### Suwaki {#reading-sliders}

**Dostosuj suwak** przesuwa suwak o jeden krok przesunięciem palca, skrótem klawiszowym, poleceniem monitora brajlowskiego albo przyciskami głośności, gdy włączona jest opcja **Reguluj suwaki przyciskami głośności**. Na ekranie **Nawigacja** w sekcji **Suwaki** znajdziesz te ustawienia:

- **Krok suwaka**: **Tak, jak ustawia aplikacja** (domyślnie; standardowy suwak Androida przesuwa się o 5% zakresu), **1%** lub **Najmniejszy krok zakresu**: 1 na suwaku liczb całkowitych, 1% na pozostałych suwakach. **1%** i **Najmniejszy krok zakresu** działają na suwakach, których wartość SandFly może ustawić; pozostałe suwaki używają kroku aplikacji.
- **Pomijaj kroki, które nie zmieniają wartości**: po kroku, po którym odczytywana wartość się nie zmienia, SandFly wykonuje kolejne kroki w tym samym kierunku, aż wartość się zmieni, suwak dojdzie do końca zakresu albo minie 200 kroków. Dotknięcie lub zmiana fokusu przerywa ten ruch. Opcja jest domyślnie wyłączona.

**Wpisz wartość** w czynnościach suwaka, którego wartość SandFly może ustawić, otwiera pole na wartość z przedziału od najniższej do najwyższej pokazanej wartości. Na suwaku odczytywanym jako procent, na przykład suwaku głośności odczytywanym jako 30%, pole pokazuje ten procent i przyjmuje wartość od 0 do 100, na przykład 30 lub 12,5.

### Czytanie ciągłe {#reading-continuous}

SandFly może odczytywać kolejne elementy i w razie potrzeby przewijać listę. Wybierz polecenie z kategorii **Czytanie**.

- **Czytaj od góry** zaczyna od pierwszego elementu na ekranie.
- **Czytaj od bieżącego elementu** zaczyna od elementu, na którym jest fokus. Domyślnie znajdziesz to polecenie w menu SandFly.
- **Czytaj od bieżącego elementu według opcji czytania** zaczyna od elementu, na którym jest fokus. Potem czyta elementy wybranego rodzaju, na przykład wszystkie nagłówki albo wszystkie linki. Jeśli wybrana opcja sterowania czytaniem nie ogranicza nawigacji do jednego rodzaju elementów, SandFly odczyta je wszystkie.

Menu SandFly otworzysz stuknięciem trzema palcami. Polecenia czytania ciągłego domyślnie nie mają własnych gestów. Możesz [przypisać je do gestu lub skrótu](#commands).

Podczas odczytu możesz zmienić pozycję lub głośność.

- Przesuń palcem w prawo lub w lewo, żeby przejść do następnego lub poprzedniego elementu. Czytanie będzie kontynuowane od tego miejsca.
- Naciśnij klawisze głośności, żeby zmienić głośność mowy.
- Dotknij ekranu lub wykonaj inny gest, żeby zatrzymać odczyt.

Przy pierwszym uruchomieniu pojawi się komunikat **Jak działa czytanie ciągłe**. Wybierz **Zawsze pokazuj ten komunikat**, żeby widzieć go przy każdym uruchomieniu odczytu.

Ekran pozostaje włączony przez cały odczyt. Zobacz [](#speech-stop).

### Przewijanie {#reading-scroll}

Przy przechodzeniu w lewo lub w prawo SandFly przewija listę, jeśli następnego elementu nie widać. Możesz również przewijać samodzielnie.

- Przesuń palcem w prawo, a potem w lewo, żeby wykonać **Przewiń do przodu**.
- Przesuń palcem w lewo, a potem w prawo, żeby wykonać **Przewiń wstecz**. Na początku listy SandFly pociągnie ją w dół. W większości aplikacji odświeży to zawartość. Pociąganie wymaga Androida 13 lub nowszego.
- Przeciągnij dwoma palcami, tak jak jednym palcem przy wyłączonym SandFly, żeby aplikacja przewinęła zawartość bezpośrednio.

W domyślnym układzie gestów przesunięcie dwoma palcami trafia do aplikacji i przewija jej zawartość. Jeśli włączysz **Gesty** > **Obsługuj przesunięcia dwoma palcami w SandFly**, tak jak w układzie **Gesty VoiceOver**, przesunięcia będą uruchamiać polecenia. Domyślnie są to **Przewiń w górę**, **Przewiń w dół**, **Przewiń w lewo** i **Przewiń w prawo**. Przesuwają zawartość w kierunku gestu. Suwaki oraz selektory liczb, dat i godzin zmieniają tylko wtedy, gdy mają fokus. Jeśli nic na ekranie nie daje się przewinąć w bok, **Przewiń w lewo** i **Przewiń w prawo** wykonują poziomy gest jednym palcem na przełączniku stron, w którym znajduje się fokus, na przykład na kartach folderów w Solid Explorer. Te cztery polecenia wymagają Androida 11 lub nowszego. Na zegarku są niedostępne.

W widoku PDF, który nie udostępnia czynności przewijania, na przykład w przeglądarce PDF Dysku Google i innych aplikacjach korzystających z biblioteki przeglądarki PDF Androida, **Przewiń do przodu**, **Przewiń wstecz**, **Przewiń w górę**, **Przewiń w dół**, **Przewiń w lewo** i **Przewiń w prawo** wykonują zamiast tego przesunięcie jednym palcem nad widokiem PDF: w górę dla **Przewiń do przodu** i **Przewiń w górę**, w dół dla **Przewiń wstecz** i **Przewiń w dół** oraz w lewo lub w prawo dla **Przewiń w lewo** i **Przewiń w prawo**. Przesunięcie obejmuje większą część widoku, więc dokument przesuwa się o większą część ekranu. Wymaga to Androida 13 lub nowszego.

Gdy lista przewijana w górę i w dół nie reaguje na **Przewiń do przodu** lub **Przewiń wstecz**, SandFly wykonuje nad nią przesunięcie w górę lub w dół, tak jak opcja **Przewijanie**. Nie dzieje się tak na ekranie głównym ani na ekranie blokady. Wymaga to Androida 13 lub nowszego.

Na telefonie, jeśli przewijanie dwoma palcami przesunie element z fokusem poza ekran, SandFly może przenieść fokus na widoczny element tej samej listy. Gdy uruchomisz **Przewiń do przodu** lub **Przewiń wstecz** z pozycji listy, fokus przesuwa się razem z listą.

Gdy nic na ekranie nie daje się przewinąć w danym kierunku, na przykład na końcu listy, **Przewiń do przodu**, **Przewiń wstecz** i te cztery polecenia odtwarzają dźwięk **Zakończenie działania lub osiągnięcie końca**. Na początku listy **Przewiń wstecz** i **Przewiń w dół** zamiast tego pociągają listę w dół, bez dźwięku. Z monitora brajlowskiego **Przewiń do przodu** i **Przewiń wstecz** odtwarzają zamiast tego dźwięk **Polecenie brajlowskie nie powiodło się**.

W kategorii **Przewijanie** znajdziesz też polecenia bez domyślnych gestów.

- **Przewiń na początek** i **Przewiń na koniec** przewijają listę, na której jest fokus, po jednej stronie aż do jej początku lub końca. Potem ustawiają fokus na pierwszym lub ostatnim elemencie. Dotknij ekranu, wykonaj gest lub naciśnij klawisz, żeby zatrzymać przewijanie. Polecenia są niedostępne na zegarkach.
- **Odśwież** przewija listę do góry i pociąga ją w dół. Polecenie wymaga Androida 13 lub nowszego.
- **Powiększ** i **Pomniejsz** rozsuwają lub zsuwają dwa palce na elemencie z fokusem, a bez fokusu na środku ekranu, tak jak na mapach, zdjęciach i niektórych ekranach głównych. Palce poruszają się wzdłuż dłuższego boku elementu, w odległości co najmniej 3 cm od siebie i w granicach ekranu. Polecenia wymagają Androida 11 lub nowszego.

Przy przewijaniu dwoma palcami usłyszysz dźwięk i poczujesz lekką wibrację przy każdej mijanej pozycji. Dźwięk jest coraz wyższy w miarę zbliżania się do końca listy. Samoczynne przewijanie do następnego elementu jest ciche. Zobacz [](#sound).

#### Przewijanie podczas przechodzenia między elementami {#reading-scroll-swipes}

Otwórz **Nawigacja**. Poniższe opcje dotyczą momentu, w którym następnego elementu jeszcze nie widać.

- **Przewijaj do następnego elementu z wyprzedzeniem** zaczyna przewijać, gdy SandFly czyta ostatni widoczny element listy. Fokus jest wciąż na tym elemencie, a przewijanie nie wydaje dźwięku. Po ruchu wstecz SandFly przewija w drugą stronę. Wyprzedzenie działa domyślnie. SandFly pomija je w polach tekstowych, w treści WWW i podczas czytania ciągłego. Zatrzymuje je po dotknięciu, naciśnięciu klawisza lub zmianie okna.
- **Odczytuj następny element podczas przewijania** przenosi fokus i zaczyna odczyt od razu, gdy kolejny element pojawi się na ekranie, choć lista jeszcze się przesuwa. Na krawędzi widoku przewijania Androida SandFly może przejść dalej, gdy tylko potwierdzi, że przewijanie doszło do końca. Opcja jest domyślnie włączona. Wyłącz ją, żeby SandFly poczekał, aż lista zwolni.
- **Odczytuj elementy, zanim przewinięcie pokaże je na ekranie** pozwala przeczytać cały element od razu, nawet jeśli widać tylko jego część. Opcja jest domyślnie wyłączona. W niektórych aplikacjach odczyt może objąć też tekst pozostawiony przez aplikację tuż poza krawędzią elementu.

### Listy i tabele {#reading-lists-tables}

Po wejściu na listę lub jej opuszczeniu SandFly może odczytać informacje takie jak pozycja elementu. Zakres ustawisz w **Szczegółowość**. Sprawdź **Odczytywanie informacji o listach**, **Odczytywanie informacji o siatkach i tabelach** i **Zawsze odczytuj liczbę elementów z listy**. Więcej znajdziesz w [rozdziale o szczegółowości](#verbosity).

Opcja **Pozycje na liście** oraz odpowiednie gesty i skróty przechodzą po całych pozycjach listy. Pomijają przyciski wewnątrz pozycji, na przykład przycisk udostępniania wpisu. Gdy następnej pozycji jeszcze nie widać, SandFly przewinie listę. Po ostatniej pozycji przejdzie na następną listę. Jeśli fokus jest poza listą, szuka następnej pozycji listy na ekranie.

#### Poruszaj się po tabeli {#reading-tables}

W tabeli wybierz **Wiersze i kolumny**, aby przechodzić między komórkami.

- Przesuń w dół lub w górę, aby zmienić wiersz.
- Przesuń w prawo lub w lewo, aby zmienić kolumnę.

W tym trybie przesunięcia w bok zmieniają kolumnę także wtedy, gdy profil, aplikacja lub skrypt przypisuje im inne polecenie. Po wyjściu z tabeli SandFly wróci do poprzedniej opcji sterowania czytaniem.

Opcje **Wiersz** i **Kolumna** służą do ruchu tylko w jednym z tych kierunków. Użyj przesunięć w górę i w dół. Obie opcje trzeba dodać do listy. W kategorii poleceń **Tabele** możesz też wybrać **Następny wiersz**, **Poprzedni wiersz**, **Następna kolumna** lub **Poprzednia kolumna** i przypisać gesty.

Jeśli włączysz **Nawigacja** > **W tabelach przełączaj na nawigację po tabeli**, SandFly automatycznie wybierze **Wiersze i kolumny** po wejściu do tabeli. Ustawienie jest domyślnie wyłączone.

Opcje obsługi tabel widać tylko w tabeli. SandFly traktuje też siatkę komórek Arkuszy Google jak tabelę, więc opcje i polecenia tabel przechodzą między komórkami. W czynnościach komórki znajdziesz między innymi **Edytuj komórkę** i **Wstaw formułę**.

W ustawieniach **Szczegółowość** możesz włączyć **Odczytuj numery wierszy i kolumn** oraz **Odczytuj nagłówki kolumn**. Zobacz [szczegółowość](#verbosity) i [skróty do odczytu nagłówków tabeli](#keyboards).

#### Odczytuj nowe elementy listy {#reading-new-list-items}

SandFly może odczytywać elementy, które aplikacja dodaje do listy, gdy robisz coś innego, na przykład wiadomości, prezenty i dołączenia na czacie transmisji na żywo w TikToku.

1. Przenieś fokus na element listy.
2. Otwórz menu SandFly i wybierz **Odczytuj nowe elementy tej listy**.

Od tej chwili SandFly odczytuje każdy element dodany do tej listy, gdy aplikacja ją pokazuje, także po ponownym uruchomieniu aplikacji lub telefonu. Aby przestać, wybierz **Przestań odczytywać nowe elementy tej listy** w menu SandFly na elemencie tej listy.

Ta pozycja jest w menu SandFly tylko wtedy, gdy element z fokusem jest na liście lub sam jest listą. Aby usunąć ją z menu, usuń ją w ustawieniach **Menu SandFly**. Zobacz [](#commands-edit-menu).

Polecenie **Odczytuj nowe elementy tej listy** z kategorii **Czytanie** robi to samo dla listy elementu z fokusem: włącza odczytywanie nowych elementów listy, a gdy są już odczytywane, wyłącza je. Poza listą SandFly odczytuje **Fokus jest poza listą**. Domyślnie polecenie nie ma gestu ani skrótu klawiszowego.

- Nowe elementy są odczytywane po bieżącej wypowiedzi, po jednym, najwyżej dwa na sekundę. Gdy przychodzi ich więcej, niż SandFly zdąży odczytać, najstarsze oczekujące są pomijane, tak że czeka najwyżej pięć.
- Przeniesienie fokusu lub inna wywołana przez Ciebie wypowiedź przerywa odczytywany element; następny nowy element jest odczytywany po niej.
- SandFly porównuje wiersze na ekranie z poprzednimi. Działają zarówno listy, które dodają elementy na końcu, jak i listy, które dodają je na górze. Element, którego tekst się zmienia, na przykład licznik prezentów, nie jest odczytywany ponownie.
- Wiersze, które pojawiają się, bo przewijasz listę, nie są odczytywane.

**Szczegółowość** > **Odczytywanie nowych elementów list** pokazuje listy, których nowe elementy są odczytywane, z nazwą aplikacji przy każdej. Stuknij dwukrotnie listę i wybierz **Usuń** albo użyj **Usuń** w **Czynności** listy, aby przestać odczytywać jej nowe elementy. **Usuń wszystkie listy** na końcu ekranu usuwa wszystkie listy.

#### Monitoruj element z fokusem {#reading-monitor-item}

Polecenie **Włącz lub wyłącz monitorowanie elementu z fokusem** z kategorii **Czytanie** monitoruje element z fokusem, na przykład pasek postępu lub tekst stanu. SandFly odczytuje **Monitorowanie elementu włączone**, a od tej chwili odczytuje tekst tego elementu przy każdej zmianie, także po przeniesieniu fokusu na inne elementy. Uruchom polecenie ponownie, aby zakończyć; SandFly odczyta **Monitorowanie elementu wyłączone**. Domyślnie polecenie nie ma gestu ani skrótu klawiszowego; zobacz [](#gestures-change).

- SandFly odczytuje tekst, opis treści i opis stanu elementu oraz elementów w nim, na przykład procent na pasku postępu.
- Zmiana jest odczytywana po bieżącej wypowiedzi, najwyżej dwie na sekundę. Gdy tekst zmieni się ponownie przed odczytaniem, SandFly odczyta tylko najnowszy tekst.
- Monitorowany jest jeden element naraz. Gdy element lub jego okno zniknie z ekranu, monitorowanie się kończy, a SandFly odczytuje **Element zniknął. Monitorowanie wyłączone.** Monitorowanie kończy się też po wstrzymaniu SandFly.
- Bez elementu z fokusem polecenie odczytuje **Żaden element nie ma fokusu**.

### Okna, kontenery i nawigacja pionowa {#reading-windows}

- Przesuń cztery palce w dół lub w górę, żeby przejść do następnego lub poprzedniego okna. Polecenia to **Następne okno** i **Poprzednie okno**.
- Przesuń cztery palce w prawo lub w lewo, żeby przejść do następnego lub poprzedniego kontenera. Polecenia **Następny kontener** i **Poprzedni kontener** zatrzymują się przy tych samych grupach co **Kontenery** w sterowaniu czytaniem.

Opcja **Nawigacja** > **Przechodź z paska stanu i paska nawigacyjnego do innych okien** pozwala gestem wyjść z paska do aplikacji. Najpierw dotknij paska. Przesunięcie za jego pierwszy lub ostatni element przejdzie dalej. Przy domyślnie wyłączonej opcji gesty zawijają się w obrębie paska.

#### Nawigacja pionowa {#reading-vertical}

Wybierz **Nawigacja pionowa**. Przesunięcie w dół prowadzi do elementu pod tym, na którym jest fokus. Przesunięcie w górę prowadzi nad niego. W tym trybie SandFly pomija przyciski obok tytułu filmu czy nazwy pliku. Na klawiaturze numerycznej przechodzi do klawisza nad lub pod bieżącym, w tej samej kolumnie.

Na liście SandFly pozostaje w jej obrębie i w razie potrzeby przewija o stronę. Przy końcu listy lub poza nią szuka elementu wyżej lub niżej na ekranie. Jeśli niczego nie znajdzie, odtworzy dźwięk końca.

Polecenia **Przejdź do elementu poniżej** i **Przejdź do elementu powyżej** działają tak samo z gestu lub skrótu. **Przejdź do elementu po lewej** i **Przejdź do elementu po prawej** szukają najbliższego elementu we wskazanym kierunku. Domyślnie żadne z nich nie ma gestu.

#### Znaczniki miejsc {#reading-place-markers}

Znacznik miejsca oznacza element na ekranie, do którego chcesz wracać, na przykład nagłówek na stronie internetowej, pole wiadomości na czacie albo jedną wiadomość. Każdy ekran aplikacji ma własne znaczniki o numerach od 1 do 10. Ekran to aktywność aplikacji, więc w niektórych aplikacjach, na przykład w WhatsAppie, wszystkie czaty mają jeden wspólny zestaw 10 znaczników. Na stronie internetowej w przeglądarce każda strona ma własne znaczniki.

Polecenia są w kategorii **Znaczniki miejsc**. Domyślnie żadne nie ma gestu ani skrótu klawiszowego.

- **Ustaw znacznik** oznacza element z fokusem pierwszym wolnym numerem. Gdy wszystkie 10 numerów jest zajętych, przenosi znacznik używany najdawniej i podaje, na jakim elemencie był. Na elemencie, który ma już znacznik, podaje jego numer.
- **Ustaw znacznik 1** do **Ustaw znacznik 10** oznaczają element z fokusem tym numerem. Znacznik, który miał ten numer, przechodzi na ten element, a element, który miał inny znacznik, dostaje nowy numer.
- **Przejdź do znacznika 1** do **Przejdź do znacznika 10** przechodzą do znacznika o tym numerze.
- **Następny znacznik** i **Poprzedni znacznik** przechodzą do następnego lub poprzedniego znacznika na ekranie. Na liście przewijają do znacznika położonego niżej lub wyżej, gdy lista numeruje swoje wiersze.
- **Wróć ze znacznika** przechodzi z powrotem do elementu, na którym był fokus przed skokiem do znacznika. Zobacz [](#reading-place-markers-return).
- **Usuń znacznik** usuwa znacznik elementu z fokusem, a **Usuń wszystkie znaczniki na tym ekranie** usuwa znaczniki ekranu.
- **Zarządzaj znacznikami miejsc** pokazuje znaczniki wszystkich ekranów, żeby można je było usunąć. Zobacz [](#reading-place-markers-manage).

Opcja sterowania czytaniem **Znaczniki miejsc** przechodzi do następnego znacznika po przesunięciu w dół i do poprzedniego po przesunięciu w górę, w kolejności na ekranie, a gdy nie ma innego, odtwarza dźwięk końca. Włącz ją na ekranie **Sterowanie czytaniem**.

Znaczniki są zachowywane po ponownym uruchomieniu aplikacji lub telefonu. SandFly odnajduje element znacznika po jego miejscu na ekranie i tekście, więc znajduje go po obróceniu ekranu, rozłożeniu telefonu i ponownym wczytaniu strony internetowej, o ile element i elementy wokół niego są takie same. Gdy element jest na liście i nie ma go na ekranie, SandFly przewija do niego listę. Lista, która potrafi przeskoczyć do wiersza, przeskakuje do wiersza, w którym był element. W przeciwnym razie SandFly przewija po stronie, z cichym dźwiękiem przy każdej stronie, najwyżej o 10 stron od miejsca, w którym była lista: w stronę wiersza elementu, gdy lista numeruje wiersze, a gdy nie numeruje, najpierw w górę, potem w dół. SandFly nie przewija w stronę wiersza odległego o więcej niż 10 stron i nie przewija wcale, gdy wiersz jest za końcem listy. Dotknij ekranu lub naciśnij klawisz, aby przerwać. Gdy elementu nie ma, SandFly informuje, że nie znaleziono znacznika, przewija listę z powrotem tam, gdzie była, i nie zmienia znacznika ani fokusu. Fokus przechodzi tylko na element, któremu odpowiada dokładnie jeden węzeł: wiadomość o tym samym tekście na innym czacie nie zostanie uznana za oznaczoną, a gdy dwa elementy pasują w tym samym stopniu, fokus nie przechodzi na żaden z nich.

Znaczniki zachowują tekst oznaczonych elementów, ale nie tekst wpisany w pola tekstowe ani nic z pól haseł. Nie są dołączane do kopii zapasowych ustawień ani do profili ustawień i nie działają przy zablokowanym telefonie. Tuż po uruchomieniu SandFly ekran aplikacji jest znany dopiero po zmianie okna przez aplikację, a w przeglądarce strona jest znana dopiero wtedy, gdy pasek adresu pokazuje jej adres. Do tego czasu przy ustawianiu lub usuwaniu znacznika SandFly odczytuje **Nieznany ekran**.

#### Zarządzaj znacznikami miejsc {#reading-place-markers-manage}

**Znaczniki miejsc** w ustawieniach SandFly pokazują ekrany, które mają znaczniki. Polecenie **Zarządzaj znacznikami miejsc** z kategorii **Znaczniki miejsc** otwiera tę samą listę, na początku z ekranem, na którym je uruchomiono, pod nazwą **Ten ekran**. Pozostałe ekrany są niżej, od ostatnio używanego. Przy każdym ekranie widać nazwę aplikacji, nazwę ekranu i liczbę znaczników. Nazwa ekranu to tytuł okna, a w przeglądarce tytuł strony, z chwili ostatniego ustawienia na nim znacznika. Bez tytułu jest to nazwa ekranu aplikacji, na przykład **Conversation**, a w przeglądarce **Strona**.

- Stuknij dwukrotnie ekran, aby zobaczyć jego znaczniki z numerem i tekstem każdego. Znacznik na elemencie bez tekstu pokazuje jego rolę, na przykład **Przycisk**.
- Stuknij dwukrotnie znacznik i wybierz **Usuń znacznik**, aby go usunąć. **Usuń znacznik** jest też w **Czynności** każdego znacznika.
- **Usuń wszystkie znaczniki na tym ekranie** usuwa znaczniki ekranu, po potwierdzeniu, gdy jest ich więcej niż jeden. Ta pozycja jest na końcu znaczników ekranu i w **Czynności** każdego ekranu na liście.
- **Usuń wszystkie znaczniki** na końcu listy usuwa znaczniki wszystkich ekranów po potwierdzeniu.

Listy nie można otworzyć przy zablokowanym telefonie.

#### Wróć ze znacznika {#reading-place-markers-return}

**Wróć ze znacznika** z kategorii **Znaczniki miejsc** przechodzi z powrotem do elementu, na którym był fokus, gdy przeskoczono do znacznika poleceniem **Przejdź do znacznika**, **Następny znacznik**, **Poprzedni znacznik** lub opcją sterowania czytaniem **Znaczniki miejsc**: do pozycji powrotu.

- Przeskok od znacznika do kolejnego zachowuje pozycję powrotu, więc **Wróć ze znacznika** prowadzi do miejsca, od którego zaczęto.
- Powrót zapisuje opuszczany element jako pozycję powrotu, więc ponowne uruchomienie polecenia prowadzi z powrotem do znacznika.
- Istnieje jedna pozycja powrotu, na ekranie ostatniego przeskoku. Na innym ekranie SandFly odczytuje **Brak pozycji do powrotu na tym ekranie**.
- SandFly odnajduje pozycję powrotu tak jak znacznik i w razie potrzeby przewija do niej listę. Gdy jej nie ma, SandFly odczytuje **Nie znaleziono pozycji do powrotu** i nie zmienia fokusu.

Pozycja powrotu nie jest zapisywana i znika po wyłączeniu SandFly.

### Fokus po zmianie ekranu {#reading-screen-changes}

Po otwarciu nowego okna lub powrocie do poprzedniego SandFly ustawia fokus w tym oknie. Może wrócić do ostatnio używanego elementu, przejść do pola z kursorem albo zacząć od pierwszego elementu. Dotyczy to też menu i okien dialogowych SandFly.

Jeśli otworzysz pozycję listy, na przykład folder, i wrócisz, SandFly ma dwie sekundy na odnalezienie tej pozycji. Gdy lista ją pokaże w tym czasie, fokus do niej wróci. Tak samo działa to w aplikacjach, które zmieniają listę bez otwierania osobnego okna.

Wyłącz **Nawigacja** > **Przenoś fokus do nowych okien**, jeśli chcesz usłyszeć przy otwarciu tylko nazwę okna. Pierwsze przesunięcie przejdzie wtedy na pierwszy element. SandFly pójdzie za fokusem klawiatury tylko wtedy, gdy przeniesiesz go klawiszem, na przykład przy użyciu Tab albo strzałki. Na telewizorze SandFly zawsze przenosi fokus do nowego okna.

Gdy element pod fokusem zniknie, na przykład zwijana reklama lub usunięty wiersz listy, SandFly przejdzie do elementu, który zajął jego miejsce, i czytanie będzie kontynuowane od niego.

### Wyszukaj tekst na ekranie {#reading-search}

Wyszukiwanie zawartości ekranu znajduje elementy na ekranie po ich tekście.

1. Przesuń palec w lewo, a potem w dół. To polecenie **Wyszukiwanie zawartości ekranu** z kategorii **SandFly**.
2. Wpisz szukane słowo. SandFly pokaże wyniki i odczyta ich liczbę.
3. Stuknij dwa razy na wyniku, żeby przenieść do niego fokus.

Przyciski **Następny ekran** i **Poprzedni ekran** przewijają zawartość pod oknem wyszukiwania. Użyjesz ich, żeby przeszukać dalszą część listy. Dostępne są też **Wyczyść wpisane dane** i **Zamknij wyszukiwanie**.

Po wyszukaniu wybierz **Wyszukiwanie zawartości ekranu** w sterowaniu czytaniem. W dół przejdziesz do następnego wyniku, a w górę do poprzedniego. Wyszukiwanie ekranu jest niedostępne na zegarku.

### Adresy i numery {#reading-addresses}

SandFly może znaleźć w odczytywanym elemencie adresy WWW i e-mail, numery telefonów oraz kody złożone z 4 do 8 cyfr. Działa to też w zwykłym tekście, na przykład w wiadomości z kodem jednorazowym.

1. Dodaj **Adresy i numery** na ekranie **Sterowanie czytaniem**. Domyślnie tej opcji nie ma na liście.
2. Ustaw fokus na elemencie i wybierz **Adresy i numery**.
3. Przesuwaj w górę lub w dół, aż usłyszysz szukany adres lub numer.
4. Stuknij dwa razy. Adres strony otworzy się w przeglądarce, a adres e-mail w nowej wiadomości. W przypadku numeru polecenie **Zadzwoń** otworzy numer w aplikacji telefonu. W przypadku kodu polecenie **Kopiuj** przeniesie go do schowka.

**Adresy i numery** są też w menu SandFly i w kategorii poleceń **Aktywacja**. Wejdź w **Sterowanie czytaniem** > **Uwzględniane adresy i numery**, żeby wybrać **Adresy internetowe**, **Adresy e-mail**, **Numery telefonów** i **Kody**.

Numery telefonów rozpoznaje mechanizm Androida, który wykrywa też daty, godziny, adresy uliczne i numery lotów. Cyfry w tych wyrażeniach, w nazwie użytkownika lub połączone z wyrazem, godziną czy kwotą nie trafiają do kodów. Inne liczby z 4 do 8 cyfr mogą się pojawić jako kody. Dotyczy to na przykład roku w tytule.

Sprawdzenie tekstu po geście lub otwarciu menu może zająć do sekundy. Na Androidzie 8 i wtedy, gdy mechanizm Androida nie odpowie w ciągu sekundy, lista zawiera tylko adresy WWW i e-mail.

### Matematyka {#reading-math}

SandFly czyta wzory matematyczne w każdej aplikacji:

- **Równania na stronach internetowych**: MathML w Chrome, WebView i aplikacjach wyświetlających strony internetowe, w tym na stronach z MathJax i KaTeX. Równanie jest jednym elementem, odczytywanym jako wzór, z dopiskiem „wzór”, na przykład „x do kwadratu plus 1 równa się 0, wzór”.
- **LaTeX w tekście**: LaTeX między znakami `$`, `$$`, `\(` i `\)` lub `\[` i `\]` albo w środowisku takim jak `\begin{equation}`, w tekście dowolnego elementu, na przykład odpowiedzi czatu AI. **Szczegółowość** > **Czytaj LaTeX jako wzory matematyczne** wyłącza tę funkcję. Przechodzenie po znakach w polu tekstowym odczytuje poszczególne znaki.

SandFly czyta też zapis naukowy:

- **Chemia**, z LaTeX-owego `\ce{…}`: „2 H 2 plus O 2 daje 2 H 2 O”, ładunki, na przykład „S O 4 2 minus”, stany skupienia, na przykład „w roztworze wodnym”, oraz strzałkę równowagi.
- **Jednostki** po liczbach, z `\SI{…}{…}`, `\qty`, `\si`, `\unit`, `\mathrm{m/s^2}` lub wpisanego tekstu, na przykład 9,8 m/s²: „9,8 metra na sekundę do kwadratu”.
- **Wektory**: litery pogrubione („pogrubione v”), strzałki („wektor v”), daszki („i z daszkiem”), „razy skalarnie” i „razy wektorowo” między wektorami oraz „długość” między kreskami.
- **Fizyka**: pochodne, na przykład „pochodna y względem x” i „druga pochodna cząstkowa f względem x”, polecenia `\dv`, `\pdv`, `\abs`, `\norm` i `\braket` z pakietu physics, notacja Diraca („bra psi”, „ket psi”) oraz nuklidy („C 14, liczba atomowa 6”).
- **Biologia**: sekwencje DNA, RNA i białek w tekście, liczące co najmniej 12 zasad lub 20 aminokwasów. Zobacz [](#reading-math-explore).

Krótkie części są czytane w skróconej formie, na przykład „x do kwadratu”, „a przez b” i „pierwiastek z x”. Dłuższa część kończy się słowami „koniec ułamka”, „koniec pierwiastka”, „koniec potęgi”, „koniec indeksu” lub „koniec wartości bezwzględnej”. Macierz jest czytana wiersz po wierszu, na przykład „macierz 2 na 2; wiersz 1; a, b; wiersz 2; c, d”; przy większej macierzy lub dłuższych elementach SandFly podaje kolumnę każdego elementu. Funkcja zdefiniowana przypadkami jest czytana jako „2 przypadki; przypadek 1; x jeśli x większe lub równe 0; przypadek 2; …”. Na monitorze brajlowskim równania i LaTeX są pokazywane w zapisie ustawionym w opcji **Brajlowski zapis matematyczny**. Monitor brajlowski ma jeden wiersz, więc macierz jest pokazywana wiersz po wierszu, każdy wiersz w powiększonych nawiasach; w UEB wiersze są rozdzielone punktami 4-5-6 i spacją. Zobacz [](#braille-displays-settings).

#### Przeglądaj wzór {#reading-math-explore}

**Przeglądaj wzór** przechodzi po częściach równania w elemencie z fokusem, tak jak MathCAT w NVDA. Wybierz **Matematyka i nauki ścisłe** > **Przeglądaj wzór** w menu SandFly albo użyj polecenia **Przeglądaj wzór** z grupy **Czytanie** w **Polecenia**. SandFly mówi „Przeglądanie wzoru” i odczytuje pierwszą część.

- Przesunięcie w prawo lub w lewo: następna lub poprzednia część na tym samym poziomie, na przykład następny składnik sumy. Za ostatnią częścią ułamka, pierwiastka lub innej części SandFly wychodzi z niej i idzie dalej, na przykład „wyjście, licznik, wejście, mianownik, 2”.
- Przesunięcie w dół: wejście do bieżącej części, na przykład „wejście, licznik, x plus 1”. Do liczby lub nazwy z kilku znaków, na przykład 365 lub sin, SandFly wchodzi znak po znaku.
- Przesunięcie w górę: wyjście do części, która ją obejmuje.
- Dwukrotne stuknięcie: odczytuje całe równanie.

Po wejściu do części SandFly podaje „wejście” i jej miejsce: „licznik”, „mianownik”, „podstawa”, „wykładnik”, „indeks dolny”, „wyrażenie podpierwiastkowe”, „stopień pierwiastka”, „dolna granica”, „górna granica”, „pod” lub „nad”, a w macierzy „wiersz” i „kolumna”. Na obu końcach równania SandFly mówi „początek wzoru” lub „koniec wzoru”; przy części, która nie ma nic w środku, „najniższy poziom”, a przy całym równaniu „najwyższy poziom”. Każdy inny gest lub przeniesienie fokusu na inny element kończy przeglądanie.

Na monitorze brajlowskim podczas przeglądania całe równanie jest pokazywane w zapisie z opcji **Brajlowski zapis matematyczny**, z punktami 7 i 8 pod pierwszą i ostatnią komórką bieżącej części.

Na klawiaturze fizycznej, tak jak w MathCAT w NVDA:

- Strzałka w prawo i Strzałka w lewo: następna lub poprzednia część.
- Strzałka w dół: wejście do bieżącej części. Strzałka w górę: wyjście.
- Home i End: pierwsza lub ostatnia część na tym samym poziomie.
- Enter: gdzie jest część, na przykład „wejście, licznik, x”.
- Spacja: ponownie odczytuje bieżącą część.
- Shift+Spacja: to samo co dwukrotne stuknięcie.
- Escape: kończy przeglądanie.

Przechwytywane są tylko te klawisze bez Ctrl, Alt i klawisza SandFly; skróty klawiszowe działają jak wcześniej. Na monitorze brajlowskim:

- Następny element i poprzedni element: następna lub poprzednia część.
- Następny wiersz i poprzedni wiersz: wejście do bieżącej części lub wyjście z niej.
- Początek i koniec: pierwsza lub ostatnia część na tym samym poziomie.
- Aktywacja (domyślnie punkt 8): to samo co dwukrotne stuknięcie.
- Długie naciśnięcie (domyślnie spacja z punktami 3 5 6): gdzie jest część.
- Klawisz routingu: przechodzi do części równania pod nim.
- Wstecz: kończy przeglądanie.

Przewijanie monitora przesuwa widok wzdłuż równania. Każdy inny gest, klawisz lub polecenie monitora kończy przeglądanie, a potem wykonuje swoją funkcję. Te same klawisze i polecenia przechodzą po wykresach i sekwencjach; ich bieżący punkt lub kodon jest pokazywany na monitorze słowami.

Na elemencie z sekwencją DNA, RNA lub białka i bez wzorów **Matematyka i nauki ścisłe** zawiera **Przeglądaj sekwencję**: przesunięcie w prawo lub w lewo przechodzi po kodonach, na przykład „kodon 1, A T G, metionina”, a w białku po aminokwasach; przesunięcie w dół wchodzi do kodonu i przechodzi po zasadach, a dwukrotne stuknięcie podaje rodzaj, długość, liczbę kodonów i zawartość GC.

W elemencie z tekstem przeglądanie obejmuje zawarty w nim LaTeX, a gdy go nie ma, fragmenty tekstu z symbolami matematycznymi, na przykład x² + 2x + 1 = 0, bez otaczających słów.

#### Kopiuj wzór {#reading-math-copy}

**Matematyka i nauki ścisłe** w menu SandFly zawiera też **Kopiuj jako LaTeX**, **Kopiuj jako brajl Nemeth** i **Kopiuj jako zwykły tekst**, na przykład x² + √2. Pozycja **Matematyka i nauki ścisłe** pojawia się, gdy element z fokusem zawiera wzór lub sekwencję. Pisanie wzorów opisano w [](#typing-math).

### Wykresy {#reading-charts}

**Przeglądaj wykres** przechodzi po danych wykresu. Wybierz **Matematyka i nauki ścisłe** > **Przeglądaj wykres** w menu SandFly albo użyj polecenia **Przeglądaj wykres** z grupy **Czytanie** w **Polecenia**. SandFly znajduje dane w:

- tabeli liczb, z etykietami w pierwszej kolumnie i serią w każdej kolumnie liczb;
- wykresie, którego słupki, punkty lub wycinki mają etykiety z wartościami, tak jak oznaczają je dostępne biblioteki wykresów, na przykład Highcharts na stronach internetowych;
- liście opisanych wartości w tekście, na przykład „sty: 32, lut: 40, mar: 28”;
- opisie elementu nazwanego jako wykres, z wartościami w postaci listy, na przykład „Czuwanie 19%, REM 6%, Sen płytki 50%, Sen głęboki 23%”, jak w Samsung Health;
- wykresie narysowanym jako obraz lub elemencie aplikacji, którego opis zaczyna się od „Chart” albo którego identyfikator zasobu wskazuje na wykres, bez danych w opisie: dane odczytuje usługa AI do opisów obrazów, gdy odpowiada AI na urządzeniu albo gdy **Opisz obraz** może wysyłać do niej obrazy. Podczas oczekiwania SandFly odtwarza dźwięki postępu.

SandFly mówi „Przeglądanie wykresu” i podaje, co pokazuje wykres: rodzaj, tytuł, liczbę słupków, punktów lub wycinków, najniższą i najwyższą wartość z ich etykietami oraz to, czy wartości rosną, maleją, czy nie mają wyraźnego trendu; przy wykresie kołowym największy wycinek i jego udział. Następnie:

- Przesunięcie w prawo lub w lewo: następny lub poprzedni punkt, na przykład „lut, 40”, z tonem, którego wysokość rośnie z wartością, od 220 Hz dla najniższej wartości wykresu do 1760 Hz dla najwyższej. Na wykresie liniowym SandFly podaje potem zmianę względem poprzedniego punktu, na przykład „wzrost o 8”; na wykresie kołowym udział wycinka, na przykład „25 procent”.
- Przesunięcie w dół lub w górę: następna lub poprzednia seria w tym samym punkcie, na przykład „seria 2 z 3, Osaka”.
- Dwukrotne stuknięcie: odtwarza serię jako tony, po jednym na punkt, jako wykres dźwiękowy.

Każdy inny gest lub przeniesienie fokusu na inny element kończy przeglądanie. Pozycja **Matematyka i nauki ścisłe** zawiera **Przeglądaj wykres**, gdy element z fokusem ma dane wykresu, jest obrazem nazwanym jako wykres, na przykład „Bar chart of sales”, lub jest wykresem aplikacji, na przykład „Chart, Blood oxygen”; polecenie próbuje odczytać każdy obraz.

### Skopiuj tekst z ekranu {#reading-copy-text}

Polecenie **Kopiuj tekst z ekranu** znajdziesz w kategorii **Edytowanie tekstu**. Domyślnie nie ma gestu. SandFly wyświetla tekst w oknie z polami wyboru.

Okno zawiera tekst z ekranu. Gdy na ekranie jest przewijana lista lub strona, przyciski **Przewiń w górę** nad listą i **Przewiń w dół** pod nią przewijają tę listę o stronę poza dotychczas pokazany tekst i dodają tekst tej strony. SandFly odczytuje „Dodano” i liczbę dodanych fragmentów. Zaznaczone fragmenty pozostają zaznaczone. Gdy lista jest na początku lub końcu, SandFly odczytuje „Nie ma więcej tekstu”. Po zamknięciu okna lista wraca do poprzedniego położenia.

1. Uruchom **Kopiuj tekst z ekranu**.
2. W sekcji **Szczegółowość** wybierz **Adresy i numery**, **Znaki**, **Słowa** lub **Akapity**. Początkowo wybrane są **Słowa**.
3. Zaznacz fragmenty. Jeśli chcesz zaznaczyć zakres, stuknij dwa razy i przytrzymaj przy pierwszym, a potem przy ostatnim fragmencie. Możesz też użyć czynności **Początek zaznaczenia** i **Koniec zaznaczenia**. **Zaznacz wszystko** wybiera wszystkie fragmenty.
4. Wybierz **Kopiuj**. SandFly wstawia spacje między słowami, skleja znaki, rozdziela akapity pustym wierszem, a adresy i numery wpisuje w osobnych wierszach.

Opcja **Adresy i numery** pojawia się, gdy na ekranie jest przynajmniej jeden adres lub numer. Wymienia wszystkie rodzaje niezależnie od ustawienia **Uwzględniane adresy i numery**. Możesz skopiować numer telefonu bez otwierania aplikacji do dzwonienia. Szukanie danych może wydłużyć otwieranie okna o sekundę.

Okno mieści do tysiąca fragmentów. Jeśli tekst jest dłuższy, SandFly odczyta komunikat „Lista skrócona do 1000 elementów”. Inne sposoby kopiowania opisano w [rozdziale o pisaniu](#typing).

### Odczytywanie widżetów aplikacji {#reading-app-widgets}

**Widżety aplikacji** w ustawieniach SandFly dodaje widżety innych aplikacji, np. prognozę pogody, najbliższe odjazdy z przystanku albo postęp pobierania, żeby SandFly odczytywał ich tekst bez przechodzenia do ekranu głównego. Widżety nie są pokazywane na ekranie.

- **Dodaj widżet** wyświetla aplikacje, które mają widżety, a potem widżety wybranej aplikacji. Za pierwszym razem Android pyta, czy zezwolić SandFly na tworzenie widżetów i dostęp do ich danych. Widżet z ustawieniami, np. miastem w widżecie pogody, otwiera je przed dodaniem.
- Nazwa każdego widżetu składa się z nazwy aplikacji i widżetu, np. „Pogoda: Prognoza”. Widżet ma czynności **Pokaż tekst**, która pokazuje jego tekst w oknie dialogowym, **Ustawienia widżetu** dla widżetów, których ustawienia można zmienić po dodaniu, **Zmień nazwę** i **Usuń**. Wybranie widżetu wyświetla te same czynności.
- „Widżet niedostępny” pod widżetem oznacza, że jego aplikacja go teraz nie pokazuje. Widżet, którego aplikacja zostanie odinstalowana, znika z listy.

Każdy widżet ma polecenie **Odczytaj widżet**, np. **Odczytaj widżet: Pogoda: Prognoza**, w kategorii **Widżety aplikacji**, bez gestu ani skrótu klawiszowego, dopóki go nie przypiszesz. Polecenie odczytuje tekst pokazywany przez widżet w kolejności jego widoków, np. „Przystanek A, 12:05, Linia 4”, oraz opisy ikon bez tekstu. Lista w widżecie jest odczytywana do pierwszych 30 pozycji. Widżet z listą wczytywaną przez aplikację może potrzebować do 2,5 sekundy. Gdy widżet nie pokazuje tekstu, SandFly mówi „Brak tekstu w widżecie”, a gdy nie można go odczytać, „Widżet niedostępny”.

Aby dodać widżety do **Odczytaj stan urządzenia**, włącz **Widżety aplikacji** w **Szczegółowość** > **Odczytywanie stanu urządzenia**. Zobacz [](#verbosity-status-readout).

Skrypty odczytują widżety przez `sf.widgets`. Zobacz [](#api-scripting).

Widżet pokazuje to, co aplikacja wysłała ostatnio. Aplikacja, która rzadko aktualizuje widżet, pokazuje w nim także starsze informacje. **Widżety aplikacji** nie są dostępne na zegarkach i telewizorach.

### Ustawienia nawigacji {#reading-navigation-settings}

Na ekranie **Nawigacja** znajdziesz następujące ustawienia.

- **Zawijanie** pozwala przejść za ostatni element do pierwszego, a przed pierwszym do ostatniego. Opcja jest domyślnie włączona. Zobacz [](#reading-wrap).
- **Zatrzymuj na skrajnym elemencie przed zawinięciem** zatrzymuje fokus przy pierwszej próbie przejścia za koniec. Dopiero następny gest przenosi fokus na drugi koniec. Opcja jest domyślnie włączona.
- **Zawijanie wartości opcji sterowania czytaniem** pozwala przejść z ostatniej wartości do pierwszej. Dopóki nie zmienisz tej opcji osobno, działa tak jak **Zawijanie**.
- **Przechodź z paska stanu i paska nawigacyjnego do innych okien** pozwala przejść z paska do aplikacji przez przesunięcie palcem za skrajny element. Opcja jest domyślnie wyłączona. Zobacz [](#reading-windows).
- **Przenoś fokus do nowych okien** ustawia fokus w otwieranych oknach. Opcja jest domyślnie włączona. Zobacz [](#reading-screen-changes).
- **Odczytuj elementy, zanim przewinięcie pokaże je na ekranie** odczytuje częściowo widoczny element przed przewinięciem listy. Opcja jest domyślnie wyłączona. Zobacz [](#reading-scroll-swipes).
- **Przewijaj do następnego elementu z wyprzedzeniem** zaczyna przewijać listę podczas czytania ostatniego widocznego elementu. Opcja jest domyślnie włączona.
- **Odczytuj następny element podczas przewijania** zaczyna odczyt, gdy kolejny element pojawi się na ekranie. Opcja jest domyślnie włączona.
- **Ustawiaj osobny fokus na tekstach wewnątrz elementów**: które teksty i stany wewnątrz elementu dostają własny fokus, tak że możesz do nich dojść przesunięciem palca i dotykiem. Gdy aktywujesz fragment tekstu wewnątrz elementu, SandFly aktywuje cały element. Polecenie **Ustawiaj osobny fokus na tekstach wewnątrz elementów** z kategorii **Nawigacja** przechodzi po kolejnych wartościach i odczytuje wybraną.
  - **Wyłączone** (domyślnie): element jest czytany jako całość.
  - **Tylko tekst nieujęty w etykiecie**: fragment tekstu lub stan dostaje własny fokus tylko wtedy, gdy element sam go nie odczytuje, na przykład gdy aplikacja nadaje elementowi etykietę, która pomija pokazany w nim tekst. Przy porównywaniu wielkość liter, interpunkcja i odstępy nie mają znaczenia. Element zachowuje własny fokus.
  - **Zawsze**: każdy fragment tekstu i każdy stan dostaje własny fokus. Sam element zachowuje fokus tylko wtedy, gdy ma własny tekst, stan lub czynności.
- **Ustawiaj fokus na przyciskach bez etykiet wewnątrz elementów**: przycisk bez etykiety wewnątrz innego elementu, na przykład obraz bez etykiety, który aplikacja uczyniła klikalnym wewnątrz klikalnego wiersza, dostaje własny fokus, tak że możesz do niego dojść przesunięciem palca i dotykiem. Jest odczytywany jak inne przyciski bez etykiet i można mu nadać etykietę niestandardową; zobacz [](#scripts-labels). Opcja jest domyślnie wyłączona. Przyciski z etykietą wewnątrz elementów zawsze dostają własny fokus.
- **W tabelach przełączaj na nawigację po tabeli** wybiera **Wiersze i kolumny**, gdy fokus trafia do tabeli. Opcja jest domyślnie wyłączona. Zobacz [](#reading-tables).
- **Inteligentny tryb przeglądania** i **Zapamiętaj tryb przeglądania w każdej aplikacji** opisano w [](#web).
- **Krok suwaka** i **Pomijaj kroki, które nie zmieniają wartości** znajdują się w części **Suwaki**. Zobacz [](#reading-sliders).
- **Odczytuj cytowaną wiadomość razem z odpowiedzią w Telegramie** znajduje się w części **Aplikacje**. Zobacz [](#reading-telegram).

#### Telegram {#reading-telegram}

Te ustawienia dotyczą Telegrama oraz aplikacji opartych na nim, na przykład Nekograma.

- Opcja **Nawigacja** > **Odczytuj cytowaną wiadomość razem z odpowiedzią w Telegramie** jest domyślnie włączona. Po odczytaniu czasu wiadomości SandFly informuje, komu odpowiada nadawca, i czyta cytowany tekst. Cytat nie ma własnego fokusu. Żeby otworzyć cytowaną wiadomość, wybierz **Przejdź do cytowanej wiadomości** w czynnościach wiadomości. Jeśli wyłączysz tę opcję, cytat stanie się osobnym elementem, a czynność **Przejdź do cytowanej wiadomości** zniknie.
- Gdy czytasz wiadomości w kanale, SandFly pomija przycisk udostępniania przy przesunięciach i podczas czytania dotykiem. Znajdziesz go w czynnościach wiadomości pod nazwą nadaną przez Telegram, na przykład **Udostępnij**.
