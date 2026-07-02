# Changelog

All notable changes to DebugDeck are documented here.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.1.0/), and this project
adheres to [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

## [Unreleased]

## [0.1.0-alpha01] - 2026-07-02

### Added

- Initial release: `DebugDeckInterceptor` (OkHttp) capturing traffic into a local Room database,
  a Jetpack Compose dashboard/network-inspector/detail UI, shake-to-open and notification
  launch, header redaction with tap-to-reveal, cURL export, and share.
- Published as two artifacts with an identical public API: `debugdeck` (full implementation) and
  `debugdeck-no-op` (does nothing, for release builds).

[Unreleased]: https://github.com/MK-Global-Tech-Ventures/DebugDeck/compare/v0.1.0-alpha01...HEAD
[0.1.0-alpha01]: https://github.com/MK-Global-Tech-Ventures/DebugDeck/releases/tag/v0.1.0-alpha01
