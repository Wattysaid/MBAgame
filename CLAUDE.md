# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Project Overview

**Business Empire: MBA Tycoon** is a comprehensive business simulation game for Android built with Kotlin and Jetpack Compose. Players manage all aspects of running a business empire including finance, marketing, operations, and strategy with realistic economic simulations and decision-making.

## Build Commands

**Build Project**: `./gradlew clean build` or `gradlew.bat clean build` (Windows)
**Debug Build**: `./gradlew assembleDebug`
**Release Build**: `./gradlew assembleRelease`

**Run Tests**: `./gradlew test`
**Run Single Test**: `./gradlew test --tests "*.ClassName*"`
**Run Instrumented Tests**: `./gradlew connectedAndroidTest`
**Test Coverage**: `./gradlew testDebugUnitTestCoverage`

**Lint**: `./gradlew lint`

## Technology Stack

- **Language**: Kotlin 1.9.10
- **Min SDK**: API 21 (Android 5.0) | **Target SDK**: API 33/34
- **Build System**: Gradle (Kotlin DSL)
- **UI Framework**: Jetpack Compose (Material 3)
- **DI**: Hilt (not fully configured - check for @HiltAndroidApp annotation)
- **Database**: Room
- **Async**: Coroutines & Flow
- **Financial Math**: BigDecimal via `com.ionspin.kotlin:bignum`
- **Charts**: Vico Compose
- **DateTime**: kotlinx-datetime

## Architecture

### Layer Structure

```
app/src/main/java/com/businessempire/mbatycoon/
├── core/                          # Shared infrastructure
│   ├── data/                      # Data layer implementations
│   │   ├── database/              # Room database, DAOs, entities
│   │   ├── repository/            # Repository implementations
│   │   └── network/               # API services (optional)
│   ├── domain/                    # Business logic
│   │   ├── models/                # Domain models (Company, GameState, etc.)
│   │   ├── repository/            # Repository interfaces
│   │   └── usecases/              # Use cases
│   ├── di/                        # Hilt dependency injection modules
│   └── utils/                     # Utilities and helpers
├── features/                      # Feature modules (MVVM)
│   ├── finance/                   # Financial management
│   ├── marketing/                 # Marketing & campaigns
│   ├── operations/                # Production & supply chain
│   ├── strategy/                  # Strategic decisions
│   └── economics/                 # Economic indicators
├── game/                          # Game engine
│   ├── engine/                    # Core game loop, time manager
│   ├── simulation/                # Simulators (Company, Market, Economy)
│   ├── events/                    # Event system
│   └── goals/                     # Goal/achievement system
└── ui/                            # Shared UI
    ├── components/                # Reusable composables
    ├── theme/                     # Material theming
    └── navigation/                # Navigation graph
```

### Key Patterns

- **Clean Architecture**: Domain layer independent of framework details
- **MVVM**: ViewModels expose `StateFlow<UiState>` to composable screens
- **Repository Pattern**: Abstracts data sources (Room, network, DataStore)
- **Dependency Injection**: Hilt manages dependencies (modules in `core/di/`)

## Game Engine Architecture

The game operates on a **real-time simulation loop** managed by `GameEngine`:

1. **TimeManager**: Advances in-game time (configurable speed: normal/fast/very fast)
2. **Game Loop**: Processes daily ticks → updates simulations → triggers events → checks goals
3. **Simulators**:
   - `CompanySimulator`: Daily revenue/costs, employee morale, loan payments
   - `MarketSimulator`: Economic cycles (expansion/peak/contraction/trough), demand fluctuations
   - `EconomySimulator`: Inflation, interest rates, market conditions
4. **Event System**: Triggers random/scheduled events based on game state
5. **Goal Manager**: Tracks progress toward objectives

**Critical Time Events**:
- **Daily**: Revenue calculation, cost deduction, simulation updates
- **Monthly**: Financial statements, salaries, loan payments, employee morale
- **Quarterly**: Market share recalculation, investor events, reports

## Financial System

**CRITICAL RULE**: All monetary values MUST use `BigDecimal` (from `com.ionspin.kotlin:bignum`), never `Float` or `Double`. This prevents rounding errors in financial calculations.

### Financial Statements

The system generates complete financial statements with three core reports:

1. **Income Statement**: Revenue, COGS, operating expenses, EBITDA, EBIT, net income
2. **Balance Sheet**: Assets (current, fixed, intangible), Liabilities (current, long-term), Equity
3. **Cash Flow Statement**: Operating, investing, financing activities

### Financial Calculators

Located in `game/engine/`:

