# KinoFlix — CloudStream Russian-language plugin research

This is a research inventory for manual review. It does NOT import CloudStream plugins, execute third-party code, or enable playback in KinoFlix.

## Repository candidates

| Repository | What was verified | KinoFlix status |
|---|---|---|
| https://github.com/recloudstream/extensions | Official CloudStream extension repository; README confirms it is a collection of CloudStream 3 extensions. | Framework/reference only; no Russian movie provider confirmed from README |
| https://github.com/hexated/cloudstream-extensions-multilingual | Non-English plugin repository; README points to the official community repository index at https://recloudstream.github.io/repos/. | Inspect individual plugin source and license before any use |
| https://github.com/Blatzar/cloudstream-extensions | Code search found an HDrezkaProvider implementation. | Third-party provider code; rights/terms and current operation not verified |
| https://github.com/AniFOSS/CloudStream-3 | Code search found an HDrezkaProvider in the app source. | Fork/app source, not a standalone KinoFlix provider pack |
| https://github.com/ManusClawAI/CloudStream-MegaRepo | README claims 352 unique extensions combined from 31 source repositories; lists the official repo and multiple community repos. | Unverified community aggregation; inspect plugin metadata, licenses, provenance and safety individually |
| https://github.com/admknight/cloudstream-personal-bundles | README describes a read-only personal bundle builder for the separate Adam Knight MegaRepo catalog. | Not a provider repository; useful only for understanding repository manifests and selection |

## Russian-language provider names found in code search

- HDrezkaProvider — code matches exist in multiple CloudStream-related repositories. A code match does not establish that the source is authorized, online, or functional.
- Other Russian-language providers must be discovered from each repository's current plugin manifest and source metadata. Do not infer language from a provider's name.

## Manual test checklist

For each candidate plugin/provider, record:
- [ ] Repository and exact source file
- [ ] License and permission to reuse/redistribute
- [ ] Declared language is Russian (ru)
- [ ] Provider domain is reachable
- [ ] Catalog/search pages load
- [ ] A sample title page loads
- [ ] Playback is authorized and works without bypassing DRM, login, paywall, geo-blocks or anti-bot controls
- [ ] Android phone playback
- [ ] Android TV / Fire TV remote navigation and playback
- [ ] Subtitles/audio tracks behave correctly

## Integration boundary

KinoFlix may integrate official APIs, provider-authorized embeds, public-domain content, or sources for which reuse and playback rights are clear. Do not copy third-party scraper code or extract hidden media URLs from unlicensed aggregators. Where authorization is unclear, the safe option is a clearly labeled external link, not an in-app stream adapter.

## Current status

Research list only. No CloudStream plugin has been installed in KinoFlix and no provider has been marked working. User testing is required before a source can be promoted to supported.
