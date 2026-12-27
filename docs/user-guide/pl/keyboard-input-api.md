# Przejmowanie klawiszy od SandFly

Aplikacja może przejmować klawisze od SandFly: wszystkie albo tylko niektóre, gdy jest na pierwszym planie albo także wtedy, gdy na pierwszym planie jest inna aplikacja. SandFly zostawia przejęte klawisze Androidowi i nic z nimi nie robi, więc żadne polecenie SandFly się nie uruchamia i mowa nie milknie. Zasady można ustawić w manifeście dla danej aktywności i stanu, a także zmienić podczas działania.

## Dokąd trafiają klawisze {#where-the-keys-go}

Android przekazuje każdy klawisz wszystkim usługom ułatwień dostępu, które filtrują klawisze, a jeśli żadna go nie obsłuży, oknu z fokusem wprowadzania. Przejęcie klawisza od SandFly oznacza, że SandFly go nie obsługuje. Wtedy:

- Gdy aplikacja jest na pierwszym planie, klawisz trafia do jej okna z fokusem, chyba że obsłuży go inna usługa ułatwień dostępu.
- Gdy aplikacja nie jest na pierwszym planie, klawisz trafia do aplikacji na pierwszym planie, chyba że obsłuży go usługa ułatwień dostępu. Aby odbierać klawisze w tle, aplikacja potrzebuje własnej usługi ułatwień dostępu, która prosi o filtrowanie klawiszy (`flagRequestFilterKeyEvents` i `canRequestFilterKeyEvents`) i obsługuje je w `onKeyEvent`.

## Ustawienia użytkownika {#what-the-user-controls}

- Każda aplikacja, która deklaruje przejmowanie klawiszy albo ma poniższe uprawnienie, może przejmować klawisze, dopóki użytkownik jej nie odznaczy w **Skróty klawiszowe** > **Przekazywanie naciśnięć klawiszy do aplikacji**. Deklaracje i żądania aplikacji nie obowiązują wtedy.
- Skrót polecenia **Włącz lub wyłącz obsługę klawiatury przez SandFly** zostaje przy SandFly. Naciśnięty, gdy aplikacja przejmuje wszystkie klawisze, sprawia, że aplikacja nie przejmuje żadnego klawisza, dopóki nie wyśle nowego żądania, nie ustawi ponownie stanu albo znów nie znajdzie się na pierwszym planie. Naciśnięty ponownie, oddaje jej klawisze.
- Gdy urządzenie jest zablokowane, klawisze przejmuje tylko aplikacja na pierwszym planie.
- Gdy aplikacja zaczyna przejmować wszystkie klawisze, SandFly mówi „Przekazywanie naciśnięć klawiszy do aplikacji” i nazwę aplikacji, a gdy przestaje, mówi „Obsługa klawiatury przez SandFly włączona”. Przejęcie tylko niektórych klawiszy nie jest odczytywane.
- Klawisze głośności i klawisz zasilania zostają przy SandFly, chyba że aplikacja je wymieni. Odblokowanie dotyku przez przytrzymanie obu klawiszy głośności działa zawsze.

## Wybór klawiszy {#which-keys-apply}

Dla każdej aplikacji obowiązuje pierwsza pasująca możliwość:

1. Ostatnie żądanie aplikacji, aż do `reset`.
2. Reguły manifestu odpowiadające bieżącej aktywności i stanowi.
3. Brak klawiszy.

Klawisze wszystkich aplikacji się sumują: klawisz trafia do Androida, gdy przejmuje go którakolwiek aplikacja.

## Deklaracja w manifeście {#declaring-keys-in-the-manifest}

Wewnątrz `<application>` dodaj `<meta-data>` z zasobem XML:

```xml
<meta-data
    android:name="io.github.aaron_gh.sandfly.keyboard_input"
    android:resource="@xml/keyboard_input" />
```

W pliku `res/xml/keyboard_input.xml` każdy element `<keys>` wewnątrz `<keyboard-input>` jest regułą:

```xml
<keyboard-input>
    <!-- Wszystkie klawisze, gdy na pierwszym planie jest RemoteActivity. -->
    <keys activity=".RemoteActivity" />

    <!-- Wszystkie klawisze, także gdy na pierwszym planie jest inna aplikacja, w stanie "connected". -->
    <keys state="connected" background="true" />

    <!-- Strzałki i spacja, gdy na pierwszym planie jest GameActivity. -->
    <keys activity=".GameActivity" codes="DPAD_UP DPAD_DOWN DPAD_LEFT DPAD_RIGHT SPACE" />

    <!-- F5 i klawisze głośności, niezależnie od tego, co jest na pierwszym planie. -->
    <keys codes="F5 VOLUME_UP VOLUME_DOWN" background="true" />
</keyboard-input>
```

| Atrybut | Znaczenie |
| --- | --- |
| `codes` | Klawisze rozdzielone spacjami lub przecinkami: nazwy w zapisie `KeyEvent`, z `KEYCODE_` lub bez, np. `F1` albo `KEYCODE_F1`, albo liczby. Bez `codes` wszystkie klawisze oprócz klawiszy głośności i klawisza zasilania. Nazwa lub liczba, która nie jest kodem klawisza, pomija regułę. |
| `activity` | Aktywność na pierwszym planie w zapisie z manifestu: `.RemoteActivity`, `RemoteActivity` lub `com.example.remote.RemoteActivity`. `*` pasuje do każdej aktywności. |
| `state` | Stan ostatnio ustawiony przez aplikację metodą `setState`. Reguła ze stanem nie pasuje, dopóki aplikacja go nie ustawi. |
| `background` | `true`: reguła obowiązuje także wtedy, gdy aplikacja nie jest na pierwszym planie. Reguła z `activity` obowiązuje tylko na pierwszym planie. Każda wartość inna niż `true` lub `false` pomija regułę. |

