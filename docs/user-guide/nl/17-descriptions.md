## Afbeeldings- en schermbeschrijvingen {#descriptions}

SandFly kan de gefocuste afbeelding, het hele scherm en het beeld van de camera aan de achterkant beschrijven, en vragen daarover beantwoorden. Beschrijvingen komen van een van deze:

- Een AI-service, zoals Gemini, Claude of OpenAI, met je eigen API-sleutel. Zie [](#descriptions-ai-services).
- SandFly Pro, zonder API-sleutel. Zie [](#pro).
- Een model dat op de telefoon werkt, zonder dat er iets over het netwerk wordt verstuurd. Zie [](#descriptions-on-device).

Tekst in afbeeldingen wordt op de telefoon herkend en heeft niets van dit alles nodig.

Instellingen voor beschrijvingen staan op twee schermen: **Afbeeldings- en schermbeschrijvingen** zet beschrijvingen aan en opent Live herkenning; **AI-diensten** kiest wat de beschrijvingen maakt. Beschrijvingen vereisen een telefoon of tablet: ze zijn niet beschikbaar op horloges en tv's.

### Stel afbeeldings- en schermbeschrijvingen in {#descriptions-set-up}

1. Stel een AI-service, SandFly Pro of AI op het apparaat in. Zie [](#descriptions-set-up-service), [](#pro) of [](#descriptions-on-device-download).
2. Ga naar **Afbeeldings- en schermbeschrijvingen** en zet **Gedetailleerde afbeeldingsbeschrijvingen** aan.
3. Lees het dialoogvenster over wat wordt verstuurd en naar wie, en kies dan **Aanzetten**.

Als je **Afbeelding beschrijven** uitvoert terwijl **Gedetailleerde afbeeldingsbeschrijvingen** uit staat, toont SandFly het dialoogvenster **Gedetailleerde afbeeldingsbeschrijvingen ophalen?**. **Aanzetten** zet de instelling aan en beschrijft de afbeelding; **Nee, bedankt** laat hem uit staan, en SandFly leest alleen de tekst in de afbeelding voor.

De eerste keer dat je **Scherm beschrijven** uitvoert, toont SandFly het dialoogvenster **Schermbeschrijving** over de schermafbeelding die wordt verstuurd. Kies **Aanzetten** om het scherm te beschrijven.

### Instellingen voor afbeeldings- en schermbeschrijvingen {#descriptions-settings}

**Afbeeldings- en schermbeschrijvingen** heeft deze instellingen:

- **Gedetailleerde afbeeldingsbeschrijvingen** (standaard uit): **Afbeelding beschrijven** stuurt de gefocuste afbeelding naar de AI-service voor beschrijvingen, of naar het model op het apparaat, voor een volledige beschrijving.
- **AI-service voor beschrijvingen**: de AI-service en het model die afbeeldingen en schermen beschrijven, vragen daarover beantwoorden en het camerabeeld in Live herkenning beschrijven. Zie [](#descriptions-service-per-use).
- **Beschrijvingen opslaan** (standaard aan): SandFly bewaart de beschrijvingen die **Afbeelding beschrijven** en **Scherm beschrijven** krijgen op de telefoon, en geeft voor dezelfde afbeelding of hetzelfde scherm opnieuw een opgeslagen beschrijving zonder een verzoek te versturen. Zie [](#descriptions-describe-image).
- **Opgeslagen beschrijvingen verwijderen**: verwijdert elke opgeslagen beschrijving.
- **Automatische beschrijvingen voor tekst in afbeeldingen**: SandFly leest de tekst in een afbeelding voor als de focus ernaartoe gaat. Kies **Alle afbeeldingen**, **Alleen niet-gelabelde afbeeldingen** (de standaardwaarde) of **Afbeeldingen niet beschrijven**. Tekst wordt op de telefoon herkend.
- **Schrift voor tekstherkenning**: het schrift dat tekstherkenning op de telefoon leest voor talen zonder tekstherkenningsmodel: **Automatisch** (de standaardwaarde), **Latijns**, **Devanagari**, **Chinees**, **Japans** of **Koreaans**. Zie [](#descriptions-text-models).
- **Modellen voor tekstherkenning**: downloadt en verwijdert de tekstherkenningsmodellen voor talen die in het Cyrillisch, Arabisch, Hebreeuws, Grieks, Thai en andere schriften worden geschreven. Zie [](#descriptions-text-models). Niet op horloges.
- **Live herkenning**: opent het scherm Live herkenning. Zie [](#descriptions-live-recognition). Alleen op apparaten met een camera.
- **Foto maken en beschrijven** > **Hulp bij kadreren** (standaard uit) en **Zaklamp aanzetten bij duisternis** (standaard uit): zie [](#descriptions-take-picture-framing). Alleen op apparaten met een camera.

### Modellen voor tekstherkenning {#descriptions-text-models}

Tekstherkenning op de telefoon leest Latijnse letters, Chinees, Japans, Koreaans en Devanagari. Chinees, Japans, Koreaans of Devanagari wordt gelezen als de spraaktaal of een taal van de telefoon erin wordt geschreven. Als die allemaal in Latijnse letters worden geschreven, kiest de eerste taal in **Spraak** > **Stemmen per taal** of van een ingeschakeld toetsenbord die in een van deze vier schriften wordt geschreven het schrift, zoals Nepalees voor Devanagari. Latijnse letters worden met elk ervan gelezen. Om een van deze schriften te lezen ongeacht de talen, kies je het bij **Afbeeldings- en schermbeschrijvingen** > **Schrift voor tekstherkenning**; **Automatisch** (de standaardwaarde) kiest het op basis van de talen. Voor andere schriften gebruikt tekstherkenning een model voor de taal, dat je eerst downloadt. Er zijn modellen voor:

- Cyrillisch: Russisch, Oekraïens, Wit-Russisch, Bulgaars, Servisch, Macedonisch, Kazachs, Kirgizisch, Tadzjieks, Mongools, Tataars, en Oezbeeks en Azerbeidzjaans in het Cyrillisch. Andere talen die in het Cyrillisch worden geschreven, gebruiken het Russische model.
- Arabisch schrift: Arabisch, Perzisch, Urdu, Pasjtoe, Sindhi en Oeigoers.
- Hebreeuws schrift: Hebreeuws en Jiddisch.
- Schriften van Zuid- en Zuidoost-Azië: Bengaals, Assamees, Punjabi, Gujarati, Odia, Tamil, Telugu, Kannada, Malayalam, Singalees, Thai, Laotiaans, Khmer, Birmaans, Tibetaans, Dzongkha en Divehi.
- Andere schriften: Grieks, Armeens, Georgisch, Amhaars, Tigrinya, Syrisch, Cherokee en Inuktitut.

SandFly gebruikt het model van de spraaktaal, of van de eerste taal van de telefoon, die in een van deze schriften wordt geschreven, ook als **Schrift voor tekstherkenning** op een schrift staat. Zonder het model worden alleen Latijnse letters, of het schrift dat bij **Schrift voor tekstherkenning** is gekozen, gelezen, en zegt SandFly één keer dat het model niet is gedownload.

1. Ga naar **Afbeeldings- en schermbeschrijvingen** > **Modellen voor tekstherkenning**.
2. Kies de taal. De grootte van het model staat eronder. Het model wordt gedownload, de eerste keer samen met het model voor Latijnse letters, zodat tekst in beide wordt gelezen. Bij mobiele data opent eerst een bevestigingsvenster met de grootte.

Om een download te stoppen, kies je de taal opnieuw. Om een model te verwijderen, kies je een gedownloade taal en dan **Verwijderen**. Het model voor Latijnse letters wordt met de laatste taal verwijderd.

De modellen komen van het Tesseract OCR-project en worden op de telefoon door Tesseract gelezen. De herkenning is langzamer dan voor andere schriften.

### Beschrijf een afbeelding {#descriptions-describe-image}

1. Verplaats de focus naar een afbeelding.
2. Voer **Afbeelding beschrijven** uit. Dit staat in het SandFly-menu, en je kunt het toewijzen aan een gebaar of een toets. Zie [](#descriptions-commands).

SandFly opent het venster **Beschrijving van de afbeelding** met de beschrijving, en de tekst die in de afbeelding is gevonden. In het venster kun je de beschrijving kopiëren, beoordelen en vragen stellen over de afbeelding. Zie [](#descriptions-questions).

Als er geen gedetailleerde beschrijving kan worden gemaakt, leest SandFly de tekst in de afbeelding voor en zegt waarom, bijvoorbeeld "Kan geen gedetailleerdere afbeeldingsbeschrijving krijgen" met de reden, of "Maak verbinding met internet voor een gedetailleerdere afbeeldingsbeschrijving."

Om de beschrijving te laten voorlezen zonder het venster, voer in plaats daarvan **Afbeeldingsbeschrijving uitspreken** uit.

Met een AI-service of SandFly Pro lezen **Afbeelding beschrijven**, **Afbeeldingsbeschrijving uitspreken**, **Scherm beschrijven** en **Schermbeschrijving uitspreken** de beschrijving zin voor zin voor terwijl die binnenkomt. Het venster opent bij de eerste tekst en vult zich terwijl de rest binnenkomt; de tekst en pictogrammen die op de telefoon zijn herkend, worden aan het einde toegevoegd. Een swipe of een opdracht die spraak stopt, stopt de rest van de zinnen, maar het venster krijgt toch de hele beschrijving, en de hele beschrijving wordt opgeslagen. Antwoorden op vragen, Live herkenning en AI op het apparaat geven het hele antwoord in één keer.

Met **Beschrijvingen opslaan** aan bewaart SandFly elke beschrijving op de telefoon. Als je **Afbeelding beschrijven**, **Afbeeldingsbeschrijving uitspreken**, **Scherm beschrijven** of **Schermbeschrijving uitspreken** opnieuw uitvoert op precies dezelfde afbeelding of hetzelfde scherm, toont of zegt SandFly meteen de opgeslagen beschrijving, zonder een verzoek naar de AI-service, SandFly Pro of het model op het apparaat te sturen. Een afbeelding telt alleen als dezelfde als elke pixel gelijk is, dus dezelfde foto in een andere grootte, of een scherm waarop iets anders dan de statusbalk en de navigatiebalk is veranderd, krijgt een nieuwe beschrijving. Een opgeslagen beschrijving wordt alleen gegeven zolang **Taal van AI-antwoorden** hetzelfde is als toen ze werd gemaakt.

Om een nieuwe beschrijving te krijgen in plaats van een opgeslagen beschrijving, voer je de opdracht binnen 2 minuten opnieuw uit. De nieuwe beschrijving vervangt de opgeslagen beschrijving. SandFly bewaart tot 2.000 beschrijvingen; als het er meer zijn, verwijdert het eerst de minst gebruikte. Vragen over een afbeelding of het scherm worden altijd verstuurd.

### Beschrijf het scherm {#descriptions-describe-screen}

Voer **Scherm beschrijven** uit. SandFly maakt een schermafbeelding, stuurt die met de items op het scherm, en opent het venster **Schermbeschrijving** met een beschrijving van het scherm. Je kunt vragen stellen over het scherm in het venster. Zie [](#descriptions-questions).

Om de beschrijving te laten voorlezen zonder het venster, voer in plaats daarvan **Schermbeschrijving uitspreken** uit.

**Scherm beschrijven** is alleen beschikbaar in telefoontalen die het ondersteunt. Schermafbeeldingen van beveiligde vensters, zoals sommige bank-apps, kunnen niet worden gemaakt.

### Lees de tekst in een afbeelding of op het scherm voor {#descriptions-read-text}

**Tekst in afbeelding voorlezen** leest de tekst in het gefocuste item voor, en **Tekst op scherm voorlezen** de tekst op het hele scherm. SandFly maakt een schermafbeelding, herkent de tekst op de telefoon en leest die van boven naar beneden voor. Tekst in het Cyrillisch, Arabisch, Hebreeuws, Grieks, Thai en andere schriften heeft het model van de taal nodig. Zie [](#descriptions-text-models).

De AI-service voor beschrijvingen, SandFly Pro of het model op het apparaat zet de schermafbeelding in plaats daarvan om in tekst:

- als er op de telefoon geen tekst wordt herkend
- als eerste, als de spraaktaal, de taal van SandFly of de taal van de telefoon wordt geschreven in een schrift dat niet op de telefoon wordt herkend: een schrift met een model dat niet is gedownload, zoals Arabisch voordat het model is gedownload, of een schrift zonder model

SandFly speelt voortgangsgeluiden af totdat de tekst wordt voorgelezen. De schermafbeelding wordt pas verstuurd nadat je hebt ingestemd met het versturen van afbeeldingen, voor **Tekst in afbeelding voorlezen**, of schermafbeeldingen, voor **Tekst op scherm voorlezen**: zet **Gedetailleerde afbeeldingsbeschrijvingen** aan, of kies **Aanzetten** in het dialoogvenster **Schermbeschrijving**. Zie [](#descriptions-set-up). Met AI op het apparaat wordt niets verstuurd. Als er geen tekst is, of als geen van deze de tekst kan omzetten, zegt SandFly "Geen tekst gevonden".

Beide opdrachten vereisen Android 11 of hoger. Schermafbeeldingen van beveiligde vensters, zoals sommige bank-apps, kunnen niet worden gemaakt.

### Lees ondertiteling voor {#descriptions-subtitles}

**Ondertiteling voorlezen** zet het voorlezen van ondertiteling aan of uit. Terwijl het aan staat, maakt SandFly ongeveer elke seconde een schermafbeelding, herkent op de telefoon de tekst in het onderste derde deel van het scherm en leest de regels voor die niet in de vorige schermafbeelding stonden. Tekst die gelijk is aan de vorige, of maar in een paar letters verschilt, wordt niet opnieuw voorgelezen. Regels zonder letters, zoals de tijd van een video, worden niet voorgelezen.

**Ondertiteling in gefocust item voorlezen** doet hetzelfde in het gefocuste item, zoals een videospeler die niet het hele scherm vult. Verplaats eerst de focus naar het item.

SandFly zegt "Ondertiteling voorlezen aan" en "Ondertiteling voorlezen uit". Het voorlezen van ondertiteling stopt als je een van beide opdrachten opnieuw uitvoert, als een andere app op de voorgrond komt of als het scherm uitgaat. Met **Automatische vertaling** aan wordt de ondertiteling vertaald. Zie [](#translation-automatic).

De tekst wordt herkend zoals bij **Tekst op scherm voorlezen**, zonder de AI-service. Beide opdrachten vereisen Android 11 of hoger. Apps die schermafbeeldingen blokkeren, zoals sommige apps voor videostreaming, tonen geen tekst. Op Android 14 en hoger zegt SandFly "Deze app blokkeert screenshots, dus de ondertiteling kan niet worden voorgelezen" als het voorlezen van ondertiteling start in zo'n app of als een van de schermen ervan op de voorgrond komt.

### Stel vragen over een afbeelding of het scherm {#descriptions-questions}

Vragen gaan naar dezelfde AI-service of het model op het apparaat als de beschrijving.

In het venster **Beschrijving van de afbeelding** of **Schermbeschrijving**:

- **Vragen met spraak** neemt een vraag op met de spraakherkenner die is gekozen bij **Typen** > **Dicteren**, stuurt die en leest het antwoord voor. **Stop met luisteren** beëindigt de opname. Zie [](#typing).
- **Typ een vraag** opent een tekstveld. Typ de vraag en kies **Vragen**.

Elk antwoord blijft in het venster staan, zodat je vervolgvragen kunt stellen over dezelfde afbeelding of hetzelfde scherm.

Om te vragen zonder eerst een beschrijving te openen, voer **Vragen over afbeelding** of **Vragen over scherm** uit:

1. Verplaats de focus naar een afbeelding, voor **Vragen over afbeelding**.
2. Voer de opdracht uit. SandFly maakt een schermafbeelding van de afbeelding of het scherm en begint met opnemen.
3. Zeg de vraag. De opname stopt na een stilte, of als je de opdracht opnieuw uitvoert.

SandFly stuurt de vraag en leest het antwoord voor. Als de opname niet kan starten, opent in plaats daarvan een tekstveld: typ de vraag en kies **Vragen**. Tot je ermee hebt ingestemd om schermafbeeldingen naar de AI-service te sturen, voeren deze opdrachten in plaats daarvan **Afbeelding beschrijven** of **Scherm beschrijven** uit, die het dialoogvenster voor die toestemming tonen.

### Opdrachten voor beschrijvingen {#descriptions-commands}

Deze opdrachten staan in de categorie **Afbeeldings- en schermbeschrijvingen** in **Commando's**, waar je ze kunt toewijzen aan gebaren en toetsen en toevoegen aan het SandFly-menu. Zie [](#commands).

- **Foto maken en beschrijven**: maakt een foto met de camera aan de achterkant en beschrijft die. Zie [](#descriptions-take-picture).
- **Afbeelding beschrijven**, **Afbeeldingsbeschrijving uitspreken** en **Vragen over afbeelding**: beschrijven de gefocuste afbeelding in een venster, beschrijven haar voorlezend, of beantwoorden een gesproken vraag erover.
- **Scherm beschrijven**, **Schermbeschrijving uitspreken** en **Vragen over scherm**: hetzelfde voor het hele scherm.
- **Tekst in afbeelding voorlezen** en **Tekst op scherm voorlezen**: lezen de tekst in het gefocuste item of op het hele scherm voor. Zie [](#descriptions-read-text).
- **Ondertiteling voorlezen** en **Ondertiteling in gefocust item voorlezen**: zetten het voorlezen van ondertiteling aan of uit. Zie [](#descriptions-subtitles).
- **Afbeelding van gefocust item delen** en **Screenshot delen**: maken een schermafbeelding van het gefocuste item of het hele scherm en openen daarmee het deelvenster van Android, om deze naar een andere app te sturen. Vereist Android 11 of hoger. Beveiligde vensters zijn zwart op de schermafbeelding.
- **Screenshot van gefocust item opslaan**: slaat een schermafbeelding van het gefocuste item op als PNG-afbeelding in Pictures/Screenshots, waar de galerij deze met andere schermafbeeldingen toont. SandFly zegt "Screenshot opgeslagen", of "Screenshot mislukt". Vereist Android 11 of hoger. Op Android 14 en hoger zegt SandFly "Deze app blokkeert screenshots" in plaats van de afbeelding van een beveiligd venster op te slaan; vóór Android 14 zijn beveiligde vensters zwart op de afbeelding.
- **AI-antwoord melden**: opent een probleemrapport met de laatste tekst die een AI-model gaf, zoals een beschrijving of een antwoord. Zie [](#help).

Met SandFly Pro heeft de categorie ook de opdrachten van SandFly Pro: de opdrachten voor schermherkenning, **Scherm verkennen**, **Afbeelding verkennen**, **AI-agenttaak typen**, **Script bouwen met SandFly Pro** en de opdrachten voor bediening op afstand. **AI-agenttaak starten of stoppen** staat in de categorie **SandFly**. Zie [](#pro).

De categorie **Live herkenning** heeft een opdracht voor elke modus van Live herkenning, zoals **Live herkenning: Scènes**, en **Live herkenning stoppen**. Zie [](#descriptions-live-recognition).

Voor standaardgebaren en sneltoetsen, zie [](#appendix-gestures) en [](#appendix-keyboard-shortcuts).

#### Leesinstelling AI-acties {#descriptions-ai-actions}

De leesinstelling **AI-acties** voert **Scherm beschrijven**, **Schermbeschrijving uitspreken**, **Vragen over scherm**, **Afbeelding beschrijven**, **Afbeeldingsbeschrijving uitspreken**, **Vragen over afbeelding**, **Tekst in afbeelding voorlezen**, **Tekst op scherm voorlezen**, **Afbeelding van gefocust item delen** en **Screenshot delen** uit, en met SandFly Pro ook **Scherm verkennen**, **Afbeelding verkennen**, **AI-agenttaak starten of stoppen** en **AI-agenttaak typen**. Dit vereist Android 11 of hoger.

1. Kies de leesinstelling **AI-acties**.
2. Swipe omhoog of omlaag om een actie te kiezen.
3. Dubbeltik om die uit te voeren.

Dubbeltikken voert de actie uit die de leesinstelling aankondigde totdat de focus verplaatst. **Op te nemen AI-acties**, in **Leesinstellingen**, kiest welke acties de leesinstelling aanbiedt; standaard zijn ze allemaal opgenomen. Acties die niet beschikbaar zijn, worden weggelaten. Voor leesinstellingen, zie [](#commands).

### Maak een foto en beschrijf die {#descriptions-take-picture}

**Foto maken en beschrijven** opent een scherm dat één foto maakt met de camera aan de achterkant en die beschrijft zoals **Afbeelding beschrijven** doet, met hetzelfde venster voor vragen. Dit is alleen beschikbaar op apparaten met een camera.

1. Voer **Foto maken en beschrijven** uit. SandFly zegt "Houd de telefoon stil" en maakt de foto.
2. Lees de beschrijving, en stel zo nodig vragen over de foto.
3. Om een andere te maken, kies **Nieuwe foto maken**.

SandFly vraagt de eerste keer om de cameratoestemming.

#### Hulp bij kadreren {#descriptions-take-picture-framing}

Met **Hulp bij kadreren** aan, bij **Afbeeldings- en schermbeschrijvingen** > **Foto maken en beschrijven**, zoekt SandFly de tekst in het camerabeeld voordat het de foto maakt en zegt het hoe je de telefoon moet bewegen:

1. Voer **Foto maken en beschrijven** uit. SandFly zegt "Richt de camera op de tekst".
2. Volg de aanwijzingen: "Naar links", "Naar rechts", "Omhoog", "Omlaag", "Dichterbij", "Verder weg" of "Stilhouden". Omhoog en omlaag zijn naar de boven- en onderkant van het scherm. Een aanwijzing wordt uitgesproken als ze verandert, hooguit elke 1,5 seconde.
3. Als de tekst in beeld is en de telefoon ongeveer een seconde stil is gehouden, speelt SandFly een geluid af en maakt het de foto.

**Foto maken** maakt de foto op elk moment. Als er binnen 5 seconden geen tekst wordt gevonden, zegt SandFly één keer "Geen tekst gevonden"; de foto wordt dan alleen gemaakt met **Foto maken**, of zodra tekst wordt gevonden en in beeld is.

Het selectievakje **Hulp bij kadreren**, onder de knop op het scherm Foto maken en beschrijven, zet de instelling aan of uit. Als dit verandert voordat de foto is gemaakt, start de camera opnieuw met of zonder hulp, en zegt SandFly "Richt de camera op de tekst" of "Houd de telefoon stil".

De hulp gebruikt de tekst die tekstherkenning op de telefoon vindt, een paar beelden per seconde; er wordt niets verstuurd totdat de foto wordt beschreven. De hulp ziet de randen van een pagina niet, en geen tekst die helemaal buiten beeld is. Als tekstherkenning niet beschikbaar is, zegt SandFly "Houd de telefoon stil" en maakt het de foto zoals zonder hulp.

**Zaklamp aanzetten bij duisternis** werkt met **Hulp bij kadreren** aan: als de lichtsensor minder dan 10 lux meet, zet SandFly de zaklamp aan. De zaklamp gaat uit als de foto is gemaakt of als je het scherm verlaat.

### AI-diensten {#descriptions-ai-services}

**AI-diensten**, in de instellingen van SandFly, kiest wat afbeeldingen en schermen beschrijft en vragen daarover beantwoordt. Dezelfde service wordt gebruikt door Live herkenning, door vertaling met **Zelfde als AI-diensten** en door andere functies die AI gebruiken. Beschrijvingen en vertaling kunnen elk een andere service gebruiken; zie [](#descriptions-service-per-use).

Het scherm heeft deze items:

- **AI-service**: de service in gebruik. Dit toont alleen de services die zijn ingesteld, en **Geen**.
- Een instellingenitem voor elke service: **Instellingen voor SandFly Pro**, **Gemini-instellingen**, **Instellingen voor Claude**, **Instellingen voor OpenAI (ChatGPT)**, **Instellingen voor Mistral**, **Instellingen voor Groq**, **Instellingen voor OpenRouter**, **Instellingen voor Ollama Cloud**, **Instellingen voor Qwen**, **Instellingen voor Zhipu GLM**, **Instellingen voor Baichuan**, **Instellingen voor DeepSeek**, **Instellingen voor Kimi**, **Instellingen voor Hunyuan**, **Instellingen voor SiliconFlow** en **Instellingen voor Andere dienst**. Het item van de service in gebruik toont **In gebruik**; het item van een service die niet is ingesteld, toont **Niet ingesteld**. **Instellingen voor SandFly Pro** zit in builds met SandFly Pro en opent het scherm SandFly Pro. Zie [](#pro).
- **Taal van AI-antwoorden**: de taal van beschrijvingen, antwoorden op vragen, resultaten van Live herkenning, antwoorden op spraakopdrachten en berichten van de agent van SandFly Pro. **Apparaattaal** (de standaardwaarde); **Taal van de vraag of tekst**, de taal van de vraag, of bij een beschrijving zonder vraag de taal van de tekst op het scherm of in de afbeelding, en de apparaattaal als er geen tekst is; of een taal uit de lijst. Een model op het apparaat dat de taal niet ondersteunt, antwoordt in het Engels, vertaald op de telefoon. Vertaling gebruikt een eigen doeltaal; zie [](#translation).
- **AI op het apparaat**: zie [](#descriptions-on-device).
- **Herkenningsmodellen geladen houden** en **Downloadserver voor modellen**: zie [](#descriptions-model-settings).

#### Stel een service in {#descriptions-set-up-service}

1. Ga naar **AI-diensten** en open de instellingen van een service, zoals **Instellingen voor Claude**.
2. Voor **Andere dienst**, kies **Adres** en voer het adres in van een service met een OpenAI-compatibele chat-API en beeldinvoer. Het adres moet beginnen met `https://`.
3. Kies het item voor de API-sleutel, zoals **Claude API-sleutel**. Kies **Sleutel ophalen** om de website van de service te openen en een sleutel te maken, als de service er een aanbiedt. Elk item voor een API-sleutel neemt meerdere sleutels aan, één per vak. **Sleutels plakken** voegt de sleutels op het klembord toe, één per regel, elk in een eigen vak. Wanneer een sleutel zijn gebruikslimiet bereikt, gebruikt SandFly de volgende sleutel; een sleutel waarvan de daglimiet is bereikt, wordt na middernacht Pacific-tijd weer gebruikt. Limieten gelden per project van een service, dus sleutels uit hetzelfde project delen één limiet. De voorwaarden van sommige services staan niet toe dat je meer sleutels of accounts gebruikt om hun limieten te omzeilen. Kies **Opslaan**.
4. Kies het modelitem, zoals **Claude-model**. SandFly haalt de lijst met modellen voor je sleutel op. Kies een model, of kies **Voer een modelnaam in** en typ hem. Als de lijst niet kan worden opgehaald, toont SandFly waarom en opent een veld voor de modelnaam.

Het veld **Modellen zoeken** boven de lijst, hier en bij **Gemini-instellingen**, toont alleen de modellen waarvan de naam of ID elk woord bevat dat je typt, en SandFly zegt hoeveel er zijn gevonden. **Automatisch**, **Geen** en **Voer een modelnaam in** staan alleen in de lijst zolang het veld leeg is.

De lijst toont alleen modellen die chatverzoeken beantwoorden en, waar de service aangeeft welke modellen afbeeldingen accepteren, de modellen die afbeeldingen accepteren. Modellen voor spraak, transcriptie, het maken van afbeeldingen, embeddings en moderatie staan er niet in. Het model in gebruik staat er altijd in. Om een model te gebruiken dat er niet in staat, kies je **Voer een modelnaam in**.

Een service is ingesteld zodra ze een adres, een API-sleutel en een model heeft. Als geen andere service in gebruik is, gebruikt SandFly een service zodra die is ingesteld. Om een sleutel te verwijderen, maak het vak leeg en kies **Opslaan**. Als de service in gebruik zijn sleutel of model verliest, gebruikt SandFly de volgende service die is ingesteld, of **Geen**.

API-sleutels blijven op de telefoon: geëxporteerde instellingen bevatten ze niet. Zie [](#profiles).

#### Kies de AI-service {#descriptions-choose-service}

1. Ga naar **AI-diensten** > **AI-service**.
2. Kies een service, of **Geen** om AI-beschrijvingen uit te zetten.

Als geen service is ingesteld, zegt SandFly "Er is geen AI-service ingesteld. Stel er een in via de onderstaande instellingen."

De leesinstelling **AI-service**, standaard uit, wijzigt dezelfde instelling. Swipe omhoog of omlaag om te wisselen tussen de services die zijn ingesteld; SandFly zegt de naam van de service. **Geen** en SandFly Pro zonder licentie staan er niet in. Met minder dan twee ingestelde services zegt SandFly "Maar één AI-service ingesteld" of "Geen AI-service ingesteld" en blijft de instelling ongewijzigd. Voeg de leesinstelling toe bij **Leesinstellingen**; zie [](#commands). De opdrachten **AI-service: volgende waarde** en **AI-service: vorige waarde**, in **Instellingswaarden**, doen hetzelfde zonder de leesinstelling te selecteren.

#### AI-service voor beschrijvingen en vertaling {#descriptions-service-per-use}

Beschrijvingen en vertaling kunnen elk een andere service gebruiken dan die bij **AI-diensten** > **AI-service**, zoals Gemini voor beschrijvingen en DeepSeek voor vertaling:

1. Ga naar **Afbeeldings- en schermbeschrijvingen** > **AI-service voor beschrijvingen**. Voor vertaling kies je de service bij **Vertaling** > **Vertaalservice**; zie [](#translation-service).
2. Kies **Zelfde als AI-diensten** (de standaardwaarde), of een service die is ingesteld.
3. Kies voor een service het model: **Model in instellingen van** _service_, een model uit de lijst van de service, of **Voer een modelnaam in**. SandFly Pro heeft geen modelkeuze.

Als de gekozen service niet meer is ingesteld, toont de instelling "niet ingesteld", en wordt de service bij **AI-diensten** gebruikt. Terwijl **AI op het apparaat gebruiken** aan staat, wordt het model op het apparaat gebruikt voor beschrijvingen, en voor vertaling met **Zelfde als AI-diensten**. Andere functies, zoals spraakopdrachten met AI, gebruiken de service bij **AI-diensten**. De leesinstelling **AI-service** wijzigt alleen de service bij **AI-diensten**.

#### Gemini-instellingen {#descriptions-gemini}

**Gemini-instellingen** heeft drie items:

- **Gemini API-sleutel**: de sleutel van Google AI Studio. **Sleutel ophalen** opent de pagina die er een maakt.
- **Gemini-model**: **Automatisch** (de standaardwaarde) gebruikt Gemini Flash, en het **Gemini-reservemodel** als Flash bezig is. Je kunt een ander model kiezen uit de lijst die Google voor je sleutel geeft; SandFly vraagt het aan het **Gemini-reservemodel** als dat model bezig is of te lang duurt. De lijst toont alleen Gemini-modellen die afbeeldingen beschrijven, en het model in gebruik.
- **Gemini-reservemodel**: **Automatisch** (de standaardwaarde) gebruikt Gemini Flash-Lite als het **Gemini-model** bezig is, een gebruikslimiet bereikt of te lang duurt. Kies **Geen** om na het **Gemini-model** te stoppen, of kies een ander model uit de lijst die Google voor je sleutel geeft.

Bij het gratis abonnement van de Gemini API kan Google bewaren wat het ontvangt en gebruiken om zijn producten te verbeteren.

#### Wat wordt verstuurd {#descriptions-privacy}

Afbeeldingen, schermafbeeldingen en vragen die je verstuurt, worden gestuurd naar de service in gebruik. Voordat de eerste afbeelding naar een service gaat, toont SandFly een dialoogvenster met het adres van de service, zoals api.anthropic.com; de eigen voorwaarden en het privacybeleid ervan zijn van toepassing. Met **AI op het apparaat gebruiken** aan wordt niets verstuurd.

### AI op het apparaat {#descriptions-on-device}

AI op het apparaat beschrijft afbeeldingen en schermen met een visueel model op de telefoon, zonder API-sleutel en zonder dat er na het downloaden iets over het netwerk wordt verstuurd. Dit is langzamer dan een AI-service en gebruikt meer batterij. Het vereist een telefoon met een 64-bits ARM-processor en genoeg geheugen voor het model, en is niet beschikbaar op horloges.

Terwijl **AI op het apparaat gebruiken** aan staat, gebruiken **Afbeelding beschrijven**, **Scherm beschrijven**, vragen, Live herkenning en vertaling met **Zelfde als AI-diensten** het model op de telefoon in plaats van de AI-service. **Gedetailleerde afbeeldingsbeschrijvingen** moet ook aan staan. Vertaling kan een ander gedownload model gebruiken, ook als **AI op het apparaat gebruiken** uit staat; zie [](#translation-on-device-model).

#### Download een model {#descriptions-on-device-download}

1. Ga naar **AI-diensten** > **AI op het apparaat**.
2. Kies **Model**, en kies dan een model. De lijst toont de grootte van elk model, het geheugen dat het nodig heeft en een korte toelichting, en markeert modellen die **gedownload** of **experimenteel** zijn. Dit toont alleen de modellen waarvoor de telefoon genoeg geheugen heeft, en de modellen die al zijn gedownload.
3. Kies **Model downloaden**, dat de grootte van de download toont. Op mobiele data vraagt SandFly dit eerst.
4. Als het downloaden klaar is, zet **AI op het apparaat gebruiken** aan.

**Gemma 4 E2B** is het aanbevolen model, en de standaardwaarde op telefoons met genoeg geheugen daarvoor. Op andere telefoons is de standaardwaarde het grootste model dat past. Experimentele modellen werken mogelijk niet goed.

Modellen die alleen vertalen, zoals **Hy-MT3 1.8B**, staan niet in deze lijst. Kies ze bij **Vertaling** > **Vertaalservice**. Zie [](#translation-on-device-model).

**LFM3-VL 2B** vervangt **LFM2.5-VL 1.6B** en **LFM2.5-VL 3B**, die niet meer in de lijst staan. Als een van die modellen het gekozen model is, toont **Model** **LFM3-VL 2B**, en beschrijft het gedownloade LFM2.5-VL-model afbeeldingen totdat **LFM3-VL 2B** is gedownload. SandFly verwijdert daarna het LFM2.5-VL-model. **LFM3-VL 2B** heeft ongeveer 6 GB geheugen nodig. Op een telefoon met minder blijft een gedownload **LFM2.5-VL 1.6B** in gebruik totdat je het verwijdert bij **Modellen beheren**; zonder dat model is de standaardwaarde het grootste model dat past, zoals **Qwen2-VL 2B** op een telefoon met 4 GB en **LLaVA-OneVision 0.5B** op een telefoon met 3 GB.

**LFM2.5-VL 450M** (0,4 GB) blijft in de lijst als kleiner model naast **LFM3-VL 2B**. Het downloaden van **LFM3-VL 2B** verwijdert het niet.

Sommige modellen ondersteunen maar een paar talen. De **SmolVLM2**-modellen ondersteunen bijvoorbeeld alleen Engels, en **LFM3-VL 2B** ondersteunt geen Nederlands. Als de taal van de telefoon niet door het model wordt ondersteund en de taal is gedownload bij **Vertaling** > **Talen op het apparaat**, vertaalt SandFly vragen op de telefoon naar het Engels en de antwoorden terug naar de taal van de telefoon, voor **Afbeelding beschrijven**, **Scherm beschrijven**, vragen en Live herkenning. Zonder de gedownloade taal gaan vragen en antwoorden onvertaald naar het model. Zie [](#translation-on-device).

Terwijl het model wordt gedownload, toont het item hoe ver het is en hoeveel tijd er nog over is, en SandFly kondigt elk kwart van het downloaden aan en "Model gedownload" aan het einde. Een melding toont de voortgang. Tik op het item om te stoppen; het downloaden gaat verder waar het stopte als je het opnieuw start. SandFly controleert het gedownloade bestand en verwijdert het als het niet overeenkomt met het model.

Om een bestand te gebruiken dat je zelf hebt gedownload, kies **Gebruik een modelbestand uit de opslag** en kies een Gemma 4 `.litertlm`-bestand. SandFly zegt "Model geïnstalleerd" of dat het bestand geen ondersteund model is.

#### Instellingen voor AI op het apparaat {#descriptions-on-device-settings}

- **AI op het apparaat gebruiken** (standaard uit): beschrijf met het model op de telefoon. Beschikbaar zodra een model is gedownload.
- **Model**: het te gebruiken model.
- **Model downloaden**: downloadt het gekozen model. Getoond totdat het is gedownload.
- **Modellen beheren**: toont gedownloade modellen en onvoltooide downloads, met de opslagruimte die ze gebruiken. Kies een model en **Verwijderen** om zijn opslagruimte vrij te maken.
- **Gebruik een modelbestand uit de opslag**: installeert een modelbestand uit de opslag.
- **Tijdslimiet voor antwoorden**: hoe lang SandFly op een antwoord wacht, van 1 tot 10 minuten. De standaardwaarde is 3 minuten. **Scherm beschrijven** duurt langer dan **Afbeelding beschrijven**.
- **Kortere schermbeschrijvingen** (standaard uit): **Scherm beschrijven** vraagt om minder details, zodat het antwoord eerder komt.
- **Processor**: **CPU**, **GPU** of **NPU**. Alleen getoond op telefoons waar het model op de GPU of de NPU kan werken. Met **NPU** gebruikt SandFly het model dat voor die NPU is gebouwd, en kan **Model** niet worden gewijzigd.

Terwijl het model laadt en werkt, speelt SandFly een herhalend geluid af. Je kunt deze geluiden uitzetten bij **Geluid en trillen** > **Afzonderlijke geluiden en trillingen**. Zie [](#sound).

#### Geheugen {#descriptions-on-device-memory}

Het model laadt bij het eerste verzoek en werkt in zijn eigen proces. Voordat het een model laadt, controleert SandFly of de telefoon genoeg vrij geheugen heeft, en zo niet, zegt het "Niet genoeg vrij geheugen" met de naam van het model. Als Android het model stopt wegens geheugentekort, zegt SandFly dat. In beide gevallen, sluit een paar apps, of kies een kleiner model.

**AI-geheugenlimieten op het apparaat negeren**, in **Ontwikkelaarsinstellingen**, toont elk model, laat je elk gedownload model kiezen en laadt het zonder op vrij geheugen te controleren.

### Instellingen voor modellen {#descriptions-model-settings}

Deze twee instellingen staan in **AI-diensten** en in **Typen** > **Dicteren**, en gelden voor modellen voor AI op het apparaat en voor de spraakherkenningsmodellen van dictee:

- **Herkenningsmodellen geladen houden**: hoe lang modellen in het geheugen blijven na gebruik: **Na gebruik uitladen** (de standaardwaarde), **5 minuten**, **15 minuten**, **30 minuten** of **Totdat SandFly stopt**. Het model voor AI op het apparaat blijft na een verzoek altijd minstens 2 minuten geladen. Met **Totdat SandFly stopt** laadt het model voor AI op het apparaat als SandFly start.
- **Downloadserver voor modellen**: **Hugging Face** (de standaardwaarde) of **hf-mirror.com**, voor plekken waar Hugging Face niet bereikbaar is.

### Live herkenning {#descriptions-live-recognition}

Het scherm **Live herkenning** beschrijft wat de camera aan de achterkant ziet. Open het vanuit **Afbeeldings- en schermbeschrijvingen** > **Live herkenning**, of met de leesinstelling **Live herkenning** of de bijbehorende opdrachten. Dit is niet beschikbaar op apparaten zonder camera, op horloges of op tv's.

Elke modus gaat zelf aan en uit, met een selectievakje op het scherm:

- **Scènes**: beschrijft wat de camera ziet.
- **Tekst**: leest tekst in het camerabeeld voor. Tekst wordt op de telefoon herkend.
- **Aanwijzen en voorlezen**: leest de tekst bij je vingertop in het camerabeeld voor. Kies **Boven de vingertop lezen** (de standaardwaarde) of **Onder de vingertop lezen**.
- **Personen herkennen**: beschrijft personen in het camerabeeld.
- **Deuren herkennen**: beschrijft deuren in het camerabeeld.
- **Vragen**: beantwoordt een vraag of verzoek over elk nieuw camerabeeld, zoals "Is het licht aan?" of "Zeg het als je een bord van een bushalte ziet". Zie [](#descriptions-live-recognition-ask).
- **Kleurherkenning**: noemt de kleuren in het midden van het camerabeeld, zoals "donkerblauw", "lichtgrijs" of "rood en wit", of zegt "gemengde kleuren" wanneer geen kleur er genoeg van bedekt. Een kleur wordt uitgesproken wanneer deze verandert en ongeveer een halve seconde gelijk blijft. Licht en donker hangen af van het licht en van de automatische belichting van de camera. Kleuren worden op de telefoon herkend.
- **Lichtniveau**: leest het lichtniveau van de lichtsensor voor: **Donker**, **Zwak licht**, **Normaal licht**, **Fel licht** of **Zeer fel licht**. Dit gebruikt de camera niet.
- **Lichtniveautoon**: speelt een doorlopende toon waarvan de toonhoogte stijgt met de helderheid van het beeld van de camera aan de achterkant, van 200 Hz in het donker tot 1600 Hz in zonlicht. De toon speelt op het volume van SandFly-geluiden, en stopt wanneer de modus wordt uitgezet of het scherm wordt verlaten.

De statusregel toont **Camera aan** of **Camera uit**. SandFly vraagt de eerste keer dat een modus dit nodig heeft om de cameratoestemming.

Op apparaten met een cameraflitser volgen twee selectievakjes na de modi. Zie [](#descriptions-live-recognition-torch).

Beschrijvingen kunnen onjuist zijn. Vertrouw er niet op om je veilig te verplaatsen. Personen en deuren worden alleen aan de hand van de afbeelding beschreven, zonder afstanden.

#### Gebruik Live herkenning {#descriptions-live-recognition-use}

1. Kies de leesinstelling **Live herkenning**. Dit vereist Android 11 of hoger.
2. Swipe omhoog of omlaag om een modus te kiezen. SandFly zegt de modus en of die aan staat.
3. Dubbeltik om de modus aan of uit te zetten. Het scherm Live herkenning opent als het nog niet open is.

Terwijl het scherm open is:

- Met twee vingers tikken: stopt spraak en leest het volgende resultaat voor.
- Met twee vingers heen en weer wrijven: zet elke modus uit en sluit het scherm.

Resultaten worden voorgelezen met de stem van SandFly, ook terwijl andere audio speelt. De microfoon wordt alleen gebruikt door **Vraag dicteren**. Het scherm verlaten, de telefoon vergrendelen, SandFly onderbreken of elke modus uitzetten, zet de camera uit.

#### Zaklamp {#descriptions-live-recognition-torch}

Het scherm Live herkenning heeft twee selectievakjes voor de zaklamp van de camera aan de achterkant. Ze staan alleen op apparaten met een cameraflitser.

- **Zaklamp**: zet de zaklamp aan of uit terwijl de camera aan staat. Het vakje kan niet worden aangevinkt terwijl de camera uit staat. De zaklamp blijft zoals ingesteld totdat de camera uitgaat, of totdat **Lichtniveau** of **Lichtniveautoon** wordt aangezet.
- **Zaklamp aanzetten bij duisternis** (standaard uit): terwijl de camera aan staat, zet SandFly de zaklamp aan als de lichtsensor minder dan 10 lux meet, en uit als de meting 50 lux bereikt. SandFly zegt dan "Zaklamp, aan" of "Zaklamp, uit". **Zaklamp** met de hand kiezen stopt dit totdat de camera uitgaat. De zaklamp gaat niet vanzelf aan terwijl **Lichtniveau** of **Lichtniveautoon** aan staat, omdat het licht van de zaklamp verandert wat ze meten, en een van beide aanzetten zet de zaklamp uit.

De zaklamp gaat uit met de camera: als je het scherm verlaat, de telefoon vergrendelt, SandFly wordt onderbroken of stopt, of elke modus die de camera gebruikt wordt uitgezet.

#### Vragen {#descriptions-live-recognition-ask}

Terwijl **Vragen** aan staat, toont het scherm Live herkenning daaronder een veld **Vraag**, met twee knoppen:

- **Vraag instellen**: maakt de tekst in het veld de vraag. **Klaar** op het toetsenbord doet hetzelfde.
- **Vraag dicteren**: neemt de vraag op met dicteren van SandFly, dat na een pauze in de spraak stopt, en stelt die in. **Dicteren stoppen** stopt de opname. SandFly vraagt de eerste keer om de microfoontoestemming.

De vraag wordt met elk camerabeeld verstuurd, even vaak als bij **Scènes**, en het antwoord wordt voorgelezen. Hetzelfde antwoord wordt 30 seconden niet opnieuw voorgelezen, en er wordt niets voorgelezen als het beeld geen antwoord op de vraag geeft. Resultaten worden niet voorgelezen terwijl de vraag wordt opgenomen. Een nieuwe vraag geldt meteen, en blijft ingesteld totdat ze wordt gewijzigd, ook nadat het scherm is gesloten. Het veld leegmaken en **Vraag instellen** kiezen verwijdert de vraag.

Als **Vragen** wordt aangezet, zegt SandFly de vraag, of **Geen vraag ingesteld**. Zonder vraag verstuurt **Vragen** niets.

#### Wat het camerabeeld beschrijft {#descriptions-live-recognition-ai}

**Scènes**, **Aanwijzen en voorlezen**, **Personen herkennen**, **Deuren herkennen** en **Vragen** gebruiken hetzelfde als **Afbeelding beschrijven**:

- Met **AI op het apparaat gebruiken** aan, het model op de telefoon. Er verlaat niets de telefoon.
- Anders de AI-service in gebruik, zoals SandFly Pro of Claude, die elke paar seconden een camerabeeld krijgt.
- Met Gemini als AI-service, de Gemini Live API, die elke paar seconden een camerabeeld krijgt. SandFly leest de tekst van het antwoord voor.

Voordat het eerste camerabeeld naar een service gaat, toont SandFly het dialoogvenster **Camerabeelden naar Gemini sturen?**, of voor andere services **Camerabeelden naar** _adres_ **sturen?** met het adres van de service, zoals api.anthropic.com. Kies **Beelden sturen**. Een afgewezen API-sleutel, een opgebruikte gebruikslimiet of herhaalde mislukkingen zetten de modi die AI gebruiken uit, en SandFly zegt dat.

### Foutmeldingen {#descriptions-errors}

Als een beschrijving of antwoord mislukt, zegt SandFly wat er mis ging, bijvoorbeeld:

- De service accepteerde de API-sleutel niet. Controleer de sleutel bij **AI-diensten**.
- De gebruikslimiet van de service of de API-sleutel is bereikt.
- De service is bezig, of deed er te lang over om te antwoorden.
- Er is geen internetverbinding.
- "Er is geen AI-service in gebruik. Stel er een in of kies er een in de instellingen voor AI-diensten."

Voor andere fouten zegt SandFly de foutcode en de eerste zin van het bericht van de service, in het Engels.
