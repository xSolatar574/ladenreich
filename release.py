#!/usr/bin/env python3
"""Erzeugt app/index.html (alles in einer Datei) und app/version.json.
Aufruf: python3 release.py VERSION   Danach committen und auf main pushen, dann laden die Apps das Update."""
import base64, hashlib, json, pathlib, sys
R = pathlib.Path(__file__).parent; v = int(sys.argv[1]); V = R/'vendor'; old = R/'app/version.json'
if old.exists() and json.loads(old.read_text())['version'] > v: sys.exit('Version muss steigen')
css = ''.join("@font-face{font-family:Rubik;font-weight:%d;src:url(data:font/woff2;base64,%s) format('woff2')}" % (w, base64.b64encode((V/f'rubik-latin-{w}-normal.woff2').read_bytes()).decode()) for w in (500, 700, 900))
h = (R/'index.html').read_text()
for a, b in (('<!--FONTS-->', f'<style>{css}</style><script>window.SPIEL_VERSION={v}</script>'), ('/*WELT*/', (V/'welt.json').read_text())):
    assert h.count(a) == 1, a; h = h.replace(a, b)
(R/'app').mkdir(exist_ok=True); b = h.encode(); (R/'app/index.html').write_bytes(b)
old.write_text(json.dumps({'version': v, 'sha256': hashlib.sha256(b).hexdigest()}) + '\n'); print('Version', v, len(b), 'Bytes')
