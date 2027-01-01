## Aktualizacje, Shizuku i root {#updates}

SandFly aktualizuje się z kompilacji SandFly w serwisie sandfly.dev albo z wydań SandFly w serwisie GitHub, gdy sandfly.dev jest niedostępny. Opcje aktualizacji znajdziesz na ekranie **Aktualizacje i instalacja**.

Niektóre funkcje wymagają uprawnień, które Android przyznaje tylko przez adb, czyli Android Debug Bridge. SandFly może je uzyskać za pomocą Shizuku lub przez dostęp root na urządzeniu z rootem. Opcja dotycząca dostępu root jest na ekranie **Shizuku i root**.

### Wydania stabilne i wersje deweloperskie {#updates-channels}

SandFly jest dostępny w dwóch rodzajach kompilacji.

- Wydania stabilne mają numer wersji, np. SandFly 0.6.0. Są dostępne na [stronie wydań SandFly](https://github.com/aaron-gh/SandFly/releases).
- Wersje deweloperskie powstają po każdej zmianie w SandFly. Zmiany trafiają do nich wcześniej, a kompilacje przechodzą mniej testów.

Numer kompilacji rośnie po każdej zmianie. Wybierz **Aktualizacje i instalacja** > **Sprawdź aktualizacje**, aby sprawdzić numer zainstalowanej wersji i kompilacji, np. „Wersja 0.6.1, kompilacja 1234”.

Domyślnie SandFly proponuje tylko wydania stabilne. Aby pobierać również kompilacje deweloperskie, włącz **Aktualizacje i instalacja** > **Wersje deweloperskie**. Od tej pory SandFly proponuje najnowszą dostępną kompilację, stabilną lub deweloperską, i sprawdza aktualizacje mniej więcej co godzinę zamiast raz na dobę.

### Sprawdź dostępność aktualizacji {#updates-check}

1. Otwórz **Aktualizacje i instalacja**.
2. Wybierz **Sprawdź aktualizacje**.

Najpierw pojawi się komunikat „Sprawdzanie aktualizacji”, a potem jeden z poniższych wyników.

- „SandFly jest aktualny”.
- Okno z numerem dostępnej kompilacji i opisem zmian. W przypadku wydania stabilnego są to informacje o wydaniu, a w przypadku wersji deweloperskiej zmiany od zainstalowanej kompilacji. Wybierz **Zainstaluj**, aby ją zainstalować, lub **Anuluj**.
- „Nie udało się sprawdzić aktualizacji”. Ten komunikat pojawia się, gdy nie można połączyć się ani z sandfly.dev, ani z GitHubem. Spróbuj ponownie później.

Jeśli właśnie trwa publikowanie nowej kompilacji deweloperskiej, SandFly czeka i ponawia sprawdzanie przez maksymalnie minutę.

### Automatyczne sprawdzanie aktualizacji {#updates-automatic}

Opcja **Aktualizacje i instalacja** > **Automatycznie sprawdzaj aktualizacje** jest domyślnie włączona. SandFly sprawdza dostępność nowej kompilacji 30 sekund od uruchomienia, a potem raz na dobę. Po włączeniu opcji **Wersje deweloperskie** sprawdza co godzinę. O nowej kompilacji informuje powiadomienie **Dostępna aktualizacja SandFly** z opisem zmian. Każda kompilacja jest ogłaszana raz.

Aby powiadomienie się pojawiło, SandFly musi mieć uprawnienie do wyświetlania powiadomień. Jeśli powiadomienia dla SandFly są wyłączone, informacja o kompilacji pojawi się po ich włączeniu.

Jeśli wolisz samodzielnie sprawdzać aktualizacje, wyłącz **Automatycznie sprawdzaj aktualizacje** i używaj opcji **Sprawdź aktualizacje**.

### Automatycznie instaluj aktualizacje {#updates-auto-install}

**Aktualizacje i instalacja** > **Automatycznie instaluj aktualizacje** pobiera i instaluje nowe kompilacje bez powiadomienia **Dostępna aktualizacja SandFly**. Opcja jest domyślnie wyłączona. Gdy SandFly jest włączony, sprawdza dostępność nowej kompilacji najwyżej raz na godzinę, gdy urządzenie się ładuje i jest bezczynne, ekran jest wyłączony, a połączenie nie jest taryfowe, na przykład Wi-Fi. Instaluje kompilację, dopóki ekran pozostaje wyłączony. Ustawienie **Wersje deweloperskie** działa tak jak przy innych sprawdzeniach.

Kompilacja instaluje się w ten sposób tylko wtedy, gdy Android instaluje ją bez okna instalacji: na Androidzie 12 i nowszym po tym, jak SandFly zainstalował jedną ze swoich aktualizacji, albo gdy działa Shizuku. W przeciwnym razie SandFly pokazuje powiadomienie **Dostępna aktualizacja SandFly**, tak jak po automatycznym sprawdzeniu.

### Zainstaluj aktualizację {#updates-install}

1. Stuknij powiadomienie **Dostępna aktualizacja SandFly** albo wybierz **Zainstaluj** w oknie otwartym przez **Sprawdź aktualizacje**.
2. Przy pierwszej aktualizacji Android otworzy ustawienie zezwalające SandFly na instalowanie aplikacji. Usłyszysz „Zezwól SandFly na instalowanie aplikacji, a następnie ponów aktualizację”. Włącz zezwolenie, wróć i powtórz pierwszy krok.
3. SandFly pokaże „Pobieranie aktualizacji” oraz powiadomienie o postępie. Zobaczysz procent ukończenia, a po kilku sekundach także przybliżony pozostały czas, np. „40%, pozostała 1 minuta i 20 sekund”.
4. Po pobraniu otworzy się systemowe okno instalacji. Wybierz **Zaktualizuj** lub **Zainstaluj**. Na Androidzie 12 i nowszym, gdy SandFly zainstaluje już jedną ze swoich aktualizacji, kolejne aktualizacje instalują się bez tego okna.

Gdy Shizuku działa i ma dostęp do niego SandFly, SandFly instaluje aktualizację przez Shizuku, bez kroków 2 i 4. Działa to także tam, gdzie Android odmawia instalowania lub aktualizowania aplikacji od niezweryfikowanych deweloperów. Jeśli instalacja przez Shizuku się nie powiedzie, SandFly instaluje aktualizację w sposób opisany powyżej.

SandFly uruchomi się ponownie w nowej wersji, z dotychczasowymi ustawieniami. Jeśli okno instalacji się nie otworzy, np. gdy ekran zgaśnie podczas pobierania, stuknij powiadomienie **Pobrano aktualizację SandFly**. Powiadomienie znika po dziesięciu minutach.

SandFly pobiera z dl.sandfly.dev plik APK dla procesora urządzenia i sprawdza go z sumą kontrolną SHA-256 podaną przez sandfly.dev. Plik, który się nie zgadza, jest usuwany. Gdy sandfly.dev nie ma pliku APK dla urządzenia, SandFly pobiera z GitHuba plik APK działający na każdym urządzeniu. SandFly instaluje tylko własne kompilacje podpisane kluczem SandFly. Jeśli pobrano inny plik, pojawi się komunikat „Pobrany plik nie jest kompilacją tej aplikacji, więc nie został zainstalowany”. Po utracie połączenia SandFly do pięciu razy próbuje wznowić pobieranie od miejsca, w którym zostało przerwane. Jeśli mimo ponowień pobieranie się nie powiedzie, usłyszysz „Nie udało się pobrać aktualizacji”. Ponowne uruchomienie instalacji tej samej kompilacji przed ponownym uruchomieniem SandFly wznawia pobieranie.

Samodzielnie zbudowana wersja SandFly ma inny podpis. Jeśli chcesz zamienić ją na wydanie SandFly lub odwrotnie, najpierw odinstaluj dotychczasową wersję, a potem zainstaluj wybraną.

O aktualizacjach na zegarku przeczytasz w [](#devices-watch-updates).

### Pokaż SandFly jako aplikację z Google Play {#updates-play-installer}

Niektóre aplikacje, np. bankowe, wyłączają usługi ułatwień dostępu, jeżeli Android wskazuje dla nich źródło instalacji inne niż Google Play. Opcja **Aktualizacje i instalacja** > **Zgłaszaj Google Play jako źródło instalacji** powoduje, że Android zapisuje Google Play jako instalator SandFly. Dzięki temu te aplikacje mogą pozostawić SandFly włączony. Opcja jest domyślnie wyłączona i wymaga Shizuku lub dostępu root. Jest włączona, gdy Android zapisuje Google Play jako instalator, na przykład po instalacji z [sandfly.dev/install](https://sandfly.dev/install) z zaznaczoną opcją **Zgłaszaj Google Play jako źródło instalacji**.

Po włączeniu tej opcji SandFly ponownie instaluje swój pakiet APK przez Shizuku, wskazując Google Play jako instalator. W trakcie instalacji SandFly uruchamia się ponownie, więc mowa na chwilę się zatrzymuje. Aplikacja i ustawienia zostają takie same. Zmienia się informacja o instalatorze udostępniana innym aplikacjom. Aplikacja może ustalić w inny sposób, skąd faktycznie zainstalowano SandFly.

Przy włączonej opcji aktualizacje działają następująco.

- SandFly instaluje aktualizacje przez Shizuku, aby Google Play pozostał zapisany jako instalator. Jeśli się to nie uda, aktualizacja odbywa się przez systemowe okno instalacji.
- Jeśli Android zapisze inny instalator, np. po aktualizacji bez uruchomionego Shizuku, SandFly ponownie zapisze Google Play po uzyskaniu dostępu do Shizuku. Do tego czasu przy opcji zobaczysz „Włączone, ale Google Play nie jest jeszcze zarejestrowany jako instalator. SandFly ustawia to, gdy Shizuku jest dostępne.”.
- Na niektórych telefonach Android zapisuje inny instalator nawet po ponownej instalacji SandFly przez Shizuku. Przy opcji pojawia się wtedy „Włączone, ale Android nie zapisał Google Play jako źródła instalacji, gdy SandFly zainstalował się ponownie przez Shizuku.”. SandFly próbuje ponownie przy następnej kompilacji.

Po wyłączeniu opcji SandFly przywraca nazwę poprzedniego instalatora.

Bez Shizuku opcja nie może zmienić instalatora. Użyj czynności **Skopiuj polecenie**. Skopiuje polecenie adb wykonujące tę samą operację. Uruchom je na komputerze z folderu, w którym znajduje się plik `sandfly.apk`.

```
adb install -r -i com.android.vending sandfly.apk
```

Aby przywrócić zwykły zapis instalacji, uruchom `adb install -r sandfly.apk`.

### Shizuku {#updates-shizuku}

[Shizuku](https://shizuku.rikka.app) uruchamia polecenia innych aplikacji z uprawnieniami adb. Gdy Shizuku działa i ma dostęp do niego SandFly, SandFly może otrzymać uprawnienia przyznawane tylko przez adb i wykonać polecenia dostępne w adb. Potrzebujesz Shizuku w wersji 11 lub nowszej. Shizuku 13.6.0 nie może uruchomić usługi SandFly na niektórych telefonach z procesorami MediaTek i telefonach Transsion. SandFly odczytuje wtedy „Shizuku nie może uruchomić usługi SandFly”; Shizuku 13.5.4 działa na tych telefonach.

#### Skonfiguruj Shizuku {#updates-shizuku-setup}

1. Zainstaluj Shizuku i uruchom je zgodnie z instrukcjami w tej aplikacji. Na Androidzie 11 i nowszym możesz je uruchomić przez debugowanie bezprzewodowe, bez komputera. Na urządzeniu z rootem możesz też użyć dostępu root.
2. Włącz SandFly, jeśli jest wyłączony.
3. Gdy Shizuku działa przy włączonym SandFly, Shizuku wyświetli okno zezwolenia dla SandFly. Zezwól SandFly na dostęp.

SandFly samoczynnie wyświetla prośbę o dostęp do Shizuku tylko raz. Później prośba pojawia się przy włączaniu funkcji, która potrzebuje dostępu. Jeśli wybierzesz odmowę bez ponownego wyświetlania pytania, zmień uprawnienie SandFly w aplikacji Shizuku.

Shizuku uruchomione przez debugowanie bezprzewodowe lub adb zatrzymuje się przy ponownym uruchomieniu urządzenia. Uruchom je wtedy ponownie w aplikacji Shizuku.

#### Funkcje korzystające z Shizuku lub roota {#updates-shizuku-features}

Bez Shizuku lub dostępu root poniższe funkcje są niedostępne albo działają w ograniczonym zakresie.

- **Dotyk** > **Przywracaj działanie czytania dotykiem** jest domyślnie włączone. Potrzebuje uprawnienia DUMP, aby wznowić czytanie dotykiem, gdy Android pozostawi dotknięcie w stanie aktywnym. Bez uprawnienia SandFly tylko informuje, że czytanie dotykiem mogło się zablokować. Zobacz [](#touch).
- **Wyjście audio** > **Włączaj tryb głośnomówiący po odsunięciu telefonu od ucha** wymaga uprawnienia do zarządzania połączeniami. Działa od Androida 12. Zobacz [](#sound).
- **Wyjście audio** > **Przywracaj prawidłowe wyjście dźwięku dostępności po rozmowach** działa przez Shizuku lub dostęp root, od Androida 13. Zobacz [](#sound).
- **Przyciski głośności** > **Skróty klawiszy głośności przy wygaszonym ekranie** działają wyłącznie przez Shizuku, nie przez roota. Zobacz [](#buttons).
- **Przegląd SandFly** > **Używaj przeglądu SandFly** odczytuje ostatnie aplikacje systemu i zamyka aplikacje z pomocą Shizuku lub dostępu root. Bez nich przegląd SandFly, **Poprzednia aplikacja** i **Następna aplikacja** korzystają z aplikacji, które od uruchomienia SandFly były na pierwszym planie. Shizuku lub roota wymagają też Alt+Tab i otwieranie aplikacji na podzielonym ekranie. Zobacz [](#display).
- Panel szybkich ustawień SandFly korzysta z Shizuku lub roota do obsługi m.in. Wi-Fi, Bluetooth, danych komórkowych i trybu samolotowego. Dotyczy to też jasności, automatycznego obracania, podświetlenia nocnego, dodatkowego przyciemnienia, kolorów i rozmiaru elementów na ekranie. Bez tych uprawnień niektóre przełączniki otwierają odpowiednie ustawienia Androida. Zobacz [](#display).
- Jeśli w **Ustawienia** historii schowka włączysz **Dodawaj tekst kopiowany w innych aplikacjach**, dołączenie tekstu skopiowanego poza SandFly wymaga Shizuku lub roota. Zobacz [](#typing).
- Gboard odtwarza własne sygnały klawiszy, np. z opcji **Wibracja przy naciśnięciu klawisza**, podczas eksplorowania klawiszy tylko z Shizuku lub dostępem root. Zobacz [](#typing).
- Polecenia uruchamiające skrót ułatwień dostępu innej usługi wymagają Shizuku lub roota. Usługa ułatwień dostępu, która nie używa przycisku ułatwień dostępu, np. TalkBack, jest włączana i wyłączana bez Shizuku, gdy SandFly ma uprawnienie do zmiany ustawień zabezpieczeń. Zobacz [](#commands).
- Polecenia z grup **Kafelki aplikacji** i **Kafelki systemowe** oraz **Dodaj kafelek systemowy** w ustawieniach panelu szybkich ustawień. Bez Shizuku lub roota kafelek działa tylko wtedy, gdy znajduje się w szybkich ustawieniach systemu, a **Dodaj kafelek systemowy** wyszukuje kafelki w szybkich ustawieniach systemu. Zobacz [](#commands-categories) i [](#display-quick-settings).
- Skróty dodawane przez aplikację podczas działania oraz skróty, które może otworzyć tylko aplikacja ekranu głównego, są widoczne na liście tylko z Shizuku lub dostępem root. Zobacz [](#gestures-app-shortcuts).
- Tych uprawnień wymagają też skrypty i makra naciskające klawisze lub wpisujące tekst poza polem edycji oraz kroki makr zmieniające wymienione wyżej opcje w szybkich ustawieniach. Zobacz [](#scripts) i [](#macros).
- **Powiadomienia** > **Pokazuj poufną treść powiadomień**. Wymaga Androida 15 lub nowszego. Zobacz [](#notifications-sensitive).
- **Pisanie** > **Odczytuj klawisze hasła bez słuchawek** wymaga uprawnienia do zmiany ustawień zabezpieczeń. Zobacz [](#typing-password-keys).
- Polecenia **Uruchom telefon ponownie** i **Wyłącz telefon**. Bez Shizuku lub roota otwierają menu zasilania. Zobacz [](#commands-categories).
- Tryb dotyku w zdalnym sterowaniu SandFly Pro przekazuje dotyk na ekran sterowanego telefonu, z całym jego dźwiękiem i mikrofonem, tylko z Shizuku lub rootem na tamtym telefonie. Zobacz [](#pro-remote).
- Agent SandFly Pro wpisuje tekst w aplikacjach bez pola tekstowego i naciska klawisze inne niż Wstecz, Ekran główny i Enter tylko przez Shizuku. Zobacz [](#pro-agent-limits).
- **Aktualizacje i instalacja** > **Zgłaszaj Google Play jako źródło instalacji** wymaga dostępu opisanego w [](#updates-play-installer).
- **Ustawienia programisty** > **Skompiluj z profilem ART**. Zobacz [](#help-developer).

Jeśli przy uruchomieniu SandFly ma dostęp do Shizuku lub roota, przyznaje sobie uprawnienia wymagane przez włączone funkcje.

#### Przyznaj uprawnienia przez adb {#updates-adb}

Jeśli nie korzystasz z Shizuku, przy ustawieniach wymagających dodatkowego uprawnienia znajdziesz w opisie polecenie adb. Czynność **Skopiuj polecenie** zapisze je w schowku. Podłącz urządzenie do komputera z adb, włącz debugowanie przez USB lub debugowanie bezprzewodowe, uruchom polecenie i wróć do ustawienia.

Polecenie zależy od funkcji.

- Aby użyć opcji **Przywracaj działanie czytania dotykiem**, uruchom poniższe polecenie.

  ```
  adb shell pm grant io.github.aaron_gh.sandfly android.permission.DUMP
  ```

- Aby użyć opcji **Włączaj tryb głośnomówiący po odsunięciu telefonu od ucha**, uruchom poniższe polecenie.

  ```
  adb shell appops set io.github.aaron_gh.sandfly MANAGE_ONGOING_CALLS allow
  ```

- Aby użyć opcji **Pokazuj poufną treść powiadomień**, uruchom poniższe polecenie.

  ```
  adb shell appops set io.github.aaron_gh.sandfly RECEIVE_SENSITIVE_NOTIFICATIONS allow
  ```

- Aby użyć opcji **Odczytuj klawisze hasła bez słuchawek**, przenieść skróty ułatwień dostępu z Backtalk Aaron (zobacz [](#getting-started-backtalk)) oraz włączać i wyłączać usługi ułatwień dostępu bez Shizuku, uruchom poniższe polecenie.

  ```
  adb shell pm grant io.github.aaron_gh.sandfly android.permission.WRITE_SECURE_SETTINGS
  ```

Dla opcji **Przywracaj prawidłowe wyjście dźwięku dostępności po rozmowach** adb nie udostępnia uprawnienia. Bez Shizuku przy tym ustawieniu pojawia się polecenie, które jednorazowo resetuje wyjście audio ułatwień dostępu. Przydaje się, gdy po rozmowie mowa nadal jest odtwarzana przez słuchawkę telefonu. Polecenie wskazuje zainstalowany pakiet APK, więc skopiuj je ponownie po aktualizacji SandFly.

### Użyj dostępu root zamiast Shizuku {#updates-root}

Na urządzeniu z rootem SandFly może wykonywać polecenia za pomocą dostępu root. Włącz **Shizuku i root** > **Używaj uprawnień root zamiast Shizuku**. Opcja jest domyślnie wyłączona.

SandFly uruchamia wtedy polecenia przez `su` jako użytkownik `shell`, z którego korzystają też adb i Shizuku. Menedżer dostępu root, np. Magisk lub KernelSU, wyświetli prośbę o przyznanie dostępu SandFly. Po włączeniu opcji funkcje wymagające Shizuku używają dostępu root. Wyjątkiem jest opcja **Skróty klawiszy głośności przy wygaszonym ekranie**, ukryta w tym trybie. Jeśli `su` nie przyzna dostępu root, w przeglądzie aplikacji i na podzielonym ekranie usłyszysz „Brak dostępu do roota”.

Uwaga: Jeśli `su` na Twoim urządzeniu nie może uruchomić polecenia jako użytkownik `shell`, SandFly wykonuje je jako użytkownik root. Dodawanie kopii z innych aplikacji do historii schowka i przełącznik hotspotu są wtedy niedostępne.
