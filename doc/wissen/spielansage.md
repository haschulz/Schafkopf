# Spielansage: Referenz-Maske und Ablauf

Stand 19. Dezember 2026. Grundlage sind zwei Bilder der vom Nutzer gezeigten anderen Schafkopf-App, seine Erläuterungen in den Chats vom 12. November bis 19. Dezember 2026 und die Regeln der Schafkopfschule (Abschnitte 4.1 und 4.2). Der verbindliche Ablauf steht im Regelvertrag in [doc/plan/plan.md](../plan/plan.md).

![Ansage-Maske der Referenz-App, noch niemand hat sich erklärt](referenz/spielansage-referenz-app.jpg)

![Ansage-Maske der Referenz-App, nachdem ein Spieler vor mir Dad gesagt hat](referenz/spielansage-referenz-nach-dad.jpg)

Die Bilder zeigen eine fremde App und dienen nur als interne Vorlage für Anordnung und Bedienung. Sie dürfen weder in die eigene App übernommen noch veröffentlicht werden; Kartenbilder und Gestaltung gehören Dritten.

## Was das erste Bild zeigt

- Lage: Noch niemand hat sich erklärt, der Mensch ist an der Reihe. Alle Spiele stehen ihm offen.
- Kopfzeile über die ganze Breite: „Was willst du spielen?“
- In der Tischmitte ein senkrechter Stapel aus fünf breiten Schaltflächen, von oben nach unten:
  1. „Farbwenz“ mit eigenem Feld „Tout“ rechts daneben
  2. „Wenz“ mit „Tout“
  3. „Solo“ mit „Tout“
  4. „Sauspiel“ über die volle Breite
  5. „Weiter“ über die volle Breite, leicht abgesetzt
- Die drei Mitspieler sitzen links, oben und rechts als Kartenstapel mit Namensschild und Kontostand. Der Stapel der Schaltflächen verdeckt den oberen Spieler teilweise.
- Das eigene Schild „Du“ mit Kontostand steht links über der Hand.
- Die Hand liegt unten als eine Reihe von acht Karten in voller Breite: drei Ober, Herz-Zehn, Eichel-Zehn, Eichel-König, Eichel-Acht, Eichel-Sieben. Trümpfe stehen links, die Fehlfarbe rechts.
- Rechts über der Hand liegt eine Münze. Sie zeigt, dass dieser Spieler gedoppelt hat; ohne Doppeln fehlt sie.
- Farbe und Ruf-Sau werden auf dieser Maske nicht gewählt. „Sie“ erscheint nicht als Schaltfläche.

## Was das zweite Bild zeigt

- Lage: Der Spieler rechts hat sich schon erklärt. Über seinem Kartenstapel steht eine Sprechblase „Dad“.
- Die Maske ist dieselbe. „Sauspiel“ ist ausgegraut und nicht wählbar; Farbwenz, Wenz, Solo, die Tout-Felder und „Weiter“ sind aktiv.
- Über der eigenen Hand liegt keine Münze: Der Spieler hat nicht gedoppelt.
- Der Stapel der Schaltflächen ist schmal; die Sprechblasen links und rechts bleiben sichtbar.

## Ablauf

Vom Nutzer am 15. und 19. Dezember 2026 beschrieben; deckt sich mit den Regeln der Schafkopfschule.

1. Erste Runde, reihum ab Vorhand: `Dad`, `Auch` oder `Weiter`. Ein Spiel wird nicht genannt.
2. Bin ich an der Reihe, sehe ich die Maske und wähle für mich mein Spiel. Nach außen erscheint nur `Dad` oder `Auch`. Hat vor mir jemand `Dad` gesagt, ist „Sauspiel“ ausgegraut.
3. Wollen mehrere spielen, wird nur über die Spielhöhe verhandelt, ohne Farbe: „Ich probiere einen Farbwenz“ – „Ich ein Solo“ – „Dann einen Farbwenz-Tout“ – „Dann ein Solo-Tout“. Wer überboten wird, darf höher gehen oder sagt „weg“. Eine Farbe zu nennen würde dem späteren Gegner etwas über das Blatt verraten.
4. Solange ich noch im Rennen bin, sehe ich die Maske wieder. Alle Spiele, die das stehende Gebot nicht überbieten, sind ausgegraut.
5. Erst wenn niemand mehr widerspricht, nennt der Gewinner das Spiel mit Farbe: „Und, wie heißt's?“ – „Herz-Solo-Tout“.
6. Wer verzichtet, sagt nicht, was er gespielt hätte.
7. Die Ansagen aller Spieler erscheinen als Sprechblasen an den Sitzen. Aus ihrer Zahl sehe ich auch, an welcher Position ich sitze.
8. Meldet sich niemand, gilt die Regel für „alle passen“ aus dem Regelvertrag.

## Farbwahl und ausgegraute Spiele

1. **Wann ich die Farbe wähle (vom Nutzer am 19. Dezember bestätigt):** Ein Tippen auf „Solo“, „Farbwenz“ oder „Sauspiel“ öffnet für mich sofort die Auswahl der Farbe; „Wenz“ gilt ohne weitere Auswahl. Die anderen sehen die Farbe erst mit der endgültigen Ansage.
2. **Farbe nach dem Höhergehen (Annahme, nicht bestätigt):** Gehe ich in der Verhandlung auf ein anderes Spiel hoch, wähle ich dessen Farbe neu.
3. **Ausgegraut oder ausgeblendet:** Am 15. Dezember hieß es, zu niedrige Spiele seien ausgeblendet, am 19. Dezember ausgegraut. Das zweite Bild zeigt sie ausgegraut; so wird es umgesetzt.

## Abgleich mit dem Stand im Projekt

Laut bisherigem Plan (Eintrag vom 15. Dezember 2026) wurde die Maske im Quelltext an eine Referenz angepasst, aber nicht auf dem Pixel abgenommen. Ob der heutige Stand dem Bild entspricht, ist nicht geprüft.
