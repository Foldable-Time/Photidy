<p align="center">
  <img src="assets/logo.svg" width="104" alt="Logo di Photidy">
</p>

<h1 align="center">Photidy</h1>

<p align="center"><b>Powerful underneath. Effortless on the surface.</b><br>
Un organizzatore di foto discreto e attento alla privacy per Android.</p>

<p align="center">
  <a href="../README.md">English</a> ·
  <a href="README.zh-CN.md">简体中文</a> ·
  <a href="README.zh-TW.md">繁體中文</a> ·
  <a href="README.de.md">Deutsch</a> ·
  <a href="README.ja.md">日本語</a> ·
  <a href="README.ko.md">한국어</a> ·
  <a href="README.es.md">Español</a> ·
  <a href="README.fr.md">Français</a> ·
  <b>Italiano</b>
</p>

<p align="center">
  <a href="https://github.com/Foldable-Time/Photidy/releases/latest"><img alt="Latest release" src="https://img.shields.io/github/v/release/Foldable-Time/Photidy?label=release&color=6b8f7a"></a>
  <a href="https://github.com/Foldable-Time/Photidy/stargazers"><img alt="Stars" src="https://img.shields.io/github/stars/Foldable-Time/Photidy?color=6b8f7a"></a>
  <a href="../LICENSE"><img alt="License: MIT + NO CLAUDE (MITNC-1.0)" src="https://img.shields.io/badge/license-MIT%20%2B%20NO%20CLAUDE%20(MITNC--1.0)-6b8f7a"></a>
  <img alt="Android 10+" src="https://img.shields.io/badge/Android-10%2B-6b8f7a">
  <img alt="Kotlin + Compose" src="https://img.shields.io/badge/Kotlin-Compose-6b8f7a">
  <img alt="On-device" src="https://img.shields.io/badge/privacy-on--device-6b8f7a">
  <img alt="Languages" src="https://img.shields.io/badge/languages-9-6b8f7a">
</p>

<p align="center">
  <a href="#-download">📥 Download</a> ·
  <a href="#-cosa-fa">✨ Funzioni</a> ·
  <a href="#-privacy-e-autorizzazioni">🔒 Privacy</a> ·
  <a href="#-faq">❓ FAQ</a> ·
  <a href="#-per-gli-sviluppatori">🧑‍💻 Sviluppatori</a>
</p>

---

Photidy non ti assilla mai per svuotare la galleria ☕️ Trasforma «tengo o lascio?» in uno swipe comodo, nasconde le parti noiose — duplicati, screenshot, raffiche — in background e lascia l’eliminazione e gli spostamenti tra album alle finestre di conferma di Android. Nessun account, nessuna pubblicità, nessun abbonamento. Le tue foto restano sul tuo dispositivo.

<p align="center">
  <img src="assets/screenshots/organizer.png" width="190" alt="Smartphone: scorri per riordinare">
  <img src="assets/screenshots/foldable-home.png" width="320" alt="Pieghevole: home">
  <img src="assets/screenshots/tablet-timeline.png" width="390" alt="Tablet: cronologia">
</p>

<p align="center"><sub>📱 Smartphone · 📖 Pieghevole · 💻 Tablet — un'unica interfaccia calma che si adatta a ogni schermo</sub></p>

<p align="center">
  <img src="assets/screenshots/timeline.png" width="180" alt="Cronologia">
  <img src="assets/screenshots/review.png" width="180" alt="Elenco da eliminare">
  <img src="assets/screenshots/insights.png" width="180" alt="Riepilogo">
  <img src="assets/screenshots/settings.png" width="180" alt="Impostazioni e sette stili">
</p>

<p align="center"><sub>🗓️ Cronologia · 🗑️ Elenco da eliminare · 📊 Riepilogo · 🎨 Sette stili visivi</sub></p>

