# Faustregel-Katalog

Quellen und Kürzel siehe [README.md](README.md). Jede Regel ist sinngemäß zusammengefasst und trägt eine Kennung, auf die sich Szenariotests und Bot-Begründungen beziehen können.

Faustregeln sind Orientierung mit Ausnahmen, keine Verbote (SL 1; DI Einführung). Die Quellen widersprechen sich stellenweise absichtlich.

Die Faustregeln des Nutzers (N1 bis N16) stehen in [nutzerwissen.md](nutzerwissen.md) und gehen diesem Katalog vor. Bekannte Abweichung: Für den Sauspiel-Gegner ohne Suchkarte nennt N8 die kurze Sau, RG5 eine Farbe ohne eigene Sau.

## Kennzeichnung

| Marke | Bedeutung für die Umsetzung |
| --- | --- |
| S | direkt als Szenario prüfbar: Blatt, Lage, erwartete Karte |
| K | braucht Buchführung: gefallene Karten, freie Farben, Augenstand |
| V | braucht Abwägung über mehrere Stiche; keine scharfe Bedingung in der Quelle |
| T | Täuschung oder bewusste Variation; für Bots vorerst nicht vorgesehen |
| ? | in der Leseprobe nur als Merksatz ohne Beispiel; Bedingung unklar |

## Glossar

| Begriff | Bedeutung |
| --- | --- |
| Der Alte, der Blaue, der Rote | Eichel-Ober, Gras-Ober, Herz-Ober |
| Brems | einer der drei höchsten Ober (SL 2) |
| Laufende | ununterbrochene Reihe der höchsten Trümpfe ab dem Eichel-Ober bzw. Eichel-Unter |
| Schmiertrumpf, Trumpfschmier | Trumpf-Sau und Trumpf-Zehn |
| Schmieren | Augen in einen Stich der eigenen Partei geben |
| Spatz, Lusche | Neun, Acht, Sieben; allgemein eine schwache Fehlkarte |
| Abspatzen | eine schwache Karte abwerfen statt zu stechen |
| Bock | die aktuell höchste noch nicht gefallene Karte einer Farbe (SL 6) |
| Suchen | als Gegenspieler die Ruffarbe anspielen |
| Davonlaufen | als Gerufener die Ruffarbe unter der Sau anspielen |
| Weg | Abstand vom Ausspieler zum Alleinspieler: Alleinspieler an Position 2 ist kurz, an Position 4 lang (SL 8) |
| Mittelhand, Hinterhand | Position 2 oder 3 im Stich bzw. letzte Position |
| Zwickmühle | in Mittelhand in eine schon gespielte Farbe stechen müssen: zu hoch vergeudet, zu niedrig wird überstochen (DI 4.6) |
| Spritze | Kontra |
| Schinden | nach hiesiger Lesart: eine Sau zurückhalten, wenn ihre Farbe angespielt ist. Das Glossar des Buchs ist nicht Teil der Leseprobe |

## G — Grundsätze

| ID | Regel | Marke | Quelle |
| --- | --- | --- | --- |
| G1 | Entscheidungen von der wahrscheinlichsten Kartenverteilung her treffen, nicht von der ungünstigsten. Ausnahme: Um keinen Trumpfstich zu verschenken, kann die ungünstigste Trumpfverteilung maßgeblich sein. | V | DI 4.18, 3.13 |
| G2 | Mitzählen in dieser Reihenfolge lernen: Trümpfe (Ober, Unter, Trumpffarbe), gespielte Farben, Augen beider Parteien. Daraus folgt, ob man abspatzen kann oder stechen muss. | K | SL 9, SL 10, SG 6, DI 6.8 |
| G3 | Stechen ist eine Entscheidung: man sticht, weil man will, nicht weil man kann. Das gilt auch für die Ruf-Sau. | V | DI 3.11, 3.21 |
| G4 | Auf einen Stich verzichten oder eine Schmierkarte opfern, wenn dadurch später ein zusätzlicher oder wertvollerer Stich entsteht. | V | DI 3.20, 5.28, 5.36 |
| G5 | Die eigene Partei soll möglichst den Ausspieler stellen und zugleich in Hinterhand sitzen. Dafür kann man den Partner überstechen oder auf einen billigen Stich verzichten. | V | SG 10, DI 2.4, 3.18 |
| G6 | Bei mehreren Möglichkeiten die nächsten Stiche mitdenken: wer soll wann am Ausspiel sein. | V | DI 2.13 |
| G7 | Aus ranggleichen Karten immer die kleinste spielen, zum Beispiel Sieben vor Acht vor Neun oder den niedrigeren zweier benachbarter Trümpfe. Ausnahme: Schmiertrümpfe. Mitspieler schließen aus einer gespielten Karte, dass die kleinere ranggleiche fehlt. | S | DI 5.3 |
| G8 | Ist der Gewinn außer Reichweite, gelten der Reihe nach die Ziele: knapp verlieren, schneiderfrei werden, nicht schwarz werden. | K | DI 6.11, 3.7 |
| G9 | Das Blatt des Partners so stark annehmen, wie es für eine Gewinnchance nötig wäre. Als Gegenspieler dem Alleinspieler ein Blatt unterstellen, das so stark wie möglich, aber so schwach wie nötig ist, damit noch eine Chance bleibt. | V | DI 6.11, 5.34 |

