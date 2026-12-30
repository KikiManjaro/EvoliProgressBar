# Changelog

All notable changes to EvoliProgressBar will be documented here.

## [Unreleased]
### Added
- Settings page (`Settings > Tools > Eevee Progress Bar`) to pin the indeterminate Eeveelution or keep it random, and to set the scroll speed from 1 to 4, persisted in `EvoliProgressBarSettings.xml`
- Pure `EvoliSettings` selection and speed logic with dependency-free tests run in CI

### Changed
- README expanded with demo, installation, compatibility and project structure
- CHANGELOG added (this file)

### Fixed
- Removed committed `.DS_Store` files (macOS Finder artifacts)
- `.gitignore` expanded to cover `build/`, `*.class`, `*.jar`, `.DS_Store`, `*.log`

## [1.8] - 2023
- Support IntelliJ 2023.3 and later (`since-build="193"` retained for compatibility)

## [1.7]
- Drop deprecated event listener assignment, remove SwingUtilities, migrate `JBUI.scale` → `JBUIScale.scale`

## [1.6]
- Fix Eevee icon rendering issues

## [1.5]
- Fix plugin description

## [1.4]
- Add Glaceon

## [1.3]
- Fix resource loading and paths

## [1.2]
- Add grass on the determinate bar

## [1.1]
- Better plugin icon and remove white bar while indeterminate

## [1.0]
- Initial Eevee Progress Bar release
