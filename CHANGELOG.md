# Changelog

## Unreleased

### Added

### Changed

### Deprecated

### Removed

### Fixed

### Security

## 0.8.0

### Changed

- remove Ktor dependency

### Fixed

- issue with `kotlin-coroutines` version conflict

## 0.6.0

### Changed

- Task is now configuration-cache compatible
- Updated dependencies

### Removed

- Groovy DSL snippets from documentation

## 0.5.0

### Changed

- The minimum Gradle version is now 9.0

## 0.4.4

### Changed

- updated several libraries

## 0.4.3

### Fixed

- Handle non-valid SemVer versions on package declarations

## 0.4.1

### Changed

- Simplify `ReportContainer` creation

## 0.4.0

### Changed

- use custom `Reporting` implementation to not rely in `internal` Gradle classes

## 0.3.0

### Added

- Add Json Schema for JSON Report Validation

### Changed

- Move from Reporter to [Report API](https://docs.gradle.org/current/javadoc/org/gradle/api/reporting/Report.html)

### Removed

- All Reporter

## 0.2.0

### Added

- Plain text file report
- JSON file report
- HTML file report
- XML file report

## 0.1.0

### Added

- First iteration - simple `dependencies` check for npm packages