## RS — Rufspiel: Spieler und gerufener Partner

| ID | Regel | Marke | Quelle |
| --- | --- | --- | --- |
| RS1 | „Spieler spielt Trumpf, Nichtspieler spielt Farbe.“ Spieler und Partner spielen Trumpf an, solange die Gegner Trümpfe haben. | S | SL 4, SG 4, DI 2.1 |
| RS2 | Zu Beginn mehrere Trumpfrunden erzwingen. | S | DI 1.4 |
| RS3 | Sind die Gegner trumpffrei, nicht weiter Trumpf ziehen; das nimmt die Möglichkeit, spätere Fehlstiche zu stechen. | K | SG 4 |
| RS4 | Ausnahme zu RS1: mit drei oder weniger Trümpfen ist Trumpfziehen nicht bindend. Die Quelle nennt das für das Pflichtspiel, das im Projekt nicht freigegeben ist. | S | SG 4 |
| RS5 | Der Spieler sucht die Ruf-Sau nicht selbst („Der Dumme sucht selber“). | S | DI 1.5 |
| RS6 | Keine blanke Fehl-Sau anspielen, solange Gegner stechen können: der Partner schmiert, der Gegner sticht. | K | SG 4 |
| RS7 | Der Gerufene gibt sich zu erkennen: durch Trumpf-Anspiel, durch Davonlaufen oder durch Ausspielen der Ruf-Sau. Ohne eigenen Trumpf zeigt er sich schnell, notfalls mit der Ruf-Sau. | S | DI 2.1, 2.2, 2.8 |
| RS8 | Davonlaufen ohne die Zehn der Ruffarbe sorgfältig abwägen. | V | DI 2.2 |
| RS9 | Nicht davonlaufen mit Ruf-Sau und insgesamt fünf Karten der Ruffarbe; die Gegner können dann ohnehin nicht suchen. | S | DI 2.3 |
| RS10 | Nicht davonlaufen, wenn der Spielmacher eine Lusche der Ruffarbe abgeworfen hat, statt in eine freie Farbe zu stechen; dann Trumpf spielen. | K | DI 2.9 |
| RS11 | Spielt der Gerufene früh eine Farbe statt Trumpf, zeigt er meist an, die dritte Farbe frei zu sein (weder Ruffarbe noch angespielte Farbe). Der Spielmacher spielt diese Farbe an. Es kann auch heißen, dass der Partner keinen Trumpf hat; der Zug schadet dann nicht. | K | DI 1.12, 2.6 |
| RS12 | Hat der Spielmacher eine Farbe statt Trumpf angespielt, geht der Gerufene darauf ein und spielt ebenfalls Farbe. | K | DI 2.5 |
| RS13 | Sitzt der Spielmacher in Mittelhand, spielt der Gerufene seinen höchsten Trumpf nur an, wenn er einen der drei hohen Ober hat. | S | DI 2.7 |
| RS14 | Schmiertrümpfe nicht zugeben, solange nicht feststeht, wer der Partner ist. | K | DI 1.10 |
| RS15 | Ist ein Gegner erkennbar die Ruffarbe frei, eher eine blanke Karte der Ruffarbe abwerfen als in eine freie Farbe stechen. | K | DI 1.11 |
| RS16 | Ruffarbe nachziehen, nachdem die Sau gesucht wurde und der Stich durchging: nur wenn man die höhere der beiden verbliebenen Karten der Farbe hat und der Partner hinten sitzt. Mit beiden verbliebenen Karten und Partner hinten ist das besser als Trumpf. | K | SG 5 |
| RS17 | Einen Schmiertrumpf opfern, um hohe Ober zu ziehen, solange die beiden nachfolgenden Gegner nicht wissen, dass sie Partner sind. | T | DI 2.12 |
| RS18 | Nach einer Spritze ungewöhnlich spielen: als Spieler eher wie ein Nichtspieler, also keinen Trumpf anspielen. | ? | DI 1.13, 2.10 |

