## Gebaren {#gestures}

SandFly voert een opdracht uit voor elk gebaar dat je op het aanraakscherm maakt: swipes, tikken, bewegingen vanaf de randen van het scherm, draaien met twee vingers en meer. De meeste gebaren kunnen elke opdracht uitvoeren, en je kunt ze veranderen in **Gebaren**. Dit hoofdstuk beschrijft de soorten gebaren, de instellingen op het scherm **Gebaren**, gebaren in afzonderlijke apps en gebarenprofielen.

De opdrachten die elk gebaar standaard uitvoert, staan vermeld in [](#appendix-gestures). De opdrachten zelf worden beschreven in [](#commands).

### Hoe SandFly gebaren herkent {#gestures-recognition}

Een aanraking die op het scherm rust of langzaam beweegt, is verkennen via aanraking: SandFly leest het item onder de vinger voor. Een aanraking die snel beweegt, of een tik, is een gebaar. Zie [](#reading) voor verkennen via aanraking.

Op Android 13 en hoger herkent SandFly gebaren zelf. Veel gebaren in dit hoofdstuk hebben dit nodig: de rotor, randgebaren, hoekgebaren, de schrobbeweging, knijpen en spreiden, swipe en vasthouden, swipes in drie delen, swipes in twee halen, tikken dan swipen, vasthoudgebaren, hoekgebaren met twee vingers, 3 keer en viervoudig tikken met één vinger, de viervoudige tik met drie vingers, de dubbele tik met twee vingers aan de boven- en onderkant van het scherm en de tikken met vier vingers op de bovenste of onderste helft van het scherm. De tijdsinstellingen op het scherm **Gebaren** hebben dit ook nodig. Gebaren met twee of meer vingers hebben Android 11 of hoger nodig.

Herkenning door SandFly wordt bepaald door **Ontwikkelaarsinstellingen** > **Gebaren verwerken in SandFly**, wat standaard aan staat. Wanneer je dit uitzet, herkent Android gebaren, en zijn de gebaren en instellingen hierboven niet beschikbaar. Zet SandFly uit en weer aan na het veranderen van deze instelling.

### Tikken {#gestures-taps}

- **Eén vinger**: dubbeltikken activeert het gefocuste item, en dubbeltikken en vasthouden tikt het item aan en houdt het vast; zie **Dubbeltikken en vasthouden** in [](#gestures-timing). Deze gebaren kunnen niet worden veranderd. **3 keer tikken** en **Viervoudig tikken**, in de categorie **1 vinger**, doen standaard niets en werken overal op het scherm. Ze staan niet op horloges.
- **Twee, drie en vier vingers**: een tik, dubbeltik en 3 keer tikken met elk aantal vingers, en dubbeltikken en vasthouden. Twee en drie vingers hebben ook 3 keer tikken en vasthouden, en drie vingers hebben tikken en vasthouden en een viervoudige tik.
- **Twee vingers boven en onder**: **Dubbeltikken met 2 vingers, boven en onder** is een afzonderlijk gebaar. Terwijl het een opdracht heeft, voert een dubbele tik met twee vingers, met één vinger in het bovenste derde deel van het scherm en de andere in het onderste derde deel, deze opdracht uit in plaats van **Dubbeltikken met 2 vingers**. Boven en onder zijn de uiteinden van het rechtop gehouden apparaat: bij een telefoon het uiteinde met de oorspeaker en het uiteinde met de oplaadpoort, ook wanneer het scherm gedraaid is.
- **Vier vingers op helft van het scherm**: **Tikken met 4 vingers op bovenste helft** en **Tikken met 4 vingers op onderste helft** zijn afzonderlijke gebaren. Terwijl een van deze een opdracht heeft, voert een tik met vier vingers met alle vier vingers op die helft die opdracht uit in plaats van **Tikken met 4 vingers**. Een tik met vier vingers met vingers op beide helften is **Tikken met 4 vingers**.

Een tik met twee, drie of vier vingers voert zijn opdracht uit zodra de vingers worden opgetild, tenzij een langer gebaar dat met dezelfde tikken begint een opdracht heeft, zoals een verdere tik, een tik en vasthouden, of tikken dan swipen. Dan wacht SandFly op de volgende tik. Als een vinger beweegt tijdens een tik met meerdere vingers, is de aanraking geen tik meer. Een viervoudige tik met drie vingers wordt altijd meteen uitgevoerd.

Een dubbeltik met één vinger wordt uitgevoerd zodra de vinger wordt opgetild, tenzij **3 keer tikken** of **Viervoudig tikken** een opdracht heeft. Dan wacht SandFly op een verdere tik, en activeert een dubbeltik na die wachttijd. Een 3 keer tikken wacht alleen terwijl **Viervoudig tikken** een opdracht heeft. In een hoek met een hoekgebaar zijn tikken hoektikken; zie [](#gestures-corners).

**Tijd tussen tikken met één vinger** stelt in hoe lang SandFly wacht op een verdere tik met 1 vinger. Zie [](#gestures-timing).

### Swipes {#gestures-swipes}

Een swipe beweegt een of meer vingers snel over het scherm in één richting. Swipes met 1 vinger naar links en rechts bewegen naar het vorige en volgende item, en swipes omhoog en omlaag veranderen de waarde van de huidige leesinstelling. Zie [](#reading).

Swipes met twee vingers scrollen de app of voeren SandFly-opdrachten uit; zie [](#gestures-two-finger-swipes). Swipes met drie en vier vingers voeren SandFly-opdrachten uit.

#### Heen-en-weergebaren en hoekgebaren {#gestures-two-direction}

Een heen-en-weergebaar swipet de ene kant op en terug zonder de vinger op te tillen, zoals **Omhoog, dan omlaag swipen**. Een hoekgebaar swipet de ene kant op en draait dan haaks af, zoals **Omlaag en naar rechts swipen**. Deze staan in de categorieën **Heen en weer met 1 vinger** en **Hoekgebaar met 1 vinger** van het scherm **Gebaren**.

**Hoekgebaar met 2 vingers** heeft acht hoekgebaren met twee vingers, zoals **Met 2 vingers omhoog en naar rechts swipen**. Deze doen standaard niets, werken alleen terwijl **Swipes met twee vingers in SandFly verwerken** aan staat, en zijn verborgen terwijl dit uit staat. Twee vingers die de ene kant op bewegen en terug zijn de schrobbeweging, dus er zijn geen heen-en-weergebaren met twee vingers.

**Veegbewegingen herkennen voor het loslaten** zet de heen-en-weergebaren en hoekgebaren met 1 vinger en de hoekgebaren met 2 vingers uit en verbergt ze. Zie [](#gestures-swipes-before-lift).

#### Swipes in drie delen {#gestures-three-part}

Een swipe in drie delen beweegt één vinger in drie richtingen zonder deze op te tillen, waarbij elk deel afbuigt van het vorige, zoals **Naar rechts, omhoog, dan naar rechts swipen** of **Omhoog, omlaag, dan omhoog swipen**. De 36 gebaren staan in de categorie **Swipes in drie delen** van het scherm **Gebaren**. Ze doen standaard niets, en een swipe in drie delen zonder opdracht wordt niet herkend. Elk deel heeft de lengte van een deel van een hoekgebaar nodig. **Veegbewegingen herkennen voor het loslaten** zet ze uit en verbergt ze. Niet op horloges.

#### Swipe en vasthouden {#gestures-swipe-and-hold}

Elke swipe met 1 vinger, heen-en-weerswipe en hoekswipe heeft een versie die eindigt met de vinger rustend op het scherm, zoals **Naar rechts swipen en vasthouden** of **Naar links en omhoog swipen en vasthouden**. Swipe, en houd de vinger dan stil: de opdracht wordt uitgevoerd wanneer de vasthoudtijd afloopt, voordat je de vinger optilt. Eerder optillen maakt er de gewone swipe van. Nadat de opdracht is uitgevoerd, verkent het bewegen van dezelfde vinger het scherm met **Verkennen na gebaren die vóór het optillen worden uitgevoerd** aan, zoals de app die de opdracht opende, en met **Optillen om te activeren** activeert optillen het item eronder; als de opdracht het cirkelmenu opende, beweegt de vinger in plaats daarvan in het menu.

**Swipen en vasthouden uitvoeren na optillen** voert de opdracht in plaats daarvan uit wanneer je de vinger na de vasthoudtijd optilt, en de vinger verkent niets voordat deze wordt opgetild. De vinger bewegen na de vasthoudtijd verandert het gebaar niet. De schakelaar staat op het scherm **Gebaren**, en bij elk gebarenprofiel, elke app in **Gebaren in apps** en elke regel van **Gebaren op items**, waar deze begint zoals het scherm **Gebaren** hem heeft. Een swipe en vasthouden volgt de schakelaar van het profiel, de app of de regel die de opdracht geeft; voor een opdracht van het scherm **Gebaren** of een script bepaalt het gebarenprofiel in gebruik. Standaard uit.

**Verkennen na gebaren die vóór het optillen worden uitgevoerd** geldt voor elk gebaar, behalve een swipe, dat zijn opdracht uitvoert terwijl de vinger nog op het scherm is, zoals een swipe en vasthouden of een dubbeltik en vasthouden ingesteld op **Toegewezen opdracht**. Met dit aan verkent het bewegen van de vinger nadat de opdracht is uitgevoerd het scherm. Een swipe die wordt uitgevoerd voordat je optilt, zoals met **Veegbewegingen herkennen voor het loslaten**, verkent nooit met de rest van de aanraking. Met dit uit doet de rest van de aanraking niets tot je de vinger optilt. Als de opdracht het cirkelmenu opende, beweegt de vinger in beide gevallen in het menu. De schakelaar staat op dezelfde schermen als **Swipen en vasthouden uitvoeren na optillen** en volgt dezelfde volgorde. Standaard aan.

Een pauze die korter is dan de vasthoudtijd op het punt waar een hoek- of heen-en-weerswipe afbuigt, blijft deel van die swipe. Een langere pauze is de swipe en vasthouden van de eerste richting, wanneer die een opdracht heeft.

Deze 16 gebaren staan aan het einde van de categorieën **1 vinger**, **Heen en weer met 1 vinger** en **Hoekgebaar met 1 vinger** en doen standaard niets. Een swipe en vasthouden zonder opdracht wordt niet herkend, zodat swipes werken zoals voorheen tot je er een toewijst. **Vasthoudtijd na een swipe** stelt de rest in; zie [](#gestures-timing). Niet op horloges.

#### Swipes in twee halen {#gestures-two-stroke}

Een swipe in twee halen is twee swipes met 1 vinger met de vinger opgetild ertussen, zoals **Naar rechts swipen, loslaten, dan omhoog swipen**. Elke swipe kan een swipe in één richting, een heen-en-weerswipe of een hoekswipe zijn, zoals **Omhoog en naar links swipen, loslaten, dan naar rechts swipen** of **Omhoog swipen, loslaten, dan naar rechts en omlaag swipen**, wat 256 gebaren maakt, inclusief dezelfde swipe twee keer. Ze doen standaard niets. Op het scherm **Gebaren** staan de 16 die zijn opgebouwd uit swipes in één richting in de categorie **Swipes in twee halen**, die beginnen met een swipe in één richting en eindigen met een heen-en-weer- of hoekswipe staan in **Swipes in twee halen die eindigen met heen en weer of hoekgebaar**, en de andere staan in een categorie per eerste swipe, zoals **Swipes in twee halen, beginnend met Omhoog en naar links swipen**.

Ze werken alleen terwijl **Tijd tussen swipes in twee halen** is ingesteld; zie [](#gestures-timing). Terwijl dit **Uit** staat, zijn de categorieën voor swipes in twee halen verborgen. De tweede swipe moet binnen die tijd na het optillen van de eerste beginnen. Na een swipe wacht SandFly alleen op een tweede swipe wanneer een swipe in twee halen die met die swipe begint een opdracht heeft, in de gebarenindeling, het gebarenprofiel in gebruik of de gebaren van de app; andere swipes worden meteen uitgevoerd. Wanneer de tijd verstrijkt, of de volgende aanraking is een tik, verkennen via aanraking of een gebaar met meer vingers, wordt de eerste swipe uitgevoerd als een gewone swipe.

Een swipe in twee halen die begint met een heen-en-weer- of hoekswipe laat geen swipe in één richting wachten op een tweede swipe, zodat opdrachten op swipes in twee halen kunnen staan terwijl swipes in één richting meteen worden uitgevoerd. Een heen-en-weer- of hoekswipe in een swipe in twee halen met een opdracht wordt herkend, ook wanneer deze zelf geen opdracht heeft. **Veegbewegingen herkennen voor het loslaten** zet de swipes in twee halen met een heen-en-weer- of hoekswipe uit en verbergt ze. Niet op horloges.

### Rotor {#gestures-rotor}

Draai twee vingers op het scherm als een wijzerplaat om een leesinstelling te kiezen: met de klok mee voor de volgende leesinstelling en tegen de klok in voor de vorige. Swipe dan omhoog of omlaag om de waarde ervan te veranderen. Leesinstellingen worden beschreven in [](#commands).

Elke stap van de draai beweegt één leesinstelling, zodat je kunt blijven draaien om verder te bewegen. **Gebaren** > **Rotordraaiing per stap**, onder **2 vingers**, stelt de stap in van 15 tot 60 graden. De standaardwaarde is 30 graden, een twaalfde van een omwenteling. Kies een grotere stap als je vaak voorbij de gewenste leesinstelling beweegt. Scrollen met twee vingers draait de rotor niet.

Je kunt andere opdrachten toewijzen aan **Draai met 2 vingers met de klok mee** en **Draai met 2 vingers tegen de klok in**.

### Schrobben, knijpen en spreiden {#gestures-scrub-pinch-spread}

Om te schrobben, beweeg je twee vingers snel de ene kant op over het scherm en terug, elke streek ongeveer een centimeter lang. Standaard gaat de schrobbeweging terug. Twee vingers die slechts één kant op bewegen, scrollen nog steeds. Terwijl een schrobbeweging nog mogelijk is, kan een zijwaartse scroll met twee vingers tot ongeveer een halve seconde wachten voordat deze begint.

**Knijp met 2 vingers**, **Uiteenspreiden met 2 vingers** en dezelfde gebaren met 3 en 4 vingers doen standaard niets. Een knijp- of spreidbeweging telt zodra de vingers ongeveer een halve centimeter naar of van hun midden af zijn bewogen, zonder dat ze samen bewegen of veel draaien. Terwijl een knijp- of spreidbeweging met twee vingers een opdracht heeft, wacht een beweging met twee vingers die meer knijpt dan beweegt voordat deze de app bereikt, zodat apps die met twee vingers inzoomen misschien niet inzoomen tot beide op **Niet toegewezen** staan.

De schrobbeweging, knijpen en spreiden staan niet op horloges.

### Randgebaren {#gestures-edges}

Randgebaren beginnen precies aan de rand van het scherm, zoals op de navigatiebalk met gebaren of de statusbalk. Ze staan in de categorie **Randen** van het scherm **Gebaren** en staan niet op horloges. **Android-navigatiegebaren gebruiken** zet ze uit en verbergt ze; zie [](#gestures-android-navigation).

#### Van een rand naar binnen bewegen {#gestures-edges-slide-in}

Beweeg één vinger vanaf een rand naar binnen:

- **Veeg omhoog vanaf de onderrand**: na ongeveer 1 cm speelt SandFly een klik zoals een thuisknop. Til daar je vinger op om naar het startscherm te gaan. Blijf nog ongeveer 4 cm verder bewegen tot een tweede klik, en til daar je vinger op voor **Veeg lang omhoog vanaf de onderrand**, wat de recente apps opent.
- **Veeg naar beneden vanaf linksboven** opent meldingen en **Veeg naar beneden vanaf rechtsboven** opent snelle instellingen, na dezelfde eerste klik. **Veeg lang naar beneden vanaf linksboven** en **Veeg lang naar beneden vanaf rechtsboven**, bij de tweede klik, doen standaard niets.
- Naar rechts vanaf de linkerrand en naar links vanaf de rechterrand. De bovenste en onderste helft van elke zijrand zijn afzonderlijke gebaren, elk met een korte en een lange swipe, zoals **Veeg naar rechts vanaf de linkerrand, bovenste helft**. Deze doen standaard niets.

Alleen bewegingen met een opdracht klikken. Een beweging zonder opdracht bij de eerste klik blijft een gewone swipe tot de tweede klik; een lange swipe zonder opdracht heeft geen tweede klik. Optillen voor de eerste klik maakt een gewone swipe.

Teruggaan van de tweede klik naar de eerste speelt één korte tik, en teruggaan naar de rand speelt er twee; optillen bij de rand annuleert het gebaar. Het aanraken van de rand, de eerste klik en de tweede klik spelen elk een geluid dat bij elke fase stijgt. De geluiden en trillingen kunnen worden uitgezet in **Afzonderlijke geluiden en trillingen**; zie [](#sound).

Een beweging die weg van de rand begint, of die langer dan ongeveer een halve seconde duurt om de eerste klik te bereiken, is een gewone swipe of verkennen via aanraking. Een vinger die 0,2 seconden bij de rand rust, start verkennen via aanraking.

In een hoek bepaalt de richting van de beweging welk gebaar het is. Een beweging die bij twee gebaren past, gebruikt de boven- of onderrand, en een beweging naar binnen gaat voor een beweging langs een rand.

#### Langs een rand bewegen {#gestures-edges-slide-along}

Je kunt ook één vinger langs een rand bewegen: omhoog of omlaag langs de linker- of rechterrand, of naar links of rechts langs de boven- of onderrand, zoals **Veeg omhoog langs de linkerrand**. Begin precies aan de rand en houd je vinger er dicht bij. De opdracht wordt uitgevoerd wanneer je optilt na het bewegen over de afstand tot de eerste klik. Deze gebaren doen standaard niets en spelen geen randgeluiden of trillingen.

#### Langs een rand scrollen {#gestures-edges-scroll}

Om apps met één vinger langs een rand te scrollen, zet **Scrollen met één vinger langs de linkerrand**, **Scrollen met één vinger langs de rechterrand**, **Scrollen met één vinger langs de bovenrand** of **Scrollen met één vinger langs de onderrand** aan onder **Randen**. Deze staan allemaal standaard uit. Een beweging langs die rand verplaatst dan de inhoud van de app met de vinger mee, zoals een beweging met twee vingers doet: omhoog en omlaag langs de linker- en rechterrand, naar links en rechts langs de boven- en onderrand.

Terwijl een rand scrolt, worden de gebaren die er langs bewegen niet gebruikt. Bewegingen vanaf de rand naar binnen blijven gebaren, en dat geldt ook voor bewegingen omhoog en omlaag vanaf de hoeken.

#### Randmenu's {#gestures-edge-menus}

De linker-, rechter-, boven- en onderrand kunnen elk een menu van opdrachten zijn. Zo stel je een randmenu in:

1. Ga naar **Gebaren** > **Randen** > **Menu linkerrand**, **Menu rechterrand**, **Menu bovenrand** of **Menu onderrand**.
2. Zet **Linkerrand als menu gebruiken** aan, of de schakelaar van die rand.
3. Kies **Commando toevoegen**, en kies een opdracht uit dezelfde lijst als voor gebaren. Opdrachten die al in het menu staan, worden niet vermeld. De lijst blijft open, zodat je meer opdrachten kunt kiezen; ga terug als je klaar bent. Een menu heeft maximaal 20 opdrachten.

Elke opdracht heeft **Commando wijzigen**, **Omhoog verplaatsen**, **Omlaag verplaatsen**, **Naar boven verplaatsen**, **Naar onder verplaatsen**, **Verplaatsen vóór…** en **Verwijderen**. **Verplaatsen vóór…** vermeldt de andere items van het menu en verplaatst de opdracht direct vóór het item dat je kiest. Na een verplaatsing meldt SandFly de nieuwe positie, zoals "Positie 1 van 15".

Om het menu te gebruiken, begin je precies aan de rand en beweeg je erlangs: omhoog of omlaag langs de linker- en rechterrand, naar links of rechts langs de boven- en onderrand. De opdrachten verdelen de lengte van de rand gelijk, vanaf boven of vanaf links, zodat elke opdracht altijd op dezelfde plek staat. SandFly spreekt de naam van elke opdracht uit met een tikgeluid wanneer de vinger deze bereikt, en optillen voert de opdracht onder de vinger uit. Opdrachten die een profiel wijzigen of een app openen, beginnen met de naam, zoals "Spaans, stemprofiel" of "Gmail", en de opdrachten voor weblijsten laten "Tonen" weg, zoals "Lijst met links". Meer dan drie keer de randbreedte, en minstens 1,5 cm, naar binnen bewegen zegt "Annuleren", en daar optillen voert niets uit; teruggaan naar de rand keert terug naar de opdrachten.

De menu's van de linker- en rechterrand beginnen op enige afstand van de hoeken, die bij de boven- en onderrand horen. De menu's van de boven- en onderrand beginnen overal langs de rand, ook in de hoeken.

Terwijl een rand een menu is, worden de gebaren die er langs bewegen en het scrollen er langs niet gebruikt. Bewegingen vanaf die rand naar binnen blijven gebaren, tenzij het menu vanaf de rand naar binnen gaat, zoals hieronder beschreven. Een beweging die op het toetsenbord begint, is geen menu, zodat de toetsen aan de rand als gewoonlijk typen, ook bij een menu aan de onderrand.

Om in plaats daarvan vanaf de rand naar binnen te bewegen, zet je **Vanaf de rand naar binnen schuiven** aan op hetzelfde scherm; dit kan worden gewijzigd terwijl de rand een menu is. Elke rand heeft zijn eigen schakelaar, standaard uit. Begin precies aan de rand en beweeg naar binnen, naar het midden van het scherm. Het menu begint bij de afstand tot de eerste klik, en de opdrachten verdelen de rest van de breedte, of van de hoogte bij de boven- en onderrand, gelijk, van de afstand tot de eerste klik tot de andere rand van het scherm, zodat elke opdracht altijd op dezelfde plek staat. Terugbewegen naar de rand gaat terug door de opdrachten. Meer dan drie keer de randbreedte, en minstens 1,5 cm, dwars op de beweging bewegen zegt "Annuleren", en daar optillen voert niets uit; terugbewegen keert terug naar de opdrachten. Het menu vervangt dan de bewegingen vanaf die rand naar binnen, ook vanuit de hoeken, en de gebaren en scripts die ze gebruiken, zoals Home en Overzicht vanaf de onderrand of het meldingenscherm vanaf de bovenrand. In een hoek gaat een beweging vanaf de zijrand naar binnen met een gebaar voor een menu langs de boven- of onderrand. De gebaren die langs de rand bewegen en het scrollen langs de rand werken weer. Met scrollen langs die rand aan scrolt een beweging naar binnen die vroeg langs de rand afdrijft in plaats daarvan.

#### Een menu aan een zijrand in helften splitsen {#gestures-edge-menu-halves}

De menu's van de linker- en rechterrand kunnen worden gesplitst in een bovenste en een onderste helft, elk met eigen opdrachten:

1. Ga naar **Gebaren** > **Randen** > **Menu linkerrand** of **Menu rechterrand**.
2. Zet **Splitsen in bovenste en onderste helft** aan. Dit kan worden gewijzigd terwijl de rand een menu is.

Het scherm toont dan **Bovenste helft** en **Onderste helft**, elk met zijn opdrachten en submenu's, **Commando toevoegen** en **Submenu toevoegen**. De opdrachten die het menu al had, gaan naar de bovenste helft. Elke helft bevat maximaal 20 items. Als je de schakelaar uitzet, blijft de onderste helft bewaard en wordt alleen de bovenste helft gebruikt.

Met **Vanaf de rand naar binnen schuiven** aan gaat een beweging naar binnen vanaf de bovenste helft van de rand door de opdrachten van de bovenste helft, en een beweging naar binnen vanaf de onderste helft door die van de onderste helft. Een beweging naar binnen vanaf een helft zonder opdrachten is een randgebaar, zoals **Veeg naar rechts vanaf de linkerrand, onderste helft**. Met **Vanaf de rand naar binnen schuiven** uit verdelen de opdrachten van de bovenste helft de bovenste helft van de rand gelijk, en die van de onderste helft de onderste helft; langs de rand bewegen gaat van de ene helft naar de andere.

**Toevoegen aan randmenu** op het scherm van een opdracht vermeldt de helften afzonderlijk, zoals **Menu linkerrand** > **Bovenste helft**. Een submenu dat vanuit een van beide helften, of vanaf de andere rand, wordt geopend, gebruikt de hele rand tot de rand terugkeert naar zijn eigen menu.

#### Submenu's in randmenu's {#gestures-edge-submenus}

Een randmenu kan submenu's bevatten, en een submenu kan opdrachten en meer submenu's bevatten. Kies **Submenu toevoegen** op het scherm van het menu en typ een naam. Een submenu bevat maximaal 20 items en is een van de 20 items van het menu waarin het staat. Elk submenu heeft **Openen**, dezelfde verplaatsacties als een opdracht, **Hernoemen** en **Verwijderen**. Het scherm van een submenu heeft **Openen aan de andere rand**, standaard uit, **Commando toevoegen**, **Submenu toevoegen**, **Hernoemen** en **Verwijderen**.

SandFly spreekt een submenu uit met "menu" achter de naam, zoals "Media-menu". Optillen erop opent het:

- Met **Openen aan de andere rand** uit vervangen de items van het submenu de items op dezelfde rand.
- Met **Openen aan de andere rand** aan komen de items van het submenu op de tegenoverliggende rand: rechts voor links, onder voor boven, en andersom. Die rand toont ze ook als die geen menu is. De rand waarop het submenu werd gekozen, behoudt zijn items.

SandFly spreekt dan het submenu en de rand ervan uit, zoals "Media-menu, rechterrand". De items verdelen de rand zoals de eigen opdrachten van het menu, en gaan langs de rand of ervan naar binnen zoals het menu van waaruit het submenu werd geopend. Optillen op een opdracht voert die uit, en beide randen keren terug naar hun eigen menu. Optillen waar SandFly "Annuleren" zegt, zet die rand terug op het vorige menu en spreekt de naam daarvan uit. Elke andere aanraking, zoals een swipe of verkennen via aanraking, sluit alle open submenu's. Een submenu zonder opdrachten wordt uit het menu weggelaten.

#### Randinstellingen {#gestures-edge-settings}

Onder **Randen** op het scherm **Gebaren**:

- **Randbreedte**: hoe ver van de rand een aanraking kan beginnen, van 0,2 tot 2 cm. De standaardwaarde is 0,5 cm.
- **Afstand tot eerste klik**: hoe ver je vanaf de rand, of er langs, beweegt tot de eerste klik, van 0,5 tot 2 cm. De standaardwaarde is 1 cm.
- **Afstand van de eerste tot de tweede klik**: hoe ver je verder beweegt tot de tweede klik, van 1 tot 5 cm. De standaardwaarde is 4 cm.
- **Opdracht uitspreken bij elke klik**: bij elke klik van een beweging vanaf een rand naar binnen spreekt SandFly de opdracht uit die optillen daar uitvoert, zoals "Home". Standaard uit.

### Hoekgebaren {#gestures-corners}

Elke hoek van het scherm heeft vijf gebaren met 1 vinger, onder **Hoeken**: tikken, dubbeltikken, 3 keer tikken, dubbeltikken en vasthouden, en 3 keer tikken en vasthouden, zoals **Dubbeltikken in de hoek linksboven**. Deze doen standaard niets. **Android-navigatiegebaren gebruiken** zet ze uit en verbergt ze; zie [](#gestures-android-navigation).

Een hoek zonder toegewezen opdracht werkt als gewoonlijk. In een hoek met een toegewezen opdracht zijn tikken die SandFly niet gebruikt gewone tikken: een dubbeltik activeert nog steeds. Een dubbeltik wacht alleen op een derde tik terwijl de hoek een opdracht voor 3 keer tikken heeft. Een aanraking die beweegt, een vinger toevoegt, of rust zonder vasthoudgebaar is een gewone aanraking, zodat swipes en randgebaren vanuit de hoek nog steeds werken. Hoekgebaren beginnen niet op het toetsenbord.

- **Hoekgrootte**: de grootte van het vierkant bij elke hoek, van 0,5 tot 2 cm. De standaardwaarde is **Zelfde als randbreedte**, wat minstens 0,5 cm is.
- **Maximale tiktijd in hoek**: hoe lang een tik in een hoek ingedrukt kan blijven voordat deze als vasthouden telt, van 0,15 tot 0,5 seconden. De standaardwaarde is **Systeemstandaard**. Een tik waarvan het vasthoudgebaar een opdracht heeft, wordt dat vasthoudgebaar na **Vasthoudtijd bij tikken en vasthouden** als die korter is.

Niet op horloges.

### Tikken, dan swipen {#gestures-tap-then-swipe}

De categorie **Tikken, dan swipen** heeft gebaren die één, twee of drie keer tikken met twee, drie of vier vingers en dan swipen met net zoveel vingers, zoals **Dubbeltikken, dan omhoog swipen met 2 vingers**, in de categorieën **2 vingers**, **3 vingers** en **4 vingers** erbinnen. De categorie **Tikken met 2 vingers, swipen met 1 vinger** erbinnen heeft gebaren die tikken met twee vingers en dan swipen met één vinger, zoals **Tikken met 2 vingers, dan omhoog swipen met 1 vinger**. Deze doen standaard niets.

De swipe is de volgende aanraking na de laatste tik en moet binnen 0,25 seconden daarna beginnen. Terwijl een van deze gebaren een opdracht heeft, wachten de tikken waarmee het begint op de swipe. Niet op horloges.

### Vasthoudgebaren {#gestures-hold}

Een vasthoudgebaar is één vinger die op het scherm wordt vastgehouden terwijl andere vingers tikken of swipen, zoals **Vasthouden, dan naar rechts swipen met 1 vinger**. De vastgehouden vinger blijft op het scherm, zodat het gebaar kan worden herhaald: houd één vinger vast, swipe met een andere naar rechts, en swipe opnieuw naar rechts. De categorie **Vasthouden, dan gebaar** heeft deze gebaren in de categorieën **1 vinger**, **2 vingers**, **3 vingers**, **Randen** en **Hoeken** erbinnen:

- Met 1, 2 of 3 vingers: tikken, dubbeltikken en 3 keer tikken, de swipes omhoog, omlaag, naar links en naar rechts, en de heen-en-weer- en hoekswipes, zoals **Vasthouden, dan omhoog en naar links swipen met 2 vingers**.
- Met 2 vingers: **Vasthouden, dan met de klok mee draaien met 2 vingers** en **Vasthouden, dan tegen de klok in draaien met 2 vingers**. De twee vingers draaien om elkaar heen, zoals bij de rotor. De eerste stap komt na een draai van 20 graden, en elke volgende stap na **Rotordraaiing per stap**, zolang de vingers op het scherm blijven.
- Randen: een swipe naar binnen vanaf elke rand, en een swipe langs elke rand, zoals **Vasthouden, dan omhoog swipen vanaf de onderrand** en **Vasthouden, dan omlaag swipen langs de rechterrand**. De swipe begint binnen de randzone; zie [](#gestures-edge-settings).
- Hoeken: tikken, dubbeltikken en 3 keer tikken in elke hoek, zoals **Vasthouden, dan tikken in de hoek linksboven**. De hoekgrootte is die van hoekgebaren.

Ze doen standaard niets. SandFly herkent ze alleen terwijl een van deze gebaren een opdracht heeft, en alleen wanneer de vastgehouden vinger, buiten het toetsenbord en zonder swipe, **Tijd tussen tikken met één vinger** plus 0,05 seconden op het scherm is geweest, standaard 0,3 seconden, voordat de volgende vinger het scherm raakt. Het gebaar wordt uitgevoerd wanneer de vingers ervan worden opgetild. Terwijl de andere vingers op het scherm zijn, en na een uitgevoerd gebaar tot de vastgehouden vinger ongeveer 1 cm beweegt, verplaatst de vastgehouden vinger de toegankelijkheidsfocus niet, en optillen ervan activeert niets.

Elk van deze gebaren kan ook een opdracht hebben voor de vinger die in één helft of kwart van het scherm wordt vastgehouden, in de categorieën **Vasthouden in bovenste helft, dan gebaar**, **Vasthouden in onderste helft, dan gebaar**, **Vasthouden in linkerhelft, dan gebaar**, **Vasthouden in rechterhelft, dan gebaar**, **Vasthouden in kwart linksboven, dan gebaar**, **Vasthouden in kwart rechtsboven, dan gebaar**, **Vasthouden in kwart linksonder, dan gebaar** en **Vasthouden in kwart rechtsonder, dan gebaar**, zoals **Vasthouden in bovenste helft, dan naar rechts swipen met 1 vinger**. Waar de vastgehouden vinger is wanneer de andere vingers het scherm raken, bepaalt welke. De opdracht van het kwart wordt als eerste uitgevoerd; zonder die opdracht de opdracht van de bovenste of onderste helft, dan van de linker- of rechterhelft, en dan de opdracht van **Vasthouden, dan gebaar**.

Een tik met één vinger is een gesplitste tik, die het item onder de vastgehouden vinger activeert, tenzij **Vasthouden, dan tikken met 1 vinger** een opdracht heeft. Niet op horloges.

Om vasthoudgebaren te oefenen, gebruik je de groepen **Vasthouden, dan gebaar** en **Vasthouden in een helft of kwart, dan gebaar** van de gebarentrainer, of **Gebaar proberen** in de lijst met opdrachten van een vasthoudgebaar. Zie [](#gestures-trainer).

### Tikken op achterkant {#gestures-back-tap}

Tik twee, drie of vier keer op de achterkant van de telefoon met een vinger om **Dubbeltikken op achterkant**, **3 keer tikken op achterkant** of **4 keer tikken op achterkant** uit te voeren, onder **Tikken op achterkant** op het scherm **Gebaren**. Deze doen standaard niets. SandFly herkent de tikken met de versnellingsmeter, alleen terwijl het scherm aan staat, SandFly niet is gepauzeerd en een tik op de achterkant een opdracht heeft of een actief script deze gebruikt. Tikken terwijl je het scherm aanraakt, tellen niet.

**Gevoeligheid van tikken op achterkant** stelt in hoe hard een tik moet zijn: **Laag** heeft de hardste tikken nodig, **Hoog** de lichtste. De standaardwaarde is **Gemiddeld**. Verhoog dit als tikken worden gemist, en verlaag het als tikken op de achterkant worden uitgevoerd wanneer je de telefoon neerlegt of draagt. Het is één instelling voor alle tikken op de achterkant, ook getoond in de categorie **Tikken op achterkant** van elk gebarenprofiel, en op het scherm van een app in **Gebaren in apps** of van een regel in **Gebaren op items** met een tik op de achterkant.

Tikken wachten alleen op een volgende tik terwijl een gebaar met meer tikken een opdracht heeft of een actief script dit gebruikt: een dubbele tik wordt sneller uitgevoerd wanneer **3 keer tikken op achterkant** en **4 keer tikken op achterkant** geen opdracht hebben. Tikken op de achterkant staan niet op horloges of tv's. Tikken op de achterkant werken nog terwijl aanraking is vergrendeld; zie [](#touch).

### Schudden {#gestures-shake}

Schud de telefoon snel heen en weer om **Schudden** uit te voeren, onder **Schudden** op het scherm **Gebaren**. Dit doet standaard niets. Een schudbeweging is minstens twee slagen in elke richting binnen ongeveer twee derde van een seconde. Schudden dat doorgaat, voert **Schudden** één keer uit; de volgende schudbeweging telt nadat de telefoon een moment stil heeft gelegen. SandFly herkent schudbewegingen met de versnellingsmeter, alleen terwijl het scherm aan staat, SandFly niet is gepauzeerd en **Schudden** een opdracht heeft of een actief script dit gebruikt.

**Gevoeligheid van schudden** stelt in hoe hard de telefoon moet worden geschud: **Laag** heeft de hardste schudbewegingen nodig, **Hoog** de lichtste. De standaardwaarde is **Gemiddeld**. Het is één instelling voor alle schudbewegingen, ook getoond in de categorie **Schudden** van elk gebarenprofiel, en op het scherm van een app in **Gebaren in apps** of van een regel in **Gebaren op items** met **Schudden**.

Schudden staat niet op horloges of tv's, en werkt terwijl aanraking is vergrendeld.

### Vingerafdrukgebaren {#gestures-fingerprint}

Op telefoons waarvan de vingerafdruksensor swipes meldt, heeft de categorie **Vingerafdrukgebaren** **Omhoog swipen over vingerafdruksensor**, **Omlaag swipen over vingerafdruksensor**, **Links swipen over vingerafdruksensor** en **Rechts swipen over vingerafdruksensor**. De categorie is verborgen op andere telefoons. Gebarenprofielen veranderen vingerafdrukgebaren niet.

### Het scherm Gebaren {#gestures-screen}

**Gebaren** in de instellingen voor SandFly heeft, van boven naar onder:

- **Zoeken**: een veld dat bovenaan blijft terwijl de lijst scrolt. Terwijl je typt, vermeldt het de gebaren met elk getypt woord in hun naam of in de opdracht die ze uitvoeren, in plaats van de lijst van het scherm, en zegt SandFly hoeveel er zijn gevonden. Een gebaar kiezen opent de lijst met opdrachten ervan. Maak het veld leeg om de lijst van het scherm weer te zien. Zie [](#getting-started-search).
- **Gebaar uitvoeren**: opent de lijst met opdrachten van het gebaar dat je maakt. Zie [](#gestures-perform).
- **Gebaren oefenen**: opent een pagina waar SandFly zegt wat elk gebaar dat je maakt doet. Zie [](#gestures-practice).
- **Gebarentrainer**: zie [](#gestures-trainer).
- **Instellingen voor gebaren resetten**: zie [](#gestures-reset).
- **Exporteren naar bestand** en **Importeren uit bestand**: zie [](#gestures-files).
- **Gebarenindeling** en **Swipes met twee vingers in SandFly verwerken**: zie [](#gestures-layout) en [](#gestures-two-finger-swipes).
- De tijdsinstellingen: zie [](#gestures-timing).
- **Veegbewegingen herkennen voor het loslaten**: zie [](#gestures-swipes-before-lift).
- **Android-navigatiegebaren gebruiken**: zie [](#gestures-android-navigation).
- **Gebaren spiegelen in talen van rechts naar links**: zie [](#gestures-mirror-rtl).
- **Gebaren in apps**, **Gebaren op items**, **Gebarenprofielen**, **Volgorde van gebaren**, **Snelle taken** en **App-snelkoppelingen**: zie [](#gestures-in-apps), [](#gestures-on-items), [](#gestures-profiles), [](#gestures-order), [](#gestures-quick-tasks) en [](#gestures-app-shortcuts).
- De gebarencategorieën: **1 vinger**, **Heen en weer met 1 vinger**, **Hoekgebaar met 1 vinger**, **Randen**, **Hoeken**, **2 vingers**, **Hoekgebaar met 2 vingers**, **3 vingers**, **4 vingers**, **Tikken, dan swipen** (met **2 vingers**, **3 vingers**, **4 vingers** en **Tikken met 2 vingers, swipen met 1 vinger** erbinnen), **Vasthouden, dan gebaar** en een categorie **Vasthouden in …, dan gebaar** voor elke helft en elk kwart van het scherm (elk met **1 vinger**, **2 vingers**, **3 vingers**, **Randen** en **Hoeken** erbinnen), **Vingerafdrukgebaren**, **Tikken op achterkant**, **Schudden**, **Swipes in drie delen**, **Swipes in twee halen**, **Swipes in twee halen die eindigen met heen en weer of hoekgebaar** en een categorie **Swipes in twee halen, beginnend met** voor elke heen-en-weer- en hoekswipe.

De categorieën zijn ingeklapt telkens wanneer het scherm opent. Activeer een categorie om deze uit te vouwen. Elk gebaar in een categorie toont de opdracht die het uitvoert. Als je terugkeert uit de lijst met opdrachten van een gebaar, ook een die met **Gebaar uitvoeren** is geopend, is de categorie van het gebaar uitgevouwen en staat de focus op het gebaar. Als je terugkeert naar de gebaren die **Zoeken** heeft gevonden, staat de focus op het gebaar dat je koos.

Op een horloge heeft het scherm ook **Gebaren reserveren voor Vibration Watch**; zie [](#devices).

#### Een gebaar kiezen door het uit te voeren {#gestures-perform}

**Gebaar uitvoeren** kiest een gebaar door het te maken, in plaats van het in een lijst te zoeken. Het staat bovenaan:

- **Gebaar kiezen** en **Snelle taken-gebaar kiezen** op het scherm van een opdracht in **Commando's**. SandFly vraagt dan of het gebaar moet worden toegewezen, of dat de opdracht die het uitvoert moet worden vervangen. Zie [](#commands-assign).
- **Gebaar kiezen** op het scherm van een regel in **Gebaren op items**. De lijst met categorieën van opdrachten opent dan, met de naam van het gebaar als titel. Zie [](#gestures-on-items).
- Het scherm **Gebaren**, het scherm van een gebarenprofiel, het scherm van een app in **Gebaren in apps** en **Gebaren** > **Snelle taken**. De lijst met opdrachten van het gebaar opent dan.
- **Gebaar** onder **Standaardwaarden bij delen** op het scherm van een opdracht van een gebouwd script. SandFly vraagt dan of het het standaardgebaar moet worden. Zie [](#scripts-builder-commands).

Nadat je **Gebaar uitvoeren** kiest, opent het dialoogvenster **Gebaar uitvoeren**. Maak het gebaar. De opdracht ervan wordt niet uitgevoerd.

Een gebaar dat niet in de lijst staat, voert zijn opdracht ook niet uit. SandFly zegt "Kan … niet toewijzen" met de naam van het gebaar, en wacht op het volgende gebaar. Een dubbeltik activeert als gewoonlijk, zodat je **Annuleren** kunt activeren. Het dialoogvenster sluit na 10 seconden zonder gebaar, en SandFly zegt "Geen gebaar in 10 seconden". Het sluit ook met **Annuleren**, de knop Terug, een ander venster ervoor of het uitgaan van het scherm.

Terwijl het dialoogvenster open is, herkent SandFly elk gebaar van de lijst, ook gebaren zonder opdracht, zoals randgebaren, knijpbewegingen, swipe en vasthouden, tikken op de achterkant en schudden. **Tikken met 4 vingers op bovenste helft**, **Tikken met 4 vingers op onderste helft** en **Dubbeltikken met 2 vingers, boven en onder** worden alleen herkend terwijl ze een opdracht hebben; anders zijn het een tik met vier vingers en een dubbeltik met twee vingers. Swipes met twee vingers kunnen hier niet worden gemaakt terwijl ze in de app scrollen; kies ze in de lijst. Vingerafdrukgebaren worden alleen herkend terwijl een ervan een opdracht heeft. Op een rand die een randmenu is, opent het menu en wordt niets gekozen.

**Gebaar uitvoeren** is alleen beschikbaar terwijl SandFly aan staat.

#### Gebarenindeling {#gestures-layout}

**Gebarenindeling** kiest de gebaren waarvan het scherm **Gebaren** uitgaat:

- **SandFly-gebaren**: de standaardgebaren van SandFly.
- **VoiceOver-gebaren**: de gebaren van VoiceOver op iPhone, zoals een tik met twee vingers om spraak te pauzeren, een dubbeltik met twee vingers voor **Dicteren, media afspelen of pauzeren**, swipes met drie vingers om te scrollen en een tik met drie vingers voor **Positie uitspreken**. Gebaren die VoiceOver niet heeft, staan op **Niet toegewezen**, en je kunt ze toewijzen.
- **BlackBerry-gebaren**: gebaren die lijken op die van de BlackBerry 10 Screen Reader (BlackBerry 10 OS 10.3). Niet elk gebaar is hetzelfde. Naar rechts en links swipen beweegt volgens de navigatie-instelling, en omhoog en omlaag swipen kiest de volgende en vorige navigatie-instelling, zoals tekens, woorden of regels. Omlaag en dan naar links swipen pauzeert spraak, omlaag en dan naar rechts swipen start Snelle taken, omlaag en dan omhoog swipen zegt de tijd en datum, en omhoog en dan omlaag swipen zegt de status. Een tik met twee vingers zegt de titel van het scherm, een dubbeltik met twee vingers is **Dicteren, media afspelen of pauzeren**, wat gesprekken beantwoordt en beëindigt, en dubbeltikken en vasthouden met twee vingers beëindigt een gesprek. Met twee vingers omhoog en omlaag swipen scrolt terug en vooruit, en met twee vingers omlaag en dan naar links swipen zet spraak aan of uit. Met drie vingers omlaag swipen leest vanaf het begin, en met drie vingers naar rechts en links swipen scrolt naar links en rechts. **Veeg naar beneden vanaf linksboven** en **Veeg naar beneden vanaf rechtsboven** openen snelle instellingen, en de lange swipes openen meldingen. Gebaren die de BlackBerry 10 Screen Reader niet heeft, staan op **Niet toegewezen**, en je kunt ze toewijzen. Zie [](#gestures-quick-tasks). Deze gebaren zijn waarschijnlijk onbekend als je BlackBerry 10 niet hebt gebruikt, dus het kiezen ervan opent het dialoogvenster **BlackBerry-gebaren gebruiken?**; selecteer **Gebruiken** om te bevestigen. Ze staan niet in het dialoogvenster **Gebaren kiezen**.

De eerste keer dat SandFly start, opent het dialoogvenster **Gebaren kiezen**, waar je **SandFly-gebaren** of **VoiceOver-gebaren** kiest. Elke indeling behoudt zijn eigen veranderingen, zodat terugschakelen de gebaren herstelt zoals jij ze hebt ingesteld. Het kiezen van een indeling zet **Swipes met twee vingers in SandFly verwerken** aan voor **VoiceOver-gebaren** en **BlackBerry-gebaren**, en uit voor **SandFly-gebaren**. Met **VoiceOver-gebaren** en **BlackBerry-gebaren** stuurt **Home** op het vergrendelscherm een swipe omhoog, wat de telefoon ontgrendelt of de pincode, het patroon of het wachtwoord toont. Gebaren in apps en gebarenprofielen zijn van toepassing op elke indeling.

#### Snelle taken {#gestures-quick-tasks}

**Snelle taken** lijkt op de modus Quick Tasks van de BlackBerry 10 Screen Reader. SandFly zegt "Snelle taken", en 3 seconden lang voeren de gebaren van **Gebaren** > **Snelle taken** de daar ingestelde opdrachten uit. Standaard voeren deze gebaren deze opdrachten uit:

| Gebaar | Opdracht |
| --- | --- |
| Omhoog swipen, omlaag swipen | Volume verhogen, Volume verlagen |
| Naar rechts swipen, naar links swipen | Spreeksnelheid verhogen, Spreeksnelheid verlagen |
| Met twee vingers omhoog swipen | Laatst uitgesproken woordgroep herhalen |
| Met twee vingers omlaag swipen | Laatst uitgesproken woordgroep spellen |
| Tik met twee vingers | Scherm verbergen of tonen |

Elk van deze gebaren geeft 3 seconden extra. Elk ander gebaar beëindigt Snelle taken en voert de eigen opdracht uit. Als de tijd om is, speelt SandFly het geluid **Snelle taken beëindigd** af en trilt de telefoon. In de BlackBerry-indeling is Snelle taken omlaag en dan naar rechts swipen. Wijs het in andere indelingen toe op het scherm **Gebaren**; het staat onder **SandFly** op het scherm **Commando's**.

**Gebaren** > **Snelle taken** vermeldt de gebaren in de categorieën van het scherm **Gebaren**, behalve tikken op de achterkant, schudden en vingerafdrukgebaren. De swipes met twee vingers en de gebaren van **Hoekgebaar met 2 vingers** worden ook vermeld met **Swipes met twee vingers in SandFly verwerken** uit. Activeer een gebaar om de opdracht ervan in Snelle taken te kiezen, of gebruik **Gebaar uitvoeren** bovenaan het scherm; zie [](#gestures-perform). **Niet in Snelle taken**, bovenaan de lijst, haalt het gebaar uit Snelle taken. **Niet toegewezen** laat het niets doen terwijl Snelle taken aan staat. **Snelle taken resetten** zet de standaardgebaren terug. Om de gebaren voor Snelle taken van één opdracht te kiezen, gebruik je de groep **Snelle taken** van de opdracht op het scherm **Commando's**; zie [](#commands-assign). Terwijl Snelle taken met een swipe met twee vingers of een hoekgebaar met 2 vingers aan staat, neemt SandFly swipes met twee vingers over, ook met **Swipes met twee vingers in SandFly verwerken** uit; een swipe met twee vingers die niet bij Snelle taken hoort, beëindigt ze, zoals andere gebaren. Zie [](#gestures-two-finger-swipes).

#### Swipes met twee vingers in SandFly verwerken {#gestures-two-finger-swipes}

Met **Swipes met twee vingers in SandFly verwerken** uit gaan swipes met twee vingers naar de app, die ermee scrolt, en tonen de vier swipes met twee vingers op het scherm **Gebaren** "niet aanpasbaar", behalve terwijl Snelle taken met een swipe met twee vingers aan staat; zie [](#gestures-quick-tasks). Met dit aan voeren swipes met twee vingers de opdrachten uit die erop zijn toegewezen, en zijn de gebaren van **Hoekgebaar met 2 vingers** beschikbaar. Op de pagina's van het startscherm sturen **Naar links scrollen** en **Naar rechts scrollen** een snelle veegbeweging met één vinger naar de startscherm-app, wat de pagina sneller verplaatst. Deze instelling heeft Android 11 of hoger nodig.

Elk gebarenprofiel, elke app in **Gebaren in apps** en elke regel van **Gebaren op items** heeft ook **Swipes met twee vingers in SandFly verwerken**, dat begint zoals het scherm **Gebaren** het heeft ingesteld. SandFly beslist bij het begin van elke aanraking: van het gebarenprofiel in gebruik, een regel waarvan het gefocuste item aan de voorwaarde voldoet en de getoonde app beslist de eerste, in de volgorde van **Volgorde van gebaren**, waarvan de schakelaar anders staat dan op het scherm **Gebaren**; zie [](#gestures-order). Het scherm van een profiel, app of regel toont de swipes met twee vingers en de gebaren van **Hoekgebaar met 2 vingers** terwijl de schakelaar ervan aan staat. Deze schakelaars hebben gebaarherkenning door SandFly nodig; zie [](#gestures-recognition). Met gebaarherkenning door Android geldt de schakelaar op het scherm **Gebaren** overal.

Op het vergrendelscherm en het startscherm sturen de scrollopdrachten swipes, welk gebaar ze ook uitvoert. Het gebaar voor **Omhoog scrollen** stuurt een swipe omhoog, wat de telefoon ontgrendelt of de pincode, het patroon of het wachtwoord toont, of de lijst met apps opent. Op het startscherm stuurt het gebaar voor **Omlaag scrollen** een swipe omlaag, wat het meldingenpaneel opent waar de startscherm-app dat doet, en sturen **Naar links scrollen** en **Naar rechts scrollen** een swipe over het scherm waar geen pagina meer is om naartoe te scrollen, zoals de pagina links van de eerste pagina in One UI Home. **Vooruit scrollen** en **Terug scrollen** op een rechte swipe doen hetzelfde als de scrollopdracht voor de richting van die swipe, zoals **Omhoog scrollen** voor de swipe omhoog met drie vingers van de VoiceOver-gebarenindeling. Lijsten in de startscherm-app, zoals de lijst met apps, de lijst met widgets en de instellingen, scrollen zoals in andere apps, en dat geldt ook voor een lijst op het vergrendelscherm, zoals de meldingen, tot die het einde bereikt.

#### Tijdsinstellingen {#gestures-timing}

- **Tijd tussen tikken met één vinger**: hoe lang SandFly wacht op een verdere tik voordat het besluit dat een gebaar met tikken met 1 vinger klaar is, van 0,1 tot 2 seconden. De standaardwaarde is 0,25 seconden. Een kortere tijd maakt dubbeltikken met 1 vinger sneller, maar een trage dubbeltik kan dan als twee tikken tellen. Met een langere tijd activeren twee tikken op een item binnen die tijd het item, en wachten hoektikken en tikken met meerdere vingers langer. Met een tijd langer dan 0,3 seconden focust een enkele tik het item onder de vinger 0,25 seconden nadat de vinger is opgetild, en een tweede tik binnen de tijd activeert dat item nog steeds. Tikken met twee of meer vingers laten altijd minstens 0,25 seconden tussen tikken toe.
- **Langste tik met één vinger**: hoe lang de vinger op het scherm kan blijven bij elke tik van een dubbeltik, 3 keer tikken of dubbeltikken en vasthouden met één vinger: **Systeemstandaard**, 0,15, 0,2 of 0,25 seconden. De standaardwaarde, **Systeemstandaard**, is de tiktime-out van Android, op de meeste telefoons 0,1 seconde. Een tik die langer op het scherm blijft, is geen tik, zodat een dubbeltik ermee niets doet. Kies een langere tijd als de gebarentrainer zegt dat de vinger bij een tik te lang op het scherm blijft. Met een langere tijd start een stilgehouden vinger pas na die tijd verkennen via aanraking, behalve op het toetsenbord.
- **Vasthoudtijd na een swipe**: hoe lang de vinger rust na een swipe voor een swipe en vasthouden-gebaar, van 0,1 tot 0,5 seconden. De standaardwaarde is 0,25 seconden. Zie [](#gestures-swipe-and-hold).
- **Swipen en vasthouden uitvoeren na optillen**: swipe en vasthouden-gebaren worden uitgevoerd wanneer de vinger wordt opgetild in plaats van wanneer de vasthoudtijd afloopt. Standaard uit. Zie [](#gestures-swipe-and-hold).
- **Verkennen na gebaren die vóór het optillen worden uitgevoerd**: de vinger bewegen nadat een gebaar vóór het optillen is uitgevoerd, verkent het scherm. Standaard aan. Zie [](#gestures-swipe-and-hold).
- **Vasthoudtijd bij tikken en vasthouden**: hoe lang de laatste tik van een gebaar met tikken en vasthouden, zoals de dubbeltik en vasthouden met één vinger die het gefocuste item aanraakt en vasthoudt, **Dubbeltikken en vasthouden met 2 vingers** of een dubbeltik en vasthouden in een hoek, op het scherm blijft voordat het gebaar wordt uitgevoerd, van 0,2 tot 2 seconden. De standaardwaarde, **Systeemstandaard**, is de vertraging voor aanraken en vasthouden van Android. Vasthouden met 2, 3 of 4 vingers duurt minstens 0,25, 0,35 of 0,45 seconden. 2 vingers 5 seconden vasthouden om SandFly uit te zetten verandert niet.
- **Dubbeltikken en vasthouden**: wat dubbeltikken en vasthouden met één vinger doet. **Lang indrukken en slepen**, de standaard, houdt een aanraking op het gefocuste item vast zolang de vinger op het scherm blijft, zodat de vinger bewegen het item sleept. **Toegewezen opdracht** voert de opdracht van het gebaar uit, **Tikken en vasthouden**, wat lang op het item drukt zonder te slepen. Terwijl afstandsbediening invoer doorgeeft aan de andere telefoon in de modus opdrachten of scherm, voert dubbeltikken en vasthouden altijd de opdracht uit.
- **Starttijd van gebaar**: hoe lang een swipe met 1 vinger kan duren om de eerste centimeter te bewegen, of 8,5 mm op horloges, voordat de aanraking verkennen via aanraking wordt, van 0,15 tot 2 seconden. De standaardwaarde is 0,15 seconden. Kies een langere tijd als trage swipes verkennen via aanraking starten.
- **Tijd tussen swipes in twee halen**: hoe lang na een swipe de tweede swipe van een swipe in twee halen kan beginnen: **Uit**, 0,25, 0,5, 1, 1,5 of 2 seconden. De standaardwaarde is **Uit**, wat swipes in twee halen uitzet en de categorieën ervan verbergt. Zie [](#gestures-two-stroke).

Deze instellingen hebben gebaarherkenning door SandFly nodig; zie [](#gestures-recognition). **Vasthoudtijd na een swipe**, **Swipen en vasthouden uitvoeren na optillen**, **Verkennen na gebaren die vóór het optillen worden uitgevoerd**, **Vasthoudtijd bij tikken en vasthouden**, **Dubbeltikken en vasthouden** en **Tijd tussen swipes in twee halen** staan niet op horloges.

#### Veegbewegingen herkennen voor het loslaten {#gestures-swipes-before-lift}

Met **Veegbewegingen herkennen voor het loslaten** aan voert een swipe met 1 vinger zijn opdracht uit zodra de vinger 1 cm heeft bewogen, voordat je deze optilt. Heen-en-weer- en hoekgebaren beginnen als een enkele swipe, zodat deze instelling de categorieën **Heen en weer met 1 vinger**, **Hoekgebaar met 1 vinger**, **Swipes in drie delen** en **Hoekgebaar met 2 vingers** en de categorieën voor swipes in twee halen met heen-en-weer- en hoekswipes uitzet en verbergt. Een swipe wacht nog steeds op het optillen wanneer de swipe en vasthouden van zijn richting een opdracht heeft, of wanneer een randgebaar nog mogelijk is. Dit staat standaard uit.

Met dit uit wordt een swipe ook voor het optillen uitgevoerd wanneer geen gebaar dat in die richting begint een opdracht heeft: geen heen-en-weer- of hoekgebaar, geen swipe en vasthouden van beide, en geen swipe in drie delen. Met **SandFly-gebaren** hebben de heen-en-weergebaren opdrachten; met **VoiceOver-gebaren** heeft geen van deze gebaren een opdracht.

Elk gebarenprofiel kan deze instelling voor zichzelf aan of uit zetten; zie [](#gestures-profiles). Niet op horloges.

#### Android-navigatiegebaren gebruiken {#gestures-android-navigation}

Met **Android-navigatiegebaren gebruiken** aan gaan aanrakingen die beginnen in de gebieden voor gebarennavigatie van Android aan de onder-, linker- en rechterrand van het scherm naar Android, zonder verkennen via aanraking. De navigatiegebaren van Android werken dan in elke app, ook in SandFly: omhoog swipen vanaf de onderkant voor **Home**, omhoog swipen vanaf de onderkant en vasthouden voor **Recente apps**, en naar binnen swipen vanaf de linker- of rechterrand voor **Terug**. Een tik in deze gebieden kan activeren wat onder de vinger staat zonder het eerst te focussen. Android bepaalt de grootte van de gebieden.

De instelling zet de categorieën **Randen** en **Hoeken**, en de rand- en hoekgroepen van de gebarentrainer, uit en verbergt ze. Ze geldt bij elke navigatiemodus van Android; bij navigatie met drie knoppen gaan tikken op de navigatiebalk naar Android zonder verkennen via aanraking. Standaard uit. Heeft Android 11 of hoger nodig. Niet op horloges of tv's.

#### Gebaren spiegelen in talen van rechts naar links {#gestures-mirror-rtl}

Bij een taal die van rechts naar links wordt geschreven, zoals Hebreeuws of Arabisch, spiegelt SandFly gebaren zoals het scherm gespiegeld is: naar links swipen voert de opdracht van **Naar rechts swipen** op het scherm **Gebaren** uit, naar rechts swipen die van **Naar links swipen**, en hetzelfde geldt voor naar links en dan naar rechts swipen, naar rechts en dan naar links swipen, en swipen en vasthouden van elk daarvan. Naar links swipen verhoogt dan een waarde en scrolt vooruit; zie [](#reading-controls). Zet **Gebaren** > **Gebaren spiegelen in talen van rechts naar links** uit om elk gebaar zijn eigen opdracht te laten uitvoeren, zoals bij talen die van links naar rechts worden geschreven. Standaard aan; verandert niets bij talen die van links naar rechts worden geschreven. Niet op tv's.

### Wat een gebaar doet veranderen {#gestures-change}

1. Ga naar **Gebaren**.
2. Activeer de categorie van het gebaar, zoals **3 vingers**, om deze uit te vouwen.
3. Activeer het gebaar. Een lijst met opdrachten opent.
4. Kies een opdracht. **Niet toegewezen** laat het gebaar niets doen.

Het veld **Zoeken** bovenaan vindt opdrachten op naam of categorie; een opdracht kiezen wijst deze toe. De lijst begint met **Gebaar proberen** en **Niet toegewezen**, gevolgd door de categorieën van opdrachten. **Gebaar proberen** opent de gebarentrainer bij de oefening van het gebaar; Terug gaat terug naar de lijst. Dit wordt alleen getoond voor gebaren waarvoor de trainer een oefening heeft met de gebruikte instellingen; zie [](#gestures-trainer). De lijsten met opdrachten van gebarenprofielen, van apps in **Gebaren in apps**, van **Snelle taken** en van regels van **Gebaren op items** beginnen ook met **Gebaar proberen**. Elke categorie is ingeklapt wanneer de lijst opent, behalve die met de opdracht die het gebaar nu uitvoert, die is uitgevouwen met de focus op die opdracht. Om een gebaar te vinden aan de hand van de opdracht die het uitvoert, gebruik **Zoeken** boven aan het scherm **Gebaren**.

Je kunt een opdracht ook een gebaar geven vanaf het scherm **Commando's**; zie [](#commands).

### Gebaren resetten {#gestures-reset}

**Gebaren** > **Instellingen voor gebaren resetten** zet elk gebaar van de gebarenindeling in gebruik terug op de standaardopdracht, na het dialoogvenster **Gebaren resetten?**. Kies **Resetten** om te bevestigen. Gebaren in apps, gebarenprofielen en de andere instellingen op het scherm veranderen niet.

### Gebaren exporteren en importeren {#gestures-files}

**Gebaren** > **Exporteren naar bestand** slaat elk gebaar van de gebarenindeling in gebruik op in een itembestand, als een gebarenprofiel met de naam van de indeling, zoals **SandFly-gebaren**. Elk gebaar in het bestand heeft zijn opdracht, zodat het bestand kan worden gedeeld, of geïmporteerd op **Gebaren** > **Gebarenprofielen** als profiel.

**Gebaren** > **Importeren uit bestand** opent het dialoogvenster **Gebaren vervangen?**. Kies **Importeren uit bestand** en kies daarna het bestand. De gebaren van het eerste gebarenprofiel in het bestand vervangen die van de gebarenindeling in gebruik. Gebaren die het bestand weglaat, of op **Standaard** zet, veranderen niet. Andere gebarenprofielen in het bestand worden niet geïmporteerd; andere items, zoals macro's, wel. Zie [](#profiles-item-files).

### Gebaren in apps {#gestures-in-apps}

Een gebaar of sneltoets kan een andere opdracht uitvoeren in één app, terwijl die app op de voorgrond staat. In het meldingenscherm, de snelle instellingen en het vergrendelscherm zijn de gebaren van de app System UI van toepassing. Vergroting en andere vensters van System UI boven een app die geen invoer aannemen, laten die app op de voorgrond.

Zo voeg je gebaren voor een app toe:

1. Ga naar **Gebaren** > **Gebaren in apps**.
2. Kies **App toevoegen**, en kies de app.
3. Verander de gebaren die je wilt, zoals op het scherm **Gebaren**. De gebaren staan in de categorieën van het scherm **Gebaren**, ingeklapt telkens wanneer het scherm opent. **Gebaar uitvoeren**, bovenaan het scherm van de app, opent de lijst met opdrachten van het gebaar dat je maakt; zie [](#gestures-perform).

Elk gebaar op het scherm van de app staat eerst op **Standaard**, en voert de opdracht ervan op het scherm **Gebaren** uit. Een gebaar dat op een opdracht staat, voert die opdracht uit in de app; **Niet toegewezen** laat het niets doen in de app. De lijst met opdrachten heeft **Standaard** als eerste, wat het gebaar uit de app haalt. Het scherm van de app heeft ook **Swipen en vasthouden uitvoeren na optillen** en **Verkennen na gebaren die vóór het optillen worden uitgevoerd** voor de gebaren ervan, zie [](#gestures-swipe-and-hold), en **Swipes met twee vingers in SandFly verwerken** voor de app, zie [](#gestures-two-finger-swipes). Onder **Sneltoetsen** registreert **Sneltoets toevoegen** toetsen voor de app op dezelfde manier; zie [](#keyboards). **App verwijderen** verwijdert alle gebaren en sneltoetsen van de app, nadat je bevestigt als er meer dan één is.

De opdracht **Gebaren voor deze app** opent het scherm van de app op de voorgrond, zodat je een gebaar kunt toevoegen terwijl je de app gebruikt.

De categorie **Macro's** van het scherm van een app toont de macro's die alleen in die app worden uitgevoerd; zie [](#macros). **Macro toevoegen** vraagt om een naam, maakt een macro die alleen in de app wordt uitgevoerd, voegt de app toe aan **Gebaren in apps** en opent het scherm van de macro. Elke macro opent zijn scherm, en toont de gebaren en sneltoetsen die hem uitvoeren terwijl de app op de voorgrond staat: die van het scherm van de app, en die elders zijn ingesteld en die de app niet verandert. Stel de gebaren van een macro in met **Gebaren en sneltoets** op het scherm van de macro; zie [](#commands-assign). **App verwijderen** verwijdert de macro's van de app niet.

**Exporteren naar bestand** en **Importeren uit bestand** slaan de gebaren van apps op in een bestand en lezen ze terug; zie [](#api-item-files). **SandFly-directory** vermeldt de gebaren en sneltoetsen van apps die SandFly-gebruikers hebben geüpload; op het scherm van een app die voor die app. **Uploaden naar de SandFly-directory** op het scherm van een app uploadt de gebaren en sneltoetsen ervan, met de macro's die ze uitvoeren. Zie [](#profiles-item-directory). Standaard gaan gebarenprofielen, scripts en gebaren op items voor gebaren in apps; zie [](#gestures-order).

### Gebaren op items {#gestures-on-items}

Een gebaar kan een andere opdracht uitvoeren terwijl het gefocuste item aan een voorwaarde voldoet, zoals een knop met een resource-ID, de items van een lijst in één app of de items van het meldingenscherm. Elke regel van **Gebaren** > **Gebaren op items** heeft een voorwaarde, **Geldt als**, en gebaren die andere opdrachten uitvoeren terwijl daaraan is voldaan. Een gebaar dat geen enkele regel voor het gefocuste item heeft, voert uit wat het in de app of op het scherm **Gebaren** uitvoert. Standaard gaan gebarenprofielen en scripts voor regels; zie [](#gestures-order).

Zo voeg je een regel voor een item toe:

1. Verplaats de focus naar het item.
2. Voer de opdracht **Gebaren voor dit item** uit, of open het SandFly-menu en kies **Gebaren voor dit item**. Dit staat standaard uit in het SandFly-menu; zie [](#commands-edit-menu).
3. Het scherm van de regel opent, met de naam van de beschrijving, tekst of resource-ID van het item. Als een regel dezelfde voorwaarde heeft, opent het scherm daarvan in plaats van een nieuwe regel.
4. Kies onder **Gebaren** **Gebaar toevoegen**, en kies dan een categorie van het scherm **Gebaren** en een gebaar daarin, of kies **Gebaar uitvoeren** en maak het gebaar. Zie [](#gestures-perform).
5. Kies een categorie van opdrachten, en dan een opdracht. **Niet toegewezen** laat het gebaar niets doen op het item. **Gebaar proberen**, bovenaan, opent de gebarentrainer bij de oefening van het gebaar; Terug gaat terug naar de lijst.

De voorwaarde van de nieuwe regel heeft deze tests:

- **App op de voorgrond**, met de app van het item, wanneer het item in een app-venster staat. Items van het meldingenscherm, de statusbalk en de navigatiebalk staan in vensters van System UI en krijgen deze test niet.
- **Item met focus**, met de resource-ID van het item als reguliere expressie die alleen met die ID overeenkomt. Een item zonder resource-ID krijgt de beschrijving, of anders de tekst, in plaats van de ID.
- **Focus is binnen een item**, met de resource-ID van de lijst waarin het item staat, wanneer het in een lijst met een resource-ID staat.

Om een regel zonder item toe te voegen, ga je naar **Gebaren** > **Gebaren op items**, kies je **Regel toevoegen**, en typ je een naam, of laat je de voorgestelde naam staan. Kies dan **Geldt als** en voeg tests toe.

Het scherm van een regel heeft:

- **Geldt als**: de voorwaarde. De tests kunnen **Item met focus**, **Focus is binnen een item**, **App op de voorgrond**, **Toetsenbord getoond** en **Scherm vergrendeld** zijn, en worden toegevoegd en gewijzigd zoals bij macro's. Zie [](#macros-conditions). Een regel zonder tests geldt nergens.
- **Naam wijzigen**, **Omhoog verplaatsen**, **Omlaag verplaatsen** en **Regel verwijderen**.
- **Swipen en vasthouden uitvoeren na optillen** en **Verkennen na gebaren die vóór het optillen worden uitgevoerd** voor de gebaren van de regel. Zie [](#gestures-swipe-and-hold).
- **Swipes met twee vingers in SandFly verwerken** terwijl aan de voorwaarde is voldaan. Zie [](#gestures-two-finger-swipes).
- **Gebaren**: **Gebaar toevoegen**, en elk gebaar van de regel met zijn opdracht. Activeer een gebaar voor **Opdracht kiezen** en **Verwijderen**.

Er kunnen maximaal 100 regels zijn. Als meer dan één regel voor het gefocuste item een gebaar heeft, beslist de regel die hoger in de lijst staat. Om de resource-ID's van een item en van de items eromheen te vinden, gebruik je **Gefocust item inspecteren**; zie [](#macros-inspect). Om een regel voor een knop van de navigatiebalk tot de navigatiebalk te beperken, voeg je **Focus is binnen een item** toe met de resource-ID van de balk, in **Zoeken in** > **Resource-ID**.

### Gebarenprofielen {#gestures-profiles}

Een gebarenprofiel is een set gebaren die andere opdrachten uitvoeren terwijl het profiel in gebruik is. **Standaard** is geen profiel.

SandFly heeft drie gebarenprofielen, **Navigeren op tekst**, **Objectnavigatie** en **Leesinstellingen**, behalve op horloges en tv's. Je kunt ze wijzigen of verwijderen; SandFly voegt verwijderde profielen niet opnieuw toe. Bij alle drie staat **Veegbewegingen herkennen voor het loslaten** uit.

| Gebaar | Navigeren op tekst | Objectnavigatie | Leesinstellingen |
| --- | --- | --- | --- |
| Naar rechts of links swipen | Volgend of vorig teken | Naar eerste onderliggend object gaan, of naar bovenliggend object | Leesinstellingen lager of vooruit verplaatsen, of hoger of achteruit verplaatsen |
| Omlaag of omhoog swipen | Volgende of vorige regel | Naar volgend of vorig object gaan | Volgende of vorige leesinstelling |
| Naar rechts en dan naar links, of naar links en dan naar rechts swipen | Volgend of vorig woord | Standaard | Standaard |
| Naar rechts en dan omlaag, of naar links en dan omhoog swipen | Volgende of vorige alinea | Standaard | Standaard |
| Omhoog en dan omlaag, of omlaag en dan omhoog swipen | Begin of einde van tekst | Standaard | Standaard |
| Omhoog en dan naar rechts swipen | Selectiemodus starten of beëindigen | Standaard | Standaard |
| Naar rechts en dan omhoog swipen | Kopiëren | Standaard | Standaard |
| Naar links en dan omlaag swipen | Gebarenprofiel Standaard gebruiken | Gebarenprofiel Standaard gebruiken | Gebarenprofiel Standaard gebruiken |

Met **Leesinstellingen** swipe je omlaag of omhoog om een leesinstelling te selecteren, zoals **Tekens** of **Spreeksnelheid**, en dan naar rechts of links om erop te bewegen of deze te wijzigen. Een swipe naar rechts verhoogt een waarde en een swipe naar links verlaagt deze; zie [](#reading-controls). Om in dit profiel per item te bewegen, voeg je **Standaardnavigatie** toe aan de leesinstellingen; zie [](#reading-kinds).

In een gebarenprofiel blijven de opdrachten die per teken, woord, regel, zin of alinea bewegen in het gefocuste item: voorbij het begin of einde van de tekst speelt elke swipe het geluid **Actie voltooid of einde bereikt**. Om naar een ander item te gaan, gebruik je een ander gebarenprofiel of raak je het scherm aan. Tekst waar SandFly niet doorheen kan bewegen, gaat door naar het volgende of vorige item, zoals bij de leesinstellingen.

Zo voeg je een gebarenprofiel toe:

1. Ga naar **Gebaren** > **Gebarenprofielen**.
2. Kies **Gebarenprofiel toevoegen**, en typ een naam, of laat de voorgestelde naam staan.
3. Open het profiel, en verander de gebaren die je wilt, zoals op het scherm **Gebaren**. **Gebaar uitvoeren**, bovenaan het scherm van het profiel, opent de lijst met opdrachten van het gebaar dat je maakt; zie [](#gestures-perform).

Elk gebaar in een profiel staat eerst op **Standaard**, en voert uit wat het zonder het profiel uitvoert: de opdracht ervan op het scherm **Gebaren**, in **Gebaren in apps**, in **Gebaren op items** of in een script. Een gebaar dat op een opdracht staat, voert die opdracht uit, standaard voor scripts, gebaren op items en gebaren in apps; zie [](#gestures-order). De lijst met opdrachten heeft **Standaard** als eerste.

Het scherm **Gebarenprofielen** heeft ook **Importeren uit bestand**, **Exporteren naar bestand**, wat alle profielen opslaat, en **SandFly-directory**, met gebarenprofielen die SandFly-gebruikers hebben geüpload. Zie [](#profiles-item-files). Het scherm van een profiel heeft ook **Naam wijzigen**, **Omhoog verplaatsen**, **Omlaag verplaatsen**, **Exporteren naar bestand**, **Uploaden naar de SandFly-directory** en **Gebarenprofiel verwijderen**, en eigen schakelaars **Veegbewegingen herkennen voor het loslaten**, **Swipen en vasthouden uitvoeren na optillen**, **Verkennen na gebaren die vóór het optillen worden uitgevoerd** en **Swipes met twee vingers in SandFly verwerken**, die het scherm **Gebaren** volgen tot je ze verandert.

Zo verander je het profiel in gebruik:

- **Gebaren** > **Gebarenprofielen** > **Gebarenprofiel in gebruik**.
- Het item **Gebarenprofiel** in het SandFly-menu en de leesinstelling **Gebarenprofiel**, getoond zodra er een profiel bestaat. De leesinstelling staat standaard uit.
- De opdrachten **Gebarenprofiel kiezen**, **Volgend gebarenprofiel** en **Vorig gebarenprofiel**, en **Gebarenprofiel … gebruiken** voor elk profiel en **Standaard**. Je kunt deze toewijzen aan gebaren, ook gebaren in een profiel, en aan sneltoetsen.

SandFly spreekt de naam van het profiel uit wanneer het verandert. Volgend en vorig gaan door **Standaard** en dan de profielen in de volgorde van het scherm **Gebarenprofielen**. Profielen veranderen vingerafdrukgebaren of sneltoetsen niet. Instellingenprofielen, die andere instellingen veranderen, worden beschreven in [](#profiles).

### Volgorde van gebaren {#gestures-order}

Als meer dan één van het gebarenprofiel in gebruik, een actief script, **Gebaren op items** en **Gebaren in apps** een gebaar een opdracht geeft, voert de eerste daarvan in **Gebaren** > **Volgorde van gebaren** het uit. Het scherm **Gebaren** komt na al deze. De standaardvolgorde is **Gebarenprofielen**, **Scripts**, **Gebaren op items**, **Gebaren in apps**.

Elk item heeft **Omhoog verplaatsen**, **Omlaag verplaatsen**, **Naar boven verplaatsen**, **Naar onder verplaatsen** en **Verplaatsen vóór…**, en kan worden gesleept. Het gebaar dat is toegewezen aan **Alle scripts in- of uitschakelen** wordt niet aan scripts gegeven.

### Gebaren weergeven {#gestures-list}

De opdracht **Gebaren weergeven** opent een lijst met de gebaren die een opdracht uitvoeren, per categorie van het scherm **Gebaren**, elk met zijn opdracht, zoals "Omhoog en naar rechts swipen: Lezen vanaf het begin". Met een gebarenprofiel in gebruik vervangen de gebaren van het profiel die van het scherm **Gebaren**, en noemt de titel van de lijst het profiel. De opdracht **Gebaren in deze app weergeven** vermeldt alleen de gebaren van de app op de voorgrond in **Gebaren in apps**, ook gebaren die op **Niet toegewezen** staan; als de app er geen heeft, zegt SandFly "Geen gebaren in deze app". Activeer een gebaar in een van beide lijsten om de lijst te sluiten en de opdracht ervan in de app uit te voeren. Beide opdrachten staan in de categorie **SandFly** en hebben standaard geen gebaar.

### App-snelkoppelingen {#gestures-app-shortcuts}

De categorie opdrachten **App-snelkoppelingen** vermeldt de snelkoppelingen die het aanraken en vasthouden van een app-pictogram op het startscherm toont, zoals een nieuw bericht, en de snelkoppelingen die je toevoegt op het scherm **App-snelkoppelingen**. Snelkoppelingen die een app toevoegt terwijl deze draait, zoals recente gesprekken, en snelkoppelingen die alleen de startscherm-app mag openen, worden alleen vermeld vanaf Android 12, via Shizuku dat is gestart met adb of draadloos debuggen, of via root. Een lijst met opdrachten leest ze elke keer dat deze opent. Je kunt ze toewijzen aan gebaren, randmenu's en sneltoetsen.

Zo voeg je een snelkoppeling toe die een app maakt voor het startscherm, zoals een contact of een macro van een andere app:

1. Ga naar **Gebaren** > **App-snelkoppelingen**.
2. Kies **App-snelkoppeling toevoegen**, en kies het soort snelkoppeling.
3. Vul het scherm in dat de app opent.

De snelkoppeling wordt toegevoegd aan de lijst, waar je deze kunt hernoemen of verwijderen. Zie [](#commands) voor de opdrachten die apps en snelkoppelingen openen.

### Gebaren oefenen {#gestures-practice}

**Gebaren** > **Gebaren oefenen** opent een pagina waar je elk gebaar kunt proberen. SandFly zegt wat het gebaar doet in plaats van het uit te voeren. De opdracht **Gebaren oefenen** opent dezelfde pagina.

### Gebarentrainer {#gestures-trainer}

**Gebaren** > **Gebarentrainer** en **Hulp en feedback** > **Gebarentrainer** meten gebaren af aan de limieten die SandFly met je instellingen gebruikt. De trainer heeft Android 13 of hoger nodig, en staat niet op horloges of tv's.

1. Kies een groep, zoals **Eén vinger**, **Randmenu's** of **Tikken op achterkant**.
2. Lees de beschrijving van het gebaar, en kies **Starten**.
3. Maak het gebaar 3 keer. Het resultaat van elke poging wordt uitgesproken.

Terwijl de pogingen worden gemeten, is elke aanraking een poging, en voeren gebaren geen opdrachten uit. Een aanraking die Android annuleert voordat deze wordt opgetild, zoals Android doet bij een aanraking die het voor een handpalm aanziet, is geen gebaar, en het resultaat van de poging zegt dat. Na de laatste poging toont het scherm de metingen van elke poging, wat je kunt veranderen, en de instellingen die de limieten veranderen, met een knop voor elke instelling. **Herhalen** meet de pogingen opnieuw, **Volgende oefening** gaat naar het volgende gebaar, en **Inhoud** toont de oefeningen van de groep.

**Statistieken**, bij de resultaten en in de lijst met groepen, vermeldt de pogingen sinds de trainer is geopend, per soort gebaar en aantal vingers: het aantal pogingen en herkende pogingen, en de kortste, mediane en langste tijd van het neerkomen van de eerste vinger tot het optillen van de laatste. Bij gebaren van meerdere aanrakingen, zoals een dubbeltik, geeft het ook de tijd van elke aanraking. De statistieken worden gewist wanneer de trainer sluit.

**Vasthouden, dan gebaar** heeft een oefening voor elk vasthoudgebaar met de vinger ergens vastgehouden. **Vasthouden in een helft of kwart, dan gebaar** heeft één oefening voor elke helft en elk kwart van het scherm: een tik met één vinger terwijl de vinger daar wordt vastgehouden. **Gebaar proberen** voor een vasthoudgebaar in een helft of kwart opent die groep met het gebaar in plaats van de tik voor die helft of dat kwart. In de trainer herkent SandFly het vasthoudgebaar van de oefening zonder opdracht. De resultaten zeggen wanneer de andere vingers te snel na de vastgehouden vinger het scherm raakten, wanneer de vastgehouden vinger werd opgetild voordat de andere vingers klaar waren, en wanneer die in een andere helft of een ander kwart was.

Een groep laat gebaren weg die je instellingen uitzetten, en zegt welke instelling. De groep **Randmenu's** oefent de menu's van de linker- en rechterrand. Een rand zonder randmenu wordt geoefend met voorbeelditems, die geen opdrachten uitvoeren. Een randmenu met **Vanaf de rand naar binnen schuiven** aan wordt geoefend door vanaf de rand naar binnen te bewegen, en **Swipes vanaf de randen** laat de swipes naar binnen vanaf die rand weg.
