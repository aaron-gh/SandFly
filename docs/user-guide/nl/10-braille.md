## Braille {#braille}

SandFly heeft een brailletoetsenbord op het scherm voor het typen in zes- of achtpuntsbraille, braillecommando's die SandFly-opdrachten uitvoeren vanuit braillecellen die op het scherm worden getypt, en ondersteuning voor brailleleesregels die via Bluetooth of USB zijn verbonden, of die door een andere app worden geleverd.

Om de brailleinstellingen te openen, ga je naar **Braille** in de instellingen van SandFly. Het scherm heeft:

- **Brailleleesregel**: zie [](#braille-displays).
- **Brailletoetsenbord**: zie [](#braille-keyboard). Als het apparaat niet vijf of meer vingers tegelijk kan volgen, is het item niet beschikbaar, met de samenvatting "Je apparaat ondersteunt geen brailletoetsenbord".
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

De opdracht **Overschakelen naar brailletoetsenbord**, in de groep **Braille** van **Commando's**, verandert naar het brailletoetsenbord vanuit elk toetsenbord. Standaard voert een tweevingerdubbeltik en vasthouden dit uit. Dit vereist Android 11 of later. Zie [](#commands).

De eerste keer dat het toetsenbord opent, start een handleiding. Om het toetsenbord zonder deze te openen, kies je **Handleiding overslaan** op de eerste pagina.

#### Houd het apparaat vast {#braille-keyboard-hold}

Je kunt op vijf manieren typen, ingesteld bij **Braille** > **Brailletoetsenbord** > **Indeling**:

- **Pas aan hoe je het apparaat vasthoudt**: SandFly gebruikt screen-away-modus terwijl je het apparaat omhoog houdt met het scherm van je afgewend, en tafelmodus terwijl het plat ligt. Dit is de standaardwaarde op telefoons.
- **Scherm weg-modus**: houd het apparaat vast met het scherm van je afgewend, en typ met de vingers van beide handen op de achterranden.
- **Tafelbladmodus**: leg het apparaat plat op een tafel voor je. Dit is de standaardwaarde op tablets.
- **Slate and stylus mode**: houd het apparaat rechtop met het scherm naar je toe, of leg het plat. De punten staan in twee kolommen op het scherm: 4, 5 en 6 links en 1, 2 en 3 rechts, van boven naar beneden, zoals een cel met een brailleschrijfplaatje en priem wordt geschreven. Bij achtpuntsbraille staat punt 8 onder punt 6 en punt 7 onder punt 3.
- **Reverse slate and stylus mode**: zoals slate and stylus mode, met 1, 2 en 3 links en 4, 5 en 6 rechts, zoals een cel wordt gelezen.

In de slate and stylus-modi blijven de punten staan waar ze op het scherm worden getekend: ze draaien niet mee met het apparaat, kalibratie en het volgen van punten verplaatsen ze niet, en vegen gaan zoals ze er op het scherm uitzien. Cellen worden punt voor punt opgebouwd, en het toetsenbord gebruikt de gebaren voor één hand; zie [](#braille-keyboard-type).

SandFly houdt de punten onder je vingers, hoe je het apparaat ook vasthoudt, met automatisch draaien aan of uit. Zie [](#braille-keyboard-orientation).

#### Typ braille {#braille-keyboard-type}

Raak de punten van een cel tegelijk aan, til dan je vingers op. SandFly typt het teken en leest het voor, zoals ingesteld bij **Typen** > **Toetsenbordecho** > **Brailletoetsenbord**.

Met **Braille** > **Brailletoetsenbord** > **Alle ingedrukte punten opnemen** aan, hoort elk punt dat je aanraakt bij de cel, ook als je hem optilt voordat je de andere punten aanraakt. Standaard aan.

Met **Braille** > **Brailletoetsenbord** > **Overlappende puntcombinaties scheiden** aan, kun je de volgende cel neerzetten voordat alle vingers van de cel ervoor zijn opgetild: een vinger die neerkomt nadat een vinger van de cel is opgetild, begint de volgende cel, en de cel ervoor wordt getypt zodra de laatste vinger ervan optilt. Terwijl **Alle ingedrukte punten opnemen** aan staat, begint alleen een vinger op een punt dat een opgetilde vinger van de cel gebruikte de volgende cel; andere vingers horen nog bij de cel. Cellen waarvan alle vingers tegelijk neer zijn, worden één cel. Standaard aan.

Met **Braille** > **Brailletoetsenbord** > **Build cells one dot at a time** aan voegt een aanraking zijn punten aan de cel toe in plaats van hem te typen, en zegt SandFly de punten, zoals "dots 1 4". Een punt opnieuw aanraken haalt hem weg. Veeg naar rechts, het standaardgebaar voor een spatie, om de cel te typen; zonder punten typt het een spatie. Veeg naar links, het standaardgebaar voor verwijderen, om de cel leeg te maken; SandFly zegt "No dots". Elk ander gebaar typt eerst de cel. Standaard uit. In de slate and stylus-modi worden cellen altijd zo opgebouwd.

In een slate and stylus-modus, of met **Build cells one dot at a time** aan, gebruikt het toetsenbord **Braille** > **Brailletoetsenbord** > **One-handed gestures** in plaats van zijn andere gebaren, omdat er maar één hand op het scherm is. Ze beginnen als de standaardveeggebaren met één, twee en drie vingers. Vegen met vier vingers omhoog, omlaag, naar rechts en naar links schakelt naar de volgende brailletabel, schakelt naar de volgende braillemodus, start of stopt dicteren en zoekt emoji. De andere acties van gebaren met vastgehouden punten, zoals per woord of regel verplaatsen, selecteren, knippen, kopiëren en plakken, zijn niet toegewezen: wijs ze toe op het scherm **One-handed gestures**, dat veeggebaren met maximaal vier vingers aanneemt.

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

Gebaren die beginnen met vastgehouden punten, zoals het vasthouden van punt 4, 5 of 6 en omhoog of omlaag swipen, verplaatsen per regel, woord of teken en selecteren tekst. Het vasthouden van punt 4 en swipen met drie vingers knipt, kopieert, plakt of selecteert alles. Het vasthouden van de punten 4, 5 en 6 en swipen voert deze acties uit:

| Gebaar | Actie |
| --- | --- |
| Houd de punten 4, 5 en 6 vast, swipe omhoog | Oriëntatie vergrendelen of ontgrendelen |
| Houd de punten 4, 5 en 6 vast, swipe omlaag | Wisselen naar volgende brailletabel |
| Houd de punten 4, 5 en 6 vast, swipe naar rechts | Emoji zoeken |
| Houd de punten 4, 5 en 6 vast, swipe naar links | Volgende braillemodus |

Elk gebaar met vastgehouden punten werkt ook met de overeenkomstige punten van de andere hand, zoals punt 1, 2 en 3 voor punt 4, 5 en 6. Een swipe telt wanneer deze tot ongeveer 35 graden van de horizontale of verticale richting afwijkt.

De drievingerswipe omhoog opent **Opties brailletoetsenbord**: **Overschakelen naar volgende taal**, **Overschakelen naar** kortschrift of volledige **braille**, **Positie van punten updaten**, **Gebaren checken**, **Tutorial openen** en **Instellingen**.

In velden zonder eigen actie of met een verzendactie, zoals de berichtvelden van Telegram, WhatsApp en Berichten, drukt Tekst sturen op de verzendknop naast het veld, en met **Toetsenbord open laten na verzenden** aan blijft het brailletoetsenbord open voor het volgende bericht. In andere velden, of als er geen verzendknop is, voert Tekst sturen de actie van het veld uit, zoals zoeken of volgende, of drukt op Enter, en verbergt het brailletoetsenbord, zodat de focus verder kan gaan.

Wanneer je naar een ander bedieningselement swipet voordat het brailletoetsenbord opent, verplaatst SandFly de focus terug naar het tekstveld voor elke opdracht, zodat cursorbeweging en bewerking op het tekstveld van toepassing zijn.

#### Verander de gebaren van het brailletoetsenbord {#braille-keyboard-gestures}

1. Ga naar **Braille** > **Brailletoetsenbord** > **Gebaren**.
2. Kies een groep: **Algemene bediening**, **Cursorbeweging**, **Tekstselectie en -bewerking** of **Proeflezen**.
3. Kies een actie, kies dan **Gebaar wijzigen**, **Resetten naar standaard** of **Gebaar verwijderen**.
4. Voor **Gebaar wijzigen** opent het brailletoetsenbord. Voer het nieuwe gebaar uit, en voer het dan opnieuw uit om te bevestigen. Om te annuleren, swipe je met twee vingers omlaag.
5. Een dialoogvenster biedt ook het gespiegelde gebaar voor de actie aan. Kies **Gespiegeld gebaar gebruiken** of **Overslaan**.

Als het gebaar een andere actie uitvoert, kondigt SandFly de actie aan; voer het gebaar opnieuw uit om het te vervangen. **Alle gebaren resetten** geeft elke actie zijn standaardgebaar terug.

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

- In screen-away-modus volgen de punten hoe je het apparaat vasthoudt.
- In tafelmodus houdt het plat leggen van het apparaat de kant aan waarmee je het omhoog hield, zelfs van voordat het toetsenbord opende, en het draaien op de tafel draait de punten mee.
- Op een telefoon draaien de punten wanneer de oplaadpoort naar je andere kant gaat. Na een kwartslag ertussen kondigt SandFly "Oplaadpoort naar je toe" of "Oplaadpoort van je af" aan.
- Op een tablet of een ontvouwen vouwtelefoon draaien de punten per kwartslag, ook ondersteboven.

SandFly kondigt aan waar de oplaadpoort zich bevindt wanneer de modus verandert en na elke draai, zoals "Tafelmodus, oplaadpoort aan de linkerkant".

Om de punten in dezelfde richting te houden, houd je de punten 4, 5 en 6 vast en swipe je omhoog. SandFly kondigt "Oriëntatie vergrendeld" aan. Doe hetzelfde opnieuw om te ontgrendelen. Er is een vergrendeling voor elke schermgrootte en modus, zodat je een vouwtelefoon op de ene manier kunt vergrendelen wanneer deze is gevouwen en op een andere manier wanneer deze is ontvouwen.

Wanneer je een telefoon plat legt na hem omhoog te hebben gehouden, gaat SandFly ervan uit dat deze naar je toe was gericht, tenzij je erop typte in screen-away-modus. Een tablet of ontvouwen vouwtelefoon die rechtop wordt gehouden, wordt aangenomen naar je toe gericht te zijn, en een die zijwaarts wordt gehouden, wordt aangenomen van je af gericht te zijn, zoals bij typen met het scherm van je af. Als je een tablet naar je toe gericht vasthoudt of neerzet, zet je **Braille** > **Brailletoetsenbord** > **Rechtop gehouden tablet naar buiten gericht** uit. Een tablet die op elke manier omhoog wordt gehouden, gebruikt dan de tafelindeling naar je toe gericht, met je duimen op de onderrand. De instelling staat standaard aan, en is ook een leesinstelling, in de groep **Weergave** van **Leesinstellingen**.

Beperkingen:

- Een telefoon die plat is opengevouwen, en die niet is opgetild sinds het scherm aanging, volgt de schermrotatie, en verwacht met automatisch draaien uit de oplaadpoort aan de linkerkant. Het apparaat op de tafel draaien, of de oriëntatie vergrendelen, corrigeert dit.
- Een telefoon die met het scherm van je af omhoog werd gehouden en plat werd gelegd zonder te typen, wordt aangenomen naar je toe gericht te zijn. De oriëntatie vergrendelen corrigeert dit.
- Draaien op de tafel vereist een rotatievectorsensor voor spelbesturing. Apparaten zonder zo'n sensor volgen nog steeds hoe ze worden opgehouden.
- Het bijhouden van hoe het apparaat wordt vastgehouden, houdt de versnellingsmeter actief terwijl het scherm aan is.

#### Brailletalen {#braille-keyboard-languages}

- **Talen**: de brailletabellen die het toetsenbord en brailleleesregels kunnen gebruiken. Kies **Taal toevoegen** om er een toe te voegen. Japanse braille heeft een woordenboek van ongeveer 15 MB nodig, dat SandFly downloadt wanneer je de taal toevoegt. **Roemeens** is zespuntsvolledige braille: punten 46 hoofdletter, punten 56 hoofdletterwoord, punten 3456 cijferteken, punten 2356 haakjes, en UEB-tekens voor operatoren; **8-punts computerbraille Roemeens** gebruikt één achtpuntscel per teken. **Indonesisch** volgt de Indonesische standaard, met Tusing als kortschrift: punt 6 hoofdletter, punten 3456 cijferteken, punt 2 scheidingsteken voor duizendtallen en punten 46 decimale komma. **Taal toevoegen** > **Unicode-braille**, aan het einde van de lijst, heeft **Unicode-braille** en **8-punts braille Unicode**, die elke cel typen als het Unicode-brailleteken ervan, zoals ⠞ voor punt 2, 3, 4 en 5; een spatie is de lege braillecel U+2800, die SandFly uitspreekt als "lege braillecel". Ze zijn alleen voor typen en zijn geen keuzes voor **Voorkeurstaal voor lezen** op brailleleesregels.
- **Voorkeurstaal voor typen**: de tabel waarmee het toetsenbord begint.
- **Gewenst brailleniveau**: **Kortschrift** of **Volledige braille**. De standaardwaarde is volledige braille.

Om tijdens het typen naar de volgende taal te wisselen, houd je de punten 4, 5 en 6 vast en swipe je omlaag. SandFly zet kortschrift aan of uit zoals het was toen je die taal het laatst gebruikte, en kondigt de taal en het niveau aan. Spraak wisselt naar je eerste stemprofiel in die taal, als je er een hebt, en terug naar **SandFly-standaard** wanneer de nieuwe taal er geen heeft. Zie [](#speech).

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

#### Overige instellingen van het brailletoetsenbord {#braille-keyboard-settings}

In **Braille** > **Brailletoetsenbord**:

- **Verwissel de linker- en rechterpunten**: punt 1, 2 en 3 wisselen van plaats met punt 4, 5 en 6. Standaard uit.
- **Wissel de bovenste en onderste punten om**: punt 1 wisselt van plaats met punt 3, en punt 4 met punt 6. Standaard uit. Je kunt beide wissels aanzetten.
- **Typegeluiden**: speelt een geluid voor elk teken, en elk een geluid voor spatie, verwijderen en nieuwe regel, op het SandFly-geluidsvolume. Een geluidsthema kan deze vervangen. Standaard uit. Zie [](#sound).
- **"Tekst indienen" zeggen**: kondigt "Tekst indienen" aan wanneer je tekst indient met een tweevingerswipe omhoog. Standaard aan.
- **Toetsenbord open laten na verzenden**: het brailletoetsenbord blijft open nadat Tekst sturen op de verzendknop naast het veld drukt. Met deze instelling uit verdwijnt het na elke keer Tekst sturen. Standaard uit.
- **Terug naar het vorige toetsenbord**: wanneer je het brailletoetsenbord verbergt met **Toetsenbord verbergen**, of het tekstveld ervan verlaat, schakelt SandFly terug naar het toetsenbord dat je ervoor gebruikte. Tekst sturen, het scherm uitzetten en het scherm draaien veranderen het toetsenbord niet. Open het brailletoetsenbord opnieuw met **Overschakelen naar brailletoetsenbord**. Dit geldt niet terwijl een brailleleesregel is verbonden. Standaard uit.
- **Zinnen met hoofdletter beginnen**: typt de eerste letter van een zin als hoofdletter, aan het begin van een veld, na een nieuwe regel, en na een punt, vraagteken of uitroepteken gevolgd door een spatie. Dit verandert niets in wachtwoord-, e-mailadres-, webadres- of getalvelden. Standaard uit.

Het brailletoetsenbord gebruikt dezelfde trillingseffecten als de rest van SandFly. Tekst indienen trilt zoals het sluiten of wisselen van het toetsenbord doet. Verwijderen in een leeg veld speelt een zachte trilling die wegsterft.

Terwijl het brailletoetsenbord wordt getoond, voeren gebaren alleen opdrachten uit die geen venster openen, zoals navigatie en leesinstellingen, zodat er geen venster over het toetsenbord opent. Braillecommando's openen nog steeds erover. Zie [](#braille-commands).

### Braillecommando's {#braille-commands}

Met braillecommando's kun je SandFly-opdrachten uitvoeren door braillecellen op het scherm te typen, zoals op het brailletoetsenbord. Vanuit braillecommando's kun je ook zoeken naar een app op naam, tekst op het scherm vinden, en naar het brailletoetsenbord wisselen. Braillecommando's vereisen Android 11 of later, en zijn niet beschikbaar op horloges.

#### Gebruik braillecommando's {#braille-commands-use}

Om braillecommando's te tonen, doe je een van de volgende:

- Voer de opdracht **Braillecommando's**, in de groep **Braille** van **Commando's**, uit. Deze heeft standaard geen gebaar. Zie [](#commands).
- Houd op het brailletoetsenbord de punten 4, 5 en 6 vast en swipe naar links.

Een geluidssignaal speelt, en SandFly kondigt "Braillecommando's" aan, met de naam van het braillecommandoprofiel dat in gebruik is. De punten bedekken het scherm, ingedeeld zoals op het brailletoetsenbord. Typ een cel om de opdracht ervan uit te voeren. Voor een cel zonder opdracht kondigt SandFly "Geen opdracht voor" en de punten aan.

Braillecommando's blijven open na elke opdracht, totdat je met twee vingers omlaag swipet of het scherm uitgaat. Een opdracht die een menu of dialoogvenster van SandFly erover opent, sluit ze. Ze worden niet getoond over het vergrendelscherm.

Houd de punten 4, 5 en 6 vast en swipe naar links om naar de volgende modus te wisselen: van braillecommando's naar appzoeken, dan naar het brailletoetsenbord wanneer een tekstveld wordt bewerkt, anders terug naar braillecommando's. Wanneer je een tekstveld opent vanuit braillecommando's, opent het brailletoetsenbord, en tonen braillecommando's zich weer wanneer dit sluit.

De standaardcellen zijn:

| Cel | Opdracht |
| --- | --- |
| Punt 4 | **Volgend item** |
| Punt 1 | **Vorig item** |
| Punten 5 6 | **Volgende leesinstelling** |
| Punten 2 3 | **Vorige leesinstelling** |
| Punt 5 | **Leesinstellingen lager of vooruit verplaatsen** |
| Punt 2 | **Leesinstellingen hoger of achteruit verplaatsen** |
| Punten 3 6 | **Activeren** |
| Punten 1 2 | **Terug** |
| Punten 1 2 5 | **Start** |
| Punten 1 2 4 | **Tekst zoeken** |
| Punten 1 2 4 6 | **Volgende tekst zoeken** |
| Punten 1 3 4 5 | **Vorige tekst zoeken** |
| Punten 1 2 3 5 | **Overzicht** |
| Punten 1 2 3 4 5 | **Snelle instellingen** |
| Punten 2 3 4 5 | **Focus op eerste item op het scherm plaatsen** |
| Punten 1 5 | **Focus op laatste item op het scherm plaatsen** |
| Punten 1 3 4 | **SandFly-menu openen** |

#### Zoek naar een app {#braille-commands-apps}

In appzoeken typ je de naam van een app in volledige braille van de toetsenbordtaal van het brailletoetsenbord. SandFly kondigt de eerste app aan waarvan de naam, of een woord erin, met de letters begint, zoals "Agenda, 1 van 3". Een cel die geen app vindt, wordt weggelaten, en SandFly kondigt "Geen apps" aan.

- Swipe omlaag of omhoog voor de volgende of vorige app.
- Swipe naar links om de laatste cel te verwijderen, en swipe naar links met twee vingers om te wissen.
- Swipe omhoog met twee vingers om de app te openen, of swipe omhoog met drie vingers om deze in gesplitst scherm te openen. Als je appzoeken vanuit braillecommando's hebt geopend, worden braillecommando's weer getoond boven de app.
- Swipe omlaag met twee vingers om te sluiten.

Appzoeken sluit na 15 seconden zonder aanraking. Om appzoeken direct te openen, voer je **Typ de naam van een app in braille om deze te openen** uit, in de groep **Systeemacties** van **Commando's**.

#### Vind tekst op het scherm {#braille-commands-find}

**Tekst zoeken**, **Volgende tekst zoeken** en **Vorige tekst zoeken** staan in de groep **Braille** van **Commando's**, en hebben standaard braillecellen.

1. Voer **Tekst zoeken** uit. SandFly kondigt "Typ tekst om te zoeken" aan.
2. Typ de tekst in volledige braille. Swipe naar rechts voor een spatie, swipe naar links om te verwijderen, en swipe naar links met twee vingers om te wissen.
3. Swipe omhoog of naar rechts met twee vingers. Focus verplaatst naar het volgende item dat de tekst bevat.

**Tekst zoeken** gaat verder vanaf de top van het scherm wanneer het de onderkant bereikt, en SandFly kondigt "Opnieuw begonnen" aan. **Volgende tekst zoeken** en **Vorige tekst zoeken** zoeken opnieuw naar dezelfde tekst, na of voor het item met focus, zonder opnieuw te beginnen. Wanneer nog geen tekst is gevonden, beginnen ze zoals **Tekst zoeken** doet. Swipe met twee vingers omlaag om te stoppen zonder te vinden. SandFly bewaart de tekst tot braillecommando's sluiten.

#### Verander de cellen {#braille-commands-cells}

Ga naar **Braille** > **Braillecommando's**. Het scherm toont elke cel met zijn opdracht, zoals "Punten 1 2 5: Start".

- Om een cel toe te voegen, kies je **Braillecommando toevoegen**, kies je een groep en een opdracht, en typ je dan de cel. SandFly toont de punten om deze te typen.
- Om een cel te wijzigen, kies je deze, en daarna **Opdracht kiezen**, **Braillecel wijzigen** of **Verwijderen**.
- Als de cel al een andere opdracht uitvoert, biedt een dialoogvenster aan deze voor de nieuwe opdracht te gebruiken. Kies **Vervangen**.
- **Standaardwaarden herstellen**, getoond nadat je de cellen hebt gewijzigd, geeft de cellen hun standaardwaarden terug.

Je kunt een opdracht ook een cel geven vanuit zijn eigen scherm in **Commando's**, in de sectie **Braillecellen**. Zie [](#commands).

#### Braillecommando's in apps en profielen {#braille-commands-profiles}

Een cel voert de opdracht uit van het braillecommandoprofiel dat in gebruik is, anders de opdracht die de app op de voorgrond geeft, anders de standaardopdracht.

- **Braillecommando's in apps**: kies **App toevoegen**, kies een app, en voeg dan cellen toe zoals voor de standaardwaarden. In een app stopt **Niet toegewezen** een cel met het uitvoeren van zijn standaardopdracht. **App verwijderen** verwijdert de app en zijn cellen.
- **Braillecommandoprofielen**: kies **Braillecommandoprofiel toevoegen**, voer een naam in, en voeg dan cellen toe. Kies in een profiel **Hernoemen** of **Braillecommandoprofiel verwijderen**.
- **Braillecommandoprofiel in gebruik**: getoond wanneer er een profiel is. Kies **Standaard** of een profiel.

De opdrachten **Braillecommandoprofiel kiezen**, **Volgend braillecommandoprofiel** en **Vorig braillecommandoprofiel** staan in de groep **Braille** van **Commando's**, en elk profiel heeft een opdracht **Braillecommandoprofiel gebruiken** in de groep **Braillecommandoprofielen**. Je kunt ze gebaren, toetsen of braillecellen geven. Zie [](#commands).

### Brailleleesregels {#braille-displays}

SandFly toont tekst op brailleleesregels en neemt opdrachten en invoer aan van hun toetsen. Het ondersteunt leesregels die via Bluetooth of USB zijn verbonden, en leesregels die door andere apps worden geleverd.

#### Verbind een brailleleesregel {#braille-displays-connect}

1. Ga naar **Braille** > **Brailleleesregel**.
2. Zet **Brailleleesregel gebruiken** aan. Als SandFly een machtiging nodig heeft, zoals Apparaten in de buurt, of Bluetooth is uit, toont een banner boven in wat je moet doen.
3. Zet Bluetooth aan op de leesregel, of verbind deze met een USB-kabel.
4. Kies onder **Apparaten** de leesregel, en kies dan **Verbinden**. Als de leesregel niet wordt vermeld, kies je **Nieuw apparaat zoeken**.

Een leesregel in de lijst is **Actief** terwijl verbonden, **Opgeslagen, beschikbaar** of **Beschikbaar** wanneer deze kan verbinden, of **Opgeslagen** wanneer deze buiten bereik is. Kies een opgeslagen leesregel voor **Verbinding verbreken** of **Vergeten**. Met **Automatisch verbinding maken** aan, verbinden opgeslagen leesregels wanneer ze in de buurt zijn. Standaard aan.

Op Android 15 en later verbindt SandFly ook met leesregels die de HID-braillestandaard via Bluetooth gebruiken. De lijst toont elk Bluetooth-apparaat dat HID aanbiedt, dus andere HID-apparaten, zoals toetsenborden, kunnen erin voorkomen; verbinden controleert of het apparaat een brailleleesregel is.

EuroBraille-leesregels worden ondersteund, inclusief de b.note, b.note 2, b.book en b.book 2, met hun toetsenblokken en navigatietoetsen.

#### Instellingen van de brailleleesregel {#braille-displays-settings}

In **Braille** > **Brailleleesregel** heeft de groep **Talen en opdrachten**:

- **Talen**: de brailletabellen in gebruik, gedeeld met het brailletoetsenbord. Zie [](#braille-keyboard-languages).
- **Voorkeurstaal voor lezen** en **Voorkeurstaal voor typen**: de tabellen voor tekst die op de leesregel wordt getoond en voor typen erop.
- **Gewenst brailleniveau**: **Kortschrift** of **Volledige braille**.
- **Opdrachten voor brailleleesregels**: de toetsen van elke opdracht. Zie [](#braille-displays-keys).
- **Braille-elementen**: de afkortingen die de leesregel toont voor elementen op het scherm, zoals "knp" voor een knop of "lnk" voor een link.
- **Opdrachten van brailleleesregel oefenen**: druk, terwijl een leesregel is verbonden, op een toets om zijn opdracht te horen.

De groep **Algemeen** heeft:

- **Automatisch verbinding maken**: zie [](#braille-displays-connect).
- **Schermtoetsenbord verbergen**: houdt andere schermtoetsenborden verborgen terwijl een brailleleesregel is verbonden. Het brailletoetsenbord toont nog steeds zijn strip, omdat typen op de leesregel via dit toetsenbord naar tekstvelden gaat. Standaard uit.
- **Automatisch scrollen**: verplaatst de leesregel op een vaste snelheid. Druk op Spatie met de punten 1, 2, 4, 5 en 6 om dit aan of uit te zetten, en op punt 4 of punt 1 om de duur langer of korter te maken. **Duur van leesregel automatisch aanpassen** verandert de duur met de lengte van de tekst, en **Standaardduur voor leesregel** stelt deze in.
- **Ondertiteling tonen op brailleleesregel**: toont ondertitels van video's en andere media.
- **Leesregels van andere apps**: zie [](#braille-displays-other-apps).
- **Geavanceerde instellingen**: **Knoppen omwisselen voor omhoog en omlaag meedraaien**, **Braille-uitvoer op scherm tonen**, **Berichtduur** (**Kort**, **Gemiddeld** of **Lang**), **Cursor knippert elke** (van **Nooit** tot 2 seconden; de standaardwaarde is 0,75 seconden), **Cursor tonen bij niet-bewerkbare items** (standaard aan), **Apparaatberichten tonen**, dat berichten zoals meldingen en binnenkomende gesprekken op de leesregel toont, en **Apparaatberichten opslaan**, dat een lijst ervan bewaart om te openen met Spatie en de punten 1, 3, 4, 5, 7 en 8.

De opdracht **Naar instellingen voor brailleleesregel**, in de groep **Braille** van **Commando's**, opent deze instellingen. De sneltoetsen **Schakelen tussen braille (graad 2) en braille (graad 1)** en **Braille op scherm tonen of verbergen voor verbonden brailleleesregels** veranderen het brailleniveau en **Braille-uitvoer op scherm tonen** vanaf een fysiek toetsenbord. Zie [](#appendix-keyboard-shortcuts).

#### Kies de toetsen van een opdracht {#braille-displays-keys}

1. Verbind de leesregel.
2. Ga naar **Braille** > **Brailleleesregel** > **Opdrachten voor brailleleesregels**.
3. Kies een groep, dan een opdracht.
4. Kies **Toetsen wijzigen**, en druk op de nieuwe toetsen op de leesregel: een van zijn toetsen, Spatie met punten, of op EuroBraille-leesregels, Backspace met punten.

Als de toetsen al een andere opdracht uitvoeren, biedt een dialoogvenster aan deze naar de nieuwe opdracht te verplaatsen; de andere opdracht heeft dan geen toetsen meer. **Resetten** geeft een opdracht zijn standaardtoetsen terug, en **Alle toetsen resetten** doet dit voor elke opdracht.

**SandFly-opdrachten** toont de opdrachten die gebaren uitvoeren, zoals **SandFly-menu openen**, **Meldingen** of **Lezen vanaf het begin**, per groep, zodat je elke opdracht leesregeltoetsen kunt geven. Opdrachten zonder toetsen op de verbonden leesregel worden vermeld met "Geen toetsen".

Pan- en routeertoetsen kunnen niet worden gewijzigd, behalve de rechter joystick links en rechts op EuroBraille-leesregels. Toetsen zonder Spatie typen nog steeds hun punten in tekstvelden.

Op EuroBraille-leesregels voeren Spatie met punt 2, 3, 5 of 6, en Backspace met punten, niets uit totdat je ze een opdracht toewijst. De cursorroutetoetsen verplaatsen de cursor en activeren items. Het indrukken van de rechter joystick activeert, en links en rechts erop pant. Op de linker joystick verplaatsen links en rechts per teken, en omhoog en omlaag per woord.

#### Leesregels van andere apps {#braille-displays-other-apps}

Een app kan SandFly een brailleleesregel leveren waarmee SandFly zelf geen verbinding kan maken, zoals de ingebouwde toetsen en cellen van een braillenotitietoestel. SandFly gebruikt deze als een verbonden leesregel. Een leesregel met toetsen en zonder cellen werkt ook.

SandFly gebruikt een leesregel van een app alleen nadat je dit toestaat. Wanneer SandFly zo'n app vindt, toont het het dialoogvenster "Toestaan dat" (app) "een brailleleesregel is voor SandFly?", met een waarschuwing dat de app alles wat in braille wordt getoond kan lezen en het apparaat kan bedienen. Kies **Toestaan** of **Niet toestaan**. **Braille** > **Brailleleesregel** > **Leesregels van andere apps** toont deze apps, om elke toe te staan of niet meer toe te staan. Terwijl SandFly er een gebruikt, toont een melding welke app dit is.

Een leesregel die via Bluetooth of USB is verbonden, komt eerst. SandFly gebruikt een leesregel van een app alleen terwijl er geen andere leesregel is verbonden.

Voor ontwikkelaars wordt de API beschreven in [](#api-braille-display).

### Braillewoordenboek en symbolenwoordenboek {#braille-dictionaries}

**Braille** > **Braillewoordenboek** verandert tekst op een brailleleesregel, zoals een symbool dat een woord wordt, of tekst die van de leesregel wordt weggelaten. De items ervan staan los van het spraakwoordenboek, dat verandert hoe tekst wordt uitgesproken.

1. Kies **Vervanging toevoegen**.
2. Voer de **Tekst** in en wat je wilt **Vervangen door**. Een lege vervanging laat de tekst van de leesregel weg.
3. Kies **Alleen hele woorden** of **Reguliere expressie** indien nodig.
4. Kies **Alle apps** of **Kies een app**.

Items worden in volgorde toegepast. Tekst die wordt getypt en de schermen van SandFly worden getoond zoals ze zijn. **Exporteren naar bestand** en **Importeren uit bestand** bewaren en lezen de lijst.

**Braille** > **Symbolenwoordenboek** opent dezelfde lijst als **Spraak** > **Symbolenwoordenboek**: symbolen of reeksen symbolen om te vervangen in spraak en op een brailleleesregel, zoals een punt die door een spatie wordt vervangen. Een item matcht zijn exacte tekst overal, ook direct na een woord, en geldt na het braillewoordenboek. Zie [](#speech).