## RG — Rufspiel: Gegenspieler

| ID | Regel | Marke | Quelle |
| --- | --- | --- | --- |
| RG1 | Die Ruf-Sau so früh wie möglich suchen, notfalls mit der blanken Zehn. Nur so kann der Partner stechen, und die Parteien werden klar. | S | SG 3, SL 4, DI 3.1 |
| RG2 | Ausnahme zu RG1: nicht suchen, wenn der eigene Partner erkennbar keinen Trumpf hat. | K | SG 3, DI 3.3 |
| RG3 | Mit einer dreifach besetzten Zehn nur suchen, wenn weitere Schmierkarten für die Stiche des Partners bleiben. | S | DI 3.2 |
| RG4 | Wer die Ruffarbe frei ist, spielt im ersten Stich trotzdem keinen Trumpf; das würde ihn als Mitspieler ausweisen. | S | SG 7, SL 4 |
| RG5 | Wer die Ruffarbe frei ist, spielt eine Farbe an, deren Sau er nicht hat. Der Partner soll mit dieser Sau ans Ausspiel kommen und suchen. | S | DI 3.4 |
| RG6 | Wer die Ruffarbe frei ist, lässt den Partner zum Stich kommen, damit dieser sucht. Umgekehrt übersticht man den Partner gelegentlich, um selbst sofort zu suchen. | V | DI 3.6, 3.18 |
| RG7 | Trumpf ziehen als Nichtspieler: nie im ersten Stich; sonst, wenn man mehr oder höhere Trümpfe hat als die Gegner, oder wenn man weniger, aber höhere hat und der Partner trumpffrei ist und schmieren kann. | K | SG 8 |
| RG8 | Der trumpfstarke Gegenspieler setzt seine Trümpfe rechtzeitig ein und spart sie nicht bis zum Schluss. | V | DI 3.15 |
| RG9 | An Position 2 mit Partner an Position 4, hoher Trumpf angespielt: schmieren oder stechen. Die beiden Merksätze DI 3.8 und 3.9 haben gegensätzliche Kapiteltitel („Trumpf-Sau schmieren“, „nicht schmieren“); die Unterscheidung fehlt in der Leseprobe. SG 9 gibt ein Beispiel: Spieler spielt den Gras-Ober an, an Position 2 mit Herz-Ober, Schellen-Ober und Trumpf-Sau ist die Trumpf-Sau vertretbar. | ? | DI 3.8, 3.9, SG 9 |
| RG10 | An Position 2 mit Partner an Position 4, Schmiertrumpf angespielt: „Die zweite Hand gibt nichts.“ | S | DI 3.14 |
| RG11 | Gelegentlich einen hohen Trumpf opfern, um dem Partner später einen Schmiertrumpf zugeben zu können. | ? | DI 3.10 |
| RG12 | Ist ein Gegner davongelaufen, kann ein Trumpf-Anspiel richtig sein, um nicht in dessen freie Farbe zu spielen. | K | DI 3.22 |
| RG13 | Wiederholtes Anspielen derselben Farbe zieht dem Spielmacher Trümpfe, auch hohe. | K | DI 3.24 |
| RG14 | Um nicht schwarz zu werden, notfalls einen Schmiertrumpf abwerfen und den höchsten Trumpf behalten. | K | DI 3.7 |
| RG15 | Spritze im Sauspiel: zwei Farben kontrollieren und berechtigte Hoffnung auf vier Stiche; oder zwei punktreiche Farbstiche gleich zu Beginn absehbar und ein sicherer Trumpfstich. | S | DI 3.5, 3.12 |
| RG16 | Mit Sau und Zehn einer Farbe die Zehn spielen, um den ersten Gegner über die Sau zu täuschen; blanken Eichel-Ober anspielen; mit trostlosem Blatt ungewöhnlich spielen. | T | DI 3.16, 3.19, 3.23 |

