## Strony internetowe i ich elementy {#web}

Treść internetowa to strona otwarta w przeglądarce, np. Chrome, albo widok WWW osadzony w innej aplikacji. Możesz używać tych samych gestów co na pozostałych ekranach. Możesz też przechodzić po określonym rodzaju elementów, np. nagłówkach, linkach, punktach orientacyjnych, polach formularza, listach lub tabelach. Ta nawigacja działa również w aplikacjach.

Przechodzenie między elementami, sterowanie czytaniem i czytanie ciągłe opisuje [](#reading). Skróty klawiaturowe do obsługi stron, w tym skróty jednoklawiszowe w trybie przeglądania, znajdziesz w [](#keyboards).

### Czytaj stronę internetową {#web-read}

- Przesuń palec w prawo lub w lewo, aby przejść do następnego lub poprzedniego elementu strony. Gdy przesuniesz palec za ostatnim elementem strony, SandFly przejdzie dalej do elementów poza treścią internetową, np. do paska narzędzi przeglądarki.
- Dotknij ekranu, aby usłyszeć element pod palcem.
- Aby przeczytać całą stronę, użyj polecenia **Czytaj od góry** lub **Czytaj od bieżącego elementu**. Zobacz [](#reading-continuous).

SandFly przechodzi od jednego elementu do drugiego zgodnie z kolejnością na stronie. Gdy trzeba, prosi stronę o kolejny element. Dzięki temu elementy właśnie otwartej strony nie są pomijane.

Gdy fokus przechodzi na element poza widoczną częścią strony, SandFly przewija stronę, aby ten element był widoczny.

Jeśli samodzielnie przewiniesz stronę dwoma palcami lub poleceniem przewijania, a element, na którym jest fokus, zniknie z widoku, SandFly przeniesie fokus na pierwszy widoczny element. Przy przewijaniu wstecz wybierze ostatni widoczny element. Gdy strona się zmieni lub odświeży i dotychczasowy element zniknie, fokus trafi na element, który znalazł się w jego miejscu.

Niektóre elementy SandFly odczytuje w następujący sposób.

- Przy punkcie orientacyjnym, takim jak obszar nawigacji lub treść główna, podaje jego typ i nazwę. Zawartość możesz czytać osobno.
- Przy polu wyboru lub przycisku opcji odczytuje jego etykietę.
- Jeśli strona przenosi fokus na element, np. na wpis w Mastodonie po naciśnięciu J lub K, SandFly czyta tekst zawartych w nim linków, np. autora, czas i hasztagi. Pomija przyciski oraz spacje między linkami.
- Równanie w MathML jest jednym elementem odczytywanym jako wzór, np. „x do kwadratu plus 1 równa się 0, wzór”. Aby przechodzić po jego częściach, użyj **Przeglądaj wzór**. Zobacz [](#reading-math).
- Wykres, którego punkty mają etykiety z wartościami, tak jak wykresy Highcharts, możesz czytać punkt po punkcie poleceniem **Przeglądaj wykres**. Zobacz [](#reading-charts).

Uwaga: Niektóre syntezatory, np. Gryphon, przerywają mowę tylko między przekazanymi fragmentami tekstu. Jeśli po przejściu z długiego akapitu na kolejny element mowa zaczyna się z opóźnieniem, włącz **Mowa** > **Przekazuj długi tekst do syntezatora zdanie po zdaniu**. Zobacz [](#speech-pronunciation).

### Przechodź według rodzaju elementu {#web-elements}

Wybierz rodzaj elementu w sterowaniu czytaniem. Przesuń palec w dół, żeby znaleźć następny element tego rodzaju, lub w górę, żeby znaleźć poprzedni. Gdy następnego elementu nie ma, usłyszysz na przykład „Nie ma następnego nagłówka”.

Domyślnie dostępne są te elementy sterowania czytaniem.

- **Nagłówki** przechodzą po nagłówkach wszystkich poziomów.
- **Linki** przechodzą po linkach.
- **Kontrolki** przechodzą po elementach, które możesz obsługiwać, np. przyciskach, polach wyboru i polach tekstowych.

Na ekranie **Sterowanie czytaniem**, w grupach **Nawigacja po elementach** i **Poziomy nagłówków**, możesz dodać poniższe pozycje.

- **Punkty orientacyjne**, np. obszar główny lub nawigacja.
- **Przyciski**.
- **Pola wyboru**.
- **Opcje** (przyciski opcji).
- **Pola edycji**.
- **Pola wyboru** odpowiadające polom kombi, np. listom rozwijanym.
- **Elementy możliwe do zaznaczenia**, czyli elementy, które mogą przyjąć fokus wprowadzania.
- **Obrazy i filmy**.
- **Listy**.
- **Pozycje na liście**.
- **Tabele**.
- **Kliknięte linki** do wcześniej otwartych stron.
- **Nieotwarte linki** do stron, których jeszcze nie otwierałeś.
- **Nagłówek 1** do **Nagłówek 6**, aby przechodzić po nagłówkach wybranego poziomu.

O dodawaniu pozycji przeczytasz w [](#commands), a o wybieraniu ich podczas nawigacji w [](#reading-controls).

Możesz też przechodzić po elementach bez zmieniania bieżącego sterowania czytaniem. Przypisz gesty do poleceń z grupy **Nawigacja według elementu**, np. **Następny nagłówek**, **Poprzedni nagłówek** lub **Następny nagłówek 1**. Zobacz [](#gestures). Na klawiaturze fizycznej każdy rodzaj elementu ma własny skrót. Zobacz [](#keyboards).

Polecenie **Nawigacja** możesz dodać do menu SandFly. Otwiera listę rodzajów nawigacji, np. po znakach, nagłówkach albo punktach orientacyjnych. Gdy dodasz je do menu, poniżej niego na ekranie **Menu SandFly** znajdziesz **Edytuj opcje nawigacji**. Tam wybierzesz, co ma się znaleźć na liście. Zobacz [](#commands).

#### Elementy w aplikacjach {#web-elements-in-apps}

Każdy element sterowania czytaniem, gest i skrót związany z tymi elementami działa też w aplikacjach. Tych samych poleceń możesz więc używać na stronach i w aplikacjach. W aplikacjach SandFly rozpoznaje poniższe elementy.

| Element | W aplikacjach |
| --- | --- |
| **Nagłówki** oraz od **Nagłówek 1** do **Nagłówek 6** | Elementy oznaczone przez aplikację jako nagłówki. Ponieważ aplikacje nie podają poziomu nagłówka, każda z tych opcji przechodzi po wszystkich nagłówkach. |
| **Linki** | Linki w tekście. |
| **Kontrolki** | Przyciski, pola wyboru, przełączniki, pola tekstowe, suwaki i inne elementy, które możesz obsługiwać. |
| **Punkty orientacyjne** | Paski narzędzi, kart, nawigacji i wyszukiwania oraz podpisane panele i kontenery. |
| **Przyciski** | Przyciski tekstowe, przyciski z obrazem i pływające przyciski akcji. |
| **Pola wyboru** | Pola wyboru, przełączniki i przyciski przełączające. |
| **Opcje** | Przyciski opcji. |
| **Pola edycji** | Pola tekstowe. |
| **Pola wyboru** (pola kombi) | Listy rozwijane. |
| **Elementy możliwe do zaznaczenia** | Elementy, które mogą przyjąć fokus wprowadzania. |
| **Obrazy i filmy** | Obrazy, w tym obrazy, które można aktywować. |
| **Listy** | Listy i inne zbiory elementów poza tabelami. |
| **Pozycje na liście** | Wiersze listy, w której znajduje się fokus. Zobacz [](#reading-lists-tables). |
| **Tabele** | Tabele i siatki z wierszami i kolumnami. |
| **Kliknięte linki** | Aplikacje nie wskazują, które linki były odwiedzone. SandFly informuje, że nie ma następnego odwiedzonego linku. |
| **Nieotwarte linki** | Wszystkie linki. |

Gdy kolejny element jest poza ekranem, SandFly przewija listę, w której się znajduje, najwyżej dziesięć razy.

Opcja **Sterowanie czytaniem** > **Linki i kontrolki tylko w treściach internetowych** ukrywa pozycje **Linki** i **Kontrolki** poza treścią internetową. Domyślnie jest wyłączona. Powiązane gesty i skróty klawiaturowe nadal działają wszędzie.

Jeśli aplikacja nie udostępnia elementów, rozpoznawanie ekranu w SandFly Pro może je dodać. Możesz je wtedy odczytać, znaleźć dotykiem i przechodzić między nimi tak samo jak między zwykłymi elementami aplikacji. Zobacz [](#pro).

### Tabele na stronach internetowych {#web-tables}

Na stronie pozycja **Tabele** w sterowaniu czytaniem pozwala przechodzić między tabelami. Wewnątrz tabeli użyj **Wiersze i kolumny**, **Wiersz** lub **Kolumna**, aby poruszać się między komórkami tak samo jak w aplikacjach. Zobacz [](#reading-tables).

Klawiatura fizyczna udostępnia dodatkowe polecenia z grupy **Tabele**, np. przejście na początek lub koniec wiersza, kolumny albo tabeli oraz odczyt nagłówka wiersza lub kolumny. Zobacz [](#keyboards).

### Czynności na stronach internetowych {#web-actions}

Po włączeniu **Sterowanie czytaniem** > **Automatycznie zmieniaj opcję sterowania czytaniem** SandFly wybiera **Czynności**, gdy fokus przechodzi na element z dostępnymi czynnościami. Na stronie robi to tylko wtedy, gdy element ma własne czynności. Podczas czytania tekstu lub linków w tekście nadal obowiązuje wybrana wcześniej opcja, np. **Nagłówki**. Gdy przejdziesz do kolejnego elementu bez czynności, SandFly przywróci wcześniejsze ustawienie. Jeśli **Czynności** zostały wybrane automatycznie i na bieżącym elemencie nie ma żadnej czynności, przesunięcie palcem w górę lub w dół użyje wcześniejszego sterowania czytaniem.

### Tryb przeglądania {#web-browse-mode}

Tryb przeglądania zmienia działanie klawiszy fizycznej klawiatury i poleceń monitora brajlowskiego. Gdy jest włączony, pojedyncze klawisze służą do przechodzenia według rodzaju elementu. Na przykład H przenosi do następnego nagłówka. Gdy wyłączysz tryb, klawisze trafiają do strony. Możesz wtedy pisać w polach tekstowych lub obsługiwać elementy klawiszami strzałek. Przy zmianie usłyszysz „Tryb przeglądania włączony” lub „Tryb przeglądania wyłączony”. W opcji **Szczegółowość** > **Informuj o włączeniu lub wyłączeniu trybu przeglądania** wybierz **Odtwórz dźwięk**, aby zamiast tego odtwarzać dźwięk, **Odtwórz dźwięk i odczytuj**, aby mieć jedno i drugie, lub **Wyłączone**.

Polecenie **Włącz lub wyłącz tryb przeglądania** znajdziesz w grupie **Strony internetowe**. Możesz je przypisać do gestu. Każda mapa klawiszy ma też skrót do zmiany trybu. Zobacz [](#keyboards).

W trybie przeglądania klawisz szybkiego wyszukiwania z literą lub cyfrą przenosi do następnego elementu, który zaczyna się od tej litery lub cyfry. Klawisz wybierasz w **Skróty klawiszowe** > **Szybkie wyszukiwanie** > **Klawisz szybkiego wyszukiwania**. Domyślnie jest wyłączony. Zobacz [](#keyboards-fast-search).

Na ekranie **Nawigacja** znajdziesz dwie powiązane opcje.

- **Inteligentny tryb przeglądania** dopasowuje tryb do elementu, na którym jest fokus. Domyślnie opcja jest włączona. SandFly włącza tryb przy wejściu na treść internetową. Wyłącza go w polach tekstowych i na elementach obsługiwanych strzałkami, takich jak suwaki, pola listy, paski menu, menu, widoki drzewa, siatki, pola kombi czy pola z przyciskami zmiany wartości. Jeśli przejdziesz do takiego elementu poleceniem klawiaturowym, przejdzie na niego też fokus wprowadzania. Jeśli opcja **Skróty klawiszowe** > **Działanie mapy klawiszy** > **Rozpoczynaj edycję pól tekstowych** ma wartość **Po przejściu tabulatorem lub aktywowaniu pola** lub **Po aktywowaniu pola** albo gdy jest włączona nawigacja klawiszami strzałek, pole tekstowe, do którego przejdziesz klawiaturą, nie dostaje fokusu wprowadzania. Tryb przeglądania pozostaje wtedy włączony, dopóki nie aktywujesz pola lub nie zaczniesz w nim pisać. Zobacz [](#keyboards-text-field-editing). Jeśli ręcznie wyłączysz tryb podczas przeglądania strony, poruszanie się w obrębie treści internetowej go nie włączy. Tryb wyłącza się też, gdy fokus wprowadzania trafi do pola tekstowego lub na suwak w aplikacji.
- **Zapamiętaj tryb przeglądania w każdej aplikacji** przywraca stan, jaki ostatnio ustawiłeś w danej aplikacji. Jeśli jeszcze nie przełączałeś trybu w tej aplikacji, jest wyłączony, chyba że **Inteligentny tryb przeglądania** włączy go w treści internetowej. Zapamiętywanie jest domyślnie wyłączone.

### Listy elementów i adresy {#web-lists}

Jeśli używasz klawiatury fizycznej, polecenia z grupy **Strony internetowe** otwierają następujące listy.

- **Pokaż listę nagłówków**.
- **Pokaż listę punktów orientacyjnych**.
- **Pokaż listę linków**.
- **Pokaż listę elementów sterujących**.
- **Pokaż listę tabel**.

Każde polecenie otwiera wyszukiwanie na ekranie z listą elementów danego rodzaju. Wybierz element, aby przenieść na niego fokus. Poza treścią internetową lista linków zawiera każdy link z tekstu elementu, np. linki w wiadomości czatu, podany pod jego tekstem. Wybranie linku przenosi fokus na element i otwiera link. Element, którego cały tekst jest jednym linkiem, jest na liście jako ten element. Gdy podłączysz klawiaturę fizyczną, w oknie wyszukiwania dostępne są też przyciski **Wszystkie**, **Nagłówki**, **Punkty orientacyjne**, **Linki**, **Elementy sterujące** i **Tabele** do wyboru wyświetlanej listy. Zobacz [](#reading-search).

Polecenie **Odczytaj adres URL** odczytuje adres linku, na którym jest fokus. **URL strony do przeczytania na głos** odczytuje adres strony. Oba polecenia są dostępne na klawiaturze. Zobacz [](#keyboards).

Jeśli szukasz adresów stron, adresów e-mail i numerów telefonu zapisanych w tekście elementu, wybierz **Adresy i numery** w sterowaniu czytaniem. Zobacz [](#reading-addresses).

### Ustawienia dotyczące treści internetowej {#web-settings}

- **Nawigacja** > **Inteligentny tryb przeglądania** i **Zapamiętaj tryb przeglądania w każdej aplikacji**. Zobacz [](#web-browse-mode).
- **Sterowanie czytaniem** > **Linki i kontrolki tylko w treściach internetowych**. Zobacz [](#web-elements-in-apps).
- **Sterowanie czytaniem** > **Automatycznie zmieniaj opcję sterowania czytaniem**. Zobacz [](#web-actions).
- Możesz automatycznie stosować profil ustawień, gdy fokus jest w treści internetowej. W ten sposób ustawisz np. inną szybkość mowy na stronach. Zobacz [](#profiles).
