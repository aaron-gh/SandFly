## NVDA Remote {#nvda-remote}

NVDA Remote łączy SandFly z NVDA na komputerze z systemem Windows przez serwer przekaźnikowy NVDA Remote, tak samo jak Zdalny dostęp w NVDA i dodatek NVDA Remote. NVDA na komputerze może sterować telefonem albo telefon może sterować komputerem. Ustawienia znajdują się w **NVDA Remote** w głównych ustawieniach SandFly. Na zegarkach NVDA Remote nie jest dostępne.

NVDA Remote działa między tym telefonem a NVDA. Nie łączy dwóch telefonów; do tego służy zdalne sterowanie SandFly Pro, zobacz [](#pro).

### Połącz z komputerem {#nvda-remote-connect}

1. Na komputerze połącz Zdalny dostęp w NVDA lub dodatek NVDA Remote z serwerem przekaźnikowym, podając klucz. Aby sterować telefonem z komputera, wybierz tryb sterowania innym komputerem. Aby sterować komputerem z telefonu, wybierz tryb, który pozwala sterować tym komputerem.
2. Na telefonie otwórz **NVDA Remote**.
3. W **Relay server** i **Port** ustaw serwer i port, których używa NVDA.
4. W **Channel key** ustaw klucz, którego używa NVDA.
5. W **Mode** wybierz **Computer controls this phone** lub **This phone controls the computer**.
6. Wybierz **Connect**.

SandFly mówi „Connecting to NVDA Remote”, potem „Connected to NVDA Remote”, gdy jest w kanale, i „Computer connected”, gdy w kanale jest NVDA w drugim trybie. Gdy NVDA opuszcza kanał, SandFly mówi „Computer disconnected”. Bez klucza kanału SandFly mówi „No channel key. Set one in NVDA Remote settings” i nie łączy się.

Gdy NVDA Remote działa, powiadomienie pokazuje jego stan i przycisk **Disconnect**. Aby zakończyć sesję, wybierz **Disconnect** w powiadomieniu lub w **NVDA Remote**.

Komputer, który uruchamia własny serwer w NVDA, działa tak samo: w **Relay server** ustaw adres komputera, a w **Port** port jego serwera.

Gdy serwer przekaźnikowy wysyła wiadomość, SandFly ją wypowiada po „Server message”, raz dla każdej nowej wiadomości z tego serwera albo za każdym razem, gdy serwer oznacza wiadomość do pokazywania za każdym razem.

Polecenia **Connect or disconnect NVDA Remote** i **Switch NVDA Remote input between phone and computer** są w kategorii **SandFly** w **Polecenia**. Domyślnie nie mają gestów ani klawiszy. Zobacz [](#commands).

### Ustawienia NVDA Remote {#nvda-remote-settings}

- **Connect**: łączy z ustawieniami poniżej. Gdy NVDA Remote działa, ten element nazywa się **Disconnect**.
- **Relay server**: nazwa hosta lub adres serwera przekaźnikowego. Domyślnie `nvdaremote.com`.
- **Port**: port serwera przekaźnikowego. Domyślnie 6837.
- **Channel key**: klucz kanału, ten sam co w NVDA. Klucz jest przechowywany tylko na tym telefonie: eksportowane ustawienia, synchronizacja ustawień i profile ustawień go pomijają.
- **Mode**: **Computer controls this phone** lub **This phone controls the computer**. Domyślnie **Computer controls this phone**.
- **Connect when SandFly starts**: łączy po uruchomieniu SandFly, gdy klucz kanału jest ustawiony. Domyślnie wyłączone.

Zmiany obowiązują od następnego połączenia NVDA Remote.

### Bezpieczeństwo {#nvda-remote-security}

SandFly łączy się z serwerem przekaźnikowym przez TLS. Gdy Android ufa certyfikatowi serwera dla jego nazwy, SandFly się łączy. W przeciwnym razie SandFly nic nie wysyła i pokazuje **Untrusted certificate** z odciskiem SHA-256 certyfikatu. **Trust and connect** zapisuje odcisk dla tego serwera i portu i łączy. Kolejne połączenia z tym serwerem są nawiązywane, dopóki jego certyfikat ma ten sam odcisk; inny certyfikat ponownie pokazuje okno.

Serwer przekaźnikowy odczytuje to, co przekazuje: mowa, klawisze i tekst ze schowka docierają do niego jako zwykły tekst. Używaj serwera przekaźnikowego, któremu ufasz.

Gdy połączenie zostaje zerwane, SandFly mówi „NVDA Remote connection lost. Reconnecting” i łączy się ponownie: najpierw po najwyżej 1 sekundzie, potem z coraz dłuższymi przerwami, do 5 minut, a od razu, gdy telefon zmienia sieć. Błąd serwera przekaźnikowego kończy sesję, a SandFly mówi „NVDA Remote disconnected. Server error” z treścią błędu. Błąd, który inny klient wysyła przez serwer, jej nie kończy.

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

To, co mówi SandFly, jest wysyłane do NVDA, które wypowiada to swoim głosem. SandFly nadal mówi także na telefonie. Tekst ze schowka, który wysyła NVDA, zastępuje schowek telefonu, a SandFly mówi „Clipboard set from the computer”.

Klawisze z NVDA uruchamiają tylko niektóre polecenia SandFly. Polecenie uznaje się za uruchomione z NVDA, gdy uruchomił je klawisz z NVDA albo gdy zostało uruchomione w ciągu 2 sekund od klawisza z NVDA i od tego czasu nikt nie dotknął telefonu ani nie użył jego klawiatur, na przykład element menu aktywowany Enterem. NVDA może uruchamiać:

- Polecenia z kategorii **Nawigacja**, **Ustawienie nawigacji**, **Nawigacja obiektowa**, **Przegląd ekranu**, **Przesunięcia na elemencie**, **Aktywacja**, **Przewijanie**, **Nawigacja według tekstu**, **Nawigacja według elementu**, **Tabele**, **Strony internetowe**, **Czytanie**, **Edytowanie tekstu**, **Czynności systemowe**, **Multimedia i głośność** i **Powiadomienia**, oprócz poleceń, które zmieniają ustawienia, dodają etykiety, tłumaczą, nagrywają dźwięk, uruchamiają polecenia głosowe, blokują ekran, uruchamiają ponownie lub wyłączają telefon albo otwierają przycisk ułatwień dostępu, powiększenie lub odwrócenie kolorów.
- **Wstrzymaj lub wznów komunikaty głosowe**.

Każde inne polecenie jest odrzucane, a SandFly mówi „Not available from NVDA Remote”: polecenia, które zmieniają ustawienia SandFly, skrypty, makra, własne menu, profile gestów, ustawień i głosu, kafelki szybkich ustawień, skróty aplikacji i inne polecenia korzystające z Shizuku, opisy, brajl, polecenia dla programistów, wstrzymywanie i wyłączanie SandFly oraz polecenia NVDA Remote. Skrypty nie dostają klawiszy z NVDA.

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
| **Naciśnij i przytrzymaj** | Applications |
| **Wstecz** | Escape |
| **Ekran główny** | Windows |
| **Przewiń do przodu** | Page Down |
| **Przewiń wstecz** | Page Up |
| **Przejdź do pierwszego elementu na ekranie** | Ctrl+Home |
| **Przejdź do ostatniego elementu na ekranie** | Ctrl+End |
| **Wstrzymaj lub wznów komunikaty głosowe** | Ctrl |

Inne polecenia działają na telefonie, podobnie jak polecenia uruchamiane przez skrypty i makra.

To, co mówi NVDA, mówi SandFly. Gdy NVDA zmienia język, SandFly wypowiada tę część w tym języku, jeśli syntezator mowy ma dla niego głos. Tekst, który NVDA literuje, jest literowany znak po znaku. Sygnały dźwiękowe NVDA, na przykład pasków postępu, są odtwarzane na telefonie.

**Switch NVDA Remote input between phone and computer** zatrzymuje klawisze i gesty na telefonie albo ponownie wysyła je do komputera, a SandFly mówi „Input to the phone” lub „Input to the computer”. Klawisze przytrzymane na komputerze są zwalniane, gdy wprowadzanie przełącza się na telefon. Skrót klawiszowy polecenia NVDA Remote zostaje na telefonie, podobnie jak klawisz SandFly, gdy jeden z tych skrótów go używa. W drugim trybie polecenie mówi „Only available while this phone controls a computer”.

### Ograniczenia {#nvda-remote-limitations}

- NVDA Remote i zdalne sterowanie SandFly Pro nie działają jednocześnie. Podczas zdalnego sterowania NVDA Remote się nie łączy, a SandFly mówi „Not available while remote control runs”. Gdy zdalne sterowanie się zaczyna, NVDA Remote się rozłącza.
- Brajl nie jest przesyłany: tekst monitora brajlowskiego NVDA nie dociera do telefonu, a tekst SandFly nie dociera do NVDA.
- Dźwięki i wibracje SandFly nie są wysyłane do NVDA. Pliki dźwiękowe NVDA, na przykład dźwięk trybu przeglądania, nie są odtwarzane na telefonie.
- Dotknięcia ekranu telefonu nie są wysyłane do komputera.
- Wstrzymanie mowy na komputerze zatrzymuje mowę na telefonie.
- Ctrl+Alt+Delete z NVDA nic nie robi na telefonie.
- Telefon sam nie uruchamia serwera przekaźnikowego.