## AS — Alleinspieler im Solo und Farbwenz

| ID | Regel | Marke | Quelle |
| --- | --- | --- | --- |
| AS1 | Zuerst Trümpfe ziehen, von oben herunter. Wer nicht am Ausspiel ist, tut das beim ersten eigenen Ausspiel. | S | SL 8 |
| AS2 | Unvermeidliche Trumpfstiche früh abgeben: je früher, desto weniger Augen fallen hinein. Abgegebene Trumpfstiche sind im Schnitt billiger als Farbstiche. | V | DI 4.10, 4.3 |
| AS3 | Sobald alle gegnerischen Trümpfe gefallen sind, sofort die Spatzen spielen. | K | DI 4.8 |
| AS4 | Früh im Solo in eine freie Farbe mit einem Unter einstechen („Mit am Unter gehst ned unter“), nicht mit Trumpf-Sau oder -Zehn, außer an Position 4. „Früh“ heißt nach Entscheidung des Nutzers vom 21.12.2026: so früh wie möglich, also bei der ersten freien Farbe; danach entscheiden die übrigen Regeln. | S | SL 8, DI 4.4 |
| AS5 | Schmiertrümpfe nicht vorschnell zum Stechen nehmen; sie können am Ende hoch werden. Im Farbwenz dienen sie vor allem dazu, gegnerische Trümpfe zu ziehen. | V | DI 4.12, 4.13 |
| AS6 | Wird eine freie Farbe angespielt und sitzt der Alleinspieler in Hinterhand: abspatzen erwägen, vor allem wenn der Stich billig ist und er danach in Hinterhand bleibt. Beispiel: 15 Augen liegen, der Spatz war mit 25 Verlustpunkten eingeplant. | V | DI 4.6 |
| AS7 | Dasselbe in Mittelhand: genau abwägen. Bevor das Abspatzen in eine Zwickmühle führt, lieber einstechen. | V | DI 4.5, 4.11 |
| AS8 | Möglichst wenig über das eigene Blatt verraten; das Ausspiel variieren. | T | DI 4.9, 4.2 |

## AW — Alleinspieler im Wenz

| ID | Regel | Marke | Quelle |
| --- | --- | --- | --- |
| AW1 | An Position 1: erst die gegnerischen Unter ziehen, dann die eigenen Spatzen anspielen, damit die Gegner sich nicht abspatzen können. | S | SL 6 |
| AW2 | In Mittel- oder Hinterhand je nach Wert des Stichs abspatzen oder einstechen; beim ersten eigenen Ausspiel die Unter ziehen. | V | SL 6 |
| AW3 | Eine Zehn-König-Kombination löst man selbst mit der Zehn auf, nicht mit dem König, solange noch Luschen der Farbe im Spiel sind. Sonst hält der Gegner die Sau zurück, bis die Zehn fällt. Bleibt die Sau bei der Zehn weg, folgt sofort der König. Bei mehreren Zehn-König-Farben zuerst die mit den meisten Luschen bei den Gegnern (Nutzer 21.12.2026). Begründung siehe unten. | S | DI 4.16 |
| AW4 | Farbkombinationen in der richtigen Reihenfolge auflösen: zuerst blanke Karten, eine Sau-König-Kombination möglichst lange halten. | S | DI 4.17 |

Begründung zu AW3 nach DI 4.16 (vom Nutzer am 21.12.2026 zitiert): Der Wenz-Spieler hat den einen fehlenden Unter geholt und gibt nur noch den Stich an die Herz-Sau ab; es geht um Schneider. Er spielt Herz so früh wie möglich, damit die Gegner ihre kleinen Herz-Karten nicht abwerfen und später schmieren können.

- Spielt er den König, bemerkt der Besitzer der Sau in Hinterhand die fehlende Zehn, weicht mit einem kleinen Herz aus und wartet auf die Zehn. Bis dahin kann sich ein Gegner herzfrei gespielt haben und schmieren: Sau, Zehn und Schmiere bringen die Gegner aus dem Schneider.
- Spielt er die Zehn, übernimmt die Sau; haben alle ein Herz, bleiben die Gegner Schneider. Bleibt die Sau weg, spielt er sofort den König nach; dann müssten schon zwei Gegner herzfrei sein und schmieren.
- Öfter als um Schneider geht es um Sieg oder Niederlage: Dürfen die Gegner mit der Sau keinen Stich mit mehr als 30 Augen machen, bietet man die Zehn an, solange noch einige Luschen der Farbe im Spiel sind.

