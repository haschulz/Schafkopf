# Schafkopf: Umsetzungsplan

**Stand:** 22. Dezember 2026 (Schritt 2, 3 und 5 umgesetzt und committet; Abnahme auf dem Pixel offen; Schritt 4 nicht begonnen)
**Zweck:** Reviewbarer Plan und fortzuschreibende Quelle der Wahrheit für Status, Entscheidungen und Abnahmekriterien.

Der bisherige Plan mit allen Nachweisen bis zum 15. Dezember 2026 liegt unverändert unter [archiv/plan-bis-2026-12-19-genom-ansatz.md](archiv/plan-bis-2026-12-19-genom-ansatz.md).

## Stand in Kürze

- Die App läuft. Regeln, Abrechnung, Kartenbilder und der zweistufige Ansageablauf sind vorhanden.
- Das Kartenspiel der Bots folgt benannten Faustregeln (Schritt 2). Ob es damit brauchbar ist, hat noch niemand auf dem Pixel geprüft.
- Der genetische Ansatz ist aufgegeben. An seine Stelle treten Faustregeln, Buchführung, Schlussfolgern und Vorausrechnen.
- Das Fachwissen aus den Quellen und aus den früheren Chats liegt unter `doc/wissen/`.
- Unter `doc/szenarien/` liegen 47 Szenarien. Der Bot besteht alle 47 (23 Kartenspiel, 16 Ansage und Verhandlung, 8 Klopfen). Kein Szenario steht auf `frage`. Zehn davon sind am 21. Dezember aus den Quellen entstanden und vom Nutzer noch nicht durchgesehen.
- Die Kartenwahl läuft über benannte Regeln mit Katalogkennung; jede Begründung beginnt mit `[Kennung]`.
- Klopfen und Ansage der Bots folgen in der App den Mindestblättern aus `doc/wissen/` statt Genomschwellen, jetzt auch nach Sitzposition (Ausspieler oder nicht). In beiden Ansagerunden rechnet der Bot jedes Spiel, das diese Mindestblätter hergeben, auf 60 Verteilungen durch und hält Gewinnquote, Auszahlung und äußerste Fälle fest. Nach einem `Dad` vor ihm zählt ein Sauspiel nicht mehr. Ein Tout wird nur bei klarem Vorteil angesagt.
- Das Nachkarteln beurteilt jetzt auch die Ansage und zeigt, wie die Bots vor ihrer Ansage gerechnet haben.

## Nächste Schritte

Stand 22. Dezember 2026. Der Prototyp (Schritte 1 bis 5 abgenommen) braucht noch Schritt 4 und die Abnahme der Schritte 1, 2, 3 und 5.

1. **Nutzer:** den Fall „Wenz-Tout mit 68 % über einen stehenden Wenz“ entscheiden und die zehn neuen Ansage-, Verhandlungs- und Klopf-Szenarien durchsehen (Liste in Schritt 5, Teilschritt 5.5; beides unter „Offene Entscheidungen“). Das schließt Schritt 1 und klärt die letzte Regel in Schritt 5.
2. **Nutzer:** neue Version auf dem Pixel spielen (APK neu bauen und installieren); jede Beanstandung wird ein Szenario. Besonders prüfen: Der Mensch darf als Rufer jetzt die Ruffarbe anspielen; die Bots sagen seltener und nur noch nach Mindestblatt an; im Nachkarteln steht oben eine Karte zur Ansage; Dauer der Ansagerunde. Der Nutzer hat die Prüfung am 21. Dezember zurückgestellt; ohne sie sind die Schritte 2, 3 und 5 nicht abgenommen.
3. **Agent:** Schritt 4 (Buchführung je Sitz) beginnen. Er ist der einzige nicht begonnene Schritt des Prototyps und Voraussetzung für die Faustregeln mit Marke K und für Schritt 7.
4. **Agent:** Szenarien aus dem Buch von Wiesegger ausbauen (`~/Downloads/schafkopf_buch.pdf`); Lagen, die den Wissensstand prüfen, gehören zu Schritt 4.
5. **Agent, klein:** Stilhinweis der IDE in `BotAnsageTest` Zeile 90 beheben (`assertNotNull`).
6. **Nutzer:** das Protokoll der verlorenen Partie mit 24 Augen über „Teilen“ im Nachkarteln exportieren; es enthält jetzt auch das Urteil zur Ansage.

Unabhängig davon kann Schritt 6 (Ansage-Maske) vorgezogen werden.

## Ziel

Eine offlinefähige Android-App für Schafkopf mit bayerischem Blatt, deren Bots erkennbar Schafkopf spielen: Sie halten die festen Regeln ein, folgen bekannten Faustregeln, zählen mit, ziehen Schlüsse aus dem Spielverlauf, schätzen ihr Blatt vor der Ansage ein und können jede Ansage und jede Karte begründen.

## Richtungsentscheidung vom 19. Dezember 2026

Der genetische Algorithmus wird als Grundlage der Spielstärke aufgegeben. Die bisherigen Arbeitspakete zu Genom, Training und Kandidatenfreigabe sind gestrichen (Entscheidung des Nutzers).

Befund, der dazu geführt hat:

- Die Faustregeln stehen im Code, aber [SimpleBot.java](../../src/main/java/schafkopf/ai/SimpleBot.java) bewertet danach jede legale Karte mit Genomgewichten neu und kann den Regelvorschlag überstimmen.
- Am 18. Dezember 2026 mit dem Genom `role-composite-generation-5-2` aus `config/policy-genome.properties` nachgestellt:
  - Wenz-Solist am Ausspiel: Regelvorschlag Eichel-Unter, gespielt wird die Schellen-Sieben.
  - Verteidiger im Herz-Solo, Partner führt sicher mit der Gras-Sau: Regelvorschlag Schellen-Sau schmieren, gespielt wird die Herz-Neun, die dem Partner den Stich nimmt. Das tritt auch mit dem Basis-Genom auf.
- Die Buchführung in `GameMemory` kennt gefallene Karten, Augen und sicher freie Farben, aber kein Bild davon, wer welche Karte wahrscheinlich hält. Schlüsse aus Ansage und Verhalten zieht der Bot im Spiel nicht.
- Das Vorausrechnen für Kartenzüge (`DecisionAnalysis`) ist vorhanden, im Spielablauf der App aber nicht eingeschaltet. Die Ansage simuliert nur acht Verteilungen.

## Ansatz

| Schicht | Aufgabe | Lernt? |
| --- | --- | --- |
| Regeln | legale Züge, Stichgewinn, Abrechnung; fest und deterministisch | nein |
| Buchführung | je Sitz: wer hat welche Karte sicher, möglicherweise, sicher nicht; Augenstand und fehlende Augen | nein |
| Schlussfolgern | Ansage und Verhalten machen Verteilungen wahrscheinlicher oder unwahrscheinlicher | nein |
| Faustregeln | benannte Regeln je Spielart, Rolle, Position und Phase schlagen eine Karte samt Grund vor | nein |
| Vorausrechnen | Kandidatenkarten auf passenden Verteilungen ausspielen; letzte Stiche exakt | nein |
| Blatteinstufung | dieselbe Maschine vor der Ansage: Gewinnchance, Auszahlung, bester und schlechtester Fall | nein |
| Nachkarteln | je Entscheidung festhalten, welche Annahme falsch war | liefert Befunde |
| Spielerprofile | jeder Bot hat eigene Schwellen und Neigungen und weicht bei nahezu gleichwertigen Möglichkeiten leicht zufällig ab | nein |
| Regeln weiterentwickeln | neue Faustregeln als Kandidaten aufnehmen, am Szenarienkatalog prüfen, unbewährte abschalten | ja, über Szenarien |

Faustregeln werden nicht von gelernten Gewichten überstimmt. Von einer Faustregel weicht ein Bot nur ab, wenn das Vorausrechnen einen belegten Vorteil zeigt, und er protokolliert den Grund.

Maßstab für jede Änderung am Spiel der Bots ist der Szenarienkatalog unter `doc/szenarien/`: Blatt, Lage, erwartete Karte oder Ansage, Begründung.

## Wissensbasis

Das Fachwissen aus den vom Nutzer genannten Quellen liegt unter [doc/wissen/](../wissen/README.md):

- [regeln.md](../wissen/regeln.md): Regeln aus den Quellen, Abgleich mit Vertrag und Code
- [faustregeln.md](../wissen/faustregeln.md): Katalog mit Kennungen (G, RS, RG, AS, AW, AG) und Schlüssen (I)
- [blattbewertung.md](../wissen/blattbewertung.md): Mindestblätter für Klopfen und Ansage
- [wahrscheinlichkeiten.md](../wissen/wahrscheinlichkeiten.md): Verteilungszahlen, nachgerechnet
- [spielansage.md](../wissen/spielansage.md): Referenz-Maske und Ablauf der Ansage
- [nutzerwissen.md](../wissen/nutzerwissen.md): Faustregeln, Blatteinstufung und Wünsche des Nutzers aus den früheren Chats; geht den Quellen vor

