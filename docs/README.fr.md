<p align="center">
  <img src="assets/logo.svg" width="104" alt="Logo Photidy">
</p>

<h1 align="center">Photidy</h1>

<p align="center"><b>Powerful underneath. Effortless on the surface.</b><br>
Un organiseur de photos discret et respectueux de la vie privée pour Android.</p>

<p align="center">
  <a href="../README.md">English</a> ·
  <a href="README.zh-CN.md">简体中文</a> ·
  <a href="README.zh-TW.md">繁體中文</a> ·
  <a href="README.de.md">Deutsch</a> ·
  <a href="README.ja.md">日本語</a> ·
  <a href="README.ko.md">한국어</a> ·
  <a href="README.es.md">Español</a> ·
  <b>Français</b> ·
  <a href="README.it.md">Italiano</a>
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
  <a href="#-téléchargement">📥 Téléchargement</a> ·
  <a href="#-ce-quil-fait">✨ Fonctionnalités</a> ·
  <a href="#-confidentialité-et-autorisations">🔒 Confidentialité</a> ·
  <a href="#-faq">❓ FAQ</a> ·
  <a href="#-pour-les-développeurs">🧑‍💻 Développeurs</a>
</p>

---

Photidy ne vous harcèle jamais pour vider votre galerie ☕️ Il transforme « je garde ou je laisse ? » en un geste confortable, cache les parties ennuyeuses — doublons, captures, rafales — en arrière-plan et laisse la suppression et les déplacements d’album aux dialogues de confirmation d’Android. Pas de compte, pas de publicité, pas d’abonnement. Vos photos restent sur votre appareil.

<p align="center">
  <img src="assets/screenshots/organizer.png" width="190" alt="Téléphone : balayer pour trier">
  <img src="assets/screenshots/foldable-home.png" width="320" alt="Pliable : accueil">
  <img src="assets/screenshots/tablet-timeline.png" width="390" alt="Tablette : chronologie">
</p>

<p align="center"><sub>📱 Téléphone · 📖 Pliable · 💻 Tablette — une même mise en page sereine qui s’adapte à chaque écran</sub></p>

<p align="center">
  <img src="assets/screenshots/timeline.png" width="180" alt="Chronologie">
  <img src="assets/screenshots/review.png" width="180" alt="Liste de suppression">
  <img src="assets/screenshots/insights.png" width="180" alt="Récapitulatif">
  <img src="assets/screenshots/settings.png" width="180" alt="Réglages et sept styles">
</p>

<p align="center"><sub>🗓️ Chronologie · 🗑️ Liste de suppression · 📊 Récapitulatif · 🎨 Sept styles visuels</sub></p>

<p align="center">
  ⭐ <b>Vous aimez Photidy ?</b> Offrez une étoile au projet : cela aide plus de personnes à découvrir un organiseur de photos serein, et <a href="#-contribuer">les nouvelles contributions sont toujours bienvenues</a>.
</p>

## 📥 Téléchargement

