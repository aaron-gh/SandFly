## Macro's {#macros}

Een macro is een benoemde lijst met stappen die SandFly na elkaar uitvoert: commando's, tikken op items, getypte tekst, wachttijden, en stappen die het scherm controleren en andere stappen herhalen of overslaan. Elke macro is een opdracht, dus een gebaar, een sneltoets, een menu-item, een spraakopdracht of een startscherm-snelkoppeling kan hem uitvoeren.

Je maakt macro's in **Macro's**, in Instellingen voor SandFly, door stappen toe te voegen of door op te nemen wat je doet. Op horloges bieden macro's geen stappen die de build voor telefoons nodig hebben; zie [](#devices-watch-settings). Voor scripts, die meer kunnen dan macro's, zie [](#scripts).

### Maak een macro {#macros-add}

1. Ga in Instellingen voor SandFly naar **Macro's**.
2. Kies **Macro toevoegen** en voer een naam in. SandFly opent het scherm van de nieuwe macro.
3. Kies **Stap toevoegen**, dan het soort stap, en vul in wat die doet. Zie [](#macros-steps).
4. Herhaal stap 3 voor elke stap.
5. Om de macro te proberen, kies **Nu uitvoeren**.
6. Om hem uit te voeren met een gebaar of sneltoets, kies **Gebaren en sneltoets**. Zie [](#commands-assign).

Om de stappen in plaats daarvan te maken door ze uit te voeren, zie [](#macros-record).

Om een macro te maken die alleen in de app op de voorgrond werkt, open je het SandFly-menu en kies je **Macro voor deze app toevoegen**, of voer je de opdracht met dezelfde naam uit. SandFly opent de lijst met macro's van die app in **Macro's** en vraagt de naam van de nieuwe macro. Het item wordt niet getoond op het vergrendelscherm of terwijl SandFly op de voorgrond staat. **Macro toevoegen** in de categorie **Macro's** van het scherm van een app in **Gebaren** > **Gebaren in apps** doet hetzelfde voor die app; zie [](#gestures-in-apps).

### Het scherm Macro's {#macros-screen}

Het scherm **Macro's** heeft:

- **Macro toevoegen**: maakt een macro voor alle apps.
- **Map toevoegen**: maakt een map voor macro's en opent die. Zie [](#macros-folders).
- **App toevoegen**: kiest een app en opent de lijst met zijn macro's, waar **Macro toevoegen** een macro maakt die alleen in die app werkt.
- **Importeren uit bestand** en **Exporteren naar bestand**: lezen macro's uit een bestand, of slaan alle macro's op in één bestand. In de lijst van een app slaat **Exporteren naar bestand** de macro's van die app op. Zie [](#api-item-files).
- **SandFly-directory**: macro's die SandFly-gebruikers hebben geüpload. Zie [](#profiles-item-directory).
- **Tonen als**: toont de mappen, apps en macro's van de schermen voor macro's als een **Lijst** of een **Raster**. Standaard een lijst. In een raster zijn ze cellen; koppen en acties lopen over de hele breedte van het scherm.
- **Kolommen**: terwijl **Tonen als** op **Raster** staat, het aantal cellen in een rij: **Automatisch**, of 2 tot 6. **Automatisch**, de standaardinstelling, geeft er twee, of drie op schermen van minstens 600 dp breed.
- **Mappen**: de mappen van de macro's voor alle apps, met het aantal macro's in elke map.
- **Alle apps**: de macro's voor alle apps die niet in een map staan.
- **Apps**: elke app die macro's heeft, met het aantal macro's. Kies een app om zijn lijst te openen.

De lijst van een app heeft **Macro toevoegen**, **Map toevoegen**, **Exporteren naar bestand**, de mappen van de macro's van die app, en de macro's ervan die niet in een map staan.

Elke macro in een lijst heeft de toegankelijkheidsacties **Omhoog verplaatsen**, **Omlaag verplaatsen**, **Naar boven verplaatsen**, **Naar onder verplaatsen** en **Verplaatsen vóór…**, die de macro in die lijst verplaatsen. **Verplaatsen vóór…** toont de andere macro's van de lijst en verplaatst de macro direct vóór de macro die je kiest. Een verplaatste macro komt direct vóór of na de macro die hij passeert, ook in het menu **Acties**, het menu van zijn map en de categorie **Macro's** van **Commando's**.

Macro's worden ook opgeslagen in backups van instellingen. Zie [](#profiles).

#### Mappen {#macros-folders}

Mappen ordenen de macro's van een lijst. De macro's voor alle apps en de macro's van elke app hebben eigen mappen. Gebaren, sneltoetsen, spraakopdrachten, menu's en snelkoppelingen op het startscherm voeren een macro in een map uit zoals voorheen. Een map is ook een opdracht, die een menu opent met de macro's erin. Zie [](#macros-folder-command).

Om een macro in een map te zetten, kies je **Map** op het scherm van de macro, en dan de map. **Geen map** haalt de macro uit zijn map, en **Map toevoegen** maakt een map en zet de macro erin. Als je de **App** van een macro wijzigt, gaat de macro uit zijn map.

Het scherm van een map heeft:

- **Macro toevoegen**: maakt een macro in de map.
- **Exporteren naar bestand**: slaat de macro's in de map op. Zie [](#api-item-files).
- **Gebaren en sneltoets**: de gebaren, de sneltoets en de menu's die het menu van de map openen. Zie [](#macros-folder-command).
- **Menu tonen als**: toont het menu van de map als een **Lijst** of een **Raster**. Als het op **Raster** staat, volgt **Kolommen** en stelt dat het aantal kolommen in. Zie [](#commands-menu-grid).
- **Hernoemen**: wijzigt de naam van de map. Als je de map de naam van een andere map in de lijst geeft, gaan de macro's ervan naar die map; de gebaren, toetsen en menu's van de hernoemde map worden verwijderd.
- **Map verwijderen**: verwijdert de map, nadat je bevestigt. De macro's erin worden niet verwijderd; ze gaan uit de map. De gebaren, toetsen en menu's die de map openen, worden verwijderd.
- De macro's in de map.

Mappen worden opgeslagen in itembestanden, backups van instellingen en Instellingen synchroniseren. Een macro die zonder map uit een bestand wordt geïmporteerd, blijft in de map van de macro die hij vervangt. Uploads naar de SandFly-directory bevatten geen mappen.

#### Een macro uit een map uitvoeren {#macros-folder-command}

Elke map is een opdracht in de categorie **Macro's**: **Macromap** en de naam van de map, en voor de mappen van een app, met de naam van de app erachter. De opdracht opent een menu met de macro's in de map, in hun volgorde op het scherm van de map. Als je een macro kiest, wordt die uitgevoerd. Een map zonder macro's zegt "Geen menu-items."

Een gebaar of sneltoets aan een map toewijzen:

1. Kies in Instellingen voor SandFly **Macro's**, en dan de map. Kies voor een map van een app eerst de app.
2. Kies **Gebaren en sneltoets**.
3. Kies **Gebaar toevoegen**, of kies **Sneltoets**. Zie [](#commands-assign).

Op hetzelfde scherm voegen **Toevoegen aan SandFly-menu** en **Toevoegen aan randmenu** de map toe aan een menu. In het SandFly-menu en in aangepaste menu's is een map een submenu met de macro's erin. Een map staat ook in de categorie **Macro's** van **Commando's**, en van de opdrachtlijsten van menu's, aangepaste leesinstellingen en spraakopdrachten.

Het menu toont de macro's in de map op het moment dat het opent, dus macro's die later aan de map worden toegevoegd, staan erin. Als je de map hernoemt, blijven de gebaren, toetsen en menu's ervan behouden.

### Het macroscherm {#macros-macro-screen}

Het scherm van een macro heeft:

- **Nu uitvoeren**: voert de macro uit. Als SandFly uit staat, toont dit "SandFly staat uit".
- **Stap toevoegen**: voegt een stap toe. Daaronder toont SandFly waar de stap komt: **Aan het einde**, **Aan het begin**, of na een stap. Een nieuwe stap komt na de stap die je het laatst hebt toegevoegd, zodat stappen die je na **Als** of een herhaling toevoegt, in dat blok terechtkomen.
- **Stappen opnemen**: neemt stappen op waar **Stap toevoegen** ze toevoegt. Zie [](#macros-record).
- **Alleen uitvoeren als**: een voorwaarde waaraan moet worden voldaan om de macro uit te voeren. Standaard **Altijd**. Als niet aan de voorwaarde wordt voldaan, doet de macro niets, en **Nu uitvoeren** toont "Macro niet uitgevoerd. Alleen uitvoeren als: niet voldaan". Zie [](#macros-conditions).
- **App**: de app waarin de macro werkt, of **Alle apps**, de standaardwaarde. Een macro met een app werkt alleen terwijl die app op de voorgrond staat; elders zegt **Nu uitvoeren** "Macro niet uitgevoerd. Werkt alleen in" en de naam van de app.
- **Map**: de map waarin de macro staat, of **Geen map**. Zie [](#macros-folders).
- **Uitvoeren als een audioapparaat verbinding maakt** en **Uitvoeren als een audioapparaat de verbinding verbreekt**: voeren de macro uit als een audioapparaat verbinding maakt of de verbinding verbreekt: **Elk apparaat**, **Bluetooth-apparaat**, **Bedrade hoofdtelefoon**, waaronder ook USB-audioapparaten, of één apparaat op naam. De lijst noemt de apparaten die nu verbonden zijn en die eerder verbonden waren. Standaard **Uit**. Zie [](#macros-audio-devices).
- **Tonen in Acties**: toont de macro in het menu **Acties** en de leesinstelling **Acties** van elk item in zijn app, of in elke app bij **Alle apps**, na de acties van de app. Door hem daar te kiezen, voer je de macro uit. Standaard uit.
- **Alleen tonen in Acties als**: getoond terwijl **Tonen in Acties** aan staat. Een voorwaarde waaraan het gefocuste item moet voldoen om de macro in zijn menu Acties te tonen. Met een voorwaarde geldt de macro als een actie van het item voor **Leesinstelling automatisch wijzigen**, zodat de leesinstelling **Acties** erop is geselecteerd; zonder voorwaarde niet.
- **Zonder melding stoppen bij Niet gevonden of Time-out**: de macro stopt zonder spraak als het item van een stap niet wordt gevonden of de tijd van een **Wachten tot** verstrijkt. Standaard uit.
- **Stappen**: de stappen in volgorde. Stappen binnen een **Als** of een herhaling zijn ingesprongen.
- **Gebaren en sneltoets**: de gebaren, pijltoetsen, braillecellen en sneltoets die de macro uitvoeren.
- **Toevoegen aan startscherm**: voegt een startscherm-snelkoppeling toe die de macro uitvoert op het scherm van waaruit je hem toevoegt. Het hernoemen van de macro hernoemt de snelkoppeling; het verwijderen van de macro schakelt haar uit. Niet elke launcher ondersteunt snelkoppelingen.
- **Hernoemen**, **Exporteren naar bestand**, **Uploaden naar de SandFly-directory** en **Macro verwijderen**. Een upload bevat ook de macro's die de macro uitvoert. Zie [](#profiles-item-directory).

Kies een stap voor deze acties, die ook toegankelijkheidsacties op de stap zijn: **Bewerken**, **Stap toevoegen na**, **Omhoog verplaatsen**, **Omlaag verplaatsen**, **Naar boven verplaatsen**, **Naar onder verplaatsen**, **Verplaatsen vóór…** en **Verwijderen**. **Verplaatsen vóór…** toont de andere stappen en zet de stap direct vóór de stap die je kiest. Het verwijderen van een **Als** of een herhaling verwijdert ook de bijbehorende stappen **Anders als**, **Anders** en de eindstap, en behoudt de stappen daarbinnen. Een macro heeft maximaal 200 stappen.

Als de blokken van een macro niet overeenkomen, zoals een **Als** zonder **Einde als**, toont het scherm de stap en het probleem onder **Stappen**, en wordt de macro niet uitgevoerd.

### Stappen {#macros-steps}

**Stap toevoegen** biedt deze stappen:

- **Commando uitvoeren**: voert elk commando uit behalve een macro. Kies een categorie, dan het commando.
- **Item aantikken**: activeert het eerste item op het scherm waarvan de tekst of beschrijving een tekst bevat, ongeacht hoofd- of kleine letters. Een item waarvan de hele tekst de tekst is, komt als eerste. SandFly wacht op het item, standaard 3 seconden, ingesteld met **Seconden wachten op het item**.
- **Tikken op positie**: tikt op het scherm op een X en een Y in pixels vanaf linksboven. Vereist Android 11 of hoger.
- **Item aanraken en vasthouden**: raakt het midden van een item aan voor **Seconden vasthouden**, standaard 1 seconde, en tilt dan op dezelfde plek op of schuift omhoog, omlaag, naar links of naar rechts over een afstand in dp voordat hij optilt. Voor knoppen die reageren terwijl ze worden vastgehouden, zoals de knop voor spraakberichten van een chatapp. Vereist Android 11 of hoger.
- **Item focussen**: zoekt een item zoals **Item aantikken** doet en verplaatst de toegankelijkheidsfocus ernaartoe, waardoor het wordt gelezen.
- **Item uitspreken**: zoekt een item zoals **Item aantikken** doet en leest zijn naam voor zonder de focus te verplaatsen.
- **Een item lang indrukken of scrollen**: drukt lang op een item, scrollt het vooruit of scrollt het terug, een aantal keer. Voor een item dat dit niet kan, gebruikt SandFly het dichtstbijzijnde item dat het wel kan, zoals een schuifregelaar. Een scroll zonder itemtekst scrollt de grootste lijst op het scherm.
- **Tekst uitspreken**: leest een tekst voor.
- **Tekst typen**: typt een tekst in het gefocuste bewerkingsveld, bij de cursor. Met **Tekst in veld vervangen** vervangt de tekst de tekst van het veld.
- **App openen**: opent een app.
- **Meer stappen**: stappen die buiten het scherm werken. Zie [](#macros-more-steps).
- **Wachten**: wacht een aantal seconden, tot 600.
- **Wachten tot**: wacht tot aan een voorwaarde is voldaan. **Seconden wachten** is standaard 10; de macro stopt als de tijd verstreken is.
- **Als**, **Anders als**, **Anders** en **Einde als**: voeren de stappen uit van de eerste branch waaraan is voldaan. Zie [](#macros-if).
- **Herhalen**, **Herhalen zolang**, **Einde herhalen** en **Lus verlaten**: voeren stappen meer dan één keer uit. Zie [](#macros-repeat).
- **Macro stoppen**: stopt de macro.

Als een stap mislukt, zegt SandFly "Macro gestopt. Mislukt:" gevolgd door de stap, en de macro stopt. Als het item van een stap niet wordt gevonden, zegt SandFly "Macro gestopt. Niet gevonden:" en de tekst van het item. Een **Wachten tot** waarvan de tijd verstrijkt, zegt "Macro gestopt. Time-out:" en de stap. Met **Zonder melding stoppen bij Niet gevonden of Time-out** aan stopt de macro in deze twee gevallen zonder spraak.

#### Zoek items {#macros-find-items}

De stappen en tests die een item zoeken, hebben deze velden:

- **Itemtekst**: de tekst om naar te zoeken.
- **Reguliere expressie**: leest **Itemtekst** als een reguliere expressie, overal in de tekst gezocht en ongeacht hoofd- of kleine letters. Herhaalde groepen mogen geen herhaling of `|` bevatten, zoals `(a+)+`.
- **Zoeken in**: waar te zoeken. **Willekeurige tekst**, de standaardwaarde, of alleen **Tekst**, **Beschrijving**, **Hint**, **Status**, **Tooltip** of **Resource-ID**. Een resource-ID komt overeen met of zonder zijn pakket, dus `send` komt overeen met `com.example:id/send`.
- **Itemtype**, behalve in **Focus is binnen een item**: **Elk type**, de standaardwaarde, of alleen items die **Aanklikbaar**, **Lang aanklikbaar**, **Bewerkbaar**, **Scrollbaar**, **Aanpasbaar**, **Aanvinkbaar**, **Aangevinkt**, **Geselecteerd**, **Kop** of **Aangezet** zijn. Met **Aanklikbaar** tikt **Item aantikken** op een knop en niet op een kop met dezelfde tekst. Tests vragen om het itemtype na de tekst.

Om te zien wat een item in elk veld heeft en welke itemtypen het is, gebruik **Gefocust item inspecteren**. Zie [](#macros-inspect).

#### Meer stappen {#macros-more-steps}

- **Geluid afspelen**: speelt een van de geluiden van SandFly af.
- **Trillen** en **Toon afspelen**.
- **Tekst kopiëren**: kopieert een tekst naar het klembord.
- **Link openen**: opent een adres.
- **Instellingenpagina openen**: opent een pagina van de Android-instellingen, zoals Wi-Fi, Bluetooth of Batterij.
- **Tekst delen**: opent het deelscherm met een tekst.
- **Volume instellen**: stelt het volume van een stream in procenten in, zoals media, bel of toegankelijkheid.
- **Belmodus instellen**: normaal, trillen of stil.
- **Apparaatinstelling**: wijzigt een bediening van het snelle-instellingenpaneel van SandFly, zoals Wi-Fi, de zaklamp, Niet storen of helderheid: **Aanzetten**, **Uitzetten** of **Aan- of uitzetten** voor een schakelaar; een getal, een percentage zoals 50%, of +1 of -1 voor een schuifregelaar; een optie, of next, voor een keuze. Zie [](#display).
- **Mediatoets**: **Afspelen of onderbreken**, **Afspelen**, **Onderbreken**, **Volgende**, **Vorige**, **Stoppen**, **Terugspoelen** of **Vooruitspoelen**.
- **Een timer instellen**: een aantal seconden, tot 86.400, met een optioneel label.
- **Wekker instellen**: een tijd zoals 08:30, met een optioneel label.
- **Bellen**: belt een telefoonnummer.
- **Bericht sturen**: schrijft een bericht naar een telefoonnummer.
- **Camera openen**: voor een foto of een video.
- **Toetsen indrukken**: drukt toetsen in, zoals `tab enter`. Vereist Shizuku. Zie [](#updates-shizuku).
- **Bericht tonen**: toont een dialoogvenster met een tekst, en wacht tot je het sluit.
- **Waarde instellen**: bewaart een tekst als een waarde met een naam.
- **Link ophalen**: bewaart de tekst op een https-adres als een waarde.
- **Tekst vertalen**: vertaalt een tekst naar de taal van het apparaat en bewaart die als een waarde. Zie [](#translation).
- **AI vragen**: stuurt een tekst, zoals `Vat dit samen: {clipboard}`, naar de AI-dienst die in gebruik is en bewaart het antwoord als een waarde. Alleen tekst, geen schermafbeelding. Met SandFly Pro telt het verzoek mee voor het maandelijkse tegoed. Als er geen AI-dienst is of het verzoek mislukt, stopt de macro. Zie [](#descriptions-ai-services).

Namen van waarden gebruiken letters, cijfers, punten, streepjes en underscores. Waarden worden tussen uitvoeringen bewaard, voor al je macro's samen.

De teksten van **Tekst uitspreken**, **Tekst typen** en de stappen hierboven kunnen waarden bevatten als `{naam}`, en deze waarden heeft elke uitvoering: `{item}`, de tekst van het gefocuste item; `{clipboard}`; `{time}`; `{date}`; `{battery}`, het batterijniveau; `{audio}`, de namen van de verbonden audioapparaten, zoals een Bluetooth-hoofdtelefoon, gescheiden door komma's; en `{device.wifi}` en dergelijke, de status van een apparaatinstelling.

Om een waarde aan een tekst toe te voegen, kies je **Waarde invoegen** onder het tekstveld, en dan de waarde. De waarden die je stappen bewaren, staan bovenaan. SandFly typt de naam van de waarde bij de cursor, tussen accolades. Een tekst kan maximaal 10.000 tekens bevatten, en een waarde ook.

### Voorwaarden {#macros-conditions}

Een voorwaarde is een lijst met tests. **Als**, **Anders als**, **Herhalen zolang**, **Wachten tot**, **Alleen uitvoeren als** en **Alleen tonen in Acties als** hebben er elk een. Kies de stap, of de instelling, om de voorwaarde te openen.

Het voorwaardescherm heeft **Voorwaarde toevoegen** en **Voorwaarden**, en voor **Wachten tot**, **Seconden wachten**. Een voorwaarde zonder tests is altijd voldaan.

De tests zijn:

- **Item op scherm**: een item op het scherm met een tekst, en van een itemtype als je er een kiest. Zie [](#macros-find-items).
- **Item met focus**: het item met toegankelijkheidsfocus, of de items daarbinnen, hebben een tekst, een itemtype, of beide. De tekst is optioneel.
- **Focus is binnen een item**: het gefocuste item staat binnen een item met een tekst, of is er zelf een, zoals een videospeler gevonden via zijn resource-ID.
- **App op de voorgrond**: een app staat op de voorgrond.
- **Toetsenbord getoond**: het schermtoetsenbord wordt getoond.
- **Scherm vergrendeld**: het vergrendelscherm wordt getoond.
- **Waarde**: een waarde bevat een tekst, of, met **Bevat** leeg, is ingesteld. De naam kan ook een van de waarden zijn die elke uitvoering heeft, zonder accolades, zoals `battery`, `audio` of `device.bluetooth`; een apparaatinstelling die een schakelaar is, is `on` of `off`, dus `device.bluetooth` geeft aan of Bluetooth aanstaat, niet of er een apparaat verbonden is. `audio` is ingesteld zolang er een audioapparaat verbonden is. Met **Reguliere expressie** is de tekst een reguliere expressie, die overal in de waarde wordt gezocht, ongeacht hoofd- of kleine letters. Zie [](#speech-regular-expressions).

Als een voorwaarde tests heeft, vraagt **Voorwaarde toevoegen** eerst om **Verbinden met en** of **Verbinden met of**. Kies een test voor deze acties:

- **Bewerken**.
- **Wijzigen in**: keert de test om, zoals **Toetsenbord verborgen**, **Scherm ontgrendeld**, **Geen item op scherm** of **App niet op de voorgrond**.
- **Verbinden met en** of **Verbinden met of**, voor tests na de eerste.
- **Omhoog verplaatsen**, **Omlaag verplaatsen**, **Naar boven verplaatsen**, **Naar onder verplaatsen**, **Verplaatsen vóór…** en **Verwijderen**.

"En" gaat voor "of": aan de voorwaarde is voldaan als aan alle tests van een van de groepen die "of" scheidt, is voldaan. Een voorwaarde heeft maximaal 20 tests.

#### Als {#macros-if}

**Stap toevoegen** > **Als** vraagt om een test en voegt **Als** toe met zijn **Einde als**. De stappen die je daarna toevoegt, komen daartussen. **Anders als** voegt een andere branch toe met een voorwaarde, en **Anders** een branch voor als aan geen voorwaarde ervoor is voldaan. **Anders als** of **Anders** die direct na **Einde als** worden toegevoegd, komen daarvoor.

#### Herhalen {#macros-repeat}

- **Herhalen**: voert de stappen tot **Einde herhalen** een aantal keer uit, van 1 tot 1000.
- **Herhalen zolang**: voert de stappen tot **Einde herhalen** uit zolang aan een voorwaarde is voldaan, tot 1000 keer in één uitvoering van de macro. Na 1000 keer zegt SandFly "Macro gestopt. 1000 keer herhaald:" en de stap, en de macro stopt. Als een stap met een item mislukt binnen **Herhalen zolang** en niet meer aan de voorwaarde is voldaan, eindigt de herhaling en gaat de macro verder na **Einde herhalen**.
- **Lus verlaten**: gaat verder na de **Einde herhalen** van de herhaling waarin hij staat.

**Stap toevoegen** voegt een herhaling toe met zijn **Einde herhalen**, en de stappen die je daarna toevoegt, komen daarbinnen.

Om een lijst te scrollen tot een item verschijnt en het dan te openen:

1. Voeg **Herhalen zolang** toe met de test **Item op scherm**, de tekst van het item, en **Wijzigen in** zodat die **Geen item op scherm** wordt.
2. Voeg **Een item lang indrukken of scrollen** toe, **Vooruit scrollen**, zonder itemtekst.
3. Voeg na **Einde herhalen** **Item aantikken** toe met de tekst van het item.

### Neem een macro op {#macros-record}

SandFly kan de stappen van een macro opnemen terwijl je ze in apps uitvoert.

Om een nieuwe macro op te nemen:

1. Ga naar het scherm waar de macro begint.
2. Gebruik de opdracht **Een macro opnemen**, in de categorie **Macro's**. Wijs hem eerst toe aan een gebaar, of voeg hem toe aan het SandFly-menu. Zie [](#commands-assign) en [](#commands-edit-menu).
3. SandFly maakt een macro met de naam "Opgenomen" en de datum en tijd, en toont de melding **Macrostappen opnemen**.
4. Voer de stappen uit.
5. Om te stoppen, gebruik **Een macro opnemen** opnieuw, gebruik **Macro stoppen**, of open de melding. SandFly opent de macro en toont de opgenomen stappen.
6. Kies **Opslaan** om de stappen toe te voegen, **Opnieuw opnemen** om opnieuw te beginnen, of **Annuleren**. **Annuleren** verwijdert de macro.

Om stappen op te nemen in een bestaande macro, kies **Stappen opnemen** op het scherm ervan. SandFly gaat terug naar de app die open was voor de instellingen, of opent de app van de macro, en neemt op. De stappen komen waar **Stap toevoegen** een stap toevoegt.

SandFly neemt op: aanraken en lang aanraken van items, via aanraking of met SandFly, scrolls, getypte tekst, apps geopend vanuit de launcher, en de commando's **Terug**, **Home**, **Overzicht**, **Meldingen**, **Snelle instellingen**, **Alle apps**, **Alles selecteren**, **Kopiëren**, **Knippen** en **Plakken**. Een commando voor meldingen, snelle instellingen, overzicht of alle apps dat aan het einde wordt gebruikt om de opname te stoppen, wordt weggelaten. Tekst getypt in wachtwoordvelden en de schermen van SandFly worden niet opgenomen.

De opgenomen stappen bewaren ook wat de acties impliceren:

- Scrolls in een lijst gevolgd door een druk op een item daarin worden een **Herhalen zolang** die scrollt tot het item op het scherm staat, en dan de druk.
- Een actie, of een reeks acties, die achter elkaar meerdere keren wordt uitgevoerd, wordt een **Herhalen**, of een **Herhalen zolang** als het eerst gedrukte item op het scherm staat terwijl het na de laatste keer weg was.
- Een druk die een schakelaar of selectievakje aan- of uitzet, werkt alleen als die uit of aan staat.
- Een druk in de launcher die een app opende, wordt **App openen**.
- Als de eerste actie in de app staat die bij het begin op de voorgrond stond, opent de macro die app eerst als die niet op de voorgrond staat.

Opgenomen stappen zoeken items op hun hele tekst, als een reguliere expressie. Bewerk de stappen achteraf om ze items te laten zoeken op een deel van de tekst.

### Voer een macro uit {#macros-run}

- Een gebaar, sneltoets, pijltoets of braillecel die eraan is toegewezen. Zie [](#commands-assign).
- Een menu-item: voeg de macro toe aan het SandFly-menu, een aangepast menu of een aangepaste leesinstelling vanuit de categorie **Macro's**. Zie [](#commands).
- Het menu **Acties** of de leesinstelling **Acties**, met **Tonen in Acties** aan.
- Een startscherm-snelkoppeling, met **Toevoegen aan startscherm**.
- Een spraakopdracht: zeg de naam van de macro, of "voer de macro" naam "uit". Een aangepaste spraakopdracht kan hem ook uitvoeren. Zie [](#voice-commands).
- Een audioapparaat dat verbinding maakt of de verbinding verbreekt, met **Uitvoeren als een audioapparaat verbinding maakt** of **Uitvoeren als een audioapparaat de verbinding verbreekt**. Zie [](#macros-audio-devices).
- **Nu uitvoeren** op het macroscherm.

In de categorie **Macro's** van opdrachtlijsten, zoals wanneer je een gebaar, sneltoets of toetsen van een brailleleesregel toevoegt, staan de macro's per map en app, in deze volgorde:

- Elke map van de macro's voor alle apps, met de naam **Macromap** en de naam van de map.
- **Alle apps**: de macro's voor alle apps die niet in een map staan.
- Voor elke app: elke map ervan, met de naam **Macromap**, de naam van de map en de naam van de app, en dan de app, met de macro's ervan die niet in een map staan.
- **Macro's**: de mapopdrachten, **Macro stoppen** en **Een macro opnemen**.

Het starten van een macro stopt de macro die loopt. De opdracht **Macro stoppen** stopt de lopende macro. Het verwijderen van een macro verwijdert hem uit de gebaren, toetsen en menu's die hem uitvoeren.

### Een macro uitvoeren als een audioapparaat verbinding maakt {#macros-audio-devices}

Om een macro uit te voeren als een hoofdtelefoon verbinding maakt, zoals een macro met een stap **Tekst uitspreken** die `{battery}` zegt en een stap die de opdracht **Meldingen lezen** uitvoert:

1. Open de macro.
2. Kies **Uitvoeren als een audioapparaat verbinding maakt**.
3. Kies **Elk apparaat**, **Bluetooth-apparaat**, **Bedrade hoofdtelefoon** of de naam van het apparaat.

De macro wordt ongeveer 1,5 seconde nadat het apparaat verbinding maakt uitgevoerd, met het scherm aan of uit, en ook terwijl de telefoon is vergrendeld. Een apparaat dat binnen die tijd de verbinding verbreekt en opnieuw verbinding maakt, voert hem niet uit. Hij wordt niet uitgevoerd voor apparaten die verbonden zijn als SandFly start, terwijl SandFly is gepauzeerd, of terwijl een andere macro loopt. **Alleen uitvoeren als** en **App** gelden nog steeds. Als één apparaat meerdere macro's uitvoert, worden die na elkaar uitgevoerd.

Een uitvoering die zo is gestart, heeft deze waarden: `{audio.device}`, de naam van het apparaat; `{audio.type}`, `bluetooth` of `wired`; en `{audio.connected}`, `on` als het verbinding maakte en `off` als het de verbinding verbrak.

### Inspecteer items voor macro's {#macros-inspect}

**Gefocust item inspecteren**, een opdracht in de categorie **Ontwikkelaarsinstellingen**, opent **Itemdetails** voor het gefocuste item. Het venster heeft deze kopjes:

- **Teksten**: de tekst, beschrijving, hint en status van het item, benoemd zoals **Zoeken in** ze benoemt.
- **Itemtypen**: de itemtypen die het item is, zoals **Aanklikbaar** of **Kop**.
- **Items erin**: de teksten van de items daarbinnen.
- **Scriptdetails**: de resource-ID, rol, klasse en andere details die scripts gebruiken.
- **Eigenschappen**: de statussen, zoals aangevinkt, focusbaar of wachtwoord; de acties, met de labels die de app eraan geeft; de rij en kolom in een lijst of tabel; de grenzen op het scherm; het type en de titel van het venster; het aantal items direct erin; en de diepte, het aantal items waarbinnen het item staat.
- **App**: de app, activiteit en het venster.

Activeer een regel om de waarde ervan te kopiëren. **Alles kopiëren** kopieert alle details als tekst. In builds met scripts opent **Regel voor dit item toevoegen** de scriptbouwer met het item. Zie [](#scripts).

**Itemdetails kopiëren** kopieert dezelfde details zonder het venster te openen, en zegt "Itemdetails gekopieerd". **Schermboom kopiëren** kopieert alle items op het scherm als tekst, één regel per item met zijn klasse, ID, rol, statussen en teksten, voor het schrijven van scripts.

**Gefocust item inspecteren**, **Itemdetails kopiëren** en **Schermboom kopiëren** kunnen worden toegevoegd aan het SandFly-menu; ze staan standaard uit. Om een item te inspecteren, verplaats de focus ernaartoe, open dan het SandFly-menu en kies **Gefocust item inspecteren**: het venster toont het item dat voor het menu focus had.