- **FinancialCalculator**: NPV, IRR, WACC, payback period, ROI, break-even
- **InvestmentCalculator**: Analyzes investment projects with sensitivity analysis
- **RatioCalculator**: Liquidity, profitability, leverage, efficiency ratios
- **BankingService**: Credit scoring, loan applications, debt management
- **TaxCalculator**: Tax calculations
- **CurrencyConverter**: Multi-currency support
- **ProfitLossTracker**: P&L tracking

## Code Style Guidelines

**Naming**:
- Classes: `PascalCase` (e.g., `GameEngine`, `FinancialCalculator`)
- Functions/variables: `camelCase` (e.g., `calculateRevenue`, `currentBalance`)
- Constants: `UPPER_SNAKE_CASE` (e.g., `MAX_EMPLOYEES`, `DEFAULT_RATE`)

**Types**:
- Use explicit types for domain models
- Use `sealed class` for state/result types
- Collections: `List<Employee>` not `List<*>`

**Imports**: Group by Android → Kotlin stdlib → Third-party → Project, alphabetical order

**Formatting**: 4 spaces indent, 120 char line limit, trailing commas in multi-line lists

**Error Handling**:
- Custom exceptions for domain errors
- Use `Result<T>` type for operations that can fail
- Provide user-friendly error messages in ViewModels

**Testing**:
- Unit tests follow Given/When/Then pattern
- Test names describe behavior: `calculateNPV_withPositiveCashFlows_returnsPositiveValue()`
- Minimum 80% coverage for business logic
- Use MockK for mocking, Truth for assertions, Turbine for Flow testing

## Module-Specific Notes

### Finance Module (`features/finance/`)

- All models use `BigDecimal` for money
- Investment analysis includes NPV, IRR, MIRR, sensitivity analysis
- Banking system simulates credit scoring (300-850 range) and loan approval
- Financial ratios cover liquidity, profitability, leverage, efficiency, valuation

### Marketing Module (`features/marketing/`)

- Campaign management with ROI tracking
- Customer segmentation engine
- A/B testing simulator
- Brand value calculator
- Marketing analytics engine

### Operations Module (`features/operations/`)

- Production planning system
- Inventory management with EOQ calculations
- Supply chain optimization
- Quality control system with defect tracking

### Game Simulation (`game/simulation/`)

- `CompanySimulator.processDaily()`: Returns `DailyResult` with updated company state and notifications
- Market conditions affect revenue via demand multipliers
- Seasonal adjustments apply to certain industries (e.g., retail gets 1.3x in winter)
- Employee morale affects productivity

## Database Schema

Room database (`core/database/GameDatabase.kt`) with entities:
- `CompanyEntity`: Core company data
- `GameStateEntity`: Save game state
- `FinancialStatementEntity`: Historical financial statements
- `MarketingCampaignEntity`: Marketing campaigns
- `OperationsDataEntity`: Operations metrics
- `ApiCacheEntity`: API response cache

Type converters in `Converters.kt` handle `BigDecimal`, `LocalDateTime`, enums, and complex objects.

## Testing Strategy

**Unit Tests** (`app/src/test/`):
- Financial calculations accuracy
- Game engine logic
- Simulator behavior
- Repository logic with in-memory Room

**Integration Tests** (`app/src/androidTest/`):
- Database operations
- UI workflows
- Cross-module interactions

**Performance Tests**:
- Game loop efficiency
- Database query performance

## Common Gotchas

1. **Hilt Setup**: Ensure `@HiltAndroidApp` is on Application class and `@AndroidEntryPoint` on Activities
2. **BigDecimal Math**: Always use BigDecimal operations, never convert to Double for calculations
3. **Game Loop**: Runs in `CoroutineScope(Dispatchers.Default)` - don't block it with heavy operations
4. **Time Manager**: Game speed affects tick delay but not simulation logic
5. **Room Migrations**: Schema changes require migration strategies (schema exported to `app/schemas/`)
6. **Compose Navigation**: Use `NavController` passed down from `MainActivity`

## Development Workflow

1. **New Feature**: Start in `features/` with ViewModel + Screen, add domain models to `core/domain/models/`
2. **Business Logic**: Put calculations/services in `game/engine/` or feature-specific calculators
3. **Data Layer**: Add DAOs to `core/data/database/dao/`, entities to `core/database/entities/`
4. **Dependency Injection**: Register in appropriate module (`AppModule`, `RepositoryModule`, `ServiceModule`, `NetworkModule`)
5. **Testing**: Write unit tests alongside implementation, integration tests for workflows

## Reference Documentation

Key documentation files in project root:
- `README.md`: Project overview and features
- `projectSetup.md`: Initial setup and dependencies
- `gameEngine.md`: Game engine implementation details
- `financialModule.md`: Financial system deep dive
- `database.md`: Database schema and setup
- `testingGuide.md`: Testing strategies and examples
- `uiscreens.md`: UI screen specifications
- `AGENTS.md`: Build/test commands and code style rules
