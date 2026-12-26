# Vorbereitung auf den Play Store

Der aktuelle Stand ist eine lokal installierbare Entwicklungsversion. Es ist noch nichts im Play Store veröffentlicht.

Vor dem ersten Upload sind der endgültige App-Name, die dauerhafte Application-ID, der Anbieter und dessen Kontaktangaben festzulegen. Die Application-ID eines bereits veröffentlichten Store-Eintrags lässt sich später nicht einfach ändern. Ein eigenes Play-Console-Konto, Release-Signierung und ein sicher gesicherter Upload-Schlüssel sind erforderlich. Es wurden weder ein Store-Konto noch Release-Schlüssel angelegt.

Die fachliche Prüfung der GI-Zuordnungen und der späteren Beschreibungstexte steht noch aus. Der Katalog verwendet eine Sekundärquelle mit ausdrücklich näherungsweisen Werten. Quellen, Lizenzen, Originalnotizen und Veränderungen sind in App und Repository dokumentiert. Die Quellenangaben müssen bei einer Veröffentlichung erhalten bleiben.

Für die Store-Einreichung sind unter anderem eine öffentliche Datenschutzerklärung, Angaben zur Datensicherheit, die Erklärung für Gesundheits-Apps, Store-Texte in Deutsch und Englisch und Screenshots vorzubereiten. Die App ist als allgemeines Lebensmittel-Nachschlagewerk gestaltet und enthält keinen individuellen Therapie- oder Dosierungsrechner. Ob weitere Anforderungen für den endgültigen Funktionsumfang gelten, ist vor Einreichung zu prüfen.

Aktuelle Anforderungen vor dem Upload direkt prüfen:

- [Google Play: Gesundheitsinhalte und Gesundheits-Apps](https://support.google.com/googleplay/android-developer/answer/14738291)
- [Google Play: Ziel-API-Anforderungen](https://support.google.com/googleplay/android-developer/answer/11926878)

Das Debug-APK ist zum Testen signiert und kein Release-Artefakt für den Store. `gradlew bundleRelease` erzeugt ein noch unsigniertes App Bundle. Die Veröffentlichung erfolgt erst nach endgültiger Konfiguration und einer ausdrücklichen Veröffentlichungsanweisung.
