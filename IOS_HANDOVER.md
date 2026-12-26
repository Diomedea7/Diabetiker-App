# Übergabe: Diabetes-App für iOS mit Swift und SwiftUI

## Inhalt

- [1. Zweck, Referenzstand und Verbindlichkeit](#1-zweck-referenzstand-und-verbindlichkeit)
- [2. Einstieg und wichtigste Dateien](#2-einstieg-und-wichtigste-dateien)
- [3. Funktionsumfang und Grenzen](#3-funktionsumfang-und-grenzen)
- [4. Navigation und gemeinsame Zustände](#4-navigation-und-gemeinsame-zustände)
- [5. Bildschirme und Bedienung im Detail](#5-bildschirme-und-bedienung-im-detail)
- [6. Suche, Filter und Sortieralgorithmus](#6-suche-filter-und-sortieralgorithmus)
- [7. Berechnungen, Validierung und Formatierung](#7-berechnungen-validierung-und-formatierung)
- [8. Datenmodelle und JSON-Vertrag](#8-datenmodelle-und-json-vertrag)
- [9. Gespeicherte Daten und Lebensdauer](#9-gespeicherte-daten-und-lebensdauer)
- [10. Initialisierung, Updates und Migration](#10-initialisierung-updates-und-migration)
- [11. Datenherkunft, Nachweise und Lizenzübernahme](#11-datenherkunft-nachweise-und-lizenzübernahme)
- [12. Designentscheidungen](#12-designentscheidungen)
- [13. Empfohlene iOS-Struktur und noch offene Entscheidungen](#13-empfohlene-ios-struktur-und-noch-offene-entscheidungen)
- [14. Bisherige Fehlerkorrekturen und abgesicherte Regeln](#14-bisherige-fehlerkorrekturen-und-abgesicherte-regeln)
- [15. Tests, Nachweise und Abnahmekriterien für iOS](#15-tests-nachweise-und-abnahmekriterien-für-ios)
- [16. Bekannte Grenzen und offene Entscheidungen](#16-bekannte-grenzen-und-offene-entscheidungen)
- [17. Konkreter Start auf dem Mac](#17-konkreter-start-auf-dem-mac)

## 1. Zweck, Referenzstand und Verbindlichkeit

Dieses Dokument übergibt den vorhandenen Android-Stand zur Entwicklung einer fachlich entsprechenden nativen iOS-App. Es beschreibt tatsächliches Verhalten, Datenverträge, Speicherung, Gestaltung, Tests und bekannte Grenzen. Angaben mit **Ist** beschreiben die Android-Implementierung. Angaben mit **iOS-Vorschlag** oder **offen** sind noch keine implementierten Funktionen.

| Merkmal | Referenz |
| --- | --- |
| Arbeitstitel | Diabetes-App; endgültiger Name noch offen |
| Repository | [Diomedea7/Diabetiker-App](https://github.com/Diomedea7/Diabetiker-App) |
| Android-Referenz | Version `0.2.0`, `versionCode = 2`, Git-Tag `v0.2.0` |
| Quellcodebasis dieser Beschreibung | Commit `f90e2247eb3fc21a758841af409ae950aa0b666f` |
| Datenrevision | `2026-12-26-2308e784094b` |
| Datenumfang | 300 Lebensmittel, zwölf Kategorien, fünf GI-Quellen |
| GI-Abdeckung | 81 mit GI-Richtwert, 219 ohne GI und ohne berechenbare GL |
| Sprachen | Deutsch und Englisch; 112 UI-Schlüssel je Sprache |
| Android-Technik | Kotlin, Jetpack Compose, Room; keine gemeinsame Kotlin-Multiplatform-Bibliothek |
| iOS-Stand | Noch kein Xcode-Projekt, kein Swift-App-Code und kein iOS-Build vorhanden |
| Veröffentlichung | Entwicklungsversion; weder Play-Store- noch App-Store-Veröffentlichung erfolgt |

Ziel ist ein lokal nutzbares Lebensmittel-Nachschlagewerk mit Suche, Nährwerten, GI-Richtwerten, portionsabhängiger GL und Merkliste. Die App erfasst keine Blutzuckermessungen und berechnet weder Insulinmengen noch individuelle Therapieempfehlungen. Die Buchidee war der Ausgangspunkt; die ausgelieferten Daten stammen aus den dokumentierten öffentlichen Quellen, nicht aus übernommenen Buchseiten.

Der vorhandene Katalog ist für beide Plattformen zu verwenden. Eine technisch korrekte Portierung belegt noch nicht die fachliche Übertragbarkeit jedes GI-Werts auf jedes Produkt. Die bestehenden Hinweise und Quellen müssen erhalten bleiben.

## 2. Einstieg und wichtigste Dateien

Alle folgenden Projektpfade sind relativ zum Repository-Stamm. Die verlinkten Dateien gehören zur Übergabe und bilden die überprüfbare Referenz.

| Datei/Bereich | Inhalt |
| --- | --- |
| [foods.json](app/src/main/assets/foods.json) | Fertiger, ohne Originaldownloads nutzbarer Offline-Katalog |
| [gi_sources.json](app/src/main/assets/gi_sources.json) | Auszuliefernde GI-Quellen einschließlich Attribution und Lizenzlinks |
| [ui-strings.json](data/ui-strings.json) | Plattformunabhängige UI-Texte in `en` und `de` |
| [Food.kt](app/src/main/java/de/diabetesapp/android/domain/Food.kt) | Fachmodell, Kategorien, Suche, Sortierung, GL und Portionseingabe |
| [GiSource.kt](app/src/main/java/de/diabetesapp/android/domain/GiSource.kt) | Zur Laufzeit benötigtes Quellenmodell |
| [FoodDatabase.kt](app/src/main/java/de/diabetesapp/android/data/FoodDatabase.kt) | Room-Tabellen, DAO und Schema-Version |
| [FoodRepository.kt](app/src/main/java/de/diabetesapp/android/data/FoodRepository.kt) | Offline-Import, Revisionserkennung und Merkliste |
| [DatabaseMigrations.kt](app/src/main/java/de/diabetesapp/android/data/DatabaseMigrations.kt) | Migration von Schema 1 auf 2 |
| [FoodViewModel.kt](app/src/main/java/de/diabetesapp/android/ui/FoodViewModel.kt) | Gemeinsamer Katalog-, Such- und Filterzustand |
| [DiabetesApp.kt](app/src/main/java/de/diabetesapp/android/ui/DiabetesApp.kt) | Navigation, Sprache, Darstellung und globale Ladezustände |
| [CatalogScreen.kt](app/src/main/java/de/diabetesapp/android/ui/CatalogScreen.kt) | Katalog, Merkliste, Karten, Filter und Sortierung |
| [FoodDetailScreen.kt](app/src/main/java/de/diabetesapp/android/ui/FoodDetailScreen.kt) | Portion, Kennzahlen, Nährwerte, Beschreibungen und Quellen |
| [AboutScreen.kt](app/src/main/java/de/diabetesapp/android/ui/AboutScreen.kt) | Wissen, Einstellungen, Datenschutz und Quellenübersicht |
| [Common.kt](app/src/main/java/de/diabetesapp/android/ui/Common.kt), [Theme.kt](app/src/main/java/de/diabetesapp/android/ui/Theme.kt) | Zahlenformatierung, Beschriftungen, Symbole, Farben und Typografie |
| [Logiktests](app/src/test/java/de/diabetesapp/android/domain/FoodLogicTest.kt), [Gerätetests](app/src/androidTest/java/de/diabetesapp/android) | Ausführbare Verhaltens- und Migrationsreferenz |
| [THIRD_PARTY_NOTICES.md](THIRD_PARTY_NOTICES.md), [GI-Recherche](docs/GI-RECHERCHE.md) | Datenrechte, Fundstellen und Grenzen der Zuordnung |
| [DATEIEN.md](docs/DATEIEN.md), [IOS-START.md](docs/IOS-START.md), [TESTS.md](docs/TESTS.md) | Git-Dateiumfang, kurze Mac-Anleitung und bisherige Verifikation |

Die langen Quellennotizen und wissenschaftlichen Zitate sind absichtlich nicht vollständig übersetzt. Die eigentlichen UI-Texte und die sieben zusätzlichen Übertragbarkeitshinweise sind zweisprachig.

## 3. Funktionsumfang und Grenzen

| Bereich | Vorhandenes Verhalten |
| --- | --- |
| Lebensmittel | Rohe, trockene, zubereitete und verzehrfertige Formen als getrennte Datensätze |
| Suche | Deutsche und englische Namen gleichzeitig, Teilbegriffe, mehrere Wörter, alternative Umlautschreibung |
| Sortierung | Name A–Z, GI auf-/absteigend, GL auf-/absteigend |
| Filter | Genau eine Kategorie oder alle; Zubereitung; nur Einträge mit GI; zusätzlich Merkliste |
| Nährwerte | Energie, verfügbare Kohlenhydrate, Ballaststoffe, Eiweiß und Fett je 100 g und je gewählter Portion |
| Portion | Frei eingebbares essbares Gewicht in Gramm sowie Schnellwahl |
| GI/GL | GI als Richtwert; GL lokal aus GI, verfügbaren Kohlenhydraten und Portionsmasse berechnet |
| Merkliste | Lokal gespeicherte Lebensmittel-IDs; Umschalten auf Karte und Detailseite |
| Sprache | Systemsprache, Deutsch oder Englisch; Auswahl über Kopfzeile und Wissen-Seite |
| Darstellung | System, hell oder dunkel; dunkelblaue Gestaltung mit Mint-Akzenten |
| Quellen | Pro Lebensmittel zutreffende Quelle, Lizenz, Originalbezeichnung, Notiz und Links |
| Fehlerzustände | Globaler Ladefehler mit Wiederholen; leere Suche; leere Merkliste; ungültige Portion; fehlender GI |
| Spätere Texte | Allgemeines, Informationen für Diabetiker, Zubereitung und Praxistipps sind als Felder vorbereitet |

Nicht vorhanden sind Benutzerkonten, Backend, Cloud-Synchronisierung, HealthKit-Anbindung, Messwerttagebuch, Mahlzeitenplaner, Rezepteditor, Barcode-Scan, Lebensmitteleingabe durch Nutzer, Werbung, Tracking, Push-Mitteilungen, Abonnements und ein automatischer Online-Katalogabgleich. Für diese Bereiche besteht durch diese Übergabe kein Implementierungsauftrag.

## 4. Navigation und gemeinsame Zustände

### 4.1 Aufbau

Die Android-App hat drei Hauptbereiche:

1. **Lebensmittel / Foods**: vollständiger Katalog mit Suche und Filtern.
2. **Merkliste / Saved**: dieselbe Listenoberfläche, eingeschränkt auf gemerkte IDs.
3. **Wissen / Guide**: Einstellungen, Erklärung, Quellen und Datenschutzhinweise.

Ein Lebensmittel öffnet aus Katalog oder Merkliste die Detailansicht. Dort ist die untere Hauptnavigation ausgeblendet. Die obere Zurück-Schaltfläche und Android-Zurück schließen die Detailansicht und lassen den bisherigen Hauptbereich ausgewählt. Android-Zurück auf einem anderen Hauptbereich wechselt zunächst zum Katalog. Es bestehen keine Lebensmittel-Deep-Links oder externen Navigationsparameter.

Die Kopfzeile zeigt Arbeitstitel, Blatt-Symbol und Sprachmenü. Die Sprache ist damit auch in der Detailansicht erreichbar. Die Sichtbarkeit der Detailansicht wird über eine Lebensmittel-ID bestimmt, nicht über eine kopierte Lebensmittelinstanz.

**iOS-Vorschlag:** `TabView` für die drei Bereiche, Navigation über stabile IDs und eine `NavigationStack`-basierte Detailansicht. Zurück-Geste und Zurück-Schaltfläche sollen fachlich dieselbe Rückkehr bewirken. Die Android-Regel zur ausgeblendeten Tab-Leiste kann durch eine passende SwiftUI-Navigationsgestaltung umgesetzt werden. Ein Wechsel zu einer dauerhaft sichtbaren Tab-Leiste wäre eine bewusste UX-Abweichung.

### 4.2 Gemeinsamer Suchzustand

Katalog und Merkliste benutzen dieselben Werte für Suchtext, Kategorie, Sortierung, Zubereitung und GI-Filter. Beim Wechsel der Tabs werden diese Werte nicht zurückgesetzt. Eine Merkliste kann deshalb leer erscheinen, obwohl Favoriten vorhanden sind, wenn die gemeinsamen Filter keinen davon zulassen.

Der Nenner der Trefferanzeige ist immer die Größe des gesamten Katalogs, aktuell 300. Auch in der Merkliste steht beispielsweise „2 von 300 Lebensmitteln“, nicht „2 von 5 Favoriten“.

Die Listenposition ist UI-Zustand. Bei Änderungen an Suche, Kategorie, Sortierung, Zubereitung, GI-Filter oder Merkliste-Modus springt die Android-Liste bei Bedarf zurück zum Suchbereich. Der Suchbereich bleibt beim weiteren Scrollen als angehefteter Kopf erreichbar. Es gibt keine zugesicherte dauerhafte Wiederherstellung jeder Scrollposition nach einem vollständigen App-Neustart.

### 4.3 Globale Zustandspriorität

Im Inhaltsbereich gilt: Laden → Ladefehler → gewähltes Lebensmittel → Wissen → Katalog/Merkliste. Ein noch nicht geladener Katalog darf nicht als erfolgreiche Suche mit null Treffern ausgegeben werden.

Beim Laden erscheinen Fortschrittsanzeige und lokalisierter Hinweis. Beim Fehler erscheint eine allgemeine Fehlermeldung mit „Erneut versuchen / Try again“. Die Initialisierung wird erneut aufgerufen; technische Fehler werden auf Android protokolliert, aber nicht mit Stacktrace im Produkt angezeigt. Es gibt keinen Netzwerk-Login oder Download-Dialog.

## 5. Bildschirme und Bedienung im Detail

### 5.1 Katalog

Reihenfolge der Inhalte:

1. Dunkelblauer Einstiegsbereich mit Mint-Überzeile, großem zweizeiligem Titel, Untertitel, Gesamtzahl und Offline-Hinweis.
2. Einzeiliges Suchfeld mit Lupe, Platzhalter und Löschsymbol bei nicht leerem Text.
3. Nebeneinander angeordnete Schaltflächen für Filter und aktuelle Sortierung.
4. Trefferanzahl und Hinweis, dass die GL der Liste die vorgeschlagene Portion verwendet.
5. Lebensmittelkarten oder ein leerer Ergebniszustand.

Die Suche reagiert bei jeder Textänderung lokal, ohne Absenden und ohne Serveranfrage. Die Suchaktion der Tastatur entfernt den Fokus und schließt die Tastatur. Das Löschsymbol leert nur den Suchtext. Beim Öffnen von Filter oder Sortierung wird ebenfalls der Fokus entfernt.

Eine Lebensmittelkarte zeigt Kategorie-Symbol, lokalisierten Namen mit maximal drei Zeilen, Zubereitung, vorgeschlagene Portion sowie zwei Kennzahlflächen. GI verwendet eine blaue, GL eine mintfarbene Fläche. Die Farbe ist keine Einstufung in gesund/ungesund und keine GI-Ampel. Karten ohne Wert zeigen einen Gedankenstrich; die aktuelle Listenbeschriftung lautet auch dann `GI ≈ —` beziehungsweise `GL ≈ —`.

Das Lesezeichen ist eine eigene Schaltfläche. Es ändert die Merkliste und soll nicht zusätzlich die Detailansicht öffnen. Das Tippen auf die übrige Karte öffnet das Lebensmittel. Änderungen der Liste werden dezent animiert.

Bei null Suchtreffern erscheinen ein Suchsymbol, „Keine Lebensmittel gefunden“, ein Änderungshinweis und „Filter zurücksetzen“. Zurücksetzen leert Suche und Filter und setzt die Sortierung auf Name A–Z. Es löscht keine Favoriten, Sprache oder Darstellungseinstellung.

### 5.2 Filterblatt

Das scrollbare modale Blatt enthält:

- Überschrift „Filter“ und „Filter zurücksetzen“.
- „Alle Kategorien“ sowie zwölf Kategorien, auf Android in zwei Spalten.
- Zubereitungswahl: alle, roh/trocken oder zubereitet.
- Checkbox „Nur mit GI-Richtwert“.
- Abschlussknopf „Ergebnisse anzeigen“.

**Wichtige Ist-Eigenschaft:** Änderungen werden sofort im gemeinsamen Modell wirksam. Der Abschlussknopf schließt nur das Blatt. Auch das Schließen durch Wischgeste oder außerhalb des Blatts verwirft Änderungen nicht. Es gibt keinen separaten Entwurf und keine Abbrechen-/Übernehmen-Transaktion.

Es kann nur eine Kategorie aktiv sein. Die Filter-Schaltfläche zeigt die ausgewählte Kategorie oder „Filter“ an. Ein Punkt beziehungsweise eine farbige Umrandung kennzeichnet aktive Kategorie-, Zubereitungs- oder GI-Filter. Suchtext, Sortierung und Merkliste-Modus zählen nicht zu dieser Aktiv-Markierung.

### 5.3 Sortierblatt

Die fünf Optionen stehen in dieser Reihenfolge:

| Interne Kennung | Deutsche Beschriftung | Bedeutung |
| --- | --- | --- |
| `NAME` | Name A–Z | Name in der Anzeigesprache |
| `GI_ASC` | GI aufsteigend | Kleiner numerischer GI zuerst |
| `GI_DESC` | GI absteigend | Größerer numerischer GI zuerst |
| `GL_ASC` | GL aufsteigend | Kleinere GL der jeweiligen vorgeschlagenen Portion zuerst |
| `GL_DESC` | GL absteigend | Größere GL der jeweiligen vorgeschlagenen Portion zuerst |

Die aktuelle Option ist markiert. Auswahl ändert sofort die Sortierung und schließt das Blatt. Es gibt keine alphabetische Z–A-Option.

### 5.4 Merkliste

Suche, Filter, Sortierung und Lebensmittelkarten entsprechen dem Katalog. Der große Einstiegsbereich wird durch einen Favoritentitel und den Hinweis „Auf diesem Gerät gespeichert“ ersetzt.

Sind tatsächlich keine IDs gemerkt, erscheint ein Lesezeichen-Leerzustand mit Erklärung. Hier ist kein Filter-Reset erforderlich und deshalb kein entsprechender Knopf vorhanden. Sind Favoriten gespeichert, aber herausgefiltert, erscheint stattdessen der normale Such-Leerzustand mit Reset.

Das Entfernen eines sichtbaren Favoriten in der Merkliste entfernt die Karte nach der lokalen Speicheraktualisierung. Es existiert keine zusätzliche Bestätigung, Undo-Funktion oder „alle Favoriten löschen“-Schaltfläche. Ein aus der Merkliste geöffnetes Detail bleibt nach Entfernen seines Lesezeichens offen, bis der Nutzer zurückgeht.

### 5.5 Lebensmittel-Detailansicht

Die Seite ist vertikal scrollbar und enthält in dieser Reihenfolge:

1. Dunkelblaue Lebensmittel-Kopfkarte mit Kategorie-Symbol, Lesezeichen, Kategorie, Name und Zubereitung.
2. Portionskarte mit Erklärung, Eingabefeld in Gramm, Validierung und Schnellwahl.
3. GI- und GL-Kennzahlen nebeneinander.
4. Allgemeiner GI-Vorbehalt oder Hinweis auf fehlenden GI.
5. Falls vorhanden: eigener Abschnitt „Übertragbarkeit dieses Richtwerts“ in der aktiven Sprache.
6. Nährwerttabelle mit Bezeichnung, „Je 100 g“ und „Deine Portion“.
7. Erläuterung der GL-Formel und der verfügbaren Kohlenhydrate.
8. Nur bei nicht leerem Text: die vier späteren Informationsabschnitte.
9. Quellen- und Lizenzkarte.

#### Portion

Beim normalen Öffnen beginnt die Eingabe mit der vorgeschlagenen Portion. Die Schnellwahl enthält `100 g`, die Lebensmittelportion und `200 g`, nach Zahl sortiert und ohne Duplikate. Bei einer Standardportion von 100 g gibt es folglich nur zwei Chips. Alle derzeitigen Vorschläge sind ganzzahlig; sie liegen zwischen 5 und 250 g.

Jede gültige Eingabe aktualisiert sofort die Portionsnährwerte und GL. Der GI bleibt unverändert. „Fertig“ auf der Tastatur entfernt den Fokus; ein Chip setzt die Eingabe und schließt die Tastatur. Die vorgeschlagene Portion bleibt als Hilfstext sichtbar, wenn kein Eingabefehler besteht.

Bei ungültiger Eingabe wird das Feld als fehlerhaft markiert. GL und sämtliche Portionsnährwerte zeigen `—`. GI und Werte je 100 g bleiben sichtbar. Es wird nicht mit einem früheren gültigen Gewicht weitergerechnet. Ein gültiger Chip stellt die Berechnung wieder her.

Eine eigene Portion ist kein dauerhaft gespeicherter Lebensmittelwert. Sie verändert weder den Katalog noch die GL-Sortierung der Liste. Android hält sie im aktuellen Detail mit `rememberSaveable(food.id)` für UI-Wiederherstellung bereit; es gibt keine persistente Tabelle persönlicher Portionsgrößen.

#### Nährwerttabelle

Zeilen: Energie in kcal, **verfügbare Kohlenhydrate**, Ballaststoffe, Eiweiß und Fett in g. Die Gesamtkohlenhydrate `carbsTotal` werden im Modell aufbewahrt, aber hier nicht als zusätzliche Zeile dargestellt. Zahlen sind rechtsbündig und haben einen Abstand zwischen den beiden Zahlenspalten. Lange Bezeichnungen dürfen umbrechen.

#### Spätere Beschreibungen

Abschnittsreihenfolge: Allgemeine Informationen → Informationen für Diabetiker → empfohlene Zubereitung → Tipps für die Praxis. Die Auswahl erfolgt anhand der Sprache. Leerzeichen beziehungsweise leere Texte erzeugen keinen Abschnitt. Im jetzigen Datensatz sind alle acht Sprachfelder bei allen 300 Einträgen leer; es gibt noch keine fertigen Lebensmittel-Kurzbeschreibungen.

#### Quellenkarte

Der USDA-Teil ist immer sichtbar: Quellenüberschrift, englische Originalbeschreibung, `FDC ID`, `CC0 1.0` und Link `https://fdc.nal.usda.gov/food-details/{fdcId}/nutrients`.

Der GI-Teil erscheint nur bei vorhandenem GI. Er zeigt die über `giSourceId` gefundene Quelle mit Namen, vollständigem Zitat und Lizenz, außerdem `giSourceFood`. Die englische Quellennotiz lässt sich über einen beschrifteten Knopf mit Pfeilsymbol ein- und ausklappen. Dazu kommen der lebensmittelspezifische Link `giSourceUrl` und der Lizenzlink aus dem Quellenregister. Quellenangaben dürfen nicht pauschal auf Peach festgelegt werden.

Die Übertragbarkeitshinweise stehen weiter oben sichtbar und nicht ausschließlich in der eingeklappten englischen Notiz. Studienherkunft, abweichende Sorte/Rezeptur und Zubereitung sind relevante Einschränkungen.

Links öffnen den externen Browser. Android fängt einen Fehler beim Öffnen ab, zeigt dafür aber derzeit keine eigene Fehlermeldung. **iOS-Vorschlag:** bei fehlgeschlagenem Öffnen eine knappe Rückmeldung geben; dies wäre eine Verbesserung gegenüber dem Ist.

### 5.6 Wissen und Einstellungen

Die scrollbare Wissen-Seite enthält:

1. Titel und Einführung zum Lebensmittel-Nachschlagewerk.
2. Sprachwahl Systemsprache / Deutsch / English und Darstellung System / Hell / Dunkel.
3. Erklärung von GI und GL, Formel und allgemeiner Vorbehalt.
4. Datenabdeckung, USDA-Attribution, alle fünf GI-Quellen mit vollständiger Attribution, Publikations- und Lizenzlinks sowie Datenstand.
5. Datenschutzkarte.
6. Medizinischer Hinweis und App-Version.

Die Sprachwahl gibt es zusätzlich im Menü der Kopfzeile. Beide Wege verändern dieselbe appweite Spracheinstellung. Ein Sprachwechsel kann unter Android die Activity neu erstellen; Such- und Navigationszustand sind deshalb wiederherstellbar angelegt.

Die Darstellungswahl speichert `system`, `light` oder `dark`. System richtet sich nach der Betriebssystemdarstellung. Die aktuellen Quellenzitate bleiben in ihrer Originalsprache, auch wenn die Oberfläche Deutsch ist.

### 5.7 Keine zusätzlichen versteckten Bildschirme

Es gibt keinen Start-Login, kein Onboarding, keine Konto-, Zahlungs- oder Messwerterfassungsseite. Lade-, Fehler- und Leerzustände gehören zu den genannten Ansichten. Auch das Öffnen eines Quellenlinks ist kein eingebauter Webbrowser-Bildschirm der App.

## 6. Suche, Filter und Sortieralgorithmus

### 6.1 Normalisierung und Trefferdefinition

Für Suchtext und die zusammengesetzten deutschen/englischen Namen wird derselbe Ablauf verwendet:

1. Sprachunabhängig in Kleinbuchstaben umwandeln.
2. `ä → ae`, `ö → oe`, `ü → ue`, `ß → ss` ersetzen.
3. Unicode-Normalisierung NFD und Entfernen kombinierender Markierungen.
4. Suchtext am Rand trimmen und an einem oder mehreren Leerraumzeichen in Wörter zerlegen; leere Wörter ignorieren.
5. Alle Suchwörter müssen als Teilzeichenfolgen im normalisierten Text `nameDe + " " + nameEn` vorkommen. Wortreihenfolge ist unerheblich.

Es wird nicht automatisch in Quellen, Beschreibungen, Kategorienamen oder FDC-IDs gesucht. Es gibt keine Tippfehlertoleranz, Relevanzwertung, Synonymliste oder Wortstammsuche. Akzente werden entfernt, aber dies ist keine allgemeine Transliteration beliebiger Schriftsysteme.

Beispiele: `MOEHRE` findet „Möhre“, `raw carr` findet „Carrot, raw“, `APP` findet „Apple“, `Straße` normalisiert zu `strasse`. Im aktuellen Gesamtkatalog liefert `APFEL` sechs Treffer, einschließlich Granatapfel, Apfelsaft und Apfelessig. Der Lebensmittelname „Karotte“ ist nicht automatisch ein Synonym für „Möhre“; der Möhre-Test verwendet ein eigenes Testobjekt.

### 6.2 Filterverknüpfung

Ein Lebensmittel bleibt nur erhalten, wenn alle aktiven Bedingungen erfüllt sind:

```text
Kategorie passt oder keine Kategorie gesetzt
UND ID ist gemerkt, falls Merkliste-Modus aktiv
UND GI ist nicht null, falls GI-Filter aktiv
UND Zubereitung passt
UND alle Suchwörter passen
```

Die drei Zubereitungswerte im Katalog sind `raw` (116), `prepared` (68) und `ready` (116). Die UI bietet dagegen die Filter `ALL`, `RAW` und `PREPARED`. `RAW` akzeptiert ausschließlich `raw`; `PREPARED` ausschließlich `prepared`. `ready` ist nur bei `ALL` enthalten. „Zubereitet“ stillschweigend mit „alles außer roh“ gleichzusetzen wäre eine Verhaltensänderung.

### 6.3 Sortierregeln

Zuerst wird gefiltert, danach sortiert. Bei numerischer Sortierung steht ein vorhandener Wert immer vor einem fehlenden Wert, auch bei absteigender Reihenfolge. Eine komplette Liste nachträglich umzudrehen ist deshalb falsch.

Bei gleichen GI-/GL-Zahlen und bei zwei fehlenden Werten erfolgt die zweite Sortierung nach lokalisiertem Namen aufsteigend. Bei gleichen Namen entscheidet die stabile `id` aufsteigend. Die Namenssortierung verwendet auf Android `Collator` für die Anzeigelocale mit Stärke `PRIMARY`. Apple- und JVM-Kollation können sich in Randfällen unterscheiden; Sonderzeichen und Gleichstände sind auf iOS ausdrücklich zu prüfen.

Sortiert wird nach ungerundeten Zahlen, nicht nach den formatierten Texten. Der individuelle Portionswert eines geöffneten Details geht nicht in die Listensortierung ein.

### 6.4 Standardwerte und Zurücksetzen

| Zustand | Standard |
| --- | --- |
| Suche | Leere Zeichenfolge |
| Kategorie | Keine / alle |
| Sortierung | `NAME` |
| Zubereitung | `ALL` |
| Nur mit GI | `false` |
| Hauptbereich | Katalog, Index 0 |
| Gewähltes Lebensmittel | Keine ID |
| Darstellung | `system` |
| Sprache | Systemsteuerung, sofern keine App-Sprachwahl gespeichert ist |

Reset setzt nur die ersten fünf Werte zurück. Hauptbereich, Favoriten, Sprache und Darstellung bleiben unverändert.

## 7. Berechnungen, Validierung und Formatierung

### 7.1 Einheiten und verfügbare Kohlenhydrate

Alle Nährwerte beziehen sich auf **100 g essbaren Anteil**. Auch Getränke werden gewogen; 100 g werden nicht mit 100 ml gleichgesetzt. Eine Dichte- oder Volumenrechnung ist nicht implementiert.

USDA „Carbohydrate, by difference“ enthält Ballaststoffe. Der Kataloggenerator berechnet deshalb eine Schätzung verfügbarer Kohlenhydrate:

```text
carbsAvailable = roundTo2Decimals(max(0, carbsTotal − fiber))
```

Der JSON-Wert ist bereits berechnet. Beim iOS-Import nicht nochmals Ballaststoffe abziehen. Es handelt sich nicht um ein allgemeines Schema für alle denkbaren künftigen Nährwertquellen; bei einer anderen Datenquelle muss deren Definition zuerst geprüft werden.

### 7.2 Portion und GL

Für eine gültige Portionsmasse `p` in Gramm gilt:

```text
Energie der Portion = kcal × p / 100
Nährstoff der Portion in g = Nährstoff je 100 g × p / 100
Verfügbare KH der Portion = carbsAvailable × p / 100
GL der Portion = GI × verfügbare KH der Portion / 100
              = GI × carbsAvailable × p / 10000
```

Der GI ist dimensionslos und wird nicht auf das Portionsgewicht skaliert. Für diese Berechnungen wird `Double` verwendet. Nach der im Katalog bereits erfolgten Kohlenhydrat-Rundung wird in der GL-Rechnung nicht nochmals zwischengerundet.

Fehlt der GI, ist die GL ebenfalls optional beziehungsweise `nil`. Das gilt auch bei null Kohlenhydraten. Ein theoretisch explizit gespeicherter GI 0 wäre hingegen ein vorhandener Zahlenwert und ergäbe GL 0. Die aktuelle Datenbasis füllt unbekannte GI-Werte nicht mit 0 auf.

### 7.3 Prüfrechnung mit einem realen Datensatz

Apfel `usda-171688`: GI 36, 52 kcal, `carbsTotal = 13.81`, `fiber = 2.4`, `carbsAvailable = 11.41`, Protein 0,26 g, Fett 0,17 g, vorgeschlagene Portion 150 g.

| Portionsgewicht | Verfügbare KH | Energie | GL ungerundet | Übliche deutsche GL-Anzeige |
| --- | ---: | ---: | ---: | --- |
| 100 g | 11,41 g | 52 kcal | 4,1076 | ≈ 4,1 |
| 150 g | 17,115 g | 78 kcal | 6,1614 | ≈ 6,2 |
| 200 g | 22,82 g | 104 kcal | 8,2152 | ≈ 8,2 |

Weiteres Beispiel: Litschi `usda-169086`, GI 47,9, `carbsAvailable = 15.23`, Portion 100 g → GL 7,29517 → Anzeige ≈ 7,3. Dies sind Rechenbeispiele mit den zugeordneten Referenzwerten, keine Vorhersagen individueller Blutzuckerreaktionen.

### 7.4 Eingabevertrag

Android trimmt die Eingabe, ersetzt jedes Komma durch einen Punkt und versucht eine `Double`-Konvertierung. Danach gelten: endlich, größer 0 und höchstens 10.000 g.

| Eingabe | Erwartung |
| --- | --- |
| `150`, ` 150,5 `, `150.5` | Gültig |
| `10000` | Gültige obere Grenze |
| Leer, `abc`, `0`, `-1`, `10001`, `NaN`, `Infinity`, `1,2,3` | Ungültig |
| `1.000` | Dezimalzahl 1; kein Eingabeformat für tausend Gramm |
| `1.000,5` | Ungültig nach Ersetzung; keine Unterstützung gruppierter Zahleneingaben |

Die JVM-Zahlenkonvertierung akzeptiert auch weitere Zahlenschreibweisen, beispielsweise Exponentialnotation. Dafür besteht bislang keine eigenständige Produktanforderung und kein gezielter UI-Test. Eine Beschränkung auf gewöhnliche Dezimalzahlen in iOS muss als bewusste Eingabeentscheidung dokumentiert werden. Keinesfalls dürfen nicht endliche Werte durch einen großzügigen Parser bis in die Berechnung gelangen.

Die Fachmethode `Food.glycemicLoad` prüft selbst nur endlich und größer 0. Die Grenze 10.000 g stammt aus `parsePortion`, also aus dem Eingabevertrag. Diese Unterscheidung ist für portierte Unit-Tests relevant.

### 7.5 Darstellung von Zahlen

`number` aus `Common.kt` nutzt `NumberFormat` der aktiven Locale mit **höchstens einer Nachkommastelle**, ohne erzwungene Nachkommastelle. 36 erscheint als „36“, 47,9 auf Deutsch als „47,9“ und auf Englisch als „47.9“. Gruppierungszeichen können localeabhängig erscheinen. Fehlende Werte werden als Gedankenstrich `—` formatiert.

Es ist kein eigener Rundungsmodus im Anwendungscode gesetzt. Bei der iOS-Umsetzung besonders Rundungsgrenzen, binäre `Double`-Darstellung, Gruppierung und nachgestellte Nullen gegen die Referenz prüfen. Berechnung und Anzeigeformatierung bleiben getrennte Funktionen.

## 8. Datenmodelle und JSON-Vertrag

### 8.1 Katalogwurzel

`foods.json` enthält ein Objekt mit folgenden Feldern:

| Feld | Typ | Bedeutung |
| --- | --- | --- |
| `revision` | String | Importkennung des gebündelten Datenstands |
| `nutrientSource` | String | Übergreifende Nährwertattribution |
| `giSource` | String | Übergreifender Hinweis auf die verschiedenen GI-Quellen |
| `foods` | Array von Food | Die 300 einzelnen Lebensmittel |

Die Revision ist nicht die Datenbank-Schema-Version. Der Generator setzt sie aus einem Datumspräfix und zwölf Zeichen eines SHA-256-Hashes über die serialisierte Lebensmittelliste zusammen. Das aktuelle Präfix ist im Generator fest auf `2026-12-26` gesetzt; bei einer späteren Aufbereitung den Datenstand ausdrücklich überprüfen. Die Revision ist keine digitale Signatur und wird zur Laufzeit nicht gegen einen Server geprüft.

### 8.2 Lebensmittel: alle 29 JSON-Felder

Zahlen sollten in Swift als `Double`, USDA-IDs als `Int64` oder ein gleichwertiger ausreichend großer Ganzzahltyp übernommen werden. `gi` muss optional bleiben. Beschreibungstexte sind keine HTML-Inhalte.

| Feld | JSON-/Swift-Typ | Bedeutung |
| --- | --- | --- |
| `id` | String | Stabile Primärkennung, etwa `usda-171688` |
| `nameDe` | String | Deutscher Anzeigename |
| `nameEn` | String | Englischer Anzeigename |
| `category` | String / Enum mit Rohwert | Eine der zwölf stabilen Kategorienkennungen |
| `preparation` | String | `raw`, `prepared`, `ready` |
| `portionG` | Number / Double | Vorgeschlagene Portionsmasse; Android-Domain-/DB-Name `defaultPortionG` |
| `kcal` | Number / Double | Energie je 100 g |
| `carbsTotal` | Number / Double | USDA-Gesamtkohlenhydrate einschließlich Ballaststoffen je 100 g |
| `carbsAvailable` | Number / Double | Bereits berechnete verfügbare Kohlenhydrate je 100 g |
| `fiber` | Number / Double | Ballaststoffe je 100 g |
| `protein` | Number / Double | Eiweiß je 100 g |
| `fat` | Number / Double | Fett je 100 g |
| `gi` | Number oder null / Double? | GI-Richtwert oder fehlend |
| `giSourceFood` | String | Bezeichnung des GI-Referenzlebensmittels |
| `giSourceNote` | String | Englische Quellennotiz beziehungsweise Studienzusammenfassung |
| `giSourceUrl` | String | Lebensmittelbezogener GI-Link; kann von der allgemeinen Quellen-URL abweichen |
| `giSourceId` | String | Fremdkennung zum Quellenregister; leer bei fehlendem GI |
| `giMatchNoteDe` | String | Deutscher Übertragbarkeitshinweis |
| `giMatchNoteEn` | String | Englischer Übertragbarkeitshinweis |
| `fdcId` | Integer / Int64 | USDA FoodData-Central-ID |
| `sourceDescription` | String | Englische Originalbeschreibung des USDA-Datensatzes |
| `generalInfoDe` | String | Spätere allgemeine Informationen, Deutsch |
| `generalInfoEn` | String | Spätere allgemeine Informationen, Englisch |
| `diabetesInfoDe` | String | Spätere Informationen für Diabetiker, Deutsch |
| `diabetesInfoEn` | String | Spätere Informationen für Diabetiker, Englisch |
| `preparationInfoDe` | String | Spätere Zubereitungsempfehlungen, Deutsch |
| `preparationInfoEn` | String | Spätere Zubereitungsempfehlungen, Englisch |
| `practicalTipsDe` | String | Spätere Praxistipps, Deutsch |
| `practicalTipsEn` | String | Spätere Praxistipps, Englisch |

Alle diese Felder sind im aktuellen JSON vorhanden. Android verwendet für zusätzliche Quellen- und Beschreibungstexte teilweise `optString` und erlaubt dort fehlende Felder als leere Zeichenfolge. **iOS-Vorschlag:** ergänzende Texte mit `decodeIfPresent` und Leerstring-Standard behandeln; unbekannte zusätzliche Schlüssel tolerieren. Für Pflichtnamen, IDs und Zahlen dagegen einen erkennbaren Ladefehler erzeugen. Ungültige Kategorien nicht stillschweigend einer anderen Kategorie zuordnen.

Wer in Swift `defaultPortionG` als Property-Namen verwendet, muss über `CodingKeys` auf JSON-Schlüssel `portionG` abbilden. Die JSON-Datei nicht wegen eines anderen internen Property-Namens ändern.

### 8.3 Kategorien und Symbole

| Kennung | Deutsche UI-Bezeichnung | Anzahl | Android-Symbol |
| --- | --- | ---: | --- |
| `fruit` | Obst | 38 | Eco |
| `vegetables` | Gemüse & Hülsenfrüchte | 60 | Grass |
| `salad` | Salat | 12 | LocalFlorist |
| `meat` | Fleisch | 24 | Restaurant |
| `fish` | Fisch & Meeresfrüchte | 22 | SetMeal |
| `eggs` | Eier | 6 | Egg |
| `dairy` | Milchprodukte | 28 | LocalDrink |
| `grains` | Getreide, Brot & Backwaren | 50 | BakeryDining |
| `nuts` | Nüsse, Mandeln & Samen | 18 | Grain |
| `oils` | Öle & Fette | 10 | Opacity |
| `sauces` | Saucen, Dips & Dressings | 14 | RamenDining |
| `drinks` | Getränke | 18 | Coffee |

Die englischen Bezeichnungen stammen aus `data/ui-strings.json`. Für Swift-Enums die Rohwerte unverändert erhalten. Unter iOS semantisch passende SF Symbols oder eigene Symbole wählen und deren Verfügbarkeit für das festgelegte Deployment Target prüfen; Android-Vektorsymbole werden nicht automatisch zu SF Symbols.

### 8.4 GI-Quellenmodell

`gi_sources.json` ist ein Array. Das Laufzeitmodell `GiSource` benötigt:

| Feld | Typ | Verwendung |
| --- | --- | --- |
| `id` | String | Schlüssel für `Food.giSourceId` |
| `name` | String | Kurzer Quellenname |
| `citation` | String | Vollständige Attribution einschließlich beschriebener Bearbeitung |
| `url` | String | Allgemeine Publikations-/Quellenadresse |
| `license` | String | Tatsächliche Lizenzbezeichnung |
| `licenseUrl` | String | Link zur zutreffenden Lizenz oder zum archivierten Hinweis |

Das Register enthält zusätzlich Provenienzfelder wie `evidence`, `commercialReuse`, bei wissenschaftlichen Quellen `rawFile` und `downloadUrl`, bei Chen außerdem `licenseNote`. Diese Felder dienen der Datenaufbereitung und Dokumentation; sie gehören nicht zu den sechs Properties des aktuellen Android-Laufzeitmodells. Ein iOS-Decoder darf an ihnen nicht scheitern. `commercialReuse` ist eine kuratierte Recherchekennzeichnung und keine automatisch erteilte neue Lizenz.

### 8.5 UI-Texte

`data/ui-strings.json` enthält die beiden Objekte `en` und `de` mit identischen 112 Schlüsseln. Die Android-XML-Dateien werden daraus generiert und bleiben für Android versioniert. Die JSON-Texte enthalten echte Zeilenumbrüche sowie Android-Formatplatzhalter, beispielsweise `%1$d`, `%2$d` und `%1$s`.

Für iOS in einen String Catalog übernehmen und Platzhalter mit den tatsächlichen Swift-Argumenttypen abstimmen. Android-Integer- oder String-Platzhalter nicht ungeprüft an `String(format:)` mit anderen C-Argumenttypen übergeben. Trefferzahlen und andere Mengen bei der Lokalisierung auch auf korrekte Pluralformen prüfen. Der String Catalog selbst ist noch nicht erzeugt.

## 9. Gespeicherte Daten und Lebensdauer

### 9.1 Dauerhafter Android-Speicher

Room verwendet die private Datenbank **`diabetes-foods.db`**, Schema-Version **2**.

| Tabelle | Schlüssel / Inhalt | Lebensdauer |
| --- | --- | --- |
| `foods` | Primärschlüssel `id`; alle Lebensmittelfelder, wobei `portionG` als `defaultPortionG` gespeichert wird | Aus Bundle importierter, bei Katalogrevision ersetzbarer Bestand |
| `favorites` | Primärschlüssel `foodId`; keine weiteren Nutzerdaten | Vom Katalog getrennte Merkliste |
| `catalog_metadata` | Primärschlüssel `key`, dazu `value`; genutzt wird `key = "revision"` | Kennung des erfolgreich importierten Katalogs |

Es gibt keine Foreign-Key-/Cascade-Beziehung, die beim Löschen und Neueinfügen des Katalogs Favoriten entfernt. Ein Favorit für eine vorübergehend nicht mehr vorhandene ID bleibt gespeichert, erscheint aber nicht in der Liste. Kehrt dieselbe ID zurück, passt die gespeicherte Kennung wieder. Ein automatisches Bereinigen solcher IDs ist nicht implementiert.

Darstellung wird in privaten SharedPreferences **`display`**, Schlüssel **`theme`**, mit `system`, `light` oder `dark` gespeichert. Sprache wird über AppCompat/Android-App-Locale gespeichert; `autoStoreLocales` ist aktiviert. Es gibt keinen eigenen Sprachschlüssel in der Room-Datenbank. Auswahlwerte der UI sind leere Sprachkennung für System, `de` und `en`.

Das GI-Quellenregister wird aus dem Bundle in eine In-Memory-Map geladen und nicht als eigene Room-Tabelle gespeichert. Die GL und Portionsnährwerte werden berechnet und nicht dauerhaft als zusätzliche Datenfelder gespeichert.

### 9.2 Wiederherstellbarer, aber nicht als Nutzerdatenbank gespeicherter Zustand

| Ort / Schlüssel | Inhalt |
| --- | --- |
| `SavedStateHandle.query` | Suchtext |
| `SavedStateHandle.category` | Kategorien-ID oder null |
| `SavedStateHandle.sort` | Enum-Name der Sortierung |
| `SavedStateHandle.preparation` | Enum-Name des Zubereitungsfilters |
| `SavedStateHandle.knownGiOnly` | Boolean |
| Root-UI mit `rememberSaveable` | Hauptbereich, gewählte Lebensmittel-ID und aktueller Darstellungswert |
| Detail-UI mit `rememberSaveable(food.id)` | Portionstext und ausgeklappte Quellennotiz |
| Kurzlebiger UI-Zustand | Offenes Filter-/Sortier-/Sprachmenü, Fokus und Scrollposition |

Diese Werte unterstützen Android-UI-Wiederherstellung, etwa nach Activity-Neuerstellung. Sie sind kein Vertrag zur dauerhaften Historisierung von Suchanfragen, persönlichen Portionen oder Navigation über beliebige Kaltstarts hinweg. Es gibt keine gespeicherte Suchhistorie und keinen persönlichen Nährwertverlauf.

### 9.3 Datenschutz, Löschen und Backup

Die App speichert keine Namen, Konten, Diagnosen, Medikamente, Messwerte, Standorte oder Geräteprofile für einen Dienst. Es bestehen keine eigenen Netzwerkaufrufe und keine Internetberechtigung im Android-Manifest. Quellenlinks starten jedoch den Browser, der mit der jeweiligen Website kommuniziert.

Einzelne Favoriten können entfernt werden. Sämtliche lokalen Daten werden über Android-App-Daten-Löschen beziehungsweise Deinstallation entfernt. Android-Backup ist über `allowBackup=false` und Ausschlüsse für Cloud-Backup sowie Geräteübertragung deaktiviert. Es ist keine benutzerbedienbare Export-/Importfunktion vorhanden.

**iOS offen:** Ein entsprechendes Backup-/iCloud-Konzept muss ausdrücklich festgelegt und technisch umgesetzt werden. Android-Ausschlüsse gelten nicht automatisch für iOS. Auch die Datenschutzhinweise dürfen keine lokale Speicherung ohne Cloud-Beteiligung behaupten, wenn die neue iOS-Konfiguration tatsächlich Synchronisierung oder entsprechende Backups aktiviert. Siehe [Datenschutzentwurf](docs/DATENSCHUTZ-ENTWURF.md).

## 10. Initialisierung, Updates und Migration

### 10.1 Tatsächlicher Importablauf

1. Repository wird auf Anwendungsebene bereitgestellt.
2. ViewModel startet Initialisierung; Dateioperationen erfolgen auf dem IO-Kontext.
3. Quellenregister aus `gi_sources.json` laden und In-Memory-Map aktualisieren.
4. `foods.json` lesen und dessen `revision` mit `catalog_metadata.revision` vergleichen.
5. Bei gleicher Revision keine Lebensmitteltabelle neu befüllen; das Quellenregister wurde trotzdem bereits geladen.
6. Bei abweichender Revision alle Lebensmittel parsen.
7. In **einer Datenbanktransaktion** Lebensmittel löschen, neuen Bestand einfügen und Revision setzen.
8. Favoritentabelle unangetastet lassen.
9. Beobachtete Datenflüsse aktualisieren UI; Initialisierung als fertig markieren.

Parsingfehler führen zum Ladefehler. Ein Transaktionsfehler darf keinen als erfolgreich markierten Teilkatalog hinterlassen. Das Android-Repository führt im laufenden Import keine erneute Online-Lizenzrecherche durch; Eindeutigkeit, Zahlen und Quellenzuordnung werden bei der Datenaufbereitung geprüft.

**iOS-Vorschlag:** vollständigen Kandidaten vor Austausch prüfen, bei dateibasiertem Import atomar austauschen und Favoriten nach ID unabhängig erhalten. Eine Erweiterung um strengere Laufzeitvalidierung ist sinnvoll, muss aber als neue iOS-Implementierung behandelt werden, nicht als bereits vorhandene Android-Funktion.

### 10.2 Schema-Migration 1 → 2

Die produktive Migration ergänzt in `foods` drei nicht-nullbare Textspalten mit leerem Standard:

```sql
ALTER TABLE foods ADD COLUMN giSourceId TEXT NOT NULL DEFAULT '';
ALTER TABLE foods ADD COLUMN giMatchNoteDe TEXT NOT NULL DEFAULT '';
ALTER TABLE foods ADD COLUMN giMatchNoteEn TEXT NOT NULL DEFAULT '';
UPDATE foods SET giSourceId = 'peach' WHERE gi IS NOT NULL;
```

Anschließend kann der neue Bundle-Katalog über die Revisionslogik eingespielt werden. Bestehende Merkeinträge bleiben erhalten. Es gibt keine destruktive Fallback-Migration. Die exportierten Schemas 1 und 2 stehen unter `app/schemas/`.

Eine erste iOS-Version benötigt keine Migration aus einer Android-Room-Datenbank und keinen automatischen Gerätedatentransfer. Ihr eigenes Schema und ihr Updatepfad müssen dennoch separat versioniert werden. Bei SwiftData insbesondere keine Cascade-Löschung von Favoriten an die Ersetzung des Katalogs koppeln.

## 11. Datenherkunft, Nachweise und Lizenzübernahme

### 11.1 Nährwerte und USDA-Gesamtdownload

Die 300 Nährwertdatensätze stammen weiterhin aus **USDA FoodData Central, SR Legacy, April 2018**, mit dokumentierter CC0-1.0-Grundlage. Namen wurden ins Deutsche übertragen, Portionen gewählt und verfügbare Kohlenhydrate berechnet. Die genaue USDA-ID bleibt pro Eintrag erhalten.

Der zusätzlich lokal bereitgestellte Gesamt-CSV-Download vom 29. Oktober 2026 wurde auf GI-/GL-Felder geprüft: 477 Nährstoffdefinitionen, kein numerisches GI-/GL-Nährstofffeld. Produktbezeichnungen wie „LOW GLYCEMIC“ sind keine Messwerte. Dieser Download wurde bei der GI-Ergänzung nicht zum Austausch aller Nährwerte verwendet. Das Protokoll liegt in [usda-gi-audit.json](data/usda-gi-audit.json).

### 11.2 GI-Quellen des ausgelieferten Stands

| ID | Quelle | Zahl der Zuordnungen | Dokumentierte Lizenz |
| --- | --- | ---: | --- |
| `peach` | [Peach PCOS GI-Tabelle](https://pcospeach.app/pcos-glycemic-index/), Stand 7. Oktober 2026 | 74 | CC BY 4.0 |
| `henry2021` | [Henry et al., Compendium of non-western foods, 2021](https://www.nature.com/articles/s41387-020-00145-w) | 4 | CC BY 4.0 |
| `camps2021` | [Camps et al., Pasta-Studie, 2021](https://doi.org/10.3390/nu13020451) | 1 | CC BY 4.0 |
| `chen2011` | [Chen et al., Früchte in Taiwan, 2011](https://doi.org/10.3164/jcbn.11-11) | 1 | CC BY, Versionsnummer im archivierten Hinweis nicht angegeben |
| `visuthranukul2022` | [Visuthranukul et al., Fruchtsäfte in Thailand, 2022](https://doi.org/10.1186/s41043-022-00284-z) | 1 | CC BY 4.0; zusätzlicher CC0-Datenhinweis in der Publikation |

Die vorhandene Recherche dokumentiert eine kommerzielle Weiterverwendung unter den jeweiligen Attribution-Bedingungen. Bei Chen ist ausdrücklich uneingeschränkte Nutzung mit Quellenangabe erlaubt; eine nicht ausgewiesene CC-Version wird nicht erfunden. Die Lizenzregister und Originalhinweise sind beizubehalten. Für künftig ergänzte Quellen ist eine neue Prüfung erforderlich.

Die 74 Peach-Zuordnungen sind Sekundärreferenzen, teilweise Zusammenfassungen oder Schätzungen. Auch die sieben wissenschaftlichen Ergänzungen messen nicht die konkrete USDA-Laborprobe. Alle GI-Werte werden deshalb als Richtwerte mit `≈` angezeigt. Die App behauptet keine Prüfung oder Empfehlung durch die Quellenautoren.

### 11.3 Sieben Ergänzungen der Version 0.2.0

| USDA-ID / Lebensmittel | GI | Quelle / Einschränkung |
| --- | ---: | --- |
| 169086 – Litschi, roh | 47,9 | Chen, Tabelle 3; gesunde Teilnehmer; Sorte/Herkunft nicht als identisch belegt |
| 168910 – Vollkornnudeln, gekocht | 54,3 | Camps, Tabelle 4; Mittelwert eines bestimmten Vollkornspaghetti-Produkts, 8 Minuten gekocht |
| 168013 – Mehrkornbrot | 56 | Henry, Tabelle 1, Zeile 59; abweichende Rezeptur möglich |
| 170093 – Kartoffel, gebacken | 83 | Henry, Tabelle 1, Zeile 587; Schalenverzehr und Sorte nicht identisch belegt |
| 168483 – Süßkartoffel, gebacken | 90,9 | Henry, Tabelle 1, Zeile 413; Sorte/Backdauer nicht ausgewiesen |
| 168871 – Hirse, gekocht | 64,4 | Henry, Tabelle 1, Zeile 451; Kolbenhirse in der Originalstudie, generische USDA-Hirse |
| 169098 – Orangensaft | 51,3 | Visuthranukul, Tabelle 2; bestimmter handelsüblicher Saft, nicht der konkrete rohe USDA-Saft |

Für Hirse und Orangensaft ist die Übertragbarkeit besonders eingeschränkt. Werte nicht kommentarlos auf rohe/trockene Formen oder andere Zubereitungen übertragen. In den Belegprüfungen werden Mittelwerte und die zutreffenden Teilnehmergruppen verwendet, beispielsweise 54,3 für Vollkornspaghetti statt Median 51,4 und der Litschi-Wert gesunder Teilnehmer statt des separaten Diabetes-Gruppenwerts.

Die 219 fehlenden Werte werden nicht durch pauschale Gemüse-GI, KI-Schätzungen oder unpassende Produktwerte gefüllt. Es gibt keine neue Datenübernahme aus unklar lizenzierten Sydney-/International-Tables-Kopien oder NC-Quellen. Der genaue Rechercheumfang und ausgeschlossene Kandidaten stehen in [GI-RECHERCHE.md](docs/GI-RECHERCHE.md).

### 11.4 Aufbereitung und Reproduzierbarkeit

| Datei/Werkzeug | Aufgabe |
| --- | --- |
| `data/selection.mjs` | Kuratierte Auswahl, USDA-Suchmuster, Namen, Kategorien und Portionen |
| `data/gi-additions.json` | Sieben Ergänzungen mit Fundstelle und Hinweisen in beiden Sprachen |
| `data/gi-sources.json` | Quellenregister der Aufbereitung |
| `data/catalog-audit.tsv` | Einzelzuordnung aller Lebensmittel und Fundstellen |
| `data/gi-evidence.json` | Geprüfte Tabellenzeilen und archivierte Lizenzhinweise der vier wissenschaftlichen Quellen |
| `data/source-manifest.json` | Downloadadressen und SHA-256-Prüfsummen |
| `tools/usda_index.mjs`, `tools/build_catalog.mjs` | Verarbeitung der Originaldaten und Erzeugung der ausgelieferten JSON-Dateien |
| `tools/check_catalog.mjs` | Prüfung des fertigen Bundle-Katalogs ohne Rohdownloads |
| `tools/extract_research.py`, `tools/verify_gi_research.mjs` | Tabellenextraktion und Abgleich mit den wissenschaftlichen Ergänzungen |
| `tools/download_*.ps1` | Optionale Beschaffung der Rohdateien |
| `tools/write_strings.mjs` | Erzeugung beider Android-Sprachressourcen aus dem gemeinsamen JSON |

Rohdownloads, `_sources/`, `data/raw/`, `data/cache/`, Zwischenindizes, APKs, AABs, Screenshots und Build-Caches sind nicht versioniert. Die fertigen Laufzeitdaten und Belegprotokolle sind enthalten. Ein frischer Klon kann die App bauen und den Katalog nutzen, ohne mehrere GB USDA-Daten herunterzuladen. Die vollständige Neubildung und Belegprüfung mit Rohdaten setzt deren Beschaffung voraus. Alte Downloadadressen können später andere Inhalte liefern; dafür dienen die gespeicherten Prüfsummen.

Für iOS dieselben beiden Laufzeit-JSON-Dateien ins App-Bundle aufnehmen, möglichst über Repository-Dateireferenzen mit „Copy Bundle Resources“, und keine zweite manuell gepflegte Kopie erzeugen. Im Release-Build prüfen, dass beide Dateien tatsächlich enthalten sind. Datenänderungen sollen nach Prüfung beide Plattformen erreichen; nicht nur im iOS-Projekt die Zahlen ändern.

## 12. Designentscheidungen

### 12.1 Grundidee

Gewünscht war eine angenehme, ansprechende Oberfläche mit bevorzugt Dunkelblau. Umgesetzt ist eine ruhige Kartenoberfläche mit Navy als Hauptfarbe, Mint für Akzente und GL, hellen Hintergründen sowie einer eigenen dunklen Palette. Es werden System-Sans-Serif-Schriften und Kategorien-Symbole statt Lebensmittel-Fotografien verwendet. Es gibt keine extern geladenen Bilder, Schriftdateien oder Design-API.

Die Kombination aus dunklem Einstieg, gut lesbaren Karten und hervorgehobener Portion soll den Lebensmittelvergleich erleichtern. GI und GL stehen nebeneinander, werden aber nicht durch Rot/Grün als individuelle Gesundheitsbewertung dargestellt. Fehlende Daten werden sichtbar gemacht und nicht optisch wie Nullwerte behandelt.

### 12.2 Farben

Hex-Werte sind ohne den im Android-Code verwendeten vollen Alpha-Kanal angegeben.

| Rolle | Hell | Dunkel |
| --- | --- | --- |
| Primärfarbe | `#173B67` | `#A8C9F0` |
| Text auf Primärfarbe | `#FFFFFF` | `#102C4E` |
| Primärcontainer | `#E4ECF7` | `#233F61` |
| Text auf Primärcontainer | `#102C4E` | `#DAE9FC` |
| Sekundärfarbe | `#27655B` | `#8CDBCA` |
| Sekundärcontainer | `#DCF4EB` | `#1F4D44` |
| Text auf Sekundärcontainer | `#174E43` | `#B7F0E1` |
| Hintergrund | `#F5F7FB` | `#0D1726` |
| Kartenoberfläche | `#FFFFFF` | `#142338` |
| Haupttext auf Hintergrund/Oberfläche | `#142940` | `#E2EAF4` |
| Oberflächenvariante | `#E9EEF5` | `#26384D` |
| Sekundärer Text | `#536579` | `#BAC9DB` |
| Umrandung | `#7C8EA2` | `#8D9DB1` |
| Dezente Trennlinie | `#DCE3ED` | `#34465E` |

Die großen Kopfkarten verwenden in beiden Modi das konstante Navy `#102C4E`, weißen Haupttext, `#CEDDEF` als Untertext und Mint `#8CDBCA` als Akzent. Diese konstanten Hero-Farben sind von den dynamischen Rollen zu unterscheiden.

### 12.3 Formen, Abstände und Schrift

Android-Referenzwerte: Außenabstand überwiegend 20–22 dp, Karteninnenabstand 20–22 dp, Abschnittsabstand 18 dp. Rundungen: Einstiegsbereich 26 dp, Lebensmittelkopf 24 dp, Abschnittskarten 22 dp, Listenkarten 20 dp, Suchfeld 18 dp, Portionsfeld 14 dp, kompakte Kennzahlflächen 8 dp. Die beiden Kennzahlen haben 12 dp Abstand; Nährwert-Zahlenspalten 8 dp. Listenkarten haben dezente Konturen statt schwerer Schatten. Lesezeichen-Touchflächen sind auf Android 48 dp groß.

| Android-Schriftrolle | Größe / Zeilenhöhe | Gewicht |
| --- | --- | --- |
| Große Überschrift | 30 / 36 sp | Bold |
| Mittlere Überschrift | 25 / 31 sp | Bold |
| Großer Titel | 21 / 27 sp | SemiBold |
| Mittlerer Titel | 16 / 22 sp | SemiBold |
| Großer Fließtext | 16 / 24 sp | Normal |
| Mittlerer Fließtext | 14 / 21 sp | Normal |
| Großes Label | 14 / 20 sp | SemiBold |

Andere Material-Textrollen nutzen die Framework-Standardwerte. dp/sp nicht mechanisch als feste iOS-Pixelwerte übertragen. **iOS-Vorschlag:** Systemschrift und semantische SwiftUI-Textstile, Dynamic Type, passende relative Abstände, große Touchflächen und flexible Kartenhöhen. Lange deutsche Bezeichnungen, kleine iPhones, Querformat und große Schrift explizit prüfen. Bei Platzmangel dürfen Nährwertfelder untereinander statt überlappend stehen, solange die Bezugsmenge eindeutig bleibt.

Die Android-Ansicht führt GI-/GL-Texte für Accessibility teilweise als zusammengehörige Semantik zusammen und beschriftet die Lesezeichenaktion mit Merken/Entfernen. Unter iOS VoiceOver-Reihenfolge, vollständige Kennzahlnamen, Einheiten, Button-Zustände und optional reduzierte Animationen ergänzen und testen. Dafür liegt noch kein iOS-Nachweis vor.

## 13. Empfohlene iOS-Struktur und noch offene Entscheidungen

Dieser Abschnitt ist ein Umsetzungsvorschlag, kein bereits angelegtes Projekt. Der erste Port sollte den vorhandenen Umfang abbilden und neue Cloud-/Health-Funktionen getrennt halten.

```text
ios/
  DiabetesApp/          App-Einstieg und gemeinsame Zustände
    Models/            Food, GiSource, Catalog, Kategorie- und Sortiermodelle
    Domain/            Suche, Normalisierung, Filter, Sortierung, GL, Portionseingabe
    Data/              Bundle-Lader, Favoritenspeicher, Einstellungen, ggf. Migration
    Features/
      Catalog/         Katalog und Lebensmittelkarten
      Saved/           Merkliste mit gemeinsamem Suchzustand
      FoodDetail/      Portion, Nährwerte und Quellen
      Guide/           Wissen, Sprache, Darstellung, Datenschutz
    Design/            Farben, Karten und wiederverwendbare Kennzahlansichten
    Localization/      Localizable.xcstrings
  DiabetesAppTests/     Fachlogik, Import und Persistenz
  DiabetesAppUITests/   Navigation und Interaktion
```

| Android-Konzept | iOS-Entsprechung / Vorschlag |
| --- | --- |
| Kotlin-Datenklassen und JSON | Swift-Modelle mit `Decodable`/`Codable`, stabile `Identifiable.id` |
| Gemeinsames ViewModel | Auf dem Main Actor verwalteter gemeinsamer Store für Katalog, Suche und Favoriten |
| StateFlow / Compose-State | SwiftUI-Beobachtung und Bindings; keine getrennten widersprüchlichen Kopien je Tab |
| LazyColumn | SwiftUI-Liste oder ScrollView mit LazyVStack und erreichbarem Such-/Filterbereich |
| ModalBottomSheet | SwiftUI-Sheet für Filter/Sortierung, mit derselben Live-Änderungssemantik |
| SharedPreferences | Lokale Settings über `UserDefaults`/`AppStorage` |
| Room | Eigener lokaler Persistenzlayer; SwiftData ist eine Möglichkeit, keine Pflicht |
| AppCompat-Locale | Zentrale iOS-Sprachsteuerung, konsistente Text-, Namens- und Zahlenauflösung |
| Externe Quellenlinks | System-Browseröffnung, beispielsweise über die SwiftUI-Umgebung |

Für 300 unveränderliche Bundle-Lebensmittel ist ein vollständiger Datenbankimport nicht zwingend nötig. **iOS-Vorschlag für den ersten Port:** Katalog und Quellen einmal decodieren und im Speicher halten; Favoriten als separate ID-Menge und Einstellungen dauerhaft lokal speichern. Bei dateibasierter Speicherung atomar schreiben und bei Fehlern nicht stillschweigend Favoriten verlieren. Wer SwiftData für spätere Erweiterungen wählt, braucht einen eigenen getesteten Schema- und Importpfad. Eine neue Datenbank darf kein Grund sein, die stabilen IDs oder die Formeln zu verändern.

Die minimale iOS-Version ist noch nicht festgelegt. SwiftUI Observation mit `@Observable` setzt iOS 17 oder neuer voraus; für ältere Ziele ist ein entsprechendes `ObservableObject`-Konzept vorzusehen. Siehe [Apple: Managing model data](https://developer.apple.com/documentation/SwiftUI/Managing-model-data-in-your-app) und [älteres Beobachtungsmodell](https://developer.apple.com/documentation/swiftui/monitoring-model-data-changes-in-your-app). SwiftData-Persistenz ist in [Apples Persistenzdokumentation](https://developer.apple.com/documentation/swiftdata/preserving-your-apps-model-data-across-launches) beschrieben. Die Entscheidung für Deployment Target und Speichertechnik erfolgt beim Anlegen des Xcode-Projekts.

Die iOS-Lokalisierung soll die beiden vorhandenen Sprachobjekte übernehmen; [Apple: String Catalogs](https://developer.apple.com/documentation/xcode/localizing-and-varying-text-with-a-string-catalog) beschreibt die Verwaltung von Übersetzungen und Varianten. Die Sprachwahl muss UI-Texte, Lebensmittelnamen, Beschreibungstexte und Zahlen konsistent aktualisieren. Nur eine Locale für einen einzelnen Formatter zu ändern genügt nicht als vollständige appweite Sprachimplementierung.

Lebensmittelnamen und Beschreibungstexte nutzen auf Android Deutsch bei Sprachcode `de`, sonst Englisch. Zahlen verwenden die aktive Locale. Bei Systemsprache außerhalb DE/EN fällt die UI auf vorhandene Standardressourcen zurück; für iOS denselben Sprach-Fallback ausdrücklich festlegen. Englische Studienzitate nicht als fehlgeschlagene Übersetzung behandeln.

## 14. Bisherige Fehlerkorrekturen und abgesicherte Regeln

Die frühe Entwicklung erfolgte vor dem initialen Git-Commit. Es gibt deshalb keinen vollständigen Commit-für-Commit-Verlauf aller Korrekturen. Die folgende Übersicht stützt sich auf den dokumentierten Entwicklungs-/Testverlauf und den überprüften Endstand. Testumgebungsprobleme werden von Produktkorrekturen und fachlichen Festlegungen getrennt.

### 14.1 Belegte Produkt- und Portabilitätskorrekturen

| Problem / Anlass | Korrektur im Endstand | Bedeutung für iOS |
| --- | --- | --- |
| Nach Ergänzung weiterer Studien durfte die GI-Anzeige nicht weiter pauschal Peach nennen | Quellenregister, `giSourceId`, zwei neue Hinweisfelder und dynamische Quellen-/Lizenzanzeige in Detail und Wissen | Quelle anhand der Kennung auflösen; Litschi muss Chen anzeigen |
| Neue Quellenfelder mussten bestehende Installationen und Favoriten erhalten | Room-Migration 1 → 2, danach transaktionaler Katalogimport bei neuer Revision | Eigene iOS-Updatepfade testen; Favoriten nicht an ersetzbare Katalogzeilen koppeln |
| Lange deutsche Beschriftung der Studiennotiz benötigte Platz neben dem Aufklappsymbol | Text mit begrenzbarer Breite/Gewichtung und eigenem Symbolabstand | Nicht Text und Symbol unbeschränkt in eine zu schmale HStack setzen; große Schrift testen |
| Nährwertüberschriften standen zu dicht aneinander | Eigener Spaltenabstand und rechtsbündige Zahlenspalten | „Je 100 g“ und „Deine Portion“ eindeutig getrennt halten |
| UI-Texte sollten auf dem Mac außerhalb von Android nutzbar sein | 112 Texte je Sprache in `data/ui-strings.json`; Generator angepasst | JSON als Übersetzungsbasis verwenden; Android-Ausgabedateien blieben bytegleich |
| Windows-Dateimodi und Zeilenenden sind für den Mac nicht ausreichend | `gradlew` mit Git-Modus `100755`; LF-Regeln in `.gitattributes`, Batchdatei mit CRLF | Frischer Mac-Klon soll `./gradlew` ausführen können; keine Windows-SDK-Pfade übernehmen |
| Lokale Downloads und Build-Ausgaben gehörten nicht in den Mac-Transfer | `.gitignore`, dokumentierter Dateiumfang, frischer Klon ohne lokale Daten gebaut | Nur kuratierte JSON-Daten benötigen; Signiermaterial nicht versionieren |

### 14.2 Test- und Geräteprobleme

| Problem | Tatsächliche Behandlung |
| --- | --- |
| Transitive Espresso-Version 3.5 war mit Android-17-Eingabe-APIs inkompatibel (`InputManager.getInstance`) | Espresso Core 3.7.0 explizit eingebunden; Gerätetests bestanden anschließend |
| Compose-Oberfläche war beim ersten Prüfen noch nicht vorhanden | Test wartet bis zu 20 Sekunden auf den Suchbereich und erlaubt beim ersten Abfragen eine noch fehlende Compose-Wurzel |
| Gesperrtes Pixel, fehlende USB-Debugging-Freigabe oder getrenntes Kabel blockierten Tests | Gerät freigeben, entsperren beziehungsweise erneut verbinden; kein Fehler des Lebensmittelkatalogs |
| Ein Orientierungswechsel unterbrach die UI-Synchronisierung eines Laufs | Lauf beendet und bei stabiler entsperrter Anzeige neu gestartet; es wurde keine dauerhafte Orientierungssperre als App-Fix eingeführt |
| Room-Testhelfer scheiterte mit `GeneratedSerializer.typeParametersSerializers()` / `AbstractMethodError` | Zusätzliche Room-Testbibliothek entfernt; alte DB direkt aus exportiertem Schema mit SQLite erstellt und mit produktivem Room/Migration geöffnet; Schema- und Datenprüfung bleiben erhalten |
| Exportierte Testschemas liegen im Test-APK, nicht in den Produkt-Assets | Migrationstest liest Schema aus Instrumentation-Kontext und Lebensmittel aus Ziel-App-Kontext |
| Falsche Annahme über Suchtreffer für `APFEL` | Erwartung auf sechs tatsächliche Teilworttreffer korrigiert; Suche wurde nicht künstlich auf exakte Namen beschränkt |
| Tastatur und Scrollposition können UI-Testziele verdecken | Such-IME-Aktion schließt Tastatur; Tests scrollen gezielt zu Elementen; reale Fokus-/Scrollregeln sind Bestandteil der UI |

Diese Android-Testbibliotheks- und ADB-Probleme sind keine Abhängigkeiten, die auf iOS installiert werden müssen. Die fachlichen Tests werden mit iOS-Testmitteln neu umgesetzt.

### 14.3 Fachliche Festlegungen gegen Regressionen

Die folgenden Regeln sind im Endstand ausdrücklich umgesetzt und geprüft; die Dokumentation behauptet damit nicht für jede Regel einen früheren Produktionsfehler:

- Fehlende GI-/GL-Werte bleiben optional und stehen auch bei absteigender Sortierung am Ende.
- GL-Sortierung nutzt die vorgeschlagene Portion statt nur GI oder Kohlenhydrate je 100 g.
- Verfügbare Kohlenhydrate werden aus der USDA-Definition abgeleitet und nicht doppelt um Ballaststoffe reduziert.
- Trockene/rohe Formen erhalten nicht automatisch Werte der gekochten Form.
- Unbekannte Werte werden weder als null noch als pauschaler GI 15 für kohlenhydratarme Lebensmittel aufgefüllt.
- Die sieben Ergänzungen werden gegen publizierte Tabellenzeilen, passende Gruppen und Lizenzhinweise geprüft; keine stille Verwechslung von Median, Mittelwert und Diabetes-Teilgruppe.
- Katalogwechsel und Schemawechsel erhalten die getrennte Merkliste.
- Lint-Fehler wurden nicht durch eine Baseline oder Abschalten der Fehlerprüfung verdeckt. Die verbleibenden Warnungen sind dokumentiert.

## 15. Tests, Nachweise und Abnahmekriterien für iOS

### 15.1 Bisherige Android-Verifikation

Laut [TESTS.md](docs/TESTS.md) bestand Version 0.2.0 auf einem Google Pixel 6a mit Android 17: Debug-Build, unsigniertes Release-Bundle, acht Logiktests, fünf Gerätetests und Lint mit 0 Fehlern/29 Warnungen beziehungsweise Hinweisen. Deutsch und Englisch wurden im Verlauf visuell geprüft; die neuen Quellen-/Übertragbarkeitshinweise und Tabellenanpassungen wurden auf dem Gerät kontrolliert.

Für die Git-Übergabe bestand ein frischer Windows-Klon ohne `local.properties`, Originaldownloads und vorherige Projekt-Build-Ausgaben: `assembleDebug`, acht Logiktests, Katalogprüfung und unveränderte String-Neuerzeugung. JDK/SDK wurden über die lokale Umgebung bereitgestellt; globale Gradle-Abhängigkeiten durften gecacht sein. Das ist kein nachgewiesener macOS- oder iOS-Build.

Die UI-Prüfung der Apfel-GL im Android-Gerätetest sucht nur passende angezeigte Zahlenfragmente; die präzise Rechenreferenz liefern die Unit-Tests und die Rechenbeispiele in Abschnitt 7. Numerische iOS-Tests sollen mit einer kleinen Toleranz vergleichen und Formattexte zusätzlich separat prüfen.

### 15.2 Zu übernehmende Fachtests

| Fall | Erwartung |
| --- | --- |
| Testobjekt GI 50, KH 20 g/100 g, Standardportion 150 g | GL 15; bei 300 g GL 30 |
| Fehlender GI und null Kohlenhydrate | GL bleibt fehlend |
| Expliziter GI 0 im Testobjekt | GL ist numerisch 0 |
| GI-Sortierung mit 20, 80 und fehlend | Aufsteigend 20/80/fehlend; absteigend 80/20/fehlend |
| GL-Sortierung: A = GI 80, KH 20, Portion 10; B = GI 30, KH 10, Portion 200 | A hat GL 1,6; B hat GL 6; korrekte Reihenfolge entgegen bloßer GI-Sortierung |
| Gleichstände und zwei fehlende Zahlen | Name in Anzeigesprache, dann ID als deterministische zweite/dritte Ordnung |
| `MOEHRE`, `raw carr`, ` APP `, `Straße` mit entsprechenden Testobjekten | Normalisierung und zweisprachige Teilwortsuche wie beschrieben |
| Kombination aus Bohnen-Suche, Kategorie Gemüse, prepared, Favoriten und GI-Filter | Nur das in allen Bedingungen passende Testobjekt |
| Portion `150,5`, `150.5`, `10000` und ungültige Beispiele aus Abschnitt 7 | Korrekte Annahme/Ablehnung und keine Rechnung mit ungültigen Werten |
| Realer Apfel bei 100/150/200 g | GL 4,1076 / 6,1614 / 8,2152 vor Anzeigeformatierung |

### 15.3 Import- und Persistenztests

- Beide JSON-Ressourcen aus dem echten iOS-App-Bundle lesbar; nicht nur aus einem Testverzeichnis.
- 300 eindeutige IDs, zwölf Kategorien, 81 vorhandene GI-Werte, fünf Quellen, 112 Übersetzungsschlüssel je Sprache.
- Apfel: 52 kcal, 13,81 g Gesamtkohlenhydrate, 2,4 g Ballaststoffe, 11,41 g verfügbare Kohlenhydrate, GI 36.
- Litschi: GI 47,9, Quelle `chen2011`, Übertragbarkeitshinweis in beiden Sprachen vorhanden.
- Favorit setzen, App neu starten, Favorit bleibt; entfernen und erneut laden, Favorit bleibt entfernt.
- Neue Katalogrevision einspielen, Favoriten bleiben; erneuter Import derselben Revision erzeugt keine Duplikate.
- Beschädigte/fehlende Ressource oder ungültiger Pflichtdatensatz ergibt einen sichtbaren Ladefehler; ein Fehler wird nicht als erfolgreicher leerer Katalog ausgegeben.
- Bei gewählter Persistenztechnik echte Versionsmigration prüfen; reine In-Memory-Tests ersetzen das nicht.
- Vorübergehend unbekannte Favoriten-IDs führen nicht zum Absturz oder zur Katalogverfälschung.

### 15.4 UI-Abnahme auf iOS

1. Kaltstart ohne Internet: Katalog, Suche, Merkliste und Berechnungen funktionieren.
2. `APFEL` findet im jetzigen Bestand sechs Treffer; Kategorie Gemüse ergibt keine Treffer; Reset stellt 300 wieder her.
3. Alle fünf Sortieroptionen auswählbar; fehlende Werte bleiben bei beiden Richtungen am Ende.
4. Filter ändern live; Schließen ohne Abschlussknopf verwirft Änderungen nicht.
5. Unterschied zwischen leerer Merkliste und herausgefilterten Favoriten ist erkennbar.
6. Detail öffnen/zurück, Tab-Wechsel und gemeinsame Filter verhalten sich konsistent.
7. Portion mit Komma/Punkt ändern, invalidieren und per Chip korrigieren; GI bleibt gleich, Portionswerte reagieren sofort.
8. Litschi zeigt Chen und dessen tatsächliche Lizenzbezeichnung statt eines festen Peach-Textes.
9. Hirse/Orangensaft zeigen ihre besonderen Einschränkungen; fehlende Beschreibungen erzeugen keine Leerflächen.
10. Quellen- und Lizenzlinks öffnen den Browser; ohne Netz ist die übrige App weiterhin nutzbar.
11. Deutsch/Englisch, System-/Hell-/Dunkel-Auswahl und Neustart prüfen.
12. Kleines/großes iPhone, Querformat, große Schrift, VoiceOver und Softwaretastatur: keine verdeckten Aktionen, abgeschnittenen Kennzahlen oder überlappenden Spalten.

Ein Simulatorlauf genügt nicht als Nachweis aller Geräteeigenschaften. Vor Veröffentlichung mindestens einen echten iPhone-Test und eine fachliche Prüfung der Zuordnungen vorsehen. Diese Prüfungen sind noch nicht durchgeführt.

## 16. Bekannte Grenzen und offene Entscheidungen

| Thema | Status / Entscheidung für die weitere Arbeit |
| --- | --- |
| Name und Identität | Endgültiger App-Name, iOS-Bundle-ID, Anbieter und Kontaktangaben offen; Android-ID ist vorläufig `de.diabetesapp.android` |
| Deployment Target | Minimale iOS-Version, Geräteauswahl und möglicher iPad-Umfang noch festzulegen |
| Speichertechnik | Bundle plus unabhängige Favoriten reicht für den ersten Port; konkrete Implementierung und Backup-Politik offen |
| Fachliche Validierung | GI-Zuordnungen sind Richtwerte; fachliche Freigabe und spätere Kurztexte stehen aus |
| Fehlende GI | 219 Einträge bleiben ohne Wert; keine Zusage vollständiger GI-Abdeckung |
| Vorbereitung `ready` | Eigener Datenwert, aber kein eigener Filterknopf; nicht unbeabsichtigt als prepared behandeln |
| Persönliche Portionen | Nicht dauerhaft gespeichert; Android-Chips/Initialwert wandeln Vorschläge in Ganzzahlen um. Für künftige gebrochene Standardportionen müsste dies angepasst werden. |
| Fehler beim Merken | Android hat keine gesonderte sichtbare Fehlerbehandlung für unerwartete Favoriten-Schreibfehler; iOS soll Speicherfehler bewusst behandeln |
| Fehlende Quelle trotz vorhandenem GI | Build-Prüfung verhindert dies im gelieferten Katalog; Android fällt teilweise auf generische Beschriftung zurück. iOS nicht mit falscher Ersatzquelle ausliefern. |
| Entfernte aktuelle Lebensmittel-ID | Bei einem künftigen Datenwechsel offene Detailansicht robust schließen/auffangen; für Live-Updates existiert kein erweiterter Navigationsvertrag |
| Externe Links | Android verschluckt Öffnungsfehler; Rückmeldung auf iOS empfohlen |
| Accessibility | iOS-Dynamic-Type-/VoiceOver-Abnahme steht aus; Pixel-Prüfung ersetzt sie nicht |
| Veröffentlichung | Apple-Team, Signierung, App-Store-Eintrag, Datenschutzerklärung, Store-Texte und Screenshots noch nicht eingerichtet |

Der vorhandene Datenschutztext ist ein Android-Entwurf. Ihn an die tatsächlich gewählte iOS-Speicherung, Backup-Konfiguration, den Anbieter und die veröffentlichten URLs anpassen. Keine HealthKit-, Analyse- oder Cloud-Berechtigungen vorsorglich einschalten. Aktuelle App-Store-Anforderungen beim tatsächlichen Einreichen prüfen; Android-/Play-Store-Angaben nicht als automatisch passende iOS-Erklärung übernehmen.

Debug-APK und unsigniertes AAB sind keine iOS-Artefakte. Es gibt keine IPA, kein Apple-Provisionierungsprofil und keine Release-Signatur in diesem Repository. Signiermaterial bleibt gemäß `.gitignore` außerhalb der Versionsverwaltung. Für den eigenen App-Quellcode wurde keine zusätzliche Open-Source-Lizenz vergeben; Daten und Bibliotheken behalten ihre jeweiligen Bedingungen.

## 17. Konkreter Start auf dem Mac

Für einen neuen Arbeitsordner:

```sh
git clone https://github.com/Diomedea7/Diabetiker-App.git
cd Diabetiker-App
git switch -c feature/ios
```

Für einen vorhandenen, unveränderten Klon zunächst `git switch main` und `git pull --ff-only`; eigene lokale Arbeit vorher sichern und nicht mit Reset überschreiben. Danach einen iOS-Arbeitsbranch anlegen beziehungsweise den bereits vorhandenen verwenden.

Empfohlene Umsetzungsschritte:

1. Xcode-Projekt unter `ios/` anlegen; Swift/SwiftUI, Bundle-ID, Zielversion und Signierung festlegen. Vorhandenes Android-Projekt behalten.
2. `foods.json` und `gi_sources.json` als gemeinsam referenzierte Bundle-Ressourcen aufnehmen; Decodierung und Fehlerzustände implementieren.
3. Modelle und reine Fachfunktionen schreiben; die Tests und Zahlen aus Abschnitt 15 zuerst als Referenz nutzen.
4. Gemeinsamen Store für Katalog, Filter, Sortierung und Favoriten sowie getrennten dauerhaften Favoriten-/Einstellungsspeicher erstellen.
5. Drei Hauptbereiche, Karten, Detail, Filter- und Sortierblatt umsetzen.
6. Die 112 Textschlüssel für DE/EN übernehmen; Sprache, Zahlenformatierung, helle/dunkle Farben und große Schrift verbinden.
7. Quellen und Übertragbarkeitshinweise vollständig anzeigen; keine provisorischen festen Lizenztexte anstelle des Registers verwenden.
8. Import-/Update-, Persistenz- und UI-Tests abschließen, anschließend reale Geräte- und fachliche Abnahme.

Mit Node.js kann der fertige Katalog auf dem Mac ohne Rohdownloads geprüft werden:

```sh
node tools/check_catalog.mjs
```

Für einen optionalen Android-Vergleichsbuild auf dem Mac sind JDK 17 oder 21 und Android SDK 36 nötig. Lokalen SDK-Pfad über Android Studio, Umgebungsvariable oder eigene ignorierte `local.properties` einrichten:

```sh
./gradlew assembleDebug testDebugUnitTest lintDebug
```

`tools/build.ps1` und `tools/capture.mjs` enthalten lokale Windows-Java-/SDK-Pfade; diese nicht als Mac-Konfiguration verwenden. Der Wrapper ist enthalten, globale Gradle-Installation nicht erforderlich. Download-Helfer sind PowerShell-Skripte und keine Voraussetzung für den ersten iOS-Build aus den fertigen Daten.

Diese Übergabe beschreibt die Referenz und die nächsten Entwicklungsschritte. Sie enthält keinen bereits getesteten Swift-/SwiftUI-Port. Bei späteren Funktions- oder Datenänderungen Revision, Modelle, Quellenhinweise, Tests und diese Dokumentation gemeinsam aktualisieren.
