# Spielregeln aus den Quellen

Quellen: WP und SK, siehe [README.md](README.md). Verbindlich bleibt der Regelvertrag in [doc/plan/plan.md](../plan/plan.md); der Abgleich steht am Ende.

## Karten und Augen

- 32 Karten, vier Farben (Eichel, Gras, Herz, Schellen) mit je acht Karten.
- Augen: Sau 11, Zehn 10, König 4, Ober 3, Unter 2, Neun/Acht/Sieben 0. Jede Farbe zählt 30, das Spiel 120 Augen.
- Rang der Farben bei Ober und Unter: Eichel, Gras, Herz, Schellen.

## Trümpfe je Spielart

| Spielart | Trümpfe (von oben) | Anzahl | Farbkarten (von oben) |
| --- | --- | --- | --- |
| Rufspiel | 4 Ober, 4 Unter, Herz Sau–Sieben | 14 | Sau, Zehn, König, Neun, Acht, Sieben |
| Farbsolo | 4 Ober, 4 Unter, gewählte Farbe Sau–Sieben | 14 | wie Rufspiel |
| Wenz | 4 Unter | 4 | Sau, Zehn, König, Ober, Neun, Acht, Sieben; Herz ist normale Farbe |
| Farbwenz | 4 Unter, gewählte Farbe Sau, Zehn, König, Ober, Neun–Sieben | 11 | wie Wenz |

Tout: Der Alleinspieler muss alle Stiche machen. Sie: alle vier Ober und alle vier Unter in einer Hand; wird nicht ausgespielt (WP, SK).

## Spielansage

- Vorhand (links vom Geber) erklärt sich zuerst, dann reihum bis zum Geber (WP, SK).
- Wer spielen will, sagt sinngemäß „Ich würde spielen“, sonst „Weiter“. Nach einer Meldung müssen sich die Folgenden trotzdem erklären (SK).
- Wer nach einer Meldung ein Einzelspiel hat, sagt „Ich spiele auch“. Der zuerst Gemeldete kann zurückziehen oder selbst ein Einzelspiel nennen; danach zählt nur noch ein höherrangiges Spiel (SK). Bei gleichem Rang entscheidet die Sitzordnung (WP).
- Rang laut SK: Sie, Solo Tout, Wenz Tout, Farbwenz Tout, …, Solo, Wenz, Farbwenz, …, Rufspiel. WP nennt dieselbe Reihenfolge für Sie, Tout, Farbsolo, Wenz, Farbwenz.
- Rufspiel: Der Spielmacher ruft eine Sau (Eichel, Gras oder Schellen), die er nicht hat und von deren Farbe er mindestens eine Karte hält. Wer zu jeder seiner Farben die Sau selbst hat, ist gesperrt (WP, SK).

## Ausspielen und Zugeben

- Vorhand spielt den ersten Stich an; danach spielt aus, wer den letzten Stich gemacht hat.
- Bedienpflicht: angespielte Farbe bzw. Trumpf muss zugegeben werden. Wer nicht bedienen kann, darf stechen oder abwerfen. Kein Stichzwang, kein Trumpfzwang (WP).
- Der Stich gehört der höchsten Karte der angespielten Farbe oder dem höchsten Trumpf.

## Ruf-Sau

- Wird die Ruffarbe angespielt, muss die Ruf-Sau zugegeben werden, auch wenn der Besitzer andere Karten der Farbe hat.
- Die Ruf-Sau darf nicht abgeworfen werden. Wird die Ruffarbe nie angespielt, fällt sie im letzten Stich.
- Der Besitzer darf die Ruffarbe nur mit der Sau anspielen. Ausnahme „Davonlaufen“: Hält er neben der Sau mindestens drei weitere Karten der Ruffarbe, darf er eine davon anspielen. Danach darf die Ruf-Sau auch abgeworfen werden (WP, SK).

## Gewinn

- Die Spielerpartei gewinnt mit 61 Augen. Bei 60:60 verliert sie (SK).
- Schneider: Die Spielerpartei gewinnt mit Schneider ab 91 Augen; der Nichtspielerpartei genügen 90. Die Spielerpartei ist mit 31 Augen schneiderfrei, die Nichtspielerpartei mit 30 (WP, SK).
- Schwarz: eine Partei macht alle acht Stiche.
- Tout: gewonnen nur mit allen Stichen (WP).

## Abrechnung

- Rufspiel: beide Verlierer zahlen an beide Gewinner. Einzelspiel: der Alleinspieler erhält von allen dreien oder zahlt an alle drei (WP).
- Schneider und Schwarz erhöhen je um einen Grundtarif. WP: bei Wenz und Farbsolo mit langer Karte wird Schneider/Schwarz nicht überall berechnet.
- Laufende: ununterbrochene Reihe der höchsten Trümpfe bei einer Partei, üblich ab drei, beim Wenz teils ab zwei; je Laufendem ein Grundtarif (WP). SK zählt bis zum letzten Trumpf, WP nennt für Turniere meist höchstens vier.
- Tout: Solotarif plus Laufende, das Ganze doppelt; ohne Schneider und Schwarz (SK). Sie: vierfacher Solotarif (WP, SK).
- Jedes Kontra, Re und Legen (Klopfen) verdoppelt den Spielpreis (SK).

