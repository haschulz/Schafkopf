# Schafkopf: Umsetzungsplan

**Stand:** 19. Dezember 2026 (Neufassung; am Abend um Szenarien, Wissen aus den früheren Chats und Entscheidungen des Nutzers ergänzt)
**Zweck:** Reviewbarer Plan und fortzuschreibende Quelle der Wahrheit für Status, Entscheidungen und Abnahmekriterien.

Der bisherige Plan mit allen Nachweisen bis zum 15. Dezember 2026 liegt unverändert unter [archiv/plan-bis-2026-12-19-genom-ansatz.md](archiv/plan-bis-2026-12-19-genom-ansatz.md).

## Stand in Kürze

- Die App läuft. Regeln, Abrechnung, Kartenbilder und der zweistufige Ansageablauf sind vorhanden.
- Das Kartenspiel und die Ansage der Bots sind nicht brauchbar. Die Ursachen sind an einzelnen Lagen belegt (Schritt 1).
- Der genetische Ansatz ist aufgegeben. An seine Stelle treten Faustregeln, Buchführung, Schlussfolgern und Vorausrechnen.
- Das Fachwissen aus den Quellen und aus den früheren Chats liegt unter `doc/wissen/`.
- Unter `doc/szenarien/` liegen 35 Szenarien. Der heutige Bot besteht 20, 14 nicht, eines ist eine offene Frage.
- Am Spielcode wurde seit der Richtungsentscheidung nichts geändert; neu sind nur der Szenario-Prüflauf und Dokumente.

## Nächste Schritte

1. **Nutzer:** die Szenarien in `doc/szenarien/` durchsehen und erwartete Karten bestätigen oder korrigieren. Die Frage zur Ruffarbe ist entschieden: in dieser Lage Dillig 3.4, Gras-7.
2. **Agent:** Schritt 2, Faustregeln entscheiden die Karte, bis alle Kartenspiel-Szenarien bestehen.
3. **Agent:** Schritt 3, Schneider-Wertung berichtigen.
4. **Nutzer:** neue Version auf dem Pixel spielen; jede Beanstandung wird ein Szenario.
5. **Agent:** Szenarien aus dem Buch von Wiesegger ausbauen, dann Schritt 4 (Buchführung) und Schritt 5 (Blatteinstufung).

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

Stand am 19. Dezember 2026:

- `mvn -q test` läuft fehlerfrei durch: 178 Tests, davon 15 übersprungen (14 offene Szenarien und eine offene Frage).
- `cd android-app && gradle testDebugUnitTest assembleDebug` lief heute vor dem Anlegen der Szenarien fehlerfrei durch; seither wurden nur Testcode und Dokumente geändert. Die am 15. Dezember notierten Übersetzungsfehler in der Android-App treten nicht mehr auf.
- Heute wurde kein APK installiert und nichts auf dem Pixel geprüft.
- Der Arbeitsbaum enthält nicht eingecheckte Änderungen an `MainActivity.kt`, `WenzContract.java`, `GameBiddingRules.java`, `GameSession.java` und drei Testklassen. Sie wurden heute nicht angefasst.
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
- Grenze: Die Ansage-Szenarien prüfen die Meldung der ersten Runde. Die Verhandlung der zweiten Runde ist noch nicht abgedeckt.

**Abnahme:** Der Nutzer hat die Szenarien durchgesehen und jede erwartete Karte bestätigt oder korrigiert. Es gibt keine Szenarien mit Stand `frage` mehr.

**Status (19. Dezember 2026): begonnen.** 36 Szenarien sind angelegt, der Prüflauf läuft. Die Durchsicht durch den Nutzer steht aus. Ergebnis mit dem heutigen Bot und dem Genom `role-composite-generation-5-2`:

| Bereich | Szenarien | besteht | besteht nicht | Frage |
| --- | --- | --- | --- | --- |
| Kartenspiel | 22 | 13 | 9 | 0 |
| Ansage | 8 | 3 | 5 | 0 |
| Klopfen | 6 | 5 | 1 | 0 |
| Summe | 36 | 21 | 15 | 0 |

