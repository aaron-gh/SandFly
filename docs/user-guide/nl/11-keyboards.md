## Fysieke toetsenborden {#keyboards}

Je kunt SandFly gebruiken met een Bluetooth- of USB-toetsenbord, of met het ingebouwde toetsenbord van een toetsenbordtelefoon. SandFly voert opdrachten uit via sneltoetsen, beweegt met de pijltoetsen en losse letters waar je keymap die gebruikt, en kan toetsen aan de app die je gebruikt laten. Dit hoofdstuk beschrijft **Sneltoetsen** in Instellingen voor SandFly en de instellingen voor het fysieke toetsenbord in **Typen**. Zie [](#appendix-keyboard-shortcuts) voor de standaardsneltoets van elke opdracht.

Wil je de sneltoetsen stap voor stap leren, gebruik dan de toetsenbordtutorial. Zie [](#getting-started).

### De SandFly-toets {#keyboards-sandfly-key}

De meeste sneltoetsen gebruiken de SandFly-toets samen met andere toetsen, zoals SandFly-toets + Pijl-rechts om naar het volgende item te gaan. De SandFly-toets is een toets, of twee toetsen die je samen ingedrukt houdt, die je voor elke keymap kiest. Dit kan een van deze toetsen zijn, afhankelijk van de keymap:

- **Meta**: de Windows-toets, naast de linker Alt-toets. Op Apple-toetsenborden de Command-toets.
- **Alt**
- **Ctrl + Alt**: beide toetsen samen ingedrukt houden.
- **Ctrl + Meta**: beide toetsen samen ingedrukt houden.
- **Ctrl**
- **Invoegen**: op de meeste toetsenborden, in de groep van zes toetsen boven de pijltoetsen.
- **Insert op numeriek toetsenblok**: de 0-toets van het numerieke toetsenblok, met Num Lock uit.
- **Sym**, **Rechter Alt**, **Rechter Shift** en **Fn**: toetsen van toetsenbordtelefoons. Zie [](#keyboards-phones).

Insert, Numpad Insert, Sym, Right Alt, Right Shift en Fn zijn toetsen die Android niet als aanpassingstoetsen behandelt. SandFly neemt ze over zolang ze ingedrukt zijn, en ze bereiken de app niet.

Met Meta als SandFly-toets opent eenmaal op Meta drukken de lijst met alle apps, zoals Android dat doet. Twee keer snel op de SandFly-toets drukken zet de browsemodus aan of uit in keymaps waar dat de sneltoets daarvoor is. Zie [](#keyboards-browse-mode).

Zie [](#keyboards-choose-sandfly-key) om de SandFly-toets te kiezen.

### Keymaps {#keyboards-keymaps}

Een keymap is een verzameling sneltoetsen. SandFly heeft deze keymaps:

- **SandFly-keymap**: de standaardkeymap. De SandFly-toets is Meta, Insert of Numpad Insert, standaard Meta.
- **VoiceOver-keymap**: de toetsenbordopdrachten van VoiceOver op iPhone, met de SandFly-toets als VO-toets. De SandFly-toets is Ctrl + Alt, Insert of Numpad Insert, standaard Ctrl + Alt. Meta neemt de plaats van Command in. In de browsemodus bewegen losse toetsen zoals Quick Nav met één toets dat doet in VoiceOver.
- **NVDA-keymap**: de laptopindeling van NVDA, waarvoor geen numeriek toetsenblok nodig is, met de SandFly-toets als NVDA-toets. De SandFly-toets is Insert, Numpad Insert of Meta, standaard Insert.
- **JAWS-keymap**: de desktoptoetsaanslagen van JAWS, met de laptoptoetsen van JAWS voor klikken en cursors, met de SandFly-toets als JAWS-toets. De SandFly-toets is Insert, Numpad Insert of Meta, standaard Insert.
- **Orca-keymap**: de laptopindeling van Orca, met de SandFly-toets als Orca-aanpassingstoets. De SandFly-toets is Insert, Numpad Insert, Meta of Alt, standaard Insert.
- **Keymap voor toetsenbordtelefoons**, **Enkeltoets-keymap voor toetsenbordtelefoons** en **Eenhandige keymap voor toetsenbordtelefoons**: voor telefoons met een ingebouwd toetsenbord zonder Ctrl, Meta of pijltoetsen. Zie [](#keyboards-phones).
- **BlackBerry-keymap**: toetsen die lijken op die van de BlackBerry 10 Screen Reader, voor toetsenbordtelefoons. De BlackBerry-modus kiest deze keymap op toetsenbordtelefoons. Zie [](#keyboards-phones) en [](#profiles-blackberry-mode).
- Keymaps die je zelf maakt. Zie [](#keyboards-custom-keymaps).

In de NVDA-, JAWS- en Orca-keymaps bewegen de pijltoetsen en Tab zonder de SandFly-toets, zoals op een computer. Zie [](#keyboards-desktop). Hoe de toetsen van elke keymap werken, stel je in bij **Gedrag van keymap**, dat elke keymap heeft. Zie [](#keyboards-keymap-behavior).

Op een toetsenbordtelefoon is de toetsenbordtelefoon-keymap de standaardkeymap. SandFly schakelt een toetsenbordtelefoon eenmalig van de SandFly-keymap naar de toetsenbordtelefoon-keymap, de eerste keer dat het erop start.

#### Een keymap kiezen {#keyboards-choose-keymap}

1. Open **Sneltoetsen** in Instellingen voor SandFly.
2. Selecteer **Een keymap kiezen**.
3. Kies een keymap.

SandFly kondigt de keymap aan die nu actief is. Elke keymap behoudt zijn eigen sneltoetsen, zijn eigen SandFly-toets, zijn eigen instellingen in **Gedrag van keymap** en zijn eigen instellingen voor navigatie met pijltoetsen, zodat het wijzigen van een keymap geen andere keymap verandert.

#### De SandFly-toets kiezen {#keyboards-choose-sandfly-key}

1. Open **Sneltoetsen** in Instellingen voor SandFly.
2. Selecteer **SandFly-toets kiezen**.
3. Kies een toets.

**SandFly-toets kiezen** stelt de SandFly-toets in van de keymap die in gebruik is. De lijst toont alleen de toetsen die elke standaardsneltoets van de keymap behouden; een keymap die je zelf maakt biedt elke SandFly-toets aan. Elke standaardsneltoets behoudt zijn toetsen, met de nieuwe SandFly-toets in plaats van de oude. Sneltoetsen die je hebt gewijzigd, worden afzonderlijk bewaard voor elke SandFly-toets van een keymap.

#### Eigen keymaps {#keyboards-custom-keymaps}

Je kunt eigen keymaps maken. Een nieuwe keymap begint als een kopie van de keymap die in gebruik is, met zijn sneltoetsen, zijn SandFly-toets en zijn instellingen in **Gedrag van keymap**, zoals pijltoetsen die bewegen zoals in de NVDA-keymap.

Een keymap maken:

1. Kies de keymap die je wilt kopiëren. Zie [](#keyboards-choose-keymap).
2. Selecteer **Nieuwe keymap** in **Sneltoetsen**.
3. Voer een naam in, of laat het veld leeg om de weergegeven naam te gebruiken, zoals "Kopie van NVDA-keymap".
4. Selecteer **OK**.

De nieuwe keymap is dan in gebruik. In een keymap die gekopieerd is van de SandFly- of VoiceOver-keymap is **Toetsen zonder de SandFly-toets** ingesteld op **Buiten tekstvelden die worden bewerkt**: sneltoetsen zonder de SandFly-toets werken overal, behalve in een tekstveld dat wordt bewerkt, waar de toetsen naar het tekstveld gaan, en zulke sneltoetsen met Ctrl of Alt werken ook in tekstvelden. Aanpassingstoetsen die los worden ingedrukt, gaan naar de app, behalve Ctrl; zie [](#keyboards-ctrl-in-apps).

Terwijl een keymap die je zelf hebt gemaakt in gebruik is, heeft **Sneltoetsen** ook:

- **Keymap hernoemen**: wijzigt de naam.
- **Keymap verwijderen**: verwijdert de keymap, nadat je dit bevestigt. De standaardkeymap is dan in gebruik.

#### Keymaps exporteren en importeren {#keyboards-keymap-files}

- **Exporteren naar bestand**: slaat de keymap die in gebruik is, met zijn sneltoetsen en SandFly-toets, op in een bestand dat je kiest.
- **Importeren uit bestand**: voegt een keymap toe vanuit een bestand.
- **Uploaden naar de SandFly-directory**: uploadt de keymap die in gebruik is, met de macro's die de sneltoetsen ervan uitvoeren.
- **SandFly-directory**: keymaps die SandFly-gebruikers hebben geüpload.

Deze zijn niet beschikbaar op smartwatches. Zie [](#profiles-item-directory) voor uploaden en installeren. Zie [](#api-item-files) voor de bestandsindeling.

#### Een keymap resetten {#keyboards-reset-keymap}

**De keymap resetten** geeft elke sneltoets van de keymap die in gebruik is weer zijn standaardtoetsen, elke pijltoets zijn standaardopdracht en elke instelling in **Gedrag van keymap** de waarde **Standaard**. SandFly vraagt je eerst om dit te bevestigen. Je kunt een reset niet ongedaan maken.

### Het scherm Sneltoetsen {#keyboards-settings}

**Sneltoetsen** in Instellingen voor SandFly heeft:

- **Zoeken**: een veld dat bovenaan blijft terwijl de lijst scrolt. Terwijl je typt, toont het in plaats van de lijst van het scherm de opdrachten en pijltoetsen met elk getypt woord in hun naam of hun toetsen, en zegt SandFly hoeveel het er heeft gevonden. Als je er een kiest, opent de sneltoets ervan. Maak het veld leeg om de lijst van het scherm weer te zien. Zie [](#getting-started-search).
- **Keymap**: **Een keymap kiezen**, **SandFly-toets kiezen**, **De keymap resetten**, **Sneltoetsen van het systeem bekijken**, **Nieuwe keymap**, **Exporteren naar bestand**, **Uploaden naar de SandFly-directory**, **SandFly-directory**, **Importeren uit bestand**, en voor keymaps die je zelf hebt gemaakt, **Keymap hernoemen** en **Keymap verwijderen**. **Sneltoetsen van het systeem bekijken** opent de lijst met de sneltoetsen van Android en van de app die in gebruik is.
- **Sneltoetsen in apps**: sneltoetsen die andere opdrachten uitvoeren in één app. Zie [](#keyboards-app-shortcuts).
- **Ctrl in apps**: de apps die Ctrl krijgen. Zie [](#keyboards-ctrl-in-apps).
- **Toetsenbordinvoer naar apps**: de apps die vragen om toetsen over te nemen. Zie [](#keyboards-apps-take-keys).
- **Toetsenbordoefening**: zet de toetsenbordoefening aan. Zie [](#keyboards-practice).
- **Gedrag van keymap**: hoe de toetsen van de keymap die in gebruik is werken, en **Standaarden voor alle keymaps**. Zie [](#keyboards-keymap-behavior).
- **Navigatie met pijltoetsen**: de schakelaar en de opdracht van elke pijltoets. Zie [](#keyboards-arrow-keys).
- **Snel zoeken**: **Toets voor snel zoeken** en **Rondgaan**. Zie [](#keyboards-fast-search).
- De opdrachten, per categorie, elk met de bijbehorende sneltoets. Elke categorie gaat open en dicht. Een opdracht waarvan de sneltoets alleen in de browsemodus werkt, heeft "in de browsemodus" na de naam, zoals "Naar volgende kop gaan in de browsemodus".

Je kunt sneltoetsen alleen wijzigen en de keymap alleen resetten terwijl SandFly aanstaat.

Je kunt de sneltoets van een opdracht ook bekijken en wijzigen op het scherm van de opdracht in **Commando's**. Zie [](#commands).

### Gedrag van keymap {#keyboards-keymap-behavior}

Elke keymap, ingebouwd of zelf gemaakt, heeft dezelfde instellingen in **Sneltoetsen** > **Gedrag van keymap**. Ze gelden voor de keymap die in gebruik is:

- **Bewerken van tekstvelden starten**: wanneer een tekstveld dat je met het toetsenbord bereikt getypte tekst en de pijltoetsen krijgt. Zie [](#keyboards-text-field-editing).
- **Toetsen zonder de SandFly-toets**: waar sneltoetsen zonder de SandFly-toets werken.
  - **Alleen in browsemodus**: zoals in de SandFly- en VoiceOver-keymaps.
  - **Buiten tekstvelden die worden bewerkt**: overal behalve in een tekstveld dat wordt bewerkt. Sneltoetsen met Ctrl of Alt werken ook in tekstvelden. Zoals in keymaps die gekopieerd zijn van de SandFly- en VoiceOver-keymaps.
  - **Desktopnavigatie**: zoals in de NVDA-, JAWS- en Orca-keymaps. Zie [](#keyboards-desktop).
  - **Toetsen van toetsenbordtelefoon**: zoals in de keymaps voor toetsenbordtelefoons en de BlackBerry-keymap. Zie [](#keyboards-phones).
- **Sneltoetsen van twee toetsen na elkaar**: of de SandFly-toets + R of + O een sneltoets van twee toetsen start. Zie [](#keyboards-sequences). Aan in de SandFly- en VoiceOver-keymaps. Als je dit aanzet in een keymap waarin de SandFly-toets + R of + O een sneltoets heeft, noemt SandFly de opdrachten die deze toetsen verliezen en vraagt het je om te bevestigen.
- **Dubbel drukken en vastgehouden toetsen**: of sneltoetsen toetsen kunnen zijn die twee keer worden ingedrukt, toetsen die worden vastgehouden en aanpassingstoetsen die los worden ingedrukt. Zie [](#keyboards-presses). Aan in de keymaps voor toetsenbordtelefoons en de BlackBerry-keymap.
- **Standaarden voor alle keymaps**: dezelfde instellingen, die elke keymap overneemt waar de instelling **Standaard** is.

Elke instelling van een keymap is **Standaard** totdat je een waarde kiest. **Standaard** neemt de waarde over die in **Standaarden voor alle keymaps** is gekozen. Waar dat **Standaard van elke keymap** is, houdt elke keymap de waarde die hij zonder wijzigingen heeft, getoond na **Standaard**, zoals "Standaard (Bij bereiken)". Wil je bijvoorbeeld dat tekstvelden in elke keymap pas bij activeren in bewerking gaan, stel dan **Standaarden voor alle keymaps** > **Bewerken van tekstvelden starten** in op **Bij activeren**. Een keymap waarvoor je zelf een waarde hebt gekozen, houdt die.

In elke keymap kan een sneltoets uit willekeurige toetsen bestaan, met of zonder de SandFly-toets. **Toetsen zonder de SandFly-toets** bepaalt waar sneltoetsen zonder de SandFly-toets werken.

#### Bewerken van tekstvelden starten {#keyboards-text-field-editing}

**Bewerken van tekstvelden starten** heeft deze waarden:

- **Bij bereiken**: als je de SandFly-focus met het toetsenbord naar een tekstveld verplaatst, krijgt het invoerfocus, zodat je er meteen in kunt typen, en gaan de pijltoetsen ernaartoe. In webinhoud gaat de browsemodus uit terwijl **Navigatie** > **Slimme browsemodus** aanstaat. Dit is de standaard van de SandFly-, VoiceOver-, NVDA-, JAWS- en Orca-keymaps. Terwijl navigatie met pijltoetsen aanstaat, werkt het als **Bij activeren**.
- **Bij Tab of activeren**: de pijltoetsen, de letters van de browsemodus, zoals E voor het volgende invoerveld, en andere verplaatsingen lezen een tekstveld voor zonder het invoerfocus te geven, en gaan erlangs verder. Tab en Shift + Tab geven, waar het sneltoetsen zijn, het tekstveld dat ze bereiken invoerfocus, en het bewerken start, zoals in NVDA. Dit is de standaard van een keymap waarin Pijl-rechts of Pijl-links alleen, zonder de SandFly-toets, naar het volgende of vorige item gaat.
- **Bij activeren**: verplaatsingen, ook Tab en Shift + Tab, lezen een tekstveld voor en gaan erlangs verder. Dit is de standaard van de keymaps voor toetsenbordtelefoons en de BlackBerry-keymap.

Met **Bij Tab of activeren** en **Bij activeren**:

- Een tekstveld waarnaar de SandFly-focus is verplaatst, wordt voorgelezen, en de pijltoetsen en letters gaan erlangs verder, ook waar de app het al invoerfocus heeft gegeven.
- Enter, of **Activeren**, op dat tekstveld start het bewerken en zet de browsemodus uit. Erin typen start het bewerken ook.
- In webinhoud stopt Escape in het tekstveld dat wordt bewerkt het bewerken: de browsemodus gaat aan, de SandFly-focus blijft op het veld en de toetsen bewegen vanaf daar. Waar het veld een lijst toont, zoals suggesties, gaat Escape naar de pagina, die de lijst sluit; de volgende Escape stopt het bewerken.

Waar Tab en Shift + Tab sneltoetsen zijn, zoals bij **Desktopnavigatie**, starten ze vanaf de SandFly-focus als het invoerfocus ergens anders is. Als in webinhoud de SandFly-focus en het invoerfocus op hetzelfde item staan, gaan Tab en Shift + Tab naar de pagina, die het invoerfocus in zijn eigen tabvolgorde verplaatst. Na het laatste item van een webpagina gaat Tab naar de bedieningselementen van de browser en daarna naar het begin van de pagina. Als je een tekstveld met Tab verlaat, gaat de browsemodus in webinhoud weer aan bij het volgende item, terwijl **Slimme browsemodus** aanstaat. Waar Tab geen sneltoets is, gaat Tab naar de app, die het invoerfocus verplaatst, en het tekstveld dat Tab bereikt wordt bewerkt.

Bedieningselementen waarbinnen toetsen bewegen, zoals een schuifregelaar, en in webinhoud een groep keuzerondjes, tabbladlijst, keuzelijst, menu, boomstructuur, raster, combinatievak of draaiknop, krijgen de pijltoetsen, Home, End, Page Up en Page Down terwijl je ermee werkt: nadat je ze activeert, met Enter, Spatie of **Activeren**, of ze met Tab bereikt waar Tab het bewerken van tekstvelden start. Als je de SandFly-focus verplaatst, eindigt de interactie. In webinhoud beëindigt Escape de interactie ook en zet het de browsemodus aan, tenzij het bedieningselement is uitgevouwen, zoals een geopend combinatievak, waar Escape naar de pagina gaat.

### Een sneltoets wijzigen {#keyboards-change-shortcut}

1. Open **Sneltoetsen** in Instellingen voor SandFly.
2. Open de categorie van de opdracht, of typ de naam in het veld **Zoeken**.
3. Selecteer de opdracht.
4. Druk op de nieuwe toetsen.
5. Druk op Enter, of selecteer **Opslaan**.

In het dialoogvenster:

- Backspace wist de sneltoets, zodat de opdracht er geen heeft. **Wissen** doet hetzelfde.
- Ctrl + Backspace stelt de standaardsneltoets weer in, in keymaps waarin **Sneltoetsen van twee toetsen na elkaar** aanstaat.
- Escape, of **Annuleren**, sluit het dialoogvenster zonder wijziging.
- **Enter, Backspace en Escape opnemen**, uit elke keer dat het dialoogvenster opent: terwijl dit aanstaat, worden deze toetsen opgenomen als deel van de sneltoets, alleen of met andere toetsen, zoals Enter alleen in een keymap die je zelf hebt gemaakt, of Ctrl + Backspace. Selecteer dan **Opslaan**, **Wissen** of **Annuleren**, of druk op Terug om het dialoogvenster te sluiten.

Als een andere opdracht deze toetsen al heeft, toont SandFly "Op dit moment toegewezen aan" en de naam van die opdracht. Als je opslaat, vraagt het dialoogvenster **Toets is al in gebruik** of je de toetsen van die opdracht wilt overnemen; selecteer **OK** om ze toe te wijzen aan de opdracht die je wijzigt.

De sneltoets voor **Browsemodus aan- of uitzetten** kan ook de SandFly-toets twee keer indrukken zijn: druk er twee keer binnen een halve seconde op. Ctrl + Alt en Ctrl + Meta kunnen niet twee keer worden ingedrukt.

#### Sneltoetsen van twee toetsen na elkaar {#keyboards-sequences}

In keymaps waarin **Gedrag van keymap** > **Sneltoetsen van twee toetsen na elkaar** aanstaat, standaard de SandFly- en VoiceOver-keymap, kan een sneltoets de SandFly-toets + R of de SandFly-toets + O zijn, gevolgd door een derde toets, zoals SandFly-toets + O, dan H. Druk de derde toets binnen 3 seconden in, met of zonder de SandFly-toets. De derde toets kan geen Escape, Backspace, Enter of aanpassingstoets zijn.

Om zo'n sneltoets vast te leggen, druk je op SandFly-toets + R of SandFly-toets + O, en dan de derde toets.

#### Sneltoetsen die alleen tijdens bewerken werken {#keyboards-while-editing}

Selecteer **Alleen tijdens bewerken** in het sneltoetsdialoogvenster voor een sneltoets die alleen werkt terwijl een tekstveld wordt bewerkt. Zo'n sneltoets wordt zonder de SandFly-toets ingedrukt, en SandFly neemt de toetsen over van het tekstveld. Buiten tekstvelden werken de toetsen zoals ze zonder de sneltoets zouden werken. De sneltoets wordt getoond met "tijdens bewerken" na de toetsen, zoals "Alt + spatie tijdens bewerken".

#### Sneltoetsen die alleen in de browsemodus werken {#keyboards-in-browse-mode}

Selecteer in keymaps waarin **Gedrag van keymap** > **Toetsen zonder de SandFly-toets** niet **Alleen in browsemodus** is, **Alleen in browsemodus** in het sneltoetsdialoogvenster voor een sneltoets die alleen in de browsemodus werkt. Zo'n sneltoets is een toets die zonder de SandFly-toets wordt ingedrukt, één keer of vastgehouden. In de browsemodus gaat deze sneltoets voor een sneltoets met dezelfde toetsen zonder **Alleen in browsemodus**, die dan met de SandFly-toets en die toetsen wordt uitgevoerd. Buiten de browsemodus werken de toetsen zoals ze zonder de sneltoets zouden werken. De sneltoets wordt getoond met "in browsemodus" na de toetsen, zoals "B in browsemodus" of "B ingedrukt gehouden in browsemodus".

#### Dubbel drukken en vastgehouden toetsen {#keyboards-presses}

In keymaps waarin **Gedrag van keymap** > **Dubbel drukken en vastgehouden toetsen** aanstaat, standaard de keymaps voor toetsenbordtelefoons en de BlackBerry-keymap, kan een sneltoets ook zijn:

- Een aanpassingstoets die los wordt ingedrukt, zoals Sym alleen of Shift + Sym. Zo'n druk bereikt de app, tenzij er een sneltoets voor is.
- Een toets, of aanpassingstoetsen, die snel twee keer worden ingedrukt, zoals Alt twee keer. De eerste druk gaat zoals gewoonlijk naar de app; de tweede voert de sneltoets uit.
- Aanpassingstoetsen die los een halve seconde worden vastgehouden, zoals Alt + Shift vasthouden.
- Een andere toets die wordt vastgehouden, zoals K vasthouden. Terwijl je typt, typen vastgehouden toetsen zoals gewoonlijk.

Om deze vast te leggen, druk je de toetsen op dezelfde manier in het sneltoetsdialoogvenster. In deze keymaps legt het dialoogvenster geen sneltoetsen van twee toetsen na elkaar vast, en slaat eenmaal op Enter drukken de sneltoets na een moment op; twee keer op Enter drukken legt Enter twee keer vast. Backspace wist de sneltoets. Met **Enter, Backspace en Escape opnemen** aan worden Enter en Backspace vastgelegd zoals andere toetsen.

### Sneltoetsen in apps {#keyboards-app-shortcuts}

**Sneltoetsen** > **Sneltoetsen in apps** stelt sneltoetsen in voor één app. Deze gaan voor de sneltoetsen van de keymap terwijl de app wordt weergegeven. Een sneltoets die in een app is ingesteld op **Niet toegewezen** laat de toetsen aan de app.

1. Selecteer **Sneltoetsen in apps** in **Sneltoetsen**.
2. Selecteer **App toevoegen** en kies de app.
3. Selecteer **Sneltoets toevoegen** onder **Sneltoetsen**, druk op de toetsen en selecteer **Opslaan**.
4. Kies een categorie en dan een opdracht, of kies **Niet toegewezen**.

**Sneltoets toevoegen** is alleen beschikbaar terwijl SandFly aanstaat. Selecteer een sneltoets voor **Opdracht kiezen** of **Verwijderen**. **App verwijderen** verwijdert de gebaren en sneltoetsen van de app, nadat je dit bevestigt als het er meer dan één zijn.

Hetzelfde scherm heeft de gebaren van elke app. Zie [](#gestures) voor gebaren in apps.

**Uploaden naar de SandFly-directory** op het scherm van een app uploadt de gebaren en sneltoetsen ervan, met de macro's die ze uitvoeren, en **SandFly-directory** toont de gebaren en sneltoetsen die SandFly-gebruikers hebben geüpload. Zie [](#profiles-item-directory).

### Een sneltoets vinden {#keyboards-shortcut-list}

**Lijst met sneltoetsen tonen** opent een doorzoekbare lijst met elke opdracht en de bijbehorende sneltoets. De standaardsneltoets is SandFly-toets + Shift + / in de SandFly-, VoiceOver-, NVDA-, JAWS- en Orca-keymap, SandFly-toets + Q in de keymap voor toetsenbordtelefoons en de BlackBerry-keymap, en Q in de enkeltoets-keymap en de eenhandige keymap voor toetsenbordtelefoons.

Het veld **Zoeken** van **Sneltoetsen** vindt een opdracht op naam of op toetsen in de instellingen. Zie [](#appendix-keyboard-shortcuts) voor de standaardsneltoetsen van elke keymap.

### Een app openen door de naam te typen {#keyboards-app-search}

**App openen door de naam te typen op het toetsenbord**, in de groep **Systeemacties** van **Commando's**, opent het zoeken naar apps bovenaan het scherm. Deze opdracht heeft geen standaardsneltoets. Zie [](#keyboards-change-shortcut) om er een toe te wijzen.

Typ het begin van de naam van een app. SandFly kondigt elke letter aan en de eerste app waarvan de naam, of een woord daarvan, met de letters begint, zoals "Agenda, 1 van 3". Hoofdletters, spaties en accenten tellen niet mee. Een letter die bij geen enkele app past, vervalt, en SandFly kondigt "Geen apps" aan.

- Druk op Pijl-omlaag of Pijl-omhoog voor de volgende of vorige app.
- Druk op Backspace om de laatste letter te verwijderen.
- Druk op Enter om de app te openen.
- Druk op Escape om het zoeken naar apps te sluiten. SandFly kondigt "App zoeken gesloten" aan.

Terwijl het zoeken naar apps open is, bereiken toetsen de app op het scherm niet. Toetsen die je met de SandFly-toets, Ctrl, Meta of de linker Alt indrukt, voeren hun sneltoetsen uit. Het zoeken naar apps sluit als je het scherm aanraakt, als een andere app opent en als het scherm uitgaat.

Zie [](#braille-commands-apps) voor het zoeken naar apps in braille.

Om een spraakopdracht op het toetsenbord te typen, zie [](#voice-commands-typed).

### Toetsenbordoefening {#keyboards-practice}

Terwijl de toetsenbordoefening aanstaat, zegt SandFly elke toets die je indrukt en de opdracht die de toets uitvoert, en voert niets uit. Toetsen bereiken de apps niet. Gebruik dit om de toetsen van een toetsenbord en de sneltoetsen van je keymap te leren.

Toetsen worden genoemd in de taal van SandFly, zoals Spatie, Zoeken en Punt. De namen van de toetsen in de lijst met sneltoetsen zijn hetzelfde. Letters, cijfers en functietoetsen worden genoemd zoals op het toetsenbord. Een toets zonder naam in SandFly wordt genoemd met zijn naam in Android, in het Engels.

- Toetsen worden genoemd zoals de lijst met sneltoetsen ze noemt, gevolgd door de opdracht, zoals "Rechter Shift + W, Venstertitel voorlezen". Toetsen zonder opdracht worden alleen genoemd.
- Een aanpassingstoets wordt genoemd als je deze indrukt, met de opdracht van de los ingedrukte aanpassingstoetsen. De los ingedrukte SandFly-toets wordt ook genoemd als SandFly-toets, zoals "Rechter Shift, SandFly-toets, Volgend item".
- Twee keer ingedrukte toetsen, vastgehouden toetsen en de tweede toets van een sneltoets van twee toetsen na elkaar worden met de opdracht genoemd, zoals "Alt twee keer" of "Alt + Shift ingedrukt gehouden".
- Terwijl navigatie met pijltoetsen aanstaat, worden de pijltoetsen genoemd met de opdrachten voor navigatie met pijltoetsen.
- Een vastgehouden toets wordt één keer genoemd.

Om de toetsenbordoefening aan te zetten, selecteer je **Sneltoetsen** > **Toetsenbordoefening** of **Hulp en feedback** > **Toetsenbordoefening**, of druk je op de sneltoets van **Toetsenbordoefening aan- of uitzetten**: SandFly-toets + K in de VoiceOver-keymap, SandFly-toets + 1 in de NVDA- en JAWS-keymap, SandFly-toets + H in de Orca-keymap, SandFly-toets + Shift + K in de keymap voor toetsenbordtelefoons, de enkeltoets-keymap voor toetsenbordtelefoons en de BlackBerry-keymap, en K ingedrukt gehouden in de eenhandige keymap voor toetsenbordtelefoons. De SandFly-keymap heeft geen standaardsneltoets. SandFly zegt "Toetsenbordoefening aan".

Om de toetsenbordoefening uit te zetten, druk je opnieuw op de sneltoets, op Terug of op Escape. SandFly zegt "Toetsenbordoefening uit". De toetsenbordoefening gaat ook uit als SandFly opnieuw start of wordt gepauzeerd.

**Toetsenbordoefening aan- of uitzetten** staat in de categorie **SandFly**, zodat je deze opdracht ook aan een gebaar kunt toewijzen of aan het SandFly-menu kunt toevoegen. Volumetoetsen die zonder de SandFly-toets worden ingedrukt, wijzigen het volume zoals gewoonlijk. De les **Toetsenbord oefenen** van de toetsenbordtutorial is anders: die noemt alleen sneltoetsen, op het tutorialscherm. Om die les te openen, kies je **Inhoud** in de toetsenbordtutorial, of voer je **Sneltoetsen oefenen** uit, SandFly-toets + 0 in de SandFly-keymap.

### Browsemodus {#keyboards-browse-mode}

In de browsemodus bewegen losse toetsen zonder de SandFly-toets de SandFly-focus, zoals op een computerschermlezer: in de SandFly-keymap gaat H naar de volgende kop, K naar de volgende link, B naar de volgende knop, D naar het volgende herkenningspunt en F naar het volgende bedieningselement, en Shift met de toets gaat terug. De pijltoetsen bewegen per regel en teken, en Ctrl met Pijl-links of Pijl-rechts per woord. De browsemodus werkt in webinhoud en in apps.

De standaardsneltoets van **Browsemodus aan- of uitzetten** is:

| Keymap | Sneltoets |
| --- | --- |
| SandFly-keymap | SandFly-toets twee keer indrukken |
| VoiceOver-keymap | SandFly-toets + Q |
| NVDA-keymap | SandFly-toets + spatie |
| JAWS-keymap | SandFly-toets + Z |
| Orca-keymap | SandFly-toets + A |
| Enkeltoets-keymap voor toetsenbordtelefoons | SandFly-toets twee keer indrukken; SandFly-toets + Q met Alt als SandFly-toets |
| Eenhandige keymap voor toetsenbordtelefoons | SandFly-toets ingedrukt gehouden |

SandFly zegt "Browsemodus aan" of "Browsemodus uit". Om in plaats daarvan een geluid af te spelen, stel je **Uitgebreidheidsniveau** > **Browsemodus aan of uit melden** in op **Geluid afspelen**, of op **Geluid afspelen en uitspreken** voor beide.

In de toetsenbordtelefoon-keymaps werken de opdrachten die in andere keymaps de browsemodus nodig hebben, ook zonder die modus. In de enkeltoets-keymap voor toetsenbordtelefoons verandert de browsemodus wat letters doen: B, C, D, I, K, L, R, T, U, V, X en de cijfertoetsen 1 tot 6 bewegen zoals in de browsemodus van de SandFly-keymap, en H, F, E en G bewegen per kop, bedieningselement, bewerkingsveld en afbeelding, in en buiten de browsemodus. De SandFly-toets met een van deze letters voert de sneltoets uit die de letter buiten de browsemodus heeft, zoals SandFly-toets + B voor de onderkant van het scherm en SandFly-toets + K om op de leesinstelling te bewegen. K en Shift + K in de browsemodus zijn **Naar volgende link gaan, tweede toets** en **Naar vorige link gaan, tweede toets** in **Sneltoetsen**. De eenhandige keymap voor toetsenbordtelefoons heeft dezelfde letters, ingedrukt gehouden in plaats van Shift + de letter om terug te gaan, zoals B ingedrukt gehouden voor de vorige knop; zet de browsemodus uit om de sneltoets van een letter buiten de browsemodus uit te voeren. Zie [](#keyboards-phones).

Twee instellingen in **Navigatie** veranderen als de browsemodus aanstaat:

- **Navigatie** > **Slimme browsemodus**: zet de browsemodus uit als de focus naar een tekstveld in webinhoud gaat, zodat je kunt typen, en weer aan als de focus naar een item gaat dat geen tekstveld is. Standaard aan. Waar **Bewerken van tekstvelden starten** **Bij Tab of activeren** of **Bij activeren** is, krijgt een tekstveld waar je naartoe gaat geen invoerfocus, zodat de browsemodus aan blijft tot je het veld activeert of het, met **Bij Tab of activeren**, met Tab bereikt. Zie [](#keyboards-text-field-editing).
- **Navigatie** > **Browsemodus per app onthouden**: behoudt de browsemodus zoals je die voor het laatst in elke app hebt aan- of uitgezet. In een app waarin je de browsemodus niet hebt aan- of uitgezet, staat die uit, tenzij **Slimme browsemodus** hem aanzet in webinhoud. Standaard uit.

Zie [](#web) voor navigatie op webelementen.

#### Snel zoeken {#keyboards-fast-search}

In de browsemodus beweegt de toets voor snel zoeken met een letter of cijfer de SandFly-focus naar het volgende item dat met die letter of dat cijfer begint. Shift met beide toetsen gaat naar het vorige item. Hoofdletters en accenten maken niet uit: E vindt "Email" en "Écran".

Om de toets te kiezen, ga je naar **Sneltoetsen** > **Snel zoeken** > **Toets voor snel zoeken**. Standaard is dit **Uit**. De lijst heeft Alt, Ctrl en Meta, elk links of rechts, Sym en Fn, behalve toetsen die deel zijn van de SandFly-toets van de keymap. Als je de SandFly-toets wijzigt in een toets die de toets voor snel zoeken bevat, staat snel zoeken uit voor die keymap.

Snel zoeken werkt niet in een tekstveld waarin je typt. Terwijl de toets voor snel zoeken wordt vastgehouden, voeren de letters en cijfers geen andere sneltoetsen uit.

**Sneltoetsen** > **Snel zoeken** > **Rondgaan**: als geen item na de SandFly-focus met de letter begint, gaat het zoeken verder vanaf de bovenkant van het scherm, of vanaf de onderkant bij teruggaan. Standaard aan. Als er geen item wordt gevonden, zegt SandFly "Niet gevonden".

### Navigatie met pijltoetsen {#keyboards-arrow-keys}

Terwijl navigatie met pijltoetsen aanstaat, voeren de pijltoetsen opdrachten uit zonder de SandFly-toets: los, twee samen ingedrukt, of met Ctrl of Alt. De standaardopdrachten zijn die van de pijltoetsen in VoiceOver op iPhone:

| Toetsen | Opdracht |
| --- | --- |
| Pijl-rechts, Pijl-links | Volgend item, vorig item |
| Pijl-omlaag, Pijl-omhoog | Leesinstelling omlaag, omhoog aanpassen |
| Pijl-links + Pijl-rechts samen | **Navigatie met pijltoetsen aan- of uitzetten** |
| Pijl-omhoog + Pijl-omlaag samen | Item activeren |
| Pijl-omhoog + Pijl-rechts, Pijl-omhoog + Pijl-links samen | Volgende leesinstelling, vorige leesinstelling selecteren |
| Ctrl + Pijl-omhoog, Ctrl + Pijl-omlaag | Eerste item, laatste item op scherm |
| Alt + Pijl-omhoog, Alt + Pijl-omlaag | Terugscrollen, verderscrollen |
| Alt + Pijl-links, Alt + Pijl-rechts | Naar rechts scrollen, naar links scrollen |

Pijl-omlaag + Pijl-rechts, Pijl-omlaag + Pijl-links, Ctrl + Pijl-links en Ctrl + Pijl-rechts hebben standaard geen opdracht.

Om navigatie met pijltoetsen aan of uit te zetten, druk je Pijl-links en Pijl-rechts samen in, of zet je **Sneltoetsen** > **Navigatie met pijltoetsen** > **Navigatie met pijltoetsen** aan of uit. **Navigatie met pijltoetsen aan- of uitzetten** is ook een opdracht die je aan een gebaar kunt toewijzen. Navigatie met pijltoetsen staat standaard uit, behalve waar **Gedrag van keymap** > **Toetsen zonder de SandFly-toets** **Toetsen van toetsenbordtelefoon** is, zoals in de keymaps voor toetsenbordtelefoons, waar hij aanstaat voor de pijltoetsen die een trackpad verstuurt, zoals de trackpad van de Zinwa Q25.

De opdracht van een pijltoets wijzigen:

1. Open **Navigatie met pijltoetsen** in **Sneltoetsen**.
2. Selecteer de pijltoetsen, zoals "Pijl-omhoog + Pijl-omlaag".
3. Kies een opdracht uit de lijst, dezelfde lijst als voor een gebaar.

Een toets die deel is van twee samen ingedrukte toetsen voert zijn opdracht uit als je hem loslaat, tenzij je eerst de tweede toets indrukt. Terwijl een tekstveld wordt bewerkt, bewegen losse pijltoetsen de cursor; samen ingedrukte toetsen voeren nog steeds hun opdrachten uit, en Pijl-links + Pijl-rechts zet navigatie met pijltoetsen uit zodra beide 0,4 seconden worden vastgehouden.

Terwijl navigatie met pijltoetsen aanstaat, wordt een tekstveld waar je naartoe gaat voorgelezen zonder dat het veld invoerfocus krijgt, en bewegen de pijltoetsen verder langs het veld, ook waar de app het veld al invoerfocus had gegeven, ongeacht de waarde van **Bewerken van tekstvelden starten**. Het veld wordt bewerkt zodra je het activeert, zoals met Pijl-omhoog + Pijl-omlaag of Enter, of erin typt. Een nieuw scherm dat opent met de SandFly-focus op een tekstveld met invoerfocus, begint met het veld in bewerking. In de toetsenbordtelefoon-keymaps typen letters op een nieuw scherm waar een ander item de SandFly-focus heeft, in het tekstveld met invoerfocus, en gaan de pijltoetsen naar dat veld zodra je hebt getypt. Terwijl je met een bedieningselement werkt, zoals een schuifregelaar, gaan losse pijltoetsen naar dat element. Zie [](#keyboards-text-field-editing).

Elke keymap heeft zijn eigen opdrachten voor pijltoetsen en zijn eigen schakelaar. In keymaps waarvan de pijltoetsen de SandFly-focus bewegen, zoals de NVDA-keymap, staat navigatie met pijltoetsen standaard uit; terwijl die aanstaat, voeren de pijltoetsen in plaats daarvan de opdrachten ervan uit.

### Desktopnavigatie {#keyboards-desktop}

In de NVDA-, JAWS- en Orca-keymaps, in keymaps die daarvan gekopieerd zijn, en in keymaps waarvan **Gedrag van keymap** > **Toetsen zonder de SandFly-toets** **Desktopnavigatie** is:

- Pijl-omlaag en Pijl-omhoog gaan naar het volgende en vorige item. Pijl-links en Pijl-rechts bewegen per teken, en Ctrl ermee per woord. Ctrl + Home en Ctrl + End gaan naar het eerste en laatste item. Deze sneltoetsen zijn de standaard van de NVDA-, JAWS- en Orca-keymaps.
- Tab en Shift + Tab gaan naar het volgende of vorige item dat invoerfocus kan krijgen. In webinhoud starten ze vanaf de SandFly-focus als die verschilt van het invoerfocus. Als beide op hetzelfde webitem staan, verwerkt de pagina Tab en Shift + Tab in zijn eigen tabvolgorde. Met **Bewerken van tekstvelden starten** ingesteld op **Bij activeren** kun je langs een tekstveld lezen en op Enter drukken om het te bewerken. Zie [](#keyboards-text-field-editing).
- Enter klikt op het item met SandFly-focus, tenzij het invoerfocus heeft.
- Escape is Terug.
- In een tekstveld dat wordt bewerkt, gaan deze toetsen naar het tekstveld.

In de browsemodus bewegen losse letters per element, zoals navigatie met losse letters, snelnavigatietoetsen en structurele navigatie dat doen in NVDA, JAWS en Orca.

Ctrl + Pijl-omlaag en Ctrl + Pijl-omhoog gaan naar de volgende en vorige alinea. In de NVDA-keymap doen P en Shift + P dat ook, in de browsemodus. Dit zijn **Naar volgende alinea gaan, tweede toets** en **Naar vorige alinea gaan, tweede toets** in **Sneltoetsen**, waar je ze kunt wijzigen of in andere keymaps kunt toewijzen.

#### Objectnavigatie {#keyboards-object-navigation}

De opdrachten van **Objectnavigatie** bewegen de SandFly-focus door de items zoals de app ze ordent, inclusief containers die de SandFly-focus anders overslaat:

- **Naar bovenliggend object gaan**
- **Naar eerste onderliggend object gaan**
- **Naar volgend object gaan**
- **Naar vorig object gaan**

Een container zonder label wordt voorgelezen als "Groep" met het aantal items.

#### Leescursor {#keyboards-review-cursor}

De leescursor leest de tekst op het scherm per regel, woord en teken zoals die is weergegeven, van boven naar onder en van links naar rechts, zonder de SandFly-focus te bewegen. Items die naast elkaar op het scherm staan, worden als één regel voorgelezen. De opdrachten van **Schermoverzicht** zijn:

- **Vorige regel lezen**, **Huidige regel lezen**, **Volgende regel lezen**
- **Vorig woord lezen**, **Huidig woord lezen**, **Volgend woord lezen**
- **Vorig teken lezen**, **Huidig teken lezen**, **Volgend teken lezen**
- **Bovenste regel lezen**, **Onderste regel lezen**, **Begin van regel lezen**, **Einde van regel lezen**
- **Klikken bij leescursor**, **Lang klikken bij leescursor**: klikt op het item bij de leescursor, of tikt daar op het scherm.
- **Leescursor naar SandFly-focus verplaatsen**, **SandFly-focus naar leescursor verplaatsen**
- **Leescursor aanzetten**, **Leescursor uitzetten**
- **Tekst op scherm herkennen**: herkent de tekst in een schermafbeelding van het scherm en toont die om te lezen, inclusief tekst die apps niet doorgeven. Vereist Android 11 of hoger.

Leesopdrachten beginnen waar de SandFly-focus is, tenzij de leescursor aanstaat. Terwijl de leescursor aanstaat, en terwijl herkende tekst wordt getoond, bewegen en klikken deze toetsen de leescursor in plaats van de app te bereiken:

- Pijl-omhoog en Pijl-omlaag: vorige en volgende regel.
- Pijl-links en Pijl-rechts: vorig en volgend teken. Met Ctrl: vorig en volgend woord.
- Home en End: begin en einde van de regel. Met Ctrl: bovenste en onderste regel.
- Page Up en Page Down: bovenste en onderste regel.
- Enter: klikken. Shift + Enter: lang klikken.
- Escape: sluit herkende tekst.

In de JAWS-keymap werkt de leescursor als de JAWS-cursor; in de Orca-keymap als flat review. Deze opdrachten hebben sneltoetsen in de NVDA-, JAWS- en Orca-keymaps. In andere keymaps kun je ze toewijzen in **Sneltoetsen**.

### Toetsen aan apps laten {#keyboards-pass-keys}

Sommige apps gebruiken toetsen die SandFly ook gebruikt. Deze opdrachten laten toetsen aan de app:

- **Doorgeven aan systeem**: de volgende toets, of samen ingedrukte toetsen, die je na de sneltoets indrukt, gaan naar de app in plaats van naar SandFly. SandFly zegt "Volgende toetsaanslag wordt genegeerd".
- **Toetsen zonder SandFly-toets doorgeven aan deze app**: de weergegeven app krijgt elke toets die zonder de SandFly-toets wordt ingedrukt, zoals de pijltoetsen en de letters van de browsemodus, tot je de opdracht opnieuw uitvoert in die app. SandFly zegt "Toetsen worden doorgegeven aan" of "Toetsen worden niet doorgegeven aan" en de naam van de app, en bewaart de keuze voor elke app. Terwijl de leescursor aanstaat, neemt die nog steeds zijn toetsen over.
- **SandFly-toetsenbordinvoer aan- of uitzetten**: elke toets gaat naar Android, ook sneltoetsen met de SandFly-toets, tot je de sneltoets van deze opdracht opnieuw indrukt. SandFly zegt "SandFly-toetsenbordinvoer uit" of "SandFly-toetsenbordinvoer aan". Toetsenbordinvoer staat weer aan zodra SandFly opnieuw start.

De standaardsneltoetsen zijn:

| Keymap | Doorgeven aan systeem | Toetsen zonder SandFly-toets doorgeven aan deze app | SandFly-toetsenbordinvoer aan- of uitzetten |
| --- | --- | --- | --- |
| SandFly-keymap | SandFly-toets + Shift + Escape | Geen | SandFly-toets + Shift + K |
| VoiceOver-keymap | Geen | Geen | SandFly-toets + Shift + ; |
| NVDA-keymap | SandFly-toets + F2 | SandFly-toets + Shift + spatie | SandFly-toets + Shift + K |
| JAWS-keymap | SandFly-toets + 3 | SandFly-toets + Shift + Z | SandFly-toets + Shift + K |
| Orca-keymap | SandFly-toets + Backspace | SandFly-toets + Shift + A | SandFly-toets + Shift + ; |
| Keymap voor toetsenbordtelefoons | SandFly-toets + P | SandFly-toets + Shift + Q | SandFly-toets + Shift + P |
| Enkeltoets-keymap voor toetsenbordtelefoons | SandFly-toets + P | Shift + Q | SandFly-toets + Shift + P |
| Eenhandige keymap voor toetsenbordtelefoons | P | Q ingedrukt gehouden | SandFly-toets + P |

Deze opdrachten staan in de categorie **Activeren**. Een script kan SandFly ook elke toets aan zijn app laten doorgeven; SandFly-toetsenbordinvoer weer aanzetten beëindigt dat. Zie [](#scripts).

#### Ctrl in apps {#keyboards-ctrl-in-apps}

Ctrl alleen indrukken pauzeert de spraak, en SandFly houdt het indrukken en loslaten van Ctrl bij apps weg, zodat apps zoals YouTube hun lijst met sneltoetsen niet tonen. Sneltoetsen met Ctrl, zoals Ctrl + C, bereiken apps nog steeds.

Apps die Ctrl zelf nodig hebben, zoals apps voor extern bureaublad en Linux-bureaubladen, kunnen Ctrl krijgen. Ga naar **Sneltoetsen** > **Ctrl in apps** en vink de apps aan, of voer in de app de opdracht **Ctrl in deze app** uit, die standaard niet is toegewezen. De opdracht zegt "Ctrl gaat naar de app" of "Ctrl pauzeert alleen de spraak", of "Geen app op de voorgrond" als er geen app op de voorgrond is. In deze apps pauzeert Ctrl alleen nog steeds de spraak. Terwijl SandFly-toetsenbordinvoer uitstaat, bereikt Ctrl elke app.

#### Apps die toetsen overnemen {#keyboards-apps-take-keys}

Apps kunnen toetsen van SandFly overnemen, zoals apps voor extern bureaublad en apps die toetsen aan hun eigen acties koppelen. Ze geven dit aan in hun manifest of vragen erom terwijl ze actief zijn, voor elke toets of alleen voor sommige, terwijl ze op de voorgrond staan of ook terwijl een andere app dat doet. Toetsen die een app overneemt, gaan naar Android zonder dat SandFly er iets mee doet: er wordt geen opdracht uitgevoerd en de spraak stopt niet. De volumetoetsen blijven bij SandFly, tenzij de app ze noemt.

SandFly zegt "Toetsenbordinvoer naar" en de naam van de app als een app elke toets begint over te nemen, en "SandFly-toetsenbordinvoer aan" als de app daarmee stopt. Terwijl het apparaat is vergrendeld, neemt alleen een app op de voorgrond toetsen over.

- **SandFly-toetsenbordinvoer aan- of uitzetten** blijft bij SandFly. Als je deze opdracht uitvoert terwijl een app elke toets overneemt, neemt SandFly de toetsen terug totdat de app er opnieuw om vraagt of weer op de voorgrond komt. Voer je de opdracht opnieuw uit, dan krijgt de app de toetsen terug.
- **Sneltoetsen** > **Toetsenbordinvoer naar apps** toont de apps die om toetsen vragen. Vink een app uit om er geen toetsen naar te laten gaan.

Zie [](#api-keyboard-input) voor de API.

### Een aanraking vasthouden {#keyboards-touch-hold}

**Aanraking op het gefocuste item vasthouden** zet een aanraking op het midden van het gefocuste item, zoals een vinger dat doet, en houdt die aanraking zo lang vast als je kiest. Gebruik dit voor knoppen die werken zolang er een vinger op blijft, zoals de knop voor spraakberichten in Telegram: het opnemen loopt terwijl de aanraking duurt, en het bericht wordt verstuurd als de aanraking wordt losgelaten. **Tikken en vasthouden** doet dit niet.

- Houd de toetsen ingedrukt: de aanraking begint en blijft duren terwijl je de toetsen vasthoudt. Het loslaten van de laatste toets van de sneltoets, zoals V, laat de aanraking los; de SandFly-toets mag je eerst loslaten. SandFly zegt niets.
- Druk de toetsen in en laat ze binnen een halve seconde los: de aanraking blijft duren zonder de toetsen. SandFly zegt "Aanraking vastgehouden". Om de aanraking los te laten, druk je opnieuw op de sneltoets, op Terug of op Escape. SandFly zegt "Aanraking losgelaten".

De standaardsneltoets is SandFly-toets + V in de keymap voor toetsenbordtelefoons, de enkeltoets-keymap en de BlackBerry-keymap, en V in de eenhandige keymap voor toetsenbordtelefoons; andere keymaps hebben er geen. Terwijl een aanraking wordt vastgehouden, werken andere toetsen zoals gewoonlijk, en wordt aanraking over het hele scherm aan de app doorgegeven. De aanraking wordt losgelaten na 10 minuten, als het item niet meer op het scherm staat, en als SandFly wordt gepauzeerd. Een andere aanraking die naar het scherm wordt gestuurd, zoals **Activeren met een tik**, annuleert de vastgehouden aanraking.

De opdracht staat in de categorie **Activeren**, zodat je deze ook aan een gebaar kunt toewijzen of aan het SandFly-menu kunt toevoegen; zo uitgevoerd blijft de aanraking duren tot je de opdracht opnieuw uitvoert of op Terug of Escape drukt. Dit vereist Android 11 of hoger; op oudere versies, en als het item niet op het scherm staat, zegt SandFly "Niet beschikbaar". Als geen enkel item focus heeft, zegt SandFly "Geen enkel item heeft focus".

### Toetsenbordtelefoons {#keyboards-phones}

Toetsenbordtelefoons zijn telefoons met een ingebouwd toetsenbord met letters, Shift, Alt en vaak Sym, maar zonder Ctrl, Meta of pijltoetsen: de Unihertz Titan-telefoons, de BlackBerry KEYone, KEY2 en KEY2 LE, en Zinwa-telefoons zoals de Q25. SandFly herkent deze telefoons en gebruikt daarop de **Keymap voor toetsenbordtelefoons**. Je kunt op elke telefoon elke keymap voor toetsenbordtelefoons kiezen.

- **Keymap voor toetsenbordtelefoons**: de meest gebruikte sneltoetsen zijn het indrukken van toetsen die niet voor typen worden gebruikt, en werken overal, ook in tekstvelden. De los ingedrukte SandFly-toets gaat naar het volgende item, en Shift + de SandFly-toets naar het vorige item. Enter activeert het item waar de SandFly-focus naartoe is gegaan. Alt twee keer indrukken speelt media af of pauzeert ze, en beantwoordt gesprekken. Alt + Shift vasthouden selecteert de volgende leesinstelling. De andere sneltoetsen zijn de SandFly-toets met een letter, zoals SandFly-toets + J, I en K voor leesinstellingen, en T en B voor de bovenkant en onderkant van het scherm.
- **BlackBerry-keymap**: de keymap voor toetsenbordtelefoons met toetsen die lijken op die van de BlackBerry 10 Screen Reader voor een extern toetsenbord, met de SandFly-toets in plaats van Ctrl. SandFly-toets + A leest vanaf het begin, en SandFly-toets + Shift + A vanaf het gefocuste item. SandFly-toets + Enter leest het gefocuste item voor. SandFly-toets + S pauzeert de spraak, en SandFly-toets + Shift + S verbergt of toont het scherm. SandFly-toets + . zegt de titel van het scherm. SandFly-toets + Shift + T start Snelle taken; zie [](#gestures-quick-tasks). De pijltoetsen, zoals die van de trackpad van de Zinwa Q25, bewegen met Rechts en Links per navigatie-instelling, en kiezen met Omhoog en Omlaag de volgende en vorige navigatie-instelling. Sneltoetsen van de keymap voor toetsenbordtelefoons op die toetsen liggen hier op andere toetsen: lang indrukken op SandFly-toets + Shift + Enter, **Een item zoeken op het scherm** op SandFly-toets + Shift + spatie, **Instellingen voor SandFly openen** op SandFly-toets + Shift + O, en **Afbeelding beschrijven** op SandFly-toets + Z.
- **Enkeltoets-keymap voor toetsenbordtelefoons**: losse toetsen voeren opdrachten uit, zoals spatie voor het volgende item en Shift + spatie voor het vorige item, H voor de volgende kop, en J, L, I en K voor leesinstellingen. Losse toetsen werken buiten tekstvelden die worden bewerkt. De SandFly-toets met een van deze toetsen doet overal hetzelfde, ook in tekstvelden, zodat SandFly-toets + spatie uit een tekstveld gaat. Shift + Z vergrendelt of ontgrendelt aanraking. De twee keer ingedrukte SandFly-toets zet de browsemodus aan of uit. In de browsemodus bewegen letters per element zoals in de SandFly-keymap, zoals B naar de volgende knop en K naar de volgende link, en voert de SandFly-toets met een letter de sneltoets uit die de letter buiten de browsemodus heeft, zoals SandFly-toets + T voor de bovenkant van het scherm. Zie [](#keyboards-browse-mode).
- **Eenhandige keymap voor toetsenbordtelefoons**: om de telefoon met één hand te gebruiken. Elke sneltoets is één toets: ingedrukt, twee keer ingedrukt of een halve seconde vastgehouden, nooit twee toetsen samen. De toetsen zijn die van de enkeltoets-keymap voor toetsenbordtelefoons, en een vastgehouden toets doet wat Shift met die toets daar doet, zoals H voor de volgende kop en H vastgehouden voor de vorige kop, Del voor Terug en Del vastgehouden voor Home, en Enter vastgehouden voor lang indrukken. Spatie gaat naar het volgende item. De twee keer ingedrukte SandFly-toets gaat overal naar het vorige item, ook in tekstvelden, zodat je ermee uit een tekstveld gaat. Met Alt als SandFly-toets gaat spatie vastgehouden in plaats daarvan naar het vorige item. De vastgehouden SandFly-toets zet de browsemodus aan of uit. Z vastgehouden vergrendelt of ontgrendelt aanraking. Alleen **SandFly-toetsenbordinvoer aan- of uitzetten**, SandFly-toets + P, en de opdrachten van het SandFly-toetsenbord in tekstvelden hebben twee toetsen nodig. Losse en vastgehouden toetsen werken buiten tekstvelden die worden bewerkt.

In alle vier keymaps, en in andere keymaps waarvan **Gedrag van keymap** > **Toetsen zonder de SandFly-toets** **Toetsen van toetsenbordtelefoon** is:

- Enter, ingedrukt na het verplaatsen van de SandFly-focus naar een item, activeert dat item. Na het typen gaat Enter naar de app, zodat deze een bericht verstuurt. Als de SandFly-focus op het tekstveld staat dat wordt bewerkt, gaat Enter naar de app. Op een tekstveld waar de SandFly-focus naartoe is gegaan, activeert Enter het veld, ook waar het veld invoerfocus heeft.
- De opdrachten die in andere keymaps de browsemodus nodig hebben, werken ook hier zonder die modus.
- Navigatie met pijltoetsen staat standaard aan. In de vier keymaps is **Bewerken van tekstvelden starten** standaard **Bij activeren**. Een druk op een trackpad die Enter verstuurt, zoals op de Zinwa Q25, activeert het item.
- Met Alt als SandFly-toets typt Alt met een letter het cijfer of symbool ervan in een tekstveld dat wordt bewerkt.
- Sneltoetsen met Sym, Fn of Ctrl werken ook in tekstvelden.
- SandFly-toets + L vergrendelt of ontgrendelt aanraking in de toetsenbordtelefoon-keymap en de BlackBerry-keymap, Shift + Z in de enkeltoets-keymap voor toetsenbordtelefoons, en Z vastgehouden in de eenhandige keymap voor toetsenbordtelefoons. Zie [](#touch).
- SandFly-toets + V, en V in de eenhandige keymap voor toetsenbordtelefoons, houdt een aanraking vast op het gefocuste item, zoals de knop voor spraakberichten in een berichten-app. Zie [](#keyboards-touch-hold).
- SandFly-toets + Y spelt het wachtwoordveld dat wordt bewerkt, en SandFly-toets + C zet de bewerkingsmodus aan of uit. Als Alt de SandFly-toets is, zijn dit SandFly-toets + Shift + spatie en SandFly-toets + Shift + Enter. Zie [](#keyboards-passwords) en [](#keyboards-editing-mode).

Zie [](#appendix-keyboard-shortcuts) voor de volledige lijst met sneltoetsen.

#### De SandFly-toets op toetsenbordtelefoons {#keyboards-phone-sandfly-key}

De toetsenbordtelefoon-keymaps en de BlackBerry-keymap bieden Sym, Ctrl, Right Shift, Fn, Right Alt, Alt en Meta aan als SandFly-toets. Standaard kiest SandFly een toets die niet nodig is om op de telefoon te typen:

- Ctrl, op Unihertz-telefoons waarvan de toetsenbordinstellingen de Fn-toets laten werken als Ctrl, behalve de Titan 2 Elite.
- Right Shift, op de Unihertz Titan 2 Elite, de Zinwa Q25 en BlackBerry-telefoons met een rechter Shift-toets.
- Sym, op andere telefoons met een Sym-toets.
- Alt, op telefoons zonder Sym-toets, zoals de eerste Unihertz Titan.

Met Sym als SandFly-toets is de symboollaag van het toetsenbord niet beschikbaar via Sym. Op de Zinwa Q25 verstuurt de toets met het label Sym Right Alt. Op de BlackBerry KEY2 is Fn de Speed-toets.

#### Instellingen voor fysiek toetsenbord in Typen {#keyboards-typing-settings}

**Typen** > **Fysiek toetsenbord** wordt getoond terwijl een fysiek toetsenbord is aangesloten:

- **Lettertoetsen drukken op knoppen van het numerieke toetsenblok**: op toetsenborden waarvan de letters cijfers bevatten, zoals op BlackBerry-, Unihertz- en Zinwa-telefoons waar W, E en R 1, 2 en 3 zijn, drukken lettertoetsen op de knoppen van het pincodescherm van het vergrendelscherm, het beltoetsenblok, waar ze de toetsenbloktonen afspelen, en rekenmachines, waar de Alt-tekens van letters, zoals + en -, op de rekenknoppen drukken. Op het vergrendelscherm drukken ook cijfertoetsen op de knoppen van het pincodescherm, en drukken Enter en Backspace op de knoppen Enter en Verwijderen ervan. Een letter of cijfer die wordt ingedrukt voordat het pincodescherm wordt getoond, opent dit scherm en typt het cijfer, of ontgrendelt het apparaat waar geen pincode nodig is, zoals terwijl Extend Unlock het ontgrendeld houdt. Toetsen met een aanpassingstoets, cijfertoetsen buiten het vergrendelscherm en toetsen die in een tekstveld worden getypt, zoals een wachtwoordveld op het vergrendelscherm, worden niet overgenomen. Standaard aan, en alleen getoond voor zulke toetsenborden.
- **Enter verstuurt berichten**: in het berichtenveld van een berichten-app, zoals Messages, WhatsApp, Telegram, Signal of Slack, met tekst erin, drukt Enter op de knop Verzenden van de app. Shift + Enter en Alt + Enter gaan naar de app, die een nieuwe regel typt. Waar **Bewerken van tekstvelden starten** **Bij Tab of activeren** of **Bij activeren** is, en terwijl navigatie met pijltoetsen aanstaat, activeert Enter op een berichtenveld waar de SandFly-focus naartoe is gegaan het veld in plaats van te versturen. Dit werkt met elk fysiek toetsenbord, en staat standaard uit. De verzendtoets van een toetsenbordtelefoon, zoals de groene beltoets van de Zinwa Q25, drukt in dezelfde berichtenvelden op de knop Verzenden, of deze instelling nu aan of uit staat. In die apps drukt de verzendtoets ook op een knop Verzenden die buiten het veld wordt getoond, zoals die voor een spraakbericht dat wordt opgenomen; elders gaat de toets zoals gewoonlijk naar de telefoon.
- **SandFly-toetsenbord**: opent de lijst met toetsenborden in de Android-instellingen, waar je het SandFly-toetsenbord aanzet. Zie [](#keyboards-sandfly-keyboard).
- **Invoer bij ingedrukte toets**: wat een vastgehouden toets typt met het SandFly-toetsenbord.
- **Tekens bij twee keer drukken**: wat een twee keer ingedrukte toets typt met het SandFly-toetsenbord. Zie [](#keyboards-double-press).
- **Twee keer spatie typt een punt**: met het SandFly-toetsenbord typt spatie die twee keer na een woord wordt ingedrukt een punt en een spatie. Standaard uit.
- **Braille-invoer**, **Indrukken van brailletoetsen** en **Brailletoetsen**: zes toetsen typen braillecellen. **Braille-invoer** staat standaard uit. Zie [](#keyboards-braille-input).
- **UEB-verkortingen** en **Afkortingen**: met het SandFly-toetsenbord typt spatie of Enter na een afkorting de tekst waarvoor die staat, zoals today voor td. **UEB-verkortingen** staat standaard uit. Zie [](#keyboards-abbreviations).
- **Autocorrectie**, **Woordsuggesties**, **Suggesties voor volgend woord**, **Suggestie uitspreken**, **Enter typt de uitgesproken suggestie**, **Taal van de woordenlijst** en **Geleerde woorden verwijderen**: correcties en suggesties voor het woord dat met het SandFly-toetsenbord wordt getypt, en de woorden die waarschijnlijk volgen. **Autocorrectie**, **Woordsuggesties** en **Suggesties voor volgend woord** staan standaard uit. Zie [](#keyboards-word-suggestions).
- **Toetsenbordtalen**: de talen waartussen Ctrl + spatie wisselt met het SandFly-toetsenbord. Standaard geen. Zie [](#keyboards-languages).
- **Wachtwoordtekens uitspreken**: met het SandFly-toetsenbord zegt SandFly in wachtwoordvelden elk getypt, verwijderd of gepasseerd teken in plaats van "opsommingsteken". Standaard uit. Zie [](#keyboards-passwords).
- **Android-instellingen voor fysiek toetsenbord**: opent de instellingen voor het fysieke toetsenbord van Android, zoals de toetsenbordindeling.

### Het SandFly-toetsenbord {#keyboards-sandfly-keyboard}

Het SandFly-toetsenbord is een invoermethode voor fysieke toetsenborden. Het toont geen toetsen op het scherm. Toetsen typen zoals ze dat zonder het SandFly-toetsenbord doen; het SandFly-toetsenbord voegt toe:

- Precieze informatie over of een tekstveld overneemt wat je typt, zodat sneltoetsen met losse toetsen en Enter in de toetsenbordtelefoon-keymaps op de juiste plekken werken.
- Vastgehouden toetsen die het Alt-teken van de toets typen, of de hoofdletter ervan.
- Shift die voor een toets wordt ingedrukt en losgelaten, wat die toets met Shift typt, zoals op BlackBerry-toetsenborden. Shift opnieuw indrukken en loslaten voor de toets annuleert dit.
- Twee keer indrukken dat andere tekens typt, zoals G G voor ğ, en een punt voor spatie die twee keer wordt ingedrukt.
- Afkortingen, waaronder de contracties van Unified English Braille, zoals td voor today.
- Braille-invoer met zes toetsen van het toetsenbord.
- Emoji zoeken en een symbolenlijst.
- Bewerkingsmodus, waarin losse toetsen de cursor bewegen en selecteren, kopiëren, knippen en plakken.
- Autocorrectie en woordsuggesties.
- Meerdere talen, waartussen Ctrl + spatie wisselt.
- De tekens van wachtwoordvelden, die Android aan schermlezers alleen als opsommingstekens geeft.

Het SandFly-toetsenbord is niet beschikbaar op smartwatches en tv's.

#### Het SandFly-toetsenbord aanzetten {#keyboards-turn-on-sandfly-keyboard}

1. Sluit het toetsenbord aan, of gebruik het ingebouwde toetsenbord van een toetsenbordtelefoon.
2. Open **Typen** > **Fysiek toetsenbord** > **SandFly-toetsenbord** in Instellingen voor SandFly.
3. Zet **SandFly-toetsenbord** aan in de lijst met toetsenborden.
4. Schakel in een tekstveld over naar het SandFly-toetsenbord met de toetsenbordschakelaar van Android, of met de opdracht **Toetsenbord wisselen**, die overschakelt naar het volgende toetsenbord dat aanstaat. **Toetsenbord wisselen** vereist Android 11 of hoger.

Terwijl het SandFly-toetsenbord in gebruik is, wordt er geen schermtoetsenbord getoond.

#### Vastgehouden toetsen {#keyboards-held-keys}

**Typen** > **Fysiek toetsenbord** > **Invoer bij ingedrukte toets** stelt in wat een vastgehouden teken-toets typt met het SandFly-toetsenbord:

- **Alt-teken**: het Alt-teken van de toets, zoals op BlackBerry-toetsenborden, of de hoofdletter ervan als die er geen heeft. Dit is de standaardinstelling.
- **Hoofdletter**: de hoofdletter ervan.
- **Herhaald teken**: het teken, herhaald, zoals zonder het SandFly-toetsenbord.

De toets typt eerst zijn eigen teken; als Android het begint te herhalen, zet het SandFly-toetsenbord het teken voor vasthouden in de plaats.

#### Twee keer indrukken {#keyboards-double-press}

**Typen** > **Fysiek toetsenbord** > **Tekens bij twee keer drukken** toont toetsen en wat elke toets typt als die twee keer wordt ingedrukt met het SandFly-toetsenbord, zoals ğ voor G, ö voor O of ä voor E. **Een toets toevoegen** voegt er een toe: voer het teken van de toets in bij **Toets**, en 1 tot 16 tekens bij **Twee keer drukken typt**. Selecteer een toets voor **Bewerken** of **Verwijderen**. De lijst is standaard leeg.

De eerste druk typt het teken van de toets. Een tweede druk op dezelfde toets binnen 350 milliseconden, zonder dat er een andere toets of cursorbeweging tussen zit, zet de tekens voor twee keer indrukken in de plaats. Na een hoofdletter, zoals met Shift, typt de tweede druk de hoofdletterversie, zoals Ğ. Toetsen die niet in de lijst staan, typen zoals gewoonlijk.

Met **Twee keer spatie typt een punt** aan zet spatie die twee keer wordt ingedrukt na een letter of cijfer een punt en een spatie in de plaats van de eerste spatie.

Twee keer indrukken werkt niet in wachtwoordvelden.

#### Braille-invoer {#keyboards-braille-input}

Met **Typen** > **Fysiek toetsenbord** > **Braille-invoer** aan zijn zes toetsen van het fysieke toetsenbord brailletoetsen die braille typen in tekstvelden. Op Android 13 en later werkt dit met elk toetsenbord in gebruik; op Android 12 en eerder is het SandFly-toetsenbord nodig. De cellen gaan door de brailletabel en de braillegraad van het brailletoetsenbord, dus kortschrift werkt zoals op het scherm. Zie [](#braille-keyboard-languages). Braille-invoer staat standaard uit.

**Brailletoetsen** bepaalt welke toetsen de punten zijn:

- **Perkins-indeling: F D S J K L**, de standaard: F, D en S zijn punt 1, 2 en 3, en J, K en L zijn punt 4, 5 en 6, zoals op een Perkins-brailleschrijfmachine. A en puntkomma zijn punt 7 en 8. Met **Eén toets per keer** kun je met deze toetsen ook met één hand typen.
- **Linkerhand: Q W E A S D**: Q, W en E zijn punt 1, 2 en 3, en A, S en D zijn punt 4, 5 en 6.
- **Rechterhand: Y U I H J K**: Y, U en I zijn punt 1, 2 en 3, en H, J en K zijn punt 4, 5 en 6.

Het zijn de toetsen van een Amerikaans toetsenbord, welke indeling het toetsenbord ook typt.

**Indrukken van brailletoetsen** bepaalt hoe een cel wordt getypt:

- **Toetsen tegelijk**, de standaard: druk de toetsen van een cel tegelijk in. De cel wordt getypt als de laatste ervan wordt losgelaten.
- **Eén toets per keer**: elke brailletoets voegt zijn punt aan de cel toe, en SandFly zegt de punten, zoals "punten 1 4". Een toets die opnieuw wordt ingedrukt haalt zijn punt weg. Spatie typt de cel; spatie zonder punten typt een spatie. Backspace maakt de cel leeg, en SandFly zegt "Geen punten". Toetsenborden die niet meerdere toetsen tegelijk registreren, zoals op sommige toetsenbordtelefoons, typen braille op deze manier.

Spatie typt een spatie, en Backspace en Delete verwijderen. Enter rondt het in braille getypte woord af en begint een nieuwe regel in velden met meerdere regels, zoals berichtenvelden; in andere velden, zoals zoekvelden, doet Enter wat het zonder braille-invoer doet. Met **Enter verstuurt berichten** aan verstuurt Enter in een berichtenveld het bericht. Andere toetsen ronden het in braille getypte woord af en doen daarna wat ze doen. Lettertoetsen die geen brailletoets zijn typen hun letter. Toetsen met Shift, Alt, Ctrl of een andere modificatietoets gaan naar de app en SandFly zoals zonder braille-invoer.

**Braille-invoer aan- of uitzetten**, in de categorie **Tekstverwerking** van de opdrachten, zet de instelling aan of uit, en SandFly zegt "Braille-invoer aan" of "Braille-invoer uit". Er is geen standaardsneltoets; wijs er een toe in **Sneltoetsen**.

Cellen en woorden worden uitgesproken zoals **Echo van brailletoetsenbord** aangeeft. Zie [](#typing-keyboard-echo). Braille-invoer werkt in tekstvelden, niet in nummer-, telefoon- en datumvelden.

#### Afkortingen {#keyboards-abbreviations}

Met het SandFly-toetsenbord zet spatie of Enter na een afkorting de tekst waarvoor die staat ervoor in de plaats, en SandFly spreekt die tekst uit. Er mag een leesteken tussen staan: td. gevolgd door spatie typt "today. ".

- **Typen** > **Fysiek toetsenbord** > **UEB-verkortingen**, standaard uit: de contracties van Unified English Braille, getypt met de letters van hun cellen. Dit zijn de alfabetische woordtekens, zoals b voor but, c voor can en x voor it; ch voor child, sh voor shall, th voor this, wh voor which, ou voor out, st voor still en en voor enough; en de shortforms, zoals td voor today, abv voor above en brl voor braille. Een contractiecel in een shortform wordt als zijn letters getypt: sch voor such, shd voor should, themvs voor themselves. Contracties met cellen die geen letters zijn, zoals punten 5-6 + n voor -ation, kunnen niet worden getypt. De shortforms bet, ben en alt zijn weggelaten, omdat het eigen woorden zijn.
- **Typen** > **Fysiek toetsenbord** > **Afkortingen** toont de afkortingen die je toevoegt. **Afkorting toevoegen** voegt er een toe: voer 1 tot 32 letters in bij **Afkorting**, en maximaal 500 tekens op één regel bij **Tekst**. Selecteer een afkorting voor **Bewerken** of **Verwijderen**. Je eigen afkortingen gaan voor de UEB-verkortingen. Voeg een contractie toe met zichzelf als tekst, zoals st voor st, om te voorkomen dat die wordt uitgeschreven.

Een afkorting in kleine letters wordt uitgeschreven zoals die is. Een afkorting met een hoofdletter vooraan wordt alleen aan het begin van een zin uitgeschreven, met een hoofdletter: B voor But. Afkortingen in hoofdletters, zoals TD, blijven zoals getypt. Een afkorting wordt alleen uitgeschreven na een spatie, een openend aanhalingsteken of haakje, of aan het begin van de tekst, dus e.g. en 4th blijven zoals getypt. Woordtekens en shortforms nemen 's, 'd, 'll, 're en 've aan: y'll voor you'll, x's voor it's.

Druk direct na het uitschrijven op Backspace om het ongedaan te maken. De afkorting komt terug zoals getypt, met de spatie, en SandFly zegt "td, uitbreiding ongedaan gemaakt".

Met **Suggestie uitspreken** aan spreekt het toetsenbord de tekst van een afkorting uit terwijl je die typt. **Autocorrectie** laat afkortingen zoals getypt. Afkortingen worden niet gebruikt in wachtwoord-, e-mailadres-, webadres- en nummervelden, en ook niet in velden die zijn gemarkeerd voor geen suggesties.

Met **Braille** > **Brailletoetsenbord** > **Afkortingen uitschrijven** aan schrijft het brailletoetsenbord op het scherm je afkortingen ook uit, zonder de UEB-verkortingen. Zie [](#braille-keyboard-abbreviations).

#### Emoji zoeken en symbolen kiezen {#keyboards-emoji}

**Emoji zoeken** en **Symbool kiezen** openen een lijst in het tekstveld dat wordt bewerkt:

1. Voer **Emoji zoeken** of **Symbool kiezen** uit. SandFly zegt "Emoji zoeken" of "Symbolen". De tekens die je het meest recent hebt gekozen, staan voorop.
2. Typ woorden van de naam van het teken, zoals "thumbs up". Elk getypt woord moet een woord van de naam laten beginnen. Emojinamen zijn in de taal van je telefoon.
3. Druk op de pijltoetsen, of op Tab en Shift + Tab, om door de overeenkomsten te bewegen. SandFly leest elke overeenkomst voor met zijn positie, zoals "1 van 5".
4. Druk op Enter om het teken te typen.

Alt + spatie wisselt tussen emoji zoeken en de symbolenlijst. Backspace verwijdert de laatst getypte letter, en sluit de lijst als er niets is getypt. Terug of Escape sluit de lijst. Als het SandFly-toetsenbord niet in gebruik is in een tekstveld, zeggen de opdrachten "Vereist het SandFly-toetsenbord in een tekstveld".

In de toetsenbordtelefoon-keymaps is **Emoji zoeken** SandFly-toets + O, en is **Symbool kiezen** Alt + spatie tijdens bewerken. Op de Zinwa Q25 opent Alt + spatie ook de symbolenlijst. Als de SandFly-toets Alt is, typt SandFly-toets + O een teken in een tekstveld; druk op Alt + spatie en nogmaals op Alt + spatie voor emoji zoeken. In andere keymaps kun je ze toewijzen in **Sneltoetsen**, in de categorie **Tekstverwerking**.

#### Bewerkingsmodus {#keyboards-editing-mode}

**Bewerkingsmodus aan- of uitzetten** zet de bewerkingsmodus aan in het tekstveld dat wordt bewerkt. SandFly zegt "Bewerkingsmodus aan". In de bewerkingsmodus bewegen en bewerken losse toetsen in plaats van te typen, en SandFly leest de bewegingen voor:

- J en L, of Pijl-links en Pijl-rechts: vorig en volgend teken.
- I en K, of Pijl-omhoog en Pijl-omlaag: vorige en volgende regel.
- U en O: vorig en volgend woord.
- Alt + J en Alt + L: begin en einde van de regel. Alt + I en Alt + K: begin en einde van de tekst.
- T en B: begin en einde van de tekst.
- Home en End: begin en einde van de regel. Met Ctrl: begin en einde van de tekst.
- Shift met een beweging selecteert. S begint met selecteren, en SandFly zegt "Selecteren aan"; druk opnieuw op S om te stoppen.
- A selecteert alles, C kopieert, X knipt, V plakt.
- Z maakt ongedaan, Shift + Z herstelt.
- R leest de selectie voor, of de regel als er niets is geselecteerd.
- Verwijdertoetsen verwijderen.
- Enter, Escape of Terug zet de bewerkingsmodus uit.

Andere toetsen die typen doen niets in de bewerkingsmodus. In een wachtwoordveld zegt R "Wordt niet voorgelezen in wachtwoordvelden", en kopieert C zonder de tekst uit te spreken. De bewerkingsmodus vereist het SandFly-toetsenbord. In de toetsenbordtelefoon-keymaps is de sneltoets SandFly-toets + C, of SandFly-toets + Shift + Enter als Alt de SandFly-toets is.

#### Autocorrectie en woordsuggesties {#keyboards-word-suggestions}

Het SandFly-toetsenbord kan het woord dat je typt corrigeren en er woorden voor voorstellen. Beide staan standaard uit, in **Typen** > **Fysiek toetsenbord**:

- **Autocorrectie**: als je na een verkeerd gespeld woord spatie, een leesteken of Enter typt, komt de correctie in de plaats van het woord, en zegt SandFly de correctie, zoals "receive, gecorrigeerd". Woorden die midden in een zin met een hoofdletter beginnen, woorden met hoofdletters na de eerste letter en woorden die in hoofdletters zijn getypt, blijven zoals getypt. Goed gespelde woorden, zoals gestures en swipes, blijven zoals getypt. Engelse i, im en dont worden I, I'm en don't.
- **Woordsuggesties**: terwijl je een woord typt, gaan Pijl-omhoog en Pijl-omlaag door correcties en langere woorden die beginnen met wat je hebt getypt, zoals "keyboard, 1 van 8" voor "keyb". Op de Zinwa Q25 verstuurt de trackpad deze toetsen. Enter, of een klik op de trackpad, typt de suggestie met een spatie; spatie of een leesteken typt de suggestie gevolgd door dat teken. Terug of Escape sluit de lijst en behoudt het woord zoals getypt. Elke andere toets sluit de lijst en doet wat die toets doet, zodat Backspace een letter verwijdert en een letter wordt getypt. Terwijl er geen woord wordt getypt, na spatie, een leesteken of een cursorbeweging, bewegen Pijl-omhoog en Pijl-omlaag zoals eerder in de tekst.
- **Suggesties voor volgend woord**: na een woord en een spatie, of aan het begin van een zin, gaan de opdrachten **Volgende woordsuggestie**, **Vorige woordsuggestie** en **Woordsuggestie typen**, en de leesinstelling **Woordsuggesties**, door de woorden die het waarschijnlijkst volgen, zoals "you" na "thank". **Woordsuggestie typen** typt het woord met een spatie. Pijl-omhoog en Pijl-omlaag bewegen daar nog steeds in de tekst. Dit geldt terwijl **Woordsuggesties** aanstaat, en vereist het contextmodel van de taal, dat bij het gedownloade woordenboek hoort: stel **Typen** > **Spelling** > **Spellingcontrole** in op **Gedownload woordenboek** en kies **Woordenboek downloaden**. Het contextmodel blijft staan als je een andere spellingcontrole kiest. Zonder contextmodel zegt SandFly "Geen suggesties".

**Suggestie uitspreken**: terwijl je een woord typt, zegt SandFly met een lagere toonhoogte de correctie die spatie zou typen, zoals "receive, correctie", of anders de eerste woordsuggestie, zoals "keyboard" voor "keyboa". Typ verder om het woord te behouden, druk op Pijl-omlaag voor andere suggesties, of op spatie om de correctie te typen. De volgende toets stopt de spraak. Kies wanneer de suggestie wordt uitgesproken:

- **Direct**: na elke toets, direct na de toetsenbordecho van de toets, of meteen als toetsenbordecho uit staat.
- 0,25 tot 3 seconden: als je binnen het woord zo lang stopt met typen. De standaardwaarde is 1 seconde.
- **Uit**: nooit.

Dit geldt terwijl **Autocorrectie** of **Woordsuggesties** aanstaat.

**Enter typt de uitgesproken suggestie**, standaard uit: nadat een correctie of suggestie is uitgesproken, typt Enter deze met een spatie, tot je verder typt of de cursor beweegt. Op de Zinwa Q25 verstuurt een klik op de trackpad Enter, zodat een klik de suggestie typt. Een tweede Enter gaat naar de app, zoals om een bericht te versturen. Pijl-omlaag opent de lijst dan bij de suggestie na de uitgesproken suggestie. Met de schakelaar uit gaat Enter zoals eerder naar de app, en opent de eerste Pijl-omlaag de lijst bij de eerste suggestie, de eerste Pijl-omhoog bij de laatste.

Een swipe op de trackpad verstuurt twee of meer pijltoetsaanslagen; in de lijst bewegen aanslagen in dezelfde richting die minder dan 0,1 seconde na elkaar komen één keer.

Om een correctie ongedaan te maken, druk je direct daarna op Backspace. SandFly zegt het woord zoals je het typte, zoals "recieve, correctie ongedaan gemaakt", en het woord wordt nooit meer gecorrigeerd.

Woorden die je typt en kiest, komen hoger in de suggesties. Deze geleerde woorden, en de woorden waarvan je de correctie ongedaan hebt gemaakt, worden alleen op de telefoon bewaard, per taal. **Geleerde woorden verwijderen** verwijdert ze nadat je dit bevestigt. Er wordt niets geleerd in wachtwoordvelden of in velden die leren uitzetten, zoals bij privé browsen.

**Taal van de woordenlijst** stelt de taal van de woorden in: **Systeemtaal**, de standaardwaarde, of een van Engels (VS), Engels (VK), Duits, Spaans, Frans, Portugees (Brazilië), Portugees (Portugal), Hongaars, Turks, Russisch, Oekraïens en Arabisch, elk vermeld met de naam in die taal, zoals Deutsch. Zonder woordenlijst voor de systeemtaal wordt er niets gecorrigeerd of voorgesteld tot je een taal kiest. Correcties houden rekening met de toetsen van je toetsenbordindeling: een letter die is getypt voor de toets ernaast, wordt als eerste gecorrigeerd. Een letter die zonder accent is getypt, zoals fur voor für, wordt ook gecorrigeerd.

**Typen** > **Spelling** bevat de instellingen van de spellingcontrole, die gelden voor het SandFly-toetsenbord, proeflezen, het brailletoetsenbord en het handschrifttoetsenbord, met of zonder fysiek toetsenbord. **Spellingcontrole** stelt in wat bepaalt of een woord goed gespeld is: **Android-spellingcontrole**, de standaardwaarde, de spellingcontrole die in de instellingen van Android is gekozen, zoals die van Gboard; **Gedownload woordenboek**, een Hunspell-woordenboek van 0,5 tot 9 MB dat je in SandFly downloadt; of **Uit**, waarbij alleen de woordenlijst beslist. De meeste spellingcontroles van Android accepteren elk woord dat met een ander toetsenbord is getypt: die van Gboard controleert alleen als Gboard het huidige toetsenbord is, en die van Samsung accepteert elk woord. SandFly controleert dit met een verzonnen woord en gebruikt zo'n spellingcontrole niet; dan beslist de woordenlijst. **Taal van spellingcontrole** stelt de gecontroleerde taal in: **Taal van de woordenlijst**, de standaardwaarde, of een van de talen van de woordenlijst, zoals English (UK) op een telefoon die op English (US) staat. Kies bij **Gedownload woordenboek** **Woordenboek downloaden**, dat de taal en de grootte toont voordat het downloadt; tot dan wordt de spelling niet gecontroleerd. Met het woordenboek komt een contextmodel van de taal, 1 tot 2 MB, dat correcties rangschikt op het woord ervoor, welke spellingcontrole ook gekozen is. **Woordenboek verwijderen** verwijdert beide. Met **Gedownload woordenboek** vindt het woordenboek ook verkeerd gespelde woorden voor de leesinstelling **Proeflezen**, typfouthints en het suggestiemenu, ook in het brailletoetsenbord, en zet het handschrifttoetsenbord een goed gespeld woord vooraan bij zijn lezingen; anders gebruiken ze de spellingcontrole van Android of geen, zoals voorheen. Verder wordt er niets gedownload.

Autocorrectie en woordsuggesties worden niet gebruikt in velden voor wachtwoorden, e-mailadressen, webadressen en getallen, en ook niet in velden die zijn gemarkeerd voor geen suggesties.

Het brailletoetsenbord heeft woordsuggesties uit dezelfde woordenlijsten, met een eigen instelling; zie [](#braille-keyboard-suggestions).

Zonder pijltoetsen gebruik je de opdrachten **Volgende woordsuggestie**, **Vorige woordsuggestie** en **Woordsuggestie typen**, in de categorie **Tekstverwerking**. Ze hebben geen standaardsneltoetsen: wijs ze toe in **Sneltoetsen**, waar **Alleen tijdens bewerken** de toetsen elders voor typen vrijhoudt, of wijs ze toe aan gebaren. **Woordsuggestie typen** typt de laatst uitgesproken suggestie, of de eerste suggestie voor het getypte woord. Met aanraking voeg je de leesinstelling **Woordsuggesties** toe, in de groep **Acties voor huidig item** van **Leesinstellingen**: terwijl een woord wordt getypt, swipe je omhoog of omlaag om door de suggesties te gaan, en dubbeltik je om de suggestie te typen die SandFly heeft uitgesproken. Deze leesinstelling staat standaard uit en vereist Android 11 of hoger.

#### Toetsenbordtalen {#keyboards-languages}

Om met het SandFly-toetsenbord in meer dan één taal te typen, vink je twee of meer talen aan in **Typen** > **Fysiek toetsenbord** > **Toetsenbordtalen**. De talen zijn die van de woordenlijsten.

Terwijl het SandFly-toetsenbord in een tekstveld typt, schakelt Ctrl + spatie naar de volgende van deze talen, en Ctrl + Shift + spatie naar de vorige. SandFly zegt de naam van de taal, zoals "Español". De taal wordt de **Taal van de woordenlijst**, zodat autocorrectie en woordsuggesties de woorden ervan gebruiken, en de spellingcontrole ook, terwijl **Taal van spellingcontrole** op **Taal van de woordenlijst** staat. Toetsenbordecho van de tekens en woorden die je typt en verwijdert, wordt voorgelezen met de stem van de taal, wanneer de taal in **Spraak** > **Stemmen per taal** staat en **Automatisch van taal wisselen** aan staat. Zie [](#speech-voices-by-language).

Op Android 14 en hoger heeft het SandFly-toetsenbord in de toetsenbordschakelaar van Android één item voor elk van deze talen, en verandert de indeling van het fysieke toetsenbord met de taal. Een **Taal van de woordenlijst** die niet is aangevinkt, verandert in de eerste aangevinkte taal. Voor een toetsenbord zonder eigen indeling kiest Android de indeling van de taal, zoals Spaans voor Español. Om een andere te kiezen, open je **Typen** > **Fysiek toetsenbord** > **Android-instellingen voor fysiek toetsenbord**, selecteer je het toetsenbord en kies je een indeling voor elke taal van het SandFly-toetsenbord. Als je in de toetsenbordschakelaar van Android een taal van het SandFly-toetsenbord kiest, verandert de taal ook. Op eerdere versies van Android blijft de indeling die in de Android-instellingen is ingesteld voor elke taal hetzelfde.

Met minder dan twee aangevinkte talen, met een ander toetsenbord in gebruik, en in de apps in **Sneltoetsen** > **Ctrl in apps** gaat Ctrl + spatie zoals eerder naar de app en Android. Een sneltoets Ctrl + spatie in je keymap gaat voor, en waar Ctrl de SandFly-toets is, is Ctrl + spatie een sneltoets met de SandFly-toets. De opdrachten **Volgende toetsenbordtaal** en **Vorige toetsenbordtaal**, in de categorie **Tekstverwerking**, doen hetzelfde als Ctrl + spatie en Ctrl + Shift + spatie. Ze hebben geen standaardsneltoetsen: wijs ze toe in **Sneltoetsen**, of wijs ze toe aan gebaren. Ze werken terwijl het SandFly-toetsenbord het toetsenbord in gebruik is, ook buiten tekstvelden.

#### Wachtwoordvelden {#keyboards-passwords}

Android geeft schermlezers voor de tekst van een wachtwoordveld alleen opsommingstekens, dus SandFly zegt "opsommingsteken" voor elk getypt teken. Als het geluid **Teken getypt in een wachtwoordveld** is ingesteld en geluiden aanstaan, wordt in plaats daarvan dat geluid afgespeeld, behalve met het brailletoetsenbord. Zie [](#sound-themes-event-sounds). Het SandFly-toetsenbord leest de tekst van het veld waarin het typt, en SandFly kan de tekens op twee manieren uitspreken.

**Typen** > **Fysiek toetsenbord** > **Wachtwoordtekens uitspreken**, standaard uit: in een wachtwoordveld dat met het SandFly-toetsenbord wordt bewerkt, zegt SandFly:

- Elk getypt teken, zoals "hoofdletter P", "apenstaartje" of "1". Tekens worden benoemd zoals in andere tekstvelden, en hoofdletters volgen **Uitgebreidheidsniveau** > **Hoofdletters**.
- Elk teken dat met Backspace of Delete wordt verwijderd, zoals "a verwijderd".
- Het teken waar de cursor overheen gaat met Pijl-links of Pijl-rechts, de trackpad of de bewerkingsmodus.
- Voor een toets die wordt vastgehouden voor het Alt-teken: het teken en het teken dat werd vervangen, zoals "apenstaartje heeft a vervangen".

Geplakte of ingevulde tekst, een gewist veld, een selectie en bewegingen over meer dan één teken worden zoals eerder uitgesproken, met opsommingstekens.

**Wachtwoordveld spellen**, in de categorie **Tekstverwerking** van de opdrachten, spelt de hele tekst van het wachtwoordveld dat wordt bewerkt, elk teken met de positie, zoals "1 hoofdletter P, 2 a, 3 apenstaartje, 4 1". Hoofdletters worden altijd uitgesproken als "hoofdletter". Dit werkt of **Wachtwoordtekens uitspreken** nu aan of uit staat. In een tekstveld dat geen wachtwoordveld is, zegt SandFly "Geen wachtwoordveld"; zonder het SandFly-toetsenbord in een tekstveld "Vereist het SandFly-toetsenbord in een tekstveld". In de toetsenbordtelefoon-keymaps is de sneltoets SandFly-toets + Y, of SandFly-toets + Shift + spatie als Alt de SandFly-toets is. In andere keymaps wijs je de opdracht toe in **Sneltoetsen**. Je kunt de opdracht ook aan een gebaar toewijzen of aan het SandFly-menu toevoegen.

Wachtwoordtekens worden alleen op deze twee manieren uitgesproken. Ze worden niet bewaard voor **Laatst uitgesproken woordgroep herhalen**, **Laatst uitgesproken woordgroep spellen**, **Laatst uitgesproken woordgroep kopiëren** of **Spraakgeschiedenis**, en SandFly logt alleen hoeveel tekens een veld heeft.

Standaard Android-tekstvelden geven het SandFly-toetsenbord de tekst, en de meeste apps ook. Waar een app geen tekst geeft, zegt SandFly zoals eerder "opsommingsteken", en zegt **Wachtwoordveld spellen** "Tekst van wachtwoordveld niet beschikbaar".

### Overige toetsenbordinstellingen {#keyboards-other-settings}

- **Typen** > **Toetsenbordecho** > **Fysiek toetsenbord** stelt in wat SandFly zegt terwijl je op een fysiek toetsenbord typt. Zie [](#typing).
- Elke toets op een fysiek toetsenbord stopt de spraak, behalve aanpassingstoetsen zoals Shift, Caps Lock, Num Lock, Scroll Lock en de volumetoetsen. **Spraak** > **Spraak onderbreken tijdens typen** stelt in wanneer getypte tekens de spraak stoppen, en **Spraak** > **Spraak onderbreken bij Enter** of Enter dat doet. Ctrl los ingedrukt pauzeert of hervat de spraak. Zie [](#speech-stop).
- Backspace op een fysiek toetsenbord speelt het geluid **Actie voltooid of einde bereikt** af als het tekstveld leeg is of de cursor aan het begin van de tekst staat.
- Als er de eerste keer dat SandFly start een fysiek toetsenbord is aangesloten, wordt de toetsenbordtutorial geopend in plaats van de aanraaktutorial. Als je de tutorial later opent met een toetsenbord aangesloten op een apparaat met een aanraakscherm, biedt SandFly **Tutorial over aanraakbediening** en **Tutorial over toetsenbordbediening** aan. Zie [](#getting-started).
