# Datenquellen und eingebundene Komponenten

Diese Hinweise gelten für den versionierten Entwicklungsstand der Diabetes-App. Die eigenen deutschen Namen, Lebensmittelzuordnungen und GL-Berechnungen stellen keine Empfehlung der App durch die genannten Anbieter oder Autoren dar. Es wird keine Open-Source-Lizenz für den eigenen App-Quellcode festgelegt.

## Nährwerte

U.S. Department of Agriculture, Agricultural Research Service. **FoodData Central, SR Legacy, April 2018**. [Download](https://fdc.nal.usda.gov/download-datasets/), [Nutzungsangaben](https://fdc.nal.usda.gov/api-guide/), [CC0 1.0](https://creativecommons.org/publicdomain/zero/1.0/).

Auswahl von 300 Datensätzen, deutsche Übersetzungen der Namen, eigene Portionsvorschläge und Berechnung verfügbarer Kohlenhydrate. Der einzelne Ursprungsdatensatz wird über `fdcId` und `sourceDescription` ausgewiesen. Originaldownloads sind nicht Bestandteil des Git-Repositorys.

## GI-Richtwerte

Die vollständigen Quellenangaben und Lizenzlinks stehen in `data/gi-sources.json` und im ausgelieferten `app/src/main/assets/gi_sources.json`. Quellenhinweise im ausgelieferten Produkt erhalten; die GL wird von der App neu berechnet. Näherungszuordnungen und abweichende Zubereitungen sind keine unveränderte Wiedergabe einer Messung am USDA-Lebensmittel.

| Quelle | Lizenz | Übernommener Umfang / Bearbeitung |
| --- | --- | --- |
| Peach. *Glycemic Index Chart: 277 Foods With GI, GL & Low-GI List*, Stand 7. Oktober 2026. [Quelle und Nutzungsbedingungen](https://pcospeach.app/pcos-glycemic-index/) | [CC BY 4.0](https://creativecommons.org/licenses/by/4.0/) | 74 ausgewählte Referenzzuordnungen; keine Übernahme der GL-/Portionswerte; eigene Zuordnung zu USDA-Datensätzen |
| Henry CJ, Quek RYC, Kaur B, Shyam S, Singh HKG. *A glycaemic index compendium of non-western foods*. Nutrition & Diabetes 11, 2 (2021). [doi:10.1038/s41387-020-00145-w](https://www.nature.com/articles/s41387-020-00145-w) | [CC BY 4.0](https://creativecommons.org/licenses/by/4.0/) | Vier ausgewählte Zeilen aus Tabelle 1; eigene Zuordnung und deutsch-/englischsprachige Einschränkungen |
| Camps SG, Lim J, Koh MXN, Henry CJ. *The Glycaemic and Insulinaemic Response of Pasta in Chinese and Indians Compared to Asian Carbohydrate Staples: Taking Spaghetti Back to Asia*. Nutrients 13, 451 (2021). [doi:10.3390/nu13020451](https://doi.org/10.3390/nu13020451) | [CC BY 4.0](https://creativecommons.org/licenses/by/4.0/) | Ein Mittelwert für Vollkornspaghetti aus Tabelle 4; eigene Zuordnung zu generischen gekochten Vollkornnudeln |
| Chen YY, Wu PC, Weng SF, Liu JF. *Glycemia and peak incremental indices of six popular fruits in Taiwan: healthy and Type 2 diabetes subjects compared*. Journal of Clinical Biochemistry and Nutrition 49, 195–199 (2011). [doi:10.3164/jcbn.11-11](https://doi.org/10.3164/jcbn.11-11) | CC BY, Versionsnummer im [archivierten Lizenzhinweis](https://pmc.ncbi.nlm.nih.gov/articles/PMC3208016/#copyright-information) nicht angegeben | Ein Litschi-Mittelwert gesunder Teilnehmer aus Tabelle 3; eigene Zuordnung und Einschränkungen. Der archivierte Hinweis erlaubt ausdrücklich uneingeschränkte Nutzung, Verbreitung und Reproduktion mit Quellenangabe. |
| Visuthranukul C et al. *Glycemic index and glycemic load of common fruit juices in Thailand*. Journal of Health, Population and Nutrition 41, 5 (2022). [doi:10.1186/s41043-022-00284-z](https://doi.org/10.1186/s41043-022-00284-z) | [CC BY 4.0](https://creativecommons.org/licenses/by/4.0/); zusätzlicher CC0-Datenhinweis in der Publikation | Ein Florida-Orangensaft-Mittelwert aus Tabelle 2; eigene Näherungszuordnung mit sichtbarem Produkthinweis |

Die verwendeten Tabellenzeilen und archivierten Lizenzhinweise der vier wissenschaftlichen Quellen sind in `data/gi-evidence.json` dokumentiert. Download-Adressen und Prüfsummen stehen in `data/source-manifest.json`. Die detaillierte fachliche und lizenzbezogene Recherche steht in `docs/GI-RECHERCHE.md`. Diese Zusammenstellung ersetzt keine Prüfung weiterer künftig hinzugefügter Quellen.

## Gradle-Wrapper und Android-Bibliotheken

Der Gradle-Wrapper unter `gradle/wrapper/` und die Startskripte stammen aus [Gradle](https://github.com/gradle/gradle) und stehen unter Apache License 2.0. Der vollständige Lizenztext ist im Wrapper-JAR unter `META-INF/LICENSE` enthalten.

Die verwendeten Android-, Kotlin- und weiteren Bibliotheken werden von Gradle aus den in `settings.gradle.kts` festgelegten Paketquellen bezogen. Ihre Versionen stehen in den Gradle-Dateien; die Bibliotheksdateien und SDKs werden nicht als eigener Quellcode in dieses Repository kopiert. Für die spätere Veröffentlichung gelten zusätzlich die jeweiligen Lizenzpflichten der tatsächlich ausgelieferten Abhängigkeiten.