Die 15 nicht bestandenen Szenarien nach Ursache:

- **Genom überstimmt die richtige Faustregel (3):** Der Wenz-Spieler zieht nicht den Unter, sondern spielt die Schellen-Sieben. Der Farbwenz-Spieler spielt die Gras-Sieben statt des Eichel-Unters. Der Solo-Gegner sticht den sicheren Stich des Partners mit der Herz-Neun, statt zu schmieren.
- **Faustregel fehlt oder ist falsch (6):** Gegen einen Wenz wird keine Sau angespielt. Der Wenz-Spieler zieht weiter Unter, obwohl kein Gegner mehr einen hat, statt Zehn und König aufzulösen. Von ranggleichen Karten wird die Acht statt der Sieben zugegeben. Der Solist sticht mit der Trumpf-Sieben statt mit einem Unter ein. Ein Sauspiel-Gegner ohne Suchkarte eröffnet im ersten Stich mit dem Herz-Ober, weil eine vorhandene Regel „Trumpfübermacht“ greift. Im Dillig-Szenario spielt er ebenfalls den Herz-Ober statt Gras-7.
- **Ansage (5):** In allen fünf sagt mindestens ein Bot-Typ ein Farbsolo an, das keines ist, darunter Hans' Blatt vom 17. November und ein Blatt mit drei Untern ohne Ober.
- **Klopfen (1):** Mit drei Fehl-Sauen wird nicht geklopft.

### 2. Faustregeln entscheiden die Karte

- Die gespielte Karte ist der Vorschlag der Faustregeln. Die Neubewertung mit Genomgewichten in `SimpleBot.rankLegalMoves` entscheidet nicht mehr über die Karte.
- Die fehlenden und falschen Regeln aus den nicht bestandenen Kartenspiel-Szenarien werden ergänzt oder berichtigt.
- Jede Regel ist ein benannter Eintrag mit Kennung, Spielart, Rolle, Bedingung, Vorschlag, Rang und Begründungstext. Die Rangfolge konkurrierender Regeln steht lesbar an einer Stelle. Welche Regeln gelten und in welchem Rang, ist als Daten abgelegt, damit eine Regel hinzugefügt, abgeschaltet oder nur einem Bot gegeben werden kann, ohne den Ablauf umzubauen (Vorgabe des Nutzers vom 26. November und 19. Dezember 2026).
- Regeln mit Marke T oder ? aus [faustregeln.md](../wissen/faustregeln.md) werden nicht umgesetzt, solange der Nutzer sie nicht beschreibt.
- Vorhandene Tests, die den Einfluss des Genoms auf die Kartenwahl absichern, werden angepasst oder entfernt.
- Die Ansage bleibt in diesem Schritt unverändert; sie nutzt bis Schritt 5 weiter die Genomschwellen. Folge: Die drei Gegner-Policies ihrer Simulation unterscheiden sich nur über Genomgewichte und spielen danach gleich.

**Voraussetzung:** Durchsicht der Kartenspiel-Szenarien durch den Nutzer.

**Abnahme:** Alle Kartenspiel-Szenarien mit entschiedener Erwartung sind `gruen`. Die Begründung jedes Bot-Zugs nennt die Kennung der Regel. Core- und Android-Tests sowie der APK-Build laufen durch. Der Nutzer spielt einige Partien auf dem Pixel und meldet, ob die Bots die Grundlinien erkennbar einhalten; jede Beanstandung wird ein Szenario.

**Status:** offen.

### 3. Regelkorrekturen

