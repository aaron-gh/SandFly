## Tekst typen en bewerken {#typing}

SandFly leest het schermtoetsenbord voor terwijl je het verkent, typt de toets onder je vinger, en leest wat je typt. Je kunt tekst ook dicteren, met de hand op het scherm schrijven, of in braille typen. Dit hoofdstuk beschrijft de instellingen van **Typen**, typen op het schermtoetsenbord, de cursor verplaatsen, tekst selecteren en kopiëren, de klembordgeschiedenis, gedetailleerd bewerken, dicteren en het handschrifttoetsenbord.

Het brailletoetsenbord wordt beschreven in [](#braille), en fysieke toetsenborden en de SandFly-toetsenbordinvoermethode in [](#keyboards).

### Typinstellingen {#typing-settings}

Om de typinstellingen te openen, ga je naar **Typen** in de instellingen van SandFly. Het scherm heeft:

- **Toetsenbordecho**: wat SandFly voorleest terwijl je typt met elk type toetsenbord. Zie [](#typing-keyboard-echo).
- **Dubbeltikken verplaatst cursor naar begin of einde**. Zie [](#typing-double-tap-cursor).
- **Schermtoetsenbord**: **Typemethode** (met **Typen op PIN-toetsenblok**), **Typemethoden om tussen te wisselen**, **Bij elke typemethode van toets naar toets swipen**, **Vertraging voor tikken en vasthouden tijdens het typen**, **Toetsen ingedrukt houden na de vertraging voor tikken en vasthouden**, **Focusvertraging bij typen**, **Toetsenbordtoetsen sneller aankondigen**, **Typegeluiden** en **Wachtwoordtoetsen uitspreken zonder koptelefoon**. Zie [](#typing-on-screen-keyboard).
- **Fysiek toetsenbord**: alleen getoond terwijl een fysiek toetsenbord is verbonden. Zie [](#typing-physical-keyboard).
- **Spelling**: **Spellingcontrole**, **Taal van spellingcontrole**, en **Woordenboek downloaden** of **Woordenboek verwijderen**. Zie [](#keyboards-word-suggestions).
- **Andere manieren om te typen**: **Dicteren**, **Handschrifttoetsenbord**, **Wachttijd na schrijven** en **Gebaren van handschrifttoetsenbord**. Zie [](#typing-dictation) en [](#typing-handwriting).

### Typ op het schermtoetsenbord {#typing-on-screen-keyboard}

Raak het toetsenbord aan en sleep je vinger over de toetsen. SandFly leest elke toets onder je vinger voor. Hoe een toets wordt getypt, hangt af van de typemethode.

#### Kies een typemethode {#typing-method}

1. Ga naar **Typen** > **Typemethode**.
2. Kies een van de methoden:
   - **Houd je vinger op een toets om deze te selecteren en dubbeltik**: til je vinger op, dubbeltik dan overal om de toets te typen die SandFly het laatst voorlas.
   - **Houd je vinger op een lettertoets om deze te selecteren en haal dan je vinger van het scherm. Dubbeltik voor andere toetsen.**: het optillen van je vinger typt een lettertoets. Andere toetsen, zoals Delete of Enter, vereisen een dubbeltik. Dit is de standaardwaarde.
   - **Houd je vinger op een toets om te selecteren en haal dan je vinger van het scherm**: het optillen van je vinger typt elke toets. Deze methode heeft de laagste vertraging.
   - **Houd je vinger op een toets om die te selecteren en til je vinger dan op. Dubbeltik voor Enter, Klaar of Verzenden.**: het optillen van je vinger typt elke toets behalve de toets die verzendt of indient, zoals Enter, Klaar, Verzenden, Zoeken of Start, waarvoor een dubbeltik nodig is. SandFly herkent deze toets in Gboard. In andere toetsenborden typt elke toets wanneer je je vinger optilt.
   - **Tik op een toets om die te typen, of houd je vinger op een toets om die te selecteren en til je vinger dan op**: een snelle tik op een toets typt deze meteen, zodat snelle dubbele letters twee keer worden getypt. Het vasthouden van een vinger op het toetsenbord verkent de toetsen, en optillen typt de toets onder de vinger. Deze methode is beschikbaar op Android 13 en hoger.
   - **Tik op een toets of til je vinger erop op om die te typen, zonder gebaren op het toetsenbord**: een aanraking die op het toetsenbord begint, is nooit een gebaar, dus SandFly leest de toets onder je vinger voor zodra die het scherm raakt, zonder op **Focusvertraging bij typen** te wachten. Het optillen van je vinger typt de toets, dus een tik typt hem ook. Split-tap typt nog steeds. Swipes en dubbeltikken die op het toetsenbord beginnen, doen niets. Deze methode is beschikbaar op Android 13 en hoger.
   - **Tik op een toets of til je vinger erop op om die te typen, zonder aanraakverkenning op het toetsenbord**: het toetsenbord krijgt aanrakingen rechtstreeks, zoals met SandFly uit. Een tik op een toets typt die, en ook het optillen van je vinger op een toets nadat je ernaartoe bent geschoven. Toetsen onder je vinger worden niet voorgelezen; getypte tekens worden uitgesproken zoals ingesteld in **Typen** > **Toetsenbordecho**, en **Typen** > **Typegeluiden** speelt voor elk teken een geluid af (zie [](#typing-sounds)). Gebaren en aanraakverkenning werken op de rest van het scherm. De eigen toetsenborden van SandFly houden aanraakverkenning. Deze methode is beschikbaar op Android 11 en hoger.

Bij elke methode kun je ook split-tap gebruiken: houd één vinger op een toets en tik met een andere vinger op het scherm om deze te typen.

**Typen** > **Typemethode** > **Typen op PIN-toetsenblok** stelt in hoe de toetsen van een PIN-toetsenblok buiten het toetsenbord worden getypt, zoals het PIN-toetsenblok van het vergrendelscherm:

- **Zelfde als toetsenbord**: het optillen van je vinger typt een toets, behalve met de typemethode **Houd je vinger op een toets om deze te selecteren en dubbeltik**, waarbij een toets een dubbeltik nodig heeft. Dit is de standaardwaarde.
- **Optillen om te typen**: het optillen van je vinger typt een toets, wat de typemethode ook is.
- **Dubbeltikken**: een toets heeft een dubbeltik nodig, wat de typemethode ook is.

Sommige toetsenborden die zijn gebouwd op oudere versies van het opensourcetoetsenbord van Android, zoals HeliBoard en OpenBoard, typen de toets onder je vinger zelf wanneer je die optilt, wat de typemethode ook is. Met deze toetsenborden typt SandFly de toets bij het optillen niet nog een keer.

Op Android 13 en hoger zet het kiezen van **Houd je vinger op een toets om te selecteren en haal dan je vinger van het scherm**, **Houd je vinger op een toets om die te selecteren en til je vinger dan op. Dubbeltik voor Enter, Klaar of Verzenden.** of **Tik op een toets om die te typen, of houd je vinger op een toets om die te selecteren en til je vinger dan op** **Focusvertraging bij typen** op 0,15 seconden. Zie [](#typing-focus-delay).

#### Wissel van typemethode {#typing-method-switch}

**Typen** > **Typemethoden om tussen te wisselen** kiest de typemethoden die de opdracht **Menu Typemethode** en de leesinstelling **Typemethode** aanbieden, in de volgorde van **Typen** > **Typemethode**. Standaard zijn alle methoden opgenomen.

- **Menu Typemethode**, in de groep **Tekstverwerking** van **Commando's**, opent een menu met deze methoden, met ", in gebruik" na de methode in gebruik. Een methode kiezen stelt **Typen** > **Typemethode** in, en SandFly zegt de naam ervan. De opdracht heeft geen gebaar totdat je er een toewijst.
- De leesinstelling **Typemethode**, standaard uit, stelt met een swipe omhoog of omlaag de volgende of vorige van deze methoden in, en SandFly zegt de naam ervan. Met minder dan twee methoden zegt SandFly "Slechts één typemethode om tussen te wisselen" of "Geen typemethoden om tussen te wisselen" en blijft de instelling ongewijzigd. Voeg deze toe in **Leesinstellingen**; zie [](#commands). De opdrachten **Typemethode: volgende waarde** en **Typemethode: vorige waarde**, in **Instellingswaarden**, doen hetzelfde zonder de leesinstelling te selecteren.

#### Tik een toets aan en houd vast {#typing-touch-and-hold}

**Typen** > **Vertraging voor tikken en vasthouden tijdens het typen** bepaalt hoe lang je je vinger op een toets houdt voordat SandFly er lang op drukt, bijvoorbeeld om de alternatieve tekens van een toets te openen. De keuzes zijn **Uit** en 0,5, 1, 2, 3 en 5 seconden; de standaardwaarde is 3 seconden. Met **Uit** wordt nooit lang op een vastgehouden toets gedrukt, en typt optillen de toets. De instelling is niet beschikbaar met de typemethode **Houd je vinger op een toets om deze te selecteren en dubbeltik**.

Met **Typen** > **Toetsen ingedrukt houden na de vertraging voor tikken en vasthouden** aan drukt SandFly de toets aan het einde van de vertraging in en geeft de rest van de aanraking door aan het toetsenbord, zoals een dubbeltik en vasthouden doet. Het toetsenbord behandelt de aanraking dan als een eigen lange druk, zoals een Delete-toets die blijft herhalen terwijl deze wordt vastgehouden. Dit geldt bij de til-om-te-typen-methoden, op alle toetsenborden behalve Gboard en Pixelboard: daar wordt lang op de toetsen gedrukt, wat de pop-up met alternatieve tekens opent. Dit heeft geen effect terwijl **Vertraging voor tikken en vasthouden tijdens het typen** op **Uit** staat. Standaard uit.

#### Alternatieve tekens in Gboard {#typing-gboard-alternatives}

Wanneer je een toets in Gboard vasthoudt, drukt SandFly er na de vertraging voor tikken en vasthouden lang op, en opent Gboard een pop-up met alternatieve tekens. SandFly leest het geselecteerde teken, zoals "Komma", zodra de pop-up opent. Sleep je vinger naar de andere tekens om ze te horen, en til je vinger op om het teken te typen waar je op staat.

Gboard 18.8 en hoger krijgen aanrakingen via de aanraakverkenning van Android, zoals andere toetsenborden. Bij eerdere versies van Gboard, en van Pixelboard, dat op Gboard is gebaseerd, verkent SandFly aanrakingen op het toetsenbord zelf, op Android 11 en hoger. Terwijl de pop-up van deze versies open is, selecteert je vinger een van de tekens erin, waar je vinger ook is, het dichtstbijzijnde teken wanneer je vinger buiten de pop-up is, en optillen typt het en sluit de pop-up. Wanneer je vinger het toetsenbord verlaat zonder geopende pop-up, neemt aanraakverkenning het over voor de rest van het scherm, en optillen van je vinger daar typt niets. Dit geldt niet met de typemethode **Houd je vinger op een toets om deze te selecteren en dubbeltik**.

#### Trilling van Gboard-toetsen {#typing-gboard-vibration}

Gboard 18.8 en hoger spelen de toetsfeedback af die in de Gboard-instellingen is ingesteld, zoals **Trillen bij toetsaanslag**.

Gboard en Pixelboard in versies vóór 18.8 spelen toetsfeedback alleen af wanneer een toets hover-gebeurtenissen ontvangt, die een aanraking die SandFly zelf verkent niet verstuurt. Wanneer Shizuku of root voor SandFly is ingesteld, stuurt SandFly deze hover-gebeurtenissen naar het toetsenbord, zodat het de feedback afspeelt die in zijn eigen instellingen is ingesteld. Zonder Shizuku of root spelen deze versies geen toetsfeedback terwijl SandFly het toetsenbord verkent. Hiervoor is geen instelling. Om Shizuku of root in te stellen, zie [](#updates).

#### Verander de focusvertraging bij typen {#typing-focus-delay}

**Typen** > **Focusvertraging bij typen** bepaalt hoe snel SandFly een toets voorleest nadat je het toetsenbord aanraakt: **Geen vertraging (0,01 seconden)**, 0,025, 0,05, 0,1, 0,15, 0,2, 0,25 of 0,3 seconden. De standaardwaarde is 0,3 seconden. Een kortere vertraging leest toetsen sneller voor. Terwijl een toets focus heeft, is een swipe die pas na de vertraging begint te bewegen in plaats daarvan aanraakverkenning, dus de kortste vertragingen zijn voor typen zonder swipes. De instelling is beschikbaar op Android 13 en hoger.

Je kunt de vertraging ook wijzigen terwijl je typt met de leesinstelling **Focusvertraging bij typen**, in de groep **Aanraking** van **Leesinstellingen**. Zie [](#commands).

#### Toetsenbordtoetsen sneller aankondigen {#typing-faster-keys}

**Typen** > **Toetsenbordtoetsen sneller aankondigen** bereidt de spraak van de toetsenbordtoetsen van tevoren voor, om de vertraging voor het voorlezen van een toets te verminderen. Standaard uit, en alleen beschikbaar wanneer Google Text-to-Speech de spraakengine is.

#### Typegeluiden {#typing-sounds}

Met **Typen** > **Typegeluiden** aan speelt SandFly een geluid af voor elk teken dat je typt of verwijdert terwijl een schermtoetsenbord wordt getoond, met elke typemethode: de typegeluiden van het brailletoetsenbord voor een teken, een spatie, een nieuwe regel en een verwijderd teken. Dit is nuttig met **Tik op een toets of til je vinger erop op om die te typen, zonder aanraakverkenning op het toetsenbord**, waarbij SandFly de toetsen onder je vinger niet voorleest. Een woord dat het toetsenbord vervangt, zoals een correctie of een suggestie, speelt geen geluid. De geluiden spelen terwijl geluidsfeedback aan staat, op het SandFly-geluidsvolume, en een geluidsthema kan ze vervangen. Een geluid dat het thema geeft aan **Teken getypt** of een ander typegeluid in **Geluiden voor meer gebeurtenissen** speelt in plaats daarvan (zie [](#sound-themes-event-sounds)). Het brailletoetsenbord heeft een eigen instelling **Typegeluiden**. Standaard uit. Niet op horloges.

#### Wachtwoordtoetsen uitspreken zonder koptelefoon {#typing-password-keys}

In een wachtwoordveld noemen het AOSP-toetsenbord en andere toetsenborden die erop zijn gebouwd elke toets "Punt" zolang er geen koptelefoon is aangesloten, zodat SandFly "Punt" zegt voor elke toets die je verkent. **Typen** > **Wachtwoordtoetsen uitspreken zonder koptelefoon** zet de Android-instelling aan waardoor deze toetsenborden de toetsen noemen, zoals ze met een koptelefoon doen, ook via de telefoonluidspreker. Uitzetten zet de Android-instelling weer uit. Toetsenborden die de Android-instelling niet lezen, worden niet beïnvloed. Standaard uit.

De instelling heeft de machtiging nodig om beveiligde instellingen te wijzigen. Terwijl Shizuku actief is, verleent het aanzetten van de schakelaar deze. Zonder Shizuku is de schakelaar niet beschikbaar, en bevat de beschrijving ervan het adb-commando dat de machtiging verleent. Zie [](#updates-adb).

#### Swipes en het toetsenbord {#typing-swipes-keyboard}

Swipes vanuit een app, de statusbalk of de navigatiebalk verplaatsen focus nooit naar het toetsenbord. Bij elke typemethode behalve **Houd je vinger op een toets om deze te selecteren en dubbeltik** gaat een swipe terwijl focus op een toets staat verder in de app, vanuit het tekstveld waarin je typt. Bij de dubbeltikmethode verplaatsen swipes door de toetsen. Met **Typen** > **Bij elke typemethode van toets naar toets swipen** aan verplaatsen swipes bij elke typemethode door de toetsen. Standaard uit. Swipes vanuit het toetsenbord kunnen het nog steeds verlaten. Een swipe vanaf een item van een lijst in het toetsenbord, zoals een woordsuggestie of een emoji, beweegt bij elke typemethode door de lijst.

### Toetsenbordecho {#typing-keyboard-echo}

Toetsenbordecho bepaalt wat SandFly voorleest terwijl je typt. Elk type toetsenbord heeft zijn eigen instelling.

1. Ga naar **Typen** > **Toetsenbordecho**.
2. Kies een toetsenbord: **Schermtoetsenbord**, **Fysiek toetsenbord**, **Brailletoetsenbord**, **Brailleleesregel** of **Handschrifttoetsenbord**.
3. Kies **Geen**, **Tekens**, **Woorden** of **Tekens en woorden**. De standaardwaarde voor elk is **Tekens en woorden**.

Woordecho leest het hele woord voor zoals het in het veld staat, terug tot de laatste spatie. Woorden met apostroffen of koppeltekens, zoals "zo'n", zijn één woord, en een web- of e-mailadres is één woord. Wanneer een toetsenbord een woord, de interpunctie erbij en een spatie in één keer toevoegt, zoals het brailletoetsenbord doet in kortschrift, leest SandFly het woord voor.

Elke echo-instelling is ook een leesinstelling, een item van het SandFly-menu en een opdracht in de groep **Spraak** van de opdrachten: **Toetsenbordecho op het scherm**, **Echo van fysiek toetsenbord**, **Echo van brailletoetsenbord**, **Echo van brailleleesregel** en **Echo van handschrifttoetsenbord**. De leesinstellingen en menu-items staan standaard uit. Om ze toe te voegen, ga je naar **Leesinstellingen** of **SandFly-menu** en zet je ze aan in de groep **Toetsenbordecho**. Zie [](#commands).

De sneltoets **Typecho doorlopen** zet **Fysiek toetsenbord** op de volgende keuze. Zie [](#appendix-keyboard-shortcuts).

**Spraak** > **Stem voor toetsenbordecho** stelt het stemprofiel in dat toetsenbordecho gebruikt. Zie [](#speech-keyboard-echo).

### Verplaats de cursor {#typing-move-cursor}

Wanneer focus op een tekstveld staat, verplaatsen de leesinstellingen **Tekens**, **Woorden**, **Regels**, **Zinnen** en **Alinea's** de cursor door de tekst, en leest SandFly de tekst voor die hij passeert. Met de standaardgebaren:

1. Swipe omhoog dan omlaag, of omlaag dan omhoog, om een leesinstelling te kiezen. Je kunt ook met drie vingers omhoog of omlaag swipen.
2. Swipe omlaag om de cursor vooruit te verplaatsen, of swipe omhoog om hem terug te verplaatsen.

De opdrachten **Begin van tekst** en **Einde van tekst** in de groep **Navigeren op tekst** van **Commando's** verplaatsen de cursor naar het begin of einde van de tekst. **Cursor naar begin verplaatsen** en **Cursor naar einde verplaatsen** in de acties van een tekstveld doen hetzelfde. Zie [](#typing-editing-actions).

Voor de standaardgebaren, zie [](#appendix-gestures). Voor leesinstellingen, zie [](#commands).

#### Dubbeltik om de cursor naar begin of einde te verplaatsen {#typing-double-tap-cursor}

Met **Typen** > **Dubbeltikken verplaatst cursor naar begin of einde** aan verplaatst een dubbeltik op het tekstveld waarin je typt de cursor:

- Wanneer de cursor niet aan het begin staat, verplaatst een dubbeltik hem naar het begin van de tekst, en kondigt SandFly "Begin van het veld" aan.
- Wanneer de cursor aan het begin staat, verplaatst een dubbeltik hem naar het einde, en kondigt SandFly "Einde van het veld" aan.

De opdracht **Activeren** doet hetzelfde wanneer deze wordt uitgevoerd vanuit een ander gebaar, een sneltoets, een spraakopdracht, een brailleleesregel of een script.

Met de leesinstelling **Acties** geselecteerd werkt dit terwijl de gekozen actie **Activeren** is; een andere gekozen actie wordt in plaats daarvan uitgevoerd.

In elk ander bedieningselement, of in een tekstveld zonder invoerfocus en een getoond toetsenbord, activeert een dubbeltik het item zoals gewoonlijk. De instelling staat standaard uit, en is beschikbaar op Android 13 en hoger.

### Selecteer, kopieer, knip en plak {#typing-select-copy-paste}

#### Selecteer tekst {#typing-select-text}

1. Verplaats de cursor naar waar de selectie begint.
2. Voer **Selectiemodus starten of beëindigen** uit. SandFly kondigt "Selectiemodus aan" aan.
3. Verplaats de cursor met een leesinstelling, zoals **Tekens** of **Woorden**. De tekst die de cursor passeert, wordt geselecteerd.
4. Voer **Selectiemodus starten of beëindigen** opnieuw uit om de selectiemodus te beëindigen.

In de NVDA-keymap is **Selectiemodus starten of beëindigen** SandFly-toets + F9. In de SandFly-keymap is dit SandFly-toets + Shift + S.

**Alles selecteren** selecteert alle tekst in het veld, en **Selectie wissen** verwijdert de selectie.

**Begin van tekst** en **Einde van tekst** gaan ook naar het begin of einde van de tekst van een gefocust item dat geen tekstveld is, zoals een bericht, of anders van het tekstveld met invoerfocus of het eerste tekstveld op het scherm. In selectiemodus selecteren ze de tekst tot daar.

Selectiemodus werkt ook in tekst die niet in een tekstveld staat, zoals een bericht of webpagina, en over items heen. SandFly houdt deze selectie zelf bij: alleen de tekst die de cursor passeert, wordt geselecteerd, en verplaatsen naar een ander item begint daar een nieuw bereik. **Kopiëren** kopieert dan alle bereiken, elk bereik op een eigen regel.

#### Kopieer, knip en plak {#typing-copy-cut-paste}

- **Kopiëren** kopieert de geselecteerde tekst, of de tekst van het item met focus.
- **Toevoegen aan klembord** voegt de geselecteerde tekst, of de tekst van het item met focus, toe aan het einde van de tekst op het klembord, op een nieuwe regel.
- **Knippen** knipt de geselecteerde tekst in een tekstveld.
- **Plakken** plakt het klembord in het tekstveld bij de cursor.

Standaard voert een drievingerdubbeltik en vasthouden **Knippen** uit, en een drievingertripletik en vasthouden **Plakken**. Je kunt elk van deze opdrachten een gebaar geven. Zie [](#appendix-gestures) en [](#commands).

#### Bewerkingsacties en het bewerkingsmenu {#typing-editing-actions}

Wanneer focus op een tekstveld staat, bevatten de leesinstelling **Acties** en het item **Acties** van het SandFly-menu bewerkingsacties: **Cursor naar begin verplaatsen**, **Cursor naar einde verplaatsen**, **Knippen**, **Kopiëren**, **Plakken**, **Alles selecteren**, **Gedetailleerde bewerking**, **Wiskunde invoegen** en **Selectiemodus starten of beëindigen**, dat **Selectiemodus beëindigen** is terwijl de selectiemodus aan staat. **Gedetailleerde bewerking** en **Wiskunde invoegen** worden niet aangeboden in wachtwoordvelden.

De opdracht **Bewerkingsmenu** opent een menu met **Klembordgeschiedenis**, **Kopiëren**, **Toevoegen aan klembord**, **Knippen**, **Plakken**, **Tekst wissen**, **Alles selecteren** en **Selectiemodus starten of beëindigen**.

#### Andere opdrachten voor tekstbewerking {#typing-editing-commands}

De groep **Tekstverwerking** van **Commando's** heeft ook:

- **Tekst sturen**: drukt de toets die de tekst in het toetsenbord verzendt of indient, zoals Verzenden, Zoeken of Klaar.
- **Nieuwe regel**: doet wat Enter doet. In een tekstveld met meerdere regels typt dit een nieuwe regel bij de cursor en zegt SandFly "Nieuwe regel". In een tekstveld met één regel voert dit de actie van het veld uit, zoals Zoeken of Volgende, of doet anders wat **Tekst sturen** doet. Met spraak ook "nieuwe alinea" of "druk op enter".
- **Tekst wissen**: verwijdert alle tekst in het tekstveld.
- **Kopiëren tot begin van document** en **Kopiëren tot einde van document**: kopiëren de tekst van de cursor tot het begin of einde van de tekst in het tekstveld, zonder de spaties en nieuwe regels aan de uiteinden. Met geselecteerde tekst vanaf het begin of einde van de selectie.
- **Verwijderen tot begin van document** en **Verwijderen tot einde van document**: verwijderen de tekst van de cursor tot het begin of einde van de tekst in het tekstveld, en SandFly zegt de verwijderde tekst. Ze werken alleen in het veld waarin wordt getypt; in een ander veld, of een veld zonder cursor, zegt SandFly "Geen cursor in dit veld". Deze vier opdrachten werken niet in wachtwoordvelden, en als de cursor al aan het begin of einde staat, zegt SandFly "Begin van het veld" of "Einde van het veld". De spraakopdrachten "copy to the start" en "delete to the end" doen hetzelfde. Zie [](#voice-commands-editing).
- **Aantal tekens**: leest de lengte van de tekst voor, zoals "12 tekens, 3 woorden". In een wachtwoordveld worden alleen de tekens geteld. Met geselecteerde tekst zegt SandFly ook hoeveel tekens zijn geselecteerd, zoals "120 tekens, 20 woorden, 5 geselecteerd".
- **Aantal tekens van gefocust item**: leest de lengte van de tekst van het gefocuste item voor, zoals een bericht in een lijst, zoals **Aantal tekens** doet. Een item zonder eigen tekst, zoals een rij van een lijst, telt de teksten van de items erin. Op een tekstveld, of op een toets van het toetsenbord, telt het het tekstveld. Zonder gefocust item zegt SandFly "Geen enkel item heeft focus". Om het aan het SandFly-menu toe te voegen, zie [](#commands-edit-menu).
- **Tekstveld voorlezen**: leest de hele tekst van het tekstveld voor, of "Leeg" en de hint wanneer het geen tekst heeft.
- **Tekstveld vertalen**: vervangt de tekst van het tekstveld, of de geselecteerde tekst, door de vertaling ervan. Zie [](#translation-text-field).
- **Spelling-/grammaticasuggesties**: opent de suggesties voor de typefout bij de cursor. De leesinstelling **Proeflezen** verplaatst tussen typefouten. **Typen** > **Spelling** stelt in welke spellingcontrole ze vindt; zie [](#keyboards-word-suggestions).
- **Dicteren**: zie [](#typing-dictate).
- **Spraakbewerking starten**: neemt spraakopdrachten voor het tekstveld na elkaar op. Zie [](#voice-commands-editing).
- **Toetsenbord wisselen**: verandert naar het volgende toetsenbord. Invoermethoden voor spraakinvoer, zoals Google-spraakinvoer, worden overgeslagen. Beschikbaar op Android 11 en hoger.
- **Vorig toetsenbord**: verandert naar het toetsenbord vóór het huidige, de andere kant op door de toetsenborden dan **Toetsenbord wisselen**. Beschikbaar op Android 11 en hoger.
- **Emoji zoeken**, **Symbool kiezen**, **Bewerkingsmodus aan- of uitzetten**, **Wachtwoordveld spellen**, **Braille-invoer aan- of uitzetten**, **Volgende woordsuggestie**, **Vorige woordsuggestie**, **Woordsuggestie typen**, **Volgende toetsenbordtaal** en **Vorige toetsenbordtaal**: opdrachten van het SandFly-toetsenbord. Zie [](#keyboards).

Geen van deze opdrachten heeft standaard een gebaar. Om er een gebaar aan te geven, zie [](#commands).

#### Opdrachten met focus buiten een tekstveld {#typing-editing-no-field}

Wanneer focus niet op een tekstveld staat, werken **Plakken**, **Knippen**, **Tekst wissen**, **Nieuwe regel**, **Kopiëren tot begin van document**, **Kopiëren tot einde van document**, **Verwijderen tot begin van document**, **Verwijderen tot einde van document**, **Aantal tekens**, **Tekstveld voorlezen** en **Dicteren** op het tekstveld met invoerfocus, of anders op het eerste tekstveld van het huidige venster in leesvolgorde. De focus verplaatst niet. Zonder tekstveld op het scherm zegt SandFly "Niet bewerkbaar".

### Klembordgeschiedenis {#typing-clipboard-history}

SandFly houdt een geschiedenis bij van gekopieerde teksten, nieuwste eerst: tot 50 teksten, tenzij **Instellingen** in de geschiedenis anders is ingesteld. Elke tekst wordt bewaard tot 200.000 tekens, en de geschiedenis tot 1.000.000 tekens in totaal: oudere teksten daarboven worden verwijderd. **Toevoegen aan klembord** stopt ook bij 200.000 tekens. De geschiedenis bevat de teksten die SandFly kopieert, en de teksten die andere apps kopiëren terwijl een venster van SandFly focus heeft. Android laat apps het klembord niet op de achtergrond lezen, dus met Shizuku of root voegt de schakelaar **Kopieën uit andere apps toevoegen** in **Instellingen** van de geschiedenis elke tekst toe die andere apps kopiëren. De geschiedenis wordt los van de instellingen bewaard en is niet opgenomen in een back-up van de instellingen.

Om de geschiedenis te openen, voer je **Klembordgeschiedenis** uit, vanuit de opdrachten **Tekstverwerking** of het **Bewerkingsmenu**. De geschiedenis opent over het huidige scherm.

- Het zoekveld bovenaan vermeldt alleen de teksten die bevatten wat erin is getypt, zonder op hoofdletters te letten, en SandFly leest voor hoeveel er zijn gevonden. Maak het veld leeg om weer elke tekst te vermelden. Tijdens een zoekopdracht gebruiken **Selecteren** en **Exporteren naar bestand** de gevonden teksten, en wordt **Geschiedenis wissen** niet getoond.
- Dubbeltik op een tekst om deze te plakken in het tekstveld waaruit de geschiedenis is geopend. Als de geschiedenis zonder tekstveld is geopend, opent dubbeltikken de acties van de tekst.
- Dubbeltik en houd een tekst vast om de acties erbij te openen: **Plakken**, opnieuw **Kopiëren**, **Toevoegen aan klembord**, de tekst **Bewerken**, **Exporteren naar bestand**, of **Verwijderen**. De acties staan ook bij **Acties** van elke tekst.
- **Selecteren** toont de teksten als selectievakjes. Dubbeltik op teksten om ze aan te vinken, en kies dan **Verwijderen** of **Exporteren naar bestand** voor de aangevinkte teksten. Met meer dan één tekst aangevinkt vraagt **Verwijderen** eerst om bevestiging.
- **Exporteren naar bestand** bewaart de hele geschiedenis als een tekstbestand. Meerdere teksten worden gescheiden door een regel van drie koppeltekens tussen lege regels.
- **Geschiedenis wissen** verwijdert alle teksten, nadat je bevestigt als er meer dan één is.
- **Instellingen** stelt het maximum aantal teksten in, van 1 tot 5000, en **Dagen bewaard**. Teksten die meer dan dat aantal dagen geleden zijn gekopieerd, worden verwijderd, ook als de geschiedenis minder teksten bevat dan het maximum. Een tekst opnieuw kopiëren laat de dagen opnieuw beginnen. Laat **Dagen bewaard** leeg om teksten te bewaren tot ze worden verwijderd. Met Shizuku of root heeft **Instellingen** ook **Kopieën uit andere apps toevoegen**. **Opslaan** past de wijzigingen toe.

Om te plakken zonder de geschiedenis te openen, voeg je de leesinstelling **Klembordgeschiedenis** toe, in de groep **Acties voor huidig item** van **Leesinstellingen**. Swipe in een tekstveld omhoog of omlaag om door de teksten in de geschiedenis te gaan, en dubbeltik om de tekst te plakken die SandFly het laatst voorlas. De leesinstelling staat standaard uit. Zie [](#commands).

### Kopieer tekst van het scherm {#typing-copy-from-screen}

Deze opdrachten staan in de groep **Tekstverwerking** van **Commando's**:

- **Laatst uitgesproken woordgroep kopiëren**: kopieert de laatste tekst die SandFly voorlas. Standaard voert een drievingertripletik dit uit.
- **Laatst uitgesproken woordgroep toevoegen aan klembord**: voegt de laatste tekst die SandFly voorlas toe aan het einde van de tekst op het klembord, op een nieuwe regel, zoals **Toevoegen aan klembord** doet.
- **Laatste gesproken zin woord voor woord selecteren**: opent een lijst van de woorden van de laatste zin, om de woorden aan te vinken die je wilt kopiëren.
- **Tekst van scherm kopiëren**: opent een lijst van de tekst op het scherm, opgesplitst in adressen en nummers, tekens, woorden of alinea's, om de delen aan te vinken die je wilt kopiëren. Zie [](#reading-copy-text).
- **Doorlopend kopiëren**: verplaatst focus van het item met focus door elk item daarna, zonder spraak, waarbij lijsten en pagina's onderweg scrollen, en verzamelt de tekst van elk item. SandFly zegt "Bezig met kopiëren" aan het begin en speelt het scrollgeluid bij elke scroll. Raak het scherm aan, druk op een toets of voer een andere opdracht uit om te stoppen; de titel van het venster begint dan met "Kopiëren gestopt". Aan het einde worden de teksten getoond met elk een selectievakje; vink de teksten aan die je wilt kopiëren en kies **Opslaan**. De titel toont hoeveel teksten zijn aangevinkt, en **Opslaan** het aantal tekens dat het kopieert. **Selectievakje wijzigt** stelt in wat een selectievakje wijzigt: **Dit item**, **Dit item en alle items eronder**, of **Alle items van dit type**, de items van hetzelfde type bedieningselement en dezelfde view-ID in de app, zoals de berichten van een chat. **Meer selecteren** sluit het venster en gaat verder met verzamelen vanaf het item na de laatste tekst, zoals de opdracht doet; het venster toont dan de teksten van beide, de eerdere aangevinkt zoals ze waren. Doorlopend kopiëren stopt na 2000 items of 10 minuten.

In deze lijsten vinken de acties **Selectie beginnen** en **Selectie beëindigen** van een item elk item tussen twee items aan. Dubbeltikken en vasthouden van een item doet hetzelfde.

### Gedetailleerde bewerking {#typing-granular-editing}

Gedetailleerde bewerking opent de tekst van het tekstveld met focus, of van elk item met focus dat tekst heeft, in een eigen scherm, opgesplitst in stukken. Om dit te openen, kies je **Gedetailleerde bewerking** in de acties van een tekstveld, of voer je de opdracht **Gedetailleerde bewerking** uit vanuit de groep **Tekstverwerking** van **Commando's**. Wachtwoordvelden kunnen niet worden geopend.

- **Splitsen op** kiest de stukken: **Tekens**, **Woorden**, **Zinnen**, **Regels** of **Alinea's**. De standaardwaarde is **Woorden**, en SandFly houdt je laatste keuze aan.
- Dubbeltik op een stuk om het te bewerken. Het leeg maken ervan verwijdert het.
- De acties van een stuk zijn **Selecteren**, **Invoegen voor**, **Invoegen na** en **Verwijderen**. Dubbeltik en houd een stuk vast om ze in een dialoogvenster te openen. **Selectie starten** en **Selectie beëindigen** selecteren elk stuk tussen twee stukken.
- Spaties, tabs en regeleinden tussen stukken zijn eigen stukken, zoals "2 spaties" of "Nieuwe regel", en een lege regel wordt voorgelezen als "Lege regel". Eén spatie tussen twee woorden of zinnen en één lege regel tussen twee alinea's zijn geen eigen stukken; ze worden verwijderd met het stuk ervoor.
- **Kopiëren** kopieert de geselecteerde stukken, of alle tekst wanneer geen stuk is geselecteerd.
- **Meer** heeft **Ongedaan maken**, **Opnieuw**, **Zoeken**, **Volgende zoeken**, **Vorige zoeken**, **Vervangen**, **Tekst toevoegen aan het einde**, **Alles selecteren**, **Selectie wissen**, **Geselecteerde tekst knippen** en **Geselecteerde verwijderen**. **Vervangen** vervangt alle overeenkomsten, zonder onderscheid tussen hoofd- en kleine letters.
- **Opslaan** schrijft de tekst terug naar het tekstveld en sluit het scherm. Als het tekstveld er niet meer is, wordt de tekst in plaats daarvan gekopieerd.
- Terug opent een dialoogvenster om de wijzigingen op te slaan of te verwijderen.

Tekst die niet in een tekstveld staat, zoals een bericht, kan worden bewerkt en gekopieerd maar niet opgeslagen.

### Wiskunde invoegen {#typing-math}

**Wiskunde invoegen** schrijft wiskunde in het gefocuste tekstveld, als LaTeX of in een andere vorm, zonder dat je LaTeX hoeft te kennen. Kies **Wiskunde invoegen** in de acties van een tekstveld, of gebruik de opdracht **Wiskunde invoegen** uit de groep **Tekstverwerking** van **Commando's**. Tekst die in het veld is geselecteerd, wordt geopend om te bewerken, en wordt vervangen.

Schrijf de wiskunde in het veld **Wiskunde**, getypt, gedicteerd of in braille, in een van deze vormen:

- **Woorden**, in het Engels: "x squared plus 2 x plus 1 equals 0", "a over b", "x to the power of n", "x sub 1", "square root of x", "cube root of 8", "absolute value of x", "f of x", "sine of x", "natural log of x", "sum from i equals 1 to n of i squared", "integral from 0 to 1 of x d x", "limit as x approaches 0 of …", "plus or minus", "is less than or equal to", "pi", "infinity", namen van Griekse letters zoals "theta", en "capital delta".
- **Wetenschappelijke woorden**, in het Engels: eenheden na een getal, zoals "9.8 meters per second squared" of "9.8 m/s^2"; "vector v", "bold v", "unit vector i" of "i hat", "cross" en "dot" tussen vectoren, en "magnitude of v". Een eenheidssymbool van één letter, zoals m, heeft een spatie na het getal nodig: "2 m" is 2 meter, "2m" is 2 maal m.
- **Symbolen**: `x^2 + 1`, `(x+1)/2`, `sqrt(x)`, `x_1`, `<=`, `>=`, `!=`, `+-`, `->`, en wiskundige tekens zoals ² en √.
- **LaTeX**, inclusief `\ce{…}` voor scheikunde en `\SI{…}{…}` voor eenheden.
- **Nemeth-braille**: zet **Nemeth-braille typen** aan en typ op het SandFly-brailletoetsenbord, dat in dit veld braillecellen typt, wat de brailletabel ervan ook is. Vergelijkingstekens zoals is-gelijk-aan hebben aan beide kanten een spatie nodig.

**over** en `/` nemen het ene element aan elke kant: "1 over 2 x" is een half maal x. Gebruik voor langere delen haakjes, die niet worden geschreven als ze een hele teller, noemer, exponent of wortel bevatten, of "fraction … over … end fraction". **to the power of**, **sub**, **square root of** en **absolute value of** nemen één element, of alles tot **end power**, **end sub**, **end root** of **end absolute value**.

**Uitgesproken** toont hoe SandFly de wiskunde voorleest, en **In te voegen tekst** de tekst die **Invoegen** schrijft. **Schrijven als** kiest de vorm: **LaTeX tussen $-tekens**, de standaardwaarde, **LaTeX tussen $$-tekens**, **LaTeX tussen \( en \)**, **LaTeX zonder scheidingstekens**, **Platte tekst**, zoals x² + √2, **Nemeth-braille** of **UEB-braille**. SandFly onthoudt je laatste keuze.

**Invoegen** schrijft de tekst bij de cursor van het tekstveld en sluit het scherm. Als het tekstveld er niet meer is, wordt de tekst in plaats daarvan gekopieerd. **Kopiëren** kopieert de tekst. Als het scherm wordt geopend terwijl de focus niet op een tekstveld staat, heeft het geen **Invoegen**.

### Dicteren {#typing-dictation}

#### Dicteer in een tekstveld {#typing-dictate}

De opdracht **Dicteren** typt wat je zegt in het tekstveld met focus, bij de cursor. Wanneer de focus niet op een tekstveld staat, typt deze in het tekstveld met invoerfocus, of anders in het eerste tekstveld van het huidige venster in leesvolgorde, zoals **Plakken** doet; zie [](#typing-editing-no-field). In een tekstveld zonder invoerfocus komt de tekst bij de cursor van het veld, of aan het begin van de tekst als het veld geen cursor heeft.

1. Verplaats focus naar een tekstveld, of naar een item van een scherm met een tekstveld.
2. Voer **Dicteren** uit. Een geluidssignaal speelt, en de opname begint. Spraak wordt gedempt terwijl SandFly opneemt.
3. Spreek. De opname gaat door tijdens pauzes.
4. Voer **Dicteren** opnieuw uit. Een tweede geluidssignaal speelt, en SandFly typt de tekst.

De opname stopt zelf na 15 minuten, of na een stiltetijd die je instelt. Zie [](#typing-dictation-settings).

Standaard voert een tweevingerdubbeltik **Dicteren, media afspelen of pauzeren** uit. Dit start **Dicteren** wanneer een tekstveld invoerfocus heeft, een toetsenbord wordt getoond of is verbonden, en er geen gesprek actief is; het stopt een dictatie die opneemt; anders speelt het media af of pauzeert ze. Voor de standaardgebaren, zie [](#appendix-gestures).

Op het brailletoetsenbord houd je punt 4 vast en swipe je naar rechts om **Dicteren** te starten en te stoppen. Zie [](#braille-keyboard-dictate).

Op telefoons met een dempknop, zoals de Zinwa Q25, houd je de dempknop ingedrukt in een tekstveld om te dicteren: de opname begint wanneer je op de knop drukt en stopt wanneer je deze loslaat. De instelling is **Volumetoetsen** > **Dempknop ingedrukt houden om te dicteren in tekstvelden**, standaard aan. Zie [](#buttons-mute-key).

#### Kies hoe spraak wordt herkend {#typing-speech-recognition}

Ga naar **Typen** > **Dicteren** > **Spraakherkenning**, en kies een van de volgende:

- **Automatisch**: de standaardwaarde. SandFly gebruikt Google-spraakherkenning op het apparaat wanneer deze is geïnstalleerd en de taal van de telefoon heeft; anders Rambler, wanneer er een Gemini API-sleutel is en Rambler de taal ondersteunt; anders GigaAM, voor Russisch wanneer een GigaAM-model is gedownload of als modelbestand is toegevoegd; anders Parakeet, voor zijn talen wanneer een Parakeet-model is gedownload; anders Whisper, wanneer een model is gedownload; anders Android-spraakherkenning. Het scherm toont welke er wordt gebruikt, zoals "Automatisch: Rambler".
- **Google-spraakherkenning op het apparaat**: de herkenner van de app Spraakherkenning en synthese, met zijn offline taalpakketten, in de taal van de telefoon. Op Android 13 en hoger voegt deze interpunctie en hoofdletters toe terwijl **Automatische interpunctie** aan staat. Wanneer de taal van de telefoon geen taalpakket heeft, opent de rij **Downloaden** (taal) **voor herkenning op het apparaat** het downloadscherm van Spraakherkenning en synthese.
- **Rambler (Gemini API)**: het model Gemini 3.5 Transcribe, via de Gemini API-sleutel die is ingesteld in AI-diensten. Dit verwijdert stopwoorden, lost zelfcorrecties op, en formatteert interpunctie, getallen en lijsten. Zie [](#descriptions) voor de Gemini API-sleutel.
- **Whisper**: herkenning op de telefoon, met een gedownload Whisper-model. Zie [](#typing-whisper-models).
- **GigaAM (Russisch)**: herkenning van Russisch op de telefoon, met een gedownload GigaAM-model of een GigaAM-modelbestand. Dicteren in andere talen gebruikt de volgende manier in de volgorde van **Automatisch**. Zie [](#typing-gigaam-models).
- **Parakeet (25 talen)**: herkenning van 25 Europese talen op de telefoon, met een gedownload Parakeet-model. Alleen getoond op telefoons met een 64-bits ARM-processor en 6 GB geheugen of meer. Parakeet herkent welke van zijn talen wordt gesproken. Het wordt gebruikt wanneer de taal van het toetsenbord of de telefoon een van zijn talen is; dicteren in andere talen gebruikt de volgende manier in de volgorde van **Automatisch**. Zie [](#typing-parakeet-models).
- **Android-spraakherkenning**: de spraakherkenningsservice die is gekozen in de Android-instellingen.

Een keuze die niet kan worden gebruikt, valt terug op dezelfde volgorde als **Automatisch**. Android-spraakherkenning start na elke pauze opnieuw totdat je dicteren stopt, en kan elke keer het startgeluid afspelen. Google-spraakherkenning op het apparaat, en Android-spraakherkenning wanneer de dienst van Google in de Android-instellingen is gekozen, gaan op Android 13 en hoger door tijdens pauzes en starten elke vijf minuten opnieuw; op eerdere versies starten ze na elke pauze opnieuw. Als de herkenner steeds meteen stopt zonder tekst, stopt het dicteren. Als Rambler niet reageert, wordt de opname op de telefoon getranscribeerd: Russisch met GigaAM wanneer een GigaAM-model is gedownload, anders met Parakeet voor zijn talen wanneer een Parakeet-model is gedownload, anders met Whisper wanneer een model is gedownload.

**Dicteren** herkent de taal van het toetsenbord, zoals de taal die in Gboard is gekozen, wanneer die verschilt van de taal van de telefoon. Met gekozen **Dicteertalen** wordt een toetsenbordtaal die daar niet bij hoort niet gebruikt: **Dicteren** herkent dan de taal van de telefoon, of, als die er ook niet bij hoort en er maar één taal is gekozen, die taal. Google-spraakherkenning op het apparaat heeft dan een taalpakket nodig voor de taal van het toetsenbord; zonder taalpakket wordt de volgende manier van spraakherkenning in de volgorde van **Automatisch** gebruikt. Met twee of meer gekozen **Dicteertalen** wisselt Google-spraakherkenning op het apparaat tussen die taal en de andere gekozen talen die een taalpakket hebben, op Android 14 en hoger. Spraakopdrachten en andere spraakinvoer gebruiken de taal van de telefoon.

Met **Live transcriptie van Rambler** aan streamt SandFly de opname terwijl je spreekt, en ontvangt het de tekst tot dan toe telkens wanneer je pauzeert, zodat de tekst sneller wordt getypt na het stoppen. Als de stream mislukt, stuurt SandFly de hele opname wanneer je stopt. Standaard aan, en alleen getoond wanneer er een Gemini API-sleutel is.

Opmerking: De opname wordt naar Google gestuurd met Rambler. Met een Gemini API-sleutel van het gratis niveau kan Google de audio en tekst gebruiken om zijn producten te verbeteren; met een betaald niveau niet.

#### Whisper-modellen {#typing-whisper-models}

Whisper herkent spraak op de telefoon, zodat de opname op de telefoon blijft. **Typen** > **Dicteren** > **Whisper-modellen** toont de modellen om te downloaden:

- **Whisper Tiny** (32 MB), **Whisper Base** (60 MB), **Whisper Small** (190 MB) en **Whisper Large v3 Turbo** (574 MB): meertalige modellen. Een groter model is nauwkeuriger en trager.
- **FUTO Tiny**, **FUTO Base** en **FUTO Small**, en Engelstalige versies van elk: modellen van FUTO.

Om een model te gebruiken:

1. Kies een model. SandFly downloadt het, na een bevestiging bij mobiele data.
2. Om naar een ander gedownload model te wisselen, kies je dit, en kies je daarna **Gebruiken**. Om een model te verwijderen, kies je het, en kies je daarna **Verwijderen**.

Het eerste model dat je downloadt, wordt gebruikt. Whisper herkent de taal die is beschreven in [](#typing-speech-recognition). Met twee of meer gekozen **Dicteertalen** herkent een meertalig model welke daarvan wordt gesproken en herkent het in plaats daarvan die taal. Engelstalige modellen herkennen Engels.

**Modelbestand** voegt een eigen Whisper-model toe in het whisper.cpp-formaat, zoals een model dat is getraind voor een taal, uit de bestanden op de telefoon, tot 4 GB. Eenmaal toegevoegd, kun je het gebruiken, vervangen met **Ander bestand kiezen**, of verwijderen. Een bestand dat geen whisper.cpp-model is, wordt geweigerd.

**Processor**, alleen getoond op telefoons met een Adreno-GPU en een OpenCL-driver, kiest of Whisper draait op de **CPU** of de **GPU**. Als Whisper niet op de GPU kan draaien, draait het op de CPU.

#### GigaAM-modellen {#typing-gigaam-models}

GigaAM van Sber herkent Russisch op de telefoon, met interpunctie, hoofdletters en getallen als cijfers, zodat de opname op de telefoon blijft. **Typen** > **Dicteren** > **GigaAM-modellen (Russisch)** toont de modellen om te downloaden:

- **GigaAM v4 (8-bit)** (263 MB): de nieuwste versie, die ook Engelse woorden herkent.
- **GigaAM v3 (8-bit)** (249 MB): nauwkeuriger dan de 4-bit-versie.
- **GigaAM v3 (4-bit)** (154 MB): kleiner, met af en toe een ontbrekende hoofdletter.

Download, wissel en verwijder modellen zoals bij Whisper-modellen. Het eerste model dat je downloadt, wordt gebruikt. GigaAM draait op de CPU en transcribeert lange opnames in delen van maximaal 20 seconden, gesplitst bij pauzes.

**Modelbestand** voegt een eigen GigaAM v3- of v4-model toe in de GGUF-indeling van CrispASR, zoals een andere kwantisatie of een versie zonder interpunctie, uit de bestanden op de telefoon, tot 4 GB. Na het toevoegen kun je het gebruiken, vervangen met **Ander bestand kiezen**, of verwijderen. Een bestand dat GigaAM niet kan laden, wordt geweigerd.

#### Parakeet-modellen {#typing-parakeet-models}

Parakeet TDT v3 van NVIDIA herkent spraak op de telefoon in 25 Europese talen, met interpunctie en hoofdletters, zodat de opname op de telefoon blijft. Het herkent de gesproken taal, dus je kunt in elk van zijn talen dicteren zonder de toetsenbordtaal te wijzigen. De talen zijn Bulgaars, Kroatisch, Tsjechisch, Deens, Nederlands, Engels, Ests, Fins, Frans, Duits, Grieks, Hongaars, Italiaans, Lets, Litouws, Maltees, Pools, Portugees, Roemeens, Russisch, Slowaaks, Sloveens, Spaans, Zweeds en Oekraïens.

Parakeet heeft een telefoon met een 64-bits ARM-processor en 6 GB geheugen of meer nodig. Op andere telefoons worden de keuze Parakeet en de modellen niet getoond, en gebruikt **Automatisch** Parakeet niet.

**Typen** > **Dicteren** > **Parakeet-modellen (25 talen)** toont **Parakeet TDT 0.6B v3 (8-bit)** (671 MB). Download en verwijder het zoals bij Whisper-modellen. Parakeet draait op de CPU en transcribeert lange opnames in delen van maximaal 20 seconden, gesplitst bij pauzes.

#### Corrigeer dicteren met AI {#typing-dictation-correction}

Met **Typen** > **Dicteren** > **Dicteren corrigeren met AI** aan stuurt SandFly de tekst van Google-spraakherkenning op het apparaat, GigaAM, Parakeet, Whisper of Android-spraakherkenning naar een AI-service voordat deze wordt getypt, met tot 300 tekens van de tekst voor de cursor. De service verwijdert stopwoorden, stotteren en valse starts, lost zelfcorrecties op ("twee, nee, drie" wordt "drie"), voegt interpunctie en hoofdletters toe, corrigeert verkeerd gehoorde woorden, en formatteert getallen, datums en lijsten. Standaard aan. Tekst van Rambler wordt niet opnieuw gestuurd, dus de **Correctieprompt** geldt er niet voor, en dicteren in een wachtwoordveld wordt niet gestuurd.

- **AI-service voor dicteren**: **Zelfde als AI-diensten** (de standaardwaarde), elke AI-service die is ingesteld, of **AI op het apparaat** wanneer zijn model is gedownload. Met AI op het apparaat blijft al het dicteren op de telefoon. Zie [](#descriptions).
- **Correctieprompt**: de instructies die de AI-service ontvangt, zoals een taal of stijl. Het veld begint met de ingebouwde prompt. Het ongewijzigd of leeg opslaan houdt de ingebouwde prompt aan. De prompt vervangt de ingebouwde prompt; hij wordt gevolgd door de tekst vóór de cursor, na "Text already in the field before the cursor, for context only:", en de herkende spraak, na "Recognized speech:", elk tussen drievoudige aanhalingstekens ("""). Een prompt die met andere markeringen naar de tekst verwijst, zoals tags, moet in plaats daarvan naar deze verwijzen.
- **Dicteertalen**: de talen waarin je dicteert. Ze worden naar Rambler en naar de AI-service die het dicteren corrigeert gestuurd, zodat spraak in de eigen taal en het eigen schrift wordt geschreven, ze beperken de toetsenbordtaal die **Dicteren** herkent (zie [](#typing-dictation)), met twee of meer gekozen herkent Whisper welke ervan wordt gesproken (zie [](#typing-whisper-models)), en op Android 14 en hoger wisselt Google-spraakherkenning op het apparaat tijdens het spreken tussen de talen die een taalpakket hebben, zodat je ze in één dictaat kunt mengen. Standaard geen: de taal wordt herkend. Als Rambler een van de gekozen talen niet ondersteunt, herkent het de taal zelf. Spraakopdrachten gebruiken deze instelling niet.

Als de service niet binnen 20 seconden reageert (60 seconden voor AI op het apparaat), of tekst teruggeeft die veel langer is dan de spraak, typt SandFly de tekst zoals herkend. Het uitvoeren van **Dicteren** voordat de service reageert, doet meteen hetzelfde.

#### Andere instellingen voor dicteren {#typing-dictation-settings}

In **Typen** > **Dicteren**:

- **Automatische interpunctie**: Google-spraakherkenning voegt interpunctie en hoofdletters toe. Standaard aan. Getoond op Android 13 of hoger met Google-spraakherkenning geïnstalleerd.
- **Aanstootgevende woorden blokkeren**: Google-spraakherkenning maskeert aanstootgevende woorden. Standaard aan. Getoond bij **Automatische interpunctie**.
- **Automatisch stoppen na stilte**: stopt de opname na 1, 2, 3, 5, 10, 15 of 30 seconden, of 1 minuut, zonder spraak. De standaardwaarde is **Uit**.
- **Gedicteerde tekst uitspreken**: leest de tekst voor nadat SandFly deze typt, behalve in wachtwoordvelden. Standaard aan.
- **Herkenningsmodellen geladen houden**: hoelang een Whisper-, GigaAM- of Parakeet-model en het AI-model op het apparaat in het geheugen blijven na gebruik: **Na gebruik uitladen** (de standaardwaarde), 5, 15 of 30 minuten, of **Totdat SandFly stopt**. Een geladen model start sneller en gebruikt geheugen.
- **Downloadserver voor modellen**: waar modellen worden gedownload vandaan, **Hugging Face** (de standaardwaarde) of **hf-mirror.com**.

### Handschrifttoetsenbord {#typing-handwriting}

SandFly-handschrift is een toetsenbord dat typt wat je met één vinger op het scherm schrijft. Dit is beschikbaar op telefoons en tablets met Android 11 of hoger. Het toetsenbord vult het scherm, en terwijl SandFly aan staat, gaan aanrakingen erop rechtstreeks erheen in plaats van via aanraakverkenning.

#### Zet het handschrifttoetsenbord aan {#typing-handwriting-turn-on}

1. Ga naar **Typen** > **Handschrifttoetsenbord**. De toetsenbordinstellingen van Android openen.
2. Zet **SandFly handschrift** aan.
3. Kies in een tekstveld **SandFly handschrift** als toetsenbord, bijvoorbeeld met de opdracht **Toetsenbord wisselen** of de toetsenbordwisselaar van Android.

De eerste keer dat het toetsenbord opent, doorloopt een tutorial het schrijven van een letter, een woord en elk gebaar, en gaat verder wanneer je elke stap doet. Er wordt niets in het veld getypt tijdens de tutorial. Om deze vroeg te beëindigen, swipe je met drie vingers omlaag. Om de tutorial opnieuw te openen, tik je met drie vingers.

Handschrift wordt op de telefoon herkend door Google ML Kit, in de taal van de telefoon. De eerste keer toont SandFly een dialoogvenster om het herkenningsmodel te downloaden, ongeveer 20 MB, en kondigt aan wanneer het is gedownload.

#### Schrijf met het handschrifttoetsenbord {#typing-handwriting-write}

Schrijf een letter, meerdere letters of een heel woord ergens op het scherm. Streken die binnen de wachttijd op elkaar volgen, zijn één stuk schrift, dat daarna wordt getypt en voorgelezen. Puntjes, zoals op een i, tellen als streken.

**Typen** > **Wachttijd na schrijven** bepaalt de wachttijd, van 0,2 tot 1 seconde; de standaardwaarde is 0,6 seconden. Een kortere wachttijd typt sneller, maar elke streek van een letter met meerdere streken, zoals H, moet erbinnen beginnen. De instelling geldt ook voor de opdrachten **Letter van een leesinstelling schrijven** en **Schrijf de naam van een app om deze te openen**. Zie [](#commands).

Eén vinger schrijft. Gebaren met twee tot vier vingers voeren acties uit. Dit zijn de standaardgebaren; om ze te wijzigen, zie [](#typing-handwriting-gestures).

| Gebaar | Actie |
| --- | --- |
| Tweevingerswipe naar rechts | Typ een spatie |
| Tweevingerswipe naar links | Verwijder het teken voor de cursor |
| Tweevingerswipe omlaag | Nieuwe regel, of de actie van het veld, zoals Verzenden, Zoeken of Klaar |
| Tweevingerswipe omhoog | Vervang het laatste geschreven stuk door de volgende lezing van dezelfde lengte, zoals "h" voor "H" |
| Tweevingertik | Lees de tekst voor de cursor voor |
| Drievingerswipe omlaag | Verberg het toetsenbord |
| Drievingerswipe naar rechts of links | Verander naar het volgende of vorige toetsenbord (Android 9 en hoger) |
| Drievingertik | Open de tutorial |

**Typen** > **Toetsenbordecho** > **Handschrifttoetsenbord** bepaalt wat het toetsenbord voorleest terwijl je typt: elk stuk schrift, elk woord wanneer een spatie of nieuwe regel het afsluit, beide, of niets. Verwijderde tekens en de lezingen die het laatste geschreven stuk vervangen, worden altijd voorgelezen, wat de echo ook is. In tekstvelden van SandFly wordt de tekst voor de cursor niet voorgelezen, en een verwijdering wordt alleen voorgelezen als "Verwijderd".

Terwijl het handschrifttoetsenbord wordt getoond, werken alleen opdrachten die geen venster openen, zoals navigatie en leesinstellingen, ook wanneer gebaren van het handschrifttoetsenbord ze uitvoeren.

#### Wijzig de gebaren van het handschrifttoetsenbord {#typing-handwriting-gestures}

**Typen** > **Gebaren van handschrifttoetsenbord** bepaalt wat elk gebaar uitvoert: een tik, dubbeltik of drievoudige tik, of een swipe omhoog, omlaag, naar links of naar rechts, met twee, drie of vier vingers. Kies een actie van het toetsenbord, of **SandFly-commando**, en dan een opdracht in de lijsten met SandFly-opdrachten. Gebaren die niet in de tabel hierboven staan, hebben standaard **Geen actie**. Het toetsenbord leest de gebaren wanneer het opent.

Wanneer een dubbeltik of drievoudige tik een actie heeft, wacht een tik met evenveel vingers op de volgende tik voordat de actie wordt uitgevoerd.

De acties zijn:

- **Spatie typen**, **Teken voor de cursor verwijderen**, **Nieuwe regel of veldactie** en **Volgende lezing van het laatst geschrevene**.
- **Tekst voor de cursor voorlezen** en **Alle tekst voorlezen**.
- **Naar volgend teken**, **Naar vorig teken**, **Naar volgend woord**, **Naar vorig woord**, **Naar volgende zin**, **Naar vorige zin**, **Naar volgende alinea** en **Naar vorige alinea**. SandFly leest het gepasseerde teken, woord, de gepasseerde zin of alinea voor, of "Begin van het veld" of "Einde van het veld". Een alinea eindigt bij een regeleinde.
- **Naar begin van de tekst** en **Naar einde van de tekst**.
- **Selectiemodus aan- of uitzetten**. Terwijl de selectiemodus aan staat, selecteren cursorbewegingen tekst, en leest SandFly de geselecteerde of gedeselecteerde tekst voor. Typen, verwijderen, knippen, kopiëren en plakken zetten de selectiemodus uit.
- **Alles selecteren**, dat ook de selectiemodus aanzet, **Knippen**, **Kopiëren**, **Plakken** en **Alles selecteren en verwijderen**. Knippen en kopiëren zetten de tekst in de klembordgeschiedenis. Zie [](#typing-clipboard-history).
- **Tutorial openen**, **Toetsenbord verbergen**, **Volgend toetsenbord** en **Vorig toetsenbord**.

Een gebaar met een SandFly-opdracht voert deze uit zoals een SandFly-gebaar dat doet, als de opdracht geen venster opent. De opdrachten van leesinstellingen werken op het tekstveld, zoals bij andere toetsenborden: geef bijvoorbeeld twee gebaren **Leesinstellingen lager of vooruit verplaatsen** en **Leesinstellingen hoger of achteruit verplaatsen** om per teken, woord, regel of alinea te bewegen, en kies de leesinstelling met **Volgende leesinstelling** en **Vorige leesinstelling**. Een opdracht kan ook een gebaar van het handschrifttoetsenbord krijgen in **Commando's** > een opdracht > **Gebaren van handschrifttoetsenbord**. Zie [](#commands).

De tutorial leert de standaardgebaren. In tekstvelden van SandFly werken van de acties alleen **Alles selecteren**, **Knippen**, **Kopiëren**, **Plakken** en **Alles selecteren en verwijderen**, en wordt niets voorgelezen.

### Fysieke toetsenborden {#typing-physical-keyboard}

Terwijl een fysiek toetsenbord is verbonden, heeft de groep **Fysiek toetsenbord** van **Typen** **Lettertoetsen drukken op knoppen van het numerieke toetsenblok**, **Enter verstuurt berichten**, **SandFly-toetsenbord**, **Invoer bij ingedrukte toets**, **Tekens bij twee keer drukken**, **Twee keer spatie typt een punt**, **Braille-invoer**, **Indrukken van brailletoetsen**, **Brailletoetsen**, **UEB-verkortingen**, **Afkortingen**, **Autocorrectie**, **Woordsuggesties**, **Suggesties voor volgend woord**, **Suggestie uitspreken**, **Enter typt de uitgesproken suggestie**, **Taal van de woordenlijst**, **Toetsenbordtalen**, **Geleerde woorden verwijderen**, **Wachtwoordtekens uitspreken** en **Android-instellingen voor fysiek toetsenbord**. Deze instellingen worden beschreven in [](#keyboards).

De groep **Spelling** van **Typen** heeft **Spellingcontrole**, **Taal van spellingcontrole**, en **Woordenboek downloaden** of **Woordenboek verwijderen**, voor het SandFly-toetsenbord, proeflezen, het brailletoetsenbord en het handschrifttoetsenbord, met of zonder fysiek toetsenbord. Ze worden beschreven in [](#keyboards-word-suggestions).
