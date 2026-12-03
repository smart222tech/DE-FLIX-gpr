# KinoFlix — CloudStream RU provider inventory and deduplication

Last checked: 2026-12-03. This is a source-code/metadata inventory, not a playback or legal clearance test.

## Verified Russian-language entries (ru)

The published manifest of [CloudStream RUUA Extensions](https://github.com/lxnhere/cloudstream-ruua-extensions) was inspected: https://raw.githubusercontent.com/lxnhere/cloudstream-ruua-extensions/builds/plugins.json. Its README declares GPL-3.0 and describes a curated RU/UA provider repository.

The manifest entries whose language field is exactly ru:

| Unique provider ID | Display name | Types | Domain | Status |
|---|---|---|---|---|
| Anilibria | Anilibria | Anime, AnimeMovie, OVA | anilibria.tv | RU declared; not playback-tested |
| FilmixProvider | FilmixProvider | Movie, TvSeries, Anime, Cartoon | filmix.gg | RU declared; not playback-tested |
| HDrezkaProvider | HDrezkaProvider | AsianDrama, Anime, TvSeries, Movie | hdrezka.ag | RU declared; not playback-tested |

Source files: [Anilibria](https://github.com/lxnhere/cloudstream-ruua-extensions/blob/master/Anilibria/src/main/kotlin/com/hexated/Anilibria.kt), [Filmix](https://github.com/lxnhere/cloudstream-ruua-extensions/blob/master/FilmixProvider/src/main/kotlin/com/lagradost/FilmixProvider.kt), [HDrezka](https://github.com/lxnhere/cloudstream-ruua-extensions/blob/master/HDrezkaProvider/src/main/kotlin/com/hexated/HDrezkaProvider.kt).

**Result: 3 unique RU provider IDs confirmed in the inspected manifest.** This does not mean they work, are authorized for reuse, or offer Russian audio for every title.

## Duplicate detection

| Provider identity | Repositories where found | Deduplicated count |
|---|---|---:|
| HDrezka | lxnhere/cloudstream-ruua-extensions; hexated/cloudstream-extensions-multilingual; Blatzar/cloudstream-extensions; NivinCNC/CNCVerse-Cloud-Stream-Extension (README listing) | 1 |
| Anilibria | lxnhere/cloudstream-ruua-extensions | 1 |
| Filmix | lxnhere/cloudstream-ruua-extensions | 1 |

A README listing without a source-level language declaration is not counted as a verified RU provider.

## Repositories reviewed

| Repository | Findings | Counting decision |
|---|---|---|
| [lxnhere/cloudstream-ruua-extensions](https://github.com/lxnhere/cloudstream-ruua-extensions) | Manifest inspected; three ru entries above, plus separate uk entries. | Primary RU/UA manifest; 3 unique RU providers |
| [hexated/cloudstream-extensions-multilingual](https://github.com/hexated/cloudstream-extensions-multilingual) | HDrezka source declares ru; sampled other providers declare other languages. | HDrezka duplicate |
| [Blatzar/cloudstream-extensions](https://github.com/Blatzar/cloudstream-extensions) | HDrezka declares ru; Uakino declares uk. | HDrezka duplicate |
| [NivinCNC/CNCVerse-Cloud-Stream-Extension](https://github.com/NivinCNC/CNCVerse-Cloud-Stream-Extension) | README lists HDrezka among 46 plugins, but does not declare language for each entry. | HDrezka duplicate listing only; others not assumed RU |
| [recloudstream/extensions](https://github.com/recloudstream/extensions) | Official extension collection; no additional RU movie provider confirmed in checked material. | No additional RU entry confirmed |
| [AniFOSS/CloudStream-3](https://github.com/AniFOSS/CloudStream-3) | App fork contains HDrezka provider source. | HDrezka duplicate; app fork, not independent plugin |
| [ManusClawAI/CloudStream-MegaRepo](https://github.com/ManusClawAI/CloudStream-MegaRepo) | Aggregate of multiple repositories. Individual metadata must be checked before counting. | Aggregator, not a unique provider |
| [admknight/cloudstream-personal-bundles](https://github.com/admknight/cloudstream-personal-bundles) | Bundle builder/catalog tooling, not itself a provider pack. | Not a provider |

## Ukrainian providers — separate language group (uk)

Do not mix these into RU totals. The RUUA repository contains Ukrainian entries such as UAFlix, KlonTV, MovieTape, UFDub, Uakino, Unimay, AnimeUA, BambooUA, Coaninet, Serialno, KinoTron, KinoVezha, Eneyida and Cikava Ideya. Their declared language is uk; playback remains untested.

## Test criteria

No source is marked working based solely on a source-code declaration or manifest status. User testing should record domain reachability, catalog/search/detail loading, authorized playback, Russian audio/subtitles, and phone/Android TV/Fire TV usability.

## Legal and technical integration boundary

CloudStream plugin source code and the third-party media service are separate rights questions. The RUUA README declares GPL-3.0 for that repository; preserve attribution and comply with the applicable license if code reuse is legally approved. That license does not grant rights to third-party film/series content or authorize scraping. KinoFlix should integrate official APIs, public-domain content, provider-authorized embeds, or sources with clear reuse and playback permission. Do not copy scraper code or extract hidden media URLs from unlicensed aggregators. For unclear sources, use a clearly labeled external link rather than an in-app stream adapter.

## Current conclusion

- Confirmed unique RU provider IDs: **3** (Anilibria, Filmix, HDrezka).
- Duplicate HDrezka entries across forks: **not additional sources**.
- Confirmed playback-tested providers: **0**.
- Imported into KinoFlix runtime: **0**.
- The APK currently available in the repository release is a pre-existing v1.0.0 build; the documentation-only PR does not change the app binary.
