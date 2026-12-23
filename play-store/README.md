# Google Play store assets

| File | Where it goes in Play Console | Spec |
|---|---|---|
| `short-description.txt` | Main store listing → Short description | 77 / 80 characters |
| `full-description.txt` | Main store listing → Full description | 3,561 / 4,000 characters |
| `app-icon-512.png` | Main store listing → App icon | 512 × 512 PNG, full bleed (Play rounds the corners) |
| `feature-graphic-1024x500.png` | Main store listing → Feature graphic | 1024 × 500 PNG |
| `screenshots/*.png` | Main store listing → Phone screenshots | 1080 × 1920 (9:16), upload in number order |

Screenshots were taken from the real app at a 360 × 640 phone size (3× scale) with sample data, in order:
home, a breath hold with the first urge marked, the progress chart, the 4-week plan (Tide),
a hold check result (Moss), the breath list, a 4-7-8 breath out, and box breathing in the light Dawn theme.

App name for Play: **Breath Hold Training: Ribwork** (see `breathe/store-listing.md`).

## Play Console declaration for version 11

This version keeps a session's sound going while the phone is locked, using a **media playback**
foreground service. Play asks about it once, under App content → Foreground service permissions:
choose *Media playback*, and link a short screen recording that starts a session, locks the phone
and shows the sound carrying on.
