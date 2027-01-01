## NVDA Remote {#nvda-remote}

NVDA Remote łączy SandFly z NVDA na komputerze z systemem Windows przez serwer przekaźnikowy NVDA Remote, tak samo jak Zdalny dostęp w NVDA i dodatek NVDA Remote. NVDA na komputerze może sterować telefonem albo telefon może sterować komputerem. Ustawienia znajdują się w **NVDA Remote** w głównych ustawieniach SandFly. Na zegarkach NVDA Remote nie jest dostępne.

NVDA Remote działa między tym telefonem a NVDA. Nie łączy dwóch telefonów; zobacz [](#pro-remote).

### Połącz z komputerem {#nvda-remote-connect}

1. Na komputerze połącz Zdalny dostęp w NVDA lub dodatek NVDA Remote z serwerem przekaźnikowym, podając klucz. Aby sterować telefonem z komputera, wybierz tryb sterowania innym komputerem. Aby sterować komputerem z telefonu, wybierz tryb, który pozwala sterować tym komputerem.
2. Na telefonie otwórz **NVDA Remote**.
3. W **Serwer przekaźnikowy** i **Port** ustaw serwer i port, których używa NVDA.
4. W **Klucz kanału** ustaw klucz, którego używa NVDA.
5. W **Tryb** wybierz **Komputer steruje tym telefonem** lub **Ten telefon steruje komputerem**.
6. Wybierz **Połącz**.

SandFly mówi „Łączenie z NVDA Remote”, potem „Połączono z NVDA Remote”, gdy jest w kanale, i „Komputer połączony”, gdy w kanale jest NVDA w drugim trybie. Gdy NVDA opuszcza kanał, SandFly mówi „Komputer rozłączony”. Bez klucza kanału SandFly mówi „Brak klucza kanału. Ustaw go w ustawieniach NVDA Remote” i nie łączy się.

Gdy NVDA Remote działa, powiadomienie pokazuje jego stan i przycisk **Rozłącz**. Aby zakończyć sesję, wybierz **Rozłącz** w powiadomieniu lub w **NVDA Remote**.

Komputer, który uruchamia własny serwer w NVDA, działa tak samo: w **Serwer przekaźnikowy** ustaw adres komputera, a w **Port** port jego serwera.

Gdy serwer przekaźnikowy wysyła wiadomość, SandFly ją wypowiada po „Wiadomość serwera”, raz dla każdej nowej wiadomości z tego serwera albo za każdym razem, gdy serwer oznacza wiadomość do pokazywania za każdym razem.

Polecenia **Połącz lub rozłącz NVDA Remote**, **Połącz przez link NVDA Remote**, **Przełącz wprowadzanie NVDA Remote między telefonem a komputerem** i **Włącz lub wyłącz klawisze gestów NVDA Remote** są w kategorii **SandFly** w **Polecenia**. Domyślnie nie mają gestów ani klawiszy. Zobacz [](#commands).

### Połącz za pomocą linku {#nvda-remote-link}

NVDA może skopiować link do swojego połączenia, np. `nvdaremote://nvdaremote.com:6837?key=abc&mode=follower`, aby wysłać go osobie, która się łączy. **Połącz przez link NVDA Remote** znajduje taki link w tekście elementu z fokusem, np. wiadomości, a jeśli go tam nie ma, w schowku, i łączy się z jego serwerem przekaźnikowym, portem, kluczem kanału i trybem. Link nie jest zapisywany: ustawienia **NVDA Remote** pozostają bez zmian. Trwająca sesja najpierw się kończy. Bez prawidłowego linku SandFly odczytuje „Brak linku NVDA Remote w elemencie z fokusem ani w schowku”.

Gdy tryb z linku pozwala komputerowi sterować tym telefonem, SandFly najpierw pyta „Zezwolić serwerowi” z nazwą serwera przekaźnikowego i „na sterowanie tym telefonem?”. **Tak** łączy, a **Nie** niczego nie łączy. Link, który pozwala temu telefonowi sterować komputerem, łączy bez pytania.

### Ustawienia NVDA Remote {#nvda-remote-settings}

- **Połącz**: łączy z ustawieniami poniżej. Gdy NVDA Remote działa, ten element nazywa się **Rozłącz**.
- **Serwer przekaźnikowy**: nazwa hosta lub adres serwera przekaźnikowego. Domyślnie `nvdaremote.com`.
- **Port**: port serwera przekaźnikowego. Domyślnie 6837.
- **Klucz kanału**: klucz kanału, ten sam co w NVDA. Klucz jest przechowywany tylko na tym telefonie: eksportowane ustawienia, synchronizacja ustawień i profile ustawień go pomijają.
- **Tryb**: **Komputer steruje tym telefonem** lub **Ten telefon steruje komputerem**. Domyślnie **Komputer steruje tym telefonem**.
- **Profile połączeń**: zapisane połączenia, każde z własnym serwerem przekaźnikowym, portem, kluczem kanału i trybem. Zobacz [](#nvda-remote-profiles).
- **Używaj klawiszy gestów**: włącza lub wyłącza klawisze gestów, gdy ten telefon steruje komputerem. Zobacz [](#nvda-remote-gesture-keys).
- **Klawisze gestów**: klawisz, który każdy gest wysyła do komputera, gdy klawisze gestów są włączone.
- **Łącz po uruchomieniu SandFly**: łączy po uruchomieniu SandFly, gdy klucz kanału jest ustawiony. Domyślnie wyłączone.

Zmiany ustawień połączenia obowiązują od następnego połączenia NVDA Remote.

### Profile połączeń {#nvda-remote-profiles}

Profile połączeń przechowują ustawienia kilku komputerów lub serwerów. W **NVDA Remote** > **Profile połączeń** pozycja **Dodaj profil połączenia** dodaje profil z serwerem przekaźnikowym, portem, kluczem kanału i trybem z ekranu **NVDA Remote**. Wybierz profil, aby zmienić jego **Serwer przekaźnikowy**, **Port**, **Klucz kanału** i **Tryb**, użyć **Zmień nazwę** lub **Usuń** albo **Połącz** z jego użyciem.

Gdy masz profile połączeń, **Połącz** na ekranie **NVDA Remote** pyta, które połączenie nawiązać: **Domyślny**, czyli ustawienia ekranu **NVDA Remote**, albo profil. **Połącz** pokazuje ostatnio wybrane połączenie. Używają go też **Połącz lub rozłącz NVDA Remote** i **Łącz po uruchomieniu SandFly**. Klucze kanałów profili są przechowywane tylko na tym telefonie, tak jak klucz kanału z ekranu **NVDA Remote**: eksportowane ustawienia, synchronizacja ustawień i profile ustawień zawierają profile bez ich kluczy.

### Bezpieczeństwo {#nvda-remote-security}

SandFly łączy się z serwerem przekaźnikowym przez TLS. Gdy Android ufa certyfikatowi serwera dla jego nazwy, SandFly się łączy. W przeciwnym razie SandFly nic nie wysyła i pokazuje **Niezaufany certyfikat** z odciskiem SHA-256 certyfikatu. **Zaufaj i połącz** zapisuje odcisk dla tego serwera i portu i łączy. Kolejne połączenia z tym serwerem są nawiązywane, dopóki jego certyfikat ma ten sam odcisk; inny certyfikat ponownie pokazuje okno.

Serwer przekaźnikowy odczytuje to, co przekazuje: mowa, klawisze i tekst ze schowka docierają do niego jako zwykły tekst. Używaj serwera przekaźnikowego, któremu ufasz.

Gdy połączenie zostaje zerwane, SandFly mówi „Utracono połączenie z NVDA Remote. Ponowne łączenie” i łączy się ponownie: najpierw po najwyżej 1 sekundzie, potem z coraz dłuższymi przerwami, do 5 minut, a od razu, gdy telefon zmienia sieć. Błąd serwera przekaźnikowego kończy sesję, a SandFly mówi „Rozłączono NVDA Remote. Błąd serwera” z treścią błędu. Błąd, który inny klient wysyła przez serwer, jej nie kończy.

### Komputer steruje tym telefonem {#nvda-remote-controlled}

Gdy NVDA wysyła swoje klawisze do telefonu, każdy klawisz działa jak klawisz klawiatury podłączonej do telefonu. Skróty klawiszowe SandFly działają z mapą klawiszy wybraną w **Skróty klawiszowe**. Klawisze, których SandFly nie używa, trafiają do pola tekstowego z fokusem wprowadzania:

- W Androidzie 13 i nowszym do pola tekstowego trafia każdy klawisz oprócz Escape, więc działają w nim strzałki, Backspace, Delete, Enter i skróty takie jak Ctrl+A.
- W Androidzie 12 i starszym w polu tekstowym działają tylko znaki, Backspace, Delete i Enter.
- Poza polem tekstowym Enter aktywuje element z fokusem SandFly.

Klawisze, których SandFly nie używa, cofają i otwierają ekran główny tak jak klawiatura podłączona do telefonu:

- Escape i Windows+Backspace cofają.
- Alt+Escape i Windows+Enter otwierają ekran główny.
- W Androidzie 13 i nowszym aplikacja, która przyjmuje klawisze bez pola tekstowego, na przykład terminal, dostaje Escape.

Znaki są wpisywane jak na klawiaturze amerykańskiej.

To, co mówi SandFly, jest wysyłane do NVDA, które wypowiada to swoim głosem. SandFly nadal mówi także na telefonie. Tekst ze schowka, który wysyła NVDA, zastępuje schowek telefonu, a SandFly mówi „Schowek ustawiony z komputera”.

Klawisze z NVDA uruchamiają tylko niektóre polecenia SandFly. Polecenie uznaje się za uruchomione z NVDA, gdy uruchomił je klawisz z NVDA albo gdy zostało uruchomione w ciągu 2 sekund od klawisza z NVDA i od tego czasu nikt nie dotknął telefonu ani nie użył jego klawiatur, na przykład element menu aktywowany Enterem. NVDA może uruchamiać:

- Polecenia z kategorii **Nawigacja**, **Ustawienie nawigacji**, **Nawigacja obiektowa**, **Przegląd ekranu**, **Przesunięcia na elemencie**, **Aktywacja**, **Przewijanie**, **Nawigacja według tekstu**, **Nawigacja według elementu**, **Tabele**, **Strony internetowe**, **Czytanie**, **Edytowanie tekstu**, **Czynności systemowe**, **Multimedia i głośność** i **Powiadomienia**, oprócz poleceń, które zmieniają ustawienia, dodają etykiety, tłumaczą, nagrywają dźwięk, uruchamiają polecenia głosowe, blokują ekran, uruchamiają ponownie lub wyłączają telefon albo otwierają przycisk ułatwień dostępu, powiększenie lub odwrócenie kolorów.
- **Wstrzymaj lub wznów komunikaty głosowe**.

Każde inne polecenie jest odrzucane, a SandFly mówi „Niedostępne z NVDA Remote”: polecenia, które zmieniają ustawienia SandFly, skrypty, makra, własne menu, profile gestów, ustawień i głosu, kafelki szybkich ustawień, skróty aplikacji i inne polecenia korzystające z Shizuku, opisy, brajl, polecenia dla programistów, wstrzymywanie i wyłączanie SandFly oraz polecenia NVDA Remote. Skrypty nie dostają klawiszy z NVDA.

### Ten telefon steruje komputerem {#nvda-remote-controls}

Gdy komputer jest w kanale, wprowadzanie trafia do komputera. Klawisze klawiatur podłączonych do telefonu trafiają do NVDA jako klawisze klawiatury Windows, więc polecenia klawiaturowe NVDA działają, z klawiszem NVDA ustawionym na komputerze. Klawisze samego telefonu, takie jak klawisze głośności, Wstecz, Ekran główny i przycisk zasilania, zostają na telefonie.

Te polecenia, z gestów, klawiszy lub monitorów brajlowskich, wysyłają klawisze do komputera:

| Polecenie | Klawisze |
| --- | --- |
| **Następny element** | Strzałka w dół |
| **Poprzedni element** | Strzałka w górę |
| **Następny według ustawienia nawigacji** | Strzałka w prawo |
| **Poprzedni według ustawienia nawigacji** | Strzałka w lewo |
| **Następny kontener** | Tab |
| **Poprzedni kontener** | Shift+Tab |
| **Aktywuj** | Enter |
| **Naciśnij i przytrzymaj** | Applications |
| **Wstecz** | Escape |
| **Ekran główny** | Windows |
| **Przewiń do przodu** | Page Down |
| **Przewiń wstecz** | Page Up |
| **Przejdź do pierwszego elementu na ekranie** | Ctrl+Home |
| **Przejdź do ostatniego elementu na ekranie** | Ctrl+End |
| **Wstrzymaj lub wznów komunikaty głosowe** | Ctrl |

Inne polecenia działają na telefonie, podobnie jak polecenia uruchamiane przez skrypty i makra.

To, co mówi NVDA, mówi SandFly. Gdy NVDA zmienia język, SandFly wypowiada tę część w tym języku, jeśli syntezator mowy ma dla niego głos. Tekst, który NVDA literuje, jest literowany znak po znaku. Sygnały dźwiękowe NVDA, na przykład pasków postępu, są odtwarzane na telefonie.

**Przełącz wprowadzanie NVDA Remote między telefonem a komputerem** zatrzymuje klawisze i gesty na telefonie albo ponownie wysyła je do komputera, a SandFly mówi „Wprowadzanie na telefonie” lub „Wprowadzanie na komputerze”. Klawisze przytrzymane na komputerze są zwalniane, gdy wprowadzanie przełącza się na telefon. Skrót klawiszowy polecenia NVDA Remote zostaje na telefonie, podobnie jak klawisz SandFly, gdy jeden z tych skrótów go używa. W drugim trybie polecenie mówi „Dostępne tylko wtedy, gdy ten telefon steruje komputerem”.

#### Klawisze gestów {#nvda-remote-gesture-keys}

Gdy klawisze gestów są włączone, gesty wysyłają klawisze do komputera, więc z NVDA można korzystać bez klawiatury. Każdy gest z klawiszem w **NVDA Remote** > **Klawisze gestów** wysyła ten klawisz zamiast uruchamiać swoje polecenie. Gesty bez klawisza uruchamiają swoje polecenia jak wcześniej. Domyślnie:

| Gest | Klawisze |
| --- | --- |
| Przesunięcie w prawo | Strzałka w prawo |
| Przesunięcie w lewo | Strzałka w lewo |
| Przesunięcie w górę | Strzałka w górę |
| Przesunięcie w dół | Strzałka w dół |
| Dwukrotne stuknięcie | Enter |
| Przesunięcie dwoma palcami w prawo | Tab |
| Przesunięcie dwoma palcami w lewo | Shift+Tab |
| Stuknięcie dwoma palcami | Escape |

Aby włączyć lub wyłączyć klawisze gestów, uruchom **Włącz lub wyłącz klawisze gestów NVDA Remote** albo wybierz **Używaj klawiszy gestów** w **NVDA Remote**. SandFly odczyta „Klawisze gestów włączone” lub „Klawisze gestów wyłączone”. Włączenie klawiszy gestów przełącza też wprowadzanie na komputer. Gdy wprowadzanie trafia do telefonu, gesty uruchamiają swoje polecenia na telefonie. Klawisze gestów wyłączają się, gdy komputer opuści kanał, gdy połączenie zostanie przerwane i gdy NVDA Remote się rozłączy.

Gest, który uruchamia polecenie NVDA Remote, zawsze uruchamia je na telefonie, także gdy ma klawisz w **Klawisze gestów**. Aby móc wyłączyć klawisze gestów gestem, przypisz gest do **Włącz lub wyłącz klawisze gestów NVDA Remote** przed ich włączeniem. Bez gestu dla polecenia NVDA Remote klawisze gestów pozostają wyłączone, a SandFly odczytuje „Najpierw przypisz gest do polecenia Włącz lub wyłącz klawisze gestów NVDA Remote”.

**Klawisze gestów** pokazuje gesty w kategoriach ekranu **Gesty** oprócz stuknięć w tył urządzenia, potrząśnięcia i gestów na czytniku linii papilarnych. Wybierz gest, potem klawisz, a potem klawisze modyfikujące naciskane razem z nim: **NVDA**, **Ctrl**, **Alt**, **Shift** i **Windows**. Na przykład **NVDA** ze **Strzałka w dół** to czytanie wszystkiego w układzie stacjonarnym NVDA. **NVDA** jest wysyłany jako Insert. Klawisze klawiatury numerycznej są wysyłane jak przy wyłączonym Num Lock, tak jak używa ich układ stacjonarny NVDA. **Nieprzypisany** usuwa klawisz z gestu. **Wykonaj gest** otwiera gest, który wykonasz, a **Przywróć domyślne klawisze gestów** przywraca gestom domyślne klawisze. Gdy klawisze gestów są włączone, przesunięcia dwoma palcami z klawiszem są przejmowane od aplikacji, także tam, gdzie **Obsługuj przesunięcia dwoma palcami w SandFly** jest wyłączone.

### Ograniczenia {#nvda-remote-limitations}

- NVDA Remote i zdalne sterowanie SandFly Pro nie działają jednocześnie. Podczas zdalnego sterowania NVDA Remote się nie łączy, a SandFly mówi „Niedostępne, gdy działa zdalne sterowanie”. Gdy zdalne sterowanie się zaczyna, NVDA Remote się rozłącza.
- Brajl nie jest przesyłany: tekst monitora brajlowskiego NVDA nie dociera do telefonu, a tekst SandFly nie dociera do NVDA.
- Dźwięki i wibracje SandFly nie są wysyłane do NVDA. Pliki dźwiękowe NVDA, na przykład dźwięk trybu przeglądania, nie są odtwarzane na telefonie.
- Dotknięcia ekranu telefonu nie są wysyłane do komputera jako dotknięcia. Gesty wysyłają klawisze tylko przez powyższe polecenia i klawisze gestów.
- Wstrzymanie mowy na komputerze zatrzymuje mowę na telefonie.
- Ctrl+Alt+Delete z NVDA nic nie robi na telefonie.
- Telefon sam nie uruchamia serwera przekaźnikowego.
