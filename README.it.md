<p align="center">
  <img src="docs/assets/logo.svg" width="104" alt="Logo di Photidy">
</p>

<h1 align="center">Photidy</h1>

<p align="center"><b>Powerful underneath. Effortless on the surface.</b><br>
Un organizzatore di foto discreto e attento alla privacy per Android.</p>

<p align="center">
  <a href="README.md">English</a> ·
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
  <a href="LICENSE"><img alt="License" src="https://img.shields.io/github/license/Foldable-Time/Photidy?color=6b8f7a"></a>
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
  <img src="docs/assets/screenshots/organizer.png" width="200" alt="Scorri per riordinare">
  <img src="docs/assets/screenshots/timeline.png" width="200" alt="Cronologia">
  <img src="docs/assets/screenshots/insights.png" width="200" alt="Riepilogo">
  <img src="docs/assets/screenshots/detail.png" width="200" alt="Dettaglio foto">
</p>

<p align="center"><sub>👆 Scorri per riordinare · 🗓️ Cronologia · 📊 Riepilogo · 🖼️ Dettaglio foto</sub></p>

## 📥 Download

Scarica l’ultimo `Photidy-x.y.z.apk` da **[Releases](https://github.com/Foldable-Time/Photidy/releases/latest)**.

| Voce | Dettagli |
| --- | --- |
| 📱 Android | Android 10 (API 29) e successive |
| 📦 Pacchetto | Un APK universale per arm64-v8a / armeabi-v7a / x86 / x86_64 |
| 🚀 Primo avvio | Consenti l’accesso alle foto oppure prova prima la libreria demo integrata |
| 💚 Prezzo | Gratis per sempre. Nessun account, pubblicità o acquisti in-app |

Installazione:

1. Scarica l’APK sul telefono.
2. Se Android lo chiede, consenti al browser o al file manager di installare app da origini sconosciute.
3. Avvia Photidy e segui la richiesta di autorizzazione alle foto. Puoi rifiutare e continuare con la libreria demo; la sorgente si cambia poi nelle Impostazioni.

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

- 🗓️ **Cronologia**: raggruppata per mese di scatto, con chip dei mesi per saltare a qualsiasi mese. Le foto senza data hanno un gruppo proprio.
- 🔍 **Ricerca**: per nome file, nome album, data (come `2026-11`) o contenuto dell’immagine. Con l’IA locale opzionale attiva, parole come «gatto», «spiaggia» o «auto» trovano le foto corrispondenti, con sinonimi in 9 lingue.
- ❤️ **Preferiti**: sfoglia ciò che ami o riordina solo i preferiti.
- 🔎 **Dettaglio foto**: apri qualsiasi foto a schermo intero con zoom a due dita, doppio tocco ed è possibile spostarla.
- 🔁 **Librerie intercambiabili**: passa in qualsiasi momento tra libreria del dispositivo e libreria demo; la scelta sopravvive ai riavvii.
- 💫 **Sensazione dello swipe**: niente più grandi badge di direzione: reagisce la foto stessa (elimina si sfoca, si accartoccia in una pallina di carta e viene lanciata via, tieni riceve un unico timbro con spunta e scivola via, preferito sale con cuori del colore d’accento, album si piega), con una sola breve vibrazione per gesto, disattivabile nelle Impostazioni.

### 🧠 Riordino intelligente

- 🏷️ **Filtri sui metadati**: screenshot, raffiche, video lunghi, file grandi e probabili duplicati. Tutto legge solo nome file, dimensione, risoluzione e data di scatto — senza rete (solo il rilevamento dei quasi-duplicati decodifica una minuscola anteprima locale per l’hash).
- 👯 **Confronto duplicati**: raggruppa le copie esatte per dimensione e risoluzione e calcola sul dispositivo un hash percettivo a 64 bit per trovare quasi-duplicati ridimensionati o ricompressi. Vincono i preferiti, poi la foto più recente; il resto si segna con un tocco, con annullamento sul posto.
- 🤖 **IA locale opzionale**: tre livelli di modello (circa 4 / 6 / 8 MB, Bilanciato di default) etichettano le foto con 36 categorie semplici. La prima esecuzione analizza l’intera libreria in background; le successive gestiscono solo le foto nuove e cambiare livello riclassifica tutto con il nuovo modello. L’inferenza resta sul dispositivo e il modello si può eliminare in qualsiasi momento.
- 📊 **Riepilogo**: anello di composizione, distribuzione mensile, uso dello spazio, album più grandi e spazio recuperabile da lista di eliminazione e duplicati.

### 🎨 Aspetto e lingua

- 🌗 **Cinque stili visivi**: Swiss Minimal, Liquid Glass (materiale traslucido leggero con indicatori a goccia scorrevoli e trascinabili), Fluid Cloud, Editorial e Neo-Brutalist. Ogni stile usa uno sfondo tinta unita pulito e un solo colore d’accento, e cambia all’istante.
- 🌙 **Modalità scura**: segui il sistema, chiaro o scuro.
- 🫧 **Movimento sobrio**: feedback alla pressione, ingresso delle card e barre che crescono, rispettando l’impostazione di sistema «riduci animazioni».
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

## 🧑‍💻 Per gli sviluppatori

Istruzioni di build, confini dei moduli, token di design e pipeline di rilascio sono documentati in **[docs/DEVELOPMENT.md](docs/DEVELOPMENT.md)** (cinese):

- 🛠️ Requisiti, comandi di build e test
- 🧱 Struttura dei moduli e direzione delle dipendenze
- 🎨 Design system e regole di movimento
- 🔐 Firma, flusso di rilascio `dev → main` e GitHub Actions

## 🤝 Contribuire

Issue e pull request sono benvenute 🎉 Leggi prima [docs/DEVELOPMENT.md](docs/DEVELOPMENT.md) e [.trae/rules/project_rules.md](.trae/rules/project_rules.md): confini dei moduli, regole di privacy e test sono obbligatori.

- 🌿 Funzioni e correzioni vanno su `dev`, mai dirette su `main`
- 🧪 Le modifiche a motore di sessione, filtri, statistiche, duplicati e cronologia richiedono test unitari
- 🚫 Nessun SDK di analisi, nessun caricamento di foto, nessun permesso inutile

## 📄 Licenza e organizzazione

[MIT](LICENSE) © 2026 Foldable Time

Photidy è mantenuto da [Foldable Time](https://github.com/Foldable-Time), un’organizzazione open source che crede che i buoni strumenti debbano essere discreti, gratuiti e rispettosi della privacy: nessun tracciamento, nessun abbonamento e le tue foto non lasciano mai il dispositivo. Visita la pagina dell’organizzazione per altri progetti o aiuta a migliorare Photidy con issue e pull request.