## Regelvertrag

Regelbasis ist *Schafkopfschule e.V., Schafkopfregeln*, Stand April 2024. Die folgenden vom Nutzer bestätigten Projektregeln ergänzen sie. Die Tabelle ist unverändert aus dem bisherigen Plan übernommen; Ergänzungen vom 19. Dezember 2026 stehen darunter.

| Bereich | Verbindlicher Vertrag |
| --- | --- |
| Ansagefolge und Rang | Zwei getrennte Runden in Sitzfolge: In der ersten Intent-Runde sagt der erste interessierte Spieler `Dad`, weitere interessierte Spieler sagen `Auch`, alle anderen `Weiter`; dabei wird noch kein Vertrag festgelegt. In der anschließenden Vertragsrunde können Interessenten zunächst nur neutrale Kategorien sagen („Ich probiere Wenz“, „Ich probiere Solo-Tout“, „Ich probiere Farbwenz-Tout“). Erst nach Abschluss der Rundwahl wird der endgültige Vertrag inklusive Farbe und Tout konkret angesagt („Gut, dann spiele ich Herz-Solo-Tout!“). Rangfolge: Sauspiel < Farbwenz < Wenz < Farbsolo < Farbwenz-Tout < Wenz-Tout < Farbsolo-Tout < Sie. Nach dem höchsten gültigen Vertrag startet das Spiel. |
| Erlaubte Spiele | Für die Ansage sind Sauspiel, Farbwenz, Wenz und Farbsolo sowie ausschließlich Farbwenz-Tout, Wenz-Tout und Farbsolo-Tout freigegeben. `Sie` wird bei allen vier Obern und Untern automatisch angesagt und ohne Kartenspiel gewonnen. Keine zusätzlichen Spielarten oder Tout-Varianten ohne Freigabe. |
| Sitzfolge | Vorhand (links vom Geber) sagt zuerst an und spielt den ersten Stich aus. Rückhand hebt ab. |
| Klopfen | Projektregel, nicht in der PDF geregelt: nach vier Karten; jeder Spieler darf höchstens einmal klopfen. |
| Alle passen | PDF-Grundregel: zusammenwerfen und beim nächsten Geber neu geben. Projektoptionen: Stock oder Zusammenwerfen/neues Geben; Default ist Stock. Jeder STOCK erhöht ausschließlich den Stock-Zähler um eine Verdopplung; er bleibt bis zum nächsten gespielten Spiel erhalten und ist auf fünf Verdopplungen (Faktor 32) begrenzt. Danach erscheint „Max. Stock erreicht!“. ZAMMWERFEN erhöht den Zähler nicht und startet kein Spiel. Ramsch, Kreuzbock und Muss-Spiel werden dadurch nicht zu ausführbaren Folgen von „alle passen“. |
| Kontra / Retour | Je höchstens ein Kontra und ein Retour. Kontra darf vor der ersten Karte oder nach ihr, aber vor dem Ausspielen der zweiten Karte erfolgen. Ist nach zwei Karten der menschliche Spieler am Zug und nach Kontra berechtigt, erhält er zwei Sekunden für Re. |
| Tarif | Vereinbart sind 20 ct Sauspiel, 50 ct Einzelspiel (Solo/Wenz/Farbwenz) und 10 ct Grundeinheit für Schneider, Schwarz und Laufende; Laufende werden ganz gezählt. Mindestzahl: Rufspiel und Solo 3 Ober, Farbwenz 3 Unter, Wenz 2 Unter. Tout verdoppelt den Einzelspielpreis einschließlich Laufender; Schneider und Schwarz werden beim Tout nicht berechnet. Für Sie gilt (Solo-Grundtarif + acht Laufende) ×4, zusätzlich zum Einsatzfaktor: standardmäßig 5,20 € pro Gegner vor Einsatzfaktor. |
| Regionale Optionen | Abweichungen von der PDF-Basis nur als ausdrücklich benannte Einstellung. Für „alle passen“ sind ausschließlich Stock und Zusammenwerfen/neues Geben freigegeben; der Default ist Stock. |
| Optionsdarstellung | Alle Spiel- und No-Game-Optionen werden sichtbar und anklickbar angezeigt. Implementierte Optionen führen ihre Funktion aus; nicht implementierte Optionen zeigen ein Popup mit „Gibts noch ned!“ und verändern weder Spielzustand noch Vertrag. |

Ergänzungen vom 19. Dezember 2026 (Entscheidungen des Nutzers):

