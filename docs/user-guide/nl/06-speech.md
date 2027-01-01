## Spraak {#speech}

Het scherm **Spraak** in de instellingen van SandFly bepaalt de spraakengine, stem, snelheid, toonhoogte en volume, stemprofielen, talen, uitspraak en wat spraak stopt. Het heeft de groepen **Stem**, **Talen**, **Uitspraak**, **Spraak stoppen** en **Andere apps**.

Waar spraak wordt afgespeeld, het volume waarop, het verlagen van ander geluid en **Audio met lage latentie** staan op het scherm **Audio-uitvoer**. Zie [](#sound). Wat SandFly over elk item zegt, zoals gebruikstips, interpunctie en emoji, staat op het scherm **Uitgebreidheidsniveau**. Zie [](#verbosity).

### Kies een spraakengine {#speech-engine}

SandFly gebruikt zijn eigen instelling voor de spraakengine, los van de standaardengine van Android.

1. Ga naar **Spraak** > **Tekst-naar-spraak-engine**.
2. Kies een geïnstalleerde engine, of **Systeemstandaard** om de engine te gebruiken die in Android is ingesteld.

**Taal** en **Stem**, onder **Tekst-naar-spraak-engine**, stellen de taal en stem van **SandFly-standaard** in:

- **Taal**: **Standaard**, of een van de talen van de engine.
- **Stem**: **Standaard**, of een van de stemmen van de engine in de gekozen taal. Een stem kiezen terwijl **Taal** op **Standaard** staat, zet **Taal** ook op de taal van de stem.

Beide lijsten tonen "Laden" terwijl SandFly de engine start om de talen en stemmen ervan te vermelden. Een andere engine kiezen zet beide op **Standaard**. Met beide op **Standaard** spreekt SandFly in de taal die in Android voor de engine is ingesteld, of anders in de systeemtaal. Tekst in andere talen wisselt nog steeds van taal, en talen met een stem in **Stemmen per taal** gebruiken die stem. Zie [](#speech-voices-by-language).

**Spraak** > **Tekst-naar-spraak-instellingen van systeem** opent de tekst-naar-spraak-instellingen van Android, waar je stemmen kunt installeren en de standaardengine van het systeem kunt instellen. Deze staat niet op tv's.

De leesinstelling **Spraakmotor** wisselt tussen de geïnstalleerde engines wanneer je omhoog of omlaag swipet. Deze wijzigt de engine van **SandFly-standaard** en zet **Taal** en **Stem** op **Standaard**, dus is deze niet beschikbaar terwijl een stemprofiel in gebruik is. Deze staat niet standaard in de leesinstellingen. Om hem toe te voegen, ga je naar **Leesinstellingen**. Zie [](#commands).

Sommige engines spelen hun audio zelf af, zoals engines die tekst doorgeven aan andere engines. SandFly herkent deze en speelt hun spraak op de gewone manier af in plaats van via **Audio met lage latentie**. Auto TTS, Smart TTS en Easy Voice spreken altijd op de gewone manier.

### Verander de spreeksnelheid, toonhoogte en volume {#speech-rate}

De schuifregelaars in de groep **Stem** bepalen de spraak van **SandFly-standaard**. Ze zijn alleen beschikbaar terwijl SandFly aan staat.

- **Spreeksnelheid**: van 10% tot 600%. De standaardwaarde is 100%.
- **Toonhoogte van spraak**: van 20% tot 200%. De standaardwaarde is 100%.
- **Spraakvolume**: van 1 tot 100. De standaardwaarde is 100.

**Stapgrootte spreeksnelheid**, onder **Spreeksnelheid**, stelt in hoeveel de snelheid per keer verandert met de schuifregelaars **Spreeksnelheid** van dit scherm en van stemprofielen, de leesinstelling **Spreeksnelheid** en de opdrachten voor de spreeksnelheid. **10% van de snelheid**, de standaardwaarde, verandert de gebruikte snelheid met een tiende ervan. **1%**, **2%**, **5%**, **10%** en **20%** gaan naar het volgende veelvoud van die stap, zoals van 133% naar 135% met **5%**.

**Spraakversnelling**, onder **Stapgrootte spreeksnelheid**, maakt spraak 1,25 tot 6 keer zo snel als de spreeksnelheid, bij dezelfde toonhoogte. De standaardwaarde is **Uit**. Met **Audio-uitvoer** > **Audio met lage latentie** aan versnelt SandFly de audio van de engine tijdens het afspelen, tot maximaal 6 keer de snelheid van de engine. Spraak die op de gewone manier wordt afgespeeld, zoals tijdens een gesprek, terwijl de microfoon in gebruik is of met **Audio met lage latentie** uit, wordt naar de engine gestuurd met de spreeksnelheid maal de versnelling, tot de hoogste snelheid van de engine: 400% voor de spraakengine van Google en 600% voor andere engines.

Op Android 11 en hoger, als de engine van **SandFly-standaard** de spraakengine van Google is, vraagt **Nieuwer stemmodel van Google behouden** Google om te synthetiseren met maximaal twee keer de normale snelheid en bij normale toonhoogte. SandFly past de gekozen snelheid en toonhoogte toe tijdens het afspelen. De schakelaar staat standaard uit, zodat Google de gekozen snelheid en toonhoogte rechtstreeks ontvangt. Met de schakelaar aan speelt SandFly de spraak van Google af, ook als **Audio met lage latentie** uit staat.

**Spraakinstellingen resetten**, onder **Spraakvolume**, zet de spreeksnelheid, toonhoogte en het volume op 100%, zet **Spraakversnelling** uit en zet de gebruikte stem op **SandFly-standaard**, na een bevestiging. Het verandert geen stemprofielen, stemmen per taal, of de spraakengine, taal en stem.

Terwijl een stemprofiel in gebruik is, toont het item **Stemprofielen** "In gebruik:" en de naam van het profiel, en veranderen deze schuifregelaars niet hoe het klinkt. Het wijzigen van de snelheid of toonhoogte met opdrachten of leesinstellingen wijzigt dan het profiel dat in gebruik is. Zie [](#speech-voice-profiles).

Je kunt spraak ook wijzigen zonder de instellingen te openen:

- De leesinstelling **Spreeksnelheid**, die standaard in de leesinstellingen staat: swipe omhoog of omlaag om de snelheid te wijzigen.
- De opdrachten **Spreeksnelheid verhogen**, **Spreeksnelheid verlagen**, **Spreektoonhoogte verhogen** en **Spreektoonhoogte verlagen**, voor gebaren, sneltoetsen en menu's.
- De opdrachten **Spraakvolume verhogen**, **Spraakvolume verlagen** en **Spreeksnelheid en toonhoogte resetten**, in de groep **Spraak** van de opdrachten, die standaard sneltoetsen hebben. Zie [](#appendix-keyboard-shortcuts).

Om te kiezen of spraak wordt afgespeeld op het toegankelijkheids-, media-, bel- of gespreksvolume, zie [](#sound-speech-volume). Om het spraakvolume te wijzigen met de volumetoetsen, zie [](#buttons-speech-volume).

### Spraak vóór de eerste ontgrendeling {#speech-before-first-unlock}

Nadat het apparaat is opgestart, tot je het voor het eerst ontgrendelt, voert Android alleen de spraakengines uit die direct opstarten ondersteunen, zoals de engine die bij het apparaat is geleverd. Als **Tekst-naar-spraak-engine** daar niet bij hoort, gebruikt SandFly tot de eerste ontgrendeling een andere geïnstalleerde engine.

**Spraak** > **Vóór eerste ontgrendeling** stelt de spraak in die tot de eerste ontgrendeling wordt gebruikt:

- **Tekst-naar-spraak-engine**: een van de engines die vóór de eerste ontgrendeling kunnen draaien.
- **Spreeksnelheid**: van 10% tot 600%.
- **Toonhoogte van spraak**: van 20% tot 200%.
- **Spraakvolume**: van 1% tot 100%.

Elke instelling begint met **Zelfde als** en de naam van de instelling op het scherm **Spraak**, zoals **Zelfde als Spreeksnelheid**. Dat is de standaardwaarde, en gebruikt de instelling op het scherm **Spraak** of van het stemprofiel in gebruik. De andere keuzes gelden boven het stemprofiel in gebruik. Stemeffecten zijn dezelfde als na de eerste ontgrendeling.

Wanneer je het apparaat ontgrendelt, wisselt SandFly naar de gewone engine, snelheid, toonhoogte en het gewone volume. De opdrachten en leesinstellingen voor spreeksnelheid en toonhoogte wijzigen de gewone instellingen, niet deze.

### Herhaal de laatste zin langzamer {#speech-repeat-slower}

De opdracht **Laatst uitgesproken woordgroep langzamer herhalen**, in de groep **Lezen** van de opdrachten, zegt de laatst uitgesproken zin nog eens, langzamer, met dezelfde stem. De spreeksnelheid verandert niet, dus het volgende item wordt op de gewone snelheid uitgesproken.

**Spraak** > **Langzamer herhalen met** bepaalt hoeveel langzamer: 5%, 10%, 15%, 20%, 25%, 30%, 40% of 50%. De standaardwaarde is 15%.

Om de opdracht te gebruiken, wijs je hem toe aan een gebaar of sneltoets, of voeg je hem toe aan een menu. Zie [](#commands).

### Spreeksnelheid bij spellen {#speech-spelling-rate}

**Spraak** > **Spreeksnelheid bij spellen**, in de groep **Stem**, stelt de snelheid in van **Laatst uitgesproken woordgroep spellen** en **Wachtwoordveld spellen**, als percentage van de spreeksnelheid: 25%, 50%, 60%, 70%, 80%, 90%, 100%, 125%, 150% of 200%. De standaardwaarde is 100%. Lezen per teken verandert niet.

### Stemprofielen {#speech-voice-profiles}

Een stemprofiel is een set spraakinstellingen die je in één keer kunt wisselen: een spraakengine, taal, stem, volume, snelheid, toonhoogte, stemeffecten en **Stuur lange tekst zin voor zin**. Zo kan het ene profiel een andere engine gebruiken om lange tekst voor te lezen, terwijl **SandFly-standaard** snel blijft.

**SandFly-standaard** staat altijd in de lijst. Het gebruikt de instellingen van het scherm **Spraak**. Terwijl een profiel in gebruik is, gebruikt alle spraak de engine en stem van het profiel, dus SandFly wisselt dan niet van taal of dialect, behalve voor talen die een eigen stem hebben in **Stemmen per taal**. Zie [](#speech-voices-by-language).

Stemprofielen worden ook gebruikt voor emoji, getallen en talen: zie [](#speech-emoji), [](#speech-numbers) en [](#speech-voices-by-language).

#### Voeg een stemprofiel toe {#speech-add-voice-profile}

1. Ga naar **Spraak** > **Stemprofielen**.
2. Kies **Stemprofiel toevoegen**.
3. Voer een naam in, of laat het veld leeg om de voorgestelde naam te gebruiken, zoals "Stemprofiel 1". Kies **OK**.

SandFly opent de instellingen van het nieuwe profiel. Een nieuw profiel begint met het spraakvolume, de snelheid, de toonhoogte, de stemeffecten en **Stuur lange tekst zin voor zin** van **SandFly-standaard**, en met de taal en stem ervan als het profiel dezelfde engine gebruikt.

#### Instellingen van stemprofiel {#speech-voice-profile-settings}

Om een profiel te wijzigen, ga je naar **Spraak** > **Stemprofielen** en kies je het profiel.

- **Naam**: hernoemt het profiel.
- **Tekst-naar-spraak-engine**: de engine van het profiel. Een engine die niet meer is geïnstalleerd, staat vermeld met "niet geïnstalleerd".
- **Taal** en **Stem**: zoals op het scherm **Spraak**, voor dit profiel.
- **Spraakvolume**, **Spreeksnelheid**, **Spraakversnelling** en **Toonhoogte van spraak**: zoals op het scherm **Spraak**, voor dit profiel.
- **Voorbeeld afspelen**: spreekt een voorbeeldzin uit met de engine, stem, het volume, de snelheid, toonhoogte en stemeffecten die hier zijn ingesteld, in de taal van het profiel als SandFly de zin in die taal heeft. "Voorbeeld niet afgespeeld" betekent dat de engine niet is gestart of een fout heeft teruggegeven.
- **Stemeffecten**: de stemeffecten van dit profiel. Zie [](#voice-effects). Niet op horloges.
- **Stuur lange tekst zin voor zin**: zoals op het scherm **Spraak**, voor dit profiel. Zie [](#speech-pronunciation).
- **Nieuwer stemmodel van Google behouden**: zoals op het scherm **Spraak**, voor dit profiel. Getoond als de engine van het profiel de spraakengine van Google is, op Android 11 en hoger. Standaard uit.
- **Engine gestart houden**: houdt de engine van dit profiel actief terwijl een andere engine in gebruik is en het scherm aan staat, zodat wisselen naar het profiel niet wacht tot de engine start. Elke engine die gestart blijft, draait als een eigen proces. Standaard uit.
- **Omhoog verplaatsen** en **Omlaag verplaatsen**: alleen op horloges. Op telefoons verplaats je profielen in de lijst.
- **Stemprofiel verwijderen**: verwijdert het profiel na bevestiging.

#### Wissel stemprofiel {#speech-switch-voice-profile}

- **Spraak** > **Stemprofielen** > **Stemprofiel in gebruik**: kies **SandFly-standaard** of een profiel.
- De leesinstelling **Stemprofiel**: swipe omhoog of omlaag om door **SandFly-standaard** en de profielen te gaan, in de volgorde van het scherm **Stemprofielen**. Deze staat niet standaard in de leesinstellingen. Om hem toe te voegen, ga je naar **Leesinstellingen**.
- De opdrachten **Kies stemprofiel**, **Volgende stemprofiel** en **Vorig stemprofiel**, in de groep **Spraak** van de opdrachten.
- Zodra je een profiel hebt, heeft de groep **Stemprofielen** van de opdrachten een opdracht **Stemprofiel … gebruiken** voor **SandFly-standaard** en voor elk profiel, voor gebaren, sneltoetsen en menu's.

Je kunt ook een item **Stemprofiel** toevoegen aan het SandFly-menu. Zie [](#commands).

#### Volgorde, hernoemen en verwijderen van stemprofielen {#speech-manage-voice-profiles}

Op het scherm **Stemprofielen**:

- Om een profiel te verplaatsen, tik je erop en houd je vast, en sleep je het omhoog of omlaag, of gebruik je de acties **Omhoog verplaatsen** en **Omlaag verplaatsen**. SandFly kondigt aan boven of onder welk profiel het is verplaatst.
- Om een profiel te hernoemen of te verwijderen, gebruik je de acties **Hernoemen** en **Verwijderen**, of tik je op het profiel en houd je vast om een menu met deze opties te openen.

**Engine van het vorige stemprofiel gestart houden**, op het scherm **Stemprofielen**, houdt de engine van het profiel dat vóór het huidige werd gebruikt actief terwijl het scherm aan staat, zodat terugwisselen niet wacht tot de engine start. Standaard uit.

### Emojistem en -snelheid {#speech-emoji}

Twee instellingen in de groep **Stem** veranderen hoe emoji klinken:

- **Emoji-stem**: **Zelfde als spraak**, de standaardwaarde, of een stemprofiel om emoji mee uit te spreken.
- **Spraaksnelheid voor emoji**: de snelheid van emoji als percentage van de spreeksnelheid, van 50% tot 300%. De standaardwaarde is 100%.

Ze gelden zowel wanneer de spraakengine de emoji voorleest als wanneer SandFly ze vervangt door hun namen. Of emoji worden voorgelezen, en hoe, wordt ingesteld bij **Uitgebreidheidsniveau** > **Emoji**. Zie [](#verbosity-emoji).

### Stem voor getallen {#speech-numbers}

**Spraak** > **Stem voor getallen** stelt een stemprofiel in voor getallen in westerse cijfers, zoals "2", "2:30", "1,000.5", "10-20" of "2 PM", in tekst die met een andere stem wordt uitgesproken, zoals Bengaalse of Hindi tekst met een eigen stem in **Stemmen per taal**. **Zelfde als spraak**, de standaardwaarde, spreekt getallen uit met de stem van de tekst eromheen.

Met een gekozen stemprofiel wordt elk getal in tekst die met een andere stem wordt uitgesproken, als afzonderlijke uiting uitgesproken met de stem van het profiel. Getallen in tekst die met de stem van het profiel wordt uitgesproken, blijven in de tekst. Een getal omvat de leestekens tussen de cijfers (`:` `.` `,` `-` `/`), een `+` ervoor, een `%` erna, en AM of PM erna. Cijfers die deel zijn van een woord, zoals "mp3", zijn geen getallen. Zie [](#speech-voices-by-language).

### Stem voor feedback van opdrachten en tekstbewerking {#speech-command-feedback}

**Spraak** > **Stem voor feedback van opdrachten en tekstbewerking** stelt de stem in die zegt wat een opdracht of een tekstbewerking deed. Dit omvat de antwoorden van opdrachten, zoals de tijd en datum, het batterijniveau, de status en de titel van het venster, en het resultaat van kopiëren, knippen en plakken. Het omvat geen spraakopdrachten, de vragen en antwoorden van de AI, of de spraak van macro's. **SandFly's stem**, de standaardwaarde, zegt ze zoals altijd. Een stemprofiel zegt ze in plaats daarvan met de stem van dat profiel. Zie [](#speech-voice-profiles).

Spraak die uit of gedempt is, het spraakfilter en herschrijvingen door scripts, het uitspraakwoordenboek en de spraakgeschiedenis gelden zoals voor alle spraak, dus **Laatst uitgesproken woordgroep herhalen** herhaalt deze teksten ook. Een aanraking, gebaar of toets die de spraak van SandFly stopt, stopt ook deze stem, en alleen wat die zegt. Terwijl het profiel een melding voorleest, zegt de eigen stem van SandFly de tekst, zodat de melding niet wordt afgebroken. De opdrachten die tekst kopiëren, plakken of selecteren, stoppen een melding die een stemprofiel voorleest niet, zoals andere gebaren en sneltoetsen wel doen, zodat de melding doorgaat.

**Feedback van opdrachten over de spraak van SandFly voorlezen** is beschikbaar terwijl een stemprofiel is gekozen. Met dit uit wacht de feedback in de spraakwachtrij van SandFly. Met dit aan wordt de feedback meteen uitgesproken, over wat SandFly zegt. Standaard uit.

**Feedback van commando's in wachtrij** stelt in wat er gebeurt wanneer je een opdracht geeft terwijl het antwoord op een opdracht nog wordt uitgesproken, zoals de tijd en datum, en dan het batterijniveau. Aan, de standaardwaarde: het nieuwe antwoord wacht op het vorige. Uit: het vervangt het vorige, zodat je het laatste antwoord meteen hoort. Alleen het antwoord van een opdracht wordt vervangen: de spraak en de meldingen eromheen gaan door. Dit geldt voor de stem van SandFly en voor een stemprofiel, ook met **Feedback van opdrachten over de spraak van SandFly voorlezen** aan, waarbij het nieuwe antwoord het vorige in het profiel stopt en de spraak van SandFly niet wordt afgebroken. Dit omvat ook een nieuw antwoord dat met de stem van SandFly wordt uitgesproken, zoals terwijl het profiel een melding voorleest. Meldingen hebben een eigen instelling, **Meldingen** > **Wanneer een andere melding wordt voorgelezen**.

Als de engine van het stemprofiel niet binnen 2 seconden start, zegt de eigen stem van SandFly de tekst. Met **Feedback van opdrachten over de spraak van SandFly voorlezen** aan wordt de tekst in plaats daarvan weggelaten.

### Stem voor pop-ups {#speech-popups}

**Spraak** > **Stem voor pop-ups** stelt de stem in die pop-ups uitspreekt, de korte berichten die Android en apps een paar seconden boven het scherm tonen, zoals "Druk nogmaals op Terug om af te sluiten". **SandFly's stem**, de standaardwaarde, zegt ze zoals altijd. Een stemprofiel zegt ze in plaats daarvan met de stem van dat profiel. Zie [](#speech-voice-profiles).

Dit werkt zoals **Stem voor feedback van opdrachten en tekstbewerking**: spraak die uit of gedempt is, het spraakfilter, het woordenboek en de spraakgeschiedenis gelden, een aanraking of gebaar die de spraak van SandFly stopt, stopt ook deze stem, en meldingen die in hetzelfde profiel worden voorgelezen, gaan door.

**Pop-ups over de spraak van SandFly voorlezen** is beschikbaar terwijl een stemprofiel is gekozen. Met dit uit wacht de pop-up in de spraakwachtrij van SandFly, na wat SandFly zegt en wat ervoor in de wachtrij staat, en wacht wat erna komt tot de pop-up is uitgesproken. Met dit aan wacht de pop-up nog steeds op zijn beurt in de wachtrij, maar spreekt de stem ervan hem uit over wat erna komt, dat er niet op wacht. Standaard uit.

**Pop-ups in de wachtrij zetten** stelt in wat er gebeurt wanneer een pop-up komt terwijl een andere wordt uitgesproken. Aan, de standaardwaarde: de nieuwe pop-up wacht op de vorige. Uit: hij vervangt de vorige. Met **Pop-ups over de spraak van SandFly voorlezen** aan stopt de stem met het uitspreken van de oude, ook wanneer de stem van SandFly de nieuwe pop-up uitspreekt. Alleen pop-ups worden vervangen.

### Stem voor toetsenbordecho {#speech-keyboard-echo}

**Spraak** > **Stem voor toetsenbordecho** stelt de stem in die uitspreekt wat je typt en verwijdert met het schermtoetsenbord, het fysieke toetsenbord, het brailletoetsenbord en het handschrifttoetsenbord, en met een brailleleesregel. **SandFly's stem**, de standaardwaarde, zegt het zoals altijd. Een stemprofiel zegt het in plaats daarvan met de stem van dat profiel. Zie [](#speech-voice-profiles). Wat er tijdens het typen wordt uitgesproken, stel je in bij **Typen** > **Toetsenbordecho**. Zie [](#typing-keyboard-echo).

De volgende toets onderbreekt de stem. Terwijl het profiel een melding voorleest, zegt de eigen stem van SandFly de tekst.

### Stemeffecten {#voice-effects}

**Spraak** > **Stemeffecten** stelt een equalizer met 11 banden en compressie-effecten in voor **SandFly-standaard**. **Stemeffecten** op het scherm van een stemprofiel stelt deze in voor dat profiel. Een nieuw profiel begint met de stemeffecten van **SandFly-standaard**, inclusief de aparte effecten van elk uitvoerapparaat en elk Bluetooth-apparaat. Stemeffecten zijn niet beschikbaar op horloges.

Het scherm **Stemeffecten** heeft:

- **Stemeffecten gebruiken**: zet de equalizer en de effecten aan of uit zonder ze te wijzigen. Standaard aan.
- **Uitvoer**: **Alle uitvoerapparaten**, **Telefoonluidspreker**, **Bedrade hoofdtelefoon**, **Bluetooth**, en dan elk Bluetooth-apparaat op naam: de apparaten die nu verbonden zijn en die met bewaarde effecten. De instellingen hieronder zijn die van het gekozen uitvoerapparaat of apparaat. Het uitvoerapparaat en het apparaat waarop spraak nu wordt afgespeeld, zijn gemarkeerd met "in gebruik". Het scherm opent met het apparaat of uitvoerapparaat in gebruik als dat aparte effecten heeft, anders met **Alle uitvoerapparaten**.
- **Aparte effecten voor dit uitvoerapparaat**: getoond bij elke keuze behalve **Alle uitvoerapparaten**. Aan: het uitvoerapparaat of apparaat gebruikt zijn eigen voorinstelling, effecten en banden, die beginnen als de effecten die het eerder gebruikte. Uit: een uitvoerapparaat gebruikt die van **Alle uitvoerapparaten**, en een Bluetooth-apparaat die van **Bluetooth**; zijn eigen effecten blijven bewaard. Standaard uit.
- **Voorinstelling**: **Vlak**, **Helderheid**, **Meer bas**, **Minder bas**, **Meer hoge tonen**, **Minder hoge tonen**, **Warme klank**, **Minder scherpte**, **Minder sisklanken**, **Kleine luidspreker** of **Diepe bas**, daarna je opgeslagen voorinstellingen. Een voorinstelling stelt de banden en de effecten in. De banden beginnen vlak en de effecten uit. Het wijzigen van een band of een effect zet **Voorinstelling** op **Aangepast**.
- **Opslaan als voorinstelling**: slaat de banden en effecten op als een voorinstelling met een naam. Opgeslagen voorinstellingen worden vermeld voor **SandFly-standaard** en voor elk stemprofiel. Je kunt tot 50 voorinstellingen opslaan.
- **Opgeslagen voorinstellingen**: toont de opgeslagen voorinstellingen, en daarna **Importeren uit bestand**. Kies een voorinstelling voor **Naam wijzigen**, **Verwijderen** of **Exporteren naar bestand**, wat de voorinstelling als bestand opslaat. **Importeren uit bestand** voegt de banden en effecten van een bestand dat met **Exporteren naar bestand** is opgeslagen toe als opgeslagen voorinstelling, met een naam die begint als de bestandsnaam. Het verwijderen van een voorinstelling verandert niets aan de stemeffecten die erop zijn ingesteld.
- **Exporteren naar bestand**: slaat de banden en effecten van het gekozen uitvoerapparaat of apparaat op als bestand, om te gebruiken op een andere telefoon of met een andere stem.
- **Importeren uit bestand**: vervangt de banden en effecten van het gekozen uitvoerapparaat of apparaat door die van een bestand dat met **Exporteren naar bestand** is opgeslagen. **Stemeffecten gebruiken** en **Aparte effecten voor dit uitvoerapparaat** veranderen niet.
- **Bascompressie**, **Stemcompressie** en **Hogetonencompressie**: **Uit**, **Laag**, **Gemiddeld** of **Hoog**. Elk comprimeert spraak in zijn bereik, onder 200 Hz, 200 Hz tot 4 kHz, of boven 4 kHz, en verhoogt het niveau ervan, zodat stille delen van het bereik luider worden. **Diepe bas** gebruikt **Bascompressie** op **Gemiddeld**.
- **Equalizer**: een schuifregelaar voor elke band: 64 Hz, 125 Hz, 250 Hz, 500 Hz, 1 kHz, 2 kHz, 3 kHz, 4 kHz, 6 kHz, 8 kHz en 16 kHz, elk van -12 dB tot +12 dB.

Wanneer een band versterkt of een effect aan staat, voorkomt een limiter dat spraak vervormt.

**Telefoonluidspreker** omvat de oorspeaker. **Bedrade hoofdtelefoon** omvat USB-hoofdtelefoons en -headsets. **Bluetooth** omvat Bluetooth-luidsprekers en hoortoestellen. Een Bluetooth-apparaat wordt herkend aan zijn naam, dus twee apparaten met dezelfde naam delen hun effecten, en een apparaat dat een andere naam krijgt, begint zonder eigen effecten. Een apparaat wordt vermeld terwijl het verbonden is, en blijft vermeld zodra **Aparte effecten voor dit uitvoerapparaat** ervoor is aangezet. Effecten worden bewaard voor maximaal 50 apparaten per stem; daarboven valt het apparaat weg waarvan de effecten het langst geleden zijn gewijzigd, een apparaat zonder aparte effecten eerst. Andere uitvoerapparaten, zoals HDMI en casten, gebruiken de effecten van **Alle uitvoerapparaten**. SandFly controleert het uitvoerapparaat wanneer er een wordt verbonden of verwijderd, en maximaal elke 2 seconden wanneer spraak begint. Na een wijziging in de uitvoerkiezer van Android kan de eerste spraak nog de effecten van het vorige uitvoerapparaat hebben.

De stemeffecten gelden voor spraak die SandFly afspeelt via **Audio-uitvoer** > **Audio met lage latentie**. Met **Audio met lage latentie** uit gelden ze als audio-effect op Android 9 en hoger, waar het apparaat dit ondersteunt. Anders toont het item **Stemeffecten** "Vereist Audio-uitvoer > Audio met lage latentie". Engines die tekst doorgeven aan andere engines passen het effect alleen toe als ze ook de audiosessie doorgeven. Zie [](#sound).

Leesinstellingen: **Stemeffecten** zet de stemeffecten van de stem in gebruik aan of uit, en elke equalizerband heeft een leesinstelling, zoals **Equalizer 1 kHz**. Swipe omhoog of omlaag om de band met 1 dB te wijzigen. De leesinstellingen voor banden wijzigen de banden van het Bluetooth-apparaat of uitvoerapparaat in gebruik als dat aparte effecten heeft, anders die van **Alle uitvoerapparaten**. Ze staan niet standaard in de leesinstellingen. Om ze toe te voegen, ga je naar **Leesinstellingen**. De opdracht **Stemeffecten gebruiken**, in de groep **Spraak** van de opdrachten, zet de stemeffecten aan of uit.

### Talen {#speech-languages}

Wanneer een app tekst als een andere taal markeert, wisselt SandFly naar de stem van die taal. De groep **Talen** bepaalt hoe:

- **Automatisch van taal wisselen**: wisselt naar de stem van een andere taal voor tekst in die taal. Standaard aan.
- **Automatisch van dialect wisselen**: wisselt naar een andere regionale vorm van de taal van de stem, zoals Brits-Engels voor tekst die als Brits-Engels is gemarkeerd terwijl de stem Amerikaans-Engels spreekt. Standaard aan.
- **Stemmen per taal**: de talen die je leest, elk met een stem. Zie [](#speech-voices-by-language).
- **Talen herkennen aan woorden**: onderscheidt talen die in hetzelfde schrift zijn geschreven aan hun woorden, voor tekst die apps niet markeren. Standaard uit.

Met een wijziging uit leest SandFly de tekst voor met de stem die in gebruik is, zonder pauzes eromheen.

SandFly zoekt de stem van de engine voor elke taal op de achtergrond, en bewaart die voor de volgende keer dat SandFly start, tot de spraakengine wordt bijgewerkt. Wanneer de engine start, zoekt SandFly de stemmen van de talen in **Stemmen per taal**, de talen van het apparaat en de talen van de ingeschakelde toetsenborden, en controleert het de bewaarde stemmen opnieuw. Voor een andere taal wordt de stem gezocht de eerste keer dat tekst in die taal wordt voorgelezen. Tot de stem is gevonden, wat een paar seconden kan duren, en voor een taal waarvoor de engine geen stem heeft, wordt de tekst voorgelezen met de stem in gebruik.

Met **Automatisch van taal wisselen** aan vindt SandFly ook de taal van tekst die apps niet markeren aan het schrift, zoals Arabische of Griekse letters in Engelse tekst, en aan letters die maar één van je talen gebruikt. In een app die op een eigen app-taal is ingesteld, wordt tekst die de app niet markeert voorgelezen in de taal van de app, tenzij er een andere taal in wordt gevonden. Waar een app tekst markeert als een taal die niet in het schrift van de tekst wordt geschreven, zoals Cyrillische tekst die als Engels is gemarkeerd, zoekt SandFly de taal zoals bij tekst zonder markering. Tekst in een schrift waarin geen van je talen wordt geschreven, wordt voorgelezen in de taal waarvan het de letters gebruikt, zoals Oekraïens voor Cyrillisch met є, ї of ґ, en anders in de taal die het vaakst in dat schrift wordt geschreven, zoals Russisch voor Cyrillisch. **Talen herkennen aan woorden** gebruikt taalherkenning op het apparaat, voor stukken tekst van minstens 12 letters. Als de woorden van zo'n stuk niet als een van je talen worden herkend, wordt het stuk voorgelezen in die van je talen waarvan het de eigen letters gebruikt, als dat er maar één is.

De opdrachten **Automatisch van taal wisselen** en **Talen herkennen aan woorden**, in de groep **Spraak** van de opdrachten, zetten deze instellingen aan of uit.

#### Stemmen per taal {#speech-voices-by-language}

**Spraak** > **Stemmen per taal** toont de talen die je toevoegt. Elke taal wordt uitgesproken met **SandFly-standaard**, met de stem van de engine voor die taal, of met een stemprofiel. Gebruik een profiel wanneer de standaardengine een stem voor de taal heeft die je niet wilt gebruiken.

Om een taal toe te voegen:

1. Ga naar **Spraak** > **Stemmen per taal**.
2. Kies **Taal toevoegen**. SandFly toont de talen van alle geïnstalleerde engines.
3. Kies de taal. SandFly voegt deze toe met **SandFly-standaard**.
4. Om een stemprofiel te gebruiken, kies je de taal in de lijst en daarna het profiel.

Om een taal te verwijderen, kies je deze en kies je **Taal verwijderen**.

Wanneer twee of meer van de vermelde talen, of een vermelde taal en de taal van de stem, een schrift delen, zoals Engels en Frans in het Latijnse schrift, toont het scherm een lijst voor dat schrift, zoals **Latijns schrift**. Deze bepaalt de taal van tekst in dat schrift wanneer niets anders deze herkent.

#### Verander de gesproken taal {#speech-spoken-language}

De leesinstelling **Gesproken taal** en de opdracht **Gesproken taal wijzigen** veranderen de taal van de spraak van SandFly-standaard. Terwijl een stemprofiel in gebruik is, bepaalt het profiel de taal, en heeft de leesinstelling geen waarde. Een taal die in de engine wordt geïnstalleerd terwijl SandFly draait, wordt aangeboden bij het tweede gebruik van de leesinstelling of de opdracht, een minuut of langer na de installatie. De leesinstelling staat niet standaard in de leesinstellingen.

### Uitspraak {#speech-pronunciation}

De groep **Uitspraak** heeft:

- **Verschillende toonhoogten gebruiken**: spreekt verwijderde tekst uit met een lagere toonhoogte in plaats van er "verwijderd" achter te zeggen. Standaard aan.
- **Letters fonetisch uitspreken bij doorlopen**: voor letters waar je per teken overheen gaat of die je per teken selecteert, en gespelde tekst.
- **Letters fonetisch uitspreken bij typen**: voor toetsenbordtoetsen en letters die je typt of verwijdert.
- **Stuur lange tekst zin voor zin**: voor spraakengines die traag stoppen, zoals Gryphon, zodat een swipe lange tekst meteen stopt. Veel engines pauzeren langer tussen apart verstuurde zinnen, dus laat dit uit staan als jouw engine snel stopt. Standaard uit.
- **Regeleinden als spaties voorlezen**: leest tekst voor zonder de pauzes bij regeleinden. Standaard uit.
- **Spraakwoordenboek gebruiken**, **Spraakwoordenboek** en **Symbolenwoordenboek**: zie [](#speech-dictionary).

De twee instellingen voor fonetische letters hebben elk vier keuzes:

- **Uit**: zegt alleen de letter.
- **Na de letter, met pauze, zoals ‘h, Hendrik’**: de standaardwaarde. Wanneer je per teken verplaatst, volgt het woord na een korte pauze, en als je eerder verder gaat, wordt het overgeslagen.
- **Na de letter, zonder pauze, zoals ‘h Hendrik’**.
- **In plaats van de letter, zoals ‘Hendrik’**.

Fonetische woorden zijn in de taal die met de taalkiezer is gekozen, of anders in de systeemtaal. Een letter waarvoor die taal er geen heeft, krijgt er een in de taal waarin de letter wordt uitgesproken, zoals Japans voor kana. Niet elke taal heeft fonetische woorden.

### Spraakwoordenboek {#speech-dictionary}

**Spraak** > **Spraakwoordenboek** verandert hoe tekst wordt uitgesproken in alle spraak, zoals een woord dat als een ander woord wordt gezegd, of een symbool dat als spatie wordt gezegd. Items worden in volgorde toegepast, elk op de tekst die het vorige item overliet. Ze gelden ook in de instellingen voor SandFly, behalve op de schermen van het spraak-, symbolen- en braillewoordenboek en hun dialoogvensters, die worden voorgelezen zoals ze er staan.

Om een item toe te voegen:

1. Ga naar **Spraak** > **Spraakwoordenboek**.
2. Kies **Vervanging toevoegen**.
3. Voer in **Tekst** de tekst in om te zoeken. Voer in **Uitspreken als** in wat er in plaats daarvan moet worden gezegd. Laat **Uitspreken als** leeg om de tekst weg te laten.
4. Om het item in maar één app te gebruiken, kies je **App: Alle apps**, en dan de app.
5. Kies in **Tekst-naar-spraak-engine: Alle engines** **Alle engines**, of de engine waarvoor het item is.
6. Kies **Alleen hele woorden**, standaard aan, om alleen hele woorden te matchen, en **Reguliere expressie** om een reguliere expressie te matchen. Zie [](#speech-regular-expressions).
7. Kies **OK**.

Het scherm vermeldt **Alle apps**, en dan elke app met items, op naam, met het aantal items. Kies er een om de items ervan te openen. **Vervanging toevoegen** op dat scherm voegt een item toe voor die app, of voor **Alle apps**.

**Alle apps** en elke app hebben de toegankelijkheidsacties **Verwijderen**, die hun items na een vraag verwijdert, en **Exporteren naar bestand**, die alleen hun items opslaat. **Alle apps** heeft ook **Importeren uit bestand**. Na **Verwijderen** bij een app gaat de focus naar de volgende app, of naar de vorige als het de laatste was.

Kies een item voor **Bewerken**, **Kies een app** en **Verwijderen**. **Kies een app** beperkt het item tot één app, of **Alle apps**. Een item voor één app geldt terwijl een venster van die app het laatst getoonde venster is. Items worden toegepast in de volgorde waarin ze zijn toegevoegd, voor welke app ze ook zijn.

Een item voor één tekst-naar-spraak-engine geldt alleen voor tekst die die engine uitspreekt: als engine van SandFly, als de engine waarnaar SandFly overschakelt wanneer een engine faalt, of als de engine van een stemprofiel dat de tekst uitspreekt, zoals een profiel dat is gekozen in **Stem voor feedback van opdrachten en tekstbewerking**, **Emoji-stem** of **Stemmen per taal**. Voor die engine vervangt het de items voor **Alle engines** die dezelfde tekst vinden. Items voor één engine worden toegepast na de items voor alle engines.

**Importeren uit bestand** en **Exporteren naar bestand** laden en bewaren de items als een bestand, met de app en de tekst-naar-spraak-engine van elk item. Zie [](#api-item-files).

**Arabische diakritische tekens en lettervormen negeren**, standaard uit, laat items zonder **Reguliere expressie** overeenkomen met Arabische tekst zonder de diakritische tekens (tashkeel) en tatweel, met أ, إ, آ en ٱ als ا, en ى als ي. Eén item dekt dan elke schrijfwijze van het woord, zoals أحمد, احمد en أَحْمَد. De diakritische tekens van de laatste letter van een overeenkomst worden mee vervangen; de tekst eromheen behoudt zijn diakritische tekens. De instelling staat op het scherm **Spraakwoordenboek** wanneer SandFly of het apparaat in het Arabisch is, of wanneer een item Arabische tekst heeft.

Om tekst zonder de items uit te spreken, zoals om te horen hoe de spraakengine een woord uitspreekt, zet je **Spraak** > **Spraakwoordenboek gebruiken** uit. De items blijven bewaard. De opdracht **Spraakwoordenboek aan- of uitzetten**, in de categorie **Spraak**, zet de instelling aan of uit en meldt "Spraakwoordenboek aan" of "Spraakwoordenboek uit". Het symbolenwoordenboek blijft gelden terwijl het spraakwoordenboek uit staat.

Het braillewoordenboek, voor brailleleesregels, staat in de brailleinstellingen. Zie [](#braille).

#### Reguliere expressies {#speech-regular-expressions}

Met **Reguliere expressie** aan is de te zoeken tekst in het spraakwoordenboek en het braillewoordenboek een reguliere expressie, net als de itemtekst van macrostappen en -tests met **Reguliere expressie** aan. SandFly gebruikt reguliere expressies van Java, zoals Android-apps.

| Expressie | Komt overeen met |
| --- | --- |
| `.` | Eén willekeurig teken. |
| `*` | Het teken of de groep ervoor, een willekeurig aantal keer of helemaal niet. |
| `+` | Het teken of de groep ervoor, één keer of vaker. |
| `?` | Het teken of de groep ervoor, één keer of helemaal niet. |
| `{2,4}` | Het teken of de groep ervoor, 2 tot 4 keer. |
| `[abc]` | Een van de tekens tussen de haken. `[a-z]` is een bereik. |
| `[^abc]` | Eén teken dat niet tussen de haken staat. |
| `\d` | Een cijfer. |
| `\s` | Een spatie, tab of regeleinde. |
| `\w` | Een letter, cijfer of onderstrepingsteken, in elke taal. |
| `\b` | Het begin of einde van een woord. |
| `^` en `$` | Het begin en einde van de tekst. |
| `(` en `)` | Een groep: `(ha)+` komt overeen met "ha", "haha" en "hahaha". |

Een verticale streep komt overeen met wat aan een van beide kanten ervan staat: `kat|hond` komt overeen met "kat" of "hond", en `(Verzenden|OK)` met een van beide woorden binnen een langere expressie. Om een van de tekens `.*+?^$|()[]{}\` zelf te matchen, zet je er een backslash voor: `\.` komt overeen met een punt en `\?` met een vraagteken.

In het spraak- en braillewoordenboek komt een reguliere expressie alleen overeen met letters in de hoofdletters of kleine letters die je typt. Om hoofdletters te negeren, begin je de expressie met `(?i)`: `(?i)wifi` komt overeen met "wifi", "WiFi" en "WIFI", ook in andere alfabetten. Items zonder **Reguliere expressie** negeren altijd hoofdletters. Macro's negeren altijd hoofdletters.

**Alleen hele woorden** geldt niet voor een reguliere expressie. Zet in plaats daarvan `\b` aan het begin en einde: `\bkat\b` komt overeen met "kat" maar niet met "kattenluik".

In **Uitspreken als** is `$1` de tekst waarmee de eerste groep overeenkwam, `$2` de tweede, en `$0` de hele overeenkomst. Om een dollarteken uit te spreken, typ je `\$`; voor een backslash typ je `\\`. Een item waarvan de vervanging een groep noemt die de expressie niet heeft, verandert niets.

Voorbeelden voor het spraakwoordenboek:

- `(?i)\bwi-?fi\b`, uitgesproken als `Wi-Fi`: "wifi", "WiFi" en "wi-fi" worden allemaal op dezelfde manier uitgesproken.
- `(\d+)%`, uitgesproken als `$1 procent`: "50%" wordt uitgesproken als "50 procent".
- `(\d+):(\d\d)`, uitgesproken als `$1 uur $2`: "10:30" wordt uitgesproken als "10 uur 30".
- `!{2,}`, uitgesproken als `!`: "!!!" wordt uitgesproken als één uitroepteken.
- `\b\d{6,}\b`, uitgesproken als `nummer`: getallen van 6 cijfers of meer worden uitgesproken als "nummer".

In een macro tikt **Item aantikken** met de itemtekst `^(Verzenden|Versturen)$` en **Reguliere expressie** aan op een item waarvan de hele tekst "Verzenden" of "Versturen" is, in hoofdletters of kleine letters.

Een woordenboekitem verandert elke overeenkomst in de tekst. Tekst die langer is dan 5000 tekens, zoals een hele pagina die in één keer wordt voorgelezen, wordt niet met reguliere expressies doorzocht. Macro's doorzoeken de eerste 1000 tekens van elke tekst. SandFly weigert een expressie die een groep herhaalt met een herhaling of een verticale streep erin, zoals `(a+)+`, in woordenboekitems, geïmporteerde bestanden en macro's.

#### Symbolenwoordenboek {#speech-symbol-dictionary}

**Spraak** > **Symbolenwoordenboek** vervangt symbolen en reeksen symbolen, in spraak en op een brailleleesregel. Een item matcht zijn exacte tekst overal, ook een punt direct na een woord, en heeft geen optie voor hele woorden of reguliere expressie. Items worden in volgorde toegepast, na het spraakwoordenboek of braillewoordenboek. Je kunt tot 500 items toevoegen.

Kies **Vervanging toevoegen**, voer het **Symbool** in en wat je wilt **Vervangen door**, kies de **App** als het item voor één app is, en kies **OK**. Items worden per app vermeld en hebben dezelfde opties **Bewerken**, **Kies een app**, **Verwijderen**, **Importeren uit bestand** en **Exporteren naar bestand** als het spraakwoordenboek.

In spraak gelden items voor interpunctie die spraakengines niet voorlezen, zoals een punt of komma, niet terwijl **Uitgebreidheidsniveau** > **Interpunctie en symbolen uitspreken** die interpunctie weglaat. Met **Geen** geldt geen item voor een los symbool in tekst, behalve waar **Symbolen uitspreken die de betekenis veranderen** het symbool laat staan. Zie [](#verbosity-text).

### Pauzeer en hervat spraak {#speech-pause}

De opdracht **Spraak pauzeren of hervatten** pauzeert spraak en hervat deze. Standaard is dit een tweevingertik. Zie [](#appendix-gestures).

Wanneer spraak hervat:

- Met **Audio-uitvoer** > **Audio met lage latentie** aan stopt spraak midden in een woord en hervat vanaf dezelfde plek. SandFly bewaart tot 10 seconden gepauzeerde spraak.
- Anders, met engines die woordposities doorgeven, hervat spraak vanaf het woord waar het stopte.
- Met engines die geen woordposities doorgeven, zoals RHVoice en Gryphon, schat SandFly hoe ver de engine was aan de hand van hoe snel eerdere items werden gesproken, en hervat vanaf het begin van die zin of woordgroep. Het kan een paar woorden herhalen, maar slaat er geen over.

SandFly speelt het geluid en de trilling van het item niet opnieuw af wanneer spraak hervat.

De opdracht **Spraak aan- of uitzetten** zet alle spraak uit en aan.

Op een fysiek toetsenbord pauzeert alleen Ctrl indrukken spraak. Apps krijgen Ctrl alleen niet, behalve de apps in **Sneltoetsen** > **Ctrl in apps**. Zie [](#keyboards-ctrl-in-apps).

### Stop spraak {#speech-stop}

De groep **Spraak stoppen** bepaalt wat spraak stopt:

- **Spraak stoppen bij aanraken van het scherm**: standaard aan. Met dit uit stopt een gebaar dat een opdracht uitvoert de spraak, behalve opdrachten die spraak of audio aanpassen. Een dubbeltik stopt de spraak zodra de tweede tik het scherm raakt. Zie [](#touch-speech).
- **Spraak onderbreken tijdens typen**: wanneer een teken dat op een fysiek toetsenbord wordt getypt spraak stopt. **Altijd**, de standaardwaarde, **In bewerkingsvelden**, of **Bij toetsenbordecho**, alleen wanneer de toetsenbordecho het teken of het woord dat het afsluit uitspreekt. Niet op horloges.
- **Spraak onderbreken bij Enter**: Enter op een fysiek toetsenbord stopt spraak. Standaard aan. Niet op horloges.
- **Afstandssensor afdekken om spraak te stoppen**: het afdekken van de afstandssensor stopt spraak. Standaard uit. Niet op tv's en niet op apparaten zonder afstandssensor.
- **Stil tijdens het opnemen**: terwijl een app opneemt zonder dat er een koptelefoon is aangesloten, spreekt SandFly alleen binnen 2 seconden na een aanraking, gebaar, toets of brailleinvoer, en is stil voor andere spraak, zoals meldingen, en voor zijn geluiden, zodat deze niet worden opgenomen. Trillingen worden nog steeds afgespeeld. Standaard uit.

Op een fysiek toetsenbord stopt elke toets behalve de controletoetsen, vergrendeltoetsen en de volumetoetsen spraak, en zo ook alle sneltoetsen met Ctrl, Alt of Meta. Getypte tekens en Enter volgen de instellingen hierboven. Spatie buiten een bewerkbaar veld stopt spraak altijd.

Terwijl een andere app opneemt vanaf de microfoon en tijdens gesprekken, spreekt SandFly nog steeds wat je met een gebaar of toets opvraagt, zoals de tijd, het batterijniveau of de venstertitel.

Zonder koptelefoon stopt SandFly met spreken wanneer een app een halve seconde spraakinvoer heeft opgenomen, zoals bij dicteren of een spraakassistent.

Zonder koptelefoon, wanneer een app begint op te nemen terwijl je een knop ingedrukt houdt met dubbeltikken en vasthouden, zoals de knop voor spraakberichten in WhatsApp, stopt SandFly met spreken en zegt niets meer, en speelt geen geluiden af voor wat het weglaat, tot je het scherm weer aanraakt, een gebaar maakt of op een toets drukt, wat **Stil tijdens het opnemen** ook is. De vinger van de knop optillen, wat de opname in WhatsApp vergrendelt, telt niet.

Het scherm gaat niet uit door de time-out terwijl SandFly spreekt, en de time-out van het scherm begint opnieuw wanneer de spraak eindigt. Op het vergrendelscherm houden alleen de spraak van het gefocuste item en afbeeldingsbeschrijvingen het scherm aan, en het voorlezen van meldingen nooit. Het scherm uitzetten, met de aan/uit-knop of door de time-out, stopt spraak.

### Spraakgeschiedenis {#speech-history}

De opdracht **Spraakgeschiedenis**, in de groep **Lezen** van de opdrachten, opent een lijst van de laatste 100 teksten die SandFly heeft uitgesproken, nieuwste eerst.

- Kies een tekst voor **Kopiëren**, en voor **Toon alles** wanneer de lijst de tekst inkort.
- **Geschiedenis wissen**, aan het einde van de lijst, verwijdert elke tekst, nadat je bevestigt als er meer dan één is.

De geschiedenis wordt alleen in het geheugen bewaard, nooit opgeslagen of gelogd, en wordt gewist wanneer SandFly wordt uitgezet. Deze bevat geen spraak terwijl een wachtwoordveld focus heeft, of spraak terwijl de lijst open is. Elke tekst wordt tot 2000 tekens bewaard.

Om de opdracht te gebruiken, wijs je hem toe aan een gebaar of sneltoets, of voeg je hem toe aan een menu. Zie [](#commands).

### Laat andere apps spreken {#speech-other-apps}

Apps en scripts kunnen tekst naar SandFly sturen om voor te lezen in jouw SandFly-stem en -instellingen. **Spraak** > **Andere apps laten spreken** bepaalt welke apps dit mogen:

- **Andere apps laten spreken**: zet spraak van andere apps aan of uit. Standaard uit.
- **Speel een geluid af voordat andere apps spreken**: speelt een geluid af voor elke tekst van een andere app, zodat deze niet voor SandFly-spraak wordt aangezien. Standaard uit.
- **Apps**: elke app die verbinding heeft gemaakt, met een vakje om deze toe te staan. Een app die mag spreken terwijl het apparaat is vergrendeld, heeft ook een vakje met zijn naam en "terwijl het apparaat is vergrendeld". "Er is nog geen app verbonden." betekent dat de lijst leeg is.

De eerste keer dat een app probeert te spreken, toont SandFly een melding, "Toestaan dat" en de naam van de app "via SandFly spreekt?", met **Toestaan** en **Niet toestaan**. Niets van de app wordt uitgesproken tot je dit toestaat. Niets van andere apps wordt uitgesproken terwijl SandFly uit of gepauzeerd is, en apps kunnen SandFly-spraak niet stoppen of vervangen.

Het toetsenbord dat in gebruik is, kan spreken zonder in de lijst te staan, en kan de SandFly-toetsenbordecho van zijn eigen typen zelf uitzetten.

Voor ontwikkelaars, zie [](#api-speech).

### Spraakopdrachten en leesinstellingen {#speech-commands}

De groep **Spraak** van de opdrachten heeft onder meer: **Spraak pauzeren of hervatten**, **Spraak aan- of uitzetten**, **Spreeksnelheid verhogen**, **Spreeksnelheid verlagen**, **Spreektoonhoogte verhogen**, **Spreektoonhoogte verlagen**, **Gesproken taal wijzigen**, **Automatisch van taal wisselen**, **Talen herkennen aan woorden**, **Spraakwoordenboek aan- of uitzetten**, **Spraak via oorspeaker**, **Kies stemprofiel**, **Volgende stemprofiel**, **Vorig stemprofiel**, **Stemeffecten gebruiken**, **Audiovolume verlagen**, **Trilfeedback**, **Spraakvolume verhogen**, **Spraakvolume verlagen**, **Spreeksnelheid en toonhoogte resetten**, **Geluidsfeedback (earcons) aan- of uitzetten** en **Instellingen voor tekst-naar-spraak openen**.

De groep **Lezen** heeft **Laatst uitgesproken woordgroep herhalen**, **Laatst uitgesproken woordgroep langzamer herhalen**, **Laatst uitgesproken woordgroep spellen** en **Spraakgeschiedenis**.

De spraakleesinstellingen zijn **Spreeksnelheid**, **Spraakversnelling**, **Gesproken taal**, **Spraakmotor**, **Stemprofiel**, **Stemeffecten** en de equalizerbanden. Alleen **Spreeksnelheid** staat standaard in de leesinstellingen. De leesinstellingen **SandFly-audiokanaal** en **Audio-uitvoerapparaat** worden beschreven in [](#sound-reading-controls). De groep **Spraak** van **Leesinstellingen** heeft ook **Interpunctie en symbolen uitspreken**, **Emoji** en **Tekstopmaak voorlezen** (zie [](#verbosity-text)), **Automatische vertaling** (zie [](#translation)) en **Alleen door de gebruiker verplaatste focus uitspreken** (zie [](#verbosity-own-speech)).

Om opdrachten toe te wijzen aan gebaren en sneltoetsen, en om leesinstellingen toe te voegen, zie [](#commands).
