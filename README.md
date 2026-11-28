# LeafRepair

Application Android native de diagnostic pratique, carnet d'intervention et entretien, pensée pour fonctionner hors ligne pour les données personnelles.

## Version 0.3.0

### Fonctionnalités
- Diagnostic guidé par domaine et symptôme.
- Fiches appareils, historique, inventaire, rappels et notes techniques.
- Export JSON des données locales.
- Tests Android réellement accessibles : niveau/température/tension déclarés de la batterie, espace de stockage interne, mémoire disponible, capteurs exposés, état réseau et zone de test tactile.
- Mini-décodeur de codes OBD-II courants avec recherche technique externe.
- Accès direct à des ressources de réparation : iFixit, Repair Clinic et documentation officielle Samsung.
- Icône LeafRepair et interface native Android.

## Limites techniques
- Les mesures batterie sont les valeurs publiées par Android et ne constituent pas une mesure de capacité ou de santé chimique.
- Le test tactile est un contrôle manuel de la zone de l'écran.
- L'accès aux diagnostics Samsung dépend de Samsung Members et de la version de l'appareil.
- La communication OBD-II Bluetooth, les tests électroniques avec multimètre, l'analyse photo/IA et les bases complètes de manuels ne sont pas encore intégrés.
- Les procédures externes restent hébergées par leurs éditeurs ; l'application ne copie pas leurs contenus propriétaires.
- Les diagnostics proposés sont des pistes de vérification, pas une certification professionnelle.

## Compilation
Avec JDK 17, Android SDK 35 et Gradle 8.9 :

```bash
gradle assembleDebug
```

APK : `app/build/outputs/apk/debug/app-debug.apk`.
