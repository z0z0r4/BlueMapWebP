# BlueMapWebP

**Lossless** WebP lowres tile format addon for **[BlueMap-Compact](https://github.com/z0z0r4/BlueMap-Compact)**.

## Why Lossless WebP Is Mandatory

BlueMap stores **two** distinct layers inside every lowres tile image:
- **Top half**: RGB color map
- **Bottom half**: Bit-packed **16-bit heightmap + 8-bit blockLight**

Lossy WebP corrupts those integer height/light values. This addon explicitly configures `WebPWriteParam.MODE_EXPLICIT` with `LOSSLESS_COMPRESSION`, shrinking lowres tiles by **~37%** on real worlds with **exact bit-for-bit height and blockLight preservation**.

It also instantiates `WebPImageWriterSpi.createWriterInstance()` / `WebPImageReaderSpi.createReaderInstance()` directly so it works reliably inside BlueMap's isolated child `URLClassLoader` without relying on global `ImageIO` SPI discovery.

## Installation (Requires `BlueMap-Compact`)

1. Download `bluemap-webp-addon.jar` from [Releases](https://github.com/z0z0r4/BlueMapWebP/releases).
2. Place it in your BlueMap `config/packs/` folder (e.g., `bluemap/packs/`).
3. Update `storages/file.conf`:

```hocon
lowres-format: "bluemap-webp:webp"
```

Registered registry keys:
- `bluemap-webp:webp`
- `bluemap-webp:lossless`

## License

MIT — see [LICENSE](LICENSE).
