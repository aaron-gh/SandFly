## Smartwatch e televisori {#devices}

SandFly funziona su smartwatch con Wear OS e su televisori con Android TV e Google TV. Questo capitolo descrive le differenze rispetto ai telefoni. Il resto della guida vale anche per questi dispositivi, salvo per le funzioni che richiedono un touchscreen, un telefono o componenti hardware assenti sul dispositivo.

### Smartwatch con Wear OS {#devices-watch}

Gli smartwatch hanno una build di SandFly dedicata, `sandfly-wear.apk`. Offre le stesse impostazioni dei telefoni, escluse quelle per le funzioni che gli smartwatch non supportano.

#### Installare SandFly su uno smartwatch {#devices-watch-install}

Per installare `sandfly-wear.apk`, usa un computer con adb.

1. Scarica sul computer `sandfly-wear.apk` dalla [versione più recente](https://github.com/aaron-gh/SandFly/releases/latest).
2. Sullo smartwatch attiva le opzioni sviluppatore, poi abilita **Debug ADB** e **Debug wireless**. I passaggi e le diciture variano in base al modello. Sulla maggior parte degli smartwatch, tocca sette volte il numero di build nella schermata delle informazioni sul dispositivo (**About** nei menu in inglese) per far comparire le opzioni sviluppatore.
3. Dal computer, collegati allo smartwatch con `adb connect` e l'indirizzo indicato nell'impostazione di debug wireless dello smartwatch. Su alcuni modelli devi prima eseguire l'abbinamento con `adb pair`.
4. Esegui il comando seguente.

   ```
   adb install sandfly-wear.apk
   ```

5. Sullo smartwatch, attiva SandFly nelle impostazioni di accessibilità.

Per aprire le impostazioni di SandFly, apri **SandFly** nell'elenco delle app dello smartwatch. La prima volta che attivi SandFly si apre il tutorial per smartwatch.

#### Gesti sugli smartwatch {#devices-watch-gestures}

Gli schermi degli smartwatch rilevano al massimo due dita, quindi i gesti con tre o quattro dita non sono disponibili. Gli scorrimenti con due dita vengono inviati all'app e fanno scorrere il contenuto.

Sugli smartwatch valgono i gesti predefiniti dei telefoni con queste eccezioni.

| Gesto | Comando sugli smartwatch |
| --- | --- |
| Doppio tocco e pressione con 2 dita | Apri il menu SandFly |
| Triplo tocco e pressione con 2 dita | Attiva o disattiva feedback vocale |
| Scorri verso sinistra, poi verso l'alto | Ripeti l'ultima frase pronunciata |
| Scorri verso destra, poi verso l'alto | Alza il volume |
| Scorri verso destra, poi verso il basso | Abbassa il volume |
| Scorri verso sinistra, poi verso il basso | Non assegnato |

Per i primi due gesti, mantieni entrambe le dita appoggiate dopo l'ultimo tocco. Per i gesti predefiniti dei telefoni, consulta [](#appendix-gestures). Per cambiare un gesto, vai in **Gesti**. Consulta [](#gestures).

#### Impostazioni e funzioni sugli smartwatch {#devices-watch-settings}

Sugli smartwatch ci sono queste differenze.

- I controlli di lettura includono **Scorri** e **Volume Accessibilità** per impostazione predefinita. Consulta [](#reading).
- Il menu di SandFly è scorrevole, così puoi raggiungere ogni voce. **Descrivi la schermata** non compare nel menu per impostazione predefinita. La voce per disattivare SandFly si chiama **Disattiva**. Consulta [](#commands).
- **Nuove funzionalità in SandFly** si chiama **Novità**.
- SandFly non può essere messo in pausa e **Riprendi SandFly** non compare. Consulta [](#pause).
- **Esercitati con i gesti** non compare in **Guida e feedback** o in **Gesti**.
- In **Guida e feedback** non compaiono **Guida utente**, **Allenatore di gesti**, **Pratica con la tastiera** e **Condividi log**. Nelle schermate delle impostazioni non c'è il pulsante **Guida**.
- **Cronologia delle versioni** e **Norme sulla privacy** mostrano l'indirizzo della pagina se lo smartwatch non ha un browser.
- Nelle macro non sono disponibili i passaggi **Apri pagina delle impostazioni**, **Imposta volume**, **Imposta modalità suoneria**, **Premi tasti**, **Mostra messaggio**, **Scarica link**, **Traduci testo** e **Condividi testo**. Consulta [](#macros).

Sugli smartwatch sono assenti anche le funzioni e le impostazioni per script, segnaposto, widget delle app, griglia dello schermo, NVDA Remote, tocco diretto, **Il doppio tocco tocca lo schermo**, tocco sul retro, scuotimento, impostazioni dei gesti sui bordi e negli angoli, gesti **Tieni premuto, poi gesto** e **Tocco, poi scorrimento**, tastiera braille, tastiera per la scrittura a mano, tastiera di SandFly, AI sul dispositivo, **Usa SandFly come sfondo**, **Altoparlante quando il telefono è lontano dall'orecchio**, **Reimposta l'audio di accessibilità dopo le chiamate**, **Scorciatoie dei tasti del volume a schermo spento** e **Mostra le istruzioni per disattivare SandFly**.

Per le notifiche sugli smartwatch Samsung, consulta [](#notifications).

#### Aggiornamenti sugli smartwatch {#devices-watch-updates}

Lo smartwatch installa le nuove build destinate agli smartwatch come descritto in [](#updates). Quando il Wi-Fi è disponibile, lo smartwatch scarica l'aggiornamento tramite la propria connessione Wi-Fi, senza passare per il telefono, e mostra l'avanzamento in una notifica. Se la finestra di installazione non si apre, per esempio perché lo schermo si è spento durante il download, tocca la notifica **Aggiornamento di SandFly scaricato**.

### Android TV {#devices-tv}

Su Android TV e Google TV si installa lo stesso `sandfly.apk` usato sui telefoni.

#### Installare SandFly su un televisore {#devices-tv-install}

1. Sul televisore, attiva le opzioni sviluppatore e il debug di rete. I passaggi variano in base al televisore.
2. Da un computer sulla stessa rete, collegati al televisore con `adb connect` e l'indirizzo IP del televisore.
3. Scarica `sandfly.apk` dalla [versione più recente](https://github.com/aaron-gh/SandFly/releases/latest) ed esegui il comando seguente.

   ```
   adb install sandfly.apk
   ```

4. Sul televisore, attiva SandFly nelle impostazioni di accessibilità. Sulla maggior parte dei televisori si trovano in **Impostazioni** > **Preferenze del dispositivo** > **Accessibilità**. Le etichette possono variare in base al modello.

Su molti televisori, puoi attivare o disattivare SandFly tenendo premuti insieme Indietro e Freccia giù sul telecomando per 3 secondi. È la scorciatoia di accessibilità del televisore e puoi configurarla nelle sue impostazioni.

Per aprire le impostazioni di SandFly, scegli **Impostazioni di SandFly** tra le app nella schermata Home del televisore.

#### Usare il telecomando {#devices-tv-remote}

Sul televisore, il telecomando sposta il focus.

- I tasti freccia spostano il focus all'elemento successivo in alto, in basso, a sinistra o a destra.
- Il tasto di selezione attiva l'elemento con il focus. Se l'elemento non può essere attivato, la pressione del tasto viene inviata all'app.
- Tieni premuto il tasto di selezione per eseguire un tocco prolungato sull'elemento con il focus.
- Su un cursore, il tasto di selezione avvia la modalità cursore e SandFly dice «Modalità cursore avviata». I tasti freccia cambiano quindi il valore. Premi di nuovo il tasto di selezione per terminare la modalità cursore.
- Se **Impostazioni sviluppatore** > **Attiva debug struttura ad albero dei nodi** è attivo, il tasto di ricerca scrive l'albero degli elementi sullo schermo nel log di sistema. Consulta [](#help-developer).

SandFly lascia all'app la gestione delle frecce e del tasto di selezione mentre è visibile la tastiera sullo schermo. Per le tastiere fisiche, consulta [](#keyboards).

#### Impostazioni e funzioni sui televisori {#devices-tv-settings}

Sui televisori ci sono queste differenze.

- Le impostazioni delle funzioni che richiedono un touchscreen o un telefono non compaiono. Tra queste ci sono **Gesti**, **Esercitati con i gesti**, **Allenatore di gesti**, **Tocco diretto**, **Griglia dello schermo**, **Widget delle app**, **Lettura dello stato**, **Usa la panoramica di SandFly**, **Utilizza l'elenco delle notifiche di SandFly**, **Altoparlante quando il telefono è lontano dall'orecchio** e **Descrizioni di immagini e schermo**. Anche le schermate di configurazione **Menu SandFly** e **Controlli di lettura** sono assenti.
- SandFly non può essere messo in pausa e **Riprendi SandFly** non compare. Consulta [](#pause).
- **Guida e feedback** > **Tutorial di SandFly** apre il tutorial del televisore, se disponibile. Negli altri casi la voce si chiama **Guida**.
- **Nuove funzionalità in SandFly** non compare.
- I televisori spesso non mostrano le notifiche, quindi la notifica di aggiornamento potrebbe non comparire. Per aggiornare, vai in **Aggiornamenti e installazione** > **Controlla gli aggiornamenti**. Consulta [](#updates-check).
