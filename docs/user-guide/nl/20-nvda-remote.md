## NVDA Remote {#nvda-remote}

NVDA Remote verbindt SandFly met NVDA op een Windows-computer via een relayserver voor NVDA Remote, op dezelfde manier als Externe toegang van NVDA en de add-on NVDA Remote. NVDA op de computer kan de telefoon bedienen, of de telefoon kan de computer bedienen. De instellingen staan in **NVDA Remote** in de instellingen van SandFly. Horloges hebben geen NVDA Remote.

NVDA Remote werkt tussen deze telefoon en NVDA. Het verbindt geen twee telefoons; zie daarvoor [](#pro-remote).

### Maak verbinding met een computer {#nvda-remote-connect}

1. Verbind op de computer Externe toegang van NVDA of de add-on NVDA Remote met een relayserver, met een sleutel. Om de telefoon vanaf de computer te bedienen, kies je de modus die een andere computer bedient. Om de computer vanaf de telefoon te bedienen, kies je de modus waarin de computer kan worden bediend.
2. Ga op de telefoon naar **NVDA Remote**.
3. Stel **Relayserver** en **Poort** in op de server en poort die NVDA gebruikt.
4. Stel **Kanaalsleutel** in op de sleutel die NVDA gebruikt.
5. Stel **Modus** in op **Computer bedient deze telefoon** of **Deze telefoon bedient de computer**.
6. Kies **Verbinden**.

SandFly zegt "Verbinden met NVDA Remote", daarna "Verbonden met NVDA Remote" als het in het kanaal is, en "Computer verbonden" als NVDA in de andere modus in het kanaal is. Als NVDA het kanaal verlaat, zegt SandFly "Computer losgekoppeld". Zonder kanaalsleutel zegt SandFly "Geen kanaalsleutel. Stel er een in bij de instellingen van NVDA Remote" en maakt het geen verbinding.

Terwijl NVDA Remote actief is, toont een melding de status, met **Verbinding verbreken**. Om de sessie te beëindigen, kies je **Verbinding verbreken** in de melding of bij **NVDA Remote**.

Een computer die in NVDA een eigen server draait, werkt op dezelfde manier: stel **Relayserver** in op het adres van de computer en **Poort** op de poort van de server.

Als de relayserver een bericht stuurt, spreekt SandFly het uit na "Serverbericht", één keer voor elk nieuw bericht van die server, of elke keer als de server aangeeft dat het bericht elke keer moet worden getoond.

De opdrachten **NVDA Remote verbinden of verbinding verbreken**, **Verbinden met NVDA Remote-link**, **Invoer van NVDA Remote wisselen tussen telefoon en computer** en **Gebarentoetsen van NVDA Remote aan- of uitzetten** staan in de categorie **SandFly** in **Commando's**. Ze hebben standaard geen gebaren of toetsen. Zie [](#commands).

### Verbinden met een link {#nvda-remote-link}

NVDA kan een link naar zijn verbinding kopiëren, zoals `nvdaremote://nvdaremote.com:6837?key=abc&mode=follower`, om naar de persoon te sturen die verbinding maakt. **Verbinden met NVDA Remote-link** zoekt zo'n link in de tekst van het gefocuste item, zoals een bericht, of anders op het klembord, en maakt verbinding met de relayserver, poort, kanaalsleutel en modus ervan. De link wordt niet opgeslagen: de instellingen van **NVDA Remote** blijven zoals ze zijn. Een actieve sessie wordt eerst beëindigd. Zonder geldige link zegt SandFly "Geen NVDA Remote-link in het gefocuste item of op het klembord".

Wanneer de modus van de link de computer deze telefoon laat bedienen, vraagt SandFly eerst de relayserver, gevolgd door "toestaan deze telefoon te bedienen?". **Ja** maakt verbinding; **Nee** maakt geen verbinding. Een link waarmee deze telefoon de computer bedient, maakt verbinding zonder te vragen.

### Instellingen voor NVDA Remote {#nvda-remote-settings}

- **Verbinden**: maakt verbinding met de onderstaande instellingen. Terwijl NVDA Remote actief is, is het **Verbinding verbreken**.
- **Relayserver**: de hostnaam of het adres van de relayserver. De standaardwaarde is `nvdaremote.com`.
- **Poort**: de poort van de relayserver. De standaardwaarde is 6837.
- **Kanaalsleutel**: de sleutel van het kanaal, dezelfde als in NVDA. De sleutel blijft alleen op deze telefoon: geëxporteerde instellingen, instellingen synchroniseren en instellingenprofielen laten hem weg.
- **Modus**: **Computer bedient deze telefoon** of **Deze telefoon bedient de computer**. De standaardwaarde is **Computer bedient deze telefoon**.
- **Verbindingsprofielen**: opgeslagen verbindingen, elk met een eigen relayserver, poort, kanaalsleutel en modus. Zie [](#nvda-remote-profiles).
- **Gebarentoetsen gebruiken**: zet gebarentoetsen aan of uit terwijl deze telefoon een computer bedient. Zie [](#nvda-remote-gesture-keys).
- **Gebarentoetsen**: de toets die elk gebaar naar de computer stuurt terwijl gebarentoetsen aan staan.
- **Verbinden als SandFly start**: maakt verbinding als SandFly start, als er een kanaalsleutel is ingesteld. Standaard uit.

Wijzigingen in de verbindingsinstellingen gelden de volgende keer dat NVDA Remote verbinding maakt.

### Verbindingsprofielen {#nvda-remote-profiles}

Verbindingsprofielen bewaren de instellingen van meerdere computers of servers. In **NVDA Remote** > **Verbindingsprofielen** voegt **Verbindingsprofiel toevoegen** een profiel toe met de relayserver, poort, kanaalsleutel en modus van het scherm **NVDA Remote**. Kies een profiel om de **Relayserver**, **Poort**, **Kanaalsleutel** en **Modus** ervan te wijzigen, voor **Naam wijzigen** of **Verwijderen**, of voor **Verbinden** met het profiel.

Met verbindingsprofielen vraagt **Verbinden** op het scherm **NVDA Remote** welke verbinding moet worden gemaakt: **Standaard**, de instellingen van het scherm **NVDA Remote**, of een profiel. **Verbinden** toont de verbinding die het laatst is gekozen. **NVDA Remote verbinden of verbinding verbreken** en **Verbinden als SandFly start** gebruiken die ook. De kanaalsleutels van profielen blijven alleen op deze telefoon, net als de kanaalsleutel van het scherm **NVDA Remote**: geëxporteerde instellingen, instellingen synchroniseren en instellingenprofielen bevatten de profielen zonder hun sleutels.

### Beveiliging {#nvda-remote-security}

SandFly maakt verbinding met de relayserver via TLS. Als Android het certificaat van de server voor zijn naam vertrouwt, maakt SandFly verbinding. Anders verstuurt SandFly niets en toont het **Niet-vertrouwd certificaat** met de SHA-256-vingerafdruk van het certificaat. **Vertrouwen en verbinden** bewaart de vingerafdruk voor die server en poort en maakt verbinding. Latere verbindingen met die server worden gemaakt zolang het certificaat dezelfde vingerafdruk heeft; een ander certificaat toont het dialoogvenster opnieuw.

De relayserver leest wat hij doorgeeft: spraak, toetsen en klembordtekst komen als platte tekst bij hem aan. Gebruik een relayserver die je vertrouwt.

Als de verbinding wegvalt, zegt SandFly "Verbinding met NVDA Remote verbroken. Opnieuw verbinden" en maakt het opnieuw verbinding: eerst na maximaal 1 seconde, daarna met langere wachttijden tot 5 minuten, en meteen als de telefoon van netwerk wisselt. Een fout van de relayserver beëindigt de sessie, en SandFly zegt "NVDA Remote losgekoppeld. Serverfout" met de fout. Een fout die een andere client via de server stuurt, beëindigt de sessie niet.

### De computer bedient deze telefoon {#nvda-remote-controlled}

Als NVDA zijn toetsen naar de telefoon stuurt, werkt elke toets als een toets van een toetsenbord op de telefoon. Sneltoetsen van SandFly werken met de keymap die bij **Sneltoetsen** is gekozen. Toetsen die SandFly niet gebruikt, gaan naar het tekstveld met invoerfocus:

- Op Android 13 en hoger gaat elke toets behalve Escape naar het tekstveld, zodat pijltoetsen, Backspace, Delete, Enter en sneltoetsen zoals Ctrl+A daar werken.
- Op Android 12 en lager werken alleen tekens, Backspace, Delete en Enter in het tekstveld.
- Buiten een tekstveld activeert Enter het item met SandFly-focus.

Toetsen die SandFly niet gebruikt, gaan terug en naar het startscherm zoals op een toetsenbord dat met de telefoon is verbonden:

- Escape en Windows+Backspace gaan terug.
- Alt+Escape en Windows+Enter gaan naar het startscherm.
- Op Android 13 en hoger krijgt een app die toetsen ontvangt zonder tekstveld, zoals een terminal, in plaats daarvan Escape.

Tekens worden getypt zoals op een Amerikaans toetsenbord.

Wat SandFly uitspreekt, wordt naar NVDA gestuurd, dat het met zijn eigen stem uitspreekt. SandFly spreekt ook nog steeds op de telefoon. Klembordtekst die NVDA stuurt, vervangt het klembord van de telefoon, en SandFly zegt "Klembord ingesteld vanaf de computer".

Toetsen van NVDA voeren maar een deel van de SandFly-opdrachten uit. Een opdracht telt als uitgevoerd vanuit NVDA als een toets van NVDA die uitvoert, of als die binnen 2 seconden na een toets van NVDA wordt uitgevoerd en niemand sindsdien de telefoon heeft aangeraakt of de toetsenborden ervan heeft gebruikt, zoals een menu-item dat met Enter wordt geactiveerd. NVDA kan uitvoeren:

- De opdrachten in de categorieën **Navigatie**, **Navigatie-instelling**, **Objectnavigatie**, **Schermoverzicht**, **Swipes op item**, **Activeren**, **Scrollen**, **Navigeren op tekst**, **Navigeren op element**, **Tabellen**, **Web**, **Lezen**, **Tekstverwerking**, **Systeemacties**, **Media en volume** en **Meldingen**, behalve de opdrachten daarin die instellingen wijzigen, labels toevoegen, vertalen, audio opnemen, spraakopdrachten starten, het scherm vergrendelen, de telefoon opnieuw opstarten of uitzetten, of de toegankelijkheidsknop, vergroting of kleurinversie openen.
- **Spraak pauzeren of hervatten**.

Elke andere opdracht wordt geweigerd, en SandFly zegt "Niet beschikbaar via NVDA Remote": de opdrachten die SandFly-instellingen, scripts, macro's, aangepaste menu's, gebaren-, instellingen- en stemprofielen wijzigen, Snelle instellingen-tegels, app-snelkoppelingen en andere opdrachten die Shizuku gebruiken, beschrijvingen, braille, ontwikkelaarsopdrachten, het pauzeren en uitzetten van SandFly, en de opdrachten van NVDA Remote. Scripts krijgen geen toetsen van NVDA.

### Deze telefoon bedient de computer {#nvda-remote-controls}

Als de computer in het kanaal is, gaat invoer naar de computer. De toetsen van toetsenborden die met de telefoon zijn verbonden, gaan naar NVDA als de toetsen van een Windows-toetsenbord, zodat toetsenbordopdrachten van NVDA werken, met de NVDA-toets die op de computer is ingesteld. De toetsen van de telefoon zelf, zoals de volumetoetsen, Terug, Home en de aan/uit-knop, blijven op de telefoon.

Deze opdrachten, van gebaren, toetsen of brailleleesregels, sturen toetsen naar de computer:

| Opdracht | Toetsen |
| --- | --- |
| **Volgend item** | Pijl-omlaag |
| **Vorig item** | Pijl-omhoog |
| **Volgende volgens navigatie-instelling** | Pijl-rechts |
| **Vorige volgens navigatie-instelling** | Pijl-links |
| **Volgende container** | Tab |
| **Vorige container** | Shift+Tab |
| **Activeren** | Enter |
| **Tikken en vasthouden** | Toepassingstoets |
| **Terug** | Escape |
| **Home** | Windows |
| **Vooruit scrollen** | Page Down |
| **Terug scrollen** | Page Up |
| **Focus op eerste item op het scherm plaatsen** | Ctrl+Home |
| **Focus op laatste item op het scherm plaatsen** | Ctrl+End |
| **Spraak pauzeren of hervatten** | Ctrl |

Andere opdrachten worden op de telefoon uitgevoerd, en ook opdrachten die scripts en macro's uitvoeren.

Wat NVDA uitspreekt, spreekt SandFly uit. Waar NVDA van taal wisselt, spreekt SandFly dat deel in die taal uit, als de tekst-naar-spraakengine een stem daarvoor heeft. Tekst die NVDA spelt, wordt teken voor teken gespeld. De piepjes van NVDA, zoals die van voortgangsbalken, worden op de telefoon afgespeeld.

**Invoer van NVDA Remote wisselen tussen telefoon en computer** houdt toetsen en gebaren op de telefoon, of stuurt ze weer naar de computer, en SandFly zegt "Invoer naar de telefoon" of "Invoer naar de computer". Toetsen die op de computer zijn ingedrukt, worden losgelaten als de invoer naar de telefoon wisselt. De sneltoets van een opdracht van NVDA Remote blijft op de telefoon, en ook de SandFly-toets als een van die sneltoetsen die gebruikt. In de andere modus zegt de opdracht "Alleen beschikbaar terwijl deze telefoon een computer bedient".

#### Gebarentoetsen {#nvda-remote-gesture-keys}

Met gebarentoetsen aan sturen gebaren toetsen naar de computer, zodat NVDA zonder toetsenbord kan worden gebruikt. Elk gebaar met een toets in **NVDA Remote** > **Gebarentoetsen** stuurt die toets in plaats van zijn opdracht uit te voeren. Gebaren zonder toets voeren hun opdrachten uit zoals voorheen. Standaard:

| Gebaar | Toetsen |
| --- | --- |
| Naar rechts swipen | Pijl-rechts |
| Naar links swipen | Pijl-links |
| Omhoog swipen | Pijl-omhoog |
| Omlaag swipen | Pijl-omlaag |
| Dubbeltikken | Enter |
| Met twee vingers naar rechts swipen | Tab |
| Met twee vingers naar links swipen | Shift+Tab |
| Met twee vingers tikken | Escape |

Om gebarentoetsen aan of uit te zetten, voer je **Gebarentoetsen van NVDA Remote aan- of uitzetten** uit, of kies je **Gebarentoetsen gebruiken** in **NVDA Remote**. SandFly zegt "Gebarentoetsen aan" of "Gebarentoetsen uit". Gebarentoetsen aanzetten stuurt ook de invoer naar de computer. Terwijl invoer naar de telefoon gaat, voeren gebaren hun opdrachten uit op de telefoon. Gebarentoetsen gaan uit wanneer de computer het kanaal verlaat, wanneer de verbinding wegvalt en wanneer NVDA Remote de verbinding verbreekt.

Een gebaar dat een opdracht van NVDA Remote uitvoert, voert die altijd uit op de telefoon, ook met een toets in **Gebarentoetsen**. Om gebarentoetsen met een gebaar uit te zetten, wijs je een gebaar toe aan **Gebarentoetsen van NVDA Remote aan- of uitzetten** voordat je ze aanzet. Zonder gebaar voor een opdracht van NVDA Remote blijven gebarentoetsen uit, en zegt SandFly "Wijs eerst een gebaar toe aan Gebarentoetsen van NVDA Remote aan- of uitzetten".

**Gebarentoetsen** toont de gebaren in de categorieën van het scherm **Gebaren**, behalve tikken op de achterkant, schudden en vingerafdrukgebaren. Kies een gebaar, dan een toets, en dan de modificatietoetsen die ermee worden ingedrukt: **NVDA**, **Ctrl**, **Alt**, **Shift** en **Windows**. Zo is **NVDA** met **Pijl-omlaag** alles lezen van NVDA in de desktopindeling. **NVDA** wordt verstuurd als Insert. Toetsen van het numerieke toetsenblok worden verstuurd zoals met Num Lock uit, zoals de desktopindeling van NVDA ze gebruikt. **Niet toegewezen** haalt de toets van het gebaar af. **Gebaar uitvoeren** opent het gebaar dat je uitvoert, en **Gebarentoetsen resetten** geeft de gebaren hun standaardtoetsen terug. Terwijl gebarentoetsen aan staan, worden swipes met twee vingers die een toets hebben van de app overgenomen, ook waar **Swipes met twee vingers in SandFly verwerken** uit staat.

### Beperkingen {#nvda-remote-limitations}

- NVDA Remote en bediening op afstand van SandFly Pro werken niet tegelijk. Tijdens bediening op afstand maakt NVDA Remote geen verbinding en zegt SandFly "Niet beschikbaar terwijl bediening op afstand actief is". Als bediening op afstand start, wordt de verbinding van NVDA Remote verbroken.
- Braille wordt niet verstuurd: de tekst van de brailleleesregel van NVDA komt niet op de telefoon aan, en die van SandFly niet bij NVDA.
- De geluiden en trillingen van SandFly worden niet naar NVDA gestuurd. De geluidsbestanden van NVDA, zoals het geluid van de browsemodus, worden niet op de telefoon afgespeeld.
- Aanrakingen op het scherm van de telefoon worden niet als aanrakingen naar de computer gestuurd. Gebaren sturen alleen toetsen via de opdrachten hierboven en gebarentoetsen.
- Spraak pauzeren op de computer stopt de spraak op de telefoon.
- Ctrl+Alt+Delete vanuit NVDA doet niets op de telefoon.
- De telefoon draait zelf geen relayserver.
