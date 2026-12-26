# GI-Ergänzung und Prüfung des USDA-Downloads

Stand: 26. Dezember 2026. Ergebnis: **sieben zusätzliche GI-Richtwerte**, insgesamt **81 von 300** Einträgen mit GI und berechenbarer GL. Die bisherigen 74 Werte und alle Nährwerte bleiben erhalten. Nicht passende Rohformen erhalten keine GI-Werte der gegarten Form.

## Enthält der USDA-Download GI für alle Lebensmittel?

Nein. Im Verzeichnis `_sources/FoodData_Central_csv_2026-10-29` wurden `nutrient.csv`, `food_attribute_type.csv`, `food_component.csv` und `lab_method.csv` geprüft. Die **477 Definitionen in `nutrient.csv` enthalten keinen GI oder GL**. Die große Nährwerttabelle verweist über `nutrient_id` auf dieses Verzeichnis und stellt damit kein numerisches GI-Datenfeld bereit. Begriffe wie „LOW GLYCEMIC“ kommen in Produktbezeichnungen vor; sie sind keine Messwerte.

Das maschinenlesbare Ergebnis steht in [usda-gi-audit.json](../data/usda-gi-audit.json). Die heruntergeladenen Dateien wurden nicht geändert. Die App verwendet weiterhin die bestehenden, exakt referenzierten USDA-Nährwerte; die Prüfung des Gesamtdownloads ist kein Austausch dieser Werte.

## Übernommene Werte

Alle Zahlen verwenden Glukose als Referenz. Es werden berichtete Mittelwerte übernommen, keine neu gebildeten Durchschnittswerte über verschiedene Studien. Die GL wird aus dem GI, den USDA-Kohlenhydraten und der App-Portion neu berechnet.

| Lebensmittel | GI | Fundstelle | Einordnung |
| --- | ---: | --- | --- |
| Litschi, roh | 47,9 | Chen 2011, Tabelle 3, gesunde Teilnehmer | 20 gesunde Personen, 25 g Kohlenhydrate; Sorte/Herkunft nicht als identisch mit USDA belegt |
| Vollkornnudeln, gekocht | 54,3 | Camps 2021, Tabelle 4, Wholegrain Spaghetti, Mittelwert | Barilla-Vollkornspaghetti, 8 Minuten in Salzwasser gekocht; 30 Personen; übertragen auf generische USDA-Nudeln |
| Mehrkornbrot | 56 | Henry 2021, Tabelle 1, Zeile 59 | Zwölf Personen; malaysisches Produkt, abweichende Rezeptur möglich |
| Kartoffel, gebacken | 83 | Henry 2021, Tabelle 1, Zeile 587 | Zehn Personen; Sorte und Schalenverzehr nicht ausgewiesen; USDA enthält Schale |
| Süßkartoffel, gebacken | 90,9 | Henry 2021, Tabelle 1, Zeile 413 | Zehn Personen; koreanisches Produkt, Sorte/Backdauer nicht ausgewiesen |
| Hirse, gekocht | 64,4 | Henry 2021, Tabelle 1, Zeile 451 | Zehn Personen; Originalstudie zu Kolbenhirse; USDA nennt keine Art – übertragener Wert |
| Orangensaft | 51,3 | Visuthranukul 2022, Tabelle 2, Florida orange juice | Zwölf Personen; handelsüblicher 100-%-Saft mit Fruchtfleisch; nicht der konkrete rohe USDA-Saft, große Streuung |

Für Hirse und Orangensaft ist die Übertragbarkeit besonders eingeschränkt. Diese Werte werden in der App mit einem gut sichtbaren Hinweis auf die untersuchte Art beziehungsweise das untersuchte Produkt erklärt. Die Nährwert- und GI-Datensätze stammen nicht von derselben Laborprobe. Die Werte sind keine Vorhersage eines individuellen Blutzuckerverlaufs.

## Quellen und Veröffentlichung

