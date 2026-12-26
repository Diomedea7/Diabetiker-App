# iOS auf dem Mac beginnen

Stand: Android-Version 0.2.0, 300 Lebensmittel, zwölf Kategorien, 81 GI-Richtwerte. Dieses Repository enthält noch kein Xcode-Projekt und keine fertige iOS-App. Daten, Quellen, Texte und fachliche Regeln sind für die Übernahme dokumentiert. Die Android-App bleibt in ihrer bestehenden Verzeichnisstruktur.

Die ausführliche Funktions-, Daten-, Speicher-, Design- und Testreferenz steht in [IOS_HANDOVER.md](../IOS_HANDOVER.md). Diese Seite bleibt die kurze Anleitung für den Einstieg auf dem Mac.

## Repository übernehmen

Im Terminal auf dem Mac:

```sh
git clone https://github.com/Diomedea7/Diabetiker-App.git
cd Diabetiker-App
git switch -c feature/ios
```

Für ein privates Repository ist die eigene GitHub-Anmeldung erforderlich. Für einen iOS-Simulator-Build Xcode mit dem passenden iOS-Simulator verwenden. Apple-Team, Bundle-ID und Signierung werden im künftigen Xcode-Projekt auf dem Mac eingerichtet. Zugangsdaten und private Schlüssel gehören nicht ins Repository.

Für die native iOS-Oberfläche sind Swift und SwiftUI vorgesehen. Das neue Xcode-Projekt sollte unter `ios/` angelegt werden. Kotlin, Jetpack Compose, Room und Android-Ressourcen werden nicht direkt von Xcode kompiliert. Es ist derzeit kein Kotlin-Multiplatform-Modul eingerichtet.

## Direkt wiederverwendbare Daten

Die beiden UTF-8-Dateien als Ressourcen in das künftige iOS-App-Target aufnehmen:

```text
app/src/main/assets/foods.json
app/src/main/assets/gi_sources.json
```

Xcode kann diese Dateien aus dem Repository referenzieren und in das App-Bundle kopieren; eine zweite manuell gepflegte Datenkopie ist nicht nötig. Beide Dateien bilden zusammen den Offline-Katalog. In Swift lassen sie sich mit `JSONDecoder` und `Codable` lesen. Nicht verwendete zusätzliche JSON-Felder müssen toleriert werden.

`foods.json` enthält ein Objekt mit `revision`, `nutrientSource`, `giSource` und dem Array `foods`. Die Revision dient als Importkennung, nicht als Versionsnummer der iOS-Datenbank. `gi_sources.json` enthält ein Array von Quellenobjekten. `giSourceId` verbindet ein Lebensmittel mit einer Quelle; bei fehlendem GI ist die Kennung leer.

| JSON-Felder eines Lebensmittels | Bedeutung und Übernahme |
| --- | --- |
| `id`, `fdcId` | Stabile Lebensmittelkennung `usda-…` und numerische USDA-ID. Merkeinträge anhand von `id` speichern, nicht anhand des übersetzten Namens. |
| `nameDe`, `nameEn` | Deutsche und englische Bezeichnung; beide werden durchsucht. |
| `category` | Eine der unten aufgeführten stabilen Kategorienkennungen. |
| `preparation` | `raw`, `prepared` oder `ready`. `raw` umfasst auch trockene Rohformen. |
| `portionG` | Vorgeschlagene Portionsmasse in Gramm; entspricht im Kotlin-Modell `defaultPortionG`. |
| `kcal` | Energie je 100 g. |
| `carbsTotal`, `carbsAvailable`, `fiber`, `protein`, `fat` | Gramm je 100 g. Die Oberfläche zeigt verfügbare Kohlenhydrate, nicht `carbsTotal`. |
| `gi` | Zahl oder JSON-`null`; in Swift als optionalen Zahlenwert lesen. |
| `giSourceId`, `giSourceFood`, `giSourceNote`, `giSourceUrl` | Quellenkennung, untersuchtes Lebensmittel, englische Quellennotiz und Link. |
| `giMatchNoteDe`, `giMatchNoteEn` | Sichtbare Hinweise zur Übertragbarkeit in der jeweiligen Sprache. |
| `sourceDescription` | Originalbeschreibung des USDA-Datensatzes. |
| `generalInfoDe/En`, `diabetesInfoDe/En`, `preparationInfoDe/En`, `practicalTipsDe/En` | Vorbereitete Kurzbeschreibungen. Leere Texte erzeugen keinen leeren Abschnitt. Die Schreibweise steht für je zwei Felder, beispielsweise `generalInfoDe` und `generalInfoEn`. |

Kategorienkennungen:

```text
fruit, vegetables, salad, meat, fish, eggs,
dairy, grains, nuts, oils, sauces, drinks
```

Die Nutzertexte für diese Kennungen stehen unter `category_…` in `data/ui-strings.json`. Dieses JSON enthält die Sprachobjekte `en` und `de` mit identischen Schlüsseln. Die Android-Dateien in `res/values/` und `res/values-de/` werden daraus durch `node tools/write_strings.mjs` erzeugt. Für iOS die Texte in einen String Catalog übernehmen. Positionsplatzhalter wie `%1$d` oder `%1$s` stammen aus der Android-Formatierung; sie müssen passend zur Swift-Formatierung und zum Argumenttyp umgesetzt werden. Mehrzeilige Texte enthalten echte Zeilenumbrüche.

