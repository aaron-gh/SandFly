## Klawiatury fizyczne {#keyboards}

Z SandFly możesz używać klawiatury Bluetooth, USB lub wbudowanej w telefon. Polecenia uruchamiasz skrótami. W zależności od wybranej mapy możesz też poruszać się strzałkami i pojedynczymi literami lub przekazywać klawisze używanej aplikacji. Ten rozdział opisuje ekran **Skróty klawiszowe** oraz ustawienia klawiatury fizycznej na ekranie **Pisanie**. Domyślne skróty poleceń znajdziesz w [](#appendix-keyboard-shortcuts).

Aby poznać skróty krok po kroku, skorzystaj z samouczka klawiatury. Zobacz [](#getting-started).

### Modyfikator SandFly {#keyboards-sandfly-key}

Większość skrótów składa się z modyfikatora SandFly i innych klawiszy. Na przykład modyfikator SandFly + strzałka w prawo przenosi do następnego elementu. Modyfikatorem SandFly może być jeden klawisz, np. Insert, albo dwa klawisze przytrzymywane razem, np. Ctrl + Alt. Wybierasz go osobno dla każdej mapy. W zależności od mapy masz do wyboru poniższe klawisze.

- **Meta** to klawisz Windows obok lewego Alt. Na klawiaturach Apple jest to Command.
- **Alt**.
- **Ctrl + Alt** przytrzymywane jednocześnie.
- **Ctrl + Meta** przytrzymywane jednocześnie.
- **Ctrl**.
- **Klawisz Insert**. Na większości klawiatur znajdziesz go w grupie sześciu klawiszy nad strzałkami.
- **Klawisz Insert na klawiaturze numerycznej** to zero przy wyłączonym Num Lock.
- **Sym**, **Prawy Alt**, **Prawy Shift** i **Fn** to klawisze dostępne w telefonach z klawiaturą. Zobacz [](#keyboards-phones).

Android nie traktuje Insert, Insert na klawiaturze numerycznej, Sym, prawego Alt, prawego Shift i Fn jako klawiszy modyfikujących. Gdy je przytrzymasz, obsługuje je SandFly, więc aplikacja ich nie otrzymuje.

Gdy modyfikatorem SandFly jest Meta, jedno naciśnięcie samego Meta otwiera listę wszystkich aplikacji tak jak w Androidzie. Dwa szybkie naciśnięcia modyfikatora SandFly przełączają tryb przeglądania w mapach, które mają taki skrót. Zobacz [](#keyboards-browse-mode).

O wyborze modyfikatora SandFly przeczytasz w [](#keyboards-choose-sandfly-key).

### Mapy klawiszy {#keyboards-keymaps}

Mapa klawiszy to zestaw skrótów. W SandFly są poniższe mapy.

- **Mapa klawiszy SandFly** jest domyślna. Modyfikatorem SandFly może być Meta, Insert lub Insert na klawiaturze numerycznej. Domyślnie jest to Meta.
- **Mapa klawiszy VoiceOver** korzysta z poleceń klawiaturowych VoiceOver na iPhonie, z modyfikatorem SandFly w roli klawisza VO. Możesz wybrać Ctrl + Alt, Insert lub Insert na klawiaturze numerycznej. Domyślnie jest to Ctrl + Alt. Meta pełni rolę Command. W trybie przeglądania pojedyncze klawisze nawigują jak w trybie szybkiej nawigacji VoiceOver.
- **Mapa klawiszy NVDA** odpowiada układowi laptopa NVDA, który nie wymaga klawiatury numerycznej. Modyfikator SandFly pełni rolę modyfikatora NVDA. Możesz wybrać Insert (domyślnie), Insert na klawiaturze numerycznej lub Meta.
- **Mapa klawiszy JAWS** korzysta ze skrótów układu stacjonarnego JAWS oraz klawiszy układu laptopa do kliknięć i kursorów. Modyfikator SandFly pełni rolę klawisza JAWS. Możesz wybrać Insert (domyślnie), Insert na klawiaturze numerycznej lub Meta.
- **Mapa klawiszy Orca** odpowiada układowi laptopa Orca. Modyfikator SandFly jest modyfikatorem Orca. Do wyboru są Insert (domyślnie), Insert na klawiaturze numerycznej, Meta i Alt.
- **Klawiatura telefonu**, **Klawiatura telefonu: pojedyncze klawisze** i **Klawiatura telefonu: jedna ręka** są przeznaczone dla urządzeń z wbudowaną klawiaturą bez Ctrl, Meta i strzałek. Zobacz [](#keyboards-phones).
- **Mapa klawiszy BlackBerry** zawiera klawisze podobne do klawiszy BlackBerry 10 Screen Reader i jest przeznaczona dla telefonów z klawiaturą. Tryb BlackBerry wybiera ją na telefonach z klawiaturą. Zobacz [](#keyboards-phones) i [](#profiles-blackberry-mode).
- Możesz też tworzyć własne mapy. Zobacz [](#keyboards-custom-keymaps).

W mapach NVDA, JAWS i Orca strzałki i Tab nawigują bez modyfikatora SandFly, tak jak na komputerze. Zobacz [](#keyboards-desktop). Sposób działania klawiszy każdej mapy ustawiasz w **Działanie mapy klawiszy**; ma je każda mapa. Zobacz [](#keyboards-keymap-behavior).

Na telefonie z klawiaturą domyślna jest **Klawiatura telefonu**. Przy pierwszym uruchomieniu na takim telefonie SandFly jednorazowo przełącza mapę SandFly na mapę telefonu z klawiaturą.

#### Wybierz mapę klawiszy {#keyboards-choose-keymap}

1. W ustawieniach SandFly otwórz **Skróty klawiszowe**.
2. Wybierz **Wybierz mapę klawiszy**.
3. Wybierz mapę.

SandFly odczytuje nazwę aktywnej mapy. Każda mapa przechowuje własne skróty, modyfikator SandFly, ustawienia **Działanie mapy klawiszy** i ustawienia nawigacji strzałkami. Zmiana mapy nie modyfikuje innych map.

#### Wybierz modyfikator SandFly {#keyboards-choose-sandfly-key}

1. W ustawieniach SandFly otwórz **Skróty klawiszowe**.
2. Wybierz **Wybierz modyfikator SandFly**.
3. Wybierz klawisz.

Opcja **Wybierz modyfikator SandFly** ustawia modyfikator dla aktywnej mapy. Dla wbudowanej mapy lista obejmuje tylko klawisze, przy których nadal działają wszystkie domyślne skróty mapy. We własnej mapie możesz wybrać dowolny z dostępnych modyfikatorów. Domyślne skróty zachowują pozostałe klawisze, a nowy modyfikator zastępuje poprzedni. Twoje zmiany skrótów są zapisywane osobno dla każdego modyfikatora SandFly w danej mapie.

#### Własne mapy klawiszy {#keyboards-custom-keymaps}

Możesz tworzyć własne mapy klawiszy. Nowa mapa jest kopią bieżącej mapy. Przejmuje jej skróty, modyfikator SandFly i ustawienia **Działanie mapy klawiszy**, np. nawigację strzałkami tak jak w mapie NVDA.

Aby utworzyć mapę:

1. Wybierz mapę do skopiowania. Zobacz [](#keyboards-choose-keymap).
2. Na ekranie **Skróty klawiszowe** wybierz **Nowa mapa klawiszy**.
3. Wpisz nazwę albo pozostaw pole puste, aby użyć sugerowanej nazwy, np. „Kopia mapy klawiszy NVDA”.
4. Wybierz **OK**.

Nowa mapa staje się aktywna. W mapie skopiowanej z mapy SandFly lub VoiceOver **Klawisze bez modyfikatora SandFly** ma wartość **Poza edytowanymi polami tekstowymi**: skróty bez modyfikatora SandFly działają wszędzie poza edytowanym polem tekstowym, do którego wtedy trafiają klawisze, a takie skróty z Ctrl lub Alt działają także w polach tekstowych. Samodzielnie naciśnięte modyfikatory trafiają do aplikacji, z wyjątkiem Ctrl; zobacz [](#keyboards-ctrl-in-apps).

Przy aktywnej własnej mapie na ekranie **Skróty klawiszowe** są dwie dodatkowe opcje.

- **Zmień nazwę mapy klawiszy** pozwala zmienić nazwę mapy.
- **Usuń mapę klawiszy** usuwa ją po potwierdzeniu. Po usunięciu aktywuje się mapa domyślna.

#### Eksportuj i importuj mapy klawiszy {#keyboards-keymap-files}

- **Eksportuj do pliku** zapisuje aktywną mapę wraz z jej skrótami i modyfikatorem SandFly we wskazanym pliku.
- **Importuj z pliku** dodaje mapę z pliku.
- **Opublikuj w katalogu SandFly** publikuje aktywną mapę razem z makrami, które uruchamiają jej skróty.
- **Katalog SandFly** zawiera mapy opublikowane przez użytkowników SandFly.

Opcje są niedostępne na zegarkach. O publikowaniu i instalowaniu przeczytasz w [](#profiles-item-directory). Format pliku opisuje [](#api-item-files).

#### Zresetuj mapę klawiszy {#keyboards-reset-keymap}

**Zresetuj mapę klawiszy** przywraca domyślne skróty aktywnej mapy, domyślne polecenia strzałek i wartość **Domyślnie** we wszystkich ustawieniach **Działanie mapy klawiszy**. Najpierw pojawia się okno potwierdzenia. Resetu nie można cofnąć.

### Ekran Skróty klawiszowe {#keyboards-settings}

Na ekranie **Skróty klawiszowe** znajdziesz poniższe opcje.

- **Szukaj**: pole, które zostaje u góry podczas przewijania listy. W trakcie pisania pokazuje zamiast listy ekranu polecenia i strzałki, które mają każde wpisane słowo w nazwie lub klawiszach, a SandFly podaje liczbę wyników. Wybranie wyniku otwiera jego skrót. Wyczyść pole, aby znów zobaczyć listę ekranu. Zobacz [](#getting-started-search).
- **Mapa klawiszy** zawiera **Wybierz mapę klawiszy**, **Wybierz modyfikator SandFly**, **Zresetuj mapę klawiszy**, **Wyświetl systemowe skróty klawiszowe**, **Nowa mapa klawiszy**, **Eksportuj do pliku**, **Opublikuj w katalogu SandFly**, **Katalog SandFly** i **Importuj z pliku**. Własne mapy mają też **Zmień nazwę mapy klawiszy** i **Usuń mapę klawiszy**. Opcja **Wyświetl systemowe skróty klawiszowe** otwiera listę skrótów Androida i bieżącej aplikacji.
- **Skróty klawiszowe w aplikacjach** pozwalają przypisać inne polecenia do skrótów w poszczególnych aplikacjach. Zobacz [](#keyboards-app-shortcuts).
- **Klawisz Ctrl w aplikacjach** zawiera aplikacje, które otrzymują Ctrl. Zobacz [](#keyboards-ctrl-in-apps).
- **Przekazywanie naciśnięć klawiszy do aplikacji** zawiera aplikacje, które proszą o klawisze. Zobacz [](#keyboards-apps-take-keys).
- **Ćwiczenie klawiatury** włącza ćwiczenie klawiatury. Zobacz [](#keyboards-practice).
- **Działanie mapy klawiszy** określa działanie klawiszy aktywnej mapy i zawiera **Ustawienia domyślne wszystkich map klawiszy**. Zobacz [](#keyboards-keymap-behavior).
- **Nawigacja strzałkami** zawiera przełącznik i polecenie każdej strzałki. Zobacz [](#keyboards-arrow-keys).
- **Szybkie wyszukiwanie** zawiera **Klawisz szybkiego wyszukiwania** i **Zawijanie**. Zobacz [](#keyboards-fast-search).
- Polecenia są podzielone na rozwijane grupy. Przy każdym jest skrót. Jeśli skrót działa tylko w trybie przeglądania, nazwa zawiera informację „w trybie przeglądania”, np. „Nawiguj do następnego nagłówka w trybie przeglądania”.

Zmiana skrótów i reset mapy są dostępne, gdy SandFly jest włączony.

Możesz też sprawdzić lub zmienić skrót na ekranie danego polecenia w menu **Polecenia**. Zobacz [](#commands).

### Działanie mapy klawiszy {#keyboards-keymap-behavior}

Każda mapa, wbudowana lub utworzona przez Ciebie, ma te same ustawienia w **Skróty klawiszowe** > **Działanie mapy klawiszy**. Dotyczą one aktywnej mapy:

- **Rozpoczynaj edycję pól tekstowych**: kiedy pole tekstowe, do którego przechodzisz klawiaturą, przyjmuje wpisywany tekst i strzałki. Zobacz [](#keyboards-text-field-editing).
- **Klawisze bez modyfikatora SandFly**: gdzie działają skróty naciskane bez modyfikatora SandFly.
  - **Tylko w trybie przeglądania**: jak w mapach SandFly i VoiceOver.
  - **Poza edytowanymi polami tekstowymi**: wszędzie poza edytowanym polem tekstowym. Skróty z Ctrl lub Alt działają także w polach tekstowych. Jak w mapach skopiowanych z map SandFly i VoiceOver.
  - **Nawigacja jak na komputerze**: jak w mapach NVDA, JAWS i Orca. Zobacz [](#keyboards-desktop).
  - **Jak w telefonie z klawiaturą**: jak w mapach telefonu z klawiaturą i mapie BlackBerry. Zobacz [](#keyboards-phones).
- **Skróty z dwóch kolejnych klawiszy**: czy modyfikator SandFly + R lub + O rozpoczyna skrót z dwóch klawiszy. Zobacz [](#keyboards-sequences). Włączone w mapach SandFly i VoiceOver. Gdy włączysz je w mapie, w której modyfikator SandFly + R lub + O ma skrót, SandFly podaje polecenia, które stracą te klawisze, i prosi o potwierdzenie.
- **Dwukrotne naciśnięcie i przytrzymanie klawiszy**: czy skrótem mogą być klawisze naciśnięte dwa razy, przytrzymane klawisze i same modyfikatory. Zobacz [](#keyboards-presses). Włączone w mapach telefonu z klawiaturą i mapie BlackBerry.
- **Ustawienia domyślne wszystkich map klawiszy**: te same ustawienia, które przejmuje każda mapa, w której ustawienie ma wartość **Domyślnie**.

Każde ustawienie mapy ma wartość **Domyślnie**, dopóki nie wybierzesz innej. **Domyślnie** przejmuje wartość wybraną w **Ustawienia domyślne wszystkich map klawiszy**. Gdy jest tam **Ustawienia domyślne poszczególnych map**, każda mapa zachowuje swoją niezmienioną wartość, podaną po **Domyślnie**, np. „Domyślnie (Po przejściu do pola)”. Na przykład aby we wszystkich mapach edycja pól tekstowych zaczynała się po aktywowaniu, ustaw **Ustawienia domyślne wszystkich map klawiszy** > **Rozpoczynaj edycję pól tekstowych** na **Po aktywowaniu pola**. Mapa, w której wybrano własną wartość, ją zachowuje.

W każdej mapie skrótem mogą być dowolne klawisze, z modyfikatorem SandFly lub bez niego. **Klawisze bez modyfikatora SandFly** określa, gdzie działają skróty bez modyfikatora SandFly.

#### Rozpoczynaj edycję pól tekstowych {#keyboards-text-field-editing}

**Rozpoczynaj edycję pól tekstowych** ma te wartości:

- **Po przejściu do pola**: przeniesienie fokusu SandFly klawiaturą do pola tekstowego daje mu fokus wprowadzania, więc możesz od razu pisać, a strzałki trafiają do pola. Na stronach internetowych tryb przeglądania się wyłącza, gdy **Nawigacja** > **Inteligentny tryb przeglądania** jest włączony. To ustawienie domyślne map SandFly, VoiceOver, NVDA, JAWS i Orca. Gdy nawigacja strzałkami jest włączona, działa jak **Po aktywowaniu pola**.
- **Po przejściu tabulatorem lub aktywowaniu pola**: strzałki, litery trybu przeglądania, np. E dla następnego pola edycji, i inne przejścia odczytują pole tekstowe bez dawania mu fokusu wprowadzania i przechodzą dalej. Tab i Shift + Tab, jeśli są skrótami, dają fokus wprowadzania polu, do którego przechodzą, i zaczyna się edycja, jak w NVDA. To ustawienie domyślne mapy, w której sama strzałka w prawo lub w lewo, bez modyfikatora SandFly, przechodzi do następnego lub poprzedniego elementu.
- **Po aktywowaniu pola**: przejścia, także Tab i Shift + Tab, odczytują pole tekstowe i przechodzą dalej. To ustawienie domyślne map telefonu z klawiaturą i mapy BlackBerry.

Przy **Po przejściu tabulatorem lub aktywowaniu pola** i **Po aktywowaniu pola**:

- Pole tekstowe, do którego przeszedł fokus SandFly, jest odczytywane, a strzałki i litery przechodzą dalej, także gdy aplikacja dała mu już fokus wprowadzania.
- Enter lub **Aktywuj** na tym polu rozpoczyna jego edycję i wyłącza tryb przeglądania. Edycję rozpoczyna też wpisywanie w polu.
- Na stronach internetowych Escape w edytowanym polu kończy edycję: tryb przeglądania się włącza, fokus SandFly zostaje na polu, a klawisze przechodzą od niego. Gdy pole pokazuje listę, np. podpowiedzi, Escape trafia do strony, która zamyka listę; następny Escape kończy edycję.

Gdy Tab i Shift + Tab są skrótami, jak w **Nawigacja jak na komputerze**, zaczynają od fokusu SandFly, gdy fokus wprowadzania jest gdzie indziej. Na stronach internetowych, gdy fokus SandFly i fokus wprowadzania są na tym samym elemencie, Tab i Shift + Tab trafiają do strony, która przenosi fokus wprowadzania we własnej kolejności tabulacji. Po ostatnim elemencie strony Tab przechodzi do elementów sterujących przeglądarki, a potem na górę strony. Opuszczenie pola tekstowego klawiszem Tab ponownie włącza tryb przeglądania na następnym elemencie strony, gdy **Inteligentny tryb przeglądania** jest włączony. Gdy Tab nie jest skrótem, trafia do aplikacji, która przenosi fokus wprowadzania, a pole, do którego przechodzi, jest edytowane.

Elementy sterujące, w których klawisze poruszają się wewnątrz, np. suwak, a na stronach internetowych grupa przycisków opcji, lista kart, pole listy, menu, drzewo, siatka, pole kombi lub pokrętło, otrzymują strzałki, Home, End, Page Up i Page Down podczas interakcji: po aktywowaniu ich klawiszem Enter, spacją lub **Aktywuj** albo po przejściu do nich klawiszem Tab, gdy Tab rozpoczyna edycję pól tekstowych. Przeniesienie fokusu SandFly kończy interakcję. Na stronach internetowych kończy ją też Escape i włącza tryb przeglądania, chyba że element jest rozwinięty, jak otwarte pole kombi; wtedy Escape trafia do strony.

### Zmień skrót klawiszowy {#keyboards-change-shortcut}

1. W ustawieniach SandFly otwórz **Skróty klawiszowe**.
2. Rozwiń grupę polecenia albo użyj **Szukaj** i wpisz jego nazwę.
3. Wybierz polecenie.
4. Naciśnij nowe klawisze.
5. Naciśnij Enter lub wybierz **Zapisz**.

W oknie skrótu możesz użyć poniższych klawiszy.

- Backspace usuwa skrót. Po jego naciśnięciu polecenie zostaje bez przypisania. To samo robi przycisk **Wyczyść**.
- Ctrl + Backspace przywraca domyślny skrót w mapach, w których **Skróty z dwóch kolejnych klawiszy** jest włączone.
- Escape lub **Anuluj** zamyka okno bez zmiany.
- **Uwzględniaj Enter, Backspace i Esc w skrócie**, wyłączone przy każdym otwarciu okna: gdy jest włączone, te klawisze są zapisywane jako część skrótu, same lub z innymi klawiszami, np. sam Enter we własnej mapie albo Ctrl + Backspace. Zamiast nich wybierz **Zapisz**, **Wyczyść** lub **Anuluj** albo naciśnij Wstecz, aby zamknąć okno.

Gdy klawisze są już przypisane, SandFly pokazuje „Obecnie przypisane jest działanie” i nazwę polecenia, które ich używa. Przy zapisie otworzy się okno **Klucz jest już używany**. Wybierz **OK**, jeśli chcesz przypisać te klawisze do edytowanego polecenia.

Skrótem polecenia **Włącz lub wyłącz tryb przeglądania** mogą być dwa naciśnięcia modyfikatora SandFly w ciągu pół sekundy. Ta możliwość nie działa z kombinacjami Ctrl + Alt i Ctrl + Meta.

#### Skróty naciskane w dwóch etapach {#keyboards-sequences}

W mapach, w których **Działanie mapy klawiszy** > **Skróty z dwóch kolejnych klawiszy** jest włączone, domyślnie w mapach SandFly i VoiceOver, skrótem może być modyfikator SandFly + R lub modyfikator SandFly + O, a następnie trzeci klawisz. Przykład to modyfikator SandFly + O, a potem H. Naciśnij trzeci klawisz w ciągu trzech sekund, z modyfikatorem SandFly lub bez niego. Trzecim klawiszem nie może być Escape, Backspace, Enter ani modyfikator.

Aby zapisać taki skrót, naciśnij modyfikator SandFly + R lub modyfikator SandFly + O, a następnie trzeci klawisz.

#### Skróty działające tylko podczas edycji {#keyboards-while-editing}

Wybierz **Tylko podczas edycji** w oknie skrótu, aby działał wyłącznie podczas edycji pola tekstowego. Skrót naciskasz bez modyfikatora SandFly. Jego klawisze przejmuje SandFly, więc nie trafiają do pola. Poza polem działają jak bez skrótu. Przy nazwie skrótu jest dopisek o edycji, np. „Alt + spacja podczas edycji”.

#### Skróty działające tylko w trybie przeglądania {#keyboards-in-browse-mode}

W mapach, w których **Działanie mapy klawiszy** > **Klawisze bez modyfikatora SandFly** ma inną wartość niż **Tylko w trybie przeglądania**, wybierz **Tylko w trybie przeglądania** w oknie skrótu, aby skrót działał wyłącznie w trybie przeglądania. Taki skrót to klawisz naciśnięty bez modyfikatora SandFly, raz lub przytrzymany. W trybie przeglądania ma pierwszeństwo przed skrótem z tymi samymi klawiszami bez opcji **Tylko w trybie przeglądania**. Ten drugi skrót uruchamiasz wtedy modyfikatorem SandFly z tymi klawiszami. Poza trybem przeglądania klawisze działają jak bez skrótu. Przy nazwie skrótu jest dopisek o trybie przeglądania, np. „B w trybie przeglądania” lub „B przytrzymane w trybie przeglądania”.

#### Dwukrotne naciśnięcie i przytrzymanie klawiszy {#keyboards-presses}

W mapach, w których **Działanie mapy klawiszy** > **Dwukrotne naciśnięcie i przytrzymanie klawiszy** jest włączone, domyślnie w mapach telefonu z klawiaturą i mapie BlackBerry, skrótem może być też:

- Naciśnięcie samego modyfikatora, np. samego Sym lub kombinacji Shift + Sym. Jeśli nie ma przypisania, naciśnięcie trafia do aplikacji.
- Dwa szybkie naciśnięcia klawisza lub modyfikatorów, np. dwukrotne naciśnięcie Alt. Pierwsze trafia do aplikacji. Drugie uruchamia skrót.
- Przytrzymanie samych modyfikatorów przez pół sekundy, np. Alt + Shift.
- Przytrzymanie innego klawisza, np. K. Podczas pisania przytrzymane klawisze nadal wpisują tekst.

Zapisując skrót, naciśnij klawisze w ten sam sposób w jego oknie. W tych mapach okno nie zapisuje skrótów z dwóch kolejnych klawiszy, a jedno naciśnięcie Enter zapisuje skrót po chwili. Dwa naciśnięcia zapisują dwukrotne naciśnięcie Enter jako skrót. Backspace usuwa przypisanie. Gdy **Uwzględniaj Enter, Backspace i Esc w skrócie** jest włączone, Enter i Backspace są zapisywane jak inne klawisze.

### Skróty klawiszowe w aplikacjach {#keyboards-app-shortcuts}

W menu **Skróty klawiszowe** > **Skróty klawiszowe w aplikacjach** przypiszesz skróty dla wybranej aplikacji. Mają pierwszeństwo przed skrótami mapy, gdy ta aplikacja jest na ekranie. Ustawienie **Nieprzypisany** oddaje klawisze aplikacji.

1. Na ekranie **Skróty klawiszowe** wybierz **Skróty klawiszowe w aplikacjach**.
2. Wybierz **Dodaj aplikację**, a potem aplikację.
3. W sekcji **Skróty klawiszowe** wybierz **Dodaj skrót klawiszowy**. Naciśnij klawisze i wybierz **Zapisz**.
4. Wybierz grupę i polecenie lub **Nieprzypisany**.

**Dodaj skrót klawiszowy** jest dostępne tylko przy włączonym SandFly. Wybierz skrót, aby użyć **Wybierz polecenie** lub **Usuń**. **Usuń aplikację** usuwa zarówno gesty, jak i skróty tej aplikacji, po potwierdzeniu, gdy jest ich więcej niż jeden.

Na tym samym ekranie znajdziesz gesty dla aplikacji. Więcej o nich w [](#gestures).

**Opublikuj w katalogu SandFly** na ekranie aplikacji publikuje jej gesty i skróty klawiszowe razem z makrami, które uruchamiają, a **Katalog SandFly** zawiera gesty i skróty opublikowane przez użytkowników SandFly. Zobacz [](#profiles-item-directory).

### Znajdź skrót klawiszowy {#keyboards-shortcut-list}

Polecenie **Pokaż listę skrótów klawiszowych** otwiera przeszukiwalną listę poleceń z ich skrótami. Domyślnie uruchomisz je przez modyfikator SandFly + Shift + / w mapach SandFly, VoiceOver, NVDA, JAWS i Orca, przez modyfikator SandFly + Q w mapie telefonu z klawiaturą i mapie BlackBerry lub przez Q w mapach pojedynczych klawiszy i jednej ręki telefonu.

Opcja **Skróty klawiszowe** > **Szukaj** pozwala znaleźć polecenie według nazwy lub jego klawiszy. Domyślne skróty każdej mapy znajdziesz w [](#appendix-keyboard-shortcuts).

### Otwórz aplikację, wpisując jej nazwę {#keyboards-app-search}

Polecenie **Wpisz nazwę aplikacji na klawiaturze, aby ją otworzyć** z grupy **Czynności systemowe** na ekranie **Polecenia** otwiera wyszukiwanie aplikacji u góry ekranu. Nie ma domyślnego skrótu. Aby go przypisać, zobacz [](#keyboards-change-shortcut).

Wpisz początek nazwy aplikacji. SandFly odczytuje każdą literę i pierwszą aplikację, której nazwa lub słowo nazwy zaczyna się od tych liter, np. „Kalendarz, 1 z 3”. Wielkość liter, spacje i znaki diakrytyczne nie mają znaczenia. Litera, do której nie pasuje żadna aplikacja, jest pomijana, a SandFly odczytuje „Brak aplikacji”.

- Naciśnij strzałkę w dół lub w górę, aby przejść do następnej lub poprzedniej aplikacji.
- Naciśnij Backspace, aby usunąć ostatnią literę.
- Naciśnij Enter, aby otworzyć aplikację.
- Naciśnij Escape, aby zamknąć wyszukiwanie aplikacji. SandFly odczytuje „Zamknięto wyszukiwanie aplikacji”.

Gdy wyszukiwanie aplikacji jest otwarte, klawisze nie trafiają do aplikacji na ekranie. Klawisze naciśnięte z modyfikatorem SandFly, Ctrl, Meta lub lewym Alt uruchamiają swoje skróty. Wyszukiwanie aplikacji zamyka się po dotknięciu ekranu, po otwarciu innej aplikacji i po wyłączeniu ekranu.

O wyszukiwaniu aplikacji na monitorze brajlowskim przeczytasz w [](#braille-commands-apps).

Wpisywanie polecenia głosowego na klawiaturze opisuje [](#voice-commands-typed).

### Ćwiczenie klawiatury {#keyboards-practice}

Gdy ćwiczenie klawiatury jest włączone, SandFly odczytuje każdy naciśnięty klawisz i polecenie, które ten klawisz uruchamia, ale niczego nie wykonuje. Klawisze nie trafiają do aplikacji. W ten sposób poznasz klawisze klawiatury i skróty używanej mapy.

Klawisze są nazywane w języku SandFly, np. spacja, Szukaj i kropka. Tak samo nazywa je lista skrótów klawiszowych. Litery, cyfry i klawisze funkcyjne są nazywane tak jak na klawiaturze. Klawisz bez nazwy w SandFly jest odczytywany pod nazwą z Androida, po angielsku.

- Klawisze są odczytywane pod nazwami z listy skrótów klawiszowych, a po nich polecenie, np. „Prawy Shift + W, Wypowiadaj tytuł okna”. Klawisze bez polecenia są odczytywane same.
- Modyfikator jest odczytywany po naciśnięciu razem z poleceniem przypisanym do samych modyfikatorów. Gdy naciśniesz sam modyfikator SandFly, ćwiczenie odczytuje także jego rolę, np. „Prawy Shift, modyfikator SandFly, Następny element”.
- Klawisze naciśnięte dwa razy, przytrzymane klawisze i drugi klawisz skrótu naciskanego w dwóch etapach są odczytywane z poleceniem, np. „Alt dwukrotnie” lub „Alt + Shift przytrzymane”.
- Gdy nawigacja strzałkami jest włączona, strzałki są odczytywane z poleceniami nawigacji strzałkami.
- Przytrzymany klawisz jest odczytywany raz.

Aby włączyć ćwiczenie klawiatury, wybierz **Skróty klawiszowe** > **Ćwiczenie klawiatury** lub **Pomoc i opinie** > **Ćwiczenie klawiatury** albo naciśnij skrót polecenia **Włącz lub wyłącz ćwiczenie klawiatury**: modyfikator SandFly + K w mapie VoiceOver, modyfikator SandFly + 1 w mapach NVDA i JAWS, modyfikator SandFly + H w mapie Orca modyfikator SandFly + Shift + K w mapach telefonu z klawiaturą, pojedynczych klawiszy telefonu i BlackBerry oraz przytrzymanie K w mapie jednej ręki telefonu. Mapa SandFly nie ma domyślnego skrótu. Usłyszysz „Ćwiczenie klawiatury włączone”.

Aby wyłączyć ćwiczenie, naciśnij ponownie skrót, Wstecz lub Escape. Usłyszysz „Ćwiczenie klawiatury wyłączone”. Ćwiczenie wyłącza się też po ponownym uruchomieniu lub zawieszeniu SandFly.

Polecenie **Włącz lub wyłącz ćwiczenie klawiatury** jest w grupie **SandFly**, więc możesz je też przypisać do gestu lub dodać do menu SandFly. Klawisze głośności naciśnięte bez modyfikatora SandFly zmieniają głośność jak zwykle. Lekcja **Ćwiczenie klawiatury** w samouczku klawiatury działa inaczej: odczytuje tylko skróty klawiszowe na ekranie samouczka. Aby ją otworzyć, wybierz **Spis treści** w samouczku klawiatury lub uruchom **Opanuj skróty klawiszowe**, w mapie SandFly modyfikator SandFly + 0.

### Tryb przeglądania {#keyboards-browse-mode}

W trybie przeglądania pojedyncze klawisze same przesuwają fokus SandFly, tak jak w czytnikach ekranu na komputerze. W mapie SandFly klawisz H przechodzi do następnego nagłówka, K do linku, B do przycisku, D do punktu orientacyjnego, a F do kontrolki. Naciśnij ten sam klawisz razem z Shift, aby przejść wstecz. Strzałki poruszają się po wierszach i znakach, a Ctrl ze strzałką w lewo lub w prawo przechodzi po słowach. Tryb działa na stronach internetowych i w aplikacjach.

Domyślne skróty polecenia **Włącz lub wyłącz tryb przeglądania** zależą od mapy.

| Mapa klawiszy | Skrót |
| --- | --- |
| **Mapa klawiszy SandFly** | Dwa naciśnięcia modyfikatora SandFly |
| **Mapa klawiszy VoiceOver** | Modyfikator SandFly + Q |
| **Mapa klawiszy NVDA** | Modyfikator SandFly + spacja |
| **Mapa klawiszy JAWS** | Modyfikator SandFly + Z |
| **Mapa klawiszy Orca** | Modyfikator SandFly + A |
| **Klawiatura telefonu: pojedyncze klawisze** | Dwa naciśnięcia modyfikatora SandFly; modyfikator SandFly + Q, gdy modyfikatorem SandFly jest Alt |
| **Klawiatura telefonu: jedna ręka** | Przytrzymanie modyfikatora SandFly |

SandFly odczyta „Tryb przeglądania włączony” albo „Tryb przeglądania wyłączony”. Aby zamiast tego odtwarzać dźwięk, w opcji **Szczegółowość** > **Informuj o włączeniu lub wyłączeniu trybu przeglądania** wybierz **Odtwórz dźwięk** albo **Odtwórz dźwięk i odczytuj**, aby mieć jedno i drugie.

W mapach telefonu z klawiaturą polecenia wymagające trybu przeglądania w pozostałych mapach działają także bez niego. W mapie pojedynczych klawiszy telefonu tryb przeglądania zmienia działanie liter: B, C, D, I, K, L, R, T, U, V, X i cyfry od 1 do 6 przenoszą tak jak w trybie przeglądania mapy SandFly, a H, F, E i G przechodzą do nagłówka, kontrolki, pola edycji i grafiki w trybie przeglądania i poza nim. Modyfikator SandFly z jedną z tych liter uruchamia skrót spoza trybu przeglądania, np. modyfikator SandFly + B przenosi na dół ekranu, a modyfikator SandFly + K przechodzi według opcji sterowania czytaniem. K i Shift + K w trybie przeglądania to na ekranie **Skróty klawiszowe** polecenia **Przejdź do następnego linku — drugi skrót** i **Przejdź do poprzedniego linku — drugi skrót**. Mapa jednej ręki telefonu ma te same litery, ale zamiast Shift z literą przejście wstecz to przytrzymanie litery, np. przytrzymanie B przechodzi do poprzedniego przycisku; aby uruchomić skrót litery poza trybem przeglądania, wyłącz tryb przeglądania. Zobacz [](#keyboards-phones).

Na ekranie **Nawigacja** są dwie opcje dotyczące tego trybu.

- **Nawigacja** > **Inteligentny tryb przeglądania** wyłącza tryb, gdy fokus przechodzi do pola tekstowego na stronie, dzięki czemu możesz pisać. Włącza go ponownie po przejściu do elementu poza polem tekstowym. Domyślnie opcja jest włączona. Gdy **Rozpoczynaj edycję pól tekstowych** ma wartość **Po przejściu tabulatorem lub aktywowaniu pola** lub **Po aktywowaniu pola**, przejście do pola tekstowego nie daje mu fokusu wprowadzania, więc tryb przeglądania pozostaje włączony, dopóki nie aktywujesz pola lub, przy **Po przejściu tabulatorem lub aktywowaniu pola**, nie przejdziesz do niego klawiszem Tab. Zobacz [](#keyboards-text-field-editing).
- **Nawigacja** > **Zapamiętaj tryb przeglądania w każdej aplikacji** przywraca ostatnią ręczną zmianę trybu w danej aplikacji. Jeśli jeszcze nie przełączano go w aplikacji, jest wyłączony, chyba że opcja **Inteligentny tryb przeglądania** włączy go na stronie. Domyślnie zapamiętywanie jest wyłączone.

O nawigacji po elementach stron przeczytasz w [](#web).

#### Szybkie wyszukiwanie {#keyboards-fast-search}

W trybie przeglądania klawisz szybkiego wyszukiwania z literą lub cyfrą przenosi fokus SandFly do następnego elementu, który zaczyna się od tej litery lub cyfry. Shift z oboma klawiszami przenosi do poprzedniego. Wielkość liter i znaki diakrytyczne nie mają znaczenia: E znajduje „Email” i „Écran”.

Klawisz wybierasz w **Skróty klawiszowe** > **Szybkie wyszukiwanie** > **Klawisz szybkiego wyszukiwania**. Domyślnie jest ustawione **Wyłączone**. Na liście są Alt, Ctrl i Meta, każdy lewy lub prawy, a także Sym i Fn, z wyjątkiem klawiszy wchodzących w skład modyfikatora SandFly danej mapy. Jeśli zmienisz modyfikator SandFly na taki, który obejmuje klawisz szybkiego wyszukiwania, szybkie wyszukiwanie w tej mapie zostanie wyłączone.

Szybkie wyszukiwanie nie działa w polu tekstowym, w którym piszesz. Gdy klawisz szybkiego wyszukiwania jest przytrzymany, jego litery i cyfry nie uruchamiają innych skrótów.

**Skróty klawiszowe** > **Szybkie wyszukiwanie** > **Zawijanie**: gdy żaden element za fokusem SandFly nie zaczyna się od danej litery, wyszukiwanie jest kontynuowane od góry ekranu, a przy przechodzeniu wstecz od dołu. Domyślnie opcja jest włączona. Gdy nie ma pasującego elementu, SandFly odczytuje „Nie znaleziono”.

### Nawigacja strzałkami {#keyboards-arrow-keys}

Gdy nawigacja strzałkami jest włączona, strzałki uruchamiają polecenia bez modyfikatora SandFly. Naciśnij jedną, dwie jednocześnie albo połącz strzałkę z Ctrl lub Alt. Domyślne polecenia odpowiadają obsłudze strzałkami w VoiceOver na iPhonie.

| Klawisze | Polecenie |
| --- | --- |
| Strzałka w prawo lub w lewo | Następny lub poprzedni element |
| Strzałka w dół lub w górę | Zmień wartość sterowania czytaniem w dół lub w górę |
| Strzałki w lewo i w prawo razem | **Włącz lub wyłącz nawigację strzałkami** |
| Strzałki w górę i w dół razem | Aktywuj element |
| Strzałka w górę razem ze strzałką w prawo lub w lewo | Wybierz następny lub poprzedni element sterowania czytaniem |
| Ctrl + strzałka w górę lub w dół | Pierwszy lub ostatni element ekranu |
| Alt + strzałka w górę lub w dół | Przewiń wstecz lub do przodu |
| Alt + strzałka w lewo lub w prawo | Przewiń w prawo lub w lewo |

Strzałka w dół ze strzałką w prawo lub w lewo oraz Ctrl ze strzałką w lewo lub w prawo domyślnie nie mają przypisań.

Aby włączyć lub wyłączyć nawigację strzałkami, naciśnij jednocześnie strzałki w lewo i w prawo. Możesz też użyć **Skróty klawiszowe** > **Nawigacja strzałkami** > **Nawigacja strzałkami**. Polecenie **Włącz lub wyłącz nawigację strzałkami** można także przypisać do gestu. Nawigacja strzałkami jest domyślnie wyłączona. Wyjątkiem są mapy, w których **Działanie mapy klawiszy** > **Klawisze bez modyfikatora SandFly** ma wartość **Jak w telefonie z klawiaturą**, np. mapy telefonu z klawiaturą. Działa w nich dla strzałek wysyłanych przez gładzik, np. w Zinwa Q25.

Aby zmienić polecenie klawisza strzałki, wykonaj trzy kroki.

1. Otwórz **Skróty klawiszowe** > **Nawigacja strzałkami**.
2. Wybierz strzałkę lub kombinację, np. strzałkę w górę ze strzałką w dół.
3. Wybierz polecenie z listy. Jest taka sama jak przy przypisywaniu gestu.

Jeśli klawisz wchodzi w skład kombinacji dwóch strzałek, jego polecenie uruchamia się po zwolnieniu. Naciśnięcie drugiej strzałki wcześniej uruchamia polecenie kombinacji. Podczas edycji pola tekstowego pojedyncze strzałki przesuwają kursor. Jednoczesne naciśnięcia nadal wykonują polecenia. Aby wyłączyć nawigację strzałkami, przytrzymaj wtedy strzałki w lewo i w prawo przez 0,4 sekundy.

Gdy nawigacja strzałkami jest włączona, przejście do pola tekstowego odczytuje je bez dawania mu fokusu wprowadzania, a strzałki przechodzą dalej, także gdy aplikacja dała już polu fokus wprowadzania, niezależnie od ustawienia **Rozpoczynaj edycję pól tekstowych**. Edycja pola zaczyna się po jego aktywowaniu, np. strzałkami w górę i w dół razem lub klawiszem Enter, albo po wpisaniu w nim tekstu. Nowy ekran, który otwiera się z fokusem SandFly na polu tekstowym z fokusem wprowadzania, zaczyna się od edycji tego pola. W mapach telefonu z klawiaturą na nowym ekranie, na którym fokus SandFly ma inny element, litery wpisują tekst w polu z fokusem wprowadzania, a strzałki trafiają do niego po wpisaniu tekstu. Podczas interakcji z elementem sterującym, np. suwakiem, pojedyncze strzałki trafiają do niego. Zobacz [](#keyboards-text-field-editing).

Każda mapa ma osobne polecenia strzałek i własny przełącznik. W mapach, w których strzałki przenoszą fokus SandFly, np. w mapie NVDA, nawigacja strzałkami jest domyślnie wyłączona; gdy jest włączona, strzałki uruchamiają jej polecenia.

### Nawigacja jak na komputerze {#keyboards-desktop}

W mapach NVDA, JAWS i Orca, w mapach z nich skopiowanych oraz w mapach, w których **Działanie mapy klawiszy** > **Klawisze bez modyfikatora SandFly** ma wartość **Nawigacja jak na komputerze**, klawisze działają następująco.

- Strzałki w dół i w górę przenoszą do następnego i poprzedniego elementu. Strzałki w lewo i w prawo przechodzą po znakach, a z Ctrl po słowach. Ctrl + Home i Ctrl + End przechodzą do pierwszego i ostatniego elementu. To domyślne skróty map NVDA, JAWS i Orca.
- Tab i Shift + Tab przechodzą do następnego lub poprzedniego elementu, który może otrzymać fokus wprowadzania. Na stronach internetowych zaczynają od fokusu SandFly, gdy różni się od fokusu wprowadzania. Gdy oba są na tym samym elemencie strony, strona obsługuje Tab i Shift + Tab we własnej kolejności tabulacji. Przy **Rozpoczynaj edycję pól tekstowych** ustawionym na **Po aktywowaniu pola** możesz przejść za pole tekstowe i nacisnąć Enter, aby je edytować. Zobacz [](#keyboards-text-field-editing).
- Enter klika element, na którym jest fokus SandFly, chyba że element ma również fokus wprowadzania.
- Escape działa jak **Wstecz**.
- Podczas edycji pola tekstowego te klawisze trafiają do pola.

W trybie przeglądania pojedyncze litery przechodzą według rodzaju elementu, tak jak skróty jednoliterowe w NVDA, klawisze szybkiej nawigacji w JAWS i nawigacja strukturalna w Orca.

Ctrl + strzałka w dół i Ctrl + strzałka w górę przechodzą do następnego i poprzedniego akapitu. W mapie NVDA robią to też P i Shift + P w trybie przeglądania. Na ekranie **Skróty klawiszowe** są to **Przejdź do następnego akapitu — drugi skrót** i **Przejdź do poprzedniego akapitu — drugi skrót**; możesz je tam zmienić lub przypisać w innych mapach.

#### Nawigacja obiektowa {#keyboards-object-navigation}

Polecenia z grupy **Nawigacja obiektowa** przenoszą fokus w strukturze elementów udostępnionej przez aplikację. Obejmują kontenery, które SandFly zwykle pomija.

- **Przejdź do obiektu nadrzędnego**.
- **Przejdź do pierwszego obiektu podrzędnego**.
- **Przejdź do następnego obiektu**.
- **Przejdź do poprzedniego obiektu**.

Kontener bez etykiety SandFly odczytuje jako grupę i podaje liczbę jej elementów.

#### Kursor przeglądu {#keyboards-review-cursor}

Kursor przeglądu odczytuje tekst na ekranie po wierszach, słowach i znakach w kolejności wyświetlania, od góry do dołu i od lewej do prawej. Fokus SandFly pozostaje na miejscu. Elementy obok siebie są czytane jako jeden wiersz. W grupie **Przegląd ekranu** znajdziesz poniższe polecenia.

- **Przegląd: poprzedni wiersz**, **Przegląd: bieżący wiersz** i **Przegląd: następny wiersz**.
- **Przegląd: poprzednie słowo**, **Przegląd: bieżące słowo** i **Przegląd: następne słowo**.
- **Przegląd: poprzedni znak**, **Przegląd: bieżący znak** i **Przegląd: następny znak**.
- **Przegląd: pierwszy wiersz**, **Przegląd: ostatni wiersz**, **Przegląd: początek wiersza** i **Przegląd: koniec wiersza**.
- **Wykonaj kliknięcie w miejscu kursora przeglądu** oraz **Wykonaj długie kliknięcie w miejscu kursora przeglądu** klikają element pod kursorem lub stukają w ekran w jego miejscu.
- **Przenieś kursor przeglądu do fokusu SandFly** i **Przenieś fokus SandFly do kursora przeglądu** synchronizują pozycję w wybranym kierunku.
- **Włącz kursor przeglądu** i **Wyłącz kursor przeglądu** przełączają kursor.
- **Rozpoznaj tekst na ekranie** rozpoznaje tekst na zrzucie ekranu i pokazuje go w przeglądzie. Obejmuje to tekst, którego aplikacja nie udostępnia. Wymaga Androida 11 lub nowszego.

Gdy kursor przeglądu jest wyłączony, polecenia przeglądu zaczynają od fokusu SandFly. Przy włączonym kursorze lub na ekranie rozpoznanego tekstu poniższe klawisze obsługują kursor i kliknięcia zamiast trafiać do aplikacji.

- Strzałki w górę i w dół przechodzą do poprzedniego i następnego wiersza.
- Strzałki w lewo i w prawo przechodzą do poprzedniego i następnego znaku. Z Ctrl przechodzą po słowach.
- Home i End przechodzą na początek i koniec wiersza. Z Ctrl przechodzą do pierwszego i ostatniego wiersza.
- Page Up i Page Down przechodzą do pierwszego i ostatniego wiersza.
- Enter klika, a Shift + Enter wykonuje długie kliknięcie.
- Escape zamyka rozpoznany tekst.

W mapie JAWS kursor przeglądu działa jak kursor JAWS, a w mapie Orca jak płaski przegląd. Polecenia mają domyślne skróty w mapach NVDA, JAWS i Orca. W innych mapach możesz przypisać je na ekranie **Skróty klawiszowe**.

### Przekazuj klawisze aplikacji {#keyboards-pass-keys}

Część aplikacji używa tych samych klawiszy co SandFly. Poniższe polecenia pozwalają je przekazać aplikacji.

- **Przekaż do systemu** oddaje aplikacji następny klawisz lub klawisze naciśnięte razem. SandFly odczytuje „Ignorowanie następnego naciśnięcia klawisza”.
- **Przekazuj aplikacji klawisze użyte bez modyfikatora SandFly** oddaje bieżącej aplikacji wszystkie klawisze naciskane bez modyfikatora SandFly, np. strzałki i litery trybu przeglądania. Zmiana działa w tej aplikacji do ponownego użycia polecenia. SandFly odczytuje „Przekazywanie klawiszy bez modyfikatora SandFly do” z nazwą aplikacji i „włączone” lub „wyłączone”. Zapamiętuje wybór osobno dla każdej aplikacji. Włączony kursor przeglądu nadal przejmuje własne klawisze.
- **Włącz lub wyłącz obsługę klawiatury przez SandFly** przekazuje Androidowi wszystkie klawisze, także skróty z modyfikatorem SandFly, aż jeszcze raz użyjesz skrótu tego polecenia. SandFly odczytuje „Obsługa klawiatury przez SandFly wyłączona” lub „Obsługa klawiatury przez SandFly włączona”. Po ponownym uruchomieniu SandFly obsługa jest znów włączona.

Poniższa tabela podaje domyślne skróty tych poleceń.

| Mapa | **Przekaż do systemu** | **Przekazuj aplikacji klawisze użyte bez modyfikatora SandFly** | **Włącz lub wyłącz obsługę klawiatury przez SandFly** |
| --- | --- | --- | --- |
| **Mapa klawiszy SandFly** | Modyfikator SandFly + Shift + Escape | Brak | Modyfikator SandFly + Shift + K |
| **Mapa klawiszy VoiceOver** | Brak | Brak | Modyfikator SandFly + Shift + średnik |
| **Mapa klawiszy NVDA** | Modyfikator SandFly + F2 | Modyfikator SandFly + Shift + spacja | Modyfikator SandFly + Shift + K |
| **Mapa klawiszy JAWS** | Modyfikator SandFly + 3 | Modyfikator SandFly + Shift + Z | Modyfikator SandFly + Shift + K |
| **Mapa klawiszy Orca** | Modyfikator SandFly + Backspace | Modyfikator SandFly + Shift + A | Modyfikator SandFly + Shift + średnik |
| **Klawiatura telefonu** | Modyfikator SandFly + P | Modyfikator SandFly + Shift + Q | Modyfikator SandFly + Shift + P |
| **Klawiatura telefonu: pojedyncze klawisze** | Modyfikator SandFly + P | Shift + Q | Modyfikator SandFly + Shift + P |
| **Klawiatura telefonu: jedna ręka** | P | Przytrzymanie Q | Modyfikator SandFly + P |

Polecenia są w grupie **Aktywacja**. Skrypt może też przekazywać wszystkie klawisze swojej aplikacji. Ponowne włączenie obsługi klawiatury przez SandFly zatrzymuje takie przekazywanie. Zobacz [](#scripts).

#### Klawisz Ctrl w aplikacjach {#keyboards-ctrl-in-apps}

Samo naciśnięcie Ctrl wstrzymuje mowę, a SandFly nie przekazuje aplikacjom naciśnięcia i zwolnienia Ctrl, aby aplikacje takie jak YouTube nie pokazywały listy swoich skrótów klawiszowych. Skróty z Ctrl, np. Ctrl + C, nadal trafiają do aplikacji.

Aplikacje, które potrzebują samego Ctrl, np. aplikacje pulpitu zdalnego i pulpity Linuksa, mogą go otrzymywać. Otwórz **Skróty klawiszowe** > **Klawisz Ctrl w aplikacjach** i zaznacz aplikacje albo uruchom w aplikacji polecenie **Przełącz przekazywanie klawisza Ctrl w tej aplikacji**, domyślnie nieprzypisane. Polecenie odczytuje „Klawisz Ctrl jest przekazywany do aplikacji” lub „Klawisz Ctrl tylko wstrzymuje mowę”, a gdy na pierwszym planie nie ma aplikacji, „Brak aplikacji na pierwszym planie”. W tych aplikacjach samo naciśnięcie Ctrl nadal wstrzymuje mowę. Gdy obsługa klawiatury przez SandFly jest wyłączona, Ctrl trafia do każdej aplikacji.

#### Aplikacje, które przejmują klawisze {#keyboards-apps-take-keys}

Aplikacje mogą przejmować klawisze od SandFly, np. aplikacje pulpitu zdalnego i aplikacje przypisujące klawiszom własne działania. Deklarują to w manifeście albo proszą o to podczas działania, dla wszystkich klawiszy lub tylko niektórych, gdy są na pierwszym planie albo także wtedy, gdy na pierwszym planie jest inna aplikacja. Przejęte klawisze trafiają do Androida, a SandFly nic z nimi nie robi: żadne polecenie się nie uruchamia i mowa nie milknie. Klawisze głośności zostają przy SandFly, chyba że aplikacja je wymieni.

Gdy aplikacja zaczyna przejmować wszystkie klawisze, SandFly mówi „Przekazywanie naciśnięć klawiszy do aplikacji” i nazwę aplikacji, a gdy przestaje, mówi „Obsługa klawiatury przez SandFly włączona”. Gdy urządzenie jest zablokowane, klawisze przejmuje tylko aplikacja na pierwszym planie.

- Skrót polecenia **Włącz lub wyłącz obsługę klawiatury przez SandFly** zostaje przy SandFly. Naciśnięty, gdy aplikacja przejmuje wszystkie klawisze, odbiera je aplikacji, dopóki ta nie poprosi o nie ponownie albo znów nie znajdzie się na pierwszym planie. Naciśnięty ponownie, oddaje je aplikacji.
- **Skróty klawiszowe** > **Przekazywanie naciśnięć klawiszy do aplikacji** zawiera aplikacje, które proszą o klawisze. Odznacz aplikację, aby nie przejmowała klawiszy.

Opis API znajdziesz w [](#api-keyboard-input).

### Przytrzymaj dotyk {#keyboards-touch-hold}

Polecenie **Przytrzymaj dotyk na elemencie z fokusem** umieszcza dotyk na środku elementu, na którym jest fokus, tak jak palec, i przytrzymuje go tak długo, jak chcesz. Przydaje się przy przyciskach, które działają, dopóki palec na nich spoczywa, np. przy przycisku wiadomości głosowej w Telegramie: nagrywanie trwa, dopóki dotyk jest przytrzymany, a wiadomość zostaje wysłana po zwolnieniu dotyku. Polecenie **Naciśnij i przytrzymaj** tego nie robi.

- Przytrzymaj klawisze: dotyk trwa, dopóki je trzymasz. Zwolnienie ostatniego klawisza skrótu, np. V, zwalnia dotyk. Modyfikator SandFly możesz zwolnić wcześniej. SandFly niczego nie odczytuje.
- Naciśnij i zwolnij klawisze w ciągu pół sekundy: dotyk trwa bez trzymania klawiszy. Usłyszysz „Dotyk przytrzymany”. Aby go zwolnić, naciśnij ponownie skrót, Wstecz lub Escape. Usłyszysz „Dotyk zwolniony”.

Domyślny skrót to modyfikator SandFly + V w mapach telefonu z klawiaturą, pojedynczych klawiszy telefonu i BlackBerry oraz V w mapie jednej ręki telefonu. Inne mapy nie mają skrótu. Gdy dotyk jest przytrzymany, pozostałe klawisze działają jak zwykle, a dotknięcia na całym ekranie trafiają do aplikacji. Dotyk zwalnia się po 10 minutach, gdy elementu nie ma już na ekranie, oraz po zawieszeniu SandFly. Inny dotyk wysłany na ekran, np. przez **Aktywuj dotknięciem**, anuluje go.

Polecenie jest w grupie **Aktywacja**, więc możesz je też przypisać do gestu lub dodać do menu SandFly. Uruchomione w ten sposób przytrzymuje dotyk, aż ponownie użyjesz polecenia albo naciśniesz Wstecz lub Escape. Wymaga Androida 11 lub nowszego. Na starszych wersjach oraz gdy elementu nie ma na ekranie usłyszysz „Niedostępne”. Gdy żaden element nie ma fokusu, usłyszysz „Żaden element nie ma fokusu”.

### Telefony z klawiaturą {#keyboards-phones}

Niektóre telefony mają wbudowaną klawiaturę z literami, Shift, Alt i często Sym, a bez Ctrl, Meta i strzałek. Należą do nich telefony Unihertz Titan, BlackBerry KEYone, KEY2 i KEY2 LE oraz telefony Zinwa, np. Q25. SandFly rozpoznaje te telefony i używa na nich mapy **Klawiatura telefonu**. Każdą z map dla telefonów z klawiaturą możesz wybrać na dowolnym telefonie.

- **Klawiatura telefonu** przypisuje najczęściej używane skróty do klawiszy, których nie potrzebujesz do pisania. Działają wszędzie, także w polach tekstowych. Sam modyfikator SandFly przenosi do następnego elementu, a Shift z modyfikatorem SandFly do poprzedniego. Enter aktywuje element, na który przeniesiono fokus SandFly. Dwukrotny Alt odtwarza lub wstrzymuje multimedia i odbiera połączenia. Przytrzymanie Alt + Shift wybiera następny element sterowania czytaniem. Inne skróty łączą modyfikator SandFly z literą, np. J, I i K do sterowania czytaniem, a T i B do początku lub końca ekranu.
- **Mapa klawiszy BlackBerry** to mapa telefonu z klawiaturą z klawiszami podobnymi do klawiszy BlackBerry 10 Screen Reader dla klawiatury zewnętrznej, z modyfikatorem SandFly w miejscu Ctrl. Modyfikator SandFly + A czyta od góry, a modyfikator SandFly + Shift + A od elementu z fokusem. Modyfikator SandFly + Enter odczytuje element z fokusem. Modyfikator SandFly + S wstrzymuje mowę, a modyfikator SandFly + Shift + S ukrywa lub pokazuje ekran. Modyfikator SandFly + . odczytuje tytuł ekranu. Modyfikator SandFly + Shift + T uruchamia szybkie zadania. Zobacz [](#gestures-quick-tasks). Strzałki, np. z gładzika Zinwa Q25, w prawo i w lewo przechodzą według ustawienia nawigacji, a w górę i w dół wybierają następne i poprzednie ustawienie nawigacji. Skróty mapy telefonu z klawiaturą przypisane do tych klawiszy zmieniają miejsce: długie naciśnięcie na modyfikator SandFly + Shift + Enter, **Wyszukaj element na ekranie** na modyfikator SandFly + Shift + spacja, **Otwórz ustawienia SandFly** na modyfikator SandFly + Shift + O, a **Opisz obraz** na modyfikator SandFly + Z.
- **Klawiatura telefonu: pojedyncze klawisze** pozwala uruchamiać polecenia pojedynczymi klawiszami. Spacja przechodzi do następnego elementu, Shift + spacja do poprzedniego, H do następnego nagłówka, a J, L, I i K służą do sterowania czytaniem. Pojedyncze klawisze działają poza polami tekstowymi w trakcie edycji. Z modyfikatorem SandFly działają także w tych polach, więc modyfikator SandFly + spacja pozwala wyjść z pola. Shift + Z blokuje lub odblokowuje dotyk. Dwa naciśnięcia modyfikatora SandFly włączają lub wyłączają tryb przeglądania. W trybie przeglądania litery przechodzą po elementach jak w mapie SandFly, np. B do następnego przycisku, a K do następnego linku. Modyfikator SandFly z literą uruchamia skrót spoza trybu przeglądania, np. modyfikator SandFly + T przenosi na górę ekranu. Zobacz [](#keyboards-browse-mode).
- **Klawiatura telefonu: jedna ręka** służy do obsługi telefonu jedną ręką. Każdy skrót to jeden klawisz: naciśnięty, naciśnięty dwa razy lub przytrzymany przez pół sekundy, nigdy dwa klawisze razem. Klawisze są takie jak w mapie pojedynczych klawiszy telefonu, a przytrzymany klawisz robi to, co tam Shift z tym klawiszem, np. H przechodzi do następnego nagłówka, a przytrzymanie H do poprzedniego, Del działa jak Wstecz, a przytrzymanie Del jak Ekran główny, a przytrzymanie Enter wykonuje długie naciśnięcie. Spacja przechodzi do następnego elementu. Dwa naciśnięcia modyfikatora SandFly przechodzą do poprzedniego elementu wszędzie, także w polach tekstowych, więc pozwalają wyjść z pola. Jeśli modyfikatorem SandFly jest Alt, do poprzedniego elementu przechodzi zamiast tego przytrzymanie spacji. Przytrzymanie modyfikatora SandFly włącza lub wyłącza tryb przeglądania. Przytrzymanie Z blokuje lub odblokowuje dotyk. Dwóch klawiszy wymagają tylko **Włącz lub wyłącz obsługę klawiatury przez SandFly**, czyli modyfikator SandFly + P, oraz polecenia klawiatury SandFly w polach tekstowych. Pojedyncze i przytrzymane klawisze działają poza edytowanymi polami tekstowymi.

Poniższe zasady dotyczą wszystkich czterech map oraz innych map, w których **Działanie mapy klawiszy** > **Klawisze bez modyfikatora SandFly** ma wartość **Jak w telefonie z klawiaturą**.

- Enter aktywuje element, na który tuż wcześniej przeszedł fokus SandFly. Po wpisaniu tekstu Enter trafia do aplikacji, np. aby wysłać wiadomość. Gdy fokus SandFly jest na edytowanym polu, Enter również trafia do aplikacji. Na polu tekstowym, do którego przeszedł fokus SandFly, Enter aktywuje pole, nawet jeśli ma ono fokus wprowadzania.
- Polecenia dostępne w trybie przeglądania w innych mapach działają bez niego.
- Nawigacja strzałkami jest domyślnie włączona. W tych czterech mapach **Rozpoczynaj edycję pól tekstowych** ma domyślnie wartość **Po aktywowaniu pola**. Naciśnięcie gładzika, który wysyła Enter, np. w Zinwa Q25, aktywuje element.
- Jeśli modyfikatorem SandFly jest Alt, Alt z literą wpisuje w edytowane pole przypisaną cyfrę lub symbol.
- Skróty z Sym, Fn lub Ctrl działają także w polach tekstowych.
- Modyfikator SandFly + L blokuje lub odblokowuje dotyk w mapie telefonu z klawiaturą i mapie BlackBerry, Shift + Z w mapie pojedynczych klawiszy telefonu, a przytrzymanie Z w mapie jednej ręki telefonu. Zobacz [](#touch).
- Modyfikator SandFly + V, a w mapie jednej ręki telefonu V, przytrzymuje dotyk na elemencie z fokusem, np. na przycisku wiadomości głosowej w komunikatorze. Zobacz [](#keyboards-touch-hold).
- Modyfikator SandFly + Y literuje edytowane pole hasła, a modyfikator SandFly + C włącza lub wyłącza tryb edycji. Jeśli modyfikatorem SandFly jest Alt, te skróty to modyfikator SandFly + Shift + spacja i modyfikator SandFly + Shift + Enter. Zobacz [](#keyboards-passwords) i [](#keyboards-editing-mode).

Pełna lista skrótów jest w [](#appendix-keyboard-shortcuts).

#### Modyfikator SandFly na telefonie z klawiaturą {#keyboards-phone-sandfly-key}

W mapach telefonu modyfikatorem SandFly może być Sym, Ctrl, prawy Shift, Fn, prawy Alt, Alt lub Meta. Domyślnie SandFly wybiera dla danego modelu klawisz, którego nie potrzeba do pisania.

- Ctrl na telefonach Unihertz z Fn ustawionym w opcjach klawiatury na Ctrl, z wyjątkiem Titan 2 Elite.
- Prawy Shift na Unihertz Titan 2 Elite, Zinwa Q25 i telefonach BlackBerry z prawym Shift.
- Sym na pozostałych telefonach z klawiszem Sym.
- Alt na telefonach bez Sym, np. pierwszym Unihertz Titan.

Gdy Sym jest modyfikatorem SandFly, nie otworzysz nim warstwy symboli klawiatury. W telefonie Zinwa Q25 przycisk opisany jako Sym wysyła prawy Alt. W BlackBerry KEY2 funkcję Fn pełni klawisz Speed.

#### Ustawienia klawiatury fizycznej na ekranie Pisanie {#keyboards-typing-settings}

Menu **Pisanie** > **Klawiatura fizyczna** pojawia się po podłączeniu klawiatury fizycznej.

- **Obsługuj klawiaturę numeryczną klawiszami liter** działa z klawiaturami, których litery mają również cyfry, np. w BlackBerry, Unihertz i Zinwa, gdzie W, E i R oznaczają 1, 2 i 3. Litery naciskają przyciski klawiatury PIN na ekranie blokady oraz klawiatury połączeń, która odtwarza przypisane tony. W kalkulatorach znaki dostępne z Alt, takie jak + i −, naciskają przyciski operatorów. Na ekranie blokady klawisze cyfr również naciskają przyciski klawiatury PIN, a Enter i Backspace naciskają jej przyciski Enter i Usuń. Gdy klawiatura PIN jest jeszcze ukryta, naciśnięcie litery lub cyfry otwiera ją i wpisuje cyfrę albo odblokowuje urządzenie, gdy PIN nie jest potrzebny, np. gdy Extend Unlock utrzymuje je odblokowane. Opcja pomija klawisze z modyfikatorem, klawisze cyfr poza ekranem blokady oraz znaki wpisywane do pola tekstowego, na przykład do pola hasła na ekranie blokady. Na obsługiwanych klawiaturach jest widoczna i domyślnie włączona.
- **Enter wysyła wiadomości** naciska przycisk wysyłania, gdy w polu wiadomości jest tekst. Działa m.in. w aplikacjach Wiadomości, WhatsApp, Telegram, Signal i Slack. Shift + Enter i Alt + Enter trafiają do aplikacji, aby wstawić nowy wiersz. Gdy **Rozpoczynaj edycję pól tekstowych** ma wartość **Po przejściu tabulatorem lub aktywowaniu pola** lub **Po aktywowaniu pola** oraz gdy nawigacja strzałkami jest włączona, Enter na polu wiadomości, do którego przeszedł fokus SandFly, aktywuje pole zamiast wysyłać. Opcja działa z każdą klawiaturą fizyczną. Domyślnie jest wyłączona. Klawisz wysyłania telefonu z klawiaturą, np. zielony klawisz połączenia w Zinwa Q25, naciska przycisk wysyłania w tych samych polach wiadomości niezależnie od tego ustawienia. W tych aplikacjach naciska też przycisk wysyłania widoczny poza polem, np. przycisk nagrywanej wiadomości głosowej; w innych miejscach trafia do telefonu jak zwykle.
- **Klawiatura SandFly** otwiera ustawienia klawiatur Androida, w których ją włączysz. Zobacz [](#keyboards-sandfly-keyboard).
- **Wpisywanie po przytrzymaniu klawisza** określa, jaki znak klawiatura SandFly wpisuje po przytrzymaniu klawisza.
- **Znaki wpisywane dwukrotnym naciśnięciem** określają, co klawiatura SandFly wpisuje po naciśnięciu klawisza dwa razy. Zobacz [](#keyboards-double-press).
- **Podwójna spacja wstawia kropkę** sprawia, że dwukrotna spacja po słowie wpisuje kropkę i spację. Działa z klawiaturą SandFly i domyślnie jest wyłączona.
- **Wprowadzanie brajlem**, **Naciśnięcia klawiszy brajlowskich** i **Klawisze brajlowskie** sprawiają, że sześć klawiszy wpisuje komórki brajlowskie. Opcja **Wprowadzanie brajlem** jest domyślnie wyłączona. Zobacz [](#keyboards-braille-input).
- **Skróty UEB** i **Skróty** sprawiają, że spacja lub Enter po skrócie wpisuje tekst, który skrót oznacza, np. today zamiast td. Działa z klawiaturą SandFly. **Skróty UEB** jest domyślnie wyłączone. Zobacz [](#keyboards-abbreviations).
- **Autokorekta**, **Podpowiedzi słów**, **Podpowiedzi następnego słowa**, **Odczytuj podpowiedź**, **Enter wpisuje wypowiedzianą podpowiedź**, **Język listy słów** i **Usuń zapamiętane słowa** dotyczą poprawek i podpowiedzi dla słowa wpisywanego klawiaturą SandFly oraz słów, które prawdopodobnie wystąpią dalej. **Autokorekta**, **Podpowiedzi słów** i **Podpowiedzi następnego słowa** są domyślnie wyłączone. Zobacz [](#keyboards-word-suggestions).
- **Języki klawiatury**: języki, między którymi Ctrl + spacja przełącza klawiaturę SandFly. Domyślnie żaden. Zobacz [](#keyboards-languages).
- **Odczytuj znaki hasła** sprawia, że SandFly w polach haseł z klawiaturą SandFly odczytuje każdy wpisany, usunięty lub mijany znak zamiast „punktor”. Domyślnie opcja jest wyłączona. Zobacz [](#keyboards-passwords).
- **Ustawienia klawiatury fizycznej Androida** otwierają systemowe ustawienia klawiatury, np. wybór układu.

### Klawiatura SandFly {#keyboards-sandfly-keyboard}

Klawiatura SandFly to metoda wprowadzania tekstu dla klawiatur fizycznych. Nie wyświetla klawiszy na ekranie. Fizyczne klawisze wpisują tekst jak wcześniej, a klawiatura SandFly dodaje poniższe możliwości.

- Dokładna informacja o tym, czy pole tekstowe przyjmuje wpisywany tekst. Dzięki niej pojedyncze skróty i Enter w mapach telefonów z klawiaturą działają we właściwych miejscach.
- Wpisywanie znaku Alt lub wielkiej litery po przytrzymaniu klawisza.
- Wpisywanie znaku z Shift po naciśnięciu i zwolnieniu Shift przed tym znakiem, jak na klawiaturze BlackBerry. Ponowne naciśnięcie i zwolnienie Shift przed znakiem anuluje zmianę.
- Wpisywanie dodatkowych znaków po dwóch naciśnięciach, np. ğ po dwóch G i kropki po dwóch spacjach.
- Skróty, w tym skróty brajla Unified English Braille, np. td dla today.
- Wpisywanie brajlem sześcioma klawiszami klawiatury.
- Wyszukiwanie emoji i listę symboli.
- Tryb edycji, w którym pojedyncze klawisze przesuwają kursor, zaznaczają, kopiują, wycinają i wklejają.
- Autokorektę i podpowiedzi słów.
- Kilka języków, między którymi przełącza Ctrl + spacja.
- Znaki pól haseł, które Android przekazuje czytnikom ekranu tylko jako punktory.

Klawiatura SandFly jest dostępna na telefonach i tabletach. Jest niedostępna na zegarkach i telewizorach.

#### Włącz klawiaturę SandFly {#keyboards-turn-on-sandfly-keyboard}

1. Podłącz klawiaturę lub użyj klawiatury wbudowanej w telefon.
2. W ustawieniach SandFly otwórz **Pisanie** > **Klawiatura fizyczna** > **Klawiatura SandFly**.
3. Na liście klawiatur włącz **Klawiatura SandFly**.
4. Przejdź do pola tekstowego i wybierz klawiaturę SandFly w systemowym przełączniku klawiatur. Możesz też użyć polecenia **Przełącz klawiaturę**, które przechodzi do następnej włączonej klawiatury. To polecenie wymaga Androida 11 lub nowszego.

Gdy używasz klawiatury SandFly, klawiatura ekranowa się nie pojawia.

#### Wpisuj po przytrzymaniu klawisza {#keyboards-held-keys}

W menu **Pisanie** > **Klawiatura fizyczna** > **Wpisywanie po przytrzymaniu klawisza** wybierz, co ma wpisać przytrzymany klawisz drukowalny.

- **Znak uzyskiwany z Altem** wpisuje znak przypisany do klawisza z Alt, jak na klawiaturach BlackBerry. Jeśli klawisz go nie ma, wpisuje wielką literę. To ustawienie domyślne.
- **Wielka litera** wpisuje wielką literę.
- **Powtarzanie znaku** powtarza zwykły znak, tak jak bez klawiatury SandFly.

Z początku klawisz wpisuje zwykły znak. Gdy Android zaczyna go powtarzać, klawiatura SandFly zastępuje go znakiem przypisanym do przytrzymania.

#### Dwa naciśnięcia klawisza {#keyboards-double-press}

Ekran **Pisanie** > **Klawiatura fizyczna** > **Znaki wpisywane dwukrotnym naciśnięciem** pokazuje klawisze i wynik podwójnego naciśnięcia, np. ğ dla G, ö dla O lub ä dla E. Wybierz **Dodaj klawisz**. W polu **Klawisz** wpisz znak klawisza, a w polu **Dwukrotne naciśnięcie wpisuje** wpisz od jednego do 16 znaków. Wybierz zapisany klawisz, aby użyć **Edytuj** lub **Usuń**. Domyślnie lista jest pusta.

Pierwsze naciśnięcie wpisuje zwykły znak klawisza. Jeśli naciśniesz ten sam klawisz ponownie w ciągu 350 milisekund, pozostanie przypisany tekst zamiast pierwszego znaku, o ile w międzyczasie nie naciśniesz innego klawisza ani nie przesuniesz kursora. Gdy pierwszy znak jest wielką literą, np. po użyciu Shift, wynik też jest wielką literą, np. Ğ. Klawisze spoza listy działają jak zwykle.

Po włączeniu **Podwójna spacja wstawia kropkę** dwa naciśnięcia spacji po literze lub cyfrze zastępują pierwszą spację kropką i spacją.

Ta funkcja jest pomijana w polach haseł.

#### Wpisywanie brajlem {#keyboards-braille-input}

Gdy włączysz **Pisanie** > **Klawiatura fizyczna** > **Wprowadzanie brajlem**, sześć klawiszy klawiatury fizycznej to klawisze brajlowskie, które wpisują brajl w polach tekstowych. Na Androidzie 13 i nowszym działa to z każdą używaną klawiaturą, a na Androidzie 12 i starszym wymaga klawiatury SandFly. Komórki przechodzą przez tablicę brajlowską i stopień brajla klawiatury brajlowskiej, więc brajl skrótowy działa jak na ekranie. Zobacz [](#braille-keyboard-languages). Domyślnie wpisywanie brajlem jest wyłączone.

**Klawisze brajlowskie** określa, które klawisze są punktami:

- **Układ Perkinsa: F D S J K L**, domyślnie: F, D i S to punkty 1, 2 i 3, a J, K i L to punkty 4, 5 i 6, jak na maszynie brajlowskiej Perkins. A i średnik to punkty 7 i 8. Z ustawieniem **Po jednym klawiszu** tymi klawiszami można pisać także jedną ręką.
- **Lewa ręka: Q W E A S D**: Q, W i E to punkty 1, 2 i 3, a A, S i D to punkty 4, 5 i 6.
- **Prawa ręka: Y U I H J K**: Y, U i I to punkty 1, 2 i 3, a H, J i K to punkty 4, 5 i 6.

To klawisze klawiatury amerykańskiej, niezależnie od układu, który wpisuje klawiatura.

**Naciśnięcia klawiszy brajlowskich** określa sposób wpisywania komórki:

- **Klawisze jednocześnie**, domyślnie: naciśnij klawisze komórki jednocześnie. Komórka jest wpisywana po zwolnieniu ostatniego z nich.
- **Po jednym klawiszu**: każdy klawisz brajlowski dodaje swój punkt do komórki, a SandFly wypowiada punkty, np. „dots 1 4”. Ponowne naciśnięcie klawisza usuwa jego punkt. Spacja wpisuje komórkę; spacja bez punktów wpisuje spację. Backspace czyści komórkę, a SandFly mówi „Brak punktów”. Klawiatury, które nie rejestrują kilku klawiszy naraz, jak w niektórych telefonach z klawiaturą, wpisują brajl w ten sposób.

Spacja wpisuje spację, a Backspace i Delete usuwają. Enter kończy słowo wpisane brajlem i zaczyna nowy wiersz w polach z kilkoma wierszami, np. w polach wiadomości; w innych polach, np. polach wyszukiwania, działa tak jak bez wpisywania brajlem. Gdy **Enter wysyła wiadomości** jest włączone, Enter w polu wiadomości wysyła wiadomość. Inne klawisze kończą słowo wpisane brajlem, a potem działają jak zwykle. Klawisze liter, które nie są klawiszami brajlowskimi, wpisują swoje litery. Klawisze z Shift, Alt, Ctrl lub innym modyfikatorem trafiają do aplikacji i SandFly jak bez wpisywania brajlem.

Polecenie **Włącz lub wyłącz wprowadzanie brajlem** w kategorii **Edytowanie tekstu** włącza lub wyłącza to ustawienie, a SandFly mówi „Wprowadzanie brajlem włączone” lub „Wprowadzanie brajlem wyłączone”. Nie ma domyślnego skrótu; przypisz go w **Skróty klawiszowe**.

Komórki i słowa są wypowiadane zgodnie z ustawieniem **Echo klawiatury brajlowskiej**. Zobacz [](#typing-keyboard-echo). Wpisywanie brajlem działa w polach tekstowych, ale nie w polach liczb, telefonów i dat.

#### Skróty {#keyboards-abbreviations}

Z klawiaturą SandFly spacja lub Enter po skrócie zastępuje go tekstem, który oznacza, a SandFly wypowiada ten tekst. Między nimi może być znak interpunkcyjny: td. i spacja wpisują „today. ”.

- **Pisanie** > **Klawiatura fizyczna** > **Skróty UEB**, domyślnie wyłączone: skróty brajla Unified English Braille, wpisywane literami ich komórek. Są to alfabetyczne skróty wyrazowe, np. b dla but, c dla can i x dla it; ch dla child, sh dla shall, th dla this, wh dla which, ou dla out, st dla still i en dla enough; oraz skróty typu shortform, np. td dla today, abv dla above i brl dla braille. Komórkę skrótu wewnątrz shortformu wpisuje się jej literami: sch dla such, shd dla should, themvs dla themselves. Skrótów z komórkami, które nie są literami, np. punkty 5-6 + n dla -ation, nie da się wpisać. Pominięto shortformy bet, ben i alt, bo są osobnymi słowami.
- **Pisanie** > **Klawiatura fizyczna** > **Skróty** pokazuje dodane przez Ciebie skróty. Wybierz **Dodaj skrót**. W polu **Skrót** wpisz od 1 do 32 liter, a w polu **Tekst** do 500 znaków w jednym wierszu. Wybierz zapisany skrót, aby użyć **Edytuj** lub **Usuń**. Twoje skróty mają pierwszeństwo przed skrótami UEB. Aby skrót UEB nie był rozwijany, dodaj go z nim samym jako tekstem, np. st dla st.

Skrót wpisany małymi literami jest rozwijany bez zmian. Skrót wpisany wielką pierwszą literą jest rozwijany tylko na początku zdania, z wielką literą: B dla But. Skróty wpisane wielkimi literami, np. TD, zostają bez zmian. Skrót jest rozwijany tylko po spacji, otwierającym cudzysłowie lub nawiasie albo na początku tekstu, więc e.g. i 4th zostają bez zmian. Skróty wyrazowe i shortformy przyjmują 's, 'd, 'll, 're i 've: y'll dla you'll, x's dla it's.

Aby cofnąć rozwinięcie, naciśnij Backspace zaraz po nim. Skrót wraca w wpisanej postaci, ze spacją, a SandFly mówi „td, rozwinięcie cofnięte”.

Gdy **Odczytuj podpowiedź** jest włączone, klawiatura wypowiada tekst skrótu podczas jego wpisywania. **Autokorekta** zostawia skróty bez zmian. Skróty nie działają w polach haseł, adresów e-mail, adresów internetowych i liczb ani w polach oznaczonych jako bez podpowiedzi.

Gdy włączona jest opcja **Brajl** > **Klawiatura brajlowska** > **Rozwijaj skróty**, ekranowa klawiatura brajlowska również rozwija Twoje skróty, bez skrótów UEB. Zobacz [](#braille-keyboard-abbreviations).

#### Wyszukuj emotikony i wybieraj symbole {#keyboards-emoji}

Polecenia **Wyszukaj emoji** i **Wybierz symbol** otwierają listę w edytowanym polu tekstowym.

1. Użyj **Wyszukaj emoji** lub **Wybierz symbol**. Usłyszysz „Wyszukiwanie emotikonów” lub „Symbole”. Na początku są ostatnio wybrane znaki.
2. Wpisz słowa z nazwy znaku, np. „kciuk w górę”. Każde wpisane słowo musi pasować do początku jednego ze słów nazwy. Nazwy emoji są w języku telefonu.
3. Przechodź po wynikach strzałkami albo klawiszami Tab i Shift + Tab. SandFly podaje wynik i pozycję, np. „1 z 5”.
4. Naciśnij Enter, aby wpisać znak.

Alt + spacja przełącza między wyszukiwaniem emoji a listą symboli. Backspace usuwa ostatnią literę zapytania. Przy pustym zapytaniu zamyka listę. Wstecz lub Escape również zamyka listę. Jeśli w polu tekstowym nie działa klawiatura SandFly, usłyszysz „Wymaga klawiatury SandFly w polu tekstowym”.

W mapach telefonu z klawiaturą skrót **Wyszukaj emoji** to modyfikator SandFly + O, a skrót **Wybierz symbol** to Alt + spacja podczas edycji. W Zinwa Q25 Alt + spacja też otwiera listę symboli. Jeśli modyfikatorem SandFly jest Alt, modyfikator SandFly + O wpisuje znak w polu tekstowym; naciśnij Alt + spacja, a potem jeszcze raz Alt + spacja, aby wyszukać emoji. W innych mapach przypiszesz je na ekranie **Skróty klawiszowe** w grupie **Edytowanie tekstu**.

#### Tryb edycji {#keyboards-editing-mode}

Polecenie **Włącz lub wyłącz tryb edycji** włącza tryb edycji w bieżącym polu tekstowym. Usłyszysz „Tryb edycji włączony”. W tym trybie pojedyncze klawisze przesuwają kursor i edytują tekst. SandFly odczytuje zmiany pozycji.

- J i L lub strzałki w lewo i w prawo przechodzą do poprzedniego i następnego znaku.
- I i K lub strzałki w górę i w dół przechodzą do poprzedniego i następnego wiersza.
- U i O przechodzą do poprzedniego i następnego słowa.
- Alt + J i Alt + L przechodzą na początek i koniec wiersza. Alt + I i Alt + K przechodzą na początek i koniec tekstu.
- T i B przechodzą na początek i koniec tekstu.
- Home i End przechodzą na początek i koniec wiersza. Z Ctrl przechodzą na początek i koniec tekstu.
- Przytrzymaj Shift podczas przenoszenia kursora, aby zaznaczać. S włącza zaznaczanie i wywołuje komunikat „Zaznaczanie włączone”. Naciśnij S jeszcze raz, aby zakończyć zaznaczanie.
- A zaznacza wszystko, C kopiuje, X wycina, a V wkleja.
- Z cofa zmianę, a Shift + Z ją ponawia.
- R odczytuje zaznaczenie. Jeśli nic nie zaznaczono, czyta bieżący wiersz.
- Klawisze usuwania kasują tekst.
- Enter, Escape lub Wstecz wyłącza tryb edycji.

Pozostałe klawisze wpisujące znaki są w tym trybie nieaktywne. W polu hasła R odczytuje „Nie jest odczytywane w polach haseł”, a C kopiuje bez odczytywania tekstu. Tryb wymaga klawiatury SandFly. W mapach telefonu z klawiaturą jego skrót to modyfikator SandFly + C, a jeśli modyfikatorem SandFly jest Alt, modyfikator SandFly + Shift + Enter.

#### Autokorekta i podpowiedzi słów {#keyboards-word-suggestions}

Klawiatura SandFly może poprawiać wpisywane słowo i podpowiadać słowa. Obie funkcje są domyślnie wyłączone. Znajdziesz je w **Pisanie** > **Klawiatura fizyczna**.

- **Autokorekta**: gdy po błędnie napisanym słowie wpiszesz spację, znak interpunkcyjny lub Enter, poprawka zastępuje słowo, a SandFly ją odczytuje, np. „receive, poprawiono”. Słowa zaczynające się wielką literą w środku zdania, słowa z wielkimi literami po pierwszej literze i słowa pisane wielkimi literami pozostają bez zmian. Słowa napisane poprawnie, takie jak gestures i swipes, pozostają bez zmian. Angielskie i, im i dont zmieniają się w I, I'm i don't.
- **Podpowiedzi słów**: podczas wpisywania słowa strzałki w górę i w dół przechodzą przez poprawki i dłuższe słowa zaczynające się od wpisanego tekstu, np. „keyboard, 1 z 8” dla „keyb”. W Zinwa Q25 te klawisze wysyła gładzik. Enter lub kliknięcie gładzika wpisuje podpowiedź ze spacją. Spacja lub znak interpunkcyjny wpisuje ją razem z tym znakiem. Wstecz lub Escape zamyka listę i zostawia słowo we wpisanej postaci. Każdy inny klawisz zamyka listę i działa jak zwykle, więc Backspace usuwa literę, a litera ją wpisuje. Gdy żadne słowo nie jest wpisywane, czyli po spacji, znaku interpunkcyjnym lub przesunięciu kursora, strzałki w górę i w dół poruszają się w tekście jak wcześniej.
- **Podpowiedzi następnego słowa**: po słowie i spacji albo na początku zdania polecenia **Następna podpowiedź słowa**, **Poprzednia podpowiedź słowa** i **Wpisz proponowane słowo** oraz element sterowania czytaniem **Podpowiedzi słów** przechodzą przez słowa, które najprawdopodobniej wystąpią dalej, np. „you” po „thank”. **Wpisz proponowane słowo** wpisuje słowo ze spacją. Strzałki w górę i w dół nadal poruszają się wtedy w tekście. Opcja działa, gdy **Podpowiedzi słów** jest włączone, i wymaga modelu kontekstu języka, który jest pobierany ze słownikiem: ustaw **Pisanie** > **Pisownia** > **Sprawdzanie pisowni** na **Pobrany słownik** i wybierz **Pobierz słownik**. Model kontekstu zostaje po wybraniu innego sprawdzania pisowni. Bez niego SandFly odczytuje „Brak podpowiedzi”.

**Odczytuj podpowiedź**: podczas wpisywania słowa klawiatura odczytuje niższym głosem poprawkę, którą wpisałaby spacja, np. „receive, korekta”, a w przeciwnym razie pierwszą podpowiedź, np. „keyboard” dla „keyboa”. Pisz dalej, aby zachować słowo, naciśnij strzałkę w dół, aby usłyszeć inne podpowiedzi, lub spację, aby przyjąć poprawkę. Następny klawisz przerywa odczyt. Wybierz, kiedy podpowiedź jest odczytywana.

- **Natychmiast**: po każdym klawiszu, zaraz po echu klawiatury, a przy wyłączonym echu od razu.
- Od 0,25 do 3 sekund: gdy przerwiesz pisanie w środku słowa na tak długo. Domyślnie 1 sekunda.
- **Wyłączone**: nigdy.

Opcja działa, gdy włączona jest **Autokorekta** lub **Podpowiedzi słów**.

**Enter wpisuje wypowiedzianą podpowiedź**, domyślnie wyłączone: po odczytaniu poprawki lub podpowiedzi Enter wpisuje ją ze spacją, dopóki nie piszesz dalej ani nie przesuniesz kursora. W Zinwa Q25 kliknięcie gładzika wysyła Enter, więc kliknięcie wpisuje podpowiedź. Drugi Enter trafia do aplikacji, np. aby wysłać wiadomość. Strzałka w dół otwiera wtedy listę na podpowiedzi po odczytanej. Po wyłączeniu przełącznika Enter trafia do aplikacji jak wcześniej, a pierwsza strzałka w dół otwiera listę na pierwszej podpowiedzi, pierwsza strzałka w górę na ostatniej.

Przesunięcie po gładziku wysyła dwa lub więcej naciśnięć strzałek. Na liście naciśnięcia w tym samym kierunku w odstępie krótszym niż 0,1 sekundy przesuwają o jedną pozycję.

Aby cofnąć poprawkę, naciśnij Backspace zaraz po niej. SandFly odczytuje słowo we wpisanej postaci, np. „recieve, korekta cofnięta”, a słowo nie będzie już poprawiane.

Słowa, które wpisujesz i wybierasz, zajmują wyższe miejsca w podpowiedziach. Te zapamiętane słowa oraz słowa, których poprawkę cofnięto, są przechowywane tylko w telefonie, osobno dla każdego języka. **Usuń zapamiętane słowa** je usuwa po potwierdzeniu. W polach haseł i w polach, które wyłączają zapamiętywanie, np. w przeglądaniu prywatnym, nic nie jest zapamiętywane.

**Język listy słów** ustawia język słów: **Język systemu** (domyślnie) albo angielski (USA), angielski (Wielka Brytania), niemiecki, hiszpański, francuski, portugalski (Brazylia), portugalski (Portugalia), węgierski, turecki, rosyjski, ukraiński lub arabski. Każdy język jest na liście pod własną nazwą, np. Deutsch. Bez listy słów dla języka systemu nic nie jest poprawiane ani podpowiadane, dopóki nie wybierzesz języka. Poprawki uwzględniają klawisze układu klawiatury: litera wpisana zamiast sąsiedniego klawisza jest poprawiana w pierwszej kolejności. Poprawiana jest też litera wpisana bez znaku diakrytycznego, np. fur zamiast für.

**Pisanie** > **Pisownia** zawiera ustawienia sprawdzania pisowni, które dotyczą klawiatury SandFly, korekty, klawiatury brajlowskiej i klawiatury pisma odręcznego, z klawiaturą fizyczną lub bez niej. **Sprawdzanie pisowni** ustawia, co decyduje, czy słowo jest napisane poprawnie: **Sprawdzanie pisowni w Androidzie** (domyślnie), czyli sprawdzanie pisowni wybrane w ustawieniach Androida, np. Gboard; **Pobrany słownik**, słownik Hunspell (od 0,5 do 9 MB) pobierany w SandFly; albo **Wyłączone**, gdy decyduje tylko lista słów. Większość sprawdzań pisowni Androida akceptuje każde słowo wpisane inną klawiaturą: Gboard sprawdza pisownię tylko wtedy, gdy jest bieżącą klawiaturą, a Samsung akceptuje każde słowo. SandFly sprawdza to zmyślonym słowem i nie używa takiego sprawdzania; wtedy decyduje lista słów. **Język sprawdzania pisowni** ustawia sprawdzany język: **Taki sam jak język listy słów** (domyślnie) albo jeden z języków list słów, np. English (UK) na telefonie ustawionym na English (US). Przy **Pobrany słownik** wybierz **Pobierz słownik**, które przed pobraniem podaje język i rozmiar; do tego czasu pisownia nie jest sprawdzana. Razem ze słownikiem pobierany jest model kontekstu języka (od 1 do 2 MB), który ustala kolejność poprawek według poprzedniego słowa, niezależnie od wybranego sprawdzania pisowni. **Usuń słownik** usuwa oba. Przy **Pobrany słownik** słownik znajduje też błędnie napisane słowa dla elementu sterowania czytaniem **Korekta**, podpowiedzi o literówkach i menu sugestii, także w klawiaturze brajlowskiej, a klawiatura pisma odręcznego stawia na pierwszym miejscu słowo napisane poprawnie; w przeciwnym razie używają sprawdzania pisowni Androida albo żadnego, jak dotąd. Poza tym nic nie jest pobierane.

Autokorekta i podpowiedzi słów nie działają w polach haseł, adresów e-mail, adresów stron i liczb ani w polach oznaczonych jako bez podpowiedzi.

Klawiatura brajlowska ma podpowiedzi słów z tych samych list słów, z własnym ustawieniem; zobacz [](#braille-keyboard-suggestions).

Bez strzałek użyj poleceń **Następna podpowiedź słowa**, **Poprzednia podpowiedź słowa** i **Wpisz proponowane słowo** z grupy **Edytowanie tekstu**. Nie mają domyślnych skrótów. Przypisz je na ekranie **Skróty klawiszowe**, gdzie **Tylko podczas edycji** zostawia klawisze do pisania poza polem, albo przypisz je do gestów. **Wpisz proponowane słowo** wpisuje ostatnio odczytaną podpowiedź lub pierwszą podpowiedź dla wpisanego słowa. Przy obsłudze dotykiem dodaj opcję **Podpowiedzi słów** z grupy **Czynności dla bieżącego elementu** na ekranie **Sterowanie czytaniem**. Podczas wpisywania słowa przesuń palcem w górę lub w dół, aby przejść przez podpowiedzi, i stuknij dwukrotnie, aby wpisać odczytaną podpowiedź. Opcja jest domyślnie wyłączona i wymaga Androida 11 lub nowszego.

#### Języki klawiatury {#keyboards-languages}

Aby pisać klawiaturą SandFly w kilku językach, zaznacz co najmniej dwa języki w **Pisanie** > **Klawiatura fizyczna** > **Języki klawiatury**. Są to języki list słów.

Gdy klawiatura SandFly wpisuje tekst w polu tekstowym, Ctrl + spacja przełącza na następny z tych języków, a Ctrl + Shift + spacja na poprzedni. SandFly odczytuje nazwę języka, np. „Español”. Język staje się **Język listy słów**, więc autokorekta i podpowiedzi słów używają jego słów, podobnie jak sprawdzanie pisowni, gdy **Język sprawdzania pisowni** ma wartość **Taki sam jak język listy słów**. Echo klawiatury dla wpisywanych i usuwanych znaków i słów jest odczytywane głosem danego języka, gdy ten język jest w **Mowa** > **Głosy dla poszczególnych języków** i włączona jest opcja **Automatycznie przełączaj język**. Zobacz [](#speech-voices-by-language).

W Androidzie 14 i nowszym klawiatura SandFly ma w systemowym przełączniku klawiatur osobną pozycję dla każdego z tych języków, a układ klawiatury fizycznej zmienia się razem z językiem. **Język listy słów**, który nie jest zaznaczony, zmienia się na pierwszy zaznaczony język. Dla klawiatury bez własnego układu Android wybiera układ języka, np. hiszpański dla Español. Aby wybrać inny, otwórz **Pisanie** > **Klawiatura fizyczna** > **Ustawienia klawiatury fizycznej Androida**, wybierz klawiaturę i wybierz układ dla każdego języka klawiatury SandFly. Wybranie języka klawiatury SandFly w systemowym przełączniku klawiatur również zmienia język. We wcześniejszych wersjach Androida układ ustawiony w ustawieniach Androida jest taki sam dla każdego języka.

Gdy zaznaczono mniej niż dwa języki, gdy używana jest inna klawiatura oraz w aplikacjach z listy **Skróty klawiszowe** > **Klawisz Ctrl w aplikacjach**, Ctrl + spacja trafia do aplikacji i Androida jak wcześniej. Skrót Ctrl + spacja w Twojej mapie ma pierwszeństwo, a gdy modyfikatorem SandFly jest Ctrl, Ctrl + spacja jest skrótem z modyfikatorem SandFly. Polecenia **Następny język klawiatury** i **Poprzedni język klawiatury** z grupy **Edytowanie tekstu** działają tak samo jak Ctrl + spacja i Ctrl + Shift + spacja. Nie mają domyślnych skrótów: przypisz je na ekranie **Skróty klawiszowe** albo przypisz je do gestów. Działają, gdy klawiatura SandFly jest używaną klawiaturą, także poza polami tekstowymi.

#### Pola haseł {#keyboards-passwords}

Android przekazuje czytnikom ekranu zamiast tekstu pola hasła tylko punktory, więc SandFly odczytuje „punktor” dla każdego wpisanego znaku. Gdy ustawiono dźwięk **Wpisanie znaku w polu hasła** i dźwięki są włączone, zamiast tego odtwarzany jest ten dźwięk, z wyjątkiem klawiatury brajlowskiej. Zobacz [](#sound-themes-event-sounds). Klawiatura SandFly odczytuje tekst pola, do którego wpisuje, a SandFly może odczytywać znaki na dwa sposoby.

**Pisanie** > **Klawiatura fizyczna** > **Odczytuj znaki hasła**, domyślnie wyłączone: SandFly w polu hasła edytowanym klawiaturą SandFly odczytuje:

- Każdy wpisany znak, np. „wielka litera P”, „małpa” lub „1”. Znaki mają takie same nazwy jak w innych polach tekstowych, a wielkie litery są odczytywane zgodnie z ustawieniem **Szczegółowość** > **Wielkie litery**.
- Każdy znak usunięty klawiszem Backspace lub Delete, np. „Usunięto a”.
- Znak, przez który przechodzi kursor po naciśnięciu strzałki w lewo lub w prawo, ruchu gładzika lub w trybie edycji.
- Przy klawiszu przytrzymanym dla znaku Alt: ten znak i znak, który zastąpił, np. „małpa zastępuje a”.

Wklejony lub wypełniony tekst, wyczyszczone pole, zaznaczenie i przejścia o więcej niż jeden znak są odczytywane jak wcześniej, jako punktory.

Polecenie **Przeliteruj zawartość pola hasła** z grupy **Edytowanie tekstu** literuje cały tekst edytowanego pola hasła, każdy znak z jego pozycją, np. „1 wielka litera P, 2 a, 3 małpa, 4 1”. Wielkie litery są zawsze odczytywane jako „wielka litera”. Polecenie działa niezależnie od ustawienia **Odczytuj znaki hasła**. W polu tekstowym, które nie jest polem hasła, SandFly odczytuje „To nie jest pole hasła”, a bez klawiatury SandFly w polu tekstowym „Wymaga klawiatury SandFly w polu tekstowym”. W mapach telefonu z klawiaturą skrót polecenia to modyfikator SandFly + Y, a jeśli modyfikatorem SandFly jest Alt, modyfikator SandFly + Shift + spacja. W innych mapach przypisz go na ekranie **Skróty klawiszowe**. Możesz też przypisać polecenie do gestu lub dodać je do menu SandFly.

Znaki hasła są odczytywane tylko na te dwa sposoby. Nie są zachowywane dla poleceń **Powtórz ostatnią wypowiedź**, **Przeliteruj ostatnią wypowiedź**, **Skopiuj ostatnią wypowiedź** ani **Historia mowy**, a SandFly zapisuje w dzienniku tylko liczbę znaków w polu.

Standardowe pola tekstowe Androida przekazują klawiaturze SandFly swój tekst, podobnie jak większość aplikacji. Gdy aplikacja go nie przekazuje, SandFly odczytuje „punktor” jak wcześniej, a **Przeliteruj zawartość pola hasła** odczytuje „Tekst pola hasła niedostępny”.

### Pozostałe ustawienia klawiatury {#keyboards-other-settings}

- **Pisanie** > **Echo klawiatury** > **Klawiatura fizyczna** ustala, co SandFly odczytuje podczas pisania na klawiaturze fizycznej. Zobacz [](#typing).
- Na klawiaturze fizycznej mowę zatrzymują wszystkie klawisze poza modyfikatorami, klawiszami blokad, np. Caps Lock, Num Lock i Scroll Lock, oraz klawiszami głośności. **Mowa** > **Przerywaj mowę podczas pisania** określa, kiedy znak zatrzymuje mowę. **Mowa** > **Przerywaj mowę po naciśnięciu klawisza Enter** określa, czy robi to Enter. Sam Ctrl wstrzymuje lub wznawia mowę. Zobacz [](#speech-stop).
- Backspace na klawiaturze fizycznej odtwarza dźwięk **Zakończenie działania lub osiągnięcie końca**, gdy pole tekstowe jest puste lub kursor jest na początku tekstu.
- Jeśli klawiatura fizyczna jest podłączona przy pierwszym uruchomieniu SandFly, otwiera się samouczek klawiatury. Jeśli później otworzysz samouczek na urządzeniu z ekranem dotykowym i podłączoną klawiaturą, wybierzesz **Samouczek dotyczący obsługi dotykowej** lub **Samouczek dotyczący klawiatury**. Zobacz [](#getting-started).