- **Schneider (entschieden):** Die Gegenspieler sind mit 30 Augen schneiderfrei. Der Code wertet 90:30 derzeit als Schneider (`SchafkopfGame`, `defenderPoints <= 30`). Korrektur mit Tests für 90:30, 91:29, 30:90 und 31:89.
- **Rufer und Ruffarbe (entschieden am 19. Dezember 2026):** „Spieler sucht nicht“ ist eine Faustregel (N2), kein Verbot. `RuleEngine` verbietet dem Rufer heute, die Ruffarbe anzuspielen, solange die Sau nicht gefallen ist und er weniger als drei Karten der Farbe hält. Das Verbot wird entfernt; der Mensch darf die Ruffarbe dann anspielen. Der Bot hat dafür bisher keine eigene Regel und verlässt sich auf das Verbot. Deshalb wird es erst entfernt, wenn N2 in Schritt 2 als Faustregel im Bot steht; das Szenario `sauspiel-spieler-sucht-nicht` sichert das ab.
- **Farbwenz-Tout im Nachspielen:** `GameRecord.ContractSpec.bind` baut einen Farbwenz immer ohne Tout. Beim Lesen des Codes festgestellt, nicht durch einen Test belegt.

**Abnahme:** Tests für die genannten Fälle; Core- und Android-Tests laufen durch.

**Status:** offen.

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

**Status:** offen.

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

**Status:** offen.

### 10. Unterschiedliche Bots

- Jeder Bot hat ein eigenes Profil: Schwellen für Klopfen und Ansage von vorsichtig bis mutig, Neigung zu Kontra, zum Untertreiben (N5) und zum Schmieren auf Verdacht; später auch eine eigene Rangfolge der Faustregeln.
- Kleine Zufallsabweichung nur zwischen Möglichkeiten, die nach Faustregel oder Vorausrechnen nahezu gleich gut sind. Legalität, sichere Schlüsse und klar beste Karten werden nie ausgewürfelt.
- Der Zufall ist über einen Startwert wiederholbar. Szenarien laufen ohne Zufall.
- Vorhanden ist die Einteilung Maurer, Solide und Zocker in `Personality`; sie wirkt heute nur auf die Rufspiel-Schwelle.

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

1. **Szenarien:** Durchsicht durch den Nutzer; die offene Ruffarbe-Frage ist entschieden und als erwartete Gras-7 eingetragen.
2. **Zeitbudget je Bot-Zug** auf dem Pixel, nach der ersten Messung in Schritt 8.
3. **Auf dem Pixel noch nicht geprüft:** Popups für „alle passen“, Countdown für Kontra und Re, Rückschau auf den eigenen letzten Stich, Sie-Ablauf, Meldung „Schafkopf reagiert nicht“.

Erledigt am 19. Dezember 2026: Schneider-Regel, Ansagestil der Bots (unterschiedlich), Gras-Ober-Signal (entfällt), Fragen zur Spielansage, Farbwahl in der Maske (sofort, nur für mich sichtbar), Rufer und Ruffarbe (Faustregel N2, kein Verbot).

## Verweise

- [AGENTS.md](../../AGENTS.md): Arbeitsregeln für Agenten
- [SimpleBot.java](../../src/main/java/schafkopf/ai/SimpleBot.java), [RufspielLeadStrategy.java](../../src/main/java/schafkopf/ai/RufspielLeadStrategy.java): heutige Kartenwahl
- [GameMemory.java](../../src/main/java/schafkopf/ai/GameMemory.java), [BeliefSampler.java](../../src/main/java/schafkopf/ai/BeliefSampler.java), [DecisionAnalysis.java](../../src/main/java/schafkopf/ai/DecisionAnalysis.java): Buchführung, Verteilungsziehung, Vorausrechnen
- [GameBiddingAdvisor.java](../../src/main/java/schafkopf/ai/GameBiddingAdvisor.java), [GameBiddingRules.java](../../src/main/java/schafkopf/rules/GameBiddingRules.java): Ansage
- [GameSession.java](../../src/main/java/schafkopf/state/GameSession.java), [SchafkopfGame.java](../../src/main/java/schafkopf/state/SchafkopfGame.java): Ablauf und Abrechnung
- [PostGameAnalyzer.java](../../src/main/java/schafkopf/analysis/PostGameAnalyzer.java): heutiges Nachkarteln
- [MainActivity.kt](../../android-app/app/src/main/java/schafkopf/android/MainActivity.kt): Android-Ablauf