- **Schneider:** Die Gegenspieler sind mit 30 Augen schneiderfrei, die Spielerpartei erst mit 31. Das entspricht den Regeln der Schafkopfschule.
- **Ansage, Farbe zuletzt:** Verhandelt wird nur über die Spielhöhe. Wer überboten wird, darf höher gehen. Die Farbe wird erst mit der endgültigen Ansage genannt („Und, wie heißt's?“).
- **Ansage, zu niedrige Spiele:** Hat vor mir jemand `Dad` gesagt, ist „Sauspiel“ ausgegraut. In der Verhandlung sind alle Spiele ausgegraut, die das stehende Gebot nicht überbieten. „Gibts noch ned!“ gilt weiter für nicht umgesetzte Spielarten.
- **Doppeln:** Eine Münze am Sitz zeigt, dass dieser Spieler gedoppelt hat.
- **Bots:** Die Bots sollen sich unterscheiden und leicht zufällig abweichen, damit sie nicht berechenbar sind (Schritt 10).
- **Gras-Ober-Signal:** wird nicht weiterverfolgt.

## Bestand

Aus dem bisherigen Plan als abgeschlossen übernommen; Nachweise stehen im Archiv:

- **Regelvertrag eingefroren** (15. November 2026).
- **Ansage, Undo, Verdopplung, Wiederherstellung** (17. November 2026), abgeschlossen mit vom Nutzer akzeptierten Prüf-Ausnahmen. Auf dem Pixel nicht ausgeführt: Popups für „alle passen“, Countdown für Kontra und Re, Rückschau auf den eigenen gewonnenen letzten Stich.
- **Bayerisches Kartendesign** (17. November 2026): 32 Karten aus der Vorlage des Nutzers, Rechte in `CARD_ART_ATTRIBUTION.txt` dokumentiert.
- **Zwei-Phasen-Ansage und Sie** (15. Dezember 2026): im Kern umgesetzt und getestet. Ansage-Maske und Sie-Ablauf sind auf dem Pixel nicht abgenommen. `GameRecord.from` unterstützt eine Sie-Partie ohne Stiche nicht.

Stand am 21. Dezember 2026, Übergabe (Schritt 5, Teilschritte 5.4 und 5.5; hier endet die Sitzung):

- `mvn -q test`: 233 Tests, 0 Fehler, 0 übersprungen. Szenariobericht: 47 grün, 0 rot.
- JaCoCo (Plugin 0.8.13, offline): 5629 von 6968 Zeilen, 80,78 %. Das Plugin steht nicht in der `pom.xml`; Aufruf: `mvn -q -o org.jacoco:jacoco-maven-plugin:0.8.13:prepare-agent test org.jacoco:jacoco-maven-plugin:0.8.13:report`, Ergebnis in `target/site/jacoco/jacoco.csv`.
- `cd android-app && gradle testDebugUnitTest assembleDebug`: BUILD SUCCESSFUL, Debug-APK erzeugt. Nicht installiert, kein Touchtest.
- Neu: `GameBiddingAdvisorRoundsTest`. Geändert: `Blatteinstufung`, `GameBiddingAdvisor`, `GameSession`, `PostGameAnalyzer`, `SzenarienTest`, `BlatteinstufungTest`, `BotAnsageTest`, `ansage.txt` (acht neue Szenarien, Kopf neu), `klopfen.txt` (zwei neue Szenarien), `nutzerwissen.md`.
- Arbeitsverzeichnis: Der Nutzer hat alle Änderungen seit Schritt 2 am 21. Dezember 2026 um 23:17 als Commit `f0356af` auf `main` committet (35 Dateien). Geprüft am 22. Dezember: `git status --short` war leer, `main` laut lokalem Stand gleichauf mit `origin/main`; auf diesem Commit laufen 233 Tests ohne Fehler, 47 Szenarien grün. Android-Build und Abdeckung wurden am 22. Dezember nicht erneut ausgeführt.
- Die IDE meldet für `Blatteinstufung`, `GameBiddingAdvisor` und `BlatteinstufungTest` keine Befunde. Offen ist ein Stilhinweis in `BotAnsageTest` Zeile 90 (`assertNotNull` statt `assertTrue(... != null)`).
- Für die Weiterarbeit: Der Core muss mit Java 17 übersetzbar bleiben (die Android-App baut dieselben Quellen). `GameSessionTest` kann Bots nicht mehr über das Genom stillstellen; dafür Verteilungen wählen, in denen kein Bot ein vertretbares Spiel oder Klopf-Blatt hält. Ein Szenario mit `stand: offen`, das besteht, lässt `SzenarienTest` absichtlich fehlschlagen. Das Buch von Wiesegger liegt unter `~/Downloads/schafkopf_buch.pdf`; Text lässt sich auf diesem Mac nur über `osascript -l JavaScript` mit Quartz `PDFDocument` auslesen.

Stand am 21. Dezember 2026, nachts (Schritt 5, Teilschritt 5.3):

- `mvn -q test`: 217 Tests, 0 Fehler, 0 übersprungen. Szenariobericht: 37 grün, 0 rot.
- JaCoCo (Plugin 0.8.13, offline): 5579 von 6916 Zeilen, 80,67 %.
- `cd android-app && gradle testDebugUnitTest assembleDebug`: BUILD SUCCESSFUL, Debug-APK erzeugt. Nicht installiert, kein Touchtest.
- Geändert: `DecisionAnalysis`, `GameBiddingAdvisor`, `GameSession`, `MainActivity.kt`, `ReviewUi.kt`, `DecisionAnalysisTest` (zwei neue Tests), `BotAnsageTest` (ein neuer Test).

Stand am 21. Dezember 2026, spät (Entscheidungen des Nutzers zu AS4 und AW3 umgesetzt):

- `mvn -q test`: 214 Tests, 0 Fehler, 0 übersprungen. Szenariobericht: 37 grün, 0 rot.
- JaCoCo (Plugin 0.8.13, offline): 5525 von 6862 Zeilen, 80,52 %.
- `cd android-app && gradle testDebugUnitTest assembleDebug`: BUILD SUCCESSFUL, Debug-APK erzeugt. Nicht installiert, kein Touchtest.
- Geändert: `SimpleBot` (AS4, AW3), `RuleBookTest` (drei neue Tests), `kartenspiel.txt` (ein neues Szenario), `faustregeln.md`, `nutzerwissen.md`.

Stand am 21. Dezember 2026, abends (Schritt 5, Teilschritte 5.1 und 5.2):

- `mvn -q test`: 210 Tests, 0 Fehler, 0 übersprungen. Szenariobericht: 36 grün, 0 rot.
- JaCoCo (Plugin 0.8.13, offline): 5423 von 6723 Zeilen, 80,66 %.
- `cd android-app && gradle testDebugUnitTest assembleDebug`: BUILD SUCCESSFUL, Debug-APK erzeugt. Kein Gerät angeschlossen (`adb devices` leer): nicht installiert, kein Touchtest.
- Neu: `Blatteinstufung`, `BlatteinstufungTest`, `BotAnsageTest`, `TestKarten`. Geändert: `GameSession`, `GameBiddingAdvisor`, `PostGameAnalyzer`, `SchafkopfApp`, `SzenarienTest`, `PostGameAnalyzerTest`, `GameSessionTest` (zwei Verteilungen ausgetauscht, siehe Schritt 5), `MainActivity.kt`, `ReviewUi.kt`; in `ansage.txt` und `klopfen.txt` nur das Feld `stand` von sechs Szenarien.
- Die IDE meldet für `Blatteinstufung` und die neuen Tests keine Befunde. Die schon vorher vorhandenen Sonar-Hinweise in `PostGameAnalyzer` und `GameSession` und die IDE-Meldungen in `MainActivity.kt` (Zeilen 730 bis 734, der Gradle-Build übersetzt sie fehlerfrei) sind nicht bearbeitet.

Stand am 21. Dezember 2026:

- `mvn -q test`: 194 Tests, 0 Fehler, 6 übersprungen (die 6 offenen Ansage- und Klopf-Szenarien). Szenariobericht: 30 grün, 6 rot.
- `cd android-app && gradle testDebugUnitTest assembleDebug`: BUILD SUCCESSFUL, Debug-APK erzeugt. Nicht auf dem Pixel installiert, kein Touchtest.
- Geändert: `RuleBook`, `RuleSettings` (neu), `RufspielLeadStrategy`, `SimpleBot`, `RuleEngine` (Ruffarben-Verbot entfernt), `SchafkopfGame` (Schneider), `GameRecord`, `GameRecordParser` (Farbwenz-Tout); neue Tests `RuleBookTest`, `SchneiderGrenzeTest`, Ergänzung in `GameRecordParserTest`.
- Der Arbeitsbaum enthält weiterhin frühere Änderungen (siehe Stand 20. Dezember); sie wurden nicht zurückgesetzt.

Stand am 20. Dezember 2026:

- `mvn -q test` läuft fehlerfrei durch: 180 Tests, davon 10 Szenarien übersprungen, aber keine `frage`-Szenarien.
- `cd android-app && gradle testDebugUnitTest assembleDebug` läuft erfolgreich: 43 Gradle-Arbeitsaufgaben, keine Testfehler, Debug-APK erzeugt.
- Heute wurde kein APK auf dem Pixel installiert oder ein manueller Touchtest ausgeführt.
- Änderungen in diesem Teilschnitt: `RufspielLeadStrategy.java` ergänzt die Dillig-Heuristik für einen Gegenspieler, dessen Ruffarbe frei ist; `SimpleBotGenomePolicyTest.java` prüft, dass Genomgewichte die Faustregel-Empfehlung nicht überstimmen.
- Der Arbeitsbaum enthält weiterhin die vorhandenen Änderungen an `MainActivity.kt`, `WenzContract.java`, `GameBiddingRules.java`, `GameSession.java` und weiteren Testklassen. Diese Änderungen wurden nicht zurückgesetzt oder stillschweigend repariert.
- Der Nutzer meldete am 13. Dezember auf dem Pixel wiederholt „Schafkopf reagiert nicht“. Die Ursache ist nicht untersucht.

## Arbeitsregeln

1. Vor dem ersten Edit den Git-Status ansehen. Bestehende Änderungen und ungetrackte Dateien nie verwerfen.
2. Regelentscheidung, Strategieempfehlung und tatsächlichen Spielausgang getrennt dokumentieren. Eine verlorene Partie beweist keine falsche Entscheidung.
3. Feste Regeln sind deterministisch und getrennt von der Strategie. Bots wählen nur legale Aktionen.
4. Faustregeln sind benannte, einzeln testbare Vorschläge mit Verweis auf den Katalog. Tests prüfen die tatsächlich gespielte Karte, nicht Zwischenwerte.
5. Kein Schafkopf-Wissen erfinden. Konventionen stammen aus `doc/wissen/` oder aus einer Bestätigung des Nutzers; bei Unklarheit nachfragen.
6. Bots nutzen nur Informationen, die ihr Sitz zu diesem Zeitpunkt haben kann.
7. Nach jedem Arbeitspaket diesen Plan mit Status, Nachweisen, Grenzen und offenen Punkten fortschreiben. Nichts als abgeschlossen melden, nur weil Code geschrieben wurde.
8. Zeilenabdeckung über 80 % nach dem JaCoCo-Bericht. Ein serverseitiger SonarQube-Gate existiert nicht (Entscheidung des Nutzers vom 17. November 2026); die Diagnosen in der IDE müssen sauber sein.
9. Änderungen an Kartenlesbarkeit, Ansage, Geben, Animationen und Abrechnung werden auf dem angeschlossenen Pixel geprüft. Ein Emulator steht nicht zur Verfügung. Gespeicherte Spielstände auf dem Gerät bleiben erhalten.
10. Jede Rückmeldung des Nutzers zu einer Spielsituation wird ein Szenario unter `doc/szenarien/`. Ein Szenario wird nie abgeschwächt, damit ein Test besteht; die erwartete Karte ändert nur der Nutzer.

## Agent-Workflow

- `/plan-task` grenzt eine Anfrage auf ein Arbeitspaket ein und klärt offene Punkte.
- `/plan-review` prüft ein Arbeitspaket lesend vor der Umsetzung.
- `/plan-execute` setzt genau ein Arbeitspaket um, führt die Tests aus und trägt die Nachweise hier ein.
- `/plan-execution-review` prüft ein umgesetztes Paket, ohne zu ändern.
- Keine automatischen Commits, Branches, Worktrees, PRs oder Tickets.

## Arbeitspakete

Die Schritte sind in der Reihenfolge der Bearbeitung nummeriert. Schritt 6 (Ansage-Maske) hängt von keinem anderen ab und kann vorgezogen werden.

**Prototyp** heißt: Die Schritte 1 bis 5 sind abgenommen. Die Bots folgen dann erkennbar den Faustregeln, zählen mit und sagen nur vertretbare Spiele an.

### 1. Szenarienkatalog

- Szenarien liegen als Textdateien unter `doc/szenarien/`: [kartenspiel.txt](../szenarien/kartenspiel.txt), [ansage.txt](../szenarien/ansage.txt), [klopfen.txt](../szenarien/klopfen.txt). Der Nutzer kann sie selbst lesen, ändern und ergänzen; das Format steht am Kopf von `kartenspiel.txt`.
- Der Prüflauf `SzenarienTest` läuft mit `mvn -q test`. Er lässt den Bot der App jede Kartenlage auf 24 verschiedenen Verteilungen der fremden Karten spielen und schreibt `target/szenarien-bericht.txt` mit der gespielten Karte und der Begründung des Bots.
- Jedes Szenario trägt einen Stand: `gruen` (besteht; ein Rückfall lässt den Test fehlschlagen), `offen` (besteht noch nicht, wird übersprungen) oder `frage` (erwartete Karte nicht entschieden).
- Ausbau: weitere Lagen aus dem Buch von Wiesegger (siehe [nutzerwissen.md](../wissen/nutzerwissen.md)), aus den ausgeführten Kapiteln der Dillig-Leseprobe und aus den übrigen Faustregeln mit Marke S oder K. Lagen, die den Wissensstand prüfen, kommen mit Schritt 4.
- Ansage-Szenarien gibt es in zwei Arten (Format am Kopf von `ansage.txt`): `art: ansage` prüft die Meldung der ersten Runde, wahlweise mit `sitz` und `vor-mir: dad`; `art: verhandlung` prüft die zweite Runde gegen ein stehendes Gebot (`gebot`), erwartet wird ein Spiel oder `weg`. Ohne `sitz` muss die Erwartung an jedem Sitz halten, den die Lage zulässt. Klopf-Szenarien kennen ebenfalls `sitz`.
- Grenze: Ein Verhandlungs-Szenario stellt ein stehendes Gebot, aber keine ganze Ansagefolge mit mehreren Bietern nach.

**Abnahme:** Der Nutzer hat die Szenarien durchgesehen und jede erwartete Karte bestätigt oder korrigiert. Es gibt keine Szenarien mit Stand `frage` mehr.

**Status (21. Dezember 2026): Katalog angelegt, Nutzer hat die Erwartungen der ersten 37 Szenarien am 21. Dezember bestätigt.** 47 Szenarien. Der Bot besteht alle 47. Das Szenario `wenz-spieler-koenig-nach-durchgelassener-zehn` (Herz-König) hat der Nutzer am 21. Dezember ausdrücklich bestätigt. Die zehn Szenarien aus Teilschritt 5.5 stammen aus den Quellen, nicht aus Anmerkungen des Nutzers; er hat sie noch nicht durchgesehen. Ergebnis:

| Bereich | Szenarien | besteht | besteht nicht | Frage |
| --- | --- | --- | --- | --- |
| Kartenspiel | 23 | 23 | 0 | 0 |
| Ansage und Verhandlung | 16 | 16 | 0 | 0 |
| Klopfen | 8 | 8 | 0 | 0 |
| Summe | 47 | 47 | 0 | 0 |

Zum Szenario `wenz-spieler-zehn-vor-koenig` hat der Nutzer am 21. Dezember geklärt: „Alle Unter sind gefallen“ meint alle Unter, die dem Spieler fehlen. Sepp sticht mit dem Eichel-Unter, dabei fällt der Schellen-Unter; Gras- und Herz-Unter hält er selbst, also hat kein Gegner mehr Trumpf. So liest auch der Bot die Lage (Regel AW3). Szenario und Grundtext bleiben unverändert.

Seit 20. Dezember wurden die zwei letzten offenen Kartenspiel-Szenarien (AW3, AS4) grün. Die fünf Ansage- und das eine Klopf-Szenario sind seit Teilschritt 5.1 grün; geändert wurde in den Dateien nur ihr Feld `stand`. Das Feld `typ` wirkt derzeit nicht, weil sich die Bot-Typen bis Schritt 10 in der Ansage nicht unterscheiden.

### 2. Faustregeln entscheiden die Karte

- Die gespielte Karte ist der Vorschlag der Faustregeln. Die Neubewertung mit Genomgewichten in `SimpleBot.rankLegalMoves` entscheidet nicht mehr über die Karte.
- Die fehlenden und falschen Regeln aus den nicht bestandenen Kartenspiel-Szenarien werden ergänzt oder berichtigt.
- Jede Regel ist ein benannter Eintrag mit Kennung, Spielart, Rolle, Bedingung, Vorschlag, Rang und Begründungstext. Die Rangfolge konkurrierender Regeln steht lesbar an einer Stelle. Welche Regeln gelten und in welchem Rang, ist als Daten abgelegt, damit eine Regel hinzugefügt, abgeschaltet oder nur einem Bot gegeben werden kann, ohne den Ablauf umzubauen (Vorgabe des Nutzers vom 26. November und 19. Dezember 2026).
- Regeln mit Marke T oder ? aus [faustregeln.md](../wissen/faustregeln.md) werden nicht umgesetzt, solange der Nutzer sie nicht beschreibt.
- Vorhandene Tests, die den Einfluss des Genoms auf die Kartenwahl absichern, werden angepasst oder entfernt.
- Die Ansage bleibt in diesem Schritt unverändert; sie nutzt bis Schritt 5 weiter die Genomschwellen. Folge: Die drei Gegner-Policies ihrer Simulation unterscheiden sich nur über Genomgewichte und spielen danach gleich.

**Voraussetzung:** Durchsicht der Kartenspiel-Szenarien durch den Nutzer.

**Abnahme:** Alle Kartenspiel-Szenarien mit entschiedener Erwartung sind `gruen`. Die Begründung jedes Bot-Zugs nennt die Kennung der Regel. Core- und Android-Tests sowie der APK-Build laufen durch. Der Nutzer spielt einige Partien auf dem Pixel und meldet, ob die Bots die Grundlinien erkennbar einhalten; jede Beanstandung wird ein Szenario.

**Status (21. Dezember 2026): umgesetzt, Abnahme durch den Nutzer auf dem Pixel offen.**

Nachweis: Alle 22 Kartenspiel-Szenarien grün (`target/szenarien-bericht.txt`); `RuleBookTest` prüft Reihenfolge, Abschalten, eigene Reihenfolge, Kennung in jeder Begründung (48 Bot-Partien) sowie AW3, AS4 und RS5; Core 194 Tests ohne Fehler; Android-Build erfolgreich.

Umgesetzt:

- `RuleBook` und `RuleSettings`: Eine Regel hat Kennung, Beschreibung und Logik; die Reihenfolge steht an einer Stelle (Regelbuch). Ein Bot kann Regeln abschalten oder umordnen (`SimpleBot.withRules`), ohne den Ablauf zu ändern. Die Regelbücher: `RUFSPIEL_AUSSPIEL` (12 Regeln, in `RufspielLeadStrategy`), `AUSSPIEL_ALLEINSPIEL` (7 Regeln) und `ZUGEBEN_ALLEINSPIEL` (7 Regeln, beide in `SimpleBot`).
- Jede Begründung beginnt mit `[Kennung]`. Katalogkennungen: RS1, RS5, RS7, RS14, RG1, RG5, RG7, AS1, AS4, AW1, AW3, AG7, G7, N1, N3 bis N6, N8, N14. Interne Kennungen ohne Katalogeintrag: `Z0` (Zwangszug), `B0.Kleinste`, `B1.PartnerFrei`, `B4.Kleinste`, `B5.Stechen`, `B8.Freispielen`, `B.Bettel`, `B.Ramsch`.
- Neu: AW3 (Wenz-Spieler löst Zehn-König mit der Zehn auf, wenn kein Gegner mehr Trumpf hat), AS4 (Farbsolo-Spieler sticht in einer freien Farbe vor der letzten Position mit dem kleinsten Unter ein).
- Genomgewichte entscheiden die Karte nicht mehr; sie stehen nur noch als Diagnose in der Begründung.

Grenzen:

- Das Zugeben im Rufspiel (`chooseFollowMoveWithContext` und Hilfsmethoden) trägt Kennungen, aber seine Reihenfolge steht im Code, nicht im Regelbuch. Der Nutzer hat am 21. Dezember entschieden, dass das so bleibt.
- AS4 und AW3 folgen seit dem 21. Dezember den Entscheidungen des Nutzers. AS4 gilt nur bei der ersten freien Farbe des Solo-Spielers; kommt später noch eine, entscheiden die übrigen Regeln. AW3 wählt bei mehreren Zehn-König-Farben die mit den meisten Luschen bei den Gegnern und spielt den König sofort nach, wenn die Sau bei der Zehn wegbleibt (Dillig 4.16). Vorher zog der Bot in dieser Lage den Gras-Unter, obwohl kein Gegner mehr Trumpf hatte. Nachweis: Szenario `wenz-spieler-koenig-nach-durchgelassener-zehn` und drei Tests in `RuleBookTest`.
- Mehrere Katalogregeln mit Marke K oder V (zum Beispiel RS3, RS6, AS3, AG8) sind nicht umgesetzt.
- Die drei Gegner-Policies der Analyse unterscheiden sich nur über Genomgewichte und spielen deshalb gleich; die Ansage rechnet seit Teilschritt 5.3 nur noch mit einer.
- Auf dem Pixel nicht gespielt.

- **Schneider (entschieden):** Die Gegenspieler sind mit 30 Augen schneiderfrei. Der Code wertet 90:30 derzeit als Schneider (`SchafkopfGame`, `defenderPoints <= 30`). Korrektur mit Tests für 90:30, 91:29, 30:90 und 31:89.
- **Rufer und Ruffarbe (entschieden am 19. Dezember 2026):** „Spieler sucht nicht“ ist eine Faustregel (N2), kein Verbot. `RuleEngine` verbietet dem Rufer heute, die Ruffarbe anzuspielen, solange die Sau nicht gefallen ist und er weniger als drei Karten der Farbe hält. Das Verbot wird entfernt; der Mensch darf die Ruffarbe dann anspielen. Der Bot hat dafür bisher keine eigene Regel und verlässt sich auf das Verbot. Deshalb wird es erst entfernt, wenn N2 in Schritt 2 als Faustregel im Bot steht; das Szenario `sauspiel-spieler-sucht-nicht` sichert das ab.
- **Farbwenz-Tout im Nachspielen:** `GameRecord.ContractSpec.bind` baut einen Farbwenz immer ohne Tout. Beim Lesen des Codes festgestellt, nicht durch einen Test belegt.

**Abnahme:** Tests für die genannten Fälle; Core- und Android-Tests laufen durch.

**Status (21. Dezember 2026): umgesetzt und getestet.** Nicht auf dem Pixel geprüft.

- Schneider: `SchafkopfGame` wertet nur noch `defenderPoints < 30` bei Spielergewinn als Schneider; Gegenspieler-Schneider bleibt bei höchstens 30 Augen. `SchneiderGrenzeTest` deckt 91:29, 90:30, 30:90 und 31:89 ab.
- Ruffarbe: Das Verbot im `RuleEngine` ist entfernt (der Mensch darf anspielen). Der Bot hält RS5/N2 über `RufspielLeadStrategy` ein und behandelt Ruffarben-Anspiel mit drei oder mehr Karten der Farbe wie bisher (Verhalten unverändert). Test: `RuleBookTest`, Szenario `sauspiel-spieler-sucht-nicht` bleibt grün. Das Ausspiel des Gerufenen mit Sau („Davonlaufen“) ist unverändert.
- Farbwenz-Tout: `GameRecord.ContractSpec.bind` und `GameRecordParser` behalten Tout; Test in `GameRecordParserTest` (Aufzeichnen, Schreiben, Lesen).

### 4. Buchführung je Sitz

- Ein Wissensmodell je Beobachter: für jede der 32 Karten „gespielt“, „eigene Hand“, „sicher bei Sitz X“ oder die Menge der Sitze, die sie noch halten können.
- Harte Schlüsse: nicht bedient heißt frei (I1); der Rufer hat die Ruf-Sau nicht, aber eine Karte der Ruffarbe (I2); Schluss aus dem Anspiel der Ruffarbe (I6); Abzählen, wenn einem Sitz nur noch so viele mögliche Karten bleiben, wie er halten muss.
- Augenstand je Spieler und Partei, auch bei noch unbekanntem Partner; noch ausstehende Augen; fehlende Augen bis 61 und bis schneiderfrei.
- Eine einzige Quelle für Bot, Verteilungsziehung und Nachkarteln. Heute führen `GameMemory` und `BeliefSampler` die freien Farben getrennt.

**Abnahme:** Szenariotests, die nach einer vorgegebenen Kartenfolge den genauen Wissensstand prüfen, darunter eine Lage vor dem letzten Stich, in der alle Hände feststehen, und die Lagen N13 bis N16 aus [nutzerwissen.md](../wissen/nutzerwissen.md). Über viele zufällige Partien schließt das Modell nie eine tatsächlich gehaltene Karte aus.

**Status:** offen.

### 5. Blatteinstufung: Klopfen und Spielansage

- Leitfrage des Nutzers: nicht „wie viele Augen mache ich“, sondern „wie viele Stiche und Augen kann der Gegner machen“.
- Jeden zulässigen Vertrag auf vielen passenden Verteilungen mit den Faustregel-Bots ausspielen. Ergebnis je Vertrag: Gewinnwahrscheinlichkeit, erwartete Auszahlung nach Projekttarif einschließlich Klopfern und Stock, erwartete und höchste Augen und Stiche der Gegner, bester und schlechtester Fall.
- Sitzposition und bereits gefallene Ansagen gehen ein.
- Die Mindestblätter aus [blattbewertung.md](../wissen/blattbewertung.md) und die Aussagen des Nutzers in [nutzerwissen.md](../wissen/nutzerwissen.md) sind Szenarien und Plausibilitätsgrenzen, zum Beispiel kein Solo ohne Ober.
- Klopfen nach den Tabellen für vier Karten.
- Die Ansage-Szenarien werden um die Verhandlung der zweiten Runde erweitert.
- Die Genomschwellen in der Ansage entfallen.

**Abnahme:** Alle Ansage- und Klopf-Szenarien sind `gruen`, darunter Hans' Blatt vom 17. November. Der Bericht je Ansage enthält die genannten Zahlen samt Unsicherheit. Erwartung und tatsächlicher Ausgang werden getrennt ausgewiesen.

**Status (21. Dezember 2026): umgesetzt und getestet, nicht abgenommen.** Fünf Teilschritte sind fertig. Auf dem Pixel ist nichts davon geprüft; die Rechenzeit dort ist nicht gemessen. Stand nach Teilschritt 5.5: 233 Core-Tests, kein Fehler, keiner übersprungen; 47 von 47 Szenarien grün; Zeilenabdeckung 80,78 % (5629 von 6968, JaCoCo); Android `testDebugUnitTest assembleDebug` erfolgreich.

Teilschritt 5.1, Mindestblätter als Grenze der Ansage:

- `Blatteinstufung` setzt die Tabellen aus [blattbewertung.md](../wissen/blattbewertung.md) um: Klopfen (SL 2), Sauspiel (SL 3, Sperre DI 1.6, Ruffarbe SL 3/DI 1.3), Farbsolo (SL 7), Wenz (SL 5, mit einem oder keinem Unter SG 1), Farbwenz (SL). Dazu gilt die Aussage des Nutzers: kein Solo ohne Ober (`N-Blatteinstufung`), unabhängig von der Trumpffarbe. Jedes Urteil nennt Kennung und Grund.
- In der App (`GameSession`): Klopfen und die Meldung der ersten Runde folgen diesen Urteilen. In der zweiten Runde rechnet `recommendWithAnalysis` nur noch Spiele durch, die das Mindestblatt hergibt; ein Sauspiel nur auf die Farbe nach SL 3. Sind mehrere Spielarten vertretbar, meldet sich der Bot mit der höchsten im Sinn (Solo vor Wenz vor Farbwenz vor Sauspiel; Wenz vor Farbwenz deckt sich mit DI 4.14).
- Nachweis: 36 von 36 Szenarien grün (`target/szenarien-bericht.txt`, mit Kennung und Grund je Ansage). `BlatteinstufungTest` (11 Tests) prüft die Tabellenzeilen an Beispielblättern, die sie erfüllen oder knapp verfehlen. `BotAnsageTest` (3 Tests) prüft die Aktion in der App: Der Bot mit Hans' Blatt sagt `Weiter`; mit drei Fehl-Sauen klopft er; mit sechs Trümpfen ohne laufende Ober endet er im Eichel-Sauspiel, nicht im Solo.
- Angepasst: `GameSessionTest` stellte Bots bisher über Genomschwellen still. Zwei Tests (`farbwenzIsOfferedAndTheFirstCallIsSpiele`, `humanKlopfenDoublesTheStakeAndSurvivesRestore`) nutzen jetzt Verteilungen, in denen kein Bot ein vertretbares Spiel beziehungsweise kein Klopf-Blatt hält. In der ersten alten Verteilung hielt ein Bot ein Gras-Solo mit sieben Trümpfen und sagte es zu Recht an.

Teilschritt 5.2, Nachkarteln der Ansage:

- `PostGameAnalyzer.reviewBid` beurteilt die gespielte Ansage: Urteil nach Mindestblatt mit Kennung, die mit diesem Blatt vertretbaren Spiele, Erwartung aus Verteilungen, die nur das Blatt des Spielers kennen (Gewinnquote mit 95-%-Bereich, Augen und Stiche der Gegner im Mittel und im äußersten Fall), getrennt davon der tatsächliche Ausgang, dazu was die anderen drei Blätter hergegeben hätten. Eine verlorene Partie wird nur dann der Blatteinstufung zugeschrieben, wenn das Mindestblatt die Ansage nicht hergab.
- Sichtbar in der App als Karte „Ansage“ oben im Nachkarteln und im Text hinter „Teilen“, außerdem in den Kommandos `nachkarteln` und `nachkarteln-datei`.
- Nachweis: zwei neue Tests in `PostGameAnalyzerTest` (Hans' Blatt als Eichel-Solo; ein vertretbares Herz-Solo).
- Hans' Blatt vom 17. November als Eichel-Solo, 500 Verteilungen, übrige Hände der Beispielpartie zufällig: Urteil „nicht vertretbar, [SL 7] vier Trümpfe“, vertretbar wäre nur `Weiter`; Gewinn 0 % (95-%-Bereich 0 bis 1 %); Gegner im Mittel 101 Augen, mindestens 63, höchstens 115; im Mittel 6,2 Stiche, höchstens 7. Die vom Nutzer genannten 117 Augen kamen in dieser Stichprobe nicht vor. Die echte Partie liegt nicht als Aufzeichnung vor.

Teilschritt 5.3, Vorausrechnen der Ansage:

- In der zweiten Runde spielt der Bot jedes vertretbare Spiel auf 60 Verteilungen aus, die nur sein eigenes Blatt kennen (vorher acht). Je Spiel hält er fest: Gewinnquote mit 95-%-Bereich, mittlere Auszahlung mit Standardfehler, schlechtester und bester Fall, Augen und Stiche der Gegner im Mittel und im Höchstfall. Die Auszahlung rechnet mit dem Einsatzfaktor aus Klopfern und Stock. Gewählt wird wie bisher das Spiel mit der höchsten mittleren Auszahlung, sonst `Weiter`.
- Korrigiert: Das Vorausrechnen zählte die Auszahlung eines Sauspiels doppelt (zwei Gegner mal Tarif). Jetzt zahlt im Spiel zwei gegen zwei jeder Verlierer einmal, wie in der Abrechnung der Partie. Dadurch war das Sauspiel gegenüber Solo und Wenz zu hoch bewertet.
- Gemessen an 31 Blättern aus 40 Verteilungen: Die drei Gegner-Policies liefern in jedem Fall dieselben Zahlen. Die Ansage rechnet deshalb mit einer; das spart zwei Drittel der Rechenzeit.
- Jeder Bot führt ein Ansageprotokoll (`GameSession.bidReports`): Meldung der ersten Runde mit Kennung und Grund, dann die Rechnung der zweiten Runde. Es übersteht Speichern und Wiederherstellen. Es verrät fremde Blätter und erscheint deshalb nur nach der Partie: im Nachkarteln unter der Karte „Ansage“ und im Text hinter „Teilen“.
- Nachweis: `DecisionAnalysisTest` (äußerste Fälle, Berichtstext, eine Policy gleich dem Pool; Sauspiel-Auszahlung gleich dem Tarif der gespielten Partie), `BotAnsageTest` (Protokoll mit Grund und Zahlen, Wiederherstellung).
- Beispiel, Bot mit sechs Trümpfen ohne laufende Ober, Einsatzfaktor 2: „Sauspiel auf die Eichel-Sau: Gewinn 88 % (95-%-Bereich 80–97 %); Auszahlung Ø +51 ct (Standardfehler 6 ct), schlechtester Fall −40 ct, bester +180 ct; Gegner Ø 39 Augen, höchstens 84; Ø 2,8 Stiche, höchstens 5.“ Vor der Korrektur standen dort +101, −80 und +360 ct.
- Rechenzeit auf dem Mac: rund 7 ms je Spiel bei 24 Verteilungen; die ganze Ansagerunde des Beispiels 0,2 Sekunden. Auf dem Pixel nicht gemessen; die Runde läuft dort wie bisher im Hintergrund hinter der Anzeige „Ansagerunde läuft …“.

Teilschritt 5.4, Sitzposition und gefallene Ansagen:

- Sitzposition: `Blatteinstufung` unterscheidet jetzt Ausspieler und übrige Sitze, wo SL 2 und SL 5 das tun. Wenz mit zwei Untern ohne Eichel-Unter: am Ausspiel reichen drei Sauen, sonst alle vier. Wenz mit einem Unter und drei Sauen: am Ausspiel ein beliebiger Unter, sonst der Eichel-Unter. Klopfen auf einen Wenz: am Ausspiel ein Unter und zwei Sauen, sonst Eichel-Unter und zwei Sauen. Das Nachkarteln der Ansage rechnet mit dem Sitz des Spielers. Aufrufe ohne Sitz liefern weiter die Fassung, die an jedem Sitz hält.
- Gefallene Ansagen: Hat vor dem Bot schon jemand `Dad` gesagt, zählt ein Sauspiel für ihn nicht mehr ([spielansage.md](../wissen/spielansage.md), Ablauf 2); er meldet sich nur mit einem höheren Spiel. In der zweiten Runde kommen nur Spiele in Frage, die das stehende Gebot überbieten (`GameBiddingRules`).
- Erste Runde wie zweite: Der Bot sagt `Dad`, wenn das Mindestblatt ein Spiel hergibt und das Vorausrechnen dafür eine mittlere Auszahlung über null zeigt. Vorher entschied in der ersten Runde das Mindestblatt allein, und ein Bot konnte `Dad` sagen und in der zweiten Runde ohne Gegengebot weggehen.
- Korrigiert: Das Vorausrechnen der zweiten Runde nutzte das stehende Gebot samt der noch geheimen Farbe des Bieters. Jetzt geht davon nichts mehr ein; `Weiter` zählt mit 0 ct.
- Tout (Entscheidung des Nutzers vom 21. Dezember, „nur bei klarem Vorteil“): Ein Tout wird nur angesagt, wenn seine mittlere Auszahlung abzüglich zweier Standardfehler über der besten Möglichkeit ohne Tout liegt, `Weiter` eingeschlossen. Vorher genügte die höhere mittlere Auszahlung; der Bot sagte Tout bei Gewinnquoten von 53 bis 88 % an.
- Nachweis: `BlatteinstufungTest.theLeaderMayBidAWenzAndKlopfenWithLessSL2SL5`; `GameBiddingAdvisorRoundsTest` (4 Tests: nach `Dad` kein Sauspiel, aber ein Solo; die Farbe des stehenden Gebots ändert die Zahlen nicht; Solo statt Solo-Tout bei unklarem Vorteil; klarer Wenz-Tout wird angesagt); `BotAnsageTest.aBotThatSaysDadPlaysUnlessItIsOutbid` (40 Verteilungen: jeder Bot, der `Dad` sagt, kommt zu einem Spiel, wenn der Mensch passt).

Teilschritt 5.5, Szenarien für Sitz, gefallene Ansagen und die zweite Runde:

- `SzenarienTest` ruft für Ansage und Verhandlung dieselben Methoden wie die App (`GameBiddingAdvisor.firstRound`, `secondRound`) und schreibt je Sitz Ansage, Gewinnquote und mittlere Auszahlung in den Bericht.
- Zehn neue Szenarien, alle grün, alle aus den Quellen abgeleitet und vom Nutzer noch nicht durchgesehen:
  - `ansage-nach-dad-zaehlt-kein-sauspiel`, `ansage-nach-dad-sagt-das-solo-auch` (spielansage.md, Ablauf 2)
  - `ansage-wenz-mit-zwei-untern-am-ausspiel`, `ansage-wenz-mit-zwei-untern-nicht-in-der-mitte` (SL 5)
  - `verhandlung-solo-ueberbietet-sauspiel`, `verhandlung-wenz-ueberbietet-farbwenz`, `verhandlung-farbwenz-geht-weg-wenn-ein-wenz-steht` (Rangfolge der Spiele)
  - `verhandlung-kein-solo-ohne-ober-auch-wenn-ein-wenz-steht` (`N-Blatteinstufung`)
  - `klopfen-unter-und-zwei-sauen-am-ausspiel`, `klopfen-unter-und-zwei-sauen-in-der-mitte` (SL 2)
- Befund aus dem Bericht, nicht entschieden: In `verhandlung-kein-solo-ohne-ober-auch-wenn-ein-wenz-steht` hält der Bot drei Unter und sieben Gras-Karten. Steht ein Wenz, bleibt ihm als höheres Spiel nur der Wenz-Tout. An Sitz 3 sagt er ihn an (Gewinn 68 %, Ø +176 ct), an Sitz 2 und 4 geht er weg. Das Szenario verlangt nur „kein Solo“ und besteht. Die Tout-Regel greift hier, weil ohne Tout nur `Weiter` mit 0 ct zur Wahl steht; siehe „Offene Entscheidungen“.

Grenzen:

- 60 Verteilungen lassen bei einer Gewinnquote um 50 % einen 95-%-Bereich von rund ±13 Prozentpunkten. Die Verteilungen spielt der vorhandene Bot aus; die Zahlen sind nur so gut wie sein Kartenspiel.
- Der Bot wählt nach mittlerer Auszahlung. Größere Vorsicht bei hohem Einsatz ist nach der Entscheidung des Nutzers vom 21. Dezember der Unterschied zwischen Zocker und Bremser und kommt mit den Profilen in Schritt 10.
- Aus den Meldungen der anderen (`Dad`, `Weiter`, Klopfen, Höhe des stehenden Gebots) zieht der Bot keine Schlüsse auf deren Blätter; das ist Schritt 7. Unter einem stehenden Gebot zählt `Weiter` mit 0 ct, obwohl der Bot dann als Gegenspieler gewinnen oder verlieren kann.
- Die Bots bieten in der zweiten Runde einmal. Wird ein Bot überboten, geht er nicht nachträglich höher.
- SG 10, DI 4.7, DI 1.7 und DI 1.8 sind nicht umgesetzt. Die Gleichwertigkeit aus DI 1.1 („vier, aber hohe Trümpfe“) ist ohne Auslegung nicht prüfbar. Die SG-Tabellen dienen nur beim Wenz mit einem oder keinem Unter.
- Die Bot-Typen Maurer, Solide und Zocker sagen gleich an. Vorher verschob der Typ die Schwelle für das Sauspiel. Der Nutzer hat am 21. Dezember entschieden, dass das bis Schritt 10 so bleibt.
- Für Tout nennen die Quellen kein Mindestblatt. Ein Tout setzt voraus, dass das Spiel ohne Tout vertretbar ist, und wird sonst nur über das Vorausrechnen gewählt (Teilschritt 5.4).
- Die Genom-Wege `GameBiddingAdvisor.recommend`, `BiddingAdvisor.shouldKlopfen` und `evaluatePlayer` bestehen weiter für Turnier- und Kalibrierwerkzeuge und für das Konsolentraining (`InteractiveTrainingGame`); die App ruft sie nicht mehr auf. Entfernt werden sie in Schritt 12.
- Das Nachkarteln kennt die Ansagefolge nicht (wer `Dad`, `Auch`, `Weiter` sagte, wer klopfte), weil `GameRecord` sie nicht speichert. Eine erwartete Auszahlung weist es nicht aus. Die Verteilungen spielt der vorhandene Bot aus.

Offen in Schritt 5: Rechenzeit und Prüfung auf dem Pixel; Durchsicht der zehn neuen Szenarien durch den Nutzer; die Entscheidung zum Tout über ein stehendes Gebot.

### 6. Ansage-Maske nach Referenz

- Maske und Ablauf nach [spielansage.md](../wissen/spielansage.md): Kopfzeile, schmaler Schaltflächenstapel in der Tischmitte, „Tout“ als eigenes Feld neben Farbwenz, Wenz und Solo, Sprechblasen an den Sitzen.
- Nach außen erscheint in der ersten Runde nur `Dad`, `Auch` oder `Weiter`, in der Verhandlung nur die Spielhöhe und die Farbe erst mit der endgültigen Ansage.
- Zu niedrige Spiele sind ausgegraut. Eine Münze am Sitz zeigt, wer gedoppelt hat.
- Keine Übernahme fremder Grafiken; die Referenz gibt nur Anordnung und Bedienung vor.

**Abnahme:** Vergleich auf dem Pixel mit den beiden Referenzbildern durch den Nutzer; Tests für die erste Runde, die Verhandlung mit Höhergehen und die endgültige Ansage; Wiederherstellung nach Unterbrechung in jeder Ansagephase.

**Status:** offen. Die Fragen zur Ansage sind beantwortet; die sofortige, nur für mich sichtbare Farbwahl ist bestätigt.

### 7. Schlussfolgern aus Ansage und Spielverhalten

- Die als Hinweis oder Vorannahme markierten Schlüsse I3–I5 und I7–I15 aus [faustregeln.md](../wissen/faustregeln.md) gewichten mögliche Verteilungen. Harte Schlüsse aus Schritt 4 werden dadurch nie verletzt.
- Im Rufspiel wird der vermutete Partner geführt, bevor die Ruf-Sau fällt.
- Annahmen bleiben korrigierbar: Passt eine spätere Karte nicht zur Vermutung, wird sie zurückgenommen.

**Abnahme:** Szenarien, in denen eine Beobachtung die Einschätzung nachweislich verschiebt, zum Beispiel „Mitspieler schmiert nicht“ oder „Nichtspieler spielt früh Trumpf“. Die tatsächliche Verteilung bleibt in zufälligen Partien immer möglich.

**Status:** offen.

### 8. Vorausrechnen im Kartenspiel und exaktes Endspiel

- Für die Kandidatenkarten Verteilungen ziehen, die zu Schritt 4 passen und nach Schritt 7 gewichtet sind, und mit den Faustregel-Bots zu Ende spielen.
- Auswahl zuerst nach Gewinnwahrscheinlichkeit, dann nach erwarteter Auszahlung. Liegt der Unterschied im Rauschen, gilt die Faustregel.
- Sind nur noch wenige Verteilungen möglich, werden sie vollständig durchgerechnet.
- Rechenzeit je Zug auf dem Pixel messen und ein Zeitbudget festlegen.

**Abnahme:** Endspielszenarien mit erzwingbarem Gewinn werden gefunden. Die gemessene Rechenzeit auf dem Pixel ist dokumentiert. Alle Szenarien bleiben `gruen`.

**Status:** offen.

### 9. Nachkarteln, Gedankenblase und Rückmeldung

- Je Ansage- und Kartenentscheidung aller Sitze ein Datensatz: Stand, Wissensstand, legale Möglichkeiten, Wahl, Kennung der Regel oder Zahlen des Vorausrechnens.
- Schlüssel im Protokoll enthalten Vertrag und Trumpffarbe; heute überschreiben sich die vier Solo-Farben gegenseitig.
- Partie und Protokoll überstehen einen Neustart und lassen sich offline als Textdatei teilen; Aufbewahrung begrenzt, mit Löschmöglichkeit.
- Gedankenblase: Der Bot zeigt kurz, warum er diese Karte spielt; auf Wunsch wartet das Spiel auf ein Antippen.
- Rückmeldung: Der Nutzer kann zu einer Entscheidung einen kurzen Kommentar eingeben. Kommentar und Spielstand werden zusammen exportiert und in der nächsten Entwicklungssitzung zu einem Szenario.
- Nachkarteln mit offenen Karten (der allwissende Beobachter) ordnet jeden Fehlgriff einer Ursache zu: Blatteinstufung, Faustregel, Schlussfolgerung oder ungünstige Verteilung. Es sucht den Knackpunkt der Partie, nicht nur eine einzelne bessere Karte.
- Tatsächliche Entscheidungsgrundlage und nachträgliche Erklärung bleiben getrennt gekennzeichnet. Das Motiv menschlicher Züge gilt als unbekannt, solange kein Kommentar vorliegt.
- Sie-Partien ohne Stiche werden unterstützt.

**Abnahme:** Eine vollständige Partie erzeugt je Entscheidung genau einen Datensatz, der Neustart und Export übersteht. Tests belegen die Ursachenzuordnung an vorgegebenen Partien. Gedankenblase und Kommentar sind auf dem Pixel geprüft.

**Status:** offen. Vorgezogen am 21. Dezember 2026: Das Nachkarteln beurteilt die gespielte Ansage und ordnet eine verlorene Partie der Blatteinstufung zu, wenn das Mindestblatt die Ansage nicht hergab (Schritt 5, Teilschritt 5.2).

### 10. Unterschiedliche Bots

- Jeder Bot hat ein eigenes Profil: Schwellen für Klopfen und Ansage von vorsichtig bis mutig, Neigung zu Kontra, zum Untertreiben (N5) und zum Schmieren auf Verdacht; später auch eine eigene Rangfolge der Faustregeln.
- Kleine Zufallsabweichung nur zwischen Möglichkeiten, die nach Faustregel oder Vorausrechnen nahezu gleich gut sind. Legalität, sichere Schlüsse und klar beste Karten werden nie ausgewürfelt.
- Der Zufall ist über einen Startwert wiederholbar. Szenarien laufen ohne Zufall.
- Vorhanden ist die Einteilung Maurer, Solide und Zocker in `Personality`; seit Schritt 5 wirkt sie in der App nicht mehr auf die Ansage.
- Vorsicht bei hohem Einsatz (viele Klopfer, hoher Stock) gehört hierher: Nach der Aussage des Nutzers vom 21. Dezember ist sie „genau der Unterschied zwischen Zocker und Bremser“. Eine allgemeine Schwelle für alle Bots gibt es deshalb nicht.

**Abnahme:** Die Szenarien bleiben für jedes Profil `gruen`, soweit sie nicht ausdrücklich vom Profil abhängen. Über viele Partien unterscheiden sich die Profile messbar in Klopf- und Ansagehäufigkeit. Der Nutzer bestätigt den Eindruck am Pixel.

**Status:** offen, nach Schritt 5.

### 11. Regeln weiterentwickeln

- **Weg A, sicher machbar:** Eine Rückmeldung des Nutzers, ein exportiertes Protokoll oder ein Befund des Nachkartelns wird ein Szenario. Der Agent formuliert dazu einen Regel-Kandidaten mit Kennung. Der Kandidat wird am ganzen Katalog geprüft und nach Freigabe aufgenommen. Regeln, die sich nicht bewähren, werden abgeschaltet.
- **Weg B, Versuch mit offenem Ausgang:** Das Nachkarteln sammelt über viele Bot-Partien Lagen, in denen eine andere Karte auf den passenden Verteilungen klar besser war. Ähnliche Lagen werden zusammengefasst und als Regel-Kandidat vorgeschlagen. Das geht nur für Regeln, die sich mit den vorhandenen Lage-Merkmalen ausdrücken lassen.
- Kein Kandidat wird ohne Katalogprüfung und Freigabe des Nutzers wirksam.
- Die App bleibt offline; auf dem Gerät läuft kein Sprachmodell. Regelvorschläge des Agenten entstehen in Entwicklungssitzungen.
- Wenige benannte Schwellen werden am Katalog und an gepaarten Partien eingestellt. Kein genetisches Verfahren.

**Abnahme:** Mindestens eine Regel ist auf Weg A vom Kommentar bis zum bestandenen Szenario gegangen. Für Weg B liegt ein Bericht vor, ob brauchbare Kandidaten entstehen.

**Status:** offen. Weg A ist ab Schritt 2 nutzbar; der Kommentar aus der App kommt mit Schritt 9.

### 12. Genom-Code und -Dateien entfernen

- Nach Schritt 2 und 5 nutzt das Spiel das Genom nicht mehr. Zu entfernen sind dann die Klassen für Genom, Evolution, Turniere und Kandidatenvalidierung, `config/genomes/`, `config/policy-genome.properties`, `POLICY_EVOLUTION.md`, `POLICY_VALIDATION.md`, die zugehörigen Tests und Kommandos, der Skill `policy-candidate-review`, die Verweise auf die Genom-Dokumente in den übrigen Skills und die Genom-Zeilen in `AGENTS.md`.
- Vor dem Löschen legt der Agent die genaue Dateiliste vor; gelöscht wird erst nach ausdrücklicher Freigabe.

**Abnahme:** Core- und Android-Build laufen durch; im Quelltext gibt es keine Verweise auf das Genom mehr.

**Status:** offen.

## Offene Entscheidungen und benötigte Eingaben

1. **Tout über ein stehendes Gebot:** Muss ein Bot höher gehen und bleibt ihm nur der Tout, vergleicht er ihn heute mit `Weiter` (0 ct). So sagt er einen Wenz-Tout mit 68 % Gewinnquote an (Schritt 5, Teilschritt 5.5). Soll er das, oder braucht ein Tout eine Mindestquote?
2. **Zehn neue Szenarien** aus den Quellen (Schritt 5, Teilschritt 5.5): bitte durchsehen und jede Erwartung bestätigen oder korrigieren.
3. **Zeitbudget je Bot-Zug** auf dem Pixel, nach der ersten Messung in Schritt 8.
4. **Auf dem Pixel noch nicht geprüft** (vom Nutzer am 21. Dezember zurückgestellt): Popups für „alle passen“, Countdown für Kontra und Re, Rückschau auf den eigenen letzten Stich, Sie-Ablauf, Meldung „Schafkopf reagiert nicht“, Anspiel der Ruffarbe durch den Menschen als Rufer, Ansage der Bots nach Mindestblatt, Dauer der Ansagerunde, Karte „Ansage“ im Nachkarteln.

Erledigt am 21. Dezember 2026 (Entscheidungen des Nutzers, festgehalten in [nutzerwissen.md](../wissen/nutzerwissen.md)):

- **Szenario** `wenz-spieler-koenig-nach-durchgelassener-zehn`: Herz-König bleibt erwartet.
- **Vorsicht bei hohem Einsatz:** ist der Unterschied zwischen Zocker und Bremser, also Sache der Profile in Schritt 10.
- **Zugeben im Rufspiel als Regelbuch:** nein, die Reihenfolge bleibt im Code.
- **Tout:** nur bei klarem Vorteil gegenüber dem Spiel ohne Tout.

- **AS4 „früh“:** so früh wie möglich, also bei der ersten freien Farbe, und nur dieses erste Mal.
- **AW3:** bei mehreren Zehn-König-Kombinationen zuerst die Farbe mit den meisten Luschen bei den Gegnern.
- **Szenarien** bestätigt; der Grundtext von `wenz-spieler-zehn-vor-koenig` ist geklärt (siehe Schritt 1).
- **Lesarten der Mindestblätter** (Schritt 5) bestätigt, wie umgesetzt: zwei Fehl-Sauen beim Sauspiel mit vier Trümpfen; Fehl-Sau beim Solo mit sechs Trümpfen und drei Obern; beim Wenz der obere Wert der Spannen, „null bis einer“ als ein Trumpfstich, blanke Sau und Sau mit Zehn als kein Gegnerstich; „sichere Farbkarten“ beim Farbwenz mit fünf Trümpfen wie bei sechs; Vorrang Solo vor Wenz vor Farbwenz vor Sauspiel.
- **Bot-Typen in der Ansage:** Maurer, Solide und Zocker sagen bis Schritt 10 gleich an.

Erledigt am 19. Dezember 2026: Schneider-Regel, Ansagestil der Bots (unterschiedlich), Gras-Ober-Signal (entfällt), Fragen zur Spielansage, Farbwahl in der Maske (sofort, nur für mich sichtbar), Rufer und Ruffarbe (Faustregel N2, kein Verbot).

## Verweise

- [AGENTS.md](../../AGENTS.md): Arbeitsregeln für Agenten
- [SimpleBot.java](../../src/main/java/schafkopf/ai/SimpleBot.java), [RufspielLeadStrategy.java](../../src/main/java/schafkopf/ai/RufspielLeadStrategy.java): heutige Kartenwahl
- [GameMemory.java](../../src/main/java/schafkopf/ai/GameMemory.java), [BeliefSampler.java](../../src/main/java/schafkopf/ai/BeliefSampler.java), [DecisionAnalysis.java](../../src/main/java/schafkopf/ai/DecisionAnalysis.java): Buchführung, Verteilungsziehung, Vorausrechnen
- [GameBiddingAdvisor.java](../../src/main/java/schafkopf/ai/GameBiddingAdvisor.java), [GameBiddingRules.java](../../src/main/java/schafkopf/rules/GameBiddingRules.java): Ansage
- [GameSession.java](../../src/main/java/schafkopf/state/GameSession.java), [SchafkopfGame.java](../../src/main/java/schafkopf/state/SchafkopfGame.java): Ablauf und Abrechnung
- [PostGameAnalyzer.java](../../src/main/java/schafkopf/analysis/PostGameAnalyzer.java): heutiges Nachkarteln
- [MainActivity.kt](../../android-app/app/src/main/java/schafkopf/android/MainActivity.kt): Android-Ablauf
