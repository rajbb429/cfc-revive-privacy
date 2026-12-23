# Google Play store listing

Paste-ready text and images are in `play-store/` at the repository root.

Google Play search weighs the **title** most, then the **short description**, then the
**full description**. Use the phrases people actually type ("breathwork",
"breathing exercises", "breath training", "ribcage", "midline", "deep breathing") naturally,
and don't list keywords or use words like "best" or "#1": Play's metadata policy rejects both.

## App name (max 30 characters)

    Breath Hold Training: Ribwork

29 characters. "Breath hold training" is a specific search with fewer competitors than 4-7-8 or
box breathing, and it's what the app now opens on. The brand, Ribwork, stays as the home-screen
label. Formerly "4-7-8 & Box Breathing: Ribwork"; the package ID and in-app product ID are unchanged.

## Short description (max 80 characters)

    Build a longer, calmer breath hold step by step, plus 4-7-8 and box breathing

77 characters. Says what the title delivers, and keeps the two most-searched breath patterns.

## Full description (max 4000 characters)

In `play-store/full-description.txt`. It names 4-7-6-6 also as "4766", the way people type it.

## Also set in Play Console

- **Category:** Health & Fitness
- **Tags:** pick the closest to breathing, meditation, relaxation and sleep
- **Privacy policy URL:** `https://rajbb429.github.io/cfc-revive-privacy/breathe/privacy.html`
- **In-app product:** one-time product with ID `ribwork_full`. The ID can't be changed
  after you create it; it must match `BILLING.sku` in `index.html`.
