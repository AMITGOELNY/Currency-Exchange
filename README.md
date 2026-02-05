# DolarApp Currency Exchange

A single-screen Android app for converting USDC to Latin American currencies (MXN, ARS, BRL, COP) with real-time exchange rates.

## Features

- Real-time currency conversion with live exchange rates
- Swap between USDC and target currencies
- Pull-to-refresh for rate updates
- Currency selection via bottom sheet

## Tech Stack

### UI
- **Jetpack Compose** with Material3
- **Compose Navigation** (single screen)
- Light/dark theme support

### Architecture
- **Clean Architecture** with domain, data, and presentation layers
- **MVI** (Model-View-Intent) for unidirectional data flow
- **Kotlin Coroutines & Flow** for async operations

### Networking
- **Retrofit** for API calls
- **OkHttp** with logging interceptor
- **Kotlinx Serialization** for JSON parsing

### Dependency Injection
- **Hilt** for compile-time DI

### Testing
- **JUnit** for unit tests
- **Kotest** assertions
- **MockK** for mocking
- **Turbine** for Flow testing
- **Compose UI Testing** for instrumented tests

## Project Structure

```
app/src/main/java/com/dolarapp/exchange/
├── data/
│   ├── di/              # Hilt modules
│   ├── remote/          # Retrofit API, DTOs
│   └── repository/      # Repository implementations
├── domain/
│   ├── model/           # Domain entities
│   ├── repository/      # Repository interfaces
│   └── usecase/         # Business logic
└── presentation/
    ├── exchange/        # Exchange screen + components
    └── theme/           # Material3 theming
```

## Build

```bash
./gradlew assembleDebug
```

## Test

```bash
./gradlew testDebugUnitTest
```
