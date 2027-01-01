## Braille {#braille}

SandFly heeft een brailletoetsenbord op het scherm voor het typen in zes- of achtpuntsbraille, braillecommando's die SandFly-opdrachten uitvoeren vanuit braillecellen die op het scherm worden getypt, en ondersteuning voor brailleleesregels die via Bluetooth of USB zijn verbonden, of die door een andere app worden geleverd.

Om de brailleinstellingen te openen, ga je naar **Braille** in de instellingen van SandFly. Het scherm heeft:

- **Brailleleesregel**: zie [](#braille-displays).
- **Brailletoetsenbord**: zie [](#braille-keyboard). Als het apparaat niet vijf of meer vingers tegelijk kan volgen, is het item niet beschikbaar, met de samenvatting "Je apparaat ondersteunt geen brailletoetsenbord", tenzij er een brailleleesregel is verbonden.
- **Braillenotities**: zie [](#braille-notes).
- **Braillecommando's**: zie [](#braille-commands).
- **Braillewoordenboek** en **Symbolenwoordenboek**: zie [](#braille-dictionaries).

Toetsenbordecho voor het brailletoetsenbord en voor brailleleesregels wordt ingesteld bij **Typen** > **Toetsenbordecho**. Zie [](#typing).

### Brailletoetsenbord {#braille-keyboard}

Het brailletoetsenbord is een invoermethode, **SandFly-brailletoetsenbord**, die het scherm bedekt met zes of acht punten. Je typt een braillecel door de punten ervan tegelijk aan te raken, en je gebruikt swipes om spaties toe te voegen, te verwijderen, de cursor te verplaatsen en meer.

#### Stel het brailletoetsenbord in {#braille-keyboard-set-up}

1. Ga naar **Braille** > **Brailletoetsenbord** > **Brailletoetsenbord instellen**.
2. Op Android 13 en later kies je **Aanzetten**. Op eerdere versies kies je **Instellingen**, en zet je **SandFly-brailletoetsenbord** aan in de toetsenbordinstellingen van Android.
3. Open een tekstveld. Kies in het toetsenbord de knop die van toetsenbord wisselt, meestal in de rechteronderhoek, en kies **SandFly-brailletoetsenbord**.

Zodra het toetsenbord is aangezet, is het eerste item **Een brailletoetsenbord gebruiken**, dat stap 3 toont.

De opdracht **Overschakelen naar brailletoetsenbord**, in de groep **Braille** van **Commando's**, verandert naar het brailletoetsenbord vanuit elk toetsenbord. Op Android 13 en later zet de opdracht eerst het brailletoetsenbord aan als dat uit staat. Standaard voert een tweevingerdubbeltik en vasthouden dit uit. Dit vereist Android 11 of later. Zie [](#commands).

De eerste keer dat het toetsenbord opent, start een handleiding. Om het toetsenbord zonder deze te openen, kies je **Handleiding overslaan** op de eerste pagina.

#### Houd het apparaat vast {#braille-keyboard-hold}

Je kunt op vijf manieren typen, ingesteld bij **Braille** > **Brailletoetsenbord** > **Indeling**:

- **Pas aan hoe je het apparaat vasthoudt**: SandFly gebruikt scherm weg-modus terwijl je het apparaat omhoog houdt met het scherm van je afgewend, en tafelbladmodus terwijl het plat ligt. Dit is de standaardwaarde op telefoons.
- **Scherm weg-modus**: houd het apparaat vast met het scherm van je afgewend, en typ met de vingers van beide handen op de achterranden.
- **Tafelbladmodus**: leg het apparaat plat op een tafel voor je. Dit is de standaardwaarde op tablets.
- **Lei-en-griffelmodus**: houd het apparaat rechtop met het scherm naar je toe, of leg het plat. De punten staan in twee kolommen op het scherm: 4, 5 en 6 links en 1, 2 en 3 rechts, van boven naar beneden, zoals een cel met lei en griffel wordt geschreven. Bij achtpuntsbraille staat punt 8 onder punt 6 en punt 7 onder punt 3.
- **Omgekeerde lei-en-griffelmodus**: zoals lei-en-griffelmodus, met 1, 2 en 3 links en 4, 5 en 6 rechts, zoals een cel wordt gelezen.

In de lei-en-griffelmodi blijven de punten staan waar ze op het scherm worden getekend: ze draaien niet mee met het apparaat, kalibratie en het volgen van punten verplaatsen ze niet, en vegen gaan zoals ze er op het scherm uitzien. Cellen worden punt voor punt opgebouwd, en het toetsenbord gebruikt de gebaren voor één hand; zie [](#braille-keyboard-type).

SandFly houdt de punten onder je vingers, hoe je het apparaat ook vasthoudt, met automatisch draaien aan of uit. Zie [](#braille-keyboard-orientation).

#### Typ braille {#braille-keyboard-type}

Raak de punten van een cel tegelijk aan, til dan je vingers op. SandFly typt het teken en leest het voor, zoals ingesteld bij **Typen** > **Toetsenbordecho** > **Brailletoetsenbord**.

Met **Braille** > **Brailletoetsenbord** > **Alle ingedrukte punten opnemen** aan, hoort elk punt dat je aanraakt bij de cel, ook als je hem optilt voordat je de andere punten aanraakt. Standaard aan.

Met **Braille** > **Brailletoetsenbord** > **Overlappende puntcombinaties scheiden** aan, kun je de volgende cel neerzetten voordat alle vingers van de cel ervoor zijn opgetild: een vinger die neerkomt nadat een vinger van de cel is opgetild, begint de volgende cel, en de cel ervoor wordt getypt zodra de laatste vinger ervan optilt. Terwijl **Alle ingedrukte punten opnemen** aan staat, begint alleen een vinger op een punt dat een opgetilde vinger van de cel gebruikte de volgende cel; andere vingers horen nog bij de cel. Cellen waarvan alle vingers tegelijk neer zijn, worden één cel. Standaard aan.

Met **Braille** > **Brailletoetsenbord** > **Cellen punt voor punt opbouwen** aan voegt een aanraking zijn punten aan de cel toe in plaats van hem te typen, en zegt SandFly de punten, zoals "punten 1 4". Een punt opnieuw aanraken haalt hem weg. Veeg naar rechts, het standaardgebaar voor een spatie, om de cel te typen; zonder punten typt het een spatie. Veeg naar links, het standaardgebaar voor verwijderen, om de cel leeg te maken; SandFly zegt "Geen punten". Elk ander gebaar typt eerst de cel. Standaard uit. In een lei-en-griffelmodus worden cellen altijd zo opgebouwd.

In een lei-en-griffelmodus, of met **Cellen punt voor punt opbouwen** aan, gebruikt het toetsenbord **Braille** > **Brailletoetsenbord** > **Gebaren met één hand** in plaats van zijn andere gebaren, omdat er maar één hand op het scherm is. Ze beginnen als de standaardveeggebaren met één, twee en drie vingers. Vegen met vier vingers omhoog, omlaag, naar rechts en naar links schakelt naar de volgende brailletabel, schakelt naar de volgende braillemodus, start of stopt dicteren en zoekt emoji. De andere acties van gebaren met vastgehouden punten, zoals per woord of regel verplaatsen, selecteren, knippen, kopiëren en plakken, zijn niet toegewezen: wijs ze toe op het scherm **Gebaren met één hand**, dat veeggebaren met maximaal vier vingers aanneemt.

Het brailletoetsenbord heeft eigen gebaren. De meest gebruikte, met de standaardgebaren:

| Gebaar | Actie |
| --- | --- |
| Swipe naar rechts | Spatie toevoegen |
| Swipe naar links | Verwijderen |
| Swipe omhoog | Cursor achteruit verplaatsen |
| Swipe omlaag | Cursor vooruit verplaatsen |
| Tweevingerswipe naar rechts | Nieuwe regel toevoegen |
| Tweevingerswipe naar links | Woord verwijderen |
| Tweevingerswipe omhoog | Tekst indienen |
| Tweevingerswipe omlaag | Toetsenbord verbergen |
| Drievingerswipe omhoog | Hulp en andere opties |
| Drievingerswipe omlaag | Wisselen naar volgend toetsenbord |
| Drievingerswipe naar rechts of links | Wisselen naar volgende of vorige granulariteit |

Gebaren die beginnen met vastgehouden punten, zoals het vasthouden van punt 4, 5 of 6 en omhoog of omlaag swipen, verplaatsen per regel, woord of teken en selecteren tekst. Het vasthouden van punt 4 en swipen met drie vingers knipt, kopieert, plakt of selecteert alles, en het vasthouden van punt 4 en naar rechts swipen start of stopt dicteren; zie [](#braille-keyboard-dictate). Het vasthouden van de punten 4, 5 en 6 en swipen voert deze acties uit:

| Gebaar | Actie |
| --- | --- |
| Houd de punten 4, 5 en 6 vast, swipe omhoog | Oriëntatie vergrendelen of ontgrendelen |
| Houd de punten 4, 5 en 6 vast, swipe omlaag | Wisselen naar volgende brailletabel |
| Houd de punten 4, 5 en 6 vast, swipe naar rechts | Emoji zoeken |
| Houd de punten 4, 5 en 6 vast, swipe naar links | Volgende braillemodus |

Het vasthouden van de punten 5 en 6 en swipen gaat door de suggesties voor automatisch aanvullen van de app, of door woordsuggesties; zie [](#braille-keyboard-suggestions).

Elk gebaar met vastgehouden punten werkt ook met de overeenkomstige punten van de andere hand, zoals punt 1, 2 en 3 voor punt 4, 5 en 6. Een swipe telt wanneer deze tot ongeveer 35 graden van de horizontale of verticale richting afwijkt.

Eén tot drie punten tellen als vastgehouden wanneer ze ingedrukt blijven, zonder dat er een vinger bijkomt of wordt opgetild, gedurende de tijd die is ingesteld in **Braille** > **Brailletoetsenbord** > **Vertraging voor punten vasthouden**, van 250 ms tot 1500 ms. Vastgehouden punten trillen en typen niets. Met een kortere tijd beginnen gebaren met vastgehouden punten eerder, maar een punt dat je langer dan de tijd indrukt, wordt vastgehouden in plaats van getypt. De standaardwaarde, **Systeemstandaard**, is de **Vertraging voor aanraken en vasthouden** van de toegankelijkheidsinstellingen van Android.

De drievingerswipe omhoog opent **Opties brailletoetsenbord**: **Overschakelen naar volgende taal**, **Overschakelen naar** kortschrift of volledige **braille**, **Positie van punten updaten**, **Gebaren checken**, **Tutorial openen** en **Instellingen**.

In velden zonder eigen actie of met een verzendactie, zoals de berichtvelden van Telegram, WhatsApp en Berichten, drukt Tekst sturen op de verzendknop naast het veld, en met **Toetsenbord open laten na verzenden** aan blijft het brailletoetsenbord open voor het volgende bericht. In andere velden, of als er geen verzendknop is, voert Tekst sturen de actie van het veld uit, zoals zoeken of volgende, of drukt op Enter, en verbergt het brailletoetsenbord, zodat de focus verder kan gaan.

Wanneer je naar een ander bedieningselement swipet voordat het brailletoetsenbord opent, verplaatst SandFly de focus terug naar het tekstveld voor elke opdracht, zodat cursorbeweging en bewerking op het tekstveld van toepassing zijn.

#### Verander de gebaren van het brailletoetsenbord {#braille-keyboard-gestures}

1. Ga naar **Braille** > **Brailletoetsenbord** > **Gebaren**.
2. Kies een groep: **Algemene bediening**, **Cursorbeweging**, **Tekstselectie en -bewerking** of **Proeflezen**.
3. Kies een actie, kies dan **Gebaar wijzigen**, **Resetten naar standaard** of **Gebaar verwijderen**.
4. Voor **Gebaar wijzigen** opent het brailletoetsenbord. Voer het nieuwe gebaar uit, en voer het dan opnieuw uit om te bevestigen. Om te annuleren, swipe je met twee vingers omlaag.
5. Een dialoogvenster biedt ook het gespiegelde gebaar voor de actie aan. Kies **Gespiegeld gebaar gebruiken** of **Overslaan**.

Een swipe vanaf een punt, zoals **Swipe naar rechts vanaf punt 4**, is een swipe met één vinger die begint waar een tik dat punt typt. Om er een aan een actie te geven, kies je de actie, dan **Swipe vanaf een punt**, dan de richting, zoals **Naar rechts swipen**, en het punt, zoals **Swipe naar rechts vanaf punt 4**. Als het gebaar een andere actie of opdracht uitvoert, vraagt SandFly of die moet worden vervangen. Swipes vanaf een punt hebben geen actie totdat je er een geeft. Een swipe vanaf een punt met een actie voert die uit in plaats van de swipe alleen; de swipe alleen houdt zijn actie vanaf de andere punten. Dit geldt ook voor de gebaren voor één hand en bij braillecommando's.

Als het gebaar een andere actie uitvoert, kondigt SandFly de actie aan; voer het gebaar opnieuw uit om het te vervangen. **Alle gebaren resetten** geeft elke actie zijn standaardgebaar terug, en haalt de SandFly-opdrachten van de gebaren af.

Elke swipe met één tot vier vingers, swipe vanaf een punt, of swipe met één tot drie vingers terwijl je punten van de andere hand vasthoudt, kan ook elke SandFly-opdracht uitvoeren, op het brailletoetsenbord en bij braillecommando's. Geef een opdracht op een van beide plaatsen een gebaar:

- **Braille** > **Brailletoetsenbord** > **Gebaren** > **SandFly-commando's**: kies **Commando toevoegen**, kies de opdracht, en voer dan het gebaar twee keer uit. Kies een opdracht in de lijst om het gebaar ervan te wijzigen, er een swipe vanaf een punt aan te geven, de opdracht te wijzigen, of deze te verwijderen.
- **Commando's** > een opdracht > **Braillegebaren**: kies **Braillegebaar toevoegen** en voer het gebaar uit bij braillecommando's, die daarvoor openen. Zie [](#commands).

Een gebaar dat een opdracht heeft gekregen, voert de actie van het brailletoetsenbord die het had niet meer uit. Met een slate-indeling of **Cellen punt voor punt opbouwen** aan hebben de gebaren voor één hand eigen opdrachten.

#### Positie van punten updaten {#braille-keyboard-dot-positions}

SandFly plaatst de punten waar je vingers landen wanneer je de positie van de punten updatet. De posities worden bewaard voor elke indeling.

- Houd zes vingers op het scherm (acht bij achtpuntsbraille) voor 2 seconden.
- Of kies **Positie van punten updaten** in **Opties brailletoetsenbord**, en volg de stappen voor elke hand.
- Met **Braille** > **Brailletoetsenbord** > **Positie van punten updaten met de ene hand en dan de andere** aan, houd je drie vingers van één hand minstens 0,4 seconden op het scherm, en zet je dan de drie vingers van de andere hand erbij en houd je alle zes 0,65 seconden stil. Elke hand mag eerst. Gebruik bij achtpuntsbraille vier vingers van elke hand. Zes vingers die samen landen, of die eerder optillen, typen een cel. Dit werkt alleen terwijl **Alle ingedrukte punten opnemen** uit staat, wat niet de standaardwaarde is. De instelling staat standaard aan.

Met **Braille** > **Brailletoetsenbord** > **Positie van punten updaten tijdens het typen** aan, verplaatst elke getypte cel de punten een beetje richting waar je vingers landen, zodat de punten handen volgen die tijdens het typen verschuiven. De posities worden bewaard en de volgende keer gebruikt. De instelling staat standaard aan.

- Een aanraking verplaatst de punten alleen wanneer deze duidelijk dichter bij zijn eigen punt is dan bij een ander punt. Wanneer een vinger zo ver is verschoven dat het verkeerde punt wordt getypt, update je de positie van de punten in plaats daarvan.
- De punten bewegen niet van het scherm af, niet dichter bij elkaar dan de breedte van één punt, en niet in een volgorde die hun puntnummers verandert.
- Alleen getypte cellen verplaatsen de punten. Gebaren, vasthoudacties en de handleiding doen dit niet.

#### Punten die volgen hoe je het apparaat vasthoudt {#braille-keyboard-orientation}

SandFly onthoudt hoe je het apparaat het laatst omhoog hield, de hele tijd dat het scherm aan is, zoals automatisch draaien doet.

- In scherm weg-modus volgen de punten hoe je het apparaat vasthoudt.
- In tafelbladmodus houdt het plat leggen van het apparaat de kant aan waarmee je het omhoog hield, zelfs van voordat het toetsenbord opende, en het draaien op de tafel draait de punten mee.
- Op een telefoon draaien de punten wanneer de oplaadpoort naar je andere kant gaat. Na een kwartslag ertussen kondigt SandFly "Oplaadpoort naar je toe" of "Oplaadpoort van je af" aan.
- Op een tablet of een ontvouwen vouwtelefoon draaien de punten per kwartslag, ook ondersteboven.

SandFly kondigt aan waar de oplaadpoort zich bevindt wanneer de modus verandert en na elke draai, zoals "Tafelmodus, oplaadpoort aan de linkerkant".

Om de punten in dezelfde richting te houden, houd je de punten 4, 5 en 6 vast en swipe je omhoog. SandFly kondigt "Oriëntatie vergrendeld" aan. Doe hetzelfde opnieuw om te ontgrendelen. Er is een vergrendeling voor elke schermgrootte en modus, zodat je een vouwtelefoon op de ene manier kunt vergrendelen wanneer deze is gevouwen en op een andere manier wanneer deze is ontvouwen.

Je kunt de vergrendelingen ook instellen bij **Braille** > **Brailletoetsenbord** > **Oriëntatievergrendeling in scherm weg-modus** en **Oriëntatievergrendeling in tafelbladmodus**: **Ontgrendeld**, of de kant van de oplaadpoort, zoals **Oplaadpoort aan de linkerkant**. Op een telefoon kan de poort links of rechts zijn; op een tablet ook naar beneden of naar boven in scherm weg-modus, en naar je toe of van je af in tafelbladmodus. Een tablet waarvan de natuurlijke stand liggend is, toont in plaats daarvan schermrotaties, zoals **Schermrotatie 90°**. De instellingen veranderen de vergrendelingen voor de schermgrootte die in gebruik is, gevouwen of ontvouwen, en het gebaar verandert dezelfde vergrendelingen.

Wanneer je een telefoon plat legt na hem omhoog te hebben gehouden, gaat SandFly ervan uit dat deze naar je toe was gericht, tenzij je erop typte in scherm weg-modus. Een tablet of ontvouwen vouwtelefoon die rechtop wordt gehouden, wordt aangenomen naar je toe gericht te zijn, en een die zijwaarts wordt gehouden, wordt aangenomen van je af gericht te zijn, zoals bij typen met het scherm van je af. Als je een tablet naar je toe gericht vasthoudt of neerzet, zet je **Braille** > **Brailletoetsenbord** > **Rechtop gehouden tablet naar buiten gericht** uit. Een tablet die op elke manier omhoog wordt gehouden, gebruikt dan de tafelindeling naar je toe gericht, met je duimen op de onderrand. De instelling staat standaard aan, en is ook een leesinstelling, in de groep **Weergave** van **Leesinstellingen**.

Beperkingen:

- Een telefoon die plat is opengevouwen, en die niet is opgetild sinds het scherm aanging, volgt de schermrotatie, en verwacht met automatisch draaien uit de oplaadpoort aan de linkerkant. Het apparaat op de tafel draaien, of de oriëntatie vergrendelen, corrigeert dit.
- Een telefoon die met het scherm van je af omhoog werd gehouden en plat werd gelegd zonder te typen, wordt aangenomen naar je toe gericht te zijn. De oriëntatie vergrendelen corrigeert dit.
- Draaien op de tafel vereist een rotatievectorsensor voor spelbesturing. Apparaten zonder zo'n sensor volgen nog steeds hoe ze worden opgehouden.
- Het bijhouden van hoe het apparaat wordt vastgehouden, houdt de versnellingsmeter actief terwijl het scherm aan is.

#### Genegeerde randen {#braille-keyboard-ignored-edges}

Om te voorkomen dat de handen die het apparaat vasthouden typen, stel je een breedte in voor elke rand van het brailletoetsenbord in de groep **Genegeerde randen** van **Braille** > **Brailletoetsenbord**: **Bovenrand**, **Onderrand**, **Linkerrand** en **Rechterrand**, van **Uit** tot 3 cm. Een vinger die binnen die afstand van de rand neerkomt, wordt genegeerd tot hij optilt, ook als hij naar binnen beweegt: hij typt geen punten, maakt geen gebaar, en telt niet mee voor de vingers van een gebaar, een vasthouden of het updaten van de positie van de punten. De andere vingers typen zoals gewoonlijk. Alle vier staan standaard uit.

De randen zijn benoemd zoals je het apparaat vasthoudt, net als de swipes: de bovenrand is de rand waar een swipe omhoog naartoe gaat.

- In scherm weg-modus is de linkerrand aan je linkerkant zoals je het apparaat vasthoudt, wat de rechterkant van het scherm is, van voren gezien.
- In tafelbladmodus is de onderrand de rand die het dichtst bij je is.
- In de lei-en-griffelmodi zijn de randen die van het scherm zoals het wordt weergegeven.
- Wanneer de punten met het apparaat meedraaien, draaien de randen mee.

Breedtes die samen de hele breedte of de hele hoogte van het toetsenbord bedekken, worden niet toegepast.

#### Brailletalen {#braille-keyboard-languages}

- **Talen**: de brailletabellen die het toetsenbord en brailleleesregels kunnen gebruiken. Kies **Taal toevoegen** om er een toe te voegen. Japanse braille heeft een woordenboek van ongeveer 15 MB nodig, dat SandFly downloadt wanneer je de taal toevoegt. **Roemeens** is zespuntsvolledige braille: punten 46 hoofdletter, punten 56 hoofdletterwoord, punten 3456 cijferteken, punten 2356 haakjes, en UEB-tekens voor operatoren; **8-punts computerbraille Roemeens** gebruikt één achtpuntscel per teken. **Indonesisch** volgt de Indonesische standaard, met Tusing als kortschrift: punt 6 hoofdletter, punten 3456 cijferteken, punt 2 scheidingsteken voor duizendtallen en punten 46 decimale komma. **Afrikaans** volgt de Unified Braille Code van Zuid-Afrika: volledige braille is UEB graad 1, en kortschrift heeft de Afrikaanse samentrekkingen. **Georgisch** is zespuntsvolledige braille met punten 3456 als cijferteken. **Taal toevoegen** > **Unicode-braille**, aan het einde van de lijst, heeft **Unicode-braille** en **8-punts braille Unicode**, die elke cel typen als het Unicode-brailleteken ervan, zoals ⠞ voor punt 2, 3, 4 en 5; een spatie is de lege braillecel U+2800, die SandFly uitspreekt als "lege braillecel". Ze zijn alleen voor typen en zijn geen keuzes voor **Voorkeurstaal voor lezen** op brailleleesregels.
- **Voorkeurstaal voor typen**: de tabel waarmee het toetsenbord begint.
- **Gewenst brailleniveau**: **Kortschrift** of **Volledige braille**. De standaardwaarde is volledige braille.

Om tijdens het typen naar de volgende taal te wisselen, houd je de punten 4, 5 en 6 vast en swipe je omlaag. SandFly zet kortschrift aan of uit zoals het was toen je die taal het laatst gebruikte, en kondigt de taal en het niveau aan. Spraak wisselt naar je eerste stemprofiel in die taal, als je er een hebt, en terug naar **SandFly-standaard** wanneer de nieuwe taal er geen heeft. Unicode-braille houdt de stem die in gebruik is. Zie [](#speech). Toetsenbordecho van de tekens die je typt en verwijdert, wordt voorgelezen met de stem van de taal van de tabel, wanneer de taal in **Spraak** > **Stemmen per taal** staat en **Automatisch van taal wisselen** aan staat. Zie [](#speech-voices-by-language).

**Braille** > **Brailletoetsenbord** > **Talen** > **Geïmporteerde tabellen** toont liblouis-brailletabellen die je uit bestanden hebt geïmporteerd, en de bestanden die ze opnemen. Elke tabel is een taal van het brailletoetsenbord en van brailleleesregels.

1. Kies **Importeren uit bestand**.
2. Selecteer de tabel, een `.ctb`-, `.utb`- of `.tbl`-bestand, samen met de `.cti`-, `.uti`- en `.dis`-bestanden die de tabel opneemt en die geen meegeleverde liblouis-tabellen zijn.

SandFly compileert elke tabel met liblouis voordat het de bestanden importeert, en importeert er geen als een tabel een bestand opneemt dat ontbreekt of niet compileert. Een nieuwe geïmporteerde tabel wordt aan **Talen** toegevoegd. Om de tabel opnieuw toe te voegen nadat je hem hebt verwijderd, kies je **Taal toevoegen** > **Geïmporteerde tabellen**. Een bestand importeren met de naam van een geïmporteerd bestand vervangt dat bestand. Een bestand mag maximaal 4 MB zijn, en er kunnen maximaal 30 tabellen, 200 bestanden en 32 MB in totaal zijn. Een tabel die liblouis niet binnen 2 minuten compileert, wordt niet geïmporteerd. Een grote tabel kan een minuut of langer nodig hebben om te compileren de eerste keer dat het brailletoetsenbord of een brailleleesregel hem gebruikt nadat SandFly start. Om een tabel of bestand te verwijderen, kies je het, en dan **Verwijderen**.

De tabel krijgt de naam uit zijn regel `#-display-name:`, of anders zijn bestandsnaam zonder extensie. Een tabel met `#+dots: 8` gebruikt het achtpuntstoetsenbord, een tabel met `#+contraction: full` of `#+contraction: partial` wordt als kortschrift getypt, en een tabel met `#+language:` verandert de stem en de toetsenbordtaal zoals andere tabellen doen. Geïmporteerde tabellen maken geen deel uit van back-ups van instellingen.

#### Aangepaste brailletekens {#braille-keyboard-custom-characters}

**Braille** > **Brailletoetsenbord** > **Aangepaste brailletekens** toont tekens of teksten die worden getypt met braillecellen die je zelf kiest, elk voor één brailletabel. Een item krijgt voorrang boven de regels van de tabel, op het brailletoetsenbord en op een brailleleesregel, voor typen en voor de getoonde braille.

1. Kies **Teken toevoegen**.
2. Voer het **Teken of tekst** in.
3. Voer de **Punten** van elke cel in, met cellen gescheiden door koppeltekens, zoals `2356` of `456-2356`.
4. Kies de **Brailletabel**.

Een teken opnieuw invoeren voor dezelfde tabel vervangt het eerdere item. Regels van de tabel die meer cellen omvatten, zoals samentrekkingen, en regels voor tekens binnen getallen, kunnen nog steeds voorrang krijgen. **Exporteren naar bestand** en **Importeren uit bestand** bewaren en lezen de lijst als een itembestand; zie [](#api-item-files).

#### Emoji zoeken {#braille-keyboard-emoji}

1. Houd de punten 4, 5 en 6 vast en swipe naar rechts.
2. Typ woorden van de emojinaam in volledige braille van de toetsenbordtaal. SandFly leest elk teken en de eerste emoji waarvan de naam elk woord bevat, met het aantal overeenkomsten. Een teken dat geen emoji overlaat, wordt weggelaten.
3. Swipe omlaag of omhoog voor de volgende of vorige emoji. Swipe naar rechts voor een spatie tussen woorden, en naar links om te verwijderen.
4. Swipe naar rechts met twee vingers om de emoji in te voegen. De zoekopdracht blijft open voor een volgende.

Elk ander gebaar sluit het zoeken. De namen zijn de Unicode CLDR-namen in de taal van de brailletabel, of in het Engels waar CLDR geen naam heeft. Huidskleurvarianten worden niet aangeboden, en een zoekopdracht vindt tot 100 emoji.

#### Dicteren {#braille-keyboard-dictate}

1. Houd punt 4 vast en swipe naar rechts. Er klinkt een geluidssignaal en de opname start.
2. Spreek.
3. Houd punt 4 vast en swipe opnieuw naar rechts. Er klinkt een tweede geluidssignaal, en SandFly typt de tekst bij de cursor, na de braille die tot dan toe is getypt.

Het brailletoetsenbord blijft open. Dicteren gebruikt de instellingen in **Typen** > **Dicteren**; zie [](#typing-dictate). Om het gebaar te wijzigen, ga je naar **Braille** > **Brailletoetsenbord** > **Gebaren** > **Algemene bediening** > **Dicteren**.

#### Suggesties voor automatisch aanvullen {#braille-keyboard-suggestions}

Sommige apps tonen suggesties voor de tekst die je typt, zoals contacten gefilterd op de naam die in het ontvangersveld van Berichten is getypt, de vervolgkeuzelijst van een veld, of suggesties voor automatisch invullen en datalist-suggesties op webpagina's. Het brailletoetsenbord bedekt ze, en heeft daarom gebaren ervoor:

| Gebaar | Actie |
| --- | --- |
| Houd de punten 5 en 6 vast, swipe omlaag | Volgende suggestie voor aanvullen |
| Houd de punten 5 en 6 vast, swipe omhoog | Vorige suggestie voor aanvullen |
| Houd de punten 5 en 6 vast, swipe naar rechts | Suggestie voor aanvullen kiezen |

De gebaren voor volgende en vorige lezen de suggestie voor. Bij de eerste of laatste suggestie leest SandFly deze opnieuw voor. **Suggestie voor aanvullen kiezen** typt de tot dan toe getypte braille in het veld, klikt op de suggestie waar je naartoe bent gegaan, of op de eerste, en leest deze voor. Zonder suggesties kondigt SandFly "Geen suggesties voor automatisch aanvullen" aan. Het vasthouden van de punten 2 en 3 werkt hetzelfde.

Met **Braille** > **Brailletoetsenbord** > **Woordsuggesties** aan gaan dezelfde gebaren door woordsuggesties waar de app geen suggesties voor automatisch aanvullen toont: correcties en langere woorden voor het woord dat je typt, zoals "keyboard" voor "keyb", uit de woordenlijsten van het SandFly-toetsenbord. **Suggestie voor aanvullen kiezen** typt de tot dan toe getypte braille in het veld, zet de woordsuggestie waar je naartoe bent gegaan, of de eerste, in plaats van het woord, gevolgd door een spatie, en leest deze voor. Waar de app suggesties voor automatisch aanvullen toont, gaan de gebaren door die suggesties. **Woordsuggesties** staat standaard uit.

Met **Braille** > **Brailletoetsenbord** > **Suggesties voor volgend woord** ook aan gaan de gebaren na een woord en een spatie, of aan het begin van een zin, door de woorden die het meest waarschijnlijk volgen, zoals "you" na "thank", en typt **Suggestie voor aanvullen kiezen** het woord met een spatie erachter. Dit vereist het contextmodel van de taal, dat bij het gedownloade woordenboek hoort: stel **Typen** > **Spelling** > **Spellingcontrole** in op **Gedownload woordenboek** en kies **Woordenboek downloaden**. **Suggesties voor volgend woord** staat standaard uit.

Woordsuggesties gebruiken de woordenlijst van de typtaal voor braille, of de **Taal van de woordenlijst** als dat dezelfde taal is, zoals Engels (VK) met Unified English Braille. Typtalen voor braille zonder woordenlijst hebben geen woordsuggesties. De instellingen van de spellingcontrole in **Typen** > **Spelling** zijn van toepassing. Woordsuggesties worden niet gebruikt in wachtwoord-, e-mailadres-, webadres- en getalvelden, en ook niet in velden die zijn gemarkeerd om geen suggesties te tonen. Zie [](#keyboards-word-suggestions).

Wanneer het aantal suggesties verandert terwijl je typt, kondigt SandFly dit aan, zoals "3 suggesties voor automatisch aanvullen". Om dit uit te zetten, zet je **Braille** > **Brailletoetsenbord** > **Suggesties voor automatisch aanvullen aankondigen** uit. Standaard aan.

SandFly neemt als suggesties een pop-upvenster boven de app, zoals een vervolgkeuzelijst, of anders de eerste lijst na het tekstveld in zijn venster. Alleen de suggesties op het scherm zijn bereikbaar; het aangekondigde aantal kan suggesties verderop in de lijst omvatten. Om de gebaren te wijzigen, ga je naar **Braille** > **Brailletoetsenbord** > **Gebaren** > **Algemene bediening**.

#### Afkortingen {#braille-keyboard-abbreviations}

Met **Braille** > **Brailletoetsenbord** > **Afkortingen uitschrijven** aan zet een spatie of nieuwe regel die na een afkorting wordt getypt de tekst waarvoor die staat ervoor in de plaats, en SandFly spreekt de tekst uit. De afkorting wordt vergeleken met de tekst waarnaar de braille is vertaald, niet met de cellen, dus het werkt in volledige braille en kortschrift met elke brailletabel. Er mag een leesteken tussen staan: almt. gevolgd door een spatie typt de tekst gevolgd door ". ". **Afkortingen uitschrijven** staat standaard uit.

Om een uitschrijving ongedaan te maken, swipe je direct daarna naar links, het standaardgebaar voor verwijderen. De afkorting komt terug zoals getypt, met de spatie of nieuwe regel, en SandFly zegt "almt, uitbreiding ongedaan gemaakt". **Tekst sturen** laat een afkorting aan het einde van de tekst staan zoals getypt.

**Braille** > **Brailletoetsenbord** > **Afkortingen** opent de lijst met afkortingen van het SandFly-toetsenbord, ook in **Typen** > **Fysiek toetsenbord** > **Afkortingen**: de afkortingen die je daar toevoegt, werken met beide toetsenborden. Ze worden uitgeschreven zoals op het SandFly-toetsenbord, inclusief de regels voor hoofdletters; zie [](#keyboards-abbreviations). De UEB-verkortingen van het SandFly-toetsenbord worden niet gebruikt, omdat de brailletabellen hun eigen hebben. Afkortingen worden niet gebruikt in wachtwoord-, e-mailadres-, webadres- en getalvelden, en ook niet in velden die zijn gemarkeerd voor geen suggesties.

#### Overige instellingen van het brailletoetsenbord {#braille-keyboard-settings}

In **Braille** > **Brailletoetsenbord**:

- **Verwissel de linker- en rechterpunten**: punt 1, 2 en 3 wisselen van plaats met punt 4, 5 en 6. Standaard uit.
- **Wissel de bovenste en onderste punten om**: punt 1 wisselt van plaats met punt 3, en punt 4 met punt 6. Standaard uit. Je kunt beide wissels aanzetten.
- **Typegeluiden**: speelt een geluid voor elk teken, en elk een geluid voor spatie, verwijderen en nieuwe regel, op het SandFly-geluidsvolume. Een geluidsthema kan deze vervangen. Standaard uit. Zie [](#sound).
- **"Tekst indienen" zeggen**: kondigt "Tekst indienen" aan wanneer je tekst indient met een tweevingerswipe omhoog. Standaard aan.
- **Toetsenbord open laten na verzenden**: het brailletoetsenbord blijft open nadat Tekst sturen op de verzendknop naast het veld drukt. Met deze instelling uit verdwijnt het na elke keer Tekst sturen. Standaard uit.
- **Suggesties voor automatisch aanvullen aankondigen**: kondigt het aantal suggesties voor automatisch aanvullen van de app aan wanneer dit verandert. Standaard aan. Zie [](#braille-keyboard-suggestions).
- **Woordsuggesties**: de gebaren voor suggesties voor aanvullen gaan door correcties en langere woorden voor het getypte woord waar de app geen suggesties toont. Standaard uit. Zie [](#braille-keyboard-suggestions).
- **Suggesties voor volgend woord**: met **Woordsuggesties** aan gaan de gebaren na een woord en een spatie door de woorden die waarschijnlijk volgen. Standaard uit. Zie [](#braille-keyboard-suggestions).
- **Afkortingen uitschrijven**: een spatie of nieuwe regel na een afkorting uit **Afkortingen** zet de tekst waarvoor die staat ervoor in de plaats. Standaard uit. Zie [](#braille-keyboard-abbreviations).
- **Afkortingen**: de afkortingen en de tekst waarvoor elk staat, dezelfde lijst als in **Typen** > **Fysiek toetsenbord**. Zie [](#braille-keyboard-abbreviations).
- **Terug naar het vorige toetsenbord**: wanneer je het brailletoetsenbord verbergt met **Toetsenbord verbergen**, of het tekstveld ervan verlaat, schakelt SandFly terug naar het toetsenbord dat je ervoor gebruikte. **Overschakelen naar volgend toetsenbord** schakelt er ook naar terug. Tekst sturen, het scherm uitzetten en het scherm draaien veranderen het toetsenbord niet. Open het brailletoetsenbord opnieuw met **Overschakelen naar brailletoetsenbord**. Dit geldt niet terwijl een brailleleesregel is verbonden. Standaard uit.
- **Zinnen met hoofdletter beginnen**: typt de eerste letter van een zin als hoofdletter, aan het begin van een veld, na een nieuwe regel, en na een punt, vraagteken of uitroepteken gevolgd door een spatie. Dit verandert niets in wachtwoord-, e-mailadres-, webadres- of getalvelden. Standaard uit.

Het brailletoetsenbord gebruikt dezelfde trillingseffecten als de rest van SandFly. Tekst indienen trilt zoals het sluiten of wisselen van het toetsenbord doet. Een teken verwijderen heeft een eigen trilling. Verwijderen in een leeg veld speelt een zachte trilling die wegsterft.

Terwijl het brailletoetsenbord wordt getoond, voeren gebaren alleen opdrachten uit die geen venster openen, zoals navigatie, leesinstellingen en **Dicteren**, zodat er geen venster over het toetsenbord opent. Braillecommando's openen nog steeds erover. Zie [](#braille-commands).

### Braillecommando's {#braille-commands}

Met braillecommando's kun je SandFly-opdrachten uitvoeren door braillecellen op het scherm te typen, zoals op het brailletoetsenbord. Vanuit braillecommando's kun je ook zoeken naar een app op naam, tekst op het scherm vinden, en in tekstvelden typen. Braillecommando's vereisen Android 11 of later, en zijn niet beschikbaar op horloges.

#### Gebruik braillecommando's {#braille-commands-use}

Om braillecommando's te tonen, doe je een van de volgende:

- Voer de opdracht **Braillecommando's**, in de groep **Braille** van **Commando's**, uit. Deze heeft standaard geen gebaar. Zie [](#commands).
- Houd op het brailletoetsenbord de punten 4, 5 en 6 vast en swipe naar links.

Een geluidssignaal speelt, en SandFly kondigt "Braillecommando's" aan, met de naam van het braillecommandoprofiel dat in gebruik is. De punten bedekken het scherm, ingedeeld zoals op het brailletoetsenbord. Typ een cel om de opdracht ervan uit te voeren. Voor een cel zonder opdracht kondigt SandFly "Geen commando voor" en de punten aan.

Braillecommando's blijven open na elke opdracht, totdat je met twee vingers omlaag swipet of het scherm uitgaat. Een opdracht die een menu of dialoogvenster van SandFly erover opent, sluit ze. Ze worden niet getoond over het vergrendelscherm.

Houd de punten 4, 5 en 6 vast en swipe naar links om naar de volgende modus te wisselen: van braillecommando's naar appzoeken, dan naar typen wanneer een tekstveld wordt bewerkt, anders terug naar braillecommando's.

Op Android 13 en later blijven de punten op het scherm voor typen. Wanneer een tekstveld invoer aanneemt, zoals nadat je het met punten 3 6 hebt geactiveerd, kondigt SandFly "Typen" aan, en typen cellen in het veld met de brailletabel en het brailleniveau van het brailletoetsenbord. De gebaren zijn die van het brailletoetsenbord, en gebaren met SandFly-opdrachten voeren die uit; zie [](#braille-keyboard-gestures). Wanneer het veld geen invoer meer aanneemt, worden braillecommando's weer getoond. Andere schermtoetsenborden blijven verborgen terwijl de punten worden getoond, en het toetsenbord in gebruik verandert niet.

Op Android 12 en eerder wisselt typen naar het brailletoetsenbord, en worden braillecommando's weer getoond wanneer het sluit.

Bij braillecommando's gaan swipes naar rechts en links naar het volgende en vorige item, bewegen swipes omhoog en omlaag op de leesinstelling, kiezen drievingerswipes naar rechts en links de leesinstelling, en opent de drievingerswipe omhoog het SandFly-menu, volgens de gebaren van het brailletoetsenbord voor spatie, verwijderen, de cursor, granulariteit en opties.

De standaardcellen zijn de spatieakkoorden van een brailleleesregel zonder spatie, zodat een cel uitvoert wat spatie met dezelfde punten op een leesregel uitvoert. Zie [](#braille-displays-commands). De standaardcellen zijn:

| Cel | Opdracht |
| --- | --- |
| Punt 1 | **Vorig item** |
| Punt 4 | **Volgend item** |
| Punten 1 2 | **Terug** |
| Punten 1 6 | **Vorige tekst zoeken** |
| Punten 2 3 | **Vorige leesinstelling** |
| Punten 2 5 | **Volgende tekst zoeken** |
| Punten 2 6 | **Leesinstellingen lager of vooruit verplaatsen** |
| Punten 3 4 | **Schermzoeken** |
| Punten 3 5 | **Leesinstellingen hoger of achteruit verplaatsen** |
| Punten 3 6 | **Activeren** |
| Punten 4 5 | **Op Tab drukken** |
| Punten 5 6 | **Volgende leesinstelling** |
| Punten 1 2 3 | **Focus op eerste item op het scherm plaatsen** |
| Punten 1 2 4 | **Tekst zoeken** |
| Punten 1 2 5 | **Start** |
| Punten 1 3 4 | **SandFly-menu openen** |
| Punten 1 3 5 | **Vooruit scrollen** |
| Punten 1 5 6 | **Media afspelen of pauzeren** |
| Punten 2 3 4 | **Spraak aan- of uitzetten** |
| Punten 2 4 5 | **Op Shift+Tab drukken** |
| Punten 2 4 6 | **Terug scrollen** |
| Punten 3 5 6 | **Tikken en vasthouden** |
| Punten 4 5 6 | **Focus op laatste item op het scherm plaatsen** |
| Punten 1 2 3 4 | **Alle apps** |
| Punten 1 2 3 5 | **Overzicht** |
| Punten 1 2 5 6 | **Vorig venster** |
| Punten 1 3 4 5 | **Meldingen** |
| Punten 2 3 4 5 | **Volgend venster** |
| Punten 1 2 3 4 5 | **Snelle instellingen** |

**Tekst zoeken**, **Volgende tekst zoeken**, **Vorige tekst zoeken** en **Activeren** gebruiken cellen die op een brailleleesregel niets uitvoeren.

#### Zoek naar een app {#braille-commands-apps}

In appzoeken typ je de naam van een app in volledige braille van de toetsenbordtaal van het brailletoetsenbord. SandFly kondigt de eerste app aan waarvan de naam, of een woord erin, met de letters begint, zoals "Agenda, 1 van 3". Een cel die geen app vindt, wordt weggelaten, en SandFly kondigt "Geen apps" aan.

- Swipe omlaag of omhoog voor de volgende of vorige app.
- Swipe naar links om de laatste cel te verwijderen, en swipe naar links met twee vingers om te wissen.
- Swipe omhoog met twee vingers om de app te openen, of swipe omhoog met drie vingers om deze in gesplitst scherm te openen. Als je appzoeken vanuit braillecommando's hebt geopend, worden braillecommando's weer getoond boven de app.
- Swipe naar rechts om de snelkoppelingen van de app te tonen, die aanraken en vasthouden van het pictogram op het startscherm toont, zoals een nieuw bericht. SandFly kondigt de eerste snelkoppeling aan, zoals "Opstellen, 1 van 3", of "Geen snelkoppelingen". Swipe omlaag of omhoog voor de volgende of vorige snelkoppeling, swipe omhoog met twee vingers om deze te openen, en swipe naar links om terug te gaan naar de app. Een cel typen gaat ook terug naar appzoeken. Snelkoppelingen die een app toevoegt terwijl deze draait, worden getoond zoals bij de opdrachten van **App-snelkoppelingen**; zie [](#gestures-app-shortcuts).
- Houd de punten 4, 5 en 6 vast en swipe omlaag om naar de volgende taal van het brailletoetsenbord te wisselen, zoals op het brailletoetsenbord. De tot dan toe getypte cellen worden gewist.
- Swipe omlaag met twee vingers om te sluiten.

Appzoeken sluit na 15 seconden zonder aanraking. Om appzoeken direct te openen, voer je **Typ de naam van een app in braille om deze te openen** uit, in de groep **Systeemacties** van **Commando's**. Om de naam van een app op een fysiek toetsenbord te typen, zie [](#keyboards-app-search).

#### Vind tekst op het scherm {#braille-commands-find}

**Tekst zoeken**, **Volgende tekst zoeken** en **Vorige tekst zoeken** staan in de groep **Braille** van **Commando's**, en hebben standaard braillecellen.

1. Voer **Tekst zoeken** uit. SandFly kondigt "Typ te zoeken tekst" aan.
2. Typ de tekst in volledige braille. Swipe naar rechts voor een spatie, swipe naar links om te verwijderen, en swipe naar links met twee vingers om te wissen. Houd de punten 4, 5 en 6 vast en swipe omlaag om naar de volgende taal van het brailletoetsenbord te wisselen; dit wist de tot dan toe getypte tekst.
3. Swipe omhoog of naar rechts met twee vingers. Focus verplaatst naar het volgende item dat de tekst bevat.

**Tekst zoeken** gaat verder vanaf de top van het scherm wanneer het de onderkant bereikt, en SandFly kondigt "Vanaf het begin" aan. **Volgende tekst zoeken** en **Vorige tekst zoeken** zoeken opnieuw naar dezelfde tekst, na of voor het item met focus, zonder opnieuw te beginnen. Wanneer nog geen tekst is gevonden, beginnen ze zoals **Tekst zoeken** doet. Swipe met twee vingers omlaag om te stoppen zonder te vinden. SandFly bewaart de tekst tot braillecommando's sluiten.

#### Typ een commando {#braille-commands-command-line}

**Een commando typen in braille**, in de groep **Systeemacties** van **Commando's**, voert een spraakopdracht uit die in braille is getypt. Deze heeft standaard geen gebaar, en je kunt er een braillecel aan geven. Zie [](#braille-commands-cells).

1. Voer **Een commando typen in braille** uit. SandFly kondigt "Typ een commando" aan.
2. Typ het commando in volledige braille, zoals "bel Anna" of de naam van een macro. Swipe naar rechts voor een spatie, swipe naar links om te verwijderen, en swipe naar links met twee vingers om te wissen. Houd de punten 4, 5 en 6 vast en swipe omlaag om naar de volgende taal van het brailletoetsenbord te wisselen; dit wist de tot dan toe getypte tekst.
3. Swipe omhoog of naar rechts met twee vingers. Het commando wordt uitgevoerd zoals dezelfde woorden als spraakopdracht. Zie [](#voice-commands-typed).

Swipe omhoog met één vinger voor het commando dat je daarvoor hebt getypt, en nog eens voor oudere, en swipe omlaag voor nieuwere. SandFly bewaart de laatste 20 commando's die in braille of op een toetsenbord zijn getypt totdat SandFly stopt.

Swipe omlaag met twee vingers om te sluiten zonder een commando uit te voeren, en SandFly kondigt "Commando-invoer gesloten" aan. Als je vanuit braillecommando's bent begonnen, worden in plaats daarvan braillecommando's weer getoond, ook nadat het commando is uitgevoerd. De opdrachtregel sluit na 15 seconden zonder aanraking.

#### Verander de cellen {#braille-commands-cells}

Ga naar **Braille** > **Braillecommando's**. Het scherm toont elke cel met zijn opdracht, zoals "Punten 1 2 5: Start".

- Om een cel toe te voegen, kies je **Braillecommando toevoegen**, kies je een groep en een opdracht, en typ je dan de cel. SandFly toont de punten om deze te typen.
- Om een cel te wijzigen, kies je deze, en daarna **Opdracht kiezen**, **Braillecel wijzigen** of **Verwijderen**.
- Als de cel al een andere opdracht uitvoert, biedt een dialoogvenster aan deze voor de nieuwe opdracht te gebruiken. Kies **Vervangen**.
- **Standaardwaarden herstellen**, getoond nadat je de cellen hebt gewijzigd, geeft de cellen hun standaardwaarden terug.

Je kunt een opdracht ook een cel geven vanuit zijn eigen scherm in **Commando's**, in de sectie **Braillecellen**. Zie [](#commands).

#### Braillecommando's in apps en profielen {#braille-commands-profiles}

Een cel voert de opdracht uit van het braillecommandoprofiel dat in gebruik is, anders de opdracht die de app op de voorgrond geeft, anders de standaardopdracht.

- **Braillecommando's in apps**: kies **App toevoegen**, kies een app, en voeg dan cellen toe zoals voor de standaardwaarden. In een app stopt **Niet toegewezen** een cel met het uitvoeren van zijn standaardopdracht. **App verwijderen** verwijdert de app en zijn cellen, nadat je dit hebt bevestigd als de app meer dan één cel heeft.
- **Braillecommandoprofielen**: kies **Braillecommandoprofiel toevoegen**, voer een naam in, en voeg dan cellen toe. Kies in een profiel **Hernoemen** of **Braillecommandoprofiel verwijderen**.
- **Braillecommandoprofiel in gebruik**: getoond wanneer er een profiel is. Kies **Standaard** of een profiel.

De opdrachten **Braillecommandoprofiel kiezen**, **Volgend braillecommandoprofiel** en **Vorig braillecommandoprofiel** staan in de groep **Braille** van **Commando's**, en elk profiel heeft een opdracht **Braillecommandoprofiel gebruiken** in de groep **Braillecommandoprofielen**. Je kunt ze gebaren, toetsen of braillecellen geven. Zie [](#commands).

### Brailleleesregels {#braille-displays}

SandFly toont tekst op brailleleesregels en neemt opdrachten en invoer aan van hun toetsen. Het ondersteunt leesregels die via Bluetooth of USB zijn verbonden, en leesregels die door andere apps worden geleverd.

Op Android 13 en later gaat wat je op de leesregel typt naar het gefocuste tekstveld met elk toetsenbord in gebruik, en verandert het verbinden van een leesregel het toetsenbord niet. Op Android 12 en eerder heeft typen op de leesregel het brailletoetsenbord nodig, en schakelt SandFly ernaar over wanneer een leesregel verbindt.

#### Verbind een brailleleesregel {#braille-displays-connect}

1. Ga naar **Braille** > **Brailleleesregel**.
2. Zet **Brailleleesregel gebruiken** aan. Als SandFly een machtiging nodig heeft, zoals Apparaten in de buurt, of Bluetooth is uit, toont een banner boven in wat je moet doen.
3. Zet Bluetooth aan op de leesregel, of verbind deze met een USB-kabel.
4. Kies onder **Apparaten** de leesregel, en kies dan **Verbinden**. Als de leesregel niet wordt vermeld, kies je **Nieuw apparaat zoeken**.

Een leesregel in de lijst is **Actief** terwijl verbonden, **Opgeslagen, beschikbaar** of **Beschikbaar** wanneer deze kan verbinden, of **Opgeslagen** wanneer deze buiten bereik is. Kies een opgeslagen leesregel voor **Verbinding verbreken** of **Vergeten**. Met **Automatisch verbinding maken** aan, verbinden opgeslagen leesregels wanneer ze in de buurt zijn. Standaard aan.

Op Android 15 en later verbindt SandFly ook met leesregels die de HID-braillestandaard gebruiken, via Bluetooth of USB. De lijst toont elk Bluetooth-apparaat dat HID aanbiedt, dus andere HID-apparaten, zoals toetsenborden, kunnen erin voorkomen; verbinden controleert of het apparaat een brailleleesregel is. Een USB-apparaat dat SandFly niet kent, maar dat een HID-brailleleesregel zou kunnen zijn, verbindt wanneer het wordt aangesloten terwijl **Brailleleesregel gebruiken** aan staat en er geen leesregel is verbonden; Android vraagt of SandFly het mag gebruiken. Toetsenborden en muizen worden niet geprobeerd.

EuroBraille-leesregels worden ondersteund, inclusief de b.note, b.note 2, b.book en b.book 2, met hun toetsenblokken en navigatietoetsen.

#### Brailleleesregels met meerdere regels {#braille-displays-multi-line}

SandFly gebruikt elke rij van een leesregel met meerdere rijen cellen.

- **Canute 360** (USB) en leesregels met meerdere rijen die de HID-braillestandaard gebruiken, zoals de Monarch: de bovenste rij is de brailleregel. De rijen eronder tonen de rest van het item, en daarna de items die erna op het scherm staan, elk beginnend op een nieuwe rij. Pannen verplaatst per pagina. Wanneer de rest van het item wordt getoond, gaat omlaag pannen naar het eerste item dat de pagina niet volledig toont. Op een Canute gaat de toets links van een rij naar het item op die rij; de toets van de bovenste rij activeert het item. Back en Forward pannen, Menu activeert, Menu met Back of Forward gaat naar het vorige of volgende item, en Refresh met Back of Forward gaat naar de boven- of onderkant van de pagina. Help opent de help voor de brailleleesregel, en Help met Back, Menu of Forward gaat terug, gaat naar het startscherm of opent het SandFly-menu. De cursor knippert niet op een Canute, omdat de rijen ervan langzaam verversen.
- **Dot Pad** (USB of Bluetooth): de brailletekstregel is de brailleregel. **Grafisch gebied van Dot Pad** stelt in wat het pinnengebied erboven toont: **Tekst**, de rest van het item en de items erna in 7 rijen braille, of **Afbeelding van gefocust item**, een voelbare afbeelding van het gefocuste item, genomen van het scherm. Een Dot Pad verbindt via Bluetooth zonder koppelen. De pantoetsen ervan pannen. Van de vier functietoetsen gaan F1 en F4 naar het vorige en volgende item, pannen F2 en F3, activeert F1 met F4, en gaat F2 met F3 terug.

**Volgende items tonen op leesregels met meerdere regels** zet de items na het gefocuste item uit, zodat de andere rijen alleen de rest van het item tonen. Standaard aan.

Beperkingen: de afbeeldingen worden alleen op basis van contrast van het scherm gemaakt, dus foto's worden getoond als omtrekken en vormen. Een Dot Pad zonder brailletekstregel gebruikt zijn pinnengebied als rijen tekst. Routeertoetsen op andere rijen dan de bovenste werken alleen waar de leesregel ze doorgeeft.

#### Instellingen van de brailleleesregel {#braille-displays-settings}

In **Braille** > **Brailleleesregel** heeft de groep **Talen en opdrachten**:

- **Talen**: de brailletabellen in gebruik, gedeeld met het brailletoetsenbord. Zie [](#braille-keyboard-languages).
- **Voorkeurstaal voor lezen** en **Voorkeurstaal voor typen**: de tabellen voor tekst die op de leesregel wordt getoond en voor typen erop. Terwijl je in Unicode-braille typt, toont de leesregel de tekst van het veld in de leestaal.
- **Secundaire brailletabel**: een tweede tabel, uit **Talen**, voor tekens die de tabel van de leestaal niet definieert, zoals Chinese tekens in Engelse tekst. De andere letters van hetzelfde schrift in een woord met zo'n teken, zoals een Grieks woord met accenten, worden er ook in getoond. Tekstvelden, typen en het brailletoetsenbord gebruiken alleen de lees- en typtaal. Standaard **Geen**.
- **Gewenst brailleniveau**: **Kortschrift** of **Volledige braille**.
- **Het woord bij de cursor in volledige braille tonen**: toont in kortschrift het woord bij de cursor van een tekstveld in volledige braille. Standaard uit.
- **Braillecode voor wiskunde**: **Nemeth** of **UEB technisch**, voor vergelijkingen en LaTeX op de leesregel. Standaard **Nemeth** als de taal van het apparaat Engels (Verenigde Staten) is, anders **UEB technisch**. Zie [](#reading-math). Om met de toetsen van de leesregel door een vergelijking te gaan, zie [](#reading-math-explore).
- **LaTeX als wiskunde tonen**: toont LaTeX in items die geen tekstvelden zijn als wiskundebraille, bij Nemeth tussen de openings- en sluitingsindicatoren van de Nemeth Code. Standaard aan; uit toont de LaTeX-tekens.
- **Opgemaakte letters als gewone letters tonen**: toont letters en cijfers die met Unicode-tekens zijn opgemaakt, zoals wiskundige vette, cursieve, script- of dubbelgestreepte letters (𝐁, 𝑥, ℝ), letters van volle breedte, omcirkelde letters en ligaturen zoals ﬁ, als de gewone letters. Brailletabellen hebben geen cellen voor deze tekens. Standaard aan. Tekstvelden tonen hun tekst zoals die is.
- **Opdrachten voor brailleleesregels**: de toetsen van elke opdracht. Zie [](#braille-displays-keys).
- **Braille-elementen**: de afkortingen die de leesregel toont voor elementen op het scherm, zoals "knp" voor een knop of "lnk" voor een link.
- **Opdrachten voor brailleleesregel oefenen**: druk, terwijl een leesregel is verbonden, op een toets om zijn opdracht te horen.

De groep **Algemeen** heeft:

- **Automatisch verbinding maken**: zie [](#braille-displays-connect).
- **Schermtoetsenbord verbergen**: houdt andere schermtoetsenborden verborgen terwijl een brailleleesregel is verbonden. Op Android 12 en eerder toont het brailletoetsenbord nog steeds zijn strip, omdat typen op de leesregel via dit toetsenbord naar tekstvelden gaat. Standaard uit.
- **Spraak tonen op de brailleleesregel**: de leesregel toont wat SandFly uitspreekt in plaats van het gefocuste item, ook terwijl spraak uit staat. Spraak die binnen 2 seconden in de wachtrij komt, wordt toegevoegd aan wat wordt getoond; andere spraak vervangt het. Tekstvelden tonen nog steeds hun tekst terwijl je erin typt. De opdracht **Spraak tonen op de brailleleesregel aan- of uitzetten**, in de groep **Braille** van **Commando's**, zet dit aan en uit. Standaard uit.
- **Braille volgt**: waarmee de braillefocus, het item dat de leesregel toont, meebeweegt. Zie [](#braille-displays-object-navigation).
- **Spraak uitzetten terwijl een brailleleesregel verbonden is**: SandFly-spraak gaat uit wanneer een leesregel verbindt, en weer aan wanneer de verbinding wordt verbroken, tenzij je spraak in de tussentijd hebt aangezet. Standaard uit.
- **Aanraking vergrendelen terwijl een brailleleesregel verbonden is**: aanraking wordt vergrendeld wanneer een leesregel verbindt en ontgrendeld wanneer de verbinding wordt verbroken, op Android 13 en later; zie [](#touch-lock). De opdracht **Aanraking vergrendelen of ontgrendelen** en beide volumetoetsen ontgrendelen aanraking tot de leesregel opnieuw verbindt. Standaard uit.
- **Cellen punt voor punt opbouwen**: elke druk op punttoetsen voegt de punten toe aan een cel, of haalt ze weg als je ze opnieuw indrukt, en SandFly zegt de punten, zoals "Punten 1 4". Spatie typt de cel. Punt 7 wist een cel die wordt opgebouwd; zonder punten verwijdert punt 7 en drukt punt 8 zoals gewoonlijk op Enter. Spatie met punten voert zoals gewoonlijk de opdracht ervan uit. Standaard uit.
- **Het teken bij de routingtoets uitspreken**: in een tekstveld spreekt een routeertoets het teken uit waarnaar de cursor wordt verplaatst. Standaard uit; wachtwoordvelden worden nooit uitgesproken.
- **Itemoverzicht**: zie [](#braille-displays-item-overview).
- **Volgende items tonen op leesregels met meerdere regels** en **Grafisch gebied van Dot Pad**: zie [](#braille-displays-multi-line).
- **Automatisch scrollen**: verplaatst de leesregel op een vaste snelheid. Druk op Spatie met de punten 1, 2, 4, 5 en 6 om dit aan of uit te zetten, en op punt 4 of punt 1 om de duur langer of korter te maken. **Duur van leesregel automatisch aanpassen** verandert de duur met de lengte van de tekst, en **Standaardduur voor leesregel** stelt deze in.
- **Leesregels van andere apps**: zie [](#braille-displays-other-apps).
- **Apps die de brailleleesregel gebruiken**: zie [](#braille-display-for-apps).
- **Geavanceerde instellingen**: **Knoppen omwisselen voor omhoog en omlaag meedraaien**, **Braille-uitvoer op scherm tonen**, **Berichtduur** (**Kort**, **Normaal**, **Lang** of **Tot sluiten**, dat een bericht op de leesregel houdt tot je op een toets drukt), **Cursor knippert elke** (van **Nooit** tot 2 seconden; de standaardwaarde is 0,75 seconden), **Statuscel** (zie [](#braille-displays-status-cell)), **Woordterugloop**, standaard aan, dat een regel beëindigt vóór een woord dat niet past, en uit de leesregel vult, met de rest van het woord op de volgende regel (tekstvelden houden woorden altijd heel), **Cursorpunten** (**Punten 7 en 8**, **Punt 8** of **Alle punten**), **Punten van leescursor**, dezelfde keuzes voor de leescursor wanneer **Braille volgt** op **Leescursor** staat (standaard **Alle punten**), **Cursor tonen bij niet-bewerkbare items** (standaard aan), **Apparaatberichten tonen**, dat berichten zoals meldingen en binnenkomende gesprekken op de leesregel toont, en **Apparaatberichten opslaan**, dat een lijst ervan bewaart om te openen met Spatie en de punten 1, 3, 4, 5 en 6.

De opdracht **Naar instellingen voor brailleleesregel**, in de groep **Braille** van **Commando's**, opent deze instellingen. De sneltoetsen **Schakelen tussen braille (graad 2) en braille (graad 1)** en **Braille op scherm tonen of verbergen voor verbonden brailleleesregels** veranderen het brailleniveau en **Braille-uitvoer op scherm tonen** vanaf een fysiek toetsenbord. Zie [](#appendix-keyboard-shortcuts).

#### Itemoverzicht {#braille-displays-item-overview}

**Itemoverzicht** toont het gefocuste item en de items erna op de brailleregel, elk in het aantal cellen dat je kiest, van **6 cellen per item** tot **20 cellen per item**, met een lege cel tussen items. Pannen gaat naar het vorige of volgende item. Een routeertoets op een ander item verplaatst de focus ernaartoe; vastgehouden raakt hij het item aan en houdt het vast. Tekstvelden en berichten worden gewoon getoond. Leesregels met meerdere regels tonen in plaats daarvan de volgende items op hun rijen. **Itemoverzicht aan- of uitzetten**, in de groep **Braille-instellingen** van de opdrachten voor brailleleesregels, zet het aan met het laatste aantal cellen; het heeft geen toetsen totdat je ze toewijst. Standaard uit.

#### Statuscel {#braille-displays-status-cell}

**Statuscel**, in **Geavanceerde instellingen**, toont de status van SandFly in één cel: **Linkeruiteinde** of **Rechteruiteinde** van de brailleregel, die dan één cel minder heeft voor tekst. Op een leesregel met statuscellen gebruikt SandFly in plaats daarvan de eerste statuscel. Op een leesregel met meerdere regels staat de statuscel op de eerste rij. De punten ervan:

| Punt | Betekenis |
| --- | --- |
| 1 | Meer tekst ervoor: terug pannen toont meer van het item |
| 4 | Meer tekst erna: vooruit pannen toont meer van het item |
| 2 | Browsemodus staat aan |
| 5 | Kortschrift |
| 7 | SandFly-spraak staat uit |
| 8 | Control, Alt of Shift staat aan voor de volgende toets |

De routeertoets van de statuscel spreekt uit wat de punten ervan betekenen.

**Braille splitsen**, in **Geavanceerde instellingen**, toont andere tekst op een deel van de leesregel terwijl de rest het scherm toont: **Spraak**, wat SandFly uitspreekt, of **Live ondertiteling**, het einde van de ondertitels van Live ondertiteling terwijl ze veranderen. Het neemt de rechterhelft van de brailleregel in, na een cel met punten 4 5 6 8, of de laatste rij van een leesregel met meerdere regels. Een routeertoets erop toont het volgende deel van de tekst, en na het einde het begin. Standaard uit.

#### Braillefocus en objectnavigatie {#braille-displays-object-navigation}

De opdrachten voor objectnavigatie bewegen door de items zoals de app ze ordent, inclusief containers die de SandFly-focus anders overslaat: **Naar vorig object gaan** (spatie met punten 1 7), **Naar volgend object gaan** (spatie met punten 4 7), **Naar bovenliggend object gaan** (spatie met punten 3 7) en **Naar eerste onderliggend object gaan** (spatie met punten 6 7). Een container zonder tekst wordt getoond als "Groep" met het aantal items.

**Braille volgt**, in de instellingen van **Brailleleesregel**, stelt in waarmee de braillefocus meebeweegt:

- **SandFly-focus**, de standaardwaarde: de leesregel toont de SandFly-focus, en de opdrachten voor objectnavigatie verplaatsen de SandFly-focus.
- **Leescursor**: de leesregel toont de regel van de leescursor, met de cursor op het teken ervan; zie [](#keyboards-review-cursor). Vorig en volgend item of regel verplaatsen hem per regel, spatie met punten 2 en 5 per woord, spatie met punten 3 en 6 per teken, en spatie met punten 1 2 3 en 4 5 6 naar de boven- en onderkant. Een routeertoets verplaatst hem naar dat teken, en punt 8 klikt daar. Voorbij het einde van de regel pannen gaat door naar de volgende regel. Wanneer de SandFly-focus beweegt, begint de leescursor daar opnieuw. Tekstvelden tonen nog steeds hun tekst terwijl je erin typt.
- **Objectnavigatie**: de opdrachten voor objectnavigatie verplaatsen de braillefocus zonder de SandFly-focus te verplaatsen. Wanneer de SandFly-focus beweegt, gaat de braillefocus ernaartoe.
- **Niets**: de braillefocus beweegt alleen met opdrachten voor brailleleesregels. Hij begint waar de SandFly-focus is; aanraking, gebaren en spraakopdrachten verplaatsen de SandFly-focus zonder de leesregel te veranderen. **Vorig item**, **Volgend item**, voorbij een item pannen en routeertoetsen op andere items verplaatsen de braillefocus.

Terwijl de braillefocus los staat van de SandFly-focus, activeert punt 8 het item dat de leesregel toont, en raakt **Je vinger op huidig item houden** het aan en houdt het vast. **SandFly-focus naar braillefocus verplaatsen** en **Braillefocus naar SandFly-focus verplaatsen**, in de groep **Objectnavigatie** van de opdrachten voor brailleleesregels, hebben geen toetsen totdat je ze toewijst.

#### Braillewerkruimte {#braille-workspace}

De braillewerkruimte heeft notities, een rekenmachine, apparaatberichten, de spraakgeschiedenis, het klembord, de tijd en de batterij, een timer en stopwatch, de items op het scherm, de ondertitels van Live ondertiteling, en apps, alleen op de brailleleesregel. Terwijl de werkruimte open is, toont de leesregel de werkruimte en werken de toetsen ervan daarin; het scherm, aanraakgebaren en spraak werken zoals gewoonlijk. Spatie met punten 7 en 8 opent en sluit de werkruimte, vanaf elke plek.

De werkruimte opent met een menu: **Notities**, **Rekenmachine**, **Apparaatberichten**, **Spraakgeschiedenis**, **Klembord**, **Tijd en batterij**, **Timer en stopwatch**, **Items op het scherm**, **Live ondertiteling**, **Apps** en **De braillewerkruimte sluiten**. In het menu en de lijsten ervan:

- Spatie met punt 4 en spatie met punt 1 gaan naar het volgende en vorige item. Pannen beweegt door een lang item, zoals een bericht, en daarna naar het volgende of vorige item; spatie met punten 1 2 3 en spatie met punten 4 5 6 gaan naar het eerste en laatste item.
- Een letter gaat naar het volgende item dat ermee begint.
- Punt 8 of een routeertoets kiest het item. Spatie met punten 1 2 of punt 7 gaat terug.
- Op een leesregel met meerdere regels toont de eerste rij het huidige item en elke rij eronder het volgende item. Een routeertoets op een rij kiest het item op die rij.

**Notities** toont **Nieuwe notitie** en de braillenotities, dezelfde notities als in **Braille** > **Braillenotities** (zie [](#braille-notes)). Een notitie opent om te bewerken:

- Punten typen zoals in een tekstveld, in je taal voor typen, in kortschrift of niet. Punt 7 verwijdert, en punt 8 begint een nieuwe regel.
- Spatie met punt 3 of punt 6, punt 2 of punt 5, en punten 1 3 of punten 4 6 verplaatsen de cursor per teken, woord of regel, wat wordt uitgesproken. Spatie met punten 1 2 3 en spatie met punten 4 5 6 gaan naar het begin en einde. Routeertoetsen verplaatsen de cursor.
- Spatie met punten 1 2 4 zoekt tekst: typ deze en druk op punt 8. Spatie met punten 2 5 en spatie met punten 1 6 zoeken opnieuw na en vóór de cursor.
- Spatie met punten 1 4 kopieert de notitie, of de geselecteerde tekst ervan, en spatie met punten 1 2 3 6 plakt.
- Spatie met punten 1 2 4 5 6 zet automatisch scrollen aan, dat door de notitie pant en aan het einde ervan stopt; elke toets stopt het.
- Spatie met punten 1 3 5 6 maakt de laatste wijziging ongedaan, zoals het laatst getypte woord of een verwijdering, en spatie met punten 2 3 4 6 voert deze opnieuw uit.
- Een lange notitie toont één pagina tegelijk, van ongeveer 1000 tekens, afgebroken aan het einde van een regel; SandFly zegt "Pagina 2 van 12" wanneer een andere pagina wordt getoond. Voorbij het einde of het begin van een pagina pannen gaat door naar de volgende of vorige pagina, en spatie met punten 1 3 5 en spatie met punten 2 4 6 gaan een pagina vooruit en terug.
- Spatie met punten 1 3 4 opent het notitiemenu: **Bladwijzer toevoegen** (of **Bladwijzer verwijderen** op een regel met een bladwijzer), **Bladwijzers**, dat ze per pagina en regel toont om naartoe te gaan, **Naar pagina gaan**, dat de pagina's op hun eerste regel toont, en **Notitie verwijderen**, dat vraagt om **De notitie behouden** of **De notitie verwijderen**. Bladwijzers bewegen mee met de tekst terwijl je deze bewerkt.
- Op een leesregel met meerdere regels vult de notitie elke rij, en pannen beweegt per getoonde rijen.
- Een notitie opent waar de cursor stond toen je haar het laatst verliet, of aan het begin wanneer ze lang is en nieuw in de werkruimte.
- Spatie met punten 1 2 slaat de notitie op en gaat terug naar de lijst. Een notitie die leeg wordt gelaten, wordt verwijderd.

**Rekenmachine** berekent de regel die je typt wanneer je op punt 8 drukt, zoals `12*4+3`, en toont en spreekt het resultaat uit na een isgelijkteken: `+`, `-`, `*` of `x`, `/`, `^` voor machten, `%`, `!`, haakjes, breuken, vierkantswortels, π en e. Wanneer **Braillecode voor wiskunde** op **Nemeth** staat, typ je de berekening in Nemeth Code, en worden de regel en het resultaat in Nemeth getoond; vergelijkingstekens hebben aan elke kant een spatie nodig. Berekeningen blijven staan tot de werkruimte sluit.

**Apparaatberichten** toont de apparaatberichten van het afgelopen uur, de nieuwste eerst, wanneer **Apparaatberichten opslaan** aan staat. Berichten die binnenkomen terwijl de werkruimte open is, worden op de leesregel getoond wanneer **Apparaatberichten tonen** aan staat; een toets sluit ze.

**Spraakgeschiedenis** toont de laatste 100 dingen die SandFly heeft uitgesproken, de nieuwste eerst, behalve wachtwoordvelden. Wat de werkruimte uitspreekt terwijl de lijst wordt getoond, wordt niet toegevoegd.

**Klembord** toont de klembordgeschiedenis, de nieuwste eerst; een item kiezen kopieert het opnieuw, om in een notitie te plakken met spatie met punten 1 2 3 6.

**Tijd en batterij** toont de tijd, de datum en het batterijniveau.

**Timer en stopwatch** heeft **Een timer instellen**: typ de minuten, zoals 5, 1.5 of 90/60, en druk op punt 8. Terwijl de timer loopt, toont de lijst de resterende tijd, die elke seconde aftelt, **De timer pauzeren** (of **De timer hervatten**) en **De timer annuleren**. Wanneer de timer afloopt, zegt SandFly "Timer afgelopen" en toont dit op de leesregel, ook met de werkruimte gesloten. **De stopwatch starten**, **De stopwatch stoppen**, **De stopwatch hervatten** en **De stopwatch resetten** meten de tijd van iets; de lijst toont de tijd van de stopwatch, die elke seconde optelt. Beide blijven lopen terwijl de werkruimte gesloten is.

**Items op het scherm** toont de items van het scherm in leesvolgorde, vanaf het item met focus. Een item kiezen sluit de werkruimte en verplaatst de focus ernaartoe.

**Live ondertiteling** toont de ondertitels van Live ondertiteling van Android terwijl ze veranderen: het einde van de ondertitels dat op de leesregel past, op elke rij van een leesregel met meerdere regels. Zet Live ondertiteling aan in de instellingen van Android, of met de knop voor Live ondertiteling onder de volumeknoppen. De ondertitels worden niet uitgesproken. Spatie met punten 1 2 of punt 7 gaat terug.

**De tijd vastzetten**, in **Tijd en batterij**, en **De timer vastzetten** en **De stopwatch vastzetten**, in **Timer en stopwatch**, houden die tijd aan het **Linkeruiteinde** of **Rechteruiteinde** van de brailleregel, met een lege cel tussen de tijd en de tekst, ook terwijl de werkruimte gesloten is, totdat je **Losmaken** kiest of SandFly stopt. Er wordt één tijd tegelijk vastgezet, en die wordt bijgewerkt wanneer hij verandert; de timer wordt alleen getoond terwijl hij is ingesteld. Een routeertoets boven de vastgezette tijd pauzeert of hervat de timer of de stopwatch, of zegt de tijd en datum. Op een leesregel met meerdere regels staat deze op de eerste rij, net als de statuscel.

**Apps** toont de apps. Een app kiezen sluit de werkruimte en opent de app op het scherm.

De werkruimte spreekt elk item uit dat ze toont. Het sluiten ervan, of het verbreken van de verbinding met de leesregel, slaat de notitie op die wordt bewerkt.

#### Opdrachten voor brailleleesregels {#braille-displays-commands}

Opdrachten worden uitgevoerd met spatie met punten, waaronder punten 7 en 8. De opdrachten zijn op elke leesregel met een brailletoetsenbord hetzelfde. Punten zonder spatie typen in tekstvelden. Buiten tekstvelden:

- Punt 7 verwijdert, en punt 8 drukt op Enter of activeert het item.
- In browsemodus gaat een letter naar het volgende element van zijn type, zoals punten 1 2 5 voor de volgende kop. Met punt 7 gaat hij naar het vorige.

De standaardopdrachten zijn:

| Toetsen | Opdracht |
| --- | --- |
| Spatie met punt 1 | **Vorig item** |
| Spatie met punt 2 | **Vorig woord** |
| Spatie met punt 3 | **Vorig teken** |
| Spatie met punt 4 | **Volgend item** |
| Spatie met punt 5 | **Volgend woord** |
| Spatie met punt 6 | **Volgend teken** |
| Spatie met punten 1 2 | **Terug** |
| Spatie met punten 1 3 | **Vorige regel** |
| Spatie met punten 1 4 | **Tekst kopiëren** |
| Spatie met punten 1 5 | **Stoppen met lezen** |
| Spatie met punten 2 3 | **Vorige leesinstelling** |
| Spatie met punten 2 4 | **Overschakelen naar de volgende taal voor typen** |
| Spatie met punten 2 6 | **De navigatiefocus vooruit bewegen of een leesinstelling hoger instellen** |
| Spatie met punten 3 4 | **Schermzoeken openen** |
| Spatie met punten 3 5 | **De navigatiefocus terug bewegen of een leesinstelling lager instellen** |
| Spatie met punten 4 5 | **Op Tab drukken** |
| Spatie met punten 4 6 | **Volgende regel** |
| Spatie met punten 5 6 | **Volgende leesinstelling** |
| Spatie met punten 1 2 3 | **Bovenkant van pagina of begin van tekst** |
| Spatie met punten 1 2 5 | **Naar homepage** |
| Spatie met punten 1 2 6 | **Vorige rij** |
| Spatie met punten 1 3 4 | **SandFly-menu openen** |
| Spatie met punten 1 3 5 | **Vooruit scrollen** |
| Spatie met punten 1 3 6 | **Tekst knippen** |
| Spatie met punten 1 4 5 | **Een woord verwijderen** |
| Spatie met punten 1 4 6 | **Overschakelen naar volgend toetsenbord** |
| Spatie met punten 1 5 6 | **Media afspelen of pauzeren** |
| Spatie met punten 2 3 4 | **SandFly-spraak aan- of uitzetten** |
| Spatie met punten 2 3 5 | **Vorig teken selecteren** |
| Spatie met punten 2 3 6 | **Vorige kolom** |
| Spatie met punten 2 4 5 | **Op Shift+Tab drukken** |
| Spatie met punten 2 4 6 | **Terug scrollen** |
| Spatie met punten 2 5 6 | **Volgend teken selecteren** |
| Spatie met punten 3 4 5 | **Volgende rij** |
| Spatie met punten 3 4 6 | **Volgende kolom** |
| Spatie met punten 3 5 6 | **Je vinger op huidig item houden** |
| Spatie met punten 4 5 6 | **Onderkant van pagina of einde van tekst** |
| Spatie met punten 1 2 3 4 | **Alle apps openen** |
| Spatie met punten 1 2 3 5 | **Recente apps openen** |
| Spatie met punten 1 2 3 6 | **Tekst plakken** |
| Spatie met punten 1 2 4 5 | **Schakelen tussen kortschrift en volledige braille** |
| Spatie met punten 1 2 4 6 | **Instellingen voor brailleleesregel openen** |
| Spatie met punten 1 2 5 6 | **Vorig venster** |
| Spatie met punten 1 3 4 5 | **Meldingen openen** |
| Spatie met punten 1 3 4 6 | **Browsemodus openen of sluiten** |
| Spatie met punten 1 3 5 6 | **Overschakelen naar de volgende taal voor lezen** |
| Spatie met punten 1 4 5 6 | **Opdrachten voor brailleleesregel openen** |
| Spatie met punten 2 3 4 5 | **Volgend venster** |
| Spatie met punten 2 3 4 6 | **Instellingen voor SandFly openen** |
| Spatie met punten 2 3 5 6 | **Alle tekst selecteren** |
| Spatie met punten 2 4 5 6 | **Selecteren vanaf cursor tot einde van tekstvak** |
| Spatie met punten 3 4 5 6 | **Selecteren vanaf cursor tot begin van tekstvak** |
| Spatie met punten 1 2 3 4 5 | **Snelle instellingen openen** |
| Spatie met punten 1 2 3 4 6 | **Aangepast label bewerken** |
| Spatie met punten 1 2 3 5 6 | **Vorig woord selecteren** |
| Spatie met punten 1 2 4 5 6 | **Automatisch scrollen aan- of uitzetten** |
| Spatie met punten 1 3 4 5 6 | **Recente apparaatberichten tonen** |
| Spatie met punten 2 3 4 5 6 | **Volgend woord selecteren** |
| Spatie met punten 1 2 3 4 5 6 | **Brailleleesregel uitzetten** |
| Spatie met punten 7 8 | **De braillewerkruimte openen of sluiten** |
| Spatie met punten 1 7 | **Naar vorig object gaan** |
| Spatie met punten 4 7 | **Naar volgend object gaan** |
| Spatie met punten 3 7 | **Naar bovenliggend object gaan** |
| Spatie met punten 6 7 | **Naar eerste onderliggend object gaan** |

Spatie met punten 4 5 drukt op Tab, en spatie met punten 2 4 5 drukt op Shift+Tab. Zie [](#commands-keyboard-keys) voor de andere toetsen, en voor Control, Alt en Shift. Spatie met punten 1 6, 2 5, 3 6 en 1 2 4 voeren niets uit totdat je ze een opdracht toewijst.

In kortschrift wordt een woord vertaald wanneer je spatie typt. **Getypte braille nu vertalen**, in de groep **Tekstverwerking**, vertaalt wat je tot nu toe hebt getypt zonder spatie te typen. Deze heeft geen toetsen totdat je ze toewijst.

**Toetsen van brailleleesregel vergrendelen of ontgrendelen**, in de groep **Algemene bediening**, vergrendelt de toetsen van de leesregel, zodat ze niets uitvoeren totdat je de opdracht opnieuw uitvoert, bijvoorbeeld terwijl je de leesregel meeneemt. De toetsen worden ontgrendeld wanneer de leesregel opnieuw verbindt. De opdracht heeft geen toetsen totdat je ze toewijst.

Om de toetsen van een opdracht te wijzigen, zie [](#braille-displays-keys).

#### Kies de toetsen van een opdracht {#braille-displays-keys}

1. Verbind de leesregel.
2. Ga naar **Braille** > **Brailleleesregel** > **Opdrachten voor brailleleesregels**.
3. Kies een groep, dan een opdracht.
4. Kies **Toetsen wijzigen**, en druk op de nieuwe toetsen op de leesregel: een van zijn toetsen, Spatie met punten, of op EuroBraille-leesregels, Backspace met punten.

Als de toetsen al een andere opdracht uitvoeren, biedt een dialoogvenster aan deze naar de nieuwe opdracht te verplaatsen; de andere opdracht heeft dan geen toetsen meer. Elk spatieakkoord, en elke toets of set toetsen van de leesregel, zoals een tuimelbalk of een joystickrichting, is een eigen toets, dus als je die een andere opdracht geeft, blijven de andere toetsen van de opdracht zoals ze zijn. **Resetten** geeft een opdracht zijn standaardtoetsen terug, en **Alle toetsen resetten** doet dit voor elke opdracht.

**SandFly-opdrachten** toont de opdrachten die gebaren uitvoeren, zoals **SandFly-menu openen**, **Meldingen** of **Lezen vanaf het begin**, per groep, zodat je elke opdracht leesregeltoetsen kunt geven. **Macro's** en **Scripts** tonen eerst hun groepen, zoals elke map met macro's en elke app. Opdrachten zonder toetsen op de verbonden leesregel worden vermeld met "Geen toetsen".

Pan- en routeertoetsen kunnen niet worden gewijzigd, behalve de rechter joystick links en rechts op EuroBraille-leesregels, en het navigatieblok links en rechts op de Orbit Reader en Orbit Writer. Toetsen zonder Spatie typen nog steeds hun punten in tekstvelden. Enter en punt 8 alleen beginnen een nieuwe regel in velden met meerdere regels, zoals berichtvelden; in andere velden, zoals zoekvelden, drukken ze op Enter.

Op EuroBraille-leesregels voert Backspace met punten niets uit totdat je er een opdracht aan toewijst. De cursorroutetoetsen verplaatsen de cursor en activeren items. Het indrukken van de rechter joystick activeert, en links en rechts erop pant. Op de linker joystick verplaatsen links en rechts per teken, en omhoog en omlaag per woord.

Op Papenmeier BRAILLEX-leesregels met schakelaars, zoals de modellen EL en Elba, die via USB zijn verbonden, bepalen de linker- en rechterschakelaar wat de balk doet terwijl een schakelaar naar achteren of naar voren is geduwd. Met beide schakelaars in het midden, of beide ervan weg geduwd, houdt de balk zijn gewone opdrachten.

| Schakelaar | Balk omhoog en omlaag 1 | Balk omhoog en omlaag 2 | Balk links en rechts 1 | Balk links en rechts 2 |
| --- | --- | --- | --- | --- |
| Linkerschakelaar achter | **De navigatiefocus terug bewegen of een leesinstelling lager instellen** en vooruit | **Vorige leesinstelling** en **Volgende leesinstelling** | Vorige en volgende kop | Vorig en volgend bedieningselement |
| Linkerschakelaar voor | **Schermzoeken openen** en **Recente apparaatberichten tonen** | **Opdrachten voor brailleleesregel openen** en **Instellingen voor brailleleesregel openen** | **Vorig teken** en **Volgend teken** | **Vorig woord** en **Volgend woord** |
| Rechterschakelaar achter | **Vorige regel** en **Volgende regel** | **Terug scrollen** en **Vooruit scrollen** | **Vorig venster** en **Volgend venster** | **Bovenkant van pagina of begin van tekst** en **Onderkant van pagina of einde van tekst** |
| Rechterschakelaar voor | **Op Pijl-omhoog drukken** en **Op Pijl-omlaag drukken** | **Op Page Up drukken** en **Op Page Down drukken** | **Op Pijl-links drukken** en **Op Pijl-rechts drukken** | **Op Home drukken** en **Op End drukken** |

Elke balkpositie met een schakelaar is een eigen toets in **Opdrachten voor brailleleesregels**, zoals "BarUp1+LeftSwitchRear".

Op de Orbit Reader en Orbit Writer activeert het midden van het navigatieblok, pannen links en rechts, en verplaatsen omhoog en omlaag per regel. Elk van de vijf toetsen kan los van de andere toetsen van zijn opdracht worden toegewezen.

#### Leesregels van andere apps {#braille-displays-other-apps}

Een app kan SandFly een brailleleesregel leveren waarmee SandFly zelf geen verbinding kan maken, zoals de ingebouwde toetsen en cellen van een braillenotitietoestel. SandFly gebruikt deze als een verbonden leesregel. Een leesregel met toetsen en zonder cellen werkt ook.

SandFly gebruikt een leesregel van een app alleen nadat je dit toestaat. Wanneer SandFly zo'n app vindt, toont het het dialoogvenster "Toestaan dat" (app) "een brailleleesregel is voor SandFly?", met een waarschuwing dat de app alles wat in braille wordt getoond kan lezen en het apparaat kan bedienen. Kies **Toestaan** of **Niet toestaan**. **Braille** > **Brailleleesregel** > **Leesregels van andere apps** toont deze apps, om elke toe te staan of niet meer toe te staan. Terwijl SandFly er een gebruikt, toont een melding welke app dit is.

Een leesregel die via Bluetooth of USB is verbonden, komt eerst. SandFly gebruikt een leesregel van een app alleen terwijl er geen andere leesregel is verbonden.

**De gebruikte leesregel spiegelen**, bovenaan **Leesregels van andere apps**, toont de cellen van de leesregel in gebruik tegelijk op elke andere leesregel van een app, en de toetsen daarvan werken ook. Elke leesregel toont zoveel cellen als hij heeft; pannen volgt de leesregel in gebruik. Standaard uit. SandFly verbindt één leesregel tegelijk via Bluetooth of USB.

Voor ontwikkelaars wordt de API beschreven in [](#api-braille-display).

#### Apps die de brailleleesregel gebruiken {#braille-display-for-apps}

Een app kan de verbonden brailleleesregel gebruiken met een eigen BRLTTY, zoals LinDeck, dat de leesregel doorgeeft aan de schermlezer van zijn Linux-bureaublad. Terwijl de app de leesregel heeft, gebruikt SandFly deze niet, en ontvangt de app de toetsen van de leesregel zoals BRLTTY op een computer, met de toetsbindingen van zijn eigen schermlezer.

SandFly leent de leesregel alleen aan een app uit nadat je dit toestaat. De eerste keer dat een app erom vraagt, toont SandFly de melding (app) "toestaan je brailleleesregel te gebruiken?". Deze opent een waarschuwing dat de app elke toets ontvangt die op de leesregel wordt ingedrukt, ook wat je typt. Kies **Toestaan** of **Niet toestaan**. **Braille** > **Brailleleesregel** > **Apps die de brailleleesregel gebruiken** toont deze apps, om elke toe te staan of niet meer toe te staan.

SandFly neemt de leesregel terug wanneer de app hem teruggeeft of stopt, en terwijl het apparaat is vergrendeld.

Voor ontwikkelaars wordt de API beschreven in [Using the braille display from another app](https://github.com/aaron-gh/SandFly/blob/master/docs/braille-display-access-api.md).

### Braillenotities {#braille-notes}

Braillenotities zijn tekstnotities die in SandFly worden bewaard, om te schrijven en te lezen met een brailleleesregel of het brailletoetsenbord. Ga naar **Braille** > **Braillenotities** in de instellingen van SandFly, of voer **Braillenotities openen** uit: een SandFly-opdracht in de groep **Braille** van **Commando's**, en een opdracht voor de brailleleesregel in de groep **Algemene bediening**. Beide hebben geen gebaar of toetsen totdat je ze toewijst.

- **Nieuwe notitie** opent een lege notitie.
- **Een bestand openen** maakt een notitie van een tekstbestand of een BRF-bestand van maximaal 2 MB. Een BRF-bestand wordt op de brailleleesregel getoond als zijn cellen, zonder vertaling. De regels worden samengevoegd waar ze alleen zijn afgebroken om in de regellengte te passen, zodat de tekst doorloopt over de cellen van je leesregel; alinea's, lege regels en ingesprongen regels blijven zoals ze zijn, en paginaeinden worden weggelaten.
- Elke notitie wordt vermeld met haar eerste regel, met het tijdstip waarop ze het laatst is gewijzigd.

Een notitie is een tekstveld, dat wordt opgeslagen wanneer je het verlaat. Een notitie die leeg wordt gelaten, wordt verwijderd. Het menu **Meer opties** heeft **Delen**, dat de tekst naar een andere app stuurt, **Delen als BRF**, dat de tekst als BRF-bestand stuurt in de leestaal en het brailleniveau van de brailleleesregel, en **Verwijderen**. **Delen als BRF** vraagt om **Cellen per regel** en **Regels per pagina** (0 voor geen paginaeinden), de eerste keer 40 en 25, daarna de getallen die je het laatst koos; regels worden tussen woorden afgebroken.

### Braillewoordenboek en symbolenwoordenboek {#braille-dictionaries}

**Braille** > **Braillewoordenboek** verandert tekst op een brailleleesregel, zoals een symbool dat een woord wordt, of tekst die van de leesregel wordt weggelaten. De items ervan staan los van het spraakwoordenboek, dat verandert hoe tekst wordt uitgesproken.

1. Kies **Vervanging toevoegen**.
2. Voer de **Tekst** in en, in **Uitspreken als**, wat er in plaats daarvan moet worden getoond. Laat **Uitspreken als** leeg om de tekst van de leesregel weg te laten.
3. Om het item in één app te gebruiken, kies je **Alle apps** onder **App**, en dan de app.
4. Kies **Alleen hele woorden** of **Reguliere expressie** indien nodig. Zie [](#speech-regular-expressions).
5. Kies **OK**.

Items worden in volgorde toegepast. Net als in het spraakwoordenboek toont het scherm **Alle apps** en elke app die items heeft, met het aantal items. Kies er een om de items ervan te openen. Tekst die wordt getypt en de schermen van het spraak-, symbolen- en braillewoordenboek worden getoond zoals ze zijn. **Exporteren naar bestand** en **Importeren uit bestand** bewaren en lezen de lijst.

**Braille** > **Symbolenwoordenboek** opent dezelfde lijst als **Spraak** > **Symbolenwoordenboek**: symbolen of reeksen symbolen om te vervangen in spraak en op een brailleleesregel, zoals een punt die door een spatie wordt vervangen. Een item matcht zijn exacte tekst overal, ook direct na een woord, en geldt na het braillewoordenboek. Zie [](#speech).