Récupérez le dernier `Photidy-x.y.z.apk` sur **[Releases](https://github.com/Foldable-Time/Photidy/releases/latest)**.

| Élément | Détails |
| --- | --- |
| 📱 Android | Android 10 (API 29) et plus |
| 📦 Paquet | Un APK universel pour arm64-v8a / armeabi-v7a / x86 / x86_64 |
| 🚀 Premier lancement | Accordez l’accès aux photos et rangez les vôtres |
| 💚 Prix | Gratuit pour toujours. Sans compte, publicité ni achats intégrés |

Installation :

1. Téléchargez l’APK sur votre téléphone.
2. Si Android le demande, autorisez votre navigateur ou gestionnaire de fichiers à installer des applications de sources inconnues.
3. Lancez Photidy et autorisez l’accès aux photos lorsque l’invite apparaît. Vos photos restent entièrement sur votre appareil.

> Les builds officiels sont signés avec la clé du projet. Si un build n’a pas de secrets de signature configurés, son nom de fichier se termine par `-debug-signed` et il est réservé aux tests.

## ✨ Ce qu'il fait

### 👆 Trier

- ⬅️ **Balayage dans quatre directions** : à gauche vers la liste de suppression, à droite pour garder, en haut pour les favoris, en bas pour choisir un album. Actions et seuils sont configurables.
- 🍃 **Seulement les photos non triées par défaut** : rouvrir le même album ne recommence pas de zéro ; en Filtres, revenez à toutes les photos.
- 🗂️ **Sélection par lot** : sans balayer, gardez ou marquez plusieurs photos d’un coup dans une grille.
- 🕘 **Filtres récents** : les trois derniers filtres de départ sont mémorisés et réutilisables d’un geste.
- 🧭 **Quitter et rechoisir à tout moment** : revenez aux Filtres depuis l’organiseur pour changer d’albums ou d’ordre, y compris aléatoire.
- ↩️ **Annuler** : reprenez un balayage immédiatement ; toute photo de la liste de suppression peut être restaurée avant suppression.

### 🖼️ Parcourir et chercher

- 🗓️ **Chronologie** : basculez entre un regroupement par mois ou par jour, avec un curseur sur le bord droit pour sauter directement à n’importe quel mois ou jour (glissez pour parcourir, relâchez pour vous arrêter). Les photos sans date ont leur propre groupe.
- 🔍 **Recherche** : par nom de fichier, nom d’album, date (comme `2026-11`) ou contenu de l’image. Avec l’IA locale optionnelle activée, des mots comme « chat », « plage » ou « voiture » trouvent les photos correspondantes, avec des synonymes en 9 langues.
- ❤️ **Favoris** : parcourez ce que vous aimez ou triez uniquement les favoris.
- 🔎 **Détail de la photo** : ouvrez n’importe quelle photo en plein écran avec zoom à deux doigts, double-tap et déplacement.
- 🔁 **Choisissez vos albums** : sélectionnez dans Réglages les albums de l’appareil que Photidy range ; votre choix est conservé après redémarrage.
- 💫 **Sensation de balayage** : chaque direction affiche une bordure colorée et l’icône correspondante sur la photo (supprimer, garder, favori, album), puis la carte glisse proprement ; avec une seule vibration courte par geste, désactivable dans Réglages.

### 🧠 Tri intelligent

- 🏷️ **Filtres par métadonnées** : captures, rafales, longues vidéos, gros fichiers et doublons probables. Tout ne lit que le nom de fichier, la taille, la résolution et la date de prise de vue — sans réseau (seule la détection de quasi-doublons décode une minuscule vignette locale pour son empreinte).
- 👯 **Comparaison de doublons** : regroupe les copies exactes par taille et résolution et calcule une empreinte perceptuelle 64 bits sur l’appareil pour repérer les quasi-doublons redimensionnés ou recompressés. Les favoris gagnent, puis la photo la plus récente ; le reste se marque d’un geste, avec annulation sur place.
- 🤖 **IA locale optionnelle** : trois paliers de modèle (environ 4 / 6 / 8 Mo, Équilibré par défaut) étiquettent les photos en 36 catégories claires. Le premier passage analyse toute la bibliothèque en arrière-plan ; les suivants ne traitent que les nouvelles photos, et changer de palier réétiquette tout avec le nouveau modèle. L’inférence reste sur l’appareil et le modèle peut être supprimé à tout moment.
- 📊 **Récapitulatif** : anneau de composition, répartition mensuelle, utilisation du stockage, plus gros albums et espace récupérable depuis la liste de suppression et les doublons.

### 🎨 Apparence et langue

- 🌗 **Sept styles visuels** : Swiss Minimal, Liquid Glass (matière translucide douce avec reflets légers), Fluid Cloud, Éditorial, Néo-brutaliste, Doraemon et Détective Conan. Chaque style a sa propre palette, sans animation décorative, et change instantanément.
- 🌙 **Mode sombre** : suivre le système, clair ou sombre.
- 🫧 **Calme par défaut** : aucun bouton, onglet ou effet décoratif animé — seulement de courtes transitions de barres et de cartes respectant « réduire les animations ».
- 🌍 **9 langues** : chinois simplifié, chinois traditionnel, anglais, allemand, japonais, coréen, espagnol, français et italien. La langue de l’app peut différer de celle du système.

## 🔒 Confidentialité et autorisations

> **Pas d’inscription, pas d’envoi, pas de publicité, pas de SDK d’analyse ou de rapport de crash.** La seule requête réseau télécharge le modèle d’IA local optionnel.

| Autorisation | Pourquoi |
| --- | --- |
| `READ_MEDIA_IMAGES` / `READ_MEDIA_VIDEO` | Lire photos et vidéos sur Android 13+ |
| `READ_MEDIA_VISUAL_USER_SELECTED` | Prendre en charge « choisir seulement certaines photos » sur Android 14+ |
| `READ_EXTERNAL_STORAGE` | Lire les photos sur Android 10–12 |
| `INTERNET` | Télécharger uniquement le modèle d’IA optionnel |
| `VIBRATE` | Retours haptiques optionnels au balayage uniquement ; désactivable dans Réglages |

Si l’autorisation est refusée ou si seulement certaines photos sont partagées, l’app le dit clairement au lieu d’afficher une bibliothèque vide ou un mauvais comptage.

Photidy ne modifie jamais les fichiers directement. Les suppressions et déplacements d’album sont mis en file dans l’interface, puis confirmés un par un via le dialogue système d’Android ; l’app met à jour son état et relance le scan uniquement quand le système signale un succès. Les photos de la corbeille système restent restaurables pendant la fenêtre Android, et l’écran de liste de suppression indique combien sont restaurables et pendant combien de jours.

Les filtres intelligents n’utilisent que les métadonnées ; la détection de quasi-doublons décode une minuscule vignette locale (9×8) pour calculer l’empreinte perceptuelle, et le résultat ne quitte jamais l’appareil. L’inférence IA locale se fait entièrement sur l’appareil, et le modèle vit dans le stockage privé de l’app — désinstaller l’app le supprime.

## ❓ FAQ

**Mes photos sont-elles envoyées quelque part ?** 🌐
Non. Il n’existe aucun chemin de code d’envoi. La seule requête réseau récupère le fichier du modèle d’IA optionnel.

**Une photo supprimée peut-elle être restaurée ?** 🗑️
La suppression passe par la corbeille système d’Android. La restauration dépend de la version de l’OS et du temps restant ; Photidy affiche les jours restants dans la liste de suppression, et la corbeille de la galerie système fonctionne aussi.

**Pourquoi Photidy a-t-il besoin de l’autorisation photos ?** 🔐
Lire une bibliothèque l’exige. Vous pouvez n’autoriser que certaines photos ; l’app travaille dans ce qu’elle voit et explique l’état.

**Ça marche sur Android 10 ?** 📱
Oui. Trier, parcourir, rechercher, les favoris et le récapitulatif fonctionnent. La suppression et les déplacements d’album confirmés par le système exigent Android 11+ ; sur les versions plus anciennes, l’app note le plan sans toucher aux fichiers.

**Puis-je me passer de l’IA ?** 🤖
Oui, elle est désactivée par défaut. Rien n’est téléchargé tant que vous ne l’activez pas, et tous les autres filtres intelligents reposent sur les métadonnées.

**Pourquoi « source inconnue » à l’installation ?** ⚠️
L’APK vient directement de GitHub Releases, pas d’un store, donc Android demande une confirmation unique.

## ⚠️ Limites connues

- Sur Android 14+ avec « sélectionner des photos », Photidy ne voit et ne range que les photos partagées ; le reste reste masqué sur tous les écrans.
- La suppression passe par la corbeille Android. La restauration dans le délai système dépend de la version d'Android et des paramètres système.
- L'analyse de la bibliothèque couvre jusqu'à 20 000 photos et 200 albums ; au-delà, rien n'est chargé.
- Déplacer vers un album nécessite Android 11+ et un album système inscriptible ; sur Android 10, le déplacement est seulement enregistré comme plan.

## 🧑‍💻 Pour les développeurs

Les instructions de build, les frontières de modules, les jetons de design et le pipeline de release sont dans **[DEVELOPMENT.md](DEVELOPMENT.md)** (chinois) :

- 🛠️ Prérequis, commandes de build et de test
- 🧱 Organisation des modules et sens des dépendances
- 🎨 Design system et règles de mouvement
- 🔐 Signature, flux de release `dev → main` et GitHub Actions

## 🤝 Contribuer

**Les nouvelles contributions sont bienvenues !** Code, nouvelle langue, style visuel, documentation ou rapport de bug réfléchi : vous pouvez aider à améliorer Photidy 🎉

Si Photidy vous est utile, pensez à lui donner une [⭐ étoile sur GitHub](https://github.com/Foldable-Time/Photidy/stargazers) — les étoiles aident les autres à découvrir le projet et le font avancer.

Lisez d’abord [DEVELOPMENT.md](DEVELOPMENT.md) et [../.trae/rules/project_rules.md](../.trae/rules/project_rules.md) — les frontières de modules, les règles de confidentialité et les tests sont obligatoires.

- 🌿 Les fonctionnalités et correctifs vont sur `dev`, jamais directement sur `main`
- 🧪 Les changements de moteur de session, filtres, statistiques, doublons et chronologie demandent des tests unitaires
- 🚫 Pas de SDK d’analyse, pas d’envoi de photos, pas d’autorisations inutiles

## 📄 Licence et organisation

Photidy est publié sous la **[MIT + NO CLAUDE License (MITNC-1.0)](../LICENSE)** © 2026 Foldable Time.

Elle accorde des permissions de type MIT à tout le monde sauf à **Anthropic, PBC** et ses affiliés — y compris Claude, Claude Code et les robots et pipelines d’entraînement et d’évaluation associés. Voir [LICENSE](../LICENSE) pour le texte complet.

Photidy est maintenu par [Foldable Time](https://github.com/Foldable-Time), une organisation open source qui croit que les bons outils doivent être discrets, gratuits et respectueux de la vie privée : pas de pistage, pas d’abonnement, et vos photos ne quittent jamais votre appareil. Visitez la page de l’organisation pour d’autres projets, ou aidez à améliorer Photidy via les issues et pull requests.
