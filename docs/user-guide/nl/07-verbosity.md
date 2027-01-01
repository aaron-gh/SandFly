## Uitgebreidheidsniveau {#verbosity}

Het scherm **Uitgebreidheidsniveau** in de instellingen van SandFly bepaalt wat SandFly zegt over items, tekst en symbolen, tabellen en veranderingen op het scherm, en wat het weglaat voor apps die zelf spreken. Het heeft de groepen **Items**, **Tekst en symbolen**, **Tabellen**, **Aankondigingen** en **Apps met eigen spraak**.

Hoe tekst wordt uitgesproken, zoals fonetische letters en het spraakwoordenboek, staat op het scherm **Spraak**. Zie [](#speech). Toetsenbordecho staat op het scherm **Typen**. Zie [](#typing).

De opdracht **Uitgebreidheidsniveau** opent dit scherm. Je kunt ook een item **Uitgebreidheidsniveau** toevoegen aan het SandFly-menu. Zie [](#commands).

### Items {#verbosity-items}

De groep **Items** bepaalt wat SandFly over elk item zegt:

- **Gebruikstips uitspreken**: zegt, na het beschrijven van een item, hoe je het gebruikt, zoals "Dubbeltik om te activeren". Standaard aan.
- **Elementtype uitspreken**: zegt het type van een item, zoals "Knop" of "Keuzevakje". Standaard aan.
- **Itemtype uitspreken zonder pauze**: voegt de naam en het type van een item samen met een spatie in plaats van een pauze. Standaard uit.
- **Uit te spreken elementtypen**: de typen die **Elementtype uitspreken** zegt, zoals **Knop**, **Link**, **Kop** en **Tabblad**. Het type van een item waarvan het type niet is aangevinkt, wordt niet uitgesproken; de naam, status en gebruikstip wel. **Andere typen** is voor typen die apps aan items geven en die niet in de lijst staan. Standaard zijn alle typen aangevinkt. Beschikbaar terwijl **Elementtype uitspreken** aan staat.
- **Acties beschikbaar**: voor een item met acties van de app, zoals Beantwoorden bij een chatbericht: **Geluid afspelen bij focus**, de standaardwaarde, **Geluid afspelen na spraak**, **Uitspreken** of **Uit**. **Uitspreken** zegt "Acties beschikbaar" na het item, zonder het geluid. Met **Geluid afspelen bij focus** of **Geluid afspelen na spraak** wordt "Acties beschikbaar" ook uitgesproken als het geluid niet wordt afgespeeld: met **Geluidsfeedback** uit, met het geluid uitgezet in **Afzonderlijke geluiden en trillingen**, of als het geluidsthema er geen bestand voor heeft. Dit werkt met **Gebruikstips uitspreken** aan of uit; met gebruikstips aan geeft de tip dan alleen het gebaar dat de acties toont, zoals "Gebruik tik met 2 vingers om acties te bekijken". Zie [](#sound-actions-available).
- **Invoegpunt uitspreken**: zegt waar de cursor staat wanneer een tekstveld invoerfocus krijgt of wordt geactiveerd: "Invoegpunt aan begin", "Invoegpunt aan einde" of "Invoegpunt vóór" het volgende woord of teken. In een wachtwoordveld wordt in plaats daarvan het tekennummer gezegd, zoals "Invoegpunt bij teken 3 van 8". Standaard uit.
- **Lijstinformatie uitspreken**: zegt lijstposities en lijstdetails. Standaard aan.
- **Raster- en tabelinformatie uitspreken**: zegt rijen en kolommen in rasters, tabellen en pagineringen die in rijen en kolommen zijn ingedeeld, zoals een map op een startscherm. Standaard aan. De instellingen van **Tabellen** gelden alleen terwijl dit aan staat. Zie [](#verbosity-tables).
- **Volgorde van itemgegevens**: de volgorde van de naam, de beschrijving, het type en de status van een item. Zie [](#verbosity-item-order).
- **Element-ID's voorlezen**: zegt de ID van knoppen zonder label. Standaard uit.
- **Alleen het cijfer uitspreken bij toetsen van het kiesblok**: leest de toetsen van het kiesvenster van de apps Telefoon van Samsung en Google, ook tijdens gesprekken, als alleen het cijfer, zoals "2" voor een toets met het label "2 ABC". Standaard uit.

#### Verander de volgorde van itemgegevens {#verbosity-item-order}

**Uitgebreidheidsniveau** > **Volgorde van itemgegevens** toont **Status**, **Naam**, **Beschrijving** en **Type** in de volgorde waarin SandFly ze uitspreekt. De standaardwaarde is **Status, naam, beschrijving, type**.

Om een detail te verplaatsen, doe je een van de volgende dingen:

- Tik op het detail en houd vast, en sleep het omhoog of omlaag. Met SandFly aan, dubbeltik je op het detail en houd je vast, en sleep je het.
- Gebruik de acties **Omhoog verplaatsen**, **Omlaag verplaatsen**, **Naar boven verplaatsen**, **Naar onder verplaatsen** en **Verplaatsen vóór…** van het detail. **Verplaatsen vóór…** vermeldt de andere details en verplaatst het detail direct vóór het detail dat je kiest.

SandFly kondigt de positie van het detail aan terwijl je het oppakt, verplaatst en neerzet.

De volgorde geldt ook voor rijen waarvan het keuzevakje of de schakelaar geen eigen tekst heeft, die SandFly als één bedieningselement voorleest met de tekst van de rij als naam, en voor knoppen en tabbladen waarvan het label een los item erbinnen is.

**Beschrijving** is de tekst van zo'n rij, knop of tabblad na de eerste tekst, zoals de samenvatting onder de titel van een instellingenrij; de eerste tekst is de naam. Met **Naam, status, beschrijving, type** wordt een instellingenschakelaar bijvoorbeeld voorgelezen als de titel, de status, de samenvatting en dan "schakelaar". Andere items, en items op webpagina's, worden voorgelezen met de beschrijving als deel van de naam.

### Tekst en symbolen {#verbosity-text}

De groep **Tekst en symbolen** bepaalt hoe tekst, interpunctie, hoofdletters en emoji worden uitgesproken:

- **Interpunctie en symbolen uitspreken**: **Alle** zegt elk leesteken en symbool. **De meeste** zegt de meeste symbolen, zoals & en @, maar laat gewone interpunctie, zoals komma's en apostroffen, aan de spraakengine over. **Sommige**, de standaardwaarde, laat interpunctie en symbolen aan de spraakengine over. **Geen** laat interpunctie en symbolen weg uit spraak, behalve een teken dat los wordt voorgelezen, zoals bij het verplaatsen per teken. Apostroffen en koppeltekens binnen woorden, scheidingstekens binnen getallen en interpunctie die een woord afsluit, worden aan de spraakengine overgelaten. **Meer informatie**, in de lijst, opent een webpagina over interpunctieniveaus.
- **Symbolen uitspreken die de betekenis veranderen**, getoond terwijl **Interpunctie en symbolen uitspreken** op **Geen** staat: laat deze aan de spraakengine over: een plus- of minteken direct voor een getal, graden-, procent-, promille- en valutatekens, en + − × ÷ = < > tussen getallen. Standaard uit.
- **LaTeX als wiskunde voorlezen**: leest LaTeX in tekst voor als wiskunde, zoals `$x^2$` als "x kwadraat". Standaard aan. Zie [](#reading-math).
- **Hoofdletters**: wat SandFly doet bij een hoofdletter: **Niets doen**, **Zeg 'hoofdletter'**, de standaardwaarde, **Toonhoogte wijzigen**, of **Geluid afspelen**. Met een andere keuze dan **Zeg 'hoofdletter'** stuurt SandFly een losse hoofdletter als kleine letter naar de spraakengine. **Laatst uitgesproken woordgroep spellen** geeft de toonhoogte of het geluid aan elke hoofdletter die het spelt, en niet aan de andere letters.
- **Emoji**, **Tel herhaalde emoji** en **Na emojinamen**: zie [](#verbosity-emoji).
- **Aantal herhaalde symbolen**: hoe vaak een symbool zich moet herhalen voordat SandFly het aantal zegt in plaats van elk symbool: **Uit**, **2 of meer**, **3 of meer**, **4 of meer**, de standaardwaarde, of **5 of meer**.
- **Tekstopmaak voorlezen** en **Opties voor tekstopmaak**: zie [](#verbosity-text-formatting).

De leesinstelling **Interpunctie en symbolen uitspreken** en de sneltoets **Interpunctieniveau doorlopen** veranderen het interpunctieniveau. Om symbolen te vervangen door je eigen woorden, gebruik je **Spraak** > **Symbolenwoordenboek**. Zie [](#speech-symbol-dictionary).

#### Emoji {#verbosity-emoji}

Sommige spraakengines lezen emoji slecht voor, gebruiken eigen namen, of lezen ze niet voor. **Uitgebreidheidsniveau** > **Emoji** bepaalt hoe SandFly ze uitspreekt:

- **Gelezen door spraakengine**: de standaardwaarde. De spraakengine krijgt de emoji zoals ze zijn.
- **Voorgelezen door SandFly**: vervangt elke emoji door zijn naam uit de Unicode CLDR, in de taal waarin de tekst wordt gesproken: de taal die de app markeert, die SandFly herkent of die je in SandFly kiest, als de spraakengine een stem voor die taal heeft; anders de taal van de spraakengine. Een huidskleur, een familie, een vlag of een keycap is één emoji met één naam. Emoji waarvoor SandFly geen naam heeft, worden aan de spraakengine overgelaten, en emoji zonder naam in de taal worden in het Engels uitgesproken.
- **Geen**: laat emoji weg, behalve in tekst die alleen uit emoji bestaat, zoals een reactieknop, die nog wel wordt benoemd.

Nog twee instellingen zijn afhankelijk van **Emoji**:

- **Tel herhaalde emoji**: met **Voorgelezen door SandFly** zegt een achter elkaar herhaalde emoji eenmaal met een aantal, zoals "3 grijnzend gezicht". Kies **Uit**, de standaardwaarde, of van **2 of meer** tot **6 of meer**.
- **Na emojinamen**: wat na elke emoji volgt. Niet beschikbaar bij **Geen**.
  - **Niets**: de standaardwaarde.
  - **"emoji" zeggen**: zegt "emoji" na elke emoji, zoals "grijnzend gezicht emoji".
  - **Een geluid afspelen**: speelt het geluid **Emoji** af na elke emoji, of eenmaal na emoji die naast elkaar staan. Emoji worden dan als afzonderlijke uitingen uitgesproken, los van de tekst eromheen. Een geluidsthema kan het geluid vervangen, en **Afzonderlijke geluiden en trillingen** kan het uitzetten. Zie [](#sound-events).

Met **Voorgelezen door SandFly** noemt verplaatsen per teken een hele emoji in één keer, en stopt verplaatsen per woord bij emoji. Met **Geen** slaat verplaatsen per woord emoji over. Kopiëren of spellen van de laatst uitgesproken zin geeft de emoji, niet hun namen.

De leesinstelling **Emoji** en de opdracht **Emoji** veranderen deze instelling. De stem en snelheid van emoji worden ingesteld bij **Spraak**. Zie [](#speech-emoji).

#### Tekstopmaak {#verbosity-text-formatting}

**Uitgebreidheidsniveau** > **Tekstopmaak voorlezen** kondigt veranderingen in tekstopmaak aan, zoals vet en cursief, terwijl SandFly tekst voorleest. Standaard uit.

**Uitgebreidheidsniveau** > **Opties voor tekstopmaak** is beschikbaar terwijl **Tekstopmaak voorlezen** aan staat. Dit heeft:

- **Aankondigingsstijl**: **Spraak en geluid**, de standaardwaarde, **Alleen spraak**, of **Alleen geluid**. Met spraak zegt SandFly aankondigingen zoals "begin vet, kop, einde vet".
- **Aankondigingen over tekstopmaak**: de opmaak om aan te kondigen. **Vet**, **Cursief**, **Onderstrepen**, **Doorhalen**, **Naam tekstkleur**, **Tekstgrootte** en **Lettertypefamilie** staan standaard aan. **Hexadecimale waarde van tekstkleur** staat standaard uit.

De leesinstelling en opdracht **Tekstopmaak voorlezen** zetten de instelling aan of uit. De opdracht **Tekstopmaak beschrijven**, in de groep **Lezen** van de opdrachten, beschrijft de opmaak van de tekst met focus.

### Tabellen {#verbosity-tables}

De groep **Tabellen** geldt alleen terwijl **Raster- en tabelinformatie uitspreken** aan staat:

- **Rij- en kolomnummers uitspreken**: zegt rij- en kolomnummers voor tabelcellen. Standaard aan. Zet dit uit om alleen benoemde koppen te horen.
- **Kolomkoppen voorlezen**: **Na celgegevens**, de standaardwaarde, zegt de inhoud van een cel, daarna de rij- en kolomkoppen of -nummers. **Vóór celgegevens** zegt de koppen of nummers eerst, met "Kolomkop" of "Kop van rij" voor een kopcel. Dit geldt ook voor rasters, zoals bij tabellen, dus een item in een raster met foto's zegt eerst zijn rij en kolom. **Niet voorlezen** laat kolomkoppen weg, en zegt kolomnummers alleen terwijl **Rij- en kolomnummers uitspreken** aan staat.

### Aankondigingen {#verbosity-announcements}

De groep **Aankondigingen** bepaalt wat SandFly zegt wanneer er iets verandert:

- **Vensternamen**: wanneer SandFly de naam van een venster zegt. **Altijd** zegt deze wanneer een venster opent en wanneer focus er vanuit een ander venster naartoe gaat, voordat het eerste item wordt genoemd. **Altijd, onderbroken door het eerste item**, de standaardwaarde, doet hetzelfde, maar het eerste item met focus in een nieuw venster stopt de naam. **Alleen als er een venster opengaat** zegt de naam niet wanneer focus naar een venster gaat. **Nooit** zegt geen vensternamen.
- **Vensternamen alleen bij wisselen van app**: een vensternaam wordt niet gezegd wanneer het venster van dezelfde app is als de laatste vensternaam, zoals bij het wisselen tussen de eigen schermen van een app.
- **Aantal lijstitems altijd uitspreken**: zegt welke items zichtbaar zijn na elke scroll. Standaard uit. Met dit uit zegt SandFly geen lijstpositie wanneer een lijst scrolt.
- **Nieuwe items in lijsten voorlezen**: de lijsten waarvan SandFly de nieuwe items voorleest zodra ze worden toegevoegd. Zie [](#reading-new-list-items).
- **Volledig opgeladen batterij melden**: eenmaal wanneer de batterij vol is terwijl de oplader is aangesloten, speelt **Geluid afspelen** het geluid **Volledig opgeladen** af en zegt **Uitspreken** "Batterij volledig opgeladen". Standaard **Uit**.
- **Opladen gestart of gestopt melden**: wanneer een oplader wordt aangesloten of losgekoppeld, speelt **Geluid afspelen** het geluid **Opladen gestart** of **Opladen gestopt** af, en zegt **Uitspreken**, de standaardwaarde, "Opladen gestart" of "Opladen gestopt" en het batterijniveau. Tijdens een gesprek wordt niets afgespeeld of gezegd.
- **Batterijniveau**: zegt het batterijniveau, of de batterij nu oplaadt of niet, elke keer dat het een veelvoud van 5% of 10% bereikt, elke 15 minuten, 30 minuten of uur, of, met **Bij gekozen niveaus**, elke keer dat het een van de niveaus bereikt die zijn gekozen in **Aan te kondigen batterijniveaus**. Er wordt niets gezegd terwijl het scherm uit is: een niveau dat is bereikt of een interval dat is verstreken terwijl het scherm uit was, wordt gezegd wanneer het scherm aangaat. Standaard uit.
- **Aan te kondigen batterijniveaus**: getoond terwijl **Batterijniveau** op **Bij gekozen niveaus** staat. De niveaus, van 5% tot 95% in stappen van 5%, waarop het batterijniveau wordt gezegd, bij het leeglopen en tijdens het opladen. Standaard is er geen gekozen.
- **Stem voor batterijniveau**: de stem voor **Batterijniveau**: **Stem voor meldingen**, **SandFly's stem**, de standaardwaarde, of een stemprofiel. Zie [](#notifications-voice).
- **Beller aankondigen**: hoe vaak SandFly de beller zegt wanneer een telefoongesprek of een gesprek van een app, zoals een WhatsApp-gesprek, begint over te gaan. **Eén keer**, de standaardwaarde, zegt de beller wanneer de gespreksmelding binnenkomt. **Twee keer**, **Drie keer**, **Vier keer** en **Vijf keer** zeggen de beller in totaal zo vaak, de gespreksmelding meegerekend. **Herhalen tijdens overgaan** zegt de beller opnieuw zolang het gesprek overgaat. Herhalingen volgen elkaar met 5 seconden tussenruimte op, na lopende spraak, en stoppen wanneer het gesprek wordt beantwoord, geweigerd of eindigt. Voor de gesprekken van apps hebben herhalingen toegang tot meldingen voor SandFly nodig. Zie [](#notifications-access). **Uit** laat de gespreksmelding ongelezen, en de opdracht **Beller uitspreken** zegt de beller op verzoek. Zie [](#commands-calls).
- **Stem voor beller**: de stem die de beller zegt: **SandFly's stem**, de standaardwaarde, of een stemprofiel. Dit geldt voor de aankondiging wanneer de gespreksmelding binnenkomt, voor de herhalingen terwijl het gesprek overgaat en voor de opdracht **Beller uitspreken**. Spraak die uit of gedempt is, het spraakfilter, het woordenboek en de spraakgeschiedenis gelden. Met **SandFly's stem**, terwijl het profiel een melding voorleest, en wanneer het het profiel is waarmee SandFly spreekt, wordt **Beller uitspreken** uitgesproken met de stem die is ingesteld in **Spraak** > **Stem voor feedback van opdrachten en tekstbewerking**, en de aankondiging en de herhalingen met de stem van SandFly. **Audiokanaal voor beller** geldt bij elke stem. Zie [](#speech-voice-profiles) en [](#speech-command-feedback).
- **Audiokanaal voor beller**: het volume waarop de beller wordt gezegd, met de stem van SandFly en met een stemprofiel: **Zelfde als SandFly-audiokanaal**, de standaardwaarde, of het toegankelijkheids-, media- of belvolume. Met het belvolume hoor je de beller even luid als de beltoon, ook met spraak zacht ingesteld; Android kan het dempen terwijl de telefoon op stil of trillen staat. Dit geldt ook wanneer de stem van SandFly de beller zegt in plaats van het profiel, zoals wanneer het profiel een melding voorleest of niet op tijd start. Tijdens een gesprek, ook bij **Beller uitspreken** en een gespreksmelding die tijdens een gesprek binnenkomt, wordt de beller gezegd op **SandFly-audiokanaal**.
- **Gespreksduur melden**: wanneer een telefoongesprek eindigt, zegt hoelang het duurde, vanaf het moment dat het gesprek werd opgenomen of gebeld. Gesprekken die niet zijn opgenomen worden niet aangekondigd. Standaard uit.
- **Melden wanneer het toetsenbord wordt getoond of verborgen**: **Geluid afspelen** speelt de geluiden **Toetsenbord geopend** en **Toetsenbord gesloten** af; **Uitspreken**, de standaardwaarde, zegt de naam van het toetsenbord met "wordt getoond", of "Toetsenbord verborgen".
- **Getoond toetsenbord onderbreekt spraak**: de naam van het toetsenbord met "wordt getoond" onderbreekt lopende spraak, zoals de beschrijving van het tekstveld waarop je net hebt gedubbeltikt, in plaats van erna te worden gezegd. "Toetsenbord verborgen" verandert niet. Beschikbaar met **Melden wanneer het toetsenbord wordt getoond of verborgen** op **Uitspreken** of **Geluid afspelen en uitspreken**. Standaard uit.
- **Slepen en neerzetten melden**: wanneer een app een sleepactie start, neerzet of annuleert, speelt **Geluid afspelen** het geluid **Slepen gestart**, **Gesleept item neergezet** of **Slepen geannuleerd** af, en zegt **Uitspreken**, de standaardwaarde, "Slepen gestart", "Gesleept item neergezet" of "Slepen geannuleerd". Alleen apps die slepen en neerzetten van Android gebruiken melden dit, vanaf Android 12L.
- **Browsemodus aan of uit melden**: wanneer browsemodus aan- of uitgaat, door **Slimme browsemodus**, door **Browsemodus aan- of uitzetten** en wanneer Escape het bewerken van een tekstveld of het gebruik van een bedieningselement in webinhoud stopt. **Geluid afspelen** speelt de geluiden **Browsemodus aan** en **Browsemodus uit** af; **Uitspreken**, de standaardwaarde, zegt "Browsemodus aan" en "Browsemodus uit". Zie [](#keyboards-browse-mode).
- **Scherm aan en uit**: wat SandFly zegt wanneer het scherm uit- of aangaat en wanneer de telefoon wordt ontgrendeld. Zie [](#verbosity-screen-on-off).
- **Tijdnotatie**: **Tijdsindeling van apparaat gebruiken**, de standaardwaarde, **12-uurs** of **24-uurs**, voor de tijd die SandFly zegt.
- **Seconden in de tijd opnemen**: standaard uit.
- **Seconden opnemen als het scherm aangaat**: met **Seconden in de tijd opnemen** aan, neemt de seconden op in de tijd die wordt gezegd wanneer het scherm aangaat. Standaard aan.
- **Status voorlezen**: de items van de opdracht **Status uitspreken**. Zie [](#verbosity-status-readout).

**Volledig opgeladen batterij melden**, **Opladen gestart of gestopt melden**, **Melden wanneer het toetsenbord wordt getoond of verborgen**, **Slepen en neerzetten melden** en **Browsemodus aan of uit melden** hebben ook **Geluid afspelen en uitspreken**, dat het geluid afspeelt en de aankondiging uitspreekt. Met **Geluid afspelen** wordt de aankondiging ook uitgesproken als het geluid ervan niet wordt afgespeeld: met **Geluidsfeedback** uit, met het geluid uitgezet in **Afzonderlijke geluiden en trillingen**, of als het geluidsthema er geen bestand voor heeft.

Onder **Huidige datum en tijd voorlezen** staan de instellingen van de opdracht met die naam:

- **Tekst vóór de tijd** en **Tekst na de tijd**: tekst die SandFly vóór en na de tijd en datum zegt, zoals "Het is". Standaard leeg.
- **Geluid**: het geluid dat met de tijd en datum wordt afgespeeld: **Geen**, de standaardwaarde, of een van de geluiden in **Geluid en trillen** > **Afzonderlijke geluiden en trillingen**. Een geluid kiezen speelt het af. Het geluidsthema en de schakelaar van het geluid daar gelden.

#### Scherm aan en uit {#verbosity-screen-on-off}

**Uitgebreidheidsniveau** > **Scherm aan en uit** heeft drie groepen: **Wanneer het scherm wordt uitgeschakeld**, **Wanneer het scherm wordt ingeschakeld**, en **Wanneer de telefoon wordt ontgrendeld**. Op een flip-telefoon telt het wekken van het buitenscherm als het aangaan van het scherm, en het daarna direct openen van de telefoon zegt dit niet opnieuw. Elke groep heeft dezelfde items, behalve de eerste items en **App-widgets**:

- **Scherm uit**: alleen in **Wanneer het scherm wordt uitgeschakeld**. **Geluid afspelen** speelt het geluid **Scherm uit** af; **Uitspreken**, de standaardwaarde, zegt "Scherm uit".
- **Belmodus**: alleen in **Wanneer het scherm wordt uitgeschakeld**. Zegt wanneer de beltoon op trillen of stil staat. Standaard aan.
- **Apparaat ontgrendeld**: alleen in **Wanneer de telefoon wordt ontgrendeld**. **Geluid afspelen** speelt het geluid **Ontgrendelen** af, dat alleen een geluidsthema levert; **Uitspreken**, de standaardwaarde, zegt "Apparaat ontgrendeld".
- **Tijd**: standaard aan wanneer het scherm aangaat, uit voor de andere twee.
- **Aantal meldingen**: standaard aan wanneer het scherm aangaat, uit voor de andere twee.
- **Batterij**: **Uit**, de standaardwaarde, **Altijd**, of **Alleen tijdens opladen**.
- **Batterij bijna leeg**: zegt het batterijniveau wanneer dit onder een niveau komt: **Uit**, de standaardwaarde, of **Onder 10%**, **Onder 15%**, **Onder 20%**, **Onder 30%** of **Onder 50%**.
- **Verborgen scherm**: alleen wanneer het scherm is verborgen. Standaard uit. Zie [](#display).
- **Wi-Fi**: netwerknaam en signaalsterkte. Standaard uit.
- **Mobiel netwerk**: provider, netwerktype, en signaalsterkte. Standaard uit.
- **Belsignaal en Niet storen**: alleen wanneer de beltoon niet op bellen staat, of niet storen aan staat. Standaard uit.
- **Vliegtuigmodus**: alleen wanneer vliegtuigmodus aan staat. Standaard uit.
- **App-widgets**: alleen in **Wanneer het scherm wordt ingeschakeld**, na de andere items, ook op het vergrendelscherm. Leest de widgets die zijn gekozen in **Uitgebreidheidsniveau** > **Status voorlezen** > **Widgets in Status voorlezen**, elk met zijn naam, met de tekst die zijn app er als laatste in zette; SandFly kan de app de widget niet laten bijwerken. Wanneer een widget een lijst heeft die zijn app laadt, worden de widgets na de rest van de aankondiging voorgelezen, binnen 2,5 seconden. Standaard uit. Zie [](#reading-app-widgets).

**Scherm uit** en **Apparaat ontgrendeld** hebben ook **Geluid afspelen en uitspreken**, dat het geluid afspeelt en "Scherm uit" of "Apparaat ontgrendeld" zegt. Met **Geluid afspelen** voor **Scherm uit** of **Apparaat ontgrendeld** wordt "Scherm uit" of "Apparaat ontgrendeld" ook uitgesproken als het geluid niet wordt afgespeeld: met **Geluidsfeedback** uit, met het geluid uitgezet in **Afzonderlijke geluiden en trillingen**, of als het geluidsthema er geen bestand voor heeft.

**Uitspreken tijdens het afspelen van media**, boven de groepen, spreekt de aankondigingen bij scherm uit en ontgrendelen uit terwijl media worden afgespeeld. Standaard uit. De aankondiging bij scherm aan wordt altijd uitgesproken tijdens het afspelen van media.

#### Status voorlezen {#verbosity-status-readout}

**Uitgebreidheidsniveau** > **Status voorlezen** toont de items die de opdracht **Status uitspreken** zegt, in volgorde: **Tijd**, **Dag van de week**, **Datum**, **Weeknummer**, **Batterij**, **Wi-Fi**, **Mobiel netwerk**, **Datanetwerk**, **Belsignaal en Niet storen**, **Vliegtuigmodus**, **Verborgen scherm** en **App-widgets**. **Dag van de week**, **Datum**, **Weeknummer**, **Datanetwerk** en **App-widgets** staan standaard uit; de andere staan aan. **Weeknummer** volgt de weekregels van de taal en regio van het apparaat, zoals ISO-weken in het grootste deel van Europa. **Datanetwerk** noemt het netwerk waarover Android data verstuurt, zoals "Data via mobiele data" terwijl wifi ook verbonden is; via een VPN het netwerk eronder. Items in hun gewone staat, zoals de beltoon wanneer deze overgaat, worden weggelaten.

**App-widgets** leest de widgets voor die zijn toegevoegd in **App-widgets** in de instellingen van SandFly, elk met zijn naam, zoals "Bus: 12:05". Terwijl dit aan staat, of **App-widgets** in **Scherm aan en uit** > **Wanneer het scherm wordt ingeschakeld** aan staat, kiest **Widgets in Status voorlezen**, direct eronder, welke widgets beide voorlezen; alle widgets zijn gekozen tot je dit wijzigt. **Status uitspreken** wacht op de widgets, tot 2,5 seconden voor widgets met lijsten die hun app laadt. Zie [](#reading-app-widgets).

- Om een item uit of aan te zetten, kies je het.
- Om de volgorde te wijzigen, gebruik je de acties **Omhoog verplaatsen**, **Omlaag verplaatsen**, **Naar boven verplaatsen**, **Naar onder verplaatsen** en **Verplaatsen vóór…** van een item. **Verplaatsen vóór…** vermeldt de andere items en verplaatst het item direct vóór het item dat je kiest.

**Status voorlezen** staat niet op tv's.

### Apps met eigen spraak {#verbosity-own-speech}

Sommige apps en toetsenborden spreken zelf, zoals een assistent die zijn antwoord uitspreekt terwijl hij toegankelijkheidsfocus naar elk nieuw stuk tekst verplaatst, of een toetsenbord dat zijn toetsen uitspreekt. De groep **Apps met eigen spraak** laat SandFly-spraak daarvoor weg, zodat dezelfde tekst niet twee keer wordt uitgesproken. Alleen spraak wordt weggelaten: focus verplaatst nog steeds, en geluiden en trillingen spelen nog steeds. SandFly-schermen worden altijd uitgesproken.

- **Alleen door de gebruiker verplaatste focus uitspreken**: **Uit**, de standaardwaarde, **In alle apps**, of **In gekozen apps**. Terwijl dit geldt, spreekt SandFly focus uit die je verplaatst met aanraking, gebaren, toetsen, een brailleleesregel, opdrachten of macro's. Het spreekt geen focus uit die de app of een script verplaatst, aankondigingen, veranderingen in live-gebieden, vensternamen of aankondigingen van venstertwisselingen. Focus die SandFly verplaatst na een venstertwisseling, na een scroll, of om invoerfocus te volgen, telt als door de app verplaatst.
- **Gekozen apps**: de apps voor **In gekozen apps**. Alleen beschikbaar terwijl **Alleen door de gebruiker verplaatste focus uitspreken** op **In gekozen apps** staat. Kies **App toevoegen** om er een toe te voegen, en kies een app om deze te verwijderen.
- **Alleen door de gebruiker verplaatste focus uitspreken terwijl een assistent of gesprek audio afspeelt**: doet hetzelfde in alle apps terwijl een andere app audio afspeelt als assistent of gesprek, en terwijl een assistentvenster wordt getoond, zoals Gemini boven een app of het vergrendelscherm. Een scherm van de standaardassistent-app, zoals Gemini in de Google-app, telt boven het vergrendelscherm, en ontgrendeld alleen terwijl het het actieve venster is en een app audio opneemt. De meldingen bij scherm aan en ontgrendelen worden dan ook weggelaten, en spraak stopt wanneer een assistentvenster opent. Focus die je verplaatst wordt nog steeds uitgesproken. Standaard uit.
- **Toetsenborden met eigen spraak**: terwijl een toetsenbord in deze lijst wordt getoond, spreekt SandFly zijn toetsen, de getypte of verwijderde tekst, of de cursor die in het bewerkbare veld verplaatst, niet uit. Gebaren en opdrachten werken nog steeds, en het verplaatsen door tekst met leesinstellingen wordt nog steeds uitgesproken. Kies **Toetsenbord toevoegen** om er een toe te voegen.

SandFly spreekt nooit de aankondigingen, veranderingen in live-gebieden, venstertwisselingen, toasts of meldingen uit van com.oplus.viewtalk, een toegankelijkheidsservice op realme- en OPPO-telefoons die afbeeldingsbeschrijvingen stuurt zoals "Afbeelding kan … bevatten".

De leesinstelling **Alleen door de gebruiker verplaatste focus uitspreken** verandert de eerste instelling. De opdracht hiervan zet de instelling uit, of weer aan met **In gekozen apps** wanneer er gekozen apps zijn en anders **In alle apps**. De leesinstelling staat niet standaard in de leesinstellingen. Zie [](#commands).
