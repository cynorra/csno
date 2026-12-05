# -*- coding: utf-8 -*-
"""Play Console çok dilli mağaza listesi CSV üretici (Vegas Slots & Blackjack).
Çalıştır: python scripts/store-listing/generate.py  ->  assets/store-listing/google_play_all.csv
Kurallar: UTF-8 BOM'suz, CRLF, Title<=30, Short<=80, Full<=4000 (Unicode code point), en-US zorunlu, İbranice iw-IL.
"""
import csv, io, os, sys
sys.path.insert(0, os.path.dirname(__file__))
from content import L, FALLBACK, ALL_LOCALES, FIELDS

DEFAULT_TITLE = "Vegas Slots & Blackjack"

def build(code):
    src = code if code in L else FALLBACK.get(code, "en-US")
    d = dict(zip(FIELDS, L[src]))
    title = d["title"] or DEFAULT_TITLE
    full = "\n".join([
        d["intro"], "",
        d["games_h"], *("• " + d[k] for k in ("g1", "g2", "g3", "g4", "g5")), "",
        d["feat_h"], *("• " + d[k] for k in ("f1", "f2", "f3")), "",
        d["faq_h"],
        d["q1"], d["a1"], "",
        d["q2"], d["a2"], "",
        d["q3"], d["a3"],
    ])
    return title, d["short"], full

def main():
    rows, bad = [], []
    for code in ALL_LOCALES:
        t, s, f = build(code)
        for name, val, lim in (("title", t, 30), ("short", s, 80), ("full", f, 4000)):
            if len(val) > lim:
                bad.append(f"{code} {name} {len(val)}>{lim}")
        rows.append([code, t, s, f])
    if bad:
        print("LIMIT HATASI:"); print("\n".join(bad)); sys.exit(1)
    assert any(r[0] == "en-US" for r in rows) and len(rows) == 87
    out = os.path.join(os.path.dirname(__file__), "..", "..", "assets", "store-listing", "google_play_all.csv")
    os.makedirs(os.path.dirname(out), exist_ok=True)
    buf = io.StringIO(newline="")
    w = csv.writer(buf, lineterminator="\r\n", quoting=csv.QUOTE_MINIMAL)
    w.writerow(["Language", "Title", "Short description", "Full description"])
    w.writerows(rows)
    with open(out, "w", encoding="utf-8", newline="") as fh:   # BOM yok
        fh.write(buf.getvalue())
    mx = lambda i: max(len(r[i]) for r in rows)
    print(f"OK {len(rows)} dil -> {os.path.normpath(out)} | max title {mx(1)}, short {mx(2)}, full {mx(3)}")

main()
