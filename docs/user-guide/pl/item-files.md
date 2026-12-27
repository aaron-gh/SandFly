# Pliki pojedynczych elementów SandFly

Plik pojedynczych elementów może zawierać makra, profile gestów, mapy klawiszy, gesty i skróty klawiszowe w aplikacjach, profile ustawień, wpisy słowników, własne znaki brajlowskie i własne polecenia głosowe. Możesz go wyeksportować, udostępnić, edytować lub napisać od początku. Możesz też wygenerować go za pomocą czatu AI. Gotowy plik zaimportujesz na dowolnym telefonie z SandFly.

Taki plik zawiera tylko elementy, które w nim zapisano. Wszystkie ustawienia zapiszesz przez **Kopia zapasowa i przywracanie** > **Eksportuj ustawienia**.

## Eksport i import {#export-and-import}

Na każdym z poniższych ekranów znajdziesz **Eksportuj do pliku** i **Importuj z pliku**. Jeśli wybierzesz **Eksportuj do pliku** na ekranie listy, plik obejmie wszystkie pozycje z listy. Jeśli użyjesz tej opcji na ekranie pojedynczej pozycji, plik obejmie tylko tę pozycję.

| Zawartość | Gdzie ją znaleźć w ustawieniach |
| --- | --- |
| Makra | **Makra** |
| Gesty | **Gesty** (eksport zapisuje używany układ gestów jako profil gestów) |
| Profile gestów | **Gesty** > **Profile gestów** |
| Gesty aplikacji | **Gesty** > **Gesty w aplikacjach** |
| Skróty klawiszowe aplikacji | **Skróty klawiszowe** > **Skróty klawiszowe w aplikacjach** |
| Mapa klawiatury | **Skróty klawiszowe**. Eksport zapisuje aktualną mapę. |
| Profile ustawień | **Profile ustawień** |
| Słownik mowy | **Mowa** > **Słownik mowy** |
| Słownik symboli | **Mowa** > **Słownik symboli** |
| Słownik brajlowski | **Brajl** > **Słownik brajlowski** |
| Własne znaki brajlowskie | **Brajl** > **Klawiatura brajlowska** > **Własne znaki brajlowskie** |
| Własne polecenia głosowe | **Polecenia głosowe** |

Przycisk **Importuj z pliku** na każdym z tych ekranów wczytuje wszystkie pozycje z pliku. Nowa pozycja zastępuje pozycję tego samego rodzaju o tej samej nazwie, niezależnie od wielkości liter. Gdy importujesz słownik, liczy się szukany tekst i aplikacja. Dla znaków brajlowskich liczą się tekst i tabela, a dla poleceń głosowych fraza. Pozostałe pozycje pozostają bez zmian.

Po imporcie SandFly wyświetla listę pominiętych pozycji. Mogą to być nieznane polecenia, gesty, klawisze lub ustawienia, wpisy bez nazwy i odrzucone wyrażenia regularne.

**Kopia zapasowa i przywracanie** > **Eksportuj opis formatu plików elementów** zapisuje opis wraz z gestami, poleceniami, klawiszami, klawiaturami i ustawieniami dostępnymi na urządzeniu oraz ich aktualnymi wartościami. Jeśli chcesz przygotować plik za pomocą czatu AI, dołącz ten opis i podaj, jakie pozycje mają powstać.

## Struktura pliku {#the-file}

Plik jest obiektem JSON. Pole `format` przyjmuje `"sandfly-items"`, a `version` wartość `1`. Każdy rodzaj ma własną listę. Listy możesz pominąć lub podać w dowolnej kolejności. Plik przesłany do katalogu SandFly może też mieć tekst `description`, który katalog wyświetla. Import go pomija.

```json
{
  "format": "sandfly-items",
  "version": 1,
  "macros": [],
  "gestureProfiles": [],
  "keymaps": [],
  "apps": [],
  "settingsProfiles": [],
  "speechDictionary": [],
  "symbolDictionary": [],
  "brailleDictionary": [],
  "brailleCharacters": [],
  "voiceCommands": []
}
```

