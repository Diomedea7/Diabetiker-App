# Verifikation der Version 0.2.0

Stand: 26. Dezember 2026. Gerät: Google Pixel 6a mit Android 17.

| Prüfung | Ergebnis |
| --- | --- |
| Debug-APK `assembleDebug` | erfolgreich |
| Release-Bundle `bundleRelease` | erfolgreich, nicht signiert |
| `testDebugUnitTest` | 8 Tests, 0 Fehler |
| `connectedDebugAndroidTest` | 5 Tests, 0 Fehler, 0 übersprungen |
| `lintDebug` | 0 Fehler, 29 Hinweise/Warnungen |
| `node tools/check_catalog.mjs` | bestanden: 300 eindeutige Einträge, 12 Kategorien, 81 GI-Richtwerte |
| `node tools/verify_gi_research.mjs` | bestanden: sieben Mittelwerte gegen Publikationstabellen geprüft, 74 vorhandene GI-Werte unverändert |
| USDA-Prüfung | 477 Nährstoffdefinitionen, kein GI-/GL-Feld; Protokoll in `data/usda-gi-audit.json` |

Die fünf Gerätetests prüfen kombinierte Suche, Sortierung und Kategorienfilter, Portionsberechnung und ungültige Eingaben, die neue Studien- und Lizenzanzeige, den Offline-Import mit 81 GI-Werten sowie die Migration von Room-Schema 1 auf 2. Der Migrationstest erstellt die alte Datenbank aus dem exportierten Schema und öffnet sie mit der produktiven Migration; Room validiert die neue Struktur. Ein vorhandener Merkeintrag bleibt dabei erhalten. Auch beim Austausch der Katalogrevision wird die Merkliste geprüft.

Der endgültige vollständige Gerätetestlauf war erfolgreich. Vorherige Läufe wurden durch den Sperrbildschirm beziehungsweise einen Orientierungswechsel während der UI-Synchronisierung unterbrochen. Ein Fehler im Serialisierer der zusätzlichen Room-Testbibliothek wurde durch einen Migrationstest mit SQLite und der produktiven Room-Bibliothek umgangen; die Schema- und Datenprüfung bleibt erhalten. Der Test wartet außerdem auf die erste Compose-Oberfläche, ohne einen fehlenden ersten Frame als Fehler zu behandeln.

Die Quellen- und Übertragbarkeitshinweise wurden auf dem Pixel zusätzlich visuell geprüft. Lange Beschriftungen bekommen genügend Platz für das zugehörige Symbol; die beiden Zahlenspalten der Nährwerttabelle haben einen eigenen Abstand und sind rechtsbündig ausgerichtet. Nach diesen Darstellungsänderungen wurden Debug- und Release-Build, acht Logiktests, fünf Gerätetests und Lint erneut erfolgreich ausgeführt.

Die fachliche Prüfung der Zuordnungen ist in `GI-RECHERCHE.md` dokumentiert. Die Softwaretests bestätigen weder die Übertragbarkeit auf jedes Produkt noch individuelle Blutzuckerreaktionen. Insbesondere Hirse und Orangensaft sind näherungsweise zugeordnete Referenzen mit sichtbaren Hinweisen.

Artefakte: `artifacts/Diabetes-App-0.2.0-debug.apk` und `artifacts/Diabetes-App-0.2.0-unsigned.aab`. Testberichte: `app/build/reports`, Geräte-Rohresultate: `app/build/outputs/androidTest-results`.

## Prüfung der Git-Übergabe

Der initiale Repository-Stand wurde auf der Windows-Workstation in ein neues temporäres Verzeichnis geklont. Dieser Klon enthielt keine `local.properties`, keine Originaldownloads und keine vorherigen Projekt-Build-Ausgaben. Mit dem vorhandenen JDK und dem über die Prozessumgebung angegebenen Android SDK bestanden `assembleDebug` und alle acht Logiktests; 47 Gradle-Aufgaben wurden ausgeführt. Globale Gradle-Abhängigkeiten durften aus dem vorhandenen Cache verwendet werden.

