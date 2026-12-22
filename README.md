# Stream-Fenster (Fabric, Minecraft 26.2)

Ein Fenster oben links im Spiel mit einem Rahmen, der sich nach der Jahreszeit richtet: Weihnachten, Winter/Schnee, Ostern, Halloween, Totem oder Standard. Dazu ein Totem-Pixel-Studio. Nur auf deinem Rechner (Client), der Server braucht nichts.

Stand: Rahmen, Menü und Totem-Studio sind drin. Der eingebettete Browser (MCEF Modern) kommt im nächsten Schritt, bis dahin zeigt das Fenster einen Platzhalter.

## Tasten (im Spiel unter Steuerung änderbar)

- F8: Fenster ein/aus
- F9: Menü (Reiter "Fenster" und "Totem-Studio")

## Mod bauen, ohne etwas zu installieren

1. Kostenloses Konto auf github.com anlegen und ein neues Repository erstellen.
2. Den gesamten Inhalt dieses Ordners hochladen (Add file -> Upload files). Wichtig: auch der versteckte Ordner `.github`.
3. Oben auf den Reiter "Actions" gehen und warten, bis "build" grün ist (ca. 3-5 Minuten).
4. Auf den Durchlauf klicken, unten bei "Artifacts" `streamframe-jar` herunterladen und entpacken.
5. Die Datei `streamframe-1.0.0.jar` (nicht die mit `-sources`) in den mods-Ordner deiner Instanz legen. Dazu die Fabric API für 26.2.

Falls der Reiter Actions leer bleibt: "Add file -> Create new file", als Namen `.github/workflows/build.yml` eingeben und den Inhalt aus dieser Datei einfügen.

Wenn der Build rot wird: auf den roten Durchlauf klicken, bei "Mod bauen" die Fehlerzeilen kopieren und mir schicken.

## Das Menü

Weihnachts-Look mit Zuckerstangen-Rand, Lichterkette, Schneefall und der Schrift "Young Serif" (SIL Open Font License 1.1, Lizenztext im Ordner `licenses`).

## Totem-Studio

Im Reiter "Totem-Studio" malst du ein 16x16-Pixel-Totem (Linksklick malen, Rechtsklick löschen, Farbpalette, Radierer, Vorlage). Beim ersten Pinselstrich wird das Design "Totem" aktiv: Dein Totem sitzt live in den vier Ecken des Rahmens. Das Design wechselst du im Reiter "Fenster", dein Totem bleibt gespeichert.
