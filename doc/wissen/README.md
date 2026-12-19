# Schafkopf-Wissensbasis

Fachwissen für Planung und Umsetzung der Bots. Die Inhalte sind sinngemäß aus den unten genannten Quellen zusammengefasst, nicht wörtlich übernommen.

**Vorrang:** Verbindlich sind der Regelvertrag in [doc/plan/plan.md](../plan/plan.md) und ausdrückliche Entscheidungen des Nutzers. Danach kommt [nutzerwissen.md](nutzerwissen.md) mit den Aussagen des Nutzers aus den früheren Chats, erst dann die übrigen Dateien mit dem Wissen aus den Quellen. Wo eine Quelle vom Projektvertrag abweicht, steht das in [regeln.md](regeln.md).

Was die Bots in einer bestimmten Lage spielen sollen, steht als prüfbare Szenarien unter [doc/szenarien/](../szenarien/kartenspiel.txt).

## Dateien

| Datei | Inhalt |
| --- | --- |
| [nutzerwissen.md](nutzerwissen.md) | Faustregeln, Blatteinstufung, Nachkarteln und Bedienwünsche des Nutzers aus den Chats vom 31.10. bis 19.12.2026 |
| [regeln.md](regeln.md) | Spielregeln aus den Quellen und Abgleich mit Projektvertrag und Code |
| [faustregeln.md](faustregeln.md) | Faustregel-Katalog nach Spielart und Rolle, Schlüsse aus dem Spielverhalten, Glossar |
| [blattbewertung.md](blattbewertung.md) | Kriterien für Klopfen und Spielansage |
| [wahrscheinlichkeiten.md](wahrscheinlichkeiten.md) | Verteilungszahlen und Tout-Beispiele, nachgerechnet |
| [spielansage.md](spielansage.md) | Ansage-Maske der Referenz-App und Ablauf der Ansage |

## Quellen (gelesen am 19. Dezember 2026)

| Kürzel | Quelle | Umfang |
| --- | --- | --- |
| WP | Wikipedia, „Schafkopf“, <https://de.wikipedia.org/wiki/Schafkopf>, Seitenstand 10. November 2026, CC BY-SA 4.0 | ganzer Artikel |
| SK | spielkarten.com, „Spielregel Schafkopf“, <https://www.spielkarten.com/wp-content/uploads/2019/07/0_Schafkopf.pdf> | 8 Seiten |
| SG | sauspiel.de, „Die 10 goldenen Regeln beim Schafkopf“, <https://www.sauspiel.de/hilfe/schafkopf-grundregeln> | ganze Seite |
| SL | sauspiel.de, „Schafkopf-Strategien für die Lange Karte“, <https://www.sauspiel.de/schafkopf-lernen/strategie-lange-karte> | ganze Seite |
| DI | Stefan Dillig, „Schafkopf – Mit Taktik zum Erfolg“, Leseprobe 2017-05, <https://schafkopfschule.de/files/inhalte/dokumente/Buecher/dillig-band-1/Dillig-Schafkopf-Mit-Taktik-zum-Erfolg-2017-05-Leseprobe.pdf> | 44 Seiten |
| FA | Facharbeit Mathematik, „Wahrscheinlichkeitsrechnung beim Schafkopf“ (lokale PDF des Nutzers, kein Autor im Text genannt) | 18 Seiten |

Verweise im Text haben die Form `DI 5.3` (Kapitel) oder `SG 4` (Regelnummer).

## Grenzen dieser Wissensbasis

- **DI ist nur eine Leseprobe.** Vollständig enthalten sind das Inhaltsverzeichnis, die Liste aller Merkregeln und zwölf ausgeführte Kapitel (1.1, 1.12, 2.4, 2.12, 3.4, 3.20, 4.6, 4.16, 5.3, 5.36, 6.3, 6.11). Zu allen anderen Regeln fehlen Beispielblatt und Begründung. Solche Regeln sind als Stichwort erfasst, aber nicht ohne Weiteres als Testfall formulierbar.
- **SG ist bewusst pessimistisch** formuliert, SL und DI sind großzügiger. Die Mindestblätter für Ansagen widersprechen sich deshalb teilweise; siehe [blattbewertung.md](blattbewertung.md).
- **SK beschreibt das Regelwerk eines Schafkopf-Programms** mit vielen zuschaltbaren Varianten. Die meisten davon sind im Projekt nicht freigegeben.
- Alle Quellen behandeln die lange Karte (32 Karten). Die kurze Karte ist nicht erfasst.
- Keine Quelle beschreibt formal, wie man aus dem Verhalten der Mitspieler auf deren Karten schließt. Die Schlüsse in [faustregeln.md](faustregeln.md) sind aus den Begründungen der Regeln abgeleitet.
- Die Regeln der Schafkopfschule e.V. (Stand April 2024), auf die sich der Projektvertrag stützt, wurden am 19. Dezember 2026 nur für Spielansage (4.1, 4.2), Ruf-Sau (5.1) und Schneider (Kapitel 6) nachgelesen.
- Das Buch von Joseph Wiesegger (543 Seiten) und drei weitere vom Nutzer genannte Webseiten sind noch nicht ausgewertet; siehe [nutzerwissen.md](nutzerwissen.md).