- **Henry CJ, Quek RYC, Kaur B, Shyam S, Singh HKG (2021).** A glycaemic index compendium of non-western foods. *Nutrition & Diabetes* 11, 2. [Publikation und Lizenzhinweis](https://www.nature.com/articles/s41387-020-00145-w). **CC BY 4.0**. Die verwendeten Zeilen der Übersicht werden mit den ursprünglichen Studienreferenzen dokumentiert; nicht aus unklar lizenzierten Kopien der Originaltabellen übernommen.
- **Camps SG, Lim J, Koh MXN, Henry CJ (2021).** The Glycaemic and Insulinaemic Response of Pasta in Chinese and Indians Compared to Asian Carbohydrate Staples: Taking Spaghetti Back to Asia. *Nutrients* 13, 451. [Publikation](https://doi.org/10.3390/nu13020451). **CC BY 4.0**.
- **Chen YY, Wu PC, Weng SF, Liu JF (2011).** Glycemia and peak incremental indices of six popular fruits in Taiwan: healthy and Type 2 diabetes subjects compared. *Journal of Clinical Biochemistry and Nutrition* 49, 195–199. [Publikation](https://doi.org/10.3164/jcbn.11-11). **CC BY, Version im archivierten Hinweis nicht angegeben.** Die archivierte Lizenz gestattet ausdrücklich uneingeschränkte Nutzung, Verbreitung und Reproduktion mit Quellenangabe. Es wird keine Versionsnummer unterstellt; der tatsächliche Lizenzhinweis ist im Belegprotokoll erhalten.
- **Visuthranukul C et al. (2022).** Glycemic index and glycemic load of common fruit juices in Thailand. *Journal of Health, Population and Nutrition* 41, 5. [Publikation](https://doi.org/10.1186/s41043-022-00284-z). **CC BY 4.0**, zusätzlich CC0-Hinweis für bereitgestellte Daten, sofern nicht abweichend gekennzeichnet. Die App nennt weiterhin die Autoren und CC BY.

Die genannten Attribution-Lizenzen erlauben Weiterverwendung auch in einem kommerziell veröffentlichten Produkt unter Einhaltung der Bedingungen. Die App nennt Autoren, Titel, Quelle und Lizenz, verlinkt auf die Publikation und kennzeichnet die eigene Lebensmittelzuordnung und GL-Berechnung. Eine Empfehlung der App durch die Autoren wird nicht behauptet. Die Lizenz einer Publikation ist keine fachliche Validierung der Übertragung auf ein anderes Produkt und keine Play-Store-Freigabe.

[gi-evidence.json](../data/gi-evidence.json) enthält die tatsächlich geprüften Tabellenzeilen, Originalspalten und Lizenzhinweise. [source-manifest.json](../data/source-manifest.json) enthält Abrufadressen und Integritätsprüfsummen. [gi-additions.json](../data/gi-additions.json) dokumentiert jede Einzelzuordnung und Einschränkungen in beiden Sprachen.

## Weitere geprüfte Kandidaten

| Quelle/Kandidat | Ergebnis für diese Ergänzung |
| --- | --- |
| University of Sydney / International Tables | Öffentlich lesbar bedeutet keine allgemeine Freigabe zur Übernahme der Datenbank. Ohne passende Nutzungsfreigabe nicht als neue Importquelle verwendet. |
| University of Hawai‘i, *Human Nutrition 2e* | CC BY-NC-SA 4.0; damit keine passende Grundlage für eine uneingeschränkte kommerzielle Veröffentlichung. |
| FatTonic | Nur als Literaturhinweis verwendet. Die Website schließt fremde GI-Werte ausdrücklich von ihrer eigenen Datenlizenz aus; einzelne zitierte Studien haben NC-Lizenzen. Keine GI-Zahlen daraus importiert. |
| NCI-GI-Verweis / DHQ | Der Datenbankverweis führt zum DHQ-Datenbankkapitel. Die Methode beschreibt zugeordnete/gewichtete Werte für Befragungsgruppen; kein unmittelbar verwendbarer, passend lizenzierter Einzellebensmittel-Export gefunden. |
| GI-Schätzseiten | Quellen mit KI-Schätzungen oder pauschalen Gemüsewerten ohne geeigneten Studienbeleg nicht zum Auffüllen verwendet. |
| Pakistan-Studie „Glycemic index and Glycemic load values“ | Beschriebene 100-g-Testportionen und Kohlenhydratstandardisierung sind für diese Zuordnungen nicht ausreichend klar; keine Werte für Eier, Butter oder Gemüse übernommen. |
| Weitere Rezepte/Sorten in Henry 2021 | Mischgerichte, andere Arten und White-bread-/White-rice-Referenzen werden nicht automatisch auf unsere Lebensmittel übertragen oder still umgerechnet. |
| Frische Apfelsaftstudie 2024 | Kein verlässlicher Gleichsetzungsnachweis zum vorhandenen USDA-Konservensaft; methodische und tabellarische Unklarheiten. Kein Wert ergänzt. |

Für die verbleibenden **219** Einträge ist damit keine weitere hinreichend passende Zuordnung aus den geprüften, für diese Veröffentlichung geeigneten Quellen vorhanden. Viele betreffen kohlenhydratarme Lebensmittel, trockene Rohformen oder andere Rezepturen. Diese Einträge bleiben ausdrücklich ohne GI/GL; daraus wird kein Nullwert erzeugt.