## Legen und Kontra

- Legen (Klopfen, Doppeln): nach Aufnahme der ersten vier Karten (WP, SK).
- Kontra durch einen Gegenspieler zu Spielbeginn; der genaue Zeitpunkt ist Vereinbarung. Üblich sind „vor oder beim Anspiel der ersten Karte“ und „mit acht Karten“, also bis man selbst an der Reihe ist (WP). Re durch Spieler oder Partner.

## Wenn keiner spielt

Die Quellen nennen als Vereinbarungen: Zusammenwerfen, Bockspiel, Einzahlung in einen Stock, Muss-Spiel, Kreuzbock, Ramsch (WP, SK). Der Stock ist dort eine Kasse, die das nächste gewonnene Partnerspiel erhält und die bei Verlust aufgedoppelt wird.

## Abgleich mit Projektvertrag und Code

| Punkt | Quellen | Projekt | Stand |
| --- | --- | --- | --- |
| Rang der Spiele | Sie > Solo Tout > Wenz Tout > Farbwenz Tout > Solo > Wenz > Farbwenz > Rufspiel | identisch | stimmt überein |
| Erlaubte Spiele | zusätzlich Geier, Farbgeier, Bettel, Hochzeit, Ramsch | nur Sauspiel, Farbwenz, Wenz, Farbsolo, deren Tout, Sie | Projekt gilt |
| Tarif | SK: Rufspiel 10 ct, Solo 50 ct; WP nennt u. a. 10/20/50 | 20 ct Sauspiel, 50 ct Einzelspiel, 10 ct Grundeinheit | Projekt gilt |
| Laufende | ab drei, Wenz teils ab zwei; Obergrenze je nach Runde | 3 Ober bei Rufspiel/Solo, 3 Unter bei Farbwenz, 2 Unter bei Wenz; ganz gezählt | Projekt gilt |
| Tout und Sie | Tout doppelt ohne Schneider/Schwarz; Sie vierfach | identisch | stimmt überein |
| Alle passen | Stock als Kasse | Stock als Verdopplungszähler bis ×32, oder Zusammenwerfen | Projekt gilt, weicht bewusst ab |
| Kontra-Zeitpunkt | Vereinbarungssache | vor der ersten Karte oder vor dem Ausspielen der zweiten; je ein Kontra und ein Re | Projekt gilt |
| 60:60 | Spielerpartei verliert | `callerPoints >= 61` in [SchafkopfGame.java](../../src/main/java/schafkopf/state/SchafkopfGame.java) | stimmt überein |
| **Schneider bei 90:30** | Nichtspieler sind mit 30 Augen schneiderfrei | Code wertet `callerWon && defenderPoints <= 30` als Schneider | **Fehler im Code, am 21.12.2026 behoben** (`defenderPoints < 30`; `SchneiderGrenzeTest`). Vom Nutzer am 19.12.2026 entschieden: Die Gegenspieler sind mit 30 Augen schneiderfrei, die Spielerpartei erst mit 31. So auch die Schafkopfschule 2024, Kapitel 6. |
| Davonlaufen | Sau plus mindestens drei weitere Karten der Ruffarbe | [RuleEngine.java](../../src/main/java/schafkopf/rules/RuleEngine.java) erlaubt es ab vier Karten der Ruffarbe einschließlich Sau | Schwelle stimmt überein; ob die Sau danach abgeworfen werden darf, ist nicht geprüft |
| Ruf-Sau nicht abwerfen, erst im letzten Stich | siehe oben | Abwurfsperre in `RuleEngine` vorhanden | Einzelheiten nicht geprüft |
| **Rufer spielt die Ruffarbe an** | kein Verbot; nur die Faustregel „Der Dumme sucht selber“ (DI 1.5) | `RuleEngine` verbot es dem Rufer, solange die Sau nicht gefallen ist und er weniger als drei Karten der Ruffarbe hält | **Code war strenger als die Quellen; am 21.12.2026 behoben.** Auch die Schafkopfschule 2024 (Abschnitt 5.1) beschränkt nur den Gerufenen; der Nutzer nennt „Spieler sucht nicht“ am 1.11.2026 als Faustregel. Vom Nutzer am 19.12.2026 entschieden: Es ist eine Faustregel (N2), kein Verbot. Das Verbot im `RuleEngine` ist entfernt; der Bot hält die Regel als RS5 ein (mit drei oder mehr Karten der Ruffarbe darf er sie wie bisher anspielen). |