`node tools/check_catalog.mjs` bestand auch im frischen Klon. `node tools/write_strings.mjs` erzeugte beide Android-Sprachressourcen ohne Git-Differenz aus dem neuen, plattformunabhängigen `data/ui-strings.json`. Der Unix-Startbefehl `gradlew` ist mit Git-Dateimodus `100755` versioniert. Die über `.gitignore` ausgeschlossenen lokalen Downloads, Build-Dateien, SDK-Pfade und Signierdateien sind nicht im Repository enthalten.

Ein Build unter macOS oder ein iOS-Build wurde auf dieser Windows-Workstation nicht durchgeführt. Die Anleitung `IOS-START.md` beschreibt die dafür nötigen Schritte und die wiederverwendbaren Daten.

## Frühere Verifikation der Version 0.1.0

Stand: 26. Dezember 2026. Getestetes Gerät: Google Pixel 6a mit Android 17. Die endgültige Test-APK ist auf diesem Gerät installiert und geöffnet. Deutsch und Englisch wurden auf dem Gerät visuell geprüft; die ursprüngliche Einstellung „Systemsprache“ wurde anschließend wiederhergestellt.

| Prüfung | Ergebnis |
| --- | --- |
| Debug-APK `assembleDebug` | erfolgreich |
| Release-Bundle `bundleRelease`, einschließlich R8 und Release-Lint | erfolgreich, Bundle nicht signiert |
| `testDebugUnitTest` | 8 Tests, 0 Fehler |
| `connectedDebugAndroidTest` auf Pixel 6a / Android 17 | 3 Tests, 0 Fehler |
| `lintDebug` | 0 Fehler, 29 Hinweise/Warnungen |
| `node tools/check_catalog.mjs` | bestanden: 300 eindeutige Einträge, 12 Kategorien, 74 belegte Zuordnungen zu GI-Richtwerten |
| Visuelle Prüfung Deutsch/Englisch | Startseite mit Suche, Sortierung und Lebensmittelkarten geprüft |

Die Logiktests prüfen GL-Berechnung und Portionsskalierung, fehlende GI-Werte, alle vier numerischen Sortierungen einschließlich fehlender Werte am Ende, die Bedeutung der vorgeschlagenen Portion bei GL-Sortierung, zweisprachige Teilwortsuche, alternative Umlautschreibung, kombinierte Filter und ungültige Portionseingaben.

Die Gerätetests prüfen Suche mit Kategorienfilter und Sortierung, geänderte Portionen und Eingabefehler sowie den Offline-Import in Room. Außerdem wird ein Katalog-Revisionswechsel simuliert und geprüft, dass die separate Merkliste dabei erhalten bleibt. Die anfängliche Inkompatibilität der transitiv verwendeten Espresso-Version mit Android 17 wurde durch explizite Verwendung von Espresso 3.7.0 behoben.

Die verbleibenden Lint-Warnungen betreffen vor allem neuere verfügbare Bibliotheksversionen, ungenutzte vorbereitete Ressourcen, Pluralisierungsheuristiken und API-abhängige Manifestattribute. Es wurde keine Lint-Baseline angelegt und keine Fehlerprüfung deaktiviert.

Die fachliche Validierung der GI-Zuordnungen ist von den Softwaretests getrennt. Es wurden weder individuelle Blutzuckerreaktionen noch sämtliche Android-Versionen oder Gerätetypen getestet. GI-Werte sind Sekundärquellen-Richtwerte; fehlende Werte bleiben fehlend.

Artefakte im lokalen Ordner `artifacts`:

- `Diabetes-App-0.1.0-debug.apk`: installierbare Testversion, rund 20 MB.
- `Diabetes-App-0.1.0-unsigned.aab`: unsigniertes Release-Bundle, rund 4 MB.
- `screenshots/home-de.png` und `screenshots/home-en.png`: auf dem Pixel aufgenommene Screenshots.

Die Rohberichte stehen unter `app/build/reports`, die ursprünglichen Geräte-Testresultate unter `app/build/outputs/androidTest-results`.
