## Mowa {#speech}

Na ekranie **Mowa** w ustawieniach SandFly wybierasz syntezator, głos, szybkość, wysokość i głośność. Tutaj ustawisz też profile głosowe, języki, wymowę i zachowanie przy zatrzymywaniu mowy. Ustawienia są podzielone na **Głos**, **Języki**, **Wymowa**, **Zatrzymywanie mowy** i **Inne aplikacje**.

Urządzenie odtwarzające, rodzaj głośności, wyciszanie tła i opcję **Dźwięk o niskim opóźnieniu** znajdziesz na ekranie **Wyjście audio**. Zobacz [](#sound). To, jakie informacje SandFly odczytuje przy elementach, w tym wskazówki obsługi, interpunkcję i emoji, ustawisz na ekranie **Szczegółowość**. Zobacz [](#verbosity).

### Wybierz syntezator mowy {#speech-engine}

SandFly ma własne ustawienie syntezatora mowy. Możesz wybrać inny syntezator niż domyślny w Androidzie.

1. Otwórz **Mowa** > **Syntezator mowy**.
2. Wybierz zainstalowany syntezator lub **Domyślny syntezator systemowy**, aby użyć tego ustawionego w Androidzie.

**Język** i **Głos** pod opcją **Syntezator mowy** ustawiają język i głos pozycji **Domyślny profil głosowy SandFly**.

- **Język**: **Domyślny** lub jeden z języków syntezatora.
- **Głos**: **Domyślny** lub jeden z głosów syntezatora w wybranym języku. Wybranie głosu, gdy **Język** ma wartość **Domyślny**, ustawia też **Język** na język tego głosu.

Obie listy pokazują „Ładowanie”, gdy SandFly uruchamia syntezator, aby pobrać jego języki i głosy. Wybranie innego syntezatora ustawia obie opcje na **Domyślny**. Gdy obie mają wartość **Domyślny**, SandFly mówi w języku ustawionym dla syntezatora w Androidzie, a jeśli go nie ma, w języku systemu. Tekst w innych językach nadal przełącza język, a języki, które mają głos w opcji **Głosy dla poszczególnych języków**, używają tego głosu. Zobacz [](#speech-voices-by-language).

Opcja **Mowa** > **Systemowe ustawienia zamiany tekstu na mowę** otwiera ustawienia syntezy mowy w Androidzie. Możesz tam zainstalować głosy i wybrać domyślny syntezator systemu. Ta opcja jest niedostępna na telewizorach.

Pozycja **Syntezator mowy** w sterowaniu czytaniem przełącza między zainstalowanymi syntezatorami po przesunięciu w górę lub w dół. Zmienia syntezator pozycji **Domyślny profil głosowy SandFly** i ustawia **Język** oraz **Głos** na **Domyślny**, więc podczas używania profilu głosowego jest niedostępna. Domyślnie jej nie ma na liście. Dodasz ją na ekranie **Sterowanie czytaniem**. Zobacz [](#commands).

Niektóre syntezatory same odtwarzają dźwięk, np. takie, które przekazują tekst dalej do innych syntezatorów. SandFly to wykrywa i odtwarza mowę zwykłym torem poza torem **Dźwięk o niskim opóźnieniu**. Auto TTS, Smart TTS i Easy Voice zawsze mówią zwykłym torem.

### Zmień szybkość, wysokość i głośność mowy {#speech-rate}

Suwaki w grupie **Głos** ustawiają mowę dla pozycji **Domyślny profil głosowy SandFly**. Są dostępne, gdy SandFly jest włączony.

- **Szybkość mowy** od 10% do 600%. Domyślnie 100%.
- **Wysokość głosu** od 20% do 200%. Domyślnie 100%.
- **Głośność mowy** od 1 do 100. Domyślnie 100.

**Krok zmiany szybkości mowy** pod opcją **Szybkość mowy** ustawia, o ile naraz zmienia się szybkość suwakami **Szybkość mowy** na tym ekranie i w profilach głosowych, pozycją **Szybkość mowy** w sterowaniu czytaniem i poleceniami szybkości mowy. **10% bieżącej szybkości** (domyślnie) zmienia używaną szybkość o jedną dziesiątą. **1%**, **2%**, **5%**, **10%** i **20%** przechodzą do następnej wielokrotności tego kroku, np. ze 133% do 135% przy **5%**.

**Dodatkowe przyspieszenie mowy** pod opcją **Krok zmiany szybkości mowy** przyspiesza mowę od 1,25 do 6 razy względem szybkości mowy przy tej samej wysokości. Domyślnie ustawiona jest wartość **wył.**. Przy włączonej opcji **Wyjście audio** > **Dźwięk o niskim opóźnieniu** SandFly przyspiesza dźwięk syntezatora podczas odtwarzania, maksymalnie do 6-krotnej szybkości syntezatora. Mowa odtwarzana zwykłym torem, np. podczas rozmowy, gdy mikrofon jest w użyciu lub przy wyłączonej opcji **Dźwięk o niskim opóźnieniu**, jest wysyłana do syntezatora z szybkością mowy pomnożoną przez przyspieszenie, ale nie wyższą niż najwyższa szybkość syntezatora: 400% dla syntezatora mowy Google i 600% dla innych syntezatorów.

Na Androidzie 11 i nowszym, gdy syntezatorem pozycji **Domyślny profil głosowy SandFly** jest syntezator mowy Google, opcja **Korzystaj z nowszego modelu głosu Google** sprawia, że Google syntezuje mowę z szybkością co najwyżej dwukrotnie wyższą od normalnej i z normalną wysokością. SandFly stosuje wybraną szybkość i wysokość podczas odtwarzania. Przełącznik jest domyślnie wyłączony, więc Google otrzymuje wybraną szybkość i wysokość bezpośrednio. Gdy przełącznik jest włączony, SandFly odtwarza mowę Google także przy wyłączonej opcji **Dźwięk o niskim opóźnieniu**.

**Zresetuj ustawienia mowy** pod opcją **Głośność mowy** po potwierdzeniu ustawia szybkość, wysokość i głośność mowy na 100%, wyłącza **Dodatkowe przyspieszenie mowy** i ustawia używany głos na **Domyślny profil głosowy SandFly**. Nie zmienia profili głosowych, głosów dla poszczególnych języków ani syntezatora, języka i głosu.

Jeśli używasz profilu głosowego, przy opcji **Profile głosowe** widnieje „Używany profil głosowy:” i nazwa profilu. Te suwaki nie wpływają wtedy na jego brzmienie. Zmiana szybkości lub wysokości poleceniem albo w sterowaniu czytaniem jest zapisywana w używanym profilu. Zobacz [](#speech-voice-profiles).

Mowę możesz też zmieniać bez otwierania ustawień.

- Pozycja **Szybkość mowy** jest domyślnie w sterowaniu czytaniem. Przesuń palec w górę lub w dół, aby zmienić szybkość.
- Do gestu, skrótu klawiszowego lub menu możesz przypisać **Zwiększ szybkość mowy**, **Zmniejsz szybkość mowy**, **Zwiększ ton głosu** lub **Zmniejsz ton głosu**.
- Polecenia **Zwiększ głośność mowy**, **Zmniejsz głośność mowy** i **Zresetuj szybkość mowy i ton** z grupy **Mowa** mają domyślne skróty klawiszowe. Zobacz [](#appendix-keyboard-shortcuts).

W [](#sound-speech-volume) przeczytasz, jak wybrać głośność ułatwień dostępu, multimediów, dzwonka lub rozmowy. O regulacji przyciskami przeczytasz w [](#buttons-speech-volume).

### Mowa przed pierwszym odblokowaniem {#speech-before-first-unlock}

Po uruchomieniu urządzenia, do pierwszego odblokowania, Android uruchamia tylko syntezatory obsługujące bezpośrednie uruchamianie (direct boot), np. syntezator dostarczony z urządzeniem. Jeśli wybrany **Syntezator mowy** do nich nie należy, SandFly do pierwszego odblokowania używa innego zainstalowanego syntezatora.

**Mowa** > **Przed pierwszym odblokowaniem** ustawia mowę używaną do pierwszego odblokowania:

- **Syntezator mowy**: jeden z syntezatorów, które mogą działać przed pierwszym odblokowaniem.
- **Szybkość mowy**: od 10% do 600%.
- **Wysokość głosu**: od 20% do 200%.
- **Głośność mowy**: od 1% do 100%.

Każde ustawienie ma na początku listy wartość „Tak jak w ustawieniu” z nazwą ustawienia z ekranu **Mowa**, np. **Tak jak w ustawieniu „Szybkość mowy”**. To wartość domyślna. Używa ustawienia z ekranu **Mowa** lub z używanego profilu głosowego. Pozostałe wartości mają pierwszeństwo przed używanym profilem głosowym. Efekty głosu są takie same jak po pierwszym odblokowaniu.

Po odblokowaniu urządzenia SandFly wraca do zwykłego syntezatora, szybkości, wysokości i głośności. Polecenia i pozycje sterowania czytaniem dotyczące szybkości i wysokości mowy zmieniają zwykłe ustawienia, a nie te.

### Powtórz ostatnią wypowiedź wolniej {#speech-repeat-slower}

Polecenie **Powtórz ostatnią wypowiedź wolniej** z grupy **Czytanie** jeszcze raz odczytuje ostatnią wypowiedź tym samym głosem, w wolniejszym tempie. Następny element znów usłyszysz w zwykłym tempie.

Opcja **Mowa** > **Spowolnienie powtarzanej wypowiedzi** ustawia wartość od 5% do 50%. Do wyboru są 5%, 10%, 15%, 20%, 25%, 30%, 40% i 50%. Domyślnie ustawiono 15%.

Przypisz polecenie do gestu lub skrótu klawiszowego albo dodaj je do menu. Zobacz [](#commands).

### Szybkość mowy przy literowaniu {#speech-spelling-rate}

**Mowa** > **Szybkość mowy przy literowaniu** w grupie **Głos** ustawia szybkość poleceń **Przeliteruj ostatnią wypowiedź** i **Przeliteruj zawartość pola hasła** jako procent szybkości mowy: 25%, 50%, 60%, 70%, 80%, 90%, 100%, 125%, 150% lub 200%. Domyślnie 100%. Odczyt znak po znaku się nie zmienia.

### Profile głosowe {#speech-voice-profiles}

Profil głosowy pozwala jednocześnie zmienić syntezator, język, głos, głośność, szybkość, wysokość, efekty głosu oraz ustawienie **Przekazuj długi tekst do syntezatora zdanie po zdaniu**. Możesz np. mieć profil z osobnym syntezatorem do długiego czytania i zachować szybki **Domyślny profil głosowy SandFly** do nawigacji.

Na liście zawsze jest **Domyślny profil głosowy SandFly**, który korzysta z ustawień na ekranie **Mowa**. Gdy używasz innego profilu, cała mowa korzysta z jego syntezatora i głosu. SandFly zwykle nie zmienia wtedy języka ani dialektu. Wyjątkiem są języki, które mają osobny profil w opcji **Głosy dla poszczególnych języków**. Zobacz [](#speech-voices-by-language).

Profile głosowe służą też do czytania emoji, liczb i tekstów w różnych językach. Zobacz [](#speech-emoji), [](#speech-numbers) i [](#speech-voices-by-language).

#### Dodaj profil głosowy {#speech-add-voice-profile}

1. Otwórz **Mowa** > **Profile głosowe**.
2. Wybierz **Dodaj profil głosowy**.
3. Wpisz nazwę lub pozostaw pole puste, aby użyć sugerowanej nazwy, np. „Profil głosowy 1”. Wybierz **OK**.

Otworzą się ustawienia nowego profilu. Początkowo przejmuje z pozycji **Domyślny profil głosowy SandFly** głośność, szybkość, wysokość i efekty głosu oraz ustawienie **Przekazuj długi tekst do syntezatora zdanie po zdaniu**, a jeśli używa tego samego syntezatora, także język i głos.

#### Ustawienia profilu głosowego {#speech-voice-profile-settings}

Aby zmienić ustawienia, otwórz **Mowa** > **Profile głosowe** i wybierz profil.

- **Nazwa** pozwala zmienić nazwę profilu.
- **Syntezator mowy** wybiera syntezator profilu. Syntezator usunięty z urządzenia ma na liście dopisek „niezainstalowany”.
- **Język** i **Głos** działają tak jak na ekranie **Mowa**, dla tego profilu.
- **Głośność mowy**, **Szybkość mowy**, **Dodatkowe przyspieszenie mowy** i **Wysokość głosu** działają tak jak na ekranie **Mowa**, dla tego profilu.
- **Odtwórz próbkę** odczytuje przykładowe zdanie z ustawionymi tu syntezatorem, głosem, głośnością, szybkością, wysokością i efektami głosu, w języku profilu, jeśli SandFly ma zdanie w tym języku. „Nie odtworzono próbki” oznacza, że syntezator się nie uruchomił lub zwrócił błąd.
- **Efekty głosu** zmieniają efekty tego profilu. Zobacz [](#voice-effects). Są niedostępne na zegarkach.
- **Przekazuj długi tekst do syntezatora zdanie po zdaniu** działa tak jak na ekranie **Mowa**, dla tego profilu. Zobacz [](#speech-pronunciation).
- **Korzystaj z nowszego modelu głosu Google** działa tak jak na ekranie **Mowa**, dla tego profilu. Jest widoczne, gdy syntezatorem profilu jest syntezator mowy Google, na Androidzie 11 i nowszym. Domyślnie wyłączone.
- **Pozostaw syntezator uruchomiony** pozostawia syntezator profilu uruchomiony, gdy używasz innego syntezatora przy zapalonym ekranie. Dzięki temu przy przełączeniu nie trzeba czekać na start. Każdy pozostawiony syntezator działa we własnym procesie. Domyślnie opcja jest wyłączona.
- **Przenieś w górę** i **Przenieś w dół** w tym miejscu są dostępne tylko na zegarkach. Na telefonie przenosisz profile na liście.
- **Usuń profil głosowy** usuwa profil po potwierdzeniu.

#### Przełącz profile głosowe {#speech-switch-voice-profile}

- W menu **Mowa** > **Profile głosowe** > **Używany profil głosowy** wybierz **Domyślny profil głosowy SandFly** lub inny profil.
- Wybierz **Profil głosowy** w sterowaniu czytaniem. Przesuwaj palec w górę lub w dół, aby przechodzić między pozycją **Domyślny profil głosowy SandFly** i profilami w kolejności z ekranu **Profile głosowe**. Domyślnie tej pozycji nie ma. Dodasz ją na ekranie **Sterowanie czytaniem**.
- W grupie poleceń **Mowa** użyj **Wybierz profil głosowy**, **Następny profil głosowy** albo **Poprzedni profil głosowy**.
- Gdy masz utworzony profil, w grupie **Profile głosowe** znajdziesz polecenie **Użyj profilu głosowego** dla pozycji **Domyślny profil głosowy SandFly** i dla każdego profilu. Możesz je przypisać do gestów, skrótów lub menu.

Pozycję **Profil głosowy** możesz też dodać do menu SandFly. Zobacz [](#commands).

#### Zmień kolejność, nazwę lub usuń profil {#speech-manage-voice-profiles}

Na ekranie **Profile głosowe** możesz wykonać poniższe czynności.

- Aby przenieść profil, przytrzymaj go i przeciągnij w górę lub w dół albo użyj **Przenieś w górę** lub **Przenieś w dół**. SandFly ogłosi, nad którym profilem lub pod którym profilem znalazła się przeniesiona pozycja.
- Aby zmienić nazwę lub usunąć profil, użyj **Zmień nazwę** lub **Usuń**. Możesz też przytrzymać profil, aby otworzyć menu z tymi opcjami.

**Pozostaw uruchomiony syntezator poprzedniego profilu głosowego** na ekranie **Profile głosowe** pozostawia syntezator poprzedniego profilu uruchomiony, gdy ekran jest włączony. Dzięki temu przy powrocie do tego profilu nie trzeba czekać na uruchomienie syntezatora. Domyślnie opcja jest wyłączona.

### Głos i szybkość odczytu emoji {#speech-emoji}

W grupie **Głos** są dwie opcje dotyczące odczytywania emoji.

- W polu **Głos do odczytywania emoji** wybierz **Taki sam jak do pozostałych wypowiedzi** (domyślnie) lub profil głosowy.
- **Tempo odczytywania emoji** ustawia od 50% do 300% zwykłej szybkości mowy. Domyślnie jest to 100%.

Obie opcje działają, gdy emoji czyta syntezator oraz gdy SandFly zastępuje je nazwami. Sposób odczytu wybierzesz w menu **Szczegółowość** > **Emoji**. Zobacz [](#verbosity-emoji).

### Głos dla liczb {#speech-numbers}

**Mowa** > **Głos dla liczb** ustawia profil głosowy dla liczb zapisanych cyframi arabskimi, np. „2”, „2:30”, „1,000.5”, „10-20” lub „2 PM”, w tekście odczytywanym innym głosem, np. w tekście bengalskim lub hindi z osobnym głosem w opcji **Głosy dla poszczególnych języków**. **Taki sam jak do pozostałych wypowiedzi** (domyślnie) odczytuje liczby głosem otaczającego tekstu.

Gdy wybrany jest profil głosowy, każda liczba w tekście odczytywanym innym głosem jest odczytywana jako osobna wypowiedź głosem profilu. Liczby w tekście odczytywanym głosem profilu pozostają w tekście. Do liczby należą znaki przestankowe między cyframi (`:` `.` `,` `-` `/`), `+` przed nią, `%` po niej oraz AM lub PM po niej. Cyfry będące częścią słowa, np. „mp3”, nie są liczbami. Zobacz [](#speech-voices-by-language).

### Głos komunikatów poleceń i edycji tekstu {#speech-command-feedback}

**Mowa** > **Głos komunikatów poleceń i edycji tekstu** ustawia głos, który podaje wynik polecenia lub edycji tekstu. Obejmuje odpowiedzi poleceń, np. godzinę i datę, poziom baterii, stan urządzenia i tytuł okna, oraz wynik kopiowania, wycinania i wklejania. Nie obejmuje poleceń głosowych, pytań i odpowiedzi AI ani mowy makr. **Głos SandFly** (domyślnie) odczytuje je jak zawsze. Profil głosowy odczytuje je głosem tego profilu. Zobacz [](#speech-voice-profiles).

Wyłączona lub wyciszona mowa, filtr mowy i zmiany wprowadzane przez skrypty, słownik wymowy oraz historia mowy działają tak jak dla każdej mowy, więc **Powtórz ostatnią wypowiedź** powtarza też te teksty. Dotknięcie, gest lub klawisz, który zatrzymuje mowę SandFly, zatrzymuje też ten głos, i tylko to, co on mówi. Gdy profil odczytuje powiadomienie, tekst odczytuje głos SandFly, aby powiadomienie nie zostało przerwane. Polecenia kopiowania, wklejania i zaznaczania tekstu nie zatrzymują powiadomienia odczytywanego przez profil głosowy, tak jak robią to inne gesty i skróty, więc powiadomienie jest odczytywane dalej.

**Odczytuj komunikaty poleceń równocześnie z mową SandFly** jest dostępne, gdy wybrany jest profil głosowy. Gdy opcja jest wyłączona, komunikat czeka w kolejce mowy SandFly. Gdy jest włączona, komunikat jest odczytywany od razu, równocześnie z tym, co mówi SandFly. Domyślnie wyłączone.

**Odczytuj wyniki poleceń po kolei** ustala, co się dzieje, gdy wydasz polecenie, a odpowiedź poprzedniego polecenia jest jeszcze odczytywana, np. godzina i data, a potem poziom baterii. Gdy opcja jest włączona (domyślnie), nowa odpowiedź czeka na poprzednią. Gdy jest wyłączona, zastępuje poprzednią, więc od razu słyszysz najnowszą odpowiedź. Zastępowana jest tylko odpowiedź polecenia: mowa i powiadomienia wokół niej są odczytywane dalej. Opcja działa dla głosu SandFly i dla profilu głosowego, także przy włączonej opcji **Odczytuj komunikaty poleceń równocześnie z mową SandFly**. Wtedy nowa odpowiedź zatrzymuje poprzednią w profilu, a mowa SandFly nie jest przerywana. Dotyczy to też nowej odpowiedzi odczytywanej głosem SandFly, np. gdy profil odczytuje powiadomienie. Powiadomienia mają własne ustawienie: **Powiadomienia** > **Gdy czytane jest inne powiadomienie**.

Jeśli syntezator profilu głosowego nie uruchomi się w ciągu 2 sekund, tekst odczytuje głos SandFly. Przy włączonej opcji **Odczytuj komunikaty poleceń równocześnie z mową SandFly** tekst jest wtedy pomijany.

### Głos dla wyskakujących komunikatów {#speech-popups}

**Mowa** > **Głos dla wyskakujących komunikatów** ustawia głos, który odczytuje wyskakujące komunikaty, czyli krótkie wiadomości, które Android i aplikacje pokazują na ekranie przez kilka sekund, np. „Naciśnij jeszcze raz Wstecz, aby wyjść”. **Głos SandFly** (domyślnie) odczytuje je jak zawsze. Profil głosowy odczytuje je głosem tego profilu. Zobacz [](#speech-voice-profiles).

Działa tak jak **Głos komunikatów poleceń i edycji tekstu**: wyłączona lub wyciszona mowa, filtr mowy, słownik i historia mowy działają, dotknięcie lub gest, który zatrzymuje mowę SandFly, zatrzymuje też ten głos, a powiadomienia odczytywane tym samym profilem są odczytywane dalej.

**Czytaj wyskakujące komunikaty podczas mowy SandFly** jest dostępne, gdy wybrany jest profil głosowy. Gdy opcja jest wyłączona, komunikat czeka w kolejce mowy SandFly za tym, co mówi SandFly i co jest przed nim w kolejce, a to, co przychodzi po nim, czeka na koniec komunikatu. Gdy jest włączona, komunikat nadal czeka na swoją kolej w kolejce, ale jego głos odczytuje go równocześnie z tym, co przychodzi po nim, i to nie czeka. Domyślnie wyłączone.

**Odczytuj wyskakujące komunikaty po kolei** ustala, co się dzieje, gdy pojawi się komunikat, a poprzedni jest jeszcze odczytywany. Gdy opcja jest włączona (domyślnie), nowy komunikat czeka na poprzedni. Gdy jest wyłączona, zastępuje poprzedni. Przy włączonej opcji **Czytaj wyskakujące komunikaty podczas mowy SandFly** głos przestaje odczytywać stary komunikat, także wtedy, gdy nowy odczytuje głos SandFly. Zastępowane są tylko wyskakujące komunikaty.

### Głos dla echa klawiatury {#speech-keyboard-echo}

**Mowa** > **Głos dla echa klawiatury** ustawia głos, który odczytuje to, co wpisujesz i usuwasz klawiaturą ekranową, fizyczną, brajlowską i do pisania odręcznego oraz monitorem brajlowskim. **Głos SandFly** (domyślnie) odczytuje to jak zawsze. Profil głosowy odczytuje to głosem tego profilu. Zobacz [](#speech-voice-profiles). To, co jest odczytywane podczas pisania, ustawisz w **Pisanie** > **Echo klawiatury**. Zobacz [](#typing-keyboard-echo).

Następny klawisz przerywa ten głos. Gdy profil odczytuje powiadomienie, tekst odczytuje głos SandFly.

### Efekty głosu {#voice-effects}

Ekran **Mowa** > **Efekty głosu** udostępnia 11-pasmowy korektor i efekty kompresji dla pozycji **Domyślny profil głosowy SandFly**. W ustawieniach profilu pozycja **Efekty głosu** dotyczy wybranego profilu. Nowy profil przejmuje efekty głosu z pozycji **Domyślny profil głosowy SandFly**, w tym osobne efekty każdego wyjścia i urządzenia Bluetooth. Efekty są niedostępne na zegarkach.

Na ekranie **Efekty głosu** znajdziesz następujące opcje.

- **Używaj efektów głosu** włącza lub wyłącza korektor i efekty. Ustawione wartości pozostają zapisane. Domyślnie opcja jest włączona.
- **Wyjście**: **Wszystkie wyjścia**, **Głośnik telefonu**, **Słuchawki przewodowe**, **Bluetooth**, a potem każde urządzenie Bluetooth z nazwy: obecnie połączone i te z zachowanymi efektami. Ustawienia poniżej dotyczą wybranego wyjścia lub urządzenia. Wyjście i urządzenie, na którym teraz odtwarzana jest mowa, mają dopisek „w użyciu”. Ekran otwiera się z wybranym używanym urządzeniem lub wyjściem, jeśli ma ono osobne efekty, a w przeciwnym razie z **Wszystkie wyjścia**.
- **Osobne efekty dla tego wyjścia** jest widoczne przy każdym wyborze poza **Wszystkie wyjścia**. Gdy jest włączone, wyjście lub urządzenie używa własnego ustawienia wstępnego, efektów i pasm, które początkowo są takie, jakich używało wcześniej. Gdy jest wyłączone, wyjście używa ustawień **Wszystkie wyjścia**, a urządzenie Bluetooth ustawień **Bluetooth**. Jego własne ustawienia są zachowywane. Domyślnie wyłączone.
- **Ustawienie wstępne** pozwala wybrać **Płaski**, **Wyrazistość**, **Wzmocnienie basów**, **Redukcja basów**, **Wzmocnienie tonów wysokich**, **Redukcja tonów wysokich**, **Ciepły**, **Redukcja ostrości**, **Redukcja sybilantów**, **Mały głośnik**, **Głęboki bas** lub własne zapisane ustawienie. Każdy wybór zmienia wartości pasm i efektów. Początkowo pasma są płaskie, a efekty wyłączone. Zmiana pasma lub efektu przełącza **Ustawienie wstępne** na **Niestandardowy**.
- **Zapisz jako ustawienie wstępne** zapisuje wartości pasm i efektów pod wybraną nazwą. Zapisane ustawienia są dostępne dla pozycji **Domyślny profil głosowy SandFly** oraz dla wszystkich profili. Możesz zapisać maksymalnie 50 ustawień.
- **Zapisane ustawienia wstępne** pokazują zapisane ustawienia wstępne, a potem **Importuj z pliku**. Wybierz ustawienie wstępne, aby użyć **Zmień nazwę**, **Usuń** lub **Eksportuj do pliku**, które zapisuje ustawienie wstępne w pliku. **Importuj z pliku** dodaje pasma i efekty z pliku zapisanego przez **Eksportuj do pliku** jako zapisane ustawienie wstępne, z nazwą, która początkowo jest nazwą pliku. Usunięcie ustawienia wstępnego nie zmienia efektów głosu, które są na nie ustawione.
- **Eksportuj do pliku** zapisuje pasma i efekty wybranego wyjścia lub urządzenia w pliku, aby użyć ich na innym telefonie lub z innym głosem.
- **Importuj z pliku** zastępuje pasma i efekty wybranego wyjścia lub urządzenia tymi z pliku zapisanego przez **Eksportuj do pliku**. **Używaj efektów głosu** i **Osobne efekty dla tego wyjścia** się nie zmieniają.
- W opcjach **Kompresja basów**, **Kompresja głosu** i **Kompresja wysokich tonów** wybierz **Wyłączone**, **Niski**, **Średni** lub **Wysoki**. Każda opcja zmniejsza różnice głośności w swoim zakresie i podnosi poziom cichszych fragmentów. Zakresy to poniżej 200 Hz, od 200 Hz do 4 kHz oraz powyżej 4 kHz. **Głęboki bas** ustawia **Kompresja basów** na **Średni**.
- **Korektor** zawiera suwaki pasm 64 Hz, 125 Hz, 250 Hz, 500 Hz, 1 kHz, 2 kHz, 3 kHz, 4 kHz, 6 kHz, 8 kHz i 16 kHz. Zakres każdego suwaka wynosi od −12 dB do +12 dB.

Gdy którekolwiek pasmo jest wzmocnione lub efekt włączony, ogranicznik zapobiega przesterowaniu mowy.

**Głośnik telefonu** obejmuje głośnik do rozmów. **Słuchawki przewodowe** obejmują słuchawki i zestawy słuchawkowe USB. **Bluetooth** obejmuje głośniki Bluetooth i aparaty słuchowe. Urządzenia Bluetooth są rozróżniane po nazwie, więc dwa urządzenia o tej samej nazwie mają wspólne efekty, a urządzenie po zmianie nazwy nie ma własnych efektów. Urządzenie jest na liście, gdy jest połączone, i pozostaje na niej, jeśli włączono dla niego **Osobne efekty dla tego wyjścia**. Efekty są zachowywane dla maksymalnie 50 urządzeń na głos. Po przekroczeniu tej liczby usuwane jest urządzenie, którego efekty zmieniono najdawniej, w pierwszej kolejności urządzenie bez osobnych efektów. Inne wyjścia, np. HDMI i przesyłanie ekranu, używają efektów **Wszystkie wyjścia**. SandFly sprawdza wyjście, gdy wyjście zostanie podłączone lub odłączone, oraz nie częściej niż co 2 sekundy, gdy zaczyna się mowa. Po zmianie w systemowym przełączniku wyjścia audio pierwsza wypowiedź może mieć jeszcze efekty poprzedniego wyjścia.

Efekty działają dla mowy odtwarzanej przez **Wyjście audio** > **Dźwięk o niskim opóźnieniu**. Po wyłączeniu **Dźwięk o niskim opóźnieniu** są stosowane jako efekt audio na Androidzie 9 lub nowszym, jeśli urządzenie to obsługuje. W przeciwnym razie przy **Efekty głosu** pojawia się „Wymaga opcji Wyjście audio > Dźwięk o niskim opóźnieniu”. Syntezator przekazujący tekst innemu syntezatorowi obsłuży efekt tylko wtedy, gdy przekaże także sesję audio. Zobacz [](#sound).

Pozycja **Efekty głosu** w sterowaniu czytaniem włącza lub wyłącza efekty bieżącego głosu. Każde pasmo korektora ma też własną pozycję, np. **Korektor 1 kHz**. Przesunięcie palcem w górę lub w dół zmienia wartość pasma o 1 dB. Pozycje pasm zmieniają pasma używanego urządzenia Bluetooth lub wyjścia, jeśli ma ono osobne efekty, a w przeciwnym razie pasma **Wszystkie wyjścia**. Domyślnie tych pozycji nie ma na liście. Dodasz je na ekranie **Sterowanie czytaniem**. W grupie **Mowa** polecenie **Używaj efektów głosu** również włącza i wyłącza efekty.

### Języki {#speech-languages}

Jeśli aplikacja oznaczy tekst jako napisany w innym języku, SandFly przełącza głos. W grupie **Języki** możesz określić, kiedy to robi.

- **Automatycznie przełączaj język** zmienia głos dla tekstu w innym języku. Domyślnie opcja jest włączona.
- **Automatycznie przełączaj dialekt** zmienia odmianę regionalną języka. Na przykład tekst oznaczony jako brytyjski angielski może zostać odczytany brytyjskim głosem, mimo że bieżący głos jest amerykański. Domyślnie opcja jest włączona.
- **Głosy dla poszczególnych języków** pozwalają przypisać głos do każdego języka, w którym czytasz. Zobacz [](#speech-voices-by-language).
- **Rozpoznawaj język na podstawie słów** rozróżnia języki zapisywane tym samym alfabetem, gdy aplikacja nie oznaczyła języka. Domyślnie opcja jest wyłączona.

Gdy odpowiednie przełączanie jest wyłączone, SandFly odczytuje tekst bieżącym głosem bez pauz wokół tego fragmentu.

SandFly wyszukuje głos syntezatora dla każdego języka w tle i zachowuje go do następnego uruchomienia SandFly, dopóki syntezator nie zostanie zaktualizowany. Po uruchomieniu syntezatora SandFly wyszukuje głosy języków z opcji **Głosy dla poszczególnych języków**, języków urządzenia i języków włączonych klawiatur oraz ponownie sprawdza zachowane głosy. Dla innego języka głos jest wyszukiwany przy pierwszym odczycie tekstu w tym języku. Dopóki głos nie zostanie znaleziony, co może potrwać kilka sekund, oraz dla języka, dla którego syntezator nie ma głosu, tekst jest odczytywany bieżącym głosem.

Przy włączonej opcji **Automatycznie przełączaj język** SandFly rozpoznaje też język tekstu nieoznaczonego przez aplikację po piśmie, np. litery arabskie lub greckie w tekście angielskim, oraz po literach występujących tylko w jednym z Twoich języków. W aplikacji z ustawionym własnym językiem aplikacji tekst nieoznaczony przez aplikację jest odczytywany w języku aplikacji, chyba że SandFly znajdzie w nim inny język. Gdy aplikacja oznacza tekst jako język, który nie jest zapisywany pismem tego tekstu, np. tekst cyrylicą oznaczony jako angielski, SandFly rozpoznaje język tak jak dla tekstu bez oznaczenia. Tekst w piśmie, którym nie zapisuje się żadnego z Twoich języków, jest odczytywany w języku, którego litery zawiera, np. po ukraińsku dla cyrylicy z є, ї lub ґ, a w przeciwnym razie w języku najczęściej zapisywanym tym pismem, np. po rosyjsku dla cyrylicy. **Rozpoznawaj język na podstawie słów** korzysta z rozpoznawania języka na urządzeniu dla fragmentów tekstu zawierających co najmniej 12 liter. Jeśli słowa takiego fragmentu nie zostaną rozpoznane jako jeden z Twoich języków, fragment jest odczytywany w tym z Twoich języków, którego własne litery zawiera, o ile jest tylko jeden taki język.

Polecenia **Automatycznie przełączaj język** i **Rozpoznawaj język na podstawie słów** z grupy **Mowa** przełączają te ustawienia.

#### Głosy według języka {#speech-voices-by-language}

Ekran **Mowa** > **Głosy dla poszczególnych języków** pokazuje dodane języki. Do każdego możesz wybrać **Domyślny profil głosowy SandFly**, który użyje głosu bieżącego syntezatora dla tego języka, lub osobny profil. Wybierz własny profil, jeśli głos domyślnego syntezatora Ci nie odpowiada.

Aby dodać język:

1. Otwórz **Mowa** > **Głosy dla poszczególnych języków**.
2. Wybierz **Dodaj język**. SandFly pokaże języki wszystkich zainstalowanych syntezatorów.
3. Wybierz język. SandFly doda go z ustawieniem **Domyślny profil głosowy SandFly**.
4. Jeśli chcesz użyć innego profilu, wybierz język na liście, a potem profil.

Aby usunąć język, wybierz go, a następnie wybierz **Usuń język**.

Jeśli co najmniej dwa języki z listy albo język z listy i język głosu używają tego samego pisma, na ekranie pojawia się lista dla tego pisma, np. **Pismo: łacińskie** dla angielskiego i francuskiego. Ustawienie określa język tekstu zapisanego w tym piśmie, gdy SandFly nie może rozpoznać go w inny sposób.

#### Zmień język wypowiedzi {#speech-spoken-language}

Pozycja **Język wypowiedzi** w sterowaniu czytaniem i polecenie **Zmień język wypowiedzi** zmieniają domyślny język mowy SandFly. Gdy używasz profilu głosowego, język określa profil, a pozycja w sterowaniu czytaniem nie ma wartości. Język zainstalowany w syntezatorze podczas działania SandFly jest dostępny przy drugim użyciu pozycji sterowania czytaniem lub polecenia co najmniej minutę po instalacji. Domyślnie tej pozycji nie ma na liście.

### Wymowa {#speech-pronunciation}

W grupie **Wymowa** znajdziesz poniższe ustawienia.

- **Zmieniaj ton** odczytuje usunięty tekst niższym głosem zamiast mówić po nim „usunięto”. Domyślnie opcja jest włączona.
- **Odczytuj litery z przykładami podczas przeglądania tekstu** dotyczy nawigacji po znakach i literowania.
- **Odczytuj litery z przykładami podczas pisania** dotyczy klawiszy oraz liter wpisywanych lub usuwanych.
- **Przekazuj długi tekst do syntezatora zdanie po zdaniu** pomaga szybciej przerwać czytanie przesunięciem palca w syntezatorach, które wolno przerywają mowę, np. Gryphon. Wiele syntezatorów robi dłuższe pauzy między osobno przekazanymi zdaniami. Jeśli Twój szybko przerywa mowę, pozostaw domyślnie wyłączoną opcję.
- **Odczytuj podziały wierszy jak spacje** pomija pauzy na końcach wierszy. Domyślnie opcja jest wyłączona.
- **Używaj słownika mowy**, **Słownik mowy** i **Słownik symboli** są opisane w [](#speech-dictionary).

Obie opcje fonetyczne mają po cztery wartości.

- **Wyłączone** podaje tylko literę.
- **Po literze, z opóźnieniem, np. „h, Henryk”** to ustawienie domyślne. Przy przechodzeniu znak po znaku SandFly podaje słowo po krótkiej pauzie. Jeśli przejdziesz dalej wcześniej, słowo zostanie pominięte.
- **Po literze, bez opóźnienia, np. „h Henryk”** odczytuje słowo zaraz po literze.
- **Zamiast litery, np. „Henryk”** czyta samo słowo.

Słowa fonetyczne są w języku wybranym przełącznikiem języka, a w przeciwnym razie w języku systemu. Litera, dla której ten język nie ma słowa, dostaje słowo w języku, w którym jest odczytywana, np. po japońsku dla kany. Nie każdy język ma słowa fonetyczne.

### Słownik mowy {#speech-dictionary}

Opcja **Mowa** > **Słownik mowy** zmienia wymowę we wszystkich wypowiedziach, np. zastępuje słowo innym albo symbol spacją. Wpisy działają kolejno. Każdy zmienia tekst po zastosowaniu poprzedniego. Wpisy działają także w ustawieniach SandFly, z wyjątkiem ekranów słownika mowy, słownika symboli i słownika brajlowskiego oraz ich okien dialogowych, które są odczytywane w oryginalnej postaci.

Aby dodać wpis:

1. Otwórz **Mowa** > **Słownik mowy**.
2. Wybierz **Dodaj zamiennik**.
3. W polu **Tekst** wpisz szukany tekst, a w **Zastąp tekstem** podaj jego zamiennik. Jeśli chcesz pominąć tekst, zostaw **Zastąp tekstem** puste.
4. Aby używać wpisu tylko w jednej aplikacji, wybierz **Aplikacja: Wszystkie aplikacje**, a potem aplikację.
5. W **Syntezator mowy: Wszystkie silniki mowy** wybierz **Wszystkie silniki mowy** lub syntezator, którego dotyczy wpis.
6. Wybierz **Tylko całe słowa**, aby dopasowywać tylko całe słowa. Ta opcja jest domyślnie włączona. Możesz też wybrać **Wyrażenie regularne**, aby szukać według wyrażenia regularnego. Zobacz [](#speech-regular-expressions).
7. Wybierz **OK**.

Ekran pokazuje **Wszystkie aplikacje**, a potem każdą aplikację, która ma wpisy, z nazwy, z liczbą wpisów. Wybierz pozycję, aby otworzyć jej wpisy. **Dodaj zamiennik** na tym ekranie dodaje wpis dla tej aplikacji lub dla **Wszystkie aplikacje**.

**Wszystkie aplikacje** i każda aplikacja mają czynności ułatwień dostępu **Usuń**, która po pytaniu usuwa ich wpisy, oraz **Eksportuj do pliku**, która zapisuje tylko ich wpisy. **Wszystkie aplikacje** ma też **Importuj z pliku**. Po **Usuń** na aplikacji fokus przechodzi do następnej aplikacji albo do poprzedniej, jeśli usunięta była ostatnia.

Wybierz wpis, aby użyć **Edytuj**, **Wybierz aplikację** lub **Usuń**. Opcją **Wybierz aplikację** możesz zastosować wpis w jednej aplikacji lub wybrać **Wszystkie aplikacje**. Wpis dla pojedynczej aplikacji działa, gdy jej okno było ostatnim pokazanym oknem. Wpisy działają w kolejności dodania, niezależnie od aplikacji, której dotyczą.

Wpis dla jednego syntezatora działa tylko dla tekstu odczytywanego przez ten syntezator: jako syntezator SandFly, jako syntezator, na który SandFly przełącza się po awarii syntezatora, lub jako syntezator profilu głosowego, który odczytuje tekst, np. wybranego w opcji **Głos komunikatów poleceń i edycji tekstu**, **Głos do odczytywania emoji** lub **Głosy dla poszczególnych języków**. Dla tego syntezatora zastępuje wpisy dla **Wszystkie silniki mowy**, które szukają tego samego tekstu. Wpisy dla jednego syntezatora działają po wpisach dla wszystkich syntezatorów.

Opcje **Importuj z pliku** i **Eksportuj do pliku** wczytują wpisy i zapisują je w pliku razem z aplikacją i syntezatorem każdego wpisu. Zobacz [](#api-item-files).

**Ignoruj arabskie znaki diakrytyczne i formy liter**, domyślnie wyłączone, sprawia, że wpisy bez **Wyrażenie regularne** pasują do tekstu arabskiego bez znaków diakrytycznych (taszkil) i tatwilu, przy czym أ, إ, آ i ٱ są traktowane jak ا, a ى jak ي. Jeden wpis obejmuje wtedy każdy zapis słowa, np. أحمد, احمد i أَحْمَد. Znaki diakrytyczne ostatniej litery dopasowania są zastępowane razem z nią; otaczający tekst zachowuje swoje znaki diakrytyczne. Ustawienie jest na ekranie **Słownik mowy**, gdy SandFly lub urządzenie używa języka arabskiego albo gdy wpis zawiera tekst arabski.

Aby odczytać tekst bez wpisów, np. żeby usłyszeć, jak syntezator wymawia słowo, wyłącz **Mowa** > **Używaj słownika mowy**. Wpisy zostają zachowane. Polecenie **Włącz lub wyłącz słownik mowy** z grupy **Mowa** przełącza to ustawienie i odczytuje „Słownik mowy włączony” lub „Słownik mowy wyłączony”. Słownik symboli działa także przy wyłączonym słowniku mowy.

Słownik dla monitorów brajlowskich znajdziesz w ustawieniach brajla. Zobacz [](#braille).

#### Wyrażenia regularne {#speech-regular-expressions}

Gdy opcja **Wyrażenie regularne** jest włączona, szukany tekst w słowniku mowy i słowniku brajlowskim jest wyrażeniem regularnym. Tak samo jest z tekstem elementu w krokach i testach makr z włączoną opcją **Wyrażenie regularne**. SandFly używa wyrażeń regularnych Javy, tak jak aplikacje na Androida.

| Wyrażenie | Dopasowuje |
| --- | --- |
| `.` | Dowolny jeden znak. |
| `*` | Poprzedzający znak lub grupę dowolną liczbę razy albo wcale. |
| `+` | Poprzedzający znak lub grupę raz lub więcej razy. |
| `?` | Poprzedzający znak lub grupę raz albo wcale. |
| `{2,4}` | Poprzedzający znak lub grupę od 2 do 4 razy. |
| `[abc]` | Jeden ze znaków w nawiasach. `[a-z]` to zakres. |
| `[^abc]` | Jeden znak spoza nawiasów. |
| `\d` | Cyfrę. |
| `\s` | Spację, tabulator lub podział wiersza. |
| `\w` | Literę, cyfrę lub podkreślenie, w dowolnym języku. |
| `\b` | Początek lub koniec słowa. |
| `^` i `$` | Początek i koniec tekstu. |
| `(` i `)` | Grupę: `(ha)+` dopasowuje „ha”, „haha” i „hahaha”. |

Pionowa kreska dopasowuje to, co jest po jednej lub drugiej jej stronie: `kot|pies` dopasowuje „kot” lub „pies”, a `(Wyślij|OK)` jedno z tych słów wewnątrz dłuższego wyrażenia. Aby dopasować sam znak spośród `.*+?^$|()[]{}\`, poprzedź go ukośnikiem odwrotnym: `\.` dopasowuje kropkę, a `\?` znak zapytania.

W słowniku mowy i słowniku brajlowskim wyrażenie regularne dopasowuje litery tylko w wielkości, w jakiej je wpiszesz. Aby pominąć wielkość liter, zacznij wyrażenie od `(?i)`: `(?i)wifi` dopasowuje „wifi”, „WiFi” i „WIFI”, także w innych alfabetach. Wpisy bez opcji **Wyrażenie regularne** zawsze pomijają wielkość liter. Makra zawsze pomijają wielkość liter.

**Tylko całe słowa** nie dotyczy wyrażeń regularnych. Zamiast tego umieść `\b` na początku i na końcu: `\bkot\b` dopasowuje „kot”, ale nie „kotlet”.

W polu **Zastąp tekstem** `$1` to tekst dopasowany przez pierwszą grupę, `$2` przez drugą, a `$0` całe dopasowanie. Aby odczytać znak dolara, wpisz `\$`, a dla ukośnika odwrotnego `\\`. Wpis, którego zamiennik odwołuje się do grupy nieistniejącej w wyrażeniu, niczego nie zmienia.

Przykłady dla słownika mowy:

- `(?i)\bwi-?fi\b` z zamiennikiem `Wi-Fi`: „wifi”, „WiFi” i „wi-fi” są wymawiane tak samo.
- `(\d+)%` z zamiennikiem `$1 procent`: „50%” jest odczytywane „50 procent”.
- `(\d+):(\d\d)` z zamiennikiem `$1 godzin $2`: „10:30” jest odczytywane „10 godzin 30”.
- `!{2,}` z zamiennikiem `!`: „!!!” jest odczytywane jako jeden wykrzyknik.
- `\b\d{6,}\b` z zamiennikiem `numer`: liczby z 6 lub więcej cyframi są odczytywane „numer”.

W makrze krok **Kliknij element** z tekstem elementu `^(Wyślij|Prześlij)$` i włączoną opcją **Wyrażenie regularne** klika element, którego cały tekst to „Wyślij” lub „Prześlij”, w dowolnej wielkości liter.

Wpis słownika zmienia każde dopasowanie w tekście. Tekst dłuższy niż 5000 znaków, np. cała strona odczytywana naraz, nie jest przeszukiwany wyrażeniami regularnymi. Makra przeszukują pierwsze 1000 znaków każdego tekstu. SandFly odrzuca wyrażenie, które powtarza grupę zawierającą powtórzenie lub pionową kreskę, np. `(a+)+`, we wpisach słownika, importowanych plikach i makrach.

#### Słownik symboli {#speech-symbol-dictionary}

**Mowa** > **Słownik symboli** zastępuje symbole lub ich ciągi w mowie i na monitorze brajlowskim. Wpis pasuje do dokładnego tekstu w dowolnym miejscu, także do kropki zaraz po słowie. Słownik symboli nie używa dopasowania całych słów ani wyrażeń regularnych. Wpisy działają kolejno, po zastosowaniu słownika mowy lub słownika brajlowskiego. Możesz dodać do 500 wpisów.

Wybierz **Dodaj zamiennik**, wprowadź **Symbol** i podaj zamiennik w polu **Zamień na**. Jeśli wpis dotyczy jednej aplikacji, wybierz ją w polu **Aplikacja**. Wybierz **OK**. Wpisy są pogrupowane według aplikacji i mają te same opcje co w słowniku mowy. To **Edytuj**, **Wybierz aplikację**, **Usuń**, **Importuj z pliku** i **Eksportuj do pliku**.

Jeśli **Szczegółowość** > **Odczytuj znaki interpunkcyjne i symbole** pomija interpunkcję, której syntezator nie czyta, np. kropki lub przecinki, wpisy dotyczące tych znaków nie są stosowane w mowie. Na poziomie **Brak** wpisy pojedynczych symboli są pomijane w tekście, poza symbolami, które zachowuje **Odczytuj symbole zmieniające znaczenie**. Zobacz [](#verbosity-text).

### Wstrzymaj i wznów mowę {#speech-pause}

Polecenie **Wstrzymaj lub wznów komunikaty głosowe** zatrzymuje mowę i pozwala do niej wrócić. Domyślnie uruchomisz je stuknięciem dwoma palcami. Zobacz [](#appendix-gestures).

Miejsce wznowienia zależy od sposobu odtwarzania.

- Przy włączonej opcji **Wyjście audio** > **Dźwięk o niskim opóźnieniu** mowa może przerwać się w środku słowa. Wznawia się dokładnie w tym samym miejscu. SandFly zachowuje do dziesięciu sekund wstrzymanej mowy.
- Gdy ta opcja jest wyłączona, syntezator podający pozycje słów pozwala wznowić od słowa, na którym zatrzymano mowę.
- Jeśli syntezator nie podaje pozycji słów, jak RHVoice lub Gryphon, SandFly szacuje miejsce na podstawie tempa wcześniejszych wypowiedzi i wznawia od początku zdania lub frazy. Może powtórzyć kilka słów, ale żadnego nie pominie.

Przy wznowieniu SandFly pomija ponowne odtworzenie dźwięku i wibracji elementu.

Polecenie **Włącz lub wyłącz mowę** przełącza całą mowę.

Na klawiaturze fizycznej naciśnięcie samego klawisza Ctrl wstrzymuje mowę. Aplikacje nie otrzymują samego klawisza Ctrl, z wyjątkiem aplikacji z listy **Skróty klawiszowe** > **Klawisz Ctrl w aplikacjach**. Zobacz [](#keyboards-ctrl-in-apps).

### Zatrzymywanie mowy {#speech-stop}

W grupie **Zatrzymywanie mowy** wybierasz, co ma ją przerywać.

- **Przerywaj mowę po dotknięciu ekranu** jest domyślnie włączone. Gdy jest wyłączone, mowę zatrzymuje gest uruchamiający polecenie, z wyjątkiem poleceń zmieniających mowę lub dźwięk. Dwukrotne stuknięcie zatrzymuje mowę w chwili, gdy drugie stuknięcie dotyka ekranu. Zobacz [](#touch-speech).
- **Przerywaj mowę podczas pisania** ustala, kiedy wpisanie znaku na klawiaturze fizycznej zatrzymuje mowę. Do wyboru są **Zawsze** (domyślnie), **W polach edycji** i **Gdy echo klawiatury odczytuje wpisany znak lub słowo**. Ostatnia opcja przerywa mowę, jeśli echo odczytuje znak lub słowo, które ten znak kończy. Opcja jest niedostępna na zegarkach.
- **Przerywaj mowę po naciśnięciu klawisza Enter** dotyczy klawiatury fizycznej. Domyślnie opcja jest włączona. Jest niedostępna na zegarkach.
- **Zakryj czujnik zbliżeniowy, by zatrzymać wypowiedź** wstrzymuje mowę po zasłonięciu czujnika. Domyślnie opcja jest wyłączona. Jest ukryta na telewizorach i urządzeniach bez czujnika zbliżeniowego.
- **Wyłączaj mowę podczas nagrywania** ogranicza mowę, gdy aplikacja nagrywa bez podłączonych słuchawek. SandFly odczytuje tekst tylko do dwóch sekund po dotknięciu, geście, użyciu klawisza lub wpisaniu brajla. Pozostała mowa, np. powiadomienia, i dźwięki SandFly są pomijane, aby nie trafiły do nagrania. Wibracje nadal działają. Domyślnie opcja jest wyłączona.

Na klawiaturze fizycznej mowę zatrzymuje każdy klawisz poza modyfikatorami, klawiszami blokad i regulacji głośności. Zatrzymują ją także wszystkie skróty z Ctrl, Alt lub Meta. Wpisywanie znaków i Enter działają zgodnie z powyższymi ustawieniami. Spacja poza polem edycji zawsze przerywa mowę.

Gdy inna aplikacja nagrywa przez mikrofon oraz w trakcie rozmowy, nadal możesz gestem lub klawiszem odczytać na żądanie np. godzinę, poziom baterii lub tytuł okna.

Bez słuchawek SandFly przestaje mówić, gdy aplikacja przez pół sekundy nagrywa głos, np. podczas dyktowania lub w asystencie głosowym.

Bez słuchawek, gdy aplikacja zaczyna nagrywać, a Ty trzymasz przycisk dwukrotnym stuknięciem z przytrzymaniem, np. przycisk wiadomości głosowej w WhatsApp, SandFly przestaje mówić, nic nie odczytuje i nie odtwarza dźwięków tego, co pomija, dopóki znów nie dotkniesz ekranu, nie wykonasz gestu lub nie naciśniesz klawisza, niezależnie od ustawienia **Wyłączaj mowę podczas nagrywania**. Uniesienie palca z przycisku, które w WhatsApp blokuje nagrywanie, się nie liczy.

Ekran się nie wygasza, gdy SandFly mówi, a czas do wygaszenia ekranu liczy się od nowa po zakończeniu mowy. Na ekranie blokady ekran włączony utrzymuje tylko odczyt elementu z fokusem i opisy obrazów, a nigdy odczyt powiadomień. Wyłączenie ekranu klawiszem zasilania lub po upływie czasu wygaszania zatrzymuje mowę.

### Historia mowy {#speech-history}

Polecenie **Historia mowy** z grupy **Czytanie** otwiera ostatnie 100 wypowiedzi SandFly, od najnowszej.

- Wybierz wypowiedź, aby użyć **Kopiuj** lub, gdy wpis został skrócony, **Pokaż wszystko**.
- **Wyczyść historię** na końcu listy usuwa wszystkie wpisy, po potwierdzeniu, jeśli jest ich więcej niż jeden.

Historia jest przechowywana tylko w pamięci i znika po wyłączeniu SandFly. Nie jest zapisywana ani rejestrowana w dzienniku. Pomija wypowiedzi, gdy fokus jest w polu hasła lub gdy lista historii jest otwarta. Każdy wpis ma maksymalnie 2000 znaków.

Przypisz polecenie do gestu lub skrótu albo dodaj je do menu. Zobacz [](#commands).

### Zezwól na odczyt tekstu z innych aplikacji {#speech-other-apps}

Aplikacje i skrypty mogą przesyłać do SandFly tekst, który zostanie odczytany przy użyciu Twojego głosu i ustawień. W menu **Mowa** > **Zezwalaj innym aplikacjom na odczytywanie tekstu przez SandFly** znajdziesz poniższe opcje.

- **Zezwalaj innym aplikacjom na odczytywanie tekstu przez SandFly** włącza lub wyłącza odczyt z innych aplikacji. Domyślnie jest wyłączone.
- **Odtwarzaj dźwięk przed odczytaniem tekstu przekazanego przez inną aplikację** sygnalizuje przed każdą wypowiedzią, że tekst pochodzi z innej aplikacji. Domyślnie jest wyłączone.
- **Aplikacje** pokazują programy, które się połączyły. Zaznacz pole wyboru przy aplikacji, aby jej zezwolić na odczyt. Jeśli aplikacja może mówić przy zablokowanym urządzeniu, ma też osobne pole z nazwą i informacją o ekranie blokady. Gdy lista jest pusta, pojawia się komunikat, że żadna aplikacja jeszcze się nie połączyła.

Przy pierwszej próbie odczytu SandFly pokaże powiadomienie z nazwą aplikacji i przyciskami **Zezwól** oraz **Nie zezwalaj**. Tekst zostanie odczytany dopiero po przyznaniu dostępu. Gdy SandFly jest wyłączony lub wstrzymany, tekst z innych aplikacji jest pomijany. Inna aplikacja nie może przerwać ani zastąpić mowy SandFly.

Bieżąca klawiatura może odczytywać tekst bez dodawania do listy. Może też wyłączyć echo pisania SandFly na czas własnego wprowadzania tekstu.

Dokumentację dla programistów znajdziesz w [](#api-speech).

### Polecenia mowy i sterowanie czytaniem {#speech-commands}

W grupie **Mowa** dostępne są m.in. **Wstrzymaj lub wznów komunikaty głosowe**, **Włącz lub wyłącz mowę**, **Zwiększ szybkość mowy**, **Zmniejsz szybkość mowy**, **Zwiększ ton głosu**, **Zmniejsz ton głosu**, **Zmień język wypowiedzi**, **Automatycznie przełączaj język**, **Rozpoznawaj język na podstawie słów**, **Włącz lub wyłącz słownik mowy**, **Przełącz mowę na głośnik do rozmów**, **Wybierz profil głosowy**, **Następny profil głosowy**, **Poprzedni profil głosowy**, **Używaj efektów głosu**, **Wyciszanie tła**, **Sygnał wibracyjny**, **Zwiększ głośność mowy**, **Zmniejsz głośność mowy**, **Zresetuj szybkość mowy i ton**, **Włącz lub wyłącz sygnał dźwiękowy (ikony audio)** i **Otwórz ustawienia zamiany tekstu na mowę**.

W grupie **Czytanie** są polecenia **Powtórz ostatnią wypowiedź**, **Powtórz ostatnią wypowiedź wolniej**, **Przeliteruj ostatnią wypowiedź** i **Historia mowy**.

Pozycje związane z mową to **Szybkość mowy**, **Dodatkowe przyspieszenie mowy**, **Język wypowiedzi**, **Syntezator mowy**, **Profil głosowy**, **Efekty głosu** i pasma korektora. Domyślnie na liście jest tylko **Szybkość mowy**. Opcje **Kanał audio SandFly** i **Urządzenie odtwarzające** opisuje [](#sound-reading-controls). W grupie **Mowa** na ekranie **Sterowanie czytaniem** znajdziesz także **Odczytuj znaki interpunkcyjne i symbole**, **Emoji** i **Informuj o formatowaniu tekstu**, opisane w [](#verbosity-text), **Automatyczne tłumaczenie**, opisane w [](#translation), oraz **Odczytuj elementy tylko po przeniesieniu fokusu przez użytkownika**, opisane w [](#verbosity-own-speech).

O przypisywaniu poleceń do gestów i klawiszy oraz dodawaniu pozycji do sterowania czytaniem przeczytasz w [](#commands).