## Fachliches Verhalten beibehalten

```text
verfügbare KH je 100 g = max(0, USDA-Gesamtkohlenhydrate − Ballaststoffe)
KH der Portion = carbsAvailable × portionG / 100
GL der Portion = GI × carbsAvailable × portionG / 10000
```

`carbsAvailable` ist bereits mit zwei Nachkommastellen im Katalog gespeichert. Den Ballaststoffgehalt nicht nochmals abziehen. GL ohne Zwischenrundung berechnen und erst für die Darstellung runden. Beispiel: Apfel `usda-171688`, GI 36, verfügbare KH 11,41 g/100 g: GL bei 100 g = 4,1076; bei 200 g = 8,2152.

- Fehlender GI bleibt fehlend, auch bei null Kohlenhydraten. Daraus entstehen weder GI 0 noch GL 0. GI und GL erhalten bei vorhandenen Werten die Kennzeichnung „≈“.
- Portionsangaben akzeptieren Punkt oder Komma als Dezimaltrennzeichen. Nur endliche Zahlen größer null bis einschließlich 10.000 g sind gültige Eingaben. Auch Getränke bleiben auf 100 g bezogen; keine stillschweigende Gleichsetzung mit Millilitern.
- Eine andere Portionsgröße ändert die berechneten Portionsnährwerte und GL, nicht den GI.
- GI und GL jeweils auf- und absteigend sortieren. Fehlende Werte stehen in beiden Richtungen zuletzt. Die GL-Sortierung verwendet die vorgeschlagene Portion jedes Lebensmittels; die frei gewählte Portion gilt in der Detailansicht.
- Bei gleichen Zahlenwerten nach dem Namen in der Anzeigesprache sortieren, bei gleichem Namen nach `id`. Die alphabetische Sortierung berücksichtigt die Sprache; JVM- und Apple-Sortierregeln können bei Sonderzeichen leicht abweichen und sind auf iOS zu prüfen.
- Die Suche ignoriert Groß-/Kleinschreibung und durchsucht beide Namen gemeinsam. Leerzeichen trennen Suchwörter; alle Wörter müssen als Teilbegriffe vorkommen. Vor der Suche `ä → ae`, `ö → oe`, `ü → ue`, `ß → ss` ersetzen und sonstige kombinierende Akzentzeichen entfernen. Beispiele: `MOEHRE`, `raw carr`, `APP` und `Straße` sind in den Kotlin-Tests enthalten.
- Kategorien, Zubereitung, „nur mit GI“, Merkliste und Suche wirken gemeinsam. Der Android-Filter `PREPARED` wählt ausdrücklich `preparation == "prepared"`, nicht zusätzlich `ready`.
- Beim Import einer neuen Katalogrevision die lokal gespeicherten Merkeinträge getrennt erhalten. Es ist kein Konto oder Synchronisationsdienst vorhanden.

Die ausführbare Verhaltensreferenz ist `app/src/main/java/de/diabetesapp/android/domain/Food.kt`. Die acht Logiktests in `app/src/test/java/de/diabetesapp/android/domain/FoodLogicTest.kt` bilden die ersten Akzeptanzfälle für eine Umsetzung mit XCTest oder Swift Testing. Der Room-Migrationstest ist eine Android-Referenz und ersetzt keinen Test der künftigen iOS-Speicherung.

## Oberfläche und Quellen

Startseite mit Suche, Kategorien-/Zubereitungsfilter und Sortierung; Detailansicht mit Portion, GI/GL, Nährwerten und Quellen; lokale Merkliste; Informationen mit Quellen, Sprache und Darstellung. Deutsch und Englisch sowie helle und dunkle Darstellung vorsehen. Die Referenzfarben sind Navy `#102C4E` und Mint `#8CDBCA`; die vollständigen Farbwerte stehen in `ui/Theme.kt`. Systemschrift und Dynamic Type auf iOS berücksichtigen.

Für jeden vorhandenen GI die tatsächlich zugeordnete Quelle aus `gi_sources.json` anzeigen: `name`, `citation`, `url`, `license`, `licenseUrl`. Übertragbarkeitshinweise dürfen nicht entfallen. Hirse und Orangensaft sind insbesondere Näherungszuordnungen. Die Daten sind keine Messungen an den konkreten USDA-Proben. Quellenbedingungen gelten auch für die iOS-Veröffentlichung; siehe `THIRD_PARTY_NOTICES.md` und `GI-RECHERCHE.md`.

## Prüfungen auf dem Mac

Mit Node.js kann der gebündelte Katalog ohne weitere Downloads geprüft werden:

```sh
node tools/check_catalog.mjs
```

Für einen zusätzlichen Android-Build auf dem Mac sind JDK 17 oder 21 und Android SDK 36 erforderlich. Den lokalen SDK-Pfad über Android Studio oder eine eigene, ignorierte `local.properties` einrichten. Danach:

```sh
./gradlew assembleDebug testDebugUnitTest lintDebug
```

Die Windows-Helfer `tools/build.ps1` und `tools/capture.mjs` enthalten lokale Java-/SDK-Pfade; für den Mac die normalen Gradle- beziehungsweise `adb`-Befehle verwenden. Der Gradle-Wrapper ist im Repository enthalten und benötigt keine globale Gradle-Installation. Katalogneubildung und Belegprüfung mit Rohdaten sind getrennt von diesen Prüfungen; siehe `DATEIEN.md`.
