# Build & Test Commands
**Build**: `./gradlew clean build` | **Debug**: `./gradlew assembleDebug` | **Release**: `./gradlew assembleRelease`
**Unit Tests**: `./gradlew test` | **Single Test**: `./gradlew test --tests "*.ClassNameTest"`
**Lint**: `./gradlew lint` | **Detekt**: `./gradlew detekt` | **Coverage**: `./gradlew testDebugUnitTestCoverage`

# Code Style Guidelines - Kotlin/Android
## Naming: PascalCase classes (`GameEngine`), camelCase functions (`calculateRevenue`), UPPER_SNAKE_CASE constants (`MAX_EMPLOYEES`)
## Imports: Group by Android/Kotlin/third-party/project, explicit imports only, alphabetical order
## Formatting: 4 spaces indent, 120 char lines, trailing commas, opening braces same line
## Types: Use `BigDecimal` for money, `List<Employee>` not `List<*>`, sealed classes for state
## Error Handling: Custom exceptions, `Result<T>` type, user-friendly messages
## Testing: Unit tests with Given/When/Then, descriptive names, 80% coverage minimum
## Financial: Always `BigDecimal`, never `Float/Double` for money calculations
## Performance: Lazy initialization, coroutine cancellation, weak references for callbacks

# Agent Rules
No Cursor rules (.cursor/rules/ or .cursorrules) or Copilot rules (.github/copilot-instructions.md) found.