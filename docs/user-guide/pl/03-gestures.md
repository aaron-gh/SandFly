## Gesty {#gestures}

Do większości gestów możesz przypisać polecenie z listy. Żeby zmienić przypisanie, otwórz **Gesty** w ustawieniach SandFly.

Domyślne przypisania znajdziesz w [wykazie gestów](#appendix-gestures). O tym, co robią poszczególne polecenia, przeczytasz w [rozdziale o poleceniach i menu](#commands).

### Jak SandFly rozpoznaje gesty {#gestures-recognition}

Połóż palec na ekranie. Trzymaj go w miejscu albo przesuwaj powoli, a SandFly będzie odczytywał element pod palcem. To czytanie dotykiem. Szybkie przesunięcie lub stuknięcie SandFly rozpoznaje jako gest. Więcej o czytaniu dotykiem znajdziesz w [rozdziale o poruszaniu się po ekranie](#reading).

Na urządzeniach z Androidem 13 lub nowszym gesty domyślnie rozpoznaje SandFly. Jeśli wyłączysz opcję **Rozpoznawaj gesty w SandFly** w menu **Ustawienia programisty**, rozpoznawanie przejmie Android. Po zmianie wyłącz i ponownie włącz SandFly.

Gdy gesty rozpoznaje Android, ustawienia czasu na ekranie **Gesty** są niedostępne. Przestają też działać niektóre gesty SandFly.

- Pokrętło, gesty przy krawędziach i w rogach, szybki ruch dwoma palcami tam i z powrotem oraz zsuwanie i rozsuwanie palców.
- Przesunięcia z przytrzymaniem, trzyczęściowe i dwuetapowe, stuknięcie z przesunięciem, gesty z przytrzymanym palcem oraz gesty łamane dwoma palcami.
- Trzy i cztery stuknięcia jednym palcem, cztery stuknięcia trzema palcami, dwukrotne stuknięcie dwoma palcami u góry i u dołu oraz stuknięcia czterema palcami na połowie ekranu.

Gesty wykonywane co najmniej dwoma palcami wymagają Androida 11 lub nowszego.

### Stuknięcia {#gestures-taps}

Stuknij dwa razy jednym palcem, aby aktywować element, na którym jest fokus. Jeśli chcesz nacisnąć i przytrzymać ten element, po drugim stuknięciu przytrzymaj palec na ekranie. Zobacz **Kliknij dwukrotnie i przytrzymaj** w [](#gestures-timing).

Na ekranie **Gesty** nie przypiszesz własnego polecenia do tych dwóch gestów ani do zwykłego pojedynczego stuknięcia jednym palcem. W kategorii **1 palec** znajdziesz też **Kliknij trzykrotnie** i **Kliknij czterokrotnie**. Oba gesty działają w dowolnym miejscu na ekranie i domyślnie nie mają przypisań. Na zegarku te gesty są niedostępne. [Stuknięcia w rogach ekranu](#gestures-corners) mają osobne przypisania.

Dwoma, trzema i czterema palcami możesz stuknąć raz, dwa lub trzy razy. Po drugim stuknięciu możesz też przytrzymać palce na ekranie. Dwoma lub trzema palcami możesz zakończyć w ten sposób również trzy stuknięcia. Trzema palcami da się ponadto stuknąć raz i przytrzymać albo stuknąć cztery razy.

Przy niektórych gestach możesz przypisać osobne polecenie w zależności od miejsca, w którym stukasz.

- Stuknij dwukrotnie dwoma palcami, jednym w górnej części ekranu, a drugim w dolnej. Każda z tych części zajmuje jedną trzecią wysokości. W ustawieniach ten gest to **Kliknij dwukrotnie 2 palcami, u góry i u dołu**. Gdy przypiszesz mu polecenie, ma ono pierwszeństwo przed zwykłym gestem **Kliknij dwukrotnie 2 palcami**. Górna i dolna część to końce urządzenia trzymanego pionowo: w telefonie koniec z głośnikiem do rozmów i koniec z gniazdem ładowania, także gdy ekran jest obrócony poziomo.
- Gesty **Kliknij 4 palcami w górnej połowie** i **Kliknij 4 palcami w dolnej połowie** możesz ustawić osobno. Gdy jeden z nich ma przypisane polecenie, stuknięcie czterema palcami, przy którym wszystkie cztery palce są na tej połowie, uruchamia to polecenie zamiast gestu **Kliknij 4 palcami**. Stuknięcie czterema palcami na obu połowach to **Kliknij 4 palcami**.

Przy stuknięciu kilkoma palcami polecenie zwykle uruchamia się, gdy uniesiesz palce. SandFly poczeka, jeśli do tych samych stuknięć można jeszcze dodać kolejne stuknięcie, przytrzymanie albo przesunięcie i w ten sposób wykonać inny przypisany gest. Jeśli przesuniesz choćby jeden palec, SandFly przestanie traktować dotknięcie jako stuknięcie. Cztery stuknięcia trzema palcami zawsze uruchamiają polecenie od razu.

Po dwóch stuknięciach jednym palcem SandFly zwykle aktywuje element, gdy uniesiesz palec. Jeśli przypiszesz polecenie do **Kliknij trzykrotnie** lub **Kliknij czterokrotnie**, SandFly poczeka na następne stuknięcie. Jeśli go nie będzie, aktywuje element po upływie tego czasu. Po trzecim stuknięciu czeka na kolejne tylko wtedy, gdy **Kliknij czterokrotnie** ma przypisane polecenie. W rogu, w którym ustawiono gesty narożne, stuknięcia działają tak, jak opisano w [](#gestures-corners).

W opcji **Maksymalny odstęp między kliknięciami jednym palcem** ustawisz, ile czasu masz na następne stuknięcie. Zobacz [](#gestures-timing).

### Przesunięcia {#gestures-swipes}

Domyślnie szybkie przesunięcie jednym palcem w prawo przenosi fokus na następny element, a przesunięcie w lewo na poprzedni. Ruch w górę lub w dół wykonuje czynność wybraną w sterowaniu czytaniem. Możesz w ten sposób przechodzić między słowami albo zmieniać szybkość mowy. Więcej przykładów znajdziesz w [rozdziale o czytaniu ekranu](#reading).

Przesunięcie dwoma palcami przewija ekran albo uruchamia polecenie SandFly, zależnie od [ustawienia obsługi przesunięć dwoma palcami](#gestures-two-finger-swipes). Przesuwając trzy lub cztery palce, uruchamiasz polecenia SandFly.

#### Ruch tam i z powrotem oraz po linii łamanej {#gestures-two-direction}

W obu rodzajach gestów zmieniasz kierunek, cały czas dotykając ekranu jednym palcem.

- W geście tam i z powrotem po pierwszym ruchu zawracasz. Na przykład przesuń palec w górę, po czym cofnij go w dół. Gest **Przesuń w górę, a potem w dół** znajdziesz na ekranie **Gesty** w kategorii **1 palec, tam i z powrotem**.
- W geście po linii łamanej skręcasz pod kątem prostym. Na przykład przesuń palec w dół i skręć w prawo. Gest **Przesuń w dół, a potem w prawo** należy do kategorii **1 palec, linia łamana**.

Włącz **Obsługuj przesunięcia dwoma palcami w SandFly**, żeby korzystać z kategorii **Gesty kątowe 2 palcami**. Wśród ośmiu gestów jest na przykład **Przesuń 2 palcami w górę, a potem w prawo**. Polecenia do tych gestów wybierasz samodzielnie. Szybki [ruch dwoma palcami tam i z powrotem](#gestures-scrub-pinch-spread) ma osobne przypisanie.

Opcja **Rozpoznawaj przesunięcia przed uniesieniem palca** wyłącza i ukrywa gesty tam i z powrotem wykonywane jednym palcem oraz gesty łamane wykonywane jednym lub dwoma palcami. Zobacz [](#gestures-swipes-before-lift).

#### Przesunięcia trzyczęściowe {#gestures-three-part}

Przesuń palec w prawo, potem w górę i znów w prawo. Unieś go dopiero po ostatnim ruchu. To gest **Przesuń w prawo, w górę, a potem w prawo**. Możesz też zawracać, np. w geście **Przesuń w górę, w dół, a potem w górę**.

Jeśli SandFly nie rozpoznaje gestu, przesuń palec trochę dalej w każdym kierunku. SandFly stosuje ten sam próg długości co przy [geście po linii łamanej](#gestures-two-direction).

Na ekranie **Gesty** rozwiń kategorię **Przesunięcia trzyczęściowe**. Jest tam 36 kombinacji. Przypisz polecenie do tej, której chcesz używać. Włączenie opcji **Rozpoznawaj przesunięcia przed uniesieniem palca** wyłącza te gesty i ukrywa kategorię. Na zegarku przesunięcia trzyczęściowe są niedostępne.

#### Przesunięcia z przytrzymaniem {#gestures-swipe-and-hold}

Przesuń palec i zatrzymaj go na ekranie. Gdy przytrzymasz go wystarczająco długo, SandFly uruchomi polecenie, zanim uniesiesz palec. Jeżeli uniesiesz go za wcześnie, SandFly rozpozna zwykłe przesunięcie. Po wykonaniu polecenia, przy włączonym **Czytanie dotykiem po gestach wykonywanych przed uniesieniem palca**, ruch tym samym palcem eksploruje ekran, np. aplikację otwartą przez polecenie, a przy włączonym **Aktywowanie po puszczeniu** uniesienie palca aktywuje element pod nim. Jeśli polecenie otworzyło menu kołowe, palec porusza się w menu.

**Wykonuj przesunięcie i przytrzymanie po uniesieniu palca** wykonuje polecenie dopiero po uniesieniu palca po czasie przytrzymania, a do tego czasu palec niczego nie eksploruje. Ruch palcem po czasie przytrzymania nie zmienia gestu. Przełącznik jest na ekranie **Gesty** oraz w każdym profilu gestów, przy każdej aplikacji w **Gesty w aplikacjach** i w każdej regule w **Gesty na elementach**, gdzie początkowo ma wartość z ekranu **Gesty**. Przesunięcie z przytrzymaniem stosuje przełącznik profilu, aplikacji lub reguły, z której pochodzi jego polecenie. Przy poleceniu z ekranu **Gesty** lub ze skryptu decyduje używany profil gestów. Domyślnie opcja jest wyłączona.

**Czytanie dotykiem po gestach wykonywanych przed uniesieniem palca** dotyczy każdego gestu oprócz przesunięcia, który wykonuje polecenie, gdy palec nadal dotyka ekranu, np. przesunięcia z przytrzymaniem lub dwukrotnego stuknięcia z przytrzymaniem ustawionego na **Przypisane polecenie**. Gdy opcja jest włączona, ruch palcem po wykonaniu polecenia eksploruje ekran. Przesunięcie wykonywane przed uniesieniem palca, np. przy **Rozpoznawaj przesunięcia przed uniesieniem palca**, nigdy nie przechodzi w czytanie dotykiem. Gdy opcja jest wyłączona, reszta dotyku nic nie robi do uniesienia palca. Jeśli polecenie otworzyło menu kołowe, palec w obu przypadkach porusza się w menu. Przełącznik jest na tych samych ekranach co **Wykonuj przesunięcie i przytrzymanie po uniesieniu palca** i działa w tej samej kolejności. Domyślnie opcja jest włączona.

Przytrzymaniem możesz zakończyć prosty ruch, gest tam i z powrotem albo gest po linii łamanej. Na liście znajdziesz na przykład **Przesuń w prawo i przytrzymaj** oraz **Przesuń w lewo, potem w górę i przytrzymaj**. Dłuższa pauza przed zmianą kierunku może już uruchomić polecenie przypisane do pierwszego ruchu z przytrzymaniem. Krótką pauzę SandFly potraktuje jako część całego gestu.

Tych 16 gestów znajdziesz na końcu kategorii **1 palec**, **1 palec, tam i z powrotem** oraz **1 palec, linia łamana**. Każdy z nich zacznie działać po przypisaniu polecenia. W opcji **Czas przytrzymania po przesunięciu** ustawisz, jak długo trzeba trzymać palec w miejscu. Zobacz [](#gestures-timing). Na zegarku przesunięcia z przytrzymaniem są niedostępne.

#### Przesunięcia dwuetapowe {#gestures-two-stroke}

Przesuń palec w prawo. Unieś go, po czym przesuń w górę. To przykład przesunięcia dwuetapowego. To gest **Przesuń w prawo, unieś palec, następnie przesuń w górę**. W 256 dostępnych kombinacjach możesz również powtórzyć ten sam ruch albo skręcić podczas pierwszego lub drugiego przesunięcia.

Polecenia do tych gestów przypisujesz samodzielnie. Na ekranie **Gesty** kategorie zależą od tego, w którym ruchu zmieniasz kierunek.

- W kategorii **Przesunięcia dwuetapowe** jest 16 kombinacji, w których żaden z dwóch ruchów nie zmienia kierunku.
- Jeśli zmieniasz kierunek dopiero w drugim ruchu, otwórz kategorię **Przesunięcia dwuetapowe zakończone gestem tam i z powrotem lub pod kątem**. Znajdziesz tam np. **Przesuń w górę, unieś palec, następnie przesuń w prawo, a potem w dół**.
- Jeśli zmieniasz kierunek już w pierwszym ruchu, szukaj kategorii z jego nazwą, na przykład **Przesunięcia dwuetapowe zaczynające się od „Przesuń w górę, a potem w lewo”**. Przykład z tej kategorii to **Przesuń w górę, a potem w lewo, unieś palec, następnie przesuń w prawo**.

Najpierw wybierz czas w opcji **Odstęp między częściami gestu dwuetapowego**. Gdy ustawisz **Wyłączone**, kategorie znikną. SandFly liczy czas od chwili uniesienia palca po pierwszym ruchu. Zanim upłynie, zacznij drugi ruch. Dostępne wartości znajdziesz w [ustawieniach czasu](#gestures-timing).

SandFly czeka na drugi ruch tylko wtedy, gdy pierwszy rozpoczyna gest dwuetapowy z przypisanym poleceniem. Liczą się przypisania z aktualnego układu, profilu lub aplikacji. Pozostałe przesunięcia działają od razu. SandFly wykona polecenie pierwszego przesunięcia, gdy minie czas na drugi ruch albo gdy w tym czasie stukniesz, zaczniesz eksplorować ekran lub wykonasz gest kilkoma palcami.

Jeśli chcesz, żeby zwykłe przesunięcie w jednym kierunku działało od razu, wybierz kombinację, w której zawracasz lub skręcasz już w pierwszym ruchu. SandFly rozpozna ten ruch jako część kombinacji także wtedy, gdy sam w sobie nie ma przypisanego polecenia.

Opcja **Rozpoznawaj przesunięcia przed uniesieniem palca** ukrywa i wyłącza kombinacje, które w którymś z dwóch ruchów zmieniają kierunek. Na zegarku przesunięcia dwuetapowe są niedostępne.

### Pokrętło {#gestures-rotor}

Połóż dwa palce na ekranie i obróć je jak pokrętło. Jeśli obrócisz je zgodnie z ruchem wskazówek zegara, wybierzesz następną opcję sterowania czytaniem. Obróć je w drugą stronę, żeby wrócić do poprzedniej. Po wybraniu opcji przesuń jednym palcem w górę lub w dół, żeby jej użyć. Opcje sterowania czytaniem opisano w [rozdziale o poleceniach i menu](#commands).

Domyślnie jeden krok to 30 stopni, czyli jedna dwunasta obrotu. Obracaj dalej bez odrywania palców, żeby przejść o kilka pozycji. Możesz wybrać kąt od 15 do 60 stopni w opcji **Gesty** > **2 palce** > **Kąt obrotu na jeden krok pokrętła**. Zwiększ kąt, jeśli często mijasz potrzebną pozycję. Przewijanie dwoma palcami nie przestawia pokrętła.

Gestom **Obróć 2 palce zgodnie z ruchem wskazówek zegara** i **Obróć 2 palce przeciwnie do ruchu wskazówek zegara** możesz przypisać także inne polecenia.

### Ruch tam i z powrotem, zsuwanie i rozsuwanie palców {#gestures-scrub-pinch-spread}

Przesuń dwa palce szybko o około centymetr i cofnij je od razu do punktu wyjścia. Gest **Przesuń 2 palcami szybko tam i z powrotem** domyślnie cofa do poprzedniego ekranu. Gdy aplikacja obsługuje przesunięcia dwoma palcami, ruch w jednym kierunku przewija zawartość. Przy przewijaniu w bok SandFly może odczekać około pół sekundy, żeby sprawdzić, czy cofniesz palce.

W gestach **Zsuń 2 palce** i **Rozsuń 2 palce** porusz palcami o około pół centymetra w stronę środka lub na zewnątrz. Staraj się nie przesuwać obu palców razem ani ich mocno obracać. Te same gesty możesz wykonać trzema lub czterema palcami. Polecenia przypisujesz samodzielnie.

Po przypisaniu polecenia do zsunięcia lub rozsunięcia dwóch palców SandFly może chwilę wstrzymać przekazanie ruchu do aplikacji. Dzieje się tak, gdy palce bardziej się zbliżają lub oddalają, niż przesuwają razem. Jeśli aplikacja przestanie reagować na powiększanie palcami, ustaw **Zsuń 2 palce** i **Rozsuń 2 palce** na **Nieprzypisany**.

Na zegarku te gesty są niedostępne.

### Gesty od krawędzi i wzdłuż krawędzi {#gestures-edges}

Te gesty zaczynasz przy samym brzegu ekranu, na przykład na pasku stanu lub na pasku nawigacji. Żeby zmienić przypisania, przejdź do **Gesty** > **Krawędzie**. Gesty przy krawędziach są niedostępne na zegarku. Włączenie opcji **Używaj gestów nawigacyjnych Androida** wyłącza i ukrywa te gesty. Zobacz [](#gestures-android-navigation).

#### Przesuń palec od krawędzi {#gestures-edges-slide-in}

- Przesuń palec w górę od dolnej krawędzi. Po około centymetrze usłyszysz kliknięcie jak przy naciśnięciu przycisku ekranu głównego. Jeżeli wtedy uniesiesz palec, wrócisz na ekran główny. W ustawieniach ten gest to **Przesuń palcem w górę od dolnej krawędzi**. Jeżeli chcesz otworzyć ostatnio używane aplikacje, przesuń palec o około 4 cm dalej i unieś go po drugim kliknięciu. To gest **Przesuń palcem daleko w górę od dolnej krawędzi**.
- Otwórz powiadomienia gestem **Przesuń palcem w dół od lewego górnego rogu**, a szybkie ustawienia gestem **Przesuń palcem w dół od prawego górnego rogu**. W obu przypadkach unieś palec po pierwszym kliknięciu. Dłuższe warianty to **Przesuń palcem daleko w dół od lewego górnego rogu** oraz **Przesuń palcem daleko w dół od prawego górnego rogu**. Drugie kliknięcie usłyszysz w nich po przypisaniu własnego polecenia.
- Ruch od lewej krawędzi prowadź w prawo, a od prawej w lewo. Górna i dolna połowa każdej bocznej krawędzi mają po jednym krótkim i jednym długim geście. Do tej grupy należy na przykład gest **Przesuń palcem w prawo od lewej krawędzi, w górnej połowie**. Polecenia od bocznych krawędzi przypisujesz samodzielnie.

Pierwsze i drugie kliknięcie sygnalizują, że po uniesieniu palca SandFly wykona przypisane polecenie. Gdy do krótkiego gestu nic nie przypiszesz, SandFly traktuje ruch jak zwykłe przesunięcie aż do drugiego kliknięcia. Gdy pominiesz przypisanie do długiego gestu, drugiego kliknięcia nie usłyszysz. Zwykłe przesunięcie wykonasz także wtedy, gdy uniesiesz palec przed miejscem pierwszego kliknięcia.

Gdy cofniesz palec z miejsca drugiego kliknięcia do miejsca pierwszego, usłyszysz ponownie dźwięk pierwszego kliknięcia i poczujesz jedną krótką wibrację. Gdy cofniesz palec aż do krawędzi, usłyszysz dźwięk początku gestu i poczujesz dwie krótkie wibracje. Unieś palec przy krawędzi, aby anulować gest.

SandFly odtwarza coraz wyższe dźwięki przy dotknięciu krawędzi, przy pierwszym kliknięciu i przy drugim. Dźwięki i towarzyszące im wibracje możesz wyłączyć w **Dźwięk i wibracje** > **Poszczególne dźwięki i wibracje**. Więcej informacji znajdziesz w [rozdziale o dźwiękach i wibracjach](#sound).

Zacznij przy krawędzi i przesuń palec do miejsca pierwszego kliknięcia w ciągu około pół sekundy. Jeśli zaczniesz za daleko od brzegu albo wykonasz ruch zbyt wolno, SandFly rozpozna zwykłe przesunięcie lub rozpocznie czytanie dotykiem. Czytanie dotykiem zaczyna się też wtedy, gdy przytrzymasz palec nieruchomo przy krawędzi przez 0,2 sekundy.

Jeśli zaczniesz w rogu, kierunek ruchu zdecyduje, który gest rozpozna SandFly. Gdy ruch pasuje do dwóch gestów, pierwszeństwo mają górna i dolna krawędź oraz ruch od krawędzi w głąb ekranu.

#### Przesuń palec wzdłuż krawędzi {#gestures-edges-slide-along}

Dotknij brzegu i prowadź palec wzdłuż niego. Na bocznej krawędzi przesuń palec w górę albo w dół, a na górnej lub dolnej w lewo albo w prawo. Tak wykonasz na przykład gest **Przesuń palcem w górę wzdłuż lewej krawędzi**.

Przed uniesieniem palca przesuń go przynajmniej tak daleko, jak do pierwszego kliknięcia w geście od krawędzi. Gestom wzdłuż brzegu nie towarzyszą dźwięki ani wibracje krawędzi. Każdy z tych gestów zacznie działać po przypisaniu polecenia.

#### Przewijaj wzdłuż krawędzi {#gestures-edges-scroll}

Aby przewijać ekran jednym palcem, otwórz **Gesty** > **Krawędzie** i włącz opcję dla krawędzi, której chcesz używać. Początkowo wszystkie cztery są wyłączone.

- **Przewijaj jednym palcem wzdłuż lewej krawędzi**
- **Przewijaj jednym palcem wzdłuż prawej krawędzi**
- **Przewijaj jednym palcem wzdłuż górnej krawędzi**
- **Przewijaj jednym palcem wzdłuż dolnej krawędzi**

Przesuwaj palec wzdłuż wybranej krawędzi. Po bokach przewijasz w pionie, a przy górnym i dolnym brzegu w poziomie. Zawartość przesuwa się za palcem tak jak przy przewijaniu dwoma palcami.

Przewijanie zastępuje przypisane gesty wzdłuż wybranej krawędzi. Polecenia wciąż możesz wywołać ruchem od krawędzi w głąb ekranu oraz przesunięciem w górę lub w dół od rogu.

#### Menu krawędzi {#gestures-edge-menus}

Lewa, prawa, górna i dolna krawędź mogą być menu poleceń. Aby skonfigurować menu krawędzi:

1. Otwórz **Gesty** > **Krawędzie** > **Menu lewej krawędzi**, **Menu prawej krawędzi**, **Menu górnej krawędzi** lub **Menu dolnej krawędzi**.
2. Włącz **Używaj lewej krawędzi jako menu** lub przełącznik danej krawędzi.
3. Wybierz **Dodaj polecenie** i wybierz polecenie z tej samej listy co dla gestów. Polecenia, które już są w menu, nie są wyświetlane. Lista pozostaje otwarta, więc możesz wybrać kolejne polecenia. Na koniec wróć. Menu mieści do 20 poleceń.

Każde polecenie ma czynności **Zmień polecenie**, **Przenieś w górę**, **Przenieś w dół**, **Przenieś na początek**, **Przenieś na koniec**, **Przenieś przed…** i **Usuń**. **Przenieś przed…** wyświetla pozostałe pozycje menu i przenosi polecenie tuż przed wybraną. Po przeniesieniu SandFly podaje nową pozycję, np. „Pozycja 1 z 15”.

Aby użyć menu, zacznij przy samym brzegu i przesuwaj palec wzdłuż niego: w górę lub w dół przy lewej i prawej krawędzi, w lewo lub w prawo przy górnej i dolnej. Polecenia dzielą długość krawędzi na równe części, od góry lub od lewej, więc każde polecenie jest zawsze w tym samym miejscu. Gdy palec dotrze do polecenia, SandFly odtwarza tyknięcie i odczytuje nazwę polecenia. Uniesienie palca wykonuje polecenie pod palcem. Polecenia zmieniające profil lub otwierające aplikację zaczynają się od nazwy, np. „Hiszpański, profil głosowy” lub „Gmail”, a polecenia list stron internetowych pomijają słowo „Pokaż”, np. „Lista linków”. Gdy odsuniesz palec od brzegu na więcej niż trzykrotność szerokości krawędzi i co najmniej 1,5 cm, SandFly odczytuje „Anuluj”, a uniesienie palca w tym miejscu nic nie wykonuje. Powrót do krawędzi przywraca polecenia.

Menu lewej i prawej krawędzi zaczynają się z dala od rogów, które należą do górnej i dolnej krawędzi. Menu górnej i dolnej krawędzi obejmują całą ich długość, także rogi.

Gdy krawędź jest menu, gesty wzdłuż niej i przewijanie wzdłuż niej nie działają. Gesty od tej krawędzi w głąb ekranu nadal działają, chyba że menu działa od krawędzi w głąb ekranu, jak opisano poniżej. Ruch rozpoczęty na klawiaturze nie otwiera menu, więc klawisze przy krawędzi działają jak zwykle, także przy menu dolnej krawędzi.

Aby zamiast tego przesuwać palec od krawędzi w głąb ekranu, włącz **Przesuwaj od krawędzi w głąb ekranu** na tym samym ekranie. Możesz to zmienić także wtedy, gdy krawędź jest menu. Każda krawędź ma własny przełącznik, domyślnie wyłączony. Zacznij przy samym brzegu i przesuwaj palec w stronę środka ekranu. Menu zaczyna się w odległości pierwszego kliknięcia, a polecenia dzielą na równe części pozostałą szerokość ekranu (przy górnej i dolnej krawędzi wysokość), od odległości pierwszego kliknięcia do przeciwległej krawędzi ekranu, więc każde polecenie jest zawsze w tym samym miejscu. Cofanie palca w stronę krawędzi przechodzi z powrotem przez polecenia. Gdy przesuniesz palec w poprzek ruchu o więcej niż trzykrotność szerokości krawędzi i co najmniej 1,5 cm, SandFly odczytuje „Anuluj”, a uniesienie palca w tym miejscu nic nie wykonuje. Powrót przywraca polecenia. Menu zastępuje wtedy gesty od tej krawędzi, także od jej rogów, oraz gesty i skrypty, które ich używają, np. ekran główny i przegląd od dolnej krawędzi lub panel powiadomień od górnej. W rogu gest od bocznej krawędzi z przypisanym poleceniem ma pierwszeństwo przed menu wzdłuż górnej lub dolnej krawędzi. Gesty wzdłuż krawędzi i przewijanie wzdłuż niej znów działają. Jeśli włączono przewijanie wzdłuż tej krawędzi, ruch od krawędzi, który na początku odchyla się wzdłuż niej, przewija zawartość.

#### Podziel menu bocznej krawędzi na połowy {#gestures-edge-menu-halves}

Menu lewej i prawej krawędzi można podzielić na górną i dolną połowę, każdą z własnymi poleceniami:

1. Otwórz **Gesty** > **Krawędzie** > **Menu lewej krawędzi** lub **Menu prawej krawędzi**.
2. Włącz **Podziel na górną i dolną połowę**. Możesz to zmienić także wtedy, gdy krawędź jest menu.

Ekran pokazuje wtedy **Górna połowa** i **Dolna połowa**, każdą z jej poleceniami i podmenu oraz pozycjami **Dodaj polecenie** i **Dodaj podmenu**. Polecenia, które menu miało wcześniej, trafiają do górnej połowy. Każda połowa mieści do 20 pozycji. Po wyłączeniu przełącznika dolna połowa zostaje zachowana, ale używana jest tylko górna.

Przy włączonym **Przesuwaj od krawędzi w głąb ekranu** ruch od górnej połowy krawędzi przechodzi przez polecenia górnej połowy, a ruch od dolnej połowy przez polecenia dolnej. Ruch od połowy bez poleceń jest gestem od krawędzi, np. **Przesuń palcem w prawo od lewej krawędzi, w dolnej połowie**. Przy wyłączonym **Przesuwaj od krawędzi w głąb ekranu** polecenia górnej połowy dzielą na równe części górną połowę krawędzi, a polecenia dolnej połowy dolną. Ruch wzdłuż krawędzi przechodzi z jednej połowy do drugiej.

**Dodaj do menu krawędzi** na ekranie polecenia pokazuje połowy osobno, np. **Menu lewej krawędzi** > **Górna połowa**. Podmenu otwarte z dowolnej połowy lub z drugiej krawędzi zajmuje całą krawędź, dopóki krawędź nie wróci do własnego menu.

#### Podmenu krawędzi {#gestures-edge-submenus}

Menu krawędzi może zawierać podmenu, a podmenu może zawierać polecenia i kolejne podmenu. Na ekranie menu wybierz **Dodaj podmenu** i wpisz nazwę. Podmenu mieści do 20 pozycji i zajmuje jedną z 20 pozycji menu, w którym się znajduje. Każde podmenu ma czynności **Otwórz**, te same czynności przenoszenia co polecenie, **Zmień nazwę** i **Usuń**. Ekran podmenu zawiera **Otwieraj na drugiej krawędzi** (domyślnie wyłączone), **Dodaj polecenie**, **Dodaj podmenu**, **Zmień nazwę** i **Usuń**.

SandFly odczytuje podmenu ze słowem „Menu” przed nazwą, np. „Menu: Multimedia”. Uniesienie palca na podmenu otwiera je:

- Przy wyłączonym **Otwieraj na drugiej krawędzi** pozycje podmenu zastępują pozycje na tej samej krawędzi.
- Przy włączonym **Otwieraj na drugiej krawędzi** pozycje podmenu trafiają na przeciwległą krawędź: prawą zamiast lewej, dolną zamiast górnej i odwrotnie. Ta krawędź pokazuje je także wtedy, gdy nie jest menu. Krawędź, na której wybrano podmenu, zachowuje swoje pozycje.

SandFly odczytuje wtedy podmenu i jego krawędź, np. „Menu: Multimedia, prawa krawędź”. Pozycje dzielą krawędź tak samo jak polecenia menu i działają wzdłuż krawędzi lub od krawędzi w głąb ekranu, tak jak menu, z którego otwarto podmenu. Uniesienie palca na poleceniu wykonuje je, a obie krawędzie wracają do własnych menu. Uniesienie palca tam, gdzie SandFly odczytuje „Anuluj”, przywraca na tej krawędzi poprzednie menu i odczytuje jego nazwę. Każde inne dotknięcie, np. przesunięcie lub czytanie dotykiem, zamyka wszystkie otwarte podmenu. Podmenu bez poleceń jest pomijane w menu.

#### Ustawienia krawędzi {#gestures-edge-settings}

W kategorii **Krawędzie** na ekranie **Gesty** możesz dostosować odległości i zdecydować, co usłyszysz przy kliknięciach.

- Zmień **Szerokość strefy przy krawędzi**, jeśli chcesz rozpoczynać gest dalej od brzegu. Możesz ustawić od 0,2 do 2 cm. Domyślnie jest to 0,5 cm.
- **Odległość do pierwszego sygnału kliknięcia** to droga, którą musi pokonać palec od krawędzi albo wzdłuż niej. Możesz ustawić od 0,5 do 2 cm. Domyślnie jest to 1 cm.
- **Odległość między pierwszym a drugim sygnałem kliknięcia** to droga, o którą przesuwasz palec dalej, żeby wykonać długi gest. Możesz ustawić od 1 do 5 cm. Domyślnie są to 4 cm.
- Włącz **Odczytuj polecenie przy każdym kliknięciu**, jeśli chcesz usłyszeć, jakie polecenie uruchomi się po uniesieniu palca. Opcja jest domyślnie wyłączona.

### Gesty w rogach ekranu {#gestures-corners}

Wybierz **Gesty** > **Rogi**, aby przypisać polecenia do stuknięć w rogach ekranu. W każdym rogu możesz stuknąć jednym palcem raz, dwa lub trzy razy. Po drugim albo trzecim stuknięciu możesz też przytrzymać palec. To pięć gestów na róg, w tym na przykład **Kliknij dwukrotnie lewy górny róg**. SandFly domyślnie nie przypisuje im poleceń. Włączenie opcji **Używaj gestów nawigacyjnych Androida** wyłącza i ukrywa te gesty. Zobacz [](#gestures-android-navigation).

Róg bez przypisanych poleceń działa jak zwykle. W rogu z przypisanym poleceniem stuknięcia, których SandFly nie używa, są zwykłymi stuknięciami: dwukrotne stuknięcie nadal aktywuje element. Po drugim stuknięciu SandFly czeka na następne tylko wtedy, gdy w tym rogu jest przypisane polecenie do trzech stuknięć.

Jeśli przesuniesz palec lub dołożysz drugi, SandFly obsłuży dotyk jak zwykle. Tak samo zareaguje, jeśli zatrzymasz palec na ekranie, a w tym rogu nie ma przypisania do gestu z przytrzymaniem. Z rogu możesz więc rozpocząć przesunięcie lub gest od krawędzi. SandFly rozpoznaje stuknięcia w rogach tylko poza obszarem klawiatury ekranowej.

- **Rozmiar strefy w rogu** określa długość boku kwadratu, w którym działają gesty. Do wyboru masz od 0,5 do 2 cm. Domyślna wartość to **Jak szerokość strefy przy krawędzi**, czyli co najmniej 0,5 cm.
- **Limit czasu kliknięcia rogu** określa, po jakim czasie SandFly uzna dotknięcie za przytrzymanie. Możesz ustawić od 0,15 do 0,5 sekundy. Wartość domyślna to **Domyślne ustawienie systemu**. Stuknięcie, którego gest z przytrzymaniem ma przypisane polecenie, staje się tym przytrzymaniem po czasie z opcji **Czas przytrzymania po stuknięciu**, jeśli ten czas jest krótszy.

Na zegarku te gesty są niedostępne.

### Stuknięcie, a potem przesunięcie {#gestures-tap-then-swipe}

Kategoria **Kliknięcie, a potem przesunięcie** zawiera gesty, w których stukasz raz, dwa lub trzy razy dwoma, trzema lub czterema palcami, a potem przesuwasz tyle samo palców, np. **Kliknij dwukrotnie 2 palcami, a potem przesuń nimi w górę**. Są one w kategoriach **2 palce**, **3 palce** i **4 palce** wewnątrz niej. Jej kategoria **Kliknięcie 2 palcami, przesunięcie 1 palcem** zawiera gesty, w których stukasz dwoma palcami, a potem przesuwasz jednym, np. **Kliknij 2 palcami, a potem przesuń 1 palcem w górę**. Domyślnie te gesty nie mają przypisanych poleceń.

Zacznij przesunięcie przy następnym dotknięciu ekranu. Masz na to 0,25 sekundy od ostatniego stuknięcia. Gdy kombinacja ma przypisane polecenie, SandFly czeka po stuknięciach, żeby sprawdzić, czy wykonasz też przesunięcie. Na zegarku te gesty są niedostępne.

### Gesty z przytrzymanym palcem {#gestures-hold}

W geście z przytrzymanym palcem jeden palec spoczywa na ekranie, a inne palce stukają lub przesuwają, np. **Przytrzymaj palec i przesuń 1 palcem w prawo**. Przytrzymany palec pozostaje na ekranie, więc gest można powtarzać: przytrzymaj jeden palec, przesuń drugim w prawo i jeszcze raz w prawo. Kategoria **Przytrzymanie, potem gest** zawiera te gesty w kategoriach **1 palec**, **2 palce**, **3 palce**, **Krawędzie** i **Rogi**:

- 1, 2 lub 3 palcami: stuknięcie, dwukrotne i trzykrotne stuknięcie, przesunięcia w górę, w dół, w lewo i w prawo oraz przesunięcia tam i z powrotem i po linii łamanej, np. **Przytrzymaj palec i przesuń 2 palcami w górę, a potem w lewo**.
- 2 palcami: **Przytrzymaj palec i obróć 2 palce zgodnie z ruchem wskazówek zegara** oraz **Przytrzymaj palec i obróć 2 palce przeciwnie do ruchu wskazówek zegara**. Dwa palce obracają się wokół siebie, tak jak przy pokrętle. Pierwszy krok następuje po obrocie o 20 stopni, a każdy następny po kącie z opcji **Kąt obrotu na jeden krok pokrętła**, dopóki palce dotykają ekranu.
- Krawędzie: przesunięcie od każdej krawędzi i wzdłuż każdej krawędzi, np. **Przytrzymaj palec i przesuń palcem w górę od dolnej krawędzi** i **Przytrzymaj palec i przesuń palcem w dół wzdłuż prawej krawędzi**. Przesunięcie zaczyna się w strefie krawędzi. Zobacz [](#gestures-edge-settings).
- Rogi: stuknięcie, dwukrotne i trzykrotne stuknięcie w każdym rogu, np. **Przytrzymaj palec i kliknij lewy górny róg**. Rozmiar rogu jest taki sam jak w gestach w rogach.

Domyślnie te gesty nie mają przypisanych poleceń. SandFly rozpoznaje je tylko wtedy, gdy któryś z nich ma przypisane polecenie, i tylko wtedy, gdy przytrzymany palec dotyka ekranu poza klawiaturą, bez przesunięcia, przez czas z opcji **Maksymalny odstęp między kliknięciami jednym palcem** plus 0,05 sekundy (domyślnie 0,3 sekundy), zanim ekranu dotknie następny palec. Gest jest wykonywany, gdy jego palce się uniosą. Dopóki pozostałe palce dotykają ekranu, a po wykonaniu gestu dopóki przytrzymany palec nie przesunie się o około 1 cm, przytrzymany palec nie przenosi fokusu ułatwień dostępu, a jego uniesienie niczego nie aktywuje.

Każdy z tych gestów może mieć też polecenie dla palca przytrzymanego w jednej połowie lub ćwiartce ekranu, w kategoriach **Przytrzymanie w górnej połowie, potem gest**, **Przytrzymanie w dolnej połowie, potem gest**, **Przytrzymanie w lewej połowie, potem gest**, **Przytrzymanie w prawej połowie, potem gest**, **Przytrzymanie w lewej górnej ćwiartce, potem gest**, **Przytrzymanie w prawej górnej ćwiartce, potem gest**, **Przytrzymanie w lewej dolnej ćwiartce, potem gest** i **Przytrzymanie w prawej dolnej ćwiartce, potem gest**, np. **Przytrzymaj palec w górnej połowie i przesuń 1 palcem w prawo**. Decyduje miejsce przytrzymanego palca w chwili, gdy ekranu dotkną pozostałe palce. Najpierw wykonywane jest polecenie jego ćwiartki. Jeśli go nie ma, polecenie jego górnej lub dolnej połowy, potem lewej lub prawej połowy, a na końcu polecenie z kategorii **Przytrzymanie, potem gest**.

Stuknięcie jednym palcem jest stuknięciem dzielonym, które aktywuje element pod przytrzymanym palcem, chyba że **Przytrzymaj palec i kliknij 1 palcem** ma przypisane polecenie. Na zegarku te gesty są niedostępne.

Aby ćwiczyć gesty z przytrzymanym palcem, użyj grup **Przytrzymanie, potem gest** i **Przytrzymanie w połowie lub ćwiartce, potem gest** w trenerze gestów albo pozycji **Wypróbuj gest** na liście poleceń gestu z przytrzymanym palcem. Zobacz [](#gestures-trainer).

### Stuknięcia w tył urządzenia {#gestures-back-tap}

Stuknij palcem w tył telefonu dwa, trzy lub cztery razy. Żeby ustawić, co ma się wtedy wydarzyć, przejdź do **Gesty** > **Stuknięcie w tył urządzenia**. Polecenia do tych trzech gestów przypisujesz samodzielnie.

- **Stuknij dwukrotnie w tył urządzenia**
- **Stuknij trzykrotnie w tył urządzenia**
- **Stuknij czterokrotnie w tył urządzenia**

SandFly wykrywa stuknięcia akcelerometrem, gdy któryś z tych gestów ma przypisane polecenie lub używa go uruchomiony skrypt. Wykrywanie działa przy włączonym ekranie i wyłącza się po wstrzymaniu SandFly. Gdy stukasz w obudowę, nie dotykaj ekranu. Z tych gestów możesz korzystać także przy włączonej [blokadzie dotyku](#touch). Są niedostępne na zegarkach i telewizorach.

Opcja **Czułość stuknięcia w tył urządzenia** ma domyślną wartość **Średni**. Przy wartości **Niska** trzeba stukać najmocniej, a po wybraniu **Wysoka** wystarczą najlżejsze stuknięcia. Zwiększ czułość, jeśli SandFly pomija stuknięcia. Zmniejsz ją, jeśli polecenia uruchamiają się przy odkładaniu lub przenoszeniu telefonu. To jedno ustawienie dla wszystkich stuknięć w tył urządzenia. Jest też widoczne w kategorii **Stuknięcie w tył urządzenia** każdego profilu gestów oraz na ekranie aplikacji w **Gesty w aplikacjach** lub reguły w **Gesty na elementach**, która ma stuknięcie w tył urządzenia.

Po dwukrotnym stuknięciu SandFly czeka na kolejne tylko wtedy, gdy trzy lub cztery stuknięcia mają przypisane polecenie lub używa ich uruchomiony skrypt. Jeśli korzystasz tylko z dwóch stuknięć, polecenie uruchomi się szybciej, gdy pozostałe gesty zostawisz bez przypisań. Po trzech stuknięciach SandFly czeka tylko, gdy przypiszesz gest z czterema.

### Potrząśnięcie urządzeniem {#gestures-shake}

Aby ustawić polecenie, przejdź do **Gesty** > **Potrząśnięcie** i wybierz gest **Potrząśnij**. Domyślnie jest nieprzypisany.

Szybko porusz telefonem tam i z powrotem. SandFly rozpozna potrząśnięcie, jeśli wykonasz przynajmniej dwa ruchy w każdą stronę w ciągu około dwóch trzecich sekundy. Dłuższe potrząsanie uruchomi polecenie tylko raz. Aby je powtórzyć, najpierw zatrzymaj telefon na chwilę.

Jeśli gest ma przypisane polecenie lub używa go uruchomiony skrypt, SandFly wykrywa ruch akcelerometrem przy włączonym ekranie. Wstrzymanie SandFly wyłącza wykrywanie. Potrząśnięcie działa także przy blokadzie dotyku. Na zegarkach i telewizorach jest niedostępne.

Opcja **Czułość potrząśnięcia** ma domyślną wartość **Średni**. Ustawienie **Niska** wymaga najsilniejszego potrząśnięcia. Po wybraniu **Wysoka** SandFly rozpozna też lekki ruch. To jedno ustawienie dla wszystkich potrząśnięć. Jest też widoczne w kategorii **Potrząśnięcie** każdego profilu gestów oraz na ekranie aplikacji w **Gesty w aplikacjach** lub reguły w **Gesty na elementach**, która ma gest **Potrząśnij**.

### Gesty na czytniku linii papilarnych {#gestures-fingerprint}

Kategoria **Gesty związane z odciskiem palca** pojawia się wtedy, gdy telefon przekazuje SandFly przesunięcia po czytniku linii papilarnych. Znajdziesz w niej cztery gesty.

- **Przesuń palcem w górę po czytniku linii papilarnych**
- **Przesuń palcem w dół po czytniku linii papilarnych**
- **Przesuń palcem w lewo po czytniku linii papilarnych**
- **Przesuń palcem w prawo po czytniku linii papilarnych**

Przypisania tych gestów obowiązują we wszystkich profilach gestów.

### Ustawienia gestów {#gestures-screen}

Ekran **Gesty** w ustawieniach SandFly zawiera, od góry:

- **Szukaj**: pole, które pozostaje u góry podczas przewijania listy. W trakcie pisania zamiast listy ekranu pokazuje gesty, które mają każde wpisane słowo w nazwie lub w nazwie przypisanego polecenia, a SandFly podaje liczbę wyników. Wybranie gestu otwiera jego listę poleceń. Wyczyść pole, aby znów zobaczyć listę ekranu. Zobacz [](#getting-started-search).
- **Wykonaj gest** otwiera listę poleceń wykonanego gestu. Zobacz [](#gestures-perform).
- **Ćwiczenie gestów** otwiera stronę, na której SandFly podaje działanie każdego wykonanego gestu. Zobacz [](#gestures-practice).
- **Trener gestów**: zobacz [](#gestures-trainer).
- **Resetowanie ustawień gestów**: zobacz [](#gestures-reset).
- **Eksportuj do pliku** i **Importuj z pliku**: zobacz [](#gestures-files).
- **Układ gestów** i **Obsługuj przesunięcia dwoma palcami w SandFly**: zobacz [](#gestures-layout) i [](#gestures-two-finger-swipes).
- Ustawienia czasu: zobacz [](#gestures-timing).
- **Rozpoznawaj przesunięcia przed uniesieniem palca**: zobacz [](#gestures-swipes-before-lift).
- **Używaj gestów nawigacyjnych Androida**: zobacz [](#gestures-android-navigation).
- **Odbijaj gesty w językach pisanych od prawej do lewej**: zobacz [](#gestures-mirror-rtl).
- **Gesty w aplikacjach**, **Gesty na elementach**, **Profile gestów**, **Kolejność gestów**, **Szybkie zadania** i **Skróty aplikacji**: zobacz [](#gestures-in-apps), [](#gestures-on-items), [](#gestures-profiles), [](#gestures-order), [](#gestures-quick-tasks) i [](#gestures-app-shortcuts).
- Kategorie gestów: **1 palec**, **1 palec, tam i z powrotem**, **1 palec, linia łamana**, **Krawędzie**, **Rogi**, **2 palce**, **Gesty kątowe 2 palcami**, **3 palce**, **4 palce**, **Kliknięcie, a potem przesunięcie** (z kategoriami **2 palce**, **3 palce**, **4 palce** i **Kliknięcie 2 palcami, przesunięcie 1 palcem**), **Przytrzymanie, potem gest** i kategoria „Przytrzymanie w…, potem gest” dla każdej połowy i ćwiartki ekranu (każda z kategoriami **1 palec**, **2 palce**, **3 palce**, **Krawędzie** i **Rogi**), **Gesty związane z odciskiem palca**, **Stuknięcie w tył urządzenia**, **Potrząśnięcie**, **Przesunięcia trzyczęściowe**, **Przesunięcia dwuetapowe**, **Przesunięcia dwuetapowe zakończone gestem tam i z powrotem lub pod kątem** oraz kategoria „Przesunięcia dwuetapowe zaczynające się od…” dla każdego przesunięcia tam i z powrotem i po linii łamanej.

Kategorie są zwinięte przy każdym otwarciu ekranu. Aktywuj kategorię, aby ją rozwinąć. Przy każdym geście w kategorii widać przypisane polecenie. Po powrocie z listy poleceń gestu, także otwartej przez **Wykonaj gest**, kategoria gestu jest rozwinięta, a fokus jest na geście. Po powrocie do gestów znalezionych przez **Szukaj** fokus jest na wybranym geście.

Na zegarku ekran zawiera też opcję **Zarezerwuj gesty dla funkcji Zegarek z wibracją**. Zobacz [](#devices).

#### Wybierz gest, wykonując go {#gestures-perform}

**Wykonaj gest** pozwala wybrać gest przez wykonanie go zamiast szukania na liście. Ta pozycja jest na początku tych list i ekranów:

- **Wybierz gest** i **Wybierz gest Szybkich zadań** na ekranie polecenia w **Polecenia**. SandFly pyta wtedy, czy przypisać gest albo zastąpić polecenie, które gest uruchamia. Zobacz [](#commands-assign).
- **Wybierz gest** na ekranie reguły w **Gesty na elementach**. Otwiera się wtedy lista kategorii poleceń z nazwą gestu w tytule. Zobacz [](#gestures-on-items).
- Ekran **Gesty**, ekran profilu gestów, ekran aplikacji w **Gesty w aplikacjach** oraz **Gesty** > **Szybkie zadania**. Otwiera się wtedy lista poleceń gestu.
- **Gest** w sekcji **Domyślne przypisania po udostępnieniu** na ekranie polecenia zbudowanego skryptu. SandFly pyta wtedy, czy ustawić go jako domyślny gest. Zobacz [](#scripts-builder-commands).

Po wybraniu **Wykonaj gest** otwiera się okno **Wykonaj gest**. Wykonaj gest. Jego polecenie nie jest wykonywane.

Gest, którego nie ma na liście, również nie wykonuje polecenia. SandFly odczytuje „Nie można przypisać:” i nazwę gestu, po czym czeka na następny gest. Dwukrotne stuknięcie aktywuje jak zwykle, więc możesz aktywować **Anuluj**. Okno zamyka się po 10 sekundach bez gestu, a SandFly odczytuje „Brak gestu w ciągu 10 s”. Zamyka się także po wybraniu **Anuluj**, po naciśnięciu przycisku Wstecz, gdy na wierzchu pojawi się inne okno lub gdy ekran się wyłączy.

Gdy okno jest otwarte, SandFly rozpoznaje każdy gest z listy, także bez przypisanego polecenia, np. gesty od krawędzi, zsuwanie palców, przesunięcia z przytrzymaniem, stuknięcia w tył urządzenia i potrząśnięcie. **Kliknij 4 palcami w górnej połowie**, **Kliknij 4 palcami w dolnej połowie** i **Kliknij dwukrotnie 2 palcami, u góry i u dołu** są rozpoznawane tylko wtedy, gdy mają przypisane polecenie. W przeciwnym razie są stuknięciem czterema palcami i dwukrotnym stuknięciem dwoma palcami. Przesunięć dwoma palcami, gdy przewijają aplikację, nie można tu wykonać. Wybierz je z listy. Gesty na czytniku linii papilarnych są rozpoznawane tylko wtedy, gdy któryś z nich ma przypisane polecenie. Na krawędzi, która jest menu krawędzi, otwiera się menu i nic nie zostaje wybrane.

**Wykonaj gest** jest dostępne tylko przy włączonym SandFly.

#### Układ gestów {#gestures-layout}

W ustawieniach **Gesty** wybierz **Układ gestów**. Dostępne są trzy zestawy przypisań.

- **Gesty SandFly** to układ domyślny.
- **Gesty VoiceOver** działają podobnie do gestów czytnika na iPhonie. Stuknięcie dwoma palcami wstrzymuje mowę. Stuknięcie dwa razy dwoma palcami uruchamia **Dyktuj, odtwórz lub wstrzymaj multimedia**. Przesuń trzema palcami, żeby przewinąć ekran. Gdy stukniesz trzema palcami, SandFly wykona polecenie **Odczytaj pozycję**. Gesty, których nie ma w VoiceOver, mają wartość **Nieprzypisany** i możesz ustawić je samodzielnie.
- **Gesty BlackBerry** działają podobnie do gestów BlackBerry 10 Screen Reader (BlackBerry 10 OS 10.3). Nie wszystkie gesty są takie same. Przesunięcia w prawo i w lewo przechodzą według ustawienia nawigacji, a przesunięcia w górę i w dół wybierają następne lub poprzednie ustawienie nawigacji, na przykład znaki, słowa lub wiersze. Przesunięcie w dół, a potem w lewo wstrzymuje mowę. Przesunięcie w dół, a potem w prawo uruchamia szybkie zadania. Przesunięcie w dół, a potem w górę odczytuje godzinę i datę, a przesunięcie w górę, a potem w dół odczytuje stan urządzenia. Stuknięcie dwoma palcami odczytuje tytuł ekranu. Stuknięcie dwa razy dwoma palcami uruchamia **Dyktuj, odtwórz lub wstrzymaj multimedia**, które odbiera i kończy połączenia, a stuknięcie dwa razy dwoma palcami z przytrzymaniem kończy połączenie. Przesunięcia dwoma palcami w górę i w dół przewijają wstecz i do przodu, a przesunięcie dwoma palcami w dół, a potem w lewo włącza lub wyłącza mowę. Przesunięcie trzema palcami w dół czyta od góry, a przesunięcia trzema palcami w prawo i w lewo przewijają w lewo i w prawo. **Przesuń palcem w dół od lewego górnego rogu** i **Przesuń palcem w dół od prawego górnego rogu** otwierają szybkie ustawienia, a długie przesunięcia otwierają powiadomienia. Gesty, których nie ma w BlackBerry 10 Screen Reader, mają wartość **Nieprzypisany** i możesz ustawić je samodzielnie. Zobacz [](#gestures-quick-tasks). Te gesty mogą być nieznane, jeśli nie używałeś BlackBerry 10, dlatego ich wybór otwiera okno **Używać gestów BlackBerry?**. Wybierz **Używaj**, aby potwierdzić. Tego układu nie ma w oknie **Wybierz gesty**.

Przy pierwszym uruchomieniu SandFly wybierasz układ w oknie **Wybierz gesty**. SandFly zapisuje zmiany osobno dla każdego układu. Jeśli później wrócisz do poprzedniego, odzyskasz jego przypisania. Gesty ustawione dla aplikacji i profile gestów działają we wszystkich układach.

Przełączenie układu zmienia też ustawienie **Obsługuj przesunięcia dwoma palcami w SandFly**. Układy **Gesty VoiceOver** i **Gesty BlackBerry** włączają tę opcję, a **Gesty SandFly** ją wyłącza. W układach **Gesty VoiceOver** i **Gesty BlackBerry** polecenie **Ekran główny** na ekranie blokady wysyła przesunięcie w górę. Odblokowuje to telefon albo wyświetla pole kodu PIN, wzoru lub hasła.

#### Szybkie zadania {#gestures-quick-tasks}

Polecenie **Szybkie zadania** działa podobnie do trybu Quick Tasks w BlackBerry 10 Screen Reader. SandFly odczytuje „Szybkie zadania”, a przez 3 sekundy poniższe gesty uruchamiają podane polecenia.

| Gest | Polecenie |
| --- | --- |
| Przesunięcie w górę, przesunięcie w dół | Zwiększ głośność, Zmniejsz głośność |
| Przesunięcie w prawo, przesunięcie w lewo | Zwiększ szybkość mowy, Zmniejsz szybkość mowy |
| Przesunięcie dwoma palcami w górę | Powtórz ostatnią wypowiedź |
| Przesunięcie dwoma palcami w dół | Przeliteruj ostatnią wypowiedź |
| Stuknięcie dwoma palcami | Ukryj lub pokaż ekran |

Każdy z tych gestów wydłuża czas o kolejne 3 sekundy. Inny gest kończy szybkie zadania i uruchamia własne polecenie. Po upływie czasu SandFly odtwarza dźwięk **Zakończenie Szybkich zadań**, a telefon wibruje. W układzie **Gesty BlackBerry** szybkie zadania uruchamia przesunięcie w dół, a potem w prawo. W innych układach przypisz polecenie na ekranie **Gesty**. Na ekranie **Polecenia** znajdziesz je w grupie **SandFly**.

**Gesty** > **Szybkie zadania** pokazuje gesty w kategoriach ekranu **Gesty** oprócz stuknięć w tył urządzenia, potrząśnięcia i gestów na czytniku linii papilarnych. Przesunięcia dwoma palcami i gesty z kategorii **Gesty kątowe 2 palcami** są widoczne także przy wyłączonym **Obsługuj przesunięcia dwoma palcami w SandFly**. Aktywuj gest, aby wybrać jego polecenie w szybkich zadaniach, albo użyj **Wykonaj gest** u góry ekranu. Zobacz [](#gestures-perform). **Poza Szybkimi zadaniami**, na początku listy, usuwa gest z szybkich zadań. **Nieprzypisany** sprawia, że gest nic nie robi, gdy działają szybkie zadania. **Przywróć domyślne Szybkie zadania** przywraca domyślne gesty. Aby wybrać gesty szybkich zadań dla jednego polecenia, użyj grupy **Szybkie zadania** na ekranie polecenia w **Polecenia**. Zobacz [](#commands-assign). Gdy działają szybkie zadania z przesunięciem dwoma palcami lub gestem z kategorii **Gesty kątowe 2 palcami**, SandFly przejmuje przesunięcia dwoma palcami, także przy wyłączonym **Obsługuj przesunięcia dwoma palcami w SandFly**. Przesunięcie dwoma palcami spoza szybkich zadań kończy je, tak jak inne gesty. Zobacz [](#gestures-two-finger-swipes).

#### Obsługa przesunięć dwoma palcami w SandFly {#gestures-two-finger-swipes}

Gdy opcja **Obsługuj przesunięcia dwoma palcami w SandFly** jest wyłączona, przesunięcia dwoma palcami trafiają do aplikacji, która je przewija, a przy czterech przesunięciach dwoma palcami na ekranie **Gesty** widać „nie można dostosować”, chyba że działają szybkie zadania z przesunięciem dwoma palcami. Zobacz [](#gestures-quick-tasks). Gdy opcja jest włączona, przesunięcia dwoma palcami uruchamiają przypisane polecenia i dostępne są gesty z kategorii **Gesty kątowe 2 palcami**. Na stronach ekranu głównego **Przewiń w lewo** i **Przewiń w prawo** wysyłają do aplikacji ekranu głównego szybkie przesunięcie jednym palcem, które szybciej zmienia stronę. To ustawienie wymaga Androida 11 lub nowszego.

Każdy profil gestów, każda aplikacja w **Gesty w aplikacjach** i każda reguła w **Gesty na elementach** ma też przełącznik **Obsługuj przesunięcia dwoma palcami w SandFly**, który początkowo ma wartość z ekranu **Gesty**. SandFly rozstrzyga to na początku każdego dotknięcia: decyduje pierwszy w kolejności z **Kolejność gestów** spośród używanego profilu gestów, reguły, której warunek spełnia element z fokusem, i pokazanej aplikacji, którego przełącznik jest ustawiony inaczej niż na ekranie **Gesty**. Zobacz [](#gestures-order). Ekran profilu, aplikacji lub reguły pokazuje przesunięcia dwoma palcami i gesty z kategorii **Gesty kątowe 2 palcami**, gdy jego przełącznik jest włączony. Te przełączniki wymagają rozpoznawania gestów przez SandFly. Zobacz [](#gestures-recognition). Przy rozpoznawaniu gestów przez Androida przełącznik z ekranu **Gesty** obowiązuje wszędzie.

Na ekranie blokady i na ekranie głównym polecenia przewijania wysyłają przesunięcia, niezależnie od gestu, który je uruchamia. Gest polecenia **Przewiń w górę** wysyła przesunięcie w górę, które odblokowuje telefon, wyświetla pole kodu PIN, wzoru lub hasła albo otwiera listę aplikacji. Na ekranie głównym gest polecenia **Przewiń w dół** wysyła przesunięcie w dół, które otwiera panel powiadomień, jeśli aplikacja ekranu głównego to obsługuje, a **Przewiń w lewo** i **Przewiń w prawo** wysyłają przesunięcie w poprzek ekranu tam, gdzie nie ma już strony do przewinięcia, np. na stronę na lewo od pierwszej strony w One UI Home. **Przewiń do przodu** i **Przewiń wstecz** przypisane do prostego przesunięcia działają tak jak polecenie przewijania w kierunku tego przesunięcia, np. **Przewiń w górę** dla przesunięcia trzema palcami w górę w układzie **Gesty VoiceOver**. Listy w aplikacji ekranu głównego, np. lista aplikacji, lista widżetów i ustawienia, przewijają się tak jak w innych aplikacjach. Tak samo przewija się lista na ekranie blokady, np. powiadomienia, dopóki nie dojdzie do końca.

#### Ustawienia czasu rozpoznawania gestów {#gestures-timing}

- **Maksymalny odstęp między kliknięciami jednym palcem** daje od 0,1 do 2 sekund na kolejne stuknięcie. Domyślna wartość to 0,25 sekundy. Skróć odstęp, jeśli chcesz, żeby SandFly szybciej reagował na dwukrotne stuknięcie. Jeśli stukniesz za wolno, SandFly rozpozna dwa osobne dotknięcia. Wydłuż odstęp, jeśli potrzebujesz więcej czasu na drugie stuknięcie. Dwa stuknięcia w element w tym czasie aktywują go, a SandFly poczeka dłużej także po stuknięciu w róg lub pojedynczym stuknięciu kilkoma palcami. Przy odstępie dłuższym niż 0,3 sekundy pojedyncze stuknięcie przenosi fokus na element pod palcem 0,25 sekundy po uniesieniu palca, a drugie stuknięcie w tym czasie nadal aktywuje ten element. W gestach wykonywanych kilkoma palcami masz zawsze co najmniej 0,25 sekundy na kolejne stuknięcie.
- **Maksymalny czas stuknięcia jednym palcem** określa, jak długo palec może dotykać ekranu przy każdym stuknięciu w dwukrotnym lub trzykrotnym stuknięciu jednym palcem albo w dwukrotnym stuknięciu z przytrzymaniem: **Domyślne ustawienie systemu**, 0,15, 0,2 lub 0,25 sekundy. Wartość domyślna, **Domyślne ustawienie systemu**, to limit czasu stuknięcia w Androidzie, na większości telefonów 0,1 sekundy. Dłuższe dotknięcie nie jest stuknięciem, więc dwukrotne stuknięcie z takim dotknięciem nic nie robi. Wybierz dłuższy czas, jeśli trener gestów informuje, że przy stuknięciu palec zbyt długo dotyka ekranu. Przy dłuższym czasie nieruchomy palec zaczyna czytanie dotykiem dopiero po tym czasie, z wyjątkiem klawiatury.
- W opcji **Czas przytrzymania po przesunięciu** ustawiasz, jak długo trzeba trzymać palec w miejscu, by wykonać [przesunięcie z przytrzymaniem](#gestures-swipe-and-hold). Do wyboru masz od 0,1 do 0,5 sekundy. Domyślnie jest to 0,25 sekundy.
- **Wykonuj przesunięcie i przytrzymanie po uniesieniu palca** wykonuje przesunięcia z przytrzymaniem po uniesieniu palca, a nie po upływie czasu przytrzymania. Domyślnie opcja jest wyłączona. Zobacz [](#gestures-swipe-and-hold).
- **Czytanie dotykiem po gestach wykonywanych przed uniesieniem palca** sprawia, że ruch palcem po geście wykonanym przed uniesieniem palca eksploruje ekran. Domyślnie opcja jest włączona. Zobacz [](#gestures-swipe-and-hold).
- **Czas przytrzymania po stuknięciu** określa, jak długo musi trwać ostatnie stuknięcie gestu ze stuknięciem i przytrzymaniem, zanim gest zostanie wykonany. Dotyczy to np. dwukrotnego stuknięcia z przytrzymaniem jednym palcem, które naciska i przytrzymuje element z fokusem, gestu **Kliknij dwukrotnie i przytrzymaj 2 palcami** lub dwukrotnego stuknięcia z przytrzymaniem w rogu. Możesz ustawić od 0,2 do 2 sekund. Wartość domyślna, **Domyślne ustawienie systemu**, to czas naciśnięcia i przytrzymania w Androidzie. Przytrzymanie 2, 3 lub 4 palcami trwa co najmniej 0,25, 0,35 lub 0,45 sekundy. Ustawienie nie zmienia przytrzymania 2 palców przez 5 sekund, które wyłącza SandFly.
- **Kliknij dwukrotnie i przytrzymaj** określa działanie dwukrotnego stuknięcia z przytrzymaniem jednym palcem. **Długie kliknięcie i przeciąganie** (domyślnie) przytrzymuje dotyk na elemencie z fokusem, dopóki palec dotyka ekranu, więc ruch palcem przeciąga element. **Przypisane polecenie** wykonuje polecenie gestu, czyli **Naciśnij i przytrzymaj**, które wykonuje długie naciśnięcie elementu bez przeciągania. Gdy zdalne sterowanie przekazuje dane wejściowe do drugiego telefonu w trybie poleceń lub ekranu, dwukrotne stuknięcie z przytrzymaniem zawsze wykonuje polecenie.
- **Czas rozpoczęcia gestu** wyznacza, ile czasu masz na przebycie pierwszego centymetra jednym palcem (na zegarkach 8,5 mm). Możesz ustawić od 0,15 do 2 sekund. Domyślna wartość to 0,15 sekundy. Jeśli palec w tym czasie nie przebył tej odległości, SandFly zacznie odczytywać elementy pod nim. Wydłuż czas, jeśli zdarza się to przy celowo wolniejszych przesunięciach.
- **Odstęp między częściami gestu dwuetapowego** daje 0,25, 0,5, 1, 1,5 lub 2 sekundy na rozpoczęcie drugiego ruchu. Czas biegnie od uniesienia palca po pierwszym ruchu. Przy domyślnej wartości **Wyłączone** SandFly nie rozpoznaje [gestów dwuetapowych](#gestures-two-stroke) i ukrywa ich kategorie.

Ustawienia czasu działają przy włączonej opcji **Rozpoznawaj gesty w SandFly**. Zobacz [](#gestures-recognition). **Czas przytrzymania po przesunięciu**, **Wykonuj przesunięcie i przytrzymanie po uniesieniu palca**, **Czytanie dotykiem po gestach wykonywanych przed uniesieniem palca**, **Czas przytrzymania po stuknięciu**, **Kliknij dwukrotnie i przytrzymaj** i **Odstęp między częściami gestu dwuetapowego** są niedostępne na zegarku.

#### Rozpoznawanie przesunięć przed uniesieniem palca {#gestures-swipes-before-lift}

W ustawieniach **Gesty** możesz włączyć **Rozpoznawaj przesunięcia przed uniesieniem palca**. Przy zwykłym przesunięciu jednym palcem SandFly uruchomi polecenie, gdy przesuniesz palec o centymetr. SandFly poczeka na uniesienie palca, jeśli w tym kierunku masz przypisany gest z przytrzymaniem albo jeśli ruch może się okazać gestem od krawędzi.

Po włączeniu opcji znikają kategorie **1 palec, tam i z powrotem**, **1 palec, linia łamana**, **Przesunięcia trzyczęściowe**, **Gesty kątowe 2 palcami** oraz kategorie przesunięć dwuetapowych ze zmianą kierunku. Przestają działać gesty z tych kategorii. Zaczynają się tak samo jak zwykłe przesunięcie, które SandFly od tej pory rozpoznaje wcześniej.

Opcja jest domyślnie wyłączona. W tym ustawieniu SandFly sprawdza, czy ruch może być początkiem przypisanego gestu z przytrzymaniem, tam i z powrotem, po linii łamanej lub trzyczęściowego. Jeśli pasuje tylko do prostego przesunięcia, SandFly może wykonać polecenie jeszcze przed uniesieniem palca. Układ **Gesty SandFly** ma domyślne polecenia dla gestów tam i z powrotem. W układzie **Gesty VoiceOver** powyższe kombinacje wymagają własnych przypisań.

Możesz włączyć lub wyłączyć tę opcję osobno dla każdego [profilu gestów](#gestures-profiles). Na zegarku opcja jest niedostępna.

#### Używaj gestów nawigacyjnych Androida {#gestures-android-navigation}

Po włączeniu opcji **Używaj gestów nawigacyjnych Androida** dotknięcia rozpoczynające się w systemowych obszarach nawigacji gestami przy dolnej, lewej i prawej krawędzi ekranu trafiają bezpośrednio do Androida, z pominięciem czytania dotykiem. Gesty nawigacyjne Androida działają wtedy we wszystkich aplikacjach, także w SandFly: przesunięcie od dolnej krawędzi w górę to **Ekran główny**, przesunięcie od dolnej krawędzi w górę z przytrzymaniem to **Ostatnie aplikacje**, a przesunięcie od lewej lub prawej krawędzi do środka ekranu to **Wstecz**. Dotknięcie w tych obszarach może aktywować element pod palcem bez wcześniejszego przenoszenia na niego fokusu. Wielkość obszarów określa Android.

Włączenie tej opcji wyłącza i ukrywa kategorie **Krawędzie** i **Rogi** oraz grupy krawędzi i rogów w trenerze gestów. Opcja działa w każdym trybie nawigacji Androida. Przy nawigacji trzema przyciskami stuknięcia na pasku nawigacji trafiają do Androida z pominięciem czytania dotykiem. Domyślnie opcja jest wyłączona. Wymaga Androida 11 lub nowszego i jest niedostępna na zegarkach oraz telewizorach.

#### Odbijaj gesty w językach pisanych od prawej do lewej {#gestures-mirror-rtl}

W języku zapisywanym od prawej do lewej, np. hebrajskim lub arabskim, SandFly odbija gesty tak, jak odbity jest ekran: przesunięcie w lewo uruchamia polecenie gestu **Przesuń w prawo** z ekranu **Gesty**, przesunięcie w prawo uruchamia polecenie gestu **Przesuń w lewo**. Tak samo jest z przesunięciem w lewo, a potem w prawo, przesunięciem w prawo, a potem w lewo, oraz z przesunięciem z przytrzymaniem w każdym z tych kierunków. Przesunięcie w lewo zwiększa wtedy wartość i przewija do przodu. Zobacz [](#reading-controls). Wyłącz **Gesty** > **Odbijaj gesty w językach pisanych od prawej do lewej**, aby każdy gest uruchamiał własne polecenie, tak jak w językach zapisywanych od lewej do prawej. Opcja jest domyślnie włączona i nic nie zmienia w językach zapisywanych od lewej do prawej. Niedostępna na telewizorach.

### Zmień polecenie przypisane do gestu {#gestures-change}

1. Otwórz **Gesty**.
2. Rozwiń kategorię, na przykład **3 palce**.
3. Wybierz gest. Otworzy się lista poleceń.
4. Wybierz polecenie lub ustaw **Nieprzypisany**, żeby gest nic nie robił.

Pole **Szukaj** u góry listy znajduje polecenia według nazwy lub kategorii. Wybranie polecenia przypisuje je. Lista zaczyna się od **Wypróbuj gest** i **Nieprzypisany**, a dalej są kategorie poleceń. **Wypróbuj gest** otwiera trener gestów na ćwiczeniu danego gestu. Przycisk Wstecz wraca do listy. Ta pozycja jest widoczna tylko przy gestach, dla których trener ma ćwiczenie przy bieżących ustawieniach. Zobacz [](#gestures-trainer). Listy poleceń profili gestów, aplikacji w **Gesty w aplikacjach**, **Szybkie zadania** i reguł w **Gesty na elementach** również zaczynają się od **Wypróbuj gest**. Po otwarciu listy wszystkie kategorie są zwinięte oprócz kategorii z poleceniem, które gest teraz uruchamia. Ta kategoria jest rozwinięta, a fokus jest na tym poleceniu. Jeśli chcesz ustalić, jaki gest uruchamia dane polecenie, wybierz **Szukaj** na głównym ekranie **Gesty**.

Możesz też najpierw wybrać polecenie na ekranie **Polecenia**, a potem przypisać do niego gest. Zobacz [rozdział o poleceniach i menu](#commands).

### Przywróć domyślne przypisania gestów {#gestures-reset}

Wybierz **Gesty** > **Resetowanie ustawień gestów**. Gdy pojawi się pytanie **Zresetować gesty?**, wybierz **Resetuj**. SandFly przywróci domyślne polecenia wszystkich gestów w używanym układzie gestów. Gesty w aplikacjach, profile gestów i pozostałe ustawienia na ekranie się nie zmieniają.

### Eksportuj i importuj gesty {#gestures-files}

**Gesty** > **Eksportuj do pliku** zapisuje wszystkie gesty używanego układu gestów do pliku z elementami jako profil gestów nazwany tak jak układ, np. **Gesty SandFly**. Każdy gest w pliku ma swoje polecenie, więc plik można udostępnić albo zaimportować jako profil w **Gesty** > **Profile gestów**.

**Gesty** > **Importuj z pliku** otwiera okno **Zastąpić przypisania gestów?**. Wybierz **Importuj z pliku**, a potem plik. Gesty pierwszego profilu gestów z pliku zastępują gesty używanego układu gestów. Gesty pominięte w pliku lub ustawione na **Domyślny** się nie zmieniają. Inne profile gestów z pliku nie są importowane, a inne elementy, np. makra, są. Zobacz [](#profiles-item-files).

### Gesty w aplikacjach {#gestures-in-apps}

Gest lub skrót klawiszowy może uruchamiać inne polecenie w jednej aplikacji, gdy jest ona na pierwszym planie. W panelu powiadomień, w szybkich ustawieniach i na ekranie blokady obowiązują gesty interfejsu systemowego Androida (System UI). Powiększenie i inne okna interfejsu systemowego nad aplikacją, które nie przyjmują danych wejściowych, nie zmieniają aplikacji na pierwszym planie.

Aby dodać gesty dla aplikacji:

1. Otwórz **Gesty** > **Gesty w aplikacjach**.
2. Wybierz **Dodaj aplikację** i wskaż aplikację.
3. Zmień wybrane gesty tak samo jak na ekranie **Gesty**. Gesty są w kategoriach ekranu **Gesty**, zwiniętych przy każdym otwarciu ekranu. **Wykonaj gest** u góry ekranu aplikacji otwiera listę poleceń wykonanego gestu. Zobacz [](#gestures-perform).

Każdy gest na ekranie aplikacji ma początkowo wartość **Domyślny** i uruchamia polecenie z ekranu **Gesty**. Gest ustawiony na polecenie uruchamia to polecenie w aplikacji. **Nieprzypisany** sprawia, że gest nic nie robi w aplikacji. Lista poleceń zaczyna się od **Domyślny**, który usuwa gest z aplikacji. Ekran aplikacji ma też przełączniki **Wykonuj przesunięcie i przytrzymanie po uniesieniu palca** i **Czytanie dotykiem po gestach wykonywanych przed uniesieniem palca** dla jej gestów (zobacz [](#gestures-swipe-and-hold)) oraz **Obsługuj przesunięcia dwoma palcami w SandFly** dla aplikacji (zobacz [](#gestures-two-finger-swipes)). W sekcji **Skróty klawiszowe** pozycja **Dodaj skrót klawiszowy** w ten sam sposób zapisuje klawisze dla aplikacji. Zobacz [](#keyboards). **Usuń aplikację** usuwa wszystkie gesty i skróty klawiszowe aplikacji, po potwierdzeniu, jeśli jest ich więcej niż jeden.

Polecenie **Gesty dla tej aplikacji** otwiera ekran aplikacji, która jest na pierwszym planie. Możesz tam dodać gest w trakcie korzystania z aplikacji.

Kategoria **Makra** na ekranie aplikacji pokazuje makra, które działają tylko w tej aplikacji. Zobacz [](#macros). **Dodaj makro** pyta o nazwę, tworzy makro działające tylko w aplikacji, dodaje aplikację do **Gesty w aplikacjach** i otwiera ekran makra. Każde makro otwiera swój ekran i pokazuje gesty oraz skróty klawiszowe, które je uruchamiają, gdy aplikacja jest na pierwszym planie: te z ekranu aplikacji i te ustawione gdzie indziej, których aplikacja nie zmienia. Gesty makra ustawisz w **Gesty i skrót klawiszowy** na ekranie makra. Zobacz [](#commands-assign). **Usuń aplikację** nie usuwa makr aplikacji.

**Eksportuj do pliku** i **Importuj z pliku** zapisują gesty aplikacji do pliku i wczytują je z powrotem. Zobacz [](#api-item-files). **Katalog SandFly** pokazuje gesty i skróty klawiszowe aplikacji opublikowane przez użytkowników SandFly, a na ekranie aplikacji te przeznaczone dla niej. **Opublikuj w katalogu SandFly** na ekranie aplikacji publikuje jej gesty i skróty klawiszowe wraz z makrami, które uruchamiają. Zobacz [](#profiles-item-directory). Domyślnie profile gestów, skrypty i gesty na elementach mają pierwszeństwo przed gestami w aplikacjach. Zobacz [](#gestures-order).

### Gesty na elementach {#gestures-on-items}

Gest może uruchamiać inne polecenie, gdy element z fokusem spełnia warunek, np. przycisk z identyfikatorem zasobu, elementy listy w jednej aplikacji lub elementy panelu powiadomień. Każda reguła w **Gesty** > **Gesty na elementach** ma warunek **Obowiązuje, gdy** oraz gesty, które uruchamiają inne polecenia, gdy warunek jest spełniony. Gest, którego nie zawiera żadna reguła dla elementu z fokusem, uruchamia to samo co w aplikacji lub na ekranie **Gesty**. Domyślnie profile gestów i skrypty mają pierwszeństwo przed regułami. Zobacz [](#gestures-order).

Aby dodać regułę dla elementu:

1. Przenieś fokus na element.
2. Użyj polecenia **Gesty dla tego elementu** albo otwórz menu SandFly i wybierz **Gesty dla tego elementu**. Domyślnie ta pozycja jest wyłączona w menu SandFly. Zobacz [](#commands-edit-menu).
3. Otworzy się ekran reguły nazwany według opisu, tekstu lub identyfikatora zasobu elementu. Jeśli istnieje reguła z tym samym warunkiem, otworzy się jej ekran zamiast nowego.
4. W sekcji **Gesty** wybierz **Dodaj gest**, a potem kategorię ekranu **Gesty** i gest z tej kategorii. Możesz też wybrać **Wykonaj gest** i wykonać gest. Zobacz [](#gestures-perform).
5. Wybierz kategorię poleceń, a potem polecenie. **Nieprzypisany** sprawia, że gest nic nie robi na elemencie. **Wypróbuj gest** na początku listy otwiera trener gestów na ćwiczeniu danego gestu. Przycisk Wstecz wraca do listy.

Warunek nowej reguły zawiera te testy:

- **Aplikacja na pierwszym planie** z aplikacją elementu, gdy element jest w oknie aplikacji. Elementy panelu powiadomień, paska stanu i paska nawigacji są w oknach interfejsu systemowego i nie dostają tego testu.
- **Element z fokusem** z identyfikatorem zasobu elementu jako wyrażeniem regularnym, które pasuje tylko do tego identyfikatora. Element bez identyfikatora zasobu dostaje zamiast niego swój opis, a jeśli go nie ma, tekst.
- **Fokus w elemencie lub jego zawartości** z identyfikatorem zasobu listy, w której jest element, jeśli ta lista ma identyfikator zasobu.

Aby dodać regułę bez elementu, otwórz **Gesty** > **Gesty na elementach**, wybierz **Dodaj regułę** i wpisz nazwę albo zostaw proponowaną. Następnie wybierz **Obowiązuje, gdy** i dodaj testy.

Ekran reguły zawiera:

- **Obowiązuje, gdy**: warunek. Testy mogą być typu **Element z fokusem**, **Fokus w elemencie lub jego zawartości**, **Aplikacja na pierwszym planie**, **Klawiatura widoczna** i **Ekran zablokowany**. Dodajesz je i zmieniasz tak samo jak w makrach. Zobacz [](#macros-conditions). Reguła bez testów nigdzie nie obowiązuje.
- **Zmień nazwę**, **Przenieś w górę**, **Przenieś w dół** i **Usuń regułę**.
- **Wykonuj przesunięcie i przytrzymanie po uniesieniu palca** i **Czytanie dotykiem po gestach wykonywanych przed uniesieniem palca** dla gestów reguły. Zobacz [](#gestures-swipe-and-hold).
- **Obsługuj przesunięcia dwoma palcami w SandFly**, gdy warunek jest spełniony. Zobacz [](#gestures-two-finger-swipes).
- **Gesty**: **Dodaj gest** i każdy gest reguły z jego poleceniem. Aktywuj gest, aby użyć **Wybierz polecenie** lub **Usuń**.

Reguł może być do 100. Gdy gest ma więcej niż jedna reguła dla elementu z fokusem, decyduje reguła wyżej na liście. Aby poznać identyfikatory zasobów elementu i elementów wokół niego, użyj **Sprawdź element z fokusem**. Zobacz [](#macros-inspect). Aby ograniczyć regułę dla przycisku paska nawigacji do tego paska, dodaj **Fokus w elemencie lub jego zawartości** z identyfikatorem zasobu paska w **Szukaj w** > **Identyfikator zasobu**.

### Profile gestów {#gestures-profiles}

Profil gestów to zestaw gestów, które uruchamiają inne polecenia, gdy profil jest używany. **Domyślny** oznacza brak profilu.

SandFly ma trzy profile gestów, **Nawigacja według tekstu**, **Nawigacja obiektowa** i **Sterowanie czytaniem**, z wyjątkiem zegarków i telewizorów. Możesz je zmienić lub usunąć. SandFly nie dodaje ponownie usuniętych profili. We wszystkich trzech opcja **Rozpoznawaj przesunięcia przed uniesieniem palca** jest wyłączona.

| Gest | Nawigacja według tekstu | Nawigacja obiektowa | Sterowanie czytaniem |
| --- | --- | --- | --- |
| Przesunięcie w prawo lub w lewo | Następny lub poprzedni znak | Przejdź do pierwszego obiektu podrzędnego lub do obiektu nadrzędnego | Przenieś element sterowania czytaniem w dół lub do przodu albo w górę lub do tyłu |
| Przesunięcie w dół lub w górę | Następny lub poprzedni wiersz | Przejdź do następnego lub poprzedniego obiektu | Następny lub poprzedni element sterowania czytaniem |
| Przesunięcie w prawo, a potem w lewo lub w lewo, a potem w prawo | Następne lub poprzednie słowo | Domyślny | Domyślny |
| Przesunięcie w prawo, a potem w dół lub w lewo, a potem w górę | Następny lub poprzedni akapit | Domyślny | Domyślny |
| Przesunięcie w górę, a potem w dół lub w dół, a potem w górę | Początek lub koniec tekstu | Domyślny | Domyślny |
| Przesunięcie w górę, a potem w prawo | Włącz lub wyłącz tryb zaznaczania | Domyślny | Domyślny |
| Przesunięcie w prawo, a potem w górę | Kopiuj | Domyślny | Domyślny |
| Przesunięcie w lewo, a potem w dół | Użyj profilu gestów Domyślny | Użyj profilu gestów Domyślny | Użyj profilu gestów Domyślny |

W profilu **Sterowanie czytaniem** przesuń palec w dół lub w górę, aby wybrać opcję sterowania czytaniem, np. **Znaki** lub **Szybkość mowy**, a potem w prawo lub w lewo, aby przechodzić według niej lub zmieniać jej wartość. Przesunięcie w prawo zwiększa wartość, a w lewo ją zmniejsza. Zobacz [](#reading-controls). Aby w tym profilu przechodzić po elementach, dodaj **Domyślna nawigacja** do opcji sterowania czytaniem. Zobacz [](#reading-kinds).

W profilu gestów polecenia, które przechodzą o znak, słowo, wiersz, zdanie lub akapit, pozostają w elemencie z fokusem: za początkiem lub końcem jego tekstu każde przesunięcie odtwarza dźwięk **Zakończenie działania lub osiągnięcie końca**. Aby przejść do innego elementu, użyj innego profilu gestów lub dotknij ekranu. Tekst, po którym SandFly nie może się poruszać, przechodzi do następnego lub poprzedniego elementu, tak jak przy sterowaniu czytaniem.

Aby dodać profil gestów:

1. Otwórz **Gesty** > **Profile gestów**.
2. Wybierz **Dodaj profil gestów** i wpisz nazwę albo zostaw proponowaną.
3. Otwórz profil i zmień wybrane gesty tak samo jak na ekranie **Gesty**. **Wykonaj gest** u góry ekranu profilu otwiera listę poleceń wykonanego gestu. Zobacz [](#gestures-perform).

Każdy gest w profilu ma początkowo wartość **Domyślny** i uruchamia to samo co bez profilu: polecenie z ekranu **Gesty**, z **Gesty w aplikacjach**, z **Gesty na elementach** lub ze skryptu. Gest ustawiony na polecenie uruchamia to polecenie, domyślnie przed skryptami, gestami na elementach i gestami w aplikacjach. Zobacz [](#gestures-order). Lista poleceń zaczyna się od **Domyślny**.

Ekran **Profile gestów** zawiera też **Importuj z pliku**, **Eksportuj do pliku**, które zapisuje wszystkie profile, oraz **Katalog SandFly** z profilami gestów opublikowanymi przez użytkowników SandFly. Zobacz [](#profiles-item-files). Ekran profilu zawiera też **Zmień nazwę**, **Przenieś w górę**, **Przenieś w dół**, **Eksportuj do pliku**, **Opublikuj w katalogu SandFly** i **Usuń profil gestów** oraz własne przełączniki **Rozpoznawaj przesunięcia przed uniesieniem palca**, **Wykonuj przesunięcie i przytrzymanie po uniesieniu palca**, **Czytanie dotykiem po gestach wykonywanych przed uniesieniem palca** i **Obsługuj przesunięcia dwoma palcami w SandFly**, które mają wartości z ekranu **Gesty**, dopóki ich nie zmienisz.

Aby zmienić używany profil:

- Otwórz **Gesty** > **Profile gestów** > **Używany profil gestów**.
- Użyj pozycji **Profil gestów** w menu SandFly lub opcji **Profil gestów** w sterowaniu czytaniem. Są widoczne, gdy istnieje profil. Opcja w sterowaniu czytaniem jest domyślnie wyłączona.
- Użyj polecenia **Wybierz profil gestów**, **Następny profil gestów** lub **Poprzedni profil gestów** albo polecenia **Użyj profilu gestów** dla każdego profilu i dla **Domyślny**. Możesz je przypisać do gestów, także w profilu, i do skrótów klawiszowych.

Po zmianie profilu SandFly odczytuje jego nazwę. Następny i poprzedni profil to kolejno **Domyślny**, a potem profile w kolejności z ekranu **Profile gestów**. Profile nie zmieniają gestów na czytniku linii papilarnych ani skrótów klawiszowych. Profile ustawień, które zmieniają inne ustawienia, opisano w [rozdziale o profilach ustawień i kopiach zapasowych](#profiles).

### Kolejność gestów {#gestures-order}

Gdy polecenie dla gestu podaje więcej niż jedno z tych źródeł: używany profil gestów, uruchomiony skrypt, **Gesty na elementach** i **Gesty w aplikacjach**, gest uruchamia polecenie ze źródła, które jest pierwsze w **Gesty** > **Kolejność gestów**. Ekran **Gesty** jest po nich wszystkich. Domyślna kolejność to **Profile gestów**, **Skrypty**, **Gesty na elementach**, **Gesty w aplikacjach**.

Każda pozycja ma czynności **Przenieś w górę**, **Przenieś w dół**, **Przenieś na początek**, **Przenieś na koniec** i **Przenieś przed…** i można ją przeciągać. Gest przypisany do **Włącz lub wyłącz wszystkie skrypty** nie jest przekazywany skryptom.

### Pokaż listę gestów {#gestures-list}

Polecenie **Pokaż listę gestów** otwiera listę gestów, które uruchamiają polecenie, pogrupowanych według kategorii ekranu **Gesty**, każdy z poleceniem, np. „Przesuń w górę, a potem w prawo: Czytaj od góry”. Gdy używany jest profil gestów, gesty profilu zastępują gesty z ekranu **Gesty**, a tytuł listy zawiera nazwę profilu. Polecenie **Pokaż listę gestów w tej aplikacji** pokazuje tylko gesty aplikacji na pierwszym planie z **Gesty w aplikacjach**, także gesty ustawione na **Nieprzypisany**. Gdy aplikacja nie ma gestów, SandFly odczytuje „Brak gestów przypisanych do tej aplikacji”. Aktywowanie gestu na dowolnej z tych list zamyka listę i uruchamia jego polecenie w aplikacji. Oba polecenia są w kategorii **SandFly** i domyślnie nie mają gestu.

### Skróty aplikacji {#gestures-app-shortcuts}

Android może pokazać skróty po długim naciśnięciu ikony aplikacji na ekranie głównym. Przykładem jest skrót do napisania nowej wiadomości. SandFly wyświetla takie pozycje w kategorii poleceń **Skróty aplikacji**. Są tam też własne skróty dodane na ekranie o tej samej nazwie. Skróty tworzone przez aplikację w trakcie jej działania, na przykład ostatnie rozmowy, oraz skróty, które może otwierać tylko aplikacja ekranu głównego, pojawiają się na liście od Androida 12, gdy Shizuku jest uruchomione przez adb lub debugowanie bezprzewodowe albo z uprawnieniami roota. Lista poleceń odczytuje je przy każdym otwarciu.

Skróty z listy możesz uruchamiać gestem, poleceniem z menu krawędzi lub kombinacją klawiszy.

Możesz też dodać do SandFly skrót, który zwykle umieszczasz na ekranie głównym, na przykład do kontaktu lub makra w innej aplikacji.

1. Otwórz **Gesty** > **Skróty aplikacji**.
2. Wybierz **Dodaj skrót aplikacji**.
3. Wybierz rodzaj skrótu.
4. Uzupełnij dane na ekranie, który otworzy aplikacja.

Nowy skrót pojawi się na liście. Możesz tam zmienić jego nazwę lub go usunąć. Więcej o otwieraniu aplikacji i skrótów znajdziesz w [rozdziale o poleceniach i menu](#commands).

### Przećwicz gesty {#gestures-practice}

Wybierz **Ćwiczenie gestów** na ekranie **Gesty** lub użyj polecenia o tej samej nazwie. Próbuj dowolnych gestów. Po każdym SandFly odczyta tylko nazwę przypisanego polecenia.

### Trener gestów {#gestures-trainer}

**Gesty** > **Trener gestów** i **Pomoc i opinie** > **Trener gestów** mierzą gesty i porównują je z limitami, których SandFly używa przy Twoich ustawieniach. Trener wymaga Androida 13 lub nowszego i jest niedostępny na zegarkach i telewizorach.

1. Wybierz grupę, na przykład **Jeden palec**, **Menu krawędzi** lub **Stuknięcie w tył urządzenia**.
2. Przeczytaj opis gestu i wybierz **Start**.
3. Wykonaj gest 3 razy. Po każdej próbie SandFly odczytuje wynik.

Podczas prób każde dotknięcie jest próbą, a gesty nie uruchamiają poleceń. Dotknięcie, które Android anuluje przed uniesieniem palca, tak jak dotknięcie uznane za dotknięcie dłonią, nie jest gestem, co podaje wynik próby. Po ostatniej próbie ekran pokazuje pomiary każdej próby, wskazówki, co zmienić, oraz ustawienia wpływające na limity, każde z przyciskiem. **Powtórz** rozpoczyna próby od nowa, **Następne ćwiczenie** przechodzi do następnego gestu, a **Spis treści** pokazuje ćwiczenia z grupy.

**Statystyki**, na ekranie wyników i na liście grup, pokazują próby wykonane od otwarcia trenera według rodzaju gestu i liczby palców: liczbę prób i rozpoznanych prób oraz najkrótszy, środkowy (mediana) i najdłuższy czas od dotknięcia ekranu pierwszym palcem do uniesienia ostatniego. Przy gestach z kilkoma dotknięciami, np. dwukrotnym stuknięciu, podają też czas każdego dotknięcia. Statystyki są czyszczone po zamknięciu trenera.

**Przytrzymanie, potem gest** ma ćwiczenie dla każdego gestu z palcem przytrzymanym w dowolnym miejscu. **Przytrzymanie w połowie lub ćwiartce, potem gest** ma jedno ćwiczenie dla każdej połowy i ćwiartki ekranu: stuknięcie jednym palcem, gdy drugi palec jest tam przytrzymany. **Wypróbuj gest** przy geście z palcem przytrzymanym w połowie lub ćwiartce otwiera tę grupę z tym gestem zamiast stuknięcia dla jego połowy lub ćwiartki. W trenerze SandFly rozpoznaje gest z przytrzymanym palcem z ćwiczenia bez przypisanego polecenia. Wyniki podają, czy pozostałe palce dotknęły ekranu zbyt szybko po przytrzymanym palcu, czy przytrzymany palec uniósł się, zanim pozostałe palce skończyły gest, i czy był w innej połowie lub ćwiartce.

Grupa pomija gesty wyłączone w Twoich ustawieniach i podaje, które ustawienie je wyłącza. Grupa **Menu krawędzi** służy do ćwiczenia menu lewej i prawej krawędzi. Krawędź bez menu krawędzi ćwiczysz na przykładowych elementach, które nie uruchamiają poleceń. Menu krawędzi z włączonym **Przesuwaj od krawędzi w głąb ekranu** ćwiczysz, przesuwając palec od krawędzi w głąb ekranu, a grupa **Przesunięcia od krawędzi** pomija przesunięcia od tej krawędzi.
