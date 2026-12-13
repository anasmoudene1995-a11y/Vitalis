# Vitalis — By Dr MOUDENE Anas

Application Android native (**Kotlin + Jetpack Compose**) de protocoles cliniques hors-ligne et d’outils d’aide au lit du patient en anesthésie-réanimation, urgences, obstétrique, douleur et pédiatrie.

## Fonctionnalités
- **7 spécialités codées par couleur** organisées en **sous-chapitres** (**70 protocoles cliniques**, 10 par spécialité) : *Urgences*, *Anesthésie*, *Anesthésie locorégionale (ALR)*, *Obstétrique*, *Réanimation urgences*, *Douleur* et *Pédiatrie*.
- **Index alphabétique & recherche instantanée** (insensible aux accents) en tête du menu sur **40 fiches médicaments** (posologie adulte/pédiatrique, adaptation à l’insuffisance rénale `30–15 mL/min` / `< 15 mL/min / HD` / `CVVHD`, statut dialysable, légendes) et les **70 protocoles**.
- **Lecteur de protocole** avec alertes critiques, favoris (*Mon sommaire*), surlignage persistant par bloc, effacement des surlignages, réglage de la taille du texte (`A−` / `A+`), tableaux posologiques, liens vers les fiches médicaments et bloc **Références & recommandations**.
- **3 calculateurs cliniques** (unit-testés) :
  - Posologie au poids & débit pousse-seringue (IVSE `mL/h`)
  - Clairance de la créatinine (**Cockcroft-Gault**, `µmol/L` & `mg/dL`, palier rénal automatique)
  - Poids idéal (**Devine**), Poids ajusté (`0,4`), IMC et Volume courant protecteur (`6 mL/kg PI`)
- **Historique**, **Actualités** (suivi non lu), **Aide**, et thème **Clair / Sombre / Système**.
- **100 % hors-ligne & personnalisable** via [app/src/main/assets/vitalis_content.json](app/src/main/assets/vitalis_content.json).

## Structure du projet
- `app/src/main/assets/vitalis_content.json` — Base clinique hors-ligne sourcée (SFAR 2024–2026, SRLF / ESICM, ERC 2025, CNGOF / CARO, ADARPEF / ESAIC, GIHP, HAS, SiteGPR)
- `app/src/main/kotlin/com/vitalis/protocols/` — Code Android Kotlin + Jetpack Compose + Navigation 3
- `app/src/test/kotlin/com/vitalis/protocols/ClinicalCalculatorsTest.kt` — Tests unitaires JUnit des calculateurs
- `preview/` — Aperçu navigateur interactif (charge `vitalis_content.json` directement)

> **Avertissement clinique :** Contenu structuré hors-ligne basé sur des synthèses de recommandations publiques. À vérifier et adapter selon les protocoles locaux de votre établissement avant usage clinique.