## AG — Gegenspieler im Alleinspiel

| ID | Regel | Marke | Quelle |
| --- | --- | --- | --- |
| AG1 | „Kurzer Weg – lange Farbe“: Sitzt der Alleinspieler in Mittelhand, die längste Farbe anspielen. Ziel ist, dass ein Partner hinter ihm übersticht. | S | SL 8, DI 5.1 |
| AG2 | „Langer Weg – kurze Farbe“: Sitzt der Alleinspieler in Hinterhand, eine blanke oder die kürzeste Farbe anspielen, aber keine Sau. Ziel ist, ihn bei seinem Spatz zu erwischen. | S | SL 8, DI 5.2, 5.19 |
| AG3 | Ausnahme zu AG2: Eine Sau gegen die Hinterhand nur ausspielen, wenn man voraussichtlich drei Trumpfstiche macht. | S | DI 5.20 |
| AG4 | Wichtigste Verteidigungsidee: den Alleinspieler so oft wie möglich in Mittelhand bringen. Eine Farbe nachspielen, wenn man direkt vor ihm sitzt, oder eine Farbe anspielen, die ein Partner hinter ihm frei ist. | K | DI 5.6, 5.12, 5.30 |
| AG5 | Ideal liegen etwa 15 Augen im Stich, wenn der Alleinspieler an die Reihe kommt. Genug angebotene Augen zwingen ihn in Mittelhand, einen Laufenden einzusetzen. | V | DI 5.10, 5.27 |
| AG6 | Der vermutlich stärkste Gegenspieler bietet selbst Augen an, damit die Partner ihre Schmierkarten für seine Stiche behalten. | V | DI 5.17 |
| AG7 | Gegen einen Wenz Böcke ausspielen; zu Beginn „Auf einen Wenz gehört eine Sau“. SL staffelt nach eigenen Untern: ohne Unter eine Sau anspielen; mit einem Unter eine blanke Farbe, in der Hoffnung, später zu stechen; mit zwei Untern Kontra und Böcke, ohne eigene Sau kein Kontra. | S | DI 5.8, SL 6 |
| AG8 | Gegen einen Wenz eine Farbe nicht nachspielen, wenn Sau und Zehn gefallen sind; der Spielmacher könnte billig abspatzen. | K | DI 5.9 |
| AG9 | Könnte der Spielmacher im Wenz oder Farbwenz Sau und Lusche einer Farbe haben, darf er mit der Lusche nicht zum Stich kommen. Könnte er Zehn und König haben, beim König unterstehen und später mit der Sau die Zehn stechen. | K | DI 5.24, 5.25 |
| AG10 | Eine Sau nicht zurückhalten, solange der Alleinspieler in der Farbe noch einen Spatz haben könnte. | K | DI 5.18 |
| AG11 | Beim Schmieren gibt der erste Partner die Richtung vor: schmiert er, schmiert auch der zweite; bleibt er klein, bleibt der zweite klein. | S | DI 5.22 |
| AG12 | Je weniger eigene Trümpfe, desto sorgfältiger mit den Schmierkarten; nicht auf Verdacht in Farbstiche geben. | V | DI 5.14 |
| AG13 | Kommt der Spielmacher nicht mit dem höchsten Trumpf heraus, kann man den Schmiertrumpf zugeben, wenn er ihn durch Anziehen aller Laufenden ohnehin bekäme. | K | DI 5.11 |
| AG14 | Trumpf-Sau und Trumpf-Zehn im Farbwenz nur schmieren, wenn dadurch kein Trumpfstich verloren geht. Nach einer Spritze des trumpfstarken Partners die Schmiertrümpfe für dessen Stiche aufheben. | K | DI 5.15, 5.31 |
| AG15 | Einen blanken kleinen Trumpf früh loswerden, um im folgenden Trumpfstich schmieren zu können. Hohe Trümpfe, die keinen Stich machen werden, rasch abwerfen; das zeigt den Partnern die Stärke des Spielmachers. | K | DI 5.21, 5.35 |
| AG16 | Vorstechen zieht dem Spielmacher einen hohen Trumpf oder bringt ihn in Mittelhand. Im Tout nur vorstechen, wenn dabei kein sicherer Trumpfstich verloren geht. | V | DI 5.23, 5.26, 5.4 |
| AG17 | Auf einen verlockenden Stich verzichten, wenn dafür ein zweiter Trumpfstich entsteht. Beispiel: mit dem Eichel-Ober nicht überstechen, weil der Spieler sonst mit Gras- und Schellen-Ober die übrigen Trümpfe zieht. | V | DI 5.36 |
| AG18 | Gegen einen Tout-Spieler in Mittelhand die längste Farbe anspielen, deren Sau man nicht hat. Im Wenz-Tout durch Abwerfen einer Sau zeigen, welche Farbe die Partner abwerfen können. | S | DI 5.13, 5.33 |
| AG19 | Statt eines Königs nur eine Lusche zugeben, damit der Spielmacher glaubt, man habe sich eine Farbe freigemacht. | T | DI 5.32 |