SandFly ignoruje tekst przed pierwszym `{` i po ostatnim `}`. Możesz więc zapisać również odpowiedź czatu z otoczką bloku kodu. Dozwolone są komentarze zaczynające się od `//` lub `#`. Limit to 2 MB na plik i 1000 pozycji na listę.

## Polecenia {#commands}

Gesty, skróty klawiszowe, kroki makr i polecenia głosowe uruchamiają polecenia. Zapisz polecenie za pomocą jego identyfikatora, na przykład `"READ_FROM_TOP"` albo `"NEXT"`. Opis formatu z urządzenia zawiera bieżące nazwy i identyfikatory. `"UNASSIGNED"` wyłącza przypisanie w danej aplikacji lub profilu.

Do otwarcia aplikacji użyj `"OPEN_APP:"` z nazwą pakietu, na przykład `"OPEN_APP:com.google.android.gm"`. Możesz też podać komponent z opisu formatu. Aplikacja musi być zainstalowana przy imporcie.

Makro zapisujesz jako `"MACRO:"` z jego `id` lub nazwą, na przykład `"MACRO:Open mail"`. Profil gestów to `"GESTURE_PROFILE:"` z `id` lub nazwą. Samo `"GESTURE_PROFILE:"` przywraca profil domyślny. Eksport używa identyfikatorów i dołącza makra, od których zależą pozycje.

## Gesty {#gestures}

Zapisz gest za pomocą jego klucza. Na przykład `"pref_shortcut_up"` oznacza gest **Przesuń w górę**. Opis formatu z urządzenia podaje klucz i nazwę każdego gestu.

## Skróty klawiszowe {#keyboard-shortcuts}

Połącz nazwy klawiszy znakiem `+`, na przykład `"SandFly+Shift+Right"` lub `"Ctrl+Alt+H"`. `SandFly` oznacza klawisz z bieżącej mapy. Modyfikatory to `Shift`, `Ctrl`, `Alt`, `Meta`, `Sym` i `Fn`.

Możesz podać literę, cyfrę lub nazwę. Przykłady to `Left`, `Right`, `Up`, `Down`, `Center`, `Enter`, `Space`, `Backspace`, `Delete`, `Escape`, `Tab`, `PageUp`, `PageDown`, `Home`, `End`, `Insert`, `Menu`, `Grave`, `Minus`, `Equals`, `LeftBracket`, `RightBracket`, `Backslash`, `Semicolon`, `Apostrophe`, `Comma`, `Period` i `Slash`. Działa też nazwa Androida bez prefiksu `KEYCODE_`, na przykład `F5` lub `Numpad_5`. Wielkość liter nie ma znaczenia.

Skrót, który działa tylko podczas edycji pola tekstowego, kończy się dopiskiem `while editing`, na przykład `"Ctrl+B while editing"`, a skrót, który działa tylko w trybie przeglądania, dopiskiem `in browse mode`, na przykład `"B in browse mode"`.

Przecinek rozdziela części skrótu sekwencyjnego, na przykład `"SandFly+O, H"`. `"SandFly twice"` oznacza dwa naciśnięcia modyfikatora SandFly.

Mapa telefonu z klawiaturą obsługuje dodatkowe zapisy. Dopisek `alone` oznacza naciśnięcie samych modyfikatorów, na przykład `"SandFly alone"` albo `"SandFly+Shift alone"`. Dopisek `twice` oznacza dwa naciśnięcia z rzędu, na przykład `"Enter twice"` albo `"Alt alone twice"`. Dopisek `held` oznacza przytrzymanie. Możesz go użyć z samymi modyfikatorami, na przykład `"Alt+Shift held"`, lub z innym klawiszem, na przykład `"K held"`. Poza wpisywaniem krótki nacisk klawisza z przypisaniem `held` nadal wykonuje jego zwykły skrót.

