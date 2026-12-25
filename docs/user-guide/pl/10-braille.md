## Brajl {#braille}

Na klawiaturze ekranowej SandFly możesz pisać brajlem sześcio- i ośmiopunktowym. Komórkami brajlowskimi możesz też wywoływać polecenia. SandFly obsługuje monitory brajlowskie podłączone przez Bluetooth lub USB oraz monitory udostępniane przez inne aplikacje.

Otwórz **Brajl** w ustawieniach SandFly. Znajdziesz tam następujące pozycje.

- **Monitor brajlowski**. Zobacz [](#braille-displays).
- **Klawiatura brajlowska**. Zobacz [](#braille-keyboard). Jeśli ekran nie rejestruje przynajmniej pięciu palców naraz, ta pozycja jest niedostępna i ma opis „Klawiatura brajlowska nieobsługiwana”, chyba że jest podłączony monitor brajlowski.
- **Polecenia brajlowskie**. Zobacz [](#braille-commands).
- **Słownik brajlowski** i **Słownik symboli**. Zobacz [](#braille-dictionaries).

To, co SandFly odczytuje podczas pisania na klawiaturze brajlowskiej lub monitorze, ustawisz w **Pisanie** > **Echo klawiatury**. Zobacz [](#typing).

### Klawiatura brajlowska {#braille-keyboard}

**Klawiatura brajlowska SandFly** zajmuje ekran sześcioma lub ośmioma punktami. Dotknij jednocześnie punktów potrzebnych do wpisania znaku. Przesunięcia służą między innymi do wstawiania spacji, usuwania i przenoszenia kursora.

#### Włącz klawiaturę brajlowską {#braille-keyboard-set-up}

1. Otwórz **Brajl** > **Klawiatura brajlowska** > **Skonfiguruj klawiaturę brajlowską**.
2. Od Androida 13 wybierz **Włącz**. Na starszym Androidzie wybierz **Ustawienia**, a na liście klawiatur systemowych włącz pozycję **Klawiatura brajlowska SandFly**.
3. Otwórz pole tekstowe. Na klawiaturze użyj przycisku zmiany klawiatury, zazwyczaj u dołu po prawej stronie, i wybierz **Klawiatura brajlowska SandFly**.

Po włączeniu klawiatury pierwsza pozycja w jej ustawieniach to **Jak używać klawiatury brajlowskiej**. Pokazuje krok 3.

Od Androida 11 możesz przejść na klawiaturę brajlowską z dowolnej klawiatury poleceniem **Włącz klawiaturę brajlowską** z grupy **Brajl** w ustawieniach **Polecenia**. Od Androida 13 polecenie najpierw włącza klawiaturę brajlowską, jeśli jest wyłączona. Domyślnie stuknij dwa razy dwoma palcami i przytrzymaj je po drugim stuknięciu. Zobacz [](#commands).

Przy pierwszym otwarciu klawiatury uruchamia się samouczek. Na pierwszym ekranie możesz wybrać **Pomiń samouczek**, żeby od razu zacząć pisać.

#### Ułóż urządzenie do pisania {#braille-keyboard-hold}

Otwórz **Brajl** > **Klawiatura brajlowska** > **Układ**.

- **Dostosuj do swojego sposobu trzymania urządzenia** wybiera tryb zależnie od ułożenia. Unieś urządzenie ekranem od siebie albo połóż na stole. To ustawienie domyślne na telefonach.
- W **Tryb Ekran odsunięty** trzymaj ekran od siebie. Pisz palcami obu dłoni przy krawędziach z tyłu.
- W **Tryb na stole** połóż urządzenie płasko przed sobą. Ten układ jest domyślny na tabletach.
- W **Tryb tabliczki i rylca** trzymaj urządzenie pionowo ekranem do siebie albo połóż je płasko. Punkty są w dwóch kolumnach na ekranie: 4, 5 i 6 po lewej, a 1, 2 i 3 po prawej, od góry do dołu, tak jak pisze się komórkę tabliczką i rylcem. W brajlu ośmiopunktowym punkt 8 jest pod punktem 6, a punkt 7 pod punktem 3.
- **Odwrócony tryb tabliczki i rylca** działa tak samo jak tryb tabliczki i rylca, ale 1, 2 i 3 są po lewej, a 4, 5 i 6 po prawej, tak jak czyta się komórkę.

W obu trybach tabliczki i rylca punkty zostają tam, gdzie są narysowane na wyświetlanym ekranie: nie obracają się z urządzeniem, kalibracja i śledzenie punktów ich nie przesuwają, a przesunięcia działają w kierunku widocznym na ekranie. Komórki są budowane punkt po punkcie, a klawiatura używa gestów jednej ręki; zobacz [](#braille-keyboard-type).

SandFly utrzymuje punkty pod palcami niezależnie od tego, jak trzymasz urządzenie, przy włączonym i wyłączonym autoobrocie. Zobacz [](#braille-keyboard-orientation).

#### Pisz brajlem {#braille-keyboard-type}

Dotknij jednocześnie punktów znaku i unieś palce. SandFly wpisze znak i odczyta go zgodnie z ustawieniem **Pisanie** > **Echo klawiatury** > **Klawiatura brajlowska**.

W ustawieniach **Brajl** > **Klawiatura brajlowska** opcja **Uwzględniaj wszystkie naciśnięte punkty** jest domyślnie włączona. Do wpisywanej komórki wlicza się wtedy każdy dotknięty punkt, nawet jeśli uniesiesz z niego palec przed dotknięciem pozostałych.

Gdy w ustawieniach **Brajl** > **Klawiatura brajlowska** opcja **Rozdzielaj nakładające się kombinacje punktów** jest włączona, możesz położyć palce następnej komórki, zanim uniesiesz wszystkie palce poprzedniej: palec położony po uniesieniu któregoś palca komórki zaczyna następną komórkę, a poprzednia zostaje wpisana, gdy uniesiesz jej ostatni palec. Przy włączonej opcji **Uwzględniaj wszystkie naciśnięte punkty** następną komórkę zaczyna tylko palec położony na punkcie, którego użył uniesiony palec komórki; pozostałe palce nadal należą do komórki. Komórki, których wszystkie palce są w tej samej chwili na ekranie, stają się jedną komórką. Opcja jest domyślnie włączona.

Gdy w **Brajl** > **Klawiatura brajlowska** włączona jest opcja **Tworzenie komórek po jednym punkcie**, dotknięcie dodaje swoje punkty do komórki zamiast ją wpisywać, a SandFly wypowiada punkty, np. „punkty 1 4”. Ponowne dotknięcie punktu usuwa go. Przesuń w prawo, domyślny gest spacji, aby wpisać komórkę; bez punktów wpisuje on spację. Przesuń w lewo, domyślny gest usuwania, aby wyczyścić komórkę; SandFly mówi „Brak punktów”. Każdy inny gest najpierw wpisuje komórkę. Domyślnie opcja jest wyłączona. W trybach tabliczki i rylca komórki są zawsze budowane w ten sposób.

W trybie tabliczki i rylca albo przy włączonej opcji **Tworzenie komórek po jednym punkcie** klawiatura używa gestów z ekranu **Brajl** > **Klawiatura brajlowska** > **Gesty jedną ręką** zamiast pozostałych gestów, bo na ekranie jest tylko jedna ręka. Na początku są to domyślne przesunięcia jednym, dwoma i trzema palcami. Przesunięcia czterema palcami w górę, w dół, w prawo i w lewo przełączają na następną tablicę brajlowską, przełączają na następny tryb brajla, włączają lub wyłączają dyktowanie i wyszukują emoji. Pozostałe działania gestów z przytrzymanymi punktami, np. przechodzenie o słowo lub wiersz, zaznaczanie, wycinanie, kopiowanie i wklejanie, nie są przypisane: przypisz je na ekranie **Gesty jedną ręką**, który przyjmuje przesunięcia maksymalnie czterema palcami.

Klawiatura brajlowska ma własne gesty. Najczęściej używane gesty domyślne:

| Gest | Działanie domyślne |
| --- | --- |
| Przesuń palcem w prawo | Wstaw spację |
| Przesuń palcem w lewo | Usuń znak |
| Przesuń palcem w górę | Cofnij kursor |
| Przesuń palcem w dół | Przesuń kursor do przodu |
| Przesuń dwoma palcami w prawo | Wstaw nowy wiersz |
| Przesuń dwoma palcami w lewo | Usuń słowo |
| Przesuń dwoma palcami w górę | Prześlij tekst |
| Przesuń dwoma palcami w dół | Schowaj klawiaturę |
| Przesuń trzema palcami w górę | Otwórz pomoc i pozostałe opcje |
| Przesuń trzema palcami w dół | Przełącz na następną klawiaturę |
| Przesuń trzema palcami w prawo lub w lewo | Wybierz następną lub poprzednią jednostkę nawigacji |

Przytrzymaj punkt 4, 5 lub 6 i przesuń palcem w górę lub w dół, żeby poruszać się między wierszami, słowami lub znakami albo zaznaczać tekst. Przytrzymanie punktu 4 i przesunięcie trzema palcami pozwala wycinać, kopiować, wklejać i zaznaczać cały tekst, a przytrzymanie punktu 4 i przesunięcie w prawo włącza lub wyłącza dyktowanie. Zobacz [](#braille-keyboard-dictate). Przytrzymanie punktów 4, 5 i 6 i przesunięcie uruchamia te działania:

| Przytrzymaj punkty 4, 5 i 6, a potem przesuń palcem | Działanie |
| --- | --- |
| W górę | Zablokuj lub odblokuj orientację |
| W dół | Przejdź do następnej tabeli brajlowskiej |
| W prawo | Wyszukaj emotikony |
| W lewo | Przejdź do następnego trybu brajla |

Przytrzymanie punktów 5 i 6 i przesunięcie przechodzi po podpowiedziach autouzupełniania aplikacji lub podpowiedziach słów. Zobacz [](#braille-keyboard-suggestions).

W każdym geście z przytrzymaniem możesz użyć odpowiadających punktów drugiej ręki, na przykład 1, 2 i 3 zamiast 4, 5 i 6. Ruch może odchylać się od pionu lub poziomu o około 35 stopni.

Przesuń trzema palcami w górę, żeby otworzyć **Opcje klawiatury brajlowskiej**. Możesz wybrać **Przełącz na następny język** albo zmienić stopień brajla. W tym samym menu są **Zmień pozycje punktów**, **Przejrzyj gesty**, **Otwórz samouczek** i **Ustawienia**.

W polach bez własnej czynności lub z czynnością wysyłania, np. w polach wiadomości w Telegramie, WhatsAppie i Wiadomościach, **Prześlij tekst** naciska przycisk wysyłania obok pola. Przy włączonej opcji **Pozostaw klawiaturę otwartą po wysłaniu** klawiatura brajlowska pozostaje otwarta dla następnej wiadomości. W innych polach albo gdy nie ma przycisku wysyłania **Prześlij tekst** wykonuje czynność pola, np. wyszukiwanie lub przejście dalej, albo naciska Enter i chowa klawiaturę brajlowską, aby fokus mógł przejść dalej.

Jeśli przed otwarciem klawiatury przejdziesz na inny element, SandFly przed każdym poleceniem wróci fokusem do pola tekstowego. Dzięki temu ruch kursora i edycja nadal dotyczą tego pola.

#### Zmień gesty klawiatury brajlowskiej {#braille-keyboard-gestures}

1. Otwórz **Brajl** > **Klawiatura brajlowska** > **Gesty**.
2. Wybierz grupę **Ustawienia podstawowe**, **Ruch kursora**, **Zaznaczanie i edycja tekstu** lub **Korekta**.
3. Wybierz działanie, a następnie **Zmień gest**, **Przywróć domyślne** albo **Usuń gest**.
4. Po wybraniu **Zmień gest** otworzy się klawiatura brajlowska. Wykonaj nowy gest dwa razy. Żeby anulować zmianę, przesuń dwoma palcami w dół.
5. W kolejnym oknie wybierz **Używaj gestu w odbiciu lustrzanym**, żeby przypisać to samo działanie drugiej ręce. Wybierz **Pomiń**, jeśli wystarczy Ci wykonany gest.

Jeśli gest ma już inne przypisanie, SandFly odczyta nazwę tego działania. Powtórz gest, żeby je zastąpić. **Zresetuj wszystkie gesty** przywraca domyślne przypisania całej klawiatury.

#### Dopasuj położenie punktów {#braille-keyboard-dot-positions}

Podczas dopasowania SandFly umieszcza punkty tam, gdzie oprzesz palce. Każdy układ ma osobny zestaw zapisanych pozycji.

- Przytrzymaj sześć palców na ekranie przez 2 sekundy. Przy brajlu ośmiopunktowym użyj ośmiu palców.
- Możesz też wybrać **Zmień pozycje punktów** w menu **Opcje klawiatury brajlowskiej**. Wykonaj kroki wyświetlane kolejno dla każdej ręki.
- W ustawieniach **Brajl** > **Klawiatura brajlowska** jest też opcja **Zmień pozycje punktów jedną ręką, a potem drugą**. Przytrzymaj trzy palce jednej ręki przez co najmniej 0,4 sekundy. Dołóż trzy palce drugiej ręki i pozostaw wszystkie nieruchomo przez 0,65 sekundy. Możesz zacząć dowolną ręką. Przy brajlu ośmiopunktowym użyj po cztery palce każdej ręki. Jeśli przyłożysz sześć palców jednocześnie albo uniesiesz je za wcześnie, wpiszesz komórkę. Opcja jest domyślnie włączona, ale żeby z niej skorzystać, wyłącz **Uwzględniaj wszystkie naciśnięte punkty**.

Domyślna opcja **Dostosowuj położenie punktów podczas pisania** stopniowo dopasowuje punkty do zmieniającego się ułożenia dłoni. Zapisane pozycje obowiązują też przy kolejnym otwarciu klawiatury.

- Dotyk przesuwa punkt, gdy palec trafia wyraźnie bliżej niego niż pozostałych punktów. Jeśli niechcący wpisujesz już sąsiedni punkt, dopasuj położenie od nowa.
- Punkty pozostają na ekranie, w tej samej kolejności i co najmniej o szerokość jednego punktu od siebie.
- Punkty przesuwają się podczas wpisywania komórek. Gesty, przytrzymania i samouczek ich nie zmieniają.

#### Jak punkty podążają za urządzeniem {#braille-keyboard-orientation}

Przez cały czas, gdy ekran jest włączony, SandFly rejestruje ostatnie ułożenie uniesionego urządzenia. Działa to podobnie do automatycznego obrotu ekranu.

- W trybie z ekranem od siebie punkty obracają się razem z urządzeniem.
- Po położeniu urządzenia na stole punkty zachowują ułożenie z chwili, gdy trzymałeś je w rękach. Dotyczy to również ułożenia sprzed otwarcia klawiatury. Możesz obrócić punkty, obracając urządzenie na stole.
- Na telefonie punkty obracają się, gdy przeniesiesz gniazdo ładowania z jednej strony na drugą. Po ćwierćobrocie pomiędzy tymi pozycjami usłyszysz „Gniazdo ładowania skierowane do Ciebie” albo „Gniazdo ładowania skierowane od Ciebie”.
- Na tablecie i rozłożonym telefonie punkty obracają się co ćwierć obrotu. Możesz też ułożyć urządzenie do góry nogami.

Przy zmianie trybu lub po każdym obrocie SandFly odczytuje położenie gniazda ładowania. Możesz na przykład usłyszeć „Tryb na stole. Gniazdo ładowania po lewej”.

Żeby zablokować ułożenie punktów, przytrzymaj punkty 4, 5 i 6 i przesuń palcem w górę. Usłyszysz „Orientacja zablokowana”. Powtórz gest, żeby zdjąć blokadę. Blokada działa osobno dla każdego rozmiaru ekranu i trybu. Możesz więc wybrać inne ułożenie przy złożonym i rozłożonym telefonie.

Blokady możesz też ustawić w **Brajl** > **Klawiatura brajlowska** > **Blokada orientacji w trybie z ekranem od siebie** i **Blokada orientacji w trybie na stole**: **Bez blokady** albo strona gniazda ładowania, np. **Gniazdo ładowania po lewej**. Na telefonie gniazdo może być po lewej lub po prawej. Na tablecie może też być skierowane w dół lub w górę w trybie z ekranem od siebie oraz do Ciebie lub od Ciebie w trybie na stole. Tablet, którego naturalna orientacja jest pozioma, zamiast tego wyświetla obroty ekranu, np. **Obrót ekranu o 90°**. Ustawienia zmieniają blokady dla używanego rozmiaru ekranu, złożonego lub rozłożonego. Gest zmienia te same blokady.

Jeśli odkładasz telefon na stół, SandFly przyjmuje, że ekran był skierowany do Ciebie. Wyjątkiem jest sytuacja, gdy wcześniej pisałeś z ekranem od siebie. Tablet lub rozłożony telefon w pionie jest traktowany jako skierowany do Ciebie, a w poziomie jako skierowany od Ciebie. Jeśli trzymasz tablet w poziomie przed sobą, wyłącz **Brajl** > **Klawiatura brajlowska** > **Uniesiony tablet ekranem od siebie**. Wtedy klawiatura będzie używać układu stołowego z kciukami przy dolnej krawędzi, niezależnie od tego, jak obrócisz trzymany tablet. Opcja jest domyślnie włączona. Znajdziesz ją również w grupie **Wyświetlanie** na ekranie **Sterowanie czytaniem**.

Warto pamiętać o kilku szczegółach.

- Jeśli od włączenia ekranu telefon leżał płasko, ułożenie punktów wynika z obrotu ekranu. Przy wyłączonym autoobrocie SandFly przyjmuje, że gniazdo ładowania jest po lewej. Możesz skorygować pozycję, obracając telefon na stole lub blokując orientację.
- Jeśli trzymasz telefon ekranem od siebie i odłożysz go bez pisania, punkty ułożą się tak, jak przy ekranie skierowanym do Ciebie. Żeby zachować ułożenie, zablokuj orientację przed odłożeniem telefonu.
- Obracanie punktów na stole wymaga czujnika wektora obrotu do gier. Na urządzeniu bez takiego czujnika punkty nadal podążają za pozycją trzymanego urządzenia.
- Śledzenie ułożenia korzysta z akcelerometru przez cały czas, gdy ekran jest włączony.

#### Ignorowane krawędzie {#braille-keyboard-ignored-edges}

Aby dłonie trzymające urządzenie nie wpisywały punktów, ustaw szerokość każdej krawędzi klawiatury brajlowskiej w grupie **Ignorowane krawędzie** w **Brajl** > **Klawiatura brajlowska**: **Górna krawędź**, **Dolna krawędź**, **Lewa krawędź** i **Prawa krawędź**, od **Wyłączone** do 3 cm. Palec położony w tej odległości od krawędzi jest ignorowany do chwili uniesienia, nawet jeśli przesunie się w głąb ekranu: nie wpisuje punktów, nie wykonuje gestu i nie liczy się do palców gestu, przytrzymania ani dopasowania położenia punktów. Pozostałe palce piszą jak zwykle. Domyślnie wszystkie cztery są wyłączone.

Krawędzie są nazwane według tego, jak trzymasz urządzenie, tak samo jak przesunięcia: górna krawędź to ta, w której stronę prowadzi przesunięcie w górę.

- W trybie z ekranem od siebie lewa krawędź jest po Twojej lewej stronie, gdy trzymasz urządzenie, czyli po prawej stronie ekranu widzianego od przodu.
- W trybie na stole dolna krawędź jest najbliżej Ciebie.
- W trybach tabliczki i rylca krawędzie to krawędzie wyświetlanego ekranu.
- Gdy punkty obracają się z urządzeniem, krawędzie obracają się razem z nimi.

Szerokości, które razem zajmują całą szerokość lub całą wysokość klawiatury, nie są stosowane.

#### Języki brajla {#braille-keyboard-languages}

- W **Języki** znajdują się tabele używane przez klawiaturę brajlowską i monitory. Wybierz **Dodaj język**, żeby dodać kolejną. Przy dodawaniu japońskiego SandFly pobiera słownik o rozmiarze około 15 MB. Tabela **rumuński** używa integralnego brajla sześciopunktowego. Punkty 4 i 6 oznaczają wielką literę, 5 i 6 całe słowo wielkimi literami, 3, 4, 5 i 6 znak liczby, a 2, 3, 5 i 6 nawias. Tabela używa znaków UEB dla działań matematycznych. **Rumuński, brajl komputerowy 8-punktowy** zapisuje każdy znak w jednej ośmiopunktowej komórce. **indonezyjski** jest zgodny z indonezyjskim standardem, a jego brajlem skrótowym jest Tusing: punkt 6 oznacza wielką literę, punkty 3, 4, 5 i 6 znak liczby, punkt 2 separator tysięcy, a punkty 4 i 6 przecinek dziesiętny. **afrikaans** jest zgodny z Unified Braille Code Republiki Południowej Afryki: brajl integralny to UEB stopnia 1, a brajl skrótowy ma skróty języka afrikaans. **gruziński** to integralny brajl sześciopunktowy ze znakiem liczby z punktów 3, 4, 5 i 6. Na końcu listy **Dodaj język** > **Brajl Unicode** są tabele **Brajl Unicode** i **Brajl 8-punktowy Unicode**. Każdą komórkę wpisują jako odpowiadający jej znak Unicode, na przykład ⠞ dla punktów 2, 3, 4 i 5. Spacja to pusta komórka brajlowska U+2800, którą SandFly odczytuje jako „pusta komórka brajlowska”. Tych tabel można używać tylko do pisania. Nie można ich wybrać w opcji **Preferowany język czytania** monitorów brajlowskich.
- **Preferowany język wpisywania** ustawia tabelę używaną po otwarciu klawiatury.
- W opcji **Preferowany tryb brajla** wybierz **Brajl skrótowy** lub domyślny **Brajl integralny**.

Żeby przejść do kolejnej tabeli podczas pisania, przytrzymaj punkty 4, 5 i 6 i przesuń palcem w dół. SandFly odczyta język i ostatnio używany dla niego stopień brajla. Jeżeli masz profil głosowy w danym języku, SandFly wybierze pierwszy z listy. W pozostałych przypadkach wybierze **Domyślny profil głosowy SandFly**. Przy przejściu na brajl Unicode głos się nie zmienia. Zobacz [](#speech).

**Brajl** > **Klawiatura brajlowska** > **Języki** > **Zaimportowane tabele** zawiera tabele brajlowskie liblouis zaimportowane z plików oraz dołączane przez nie pliki. Każda tabela jest językiem klawiatury brajlowskiej i monitorów brajlowskich.

1. Wybierz **Importuj z pliku**.
2. Zaznacz tabelę, plik `.ctb`, `.utb` lub `.tbl`, razem z plikami `.cti`, `.uti` i `.dis`, które dołącza i które nie są wbudowanymi tabelami liblouis.

Przed zaimportowaniem plików SandFly kompiluje każdą tabelę w liblouis. Jeśli tabela dołącza plik, którego brakuje lub którego nie da się skompilować, nie importuje żadnego z nich. Nowa zaimportowana tabela zostaje dodana do **Języki**. Aby dodać ją ponownie po usunięciu, wybierz **Dodaj język** > **Zaimportowane tabele**. Zaimportowanie pliku o nazwie już zaimportowanego pliku zastępuje go. Plik może mieć najwyżej 4 MB. Łącznie może być najwyżej 30 tabel, 200 plików i 32 MB. Tabela, której kompilacja w liblouis trwa dłużej niż 2 minuty, nie zostaje zaimportowana. Duża tabela może się kompilować minutę lub dłużej, gdy klawiatura brajlowska lub monitor brajlowski użyje jej pierwszy raz po uruchomieniu SandFly. Aby usunąć tabelę lub plik, wybierz go, a następnie **Usuń**.

Nazwą tabeli jest jej wiersz `#-display-name:`, a jeśli go nie ma, nazwa pliku bez rozszerzenia. Tabela z `#+dots: 8` używa klawiatury ośmiopunktowej, tabela z `#+contraction: full` lub `#+contraction: partial` jest wpisywana jako brajl skrótowy, a tabela z `#+language:` zmienia język głosu i klawiatury tak jak inne tabele. Zaimportowane tabele nie są częścią kopii zapasowych ustawień.

#### Dodaj własne znaki {#braille-keyboard-custom-characters}

Otwórz **Brajl** > **Klawiatura brajlowska** > **Własne znaki brajlowskie**. Możesz przypisać wybraną komórkę do znaku lub tekstu w jednej tabeli. Wpis ma pierwszeństwo przed zwykłymi regułami tabeli przy pisaniu i wyświetlaniu. Obowiązuje zarówno na klawiaturze, jak i na monitorze brajlowskim.

1. Wybierz **Dodaj znak**.
2. Wpisz **Znak lub tekst**.
3. W polu **Punkty** wpisz punkty każdej komórki. Jeśli komórek jest więcej, oddziel je łącznikiem, na przykład `456-2356`. Dla jednej komórki wpisz na przykład `2356`.
4. Wybierz **Tabela brajlowska**.

Jeśli dodasz ten sam znak w tej samej tabeli, nowy wpis zastąpi poprzedni. Pierwszeństwo nadal mogą mieć reguły obejmujące więcej komórek, na przykład skróty, oraz reguły dotyczące znaków wewnątrz liczb. **Eksportuj do pliku** i **Importuj z pliku** zapisują lub wczytują listę. Zobacz [](#api-item-files).

#### Wyszukaj emotikony {#braille-keyboard-emoji}

1. Przytrzymaj punkty 4, 5 i 6 i przesuń palcem w prawo.
2. Wpisz słowa z nazwy emotikonu brajlem integralnym w języku klawiatury. SandFly czyta każdy znak, pierwszy wynik zawierający wszystkie wpisane słowa i liczbę wyników. Jeśli po dodaniu znaku brakuje dopasowań, znak zostaje pominięty.
3. Przesuń palcem w dół lub w górę, żeby usłyszeć następny lub poprzedni wynik. Ruch w prawo wstawia spację, a w lewo usuwa znak.
4. Przesuń dwoma palcami w prawo, żeby wstawić emotikon. Wyszukiwanie pozostanie otwarte, więc możesz wstawić kolejny.

Każdy inny gest zamyka wyszukiwanie. Nazwy pochodzą z Unicode CLDR dla języka używanej tabeli. Jeśli nie ma ich w tym języku, dostępne są nazwy angielskie. Wyszukiwanie pomija warianty odcienia skóry i pokazuje najwyżej 100 wyników.

#### Dyktuj {#braille-keyboard-dictate}

1. Przytrzymaj punkt 4 i przesuń palcem w prawo. Odtwarza się sygnał i zaczyna się nagrywanie.
2. Mów.
3. Ponownie przytrzymaj punkt 4 i przesuń palcem w prawo. Odtwarza się drugi sygnał, a SandFly wpisuje tekst w miejscu kursora, za dotychczas wpisanym brajlem.

Klawiatura brajlowska pozostaje otwarta. Dyktowanie używa ustawień z **Pisanie** > **Dyktowanie**. Zobacz [](#typing-dictate). Aby zmienić gest, otwórz **Brajl** > **Klawiatura brajlowska** > **Gesty** > **Ustawienia podstawowe** > **Dyktuj**.

#### Podpowiedzi autouzupełniania {#braille-keyboard-suggestions}

Niektóre aplikacje pokazują podpowiedzi do wpisywanego tekstu, np. kontakty filtrowane według nazwy wpisanej w polu odbiorcy w Wiadomościach, listę rozwijaną pola albo podpowiedzi autouzupełniania i datalist na stronach internetowych. Klawiatura brajlowska je zasłania, dlatego ma do nich gesty:

| Gest | Działanie |
| --- | --- |
| Przytrzymaj punkty 5 i 6, przesuń palcem w dół | Następna podpowiedź autouzupełniania |
| Przytrzymaj punkty 5 i 6, przesuń palcem w górę | Poprzednia podpowiedź autouzupełniania |
| Przytrzymaj punkty 5 i 6, przesuń palcem w prawo | Wybierz podpowiedź autouzupełniania |

Gesty następnej i poprzedniej podpowiedzi odczytują podpowiedź. Na pierwszej lub ostatniej podpowiedzi SandFly odczytuje ją ponownie. **Wybierz podpowiedź autouzupełniania** wpisuje do pola dotychczas wpisany brajl, klika podpowiedź, do której przeszedłeś, albo pierwszą, i odczytuje ją. Gdy nie ma podpowiedzi, SandFly mówi „Brak podpowiedzi autouzupełniania”. Przytrzymanie punktów 2 i 3 działa tak samo.

Gdy w **Brajl** > **Klawiatura brajlowska** jest włączona opcja **Podpowiedzi słów**, te same gesty przechodzą po podpowiedziach słów tam, gdzie aplikacja nie pokazuje podpowiedzi autouzupełniania: poprawkach i dłuższych słowach dla wpisywanego słowa, np. „klawiatura” dla „klaw”, z list słów klawiatury SandFly. **Wybierz podpowiedź autouzupełniania** wpisuje do pola dotychczas wpisany brajl, wstawia w miejsce słowa podpowiedź, do której przeszedłeś, albo pierwszą, ze spacją po niej, i odczytuje ją. Tam, gdzie aplikacja pokazuje podpowiedzi autouzupełniania, gesty przechodzą po nich. **Podpowiedzi słów** są domyślnie wyłączone.

Gdy w **Brajl** > **Klawiatura brajlowska** jest też włączona opcja **Podpowiedzi następnego słowa**, po słowie i spacji albo na początku zdania gesty przechodzą po słowach, które najprawdopodobniej będą następne, np. „ci” po „dziękuję”, a **Wybierz podpowiedź autouzupełniania** wpisuje słowo ze spacją po nim. Wymaga to modelu kontekstu języka, który jest częścią pobranego słownika: ustaw **Pisanie** > **Pisownia** > **Sprawdzanie pisowni** na **Pobrany słownik** i wybierz **Pobierz słownik**. **Podpowiedzi następnego słowa** są domyślnie wyłączone.

Podpowiedzi słów używają listy słów języka pisania brajlem albo opcji **Język listy słów**, jeśli to ten sam język, np. angielski (Wielka Brytania) przy Unified English Braille. Języki pisania brajlem bez listy słów nie mają podpowiedzi słów. Obowiązują ustawienia sprawdzania pisowni z **Pisanie** > **Pisownia**. Podpowiedzi słów nie są używane w polach haseł, adresów e-mail, adresów stron i liczb ani w polach oznaczonych jako bez podpowiedzi. Zobacz [](#keyboards-word-suggestions).

Gdy podczas pisania zmienia się liczba podpowiedzi, SandFly ją podaje, np. „3 podpowiedzi autouzupełniania”. Aby to wyłączyć, wyłącz **Brajl** > **Klawiatura brajlowska** > **Podawaj liczbę podpowiedzi autouzupełniania**. Domyślnie opcja jest włączona.

Jako podpowiedzi SandFly traktuje wyskakujące okno nad aplikacją, np. listę rozwijaną, a jeśli go nie ma, pierwszą listę za polem tekstowym w jego oknie. Dostępne są tylko podpowiedzi widoczne na ekranie. Podana liczba może obejmować podpowiedzi znajdujące się niżej na liście. Aby zmienić gesty, otwórz **Brajl** > **Klawiatura brajlowska** > **Gesty** > **Ustawienia podstawowe**.

#### Pozostałe ustawienia klawiatury {#braille-keyboard-settings}

W **Brajl** > **Klawiatura brajlowska** znajdziesz też te opcje.

- **Zamień miejscami lewe i prawe punkty brajlowskie** zamienia miejscami punkty 1, 2 i 3 z punktami 4, 5 i 6. Opcja jest domyślnie wyłączona.
- **Zamień górne i dolne punkty** zamienia punkt 1 z 3, a punkt 4 z 6. Opcja jest domyślnie wyłączona. Możesz ustawić obie zamiany naraz.
- **Dźwięki pisania** odtwarza dźwięk przy wpisaniu znaku oraz osobne dźwięki dla spacji, usuwania i nowego wiersza. Używa głośności dźwięków SandFly. Możesz zmienić dźwięki za pomocą motywu. Opcja jest domyślnie wyłączona. Zobacz [](#sound).
- **Odczytuj komunikat „Przesyłanie tekstu”** odczytuje ten komunikat, gdy przesyłasz tekst gestem dwóch palców w górę. Opcja jest domyślnie włączona.
- **Pozostaw klawiaturę otwartą po wysłaniu** pozostawia klawiaturę brajlowską otwartą, gdy **Prześlij tekst** naciśnie przycisk wysyłania obok pola. Po wyłączeniu klawiatura chowa się po każdym **Prześlij tekst**. Opcja jest domyślnie wyłączona.
- **Podawaj liczbę podpowiedzi autouzupełniania** odczytuje liczbę podpowiedzi autouzupełniania aplikacji, gdy się zmienia. Opcja jest domyślnie włączona. Zobacz [](#braille-keyboard-suggestions).
- **Podpowiedzi słów**: gesty podpowiedzi autouzupełniania przechodzą po poprawkach i dłuższych słowach dla wpisywanego słowa tam, gdzie aplikacja nie pokazuje podpowiedzi. Opcja jest domyślnie wyłączona. Zobacz [](#braille-keyboard-suggestions).
- **Podpowiedzi następnego słowa**: przy włączonej opcji **Podpowiedzi słów** gesty po słowie i spacji przechodzą po słowach, które prawdopodobnie będą następne. Opcja jest domyślnie wyłączona. Zobacz [](#braille-keyboard-suggestions).
- **Wróć do poprzedniej klawiatury** przełącza na klawiaturę używaną wcześniej, gdy ukryjesz klawiaturę brajlowską gestem **Ukryj klawiaturę** lub opuścisz jej pole tekstowe. **Przełącz na następną klawiaturę** również do niej wraca. **Prześlij tekst**, wyłączenie ekranu i obrót ekranu nie zmieniają klawiatury. Klawiaturę brajlowską otworzysz ponownie poleceniem **Włącz klawiaturę brajlowską**. Opcja nie działa, gdy jest podłączony monitor brajlowski. Domyślnie jest wyłączona.
- **Wielkie litery na początku zdań** zmienia pierwszą literę na wielką na początku pola, w nowym wierszu i po kropce, pytajniku lub wykrzykniku, jeśli po znaku jest spacja. Nie zmienia haseł, adresów e-mail, adresów stron ani pól liczbowych. Opcja jest domyślnie wyłączona.

Klawiatura brajlowska korzysta z tych samych wibracji co reszta SandFly. Przy przesłaniu tekstu poczujesz taką wibrację jak przy ukryciu lub zmianie klawiatury. Usunięcie znaku ma własną wibrację. Przy próbie usunięcia znaku w pustym polu wibracja jest delikatna i stopniowo zanika.

Gdy klawiatura brajlowska jest widoczna, gesty uruchamiają tylko polecenia, które nie otwierają okna, np. nawigację, sterowanie czytaniem i **Dyktuj**, aby nad klawiaturą nie otworzyło się okno. Polecenia brajlowskie nadal otwierają się nad nią. Zobacz [](#braille-commands).

### Polecenia brajlowskie {#braille-commands}

Możesz uruchamiać polecenia SandFly, wpisując komórki tak samo jak na klawiaturze brajlowskiej. Z tego samego ekranu możesz wyszukać aplikację po nazwie, znaleźć tekst na ekranie lub przejść do klawiatury brajlowskiej. Polecenia brajlowskie wymagają Androida 11 lub nowszego. Na zegarkach są niedostępne.

#### Wykonaj polecenie brajlowskie {#braille-commands-use}

Możesz otworzyć polecenia na dwa sposoby.

- Uruchom **Polecenia brajlowskie** z grupy **Brajl** w ustawieniach **Polecenia**. Domyślnie do tego polecenia nie jest przypisany gest. Zobacz [](#commands).
- Na klawiaturze brajlowskiej przytrzymaj punkty 4, 5 i 6 i przesuń palcem w lewo.

Usłyszysz sygnał, a potem „Polecenia brajlowskie” i nazwę używanego profilu. Punkty zajmą ekran w takim samym układzie jak na klawiaturze brajlowskiej. Wpisz komórkę, żeby uruchomić polecenie. Jeśli nie ma przypisania, SandFly powie „Brak polecenia dla” i odczyta punkty.

Po wykonaniu polecenia punkty pozostają na ekranie. Zamkniesz je, przesuwając dwoma palcami w dół. Znikną również po wygaszeniu ekranu lub otwarciu menu albo okna dialogowego SandFly. Na ekranie blokady polecenia nie są wyświetlane.

Przytrzymaj punkty 4, 5 i 6 i przesuń palcem w lewo, żeby przejść do następnego trybu. Z poleceń przejdziesz do wyszukiwania aplikacji. Kolejne wykonanie gestu wróci do poleceń, a jeśli edytujesz pole tekstowe, otworzy klawiaturę brajlowską. Jeśli otworzysz pole tekstowe z poziomu poleceń, pojawi się klawiatura. Polecenia wrócą po jej zamknięciu.

Domyślne komórki:

| Punkty | Polecenie domyślne |
| --- | --- |
| 4 | **Następny element** |
| 1 | **Poprzedni element** |
| 5 i 6 | **Następny element sterowania czytaniem** |
| 2 i 3 | **Poprzedni element sterowania czytaniem** |
| 5 | **Przenieś element sterowania czytaniem w dół lub do przodu** |
| 2 | **Przenieś element sterowania czytaniem w górę lub do tyłu** |
| 3 i 6 | **Aktywuj** |
| 1 i 2 | **Wstecz** |
| 1, 2 i 5 | **Ekran główny** |
| 1, 2 i 4 | **Znajdź tekst** |
| 1, 2, 4 i 6 | **Znajdź następne wystąpienie tekstu** |
| 1, 3, 4 i 5 | **Znajdź poprzednie wystąpienie tekstu** |
| 1, 2, 3 i 5 | **Przegląd SandFly** |
| 1, 2, 3, 4 i 5 | **Szybkie ustawienia** |
| 2, 3, 4 i 5 | **Przejdź do pierwszego elementu na ekranie** |
| 1 i 5 | **Przejdź do ostatniego elementu na ekranie** |
| 1, 3 i 4 | **Otwórz menu SandFly** |

#### Znajdź aplikację {#braille-commands-apps}

Wpisz nazwę aplikacji brajlem integralnym w języku klawiatury. Pasuje każda aplikacja, której nazwa lub dowolne słowo w nazwie zaczyna się od wpisanych liter. SandFly poda pierwszą z nich oraz jej pozycję na liście wyników. Usłyszysz na przykład „Kalendarz, 1 z 3”. Jeśli po wpisaniu komórki nie ma dopasowań, SandFly ją pominie i poinformuje o braku wyników.

- Przesuń palcem w dół lub w górę, żeby przejść do kolejnego lub poprzedniego wyniku.
- Przesuń palcem w lewo, żeby usunąć ostatnią komórkę, albo dwoma palcami w lewo, żeby wyczyścić cały wpis.
- Przesuń dwoma palcami w górę, żeby otworzyć aplikację, albo trzema palcami w górę, żeby otworzyć ją na podzielonym ekranie. Jeśli wyszukiwanie zostało otwarte z poleceń brajlowskich, polecenia znów pojawią się nad aplikacją.
- Przytrzymaj punkty 4, 5 i 6 i przesuń palcem w dół, żeby przejść do następnego języka klawiatury brajlowskiej, tak jak na klawiaturze brajlowskiej. Wpisane dotąd komórki zostają wyczyszczone.
- Przesuń dwoma palcami w dół, żeby zamknąć wyszukiwanie.

Wyszukiwanie zamyka się po 15 sekundach bez dotyku. Żeby otworzyć je bezpośrednio, uruchom **Wpisz nazwę aplikacji w brajlu, aby ją otworzyć** z grupy **Czynności systemowe** w ustawieniach **Polecenia**. Wpisywanie nazwy aplikacji na klawiaturze fizycznej opisuje [](#keyboards-app-search).

#### Znajdź tekst na ekranie {#braille-commands-find}

Polecenia **Znajdź tekst**, **Znajdź następne wystąpienie tekstu** i **Znajdź poprzednie wystąpienie tekstu** znajdziesz w grupie **Brajl** w ustawieniach **Polecenia**. Każde ma domyślnie przypisaną komórkę brajlowską.

1. Uruchom **Znajdź tekst**. Usłyszysz „Wpisz tekst do znalezienia”.
2. Wpisz szukaną treść brajlem integralnym. Przesunięcie palcem w prawo wstawia spację, a w lewo usuwa znak. Przesunięcie dwoma palcami w lewo usuwa cały wpis. Przytrzymaj punkty 4, 5 i 6 i przesuń palcem w dół, żeby przejść do następnego języka klawiatury brajlowskiej. Wpisany dotąd tekst zostaje wyczyszczony.
3. Przesuń dwoma palcami w górę lub w prawo. Fokus przejdzie na następny element zawierający szukany tekst.

Po dojściu do dołu ekranu **Znajdź tekst** kontynuuje wyszukiwanie od góry. Usłyszysz wtedy „Od początku”. **Znajdź następne wystąpienie tekstu** i **Znajdź poprzednie wystąpienie tekstu** szukają tego samego tekstu za bieżącym elementem lub przed nim. Zatrzymują się na końcu lub początku ekranu. Jeśli nie było jeszcze żadnego wyniku, działają jak **Znajdź tekst**. Przesuń dwoma palcami w dół, żeby wyjść bez szukania. Wpisany tekst jest dostępny do chwili zamknięcia poleceń brajlowskich.

#### Zmień przypisanie komórki {#braille-commands-cells}

Otwórz **Brajl** > **Polecenia brajlowskie**. Przy każdej komórce zobaczysz przypisane polecenie, na przykład „Punkty 1 2 5: Ekran główny”.

- Żeby dodać komórkę, wybierz **Dodaj polecenie brajlowskie**, a potem grupę i polecenie. Gdy pojawią się punkty, wpisz komórkę.
- Żeby zmienić komórkę, wybierz ją z listy. Użyj **Wybierz polecenie**, **Zmień komórkę brajlowską** lub **Usuń**.
- Jeśli komórka uruchamia już inne polecenie, pojawi się okno potwierdzenia. Wybierz **Zastąp**, żeby przypisać nowe polecenie.
- Gdy zmienisz przypisania, pojawi się **Przywróć domyślne**. Ta opcja przywraca domyślne przypisania komórek.

Komórkę możesz też przypisać od strony polecenia. Otwórz je w ustawieniach **Polecenia** i przejdź do części **Komórki brajlowskie**. Zobacz [](#commands).

#### Przypisania w aplikacjach i profilach {#braille-commands-profiles}

Komórka najpierw uruchamia polecenie przypisane w bieżącym profilu. Jeśli profil nie określa jej działania, obowiązuje przypisanie dla otwartej aplikacji. Gdy go nie ma, obowiązuje przypisanie domyślne.

- W **Polecenia brajlowskie w aplikacjach** wybierz **Dodaj aplikację**, wskaż aplikację i dodaj komórki tak samo jak w ustawieniach domyślnych. Opcja **Nieprzypisane** wyłącza domyślne polecenie danej komórki w tej aplikacji. **Usuń aplikację** usuwa ją z listy razem z jej przypisaniami.
- W **Profile poleceń brajlowskich** wybierz **Dodaj profil poleceń brajlowskich**, wpisz nazwę i dodaj komórki. Na ekranie profilu możesz użyć **Zmień nazwę** albo **Usuń profil poleceń brajlowskich**.
- Gdy masz co najmniej jeden profil, w **Używany profil poleceń brajlowskich** możesz wybrać profil albo **Domyślny**.

W grupie **Brajl** w ustawieniach **Polecenia** znajdziesz **Wybierz profil poleceń brajlowskich**, **Następny profil poleceń brajlowskich** i **Poprzedni profil poleceń brajlowskich**. W grupie **Profile poleceń brajlowskich** każdy profil ma własne polecenie **Użyj profilu poleceń brajlowskich**, po którym podana jest nazwa profilu. Do tych poleceń możesz przypisać gesty, klawisze lub komórki. Zobacz [](#commands).

### Monitory brajlowskie {#braille-displays}

Monitor wyświetla tekst i przekazuje naciskane klawisze. SandFly obsługuje Bluetooth, USB i monitory udostępniane przez aplikacje.

#### Podłącz monitor {#braille-displays-connect}

1. Otwórz **Brajl** > **Monitor brajlowski**.
2. Włącz **Używaj monitora brajlowskiego**. Jeśli potrzebne jest uprawnienie, na przykład **Urządzenia w pobliżu**, albo trzeba włączyć Bluetooth, na górze ekranu pojawi się wskazówka.
3. Włącz Bluetooth monitora lub podłącz go kablem USB.
4. W części **Urządzenia** wybierz monitor, a następnie **Połącz**. Jeśli nie ma go na liście, wybierz **Poszukaj nowego urządzenia**.

Podłączony monitor ma stan **Aktywne**. Jeśli można się z nim połączyć, ma stan **Zapisane, dostępne** lub **Dostępne**. Zapisane urządzenie poza zasięgiem ma stan **Zapisane**. Wybierz zapisany monitor, żeby użyć **Rozłącz** lub **Zapomnij**. Opcja **Łącz automatycznie** jest domyślnie włączona. Zapisany monitor łączy się wtedy po znalezieniu w pobliżu.

Od Androida 15 możesz też łączyć się przez Bluetooth z monitorami zgodnymi ze standardem HID dla brajla. Lista pokazuje wszystkie urządzenia Bluetooth z HID, więc może zawierać na przykład klawiatury. Przy nawiązywaniu połączenia SandFly sprawdza, czy urządzenie jest monitorem brajlowskim.

Obsługiwane są między innymi monitory EuroBraille b.note, b.note 2, b.book i b.book 2 wraz z ich klawiaturą i klawiszami nawigacji.

#### Wielowierszowe monitory brajlowskie {#braille-displays-multi-line}

SandFly używa wszystkich wierszy monitora, który ma kilka wierszy komórek.

- **Canute 360** (USB) i wielowierszowe monitory zgodne ze standardem HID dla brajla, np. Monarch: górny wiersz jest wierszem brajlowskim. Wiersze pod nim pokazują resztę elementu, a potem kolejne elementy na ekranie, każdy od nowego wiersza. Przesuwanie treści przechodzi o stronę. Gdy pokazana jest reszta elementu, przesunięcie w dół przechodzi do pierwszego elementu, którego strona nie pokazuje w całości. Na monitorze Canute klawisz po lewej stronie wiersza przechodzi do elementu w tym wierszu, a klawisz górnego wiersza aktywuje element. Back i Forward przesuwają treść, Menu aktywuje, Menu z Back lub Forward przechodzi do poprzedniego lub następnego elementu, a Refresh z Back lub Forward przechodzi na górę lub na dół strony. Help otwiera pomoc monitora brajlowskiego, a Help z Back, Menu lub Forward cofa, przechodzi do ekranu głównego lub otwiera menu SandFly. Na monitorze Canute kursor nie miga, bo jego wiersze odświeżają się powoli.
- **Dot Pad** (USB lub Bluetooth): wiersz tekstu brajlowskiego jest wierszem brajlowskim. **Obszar graficzny Dot Pad** określa, co pokazuje obszar pinów nad nim: **Tekst**, czyli resztę elementu i kolejne elementy w 7 wierszach brajla, albo **Obraz elementu z fokusem**, czyli dotykowy obraz elementu z fokusem pobrany z ekranu. Dot Pad łączy się przez Bluetooth bez parowania. Jego klawisze przesuwania przesuwają treść. Z czterech klawiszy funkcyjnych F1 i F4 przechodzą do poprzedniego i następnego elementu, F2 i F3 przesuwają treść, F1 z F4 aktywuje, a F2 z F3 cofa.

**Pokazuj następne elementy na monitorach wielowierszowych** po wyłączeniu ukrywa elementy za elementem z fokusem, więc pozostałe wiersze pokazują tylko resztę elementu. Domyślnie opcja jest włączona.

Ograniczenia: obrazy powstają z ekranu wyłącznie na podstawie kontrastu, więc zdjęcia są widoczne jako kontury i kształty. Dot Pad bez wiersza tekstu brajlowskiego używa obszaru pinów jako wierszy tekstu. Klawisze ustawiania kursora w wierszach innych niż górny działają tylko na monitorach, które je zgłaszają.

#### Ustawienia monitora {#braille-displays-settings}

Otwórz **Brajl** > **Monitor brajlowski**. W grupie **Języki i polecenia** znajdziesz następujące pozycje.

- **Języki** to tabele brajlowskie, z których korzysta również klawiatura. Zobacz [](#braille-keyboard-languages).
- **Preferowany język czytania** ustawia tabelę dla tekstu wyświetlanego na monitorze, a **Preferowany język wpisywania** wybiera tabelę dla tekstu wpisywanego na monitorze. Gdy piszesz brajlem Unicode, monitor pokazuje treść pola w języku czytania.
- **Dodatkowa tabela brajlowska** to druga tabela z listy **Języki** dla znaków, których nie definiuje tabela języka czytania, np. znaków chińskich w tekście angielskim. Pozostałe litery tego samego pisma w słowie z takim znakiem, np. w greckim słowie z akcentem, również są w niej pokazywane. Pola tekstowe, pisanie i klawiatura brajlowska używają tylko języka czytania i języka wpisywania. Domyślnie **Brak**.
- W opcji **Preferowany tryb brajla** wybierz **Brajl skrótowy** lub **Brajl integralny**.
- **Brajlowski zapis matematyczny**: **Nemeth** lub **UEB techniczny** dla równań i LaTeX na monitorze. Domyślnie **Nemeth**, gdy językiem urządzenia jest angielski (Stany Zjednoczone), w pozostałych przypadkach **UEB techniczny**. Zobacz [](#reading-math). Przechodzenie po równaniu klawiszami monitora opisuje [](#reading-math-explore).
- **Pokazuj LaTeX jako matematykę** pokazuje LaTeX w elementach, które nie są polami tekstowymi, jako brajl matematyczny, a Nemeth między wskaźnikami otwarcia i zamknięcia kodu Nemeth. Domyślnie opcja jest włączona. Po wyłączeniu monitor pokazuje znaki LaTeX.
- W **Polecenia na monitorze brajlowskim** są klawisze poszczególnych poleceń. Zobacz [](#braille-displays-keys).
- W **Elementy brajlowskie** znajdziesz skróty, którymi monitor oznacza elementy ekranu. Na przykład „btn” oznacza przycisk, a „lnk” link.
- **Ćwiczenie poleceń monitora brajlowskiego**: przy podłączonym monitorze naciśnij klawisz, żeby usłyszeć jego polecenie.

W grupie **Ogólne** są następujące ustawienia.

- **Łącz automatycznie** nawiązuje połączenie z zapisanym monitorem, gdy jest w pobliżu. Zobacz [](#braille-displays-connect).
- **Ukrywaj klawiaturę ekranową** chowa pozostałe klawiatury ekranowe, gdy monitor jest podłączony. Pasek klawiatury brajlowskiej pozostaje widoczny, bo przez nią tekst z monitora trafia do pola. Opcja jest domyślnie wyłączona.
- **Pokazuj następne elementy na monitorach wielowierszowych** i **Obszar graficzny Dot Pad**. Zobacz [](#braille-displays-multi-line).
- **Autoprzewijanie** przesuwa zawartość monitora w ustawionym tempie. Żeby je włączyć lub wyłączyć, naciśnij spację z punktami 1, 2, 4, 5 i 6. Punkt 4 wydłuża czas wyświetlania, a punkt 1 go skraca. **Automatycznie dostosowuj czas wyświetlania** uwzględnia długość tekstu. W **Domyślny czas wyświetlania** ustawisz czas podstawowy.
- W **Monitory brajlowskie z innych aplikacji** zarządzasz monitorami udostępnionymi przez aplikacje. Zobacz [](#braille-displays-other-apps).
- **Aplikacje korzystające z monitora brajlowskiego**. Zobacz [](#braille-display-for-apps).
- W **Ustawienia zaawansowane** są dodatkowe opcje monitora.
  - **Odwróć działanie przycisków przesuwania w górę i w dół** zamienia ich funkcje.
  - **Pokaż dane wyjściowe w brajlu na ekranie** włącza podgląd na ekranie.
  - W **Czas trwania wiadomości** wybierz **Krótki**, **Średni** albo **Długi**.
  - W **Kursor miga co** ustaw odstęp do 2 sekund albo wybierz **Nigdy**. Domyślny odstęp to 0,75 sekundy.
  - **Pokazuj kursor na elementach nieedytowalnych** jest domyślnie włączone.
  - **Pokaż wiadomości z urządzenia** wyświetla na monitorze między innymi powiadomienia i połączenia przychodzące.
  - **Zapisz wiadomości na urządzeniu** zachowuje ich listę. Otworzysz ją spacją z punktami 1, 3, 4, 5, 7 i 8.

Polecenie **Przejdź do ustawień monitora brajlowskiego** z grupy **Brajl** w ustawieniach **Polecenia** otwiera ten ekran. Na klawiaturze fizycznej możesz użyć skrótu **Przełączaj między trybem skrótowym (stopień 2) a integralnym (stopień 1)**, żeby zmienić stopień brajla. Skrót **Pokaż lub ukryj klawiaturę na monitorach brajlowskich** przełącza opcję **Pokaż dane wyjściowe w brajlu na ekranie**. Zobacz [](#appendix-keyboard-shortcuts).

#### Ustaw klawisze monitora {#braille-displays-keys}

1. Podłącz monitor.
2. Otwórz **Brajl** > **Monitor brajlowski** > **Polecenia na monitorze brajlowskim**.
3. Wybierz grupę, a potem polecenie.
4. Wybierz **Zmień przypisanie klawiszy**. Na monitorze naciśnij nowy klawisz lub spację z punktami. Na monitorach EuroBraille możesz też użyć klawisza Backspace z punktami.

Jeśli klawisze uruchamiają już inne polecenie, okno potwierdzenia pozwoli przenieść przypisanie. Poprzednie polecenie pozostanie bez klawiszy. **Resetuj** przywraca domyślne klawisze jednego polecenia, a **Przywróć wszystkie przypisania domyślne** przywraca je dla wszystkich poleceń.

W **Polecenia SandFly** znajdziesz polecenia dostępne z gestów, między innymi **Otwórz menu SandFly**, **Powiadomienia** i **Czytaj od góry**. Są pogrupowane tak jak w ustawieniach poleceń. Każdemu możesz przypisać klawisze monitora. **Makra** i **Skrypty** najpierw wyświetlają swoje grupy, np. każdy folder makr i każdą aplikację. Przy poleceniu bez przypisania dla podłączonego monitora pojawi się „Brak klawiszy”.

Klawisze przesuwania treści i ustawiania kursora mają stałe funkcje. Wyjątkiem są ruchy w lewo i w prawo prawym joystickiem monitorów EuroBraille oraz w lewo i w prawo panelem nawigacyjnym monitorów Orbit Reader i Orbit Writer. Punkty naciskane bez spacji nadal wpisują brajl w polu tekstowym. Enter i sam punkt 8 zaczynają nowy wiersz w polach wielowierszowych, np. polach wiadomości. W innych polach, np. polach wyszukiwania, naciskają Enter.

Na EuroBraille spacja z punktem 2, 3, 5 lub 6 oraz Backspace z punktami czekają na przypisanie polecenia. Klawisze nad komórkami ustawiają kursor lub aktywują element. Naciśnięcie prawego joysticka aktywuje element. Jego ruch w bok przesuwa treść na monitorze. Lewy joystick przesuwa po znakach w lewo lub w prawo. Ruch w górę lub w dół przechodzi po słowach.

Na monitorach Orbit Reader i Orbit Writer środek panelu nawigacyjnego aktywuje, ruch w lewo i w prawo przesuwa treść, a w górę i w dół przechodzi po wierszach. Każdy z pięciu klawiszy panelu możesz przypisać niezależnie od pozostałych klawiszy jego polecenia.

#### Monitory innych aplikacji {#braille-displays-other-apps}

Aplikacja może udostępnić monitor, z którym SandFly nie potrafi się bezpośrednio połączyć. Mogą to być na przykład klawisze i komórki wbudowane w notatnik brajlowski. SandFly korzysta z nich jak z podłączonego monitora. Można też używać urządzenia z samymi klawiszami.

Po wykryciu takiej aplikacji pojawi się okno zgody z jej nazwą. Okno informuje, że aplikacja uzyska dostęp do całej treści wyświetlanej w brajlu i będzie mogła sterować urządzeniem. Wybierz **Zezwól** lub **Nie zezwalaj**. W **Brajl** > **Monitor brajlowski** > **Monitory brajlowskie z innych aplikacji** możesz zmieniać zgodę dla każdej aplikacji z listy. Gdy taki monitor jest używany, powiadomienie podaje nazwę aplikacji.

Monitor podłączony bezpośrednio przez Bluetooth lub USB ma pierwszeństwo. Monitor z aplikacji jest używany tylko wtedy, gdy nie ma takiego połączenia.

Interfejs dla programistów opisano w [](#api-braille-display).

#### Aplikacje korzystające z monitora brajlowskiego {#braille-display-for-apps}

Aplikacja może korzystać z podłączonego monitora brajlowskiego przez własny BRLTTY, np. LinDeck, który przekazuje monitor czytnikowi ekranu swojego pulpitu Linux. Gdy aplikacja ma monitor, SandFly go nie używa, a aplikacja otrzymuje klawisze monitora tak jak BRLTTY na komputerze, z przypisaniami klawiszy własnego czytnika ekranu.

SandFly udostępnia monitor aplikacji dopiero po Twojej zgodzie. Gdy aplikacja poprosi o to pierwszy raz, SandFly pokazuje powiadomienie „Czy zezwolić aplikacji (aplikacja) na korzystanie z monitora brajlowskiego?”. Otwiera ono ostrzeżenie, że aplikacja będzie otrzymywać każdy klawisz naciśnięty na monitorze, w tym wpisywany tekst. Wybierz **Zezwól** lub **Nie zezwalaj**. **Brajl** > **Monitor brajlowski** > **Aplikacje korzystające z monitora brajlowskiego** zawiera listę tych aplikacji. Możesz tam zezwolić każdej z nich lub cofnąć zezwolenie.

SandFly odbiera monitor, gdy aplikacja go zwróci lub zakończy działanie, a także na czas zablokowania urządzenia.

Interfejs dla programistów opisano w dokumencie [Using the braille display from another app](https://github.com/aaron-gh/SandFly/blob/master/docs/braille-display-access-api.md).

### Słownik brajlowski i słownik symboli {#braille-dictionaries}

Otwórz **Brajl** > **Słownik brajlowski**, żeby zmienić tekst wyświetlany na monitorze. Możesz zastąpić symbol słowem albo pominąć wybrany fragment. Słownik mowy ma osobne wpisy, które wpływają na wymowę.

1. Wybierz **Dodaj zamiennik**.
2. Wpisz **Tekst**, a w polu **Zastąp tekstem** wpisz, co ma być pokazane zamiast niego. Jeśli pole **Zastąp tekstem** jest puste, tekst nie jest pokazywany na monitorze.
3. Aby wpis działał tylko w jednej aplikacji, w polu **Aplikacja** wybierz **Wszystkie aplikacje**, a potem aplikację.
4. W razie potrzeby wybierz **Tylko całe słowa** lub **Wyrażenie regularne**. Zobacz [](#speech-regular-expressions).
5. Wybierz **OK**.

Wpisy są stosowane w kolejności na liście. Tak jak w słowniku mowy ekran zawiera pozycję **Wszystkie aplikacje** i każdą aplikację, która ma wpisy, z liczbą wpisów. Wybierz jedną z nich, aby otworzyć jej wpisy. Wpisywany tekst oraz ekrany słownika mowy, słownika symboli i słownika brajlowskiego są wyświetlane bez zmian. Opcje **Eksportuj do pliku** i **Importuj z pliku** zapisują lub wczytują listę.

**Brajl** > **Słownik symboli** otwiera tę samą listę co **Mowa** > **Słownik symboli**. Możesz w niej ustawić, czym zastąpić symbol lub ciąg symboli w mowie i na monitorze brajlowskim. Na przykład możesz zamienić kropkę na spację. Wpis pasuje do dokładnego tekstu, nawet bez odstępu od poprzedniego słowa. Zamienniki są stosowane po słowniku brajlowskim. Zobacz [](#speech).
