# OpenStreetMap Location Application

> Android application developed in Java that retrieves the user's location, sends it to a PHP/MySQL backend, and displays saved positions on an OpenStreetMap using OSMDroid.

![Platform](https://img.shields.io/badge/platform-Android-green)
![Language](https://img.shields.io/badge/language-Java-orange)
![Map](https://img.shields.io/badge/map-OpenStreetMap-blue)
![Library](https://img.shields.io/badge/library-OSMDroid-purple)
![Backend](https://img.shields.io/badge/backend-PHP-blue)
![Database](https://img.shields.io/badge/database-MySQL-yellow)
![HTTP](https://img.shields.io/badge/network-Volley-red)

## Lab Objective

The objective of this lab is to create a complete real-time Android location application.

The application can:

* request location permission;
* retrieve the user's GPS or network location;
* send the latitude, longitude, date, and device identifier to a PHP server;
* store positions in a MySQL database;
* retrieve saved positions in JSON format;
* display positions on an OpenStreetMap;
* add markers to the map using OSMDroid.

## Demo Video

https://github.com/user-attachments/assets/81686610-c185-4d9e-b940-d2a6b8a4cfe0

## Technologies Used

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

## General Architecture

```text
MapApplication/
│
├── app/                          # Java Android application
│
└── backend-map_project/          # Optional PHP/MySQL backend
    │
    ├── createPosition.php
    ├── getPosition.php
    └── database.sql
```

## General Workflow

```text
User
   ↓
Launches the Android application
   ↓
Grants location permission
   ↓
The application retrieves latitude and longitude
   ↓
Volley sends the data to createPosition.php
   ↓
PHP inserts the data into MySQL
   ↓
The user clicks "Show Map"
   ↓
GoogleMapActivity opens OpenStreetMap
   ↓
The application calls getPosition.php
   ↓
JSON positions are converted into markers
   ↓
The markers are displayed on the map
```

## Features

| Feature | Description |
|---|---|
| Location | Retrieves latitude and longitude using `LocationManager` |
| Runtime permission | Requests `ACCESS_FINE_LOCATION` and `ACCESS_COARSE_LOCATION` |
| HTTP requests | Sends positions to PHP using Volley |
| Remote storage | Inserts positions into MySQL |
| JSON | Retrieves positions in JSON format |
| Map | Displays OpenStreetMap using OSMDroid |
| Markers | Adds a marker for each saved position |
| Local backend | Uses XAMPP with PHP/MySQL |

## Android Structure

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

## User Interface

The main screen contains a button:

```text
Show Map
```

This button opens the activity containing the OpenStreetMap.

## Android Permissions

In `AndroidManifest.xml`:

```xml
<uses-permission android:name="android.permission.ACCESS_FINE_LOCATION" />
<uses-permission android:name="android.permission.ACCESS_COARSE_LOCATION" />
<uses-permission android:name="android.permission.INTERNET" />
<uses-permission android:name="android.permission.ACCESS_NETWORK_STATE" />
```

Because the local backend uses HTTP, the application allows cleartext traffic:

```xml
android:usesCleartextTraffic="true"
```

## Gradle Dependencies

```kotlin
implementation("com.android.volley:volley:1.2.1")
implementation("org.osmdroid:osmdroid-android:6.1.20")
```

## PHP/MySQL Backend

The backend must be placed in the XAMPP directory:

```text
C:\xampp\htdocs\map_project
```

Backend files:

```text
map_project/
│
├── createPosition.php
├── getPosition.php
└── database.sql
```

## Database

Database name:

```sql
map_project
```

Table:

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

## PHP Endpoints

| Endpoint | Method | Role |
|---|---|---|
| `createPosition.php` | POST | Insert a position |
| `getPosition.php` | GET/POST | Return all saved positions |

## Example `createPosition.php` Response

```json
{
  "success": true,
  "message": "Position saved successfully",
  "received": {
    "latitude": "33.5731",
    "longitude": "-7.5898",
    "date": "2026-05-31 19:00:00",
    "imei": "TEST_DEVICE"
  }
}
```

## Example `getPosition.php` Response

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

## URL Configuration

### Android Studio Emulator

In `MainActivity.java`:

```java
String insertUrl = "http://10.0.2.2/map_project/createPosition.php";
```

In `GoogleMapActivity.java`:

```java
String showUrl = "http://10.0.2.2/map_project/getPosition.php";
```

### Physical Device

Replace `10.0.2.2` with the computer's IP address.

Example:

```java
String insertUrl = "http://192.168.100.168/map_project/createPosition.php";
String showUrl = "http://192.168.100.168/map_project/getPosition.php";
```

The phone and computer must be connected to the same Wi-Fi network or hotspot.

## Backend Tests with PowerShell

Test position retrieval:

```powershell
Invoke-RestMethod -Uri "http://localhost/map_project/getPosition.php" -Method GET
```

Test insertion:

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

Verify the result in phpMyAdmin:

```sql
USE map_project;
SELECT * FROM `positions` ORDER BY id DESC;
```

## Android Test Scenario

```text
1. Start Apache and MySQL in XAMPP.
2. Test getPosition.php in the browser.
3. Launch the Android application.
4. Grant location permission.
5. Wait for the application to retrieve a position.
6. Verify that the position is sent to the server.
7. Check phpMyAdmin > map_project > positions.
8. Click "Show Map".
9. Verify that OpenStreetMap opens.
10. Verify that the markers appear on the map.
```

## Recommended Screenshots

Create the following directory:

```text
docs/screenshots/
```

Recommended screenshots:

```text
docs/screenshots/01_backend_get_position.png
docs/screenshots/02_powershell_insert_success.png
docs/screenshots/03_phpmyadmin_positions.png
docs/screenshots/04_android_home.png
docs/screenshots/05_permission_location.png
docs/screenshots/06_position_sent.png
docs/screenshots/07_osm_markers.png
```

Integration example:

```md
![Backend getPosition](docs/screenshots/01_backend_get_position.png)
![PowerShell insertion](docs/screenshots/02_powershell_insert_success.png)
![Positions table](docs/screenshots/03_phpmyadmin_positions.png)
![Android screen](docs/screenshots/04_android_home.png)
![Location permission](docs/screenshots/05_permission_location.png)
![Position sent](docs/screenshots/06_position_sent.png)
![OpenStreetMap markers](docs/screenshots/07_osm_markers.png)
```

## Common Issues

### `NoConnectionError`

Possible causes:

* incorrect URL;
* Apache is not running;
* the phone and computer are not connected to the same network;
* Windows Firewall is blocking Apache.

Solutions:

* emulator: use `10.0.2.2`;
* physical device: use the computer's IP address;
* allow Apache through Windows Firewall.

### Empty Map

Possible causes:

* no Internet access;
* OSMDroid cannot load map tiles;
* missing network permissions.

Solutions:

* verify the `INTERNET` permission in the manifest;
* verify that the phone or emulator has Internet access;
* verify `network_security_config.xml`.

### No Position Stored in the Database

Possible causes:

* location permission was denied;
* GPS is disabled;
* the `createPosition.php` URL is incorrect;
* a PHP/MySQL error occurred.

Solutions:

* test `createPosition.php` with PowerShell;
* verify the data in phpMyAdmin;
* display the server response in Logcat.

## Security and Best Practices

For a production version:

* use HTTPS;
* add authentication;
* strictly validate data on the server side;
* limit the frequency of position submissions;
* clearly inform the user about location collection;
* provide an option to delete collected data.

## Conclusion

This lab demonstrates how to build an Android location application based on OpenStreetMap.

It combines Android permission management, location retrieval with `LocationManager`, HTTP requests with Volley, MySQL storage through PHP/PDO, and map visualization with OSMDroid.

Unlike Google Maps, this solution does not require a Google Maps API key or a payment card.
