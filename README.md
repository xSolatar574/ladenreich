# Ladenreich

Handyspiel: Läden in 12 Städten der Welt kaufen, zu Schleifen verbinden, ausbauen und wiedergeboren werden.

- `index.html`: das Spiel (Quelle)
- `app/`: fertige Offline-Version, die sich die Android-App als Update holt
- `android/`: die Android-App
- `vendor/`: Schrift Rubik (OFL), Weltkarte aus Natural Earth (gemeinfrei)

## Update herausgeben
1. `index.html` ändern
2. `python3 release.py N` mit einer höheren Nummer als in `app/version.json`
3. Auf `main` pushen. Die Apps laden das Update beim nächsten Start.

Das Repository muss öffentlich sein, sonst finden die Apps keine Updates.
Läden werden im Spielstand über ihre Nummer gespeichert: Zufallsfolge in `stadt()` und Ladenzahlen nicht ändern.

## App neu bauen
`android/key.jks` und `android/key.pass` ablegen (niemals hochladen), `versionCode` im Manifest erhöhen, dann `android/build.sh`.
Pakete unter Ubuntu: `aapt apksigner zipalign dalvik-exchange libandroid-23-java`
