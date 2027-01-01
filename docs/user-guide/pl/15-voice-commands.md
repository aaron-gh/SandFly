## Polecenia głosowe {#voice-commands}

Poleceniami głosowymi możesz przenosić fokus, czytać i edytować tekst, otwierać aplikacje, aktywować elementy ekranu, dzwonić, wysyłać wiadomości i opisywać ekran. Możesz też w jednej wypowiedzi podać kilka poleceń do wykonania po kolei. Na ekranie **Polecenia głosowe** dodasz własne zwroty, wybierzesz, czy niezrozumiałe polecenia ma obsługiwać AI, ustawisz limit czasu edycji głosowej i znajdziesz listę wypowiedzi, których SandFly nie zrozumiał.

Pełny wykaz zwrotów znajdziesz w [](#appendix-voice-commands).

### Użyj polecenia głosowego {#voice-commands-start}

1. Użyj polecenia **Użyj polecenia głosowego**. W układzie gestów SandFly przesuń palec w prawo, a potem w górę. Zobacz [](#appendix-gestures).
2. Powiedz polecenie.

W oknie **Używanie poleceń głosowych podczas korzystania z SandFly** pojawiają się przykładowe zwroty. Wybierz **Używaj poleceń głosowych**, aby rozpocząć nagrywanie. Jeśli chcesz pominąć to okno przy kolejnych użyciach, odznacz **Zawsze pokazuj ten komunikat**.

Polecenia głosowe wymagają dostępu do mikrofonu. SandFly używa mechanizmu rozpoznawania mowy wybranego w menu **Pisanie** > **Dyktowanie**. Zobacz [](#typing).

Polecenia głosowe są niedostępne podczas konfiguracji urządzenia i przy zablokowanym ekranie. Jeśli ekran jest zablokowany, SandFly informuje o tym i podaje gest otwierający menu SandFly.

Aby wyświetlić listę, powiedz „Pomoc” lub „Co mogę powiedzieć?”. Otworzy się **Przegląd poleceń głosowych**.

Polecenie **Użyj polecenia głosowego** jest też w grupie **Czynności systemowe**. Możesz uruchamiać je skrótem klawiszowym albo pozycją menu. O dodawaniu pozycji do menu SandFly przeczytasz w [](#commands-edit-menu).

### Wpisz polecenie {#voice-commands-typed}

**Wpisz polecenie brajlem** i **Wpisz polecenie na klawiaturze** z grupy **Czynności systemowe** w ustawieniach **Polecenia** przyjmują polecenie głosowe jako tekst zamiast mowy. Domyślnie żadne z nich nie ma gestu ani skrótu klawiszowego. Tekst działa tak samo jak te same wypowiedziane słowa, z tymi samymi komunikatami: nazwy poleceń, nazwy makr, własnych menu i poleceń skryptów, własne polecenia głosowe, wzorce fraz, np. „zadzwoń do Anny” lub „otwórz Telegram”, łańcuchy poleceń oraz usługa AI, gdy włączona jest opcja **Używaj AI do interpretacji poleceń głosowych**. Zobacz [](#voice-commands-phrases). Wpisane polecenia nie wymagają mikrofonu i są niedostępne przy zablokowanym ekranie.

- **Wpisz polecenie brajlem** pokazuje powierzchnię brajlowską na całym ekranie. Zobacz [](#braille-commands-command-line).
- **Wpisz polecenie na klawiaturze** otwiera u góry ekranu pole dla klawiatury fizycznej. SandFly odczytuje każdy wpisany znak. Backspace usuwa ostatni znak, strzałka w górę i strzałka w dół przechodzą do starszych i nowszych wcześniej wpisanych poleceń, a Enter uruchamia polecenie. Escape zamyka pole bez uruchamiania polecenia, a SandFly odczytuje „Zamknięto wpisywanie polecenia”. Gdy pole jest otwarte, klawisze nie trafiają do aplikacji na ekranie, z wyjątkiem klawiszy naciśniętych z modyfikatorem SandFly, Ctrl, Meta lub lewym Altem. Dotknięcie ekranu, otwarcie innej aplikacji i wyłączenie ekranu zamykają pole.

SandFly pamięta ostatnie 20 poleceń wpisanych brajlem lub na klawiaturze do zatrzymania SandFly. Nie są one zapisywane.

### Co możesz powiedzieć {#voice-commands-phrases}

SandFly sprawdza to, co powiesz, w następującej kolejności.

1. Szuka zwrotu zapisanego we własnych poleceniach głosowych. Zobacz [](#voice-commands-custom).
2. Szuka nazwy polecenia takiej jak na ekranie **Polecenia**, np. **Czytaj od góry**, **Opisz obraz** albo **Następny nagłówek**. Możesz też powiedzieć nazwę swojego makra, menu lub polecenia skryptu. Nazwa aplikacji, np. „Gmail”, otwiera aplikację, chyba że polecenie ma taką nazwę. Zobacz [](#commands-list).
3. Próbuje dopasować wzorzec wypowiedzi, np. „otwórz Chrome”, „wybierz Ustawienia”, „zadzwoń do Alex” lub „wpisz cześć”. Zobacz [](#voice-commands-sandfly).
4. Sprawdza starsze polecenia głosowe, takie jak „Znajdź zapisz”, „Nawigacja typu słowa”, „Mów szybciej” lub „Kopiuj”. Zobacz [](#appendix-voice-commands).
5. Jeśli włączono **Używaj AI do interpretacji poleceń głosowych**, przekazuje nierozpoznaną wypowiedź do usługi AI. Zobacz [](#voice-commands-ai).

Wielkość liter i znaki przestankowe dodane przy rozpoznawaniu mowy nie wpływają na dopasowanie. SandFly pomija też m.in. „proszę”, „czy możesz”, „możesz”, „chcę” i „teraz” na początku wypowiedzi oraz „proszę”, „dla mnie” i „teraz” na końcu.

Jeśli SandFly nie rozpozna polecenia, odczytuje „Nie udało się rozpoznać tego polecenia” i podaje, jak otworzyć listę poleceń. Gdy po raz trzeci nie zrozumie tej samej wypowiedzi, odczytuje też „Dodano do listy «Niezrozumiane wypowiedzi»”. Zobacz [](#voice-commands-not-understood).

#### Aplikacje, elementy i tekst {#voice-commands-sandfly}

- Aby otworzyć aplikację, powiedz np. „otwórz”, „uruchom”, „włącz” lub „przełącz na”, a potem jej nazwę. SandFly najpierw szuka dokładnej nazwy. Jeśli nie znajdzie dokładnego dopasowania, szuka nazwy zaczynającej się od tego tekstu, a na końcu nazwy zawierającej jedno z jego słów. Jeśli brakuje dopasowania albo pasuje kilka aplikacji w równym stopniu, SandFly spróbuje uruchomić polecenie o tej nazwie, np. „otwórz powiadomienia”. Jeśli polecenia też nie ma, zwrot pozostaje nierozpoznany.
- Aby aktywować element ekranu, powiedz np. „stuknij”, „dotknij dwukrotnie”, „kliknij”, „naciśnij”, „aktywuj” lub „wybierz” i podaj jego tekst. SandFly aktywuje pierwszy element o dokładnie takim tekście. Jeśli go nie znajdzie, użyje pierwszego elementu zawierającego podany tekst. Gdy żaden nie pasuje, usłyszysz „Nie znaleziono” i szukany tekst. Zwrot „naciśnij enter” uruchamia zamiast tego **Nowy wiersz**. „Zaznacz” z tekstem, który zawiera pole tekstowe z fokusem, zaznacza ten tekst. Zobacz [](#voice-commands-text).
- Aby użyć funkcji **Wpisz tekst**, powiedz „wpisz”, „napisz” lub „wprowadź”, a potem podyktuj treść. SandFly wpisze ją do pola edycji, na którym jest fokus, i odczyta wpisany tekst, z wyjątkiem pola hasła.
- Aby uruchomić polecenie lub makro, powiedz np. „wykonaj” i nazwę polecenia albo „uruchom makro” i nazwę makra. Przykładowy zwrot to „uruchom makro poranek”.
- Polecenie **Czekaj** wstawia przerwę między poleceniami. Powiedz „poczekaj”, „poczekaj sekundę” lub „poczekaj” i podaj liczbę sekund. Możesz poczekać maksymalnie 60 sekund.

#### Tekst w polu tekstowym {#voice-commands-text}

Te zwroty działają na tekście pola tekstowego, które ma fokus wprowadzania.

- **Przesuń kursor**: „następne”, „poprzednie”, „w prawo”, „w lewo”, „do przodu” lub „wstecz”, liczba oraz „znaki”, „słowa”, „zdania”, „wiersze” lub „akapity”, np. „następne 3 słowa”, „przesuń kursor w lewo pięć słów” lub „przejdź wstecz dwa wiersze”. Na początku możesz powiedzieć „przesuń kursor” lub „przejdź”. SandFly przesuwa kursor i odczytuje tekst, przez który przeszedł.
- **Początek i koniec**: „na początek” lub „na koniec” oraz „słowa”, „zdania”, „wiersza”, „akapitu” lub „tekstu”, np. „na koniec wiersza” lub „przejdź na początek zdania”. Samo „na początek” i „na koniec” oznacza początek i koniec tekstu. SandFly przenosi tam kursor i odczytuje tekst, przez który przeszedł. Gdy kursor jest już na początku lub końcu, przechodzi na początek poprzedniej jednostki lub koniec następnej.
- **Zaznacz, skopiuj, wytnij lub usuń**: „zaznacz”, „skopiuj”, „wytnij” lub „usuń” i jeden z powyższych zwrotów, np. „usuń następne pięć słów”, „skopiuj poprzednie 2 zdania”, „zaznacz następny wiersz”, „usuń ostatnie słowo” lub „usuń do końca wiersza”. SandFly odczytuje zaznaczony, skopiowany, wycięty lub usunięty tekst z informacją o wykonanej czynności. Kopiowanie nie przesuwa kursora.
- **Zaznacz, skopiuj, wytnij lub usuń tekst**: „zaznacz”, „skopiuj”, „wytnij” lub „usuń” i tekst z pola, np. „zaznacz krokodyl”. SandFly znajduje tekst najbliżej kursora, pomijając wielkość liter i znaki interpunkcyjne między słowami, i wykonuje na nim czynność. Gdy pole nie zawiera tekstu, SandFly odczytuje „Nie znaleziono” i tekst.

Liczba to od 1 do 20 słownie lub cyframi. Bez liczby zwrot dotyczy jednej jednostki, np. „zaznacz poprzednie słowo”. Słowo, zdanie, wiersz lub akapit, w którym jest kursor, liczy się jako pierwszy, od kursora. Słowa są liczone bez znaków interpunkcyjnych. Wiersz kończy się na podziale wiersza. Usunięcie całych słów, zdań, wierszy lub akapitów usuwa też pozostałą po nich spację lub podział wiersza. Gdy nie ma już tekstu do przejścia, SandFly odczytuje „Początek pola” lub „Koniec pola”.

Nazwy poleceń mają pierwszeństwo: „Następne słowo” i „Poprzedni znak” uruchamiają te polecenia. Zobacz [](#voice-commands-phrases).

Gdy żadne pole tekstowe nie ma fokusu wprowadzania, „zaznacz” z tekstem aktywuje element o tym tekście, a pozostałe zwroty są rozpoznawane jako starsze polecenia głosowe. „Zaznacz” z tekstem aktywuje element także wtedy, gdy pole z fokusem jest polem hasła lub nie zawiera tego tekstu. W polu hasła pozostałe zwroty powodują komunikat „Niedostępne w polach haseł”.

#### Połączenia i wiadomości {#voice-commands-calls}

- Aby użyć funkcji **Zadzwoń**, powiedz np. „zadzwoń do”, „zadzwoń na”, „dzwoń do” lub „połącz z” i podaj nazwę kontaktu albo numer telefonu. Usłyszysz „Dzwonię do” i nazwę, a SandFly rozpocznie połączenie. Przy pierwszym użyciu pojawi się prośba o uprawnienie do wykonywania połączeń. Po przyznaniu uprawnienia powiedz polecenie ponownie. Bez uprawnienia aplikacja Telefon otworzy się z wpisanym numerem.
- Aby wysłać wiadomość, powiedz np. „napisz do Alex już idę”, „wyślij SMS do Alex o treści już idę”, „wyślij wiadomość do Alex w WhatsApp o treści cześć” albo „napisz do Alex w Signal cześć”. Jeśli pominiesz treść, usłyszysz „Wiadomość do” i nazwę kontaktu, a następnie możesz podyktować wiadomość.

Wyszukiwanie po nazwach kontaktów wymaga dostępu do kontaktów. Prośba o to uprawnienie pojawi się przy pierwszym użyciu. Jeśli kilka kontaktów ma tę samą nazwę, SandFly wymieni pełne nazwy. Powiedz wtedy pełną nazwę właściwego kontaktu. Jeśli kontaktu nie ma, SandFly odczyta komunikat „Brak kontaktu o nazwie” i podaną nazwę.

Jeśli nie wskażesz aplikacji, SandFly użyje domyślnej aplikacji SMS. Przy wiadomości SMS lub WhatsApp otworzy rozmowę z wpisanym tekstem, odczyta odbiorcę i treść, a potem nagra odpowiedź. Powiedz „tak”, „wyślij”, „OK” lub „jasne”, aby SandFly nacisnął **Wyślij** i odczytał „Naciśnięto Wyślij”. Przy innej odpowiedzi lub braku odpowiedzi tekst pozostanie w aplikacji, a SandFly odczyta „Wiadomość nie została wysłana”. W pozostałych aplikacjach otworzy się ekran udostępniania z tekstem. Wybierz tam rozmowę.

#### Opisy {#voice-commands-describe}

- Aby opisać ekran, powiedz „opisz ekran” lub „co jest na ekranie”.
- Aby opisać obraz, na którym jest fokus, powiedz np. „opisz ten obraz”, „opisz zdjęcie” albo „co jest na tym zdjęciu”.
- **Kopiuj**. Zwrot „skopiuj to” lub „skopiuj opis” kopiuje opis zwrócony przez poprzednie polecenie. Jeśli poprzednie polecenie nie zwróciło opisu, kopiuje ostatnią wypowiedź SandFly.
- Zwrot „wyślij to do Alex”, „udostępnij to Alex” lub „wyślij to do Alex w WhatsApp” wysyła poprzedni opis albo, jeśli go nie ma, ostatnią wypowiedź. Możesz też powiedzieć np. „wyślij opis obrazu do Alex” lub „wyślij opis ekranu do Alex”, aby od razu opisać i wysłać. Przed naciśnięciem **Wyślij** SandFly odczytuje nazwę odbiorcy i prośbę o potwierdzenie.

Te polecenia korzystają z usług AI lub opisów na urządzeniu określonych na ekranach **Opisy obrazów i ekranu** i **Usługi AI**. Zobacz [](#descriptions).

### Połącz kilka poleceń {#voice-commands-chains}

Jedna wypowiedź może zawierać kilka poleceń. Połącz je słowami „potem”, „a następnie”, „następnie”, „a potem” lub „po tym”. Możesz powiedzieć np. „otwórz Wiadomości, potem zadzwoń do Alex”. Słowo „i” też oddziela polecenia, gdy obie części są poleceniami. „Przejdź do ekranu głównego i otwórz Chrome” zawiera dwa polecenia, a „wybierz Sól i pieprz” jedno. SandFly wykonuje je kolejno, z krótką przerwą po każdym poleceniu zmieniającym ekran.

Jeśli polecenie się nie powiedzie, np. brakuje elementu, SandFly poda przyczynę i zatrzyma wykonywanie. Gdy część wypowiedzi nie pasuje do polecenia, SandFly spróbuje potraktować ją jako jedno ze starszych poleceń głosowych. Jeśli i to się nie uda, odczyta „Nie zrozumiano” oraz nierozpoznaną część.

Aby zatrzymać wykonywanie, zacznij kolejne polecenie głosowe i powiedz „stop”, „anuluj”, „przerwij” lub „nieważne”. Rozpoczęcie nowej wypowiedzi również zatrzymuje poprzednią.

### Edycja głosowa {#voice-commands-editing}

Polecenie **Rozpocznij edycję głosową** z grupy **Edytowanie tekstu** nagrywa kolejne polecenia głosowe dla pola tekstowego z fokusem, bez gestu przed każdym poleceniem. Domyślnie nie ma gestu. Zobacz [](#commands-list).

1. Przenieś fokus do pola tekstowego.
2. Uruchom **Rozpocznij edycję głosową**. Usłyszysz „Edycja głosowa włączona”, a po rozpoczęciu nagrywania sygnał.
3. Powiedz polecenie. SandFly je wykonuje, odczytuje wynik i po zakończeniu mowy ponownie nagrywa. Sygnał rozlega się przy każdym rozpoczęciu nagrywania po poleceniu.

Edycja głosowa wykonuje tylko te polecenia:

- Polecenia z grup **Edytowanie tekstu** i **Nawigacja według tekstu**, wywoływane nazwą, np. „Zaznacz wszystko”, „Kopiuj”, „Wklej”, „Wyczyść tekst”, „Koniec tekstu”, „Następne słowo” lub „Poprzedni znak”. **Dyktuj** i **Rozpocznij edycję głosową** nie są wykonywane. Zobacz [](#typing-editing-commands).
- „Wpisz”, „napisz” lub „wprowadź” i tekst, który SandFly wpisuje w miejscu kursora i odczytuje.
- „Nowy wiersz”, „nowy akapit” lub „naciśnij enter”, które uruchamiają **Nowy wiersz**.
- Zwroty dla tekstu w polu tekstowym, np. „usuń następne pięć słów”, „na koniec wiersza” lub „zaznacz krokodyl”. Tutaj „zaznacz” z tekstem zawsze działa na tekście pola. Zobacz [](#voice-commands-text).
- Zwroty edycji tekstu ze starszych poleceń głosowych, np. „Zaznacz”, „Zakończ zaznaczanie”, „Usuń”, „Wytnij” lub „Przeliteruj TEKST”. Tutaj muszą stanowić całe polecenie. Zobacz [](#appendix-voice-commands-text-editing).
- Własne polecenia głosowe, które uruchamiają jedno z tych poleceń lub makro. Zobacz [](#voice-commands-custom).
- Łańcuchy tych poleceń, np. „zaznacz wszystko, potem wytnij”. Zobacz [](#voice-commands-chains).

Inne wypowiedzi nie są wykonywane: SandFly odczytuje „Nie zrozumiano” i to, co powiedziałeś, a potem ponownie nagrywa. Tekst, który nie jest poleceniem, nie zostaje wpisany. Powiedz przed nim „wpisz”.

Edycja głosowa kończy się, a SandFly odczytuje „Edycja głosowa wyłączona”, gdy:

- Ponownie uruchomisz **Rozpocznij edycję głosową**.
- Powiesz „zakończ edycję”, „zakończ edycję głosową”, „przestań edytować”, „wyłącz edycję głosową”, „koniec edycji”, „rozpocznij edycję głosową”, „stop”, „anuluj”, „przerwij”, „zostaw”, „nieważne” lub „cicho”.
- Fokus opuści pole tekstowe.
- Od rozpoczęcia edycji głosowej minie czas z opcji **Polecenia głosowe** > **Limit czasu edycji głosowej**: 5, 10, 20 lub 30 minut, domyślnie 10.
- Rozpoznawanie mowy nie powiedzie się trzy razy z rzędu lub brakuje uprawnienia do mikrofonu.

Podczas nagrywania mowa SandFly jest wyciszona, aby nie trafiła do nagrania. Gdy nic nie zostanie powiedziane, nagrywanie zaczyna się ponownie bez sygnału. Edycja głosowa nagrywa za pomocą rozpoznawania mowy wybranego w **Pisanie** > **Dyktowanie**, bez korekty AI. **Dyktuj**, **Dyktuj, odtwórz lub wstrzymaj multimedia** i **Użyj polecenia głosowego** kończą edycję głosową bez komunikatu „Edycja głosowa wyłączona”.

### Rozpoznawanie poleceń za pomocą AI {#voice-commands-ai}

Opcja **Polecenia głosowe** > **Używaj AI do interpretacji poleceń głosowych** przekazuje do bieżącej usługi AI wypowiedzi, których SandFly nie rozpoznał, w tym sekwencje rozpoznane tylko częściowo. Usługa zamienia je na polecenia. SandFly wysyła treść wypowiedzi, nazwy poleceń i teksty elementów widocznych na ekranie. Domyślnie opcja jest wyłączona.

Najpierw skonfiguruj usługę na ekranie **Usługi AI**. Może to być AI na urządzeniu, SandFly Pro lub inna usługa z kluczem. Zobacz [](#descriptions) i [](#pro). Odpowiedź AI może uruchomić polecenia, aktywować elementy, otworzyć aplikacje, wpisać tekst, poczekać, wykonać połączenie, wysłać wiadomość, opisać ekran lub obraz, skopiować tekst albo odczytać krótką odpowiedź.

### Własne polecenia głosowe {#voice-commands-custom}

Własne polecenie głosowe to zwrot, który uruchamia wybrane polecenie. SandFly sprawdza własne zwroty przed innymi poleceniami głosowymi.

1. W ustawieniach SandFly wybierz **Polecenia głosowe**.
2. W sekcji **Własne polecenia głosowe** wybierz **Dodaj polecenie głosowe**.
3. Wpisz zwrot o długości do 200 znaków.
4. Wybierz grupę, a w niej polecenie.

Wybierz zapisane polecenie, aby użyć opcji **Zmień zwrot**, **Zmień polecenie** lub **Usuń**. Każde własne polecenie musi mieć inny zwrot.

Opcja **Eksportuj do pliku** zapisuje własne polecenia, a **Importuj z pliku** dodaje je z pliku. Zobacz [](#api-item-files).

Własny zwrot może uruchomić dowolne polecenie, również makro lub własne menu. Jeśli chcesz wykonać kilka kroków za pomocą jednego zwrotu, utwórz makro i przypisz do niego zwrot. Zobacz [](#macros).

### Niezrozumiane wypowiedzi {#voice-commands-not-understood}

SandFly liczy polecenia głosowe, których nie zrozumiał. Wypowiedź, której nie zrozumiał trzy razy, trafia na listę **Polecenia głosowe** > **Niezrozumiane wypowiedzi**, a SandFly odczytuje „Dodano do listy «Niezrozumiane wypowiedzi»”.

Aby zamienić wypowiedź z listy we własne polecenie głosowe:

1. W ustawieniach SandFly wybierz **Polecenia głosowe**.
2. W sekcji **Niezrozumiane wypowiedzi** wybierz wypowiedź.
3. Wybierz **Dodaj polecenie głosowe**.
4. Wybierz grupę, a w niej polecenie.

Wypowiedź znika z listy. **Usuń** usuwa wypowiedź z listy bez tworzenia polecenia głosowego.

Wypowiedzi są liczone tak, jak dopasowywane są własne polecenia głosowe: wielkość liter, znaki interpunkcyjne i słowa takie jak „proszę” na początku lub końcu nie mają znaczenia. Liczy się tylko całe polecenie głosowe, nie część łańcucha. Nie są liczone:

- Polecenia głosowe wypowiedziane, gdy fokus wprowadzania ma pole hasła.
- Wypowiedzi zaczynające się od „wpisz”, „napisz” lub „wprowadź”.
- Wypowiedzi dłuższe niż 200 znaków.
- Polecenia wypowiedziane podczas edycji głosowej.

Licznik jest usuwany 7 dni po ostatnim niezrozumieniu wypowiedzi, a wypowiedź z listy po 30 dniach. SandFly przechowuje do 50 wypowiedzi. Wypowiedzi zostają na urządzeniu i nie trafiają do plików ustawień ani profili ustawień.

**Zapisuj niezrozumiane wypowiedzi** włącza i wyłącza liczenie. Domyślnie włączone. Wyłączenie usuwa liczniki i listę.

### Języki {#voice-commands-languages}

Rozpoznawanie mowy używa języka urządzenia. Starsze zwroty, wzorce wypowiedzi i słowa łączące polecenia są tłumaczone razem z SandFly. Nazwy poleceń rozpoznawane są w języku, w którym SandFly je wyświetla. W [](#appendix-voice-commands) znajdziesz zwroty rozpoznawane przez polską wersję.
