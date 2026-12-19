# Wahrscheinlichkeiten

Quelle: FA, siehe [README.md](README.md). Alle Zahlen wurden am 19. Dezember 2026 mit der hypergeometrischen Formel nachgerechnet und stimmen mit der Arbeit überein. Die beiden mit „eigene Rechnung“ markierten Tabellen stehen nicht in der Arbeit.

## Grundlagen

- Gut gemischte Karten: jede Verteilung ist gleich wahrscheinlich. Ob 2×4 oder 1×8 Karten gegeben werden, ändert nichts.
- Mögliche eigene Blätter: C(32,8) = 10.518.300.
- Mögliche Verteilungen auf vier Spieler: C(32,8)·C(24,8)·C(16,8) ≈ 9,96·10^16.
- Ein Sie hat die Wahrscheinlichkeit 1 : 10.518.300, wie jedes andere bestimmte Blatt.

## Anzahl der Trümpfe im eigenen Blatt

Rufspiel und Farbsolo, 14 Trümpfe: P(n) = C(14,n)·C(18,8−n) / C(32,8).

| Trümpfe | 0 | 1 | 2 | 3 | 4 | 5 | 6 | 7 | 8 |
| --- | --- | --- | --- | --- | --- | --- | --- | --- | --- |
| Anteil in % | 0,416 | 4,24 | 16,1 | 29,7 | 29,1 | 15,5 | 4,37 | 0,587 | 0,029 |

Erwartungswert 3,5; Varianz 1,52; Standardabweichung 1,23.

Wenz, 4 Trümpfe (eigene Rechnung):

| Unter | 0 | 1 | 2 | 3 | 4 |
| --- | --- | --- | --- | --- | --- |
| Anteil in % | 29,55 | 45,03 | 21,49 | 3,74 | 0,19 |

Farbwenz, 11 Trümpfe (eigene Rechnung), Erwartungswert 2,75:

| Trümpfe | 0 | 1 | 2 | 3 | 4 | 5 | 6 | 7 | 8 |
| --- | --- | --- | --- | --- | --- | --- | --- | --- | --- |
| Anteil in % | 1,93 | 12,16 | 28,37 | 31,92 | 18,78 | 5,84 | 0,92 | 0,07 | 0,00 |

Diese Tabellen gelten vor jeder Information. Sobald das eigene Blatt bekannt ist, verteilen sich die übrigen 24 Karten auf drei Hände; so rechnen die beiden Beispiele unten.

## Tout-Beispiele

Annahmen der Arbeit: Alle spielen regelgerecht ihre beste Karte, der Tout-Spieler spielt die erste Karte aus und zieht seine Laufenden der Reihe nach.

**Farbsolo-Tout mit allen Obern und Untern außer dem Herz-Ober.** Sechs Trümpfe stehen bei den Gegnern. Der Tout gelingt, wenn der Besitzer des Herz-Obers höchstens einen weiteren Trumpf hat.

- Je Gegner: (C(5,0)·C(18,7) + C(5,1)·C(18,6)) / C(24,8) = 124.644 / 735.471 ≈ 16,9 %.
- Für drei Gegner: ≈ 50,8 %.

**Wenz-Tout mit Eichel- und Schellen-Unter und hohen Farbkarten.** Der Tout gelingt, wenn Gras- und Herz-Unter bei verschiedenen Gegnern stehen.

- Beide Unter bei einem Gegner: 3·C(22,6) / C(24,8) ≈ 30,4 %.
- Gewinn: ≈ 69,6 %.

## Einordnung

- Die Arbeit folgert im ersten Beispiel, man müsse den Tout trotz 50,8 % ansagen. Nach Erwartungswert trägt das nicht: Mit dem Projekttarif bringt der Tout 100 ct je Gegner bei Gewinn und kostet 100 ct bei Verlust, im Mittel also knapp +2 ct je Gegner. Dasselbe Blatt als gewöhnliches Solo gewinnt nahezu sicher mindestens 50 ct je Gegner. Die Gewinnwahrscheinlichkeit des gewöhnlichen Solos ist hier nicht nachgerechnet.
- Die Arbeit liefert Verteilungswissen, aber keine Gewinnwahrscheinlichkeit für ein beliebiges Blatt. Diese hängt vom Spielverlauf ab und muss durch Ausspielen vieler passender Verteilungen geschätzt werden.
- DI verweist für Gewinn- und Verteilungswahrscheinlichkeiten auf das Buch „Schafkopfen ist kein Glücksspiel“. Es liegt dem Projekt nicht vor.