<p align="center">
  ⭐ <b>Ti piace Photidy?</b> Dai una stella al progetto: aiuta più persone a scoprire un organizer di foto tranquillo e <a href="#-contribuire">i nuovi contributi sono sempre benvenuti</a>.
</p>

## 📥 Download

Scarica l’ultimo `Photidy-x.y.z.apk` da **[Releases](https://github.com/Foldable-Time/Photidy/releases/latest)**.

| Voce | Dettagli |
| --- | --- |
| 📱 Android | Android 10 (API 29) e successive |
| 📦 Pacchetto | Un APK universale per arm64-v8a / armeabi-v7a / x86 / x86_64 |
| 🚀 Primo avvio | Consenti l’accesso alle foto e riordina le tue |
| 💚 Prezzo | Gratis per sempre. Nessun account, pubblicità o acquisti in-app |

Installazione:

1. Scarica l’APK sul telefono.
2. Se Android lo chiede, consenti al browser o al file manager di installare app da origini sconosciute.
3. Avvia Photidy e consenti l’accesso alle foto quando richiesto. Le tue foto restano interamente sul tuo dispositivo.

> Le build ufficiali sono firmate con la chiave del progetto. Se una build non ha segreti di firma configurati, il nome del file termina in `-debug-signed` ed è solo per i test.

## ✨ Cosa fa

### 👆 Riordinare

- ⬅️ **Swipe in quattro direzioni**: a sinistra verso la lista di eliminazione, a destra per tenere, in alto per i preferiti, in basso per scegliere un album. Azioni e soglie sono configurabili.
- 🍃 **Solo foto non riordinate per impostazione predefinita**: riaprire lo stesso album non ricomincia da capo; nei Filtri puoi tornare a tutte le foto.
- 🗂️ **Selezione multipla**: senza scorrere, tieni o segna molte foto insieme in una griglia.
- 🕘 **Filtri recenti**: gli ultimi tre filtri di partenza vengono ricordati e riutilizzati con un tocco.
- 🧭 **Esci e scegli di nuovo quando vuoi**: dall’organizer torna ai Filtri per cambiare album o ordinamento, anche casuale.
- ↩️ **Annulla**: ritira subito uno swipe; qualsiasi foto nella lista di eliminazione può essere ripristinata prima dell’eliminazione.

### 🖼️ Sfogliare e cercare

- 🗓️ **Cronologia**: passa tra raggruppamento per mese o per giorno, con uno scorrimento sul bordo destro per saltare subito a qualsiasi mese o giorno (trascina per sfogliare, rilascia per fermarti). Le foto senza data hanno un gruppo proprio.
- 🔍 **Ricerca**: per nome file, nome album, data (come `2026-11`) o contenuto dell’immagine. Con l’IA locale opzionale attiva, parole come «gatto», «spiaggia» o «auto» trovano le foto corrispondenti, con sinonimi in 9 lingue.
- ❤️ **Preferiti**: sfoglia ciò che ami o riordina solo i preferiti.
- 🔎 **Dettaglio foto**: apri qualsiasi foto a schermo intero con zoom a due dita, doppio tocco ed è possibile spostarla.
- 🔁 **Scegli i tuoi album**: scegli nelle Impostazioni quali album del dispositivo riordinare; la selezione si conserva dopo il riavvio.
- 💫 **Sensazione dello swipe**: ogni direzione mostra un bordo colorato e l’icona corrispondente sulla foto (elimina, tieni, preferito, album), poi la scheda scorre via con pulizia; con una sola breve vibrazione per gesto, disattivabile nelle Impostazioni.

### 🧠 Riordino intelligente

- 🏷️ **Filtri sui metadati**: screenshot, raffiche, video lunghi, file grandi e probabili duplicati. Tutto legge solo nome file, dimensione, risoluzione e data di scatto — senza rete (solo il rilevamento dei quasi-duplicati decodifica una minuscola anteprima locale per l’hash).
- 👯 **Confronto duplicati**: raggruppa le copie esatte per dimensione e risoluzione e calcola sul dispositivo un hash percettivo a 64 bit per trovare quasi-duplicati ridimensionati o ricompressi. Vincono i preferiti, poi la foto più recente; il resto si segna con un tocco, con annullamento sul posto.
- 🤖 **IA locale opzionale**: tre livelli di modello (circa 4 / 6 / 8 MB, Bilanciato di default) etichettano le foto con 36 categorie semplici. La prima esecuzione analizza l’intera libreria in background; le successive gestiscono solo le foto nuove e cambiare livello riclassifica tutto con il nuovo modello. L’inferenza resta sul dispositivo e il modello si può eliminare in qualsiasi momento.
- 📊 **Riepilogo**: anello di composizione, distribuzione mensile, uso dello spazio, album più grandi e spazio recuperabile da lista di eliminazione e duplicati.

### 🎨 Aspetto e lingua

- 🌗 **Sette stili visivi**: Swiss Minimal, Liquid Glass (materiale traslucido morbido con riflessi delicati), Fluid Cloud, Editoriale, Neo-brutalista, Doraemon e Detective Conan. Ogni stile ha la propria palette, senza animazioni decorative, e cambia all’istante.
- 🌙 **Modalità scura**: segui il sistema, chiaro o scuro.
- 🫧 **Calma di default**: nessun pulsante, scheda o effetto decorativo animato, solo brevi transizioni di barre e card che rispettano «riduci animazioni».
- 🌍 **9 lingue**: cinese semplificato, cinese tradizionale, inglese, tedesco, giapponese, coreano, spagnolo, francese e italiano. La lingua dell’app può essere diversa da quella di sistema.

## 🔒 Privacy e autorizzazioni

> **Nessuna registrazione, nessun caricamento, nessuna pubblicità, nessun SDK di analisi o segnalazione crash.** L’unica richiesta di rete scarica il modello di IA locale opzionale.

| Autorizzazione | Perché |
| --- | --- |
| `READ_MEDIA_IMAGES` / `READ_MEDIA_VIDEO` | Leggere foto e video su Android 13+ |
| `READ_MEDIA_VISUAL_USER_SELECTED` | Supportare «scegli solo alcune foto» su Android 14+ |
| `READ_EXTERNAL_STORAGE` | Leggere le foto su Android 10–12 |
| `INTERNET` | Scaricare solo il modello di IA opzionale |
| `VIBRATE` | Solo feedback aptico opzionale sullo swipe; disattivabile nelle Impostazioni |

Se l’autorizzazione viene negata o solo alcune foto sono condivise, l’app lo dice esplicitamente invece di mostrare una libreria vuota o un conteggio sbagliato.

Photidy non modifica mai i file direttamente. Eliminazioni e spostamenti tra album vengono messi in coda nell’interfaccia, poi confermati uno alla volta dalla finestra di sistema di Android; l’app aggiorna lo stato e riscansiona solo quando il sistema segnala successo. Le foto nel cestino di sistema restano ripristinabili entro la finestra di Android, e la schermata della lista di eliminazione mostra quante sono ripristinabili e per quanti giorni.

I filtri intelligenti usano solo metadati; il rilevamento dei quasi-duplicati decodifica una minuscola anteprima locale (9×8) per calcolare l’hash percettivo, e il risultato non lascia mai il dispositivo. L’inferenza dell’IA locale avviene interamente sul dispositivo e il modello vive nello spazio privato dell’app: disinstallandola viene rimosso.

## ❓ FAQ

**Le mie foto vengono caricate da qualche parte?** 🌐
No. Non esiste alcun percorso di codice che le carichi. L’unica richiesta di rete scarica il file del modello di IA opzionale.

**Una foto eliminata può essere ripristinata?** 🗑️
L’eliminazione passa dal cestino di sistema di Android. Se si può ripristinare dipende dalla versione del sistema e dal tempo rimasto; Photidy mostra i giorni rimanenti nella lista di eliminazione e anche il cestino della galleria di sistema funziona.

**Perché Photidy ha bisogno del permesso foto?** 🔐
Per leggere una libreria è necessario. Puoi autorizzare solo alcune foto; l’app lavora con ciò che vede e spiega lo stato.

**Funziona su Android 10?** 📱
Sì. Riordino, sfoglio, ricerca, preferiti e riepilogo funzionano. Eliminazione e spostamenti tra album confermati dal sistema richiedono Android 11+; sulle versioni più vecchie l’app annota il piano senza toccare i file.

**Posso saltare la funzione IA?** 🤖
Sì, è disattivata di default. Nulla viene scaricato finché non la attivi, e tutti gli altri filtri intelligenti usano solo metadati.

**Perché compare «origini sconosciute» durante l’installazione?** ⚠️
L’APK arriva direttamente da GitHub Releases, non da uno store, quindi Android chiede una conferma una tantum.

## ⚠️ Limitazioni note

- Su Android 14+ con «seleziona solo foto», Photidy vede e riordina solo le foto condivise; le altre restano nascoste in ogni schermata.
- L'eliminazione passa dal cestino di Android. Il ripristino entro il periodo di sistema dipende dalla versione di Android e dalle impostazioni.
- La scansione della libreria copre fino a 20.000 foto e 200 album; oltre questo limite nulla viene caricato.
- Spostare in un album richiede Android 11+ e un album di sistema scrivibile; su Android 10 lo spostamento viene solo registrato come piano.

## 🧑‍💻 Per gli sviluppatori

Istruzioni di build, confini dei moduli, token di design e pipeline di rilascio sono documentati in **[DEVELOPMENT.md](DEVELOPMENT.md)** (cinese):

- 🛠️ Requisiti, comandi di build e test
- 🧱 Struttura dei moduli e direzione delle dipendenze
- 🎨 Design system e regole di movimento
- 🔐 Firma, flusso di rilascio `dev → main` e GitHub Actions

## 🤝 Contribuire

**I nuovi contributi sono benvenuti!** Che sia codice, una nuova lingua, uno stile visivo, documentazione o una segnalazione di bug ben argomentata, puoi aiutare a migliorare Photidy 🎉

Se Photidy ti è utile, considera di lasciargli una [⭐ stella su GitHub](https://github.com/Foldable-Time/Photidy/stargazers): le stelle aiutano gli altri a scoprire il progetto e lo tengono in movimento.

Leggi prima [DEVELOPMENT.md](DEVELOPMENT.md) e [../.trae/rules/project_rules.md](../.trae/rules/project_rules.md): confini dei moduli, regole di privacy e test sono obbligatori.

- 🌿 Funzioni e correzioni vanno su `dev`, mai dirette su `main`
- 🧪 Le modifiche a motore di sessione, filtri, statistiche, duplicati e cronologia richiedono test unitari
- 🚫 Nessun SDK di analisi, nessun caricamento di foto, nessun permesso inutile

## 📄 Licenza e organizzazione

Photidy è rilasciato con la **[MIT + NO CLAUDE License (MITNC-1.0)](../LICENSE)** © 2026 Foldable Time.

Concede permessi in stile MIT a tutti tranne che a **Anthropic, PBC** e alle sue affiliate — inclusi Claude, Claude Code e i relativi crawler e pipeline di training e valutazione. Vedi [LICENSE](../LICENSE) per il testo completo.

Photidy è mantenuto da [Foldable Time](https://github.com/Foldable-Time), un’organizzazione open source che crede che i buoni strumenti debbano essere discreti, gratuiti e rispettosi della privacy: nessun tracciamento, nessun abbonamento e le tue foto non lasciano mai il dispositivo. Visita la pagina dell’organizzazione per altri progetti o aiuta a migliorare Photidy con issue e pull request.