## Makra {#macros}

```json
{
  "id": "open-mail",
  "name": "Open mail",
  "condition": [{ "test": "keyboard", "not": true }],
  "steps": [
    { "type": "open_app", "app": "OPEN_APP:com.google.android.gm" },
    { "type": "tap", "label": "Compose", "timeout": 5000 },
    { "type": "wait", "ms": 500 },
    { "type": "command", "command": "READ_FROM_TOP" }
  ]
}
```

`id` jest opcjonalne. Inne pozycje mogą się nim posłużyć. `condition` jest opcjonalne. Bez warunku makro może uruchomić się za każdym razem. Opcjonalne `app` ogranicza je do pakietu, na przykład `"com.whatsapp"`. Bez `app` makro działa we wszystkich aplikacjach. Jeśli pole `app` pominięto, ale `condition` zawiera test `app` bez zaprzeczenia i nie ma w nim `"or"`, SandFly ustawi pakiet zgodnie z tym testem.

`"actions": true` dodaje makro do menu **Czynności** elementów w danej aplikacji albo we wszystkich aplikacjach. Opcjonalne `actionsCondition` ma tę samą strukturę co `condition`. Jeśli je ustawisz, makro pojawi się w menu tylko po spełnieniu warunku, na przykład `[{ "test": "focused", "label": "Send", "not": true }]`. `"silentStop": true` zatrzymuje makro bez komunikatu, gdy nie znaleziono elementu kroku lub upłynął czas `wait_until`.

Opcjonalne `folder` to nazwa folderu, w którym makro jest widoczne na ekranie **Makra**, wśród folderów jego aplikacji lub wszystkich aplikacji, na przykład `"Messages"`. Makro bez `folder` zostaje w folderze makra, które zastępuje. Opcjonalne `onConnect` i `onDisconnect` uruchamiają makro, gdy wyjście audio zostanie podłączone lub odłączone: `{ "kind": "any" }`, `"bluetooth"`, `"wired"` albo `{ "kind": "named", "name": "Pixel Buds" }` dla wyjścia o tej nazwie, bez względu na wielkość liter.

Rodzaje kroków:

