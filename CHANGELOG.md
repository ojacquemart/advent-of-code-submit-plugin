<!-- Keep a Changelog guide -> https://keepachangelog.com -->

# advent-of-code-submit-plugin Changelog
## [1.1.2]
### Fixed
- Opening a day from the AOC tool window failing in IntelliJ IDEA 2026.3 and later (NoClassDefFoundError: JBCefApp)
- Deprecated platform API usages reported by the plugin verifier (ToolWindowFactory, FileEditorManager.openFileEditor)

## [1.1.1]
### Fixed
- "Submit to AOC" failing to load in IntelliJ IDEA 2026.1 and later (NoClassDefFoundError: RunConfigurationExtension)

## [1.1.0]
### Added
- Show your stars in the AOC tool window: totals per year and stars per day, loaded with the Refresh Stars button (at most once every 15 minutes per page) and updated when an answer is accepted
- Download a puzzle input by right-clicking its day in the AOC tool window, or all available inputs of a year by right-clicking the year

### Changed
- Compatible with IntelliJ IDEA 2025.3 and later, including 2026.3. Requires IDE build 253+ (2025.3); older IDEs stay on 1.0.8
- Open upper bound for supported IDE versions; new IDE releases are now verified automatically

### Fixed
- Never submit the output of a previous run, a failed run or a run that printed nothing
- Detect the year and day from the run configuration main class, including deeper packages and Kotlin `Kt` classes
- Solutions without a year in their path or package target the current event, never one that has not started yet
- Answers containing spaces or special characters are submitted correctly
- The IDE no longer freezes while downloading an input; network errors and expired sessions are reported clearly
- An error page is never saved as a puzzle input
- Closed puzzle tabs release their embedded browser; puzzles open in the system browser when the embedded one is unavailable
- The login state no longer flickers while browsing puzzles

## [1.0.8]
### Added
- Support 12 days of puzzles

## [1.0.7]
### Added
- Add IJ 252 support

## [1.0.6]
### Fixed
- Fix year selection if not in December
 
## [1.0.5]
### Improved
- Better credential storage security
- 
## [1.0.4]
### Fixed
- Better general Download data support
 
## [1.0.3]
### Fixed
- Bug when submitting the answer

## [1.0.2]
### Added
- Add plugin icon file
- Rework session cookie handling
 
## [1.0.1]
### Added
- Renovate IJ plugin platform
 
## [1.0.0]
### Added
- Initial release
