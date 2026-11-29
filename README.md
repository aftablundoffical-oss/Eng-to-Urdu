# Lexi — English to Urdu Offline Dictionary (fixed + enhanced)

## Run
1. Install JDK 17 or newer and Maven.
2. Open this folder in IntelliJ IDEA (as Maven project).
3. Run `offlinetranslator.TranslatorApp` OR terminal: `mvn javafx:run`

## Fixes and features
- Resource-based dictionary loading (no hard-coded Windows paths)
- UTF-8 support for Urdu
- Updated Maven/JavaFX configuration
- Search with Enter key
- Reset button, copy translation, favorites toggle, recent searches
- Dark/light theme switch
- Improved responsive JavaFX UI
- Existing dictionary JSON preserved

Note: favorites are currently session-only (not persisted); the app is fully offline.
