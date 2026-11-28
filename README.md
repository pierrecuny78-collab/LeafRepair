# LeafRepair

Application Android native de diagnostic organisé, carnet de réparation et entretien.

## Version
0.1.0 — socle fonctionnel initial.

## Fonctionnalités présentes
- Accueil et navigation par domaines.
- Préparation d'un diagnostic guidé (collecte structurée, sans prétendre mesurer le matériel).
- Enregistrement local des appareils.
- Carnet d'interventions horodatées.
- Inventaire local de pièces et outils.
- Export JSON des données via le sélecteur de fichiers Android.
- Fonctionnement hors connexion pour les données locales.
- Workflow GitHub Actions pour compiler et publier l'APK debug en artifact.

## Compiler
Avec JDK 17, Android SDK 35 et Gradle 8.9 :

```bash
gradle assembleDebug
```

APK : `app/build/outputs/apk/debug/app-debug.apk`.

## Limites honnêtes
Les diagnostics sont des fiches de préparation et de collecte d'informations. Cette version ne prétend pas lire les capteurs, interroger OBD-II, identifier automatiquement une panne par IA, ni contenir une base exhaustive de manuels.