Reguła bez `activity` lub `state` obowiązuje w każdej aktywności lub każdym stanie. Pasujące reguły się sumują. SandFly czyta do 64 reguł, w każdej do 256 klawiszy, i pomija nieznane elementy.

Pusty element `<keyboard-input />` nie przejmuje klawiszy, dopóki aplikacja o nie nie poprosi.

SandFly rozpoznaje aktywność na pierwszym planie w chwili jej otwarcia. Jeśli SandFly uruchomi się, gdy aktywność aplikacji jest już otwarta, reguły z nazwą aktywności zaczną obowiązywać od następnej otwartej aktywności. Po aktualizacji aplikacji SandFly ponownie czyta deklarację.

## Żądania w trakcie działania {#asking-while-your-app-runs}

Zadeklaruj uprawnienie w manifeście:

```xml
<uses-permission android:name="io.github.aaron_gh.sandfly.permission.KEYBOARD_INPUT" />
```

SandFly sprawdza, czy manifest deklaruje uprawnienie, a nie to, czy Android je przyznał: Android przyznaje je tylko wtedy, gdy SandFly zainstalowano przed instalacją lub ostatnią aktualizacją Twojej aplikacji.

Na Androidzie 11 i nowszym dodaj też widoczność SandFly:

```xml
<queries>
    <package android:name="io.github.aaron_gh.sandfly" />
</queries>
```

Skopiuj `screenreader/src/main/aidl/io/github/aaron_gh/sandfly/keyboardinput/IKeyboardInput.aidl` do aplikacji, zachowując pakiet `io.github.aaron_gh.sandfly.keyboardinput`, i połącz się z usługą:

```kotlin
val intent =
  Intent("io.github.aaron_gh.sandfly.action.KEYBOARD_INPUT").setPackage("io.github.aaron_gh.sandfly")
context.bindService(intent, connection, Context.BIND_AUTO_CREATE)
```

Każde wywołanie przekazuje binder klienta: dowolny `Binder`, który aplikacja tworzy raz i przechowuje przez cały czas działania procesu. Gdy proces się zakończy, SandFly usuwa żądanie i stan aplikacji.

```kotlin
val client = Binder()
val keyboardInput = IKeyboardInput.Stub.asInterface(service)

// Wszystkie klawisze, także gdy na pierwszym planie jest inna aplikacja.
keyboardInput.requestAllKeys(client, true)

// F1–F4, gdy aplikacja jest na pierwszym planie.
keyboardInput.requestKeys(
  client,
  intArrayOf(KeyEvent.KEYCODE_F1, KeyEvent.KEYCODE_F2, KeyEvent.KEYCODE_F3, KeyEvent.KEYCODE_F4),
  false,
)

// Żadnych klawiszy, niezależnie od manifestu, do następnego żądania.
keyboardInput.stop(client)

// Powrót do deklaracji z manifestu.
keyboardInput.reset(client)

// Stan, do którego pasują reguły manifestu.
keyboardInput.setState(client, "connected")
keyboardInput.setState(client, null)
```

| Metoda | Działanie |
| --- | --- |
| `requestAllKeys(client, background)` | Wszystkie klawisze oprócz klawiszy głośności i klawisza zasilania. Gdy `background` ma wartość true, także wtedy, gdy aplikacja nie jest na pierwszym planie. |
| `requestKeys(client, keyCodes, background)` | Klawisze o kodach z `keyCodes`, do 256, także klawisze głośności i klawisz zasilania, jeśli są wymienione. Liczby, które nie są kodami klawiszy, są ignorowane. Gdy `background` ma wartość true, także wtedy, gdy aplikacja nie jest na pierwszym planie. |
| `stop(client)` | Aplikacja nie przejmuje klawiszy, nawet jeśli deklaruje je manifest, do następnego żądania lub wywołania `reset`. |
| `reset(client)` | Usuwa żądanie, więc znów obowiązuje deklaracja z manifestu. |
| `setState(client, state)` | Ustawia stan, do którego pasują reguły deklaracji. `null` lub pusty ciąg go czyści. Stany dłuższe niż 256 znaków są ignorowane. |

Każde żądanie zastępuje poprzednie. Wywołania są jednokierunkowe i wracają od razu. Żądanie bez `background` obowiązuje tylko wtedy, gdy aplikacja jest na pierwszym planie. Wysłane w tle zacznie obowiązywać, gdy aplikacja przejdzie na pierwszy plan.

Klawisz trafia tam, gdzie trafiło jego naciśnięcie: gdy aplikacja zaczyna lub przestaje przejmować klawisz, który jest przytrzymany, jego powtórzenia i zwolnienie trafiają tam, gdzie naciśnięcie.

Jeśli SandFly uruchomi się ponownie, połączenie zgłosi `onServiceDisconnected`, a po powrocie SandFly `onServiceConnected`. W `onServiceConnected` wyślij ponownie żądanie i stan.

SandFly 0.8.0 i starsze nie mają usługi przejmowania klawiszy: `bindService` zwraca false.
