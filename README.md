# Création d'une Application de Localisation avec OpenStreetMap

> Application Android développée en Java permettant de récupérer la position de l’utilisateur, l’envoyer vers un backend PHP/MySQL, puis afficher les positions enregistrées sur une carte OpenStreetMap avec OSMDroid.

![Platform](https://img.shields.io/badge/platform-Android-green)
![Language](https://img.shields.io/badge/language-Java-orange)
![Map](https://img.shields.io/badge/map-OpenStreetMap-blue)
![Library](https://img.shields.io/badge/library-OSMDroid-purple)
![Backend](https://img.shields.io/badge/backend-PHP-blue)
![Database](https://img.shields.io/badge/database-MySQL-yellow)
![HTTP](https://img.shields.io/badge/network-Volley-red)

## Objectif du lab

Ce lab a pour objectif de créer une application Android complète de localisation en temps réel.

L’application permet de :

* demander la permission de localisation ;
* récupérer la position GPS ou réseau de l’utilisateur ;
* envoyer latitude, longitude, date et identifiant appareil vers un serveur PHP ;
* stocker les positions dans une base MySQL ;
* récupérer les positions enregistrées au format JSON ;
* afficher les positions sur une carte OpenStreetMap ;
* ajouter des marqueurs sur la carte avec OSMDroid.

## demo video 



https://github.com/user-attachments/assets/81686610-c185-4d9e-b940-d2a6b8a4cfe0



## Technologies utilisées

### Android

* Java
* Android Studio
* LocationManager
* Runtime Permissions
* Volley
* OSMDroid
* OpenStreetMap

### Backend

* PHP
* MySQL
* PDO
* XAMPP
* JSON

## Architecture générale

```text
MapApplication/
│
├── app/                         # Application Android Java
│
└── backend-map_project/          # Backend PHP/MySQL, optionnel
    │
    ├── createPosition.php
    ├── getPosition.php
    └── database.sql
```

## Fonctionnement global

```text
Utilisateur
   ↓
Lance l’application Android
   ↓
Autorise la localisation
   ↓
L’application récupère latitude et longitude
   ↓
Volley envoie les données vers createPosition.php
   ↓
PHP insère les données dans MySQL
   ↓
L’utilisateur clique sur "Afficher La Map"
   ↓
GoogleMapActivity ouvre OpenStreetMap
   ↓
L’application appelle getPosition.php
   ↓
Les positions JSON sont transformées en marqueurs
   ↓
Les markers s’affichent sur la carte
```

## Fonctionnalités

| Fonctionnalité     | Description                                                   |
| ------------------ | ------------------------------------------------------------- |
| Localisation       | Récupération de latitude et longitude avec `LocationManager`  |
| Permission runtime | Demande de `ACCESS_FINE_LOCATION` et `ACCESS_COARSE_LOCATION` |
| Envoi HTTP         | Envoi des positions vers PHP avec Volley                      |
| Stockage distant   | Insertion des positions dans MySQL                            |
| JSON               | Récupération des positions au format JSON                     |
| Carte              | Affichage avec OpenStreetMap via OSMDroid                     |
| Markers            | Ajout de marqueurs pour chaque position enregistrée           |
| Backend local      | Utilisation de XAMPP avec PHP/MySQL                           |

## Structure Android

```text
app/src/main/java/com/example/mapapplication/
│
├── MainActivity.java
└── GoogleMapActivity.java
```

```text
app/src/main/res/layout/
│
├── activity_main.xml
└── activity_google_map.xml
```

## Interface utilisateur

L’écran principal contient un bouton :

```text
Afficher La Map
```

Ce bouton ouvre l’activité contenant la carte OpenStreetMap.

## Permissions Android

Dans `AndroidManifest.xml` :

```xml
<uses-permission android:name="android.permission.ACCESS_FINE_LOCATION" />
<uses-permission android:name="android.permission.ACCESS_COARSE_LOCATION" />
<uses-permission android:name="android.permission.INTERNET" />
<uses-permission android:name="android.permission.ACCESS_NETWORK_STATE" />
```

Comme le backend local utilise HTTP, l’application autorise le trafic clair :

```xml
android:usesCleartextTraffic="true"
```

## Dépendances Gradle

```kotlin
implementation("com.android.volley:volley:1.2.1")
implementation("org.osmdroid:osmdroid-android:6.1.20")
```

## Backend PHP/MySQL

Le backend doit être placé dans le dossier XAMPP :

```text
C:\xampp\htdocs\map_project
```

Fichiers backend :

```text
map_project/
│
├── createPosition.php
├── getPosition.php
└── database.sql
```

## Base de données

Nom de la base :

```sql
map_project
```

Table :

```sql
CREATE TABLE IF NOT EXISTS `positions` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `latitude` double NOT NULL,
  `longitude` double NOT NULL,
  `date` datetime NOT NULL,
  `imei` varchar(50) NOT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
```

## Endpoints PHP

| Endpoint             | Méthode  | Rôle                           |
| -------------------- | -------- | ------------------------------ |
| `createPosition.php` | POST     | Insérer une position           |
| `getPosition.php`    | GET/POST | Retourner toutes les positions |

## Exemple de réponse `createPosition.php`

```json
{
  "success": true,
  "message": "Position enregistrée avec succès",
  "received": {
    "latitude": "33.5731",
    "longitude": "-7.5898",
    "date": "2026-05-31 19:00:00",
    "imei": "TEST_DEVICE"
  }
}
```

## Exemple de réponse `getPosition.php`

```json
{
  "success": true,
  "positions": [
    {
      "id": "1",
      "latitude": "33.5731",
      "longitude": "-7.5898",
      "date": "2026-05-31 19:00:00",
      "imei": "TEST_DEVICE"
    }
  ]
}
```

## Configuration des URLs

### Émulateur Android Studio

Dans `MainActivity.java` :

```java
String insertUrl = "http://10.0.2.2/map_project/createPosition.php";
```

Dans `GoogleMapActivity.java` :

```java
String showUrl = "http://10.0.2.2/map_project/getPosition.php";
```

### Téléphone réel

Remplacer `10.0.2.2` par l’adresse IP du PC.

Exemple :

```java
String insertUrl = "http://192.168.100.168/map_project/createPosition.php";
String showUrl = "http://192.168.100.168/map_project/getPosition.php";
```

Le téléphone et le PC doivent être connectés au même réseau Wi-Fi ou hotspot.

## Tests backend avec PowerShell

Tester la récupération des positions :

```powershell
Invoke-RestMethod -Uri "http://localhost/map_project/getPosition.php" -Method GET
```

Tester l’insertion :

```powershell
$body = @{
    latitude = "33.5731"
    longitude = "-7.5898"
    date = "2026-05-31 19:00:00"
    imei = "TEST_DEVICE_POWERSHELL"
}

Invoke-RestMethod `
    -Uri "http://localhost/map_project/createPosition.php" `
    -Method POST `
    -Body $body `
    -ContentType "application/x-www-form-urlencoded"
```

Vérifier dans phpMyAdmin :

```sql
USE map_project;
SELECT * FROM `positions` ORDER BY id DESC;
```

## Scénario de test Android

```text
1. Démarrer Apache et MySQL dans XAMPP.
2. Tester getPosition.php dans le navigateur.
3. Lancer l’application Android.
4. Accepter la permission de localisation.
5. Attendre la réception d’une position.
6. Vérifier que la position est envoyée au serveur.
7. Vérifier phpMyAdmin > map_project > positions.
8. Cliquer sur "Afficher La Map".
9. Vérifier que OpenStreetMap s’ouvre.
10. Vérifier que les markers apparaissent sur la carte.
```

## Captures recommandées

Créer un dossier :

```text
docs/screenshots/
```

Captures à ajouter :

```text
docs/screenshots/01_backend_get_position.png
docs/screenshots/02_powershell_insert_success.png
docs/screenshots/03_phpmyadmin_positions.png
docs/screenshots/04_android_home.png
docs/screenshots/05_permission_location.png
docs/screenshots/06_position_sent.png
docs/screenshots/07_osm_markers.png
```

Exemple d’intégration :

```md
![Backend getPosition](docs/screenshots/01_backend_get_position.png)
![Insertion PowerShell](docs/screenshots/02_powershell_insert_success.png)
![Table positions](docs/screenshots/03_phpmyadmin_positions.png)
![Écran Android](docs/screenshots/04_android_home.png)
![Permission localisation](docs/screenshots/05_permission_location.png)
![Position envoyée](docs/screenshots/06_position_sent.png)
![Carte OpenStreetMap](docs/screenshots/07_osm_markers.png)
```

## Problèmes fréquents

### `NoConnectionError`

Cause probable :

* mauvaise URL ;
* Apache arrêté ;
* téléphone et PC pas sur le même réseau ;
* pare-feu Windows bloque Apache.

Correction :

* émulateur : utiliser `10.0.2.2` ;
* téléphone réel : utiliser l’IP du PC ;
* autoriser Apache dans le pare-feu.

### Carte vide

Cause probable :

* pas d’accès Internet ;
* OSMDroid ne charge pas les tuiles ;
* permissions réseau manquantes.

Correction :

* vérifier `INTERNET` dans le manifest ;
* vérifier que le téléphone ou l’émulateur a Internet ;
* vérifier `network_security_config.xml`.

### Aucune position en base

Cause probable :

* permission localisation refusée ;
* GPS désactivé ;
* URL `createPosition.php` incorrecte ;
* erreur PHP/MySQL.

Correction :

* tester `createPosition.php` avec PowerShell ;
* vérifier phpMyAdmin ;
* afficher la réponse serveur dans Logcat.

## Sécurité et bonnes pratiques

Pour une version de production :

* utiliser HTTPS ;
* ajouter une authentification ;
* valider strictement les données côté serveur ;
* limiter la fréquence d’envoi des positions ;
* informer l’utilisateur sur la collecte de position ;
* proposer une option de suppression des données.

## Conclusion

Ce lab montre comment construire une application Android de localisation basée sur OpenStreetMap.

Il combine la gestion des permissions Android, la récupération de la position avec `LocationManager`, les requêtes HTTP avec Volley, le stockage MySQL avec PHP/PDO et l’affichage cartographique avec OSMDroid.

Contrairement à Google Maps, cette solution ne nécessite pas de clé API Google Maps ni de carte bancaire.
