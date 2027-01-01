## Dźwięk, wibracje i wyjście audio {#sound}

SandFly sygnalizuje dźwiękiem i wibracją takie zdarzenia jak przeniesienie fokusu, aktywowanie elementu, przewinięcie listy czy otwarcie okna. Na ekranie **Dźwięk i wibracje** możesz włączać lub wyłączać te sygnały, zmieniać ich głośność i siłę oraz ustawiać tematy dźwiękowe i dźwięki kontrolek. Ekran **Wyjście audio** pozwala wybrać urządzenie odtwarzające, ustawić głośność i zdecydować, co dzieje się z pozostałym dźwiękiem i rozmowami, gdy SandFly jest włączony.

Syntezator, głosy, szybkość i głośność mowy oraz efekty głosu opisuje [](#speech). O przyciskach głośności i opcji **Informacja zwrotna o zmianie głośności** przeczytasz w [](#buttons).

### Włącz lub wyłącz dźwięki {#sound-feedback}

W grupie **Dźwięki** na ekranie **Dźwięk i wibracje** znajdziesz poniższe ustawienia.

- **Sygnał dźwiękowy** włącza dźwięki SandFly. Jest domyślnie włączony. Po wyłączeniu nadal działają wibracje.
- **Głośność sygnału dźwiękowego** pozwala ustawić od 5% do 100%, co pięć punktów procentowych. Domyślna wartość to 50%. Aktywuj suwak, aby wpisać dokładną wartość procentową.
- **Tematy dźwiękowe** otwierają listę zainstalowanych tematów, ustawienia dźwięków kontrolek i dźwięku przestrzennego. Zobacz [](#sound-themes).
- **Dźwięki okien dialogowych i wyskakujących zastępują dźwięk Zmiana okna**: gdy temat dźwiękowy odtwarza dla nowego okna **Otwarcie okna dialogowego**, **Otwarcie okna wyskakującego** lub **Zamknięcie okna wyskakującego**, dźwięk **Zmiana okna** nie jest dla niego odtwarzany. Wibracja **Zmiana okna** nadal działa. Domyślnie opcja jest wyłączona. Zobacz [](#sound-themes-event-sounds).

Polecenie **Włącz lub wyłącz sygnał dźwiękowy (ikony audio)** z grupy **Mowa** włącza i wyłącza opcję **Sygnał dźwiękowy**. Ma domyślny skrót klawiszowy. Zobacz [](#appendix-keyboard-shortcuts).

Jeśli chcesz wyłączyć pojedynczy dźwięk, zobacz [](#sound-individual).

### Zmień wibracje {#sound-vibration}

Poniższe ustawienia znajdziesz w grupie **Wibracje** na ekranie **Dźwięk i wibracje**. Na urządzeniu bez silnika wibracji ta grupa jest ukryta.

- **Sygnał wibracyjny** włącza wibracje SandFly. Domyślnie jest włączony. Po wyłączeniu nadal działają dźwięki.
- **Siła wibracji** ustawia natężenie od 1% do 200%. Domyślnie jest to 100%. Aktywuj suwak, aby wpisać dokładną wartość procentową. Opcja jest widoczna, jeśli urządzenie pozwala zmieniać siłę wibracji.
- **Rodzaj wibracji** wybiera sposób odtwarzania. Na liście są tylko typy obsługiwane przez urządzenie. Gdy dostępny jest jeden typ, opcja jest ukryta. Dopóki nic nie wybierzesz, SandFly używa pierwszego typu z listy.
  - **Efekty haptyczne** to złożone wzory, np. kliknięcia lub krótkie stuknięcia. Są dostępne od Androida 11, jeśli silnik wibracji je obsługuje.
  - **Impulsy** to wibracje o zmiennej sile. Wymagają silnika z regulacją siły.
  - **Włączanie i wyłączanie wibracji** uruchamia i zatrzymuje silnik przy pełnej sile. Ten typ obsługuje każdy silnik wibracji.
  - **Mocne kliknięcie** odtwarza każdą wibrację jako predefiniowane mocne kliknięcie Androida zamiast jej wzoru. Wyłączone wibracje pozostają wyłączone. **Siła wibracji** nie ma zastosowania. Od Androida 10.

Jeśli przy ustawieniu **Efekty haptyczne** wibracje są za słabe, wybierz **Impulsy** i zwiększ wartość **Siła wibracji**.

Wibracje SandFly są odtwarzane jako wibracje ułatwień dostępu, więc ich siłę zmienia też intensywność wibracji przy dotyku w ustawieniach Androida.

Polecenie **Sygnał wibracyjny** z grupy **Mowa** włącza i wyłącza opcję **Sygnał wibracyjny**. Zobacz [](#commands).

### Dźwięki i wibracje {#sound-events}

Każdy dźwięk ma własną wibrację, którą poczujesz również po wyłączeniu **Sygnał dźwiękowy**. Dzięki temu możesz rozpoznawać zdarzenia przy wyciszonym dźwięku. Niektóre wibracje, np. dla komunikatów i klawiatury brajlowskiej, występują samodzielnie.

Poniższe nazwy znajdziesz w ustawieniach **Poszczególne dźwięki i wibracje** oraz na liście dźwięków tematu.

| Dźwięk | Kiedy go słychać |
| --- | --- |
| **Fokus na elemencie** | Fokus przechodzi na element. |
| **Fokus na elemencie interaktywnym** | Fokus przechodzi na element, który możesz aktywować. |
| **Dostępne czynności** | Fokus przechodzi na element z czynnościami aplikacji, np. z odpowiedzią na wiadomość. Zobacz [](#sound-actions-available). |
| **Dotknięcie pustego obszaru** | Dotykasz miejsca bez elementu. |
| **Kliknięcie** | Aktywujesz element. Klawisze klawiatur ekranowych nie mają dźwięku ani wibracji kliknięcia. |
| **Przytrzymanie** | Naciskasz i przytrzymujesz element. |
| **Rozpoczęcie przeciągania**, **Upuszczenie przeciąganego elementu** i **Anulowanie przeciągania** | Aplikacja rozpoczyna, upuszcza lub anuluje przeciąganie, a w opcji **Szczegółowość** > **Informuj o przeciąganiu i upuszczaniu** wybrano **Odtwórz dźwięk** lub **Odtwórz dźwięk i odczytuj**. Zgłaszają to tylko aplikacje, które używają przeciągania i upuszczania Androida, w Androidzie 12L i nowszych. Brak wbudowanej wibracji. |
| **Przewijanie** | Lista się przewija. |
| **Zmiana postępu** | Pasek postępu śledzony przez SandFly, np. ten z fokusem, przesuwa się dalej. Ton rośnie wraz z postępem. Dźwięk gra najwyżej co 250 ms. Brak wbudowanej wibracji. |
| **Wejście do listy** i **Wyjście z listy** | Fokus wchodzi na listę lub z niej wychodzi. |
| **Zakończenie działania lub osiągnięcie końca** | Czynność się kończy lub fokus dociera do końca listy. |
| **Zmiana okna** | Otwiera się nowe okno lub ekran. |
| **Następny element sterowania czytaniem** i **Poprzedni element sterowania czytaniem** | Wybierasz inną pozycję sterowania czytaniem. |
| **Gest krawędziowy: początek**, **Gest krawędziowy: pierwsze kliknięcie** i **Gest krawędziowy: drugie kliknięcie** | Kolejne etapy gestu krawędziowego. Niedostępne na zegarkach. |
| **Przesunięcie kursora tekstowego** | Nawigacja po znakach, słowach, wierszach lub akapitach przesuwa kursor w edytowanym polu. |
| **Przejście z końca wiersza na początek następnego** i **Przejście z początku wiersza na koniec poprzedniego** | Przesunięcie palca przenosi fokus do wiersza niżej lub wyżej. |
| **Zawijanie** | Przesunięcie palca przechodzi od ostatniego elementu do pierwszego albo od pierwszego do ostatniego. Zobacz [](#reading-wrap). |
| **Rozpoczęcie zadania agenta**, **Ukończenie zadania agenta**, **Pytanie agenta**, **Zatrzymanie agenta przed wrażliwym działaniem** i **Niepowodzenie zadania agenta** | Zdarzenia agenta w kompilacjach z SandFly Pro. Zobacz [](#pro). |
| **Błąd pisowni** | W tekście jest źle napisane słowo. |
| **Link** | W tekście jest link. |
| **Sformatowany tekst** | Tekst ma formatowanie, np. pogrubienie. |
| **Pole hasła** | Fokus przechodzi na pole hasła. Dźwięk gra razem z dźwiękiem fokusu. Brak wbudowanej wibracji. |
| **Pole wymagane** | Fokus przechodzi na pole, które aplikacja oznacza jako wymagane, w Androidzie 16 i nowszych. Dźwięk gra razem z dźwiękiem fokusu. Brak wbudowanej wibracji. |
| **Emoji** | Po emoji, gdy w opcji **Szczegółowość** > **Po nazwach emoji** wybrano **Odtwórz dźwięk**. Brak wbudowanej wibracji. Temat dźwiękowy może ją dodać. Zobacz [](#verbosity-emoji). |
| **Ekran wyłączony** i **Ekran włączony** | Ekran się wyłącza lub włącza, w każdym trybie dzwonka. **Ekran wyłączony** słychać, gdy w opcji **Szczegółowość** > **Włączanie i wyłączanie ekranu** > **Ekran wyłączony** wybrano **Odtwórz dźwięk** lub **Odtwórz dźwięk i odczytuj**. **Ekran włączony** słychać po włączeniu ekranu, przed odblokowaniem telefonu. Niedostępne na zegarkach. Zobacz [](#verbosity-screen-on-off). |
| **Odblokowanie** | Telefon zostaje odblokowany, a w opcji **Szczegółowość** > **Włączanie i wyłączanie ekranu** > **Urządzenie odblokowane** wybrano **Odtwórz dźwięk** lub **Odtwórz dźwięk i odczytuj**. Brak wbudowanego dźwięku i wibracji. Temat dźwiękowy może dodać oba. Niedostępne na zegarkach. |
| **Ekran ukryty** i **Ekran widoczny** | Ekran zostaje ukryty lub ponownie pokazany. Zobacz [](#display). |
| **Wczytywanie** | Trwa wczytywanie opisu lub innego wyniku. |
| **Ładowanie modelu AI na urządzeniu** | Trwa wczytywanie lokalnego modelu AI. |
| **Tryb przeglądania włączony** i **Tryb przeglądania wyłączony** | Włączasz lub wyłączasz tryb przeglądania, a w opcji **Szczegółowość** > **Informuj o włączeniu lub wyłączeniu trybu przeglądania** wybrano **Odtwórz dźwięk** lub **Odtwórz dźwięk i odczytuj**. Zobacz [](#web). |
| **Wyświetlenie klawiatury** i **Ukrycie klawiatury** | Klawiatura ekranowa się otwiera lub zamyka, a w opcji **Szczegółowość** > **Informowanie o pokazaniu lub ukryciu klawiatury** wybrano **Odtwórz dźwięk** lub **Odtwórz dźwięk i odczytuj**. |
| **Powiadomienie SandFly** | SandFly publikuje powiadomienie w kategorii bez przypisanego dźwięku. |
| **Odrzucenie powiadomienia** i **Usunięcie wszystkich powiadomień** | Odrzucasz powiadomienie albo wszystkie powiadomienia przyciskiem **Wyczyść wszystko** w panelu powiadomień. Wymaga dostępu SandFly do powiadomień. Powiadomienia usunięte przez aplikację lub stuknięcie nie odtwarzają nic. Brak wbudowanej wibracji. |
| **Pełne naładowanie** | Bateria jest w pełni naładowana, a w opcji **Szczegółowość** > **Informuj o pełnym naładowaniu** wybrano **Odtwórz dźwięk** lub **Odtwórz dźwięk i odczytuj**. Zobacz [](#verbosity-announcements). |
| **Rozpoczęcie ładowania** i **Zakończenie ładowania** | Ładowarka zostaje podłączona lub odłączona, a w opcji **Szczegółowość** > **Informuj o rozpoczęciu lub zakończeniu ładowania** wybrano **Odtwórz dźwięk** lub **Odtwórz dźwięk i odczytuj**. Brak wbudowanej wibracji. Zobacz [](#verbosity-announcements). |
| **Niski poziom baterii** | Poziom baterii spada do progu ostrzeżenia o niskim poziomie baterii w telefonie. Brak wbudowanej wibracji. |
| **Zakończenie Szybkich zadań** | Szybkie zadania kończą się, bo żaden gest szybkich zadań nie został wykonany na czas. Dźwięk gra z wibracją kliknięcia. Zobacz [](#gestures-quick-tasks). |
| **Menu kołowe** | Wybierasz jedną z pozycji menu kołowego, sygnalizowanych ośmioma dźwiękami. |
| **Monitor brajlowski połączony**, **Monitor brajlowski odłączony**, **Polecenie brajlowskie nie powiodło się**, **Automatyczne przewijanie brajla włączone**, **Automatyczne przewijanie brajla wyłączone** i **Klawiatura brajlowska skalibrowana** | Zdarzenia monitora i klawiatury brajlowskiej. Zobacz [](#braille). |
| Od **Dźwięk kontrolki: przycisk** po **Dźwięk kontrolki: element drzewa** | Dźwięki poszczególnych typów kontrolek. Zobacz [](#sound-control-sounds). |

#### Dźwięki nawigacji {#sound-navigation-sounds}

SandFly nie odtwarza dźwięku na początku ani na końcu gestu. Zamiast tego podczas nawigacji słychać poniższe sygnały.

- **Następny element sterowania czytaniem** i **Poprzedni element sterowania czytaniem** słychać po zmianie pozycji gestem, w menu kołowym, skrótem klawiszowym albo klawiaturą brajlowską.
- Przy dotknięciu strefy przy krawędzi usłyszysz niski dźwięk **Gest krawędziowy: początek**. Przesuwając palec dalej od krawędzi, usłyszysz **Gest krawędziowy: pierwsze kliknięcie**, a przy dłuższym ruchu **Gest krawędziowy: drugie kliknięcie**, jeśli przypisano długi gest. Przy cofnięciu palca SandFly odtworzy dźwięk miejsca, do którego wrócisz, i użyje wibracji **Gest krawędziowy: cofnięcie palca**. Uniesienie palca nie ma osobnego dźwięku gestu. Zobacz [](#gestures).
- **Przejście z końca wiersza na początek następnego** słychać, gdy przesunięcie do następnego elementu przenosi fokus do niższego wiersza. **Przejście z początku wiersza na koniec poprzedniego** słychać, gdy przesunięcie wstecz przenosi go wyżej. Każda pozycja listy stanowi osobny wiersz. Elementy ułożone obok siebie, np. ikony ekranu głównego lub komórki tabeli, są w jednym wierszu. Sygnał gra razem z dźwiękiem fokusu, a jego wibracja zastępuje wibrację fokusu. Sygnał jest pomijany przy przejściu do innego okna.
- **Zawijanie** słychać, gdy przesunięcie palca albo przejście po nagłówkach, linkach lub kontrolkach przechodzi od ostatniego elementu do pierwszego albo od pierwszego do ostatniego, a opcja **Nawigacja** > **Zawijanie** jest włączona. Gra razem z dźwiękiem fokusu zamiast **Przejście z końca wiersza na początek następnego**, a jego wibracja zastępuje wibrację fokusu. Nie gra, gdy strona internetowa sama zawija nawigację.

#### Dźwięk „Dostępne czynności” {#sound-actions-available}

Dźwięk **Dostępne czynności** sygnalizuje, że poza zwykłą obsługą element ma dodatkowe czynności aplikacji. Przykładem są odpowiedź i przekazanie wiadomości w komunikatorze. Zwykłe czynności, takie jak aktywowanie, przytrzymanie, przewijanie i rozwijanie, nie wywołują tego sygnału. Nie słychać go więc na zwykłym przycisku ani na klawiszu klawiatury ekranowej. Dodatkowe czynności znajdziesz w pozycji **Czynności** w sterowaniu czytaniem i w menu SandFly.

SandFly domyślnie nie wibruje przy tym dźwięku. Temat dźwiękowy może dodać wibrację.

Opcja **Szczegółowość** > **Dostępne czynności** określa, kiedy odtworzyć dźwięk.

- **Odtwórz dźwięk przy fokusie** odtwarza sygnał po dźwięku fokusu. To ustawienie domyślne. Jeśli temat nadaje mu wibrację, zastępuje ona wibrację fokusu.
- **Odtwórz dźwięk po odczytaniu** odtwarza sygnał po przeczytaniu pełnego opisu. Jeśli przejdziesz dalej wcześniej, sygnału nie będzie. Gdy mowa jest wyłączona lub wyciszona przez skrypt, sygnał gra po dźwięku fokusu.
- **Odczytuj**: SandFly odczytuje „Dostępne czynności” po elemencie, a dźwięk nie gra. Zobacz [](#verbosity-items).
- **Wyłączone** pomija dźwięk i komunikat.

#### Krótkie sygnały podczas przewijania {#sound-scroll-ticks}

Przewijając listę dwoma palcami, usłyszysz krótki dźwięk przy każdym mijanym elemencie. Im szybciej przesuwasz palce, tym częściej słychać sygnały. Na liście, która nie udostępnia pozycji, dźwięk słychać co 48 dp przesunięcia. Pierwszy sygnał pojawia się, gdy tylko przesunięcie dotrze do aplikacji. Razem z krótkimi sygnałami gra dźwięk przewijania, najwyżej co 250 ms. Jego ton rośnie od początku do końca listy. Gdy SandFly przewija listę sam, odtwarza tylko dźwięk przewijania.

Podczas odtwarzania multimediów przewijanie, którego nie wykonuje palec, nie odtwarza dźwięku przewijania. Gdy aplikacja odtwarza inny dźwięk, np. wiadomość głosową, lub nagrywa z mikrofonu poza połączeniem, przewijanie wykonywane przez samą aplikację nie odtwarza dźwięku przewijania; przewijanie poleceniami SandFly nadal go odtwarza. Gdy przycisk, który rozpoczął nagrywanie, jest przytrzymywany dwukrotnym stuknięciem z przytrzymaniem, przewijanie nie odtwarza dźwięku.

### Wyłącz pojedyncze dźwięki lub wibracje {#sound-individual}

Na ekranie **Dźwięk i wibracje** > **Poszczególne dźwięki i wibracje** w grupie **Dźwięki** jest przełącznik każdego dźwięku, a w grupie **Wibracje** przełącznik każdej wibracji. Domyślnie wszystkie są włączone. Wyłączenie dźwięku zachowuje odpowiadającą mu wibrację, a wyłączenie wibracji zachowuje dźwięk. **Sygnał dźwiękowy** i **Sygnał wibracyjny** nadal pozwalają wyłączyć odpowiednio wszystkie dźwięki lub wszystkie wibracje naraz.

Aby odtworzyć sygnał przed zmianą ustawienia, wykonaj te kroki.

1. Przenieś fokus na przełącznik.
2. Otwórz menu czynności.
3. Wybierz **Odsłuchaj**.

Zmiana ustawienia przełącznika nie odtwarza sygnału.

Na liście **Wibracje** znajdziesz też przełączniki wibracji bez dźwięku, np. **Komunikat**, **Gest krawędziowy: cofnięcie palca** oraz wibracje klawiatury brajlowskiej, takie jak **Klawiatura brajlowska: wpisywanie znaku** i **Klawiatura brajlowska: brak tekstu do usunięcia**. Wyłączenie wibracji wyłącza również wibrację podstawioną w jej miejsce przez temat.

### Tematy dźwiękowe {#sound-themes}

Temat dźwiękowy to zestaw dźwięków i wibracji zastępujących wbudowane sygnały. Każdy temat ma też własne ustawienia **Dźwięki i wibracje kontrolek**, **Dźwięk przestrzenny 3D** i **Nadal odczytuj typ kontrolki**. Wbudowane sygnały należą do tematu **SandFly**, którego nie można usunąć.

Ekran **Dźwięk i wibracje** > **Tematy dźwiękowe** składa się z poniższych części.

- **Utwórz nowy temat dźwiękowy** tworzy nowy temat. Zobacz [](#sound-themes-create).
- **Zainstalowane tematy** pokazują wszystkie zainstalowane tematy. Używany temat ma w podsumowaniu oznaczenie „W użyciu”. Wybierz temat, aby otworzyć jego ustawienia. Zobacz [](#sound-themes-manage).
- **Zainstaluj temat** zawiera **Z pliku**, **Z linku**, **Katalog SandFly** i **Ze źródła**. Zobacz [](#sound-themes-install).
- **Aktualizacje** zawierają **Aktualizuj tematy dźwiękowe automatycznie**, **Sprawdź aktualizacje** i oczekujące aktualizacje. Zobacz [](#sound-themes-updates).

#### Zainstaluj temat dźwiękowy {#sound-themes-install}

Temat jest zapisany w pliku ZIP. Zainstalujesz go na jeden z poniższych sposobów.

- **Z pliku** otwiera systemowy wybór plików. Wskaż plik tematu.
- **Z linku** pozwala wpisać lub wkleić link do pliku tematu albo repozytorium GitHub zawierającego temat. Link musi zaczynać się od `https`. Wybierz **Zainstaluj**.
- **Katalog SandFly** zawiera tematy przesłane przez użytkowników SandFly. Wybierz temat, a potem **Zainstaluj**, **Recenzje** (zobacz [](#scripts-directory-reviews)) lub **Zgłoś**, aby wysłać powód zgłoszenia do twórcy SandFly. **Szukaj** znajduje tematy według nazwy, autora lub osoby, która je opublikowała. **Kategoria**, **Sortuj według**, logowanie, publikowanie, kategorie publikacji, **Twoje publikacje** i **Powiadomienia o recenzjach** działają tak samo jak w przypadku skryptów. Zobacz [](#scripts-directory).
- **Ze źródła** pokazuje listę repozytoriów z GitHuba, GitLaba, Codeberga, Gitei lub Bitbucket. Wybierz **Dodaj źródło** i podaj adres repozytorium, np. `github.com/owner/repository`. Wybierz źródło, aby zobaczyć pliki tematów, a następnie wybierz plik, aby go zainstalować. Na liście jest początkowo repozytorium tematów SandFly. **Usuń źródło** usuwa je z listy i zachowuje tematy z niego zainstalowane.
- Otwórz plik tematu za pomocą SandFly z menedżera plików lub z pobranych plików przeglądarki. Możesz też udostępnić plik lub link do SandFly z innej aplikacji. Wybierz **Zainstaluj temat dźwiękowy**.

Przed instalacją zobaczysz autora, opis, liczbę dźwięków i wibracji, licencję oraz pominięte pliki. Wybierz **Zainstaluj i użyj**, aby od razu przełączyć temat, lub **Zainstaluj**, aby pozostać przy bieżącym. Temat o tej samej nazwie zastąpi poprzedni.

Uwaga: Zegarki nie mają menedżera wyboru plików. Instaluj na nich tematy z linku. **Katalog SandFly**, **Ze źródła** i aktualizacje są dostępne tylko na telefonach.

#### Wybierz temat lub zmień jego ustawienia {#sound-themes-manage}

1. Otwórz **Dźwięk i wibracje** > **Tematy dźwiękowe**.
2. W sekcji **Zainstalowane tematy** wybierz temat. Otworzą się jego ustawienia:
   - **Użyj tego tematu** włącza temat wraz z jego ustawieniami dźwięków kontrolek. Opcji nie ma przy używanym temacie.
   - **Dźwięki i wibracje kontrolek**, **Dźwięk przestrzenny 3D** i **Nadal odczytuj typ kontrolki** to ustawienia dźwięków kontrolek w tym temacie. Zobacz [](#sound-control-sounds).
   - **Dźwięki** to dźwięki tematu. Zobacz [](#sound-themes-replace).
   - **Informacje o temacie** pokazują autora, opis, liczbę dźwięków i wibracji, licencję i stronę internetową.
   - **Zapisz jako plik tematu** zapisuje temat w pliku ZIP do udostępnienia.
   - **Ustaw wersję** ustawia wersję w pliku `theme.json` tematu, np. `1.2`.
   - **Opublikuj w katalogu SandFly** przesyła temat do katalogu. Jeśli temat nie ma wersji, SandFly najpierw o nią prosi. Temat jest rozpoznawany po nazwie: nazwa należy do pierwszego konta, które ją opublikowało, a każda kolejna publikacja wymaga wyższej wersji. Temat z takimi samymi dźwiękami jak temat już obecny w katalogu jest odrzucany, nawet pod inną nazwą.
   - **Usuń** usuwa temat. Ta opcja jest niedostępna dla tematu **SandFly**.

Ustawienia i dźwięki tematu, który nie jest używany, można zmieniać i odsłuchiwać. Używany temat pozostaje w użyciu. Menu czynności każdego tematu na liście zawiera **Użyj tego tematu**, **Dźwięki**, **Zapisz jako plik tematu** i **Usuń**.

#### Aktualizuj tematy dźwiękowe {#sound-themes-updates}

SandFly raz dziennie sprawdza, czy tematy zainstalowane z katalogu SandFly lub ze źródła mają nowsze wersje. Temat jest nowszy, gdy `version` w jego pliku `theme.json` jest wyższa. Aby sprawdzić od razu, wybierz **Tematy dźwiękowe** > **Sprawdź aktualizacje**.

Gdy opcja **Aktualizuj tematy dźwiękowe automatycznie** jest włączona, SandFly instaluje nowsze wersje bez pytania. Używany temat pozostaje w użyciu z ustawieniami nowej wersji. Gdy opcja jest wyłączona, nowsze wersje są widoczne w grupie **Aktualizacje**. Wybierz jedną z nich, aby otworzyć okno instalacji. Tematy zainstalowane z pliku lub z linku nie są aktualizowane.

#### Zastąp wybrane dźwięki {#sound-themes-replace}

Każdy dźwięk tematu możesz zastąpić plikiem dźwiękowym. Jeśli chcesz zmienić dźwięki bez instalowania tematu, użyj tematu **SandFly**.

1. Otwórz **Dźwięk i wibracje** > **Tematy dźwiękowe**.
2. Wybierz temat, a potem **Dźwięki**.
3. Wybierz dźwięk. Tytuł okna podaje nazwę dźwięku i nazwę jego pliku, np. „Kliknięcie (tick)”.
4. Wybierz jedną z opcji.
   - **Wybierz plik dźwiękowy** otwiera systemowy wybór plików. Plik może mieć do 5 MB i być w formacie WAV, OGG, MP3 lub FLAC.
   - **Wybierz z folderu** pokazuje pliki dźwiękowe i podfoldery wybranego folderu. Za pierwszym razem otwiera się systemowy wybór folderu. Zobacz [](#sound-themes-folder).
   - **Zmień folder** otwiera systemowy wybór folderu, w którym wskażesz inny folder dla **Wybierz z folderu**. Opcja jest widoczna po wybraniu folderu.
   - **Odsłuchaj** odtwarza dźwięk.
   - **Brak dźwięku** wycisza to zdarzenie.
   - **Użyj dźwięku SandFly** przywraca wbudowany dźwięk.

W podsumowaniu każdego dźwięku jest **Dźwięk SandFly**, **Dźwięk tematu** lub **Brak dźwięku**. **Odblokowanie** nie ma wbudowanego dźwięku, więc do czasu wybrania pliku pokazuje **Brak dźwięku**. Te same działania są w menu czynności dźwięku pod nazwami **Odsłuchaj**, **Wyłącz dźwięk**, **Użyj dźwięku SandFly** i **Wybierz plik dźwiękowy**. Opcja **Przywróć wszystkie dźwięki SandFly** usuwa zmiany dźwięków tematu i przywraca wbudowane.

Na tej liście znajdziesz również dźwięki spoza ekranu **Poszczególne dźwięki i wibracje**. **Zmiana głośności** jest odtwarzana przy każdym kroku regulacji, gdy w opcji **Informacja zwrotna o zmianie głośności** wybrano sygnał. Zobacz [](#buttons). Dźwięki klawiatury brajlowskiej słychać po włączeniu **Dźwięki pisania** w jej ustawieniach. Zobacz [](#braille).

#### Dźwięki innych zdarzeń {#sound-themes-event-sounds}

Pod wbudowanymi dźwiękami lista **Dźwięki** zawiera zdarzenia bez wbudowanego dźwięku. Odtwarzają one tylko dźwięk wybrany przez ciebie lub nadany przez temat, więc dopóki go nie wybierzesz, nic się nie zmienia. W ich podsumowaniu jest **Brak dźwięku** lub **Dźwięk tematu**. **Brak dźwięku** usuwa dźwięk. Te zdarzenia nie mają wibracji ani przełącznika na ekranie **Poszczególne dźwięki i wibracje**.

- **Pisanie**: **Wpisanie znaku**, **Wpisanie wielkiej litery**, **Wpisanie spacji**, **Wstawienie nowego wiersza**, **Wpisanie znaku w polu hasła** i **Usunięcie znaku**. Grają przy każdej klawiaturze, ekranowej i fizycznej, z wyjątkiem klawiatury brajlowskiej, która ma własne dźwięki pisania. Słowo zastąpione przez klawiaturę, np. poprawka lub podpowiedź, nie odtwarza dźwięku pisania. Gdy gra **Wpisanie znaku w polu hasła**, SandFly nie mówi „punktor” przy każdym znaku wpisanym w polu hasła.
- **Edytowanie tekstu**: **Usunięcie tekstu**, gdy naraz usunięto więcej niż jeden znak, oraz **Wycięcie tekstu**, **Skopiowanie tekstu** i **Wklejenie tekstu** dla poleceń SandFly **Wytnij**, **Kopiuj** i **Wklej**.
- **Poruszanie się po tekście**: **Przejście o znak**, **Przejście o słowo**, **Przejście o wiersz** i **Przejście o akapit**. W edytowanym polu tekstowym dźwięk gra zamiast **Przesunięcie kursora tekstowego**.
- **Element z fokusem**: **Nagłówek**, **Tekst pogrubiony** i **Kursywa** (tekst z pogrubioną lub pochyloną częścią), **Element nieaktywny**, **Zaznaczone** i **Niezaznaczone** (pola wyboru i przyciski opcji), **Przełącznik włączony** i **Przełącznik wyłączony** (przełączniki i przyciski przełączania) oraz **Pierwszy element listy** i **Ostatni element listy**. Grają razem z dźwiękiem fokusu. **Zaznaczone**, **Niezaznaczone**, **Przełącznik włączony** i **Przełącznik wyłączony** grają też, gdy kliknięcie zmienia stan, oraz gdy kafelek szybkich ustawień po kliknięciu zgłasza nowy stan. Ostatni element listy jest rozpoznawany tylko wtedy, gdy aplikacja podaje liczbę elementów.
- **Zmiany na ekranie**: **Otwarcie okna dialogowego**; **Otwarcie okna wyskakującego** i **Zamknięcie okna wyskakującego** dla menu podręcznych, list rozwijanych i opcji aplikacji na ekranie głównym; **Rozwinięcie** i **Zwinięcie**, gdy kliknięcie rozwija lub zwija element; **Pasek postępu osiągnął 100%**, gdy pasek postępu śledzony przez SandFly dochodzi do 100%. **Zamknięcie okna wyskakującego** gra tylko dla okna wyskakującego we własnym oknie. Okna wyskakujące klawiatury ekranowej nie odtwarzają żadnego z tych dźwięków. Gdy opcja **Dźwięk i wibracje** > **Dźwięki okien dialogowych i wyskakujących zastępują dźwięk Zmiana okna** jest włączona, zmiana okna, przy której gra **Otwarcie okna dialogowego**, **Otwarcie okna wyskakującego** lub **Zamknięcie okna wyskakującego**, nie odtwarza dźwięku **Zmiana okna**.
- **SandFly**: **SandFly włączony** i **SandFly wyłączony**, **Mowa włączona** i **Mowa wyłączona** (polecenie **Włącz lub wyłącz mowę**), **Dotyk bezpośredni włączony** i **Dotyk bezpośredni wyłączony**, **Tłumaczenie automatyczne włączone** i **Tłumaczenie automatyczne wyłączone** (pozycja sterowania czytaniem **Automatyczne tłumaczenie**) oraz **Przetłumaczenie mowy**, gdy automatyczne tłumaczenie przetłumaczy mowę lub powiadomienie.

#### Wybierz dźwięki z folderu {#sound-themes-folder}

**Wybierz z folderu** pokazuje zawartość jednego folderu w telefonie. Wybierz dźwięk, a potem **Wybierz z folderu**. Za pierwszym razem wskaż folder w systemowym wyborze folderu.

Lista pokazuje najpierw podfoldery, a potem pliki dźwiękowe, w obu grupach według nazwy. Z jednego folderu wyświetla się do 2000 pozycji.

- Plik, na którym jest fokus ułatwień dostępu, jest odtwarzany. Przeniesienie fokusu z pliku zatrzymuje odtwarzanie.
- Wybierz plik, aby użyć go dla dźwięku.
- Wybierz podfolder, aby wyświetlić jego zawartość. **Folder nadrzędny** lub Wstecz wraca do folderu wyżej.

Jeśli folder zostanie usunięty albo SandFly nie może go już odczytać, systemowy wybór folderu otworzy się ponownie.

#### Utwórz temat dźwiękowy {#sound-themes-create}

1. Otwórz **Dźwięk i wibracje** > **Tematy dźwiękowe**.
2. Wybierz **Utwórz nowy temat dźwiękowy**.
3. W polu **Nazwa** wpisz nazwę inną niż nazwy zainstalowanych tematów. Pola **Opis**, **Autor**, **Wersja** i **Strona internetowa** są opcjonalne.
4. Wybierz **OK**, aby otworzyć listę dźwięków tematu.
5. Ustaw **Dźwięki i wibracje kontrolek**, **Dźwięk przestrzenny 3D** i **Nadal odczytuj typ kontrolki**. Wybierz plik dla każdego dźwięku, który chcesz zastąpić.
6. Wybierz **Zapisz**, aby zapisać i włączyć temat, albo **Zapisz jako plik tematu**, aby zapisać go jako ZIP bez włączania.

Aby wyjść bez zapisu, wróć i wybierz **Odrzuć**. Przycisk **Edytuj dalej** wraca do tematu. Jeśli zostawisz **Dźwięki i wibracje kontrolek** bez zmian, SandFly włączy je podczas zapisu tematu zawierającego dźwięki kontrolek.

#### Pliki tematów {#sound-themes-files}

Plik tematu to archiwum ZIP z plikiem `theme.json` i plikami dźwiękowymi w tym samym katalogu. W archiwum może to być też jeden katalog niżej, jak w plikach ZIP eksportowanych przez GitHuba. Repozytorium z plikiem `theme.json` i dźwiękami w katalogu głównym jest więc gotowym tematem. Możesz też zainstalować ZIP z samymi dźwiękami. Temat otrzyma wtedy nazwę pliku.

- Nazwij każdy plik tak jak zastępowany dźwięk. Użyj rozszerzenia jego formatu, np. `focus.wav` lub `tick.ogg`. Nazwę pliku zobaczysz w oknie dźwięku na ekranie **Dźwięki**. Temat może zawierać tylko dźwięki, które zmienia.
- Obsługiwane są WAV, OGG, MP3, FLAC, M4A, AAC i Opus. Limit to 5 MB na plik i 50 MB na temat. Pliki, których Android nie może odtworzyć, są pomijane przy instalacji.
- W `theme.json` można określić nazwę, autora, opis, licencję i stronę tematu. Można także ustawić dźwięki kontrolek i wibracje oraz wskazać, które zdarzenia mają być bez dźwięku. Każda wibracja może mieć do trzech postaci dla różnych typów wibracji.
- Pliki licencji i opisu, np. `LICENSE.txt` lub `README.md`, zostają w temacie. Pozostałe pliki są pomijane.

Pełny format wraz z nazwami wszystkich dźwięków i wibracji opisuje [dokumentacja tematów dźwiękowych](https://github.com/aaron-gh/SandFly/blob/master/themes.md).

### Dźwięki i wibracje kontrolek {#sound-control-sounds}

Gdy dźwięki kontrolek są włączone, po przeniesieniu fokusu na kontrolkę usłyszysz dźwięk i poczujesz wibrację jej typu. Zastępują one zwykłe sygnały fokusu. SandFly nie odczytuje wtedy typu kontrolki, np. słowa „przycisk”. Dostępne są dźwięki dla przycisków, pól wyboru (także przełączników i przycisków przełączania), przycisków opcji, pól edycji, list rozwijanych, suwaków, pasków postępu, obrazów, zegarów, kart, pozycji menu i listy, a na stronach także linków i elementów drzewa.

Aby włączyć dźwięki kontrolek, wykonaj te kroki.

1. Otwórz **Dźwięk i wibracje** > **Tematy dźwiękowe**.
2. W ustawieniach używanego tematu włącz **Dźwięki i wibracje kontrolek**. Opcja jest domyślnie wyłączona.

W ustawieniach bieżącego tematu znajdziesz trzy związane opcje.

- **Dźwięki i wibracje kontrolek** włączają odpowiednie sygnały.
- **Dźwięk przestrzenny 3D** określa, kiedy odtwarzać dźwięk z położenia kontrolki. Zobacz [](#sound-3d-audio).
- **Nadal odczytuj typ kontrolki** dodaje nazwę jej typu po dźwięku. Domyślnie jest włączona w temacie **SandFly**, a w innych wyłączona, chyba że temat ustawia ją inaczej.

Jeśli element sam nie jest kontrolką, np. wiersz ustawień, SandFly odtwarza dźwięk pierwszej kontrolki w środku, takiej jak przełącznik. Gdy nie ma kontrolki, używa dźwięku typu elementu, np. pozycji listy. Klawisze klawiatury ekranowej zachowują zwykły dźwięk fokusu. Wibracja kontrolki działa również po wyłączeniu **Sygnał dźwiękowy**, więc kontrolki można rozróżniać po wibracji. Jeśli dźwięk danego typu wyłączysz w **Poszczególne dźwięki i wibracje** lub temat ustawia go jako **Brak dźwięku**, SandFly odtworzy zwykły dźwięk fokusu i odczyta typ kontrolki.

Każdy temat zapamiętuje własne ustawienia dźwięków kontrolek. Przy zmianie tematu zmieniają się też te ustawienia.

#### Dźwięk przestrzenny 3D {#sound-3d-audio}

Dźwięk może dochodzić z miejsca, w którym znajduje się kontrolka. Jeśli kontrolka jest po lewej, słychać ją z lewej strony, a jeśli jest wysoko, dźwięk dochodzi z góry. Tryb 3D wykorzystuje pomiary tego, jak dźwięk z różnych kierunków dociera do głowy. Bez niego położenie jest oddawane tylko w poziomie.

W opcji **Dźwięk przestrzenny 3D** wybierz jedno z poniższych ustawień.

- **Podczas używania słuchawek** to opcja domyślna. Dźwięk 3D działa, gdy SandFly odtwarza przez słuchawki przewodowe lub USB, zestaw lub słuchawki Bluetooth albo aparaty słuchowe. Od Androida 13 SandFly sprawdza, gdzie faktycznie odtwarza. Podłączony głośnik Bluetooth lub zestaw samochodowy, przez który nie gra dźwięk SandFly, się nie liczy. W starszym Androidzie liczą się dowolne podłączone słuchawki.
- **Zawsze** włącza dźwięk 3D również w głośniku telefonu.
- **Nigdy, tylko lewy i prawy kanał** zachowuje położenie tylko w lewo i w prawo.
- **Dźwięk 3D w słuchawkach, poza nimi na środku** działa w słuchawkach tak jak **Podczas używania słuchawek**. W głośniku telefonu i na innych wyjściach dźwięki grają pośrodku, bez przesuwania w lewo i w prawo.

### Ustawienia wyjścia audio {#sound-audio-output}

Na ekranie **Wyjście audio** w ustawieniach SandFly znajdziesz poniższe opcje.

- **Urządzenie odtwarzające** określa, gdzie słychać mowę i dźwięki. Zobacz [](#sound-output-device).
- **Urządzenia, które zmieniają wyjście audio** wybiera urządzenia, których podłączenie przenosi dźwięk SandFly na inne wyjście. Zobacz [](#sound-speaker-devices).
- **Wyjście audio po podłączeniu wybranego urządzenia** określa, gdzie słychać dźwięk SandFly, gdy jedno z tych urządzeń jest podłączone. Zobacz [](#sound-speaker-devices).
- **Włączaj tryb głośnomówiący po odsunięciu telefonu od ucha** przełącza rozmowy między słuchawką telefonu a jego głośnikiem. Zobacz [](#sound-calls).
- **Odtwarzaj mowę tylko na telefonie podczas przesyłania ekranu** pozostawia dźwięk SandFly na telefonie. Zobacz [](#sound-casting).
- **Przywracaj prawidłowe wyjście dźwięku dostępności po rozmowach** przywraca wyjście dźwięku po rozmowie. Zobacz [](#sound-calls).
- **Kanał audio SandFly** ustala, której głośności używają mowa i dźwięki. Zobacz [](#sound-speech-volume).
- **Wyciszanie tła** ścisza inne dźwięki na czas mowy SandFly. Zobacz [](#sound-ducking).
- **Poziom wyciszania tła**: zobacz [](#sound-ducking).
- **Nie usypiaj urządzeń Bluetooth** i **Poziom szumu podtrzymującego**. Zobacz [](#sound-bluetooth-keep-awake).
- **Dźwięk o niskim opóźnieniu** przyspiesza rozpoczęcie odtwarzania. Zobacz [](#sound-low-latency).

### Wybierz urządzenie odtwarzające {#sound-output-device}

W menu **Wyjście audio** > **Urządzenie odtwarzające** wybierasz, gdzie słychać mowę i dźwięki SandFly.

- **Domyślne urządzenie systemowe** pozostawia wybór Androidowi. To wartość domyślna.
- **Głośnik telefonu** odtwarza dźwięk na głośniku telefonu również przy podłączonych słuchawkach Bluetooth lub przewodowych.
- Możesz wybrać po nazwie podłączone urządzenie, np. Bluetooth, przewodowe, USB lub aparat słuchowy. Lista pokazuje aktualnie podłączone urządzenia.

Po wybraniu urządzenia Bluetooth dźwięk jest kierowany przez Androida, tak jak przy **Domyślne urządzenie systemowe**. Dzięki temu urządzenie nie przechodzi w tryb rozmowy. Jeśli Android skieruje dźwięk na inne urządzenie mimo połączenia z wybranym, dźwięk pozostanie na drugim urządzeniu. Urządzenia przewodowe, USB i aparaty słuchowe otrzymują dźwięk bezpośrednio.

Wybór zostaje zapisany po podłączeniu lub odłączeniu urządzenia oraz po rozpoczęciu odtwarzania w innej aplikacji. Jeśli wybrane urządzenie jest odłączone, przy jego nazwie pojawia się informacja o odłączeniu. Do chwili ponownego połączenia dźwięk kieruje Android. Android wybiera też wyjście podczas rozmów i gdy inna aplikacja używa mikrofonu na potrzeby rozmowy lub asystenta głosowego.

Pozycja **Urządzenie odtwarzające** w sterowaniu czytaniem zmienia wyjście po przesunięciu palcem w górę lub w dół. Zobacz [](#sound-reading-controls).

### Zmień wyjście audio przy wybranych urządzeniach {#sound-speaker-devices}

Ekran **Wyjście audio** > **Urządzenia, które zmieniają wyjście audio** pokazuje aktualnie podłączone urządzenia Bluetooth, przewodowe i USB oraz urządzenia podłączane wcześniej, gdy SandFly był włączony. Gdy zaznaczone urządzenie jest podłączone, mowa i dźwięki SandFly grają na wyjściu ustawionym w opcji **Wyjście audio po podłączeniu wybranego urządzenia**, niezależnie od opcji **Urządzenie odtwarzające**. Możesz np. zaznaczyć głośnik Bluetooth, aby odtwarzał muzykę, a mowę słyszeć z telefonu. Słuchawki douszne pozostaw odznaczone, aby słyszeć w nich mowę.

Urządzenia są zapisywane według nazw. Dwa o tej samej nazwie mają jedną pozycję na liście. Jeśli niczego jeszcze nie podłączono, zobaczysz „Nie podłączono jeszcze żadnych urządzeń Bluetooth ani przewodowych”.

**Wyjście audio** > **Wyjście audio po podłączeniu wybranego urządzenia** określa, gdzie słychać mowę i dźwięki, gdy zaznaczone urządzenie jest podłączone:

- **Głośnik telefonu** to wartość domyślna.
- **Słuchawki przewodowe** to słuchawki przewodowe lub USB albo urządzenie audio USB. Możesz np. zaznaczyć głośnik Bluetooth i wybrać **Słuchawki przewodowe**, aby słyszeć mowę w słuchawkach przewodowych, gdy muzyka gra na głośniku.
- Możesz wybrać po nazwie podłączone urządzenie. Lista pokazuje aktualnie podłączone urządzenia z wyjątkiem zaznaczonych i przewodowych.

Gdy wybrane wyjście nie jest podłączone, mowa i dźwięki grają na głośniku telefonu. Wybrane urządzenie Bluetooth otrzymuje dźwięk przez Androida, tak jak w opcji **Urządzenie odtwarzające**. Ustawienie jest niedostępne, dopóki w **Urządzenia, które zmieniają wyjście audio** nie zaznaczysz urządzenia.

### Wybierz kanał audio SandFly {#sound-speech-volume}

W menu **Wyjście audio** > **Kanał audio SandFly** wybierz, która głośność ma regulować mowę i dźwięki SandFly.

- **Głośność dostępności** to wartość domyślna.
- **Głośność multimediów** używa głośności multimediów w Androidzie.
- **Głośność dzwonka** odtwarza mowę tak jak dzwonek. Pozostaje ona na telefonie przy przesyłaniu multimediów na inne urządzenie, może grać w głośniku przy podłączonych słuchawkach i milknie w trybie cichym.
- **Głośność rozmowy, słuchawka telefonu** odtwarza mowę tak jak rozmowę, przez słuchawkę przy uchu, jeśli nie podłączono zestawu słuchawkowego.

Gdy **Urządzenie odtwarzające** kieruje dźwięk do głośnika telefonu, urządzenia przewodowego, USB lub aparatu słuchowego, mowa korzysta z głośności dostępności.

Gdy mowa nie korzysta z głośności dostępności, Android odtwarza dźwięki ułatwień dostępu innych aplikacji, np. sygnały dyktowania, z głośnością multimediów.

Pozycja **Kanał audio SandFly** w sterowaniu czytaniem przełącza wybór rodzaju głośności. Pozycja **Głośność dostępności** podnosi lub obniża tę głośność. Zobacz [](#sound-reading-controls).

Polecenie **Przełącz mowę na głośnik do rozmów** z grupy **Mowa** przełącza **Kanał audio SandFly** na **Głośność rozmowy, słuchawka telefonu** i z powrotem na wcześniej wybraną głośność, a jeśli jest nieznana, na **Głośność dostępności**. SandFly podaje głośność, na którą przełączył. Polecenie domyślnie nie ma gestu. Zobacz [](#gestures-change). Zmienia tylko to, gdzie grają mowa i dźwięki SandFly, a nie dźwięk innych aplikacji.

### Ścisz inne dźwięki podczas mowy {#sound-ducking}

**Wyjście audio** > **Wyciszanie tła** ścisza pozostałe dźwięki, np. muzykę, gdy SandFly mówi. Domyślnie opcja jest włączona. Możesz ją przełączać za pomocą pozycji **Wyciszanie tła** w sterowaniu czytaniem lub polecenia **Wyciszanie tła** w grupie **Mowa**.

**Wyjście audio** > **Poziom wyciszania tła** określa, jak bardzo ściszane są inne dźwięki:

- **Domyślne ustawienie systemu** (domyślnie): Android ścisza inne dźwięki o własną stałą wartość. Niektóre aplikacje zamiast tego wstrzymują odtwarzanie.
- Od **Głośność multimediów 90%** do **Głośność multimediów 5%**: gdy odtwarzane są multimedia, a SandFly mówi, SandFly zmniejsza głośność multimediów do tego procentu jej wartości i przywraca ją 0,5 sekundy po zakończeniu mowy. Głośność multimediów pozostaje co najmniej na jednym kroku. Jeśli Ty lub aplikacja zmienicie głośność multimediów, gdy jest zmniejszona, nowa głośność zostaje. Jeśli SandFly zatrzyma się przy zmniejszonej głośności, przywróci ją przy następnym uruchomieniu, chyba że głośność się zmieniła. Gdy **Kanał audio SandFly** ma wartość **Głośność multimediów**, używane jest wyciszanie Androida, bo zmniejszenie głośności multimediów ściszyłoby też mowę. Zobacz [](#sound-speech-volume).

Aby inne dźwięki zachowały głośność, wyłącz **Wyciszanie tła**.

Inne dźwięki nie są ściszane, gdy mowa SandFly jest odtwarzana na innym wyjściu, np. mowa na głośniku telefonu, a muzyka na głośniku Bluetooth. Zobacz [](#sound-output-device) i [](#sound-speaker-devices).

### Dźwięk o niskim opóźnieniu {#sound-low-latency}

**Wyjście audio** > **Dźwięk o niskim opóźnieniu** korzysta z najszybszego toru audio urządzenia, aby szybciej zacząć odtwarzanie sygnałów i mowy. Opcja jest domyślnie włączona na telefonach i tabletach, a wyłączona na zegarkach. Wyłącz ją, jeśli mowa lub sygnały się rwą albo brzmią niewłaściwie.

- Od Androida 11 szybki tor działa dla mowy. We wcześniejszych wersjach korzystają z niego tylko dźwięki.
- Mowa działa zwykłym torem podczas rozmowy i krótko po jej rozpoczęciu lub zakończeniu, podczas nagrywania przez mikrofon oraz z syntezatorami odtwarzającymi dźwięk samodzielnie. Gdy połączenie dzwoni, mowa używa szybkiego toru, dzięki czemu nie trafia do słuchawki telefonu.
- Wznowienie mowy w środku słowa po pauzie wymaga opcji **Dźwięk o niskim opóźnieniu**. Zobacz [](#speech-pause). Po jej wyłączeniu efekty głosu działają tylko wtedy, gdy urządzenie je obsługuje jako efekt audio. Zobacz [](#voice-effects).

### Nie usypiaj urządzeń Bluetooth {#sound-bluetooth-keep-awake}

Niektóre słuchawki i głośniki Bluetooth wyłączają dźwięk po pewnym czasie ciszy i ucinają początek kolejnej wypowiedzi, zanim go ponownie włączą. **Wyjście audio** > **Nie usypiaj urządzeń Bluetooth** odtwarza prawie cichą ścieżkę, gdy mowa SandFly gra na urządzeniu Bluetooth, więc urządzenie nie wyłącza dźwięku:

- **Wyłączone** to wartość domyślna.
- **30 sekund**, **1 minuta**, **5 minut** lub **15 minut**: ścieżka gra przez ten czas po ostatniej mowie lub dźwięku SandFly. Następna mowa lub dźwięk uruchamia ją ponownie.
- **Zawsze, gdy połączone**: ścieżka gra przez cały czas, gdy dźwięk SandFly trafia do podłączonego urządzenia Bluetooth.

Ścieżka jest odtwarzana jako dźwięk multimediów, z głośnością multimediów. Zatrzymuje się, gdy multimedia przechodzą na inne wyjście, podczas rozmów i gdy aplikacja nagrywa przez mikrofon. Nie ścisza innych dźwięków. SandFly nie traktuje jej jako odtwarzania multimediów: warunek reguł **Odtwarzanie multimediów**, opcja powiadomień **Podczas odtwarzania multimediów** i przyciski głośności działają tak jak bez niej. Android i inne aplikacje traktują ją jako odtwarzanie multimediów, więc przy wyłączonym ekranie przyciski głośności zmieniają w tym czasie głośność multimediów.

**Wyjście audio** > **Poziom szumu podtrzymującego** określa, co gra ścieżka: **Cisza** (wartość domyślna) lub cichy szum od -90 do -50 dBFS. Niektóre urządzenia traktują bardzo cichy dźwięk jak ciszę i mimo to wyłączają dźwięk. Dla nich wybierz wyższy poziom. Zacznij od -90 dBFS i wybieraj kolejny poziom, aż mowa będzie słyszalna od początku. Ustawienie jest widoczne, gdy **Nie usypiaj urządzeń Bluetooth** ma inną wartość niż **Wyłączone**.

Gdy ścieżka gra, telefon utrzymuje otwarte połączenie audio z urządzeniem. Słuchawki połączone jednocześnie z dwoma urządzeniami pozostają przy telefonie i mogą nie przełączyć się na dźwięk z drugiego urządzenia. Otwarte połączenie zużywa więcej baterii w telefonie i w urządzeniu, najbardziej przy **Zawsze, gdy połączone**.

### Pozostaw mowę na telefonie podczas przesyłania ekranu {#sound-casting}

**Wyjście audio** > **Odtwarzaj mowę tylko na telefonie podczas przesyłania ekranu** pozostawia mowę i dźwięki SandFly na telefonie przy przesyłaniu lub powielaniu obrazu na telewizorze albo głośniku. Gdy opcja jest włączona, dźwięku SandFly nie ma też w nagraniach ekranu. Domyślnie opcja jest wyłączona. Wymaga Androida 10 lub nowszego.

### Połączenia {#sound-calls}

Na ekranie **Wyjście audio** są dwie opcje dotyczące rozmów.

**Włączaj tryb głośnomówiący po odsunięciu telefonu od ucha** przenosi rozmowę na głośnik po odsunięciu telefonu i z powrotem do słuchawki po przyłożeniu go do ucha. Domyślnie opcja jest wyłączona. Wymaga Androida 12 lub nowszego. Działa, gdy SandFly jest włączony i niewstrzymany. Zmienia wyjście tylko między słuchawką telefonu a jego głośnikiem. Zestawy słuchawkowe Bluetooth i przewodowe pozostają w użyciu. Rozmowa rozpoczęta z telefonem odsuniętym od ucha od razu trafia na głośnik.

Do działania potrzebne jest uprawnienie, którego Android nie przyznaje czytnikom ekranu. Dopóki go brakuje, podsumowanie pokazuje polecenie, które je przyznaje. Możesz skorzystać z jednego z poniższych sposobów.

- Uruchom Shizuku i włącz opcję. SandFly uzyska uprawnienie przez Shizuku. Zobacz [](#updates).
- Uruchom polecenie przez adb. Aby je skopiować, otwórz menu czynności ustawienia i wybierz **Skopiuj polecenie**. Potem wróć na ekran **Wyjście audio**. Bez Shizuku przełącznik stanie się dostępny po przyznaniu uprawnienia.

SandFly sprawdza, czy trzymasz telefon przy uchu, za pomocą czujnika zbliżeniowego.

**Przywracaj prawidłowe wyjście dźwięku dostępności po rozmowach** przywraca wyjście audio, gdy po rozmowie np. w komunikatorze Android pozostawi dźwięk ułatwień dostępu w słuchawce telefonu. Domyślnie opcja jest wyłączona. Wymaga Androida 13 lub nowszego oraz Shizuku albo dostępu root. Przy włączaniu może pojawić się prośba o zezwolenie na dostęp do Shizuku. Bez Shizuku podsumowanie pokazuje polecenie adb do jednorazowego resetu dźwięku. Otwórz menu czynności ustawienia i wybierz **Skopiuj polecenie**, żeby je skopiować. Polecenie nie działa na każdym urządzeniu.

### Sterowanie dźwiękiem i głośnością podczas czytania {#sound-reading-controls}

Przesunięcie palcem w górę lub w dół zmienia wartość wybranej pozycji. Poniższe pozycje możesz dodać na ekranie **Sterowanie czytaniem**. Zobacz [](#commands).

- **Urządzenie odtwarzające** przełącza wartości ustawienia **Urządzenie odtwarzające**.
- **Kanał audio SandFly** przełącza rodzaj głośności ustawiany w opcji **Kanał audio SandFly**.
- **Wyciszanie tła** włącza lub wyłącza **Wyciszanie tła**.
- **Głośność dostępności** podnosi lub obniża głośność dostępności.
- **Głośność multimediów**, **Głośność połączenia**, **Głośność dzwonka**, **Głośność powiadomień** i **Głośność alarmu** zmieniają odpowiednią głośność o jeden krok i podają nową wartość. Zmiana głośności dzwonka lub powiadomień z wyciszonej na słyszalną lub odwrotnie wymaga dostępu do trybu Nie przeszkadzać.
- **Tryb dźwięku** ustawia dźwięk, wibracje lub wyciszenie. Przełączanie wyciszenia wymaga dostępu do trybu Nie przeszkadzać.

Polecenie **Włącz lub wyłącz tryb Nie przeszkadzać** z grupy **Czynności systemowe** włącza lub wyłącza tryb Nie przeszkadzać i mówi „Tryb Nie przeszkadzać włączony” lub „Tryb Nie przeszkadzać wyłączony”. Domyślnie nie ma gestu. Wymaga dostępu do trybu Nie przeszkadzać. Bez niego SandFly otwiera ustawienie, w którym można go przyznać. Zobacz [](#commands).
