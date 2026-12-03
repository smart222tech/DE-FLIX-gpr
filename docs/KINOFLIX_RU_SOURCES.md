# KinoFlix — Russian-language legal sources

This document records sources that can be integrated without scraping unauthorized copies or bypassing access controls.

## Integration rules

- Use official catalog pages, official APIs, or provider-approved embed players only.
- Do not extract hidden media URLs, bypass DRM, paywalls, login checks, geo-restrictions, or anti-bot controls.
- Show a provider badge and open the official player/page when direct playback is not explicitly supported.
- Treat availability, language, subtitles, and playback support as per-title properties; do not assume every item is available in every country.
- Before adding a native adapter, verify the provider's current terms, API/embed documentation, and playback behavior on Android TV / Fire TV.

## Candidate Russian-language providers

| Provider | Content | Integration approach | Status |
|---|---|---|---|
| Mosfilm Online Cinema | Soviet and Russian feature films | Official catalog and provider-authorized playback only | Candidate; verify embed/API terms |
| Mosfilm official YouTube channel | Officially published films and clips | YouTube player / official video links | Candidate; use official channel content |
| Mosfilm official RuTube channel | Officially published films and clips | RuTube embed/player or official links | Candidate; verify Android TV playback |
| Mosfilm official VK page/video presence | Official studio releases | Official VK video links/player | Candidate; verify embed terms |
| Культура.РФ — Кино / Смотреть | Films, documentaries, performances, lectures | Official catalog and provider-authorized player | Candidate; verify embed/API terms |
| СМОТРИМ (VGTRK) | Russian TV programmes, series, documentaries and films | Official app/site/player or documented integration | Candidate; verify rights and playback availability |
| Первый канал | Official programmes, documentaries and selected films | Official catalog/player or deep link | Candidate; verify per-title rights |

## Official starting points

- Mosfilm cinema: https://mosfilm.ru/cinema/
- Mosfilm official site: https://mosfilm.ru/
- Mosfilm official YouTube: https://www.youtube.com/@MosfilmRuOfficial
- Mosfilm official RuTube: https://rutube.ru/u/MosfilmOfficial
- Mosfilm official VK: https://vk.com/mosfilm_official
- Культура.РФ watch: https://www.culture.ru/watch
- Культура.РФ cinema: https://www.culture.ru/live/cinema
- СМОТРИМ: https://smotrim.ru/
- Первый канал: https://www.1tv.ru/

## Not included

Unofficial aggregators and sites that appear to distribute copyrighted films without clear authorization are not added as playable providers. Examples include unauthorized mirrors and third-party scraping extensions. They may be studied for general UX patterns, but their catalogs or streams must not be copied into KinoFlix.

## Implementation status

This is a source research and integration-planning document. It does **not** claim that native adapters or playback integrations have already been implemented. Each candidate must pass a rights/terms review and an Android TV / Fire TV playback test before being marked supported.
