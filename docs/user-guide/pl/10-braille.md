## Brajl {#braille}

Na klawiaturze ekranowej SandFly możesz pisać brajlem sześcio- i ośmiopunktowym. Komórkami brajlowskimi możesz też wywoływać polecenia. SandFly obsługuje monitory brajlowskie podłączone przez Bluetooth lub USB oraz monitory udostępniane przez inne aplikacje.

Otwórz **Brajl** w ustawieniach SandFly. Znajdziesz tam następujące pozycje.

- **Monitor brajlowski**. Zobacz [](#braille-displays).
- **Klawiatura brajlowska**. Zobacz [](#braille-keyboard). Jeśli ekran nie rejestruje przynajmniej pięciu palców naraz, ta pozycja jest niedostępna i ma opis „Klawiatura brajlowska nieobsługiwana”, chyba że jest podłączony monitor brajlowski.
- **Notatki brajlowskie**. Zobacz [](#braille-notes).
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

Jeden do trzech punktów liczy się jako przytrzymane, gdy pozostają dotknięte, bez dodania lub uniesienia palca, przez czas ustawiony w **Brajl** > **Klawiatura brajlowska** > **Opóźnienie przytrzymania punktów**, od 250 ms do 1500 ms. Przytrzymane punkty wibrują i niczego nie wpisują. Przy krótszym opóźnieniu gesty z przytrzymanymi punktami zaczynają się szybciej, ale punkt naciśnięty dłużej niż opóźnienie jest przytrzymany zamiast wpisany. Wartość domyślna, **Domyślne ustawienie systemu**, to **Czas dotknięcia i przytrzymania** z ustawień ułatwień dostępu Androida.

Przesuń trzema palcami w górę, żeby otworzyć **Opcje klawiatury brajlowskiej**. Możesz wybrać **Przełącz na następny język** albo zmienić stopień brajla. W tym samym menu są **Zmień pozycje punktów**, **Przejrzyj gesty**, **Otwórz samouczek** i **Ustawienia**.

W polach bez własnej czynności lub z czynnością wysyłania, np. w polach wiadomości w Telegramie, WhatsAppie i Wiadomościach, **Prześlij tekst** naciska przycisk wysyłania obok pola. Przy włączonej opcji **Pozostaw klawiaturę otwartą po wysłaniu** klawiatura brajlowska pozostaje otwarta dla następnej wiadomości. W innych polach albo gdy nie ma przycisku wysyłania **Prześlij tekst** wykonuje czynność pola, np. wyszukiwanie lub przejście dalej, albo naciska Enter i chowa klawiaturę brajlowską, aby fokus mógł przejść dalej.

Jeśli przed otwarciem klawiatury przejdziesz na inny element, SandFly przed każdym poleceniem wróci fokusem do pola tekstowego. Dzięki temu ruch kursora i edycja nadal dotyczą tego pola.

#### Zmień gesty klawiatury brajlowskiej {#braille-keyboard-gestures}

1. Otwórz **Brajl** > **Klawiatura brajlowska** > **Gesty**.
2. Wybierz grupę **Ustawienia podstawowe**, **Ruch kursora**, **Zaznaczanie i edycja tekstu** lub **Korekta**.
3. Wybierz działanie, a następnie **Zmień gest**, **Przywróć domyślne** albo **Usuń gest**.
4. Po wybraniu **Zmień gest** otworzy się klawiatura brajlowska. Wykonaj nowy gest dwa razy. Żeby anulować zmianę, przesuń dwoma palcami w dół.
5. W kolejnym oknie wybierz **Używaj gestu w odbiciu lustrzanym**, żeby przypisać to samo działanie drugiej ręce. Wybierz **Pomiń**, jeśli wystarczy Ci wykonany gest.

Przesunięcie od punktu, np. **Przesuń palcem w prawo od: punkt 4**, to przesunięcie jednym palcem, które zaczyna się tam, gdzie stuknięcie wpisuje ten punkt. Aby przypisać je działaniu, wybierz działanie, potem **Przesunięcie od punktu**, potem kierunek, np. **Przesuń w prawo**, oraz punkt, np. **Przesuń palcem w prawo od: punkt 4**. Jeśli gest uruchamia inne działanie lub polecenie, SandFly zapyta, czy je zastąpić. Przesunięcia od punktu nie mają działania, dopóki go nie przypiszesz. Przesunięcie od punktu z przypisanym działaniem uruchamia je zamiast samego przesunięcia; samo przesunięcie zachowuje swoje działanie przy pozostałych punktach. Dotyczy to także gestów jedną ręką i poleceń brajlowskich.

Jeśli gest ma już inne przypisanie, SandFly odczyta nazwę tego działania. Powtórz gest, żeby je zastąpić. **Zresetuj wszystkie gesty** przywraca domyślne przypisania całej klawiatury i usuwa polecenia SandFly z gestów.

Każde przesunięcie jednym do czterech palców, przesunięcie od punktu lub przesunięcie jednym do trzech palców z przytrzymanymi punktami drugiej ręki może też uruchamiać dowolne polecenie SandFly, na klawiaturze brajlowskiej i w poleceniach brajlowskich. Gest poleceniu przypiszesz w jednym z dwóch miejsc:

- **Brajl** > **Klawiatura brajlowska** > **Gesty** > **Polecenia SandFly**: wybierz **Dodaj polecenie**, wybierz polecenie, a potem wykonaj gest dwa razy. Wybierz polecenie z listy, aby zmienić jego gest, przypisać mu przesunięcie od punktu, zmienić polecenie lub je usunąć.
- **Polecenia** > polecenie > **Gesty brajlowskie**: wybierz **Dodaj gest brajlowski** i wykonaj gest w poleceniach brajlowskich, które się w tym celu otworzą. Zobacz [](#commands).

Gest z przypisanym poleceniem nie uruchamia już swojego dawnego działania klawiatury brajlowskiej. W trybie tabliczki i rylca albo przy włączonej opcji **Tworzenie komórek po jednym punkcie** gesty jedną ręką mają własne polecenia.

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

Żeby przejść do kolejnej tabeli podczas pisania, przytrzymaj punkty 4, 5 i 6 i przesuń palcem w dół. SandFly odczyta język i ostatnio używany dla niego stopień brajla. Jeżeli masz profil głosowy w danym języku, SandFly wybierze pierwszy z listy. W pozostałych przypadkach wybierze **Domyślny profil głosowy SandFly**. Przy przejściu na brajl Unicode głos się nie zmienia. Zobacz [](#speech). Echo klawiatury dla wpisywanych i usuwanych znaków jest odczytywane głosem języka tabeli, gdy ten język jest w **Mowa** > **Głosy dla poszczególnych języków** i włączona jest opcja **Automatycznie przełączaj język**. Zobacz [](#speech-voices-by-language).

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

#### Skróty {#braille-keyboard-abbreviations}

Po włączeniu **Brajl** > **Klawiatura brajlowska** > **Rozwijaj skróty** spacja lub nowy wiersz wpisane po skrócie zastępują go tekstem, który oznacza, a SandFly odczytuje ten tekst. Skrót jest porównywany z tekstem, na który przetłumaczono brajl, a nie z komórkami, więc działa w brajlu integralnym i skrótowym z każdą tabelą brajlowską. Między skrótem a spacją może być interpunkcja: almt. ze spacją wpisuje tekst, a po nim „. ”. Opcja **Rozwijaj skróty** jest domyślnie wyłączona.

Aby cofnąć rozwinięcie, przesuń palcem w lewo, czyli wykonaj domyślny gest usuwania, zaraz po nim. Skrót wraca w wpisanej postaci, ze spacją lub nowym wierszem, a SandFly odczytuje „almt, rozwinięcie cofnięte”. **Prześlij tekst** pozostawia skrót na końcu tekstu w wpisanej postaci.

**Brajl** > **Klawiatura brajlowska** > **Skróty** otwiera listę skrótów klawiatury SandFly, dostępną też w **Pisanie** > **Klawiatura fizyczna** > **Skróty**: skróty, które tam dodasz, działają na obu klawiaturach. Rozwijają się tak jak na klawiaturze SandFly, łącznie z zasadami dotyczącymi wielkich liter. Zobacz [](#keyboards-abbreviations). **Skróty UEB** klawiatury SandFly nie są używane, bo tabele brajlowskie mają własne skróty. Skróty nie są używane w polach haseł, adresów e-mail, adresów stron i liczb ani w polach oznaczonych jako bez podpowiedzi.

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
- **Rozwijaj skróty**: spacja lub nowy wiersz po skrócie z listy **Skróty** zastępują go tekstem, który oznacza. Opcja jest domyślnie wyłączona. Zobacz [](#braille-keyboard-abbreviations).
- **Skróty**: skróty i tekst, który każdy z nich oznacza; ta sama lista co w **Pisanie** > **Klawiatura fizyczna**. Zobacz [](#braille-keyboard-abbreviations).
- **Wróć do poprzedniej klawiatury** przełącza na klawiaturę używaną wcześniej, gdy ukryjesz klawiaturę brajlowską gestem **Ukryj klawiaturę** lub opuścisz jej pole tekstowe. **Przełącz na następną klawiaturę** również do niej wraca. **Prześlij tekst**, wyłączenie ekranu i obrót ekranu nie zmieniają klawiatury. Klawiaturę brajlowską otworzysz ponownie poleceniem **Włącz klawiaturę brajlowską**. Opcja nie działa, gdy jest podłączony monitor brajlowski. Domyślnie jest wyłączona.
- **Wielkie litery na początku zdań** zmienia pierwszą literę na wielką na początku pola, w nowym wierszu i po kropce, pytajniku lub wykrzykniku, jeśli po znaku jest spacja. Nie zmienia haseł, adresów e-mail, adresów stron ani pól liczbowych. Opcja jest domyślnie wyłączona.

Klawiatura brajlowska korzysta z tych samych wibracji co reszta SandFly. Przy przesłaniu tekstu poczujesz taką wibrację jak przy ukryciu lub zmianie klawiatury. Usunięcie znaku ma własną wibrację. Przy próbie usunięcia znaku w pustym polu wibracja jest delikatna i stopniowo zanika.

Gdy klawiatura brajlowska jest widoczna, gesty uruchamiają tylko polecenia, które nie otwierają okna, np. nawigację, sterowanie czytaniem i **Dyktuj**, aby nad klawiaturą nie otworzyło się okno. Polecenia brajlowskie nadal otwierają się nad nią. Zobacz [](#braille-commands).

### Polecenia brajlowskie {#braille-commands}

Możesz uruchamiać polecenia SandFly, wpisując komórki tak samo jak na klawiaturze brajlowskiej. Z tego samego ekranu możesz wyszukać aplikację po nazwie, znaleźć tekst na ekranie i pisać w polach tekstowych. Polecenia brajlowskie wymagają Androida 11 lub nowszego. Na zegarkach są niedostępne.

#### Wykonaj polecenie brajlowskie {#braille-commands-use}

Możesz otworzyć polecenia na dwa sposoby.

- Uruchom **Polecenia brajlowskie** z grupy **Brajl** w ustawieniach **Polecenia**. Domyślnie do tego polecenia nie jest przypisany gest. Zobacz [](#commands).
- Na klawiaturze brajlowskiej przytrzymaj punkty 4, 5 i 6 i przesuń palcem w lewo.

Usłyszysz sygnał, a potem „Polecenia brajlowskie” i nazwę używanego profilu. Punkty zajmą ekran w takim samym układzie jak na klawiaturze brajlowskiej. Wpisz komórkę, żeby uruchomić polecenie. Jeśli nie ma przypisania, SandFly powie „Brak polecenia dla” i odczyta punkty.

Po wykonaniu polecenia punkty pozostają na ekranie. Zamkniesz je, przesuwając dwoma palcami w dół. Znikną również po wygaszeniu ekranu lub otwarciu menu albo okna dialogowego SandFly. Na ekranie blokady polecenia nie są wyświetlane.

Przytrzymaj punkty 4, 5 i 6 i przesuń palcem w lewo, żeby przejść do następnego trybu: z poleceń brajlowskich do wyszukiwania aplikacji, potem do pisania, jeśli edytujesz pole tekstowe, a w przeciwnym razie z powrotem do poleceń brajlowskich.

Na Androidzie 13 i nowszym punkty pozostają na ekranie do pisania. Gdy pole tekstowe przyjmuje tekst, np. po aktywowaniu go punktami 3 6, SandFly odczytuje „Pisanie”, a komórki wpisują tekst w polu z tabelą brajlowską i stopniem brajla klawiatury brajlowskiej. Gesty są takie jak na klawiaturze brajlowskiej, a gesty z przypisanymi poleceniami SandFly je uruchamiają. Zobacz [](#braille-keyboard-gestures). Gdy pole przestaje przyjmować tekst, polecenia brajlowskie wracają. Inne klawiatury ekranowe pozostają ukryte, dopóki widać punkty, a używana klawiatura się nie zmienia.

Na Androidzie 12 i starszym pisanie przełącza na klawiaturę brajlowską, a polecenia brajlowskie wracają po jej zamknięciu.

W poleceniach brajlowskich przesunięcia w prawo i w lewo przechodzą do następnego i poprzedniego elementu, przesunięcia w górę i w dół przechodzą według opcji sterowania czytaniem, przesunięcia trzema palcami w prawo i w lewo wybierają opcję sterowania czytaniem, a przesunięcie trzema palcami w górę otwiera menu SandFly, zgodnie z gestami klawiatury brajlowskiej dla spacji, usuwania, kursora, szczegółowości i opcji.

Domyślne komórki to kombinacje ze spacją z monitora brajlowskiego bez spacji, więc komórka uruchamia to samo, co spacja z tymi samymi punktami na monitorze. Zobacz [](#braille-displays-commands). Domyślne komórki:

| Punkty | Polecenie domyślne |
| --- | --- |
| 1 | **Poprzedni element** |
| 4 | **Następny element** |
| 1 i 2 | **Wstecz** |
| 1 i 6 | **Znajdź poprzednie wystąpienie tekstu** |
| 2 i 3 | **Poprzedni element sterowania czytaniem** |
| 2 i 5 | **Znajdź następne wystąpienie tekstu** |
| 2 i 6 | **Przenieś element sterowania czytaniem w dół lub do przodu** |
| 3 i 4 | **Wyszukiwanie zawartości ekranu** |
| 3 i 5 | **Przenieś element sterowania czytaniem w górę lub do tyłu** |
| 3 i 6 | **Aktywuj** |
| 4 i 5 | **Naciśnij Tab** |
| 5 i 6 | **Następny element sterowania czytaniem** |
| 1, 2 i 3 | **Przejdź do pierwszego elementu na ekranie** |
| 1, 2 i 4 | **Znajdź tekst** |
| 1, 2 i 5 | **Ekran główny** |
| 1, 3 i 4 | **Otwórz menu SandFly** |
| 1, 3 i 5 | **Przewiń do przodu** |
| 1, 5 i 6 | **Odtwórz lub wstrzymaj multimedia** |
| 2, 3 i 4 | **Włącz lub wyłącz mowę** |
| 2, 4 i 5 | **Naciśnij Shift+Tab** |
| 2, 4 i 6 | **Przewiń wstecz** |
| 3, 5 i 6 | **Naciśnij i przytrzymaj** |
| 4, 5 i 6 | **Przejdź do ostatniego elementu na ekranie** |
| 1, 2, 3 i 4 | **Wszystkie aplikacje** |
| 1, 2, 3 i 5 | **Przegląd SandFly** |
| 1, 2, 5 i 6 | **Poprzednie okno** |
| 1, 3, 4 i 5 | **Powiadomienia** |
| 2, 3, 4 i 5 | **Następne okno** |
| 1, 2, 3, 4 i 5 | **Szybkie ustawienia** |

**Znajdź tekst**, **Znajdź następne wystąpienie tekstu**, **Znajdź poprzednie wystąpienie tekstu** i **Aktywuj** używają komórek, które na monitorze brajlowskim nic nie uruchamiają.

#### Znajdź aplikację {#braille-commands-apps}

Wpisz nazwę aplikacji brajlem integralnym w języku klawiatury. Pasuje każda aplikacja, której nazwa lub dowolne słowo w nazwie zaczyna się od wpisanych liter. SandFly poda pierwszą z nich oraz jej pozycję na liście wyników. Usłyszysz na przykład „Kalendarz, 1 z 3”. Jeśli po wpisaniu komórki nie ma dopasowań, SandFly ją pominie i poinformuje o braku wyników.

- Przesuń palcem w dół lub w górę, żeby przejść do kolejnego lub poprzedniego wyniku.
- Przesuń palcem w lewo, żeby usunąć ostatnią komórkę, albo dwoma palcami w lewo, żeby wyczyścić cały wpis.
- Przesuń dwoma palcami w górę, żeby otworzyć aplikację, albo trzema palcami w górę, żeby otworzyć ją na podzielonym ekranie. Jeśli wyszukiwanie zostało otwarte z poleceń brajlowskich, polecenia znów pojawią się nad aplikacją.
- Przesuń palcem w prawo, aby wyświetlić skróty aplikacji, które pokazuje dotknięcie i przytrzymanie jej ikony na ekranie głównym, np. nowa wiadomość. SandFly odczyta pierwszy skrót, np. „Utwórz, 1 z 3”, albo „Brak skrótów”. Przesuń palcem w dół lub w górę, aby przejść do następnego lub poprzedniego skrótu, dwoma palcami w górę, aby go otworzyć, a w lewo, aby wrócić do aplikacji. Wpisanie komórki również wraca do wyszukiwania aplikacji. Skróty, które aplikacja dodaje w trakcie działania, są wyświetlane tak jak w poleceniach **Skróty aplikacji**. Zobacz [](#gestures-app-shortcuts).
- Przytrzymaj punkty 4, 5 i 6 i przesuń palcem w dół, żeby przejść do następnego języka klawiatury brajlowskiej, tak jak na klawiaturze brajlowskiej. Wpisane dotąd komórki zostają wyczyszczone.
- Przesuń dwoma palcami w dół, żeby zamknąć wyszukiwanie.

Wyszukiwanie zamyka się po 15 sekundach bez dotyku. Żeby otworzyć je bezpośrednio, uruchom **Wpisz nazwę aplikacji w brajlu, aby ją otworzyć** z grupy **Czynności systemowe** w ustawieniach **Polecenia**. Wpisywanie nazwy aplikacji na klawiaturze fizycznej opisuje [](#keyboards-app-search).

#### Znajdź tekst na ekranie {#braille-commands-find}

Polecenia **Znajdź tekst**, **Znajdź następne wystąpienie tekstu** i **Znajdź poprzednie wystąpienie tekstu** znajdziesz w grupie **Brajl** w ustawieniach **Polecenia**. Każde ma domyślnie przypisaną komórkę brajlowską.

1. Uruchom **Znajdź tekst**. Usłyszysz „Wpisz tekst do znalezienia”.
2. Wpisz szukaną treść brajlem integralnym. Przesunięcie palcem w prawo wstawia spację, a w lewo usuwa znak. Przesunięcie dwoma palcami w lewo usuwa cały wpis. Przytrzymaj punkty 4, 5 i 6 i przesuń palcem w dół, żeby przejść do następnego języka klawiatury brajlowskiej. Wpisany dotąd tekst zostaje wyczyszczony.
3. Przesuń dwoma palcami w górę lub w prawo. Fokus przejdzie na następny element zawierający szukany tekst.

Po dojściu do dołu ekranu **Znajdź tekst** kontynuuje wyszukiwanie od góry. Usłyszysz wtedy „Od początku”. **Znajdź następne wystąpienie tekstu** i **Znajdź poprzednie wystąpienie tekstu** szukają tego samego tekstu za bieżącym elementem lub przed nim. Zatrzymują się na końcu lub początku ekranu. Jeśli nie było jeszcze żadnego wyniku, działają jak **Znajdź tekst**. Przesuń dwoma palcami w dół, żeby wyjść bez szukania. Wpisany tekst jest dostępny do chwili zamknięcia poleceń brajlowskich.

#### Wpisz polecenie {#braille-commands-command-line}

**Wpisz polecenie brajlem** z grupy **Czynności systemowe** w ustawieniach **Polecenia** uruchamia polecenie głosowe wpisane brajlem. Domyślnie nie ma gestu. Możesz przypisać mu komórkę brajlowską. Zobacz [](#braille-commands-cells).

1. Uruchom **Wpisz polecenie brajlem**. SandFly odczyta „Wpisz polecenie”.
2. Wpisz polecenie brajlem integralnym, np. „zadzwoń do Anny” albo nazwę makra. Przesunięcie palcem w prawo wstawia spację, w lewo usuwa znak, a dwoma palcami w lewo czyści wpis. Przytrzymaj punkty 4, 5 i 6 i przesuń palcem w dół, żeby przejść do następnego języka klawiatury brajlowskiej. Wpisany dotąd tekst zostaje wyczyszczony.
3. Przesuń dwoma palcami w górę lub w prawo. Polecenie działa tak samo jak te same słowa wypowiedziane jako polecenie głosowe. Zobacz [](#voice-commands-typed).

Przesuń jednym palcem w górę, aby wrócić do poprzednio wpisanego polecenia, a kolejnymi przesunięciami do starszych. Przesunięcie w dół przechodzi do nowszych. SandFly pamięta ostatnie 20 poleceń wpisanych brajlem lub na klawiaturze do zatrzymania SandFly.

Przesuń dwoma palcami w dół, aby zamknąć bez uruchamiania polecenia. SandFly odczyta „Zamknięto wpisywanie polecenia”. Jeśli zaczęto z poleceń brajlowskich, zamiast tego wracają polecenia brajlowskie, także po wykonaniu polecenia. Wiersz poleceń zamyka się po 15 sekundach bez dotyku.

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

Na Androidzie 13 i nowszym tekst wpisywany na monitorze trafia do pola tekstowego z fokusem przy każdej używanej klawiaturze, a podłączenie monitora nie zmienia klawiatury. Na Androidzie 12 i starszym pisanie na monitorze wymaga klawiatury brajlowskiej, a SandFly przełącza na nią po podłączeniu monitora.

#### Podłącz monitor {#braille-displays-connect}

1. Otwórz **Brajl** > **Monitor brajlowski**.
2. Włącz **Używaj monitora brajlowskiego**. Jeśli potrzebne jest uprawnienie, na przykład **Urządzenia w pobliżu**, albo trzeba włączyć Bluetooth, na górze ekranu pojawi się wskazówka.
3. Włącz Bluetooth monitora lub podłącz go kablem USB.
4. W części **Urządzenia** wybierz monitor, a następnie **Połącz**. Jeśli nie ma go na liście, wybierz **Poszukaj nowego urządzenia**.

Podłączony monitor ma stan **Aktywne**. Jeśli można się z nim połączyć, ma stan **Zapisane, dostępne** lub **Dostępne**. Zapisane urządzenie poza zasięgiem ma stan **Zapisane**. Wybierz zapisany monitor, żeby użyć **Rozłącz** lub **Zapomnij**. Opcja **Łącz automatycznie** jest domyślnie włączona. Zapisany monitor łączy się wtedy po znalezieniu w pobliżu.

Od Androida 15 możesz też łączyć się przez Bluetooth lub USB z monitorami zgodnymi ze standardem HID dla brajla. Lista pokazuje wszystkie urządzenia Bluetooth z HID, więc może zawierać na przykład klawiatury. Przy nawiązywaniu połączenia SandFly sprawdza, czy urządzenie jest monitorem brajlowskim. Urządzenie USB, którego SandFly nie zna, ale które może być monitorem brajlowskim HID, łączy się po podłączeniu, gdy opcja **Używaj monitora brajlowskiego** jest włączona i żaden monitor nie jest podłączony; Android pyta, czy zezwolić SandFly na korzystanie z niego. Klawiatury i myszy nie są sprawdzane.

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
- **Pokazuj słowo przy kursorze brajlem integralnym**: w brajlu skrótowym pokazuje słowo przy kursorze w polu tekstowym w brajlu integralnym. Opcja jest domyślnie wyłączona.
- **Brajlowski zapis matematyczny**: **Nemeth** lub **UEB techniczny** dla równań i LaTeX na monitorze. Domyślnie **Nemeth**, gdy językiem urządzenia jest angielski (Stany Zjednoczone), w pozostałych przypadkach **UEB techniczny**. Zobacz [](#reading-math). Przechodzenie po równaniu klawiszami monitora opisuje [](#reading-math-explore).
- **Pokazuj LaTeX jako matematykę** pokazuje LaTeX w elementach, które nie są polami tekstowymi, jako brajl matematyczny, a Nemeth między wskaźnikami otwarcia i zamknięcia kodu Nemeth. Domyślnie opcja jest włączona. Po wyłączeniu monitor pokazuje znaki LaTeX.
- **Pokazuj litery stylizowane jako zwykłe litery** pokazuje litery i cyfry stylizowane znakami Unicode, np. matematyczne litery pogrubione, pochyłe, pisane lub z podwójną kreską (𝐁, 𝑥, ℝ), litery pełnej szerokości, litery w kółkach i ligatury, np. ﬁ, jako zwykłe litery. Tabele brajlowskie nie mają komórek dla tych znaków. Domyślnie opcja jest włączona. Pola tekstowe pokazują swój tekst bez zmian.
- W **Polecenia na monitorze brajlowskim** są klawisze poszczególnych poleceń. Zobacz [](#braille-displays-keys).
- W **Elementy brajlowskie** znajdziesz skróty, którymi monitor oznacza elementy ekranu. Na przykład „btn” oznacza przycisk, a „lnk” link.
- **Ćwiczenie poleceń monitora brajlowskiego**: przy podłączonym monitorze naciśnij klawisz, żeby usłyszeć jego polecenie.

W grupie **Ogólne** są następujące ustawienia.

- **Łącz automatycznie** nawiązuje połączenie z zapisanym monitorem, gdy jest w pobliżu. Zobacz [](#braille-displays-connect).
- **Ukrywaj klawiaturę ekranową** chowa pozostałe klawiatury ekranowe, gdy monitor jest podłączony. Na Androidzie 12 i starszym pasek klawiatury brajlowskiej pozostaje widoczny, bo przez nią tekst z monitora trafia do pola. Opcja jest domyślnie wyłączona.
- **Pokazuj mowę na monitorze brajlowskim**: monitor pokazuje to, co mówi SandFly, zamiast elementu z fokusem, także gdy mowa jest wyłączona. Mowa dodana do kolejki w ciągu 2 sekund jest dopisywana do pokazywanego tekstu; inna mowa go zastępuje. Pola tekstowe nadal pokazują swój tekst, gdy w nich piszesz. Polecenie **Włącz lub wyłącz pokazywanie mowy na monitorze brajlowskim** z grupy **Brajl** w ustawieniach **Polecenia** włącza i wyłącza tę opcję. Opcja jest domyślnie wyłączona.
- **Brajl podąża za**: za czym podąża fokus brajla, czyli element pokazywany na monitorze. Zobacz [](#braille-displays-object-navigation).
- **Wyłączaj mowę, gdy monitor brajlowski jest połączony**: mowa SandFly wyłącza się po podłączeniu monitora i włącza ponownie po jego odłączeniu, chyba że w międzyczasie włączysz mowę. Opcja jest domyślnie wyłączona.
- **Blokuj dotyk, gdy monitor brajlowski jest połączony**: dotyk blokuje się po podłączeniu monitora i odblokowuje po jego odłączeniu, na Androidzie 13 i nowszym. Zobacz [](#touch-lock). Polecenie **Zablokuj lub odblokuj dotyk** i oba przyciski głośności odblokowują dotyk do ponownego podłączenia monitora. Opcja jest domyślnie wyłączona.
- **Tworzenie komórek po jednym punkcie**: każde naciśnięcie klawiszy punktów dodaje ich punkty do komórki albo usuwa je po ponownym naciśnięciu, a SandFly odczytuje punkty, np. „Punkty 1 4”. Spacja wpisuje komórkę. Punkt 7 czyści tworzoną komórkę; bez punktów punkt 7 jak zwykle usuwa, a punkt 8 naciska Enter. Spacja z punktami jak zwykle uruchamia swoje polecenie. Opcja jest domyślnie wyłączona.
- **Odczytuj znak w miejscu klawisza sterującego**: w polu tekstowym klawisz ustawiania kursora odczytuje znak, na który przenosi kursor. Opcja jest domyślnie wyłączona; pola haseł nigdy nie są odczytywane.
- **Przegląd elementów**. Zobacz [](#braille-displays-item-overview).
- **Pokazuj następne elementy na monitorach wielowierszowych** i **Obszar graficzny Dot Pad**. Zobacz [](#braille-displays-multi-line).
- **Autoprzewijanie** przesuwa zawartość monitora w ustawionym tempie. Żeby je włączyć lub wyłączyć, naciśnij spację z punktami 1, 2, 4, 5 i 6. Punkt 4 wydłuża czas wyświetlania, a punkt 1 go skraca. **Automatycznie dostosowuj czas wyświetlania** uwzględnia długość tekstu. W **Domyślny czas wyświetlania** ustawisz czas podstawowy.
- W **Monitory brajlowskie z innych aplikacji** zarządzasz monitorami udostępnionymi przez aplikacje. Zobacz [](#braille-displays-other-apps).
- **Aplikacje korzystające z monitora brajlowskiego**. Zobacz [](#braille-display-for-apps).
- W **Ustawienia zaawansowane** są dodatkowe opcje monitora.
  - **Odwróć działanie przycisków przesuwania w górę i w dół** zamienia ich funkcje.
  - **Pokaż dane wyjściowe w brajlu na ekranie** włącza podgląd na ekranie.
  - W **Czas trwania wiadomości** wybierz **Krótki**, **Średni**, **Długi** albo **Do zamknięcia**, które pozostawia wiadomość na monitorze do naciśnięcia klawisza.
  - W **Kursor miga co** ustaw odstęp do 2 sekund albo wybierz **Nigdy**. Domyślny odstęp to 0,75 sekundy.
  - **Komórka stanu**. Zobacz [](#braille-displays-status-cell).
  - **Zawijanie wyrazów**, domyślnie włączone, kończy wiersz przed słowem, które się nie mieści. Po wyłączeniu monitor jest wypełniany do końca, a reszta słowa trafia do następnego wiersza. Pola tekstowe zawsze zachowują całe słowa.
  - W **Punkty kursora** wybierz **Punkty 7 i 8**, **Punkt 8** lub **Wszystkie punkty**.
  - **Punkty kursora przeglądu** ma te same opcje dla kursora przeglądu, gdy **Brajl podąża za** ma wartość **Kursor przeglądu**. Domyślnie **Wszystkie punkty**.
  - **Pokazuj kursor na elementach nieedytowalnych** jest domyślnie włączone.
  - **Pokaż wiadomości z urządzenia** wyświetla na monitorze między innymi powiadomienia i połączenia przychodzące.
  - **Zapisz wiadomości na urządzeniu** zachowuje ich listę. Otworzysz ją spacją z punktami 1, 3, 4, 5 i 6.

Polecenie **Przejdź do ustawień monitora brajlowskiego** z grupy **Brajl** w ustawieniach **Polecenia** otwiera ten ekran. Na klawiaturze fizycznej możesz użyć skrótu **Przełączaj między trybem skrótowym (stopień 2) a integralnym (stopień 1)**, żeby zmienić stopień brajla. Skrót **Pokaż lub ukryj klawiaturę na monitorach brajlowskich** przełącza opcję **Pokaż dane wyjściowe w brajlu na ekranie**. Zobacz [](#appendix-keyboard-shortcuts).

#### Przegląd elementów {#braille-displays-item-overview}

**Przegląd elementów** pokazuje w wierszu brajlowskim element z fokusem i następujące po nim elementy, każdy na wybranej liczbie komórek, od **Komórki na element: 6** do **Komórki na element: 20**, z pustą komórką między elementami. Przesuwanie treści przechodzi do poprzedniego lub następnego elementu. Klawisz ustawiania kursora na innym elemencie przenosi na niego fokus, a przytrzymany naciska i przytrzymuje ten element. Pola tekstowe i wiadomości są pokazywane jak zwykle. Monitory wielowierszowe pokazują zamiast tego następne elementy w swoich wierszach. **Włącz lub wyłącz przegląd elementów** z grupy **Ustawienia brajla** poleceń monitora brajlowskiego włącza go z ostatnio wybraną liczbą komórek; nie ma klawiszy, dopóki ich nie przypiszesz. Domyślnie opcja jest wyłączona.

#### Komórka stanu {#braille-displays-status-cell}

**Komórka stanu** w **Ustawienia zaawansowane** pokazuje stan SandFly w jednej komórce: na **Lewy koniec** lub **Prawy koniec** wiersza brajlowskiego, który ma wtedy o jedną komórkę mniej na tekst. Na monitorze z komórkami stanu SandFly używa zamiast tego pierwszej komórki stanu. Na monitorze wielowierszowym komórka stanu jest w pierwszym wierszu. Jej punkty:

| Punkt | Znaczenie |
| --- | --- |
| 1 | Więcej tekstu przed: przesunięcie treści wstecz pokazuje więcej elementu |
| 4 | Więcej tekstu dalej: przesunięcie treści do przodu pokazuje więcej elementu |
| 2 | Tryb przeglądania jest włączony |
| 5 | Brajl skrótowy |
| 7 | Mowa SandFly jest wyłączona |
| 8 | Control, Alt lub Shift jest włączony dla następnego klawisza |

Klawisz ustawiania kursora nad komórką stanu odczytuje, co oznaczają jej punkty.

**Podział linii brajlowskiej** w **Ustawienia zaawansowane** pokazuje inny tekst na części monitora, a reszta pokazuje ekran: **Mowa**, czyli to, co mówi SandFly, albo **Napisy na żywo**, czyli koniec napisów funkcji Napisy na żywo w miarę ich zmiany. Zajmuje prawą połowę wiersza brajlowskiego, za komórką z punktami 4 5 6 8, albo ostatni wiersz monitora wielowierszowego. Klawisz ustawiania kursora nad tym tekstem pokazuje jego następną część, a po dojściu do końca jego początek. Domyślnie opcja jest wyłączona.

#### Fokus brajlowski i nawigacja obiektowa {#braille-displays-object-navigation}

Polecenia nawigacji obiektowej przechodzą po elementach tak, jak układa je aplikacja, łącznie z kontenerami, które fokus SandFly zwykle pomija: **Przejdź do poprzedniego obiektu** (spacja z punktami 1 7), **Przejdź do następnego obiektu** (spacja z punktami 4 7), **Przejdź do obiektu nadrzędnego** (spacja z punktami 3 7) i **Przejdź do pierwszego obiektu podrzędnego** (spacja z punktami 6 7). Kontener bez tekstu jest pokazywany jako „Grupa” z liczbą elementów.

**Brajl podąża za** w ustawieniach **Monitor brajlowski** określa, za czym podąża fokus brajla, czyli element pokazywany na monitorze:

- **Fokus SandFly** (domyślnie): monitor pokazuje fokus SandFly, a polecenia nawigacji obiektowej przenoszą fokus SandFly.
- **Kursor przeglądu**: monitor pokazuje wiersz kursora przeglądu z kursorem na jego znaku. Zobacz [](#keyboards-review-cursor). Poprzedni i następny element lub wiersz przenoszą go o wiersz, spacja z punktami 2 i 5 o słowo, spacja z punktami 3 i 6 o znak, a spacja z punktami 1 2 3 i 4 5 6 na górę i na dół. Klawisz ustawiania kursora przenosi go na dany znak, a punkt 8 klika w tym miejscu. Przesunięcie treści za koniec wiersza przechodzi do następnego wiersza. Gdy fokus SandFly się przenosi, kursor przeglądu zaczyna od tego miejsca. Pola tekstowe nadal pokazują swój tekst, gdy w nich piszesz.
- **Nawigacja obiektowa**: polecenia nawigacji obiektowej przenoszą fokus brajla bez przenoszenia fokusu SandFly. Gdy fokus SandFly się przenosi, fokus brajla przechodzi za nim.
- **Nic**: fokus brajla przenoszą tylko polecenia monitora brajlowskiego. Zaczyna tam, gdzie jest fokus SandFly. Dotyk, gesty i polecenia mowy przenoszą fokus SandFly bez zmiany zawartości monitora. **Poprzedni element**, **Następny element**, przesuwanie treści za element i klawisze ustawiania kursora na innych elementach przenoszą fokus brajla.

Gdy fokus brajla jest w innym miejscu niż fokus SandFly, punkt 8 aktywuje element pokazywany na monitorze, a **Naciśnij i przytrzymaj bieżący element** naciska i przytrzymuje go. **Przenieś fokus SandFly do fokusu brajla** i **Przenieś fokus brajla do fokusu SandFly** z grupy **Nawigacja obiektowa** poleceń monitora brajlowskiego nie mają klawiszy, dopóki ich nie przypiszesz.

#### Brajlowski obszar roboczy {#braille-workspace}

Brajlowski obszar roboczy zawiera notatki, kalkulator, wiadomości z urządzenia, historię mowy, schowek, godzinę i baterię, minutnik i stoper, elementy na ekranie, napisy funkcji Napisy na żywo oraz aplikacje, wyłącznie na monitorze brajlowskim. Gdy jest otwarty, monitor pokazuje obszar roboczy, a jego klawisze działają w nim; ekran, gesty dotykowe i mowa działają jak zwykle. Spacja z punktami 7 i 8 otwiera go i zamyka z dowolnego miejsca.

Obszar roboczy otwiera się na menu: **Notatki**, **Kalkulator**, **Komunikaty urządzenia**, **Historia mowy**, **Schowek**, **Godzina i bateria**, **Minutnik i stoper**, **Elementy na ekranie**, **Napisy na żywo**, **Aplikacje** i **Zamknij brajlowski obszar roboczy**. W menu i jego listach:

- Spacja z punktem 4 i spacja z punktem 1 przechodzą do następnej i poprzedniej pozycji. Przesuwanie treści przechodzi przez długą pozycję, np. wiadomość, a potem do następnej lub poprzedniej pozycji. Spacja z punktami 1 2 3 i spacja z punktami 4 5 6 przechodzą do pierwszej i ostatniej pozycji.
- Litera przechodzi do następnej pozycji, która się od niej zaczyna.
- Punkt 8 lub klawisz ustawiania kursora wybiera pozycję. Spacja z punktami 1 2 lub punkt 7 cofa.
- Na monitorze wielowierszowym pierwszy wiersz pokazuje bieżącą pozycję, a każdy wiersz pod nim następną pozycję. Klawisz ustawiania kursora w wierszu wybiera pozycję z tego wiersza.

**Notatki** zawierają **Nowa notatka** i notatki brajlowskie, te same co w **Brajl** > **Notatki brajlowskie** (zobacz [](#braille-notes)). Notatka otwiera się do edycji:

- Punkty wpisują tekst tak jak w polu tekstowym, w języku wpisywania, w brajlu skrótowym lub integralnym. Punkt 7 usuwa, a punkt 8 zaczyna nowy wiersz.
- Spacja z punktem 3 lub 6, punktem 2 lub 5 oraz punktami 1 3 lub 4 6 przenosi kursor o znak, słowo lub wiersz, które są odczytywane. Spacja z punktami 1 2 3 i spacja z punktami 4 5 6 przenoszą na początek i koniec. Klawisze ustawiania kursora przenoszą kursor.
- Spacja z punktami 1 2 4 znajduje tekst: wpisz go i naciśnij punkt 8. Spacja z punktami 2 5 i spacja z punktami 1 6 szukają go ponownie za kursorem i przed nim.
- Spacja z punktami 1 4 kopiuje notatkę albo jej zaznaczony tekst, a spacja z punktami 1 2 3 6 wkleja.
- Spacja z punktami 1 2 4 5 6 włącza autoprzewijanie, które przesuwa treść notatki i zatrzymuje się na jej końcu; dowolny klawisz je zatrzymuje.
- Spacja z punktami 1 3 5 6 cofa ostatnią zmianę, np. ostatnio wpisane słowo lub usunięcie, a spacja z punktami 2 3 4 6 ją ponawia.
- Długa notatka jest pokazywana po jednej stronie, około 1000 znaków, podzielonej na końcu wiersza. Gdy pojawia się inna strona, SandFly odczytuje „Strona 2 z 12”. Przesunięcie treści za koniec lub początek strony przechodzi do następnej lub poprzedniej strony, a spacja z punktami 1 3 5 i spacja z punktami 2 4 6 przechodzą o stronę do przodu i wstecz.
- Spacja z punktami 1 3 4 otwiera menu notatki: **Dodaj zakładkę** (lub **Usuń zakładkę** w wierszu z zakładką), **Zakładki**, które wyświetla zakładki według strony i wiersza, aby do nich przejść, **Przejdź do strony**, które wyświetla strony według ich pierwszego wiersza, oraz **Usuń notatkę**, które pyta, czy wybrać **Zachowaj notatkę**, czy **Usuń tę notatkę**. Zakładki przesuwają się razem z tekstem podczas edycji.
- Na monitorze wielowierszowym notatka wypełnia wszystkie wiersze, a przesuwanie treści przechodzi o pokazane wiersze.
- Notatka otwiera się tam, gdzie był kursor, gdy ją ostatnio opuściłeś, albo na początku, gdy jest długa i nowa w obszarze roboczym.
- Spacja z punktami 1 2 zapisuje notatkę i wraca do listy. Notatka pozostawiona pusta jest usuwana.

**Kalkulator** oblicza wpisany wiersz po naciśnięciu punktu 8, np. `12*4+3`, i pokazuje oraz odczytuje wynik po znaku równości: `+`, `-`, `*` lub `x`, `/`, `^` dla potęg, `%`, `!`, nawiasy, ułamki, pierwiastki kwadratowe, π i e. Gdy **Brajlowski zapis matematyczny** ma wartość **Nemeth**, obliczenie wpisujesz w kodzie Nemeth, a wiersz i jego wynik są pokazywane w kodzie Nemeth; znaki porównania wymagają spacji po obu stronach. Obliczenia są zachowane do zamknięcia obszaru roboczego.

**Komunikaty urządzenia** wyświetla wiadomości z urządzenia z ostatniej godziny, od najnowszej, gdy włączona jest opcja **Zapisz wiadomości na urządzeniu**. Wiadomości, które nadejdą przy otwartym obszarze roboczym, są pokazywane na monitorze, gdy włączona jest opcja **Pokaż wiadomości z urządzenia**; klawisz je zamyka.

**Historia mowy** wyświetla ostatnie 100 wypowiedzi SandFly, od najnowszej, z pominięciem pól haseł. To, co obszar roboczy odczytuje, gdy lista jest pokazywana, nie jest dodawane.

**Schowek** wyświetla historię schowka, od najnowszego wpisu; wybranie wpisu kopiuje go ponownie, aby wkleić go do notatki spacją z punktami 1 2 3 6.

**Godzina i bateria** pokazuje godzinę, datę i poziom baterii.

**Minutnik i stoper** ma **Ustaw minutnik**: wpisz liczbę minut, np. 5, 1.5 lub 90/60, i naciśnij punkt 8. Gdy minutnik działa, lista pokazuje pozostały czas, odliczany co sekundę, **Wstrzymaj minutnik** (lub **Wznów minutnik**) i **Anuluj minutnik**. Po zakończeniu SandFly odczytuje „Minutnik zakończony” i pokazuje to na monitorze, także przy zamkniętym obszarze roboczym. **Uruchom stoper**, **Zatrzymaj stoper**, **Wznów stoper** i **Wyzeruj stoper** mierzą czas; lista pokazuje czas stopera, liczony co sekundę. Minutnik i stoper działają dalej po zamknięciu obszaru roboczego.

**Elementy na ekranie** wyświetla elementy ekranu w kolejności czytania, od elementu z fokusem. Wybranie elementu zamyka obszar roboczy i przenosi na niego fokus.

**Napisy na żywo** pokazuje napisy funkcji Napisy na żywo Androida w miarę ich zmiany: koniec napisów, który mieści się na monitorze, w każdym wierszu monitora wielowierszowego. Włącz Napisy na żywo w ustawieniach Androida albo przyciskiem Napisy na żywo pod regulacją głośności. Napisy nie są odczytywane. Spacja z punktami 1 2 lub punkt 7 cofa.

**Przypnij godzinę** w **Godzina i bateria** oraz **Przypnij minutnik** i **Przypnij stoper** w **Minutnik i stoper** pokazują ten czas na **Lewy koniec** lub **Prawy koniec** wiersza brajlowskiego, z pustą komórką między nim a tekstem, także przy zamkniętym obszarze roboczym, dopóki nie wybierzesz **Odepnij** lub SandFly się nie zatrzyma. Przypięty może być jeden czas naraz, aktualizowany na bieżąco; minutnik jest pokazywany tylko wtedy, gdy jest ustawiony. Klawisz ustawiania kursora nad przypiętym czasem wstrzymuje lub wznawia minutnik albo stoper lub odczytuje godzinę i datę. Na monitorze wielowierszowym jest on w pierwszym wierszu, tak jak komórka stanu.

**Aplikacje** wyświetla aplikacje. Wybranie aplikacji zamyka obszar roboczy i otwiera aplikację na ekranie.

Obszar roboczy odczytuje każdą pokazywaną pozycję. Zamknięcie go lub odłączenie monitora zapisuje edytowaną notatkę.

#### Polecenia monitora brajlowskiego {#braille-displays-commands}

Polecenia uruchamia spacja z punktami, które mogą obejmować punkty 7 i 8. Polecenia są takie same na każdym monitorze z klawiaturą brajlowską. Punkty bez spacji wpisują tekst w polach tekstowych. Poza polami tekstowymi:

- Punkt 7 usuwa, a punkt 8 naciska Enter lub aktywuje element.
- W trybie przeglądania litera przechodzi do następnego elementu swojego rodzaju, np. punkty 1 2 5 do następnego nagłówka. Z punktem 7 przechodzi do poprzedniego.

Domyślne polecenia:

| Klawisze | Polecenie |
| --- | --- |
| Spacja z punktem 1 | **Poprzedni element** |
| Spacja z punktem 2 | **Poprzednie słowo** |
| Spacja z punktem 3 | **Poprzedni znak** |
| Spacja z punktem 4 | **Następny element** |
| Spacja z punktem 5 | **Następne słowo** |
| Spacja z punktem 6 | **Następny znak** |
| Spacja z punktami 1 2 | **Wróć** |
| Spacja z punktami 1 3 | **Poprzedni wiersz** |
| Spacja z punktami 1 4 | **Skopiuj tekst** |
| Spacja z punktami 1 5 | **Przestań czytać** |
| Spacja z punktami 2 3 | **Poprzedni element sterowania czytaniem** |
| Spacja z punktami 2 4 | **Przełącz na następny język wpisywania** |
| Spacja z punktami 2 6 | **Przejdź dalej według jednostki nawigacji lub zwiększ wartość opcji czytania** |
| Spacja z punktami 3 4 | **Otwórz wyszukiwanie zawartości ekranu** |
| Spacja z punktami 3 5 | **Przejdź wstecz według jednostki nawigacji lub zmniejsz wartość opcji czytania** |
| Spacja z punktami 4 5 | **Naciśnij Tab** |
| Spacja z punktami 4 6 | **Następny wiersz** |
| Spacja z punktami 5 6 | **Następny element sterowania czytaniem** |
| Spacja z punktami 1 2 3 | **Górna część strony lub początek tekstu** |
| Spacja z punktami 1 2 5 | **Wróć na ekran główny** |
| Spacja z punktami 1 2 6 | **Poprzedni wiersz tabeli** |
| Spacja z punktami 1 3 4 | **Otwórz menu SandFly** |
| Spacja z punktami 1 3 5 | **Przewiń do przodu** |
| Spacja z punktami 1 3 6 | **Wytnij tekst** |
| Spacja z punktami 1 4 5 | **Usuń słowo** |
| Spacja z punktami 1 4 6 | **Przełącz na następną klawiaturę** |
| Spacja z punktami 1 5 6 | **Odtwórz lub wstrzymaj multimedia** |
| Spacja z punktami 2 3 4 | **Włącz lub wyłącz komunikaty SandFly** |
| Spacja z punktami 2 3 5 | **Wybierz poprzedni znak** |
| Spacja z punktami 2 3 6 | **Poprzednia kolumna** |
| Spacja z punktami 2 4 5 | **Naciśnij Shift+Tab** |
| Spacja z punktami 2 4 6 | **Przewiń do tyłu** |
| Spacja z punktami 2 5 6 | **Wybierz następny znak** |
| Spacja z punktami 3 4 5 | **Następny wiersz tabeli** |
| Spacja z punktami 3 4 6 | **Następna kolumna** |
| Spacja z punktami 3 5 6 | **Naciśnij i przytrzymaj bieżący element** |
| Spacja z punktami 4 5 6 | **Dolna część strony lub koniec tekstu** |
| Spacja z punktami 1 2 3 4 | **Otwórz wszystkie aplikacje** |
| Spacja z punktami 1 2 3 5 | **Otwórz ostatnie aplikacje** |
| Spacja z punktami 1 2 3 6 | **Wklej tekst** |
| Spacja z punktami 1 2 4 5 | **Przełączaj się między brajlem skrótowym i integralnym** |
| Spacja z punktami 1 2 4 6 | **Otwórz ustawienia monitora brajlowskiego** |
| Spacja z punktami 1 2 5 6 | **Poprzednie okno** |
| Spacja z punktami 1 3 4 5 | **Otwórz powiadomienia** |
| Spacja z punktami 1 3 4 6 | **Włącz lub wyłącz tryb przeglądania** |
| Spacja z punktami 1 3 5 6 | **Przełącz na następny język czytania** |
| Spacja z punktami 1 4 5 6 | **Otwórz polecenia monitora brajlowskiego** |
| Spacja z punktami 2 3 4 5 | **Następne okno** |
| Spacja z punktami 2 3 4 6 | **Otwórz ustawienia SandFly** |
| Spacja z punktami 2 3 5 6 | **Zaznacz cały tekst** |
| Spacja z punktami 2 4 5 6 | **Zaznaczenie od kursora do końca pola tekstowego** |
| Spacja z punktami 3 4 5 6 | **Zaznaczenie od kursora do początku pola tekstowego** |
| Spacja z punktami 1 2 3 4 5 | **Otwórz Szybkie ustawienia** |
| Spacja z punktami 1 2 3 4 6 | **Edytuj etykietę własną** |
| Spacja z punktami 1 2 3 5 6 | **Wybierz poprzednie słowo** |
| Spacja z punktami 1 2 4 5 6 | **Włącz lub wyłącz automatyczne przewijanie** |
| Spacja z punktami 1 3 4 5 6 | **Pokaż ostatnie wiadomości z urządzenia** |
| Spacja z punktami 2 3 4 5 6 | **Wybierz następne słowo** |
| Spacja z punktami 1 2 3 4 5 6 | **Wyłącz monitor brajlowski** |
| Spacja z punktami 7 8 | **Otwórz lub zamknij brajlowski obszar roboczy** |
| Spacja z punktami 1 7 | **Przejdź do poprzedniego obiektu** |
| Spacja z punktami 4 7 | **Przejdź do następnego obiektu** |
| Spacja z punktami 3 7 | **Przejdź do obiektu nadrzędnego** |
| Spacja z punktami 6 7 | **Przejdź do pierwszego obiektu podrzędnego** |

Spacja z punktami 4 5 naciska Tab, a spacja z punktami 2 4 5 naciska Shift+Tab. Pozostałe klawisze oraz Control, Alt i Shift opisuje [](#commands-keyboard-keys). Spacja z punktami 1 6, 2 5, 3 6 i 1 2 4 nic nie uruchamia, dopóki nie przypiszesz jej polecenia.

W brajlu skrótowym słowo jest tłumaczone po wpisaniu spacji. **Przetłumacz teraz wpisany brajl** z grupy **Edytowanie tekstu** tłumaczy dotychczas wpisany tekst bez wpisywania spacji. Nie ma klawiszy, dopóki ich nie przypiszesz.

**Zablokuj lub odblokuj klawisze monitora brajlowskiego** z grupy **Podstawowe funkcje sterowania** blokuje klawisze monitora, tak że nic nie uruchamiają, dopóki ponownie nie uruchomisz polecenia, np. gdy nosisz monitor. Klawisze odblokowują się, gdy monitor połączy się ponownie. Polecenie nie ma klawiszy, dopóki ich nie przypiszesz.

Aby zmienić klawisze dowolnego polecenia, zobacz [](#braille-displays-keys).

#### Ustaw klawisze monitora {#braille-displays-keys}

1. Podłącz monitor.
2. Otwórz **Brajl** > **Monitor brajlowski** > **Polecenia na monitorze brajlowskim**.
3. Wybierz grupę, a potem polecenie.
4. Wybierz **Zmień przypisanie klawiszy**. Na monitorze naciśnij nowy klawisz lub spację z punktami. Na monitorach EuroBraille możesz też użyć klawisza Backspace z punktami.

Jeśli klawisze uruchamiają już inne polecenie, okno potwierdzenia pozwoli przenieść przypisanie. Poprzednie polecenie pozostanie bez klawiszy. Każda kombinacja ze spacją oraz każdy klawisz lub zestaw klawiszy monitora, np. listwa nawigacyjna lub kierunek joysticka, jest osobnym klawiszem, więc przypisanie go innemu poleceniu nie zmienia pozostałych klawiszy jego polecenia. **Resetuj** przywraca domyślne klawisze jednego polecenia, a **Przywróć wszystkie przypisania domyślne** przywraca je dla wszystkich poleceń.

W **Polecenia SandFly** znajdziesz polecenia dostępne z gestów, między innymi **Otwórz menu SandFly**, **Powiadomienia** i **Czytaj od góry**. Są pogrupowane tak jak w ustawieniach poleceń. Każdemu możesz przypisać klawisze monitora. **Makra** i **Skrypty** najpierw wyświetlają swoje grupy, np. każdy folder makr i każdą aplikację. Przy poleceniu bez przypisania dla podłączonego monitora pojawi się „Brak klawiszy”.

Klawisze przesuwania treści i ustawiania kursora mają stałe funkcje. Wyjątkiem są ruchy w lewo i w prawo prawym joystickiem monitorów EuroBraille oraz w lewo i w prawo panelem nawigacyjnym monitorów Orbit Reader i Orbit Writer. Punkty naciskane bez spacji nadal wpisują brajl w polu tekstowym. Enter i sam punkt 8 zaczynają nowy wiersz w polach wielowierszowych, np. polach wiadomości. W innych polach, np. polach wyszukiwania, naciskają Enter.

Na EuroBraille Backspace z punktami czeka na przypisanie polecenia. Klawisze nad komórkami ustawiają kursor lub aktywują element. Naciśnięcie prawego joysticka aktywuje element. Jego ruch w bok przesuwa treść na monitorze. Lewy joystick przesuwa po znakach w lewo lub w prawo. Ruch w górę lub w dół przechodzi po słowach.

Na monitorach Papenmeier BRAILLEX z przełącznikami, np. modelach EL i Elba, podłączonych przez USB, lewy i prawy przełącznik określają, co robi listwa, gdy przełącznik jest przesunięty do tyłu lub do przodu. Gdy oba przełączniki są w środku albo oba są odsunięte od środka, listwa zachowuje zwykłe polecenia.

| Przełącznik | Listwa w górę i w dół 1 | Listwa w górę i w dół 2 | Listwa w lewo i w prawo 1 | Listwa w lewo i w prawo 2 |
| --- | --- | --- | --- | --- |
| Lewy przełącznik do tyłu | **Przejdź wstecz według jednostki nawigacji lub zmniejsz wartość opcji czytania** i do przodu | **Poprzedni element sterowania czytaniem** i **Następny element sterowania czytaniem** | Poprzedni i następny nagłówek | Poprzednia i następna kontrolka |
| Lewy przełącznik do przodu | **Otwórz wyszukiwanie zawartości ekranu** i **Pokaż ostatnie wiadomości z urządzenia** | **Otwórz polecenia monitora brajlowskiego** i **Otwórz ustawienia monitora brajlowskiego** | **Poprzedni znak** i **Następny znak** | **Poprzednie słowo** i **Następne słowo** |
| Prawy przełącznik do tyłu | **Poprzedni wiersz** i **Następny wiersz** | **Przewiń do tyłu** i **Przewiń do przodu** | **Poprzednie okno** i **Następne okno** | **Górna część strony lub początek tekstu** i **Dolna część strony lub koniec tekstu** |
| Prawy przełącznik do przodu | **Naciśnij strzałkę w górę** i **Naciśnij strzałkę w dół** | **Naciśnij Page Up** i **Naciśnij Page Down** | **Naciśnij strzałkę w lewo** i **Naciśnij strzałkę w prawo** | **Naciśnij Home** i **Naciśnij End** |

Każda pozycja listwy z przełącznikiem jest osobnym klawiszem w **Polecenia na monitorze brajlowskim**, np. „BarUp1+LeftSwitchRear”.

Na monitorach Orbit Reader i Orbit Writer środek panelu nawigacyjnego aktywuje, ruch w lewo i w prawo przesuwa treść, a w górę i w dół przechodzi po wierszach. Każdy z pięciu klawiszy panelu możesz przypisać niezależnie od pozostałych klawiszy jego polecenia.

#### Monitory innych aplikacji {#braille-displays-other-apps}

Aplikacja może udostępnić monitor, z którym SandFly nie potrafi się bezpośrednio połączyć. Mogą to być na przykład klawisze i komórki wbudowane w notatnik brajlowski. SandFly korzysta z nich jak z podłączonego monitora. Można też używać urządzenia z samymi klawiszami.

Po wykryciu takiej aplikacji pojawi się okno zgody z jej nazwą. Okno informuje, że aplikacja uzyska dostęp do całej treści wyświetlanej w brajlu i będzie mogła sterować urządzeniem. Wybierz **Zezwól** lub **Nie zezwalaj**. W **Brajl** > **Monitor brajlowski** > **Monitory brajlowskie z innych aplikacji** możesz zmieniać zgodę dla każdej aplikacji z listy. Gdy taki monitor jest używany, powiadomienie podaje nazwę aplikacji.

Monitor podłączony bezpośrednio przez Bluetooth lub USB ma pierwszeństwo. Monitor z aplikacji jest używany tylko wtedy, gdy nie ma takiego połączenia.

**Powielaj używany monitor** na górze ekranu **Monitory brajlowskie z innych aplikacji** pokazuje komórki używanego monitora jednocześnie na każdym innym monitorze z aplikacji, a ich klawisze również działają. Każdy pokazuje tyle komórek, ile ma; przesuwanie treści podąża za używanym monitorem. Opcja jest domyślnie wyłączona. SandFly łączy się jednocześnie z jednym monitorem przez Bluetooth lub USB.

Interfejs dla programistów opisano w [](#api-braille-display).

#### Aplikacje korzystające z monitora brajlowskiego {#braille-display-for-apps}

Aplikacja może korzystać z podłączonego monitora brajlowskiego przez własny BRLTTY, np. LinDeck, który przekazuje monitor czytnikowi ekranu swojego pulpitu Linux. Gdy aplikacja ma monitor, SandFly go nie używa, a aplikacja otrzymuje klawisze monitora tak jak BRLTTY na komputerze, z przypisaniami klawiszy własnego czytnika ekranu.

SandFly udostępnia monitor aplikacji dopiero po Twojej zgodzie. Gdy aplikacja poprosi o to pierwszy raz, SandFly pokazuje powiadomienie „Czy zezwolić aplikacji (aplikacja) na korzystanie z monitora brajlowskiego?”. Otwiera ono ostrzeżenie, że aplikacja będzie otrzymywać każdy klawisz naciśnięty na monitorze, w tym wpisywany tekst. Wybierz **Zezwól** lub **Nie zezwalaj**. **Brajl** > **Monitor brajlowski** > **Aplikacje korzystające z monitora brajlowskiego** zawiera listę tych aplikacji. Możesz tam zezwolić każdej z nich lub cofnąć zezwolenie.

SandFly odbiera monitor, gdy aplikacja go zwróci lub zakończy działanie, a także na czas zablokowania urządzenia.

Interfejs dla programistów opisano w dokumencie [Using the braille display from another app](https://github.com/aaron-gh/SandFly/blob/master/docs/braille-display-access-api.md).

### Notatki brajlowskie {#braille-notes}

Notatki brajlowskie to notatki tekstowe przechowywane w SandFly, do pisania i czytania na monitorze brajlowskim lub klawiaturze brajlowskiej. Otwórz **Brajl** > **Notatki brajlowskie** w ustawieniach SandFly albo uruchom **Otwórz notatki brajlowskie**: polecenie SandFly z grupy **Brajl** w ustawieniach **Polecenia** oraz polecenie monitora brajlowskiego z grupy **Podstawowe funkcje sterowania**. Żadne z nich nie ma gestu ani klawiszy, dopóki ich nie przypiszesz.

- **Nowa notatka** otwiera pustą notatkę.
- **Otwórz plik** tworzy notatkę z pliku tekstowego lub pliku BRF o rozmiarze do 2 MB. Plik BRF jest pokazywany na monitorze brajlowskim jako jego komórki, bez tłumaczenia. Jego wiersze są łączone tam, gdzie podzielono je tylko, by zmieściły się w jego długości wiersza, więc tekst zawija się do komórek Twojego monitora; akapity, puste wiersze i wcięte wiersze pozostają bez zmian, a podziały stron są pomijane.
- Każda notatka jest wyświetlana według pierwszego wiersza, z godziną ostatniej zmiany.

Notatka jest polem tekstowym zapisywanym po jego opuszczeniu. Notatka pozostawiona pusta jest usuwana. Menu **Więcej opcji** zawiera **Udostępnij**, które wysyła tekst do innej aplikacji, **Udostępnij jako BRF**, które wysyła go jako plik BRF w języku czytania i stopniu brajla monitora brajlowskiego, oraz **Usuń**. **Udostępnij jako BRF** pyta o **Komórki w wierszu** i **Wiersze na stronie** (0 oznacza brak podziału na strony): za pierwszym razem 40 i 25, potem ostatnio wybrane liczby. Wiersze są dzielone między słowami.

### Słownik brajlowski i słownik symboli {#braille-dictionaries}

Otwórz **Brajl** > **Słownik brajlowski**, żeby zmienić tekst wyświetlany na monitorze. Możesz zastąpić symbol słowem albo pominąć wybrany fragment. Słownik mowy ma osobne wpisy, które wpływają na wymowę.

1. Wybierz **Dodaj zamiennik**.
2. Wpisz **Tekst**, a w polu **Zastąp tekstem** wpisz, co ma być pokazane zamiast niego. Jeśli pole **Zastąp tekstem** jest puste, tekst nie jest pokazywany na monitorze.
3. Aby wpis działał tylko w jednej aplikacji, w polu **Aplikacja** wybierz **Wszystkie aplikacje**, a potem aplikację.
4. W razie potrzeby wybierz **Tylko całe słowa** lub **Wyrażenie regularne**. Zobacz [](#speech-regular-expressions).
5. Wybierz **OK**.

Wpisy są stosowane w kolejności na liście. Tak jak w słowniku mowy ekran zawiera pozycję **Wszystkie aplikacje** i każdą aplikację, która ma wpisy, z liczbą wpisów. Wybierz jedną z nich, aby otworzyć jej wpisy. Wpisywany tekst oraz ekrany słownika mowy, słownika symboli i słownika brajlowskiego są wyświetlane bez zmian. Opcje **Eksportuj do pliku** i **Importuj z pliku** zapisują lub wczytują listę.

**Brajl** > **Słownik symboli** otwiera tę samą listę co **Mowa** > **Słownik symboli**. Możesz w niej ustawić, czym zastąpić symbol lub ciąg symboli w mowie i na monitorze brajlowskim. Na przykład możesz zamienić kropkę na spację. Wpis pasuje do dokładnego tekstu, nawet bez odstępu od poprzedniego słowa. Zamienniki są stosowane po słowniku brajlowskim. Zobacz [](#speech).
