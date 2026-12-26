# Versionierter Projektumfang

Dieses Repository enthält den vollständigen Android-Entwicklungsstand 0.2.0 und die Datenbasis für eine spätere iOS-App. Ein Klon benötigt weder die ursprünglichen USDA-Downloads noch die Build-Dateien der Windows-Workstation, um den vorhandenen Katalog zu verwenden.

| Bereich | Relevante Dateien | Zweck auf dem Mac |
| --- | --- | --- |
| Android-App | `app/src/main/`, `app/build.gradle.kts`, `app/proguard-rules.pro` | Bestehende Oberfläche, lokale Speicherung und Fachlogik als Referenz; weiterhin baubare Android-App |
| Build-System | `gradlew`, `gradlew.bat`, `gradle/wrapper/`, die Gradle-Dateien im Projektstamm | Versionsgebundener Android-Build; `gradlew` ist für macOS/Linux ausführbar versioniert |
| Fertiger Katalog | `app/src/main/assets/foods.json`, `gi_sources.json` im selben Ordner | Plattformunabhängige JSON-Dateien zum Einbinden als iOS-Bundle-Ressourcen |
| Zweisprachige UI-Texte | `data/ui-strings.json` | Englische und deutsche Texte als JSON; Quelle der erzeugten Android-Stringdateien |
| Datenauswahl und Belege | `data/selection.mjs`, `gi-additions.json`, `gi-sources.json`, `gi-evidence.json`, `catalog-audit.tsv`, `source-manifest.json`, `usda-gi-audit.json` | Auswahl, Portionsvorschläge, Nachweise, Quellen, Lizenzen und Prüfsummen |
| Tests | `app/src/test/`, `app/src/androidTest/`, `app/schemas/` | Referenz für Rechen-, Such-, Sortier-, Import- und Migrationsverhalten |
| Werkzeuge | `tools/` | Katalogprüfung, optionale Datenaufbereitung und Erzeugung der Android-Texte |
| Dokumentation | `README.md`, `IOS_HANDOVER.md`, `THIRD_PARTY_NOTICES.md`, `docs/` | Installation, Datenregeln, Veröffentlichung und vollständige iOS-Übergabe |

## Bewusst lokal

Die folgenden Dateien bleiben erhalten, werden aber durch `.gitignore` nicht hochgeladen:

- `_sources/`, `data/raw/`, `data/cache/` und große Zwischenindizes: erneut beschaffbare Originaldownloads und Arbeitsdaten. Die kuratierten Laufzeitdaten und Belegprotokolle sind dagegen enthalten.
- `app/build/`, andere `build/`-Ordner, `.gradle/`, `.kotlin/`, `artifacts/`: erzeugte APKs, Bundles, Testberichte, Screenshots und Caches.
- `local.properties`, IDE-Einstellungen und Xcode-Benutzerdaten: geräteabhängige Pfade und persönliche Einstellungen.
- Umgebungsdateien, Keystores, private Signierschlüssel und Provisionierungsprofile: lokale Zugangsdaten beziehungsweise Signiermaterial.

Das Fehlen der Rohdownloads verhindert weder die Android-Kompilierung noch die Nutzung der JSON-Daten in iOS. `node tools/check_catalog.mjs` funktioniert nach einem frischen Klon. Die vollständige Neubildung des Katalogs und `verify_gi_research.mjs` benötigen dagegen die in den Download- und Aufbereitungsskripten beschriebenen Roh- und Zwischendaten. Die gespeicherten Tabellenbelege stehen bereits in `data/gi-evidence.json`.

## Rechte

Es wird keine zusätzliche Open-Source-Lizenz für den eigenen App-Quellcode vergeben. Die Bereitstellung im Repository ändert die Lizenzen der Daten und eingebundenen Komponenten nicht; siehe `THIRD_PARTY_NOTICES.md`. Den Repository-Zugriff steuert der Eigentümer in GitHub.