## I — Schlüsse aus Ansage und Spielverhalten

Aus den Begründungen der Regeln abgeleitet. „Sicher“ heißt logisch zwingend, „Hinweis“ heißt wahrscheinlicher, aber widerlegbar.

| ID | Beobachtung | Schluss | Art | Quelle |
| --- | --- | --- | --- | --- |
| I1 | Spieler bedient eine Farbe oder Trumpf nicht | er hat keine Karte davon | sicher | Regel |
| I2 | Rufspiel: Spielmacher hat gerufen | er hat die Ruf-Sau nicht, aber mindestens eine Karte der Ruffarbe | sicher | Regel |
| I3 | Spieler gibt aus einer ranggleichen Reihe eine höhere Karte zu | die kleineren Karten der Reihe hat er nicht | Hinweis | DI 5.3 |
| I4 | Jemand hat ein Spiel angesagt | er hat mehr und höhere Trümpfe als der Durchschnitt; im Rufspiel gilt das für die Spielerpartei zusammen | Hinweis | SG 1, SG 3, SL 4 |
| I5 | Rufspiel: ein Spieler außer dem Spielmacher spielt früh Trumpf an | er ist vermutlich der Gerufene | Hinweis | SL 4, SG 7, DI 2.1 |
| I6 | Rufspiel: ein Spieler außer dem Spielmacher spielt die Ruffarbe ohne die Sau an | fällt die Sau in diesem Stich, ist er Gegenspieler; fällt sie nicht, ist er davongelaufen und hält sie selbst | sicher | Regel, RG1 |
| I7 | Rufspiel: Gegenspieler eröffnet mit einer anderen Farbe als der Ruffarbe | er ist vermutlich die Ruffarbe frei und hat die Sau der angespielten Farbe nicht | Hinweis | DI 3.4 |
| I8 | Gerufener spielt früh eine Farbe statt Trumpf | er ist die dritte Farbe frei oder hat keinen Trumpf | Hinweis | DI 1.12 |
| I9 | Partner wirft auf Stiche des Spielmachers sehr hohe Trümpfe oder Schmiertrümpfe ab | er hat keinen oder nur noch einen weiteren Trumpf | Hinweis | DI 5.5 |
| I10 | Partner gibt eine Lusche, wo eine Schmierkarte zu erwarten war | er hat sich womöglich die Farbe der abgeworfenen Karte freigemacht; diese nachspielen | Hinweis | DI 5.7 |
| I11 | Jemand schmiert in den Stich eines anderen | er hält ihn für seinen Partner | Hinweis | DI 2.12 |
| I12 | Alleinspieler spielt den König einer Farbe, deren Zehn noch nicht gefallen ist | die Zehn sitzt vermutlich bei ihm | Hinweis | DI 4.16 |
| I13 | Spielmacher kommt nicht mit dem höchsten Trumpf heraus | er hält die Laufenden möglicherweise zurück | Hinweis | DI 5.11 |
| I14 | Sauspiel allgemein | der Spielmacher hat oft zwei Fehlkarten derselben Farbe | Vorannahme | DI 3.17 |
| I15 | Eichel-, Gras- oder Schellen-Solo | der Alleinspieler hat eher einen Spatz in Herz als in den anderen Farben | Vorannahme | DI 5.16 |

## Nicht für Bots

DI Kapitel 6 behandelt Abheben, Aufnehmen und Aufstecken der Karten, Tempo der Ansage und des Zugebens sowie Körpersprache. Bots dürfen weder die Sortierung der Hand noch die Bedenkzeit des Menschen auswerten; umzusetzen ist davon nichts.
