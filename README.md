# Vitalis

Aide à la décision pour les équipes de **réanimation et d'anesthésie** : retrouver une
recommandation, une conduite à tenir ou une dose, en **quelques secondes et sans connexion**.

Vitalis est un lecteur de documents indexé en local. Vous importez les recommandations
que vous utilisez au quotidien (PDF, DOCX, texte) ; l'app en extrait le texte, le découpe
en passages et construit un index plein texte insensible aux accents. Aucune donnée ne quitte
l'appareil, aucun compte, aucun serveur.

---

## Fonctionnalités de la version 0.1.0

| | |
|---|---|
| **Recherche instantanée** | Recherche plein texte dans tous les documents importés, avec surlignage des termes et extrait contextualisé (page + section). |
| **Lecture** | Affiche le document par pages (PDF) ou par sections (DOCX), taille de texte réglable, favoris. |
| **Outils de calcul** | SOFA, PaO₂/FiO₂ + Berlin, Glasgow, Cockcroft-Gault, dose → débit de perfusion, natrémie corrigée. |
| **Favoris & récents** | Accès en un geste aux documents les plus consultés. |
| **Bibliothèque** | Import par lots, détection des doublons (empreinte SHA-256), édition des métadonnées, suppression. |
| **Réglages** | Thème (système / clair / sombre), taille du texte du lecteur. |

---

## Prérequis

- **Android Studio** (Ladybug ou plus récent), avec le **SDK Android 35**
- **JDK 17** (Android Studio en embarque un)
- Un appareil ou émulateur en **Android 8.0 (API 26)** ou supérieur

---

## Ouvrir et compiler

```bash
# depuis le dossier du projet
./gradlew assembleDebug        # ou build.gradle : Run > Make Project dans Android Studio
```

L'APK est produit dans `app/build/outputs/apk/debug/`.

> Si Android Studio signale un wrapper manquant, utilisez **File > Sync Project with
> Gradle Files** ; le wrapper Gradle 8.9 est fourni.

---

## Importer des documents

1. **Bibliothèque** (ou l'accueil) → **Importer**.
2. Choisissez un ou plusieurs fichiers PDF / DOCX / TXT / MD.
3. L'extraction du texte et l'indexation se font **sur l'appareil**, en arrière-plan.

Ce qui est supporté :

- **PDF** avec couche texte — pagination conservée (les passages restent rattachés à leur page).
- **DOCX** — les titres de style donnent les sections.
- **TXT / MD** — saut de page (`form feed`) respecté.

Ce qui **n'est pas** supporté en v0.1.0 :

- **PDF scannés** (image seule) : aucun texte n'est extractible, le document apparaît dans la
  bibliothèque marqué « sans texte » mais n'est pas indexé. Une version éditée du document est
  nécessaire.
- **.doc** (ancien format binaire) : ré-enregistrez le fichier en .docx ou .pdf.
- Les documents sont dédupliqués par empreinte SHA-256 : réimporter un fichier déjà présent
  n'en crée pas de doublon.

---

## Architecture

```
app/src/main/java/com/vitalis/
├── core/
│   ├── text/        TextNormalizer  — pliage (accents), requêtes FTS, surlignage, extraits
│   └── settings/    SettingsStore   — thème, taille de texte (StateFlow)
├── data/
│   ├── db/          Room : document, passage, index passage_fts (FTS4)
│   ├── importer/    Extracteurs PDF (PDFBox) / DOCX (ZIP+XML) / texte + découpage en passages
│   └── LibraryRepository.kt   import, recherche, favoris, métadonnées
├── tools/           Formules cliniques déclaratives (ClinicalTool) + ToolRegistry
├── di/AppContainer.kt         injection manuelle (pas de génération de code)
└── ui/
    ├── navigation/  routes + barre de navigation
    ├── screens/     accueil, lecteur, bibliothèque, favoris, outils, réglages
    ├── components/  cartes document, surlignage, bandes d'alerte
    └── theme/       palette clinique (encre + sarcelle), alertes en couleur
```

### Choix structurants

- **Kotlin + Jetpack Compose**, application mono-module : démarrage rapide, peu de code.
- **Injection manuelle** via `AppContainer` : pas de Hilt/KSP supplémentaire, débogage direct.
- **Room + FTS4** avec un index **normalisé en amont** (accents supprimés à l'indexation *et* à
  la requête). On ne dépend donc pas des réglages du tokenizer SQLite : « réanimation » et
  « reanimation » sont équivalents.
- **Recherche par passage** : on n'affiche pas « le bon document », mais l'endroit exact où le
  terme apparaît — c'est ce qui compte au lit du patient.
- **Aucun réseau** : la base, l'index et les préférences sont sur l'appareil. La mise à jour du
  contenu se fait en réimportant la version mise à jour d'un document.

### Ajouter un outil de calcul

Créer une classe implémentant `ClinicalTool` dans `tools/ClinicalTools.kt` puis l'ajouter dans
`ToolRegistry.default()`. Un outil est purement déclaratif :

```kotlin
class MonOutil : ClinicalTool {
    override val id = "mon-outil"
    override val title = "…"
    override val subtitle = "…"
    override val category = "Scores"
    override val reference = "Formule de référence…"
    override val inputs = listOf(
        NumberInput("age", "Âge", "ans", default = 65.0, min = 18.0, max = 110.0, decimals = 0),
        ChoiceInput("sexe", "Sexe", listOf("Homme", "Femme")),
    )
    override fun compute(values: Map<String, Double>): ToolResult? = TODO("…")
}
```

La saisie, l'affichage des résultats et les niveaux d'alerte (`ToolAlert`) sont gérés par
l'écran `ToolScreen` — aucune UI à écrire.

---

## Tests de la logique métier

La normalisation de texte, le découpage en passages et les formules cliniques sont testables
sans Android :

```bash
kotlinc app/src/main/java/com/vitalis/core/text \
        app/src/main/java/com/vitalis/tools \
        -include-runtime -d out.jar
java -jar out.jar
```

(les formules et la normalisation ne dépendent d'aucune API Android)

---

## Avertissement

Outil d'aide à la décision. Le contenu importé reste sous la responsabilité de l'utilisateur et
ne remplace jamais le jugement clinique, la lecture intégrale de la recommandation source, ni les
protocoles validés par votre service.
