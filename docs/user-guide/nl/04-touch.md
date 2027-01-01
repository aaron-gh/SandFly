## Aanraking {#touch}

**Aanraking** in de instellingen voor SandFly stelt in hoe het aanraken van het scherm items focust en activeert, wanneer aanraking is vergrendeld, en welke apps aanraking direct krijgen. Gebaren worden beschreven in [](#gestures), en het scherm lezen door aanraking in [](#reading).

### Items focussen en activeren {#touch-activation}

Standaard focust het aanraken van een item dit en leest SandFly het voor, en activeert een dubbeltik ergens op het scherm het gefocuste item. De instellingen in deze sectie veranderen dit.

#### Focusvertraging {#touch-focus-delay}

**Aanraking** > **Focusvertraging** stelt in hoe lang de vinger op een item rust voordat SandFly het focust en voorleest, van **Geen vertraging** (0,01 seconde) tot 2 seconden. De standaardwaarde is 0,1 seconde. Een kortere vertraging laat SandFly eerder spreken na het aanraken van het scherm. Een veeg die binnen de vertraging begint te bewegen, blijft een veeg; bij 0,05 seconde of minder telt een beweging van 0,4 mm binnen de vertraging al. Deze korte vertragingen zijn nooit korter dan de tijd die het aanraakscherm nodig heeft om te melden dat de vinger van een veeg beweegt; SandFly leert die uit de vegen die het herkent, en op sommige telefoons is dat ongeveer 0,05 seconde. Bij een vertraging korter dan 0,1 seconde gaan **Tik 1 keer om te activeren** en **Dubbeltikken na een veegbeweging** aan, na een waarschuwing, omdat een tik het item onder de vinger meteen focust. Kies je weer 0,1 seconde of langer, dan gaat uit wat hierdoor aanging, tenzij je het in de tussentijd zelf hebt gewijzigd. Met **Tik 1 keer om te activeren** weer uit focust een tik alleen het item onder de vinger en zijn twee snelle tikken twee tikken, dus worden items geactiveerd met een ander gebaar, zoals een hoektik; op het toetsenbord geldt de typemethode. Heeft Android 13 of hoger nodig.

**Focusvertraging** is ook een leesinstelling, standaard uit; zie [](#commands).

#### Tik 1 keer om te activeren {#touch-single-tap}

Met **Aanraking** > **Tik 1 keer om te activeren** aan, activeert een enkele tik op het gefocuste item dat item. Dit staat standaard uit. Dit heeft verkennen via aanraking nodig, en staat niet op tv's.

Met een **Focusvertraging** van 0,1 seconde of langer wacht de tik eerst **Tijd tussen tikken met één vinger** op een tweede tik. Een tik op een ander item focust dat item, en een dubbeltik ergens op het scherm voert het dubbeltikcommando uit, zoals met **Tik 1 keer om te activeren** uit.

Met een kortere **Focusvertraging** voert een enkele tik op of vlak bij het gefocuste item het dubbeltikcommando uit zodra de vinger loslaat. Een vinger die daar zo lang als de lang-indruktijd van Android stil blijft, voert het commando van dubbeltikken en vasthouden uit. Een tweede tik binnen **Tijd tussen tikken met één vinger** doet niets, zodat een dubbeltik uit gewoonte het commando één keer uitvoert. Een tik ergens anders wordt voorgelezen zodra de vinger loslaat, zonder op een tweede tik te wachten, tenzij **Dubbeltikken na een veegbeweging** aan staat. Deze instellingen gelden alleen met een **Focusvertraging** korter dan 0,1 seconde:

- **Afstand voor enkele tik**: hoe ver van het gefocuste item een tik nog telt: **Op het item**, 0,5 cm, 1 cm, 1,5 cm of 2 cm. De standaardwaarde is 0,5 cm. Rond een item dat meer dan de helft van het scherm beslaat, tellen alleen tikken op het item. Een tik op een ander item binnen de afstand, of op een bedieningselement in het gefocuste item, focust dat item. Alleen een item dat je zelf hebt gefocust telt, niet een item dat SandFly of de app focuste, zoals het eerste item van een nieuw scherm, en alleen zolang het nog hetzelfde item toont.
- **Enkele tik alleen binnen de tijd tussen tikken**: een tik telt alleen binnen **Tijd tussen tikken met één vinger** na de aanraking ervoor; een latere tik focust het item onder de vinger. Dit staat standaard uit.
- **Dubbeltikken na een veegbeweging**: nadat een swipe of een opdracht een item focust, of een swipe met één vinger binnen het gefocuste item beweegt, zoals per woord of regel, voert een dubbeltik ergens op het scherm de dubbeltikopdracht erop uit. Een tik op het item of erbuiten wacht dan op een mogelijke tweede tik voordat die wordt verkend, zodat een enkele tik het item niet activeert; een vinger die stil op het item wordt gehouden, voert nog steeds het commando van dubbeltikken en vasthouden uit. Een vinger die ergens anders wordt gehouden, wordt pas verkend als die langer dan een tik op het scherm is, ook met een kortere **Focusvertraging**. Dit eindigt wanneer je een item aanraakt. Dit staat standaard uit, en gaat aan bij een **Focusvertraging** korter dan 0,1 seconde.
- **Niet meer wachten op een dubbeltik na**: beëindigt **Dubbeltikken na een veegbeweging** 1, 2, 3 of 5 seconden na de swipe of opdracht, ook als je geen item hebt aangeraakt. De standaardwaarde is **Uit**.

#### Optillen om te activeren {#touch-lift-to-activate}

Met optillen om te activeren activeert het optillen van de vinger na het aanraken van een item dit, zoals het optillen van de vinger een toets van het schermtoetsenbord typt. **Aanraking** > **Optillen om te activeren** heeft drie keuzes:

- **Uitgeschakeld**: de standaard.
- **Alleen op de navigatiebalk**: alleen de knoppen Terug, Home en Overzicht.
- **Hele scherm**: elk item.

**Optillen om te activeren** is ook een leesinstelling, standaard uit, zodat je deze kunt veranderen met een swipe omhoog of omlaag; zie [](#commands).

#### Een activatie door optillen annuleren {#touch-lift-cancel}

Terwijl **Optillen om te activeren** aan staat, zijn er twee manieren om de vinger op te tillen zonder te activeren:

- Beweeg de vinger van de onderkant van het scherm af. Optillen in de onderste 3,5 mm van het scherm activeert niets, ook voor toetsen van het toetsenbord die typen wanneer je optilt. SandFly speelt een geluid en een trilling wanneer de vinger de onderrand bereikt.
- Houd de vinger op het item. **Aanraking** > **Vasthouden om te annuleren** stelt in hoe lang: **1 seconde**, **2 seconden**, **3 seconden** of **5 seconden**. Na die tijd op één item activeert het optillen van de vinger niets, en speelt SandFly hetzelfde geluid en dezelfde trilling. De standaardwaarde is **Uit**. Toetsen van het toetsenbord die typen wanneer je optilt, behouden hun eigen tikken en vasthouden.

#### Tikken om te activeren {#touch-tap-to-activate}

Met **Aanraking** > **Tikken om te activeren** aan, activeert een snelle tik die optilt voordat het item onder de vinger wordt gefocust, dat item. Terwijl de focus de laatste 3 seconden is bewogen, wacht een tik eerst op een tweede tik, zodat een dubbeltik het gefocuste item nog steeds activeert. Dit staat standaard uit.

#### Navigatiebalkknoppen {#touch-navigation-bar}

Met **Aanraking** > **Tikken om navigatiebalkknoppen te activeren** aan, gaan aanrakingen op de navigatiebalk rechtstreeks naar Android: een enkele tik drukt op een knop, en Home vasthouden houdt deze vast. Dit staat standaard uit en heeft Android 11 of hoger nodig. Terwijl dit aan staat, is **Optillen om te activeren** niet van toepassing op de navigatiebalk.

SandFly leest de knoppen niet voor terwijl je ze aanraakt, maar spreekt de knop uit waarop een tik heeft gedrukt, zoals "Terug" of "Home". Om dit uit te zetten, zet **Aanraking** > **Spreek navigatiebalkknoppen uit** uit, wat standaard aan staat.

#### Activeren met een tik {#touch-activate-with-tap}

Sommige bedieningselementen negeren de activatie die SandFly stuurt en reageren alleen op een vinger op het scherm. De opdracht **Activeren met een tik**, standaard niet toegewezen, tikt in plaats daarvan op het midden van het gefocuste item. Wijs dit toe aan een gebaar of sneltoets; zie [](#gestures). Een script kan hetzelfde doen voor gekozen items telkens wanneer ze worden geactiveerd; zie [](#scripts). Beide hebben Android 11 of hoger nodig; anders wordt het item als gewoonlijk geactiveerd.

Voor apps waarin het activeren van een item niets doet, zet je de app aan onder **Aanraking** > **Dubbeltikken tikt op het scherm**, of voer je in de app de opdracht **Dubbeltikken tikt op het scherm in deze app** uit, standaard niet toegewezen. Het activeren van een item in die app tikt het dan aan. Een item waaraan de app een eigen benoemde activeeractie geeft, zoals Afspelen bij een spraakbericht in Telegram, wordt in plaats daarvan met die actie geactiveerd, en alleen aangetikt als de app die actie niet uitvoert. De opdracht zegt "Dubbeltikken tikt op het scherm aan" of "Dubbeltikken tikt op het scherm uit", of "Geen app op de voorgrond" als er geen app op de voorgrond is. Dit heeft ook Android 11 of hoger nodig, en is niet beschikbaar op horloges of tv's.

#### Swipen op het gefocuste item {#touch-swipe-on-item}

Deze opdrachten, in de categorie **Swipes op item** en standaard niet toegewezen, sturen een swipe met één vinger naar de app, vanaf het midden van het gefocuste item:

- **Omhoog swipen op item**, **Omlaag swipen op item**, **Naar links swipen op item** en **Naar rechts swipen op item** swipen in die richting, zoals om een bericht opzij te swipen en erop te reageren.
- **Vasthouden, dan omhoog swipen op item**, **Vasthouden, dan omlaag swipen op item**, **Vasthouden, dan naar links swipen op item** en **Vasthouden, dan naar rechts swipen op item** raken het item aan, houden de aanraking vast gedurende de lang-indruktijd van Android, en swipen dan zonder op te tillen. Focus bijvoorbeeld de knop voor spraakberichten in WhatsApp en voer **Vasthouden, dan omhoog swipen op item** uit om op te nemen met de opname vergrendeld.

**Omhoog swipen op scherm**, **Omlaag swipen op scherm**, **Naar links swipen op scherm** en **Naar rechts swipen op scherm**, in dezelfde categorie, sturen dezelfde swipe vanaf het midden van het deel van het scherm van de app, wat er ook focus heeft. In apps die één video tegelijk tonen, zoals TikTok, YouTube Shorts en Instagram Reels, gaan **Omhoog swipen op scherm** en **Omlaag swipen op scherm** naar de volgende of vorige video. Om er in zo'n app swipes met één vinger voor te gebruiken, wijs je ze toe onder **Gebaren** > **Gebaren in apps**; zie [](#gestures-in-apps).

De swipe gaat over de halve breedte of hoogte van het scherm, een derde na vasthouden, snel genoeg voor apps om er een snelle veegbeweging in te zien, en stopt 5 mm van de randen van het scherm. In die video-apps wisselen **Omhoog swipen op item** en **Omlaag swipen op item** alleen van video met de focus op een item van de video, zoals de beschrijving ervan, niet op een tabblad van de tabbladbalken van de app. Bij de opdrachten op een item zegt SandFly "Geen enkel item heeft focus" als geen item focus heeft, en "Niet beschikbaar" als het item aan de rand van het scherm staat in de richting van de swipe. Al deze opdrachten hebben Android 11 of hoger nodig.

#### Spraak terwijl je het scherm aanraakt {#touch-speech}

Standaard stopt het aanraken van het scherm de spraak. Om de spraak te laten doorgaan tot aanraking een item focust, zet **Spraak** > **Spraak stoppen** > **Spraak stoppen bij aanraken van het scherm** uit. Met de instelling uit stopt een gebaar dat een opdracht uitvoert de spraak nog steeds, behalve opdrachten die spraak of audio aanpassen, zoals volume, spreeksnelheid, toonhoogte, pauzeren of hervatten, en het selecteren of aanpassen van een leesinstelling die spraak of audio verandert. Een dubbeltik stopt de spraak zodra de tweede tik het scherm raakt, voordat de dubbeltik eindigt; dubbeltikken en vasthouden stopt de spraak dan ook. Als 3 keer tikken een opdracht uitvoert die spraak of audio aanpast, stopt een dubbeltik de spraak pas wanneer die eindigt. Met **Aanraking** > **Tik 1 keer om te activeren** aan en een **Focusvertraging** korter dan 0,1 seconde stopt alleen een dubbeltik na een swipe de spraak op deze manier. De spraak stoppen bij de tweede tik heeft Android 13 of hoger nodig en **Ontwikkelaarsinstellingen** > **Gebaren verwerken in SandFly**. Zie [](#speech).

### Aanraking vergrendelen {#touch-lock}

Terwijl aanraking is vergrendeld, doen aanrakingen en gebaren op het scherm niets, en bereikt niets de app. Toetsen, opdrachten voor volumetoetsen, vingerafdrukgebaren, tikken op de achterkant en schudden werken nog wel. Opdrachten die het scherm aanraken, zoals **Activeren met een tik**, **Aanraking op het gefocuste item vasthouden**, de opdrachten voor swipen op een item en op het scherm en aanrakingen in macro's, bereiken de app nog wel. Aanraking vergrendelen heeft Android 13 of hoger nodig en **Ontwikkelaarsinstellingen** > **Gebaren verwerken in SandFly**.

Om aanraking te vergrendelen of te ontgrendelen, gebruik de opdracht **Aanraking vergrendelen of ontgrendelen**. SandFly zegt "Aanraking vergrendeld" of "Aanraking ontgrendeld". Wijs de opdracht toe aan een volumetoetsdruk, een sneltoets of een tik op de achterkant, zodat je aanraking kunt ontgrendelen zonder het scherm; zie [](#buttons) en [](#gestures-back-tap). Beide volumetoetsen samen indrukken ontgrendelt aanraking altijd. Om aanraking ook met beide volumetoetsen te vergrendelen, wijs je **Aanraking vergrendelen of ontgrendelen** toe aan **Volume omhoog en omlaag samen** in **Volumetoetsen**; zie [](#buttons-commands).

**Aanraking** > **Aanraking automatisch vergrendelen** vergrendelt aanraking zonder de opdracht:

- **Nooit**: de standaard.
- **Als het scherm aangaat**: elke keer dat het scherm aangaat. Ontgrendel met de opdracht of beide volumetoetsen.
- **Op het vergrendelscherm**: tot je de telefoon ontgrendelt.
- **Terwijl de nabijheidssensor is afgedekt**: terwijl het scherm aan staat en iets de nabijheidssensor afdekt, zoals een oor of een zak.
- **Terwijl de nabijheidssensor tijdens een gesprek bedekt is**: terwijl het scherm aan staat en iets de nabijheidssensor afdekt tijdens een gesprek dat is beantwoord, wordt gekozen of in de wacht staat. Een gesprek dat overgaat, vergrendelt aanraking niet. SandFly gebruikt de nabijheidssensor alleen tijdens gesprekken. Hiervoor is de machtiging Telefoon nodig.

SandFly spreekt niets uit wanneer aanraking automatisch vergrendelt.

**Aanraking** > **Aanrakingen terwijl aanraking is vergrendeld** stelt in wat een aanraking op het vergrendelde scherm geeft: **Niets**, de standaard, **Geluid** of **Trilling**.

Scripts kunnen aanraking ook tot 10 seconden vergrendelen; zie [](#scripts).

### Tikken om focus te verplaatsen {#touch-tap-to-move-focus}

Terwijl tikken om focus te verplaatsen aan staat, voert een tik met één vinger ergens op het scherm de opdracht uit van een swipe naar rechts met één vinger, zoals **Volgend item**. Na een swipe naar links voeren tikken de opdracht van een swipe naar links uit, zoals **Vorig item**, tot de volgende swipe naar rechts. Een tik verplaatst de focus zodra de tijd voor een tweede tik voorbij is, zodat een dubbeltik nog steeds de dubbeltikopdracht uitvoert. Een vinger die op het scherm wordt gehouden of eroverheen beweegt, focust nog steeds de items eronder. Tikken op het toetsenbord typen of focussen toetsen als gewoonlijk.

Om tikken om focus te verplaatsen aan of uit te zetten, gebruik je de opdracht **Tikken om focus te verplaatsen aan- of uitzetten**, in de categorie **SandFly**. Deze heeft standaard geen gebaar. SandFly zegt "Tikken om focus te verplaatsen aan" of "Tikken om focus te verplaatsen uit". **Tik 1 keer om te activeren** en **Tikken om te activeren** gelden niet zolang het aan staat. Het staat uit telkens wanneer SandFly start. Het heeft Android 13 of hoger nodig en **Ontwikkelaarsinstellingen** > **Gebaren verwerken in SandFly**.

### Verkennen via aanraking uitzetten {#touch-explore-by-touch-off}

De opdracht **Verkennen via aanraking aan- of uitzetten**, in de categorie **SandFly**, zet verkennen via aanraking uit zonder bevestigingsvenster, en weer aan. Terwijl het uit staat, blijft SandFly spreken, gaan aanrakingen naar de apps zoals zonder schermlezer, en doen aanraakgebaren niets. Toetsen, opdrachten voor volumetoetsen, vingerafdrukgebaren, tikken op de achterkant en schudden werken nog wel, dus wijs de opdracht toe aan een volumetoetsdruk of een sneltoets om verkennen via aanraking weer aan te zetten; zie [](#buttons). Verkennen via aanraking staat weer aan wanneer SandFly uit en weer aan gaat. De instelling **Verkennen via aanraking** in **Ontwikkelaarsinstellingen** verandert niet. De opdracht staat niet op horloges of tv's.

### Directe aanraking {#touch-direct-touch}

Sommige apps, zoals audiogames, hebben aanrakingen nodig zoals ze worden gemaakt, maar verkennen via aanraking neemt de tikken en swipes eerst. Met directe aanraking geeft SandFly aanrakingen rechtstreeks door aan de apps die je kiest, terwijl SandFly aan blijft en blijft spreken. Directe aanraking heeft Android 11 of hoger nodig en staat niet op horloges of tv's.

#### Directe aanraking inschakelen voor een app {#touch-direct-touch-apps}

1. Ga naar **Aanraking** > **Directe aanraking**.
2. Zet onder **Apps** elke app aan die directe aanraking krijgt.

Wanneer een gekozen app naar de voorgrond komt, zegt SandFly "Directe aanraking aan", en wanneer de aanraking terugkeert naar SandFly, "Directe aanraking uit".

Het scherm **Directe aanraking** heeft:

- **Directe aanraking**: zet de functie aan of uit voor alle apps. Standaard aan.
- **Uitspreken wanneer directe aanraking verandert**: standaard aan.
- **Trillen wanneer directe aanraking verandert**: standaard uit.
- **Back-up maken van instellingen** en **Instellingen herstellen**: slaan de instellingen voor directe aanraking op in een bestand en laden ze, zoals op een ander apparaat.
- **Apps**: de apps en schermtoetsenborden, elk met een selectievakje.

**Apps zoeken**, bovenaan het scherm, vermeldt de apps waarvan de naam, of een later woord erin, begint met de tekst die je typt, elk met zijn selectievakje en acties, in plaats van de lijst van het scherm.

De opdracht **Directe aanraking voor deze app aan- of uitzetten** voegt de app op de voorgrond toe aan de lijst of verwijdert deze, en zet **Directe aanraking** aan wanneer deze een app aanzet. Wijs dit toe aan een volumetoetsdruk, zodat een ziende helper een app kan gebruiken die niet werkt met SandFly terwijl SandFly blijft spreken, en jij directe aanraking kunt uitzetten zonder het scherm aan te raken. Met SandFly of het meldingenscherm op de voorgrond zegt SandFly "Geen app voor directe aanraking".

Om directe aanraking uit en weer aan te zetten zonder de app te verlaten, voeg de tegel **Directe aanraking** toe aan de snelle instellingen.

#### Wanneer SandFly aanraking teruggeeft {#touch-direct-touch-return}

Aanraking keert terug naar SandFly wanneer een dialoogvenster opent, een andere app erboven opent, het meldingenscherm of de snelle instellingen de helft of meer van het scherm bedekken, een tekstveld is gefocust, of het scherm uitgaat. Aanraking gaat terug naar de app wanneer deze weg zijn. Het schermtoetsenbord blijft altijd bij SandFly, zodat je het kunt verkennen terwijl de rest van het scherm directe aanraking heeft.

#### Direct typen {#touch-direct-typing}

Voor een app die zijn eigen toetsenbord tekent, zet direct typen aan: open in de lijst **Apps** de acties van de app en kies **Direct typen aanzetten**. Het toetsenbordgebied krijgt dan ook directe aanraking, en de app in de lijst toont "Direct typen aan". **Direct typen uitzetten** zet dit uit.

#### Toetsenborden die spreken {#touch-direct-touch-keyboards}

Een toetsenbord dat zelf spreekt, zoals een app met een brailletoetsenbord, heeft aanrakingen in elke app nodig. Zet dit aan in de lijst **Apps**. Terwijl dit wordt getoond, gaan aanrakingen erop rechtstreeks naar het toetsenbord in elke app, en blijft de rest van het scherm bij SandFly. Een toetsenbord dat de toetsen in een toegankelijkheidsoverlay tekent en een eigen toegankelijkheidsservice heeft die aan staat, behoudt het aanraakgebied dat het instelt, zonder in de lijst te staan.

#### Apps die kiezen waar ze directe aanraking krijgen {#touch-direct-touch-areas}

Een app kan aangeven dat deze directe aanraking nodig heeft. SandFly zet zo'n app de eerste keer aan wanneer deze naar de voorgrond komt; je kunt dit uitzetten in de lijst **Apps**. Een app kan ook directe aanraking alleen op delen van zijn scherm nemen, zoals een spelbord, terwijl verkennen via aanraking op de rest werkt, en kan directe aanraking voor zichzelf stoppen. Deze apps werken alleen terwijl ze zijn aangezet in de lijst **Apps**. Voor ontwikkelaars wordt de interface beschreven in [](#api-direct-touch).

### Schermraster {#touch-screen-grid}

Sommige apps, zoals games, tekenen hun bedieningselementen op een manier die SandFly niet kan lezen, zodat verkennen via aanraking niets vindt op hun schermen. Het schermraster verdeelt het scherm in cellen die je kunt verkennen en aantikken, en slaat benoemde punten op voor elk scherm van een app. Het heeft Android 11 of hoger nodig en staat niet op horloges of tv's.

#### Het schermraster gebruiken {#touch-screen-grid-use}

1. Wijs de opdracht **Schermraster**, in de categorie **Activeren**, toe aan een gebaar, een sneltoets of een volumetoetsdruk. Deze heeft er standaard geen. Zie [](#commands-assign).
2. Open de app en voer **Schermraster** uit. SandFly zegt "Schermraster" en verplaatst de focus naar de eerste cel.

- Elke cel wordt voorgelezen als rij en kolom, zoals "Rij 3, kolom 2", gevolgd door de namen van de opgeslagen punten erin. Verken via aanraking, of swipe om cel voor cel te bewegen, van links naar rechts en van boven naar onder.
- Dubbeltik op een cel om het raster te sluiten en op het scherm te tikken in het midden van de cel, zodat je kunt verkennen wat de app daarna toont.
- Om een cel als punt van het scherm op te slaan, focus je de cel, open je het SandFly-menu en kies je **Dit punt een naam geven**. Voer een naam in en kies **OK**. SandFly slaat het midden van de cel op voor het scherm van de app onder het raster. Als het midden van de cel al een punt van het scherm is, is de naam ervan ingevuld en vervangt de nieuwe naam die. **Dit punt een naam geven** staat alleen in het SandFly-menu op een cel van het raster. Het is ook een opdracht in de categorie **Activeren**.
- Om het raster te sluiten, gebruik je het gebaar **Terug**, druk je op Terug of Escape, of voer je **Schermraster** opnieuw uit. SandFly zegt "Schermraster gesloten".

Het raster bedekt het hele scherm, ook de statusbalk en de navigatiebalk. Het tekent alleen dunne, doorschijnende lijnen tussen de cellen, zodat de app eronder zichtbaar blijft en een ziende persoon je kan vertellen in welke cel een bedieningselement staat. De rijen, kolommen en namen van punten worden uitgesproken, niet getoond. Het raster sluit wanneer een andere app naar de voorgrond komt, het scherm uitgaat, een gesprek begint, of SandFly pauzeert of uitgaat.

Als het schermtoetsenbord wordt getoond, verbergt **Schermraster** het voordat het raster opent, en verbergt **Opgeslagen punten** het voor de tik, zoals Terug doet. Een app kan zijn bedieningselementen verplaatsen terwijl het toetsenbord wordt getoond, dus punten worden opgeslagen en aangetikt met het toetsenbord verborgen. Een toetsenbordvenster dat lager is dan een zesde van het scherm, zoals een werkbalk die met een hardwaretoetsenbord wordt getoond, blijft staan.

#### Een opgeslagen punt aantikken {#touch-screen-grid-tap-point}

De opdracht **Opgeslagen punten**, in de categorie **Activeren**, opent een menu met de opgeslagen punten van het scherm op de voorgrond. Kies een punt om daar op het scherm te tikken; SandFly zegt "Getikt op" en de naam van het punt, zoals "Getikt op Afspelen". Terwijl het raster open is, heeft het menu de punten van het scherm onder het raster, en sluit het kiezen van een punt het raster voor de tik. Als de app geen punten heeft, zegt SandFly "Geen opgeslagen punten in deze app"; als het scherm er geen heeft, "Geen opgeslagen punten".

Elk scherm van een app, zoals het hoofdscherm en een chatscherm, heeft zijn eigen punten. Een punt dat is opgeslagen waar SandFly het scherm niet kent, zoals in een app die al open was voordat SandFly startte, wordt op elk scherm van de app getoond, behalve waar een punt van het scherm op dezelfde plek staat. Een app die al zijn schermen in één venster toont, zoals veel games, heeft één reeks punten.

Een punt wordt bewaard als deel van de breedte en de hoogte van het scherm, zodat het op dezelfde plek van het scherm staat nadat het scherm draait of de telefoon wordt opengevouwen. Een app die zijn bedieningselementen anders plaatst op een scherm met een andere vorm, heeft eigen punten voor die vorm nodig.

Om een punt vanuit een macro aan te tikken, voeg je een stap **Tikken op positie** toe met de positie die voor het punt in **Opgeslagen punten** wordt getoond. Zie [](#macros-steps).

#### Instellingen voor het schermraster {#touch-screen-grid-settings}

Ga naar **Schermraster** in de instellingen voor SandFly:

- **Kolommen**: 2 tot 10. Standaard 4.
- **Rijen**: 2 tot 20. Standaard 8.
- **Opgeslagen punten**: de opgeslagen punten van elke app. Zie [](#touch-screen-grid-saved-points).

#### Opgeslagen punten beheren {#touch-screen-grid-saved-points}

**Schermraster** > **Opgeslagen punten** vermeldt de opgeslagen punten onder de naam van elke app: eerst de punten van elk scherm, dan die van elk afzonderlijk scherm. Elk punt toont zijn naam, de naam van zijn scherm, en zijn positie op dit scherm in pixels, zoals "Main, Tikken op 540, 1200". Dubbeltik op een punt en kies **Naam wijzigen** of **Verwijderen**. Beide staan ook in de **Acties** van elk punt.

Elke app bewaart maximaal 100 punten, van al zijn schermen samen, en punten worden bewaard voor maximaal 200 apps; de app die het langst geleden een punt kreeg, wordt als eerste verwijderd. Opgeslagen punten worden opgenomen in back-ups van instellingen, en instellingenprofielen veranderen ze niet.

### Vastgelopen aanraakverkenning repareren {#touch-stuck}

Op sommige telefoons kan Android, na een aanraking met meerdere vingers, verkennen via aanraking stoppen voor elke schermlezer tot de telefoon opnieuw start. Swipes en tikken werken nog wel, maar het bewegen van een vinger over het scherm leest niets voor.

**Aanraking** > **Vastgelopen aanraakverkenning repareren**, standaard aan, merkt dit op aan verkennende aanrakingen die geen item vinden. Om dit te repareren, heeft SandFly de machtiging DUMP nodig:

- Met Shizuku actief verleent SandFly de machtiging wanneer het start, en wanneer je de instelling aanzet; de eerste keer toont Shizuku een verzoek om SandFly toe te staan. Zie [](#updates).
- Zonder Shizuku, verleen deze eenmalig met adb. Terwijl de machtiging ontbreekt, toont de instelling het commando, en kopieert de actie **Opdracht kopiëren** dit:

```
adb shell pm grant io.github.aaron_gh.sandfly android.permission.DUMP
```

Met de machtiging zegt SandFly "Aanraakverkenning repareren", beëindigt de aanrakingen die Android ingedrukt liet, en zegt "Aanraakverkenning opgelost". Een aanraking tijdens de reparatie gaat rechtstreeks naar de app. Dit werkt op telefoons die deze aanrakingen vermelden in `dumpsys input`, zoals Samsung-telefoons.

Zonder de machtiging, of op andere telefoons, kan SandFly alleen zeggen dat de aanraakverkenning mogelijk is vastgelopen, en moet je de telefoon opnieuw starten. Het verkennen van een gebied zonder iets om voor te lezen, zoals een spel, vindt ook geen item, zodat de waarschuwing onterecht kan zijn, hoogstens eens per 10 minuten.

Als het scherm uitgaat tijdens een aanraking, kan Android de opgetilde vingers als ingedrukt blijven beschouwen, en dan werkt alleen aanraakverkenning: gebaren en dubbeltikken doen niets. SandFly detecteert dit als het scherm uitgaat tijdens een aanraking, of als twee aanrakingen achter elkaar in aanraakverkenning eindigen, en zet Verkennen via aanraking uit en weer aan. Een aanraking die eindigt doordat de volgende vinger neerkomt, zoals bij snel typen, telt niet mee. Dit hangt niet af van **Vastgelopen aanraakverkenning repareren** of de DUMP-machtiging.

### Alle instellingen voor vertraging resetten {#touch-reset-delays}

**Aanraking** > **Alle instellingen voor vertraging resetten** zet deze instellingen terug op hun standaardwaarden, na het dialoogvenster **Instellingen voor vertraging resetten?**:

- **Aanraking** > **Tik 1 keer om te activeren** en **Focusvertraging**.
- **Weergave** > **Animaties uitschakelen**.
- **Typen** > **Typemethode**, **Vertraging voor tikken en vasthouden tijdens het typen**, **Focusvertraging bij typen** en **Toetsenbordtoetsen sneller aankondigen**.
- **Navigatie** > **Items uitspreken voordat ze in beeld scrollen**.
- Of de leesinstellingen **Focusvertraging** en **Focusvertraging bij typen** worden getoond.

Zie [](#typing) voor de typinstellingen.
