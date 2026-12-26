# Diabetes-App für Android

Native Android-App in Kotlin und Jetpack Compose, Arbeitstitel „Diabetes-App“. Offline-Katalog in Room, Deutsch und Englisch, dunkelblaue Gestaltung mit heller und dunkler Darstellung.

Repository: [Diomedea7/Diabetiker-App](https://github.com/Diomedea7/Diabetiker-App). Für die spätere native iOS-Version siehe [Start auf dem Mac](docs/IOS-START.md). Der [versionierte Dateiumfang](docs/DATEIEN.md) beschreibt Quellcode, Daten und ausgeschlossene lokale Dateien; [Quellen- und Lizenzhinweise](THIRD_PARTY_NOTICES.md) gelten auch für die Übernahme nach iOS. Ein Xcode-Projekt ist noch nicht enthalten.

Die [vollständige iOS-Übergabe](IOS_HANDOVER.md) beschreibt alle Bildschirme, Datenmodelle, Berechnungen, gespeicherten Zustände, Designentscheidungen, bisherigen Fehlerkorrekturen und Abnahmekriterien für Swift und SwiftUI.

## Aktueller Umfang

- 300 einzeln belegte Lebensmitteleinträge in zwölf Kategorien. Rohe, trockene und zubereitete Formen sind getrennte Datensätze.
- Suche in deutschen und englischen Namen, auch mit Teilbegriffen und mehreren Suchwörtern.
- GI und GL jeweils auf- und absteigend sowie alphabetische Sortierung.
- Kombinierbare Kategorie-, Zubereitungs- und GI-Verfügbarkeitsfilter.
- Nährwerte je 100 g und für eine frei wählbare Portion, GL-Berechnung und lokale Merkliste.
- Sprachwahl in der App und über die Android-App-Sprache. Kein Konto, Tracking, Werbung oder Internetzugriff der App.
- Datenfelder für die späteren vier Kurzbeschreibungen sind vorbereitet; leere Texte erscheinen nicht in der Oberfläche.

**Datenabdeckung:** Alle 300 Einträge enthalten Energie, Kohlenhydrate, Ballaststoffe, Eiweiß und Fett. 81 Einträge haben einen GI-Richtwert: 74 bestehende Referenzzuordnungen und sieben Ergänzungen aus wissenschaftlichen Veröffentlichungen. Bei den übrigen 219 sind GI und GL nicht verfügbar. Fehlende Werte werden niemals als null dargestellt. Übertragungen auf ähnliche Produkte sind in der Detailansicht auf Deutsch und Englisch erläutert. Die App ist ein Entwicklungsstand; die Referenzzuordnungen sind vor einer Veröffentlichung fachlich zu prüfen.

## Öffnen und bauen

Den Projektordner in Android Studio öffnen. Installiert sein müssen Android SDK 36 und JDK 17 oder 21. Android 8.0 (API 26) ist die Mindestversion. Die lokalen Pfade stehen in der nicht versionierten `local.properties`.

```powershell
$env:JAVA_HOME = 'C:\Program Files\Android\Android Studio\jbr'
.\gradlew.bat assembleDebug testDebugUnitTest lintDebug
.\gradlew.bat connectedDebugAndroidTest
```

Auf dieser Workstation übernimmt `tools/build.ps1` die vorhandenen Android-Studio-Pfade. Das Skript ist eine lokale Komfortfunktion; auf einem anderen Rechner normale Gradle-Befehle und dessen SDK-Pfad verwenden.

Auf macOS/Linux nach Einrichtung von JDK und lokalem Android SDK: `./gradlew assembleDebug testDebugUnitTest lintDebug`. Der Gradle-Wrapper ist im Repository enthalten. Der gebündelte JSON-Katalog kann ohne Originaldownloads mit `node tools/check_catalog.mjs` geprüft und unabhängig von Android in eine iOS-App übernommen werden.

Die installierbare Test-APK liegt unter `app/build/outputs/apk/debug/app-debug.apk`. `bundleRelease` erstellt ein **unsigniertes** Release-App-Bundle. Signierung und Play-Store-Veröffentlichung werden separat eingerichtet. Die vorläufige Application-ID lautet `de.diabetesapp.android` und muss vor dem ersten Store-Upload endgültig festgelegt werden.

## Berechnung

Die USDA-Spalte „Carbohydrate, by difference“ enthält Ballaststoffe. Die App berechnet deshalb eine Schätzung verfügbarer Kohlenhydrate:

```text
verfügbare KH je 100 g = max(0, USDA-Gesamtkohlenhydrate − Ballaststoffe)
KH pro Portion = verfügbare KH je 100 g × Portionsgewicht / 100
GL = GI × KH pro Portion / 100
```

Verfügbare Kohlenhydrate werden im Katalog mit zwei Nachkommastellen gespeichert; die daraus berechnete GL wird erst bei der Anzeige gerundet. Auch Getränke beziehen sich auf **100 g**; die App setzt Gramm nicht mit Millilitern gleich. Der GI bleibt beim Ändern der Portionsgröße unverändert. GL-Sortierung verwendet die vorgeschlagene Portion jedes Lebensmittels. Die Detailansicht berechnet die gewählte Portion separat. Ein fehlender GI führt zu einer fehlenden GL. Bei beiden Sortierrichtungen stehen fehlende Werte zuletzt.

## Daten und Quellen

Nährwerte: **U.S. Department of Agriculture, Agricultural Research Service. FoodData Central, SR Legacy (April 2018), CC0 1.0**. Die veröffentlichten Datensätze wurden ausgewählt, ihre Namen ins Deutsche übersetzt und verfügbare Kohlenhydrate berechnet. Links zum jeweiligen FDC-Datensatz stehen in der App.

- [USDA-Datensätze](https://fdc.nal.usda.gov/download-datasets/)
- [USDA-Lizenzangaben](https://fdc.nal.usda.gov/api-guide/)

GI-Richtwerte: **Peach PCOS glycemic index table, Stand 7. Oktober 2026, CC BY 4.0**. Ausgewählte Einträge wurden den USDA-Lebensmitteln näherungsweise zugeordnet. Die GL und Portionswerte der Quelle werden nicht übernommen. Originalbezeichnung, Originalnotiz und Link bleiben pro Zuordnung erhalten. Die Anbieter empfehlen diese App damit nicht.

- [GI-Tabelle und Nutzungsbedingungen](https://pcospeach.app/pcos-glycemic-index/)
- [Lizenz CC BY 4.0](https://creativecommons.org/licenses/by/4.0/)

Die Quelle enthält neben Literaturwerten auch zusammengefasste und geschätzte Werte. Die App bezeichnet deshalb **alle** übernommenen GI-Werte als Richtwerte und zeigt sie mit „≈“. Eine Zuordnung ist kein Nachweis einer Messung am konkreten USDA-Lebensmittel. Für rohes Getreide oder trockene Hülsenfrüchte werden keine GI-Werte der gekochten Form eingesetzt. Die geschätzten GI-15-Werte der Quelle für viele kohlenhydratarme Gemüse wurden bewusst nicht übernommen.

Sieben zusätzliche Werte stammen aus **Henry et al. (2021)**, **Camps et al. (2021)**, **Chen et al. (2011)** und **Visuthranukul et al. (2022)**. Diese Veröffentlichungen gestatten Weiterverwendung unter CC BY mit Attribution; bei Chen ist keine Versionsnummer im archivierten Lizenzhinweis angegeben, jedoch ausdrücklich uneingeschränkte Nutzung mit Quellenangabe erlaubt. Eine Versionsnummer wird daher nicht ergänzt. Die App zeigt für jeden Wert die zutreffende Quelle und Lizenz an. [Recherchebericht mit Einzelwerten und Einschränkungen](docs/GI-RECHERCHE.md).

`data/gi-sources.json` enthält das Quellenregister, `data/gi-additions.json` die kuratierten Ergänzungen und `data/gi-evidence.json` die gegen die veröffentlichten Tabellen geprüften Belegzeilen samt Lizenzhinweisen. `data/source-manifest.json` dokumentiert die Download-URLs und Prüfsummen.

Der vom Nutzer bereitgestellte USDA-Gesamtdownload vom 29. Oktober 2026 wurde separat geprüft: **477 Nährstoffdefinitionen, kein GI-/GL-Feld**. Er ersetzt keine GI-Datenquelle. [Prüfprotokoll](data/usda-gi-audit.json). Der Nährwertbestand der 300 bestehenden Lebensmittel wurde bei der GI-Ergänzung nicht ausgetauscht.

`data/catalog-audit.tsv` enthält die vollständige Zuordnung aller 300 Einträge. `data/selection.mjs` enthält Auswahl und Portionsvorschläge; `app/src/main/assets/foods.json` ist der gebündelte Offline-Datenbestand.

```powershell
.\tools\download_sources.ps1
node tools/usda_index.mjs
node tools/build_catalog.mjs
node tools/check_catalog.mjs
node tools/source_manifest.mjs
```

Für die wissenschaftlichen Ergänzungen: `tools/download_gi_research.ps1` und `tools/download_open_papers.ps1` laden offene Publikationen; `python tools/extract_research.py` liest die NCBI-Tabellen aus. Anschließend prüft `node tools/verify_gi_research.mjs` die sieben übernommenen Werte gegen die Tabellenzeilen. `node tools/audit_usda_gi.mjs` prüft das lokal bereitgestellte USDA-Verzeichnis, ohne dessen Dateien zu ändern.

Rohdownloads und Zwischendaten werden nicht versioniert. Die GI-Download-URL kann zukünftig neue Daten liefern; Änderungen an den Ergebnissen und Prüfsummen müssen beim erneuten Import geprüft werden. `data/ui-strings.json` enthält alle UI-Texte in den Sprachobjekten `en` und `de`; `tools/write_strings.mjs` erzeugt daraus beide Android-Sprachressourcen mit derselben Schlüsselmenge. Das JSON dient auch als Textgrundlage für iOS.

## Projektaufbau

- `domain/`: plattformunabhängige Suche, Sortierung, Portionseingabe und GL-Logik.
- `data/`: Room-Datenbank, transaktionaler Datenimport und Merkliste.
- `ui/`: Compose-Oberfläche, Darstellung und ViewModel mit gespeichertem Suchzustand.
- `app/src/test/`: Rechen-, Such-, Sortier- und Eingabeprüfungen.
- `app/src/androidTest/`: Tests auf dem Gerät für Suche, Filter, Portion und Offline-Import.
- `docs/`: Datenbeschreibung, Datenschutzentwurf und Vorbereitung der Veröffentlichung.

Die Dateiquellen enthalten keine Buchinhalte. Der Quellcode des Projekts erhält ohne Entscheidung des Rechteinhabers keine zusätzliche Open-Source-Lizenz; die genannten Daten behalten ihre jeweiligen Lizenzen.

Version 0.2.0 verwendet Room-Schema 2. Die Migration 1 → 2 ergänzt Quellenkennung und zweisprachige Zuordnungshinweise und erhält vorhandene Merkeinträge.
