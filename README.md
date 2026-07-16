# WebScreen

A real web browser on a block, right inside Minecraft. WebScreen renders a full
Chromium browser (via JCEF) onto a screen block — click links, type, scroll, and
browse actual websites in-game.

## Features

- **Real browser** — powered by Chromium (JCEF), not a fake mockup.
- **Full interaction** — click links, type, scroll, zoom (Ctrl+scroll), and an
  address bar with search.
- **Remote control** — right-click a screen with the Remote item to open the
  browser menu.
- **Multi-block screens** — place screens in a grid to build one seamless wall.
- **Per-screen audio** — volume and falloff-radius sliders; sound fades with
  distance.
- **Multiplayer** — browse together. Navigation, input, and audio settings sync
  between players.

## Requirements

- Minecraft **26.2**, **Fabric** loader, **Fabric API**, **Java 25**.
- On first launch the mod downloads the Chromium engine (~200 MB) automatically.

## Usage

1. `/give @s webscreen:web_screen` and `/give @s webscreen:web_remote` (or craft them).
2. Place the screen block facing you.
3. Right-click it with the **Remote** to open the browser, type a URL, press Enter.

## Building

Requires JDK 25.

```bash
./gradlew build
```

The plain (thin) jar is produced in `build/libs/`. Distribution builds bundle the
JCEF Java bindings; the native Chromium engine is downloaded at runtime, not
shipped in the jar.

## License

[MIT](LICENSE)

## Notes

Each player runs their own browser instance; pages sync by URL and input, not by
pixels, so live/dynamic content may differ slightly between players.
