# Ladenreich

Handyspiel: Läden in 855 Städten aus 197 Ländern kaufen, zu Schleifen verbinden, ausbauen und wiedergeboren werden.

- `index.html`: das Spiel (Quelle)
- `app/`: fertige Offline-Version, die sich die Android-App als Update holt
- `android/`: die Android-App
- `firebase/regeln.json`: Zugriffsregeln der Realtime Database (Freundesystem). Der Web-Schlüssel im Spiel ist öffentlich, geschützt sind die Daten durch diese Regeln
- `vendor/`: Schrift Rubik (OFL), `welt.json` mit Städten (GeoNames, CC BY 4.0) und Ländergrenzen (Natural Earth, gemeinfrei), erzeugt mit `werkzeug/`

## Update herausgeben
1. `index.html` ändern
2. `python3 release.py N` mit einer höheren Nummer als in `app/version.json`
3. Auf `main` pushen. Die Apps laden das Update beim nächsten Start.

Das Repository muss öffentlich sein, sonst finden die Apps keine Updates.
Läden werden im Spielstand über ihre Nummer gespeichert: Zufallsfolge in `stadt()` und Ladenzahlen nicht ändern. Städte werden über ihre Position gespeichert: neue nur hinten anhängen, `welt.json` nicht neu sortieren.

## App neu bauen
`android/key.jks` und `android/key.pass` ablegen (niemals hochladen), `versionCode` im Manifest erhöhen, dann `android/build.sh`.
Pakete unter Ubuntu: `aapt apksigner zipalign dalvik-exchange libandroid-23-java`
