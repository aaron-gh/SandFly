## Het scherm verkennen en voorlezen {#reading}

SandFly leest het item voor dat SandFly-focus heeft. Je verplaatst de focus door het scherm aan te raken, door te swipen, met een toetsenbord of een brailleleesregel, en SandFly leest elk item voor waar het naartoe beweegt. Dit hoofdstuk beschrijft hoe je door het scherm beweegt, tekst in stukken leest, doorlopend leest en scrolt, en vermeldt de instellingen op het scherm **Navigatie**.

De gebaren in dit hoofdstuk zijn die van de standaardgebarenindeling, **SandFly-gebaren**. Met **Gebaren** > **Gebarenindeling** ingesteld op **VoiceOver-gebaren** verschillen sommige gebaren. Voor elk standaardgebaar, zie [](#appendix-gestures). Om gebaren te veranderen, zie [](#gestures).

### SandFly-focus {#reading-focus}

SandFly-focus is het item dat SandFly voorleest en waarop het handelt. Een rechthoek op het scherm toont waar deze zich bevindt; om te veranderen hoe die eruitziet, zie [](#display).

SandFly-focus staat los van invoerfocus, het item dat invoer ontvangt van een toetsenbord. Tekstvelden, en sommige webinhoud, kunnen invoerfocus hebben terwijl SandFly-focus elders is.

Een item kan een knop zijn, een regel tekst, een lijstrij, een afbeelding of iets anders dat een app toont. Apps bepalen hoe hun schermen in items zijn verdeeld. Wanneer een item andere tekst bevat, leest SandFly dit allemaal als één item, tenzij **Navigatie** > **Tekst in items afzonderlijk focussen** op een andere keuze dan **Uit** staat. Knoppen zonder label in een item worden overgeslagen, tenzij **Navigatie** > **Knoppen zonder label in items focussen** aan staat. Zie [](#reading-navigation-settings).

Een item dat hoger is dan het scherm, koppen bevat en geen eigen tekst, status of acties heeft, zoals een lang antwoord in ChatGPT, wordt als document voorgelezen: de koppen en alinea's ervan krijgen focus in de volgorde waarin ze in het item staan. Een alinea activeren activeert het item.

### Verkennen via aanraking {#reading-explore}

Raak het scherm aan en beweeg je vinger. SandFly focust en leest het item onder je vinger voor. Wanneer je vinger over een leeg deel van het scherm beweegt, speelt SandFly een geluid.

SandFly wacht een korte tijd na het aanraken van het scherm, om een gebaar van een aanraking te onderscheiden, voordat het het item onder je vinger focust. Om deze wachttijd te veranderen, ga naar **Aanraking** > **Focusvertraging**. De standaardwaarde is 0,1 seconde. Aanraakinstellingen worden beschreven in [](#touch).

- Tussen de pictogrammen van het startscherm aanraken leest de pagina niet voor, zoals "Startscherm 1 van 2". Swipen bereikt dit nog wel.
- Een scherm-in-scherm-venster, zoals een video die over het startscherm speelt, is één item, genoemd naar de app en "scherm in scherm". De bedieningselementen in het venster zijn acties van dat item. Aanraking bereikt elke bediening nog wel.

### Tussen items bewegen {#reading-move}

- Om naar het volgende item te gaan, swipe naar rechts.
- Om naar het vorige item te gaan, swipe naar links.

Items worden voorgelezen in de volgorde die de app geeft, meestal van linksboven naar rechtsonder. Wanneer het volgende item buiten beeld is in een lijst, scrolt SandFly de lijst. Zie [](#reading-scroll).

Swipes bewegen niet naar de statusbalk of de navigatiebalk. Je bereikt deze door aanraking, of met de leesinstelling **Vensters**. Swipes vanuit de app bewegen niet naar het schermtoetsenbord; zie [](#typing).

Aan het einde van het scherm stopt een swipe voorbij het laatste item daar en speelt een geluid. De volgende swipe gaat naar het eerste item. Om dit te veranderen, zie [](#reading-wrap).

Deze opdrachten bewegen naar de uiteinden van het scherm. Ze hebben standaard geen gebaar:

- **Focus op eerste item op het scherm plaatsen**
- **Focus op laatste item op het scherm plaatsen**

Om een gebaar of sneltoets aan een opdracht toe te wijzen, zie [](#commands).

#### Rondgaan {#reading-wrap}

Met **Navigatie** > **Rondgaan** aan, wat de standaard is, gaat een swipe voorbij het laatste item naar het eerste item, en een swipe voorbij het eerste item naar het laatste. Het item wordt voorgelezen met het geluid **Rondgaan**. Zie [](#sound-navigation-sounds).

- **Navigatie** > **Stoppen bij het laatste item voor het rondgaan**: De eerste swipe voorbij het laatste of eerste item stopt daar met het eindgeluid, en alleen de volgende swipe gaat rond. Standaard aan. Dit heeft geen effect terwijl **Rondgaan** uit staat.
- Met **Rondgaan** uit, leest elke swipe of toetsaanslag voorbij het eerste of laatste item dat item opnieuw voor met het eindgeluid. Bewegen op kop, link of bediening in apps stopt ook bij de uiteinden. Webpagina's kunnen zelf nog wel rondgaan.

**Rondgaan** is ook een leesinstelling, die je kunt toevoegen op het scherm **Leesinstellingen** om rondgaan aan of uit te zetten met een swipe omhoog of omlaag. Zie [](#reading-controls).

**Navigatie** > **Rondgaan in leesinstellingen** stelt in of leesinstellingen die door een lijst van waarden gaan, zoals **Spraakmotor**, **Audio-uitvoerapparaat**, **Acties**, **Adressen en nummers** of **Geluidsmodus**, rondgaan van de laatste waarde naar de eerste. Wanneer dit uit staat, leest swipen voorbij de eerste of laatste waarde die waarde opnieuw voor met het eindgeluid. Tot je dit verandert, volgt het **Rondgaan**, zodat items en waarden eenmaal ingesteld anders kunnen rondgaan.

### Een item activeren {#reading-activate}

- Om het gefocuste item te activeren, dubbeltik ergens op het scherm. Dit is de opdracht **Activeren**.
- Om het gefocuste item te tikken en vast te houden, zoals een lange druk doet, dubbeltik en houd vast. Dit is de opdracht **Tikken en vasthouden**.

Dubbeltikken en vasthouden houdt een aanraking op het item vast zolang je vinger op het scherm blijft. **Tikken en vasthouden** vanuit een ander gebaar, een toets of een menu voert in plaats daarvan een lange klik op het item uit, behalve op een item van de startscherm-app: daar houdt het een aanraking op het item vast gedurende de tijd van een lange druk, zodat de snelle acties van de app open blijven.

Wanneer de leesinstelling **Acties** is geselecteerd, voert een dubbeltik de daarin gekozen actie uit. Zie [](#reading-controls).

Met **Typen** > **Dubbeltikken verplaatst cursor naar begin of einde** aan verplaatst een dubbeltik op het tekstveld waarin je typt de cursor naar het begin of einde van de tekst. Zie [](#typing-double-tap-cursor).

**Activeren** doet in al deze gevallen wat een dubbeltik doet, welk gebaar, welke sneltoets, welke spraakopdracht, welk braillecommando of welk script de opdracht ook uitvoert.

**Activeren met een tik**, een opdracht zonder gebaar standaard, tikt op het midden van het gefocuste item op het scherm, voor items die alleen reageren op een vinger op het scherm. Dit heeft Android 11 of hoger nodig; anders wordt het item als gewoonlijk geactiveerd.

Om items te activeren door je vinger op te tillen of met een enkele tik, zie [](#touch).

### Leesinstellingen {#reading-controls}

Een leesinstelling bepaalt wat een swipe omhoog of omlaag doet. De meeste leesinstellingen bewegen op een soort item of stuk tekst, zoals **Koppen** of **Woorden**. Andere veranderen een instelling, zoals **Spreeksnelheid**.

- Om de volgende leesinstelling te selecteren, swipe omlaag en dan omhoog, swipe met drie vingers naar rechts of omlaag, of draai met twee vingers met de klok mee.
- Om de vorige leesinstelling te selecteren, swipe omhoog en dan omlaag, swipe met drie vingers naar links of omhoog, of draai tegen de klok in.
- Om de eerste leesinstelling van de gebruikte lijst te selecteren, wijs je een gebaar of sneltoets toe aan **Eerste leesinstelling**. Deze heeft er standaard geen.
- Om op de geselecteerde leesinstelling te bewegen, swipe omlaag om vooruit te gaan en omhoog om terug te gaan. Dit zijn de opdrachten **Leesinstellingen lager of vooruit verplaatsen** en **Leesinstellingen hoger of achteruit verplaatsen**.
- Met het gebarenprofiel **Leesinstellingen** selecteren swipes omlaag en omhoog de volgende en vorige leesinstelling, en bewegen swipes naar rechts en links op de leesinstelling. Zie [](#gestures-profiles).
- Bij leesinstellingen die een waarde wijzigen, zoals **Schuifregelaar aanpassen**, **Waarde aanpassen** en **Spreeksnelheid**, bepaalt de richting van de swipe de wijziging, welke van de twee opdrachten de swipe ook uitvoert: een swipe omhoog of naar rechts verhoogt de waarde, een swipe omlaag of naar links verlaagt deze. Dit geldt voor rechte swipes met één tot vier vingers. Bij een taal die van rechts naar links wordt geschreven, verhoogt een swipe naar links de waarde en verlaagt een swipe naar rechts deze, tenzij **Gebaren** > **Gebaren spiegelen in talen van rechts naar links** uit staat. Bij andere gebaren, sneltoetsen en opdrachten van een brailleleesregel verhoogt **Leesinstellingen hoger of achteruit verplaatsen** de waarde en verlaagt **Leesinstellingen lager of vooruit verplaatsen** deze.
- De leesinstelling **Scrollen** volgt ook de richting van een rechte swipe: een swipe omhoog of naar rechts scrolt vooruit, een swipe omlaag of naar links scrolt terug. Bij een taal die van rechts naar links wordt geschreven, scrolt een swipe naar links vooruit en een swipe naar rechts terug, tenzij **Gebaren spiegelen in talen van rechts naar links** uit staat. Bij andere gebaren, sneltoetsen en opdrachten van een brailleleesregel scrolt **Leesinstellingen hoger of achteruit verplaatsen** vooruit en **Leesinstellingen lager of vooruit verplaatsen** terug.

SandFly spreekt de naam van elke leesinstelling uit terwijl je deze selecteert. Naar rechts en links swipen beweegt per item, welke leesinstelling ook is geselecteerd, behalve met **Rijen en kolommen** in een tabel.

Leesinstellingen die alleen bij sommige items passen, zoals **Acties** bij een item met acties of **Rijen en kolommen** in een tabel, verschijnen in de lijst alleen waar ze van toepassing zijn. **Leesinstellingen** > **Leesinstelling automatisch wijzigen**, standaard aan, selecteert zo'n leesinstelling wanneer de focus naar een item beweegt dat deze gebruikt, zoals **Acties**, **Schuifregelaar aanpassen**, **Waarde aanpassen** of **Proeflezen**, en selecteert de eerdere leesinstelling opnieuw wanneer de focus weg beweegt. Zet dit uit om de door jou geselecteerde leesinstelling te behouden. In tabellen wordt **Rijen en kolommen** op deze manier alleen geselecteerd met **Navigatie** > **Overschakelen naar tabelnavigatie in tabellen** aan.

Het scherm **Leesinstellingen** stelt in welke leesinstellingen in de lijst staan en in welke volgorde. Het heeft ook lijsten met leesinstellingen, aangepaste leesinstellingen en de letters voor **Letter van een leesinstelling schrijven**, een opdracht die een leesinstelling selecteert op de letter die je op het scherm schrijft, zoals K voor **Koppen**. Deze worden beschreven in [](#commands).

Standaard heeft de lijst deze navigatieleesinstellingen: **Tekens**, **Woorden**, **Regels**, **Alinea's**, **Koppen**, **Links**, **Bedieningselementen**, **Schermzoeken** en, in tabellen, **Rijen en kolommen**. Je kunt de andere toevoegen op het scherm **Leesinstellingen**.

#### Tekst in stukken lezen {#reading-text}

Deze leesinstellingen bewegen door de tekst van het gefocuste item, en dan door naar het volgende of vorige item:

- **Tekens**: één teken tegelijk.
- **Woorden**: één woord tegelijk.
- **Regels**: één regel tegelijk.
- **Zinnen**: één zin tegelijk. Een zin eindigt bij een zinsleesteken, waaronder Chinese 。！？, en aan het einde van een regel. Op webpagina's wordt een zin die doorloopt in een ander item, zoals een link daarbinnen, in delen voorgelezen. Niet standaard in de lijst, en niet beschikbaar in selectiemodus. De opdrachten **Volgende zin** en **Vorige zin**, in de categorie **Navigeren op tekst**, bewegen per zin zonder de leesinstelling.
- **Alinea's**: één alinea tegelijk.

In een tekstveld dat wordt bewerkt, bewegen deze leesinstellingen de cursor, en blijven swipes in het veld. Voor het bewerken van tekst, zie [](#typing). De gebaren van een gebarenprofiel, zoals **Navigeren op tekst**, blijven ook in de tekst van het gefocuste item. Zie [](#gestures-profiles).

SandFly beweegt ook door tekst die een app zelf tekent en niet door schermlezers laat bewegen, zoals berichten in Telegram. In die tekst eindigt een regel bij een regeleinde.

#### Op type item bewegen {#reading-kinds}

Deze leesinstellingen bewegen naar het volgende of vorige item van één soort. Swipe omlaag voor het volgende en omhoog voor het vorige.

- **Standaardnavigatie**: één item tegelijk, zoals naar rechts en links swipen doet. Niet standaard in de lijst.
- **Koppen**, **Links** en **Bedieningselementen**: koppen, links, en items die je kunt gebruiken, zoals knoppen en tekstvelden. Deze werken in apps en op webpagina's. Met **Links** gaat een swipe omlaag vanaf een item met links eerst naar de eerste link ervan, en daarna naar de items erna.
- **Vensters**: andere vensters op het scherm, zoals de volumeregeling of de navigatiebalk. Niet standaard in de lijst.
- **Containers**: uit de huidige container naar de volgende of vorige. Containers zijn lijsten, rasters, scrollweergaven, werkbalken, tabbladbalken, navigatiebalken, zoekbalken en vensterdelen. Een balk binnen een balk, zoals een zoekbalk in een werkbalk, telt als één. Teruggaan beweegt naar het begin van de vorige container, behalve op webpagina's. Niet standaard in de lijst.
- **Verticale navigatie**: het item onder of boven. Zie [](#reading-vertical).
- **Plaatsmarkeringen**: de items die je op het scherm hebt gemarkeerd. Zie [](#reading-place-markers). Niet standaard in de lijst.
- **Schermzoeken**: de resultaten van de laatste schermzoekopdracht. Zie [](#reading-search).
- **Scrollen**: scrolt de lijst vooruit wanneer je omhoog of naar rechts swipet en terug wanneer je omlaag of naar links swipet. Wanneer een lijst niet op scrollen reageert, stuurt SandFly in plaats daarvan een swipe naar de lijst. Niet standaard in de lijst.

De leesinstellingen onder **Elementnavigatie** en **Kopniveaus** op het scherm **Leesinstellingen**, zoals **Herkenningspunten**, **Knoppen**, **Bewerkingsvelden**, **Lijsten** en **Tabellen**, bewegen op de elementen van webpagina's, en werken ook in apps. Zie [](#web).

**Leesinstellingen** > **Links en bedieningselementen alleen in webinhoud**, standaard uit, laat **Links** en **Bedieningselementen** buiten de lijst buiten webinhoud. Gebaren en sneltoetsen voor de volgende of vorige link of bediening werken nog overal.

#### Op tekst of element bewegen zonder leesinstelling {#reading-navigation-commands}

Je kunt een gebaar of sneltoets toewijzen om naar het volgende of vorige teken, woord, regel, alinea, kop, link, bedieningselement, herkenningspunt, knop, selectievakje, keuzerondje, invoerveld, keuzelijst, focusbaar item, afbeelding, lijst, lijstitem, tabel, bezochte link, niet-bezochte link, of kop van een opgegeven niveau te gaan. Deze bewegingen veranderen de geselecteerde leesinstelling niet. In de lijst met opdrachten voor een gebaar staan ze onder **Navigeren op tekst** en **Navigeren op element**. Zie [](#gestures).

### Schuifregelaars {#reading-sliders}

**Schuifregelaar aanpassen** beweegt een schuifregelaar stap voor stap, met een swipe, een sneltoets, een opdracht van een brailleleesregel, of de volumetoetsen met **Volumetoetsen passen schuifregelaars aan** aan. Het scherm **Navigatie** heeft deze instellingen onder **Schuifregelaars**:

- **Stap van schuifregelaar**: **Zoals de app het instelt** (standaard; een gewone Android-schuifregelaar beweegt met 5% van zijn bereik), **1%**, of **Kleinste stap van het bereik**: 1 bij een schuifregelaar met hele getallen, 1% bij andere schuifregelaars. **1%** en **Kleinste stap van het bereik** gelden voor schuifregelaars waarvan SandFly de waarde kan instellen; andere schuifregelaars gebruiken de stap van de app.
- **Stappen overslaan die de waarde niet wijzigen**: na een stap waarbij de uitgesproken waarde gelijk blijft, zet SandFly verdere stappen in dezelfde richting tot de waarde verandert, de schuifregelaar het einde van zijn bereik bereikt, of 200 stappen zijn gezet. Een aanraking of een focuswijziging stopt dit. Standaard uit.

**Waarde invoeren**, in de acties van een schuifregelaar waarvan SandFly de waarde kan instellen, opent een veld voor een waarde tussen de laagste en hoogste getoonde waarde. Bij een schuifregelaar die als percentage wordt uitgesproken, zoals een volumeschuifregelaar die als 30% wordt uitgesproken, toont het veld dat percentage en neemt het een percentage van 0 tot 100 aan, zoals 30 of 12,5.

### Doorlopend lezen {#reading-continuous}

SandFly kan elk item na elkaar voorlezen, en lijsten onderweg scrollen:

- **Lezen vanaf het begin**: leest vanaf het eerste item op het scherm.
- **Lezen vanaf item waarop is gefocust**: leest vanaf het gefocuste item. Dit staat standaard in het SandFly-menu.
- **Voorlezen vanaf gefocust item per leesinstelling**: leest vanaf het gefocuste item, en dan alleen de items van de geselecteerde leesinstelling, zoals elke kop of elke link. Een leesinstelling die niet tussen items van één soort beweegt, leest elk item voor.

Deze opdrachten staan in de categorie **Lezen** van opdrachten en hebben standaard geen gebaar. Je kunt ze uitvoeren vanuit het SandFly-menu, dat een tik met drie vingers opent, of ze toewijzen aan een gebaar of sneltoets. Zie [](#commands).

Terwijl SandFly doorlopend leest:

- Swipe naar rechts of links om naar het volgende item te springen of naar het vorige terug te gaan. Het lezen gaat vanaf daar door.
- Druk op de volumetoetsen om het spraakvolume te veranderen.
- Om te stoppen met lezen, raak het scherm aan of gebruik een ander gebaar.

De eerste keer dat je doorlopend lezen start, toont SandFly **Hoe doorlopend lezen werkt**. Om dit elke keer te tonen, selecteer **Dit bericht altijd tonen**.

SandFly houdt het scherm aan terwijl het leest. Zie [](#speech-stop).

### Scrollen {#reading-scroll}

Naar rechts en links swipen scrolt lijsten zelf wanneer het volgende item buiten beeld is. Je kunt ook zelf scrollen:

- Om vooruit te scrollen, swipe naar rechts en dan naar links. Dit is **Vooruit scrollen**.
- Om terug te scrollen, swipe naar links en dan naar rechts. Dit is **Terug scrollen**. Boven aan een lijst trekt **Terug scrollen** de lijst omlaag, wat deze in de meeste apps vernieuwt. Omlaag trekken heeft Android 13 of hoger nodig.
- Om de app direct te scrollen, sleep twee vingers over het scherm, zoals je zonder SandFly één vinger zou slepen.

In de standaardgebarenindeling gaan swipes met twee vingers naar de app en scrollen deze. Met **Gebaren** > **Swipes met twee vingers in SandFly verwerken** aan, zoals in de VoiceOver-gebarenindeling, voeren swipes met twee vingers in plaats daarvan opdrachten uit: standaard **Omhoog scrollen**, **Omlaag scrollen**, **Naar links scrollen** en **Naar rechts scrollen**, die de inhoud in de richting van de swipe bewegen. Ze wijzigen schuifregelaars, getalkiezers, datumkiezers en tijdkiezers alleen wanneer deze focus hebben. Als geen enkel item op het scherm zijwaarts scrolt, sturen **Naar links scrollen** en **Naar rechts scrollen** een swipe met één vinger naar de pager rond het gefocuste item, zoals de maptabbladen in Solid Explorer. Deze vier opdrachten hebben Android 11 of hoger nodig, en staan niet op horloges.

In een PDF-weergave die geen scrollacties aanbiedt, zoals de PDF-viewer van Google Drive en andere apps die de Android-bibliotheek voor PDF-weergave gebruiken, sturen **Vooruit scrollen**, **Terug scrollen**, **Omhoog scrollen**, **Omlaag scrollen**, **Naar links scrollen** en **Naar rechts scrollen** in plaats daarvan een swipe met één vinger over de PDF-weergave: omhoog voor **Vooruit scrollen** en **Omhoog scrollen**, omlaag voor **Terug scrollen** en **Omlaag scrollen**, en naar links of rechts voor **Naar links scrollen** en **Naar rechts scrollen**. De swipe gaat over het grootste deel van de weergave, zodat het document bijna een heel scherm verschuift. Dit heeft Android 13 of hoger nodig.

Wanneer een lijst die omhoog en omlaag scrolt niet beweegt bij **Vooruit scrollen** of **Terug scrollen**, stuurt SandFly in plaats daarvan een swipe omhoog of omlaag over de lijst, zoals de leesinstelling **Scrollen** doet. Dit gebeurt niet op het startscherm of het vergrendelscherm, en heeft Android 13 of hoger nodig.

Als op een telefoon een scroll met twee vingers het gefocuste item uit beeld beweegt, kan SandFly de focus naar een zichtbaar item in dezelfde lijst verplaatsen. Wanneer je **Vooruit scrollen** of **Terug scrollen** vanaf een lijstitem uitvoert, beweegt de focus mee met de lijst.

Als niets op het scherm in die richting kan scrollen, zoals aan het einde van een lijst, spelen **Vooruit scrollen**, **Terug scrollen** en deze vier opdrachten het geluid **Actie voltooid of einde bereikt** af. Boven aan een lijst trekken **Terug scrollen** en **Omlaag scrollen** de lijst in plaats daarvan omlaag, zonder geluid. Vanaf een brailleleesregel spelen **Vooruit scrollen** en **Terug scrollen** in plaats daarvan het geluid **Braille-opdracht mislukt** af.

Deze opdrachten, in de categorie **Scrollen**, hebben standaard geen gebaar:

- **Naar boven scrollen** en **Naar beneden scrollen** scrollen de lijst die focus heeft naar het begin of einde, een pagina per keer, en focussen dan het eerste of laatste item. Een aanraking, gebaar of toets stopt ze. Niet op horloges.
- **Vernieuwen** scrolt de lijst naar boven en trekt deze omlaag. Dit heeft Android 13 of hoger nodig.
- **Inzoomen** en **Uitzoomen** spreiden twee vingers uit elkaar of knijpen ze samen op het gefocuste item, of zonder focus op het midden van het scherm, zoals op kaarten, foto's en sommige startschermen. De vingers bewegen langs de lange kant van het item, minstens 3 cm uit elkaar en binnen het scherm. Ze hebben Android 11 of hoger nodig.

Terwijl je met twee vingers scrolt, speelt SandFly het scrollgeluid en een lichte trilling voor elk item dat voorbij scrolt. De toonhoogte van het scrollgeluid stijgt van boven naar onder in de lijst. Scrolls die SandFly maakt om het volgende item te bereiken, maken geen geluid. Voor geluids- en trillingsinstellingen, zie [](#sound).

#### Scrollen tijdens swipes {#reading-scroll-swipes}

Deze instellingen op het scherm **Navigatie** veranderen hoe swipes lijsten scrollen:

- **Alvast scrollen naar het volgende item**: Wanneer het gefocuste item het laatste item van een lijst op het scherm is, scrolt SandFly de lijst vooruit terwijl het het item voorleest, tot het volgende item op het scherm staat, zodat de volgende swipe niet op een scroll moet wachten. De focus blijft op het item, en de scroll maakt geen geluid. Na een beweging terug scrolt SandFly in plaats daarvan terug. Het scrolt niet vooruit in tekstvelden, in webinhoud of tijdens doorlopend lezen, en stopt wanneer je het scherm aanraakt, op een toets drukt of een venster verandert. Standaard aan.
- **Volgende item uitspreken tijdens scrollen**: Wanneer een swipe een lijst moet scrollen om het volgende item te bereiken, focust en leest SandFly het item zodra het op het scherm komt, terwijl de lijst nog beweegt. Aan de rand van een Android-scrollweergave kan SandFly doorgaan zodra het bevestigt dat het scrollen het einde heeft bereikt. Zet dit uit om te wachten tot de lijst tot stilstand komt. Standaard aan.
- **Items uitspreken voordat ze in beeld scrollen**: Wanneer een swipe naar een item beweegt dat slechts deels op het scherm staat, leest SandFly dit meteen voor, inclusief de delen die nog buiten de rand van de lijst vallen, in plaats van te wachten tot de lijst scrolt. Standaard uit, omdat sommige apps verborgen tekst buiten een item bewaren in plaats van die te verbergen, en die tekst dan wordt voorgelezen.

### Lijsten en tabellen {#reading-lists-tables}

Wanneer de focus een lijst binnengaat of verlaat, leest SandFly lijstinformatie voor, zoals de positie van het item. **Uitgebreidheidsniveau** > **Lijstinformatie uitspreken**, **Raster- en tabelinformatie uitspreken** en **Aantal lijstitems altijd uitspreken** stellen in wat wordt voorgelezen. Zie [](#verbosity).

De leesinstelling **Lijstitems** en de gebaren en sneltoetsen voor lijstitems bewegen naar het volgende of vorige item van de lijst die focus heeft. Ze gaan voorbij de knoppen en andere delen binnen elk item, zoals de Deel-knop van een bericht, en scrollen de lijst wanneer het volgende item buiten beeld is. Na het laatste item gaan ze door naar de volgende lijst. Buiten een lijst bewegen ze naar het volgende lijstitem op het scherm.

#### Door tabellen navigeren {#reading-tables}

In een tabel beweegt de leesinstelling **Rijen en kolommen** per cel:

- Swipe omlaag of omhoog om naar de volgende of vorige rij te gaan.
- Swipe naar rechts of links om naar de volgende of vorige kolom te gaan.

Terwijl **Rijen en kolommen** is geselecteerd, bewegen naar rechts en naar links swipen altijd per kolom, wat een gebaarprofiel, een appgebaar of een script er ook aan toewijst. Wanneer de focus de tabel verlaat, selecteert SandFly de eerdere leesinstelling opnieuw.

De leesinstellingen **Rij** en **Kolom** bewegen alleen per rij of alleen per kolom met swipes omlaag en omhoog. Ze staan niet standaard in de lijst. **Volgende rij**, **Vorige rij**, **Volgende kolom** en **Vorige kolom** zijn ook opdrachten, in de categorie **Tabellen**, die je aan gebaren kunt toewijzen.

**Navigatie** > **Overschakelen naar tabelnavigatie in tabellen**, standaard uit, selecteert **Rijen en kolommen** wanneer de focus een tabel binnengaat.

De leesinstellingen voor tabellen verschijnen in de lijst alleen in tabellen. In Google Spreadsheets behandelt SandFly het raster van cellen als een tabel, zodat de leesinstellingen en opdrachten voor tabellen tussen cellen bewegen, en de acties van een cel **Cel bewerken** en **Formule invoegen** omvatten.

Of SandFly rij- en kolomnummers en kolomkoppen voorleest bij elke cel, wordt ingesteld door **Uitgebreidheidsniveau** > **Rij- en kolomnummers uitspreken** en **Kolomkoppen voorlezen**. Zie [](#verbosity). Toetsenbordopdrachten die de rij- en kolomkoppen voorlezen, worden beschreven in [](#keyboards).

#### Nieuwe items in een lijst voorlezen {#reading-new-list-items}

SandFly kan de items voorlezen die een app aan een lijst toevoegt terwijl je iets anders doet, zoals de berichten, cadeaus en deelnames in de chat van een TikTok-livestream.

1. Verplaats de focus naar een item in de lijst.
2. Open het SandFly-menu en kies **Nieuwe items in deze lijst voorlezen**.

SandFly leest daarna elk item voor dat aan die lijst wordt toegevoegd wanneer de app de lijst toont, ook nadat de app of de telefoon opnieuw is gestart. Om te stoppen, kies je **Stoppen met voorlezen van nieuwe items in deze lijst** in het SandFly-menu op een item in de lijst.

Het item staat alleen in het SandFly-menu wanneer het gefocuste item in een lijst staat of een lijst is. Om het uit het menu te laten, verwijder je het in **SandFly-menu**. Zie [](#commands-edit-menu).

De opdracht **Nieuwe items in deze lijst voorlezen**, in de categorie **Lezen**, doet hetzelfde voor de lijst van het gefocuste item: deze zet het voorlezen van nieuwe items van de lijst aan, of uit wanneer ze al worden voorgelezen. Buiten een lijst zegt deze **Niet in een lijst**. Deze heeft standaard geen gebaar of sneltoets.

- Nieuwe items worden na de lopende spraak voorgelezen, één tegelijk en maximaal twee per seconde. Als er meer binnenkomen dan SandFly kan voorlezen, worden de oudste wachtende weggelaten, zodat er maximaal vijf wachten.
- De focus verplaatsen of andere spraak die je veroorzaakt, stopt het item dat wordt voorgelezen; het volgende nieuwe item wordt daarna voorgelezen.
- SandFly vergelijkt de rijen op het scherm met de rijen ervoor. Lijsten die items aan het einde toevoegen en lijsten die ze bovenaan toevoegen, werken allebei. Een item waarvan de tekst verandert, zoals een teller van cadeaus, wordt niet opnieuw voorgelezen.
- Rijen die verschijnen doordat je de lijst scrolt, worden niet voorgelezen.

**Uitgebreidheidsniveau** > **Nieuwe items in lijsten voorlezen** vermeldt de lijsten waarvan de nieuwe items worden voorgelezen, met de naam van de app van elke lijst. Dubbeltik op een lijst en kies **Verwijderen**, of gebruik **Verwijderen** in de **Acties** ervan, om het voorlezen van de nieuwe items te stoppen. **Alle lijsten verwijderen**, aan het einde, verwijdert elke lijst.

#### Het gefocuste item bewaken {#reading-monitor-item}

De opdracht **Bewaking van gefocust item aan- of uitzetten**, in de categorie **Lezen**, bewaakt het gefocuste item, zoals een voortgangsbalk of een statustekst. SandFly meldt **Itembewaking aan**, en leest vanaf dan de tekst van dat item voor telkens wanneer die verandert, ook nadat de focus naar andere items is verplaatst. Voer de opdracht opnieuw uit om te stoppen; SandFly meldt **Itembewaking uit**. De opdracht heeft standaard geen gebaar of sneltoets; zie [](#gestures-change).

- SandFly leest de tekst, inhoudsbeschrijving en statusbeschrijving van het item en van de items erin voor, zoals het percentage van een voortgangsbalk.
- Een wijziging wordt na de lopende spraak voorgelezen, maximaal twee per seconde. Als de tekst opnieuw verandert voordat die is voorgelezen, wordt alleen de nieuwste tekst voorgelezen.
- Er wordt één item tegelijk bewaakt. Wanneer het item of het venster ervan niet meer op het scherm staat, stopt de bewaking en meldt SandFly **Bewaakt item verwijderd. Itembewaking uit**. De bewaking stopt ook wanneer SandFly pauzeert.
- Zonder gefocust item zegt de opdracht **Geen enkel item heeft focus**.

### Vensters, containers en items daaronder {#reading-windows}

- Om naar het volgende venster te gaan, swipe met vier vingers omlaag. Om naar het vorige venster te gaan, swipe met vier vingers omhoog. Dit zijn **Volgend venster** en **Vorig venster**.
- Om naar de volgende container te gaan, swipe met vier vingers naar rechts. Om naar de vorige container te gaan, swipe met vier vingers naar links. Dit zijn **Volgende container** en **Vorige container**, die bij dezelfde containers stoppen als de leesinstelling **Containers**.

**Navigatie** > **Van de statusbalk en navigatiebalk naar andere vensters gaan**, standaard uit: Wanneer de focus in de statusbalk of de navigatiebalk staat, zoals na het aanraken ervan, beweegt swipen voorbij het eerste of laatste item van de balk naar de app. Wanneer dit uit staat, gaan swipes om de balk heen.

#### Verticale navigatie {#reading-vertical}

De leesinstelling **Verticale navigatie** beweegt naar het item onder wanneer je omlaag swipet en het item boven wanneer je omhoog swipet. Deze gaat voorbij de andere items van dezelfde rij, zoals de knoppen naast de titel van een video of de naam van een bestand, en blijft in de kolom van het gefocuste item: vanaf een toets op een toetsenblok beweegt deze naar de toets onder of boven. In een lijst blijft deze in de lijst, en scrolt de lijst een pagina wanneer er geen rij onder of boven op het scherm staat. Aan het einde van de lijst, of buiten een lijst, beweegt deze naar het item onder of boven op het scherm, en speelt het eindgeluid wanneer er geen is.

De opdrachten **Naar item onder gaan** en **Naar item boven gaan** maken dezelfde bewegingen vanuit een gebaar of sneltoets, zonder de leesinstelling. **Naar item links gaan** en **Naar item rechts gaan** bewegen naar het dichtstbijzijnde item op het scherm in die richting. Geen van deze heeft standaard een gebaar.

#### Plaatsmarkeringen {#reading-place-markers}

Een plaatsmarkering markeert een item op een scherm waar je naar terug wilt, zoals een kop op een webpagina, het berichtveld van een chat of één bericht. Elk scherm van een app heeft zijn eigen markeringen, genummerd van 1 tot 10. Een scherm is een activity van een app, dus in sommige apps, zoals WhatsApp, delen alle chats één reeks van 10 markeringen. Op een webpagina in een browser heeft elke pagina zijn eigen markeringen.

De opdrachten staan in de categorie **Plaatsmarkeringen**. Geen ervan heeft standaard een gebaar of sneltoets.

- **Markering plaatsen** markeert het gefocuste item met het eerste vrije nummer. Als alle 10 in gebruik zijn, verplaatst deze de markering die je het langst geleden hebt gebruikt en zegt op welk item die stond. Op een item dat al een markering heeft, zegt deze het nummer ervan.
- **Markering 1 plaatsen** tot en met **Markering 10 plaatsen** markeren het gefocuste item met dat nummer. Een markering die dat nummer had, gaat naar dit item, en een item dat een andere markering had, krijgt het nieuwe nummer.
- **Naar markering 1** tot en met **Naar markering 10** gaan naar de markering met dat nummer.
- **Volgende markering** en **Vorige markering** gaan naar de volgende of vorige markering op het scherm. In een lijst scrollen ze naar een markering verder omlaag of omhoog wanneer de lijst haar rijen nummert.
- **Terug van markering** gaat terug naar het item waar je was voordat je naar een markering sprong. Zie [](#reading-place-markers-return).
- **Markering verwijderen** verwijdert de markering van het gefocuste item, en **Alle markeringen op dit scherm verwijderen** verwijdert de markeringen van het scherm.
- **Plaatsmarkeringen beheren** vermeldt de markeringen van elk scherm, om ze te verwijderen. Zie [](#reading-place-markers-manage).

De leesinstelling **Plaatsmarkeringen** gaat naar de volgende markering wanneer je omlaag swipet en naar de vorige wanneer je omhoog swipet, in de volgorde van het scherm, en speelt het eindgeluid wanneer er geen andere is. Zet deze aan in **Leesinstellingen**.

Markeringen blijven bewaard wanneer de app of de telefoon opnieuw start. SandFly vindt het item van een markering terug aan de hand van de plaats op het scherm en de tekst, zodat het wordt gevonden nadat het scherm draait of de telefoon wordt opengevouwen, en nadat een webpagina opnieuw wordt geladen, zolang het item en de items eromheen hetzelfde zijn. Als het item in een lijst staat en niet op het scherm, scrolt SandFly de lijst ernaartoe. Een lijst die naar een rij kan springen, springt naar de rij waar het item stond. Anders scrolt SandFly een pagina per keer, met een zacht geluid voor elke pagina, maximaal 10 pagina's vanaf waar de lijst stond: naar de rij van het item wanneer de lijst haar rijen nummert, en eerst omhoog en dan omlaag wanneer dat niet zo is. SandFly bladert niet naar een rij die meer dan 10 pagina's verder staat, en scrolt helemaal niet voor een rij voorbij het einde van de lijst. Raak het scherm aan of druk op een toets om te stoppen. Als het item er niet is, zegt SandFly dat de markering niet is gevonden, zet de lijst terug waar die stond, en laat de markering en de focus zoals ze waren. De focus gaat alleen naar een item waarmee één node overeenkomt: een bericht met dezelfde tekst in een andere chat wordt niet voor het gemarkeerde aangezien, en wanneer twee items even goed overeenkomen, krijgt geen van beide focus.

Markeringen bewaren de tekst van de items die ze markeren, maar niet wat in tekstvelden is getypt en niets van wachtwoordvelden. Ze worden niet opgenomen in back-ups van instellingen of in instellingenprofielen, en kunnen niet worden gebruikt terwijl de telefoon is vergrendeld. Vlak nadat SandFly start, is een scherm van een app pas bekend zodra de app van venster wisselt, en in een browser is een pagina pas bekend wanneer de adresbalk het adres ervan toont. Tot dan zegt SandFly **Scherm onbekend** wanneer je een markering plaatst of verwijdert.

#### Plaatsmarkeringen beheren {#reading-place-markers-manage}

**Plaatsmarkeringen**, in de instellingen voor SandFly, vermeldt de schermen die markeringen hebben. De opdracht **Plaatsmarkeringen beheren**, in de categorie **Plaatsmarkeringen**, opent dezelfde lijst met het scherm waarop de opdracht werd uitgevoerd bovenaan, met de naam **Dit scherm**. De andere schermen volgen, het laatst gebruikte eerst. Elk scherm toont de naam van de app, de naam van het scherm en het aantal markeringen. De naam van het scherm is de titel van het venster, of van de pagina in een browser, toen er voor het laatst een markering op werd geplaatst. Zonder titel is het de naam van het scherm van de app, zoals **Gesprek**, of **Pagina** in een browser.

- Dubbeltik op een scherm om de markeringen ervan te vermelden, met het nummer en de tekst van elke markering. Een markering op een item zonder tekst toont de rol ervan, zoals **Knop**.
- Dubbeltik op een markering en kies **Markering verwijderen** om die te verwijderen. **Markering verwijderen** staat ook in de **Acties** van elke markering.
- **Alle markeringen op dit scherm verwijderen** verwijdert de markeringen van een scherm, nadat je bevestigt wanneer het er meer dan één heeft. Deze staat aan het einde van de markeringen van het scherm en in de **Acties** van elk scherm in de lijst.
- **Alle markeringen verwijderen**, aan het einde van de lijst, verwijdert de markeringen van elk scherm nadat je bevestigt.

De lijst kan niet worden geopend terwijl de telefoon is vergrendeld.

#### Terug van markering {#reading-place-markers-return}

**Terug van markering**, in de categorie **Plaatsmarkeringen**, gaat terug naar het item waar je was toen je naar een markering sprong met **Naar markering**, **Volgende markering**, **Vorige markering** of de leesinstelling **Plaatsmarkeringen**: de terugkeerpositie.

- Als je vanaf de markering doorspringt naar een andere, blijft de terugkeerpositie behouden, zodat **Terug van markering** je terugbrengt naar waar je begon.
- Teruggaan maakt het item dat je verlaat de terugkeerpositie, zodat de opdracht nogmaals uitvoeren je terugbrengt naar de markering.
- Er is één terugkeerpositie, op het scherm van de laatste sprong. Op een ander scherm zegt SandFly **Geen positie om naar terug te gaan op dit scherm**.
- SandFly vindt de terugkeerpositie terug zoals een markering, en scrolt een lijst ernaartoe. Als die er niet is, zegt SandFly **Positie om naar terug te gaan niet gevonden** en blijft de focus waar die is.

De terugkeerpositie wordt niet opgeslagen en wordt vergeten wanneer SandFly wordt uitgeschakeld.

### Focus wanneer het scherm verandert {#reading-screen-changes}

Wanneer een venster opent, of je teruggaat naar een scherm, beweegt SandFly de focus daarin: naar het item waar je was, naar het tekstveld met de cursor, of naar het eerste item. Dit geldt ook voor SandFly-menu's en dialoogvensters.

Nadat je een item in een lijst activeert, zoals een map in een bestandsbeheerder of een pagina in Instellingen, en teruggaat, keert de focus terug naar dat item wanneer de lijst dit binnen twee seconden weer toont. Dit werkt ook in apps die de lijst veranderen zonder een nieuw venster te openen.

Om de focus te laten staan waar deze is, zet **Navigatie** > **Verplaats de focus naar nieuwe vensters** uit. SandFly leest dan alleen de naam van het venster voor, en de volgende swipe beweegt naar het eerste item. Focus volgt invoerfocus alleen wanneer je invoerfocus verplaatst met een toets, zoals een pijltoets of Tab. Op tv's beweegt de focus altijd naar nieuwe vensters.

Wanneer het gefocuste item verdwijnt, zoals een advertentie die inklapt of een lijstrij die wordt verwijderd, focust SandFly het item dat nu op die plaats staat, en gaat het voorlezen vanaf daar door.

### Het scherm doorzoeken {#reading-search}

Schermzoeken vindt items op het scherm aan de hand van hun tekst.

1. Swipe naar links en dan omlaag. Dit is de opdracht **Schermzoeken**, in de categorie **SandFly**.
2. Typ een woord in het zoekveld. SandFly vermeldt de overeenkomende items en leest het aantal overeenkomsten voor.
3. Dubbeltik op een resultaat om de focus daarnaar te verplaatsen.

Het zoekvenster heeft ook **Volgend scherm** en **Vorig scherm**, die het scherm erachter scrollen om meer van een lijst te doorzoeken, **Invoer wissen** en **Zoekopdracht afsluiten**.

Na een zoekopdracht beweegt de leesinstelling **Schermzoeken** tussen de resultaten: swipe omlaag voor het volgende resultaat en omhoog voor het vorige. Schermzoeken staat niet op horloges.

### Adressen en nummers {#reading-addresses}

De leesinstelling **Adressen en nummers** vermeldt de webadressen, e-mailadressen, telefoonnummers en codes van 4 tot 8 cijfers in de tekst van het gefocuste item, ook wanneer de app er geen links van maakt, zoals in een chatbericht of in een melding met een eenmalige code.

1. Voeg op het scherm **Leesinstellingen** **Adressen en nummers** toe. Dit staat standaard uit.
2. Focus het item, en selecteer **Adressen en nummers**.
3. Swipe omhoog of omlaag tot SandFly het adres of nummer voorleest dat je wilt.
4. Dubbeltik. Een webadres opent, een e-mailadres opent een nieuwe e-mail, een telefoonnummer opent in de telefoon-app (**Bellen** en het nummer), en een code wordt gekopieerd (**Kopiëren** en de code).

**Adressen en nummers** is ook een item van het SandFly-menu en een opdracht, in de categorie **Activeren**. **Leesinstellingen** > **Op te nemen adressen en nummers** zet elke soort aan of uit: **Webadressen**, **E-mailadressen**, **Telefoonnummers** en **Cijfercodes**.

Telefoonnummers worden gevonden door de tekstclassificatie van Android, die ook datums, tijden, straatadressen en vluchtnummers vindt. Cijfers in een van deze, en cijfers verbonden aan een woord, een gebruikersnaam, een tijd of een bedrag, worden niet als codes vermeld. Andere nummers van 4 tot 8 cijfers, zoals een jaar in een kop, worden als codes vermeld. De tekst wordt gelezen wanneer je de leesinstelling swipet of het SandFly-menu opent, wat tot een seconde kan duren. Op Android 8, en wanneer de tekstclassificatie niet binnen een seconde antwoordt, worden alleen web- en e-mailadressen vermeld.

### Wiskunde {#reading-math}

SandFly leest wiskunde voor in elke app:

- **Formules op webpagina's**: MathML in Chrome, WebView en apps die webpagina's tonen, waaronder pagina's met MathJax en KaTeX. Een formule is één item, voorgelezen als wiskunde en gevolgd door "wiskunde", zoals "x kwadraat plus 1 is gelijk aan 0, wiskunde".
- **LaTeX in tekst**: LaTeX tussen `$`-tekens, `$$`-tekens, `\(` en `\)`, of `\[` en `\]`, of in een omgeving zoals `\begin{equation}`, in de tekst van elk item, zoals een antwoord in een AI-chat. **Uitgebreidheidsniveau** > **LaTeX als wiskunde voorlezen** zet dit uit. Per teken bewegen in een tekstveld leest de tekens voor.

Wetenschappelijke notatie wordt ook voorgelezen:

- **Scheikunde**, uit `\ce{…}` van LaTeX: "2 H 2 plus O 2 reageert tot 2 H 2 O", ladingen zoals "S O 4 2 min", toestanden zoals "opgelost in water", en de evenwichtspijl.
- **Eenheden** na getallen, uit `\SI{…}{…}`, `\qty`, `\si`, `\unit`, `\mathrm{m/s^2}`, of getypte tekst zoals 9,8 m/s²: "9,8 meter per seconde kwadraat".
- **Vectoren**: vette letters ("vet v"), pijlen ("vector v"), dakjes ("i dakje"), "punt" en "kruis" tussen vectoren, en "lengte van" tussen strepen.
- **Natuurkunde**: afgeleiden, zoals "de afgeleide van y naar x" en "de tweede partiële afgeleide van f naar x", `\dv`, `\pdv`, `\abs`, `\norm` en `\braket` van het pakket physics, Dirac-notatie ("bra psi", "ket psi"), en nucliden ("C 14, atoomnummer 6").
- **Biologie**: DNA-, RNA- en eiwitsequenties in tekst, van 12 basen of 20 aminozuren of meer. Zie [](#reading-math-explore).

Korte delen worden in korte vormen voorgelezen, zoals "x kwadraat", "a over b" en "wortel van x". Een langer deel eindigt met "einde breuk", "einde wortel", "einde macht", "einde index" of "einde absolute waarde". Een matrix wordt rij voor rij voorgelezen, zoals "de 2 bij 2 matrix; rij 1; a, b; rij 2; c, d"; bij een grotere matrix, of een met langere elementen, wordt de kolom van elk element genoemd. Een functie die per geval is gedefinieerd, wordt voorgelezen als "2 gevallen; geval 1; x als x is groter dan of gelijk aan 0; geval 2; …". Op een brailleleesregel worden formules en LaTeX getoond in de **Braillecode voor wiskunde**. Een brailleleesregel heeft één regel, dus een matrix wordt rij na rij getoond, elke rij tussen vergrote haakjes; in UEB worden rijen gescheiden door punten 4-5-6 en een spatie. Zie [](#braille-displays-settings).

#### Wiskunde verkennen {#reading-math-explore}

**Wiskunde verkennen** beweegt door de delen van de formule in het gefocuste item, zoals MathCAT in NVDA doet. Kies **Wiskunde en wetenschap** > **Wiskunde verkennen** in het SandFly-menu, of gebruik de opdracht **Wiskunde verkennen** uit de groep **Lezen** van **Commando's**. SandFly zegt "Wiskundeverkenner" en het eerste deel.

- Swipe naar rechts of links: het volgende of vorige deel op hetzelfde niveau, zoals de volgende term van een som. Voorbij het laatste deel van een breuk, wortel of ander deel gaat de verkenner eruit en verder, zoals "uit teller, in noemer, 2".
- Swipe omlaag: in het huidige deel, zoals "in teller, x plus 1". Een getal of naam van meerdere tekens, zoals 365 of sin, wordt teken voor teken betreden.
- Swipe omhoog: terug naar het deel eromheen.
- Dubbeltik: leest de hele formule voor.

Een deel wordt voorgelezen met zijn plaats wanneer je erin gaat: "in teller", "in noemer", "in grondtal", "in exponent", "in index", "in radicand", "in wortelindex", "in ondergrens", "in bovengrens", "in onder" of "in boven", en "in rij" en "in kolom" in een matrix. Aan beide uiteinden van de formule zegt SandFly "begin formule" of "einde formule"; bij een deel zonder inhoud "helemaal ingezoomd"; en bij de hele formule "helemaal uitgezoomd". Elk ander gebaar, of de focus naar een ander item verplaatsen, beëindigt de verkenner.

Op een brailleleesregel wordt de hele formule getoond in de **Braillecode voor wiskunde** terwijl je verkent, met punten 7 en 8 onder de eerste en laatste cel van het huidige deel.

Met een fysiek toetsenbord, zoals met MathCAT in NVDA:

- Pijl-rechts en Pijl-links: het volgende of vorige deel.
- Pijl-omlaag: in het huidige deel. Pijl-omhoog: terug eruit.
- Home en End: het eerste of laatste deel op hetzelfde niveau.
- Enter: waar het deel staat, zoals "in teller, x".
- Spatie: leest het huidige deel opnieuw voor.
- Shift+Spatie: wat dubbeltikken doet.
- Escape: beëindigt de verkenner.

Alleen deze toetsen zonder Ctrl, Alt of de SandFly-toets worden opgevangen; sneltoetsen werken zoals voorheen. Met een brailleleesregel:

- Volgend item en vorig item: het volgende of vorige deel.
- Volgende regel en vorige regel: in het huidige deel, of terug eruit.
- Begin en einde: het eerste of laatste deel op hetzelfde niveau.
- Activeren (standaard punt 8): wat dubbeltikken doet.
- Lang drukken (standaard spatie met punten 3 5 6): waar het deel staat.
- Een cursorroutingtoets: gaat naar het deel van de formule eronder.
- Terug: beëindigt de verkenner.

Pannen beweegt langs de formule. Elk ander gebaar, elke andere toets of opdracht van de leesregel beëindigt de verkenner en doet dan wat die doet. Dezelfde toetsen en opdrachten bewegen door grafieken en sequenties, waarvan het huidige punt of codon in woorden op de leesregel wordt getoond.

Op een item met een DNA-, RNA- of eiwitsequentie en zonder wiskunde heeft **Wiskunde en wetenschap** de optie **Reeks verkennen**: naar rechts of links swipen beweegt codon voor codon, zoals "codon 1, A T G, methionine", of in een eiwit aminozuur voor aminozuur; omlaag swipen gaat base voor base in een codon, en dubbeltikken geeft de soort, de lengte, het aantal codons en het GC-gehalte.

In een item met tekst leest de verkenner de LaTeX erin voor, of anders de delen van de tekst met wiskundige symbolen, zoals x² + 2x + 1 = 0, zonder de woorden eromheen.

#### Wiskunde kopiëren {#reading-math-copy}

**Wiskunde en wetenschap** in het SandFly-menu heeft ook **Kopiëren als LaTeX**, **Kopiëren als Nemeth-braille** en **Kopiëren als platte tekst**, zoals x² + √2. Het item **Wiskunde en wetenschap** verschijnt wanneer het gefocuste item wiskunde of een sequentie bevat. Om wiskunde te schrijven, zie [](#typing-math).

### Grafieken {#reading-charts}

**Grafiek verkennen** beweegt door de gegevens van een grafiek. Kies **Wiskunde en wetenschap** > **Grafiek verkennen** in het SandFly-menu, of gebruik de opdracht **Grafiek verkennen** uit de groep **Lezen** van **Commando's**. SandFly vindt de gegevens in:

- een tabel met getallen, met labels in de eerste kolom en een reeks in elke kolom met getallen;
- een grafiek waarvan de staven, punten of segmenten zijn gelabeld met hun waarden, zoals toegankelijke grafiekbibliotheken als Highcharts ze op webpagina's labelen;
- een lijst met gelabelde waarden in tekst, zoals "jan: 32, feb: 40, mrt: 28";
- de beschrijving van een item dat als grafiek is benoemd, met waarden in een lijst zoals "Wakker 19%, REM 6%, Licht 50%, Diep 23%", zoals in Samsung Health;
- een grafiek die als afbeelding is getekend, of een item van een app waarvan de beschrijving begint met "Chart" of waarvan de resource-ID een grafiek noemt, zonder gegevens in de beschrijving: gelezen door de AI-dienst voor afbeeldingsbeschrijvingen, wanneer AI op het apparaat antwoordt of **Afbeelding beschrijven** er afbeeldingen naartoe mag sturen. SandFly speelt de voortgangstonen af terwijl het wacht.

SandFly zegt "Grafiekverkenner" en wat de grafiek toont: de soort, de titel, het aantal staven, punten of segmenten, de laagste en hoogste waarde met hun labels, en of de waarden stijgen, dalen of geen duidelijke trend tonen; bij een cirkeldiagram het grootste segment en het aandeel ervan. Dan:

- Swipe naar rechts of links: het volgende of vorige punt, zoals "feb, 40", met een toon waarvan de toonhoogte stijgt met de waarde, van 220 Hz voor de laagste waarde van de grafiek tot 1760 Hz voor de hoogste. Bij een lijndiagram volgt de wijziging ten opzichte van het punt ervoor, zoals "omhoog 8"; bij een cirkeldiagram het aandeel van het segment, zoals "25 procent".
- Swipe omlaag of omhoog: de volgende of vorige reeks, bij hetzelfde punt, zoals "reeks 2 van 3, Osaka".
- Dubbeltik: speelt de reeks af als tonen, één voor elk punt, als audiografiek.

Elk ander gebaar, of de focus naar een ander item verplaatsen, beëindigt de verkenner. Het item **Wiskunde en wetenschap** biedt **Grafiek verkennen** aan wanneer het gefocuste item grafiekgegevens heeft, een afbeelding is die als grafiek is benoemd, zoals "Staafdiagram van de verkoop", of een grafiek van een app is, zoals "Grafiek, bloedzuurstof"; de opdracht probeert elke afbeelding.

### Tekst van het scherm kopiëren {#reading-copy-text}

**Tekst van scherm kopiëren**, een opdracht in de categorie **Tekstverwerking** zonder gebaar standaard, opent een venster met de tekst op het scherm als een lijst met selectievakjes.

Het venster toont de tekst op het scherm. Als het scherm een lijst of pagina heeft die scrolt, scrollen **Omhoog scrollen** boven de lijst en **Omlaag scrollen** eronder die lijst een pagina verder dan de tot dan toe vermelde tekst, en wordt de tekst van die pagina toegevoegd. SandFly zegt "Toegevoegd" en het aantal toegevoegde stukken. Aangevinkte stukken blijven aangevinkt. Als de lijst aan het begin of einde staat, zegt SandFly "Geen tekst meer". De lijst scrollt terug naar waar hij stond toen het venster sluit.

1. Voer **Tekst van scherm kopiëren** uit.
2. Kies onder **Granulariteit** hoe de tekst wordt verdeeld: **Adressen en nummers**, **Tekens**, **Woorden** of **Alinea's**. **Woorden** is als eerste geselecteerd.
3. Vink de stukken aan die je wilt. Om een reeks aan te vinken, dubbeltik en houd het eerste stuk vast en dan het laatste, of gebruik de acties **Selectie starten** en **Selectie beëindigen**. **Alles selecteren** vinkt elk stuk aan.
4. Selecteer **Kopiëren**. De aangevinkte stukken worden op volgorde gekopieerd: woorden met een spatie ertussen, tekens zonder iets ertussen, alinea's met een lege regel ertussen, en adressen en nummers één per regel.

**Adressen en nummers** vermeldt elk webadres, e-mailadres, telefoonnummer en code op het scherm zoals geschreven, zodat je een telefoonnummer kunt kopiëren in plaats van het te bellen. Dit verschijnt alleen wanneer het scherm die heeft, en vermeldt elke soort, wat **Op te nemen adressen en nummers** ook is ingesteld. Ze vinden kan het venster tot een seconde langer laten openen.

Het venster bevat maximaal 1000 stukken; wanneer de tekst langer is, leest het "Lijst afgekapt bij" en het aantal stukken. Voor andere manieren om tekst te kopiëren, zie [](#typing).

### App-widgets voorlezen {#reading-app-widgets}

**App-widgets**, in de instellingen van SandFly, voegt widgets van andere apps toe, zoals een weersverwachting, de volgende vertrektijden bij een halte of de voortgang van een download, zodat SandFly hun tekst voorleest zonder naar het startscherm te gaan. De widgets worden niet op het scherm getoond.

- **Widget toevoegen** toont de apps met widgets, en daarna de widgets van de app die je kiest. De eerste keer vraagt Android of SandFly widgets mag maken en hun gegevens mag openen. Een widget met instellingen, zoals de stad van een weerwidget, opent deze voordat de widget wordt toegevoegd.
- Elke widget heet naar zijn app en de widget, zoals "Weer: Verwachting". Hij heeft de acties **Tekst tonen**, die zijn tekst in een dialoogvenster toont, **Widgetinstellingen**, voor widgets waarvan de instellingen na het toevoegen kunnen worden gewijzigd, **Naam wijzigen** en **Verwijderen**. Een widget kiezen toont dezelfde acties.
- "Widget niet beschikbaar" onder een widget betekent dat zijn app de widget nu niet toont. Een widget waarvan de app is verwijderd, verdwijnt uit de lijst.

Elke widget heeft een opdracht **Widget voorlezen**, zoals **Widget voorlezen: Weer: Verwachting**, in de categorie **App-widgets**, zonder gebaar of sneltoets totdat je er een toewijst. Deze leest de tekst die de widget toont, in de volgorde van de weergaven van de widget, zoals "Halte A, 12:05, Lijn 4", en de beschrijving van pictogrammen zonder tekst. Een lijst in een widget wordt voorgelezen tot en met de eerste 30 items. Een widget met een lijst die zijn app laadt, kan tot 2,5 seconden duren. Wanneer de widget geen tekst toont, zegt SandFly "Geen tekst in widget"; wanneer deze niet kan worden gelezen, "Widget niet beschikbaar".

Om widgets aan **Status uitspreken** toe te voegen, zet je **App-widgets** aan in **Uitgebreidheidsniveau** > **Status voorlezen**. Zie [](#verbosity-status-readout).

Scripts lezen widgets met `sf.widgets`. Zie [](#api-scripting).

Een widget toont wat zijn app als laatste heeft gestuurd; een app die zijn widget maar af en toe bijwerkt, toont daar ook oudere informatie. **App-widgets** wordt niet getoond op horloges en tv's.

### Navigatie-instellingen {#reading-navigation-settings}

Het scherm **Navigatie** in de instellingen voor SandFly heeft deze instellingen:

- **Rondgaan**: Voorbij het laatste item swipen gaat naar het eerste, en voorbij het eerste naar het laatste. Standaard aan. Zie [](#reading-wrap).
- **Stoppen bij het laatste item voor het rondgaan**: De eerste swipe voorbij het einde stopt daar; de volgende gaat rond. Standaard aan.
- **Rondgaan in leesinstellingen**: Waarden van leesinstellingen gaan rond van de laatste naar de eerste. Volgt **Rondgaan** tot je dit verandert.
- **Van de statusbalk en navigatiebalk naar andere vensters gaan**: Swipes voorbij het einde van een systeembalk bewegen naar de app. Standaard uit. Zie [](#reading-windows).
- **Verplaats de focus naar nieuwe vensters**: De focus beweegt naar vensters die openen. Standaard aan. Zie [](#reading-screen-changes).
- **Items uitspreken voordat ze in beeld scrollen**: Items die deels buiten beeld staan, worden voorgelezen voordat de lijst scrolt. Standaard uit. Zie [](#reading-scroll-swipes).
- **Alvast scrollen naar het volgende item**: Lijsten scrollen alvast terwijl het laatste item op het scherm wordt voorgelezen. Standaard aan.
- **Volgende item uitspreken tijdens scrollen**: Het volgende item wordt voorgelezen zodra het op het scherm komt. Standaard aan.
- **Tekst in items afzonderlijk focussen**: welke tekst en statussen binnen een item een eigen focus krijgen, zodat je ze kunt bereiken door te swipen en door aanraking. Een stuk tekst binnen een item activeren activeert het item. De opdracht **Tekst in items afzonderlijk focussen**, in de categorie **Navigatie**, gaat door de keuzes en leest de gekozen keuze voor.
  - **Uit**, de standaard: het item wordt als één geheel voorgelezen.
  - **Alleen tekst die niet in het label van het item staat**: een stuk tekst of een status krijgt alleen een eigen focus wanneer het item dit niet al zegt, zoals wanneer de app het item een label geeft zonder tekst die erin wordt getoond. Hoofdletters, leestekens en spaties worden bij het vergelijken genegeerd. Het item houdt zijn focus.
  - **Altijd**: elk stuk tekst en elke status krijgt een eigen focus. Het item zelf houdt alleen focus wanneer het eigen tekst, een eigen status of eigen acties heeft.
- **Knoppen zonder label in items focussen**: een knop zonder label binnen een ander item, zoals een afbeelding zonder label die een app klikbaar heeft gemaakt binnen een klikbare rij, krijgt een eigen focus, zodat je die kunt bereiken door te swipen en door aanraking. Deze wordt voorgelezen zoals andere knoppen zonder label, en kan een aangepast label krijgen; zie [](#scripts-labels). Standaard uit. Knoppen met een label binnen items krijgen altijd een eigen focus.
- **Overschakelen naar tabelnavigatie in tabellen**: **Rijen en kolommen** wordt geselecteerd wanneer de focus een tabel binnengaat. Standaard uit. Zie [](#reading-tables).
- **Slimme browsemodus** en **Browsemodus per app onthouden**: Zie [](#web).
- **Stap van schuifregelaar** en **Stappen overslaan die de waarde niet wijzigen**, onder **Schuifregelaars**: Zie [](#reading-sliders).
- **Antwoordcitaten in Telegram voorlezen met het bericht**, onder **Apps**: Zie [](#reading-telegram).

#### Telegram {#reading-telegram}

In Telegram en apps die erop zijn gebaseerd, zoals Nekogram:

- Met **Navigatie** > **Antwoordcitaten in Telegram voorlezen met het bericht** aan, wat de standaard is, leest SandFly het citaat van het bericht waarop een bericht reageert samen met het bericht voor, na de tijd, als "in antwoord op" de verzender en de tekst. Het citaat krijgt geen eigen focus; **Naar geciteerd bericht**, in de acties van het bericht, toont het geciteerde bericht. Zet de instelling uit om het citaat als eigen item te hebben; **Naar geciteerd bericht** wordt dan niet aangeboden.
- De Deel-knop naast elk bericht in een kanaal krijgt geen focus wanneer je swipet of het scherm aanraakt. Deze staat in de acties van het bericht, onder de naam die Telegram ervoor geeft, zoals **Delen**.
