## Dotyk {#touch}

Na ekranie **Dotyk** możesz zdecydować, kiedy SandFly ustawia fokus i aktywuje element. Są tu też opcje blokady dotyku i przekazywania dotknięć do wybranych aplikacji. Zobacz również [gesty](#gestures) oraz [czytanie ekranu dotykiem](#reading).

### Ustawianie fokusu i aktywowanie elementów {#touch-activation}

Domyślnie, gdy dotkniesz elementu, SandFly ustawia na nim fokus i go odczytuje. Stuknij potem dwa razy w dowolnym miejscu, żeby aktywować ten element. Możesz zmienić sposób aktywacji w ustawieniach **Dotyk**.

#### Opóźnienie fokusu {#touch-focus-delay}

Wybierz **Dotyk** > **Opóźnienie fokusu**, aby ustawić, jak długo SandFly czeka po dotknięciu, zanim przeniesie fokus i odczyta element. Do wyboru masz od **Bez opóźnienia** (0,01 sekundy) do 2 sekund. Domyślnie SandFly czeka 0,1 sekundy. Krótszy czas oznacza szybszą reakcję na dotyk. Przesunięcie, które zacznie się w tym czasie, nadal jest przesunięciem; przy 0,05 sekundy lub mniej wystarczy, że palec przesunie się w tym czasie o 0,4 mm. Te krótkie opóźnienia nigdy nie są krótsze niż czas, w jakim ekran dotykowy zgłasza ruch palca podczas przesunięcia; SandFly uczy się go z rozpoznanych przesunięć, a na niektórych telefonach wynosi on około 0,05 sekundy. Wybranie czasu krótszego niż 0,1 sekundy włącza, po ostrzeżeniu, **Kliknij raz, aby uaktywnić** i **Dwukrotne kliknięcie po przesunięciu**, bo stuknięcie od razu przenosi fokus na element pod palcem. Ponowne wybranie 0,1 sekundy lub dłużej wyłącza te z nich, które włączyło krótsze opóźnienie, chyba że w międzyczasie zmienisz je sam. Gdy **Kliknij raz, aby uaktywnić** jest ponownie wyłączone, stuknięcie tylko przenosi fokus na element pod palcem, a dwa szybkie stuknięcia to dwa stuknięcia, więc elementy aktywujesz innym gestem, na przykład stuknięciem w róg; na klawiaturze obowiązuje metoda pisania. Opcja wymaga Androida 13 lub nowszego.

Możesz dodać **Opóźnienie fokusu** do [sterowania czytaniem](#commands). Domyślnie tej opcji nie ma na liście.

#### Aktywowanie jednym stuknięciem {#touch-single-tap}

Gdy **Dotyk** > **Kliknij raz, aby uaktywnić** jest włączone, pojedyncze stuknięcie na elemencie z fokusem uaktywnia go. Opcja jest domyślnie wyłączona. Wymaga czytania dotykiem. Jest niedostępna na telewizorach.

Przy **Opóźnieniu fokusu** 0,1 sekundy lub dłuższym stuknięcie najpierw czeka na drugie stuknięcie przez czas ustawiony w opcji **Maksymalny odstęp między kliknięciami jednym palcem**. Stuknięcie w inny element przenosi na niego fokus, a dwukrotne stuknięcie w dowolnym miejscu ekranu wykonuje polecenie dwukrotnego stuknięcia, tak jak przy wyłączonym **Kliknij raz, aby uaktywnić**.

Przy krótszym **Opóźnieniu fokusu** pojedyncze stuknięcie na elemencie z fokusem lub obok niego wykonuje polecenie dwukrotnego stuknięcia, gdy palec się uniesie. Palec przytrzymany tam nieruchomo przez czas długiego naciśnięcia ustawiony w Androidzie wykonuje polecenie dwukrotnego stuknięcia i przytrzymania. Drugie stuknięcie w czasie ustawionym w opcji **Maksymalny odstęp między kliknięciami jednym palcem** nic nie robi, więc dwukrotne stuknięcie z przyzwyczajenia wykonuje polecenie raz. Stuknięcie w innym miejscu jest odczytywane, gdy palec się uniesie, bez czekania na drugie stuknięcie, chyba że włączone jest **Dwukrotne kliknięcie po przesunięciu**. Te ustawienia działają tylko przy **Opóźnieniu fokusu** krótszym niż 0,1 sekundy:

- **Odległość pojedynczego kliknięcia**: jak daleko od elementu z fokusem stuknięcie nadal się liczy: **Na elemencie**, 0,5 cm, 1 cm, 1,5 cm lub 2 cm. Domyślnie 0,5 cm. Wokół elementu, który zajmuje ponad połowę ekranu, liczą się tylko stuknięcia na nim. Stuknięcie innego elementu w tej odległości albo kontrolki wewnątrz elementu z fokusem przenosi fokus na ten element. Liczy się tylko element, na który sam przeniesiesz fokus, a nie taki, na który przeniósł go SandFly lub aplikacja, na przykład pierwszy element nowego ekranu, i tylko dopóki nadal pokazuje ten sam element.
- **Pojedyncze kliknięcie tylko w czasie między kliknięciami**: stuknięcie liczy się tylko w czasie ustawionym w opcji **Maksymalny odstęp między kliknięciami jednym palcem** od poprzedniego dotyku; późniejsze stuknięcie przenosi fokus na element pod palcem. Opcja jest domyślnie wyłączona.
- **Dwukrotne kliknięcie po przesunięciu**: gdy przesunięcie palcem lub polecenie przeniesie fokus na element albo przesunięcie jednym palcem przejdzie w obrębie elementu z fokusem, na przykład po słowach lub wierszach, dwukrotne stuknięcie w dowolnym miejscu ekranu wykonuje na nim polecenie dwukrotnego stuknięcia. Stuknięcie na elemencie lub poza nim czeka wtedy na ewentualne drugie stuknięcie, zanim SandFly odczyta element pod palcem, więc pojedyncze stuknięcie nie aktywuje elementu. Palec przytrzymany nieruchomo na elemencie nadal wykonuje polecenie dwukrotnego stuknięcia i przytrzymania. Palec przytrzymany w innym miejscu przenosi fokus dopiero wtedy, gdy pozostaje na ekranie dłużej niż przy stuknięciu, nawet gdy **Opóźnienie fokusu** jest krótsze. Kończy się to, gdy dotkniesz elementu. Opcja jest domyślnie wyłączona i włącza się, gdy **Opóźnienie fokusu** jest krótsze niż 0,1 sekundy.
- **Limit czasu na dwukrotne kliknięcie po przesunięciu**: kończy **Dwukrotne kliknięcie po przesunięciu** 1, 2, 3 lub 5 sekund po przesunięciu lub poleceniu, nawet jeśli nie dotknięto elementu. Domyślnie **Wyłączony**.

#### Aktywowanie po uniesieniu palca {#touch-lift-to-activate}

Jeśli włączysz tę funkcję, po dotknięciu elementu wystarczy unieść palec, by go aktywować. Działa to podobnie do wpisywania liter na klawiaturze ekranowej. Zasięg działania wybierzesz w menu **Dotyk** > **Aktywowanie po puszczeniu**.

- **Wyłączone** to ustawienie domyślne.
- **Tylko na pasku nawigacji** uaktywnia w ten sposób przyciski Wstecz, Ekran główny i Przegląd.
- **Na całym ekranie** obejmuje wszystkie elementy.

Opcję **Aktywowanie po puszczeniu** możesz też dodać do [sterowania czytaniem](#commands), żeby zmieniać ją przesunięciem w górę lub w dół. Domyślnie nie ma jej na liście.

#### Anuluj aktywowanie po uniesieniu palca {#touch-lift-cancel}

Gdy używasz **Aktywowanie po puszczeniu**, możesz w dwóch sytuacjach unieść palec bez aktywowania elementu.

- Zsuń palec za dolną krawędź ekranu. SandFly da znać dźwiękiem i wibracją, gdy tam dotrzesz. Unieś palec w obrębie dolnych 3,5 mm ekranu, żeby anulować. Działa to również wtedy, gdy klawiatura wpisuje znaki po uniesieniu palca.
- Przytrzymaj palec na elemencie. Najpierw ustaw czas w **Dotyk** > **Przytrzymaj, aby anulować**. Dostępne wartości to **1 sekunda**, **2 sekundy**, **3 sekundy** i **5 sekund**. Gdy minie wybrany czas, usłyszysz ten sam dźwięk i poczujesz wibrację. Możesz wtedy unieść palec. Domyślnie ustawiona jest wartość **Wyłączony**. Na klawiaturze, która wpisuje po uniesieniu palca, przytrzymanie klawisza nadal działa w sposób przewidziany przez klawiaturę.

#### Aktywuj szybkim stuknięciem {#touch-tap-to-activate}

Włącz **Dotyk** > **Kliknij, aby uaktywnić**, jeśli chcesz aktywować element krótkim stuknięciem, zanim SandFly ustawi na nim fokus. Jeśli fokus zmienił się w ciągu ostatnich trzech sekund, SandFly poczeka na drugie stuknięcie. Możesz wtedy nadal aktywować element, na którym jest fokus, dwukrotnym stuknięciem. Opcja jest domyślnie wyłączona.

#### Przyciski paska nawigacji {#touch-navigation-bar}

Opcja **Dotyk** > **Aktywuj przyciski paska nawigacji jednym dotknięciem** przekazuje dotknięcia paska bezpośrednio do Androida. Stuknięcie naciska przycisk, a przytrzymanie działa tak jak w systemie, na przykład na przycisku ekranu głównego. Funkcja jest domyślnie wyłączona i wymaga Androida 11. Gdy ją włączysz, **Aktywowanie po puszczeniu** przestaje obejmować pasek nawigacji.

SandFly odczytuje nazwę dopiero po naciśnięciu przycisku, na przykład „Wstecz”. Żeby wyciszyć te nazwy, wyłącz **Dotyk** > **Odczytuj nazwy przycisków paska nawigacji**. Domyślnie opcja jest włączona.

#### Aktywuj element bezpośrednim dotknięciem {#touch-activate-with-tap}

Niektóre elementy reagują tylko na dotknięcie ekranu w miejscu, w którym się znajdują. Gdy zwykła aktywacja nic nie robi, użyj **Aktywuj dotknięciem**. SandFly wykona pojedyncze stuknięcie w środku elementu, na którym jest fokus. Polecenie jest domyślnie nieprzypisane. Możesz dodać [gest](#gestures) lub skrót klawiszowy. [Skrypt](#scripts) może stosować ten sposób przy każdej aktywacji wybranych elementów. Obie metody wymagają Androida 11 lub nowszego. Na wcześniejszej wersji aktywacja działa jak zwykle.

Aby używać dotknięcia przy każdej aktywacji w danej aplikacji, zaznacz ją w **Dotyk** > **Dwukrotne kliknięcie symuluje dotknięcie ekranu**. Możesz również uruchomić w tej aplikacji polecenie **Przełącz symulowanie dotknięcia przy dwukrotnym kliknięciu w tej aplikacji**. Domyślnie nie ma ono gestu. Aktywowanie elementu w tej aplikacji wykonuje wtedy stuknięcie. Element, któremu aplikacja nadaje własną nazwaną czynność aktywacji, na przykład Odtwórz na wiadomości głosowej w Telegramie, jest zamiast tego aktywowany tą czynnością, a stuknięcie następuje tylko wtedy, gdy aplikacja jej nie przyjmie. SandFly ogłosi, czy włączono stuknięcie ekranu przy dwukrotnym kliknięciu, czy je wyłączono. Gdy nie ma aplikacji na pierwszym planie, usłyszysz komunikat o jej braku. Ta funkcja wymaga Androida 11 i jest niedostępna na zegarkach i telewizorach.

#### Przesuń palcem na elemencie z fokusem {#touch-swipe-on-item}

Te polecenia z kategorii **Przesunięcia na elemencie**, domyślnie nieprzypisane, wysyłają do aplikacji przesunięcie jednym palcem, które zaczyna się na środku elementu z fokusem:

- **Przesuń w górę na elemencie**, **Przesuń w dół na elemencie**, **Przesuń w lewo na elemencie** i **Przesuń w prawo na elemencie** przesuwają w danym kierunku, na przykład żeby przesunięciem wiadomości na nią odpowiedzieć.
- **Przytrzymaj palec na elemencie i przesuń w górę**, **Przytrzymaj palec na elemencie i przesuń w dół**, **Przytrzymaj palec na elemencie i przesuń w lewo** i **Przytrzymaj palec na elemencie i przesuń w prawo** dotykają elementu, przytrzymują dotyk przez czas długiego naciśnięcia ustawiony w Androidzie, a potem przesuwają bez odrywania palca. Na przykład ustaw fokus na przycisku wiadomości głosowej w WhatsAppie i uruchom **Przytrzymaj palec na elemencie i przesuń w górę**, żeby nagrywać z zablokowanym nagrywaniem.

**Przesuń w górę na ekranie**, **Przesuń w dół na ekranie**, **Przesuń w lewo na ekranie** i **Przesuń w prawo na ekranie** z tej samej kategorii wysyłają takie samo przesunięcie od środka części ekranu zajmowanej przez aplikację, niezależnie od tego, co ma fokus. W aplikacjach, które pokazują jeden film naraz, takich jak TikTok, YouTube Shorts i Instagram Reels, **Przesuń w górę na ekranie** i **Przesuń w dół na ekranie** przechodzą do następnego lub poprzedniego filmu. Aby w takiej aplikacji używać do nich przesunięć jednym palcem, przypisz je w **Gesty** > **Gesty w aplikacjach**; zobacz [](#gestures-in-apps).

Przesunięcie obejmuje połowę szerokości lub wysokości ekranu, a po przytrzymaniu jedną trzecią. Jest na tyle szybkie, że aplikacje traktują je jak rzut, i kończy się 5 mm od krawędzi ekranu. W tych aplikacjach z filmami **Przesuń w górę na elemencie** i **Przesuń w dół na elemencie** zmieniają film tylko wtedy, gdy fokus jest na elemencie filmu, na przykład jego opisie, a nie na karcie paska kart aplikacji. Przy poleceniach na elemencie SandFly odczytuje „Żaden element nie ma fokusu”, gdy żaden element nie ma fokusu, i „Niedostępne”, gdy element jest przy krawędzi ekranu w kierunku przesunięcia. Wszystkie te polecenia wymagają Androida 11 lub nowszego.

#### Mowa podczas dotykania ekranu {#touch-speech}

Domyślnie dotknięcie ekranu zatrzymuje mowę. Jeśli chcesz, żeby SandFly czytał do chwili przeniesienia fokusu dotykiem, wyłącz **Mowa** > **Zatrzymywanie mowy** > **Przerywaj mowę po dotknięciu ekranu**. Przy wyłączonej opcji gest, który uruchamia polecenie, nadal zatrzymuje mowę, z wyjątkiem poleceń zmieniających mowę lub dźwięk, takich jak głośność, szybkość mowy, wysokość głosu, wstrzymanie lub wznowienie, oraz wyboru lub zmiany opcji sterowania czytaniem, która zmienia mowę lub dźwięk. Dwukrotne stuknięcie zatrzymuje mowę, gdy drugie stuknięcie dotknie ekranu, przed zakończeniem dwukrotnego stuknięcia; dwukrotne stuknięcie z przytrzymaniem również zatrzymuje wtedy mowę. Gdy potrójne stuknięcie uruchamia polecenie zmieniające mowę lub dźwięk, dwukrotne stuknięcie zatrzymuje mowę dopiero po zakończeniu. Przy włączonym **Dotyk** > **Kliknij raz, aby uaktywnić** i **Opóźnieniu fokusu** krótszym niż 0,1 sekundy w ten sposób zatrzymuje mowę tylko dwukrotne stuknięcie po przesunięciu. Zatrzymanie mowy przy drugim stuknięciu wymaga Androida 13 lub nowszego oraz **Ustawienia programisty** > **Rozpoznawaj gesty w SandFly**. Zobacz [ustawienia mowy](#speech).

### Zablokuj dotyk {#touch-lock}

Po zablokowaniu dotyku SandFly nie wykonuje gestów ani nie przekazuje dotknięć do aplikacji. Nadal możesz używać klawiszy, poleceń klawiszy głośności, gestów na czytniku linii papilarnych, stuknięć w tył urządzenia i potrząśnięcia. Polecenia, które dotykają ekranu, na przykład **Aktywuj dotknięciem**, **Przytrzymaj dotyk na elemencie z fokusem**, polecenia przesunięcia na elemencie i na ekranie oraz dotknięcia w makrach, nadal trafiają do aplikacji. Blokada wymaga Androida 13 lub nowszego oraz włączonej opcji **Ustawienia programisty** > **Rozpoznawaj gesty w SandFly**.

Użyj polecenia **Zablokuj lub odblokuj dotyk**. Usłyszysz „Dotyk zablokowany” lub „Dotyk odblokowany”. Przypisz polecenie do [klawisza głośności](#buttons), skrótu klawiszowego lub [stuknięcia w tył urządzenia](#gestures-back-tap), żeby odblokować ekran bez dotykania. Jednoczesne naciśnięcie obu klawiszy głośności zawsze odblokowuje dotyk. Aby obu klawiszami głośności również blokować dotyk, przypisz **Zablokuj lub odblokuj dotyk** do **Przyciski zwiększania i zmniejszania głośności razem** w **Przyciski głośności**; zobacz [](#buttons-commands).

W menu **Dotyk** > **Automatycznie blokuj dotyk** wybierzesz, kiedy ma się włączać blokada.

- **Nigdy** to ustawienie domyślne.
- **Po włączeniu ekranu** włącza blokadę za każdym razem, gdy ekran się zapala. Użyj polecenia lub obu klawiszy głośności, żeby odblokować dotyk.
- **Na ekranie blokady** włącza blokadę do chwili odblokowania telefonu.
- **Gdy czujnik zbliżeniowy jest zasłonięty** blokuje dotyk przy włączonym ekranie, gdy czujnik przysłania na przykład ucho lub kieszeń.
- **Gdy czujnik zbliżeniowy jest zasłonięty podczas połączenia** blokuje dotyk przy włączonym ekranie, gdy coś zasłania czujnik zbliżeniowy podczas połączenia odebranego, wybieranego lub zawieszonego. Dzwoniące połączenie nie blokuje dotyku. SandFly używa czujnika zbliżeniowego tylko podczas połączeń. Wymaga to uprawnienia Telefon.

SandFly nie odczytuje komunikatu przy automatycznej blokadzie.

Reakcję na dotknięcie wybierzesz w menu **Dotyk** > **Reakcja na dotyk podczas blokady**. Do wyboru masz **Nic**, **Dźwięk** i **Wibracja**. Domyślnie ustawiona jest wartość **Nic**.

[Skrypty](#scripts) mogą blokować dotyk na najwyżej 10 sekund.

### Przenoszenie fokusu kliknięciem {#touch-tap-to-move-focus}

Gdy przenoszenie fokusu kliknięciem jest włączone, stuknięcie jednym palcem w dowolnym miejscu ekranu wykonuje polecenie przesunięcia jednym palcem w prawo, na przykład **Następny element**. Po przesunięciu w lewo stuknięcia wykonują polecenie przesunięcia w lewo, na przykład **Poprzedni element**, aż do następnego przesunięcia w prawo. Stuknięcie przenosi fokus po upływie czasu na drugie stuknięcie, więc dwukrotne stuknięcie nadal wykonuje polecenie dwukrotnego stuknięcia. Palec przytrzymany na ekranie lub przesuwany po nim nadal przenosi fokus na elementy pod nim. Stuknięcia na klawiaturze wpisują znaki lub przenoszą fokus na klawisze jak zwykle.

Aby włączyć lub wyłączyć przenoszenie fokusu kliknięciem, użyj polecenia **Włącz lub wyłącz przenoszenie fokusu kliknięciem** z kategorii **SandFly**. Domyślnie nie ma ono gestu. SandFly odczytuje „Przenoszenie fokusu kliknięciem włączone” lub „Przenoszenie fokusu kliknięciem wyłączone”. **Kliknij raz, aby uaktywnić** i **Kliknij, aby uaktywnić** nie działają, gdy funkcja jest włączona. Funkcja jest wyłączona po każdym uruchomieniu SandFly. Wymaga Androida 13 lub nowszego oraz **Ustawienia programisty** > **Rozpoznawaj gesty w SandFly**.

### Wyłącz czytanie dotykiem {#touch-explore-by-touch-off}

Polecenie **Włącz lub wyłącz czytanie dotykiem** z kategorii **SandFly** wyłącza czytanie dotykiem bez okna potwierdzenia i włącza je ponownie. Gdy czytanie dotykiem jest wyłączone, SandFly nadal mówi, dotknięcia trafiają do aplikacji tak jak bez czytnika ekranu, a gesty dotykowe nic nie robią. Klawisze, polecenia klawiszy głośności, gesty na czytniku linii papilarnych, stuknięcie w tył urządzenia i potrząśnięcie nadal działają, więc przypisz polecenie do naciśnięcia klawisza głośności lub skrótu klawiszowego, żeby ponownie włączyć czytanie dotykiem; zobacz [](#buttons). Czytanie dotykiem włącza się ponownie po wyłączeniu i włączeniu SandFly. Ustawienie **Czytanie dotykiem** w **Ustawienia programisty** się nie zmienia. Polecenie jest niedostępne na zegarkach i telewizorach.

### Dotyk bezpośredni {#touch-direct-touch}

Niektóre aplikacje, na przykład gry dźwiękowe, potrzebują bezpośredniego dostępu do dotknięć i przesunięć. Przy zwykłym czytaniu dotykiem te gesty przechwytuje najpierw SandFly. Włącz dla nich dotyk bezpośredni. SandFly pozostanie włączony i będzie czytał, a dotknięcia trafią od razu do aplikacji. Funkcja wymaga Androida 11 lub nowszego. Jest niedostępna na zegarkach i telewizorach.

#### Włącz dotyk bezpośredni w wybranej aplikacji {#touch-direct-touch-apps}

1. Otwórz **Dotyk** > **Dotyk bezpośredni**.
2. W sekcji **Aplikacje** zaznacz te, do których dotknięcia mają trafiać bezpośrednio.

Kiedy przejdziesz do zaznaczonej aplikacji, SandFly powie „Dotyk bezpośredni włączony”. Kiedy SandFly znowu przejmie dotyk, usłyszysz „Dotyk bezpośredni wyłączony”.

Na ekranie **Dotyk bezpośredni** znajdziesz następujące opcje.

- **Dotyk bezpośredni** włącza lub wyłącza funkcję dla wszystkich zaznaczonych aplikacji. Domyślnie jest włączony.
- **Odczytuj zmiany stanu dotyku bezpośredniego** jest domyślnie włączone.
- **Wibruj przy zmianie stanu dotyku bezpośredniego** jest domyślnie wyłączone.
- **Utwórz kopię zapasową ustawień** zapisuje ustawienia dotyku bezpośredniego do pliku. **Przywróć ustawienia** je wczytuje, np. na innym urządzeniu.
- **Aplikacje** zawierają aplikacje i klawiatury ekranowe. Przy każdej pozycji jest pole wyboru.

**Szukaj aplikacji** u góry ekranu pokazuje, zamiast listy ekranu, aplikacje, których nazwa lub dalsze słowo nazwy zaczyna się od wpisanego tekstu, każdą z polem wyboru i czynnościami.

Polecenie **Włącz lub wyłącz dotyk bezpośredni dla tej aplikacji** dodaje aplikację z pierwszego planu do listy albo ją z niej usuwa. Przy dodawaniu włącza również główny przełącznik **Dotyk bezpośredni**. Możesz przypisać je do naciśnięcia klawisza głośności. Dzięki temu osoba widząca może obsłużyć aplikację, która nie współpracuje z SandFly, a Ty nadal słyszysz mowę. Tą samą drogą wyłączysz dotyk bezpośredni bez użycia ekranu. Kiedy na pierwszym planie są ustawienia SandFly lub panel powiadomień, usłyszysz „Brak aplikacji dla dotyku bezpośredniego”.

Jeśli chcesz przełączać funkcję bez zamykania aplikacji, dodaj kafelek **Dotyk bezpośredni** do szybkich ustawień Androida.

#### Kiedy SandFly ponownie przejmuje dotyk {#touch-direct-touch-return}

SandFly przejmuje dotyk, gdy otworzy się okno dialogowe, na wierzchu pojawi się inna aplikacja albo panel powiadomień lub szybkie ustawienia zajmą co najmniej połowę ekranu. Dzieje się tak również wtedy, gdy fokus przejdzie do pola tekstowego lub ekran zgaśnie. Po ustąpieniu przyczyny dotknięcia znów trafiają do aplikacji. Klawiaturę ekranową nadal możesz przeglądać dotykiem, nawet gdy reszta ekranu działa bezpośrednio.

#### Pisanie w aplikacji z własną klawiaturą {#touch-direct-typing}

Jeśli aplikacja wyświetla własną klawiaturę, otwórz jej czynności na liście **Aplikacje** i wybierz **Włącz pisanie bezpośrednie**. Dotknięcia klawiszy również trafią wtedy bezpośrednio do aplikacji. Na liście przy tej aplikacji pojawi się informacja o włączonym pisaniu bezpośrednim. Żeby je wyłączyć, użyj **Wyłącz pisanie bezpośrednie**.

#### Klawiatury z własną mową {#touch-direct-touch-keyboards}

Klawiatura, która mówi sama, na przykład osobna klawiatura brajlowska, może potrzebować bezpośredniego dotyku w każdej aplikacji. Zaznacz ją na liście **Aplikacje**. Gdy klawiatura jest widoczna, dostaje dotknięcia w swoim obszarze. Pozostałą część ekranu obsługuje SandFly. Klawiatura, która rysuje klawisze w nakładce ułatwień dostępu i ma włączoną własną usługę ułatwień dostępu, zachowuje ustawiony przez siebie obszar dotyku, także bez zaznaczenia na liście.

#### Aplikacje wybierające obszar dotyku bezpośredniego {#touch-direct-touch-areas}

Aplikacja może zadeklarować, że potrzebuje dotyku bezpośredniego. SandFly włączy go, gdy aplikacja po raz pierwszy znajdzie się na pierwszym planie. Możesz ją odznaczyć na liście **Aplikacje**.

Niektóre aplikacje przejmują tylko część ekranu, na przykład planszę gry. Na pozostałym obszarze możesz korzystać z czytania dotykiem. Aplikacja może też sama zakończyć przejmowanie dotyku. Funkcje te działają, gdy aplikacja jest zaznaczona na liście **Aplikacje**. Zobacz [interfejs dotyku bezpośredniego dla programistów](#api-direct-touch).

### Siatka ekranu {#touch-screen-grid}

Niektóre aplikacje, na przykład gry, rysują swoje elementy sterujące w sposób, którego SandFly nie może odczytać, więc czytanie dotykiem nie znajduje niczego na ich ekranach. Siatka ekranu dzieli ekran na komórki, które możesz przeglądać i stukać, i zapisuje nazwane punkty dla każdego ekranu aplikacji. Wymaga Androida 11 lub nowszego. Jest niedostępna na zegarkach i telewizorach.

#### Używaj siatki ekranu {#touch-screen-grid-use}

1. Przypisz polecenie **Siatka ekranu** z kategorii **Aktywacja** do gestu, skrótu klawiszowego lub naciśnięcia klawisza głośności. Domyślnie nie ma ono przypisania. Zobacz [](#commands-assign).
2. Otwórz aplikację i uruchom **Siatka ekranu**. SandFly odczytuje „Siatka ekranu” i przenosi fokus na pierwszą komórkę.

- Każda komórka jest odczytywana jako jej wiersz i kolumna, na przykład „Wiersz 3, kolumna 2”, a po nich nazwy zapisanych w niej punktów. Przeglądaj komórki dotykiem albo przechodź po nich przesunięciami palca, od lewej do prawej i z góry na dół.
- Stuknij dwukrotnie komórkę, aby zamknąć siatkę i stuknąć ekran na środku komórki. Możesz wtedy przeglądać to, co aplikacja pokaże dalej.
- Aby zapisać komórkę jako punkt ekranu, ustaw na niej fokus, otwórz menu SandFly i wybierz **Nadaj nazwę temu punktowi**. Wpisz nazwę i wybierz **OK**. SandFly zapisuje środek komórki dla ekranu aplikacji pod siatką. Gdy środek komórki jest już punktem ekranu, jego nazwa jest wpisana w pole, a nowa nazwa ją zastępuje. **Nadaj nazwę temu punktowi** jest w menu SandFly tylko na komórce siatki. Jest też poleceniem w kategorii **Aktywacja**.
- Aby zamknąć siatkę, użyj gestu **Wstecz**, naciśnij Wstecz lub Escape albo ponownie uruchom **Siatka ekranu**. SandFly odczytuje „Zamknięto siatkę ekranu”.

Siatka obejmuje cały ekran, łącznie z paskiem stanu i paskiem nawigacji. Rysuje tylko cienkie, półprzezroczyste linie między komórkami, więc aplikacja pozostaje pod nią widoczna, a osoba widząca może powiedzieć, w której komórce jest dany element sterujący. Wiersze, kolumny i nazwy punktów są odczytywane, a nie wyświetlane. Siatka zamyka się, gdy na pierwszy plan przejdzie inna aplikacja, ekran zgaśnie, zacznie się połączenie albo SandFly zostanie wstrzymany lub wyłączony.

Gdy widoczna jest klawiatura ekranowa, **Siatka ekranu** ukrywa ją przed otwarciem siatki, a **Zapisane punkty** przed stuknięciem, tak jak przycisk Wstecz. Aplikacja może przesuwać elementy sterujące, gdy klawiatura jest widoczna, dlatego punkty są zapisywane i stukane przy ukrytej klawiaturze. Okno klawiatury niższe niż jedna szósta ekranu, na przykład pasek narzędzi pokazywany przy klawiaturze fizycznej, pozostaje.

#### Stuknij zapisany punkt {#touch-screen-grid-tap-point}

Polecenie **Zapisane punkty** z kategorii **Aktywacja** otwiera menu zapisanych punktów ekranu na pierwszym planie. Wybierz punkt, aby stuknąć w tym miejscu ekranu; SandFly odczytuje „Stuknięto punkt” i nazwę punktu, na przykład Stuknięto punkt „Odtwórz”. Gdy siatka jest otwarta, menu zawiera punkty ekranu pod siatką, a wybranie punktu zamyka siatkę przed stuknięciem. Gdy aplikacja nie ma punktów, SandFly odczytuje „Brak zapisanych punktów w tej aplikacji”, a gdy nie ma ich ekran, „Brak zapisanych punktów”.

Każdy ekran aplikacji, na przykład ekran główny i ekran czatu, ma własne punkty. Punkt zapisany w miejscu, w którym SandFly nie zna ekranu, na przykład w aplikacji otwartej przed uruchomieniem SandFly, jest pokazywany na każdym ekranie aplikacji, z wyjątkiem ekranów, na których w tym samym miejscu jest punkt danego ekranu. Aplikacja, która pokazuje wszystkie swoje ekrany w jednym oknie, jak wiele gier, ma jeden zestaw punktów.

Punkt jest zapisywany jako część szerokości i wysokości ekranu, więc jest w tym samym miejscu ekranu po obróceniu ekranu lub rozłożeniu telefonu. Aplikacja, która rozmieszcza elementy sterujące inaczej na ekranie o innym kształcie, potrzebuje własnych punktów dla tego kształtu.

Aby stuknąć punkt z makra, dodaj krok **Kliknij w podanym miejscu** z położeniem pokazanym dla punktu w **Zapisane punkty**. Zobacz [](#macros-steps).

#### Ustawienia siatki ekranu {#touch-screen-grid-settings}

Otwórz **Siatka ekranu** w ustawieniach SandFly:

- **Kolumny**: od 2 do 10. Domyślnie 4.
- **Wiersze**: od 2 do 20. Domyślnie 8.
- **Zapisane punkty**: zapisane punkty każdej aplikacji. Zobacz [](#touch-screen-grid-saved-points).

#### Zarządzaj zapisanymi punktami {#touch-screen-grid-saved-points}

**Siatka ekranu** > **Zapisane punkty** pokazuje zapisane punkty pod nazwą każdej aplikacji: najpierw punkty wszystkich ekranów, potem punkty każdego ekranu. Przy każdym punkcie widać jego nazwę, nazwę jego ekranu i jego położenie na tym ekranie w pikselach, na przykład „Main, Kliknij w punkcie: 540, 1200”. Stuknij dwukrotnie punkt i wybierz **Zmień nazwę** lub **Usuń**. Obie pozycje są też w **Czynności** każdego punktu.

Każda aplikacja przechowuje do 100 punktów wszystkich swoich ekranów razem, a punkty są przechowywane dla najwyżej 200 aplikacji; najpierw usuwana jest aplikacja, która najdawniej dostała punkt. Zapisane punkty są dołączane do kopii zapasowych ustawień, a profile ustawień ich nie zmieniają.

### Przywróć odczyt podczas przesuwania palca {#touch-stuck}

Na niektórych telefonach Android może po dotknięciu kilkoma palcami zablokować czytanie dotykiem aż do ponownego uruchomienia urządzenia. Gesty i stuknięcia działają, ale podczas przesuwania palca SandFly niczego nie odczytuje. Dotyczy to wszystkich czytników na urządzeniu.

Opcja **Dotyk** > **Przywracaj działanie czytania dotykiem** jest domyślnie włączona. SandFly rozpoznaje problem, gdy podczas czytania dotykiem nie znajduje elementów. Do naprawy potrzebuje uprawnienia `DUMP`.

- Jeśli działa [Shizuku](#updates), SandFly przyznaje sobie uprawnienie przy starcie i po włączeniu tej opcji. Za pierwszym razem Shizuku wyświetli prośbę o zgodę.
- Możesz też nadać uprawnienie raz przez `adb`. Dopóki go nie ma, SandFly pokazuje polecenie. Użyj **Skopiuj polecenie**, żeby skopiować je do schowka.

```
adb shell pm grant io.github.aaron_gh.sandfly android.permission.DUMP
```

Jeśli SandFly ma uprawnienie, mówi „Przywracanie czytania dotykiem”, kończy dotknięcia, które Android nadal traktował jako aktywne, i mówi „Przywrócono czytanie dotykiem”. Dotknięcie podczas naprawy trafia bezpośrednio do aplikacji. Naprawa działa na telefonach, które pokazują te dotknięcia w `dumpsys input`, na przykład na telefonach Samsunga.

Gdy brakuje uprawnienia lub telefon nie udostępnia danych, SandFly może tylko ostrzec o możliwej blokadzie. W takiej sytuacji uruchom telefon ponownie. Ostrzeżenie może się też pojawić, gdy przyłożysz palec do miejsca bez elementów do odczytania, na przykład w grze. SandFly podaje je najwyżej raz na 10 minut.

Jeżeli ekran zgaśnie podczas dotykania, Android może potraktować uniesione palce tak, jakby dalej dotykały ekranu. Wtedy działa wyłącznie czytanie dotykiem, a gesty i dwukrotne stuknięcia przestają reagować. SandFly wykrywa zgaśnięcie ekranu w trakcie dotyku lub dwa kolejne dotknięcia zakończone czytaniem dotykiem. Nie liczy się dotknięcie, które kończy się, bo następny palec dotyka ekranu, jak przy szybkim pisaniu. Wyłącza wtedy czytanie dotykiem i zaraz włącza ją ponownie. Ta naprawa działa niezależnie od opcji **Przywracaj działanie czytania dotykiem** i uprawnienia `DUMP`.

### Przywróć domyślne czasy reakcji {#touch-reset-delays}

Wybierz **Dotyk** > **Zresetuj wszystkie ustawienia opóźnienia**. Potwierdź w oknie **Zresetować ustawienia opóźnienia?**.

SandFly przywróci wartości domyślne tych opcji.

- Na ekranie **Dotyk** przywróci **Kliknij raz, aby uaktywnić** i **Opóźnienie fokusu**.
- Na ekranie **Wyświetlanie** przywróci **Wyłącz animacje**.
- Na ekranie **Pisanie** przywróci **Metoda pisania**, **Opóźnienie podczas naciskania i przytrzymywania w czasie pisania**, **Opóźnienie fokusu podczas pisania** oraz **Szybciej odczytuj przyciski klawiatury ekranowej**. Zobacz [ustawienia pisania](#typing).
- Na ekranie **Nawigacja** przywróci **Odczytuj elementy, zanim przewinięcie pokaże je na ekranie**.
- Przywróci też domyślną widoczność opcji sterowania czytaniem **Opóźnienie fokusu** i **Opóźnienie fokusu podczas pisania**.
