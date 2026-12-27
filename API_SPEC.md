# Velox API & CDN Contract (`API_SPEC.md`)

Velox connects to any custom REST API and CDN configured at runtime inside **Settings → API & CDN Source Manager**.

When **API Base URL** is empty (or unreachable), Velox automatically falls back to its local Room offline cache and then to the built-in showcase catalog.

## Authentication (Optional)

If an **API Key / Bearer Token** is configured in Settings, every request includes:

- `Authorization: Bearer <token>` (or the raw value if it already begins with `Bearer `)
- `X-API-Key: <token>`
- `Accept: application/json`

## Endpoints

### 1. `GET /catalog?page={n}&genre={g}&sort={s}`

Returns a paginated catalog of media items.

**Response (`200 OK`):**
```json
{
  "page": 1,
  "totalPages": 5,
  "items": [
    {
      "id": "sintel-2025",
      "title": "Sintel: Horizon",
      "synopsis": "A lone wanderer crosses sunlit wastes...",
      "posterUrl": "/posters/sintel-2025.webp",
      "backdropUrl": "/backdrops/sintel-2025.webp",
      "year": 2025,
      "rating": 8.9,
      "format": "Movie",
      "genres": ["Fantasy", "Adventure"],
      "cast": ["Halina Reijn", "Thom Hoffman"],
      "durationMinutes": 115,
      "accentHex": "#9D4EDD",
      "isTrending": true,
      "isNew": true,
      "streamUrl": "/streams/sintel-2025/master.m3u8",
      "qualities": [
        { "label": "Auto (HLS)", "url": "/streams/sintel-2025/master.m3u8" },
        { "label": "1080p MP4", "url": "/streams/sintel-2025/1080p.mp4" }
      ],
      "subtitles": [
        { "label": "English", "language": "en", "url": "/subs/sintel-en.vtt", "mimeType": "text/vtt" }
      ],
      "episodes": []
    }
  ]
}
```

### 2. `GET /catalog/{id}`

Returns the full `MediaItem` object for a single title, including episodes, stream qualities, and subtitle tracks.

### 3. `GET /search?q={query}`

Returns a `CatalogPageResponse` containing items matching `query`.

## CDN Path Resolution

Any relative asset path returned by the API (such as `/posters/123.webp`, `/backdrops/123.webp`, `/streams/123/master.m3u8`, or `/subs/en.vtt`) is automatically resolved against the configured **CDN Base URL** via [`CdnUrlResolver`](app/src/main/java/com/shadowguarda/velox/core/network/CdnUrlResolver.kt).

Absolute URLs (`https://...`, `http://...`, `content://...`, `file://...`) are preserved unchanged.
