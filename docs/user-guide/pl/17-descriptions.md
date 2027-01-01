## Opisy obrazów i ekranu {#descriptions}

SandFly może opisać obraz, na którym jest fokus, cały ekran albo widok z tylnego aparatu. Może też odpowiadać na pytania o to, co jest na obrazie. Masz do wyboru trzy źródła opisów.

- Usługa AI, taka jak Gemini, Claude lub OpenAI, z własnym kluczem API. Zobacz [](#descriptions-ai-services).
- SandFly Pro, bez własnego klucza API. Zobacz [](#pro).
- Model uruchamiany w telefonie, który nie przesyła materiałów przez sieć. Zobacz [](#descriptions-on-device).

Tekst z obrazów jest rozpoznawany na telefonie niezależnie od źródła opisów.

Na ekranie **Opisy obrazów i ekranu** możesz włączyć szczegółowe opisy i otworzyć rozpoznawanie na żywo. W **Usługi AI** wybierasz, co tworzy opisy. Te funkcje działają na telefonach i tabletach. Na zegarkach i telewizorach są niedostępne.

### Włącz opisy obrazów i ekranu {#descriptions-set-up}

1. Skonfiguruj usługę AI, SandFly Pro lub model na urządzeniu. Zobacz [](#descriptions-set-up-service), [](#pro) lub [](#descriptions-on-device-download).
2. Otwórz **Opisy obrazów i ekranu** i włącz **Szczegółowe opisy obrazów**.
3. Przeczytaj informację o tym, jakie dane i do kogo trafią. Wybierz **Włącz**.

Jeśli użyjesz **Opisz obraz** przy wyłączonej opcji **Szczegółowe opisy obrazów**, pojawi się okno **Włączyć szczegółowe opisy obrazów?**. Wybierz **Włącz**, żeby włączyć ustawienie i opisać obraz. Jeśli wybierzesz **Nie, dziękuję**, SandFly odczyta tylko rozpoznany tekst, a ustawienie pozostanie wyłączone.

Przy pierwszym użyciu **Opisz ekran** pojawi się okno **Opis ekranu** z informacją o przesyłaniu zrzutu. Wybierz **Włącz**, żeby uzyskać opis.

### Ustawienia opisów {#descriptions-settings}

Ekran **Opisy obrazów i ekranu** zawiera poniższe ustawienia.

- **Szczegółowe opisy obrazów** (domyślnie wyłączone): **Opisz obraz** wysyła obraz, na którym jest fokus, do usługi AI do opisów lub do modelu na urządzeniu, aby uzyskać pełny opis.
- **Usługa AI do opisów obrazów i ekranów**: usługa AI i model, które opisują obrazy i ekrany, odpowiadają na pytania o nie i opisują widok z aparatu w rozpoznawaniu na żywo. Zobacz [](#descriptions-service-per-use).
- **Zapisuj opisy** (domyślnie włączone): SandFly przechowuje na telefonie opisy uzyskane przez **Opisz obraz** i **Opisz ekran** i dla tego samego obrazu lub ekranu podaje zapisany opis bez wysyłania zapytania. Zobacz [](#descriptions-describe-image).
- **Usuń zapisane opisy** usuwa wszystkie zapisane opisy.
- **Automatyczne opisy tekstu na obrazach**: SandFly odczytuje tekst na obrazie po przeniesieniu na niego fokusu. Wybierz **Wszystkie obrazy**, **Tylko obrazy bez etykiet** (domyślnie) lub **Nie opisuj obrazów**. Tekst jest rozpoznawany na telefonie.
- **Pismo do rozpoznawania tekstu**: pismo, które rozpoznawanie tekstu na telefonie odczytuje dla języków bez modelu rozpoznawania tekstu: **Automatycznie** (domyślnie), **Łacińskie**, **Dewanagari**, **Chińskie**, **Japońskie** lub **Koreańskie**. Zobacz [](#descriptions-text-models).
- **Modele rozpoznawania tekstu** pobiera i usuwa modele rozpoznawania tekstu dla języków zapisywanych cyrylicą, pismem arabskim, hebrajskim, greckim, tajskim i innymi pismami. Zobacz [](#descriptions-text-models). Opcja jest niedostępna na zegarkach.
- **Rozpoznawanie na żywo** otwiera ekran rozpoznawania na żywo. Zobacz [](#descriptions-live-recognition). Opcja jest dostępna tylko na urządzeniach z aparatem.
- **Zrób zdjęcie i opisz** > **Wskazówki przy kadrowaniu** (domyślnie wyłączone) i **Włączaj latarkę przy słabym oświetleniu** (domyślnie wyłączone): zobacz [](#descriptions-take-picture-framing). Opcje są dostępne tylko na urządzeniach z aparatem.

### Modele rozpoznawania tekstu {#descriptions-text-models}

Rozpoznawanie tekstu na telefonie odczytuje litery łacińskie, pismo chińskie, japońskie, koreańskie i dewanagari. Pismo chińskie, japońskie, koreańskie lub dewanagari jest odczytywane, gdy jest nim zapisywany język mowy lub jeden z języków telefonu. Gdy wszystkie te języki są zapisywane literami łacińskimi, pismo wybiera pierwszy język z **Mowa** > **Głosy dla poszczególnych języków** lub z włączonej klawiatury, zapisywany jednym z tych czterech pism, np. nepalski dla dewanagari. Litery łacińskie są odczytywane razem z każdym z nich. Aby odczytywać jedno z tych pism niezależnie od języków, wybierz je w **Opisy obrazów i ekranu** > **Pismo do rozpoznawania tekstu**. **Automatycznie** (domyślnie) wybiera pismo na podstawie języków. Dla innych pism SandFly używa modelu języka, który najpierw trzeba pobrać. Modele są dostępne dla poniższych języków.

- Cyrylica: rosyjski, ukraiński, białoruski, bułgarski, serbski, macedoński, kazachski, kirgiski, tadżycki, mongolski, tatarski oraz uzbecki i azerbejdżański zapisywane cyrylicą. Inne języki zapisywane cyrylicą korzystają z modelu rosyjskiego.
- Pismo arabskie: arabski, perski, urdu, paszto, sindhi i ujgurski.
- Pismo hebrajskie: hebrajski i jidysz.
- Pisma Azji Południowej i Południowo-Wschodniej: bengalski, asamski, pendżabski, gudżarati, orija, tamilski, telugu, kannada, malajalam, syngaleski, tajski, laotański, khmerski, birmański, tybetański, dzongkha i malediwski.
- Inne pisma: grecki, ormiański, gruziński, amharski, tigrinia, syryjski, czirokeski i inuktitut.

SandFly używa modelu języka mowy lub pierwszego języka telefonu zapisywanego jednym z tych pism, także gdy w **Pismo do rozpoznawania tekstu** wybrano pismo. Bez modelu odczytywane są tylko litery łacińskie lub pismo wybrane w **Pismo do rozpoznawania tekstu**, a SandFly jednorazowo informuje, że model nie jest pobrany.

1. Otwórz **Opisy obrazów i ekranu** > **Modele rozpoznawania tekstu**.
2. Wybierz język. Pod językiem widać rozmiar jego modelu. Model zostanie pobrany, za pierwszym razem razem z modelem liter łacińskich, aby odczytywać tekst w obu pismach. Przy komórkowej transmisji danych najpierw otwiera się okno potwierdzenia z rozmiarem.

Aby zatrzymać pobieranie, ponownie wybierz język. Aby usunąć model, wybierz pobrany język, a potem **Usuń**. Model liter łacińskich jest usuwany razem z ostatnim językiem.

Modele pochodzą z projektu Tesseract OCR i są odczytywane przez Tesseract na telefonie. Rozpoznawanie trwa dłużej niż dla innych pism.

### Opisz obraz {#descriptions-describe-image}

1. Przenieś fokus na obraz.
2. Wybierz **Opisz obraz** w menu SandFly lub użyj przypisanego gestu albo klawisza. Zobacz [](#descriptions-commands).

W oknie **Opis obrazu** znajdziesz opis i tekst rozpoznany na obrazie. Możesz skopiować opis, ocenić go lub zadać pytanie. Zobacz [](#descriptions-questions).

Jeśli szczegółowy opis jest niedostępny, SandFly odczyta sam tekst z obrazu i poda powód. Na przykład może odczytać „Nie można uzyskać bardziej szczegółowego opisu obrazu” i wyjaśnienie albo poinformować, że opis wymaga połączenia z internetem.

Żeby usłyszeć opis bez otwierania okna, uruchom **Odczytaj opis obrazu**.

Przy usłudze AI lub SandFly Pro polecenia **Opisz obraz**, **Odczytaj opis obrazu**, **Opisz ekran** i **Odczytaj opis ekranu** odczytują opis zdanie po zdaniu w miarę nadchodzenia. Okno otwiera się przy pierwszym fragmencie tekstu i uzupełnia się w miarę nadchodzenia reszty. Tekst i ikony rozpoznane na telefonie są dodawane na końcu. Przesunięcie palcem lub polecenie, które zatrzymuje mowę, zatrzymuje odczyt pozostałych zdań, ale okno nadal otrzymuje cały opis i cały opis zostaje zapisany. Odpowiedzi na pytania, rozpoznawanie na żywo i AI na urządzeniu podają całą odpowiedź naraz.

Przy włączonym **Zapisuj opisy** SandFly przechowuje każdy opis na telefonie. Gdy ponownie uruchomisz **Opisz obraz**, **Odczytaj opis obrazu**, **Opisz ekran** lub **Odczytaj opis ekranu** dla dokładnie tego samego obrazu lub ekranu, SandFly od razu pokazuje lub odczytuje zapisany opis, bez wysyłania zapytania do usługi AI, SandFly Pro ani modelu na urządzeniu. Obraz jest uznawany za ten sam tylko wtedy, gdy wszystkie piksele są takie same. Ten sam obraz pokazany w innym rozmiarze lub ekran, na którym zmieniło się cokolwiek poza paskiem stanu i paskiem nawigacji, otrzymuje nowy opis. Zapisany opis jest podawany tylko wtedy, gdy **Język odpowiedzi AI** jest taki sam jak w chwili utworzenia opisu.

Aby uzyskać nowy opis zamiast zapisanego, uruchom polecenie ponownie w ciągu 2 minut. Nowy opis zastępuje zapisany. SandFly przechowuje do 2000 opisów. Gdy jest ich więcej, najpierw usuwa najrzadziej używane. Pytania o obraz lub ekran są zawsze wysyłane.

### Opisz ekran {#descriptions-describe-screen}

Uruchom **Opisz ekran**. SandFly zrobi zrzut, prześle go razem z elementami ekranu i otworzy okno **Opis ekranu**. W tym samym oknie możesz zadać pytania o ekran. Zobacz [](#descriptions-questions).

Żeby usłyszeć wynik bez otwierania okna, użyj **Odczytaj opis ekranu**.

**Opisz ekran** działa w obsługiwanych językach telefonu. Android blokuje zrzuty zabezpieczonych okien, na przykład niektórych ekranów aplikacji bankowych.

### Odczytaj tekst z obrazu lub ekranu {#descriptions-read-text}

**Odczytaj tekst z obrazu** odczytuje tekst w elemencie z fokusem, a **Odczytaj tekst z ekranu** tekst na całym ekranie. SandFly robi zrzut ekranu, rozpoznaje tekst na telefonie i odczytuje go od góry do dołu. Tekst zapisany cyrylicą, pismem arabskim, hebrajskim, greckim, tajskim i innymi pismami wymaga modelu języka. Zobacz [](#descriptions-text-models).

Usługa AI do opisów, SandFly Pro lub model na urządzeniu przepisuje tekst ze zrzutu w tych przypadkach:

- gdy na telefonie nie rozpoznano tekstu,
- od razu, gdy język mowy, język SandFly lub język telefonu jest zapisywany pismem, które nie jest rozpoznawane na telefonie: pismem z modelem, który nie jest pobrany, np. arabskim przed pobraniem modelu, lub pismem bez modelu.

SandFly odtwarza dźwięki postępu do chwili odczytania tekstu. Zrzut jest wysyłany dopiero po wyrażeniu zgody na wysyłanie obrazów (dla **Odczytaj tekst z obrazu**) lub zrzutów ekranu (dla **Odczytaj tekst z ekranu**): włącz **Szczegółowe opisy obrazów** lub wybierz **Włącz** w oknie **Opis ekranu**. Zobacz [](#descriptions-set-up). Przy AI na urządzeniu nic nie jest wysyłane. Gdy nie ma tekstu lub żadne z tych źródeł nie może go przepisać, SandFly odczytuje „Nie znaleziono tekstu”.

Oba polecenia wymagają Androida 11 lub nowszego. Nie można zrobić zrzutu zabezpieczonych okien, np. niektórych aplikacji bankowych.

### Odczytuj napisy {#descriptions-subtitles}

**Odczytuj napisy** włącza lub wyłącza odczyt napisów. Gdy jest włączony, SandFly mniej więcej raz na sekundę robi zrzut ekranu, rozpoznaje na telefonie tekst w dolnej jednej trzeciej ekranu i odczytuje wiersze, których nie było na poprzednim zrzucie. Tekst taki sam jak wcześniej lub różniący się tylko kilkoma literami nie jest odczytywany ponownie. Wiersze bez liter, np. czas filmu, nie są odczytywane.

**Odczytuj napisy w elemencie z fokusem** robi to samo w elemencie z fokusem, np. w odtwarzaczu wideo, który nie zajmuje całego ekranu. Najpierw przenieś fokus na element.

SandFly odczytuje „Odczyt napisów włączony” i „Odczyt napisów wyłączony”. Odczyt napisów kończy się po ponownym uruchomieniu jednego z poleceń, po przejściu na pierwszy plan innej aplikacji lub po wyłączeniu ekranu. Przy włączonym **Automatyczne tłumaczenie** napisy są tłumaczone. Zobacz [](#translation-automatic).

Tekst jest rozpoznawany tak jak przy **Odczytaj tekst z ekranu**, bez usługi AI. Oba polecenia wymagają Androida 11 lub nowszego. W aplikacjach blokujących zrzuty ekranu, np. niektórych aplikacjach do strumieniowania wideo, nie widać tekstu. Na Androidzie 14 i nowszym SandFly odczytuje „Ta aplikacja blokuje zrzuty ekranu, więc nie można odczytać jej napisów”, gdy odczyt napisów zaczyna się w takiej aplikacji lub gdy jeden z jej ekranów przechodzi na pierwszy plan.

### Zadaj pytanie o obraz lub ekran {#descriptions-questions}

Pytania trafiają do tej samej usługi AI albo do tego samego modelu co opis.

W oknie **Opis obrazu** lub **Opis ekranu** są dwie możliwości.

- **Zapytaj głosem** nagrywa pytanie przy użyciu mechanizmu rozpoznawania mowy wybranego w **Pisanie** > **Dyktowanie**. SandFly wyśle pytanie, a następnie odczyta odpowiedź. Żeby zakończyć nagrywanie, wybierz **Przestań słuchać**. Zobacz [](#typing).
- **Wpisz pytanie** otwiera pole tekstowe. Wpisz pytanie i wybierz **Zapytaj**.

Odpowiedzi zostają w oknie. Możesz zadawać kolejne pytania o ten sam obraz lub ekran.

Możesz też od razu użyć polecenia **Zapytaj o obraz** lub **Zapytaj o ekran**.

1. Jeśli pytasz o obraz, przenieś na niego fokus.
2. Uruchom odpowiednie polecenie. SandFly zrobi zrzut obrazu lub ekranu i zacznie nagrywanie.
3. Wypowiedz pytanie. Nagrywanie zakończy się po przerwie w mówieniu lub przy ponownym użyciu polecenia.

SandFly wyśle pytanie i odczyta odpowiedź. Gdy nagrywania nie da się rozpocząć, otworzy się pole tekstowe. Wpisz pytanie i wybierz **Zapytaj**. Jeśli jeszcze nie wyraziłeś zgody na przesyłanie zrzutów do usługi AI, polecenie otworzy odpowiednio **Opisz obraz** lub **Opisz ekran**, gdzie znajdziesz okno zgody.

### Polecenia dotyczące opisów {#descriptions-commands}

W ustawieniach **Polecenia** otwórz kategorię **Opisy obrazów i ekranu**. Możesz tam przypisać polecenia do gestów i klawiszy lub dodać je do menu SandFly. Zobacz [](#commands).

- **Zrób zdjęcie i opisz** robi zdjęcie tylnym aparatem i je opisuje. Zobacz [](#descriptions-take-picture).
- **Opisz obraz** wyświetla opis obrazu, na którym jest fokus. **Odczytaj opis obrazu** czyta go na głos, a **Zapytaj o obraz** odpowiada na wypowiedziane pytanie.
- **Opisz ekran**, **Odczytaj opis ekranu** i **Zapytaj o ekran** robią to samo dla całego ekranu.
- **Odczytaj tekst z obrazu** i **Odczytaj tekst z ekranu** odczytują tekst w elemencie z fokusem lub na całym ekranie. Zobacz [](#descriptions-read-text).
- **Odczytuj napisy** i **Odczytuj napisy w elemencie z fokusem** włączają lub wyłączają odczyt napisów. Zobacz [](#descriptions-subtitles).
- **Udostępnij obraz elementu z fokusem** i **Udostępnij zrzut ekranu** robią zrzut elementu z fokusem lub całego ekranu i otwierają z nim panel udostępniania Androida. W ten sposób możesz wysłać zrzut do innej aplikacji. Polecenia wymagają Androida 11 lub nowszego. Zabezpieczone okna na zrzucie są czarne.
- **Zapisz zrzut ekranu elementu z fokusem** zapisuje zrzut elementu z fokusem jako obraz PNG w folderze Pictures/Screenshots, gdzie galeria pokazuje go razem z innymi zrzutami ekranu. SandFly odczytuje „Zrzut ekranu zapisany” lub „Nie udało się wykonać zrzutu ekranu”. Wymaga Androida 11 lub nowszego. Na Androidzie 14 i nowszym zamiast zapisywać obraz zabezpieczonego okna SandFly odczytuje „Ta aplikacja blokuje zrzuty ekranu”; przed Androidem 14 zabezpieczone okna są na obrazie czarne.
- **Zgłoś odpowiedź AI** otwiera zgłoszenie problemu z ostatnim tekstem zwróconym przez model, na przykład opisem lub odpowiedzią. Zobacz [](#help).

Jeśli masz SandFly Pro, w tej kategorii są też polecenia SandFly Pro: polecenia rozpoznawania ekranu, **Przeglądaj ekran**, **Przeglądaj obraz**, **Wpisz zadanie dla agenta AI**, **Utwórz skrypt za pomocą SandFly Pro** i polecenia zdalnego sterowania. **Uruchom lub zatrzymaj zadanie agenta AI** jest w kategorii **SandFly**. Zobacz [](#pro).

Kategoria **Rozpoznawanie na żywo** ma polecenie dla każdego trybu, na przykład **Rozpoznawanie na żywo: Sceny**, oraz polecenie **Zatrzymaj rozpoznawanie na żywo**. Zobacz [](#descriptions-live-recognition).

Domyślne gesty i skróty znajdziesz w [](#appendix-gestures) i [](#appendix-keyboard-shortcuts).

#### Czynności AI podczas czytania {#descriptions-ai-actions}

Opcja **Czynności AI** pozwala wybrać polecenie bez otwierania menu. Wymaga Androida 11 lub nowszego. Obejmuje **Opisz ekran**, **Odczytaj opis ekranu**, **Zapytaj o ekran**, **Opisz obraz**, **Odczytaj opis obrazu**, **Zapytaj o obraz**, **Odczytaj tekst z obrazu**, **Odczytaj tekst z ekranu**, **Udostępnij obraz elementu z fokusem** i **Udostępnij zrzut ekranu**, a w SandFly Pro także **Przeglądaj ekran**, **Przeglądaj obraz**, **Uruchom lub zatrzymaj zadanie agenta AI** i **Wpisz zadanie dla agenta AI**.

1. Wybierz **Czynności AI** w sterowaniu czytaniem.
2. Przesuń palcem w górę lub w dół, żeby wybrać czynność.
3. Stuknij dwa razy, żeby ją wykonać.

Dwukrotne stuknięcie uruchamia ostatnio odczytaną czynność, dopóki fokus pozostaje na tym samym elemencie. W **Sterowanie czytaniem** > **Uwzględniane czynności AI** możesz wybrać, co znajdzie się na liście. Domyślnie włączone są wszystkie czynności. SandFly pomija te, które są w danej chwili niedostępne. Zobacz [](#commands).

### Zrób zdjęcie z opisem {#descriptions-take-picture}

**Zrób zdjęcie i opisz** otwiera ekran, który robi jedno zdjęcie tylnym aparatem i opisuje je tak samo jak **Opisz obraz**. W oknie opisu możesz też zadawać pytania o zdjęcie. Polecenie jest dostępne na urządzeniach z aparatem.

1. Uruchom **Zrób zdjęcie i opisz**. Usłyszysz „Trzymaj telefon nieruchomo”, po czym SandFly zrobi zdjęcie.
2. Przeczytaj opis. Jeśli potrzebujesz szczegółów, zadaj pytanie o zdjęcie.
3. Żeby zrobić następne zdjęcie, wybierz **Zrób kolejne zdjęcie**.

Przy pierwszym użyciu pojawi się systemowa prośba o dostęp do aparatu.

#### Wskazówki przy kadrowaniu {#descriptions-take-picture-framing}

Przy włączonym **Wskazówki przy kadrowaniu** w **Opisy obrazów i ekranu** > **Zrób zdjęcie i opisz** SandFly przed zrobieniem zdjęcia szuka tekstu w widoku z aparatu i mówi, jak przesunąć telefon.

1. Uruchom **Zrób zdjęcie i opisz**. SandFly odczyta „Skieruj aparat na tekst”.
2. Wykonuj polecenia: „Przesuń telefon w lewo”, „Przesuń telefon w prawo”, „Przesuń telefon w górę”, „Przesuń telefon w dół”, „Zbliż telefon”, „Odsuń telefon” lub „Trzymaj telefon nieruchomo”. Góra i dół oznaczają kierunek do górnej i dolnej krawędzi ekranu. Polecenie jest odczytywane, gdy się zmieni, najczęściej co 1,5 sekundy.
3. Gdy tekst jest w kadrze, a telefon pozostaje nieruchomy przez około sekundę, SandFly odtwarza dźwięk i robi zdjęcie.

**Zrób zdjęcie** robi zdjęcie w dowolnej chwili. Gdy w ciągu 5 sekund nie zostanie znaleziony tekst, SandFly raz odczytuje „Nie wykryto tekstu”. Zdjęcie jest wtedy robione tylko przez **Zrób zdjęcie** lub po znalezieniu i skadrowaniu tekstu.

Pole wyboru **Wskazówki przy kadrowaniu** pod przyciskiem na ekranie Zrób zdjęcie i opisz włącza lub wyłącza to ustawienie. Gdy zmienisz je przed zrobieniem zdjęcia, aparat uruchamia się ponownie ze wskazówkami lub bez nich, a SandFly odczytuje „Skieruj aparat na tekst” lub „Trzymaj telefon nieruchomo”.

Wskazówki korzystają z tekstu znalezionego przez rozpoznawanie tekstu na telefonie, kilka klatek na sekundę. Do chwili opisania zdjęcia nic nie jest wysyłane. Wskazówki nie wykrywają krawędzi strony ani tekstu całkowicie poza kadrem. Gdy rozpoznawanie tekstu jest niedostępne, SandFly odczytuje „Trzymaj telefon nieruchomo” i robi zdjęcie tak jak bez wskazówek.

**Włączaj latarkę przy słabym oświetleniu** działa przy włączonym **Wskazówki przy kadrowaniu**: gdy czujnik światła odczytuje mniej niż 10 luksów, SandFly włącza latarkę. Latarka wyłącza się po zrobieniu zdjęcia lub opuszczeniu ekranu.

### Usługi AI {#descriptions-ai-services}

Na głównym ekranie ustawień otwórz **Usługi AI**. Tu wybierasz źródło opisów obrazów i ekranów oraz odpowiedzi na pytania o nie. Ta sama usługa obsługuje rozpoznawanie na żywo, tłumaczenie z opcją **Jak w sekcji „Usługi AI”** i inne funkcje korzystające z AI. Opisy i tłumaczenie mogą korzystać z innej usługi. Zobacz [](#descriptions-service-per-use).

Ekran zawiera poniższe pozycje.

- **Usługa AI** pokazuje używaną usługę. Lista zawiera tylko skonfigurowane usługi i **Brak**.
- Każda usługa ma własny ekran: **Ustawienia SandFly Pro**, **Ustawienia Gemini**, **Ustawienia Claude**, **Ustawienia OpenAI (ChatGPT)**, **Ustawienia Mistral**, **Ustawienia Groq**, **Ustawienia OpenRouter**, **Ustawienia Ollama Cloud**, **Ustawienia Qwen**, **Ustawienia Zhipu GLM**, **Ustawienia Baichuan**, **Ustawienia DeepSeek**, **Ustawienia Kimi**, **Ustawienia Hunyuan**, **Ustawienia SiliconFlow** i **Ustawienia Inna usługa**. Pozycja używanej usługi ma opis **W użyciu**, a pozycja usługi bez konfiguracji **Nie skonfigurowano**. **Ustawienia SandFly Pro** jest w wydaniach z SandFly Pro i otwiera ekran SandFly Pro. Zobacz [](#pro).
- **Język odpowiedzi AI**: język opisów, odpowiedzi na pytania, wyników rozpoznawania na żywo, odpowiedzi na polecenia głosowe i komunikatów agenta SandFly Pro. Do wyboru są **Język urządzenia** (domyślnie); **Język pytania lub tekstu**, czyli język pytania, a przy opisie bez pytania język tekstu na ekranie lub obrazie, a gdy tekstu nie ma, język urządzenia; albo język z listy. Model na urządzeniu, który nie obsługuje danego języka, odpowiada po angielsku, a odpowiedź jest tłumaczona na telefonie. Tłumaczenie ma własny język docelowy. Zobacz [](#translation).
- **AI na urządzeniu**: zobacz [](#descriptions-on-device).
- **Utrzymuj modele rozpoznawania w pamięci** i **Serwer pobierania modeli**: zobacz [](#descriptions-model-settings).

#### Skonfiguruj usługę {#descriptions-set-up-service}

1. Otwórz **Usługi AI** i ustawienia usługi, na przykład **Ustawienia Claude**.
2. W przypadku **Inna usługa** wybierz **Adres**. Wpisz adres zaczynający się od `https://`. Usługa musi udostępniać interfejs czatu zgodny z OpenAI i przyjmować obrazy.
3. Otwórz pozycję klucza API, na przykład **Klucz API Claude**. Jeśli dostawca udostępnia stronę tworzenia klucza, przejdziesz do niej przyciskiem **Uzyskaj klucz**. Każda pozycja klucza API przyjmuje kilka kluczy, po jednym w polu. **Wklej klucze** dodaje klucze ze schowka, po jednym w wierszu, każdy we własnym polu. Gdy klucz osiągnie limit użycia, SandFly używa następnego klucza; klucz, który osiągnął limit dzienny, jest używany ponownie po północy czasu pacyficznego. Limity dotyczą każdego projektu usługi, więc klucze z tego samego projektu mają wspólny limit. Warunki niektórych usług nie pozwalają używać dodatkowych kluczy lub kont w celu obejścia limitów. Wybierz **Zapisz**.
4. Otwórz pozycję modelu, na przykład **Model Claude**. SandFly pobierze listę modeli dostępnych dla Twojego klucza. Wybierz model z listy lub użyj **Wprowadź nazwę modelu** i wpisz ją ręcznie. Jeśli pobranie listy się nie powiedzie, SandFly poda przyczynę i otworzy pole nazwy.

Pole **Szukaj modeli** nad listą, tutaj i w **Ustawienia Gemini**, pokazuje tylko modele, których nazwa lub identyfikator zawiera każde wpisane słowo, a SandFly odczytuje, ile modeli znaleziono. **Automatycznie**, **Brak** i **Wprowadź nazwę modelu** są na liście tylko wtedy, gdy pole jest puste.

Lista pokazuje tylko modele, które odpowiadają na zapytania czatu, a jeśli usługa podaje, które modele przyjmują obrazy, tylko te modele. Modele do mowy, transkrypcji, generowania obrazów, osadzeń (embeddings) i moderacji nie są wyświetlane. Używany model jest zawsze na liście. Aby użyć modelu spoza listy, wybierz **Wprowadź nazwę modelu**.

Usługa jest gotowa, gdy ma adres, klucz API i model. Jeżeli nie używasz innej usługi, SandFly od razu zacznie korzystać z nowo skonfigurowanej. Żeby usunąć klucz, wyczyść jego pole i wybierz **Zapisz**. Gdy używana usługa straci klucz lub model, SandFly przejdzie na następną skonfigurowaną usługę albo wybierze **Brak**.

Klucze API pozostają w telefonie. Eksport ustawień ich nie obejmuje. Zobacz [](#profiles).

#### Wybierz usługę AI {#descriptions-choose-service}

1. Otwórz **Usługi AI** > **Usługa AI**.
2. Wybierz usługę lub **Brak**, żeby wyłączyć opisy AI.

Jeśli żadna usługa nie jest skonfigurowana, pojawi się komunikat „Nie skonfigurowano żadnej usługi AI. Skonfiguruj jedną w jej ustawieniach poniżej”.

Opcja sterowania czytaniem **Usługa AI**, domyślnie wyłączona, zmienia to samo ustawienie. Przesuń palcem w górę lub w dół, aby przełączać skonfigurowane usługi. SandFly odczytuje nazwę usługi. Opcja nie obejmuje **Brak** ani SandFly Pro bez licencji. Gdy skonfigurowano mniej niż dwie usługi, SandFly odczytuje „Skonfigurowano tylko jedną usługę AI” lub „Nie skonfigurowano żadnej usługi AI”, a ustawienie się nie zmienia. Dodaj tę opcję w **Sterowanie czytaniem**. Zobacz [](#commands). Polecenia **Usługa AI: następna wartość** i **Usługa AI: poprzednia wartość** w kategorii **Wartości ustawień** robią to samo bez wybierania opcji sterowania czytaniem.

#### Usługa AI do opisów i tłumaczenia {#descriptions-service-per-use}

Opisy i tłumaczenie mogą korzystać z innej usługi niż ta wybrana w **Usługi AI** > **Usługa AI**, np. z Gemini do opisów i DeepSeek do tłumaczenia.

1. Otwórz **Opisy obrazów i ekranu** > **Usługa AI do opisów obrazów i ekranów**. Usługę tłumaczenia wybierasz w **Tłumaczenie** > **Usługa tłumaczenia**. Zobacz [](#translation-service).
2. Wybierz **Jak w sekcji „Usługi AI”** (domyślnie) lub skonfigurowaną usługę.
3. Dla usługi wybierz model: **Model wybrany w ustawieniach usługi „_usługa_”**, model z listy usługi lub **Wprowadź nazwę modelu**. SandFly Pro nie ma wyboru modelu.

Gdy wybrana usługa przestanie być skonfigurowana, ustawienie pokazuje „nie skonfigurowano” i używana jest usługa z **Usługi AI**. Gdy włączone jest **Używaj AI na urządzeniu**, model na urządzeniu jest używany do opisów oraz do tłumaczenia z opcją **Jak w sekcji „Usługi AI”**. Inne funkcje, np. polecenia głosowe z AI, korzystają z usługi z **Usługi AI**. Opcja sterowania czytaniem **Usługa AI** zmienia tylko usługę w **Usługi AI**.

#### Ustawienia Gemini {#descriptions-gemini}

**Ustawienia Gemini** zawiera trzy pozycje.

- **Klucz API Gemini** to klucz z Google AI Studio. Przycisk **Uzyskaj klucz** otwiera stronę, na której możesz go utworzyć.
- **Model Gemini**: **Automatyczny** (domyślnie) używa Gemini Flash, a gdy Flash jest zajęty, **Zapasowy model Gemini**. Możesz też wybrać inny model z listy, którą Google podaje dla Twojego klucza. Gdy ten model jest zajęty lub zbyt długo nie odpowiada, SandFly pyta **Zapasowy model Gemini**. Lista pokazuje tylko modele Gemini, które opisują obrazy, oraz używany model.
- **Zapasowy model Gemini**: **Automatycznie** (domyślnie) używa Gemini Flash-Lite, gdy **Model Gemini** jest zajęty, osiągnie limit wykorzystania lub zbyt długo nie odpowiada. Wybierz **Brak**, aby zakończyć po **Model Gemini**, albo wybierz inny model z listy, którą Google podaje dla Twojego klucza.

W bezpłatnym wariancie Gemini API Google może zachowywać otrzymane materiały i wykorzystywać je do ulepszania swoich produktów.

#### Dane przekazywane do usługi {#descriptions-privacy}

Wybrana usługa otrzymuje obrazy, zrzuty oraz pytania, które jej przekazujesz. Przed pierwszą wysyłką SandFly pokazuje adres usługi. Obowiązują zasady prywatności danego dostawcy. Z włączoną opcją **Używaj AI na urządzeniu** opisy nie wychodzą z telefonu.

### AI działające na urządzeniu {#descriptions-on-device}

Możesz pobrać model działający na telefonie. Nie potrzebujesz klucza API ani połączenia do tworzenia opisów po pobraniu. Lokalny model zwykle działa wolniej i zużywa więcej baterii. Wymaga procesora ARM 64-bit i odpowiedniej ilości pamięci. Nie działa na zegarkach.

Gdy włączone jest **Używaj AI na urządzeniu**, **Opisz obraz**, **Opisz ekran**, pytania, rozpoznawanie na żywo oraz tłumaczenie z opcją **Jak w sekcji „Usługi AI”** korzystają z modelu na telefonie zamiast z usługi AI. Do szczegółowych opisów potrzebny jest także przełącznik **Szczegółowe opisy obrazów**. Do tłumaczenia możesz wybrać inny pobrany model, także przy wyłączonym **Używaj AI na urządzeniu**. Zobacz [](#translation-on-device-model).

#### Pobierz model {#descriptions-on-device-download}

1. Otwórz **Usługi AI** > **AI na urządzeniu**.
2. Wybierz **Model**, a następnie model z listy. Przy każdym jest rozmiar, ilość potrzebnej pamięci i krótki opis. Pozycje mogą mieć oznaczenia **pobrany** lub **eksperymentalny**. Lista pokazuje modele, na które telefon ma wystarczająco dużo pamięci, oraz modele już pobrane.
3. Wybierz **Pobierz model**. Przycisk podaje rozmiar pobierania. Jeśli korzystasz z danych mobilnych, pojawi się okno potwierdzenia.
4. Po zakończeniu pobierania włącz **Używaj AI na urządzeniu**.

Zalecany model to **Gemma 4 E2B**. Jeśli telefon ma wystarczająco dużo pamięci, jest to wybór domyślny. Na innych telefonach domyślny jest największy model, który się mieści. Modele eksperymentalne mogą działać gorzej.

Modeli przeznaczonych tylko do tłumaczenia, np. **Hy-MT3 1.8B**, nie ma na tej liście. Wybierzesz je w **Tłumaczenie** > **Usługa tłumaczenia**. Zobacz [](#translation-on-device-model).

**LFM3-VL 2B** zastępuje **LFM2.5-VL 1.6B** i **LFM2.5-VL 3B**, których nie ma już na liście. Gdy wybrany jest jeden z nich, **Model** pokazuje **LFM3-VL 2B**, a pobrany model LFM2.5-VL opisuje obrazy do chwili pobrania **LFM3-VL 2B**. Potem SandFly usuwa model LFM2.5-VL. **LFM3-VL 2B** wymaga około 6 GB pamięci. Na telefonie z mniejszą ilością pamięci pobrany **LFM2.5-VL 1.6B** jest używany do chwili usunięcia go w **Zarządzaj modelami**. Bez niego domyślny jest największy model, który się mieści, np. **Qwen2-VL 2B** na telefonie z 4 GB i **LLaVA-OneVision 0.5B** na telefonie z 3 GB.

**LFM2.5-VL 450M** (0,4 GB) pozostaje na liście jako mniejszy model obok **LFM3-VL 2B**. Pobranie **LFM3-VL 2B** go nie usuwa.

Niektóre modele obsługują tylko część języków. Na przykład modele **SmolVLM2** obsługują tylko angielski, a **LFM3-VL 2B** nie obsługuje niderlandzkiego. Gdy model nie obsługuje języka telefonu, a ten język jest pobrany w **Tłumaczenie** > **Języki tłumaczenia na urządzeniu**, SandFly tłumaczy na telefonie pytania na angielski, a odpowiedzi z powrotem na język telefonu, dla **Opisz obraz**, **Opisz ekran**, pytań i rozpoznawania na żywo. Bez pobranego języka pytania i odpowiedzi trafiają do modelu bez tłumaczenia. Zobacz [](#translation-on-device).

Podczas pobierania pozycja pokazuje postęp i pozostały czas. SandFly odczytuje postęp po każdej ćwiartce, a na końcu mówi „Model pobrany”. Postęp znajdziesz też w powiadomieniu. Wybierz pozycję pobierania, żeby je zatrzymać. Jeśli rozpoczniesz ponownie, pobieranie ruszy od tego samego miejsca. SandFly sprawdzi plik i usunie go, jeśli nie odpowiada wybranemu modelowi.

Jeśli samodzielnie pobrałeś model Gemma 4, wybierz **Użyj pliku modelu z pamięci urządzenia** i wskaż plik `.litertlm`. SandFly odczyta „Model zainstalowany” albo poinformuje, że plik jest nieobsługiwany.

#### Ustawienia modelu na urządzeniu {#descriptions-on-device-settings}

- **Używaj AI na urządzeniu** włącza opisy za pomocą modelu na telefonie. Jest domyślnie wyłączone. Można je włączyć po pobraniu modelu.
- **Model** pozwala wybrać model, z którego chcesz korzystać.
- **Pobierz model** pobiera wybrany model. Pozycja jest widoczna, dopóki model nie jest pobrany.
- **Zarządzaj modelami** pokazuje pobrane modele, niedokończone pobrania oraz miejsce, które zajmują. Żeby zwolnić miejsce, wybierz model i użyj **Usuń**.
- **Użyj pliku modelu z pamięci urządzenia** instaluje model ze wskazanego pliku.
- **Limit czasu oczekiwania na odpowiedź** pozwala ustawić od 1 do 10 minut. Domyślnie są to 3 minuty. **Opisz ekran** potrzebuje więcej czasu niż **Opisz obraz**.
- **Krótsze opisy ekranu** ogranicza zakres odpowiedzi polecenia **Opisz ekran**, dzięki czemu wynik pojawia się wcześniej. Opcja jest domyślnie wyłączona.
- W **Procesor** możesz wybrać **CPU**, **GPU** lub **NPU**. Ta pozycja pojawia się tylko na telefonie, na którym model może działać na GPU lub NPU. Po wybraniu **NPU** SandFly używa modelu przygotowanego dla danego układu. Ustawienia **Model** nie można wtedy zmienić.

Podczas ładowania i działania modelu SandFly odtwarza powtarzające się dźwięki. Możesz je wyłączyć w **Dźwięk i wibracje** > **Poszczególne dźwięki i wibracje**. Zobacz [](#sound).

#### Pamięć modelu {#descriptions-on-device-memory}

Model ładuje się przy pierwszym żądaniu i działa w osobnym procesie. Przed załadowaniem modelu SandFly sprawdza, czy telefon ma wystarczająco dużo wolnej pamięci. Jeśli nie, odczytuje komunikat o braku wolnej pamięci RAM z nazwą modelu. Jeśli Android zatrzyma model z braku pamięci, SandFly o tym informuje. W obu przypadkach zamknij część aplikacji albo wybierz mniejszy model.

Opcja **Ignoruj limity pamięci RAM dla AI na urządzeniu** w **Ustawienia programisty** pokazuje wszystkie modele, pozwala wybrać dowolny pobrany model i ładuje go bez sprawdzania wolnej pamięci.

### Ustawienia wspólne dla modeli {#descriptions-model-settings}

Te ustawienia znajdziesz w **Usługi AI** oraz w **Pisanie** > **Dyktowanie**. Obejmują lokalne modele AI i modele rozpoznawania mowy do dyktowania.

- **Utrzymuj modele rozpoznawania w pamięci** określa, jak długo modele pozostają w pamięci po użyciu. Możesz wybrać domyślne **Zwolnij po użyciu**, **5 minut**, **15 minut**, **30 minut** lub **Do zatrzymania SandFly**. Lokalny model AI pozostaje w pamięci przez co najmniej 2 minuty po każdym żądaniu. Jeśli wybierzesz **Do zatrzymania SandFly**, model AI ładuje się już przy uruchomieniu SandFly.
- W **Serwer pobierania modeli** wybierz domyślne **Hugging Face** lub **hf-mirror.com**, jeśli Hugging Face jest niedostępne.

### Rozpoznawanie na żywo {#descriptions-live-recognition}

Ekran **Rozpoznawanie na żywo** opisuje to, co widzi tylny aparat. Otwórz **Opisy obrazów i ekranu** > **Rozpoznawanie na żywo** albo użyj opcji sterowania czytaniem lub poleceń **Rozpoznawanie na żywo**. Funkcja jest niedostępna na urządzeniach bez aparatu i na zegarkach oraz telewizorach.

Każdy tryb możesz włączyć lub wyłączyć osobnym polem wyboru.

- **Sceny** opisują to, co widzi aparat.
- **Tekst** odczytuje napisy widoczne w kadrze. SandFly rozpoznaje tekst na telefonie.
- **Wskaż i czytaj** odczytuje tekst wskazany palcem w kadrze. Wybierz domyślne **Odczytuj tekst nad czubkiem palca** lub **Odczytuj tekst pod czubkiem palca**.
- **Wykrywanie osób** opisuje osoby widoczne w kadrze.
- **Wykrywanie drzwi** opisuje drzwi widoczne w kadrze.
- **Pytanie** odpowiada na pytanie lub prośbę dotyczącą każdego nowego widoku z aparatu, np. „Czy światło jest włączone?” lub „Powiedz, gdy zobaczysz znak przystanku autobusowego”. Zobacz [](#descriptions-live-recognition-ask).
- **Wykrywanie kolorów** podaje kolory w środku kadru, np. „Ciemnoniebieski”, „Jasnoszary” lub „Czerwony i biały”, albo odczytuje „Mieszane kolory”, gdy żaden kolor nie zajmuje wystarczającej części kadru. Kolor jest odczytywany, gdy się zmieni i utrzyma przez około pół sekundy. Jasność i ciemność zależą od oświetlenia i automatycznej ekspozycji aparatu. SandFly rozpoznaje kolory na telefonie.
- **Poziom światła** odczytuje poziom z czujnika, od **Ciemno** przez **Słabe światło**, **Normalne światło** i **Jasne światło** po **Bardzo jasne światło**. Ten tryb nie używa aparatu.
- **Sygnalizuj poziom światła dźwiękiem** odtwarza ciągły dźwięk, którego wysokość rośnie z jasnością obrazu z tylnego aparatu, od 200 Hz w ciemności do 1600 Hz w pełnym słońcu. Dźwięk ma głośność dźwięków SandFly i cichnie po wyłączeniu trybu lub opuszczeniu ekranu.

W wierszu stanu zobaczysz **Aparat włączony** lub **Aparat wyłączony**. Gdy po raz pierwszy uruchomisz tryb korzystający z aparatu, pojawi się systemowa prośba o uprawnienie.

Na urządzeniach z lampą błyskową pod trybami są dwa pola wyboru. Zobacz [](#descriptions-live-recognition-torch).

Opisy mogą zawierać błędy. Nie polegaj na nich podczas przemieszczania się. Opisy osób i drzwi powstają tylko na podstawie obrazu i nie zawierają informacji o odległości.

#### Steruj rozpoznawaniem na żywo {#descriptions-live-recognition-use}

1. Wybierz **Rozpoznawanie na żywo** w sterowaniu czytaniem. Ta opcja wymaga Androida 11 lub nowszego.
2. Przesuń palcem w górę albo w dół. Usłyszysz nazwę trybu i informację, czy jest włączony.
3. Stuknij dwa razy, żeby zmienić stan trybu. Jeśli ekran rozpoznawania jest zamknięty, otworzy się przy tym geście.

Gdy ekran rozpoznawania jest otwarty, możesz wykonać dwa gesty.

- Stuknij dwoma palcami, żeby przerwać mowę i odczytać następny wynik.
- [Przesuń szybko dwa palce tam i z powrotem](#gestures-scrub-pinch-spread), żeby wyłączyć wszystkie tryby i zamknąć ekran.

SandFly odczytuje wyniki własnym głosem, również podczas odtwarzania innego dźwięku. Mikrofonu używa tylko **Dyktuj pytanie**. Aparat wyłączy się po opuszczeniu ekranu, zablokowaniu telefonu, wstrzymaniu SandFly lub wyłączeniu wszystkich trybów.

#### Latarka {#descriptions-live-recognition-torch}

Ekran rozpoznawania na żywo ma dwa pola wyboru dla latarki tylnego aparatu. Są dostępne tylko na urządzeniach z lampą błyskową.

- **Latarka** włącza lub wyłącza latarkę, gdy aparat jest włączony. Przy wyłączonym aparacie nie można jej zaznaczyć. Latarka pozostaje w ustawionym stanie do wyłączenia aparatu lub do włączenia **Poziom światła** albo **Sygnalizuj poziom światła dźwiękiem**.
- **Włączaj latarkę przy słabym oświetleniu** (domyślnie wyłączone): gdy aparat jest włączony, SandFly włącza latarkę, gdy czujnik światła odczytuje mniej niż 10 luksów, i wyłącza ją, gdy odczyt osiągnie 50 luksów. SandFly odczytuje wtedy „Latarka, włączona” lub „Latarka, wyłączona”. Ręczne wybranie **Latarka** wyłącza to działanie do wyłączenia aparatu. Latarka nie włącza się sama, gdy włączony jest **Poziom światła** lub **Sygnalizuj poziom światła dźwiękiem**, ponieważ jej światło zmienia ich pomiar. Włączenie jednego z nich wyłącza latarkę.

Latarka wyłącza się razem z aparatem: po opuszczeniu ekranu, zablokowaniu telefonu, wstrzymaniu lub zatrzymaniu SandFly albo wyłączeniu wszystkich trybów korzystających z aparatu.

#### Pytanie {#descriptions-live-recognition-ask}

Gdy włączony jest tryb **Pytanie**, pod nim na ekranie rozpoznawania na żywo widać pole **Pytanie** z dwoma przyciskami.

- **Ustaw pytanie** ustawia tekst z pola jako pytanie. To samo robi klawisz **Gotowe** na klawiaturze.
- **Dyktuj pytanie** nagrywa pytanie przez dyktowanie SandFly, które kończy się po przerwie w mówieniu, i ustawia je. **Zatrzymaj dyktowanie** zatrzymuje nagrywanie. Przy pierwszym użyciu pojawi się prośba o dostęp do mikrofonu.

Pytanie jest wysyłane z każdym obrazem z aparatu, z taką samą częstotliwością jak w trybie **Sceny**, a odpowiedź jest odczytywana. Ta sama odpowiedź nie jest odczytywana ponownie przez 30 sekund. Nic nie jest odczytywane, gdy widok nie odpowiada na pytanie. Podczas nagrywania pytania wyniki nie są odczytywane. Nowe pytanie obowiązuje od razu i pozostaje ustawione do zmiany, także po zamknięciu ekranu. Wyczyszczenie pola i wybranie **Ustaw pytanie** usuwa pytanie.

Po włączeniu trybu **Pytanie** SandFly odczytuje pytanie albo **Nie ustawiono pytania**. Bez pytania tryb **Pytanie** nic nie wysyła.

#### Skąd pochodzą opisy z aparatu {#descriptions-live-recognition-ai}

**Sceny**, **Wskaż i czytaj**, **Wykrywanie osób**, **Wykrywanie drzwi** i **Pytanie** korzystają z tego samego źródła opisów co **Opisz obraz**.

- Przy włączonej opcji **Używaj AI na urządzeniu** kadry przetwarza model w telefonie. Dane nie opuszczają telefonu.
- W pozostałych przypadkach bieżąca usługa AI, na przykład SandFly Pro lub Claude, otrzymuje obraz z aparatu co kilka sekund.
- Jeśli wybraną usługą jest Gemini, obrazy trafiają co kilka sekund do Gemini Live API. SandFly odczytuje otrzymany tekst.

Przed wysłaniem pierwszego obrazu do usługi pojawi się okno **Wysyłać obrazy z aparatu do Gemini?**, a przy innych usługach okno **Wysyłać obrazy z aparatu do** z adresem usługi, na przykład api.anthropic.com. Żeby wyrazić zgodę, wybierz **Wysyłaj obrazy**. Jeśli usługa odrzuci klucz API, skończy się limit lub błędy się powtarzają, tryby korzystające z AI zostaną wyłączone. SandFly poinformuje o tym głosem.

### Komunikaty o błędach {#descriptions-errors}

Jeśli nie uda się uzyskać opisu lub odpowiedzi, SandFly odczyta przyczynę.

- Usługa odrzuciła klucz API. Sprawdź klucz na ekranie **Usługi AI**.
- Wykorzystano limit usługi lub klucza API.
- Usługa jest zajęta albo nie odpowiedziała na czas.
- Brakuje połączenia z internetem.
- „Nie jest używana żadna usługa AI. Skonfiguruj lub wybierz jedną w sekcji „Usługi AI”.”

W przypadku innych błędów SandFly odczyta kod i pierwsze zdanie komunikatu usługi po angielsku.
