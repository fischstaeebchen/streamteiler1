# Stream-Fenster (Fabric, Minecraft 26.2)

Ein Browser-Fenster (z. B. Twitch oder YouTube) oben links im Spiel, mit einem Rahmen, der sich nach der Jahreszeit richtet: Weihnachten, Winter/Schnee, Ostern, Halloween oder Standard. Nur auf deinem Rechner (Client), der Server braucht nichts.

## Nötig im mods-Ordner

- diese Mod (`streamframe-1.0.0.jar`)
- Fabric API für 26.2
- MCEF Modern für 26.2 (liefert den Browser). Beim ersten Start lädt MCEF den Chromium-Browser nach, das dauert etwas. Im Fenster steht dabei der Fortschritt.

Zum MCEF-Download gehört eine ZIP mit dem Namen "EXTRACT_ME". Entpacke sie und lege die darin liegenden `.jar`-Dateien in den mods-Ordner.

## Tasten (im Spiel unter Steuerung änderbar)

- F8: Fenster ein/aus
- F9: Menü
- F10: Fenster bedienen (klicken, tippen, scrollen), ESC beendet das wieder

## Menü (F9)

Weihnachts-Look mit Zuckerstangen-Rand, Lichterkette, Schneefall und der Schrift "Young Serif" (SIL Open Font License 1.1, Lizenztext im Ordner `licenses`). Einstellbar sind Adresse, Design (Automatisch nach Datum oder fest), Größe, Position, Rahmendicke, Animation. "Bild kippen" hilft, falls das Browserbild auf dem Kopf stehen sollte.

## Mod bauen, ohne etwas zu installieren

1. Kostenloses Konto auf github.com, neues Repository erstellen.
2. Den Inhalt dieses Ordners hochladen (Add file -> Upload files), auch den Ordner `.github`.
3. Reiter "Actions": Der Build läuft ca. 3-5 Minuten. Grüner Haken = fertig.
4. Auf den Durchlauf klicken, unten bei "Artifacts" `streamframe-jar` herunterladen und entpacken.

Wenn der Build rot wird: auf den Durchlauf klicken, links "build", den Schritt "Mod bauen" aufklappen und die Zeilen mit "error" kopieren.
