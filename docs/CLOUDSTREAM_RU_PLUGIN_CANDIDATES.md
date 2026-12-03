# KinoFlix — CloudStream RU/UA plugin research inventory

This is a research inventory for manual review. It does NOT import CloudStream plugins, execute third-party code, or enable playback in KinoFlix. Provider code is not proof of authorization, uptime, or successful playback.

## Strongest repository for Russian/Ukrainian discovery

### CloudStream RUUA Extensions
- Repository: https://github.com/lxnhere/cloudstream-ruua-extensions
- README: https://github.com/lxnhere/cloudstream-ruua-extensions/blob/master/README.md
- Upstream attribution: https://github.com/lxnhere/cloudstream-ruua-extensions/blob/master/UPSTREAM.md
- Manifest: https://raw.githubusercontent.com/lxnhere/cloudstream-ruua-extensions/master/repo.json
- Builds branch: https://github.com/lxnhere/cloudstream-ruua-extensions/tree/builds
- License declared in README: GPL-3.0
- README describes it as a curated repository for Russian and Ukrainian audio providers. It says Russian providers were selected from the hexated lineage and Ukrainian providers from CakesTwix.

### Providers explicitly declaring Russian (ru) in source

These names were verified by GitHub code search against the RUUA repository; language is the provider's declared language, not an independent test of available audio tracks.

| Provider | Declared language | Content category | Source |
|---|---|---|---|
| Anilibria | ru | Anime | https://github.com/lxnhere/cloudstream-ruua-extensions/blob/master/Anilibria/src/main/kotlin/com/hexated/Anilibria.kt |
| Filmix | ru | Movies / series | https://github.com/lxnhere/cloudstream-ruua-extensions/blob/master/FilmixProvider/src/main/kotlin/com/lagradost/FilmixProvider.kt |
| HDrezka | ru | Movies / series / anime / Asian drama | https://github.com/lxnhere/cloudstream-ruua-extensions/blob/master/HDrezkaProvider/src/main/kotlin/com/hexated/HDrezkaProvider.kt |

### Providers explicitly declaring Ukrainian (uk) — separate optional group

Do not mix these into the Russian-only filter. They may be useful if KinoFlix later offers a Ukrainian category.

| Provider | Source |
|---|---|
| UAFlix | https://github.com/lxnhere/cloudstream-ruua-extensions/blob/master/UAFlixProvider/src/main/kotlin/com/lagradost/UAFlixProvider.kt |
| KlonTV | https://github.com/lxnhere/cloudstream-ruua-extensions/blob/master/KlonTVProvider/src/main/kotlin/com/lagradost/KlonTVProvider.kt |
| MovieTape | https://github.com/lxnhere/cloudstream-ruua-extensions/blob/master/MovieTapeProvider/src/main/kotlin/com/lagradost/MovieTapeProvider.kt |
| UFDub | https://github.com/lxnhere/cloudstream-ruua-extensions/blob/master/UFDubProvider/src/main/kotlin/com/lagradost/UFDubProvider.kt |
| Uakino | https://github.com/lxnhere/cloudstream-ruua-extensions/blob/master/UakinoProvider/src/main/kotlin/com/lagradost/UakinoProvider.kt |
| Unimay | https://github.com/lxnhere/cloudstream-ruua-extensions/blob/master/UnimayProvider/src/main/kotlin/com/lagradost/UnimayProvider.kt |
| AnimeUA | https://github.com/lxnhere/cloudstream-ruua-extensions/blob/master/AnimeUAProvider/src/main/kotlin/com/lagradost/AnimeUAProvider.kt |
| BambooUA | https://github.com/lxnhere/cloudstream-ruua-extensions/blob/master/BambooUAProvider/src/main/kotlin/com/lagradost/BambooUAProvider.kt |
| Coaninet | https://github.com/lxnhere/cloudstream-ruua-extensions/blob/master/CoaninetProvider/src/main/kotlin/com/lagradost/CoaninetProvider.kt |
| Serialno | https://github.com/lxnhere/cloudstream-ruua-extensions/blob/master/SerialnoProvider/src/main/kotlin/com/lagradost/SerialnoProvider.kt |
| KinoTron | https://github.com/lxnhere/cloudstream-ruua-extensions/blob/master/KinoTronProvider/src/main/kotlin/com/lagradost/KinoTronProvider.kt |
| KinoVezha | https://github.com/lxnhere/cloudstream-ruua-extensions/blob/master/KinoVezhaProvider/src/main/kotlin/com/lagradost/KinoVezhaProvider.kt |
| Eneyida | https://github.com/lxnhere/cloudstream-ruua-extensions/blob/master/EneyidaProvider/src/main/kotlin/com/lagradost/EneyidaProvider.kt |
| Cikava Ideya | https://github.com/lxnhere/cloudstream-ruua-extensions/blob/master/CikavaIdeyaProvider/src/main/kotlin/com/lagradost/CikavaIdeyaProvider.kt |

## Other CloudStream repositories checked

| Repository | Verified finding | Assessment |
|---|---|---|
| https://github.com/recloudstream/extensions | Official CloudStream extension collection. | Framework/reference; no Russian film provider confirmed from README |
| https://github.com/hexated/cloudstream-extensions-multilingual | Contains an HDrezka provider declaring ru; other sampled providers declare tl/es/id/pl/hi. | Useful for further language-filtered research |
| https://github.com/Blatzar/cloudstream-extensions | Contains HDrezka declaring ru and Uakino declaring uk. | Duplicate lineage; do not count as separate unique provider |
| https://github.com/NivinCNC/CNCVerse-Cloud-Stream-Extension | README lists HDrezkaProvider and many other plugins, but the README table does not establish their language. | Only HDrezka is currently confirmed RU from code search; do not label the other entries Russian |
| https://github.com/AniFOSS/CloudStream-3 | App fork contains an HDrezka provider source file. | App source, not a standalone provider repository |
| https://github.com/ManusClawAI/CloudStream-MegaRepo | README claims 352 unique extensions combined from 31 source repositories. | Community aggregation; per-plugin language, license, provenance and safety remain unverified |
| https://github.com/admknight/cloudstream-personal-bundles | Read-only personal bundle builder for a separate MegaRepo catalog. | Not a provider repository |

## KinoFlix manual test checklist

For each candidate:
- [ ] Verify the repository license and upstream attribution.
- [ ] Confirm reuse and redistribution rights for the provider code and the target service.
- [ ] Confirm declared language (ru or uk) and actual audio/subtitle options.
- [ ] Verify the source domain is reachable.
- [ ] Check catalog, search and title detail pages.
- [ ] Test playback only where the provider/source is authorized; do not bypass DRM, login, paywalls, geo-blocks or anti-bot controls.
- [ ] Test on Android phone.
- [ ] Test Android TV / Fire TV remote navigation.
- [ ] Check subtitles, audio tracks, resume and player handoff.

## Integration boundary

KinoFlix may integrate official APIs, provider-authorized embeds, public-domain content, or sources for which reuse and playback rights are clear. Do not copy third-party scraper code or extract hidden media URLs from unlicensed aggregators. Where authorization is unclear, the safe option is a clearly labeled external link, not an in-app stream adapter.

## Current status

Research list only. No CloudStream plugin has been installed in KinoFlix, and no provider is marked as working. The RUUA repository's README declares GPL-3.0, but each upstream provider and target content service still needs a separate rights/terms review. User testing is required before a source can be promoted to supported.
