# NomNow Core infrastructure, custom design system, authentication, and home discovery (Slices 1emitting locally cached Room entities immediately ($< 15\text{ms}$ UI render) while syncing fresh data from remote REST APIs in the background, complete with TTL invalidation ($30\text{ min}$), `ConnectivityManager` network monitoring, and exponential backoff retries.
* **Incremental Dependency Injection:** Engineered with a centralized manual DI graph (`AppContainer` + custom `ViewModelProvider.Factory` instances) during feature development to maintain explicit dependency visibility, with a dedicated refactoring phase scheduled to migrate to **Dagger Hilt**.
* **Custom Design System ("Warm Minimalist Premium"):** Built from scratch with 15 semantic light/dark color tokens, custom typography scales (`Plus Jakarta Sans` & `Inter`), `CompositionLocal` spacing/radii systems, and 13 reusable Compose UI components.

---

## System Architecture

```mermaid
graph TD
   subgraph Presentation["1. Presentation Layer (Jetpack Compose & State)"]
       UI["Compose Screens<br/>(Home, RestaurantDetails, Cart, Tracking)"]
       VM["ViewModels<br/>(StateFlow&lt;UiState&gt; + SharedFlow&lt;UiEvent&gt;)"]
       UI -->|"User Intents"| VM
       VM -->|"Immutable State & Events"| UI
   end

   subgraph Domain["2. Domain Layer (Pure Kotlin Business Logic)"]
       UC["Use Cases<br/>(Single-Responsibility Business Rules)"]
       RI["Repository Interfaces<br/>(Data Contracts)"]
       DM["Domain Models<br/>(User, Restaurant, MenuItem, CartItem, Order)"]
       VM --> UC
       UC --> RI
       UC -.-> DM
   end

   subgraph Data["3. Data Layer (Persistence & Networking)"]
       RImpl["Repository Implementations<br/>(Offline-First Coordination)"]
       Mappers["DTO & Entity Mappers"]
       subgraph Local["Local Storage"]
           Room[("Room Database<br/>Cart, Cache, Search History")]
           DS[("Preferences DataStore<br/>Session, Theme, Onboarding")]
       end
       subgraph Remote["Remote Data Sources"]
           Retrofit["Retrofit + OkHttp<br/>Restaurants, Menus, PayMob"]
           Firebase["Firebase Suite<br/>Auth, Firestore Real-Time, FCM"]
       end
       RImpl -.->|"Implements"| RI
       RImpl --> Local
       RImpl --> Remote
       Local --> Mappers
       Remote --> Mappers
   end

   AppContainer["AppContainer (Manual DI Graph)"] -.->|"Wires Dependencies"| VM
   AppContainer -.-> UC
   AppContainer -.-> RImpl
```

---

## Tech Stack

| Category | Technologies |
| :--- | :--- |
| **Language & Concurrency** | Kotlin `2.0.0`, Coroutines, `StateFlow`, `SharedFlow` |
| **UI & Design System** | Jetpack Compose (Material 3), Navigation Compose `2.8+`, Coil `2.7+`, Custom Theme Tokens |
| **Architecture & DI** | Clean Architecture, MVVM, Manual DI (`AppContainer` $\rightarrow$ planned Hilt migration) |
| **Local Persistence** | Room Database `2.6+` (KSP), Preferences DataStore |
| **Networking & Backend** | Retrofit `2.11+`, OkHttp `4.12+` (Auth Interceptor), Gson, Firebase Auth, Cloud Firestore, Realtime DB, FCM |
| **Payments & Maps** | PayMob Sandbox Gateway (WebView callback interception), Google Maps Compose |
| **Testing** | JUnit 5, MockK, Turbine (Flow testing), Compose UI Test, Espresso |

---

## Project Structure

```text
app/src/main/java/com/example/nomnow_app/
MainActivity.kt                  # Single-activity host with edge-to-edge theming
core/                            # Shared cross-cutting infrastructure
di/AppContainer.kt           # Centralized dependency graph
local/                       # Room AppDatabase, TypeConverters, DataStore prefs
network/                     # RetrofitClient, AuthInterceptor, NetworkMonitor, RetryPolicy
utils/                       # Result<T> wrapper, Constants, Injectable CoroutineDispatchers
domain/                          # Pure Kotlin business layer (No Android dependencies)
model/                       # Core domain entities (Restaurant, MenuItem, CartItem, Order, etc.)
repository/                  # Repository contracts/interfaces
usecase/                     # Granular use cases grouped by feature (auth, restaurant, cart, order, profile)
data/                            # Data implementations & external integrations
local/                       # Room Entities & DAOs (CartDao, RestaurantCacheDao, SearchHistoryDao)
remote/                      # Retrofit APIs, Firebase DataSources, DTOs, and Domain Mappers
repository/                  # Repository implementations enforcing caching & business rules
presentation/                    # Jetpack Compose UI layer
    components/                  # 13 reusable design system components (NomButton, ShimmerSkeleton, etc.)
    common/                      # UiState<T> & UiEvent definitions
    auth/                        # Sign-In & Sign-Up screens + ViewModels
    Foundation & Package Unification:** Gradle KSP setup, dependency catalog, domain model decoupling, and clean compilation baseline.
- [x] **Slice 1 Authentication Flow:** Full MVVM auth pipeline (`SignIn`, `SignUp`, `ForgotPassword`, session persistence) with input validation use cases.
- [x] **Slice 3 Restaurant Details & Menu Customization *(In Progress)*:** Synchronized category tab scrolling, Delivery/Pickup mode toggle, and `ItemDetailSheet` supporting single-choice (`Radio`) and multi-choice (`Checkbox`) customization groups with dynamic price calculation.
- [ ] **Slice 5 Checkout & PayMob Integration:** Order creation pipeline and sandbox payment WebView with redirect URL interception.
- [ ] **Slice 7 Profile & Address Management:** User profile CRUD, interactive Google Maps address picker, and dynamic Dark/Light theme switching.
- [ ] **Slice 9 Dagger Hilt Migration:** Refactoring manual `AppContainer` factories into `@HiltViewModel` and `@InstallIn(SingletonComponent::class)` modules.

---

## Getting Started

### Prerequisites
* **Android Studio** Ladybug (`2024.2.1`) or newer
* **JDK 17**
* **Android SDK** (`minSdk 26`, `targetSdk 35`)

### Local Setup & Build
1. **Clone the repository:**
  ```bash
  git clone https://github.com/<your-username>/NomNow.git
  cd NomNow
  ```
2. **Configure API & Firebase Keys:**
  * Place your `google-services.json` inside `app/` (or run with the built-in mock authentication repository enabled for local development).
  * Add your Google Maps API key to `local.properties`:
    ```properties
    MAPS_API_KEY=your_google_maps_api_key_here
    ```
3. **Build Debug APK via Terminal:**
  ```bash
  ./gradlew assembleDebug
  ```
4. **Run Unit Tests:**
  ```bash
  ./gradlew testDebugUnitTest
  ```

---

## Testing Strategy

* **Domain Layer:** Pure JUnit 5 + MockK unit tests verifying business rules (e.g., cart restaurant-mismatch detection, customization selection bounds, promo discount calculation).
* **Data Layer:** In-memory Room database tests for DAO queries and repository cache-fallback verification.
* **Presentation Layer:** ViewModel state transition tests using Kotlin Coroutines Test & **Turbine** to assert `StateFlow` emissions.

---

## License

This project is proprietary and maintained by its author for active software engineering development.