| `type` | Pola | Działanie |
| --- | --- | --- |
| `command` | `command` | Wykonuje polecenie. |
| `wait` | `ms` | Czeka do 600 000 ms. |
| `tap` | `label`, `timeout`, `regex`, `field`, `kind` | Dotyka elementu, którego tekst zawiera `label`. |
| `tap_position` | `x`, `y` | Stuka w punkt w pikselach od lewego górnego rogu. |
| `touch_hold` | `label`, `hold`, `slide`, `distance`, `timeout`, `regex`, `field`, `kind` | Przytrzymuje środek przez `hold` ms, opcjonalnie przesuwa o `distance` dp w stronę `slide` i unosi. |
| `focus_item` | `label`, `timeout`, `regex`, `field`, `kind` | Przenosi fokus dostępności na znaleziony element. |
| `speak_item` | `label`, `timeout`, `regex`, `field`, `kind` | Czyta element. |
| `act_item` | `act`, `label`, `times`, `timeout`, `regex`, `field`, `kind` | Przytrzymuje lub przewija `times` razy, od 1 do 1000. `act` to `"long_press"`, `"scroll_forward"` lub `"scroll_backward"`. Jeśli w kroku przewijania nie ma `label`, SandFly przewija największą listę na ekranie. |
| `speak_text` | `text` | Czyta tekst. |
| `open_app` | `app` | Otwiera aplikację. Podaj polecenie otwarcia. |
| `type_text` | `text`, `replace` | Wpisuje tekst w polu, na którym jest fokus. `replace` zastępuje zawartość tego pola. |
| `do` | `do`, `text`, `name`, `number` | Wykonuje działanie podane w `do`. Zobacz [Kroki typu „do”](#do-steps). |
| `if` | `condition` | Wykonuje kroki po spełnieniu warunku, do `else_if`, `else` lub `end_if`. |
| `else_if` | `condition` | Sprawdza kolejną możliwość. |
| `else` | | Obejmuje pozostałe przypadki. |
| `end_if` | | Kończy warunek. |
| `repeat` | `count` | Powtarza kroki do `end_repeat`, maksymalnie 1000 razy. |
| `repeat_while` | `condition` | Powtarza do `end_repeat`, póki jest spełniony warunek. |
| `end_repeat` | | Kończy blok powtórzeń. |
| `exit_loop` | | Wychodzi z powtórzenia. |
| `stop` | | Zatrzymuje makro. |
| `wait_until` | `condition`, `timeout` | Czeka na spełnienie warunku. Po upływie `timeout` ms zatrzymuje makro. `timeout` wynosi od 500 do 600 000, domyślnie 10 000. |

Pole `timeout` w krokach `tap`, `touch_hold`, `focus_item`, `speak_item` i `act_item` określa czas oczekiwania na element, od 500 do 60 000 ms. Domyślnie wynosi 3000 ms. `label` może pasować w dowolnym miejscu w tekście, opisie, podpowiedzi, stanie lub dymku elementu. Wielkość liter nie ma znaczenia. `"regex": true` traktuje `label` jako wyrażenie regularne. `field` ogranicza szukanie do `"text"`, `"description"`, `"hint"`, `"state"`, `"tooltip"` albo `"id"`, czyli identyfikatora zasobu. `kind` ogranicza szukanie do jednego typu, tak jak w teście `item`. Bez niego pasuje każdy typ.

`x` i `y` przyjmują wartości od 0 do 10 000. Punkt poza ekranem kończy krok błędem. `hold` przyjmuje od 100 do 600 000 ms, domyślnie 1000. `slide` to `"up"`, `"down"`, `"left"` lub `"right"`. Bez kierunku palec zostaje uniesiony w tym samym miejscu. `distance` określa od 1 do 1000 dp, domyślnie 100. Koniec przesunięcia zostaje na ekranie. Polecenie **Odczytaj współrzędne** odczytuje i kopiuje położenie środka elementu, na którym jest fokus. Makro mieści do 200 kroków.

Warunek to lista do 20 testów połączonych przez „i”. `"or": true` przy teście rozpoczyna grupę połączoną z poprzednią przez „lub”. `"not": true` odwraca wynik.

| `test` | Pola | Kiedy pasuje |
| --- | --- | --- |
| `item` | `label`, `kind`, `regex`, `field` | Element na ekranie zawiera `label`. |
| `focused` | `label`, `kind`, `regex`, `field` | Element, na którym jest fokus, lub element w nim zawiera `label`. Puste `label` z `kind` pasuje do każdego elementu tego typu. |
| `focus_inside` | `label`, `regex`, `field` | Element, na którym jest fokus, jest elementem, którego własny tekst zawiera `label`, lub znajduje się w takim elemencie, na przykład w odtwarzaczu wideo znalezionym po identyfikatorze zasobu. |
| `value` | `name`, `label`, `regex` | Wartość `name` zawiera `label`, bez względu na wielkość liter. Puste `label` pasuje do każdej niepustej wartości. |
| `app` | `package` | Aktywne okno ma podany pakiet. |
| `keyboard` | | Klawiatura ekranowa jest widoczna. |
| `locked` | | Ekran blokady jest widoczny. |

Opcjonalne `kind` może mieć wartość `clickable`, `long_clickable`, `editable`, `scrollable`, `adjustable`, `checkable`, `checked`, `selected`, `heading` lub `enabled`. `clickable`, `long_clickable` i `checked` sprawdzają również kilka poziomów w pobliżu elementu z tekstem. `checked` uwzględnia także zaznaczony przełącznik lub pole w tym samym wierszu.

### Kroki typu „do” {#do-steps}

Krok `do` wykonuje działanie podane w polu `do`. Pola `text`, `name` i `number` zawierają potrzebne dane:

| `do` | Pola | Działanie |
| --- | --- | --- |
| `play_sound` | `text` | Odtwarza dźwięk SandFly: `focus`, `actionable`, `click`, `longClick`, `scroll`, `listEnter`, `listExit`, `end`, `enter`, `typo` lub `beep`. |
| `vibrate` | `number` | Wibruje przez `number` ms, od 1 do 5000. |
| `play_tone` | `number` | Odtwarza ton o częstotliwości `number` Hz, od 20 do 20 000. |
| `copy_text` | `text` | Kopiuje tekst do schowka. |
| `open_link` | `text` | Otwiera adres: `http`, `https`, `mailto`, `tel`, `sms`, `smsto`, `geo` lub `market`. |
| `open_settings` | `text` | Otwiera stronę ustawień Androida, na przykład `wifi`, `bluetooth`, `accessibility` lub `battery`. |
| `share_text` | `text` | Udostępnia tekst. |
| `set_volume` | `name`, `number` | Ustawia głośność `name`, domyślnie `media`, na `number` procent: `media`, `ring`, `notification`, `alarm`, `call`, `system` lub `accessibility`. |
| `set_ringer` | `text` | Ustawia tryb dzwonka: `normal`, `vibrate` lub `silent`. |
| `press_keys` | `text` | Naciska klawisze rozdzielone spacjami lub przecinkami, na przykład `"tab enter"`, przez Shizuku. |
| `show_message` | `text` | Wyświetla tekst w oknie dialogowym i czeka na jego zamknięcie. |
| `set_value` | `name`, `text` | Zachowuje tekst jako wartość `name`. |
| `fetch` | `name`, `text` | Pobiera adres i zachowuje stronę jako wartość `name`. |
| `translate` | `name`, `text` | Tłumaczy tekst i zachowuje tłumaczenie jako wartość `name`. |
| `ask_ai` | `name`, `text` | Wysyła tekst do używanej usługi AI i zachowuje odpowiedź jako wartość `name`. |
| `device_control` | `name`, `text` | Zmienia ustawienie urządzenia, na przykład `wifi`, `flashlight` lub `brightness`. Przełącznik przyjmuje `on`, `off` lub `toggle`, suwak liczbę, procent albo `+1` lub `-1`, a wybór opcję lub `next`. |
| `media` | `text` | Naciska klawisz multimediów: `playPause`, `play`, `pause`, `next`, `previous`, `stop`, `rewind` lub `fastForward`. |
| `set_timer` | `number`, `text` | Ustawia minutnik na `number` sekund z etykietą `text`. |
| `set_alarm` | `number`, `text` | Ustawia alarm na `number` minut po północy z etykietą `text`. |
| `call` | `text` | Dzwoni pod numer. |
| `send_message` | `name`, `text` | Otwiera do wysłania wiadomość SMS o treści `text` do numeru `name`. |
| `open_camera` | `text` | Otwiera aparat, z `video` do nagrywania wideo. |

Nazwa wartości ma od 1 do 64 liter, cyfr, kropek, myślników lub podkreśleń. W tekście kroków `do`, `speak_text` i `type_text` `{name}` jest zastępowane wartością `name`. Wartości dostępne w każdym uruchomieniu: `{item}` (element, na którym jest fokus), `{clipboard}`, `{time}`, `{date}`, `{battery}`, `{audio}` (podłączone wyjścia audio) oraz `{device.wifi}` i podobne (stan ustawienia urządzenia). Uruchomienie przez `onConnect` lub `onDisconnect` ma też `{audio.device}`, `{audio.type}` i `{audio.connected}`. SandFly zachowuje do 200 wartości, po 10 000 znaków każda.

## Profile gestów {#gesture-profiles}

```json
{
  "name": "Reading",
  "swipesBeforeLift": false,
  "gestures": {
    "pref_shortcut_up": "READ_FROM_TOP",
    "pref_shortcut_down": "READ_FROM_CURRENT",
    "pref_shortcut_right_and_down": "MACRO:Open mail"
  }
}
```

Gesty pominięte w `gestures` zachowują wcześniejsze działanie. Opcjonalne `swipesBeforeLift` ustawia w tym profilu opcję **Rozpoznawaj przesunięcia przed uniesieniem palca**. Opcjonalne są też `swipeHoldOnLift` i `heldTouchExplores`, czyli **Wykonuj przesunięcie i przytrzymanie po uniesieniu palca** i **Czytanie dotykiem po gestach wykonywanych przed uniesieniem palca** w tym profilu. Gest ustawiony na `"DEFAULT"` lub `""` jest pomijany. Nazwa profilu **Domyślny** jest zajęta.

**Eksportuj do pliku** na ekranie **Gesty** zapisuje używany układ gestów jako jeden profil gestów z nazwą układu i wszystkimi gestami. **Importuj z pliku** na ekranie **Gesty** przypisuje gesty pierwszego profilu gestów z pliku do używanego układu gestów, zamiast dodawać profil. Pominięte gesty zachowują swoje polecenia, a `swipesBeforeLift` i pozostałe profile nie są odczytywane.

## Mapy klawiatury {#keymaps}

```json
{
  "name": "My keymap",
  "sandFlyKey": "Insert",
  "sequences": false,
  "arrowsNavigate": false,
  "plainKeys": false,
  "shortcuts": {
    "NEXT": "SandFly+Right",
    "PREVIOUS": "SandFly+Left",
    "READ_FROM_TOP": "SandFly+A"
  }
}
```

Po imporcie mapa trafia do własnych map. Otwórz **Skróty klawiszowe** > **Wybierz mapę klawiszy** i wybierz ją z listy. Działania pominięte w `shortcuts` nie mają skrótu. Aby zmienić kilka skrótów, zacznij od eksportu działającej mapy. Każde polecenie ma jeden skrót i każdy skrót prowadzi do jednego polecenia.

`sandFlyKey` przyjmuje `Meta`, `Alt`, `Ctrl+Alt`, `Ctrl+Meta`, `Insert`, `Numpad Insert`, `Sym`, `Right Alt`, `Ctrl`, `Right Shift` lub `Fn`. Domyślnie jest to `Meta`. `sequences` pozwala na skróty złożone. `arrowsNavigate` pozwala używać skrótów bez modyfikatora SandFly również poza trybem przeglądania, jak w NVDA. `plainKeys` pozwala wywoływać skrót dla zwykłego klawisza w połączeniu z modyfikatorem SandFly także podczas pisania, jak w mapie telefonu z klawiaturą. Jest opcjonalne i domyślnie ma wartość `false`. Te trzy pola to ustawienia domyślne mapy. Eksport zapisuje używane wartości.

Opcjonalne `behavior` zawiera ustawienia z **Działanie mapy klawiszy**, które mapa ma własne. Pominięte ustawienia przyjmują wartości z **Ustawienia domyślne wszystkich map klawiszy**. Pola:

- `text_fields`: **Rozpoczynaj edycję pól tekstowych**, `on_reaching`, `on_tab_or_activation` lub `on_activation`.
- `keys`: **Klawisze bez modyfikatora SandFly**, `browse_mode`, `outside_editing`, `desktop` lub `keyboard_phone`.
- `sequences`: **Skróty z dwóch kolejnych klawiszy**, `on` lub `off`.
- `presses`: **Dwukrotne naciśnięcie i przytrzymanie klawiszy**, `on` lub `off`.

```json
"behavior": { "text_fields": "on_activation", "keys": "desktop" }
```

## Gesty i skróty w aplikacjach {#gestures-and-keyboard-shortcuts-in-apps}

```json
{
  "package": "org.telegram.messenger",
  "name": "Telegram",
  "gestures": { "pref_shortcut_up": "MACRO:Open mail" },
  "keys": { "Ctrl+Enter": "UNASSIGNED", "SandFly+M": "READ_FROM_TOP" }
}
```

Każda pozycja odpowiada jednej aplikacji wskazanej nazwą pakietu. Import zastępuje jej dotychczasowe przypisania. Skrót w `keys` bez składnika `SandFly` działa bez tego klawisza. Opcjonalne `swipeHoldOnLift` i `heldTouchExplores` działają jak w profilach gestów, dla tej aplikacji.

## Profile ustawień {#settings-profiles}

```json
{
  "name": "Reading",
  "apps": ["com.amazon.kindle"],
  "web": false,
  "reading": true,
  "editing": false,
  "selection": false,
  "keyboards": ["com.example.keyboard/.KeyboardService"],
  "settings": {
    "pref_vibration": false,
    "pref_soundback": true
  }
}
```

`apps`, `web`, `reading`, `editing`, `selection` i `keyboards` określają automatyczny wybór profilu w tych aplikacjach, w treści WWW, podczas czytania ciągłego, podczas edycji tekstu, w trybie zaznaczania oraz przy wyświetlonej jednej z tych klawiatur. `keyboards` zawiera identyfikatory klawiatur z listy danego urządzenia.

W `settings` podaj klucze i wartości, które mają obowiązywać przy włączonym profilu. Użyj formatu z opisu urządzenia: wartości logicznej, liczby, napisu lub listy napisów. Ustawienie zapisane jako tekst wymaga cudzysłowów, na przykład `"1.5"`. `null` przywraca dla profilu wartość domyślną. Przy ustawieniach klawiatury i monitora brajlowskiego nazwę pliku podaj przed kluczem, tak jak w opisie formatu, na przykład `"braille_keyboard/key"`.

Profil pomija klucze API, licencję Pro i stan urządzenia, na przykład informację o wyświetlonych samouczkach.

## Słowniki {#dictionaries}

`speechDictionary`, `symbolDictionary` i `brailleDictionary` to listy wpisów.

```json
{ "find": "btw", "replace": "by the way", "regex": false, "wholeWord": true, "app": "", "appName": "" }
```

`find` ma od 1 do 1000 znaków. `replace` jest wymagane, ma najwyżej 10 000 znaków i może być puste, co usuwa dopasowany tekst. `regex` i `wholeWord` są opcjonalne, domyślnie `false` i `true`. Słownik symboli ich nie obsługuje. `app` ogranicza wpis do pakietu. Pusta wartość obejmuje wszystkie aplikacje. W słowniku mowy `engine` to nazwa pakietu syntezatora mowy, dla wpisu używanego tylko z tym syntezatorem. Brak lub pusta wartość obejmuje wszystkie syntezatory. SandFly odrzuca powtarzane grupy zawierające inne powtórzenia lub alternatywy, na przykład `(a+)+`. Po imporcie limit to 500 wpisów dla symboli i 5000 dla mowy lub brajla.

## Własne znaki brajlowskie {#custom-braille-characters}

W `brailleCharacters` można przypisać tekst do własnej kombinacji komórek w jednej tabeli.

```json
{ "text": ")", "cells": "56-2356", "table": "POLISH" }
```

`text` ma od 1 do 50 znaków. `cells` to punkty od 1 do 8 w każdej komórce. Oddziel komórki myślnikiem, spacją lub ukośnikiem. Maksimum to 20 komórek. `table` identyfikuje tablicę, na przykład `"POLISH"`, `"POLISH_COMP8"`, `"UEB"` lub `"GERMAN"`. Identyfikatory używanych tabel znajdziesz w pliku wyeksportowanym z ekranu **Własne znaki brajlowskie**. SandFly zachowuje do 500 znaków niestandardowych.

## Własne polecenia głosowe {#custom-voice-commands}

```json
{ "phrase": "open mail", "command": "MACRO:Open mail" }
```

`phrase` ma najwyżej 200 znaków. SandFly zachowuje do 500 własnych poleceń głosowych.
