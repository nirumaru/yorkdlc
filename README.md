# York DLC — README

York Developer's Lunch Club app. Records restaurant visits, meals, and scores.

---

## Features

- **Register** with username, display name, and password
- **Login** with username/password or biometrics (fingerprint/face)
- **Restaurants** — browse the 10 York restaurants with images, descriptions, address, and your average score
- **Restaurant detail** — full description, photos, menu, your previous meals, and average scores
- **Record a meal** — pick menu items, give each a flavour score (1–5) and price score (1–5), then confirm or edit before saving
- **My Meals** — all your meals listed by date with restaurant and average scores
- **Meal detail** — individual item scores; tap through to the restaurant page
- **Per-user data** — each user only sees their own meals
- **Logout** from the Profile screen
- **Language support** — English, Spanish (es), French (fr)

---

## How to Run Tests

### Unit tests (run on JVM — fast)

```bash
./gradlew test
```

Test classes are in `app/src/test/`.

### Instrumentation, integration, and end-to-end tests (run on a device or emulator)

```bash
./gradlew connectedAndroidTest
```

Test classes are in `app/src/androidTest/`.

---

## Test Alignment

### Unit tests (`app/src/test/`)

| Test class | What it tests | Test plan area |
|---|---|---|
| `AuthRepositoryTest` | Login succeeds with correct credentials; fails with wrong ones | TC-LOGIN-01, TC-LOGIN-02 |
| `PasswordVerificationTest` | BCrypt hash verification is correct | TC-LOGIN-02 |
| `RegistrationValidationTest` | Duplicate usernames are rejected | TC-REG-01 |
| `RestaurantFlavourAverageTest` | Per-restaurant average flavour score is computed correctly | TC-SCORE-01 |
| `MealOverallAverageTest` | Overall meal average across flavour and price is computed correctly | TC-SCORE-02 |
| `ZeroVisitsScoreTest` | Restaurants with no visits show N/A (0.0) | TC-SCORE-03 |

### Instrumentation tests (`app/src/androidTest/instrumentation/`)

| Test class | What it tests | Test plan area |
|---|---|---|
| `BiometricPromptTest` | Login screen shows username, password fields, and error messages | TC-LOGIN-01, TC-LOGIN-02 |
| `RegisterFormValidationTest` | Registration form validates required fields | TC-REG-01 |
| `MealConfirmationEditTest` | User can edit a meal before confirming it | TC-MEAL-CONFIRM-01 |
| `StarRatingControlTest` | Flavour and price seekbars work correctly | TC-SCORE-01, TC-SCORE-02 |

### Integration tests (`app/src/androidTest/integration/`)

| Test class | What it tests | Test plan area |
|---|---|---|
| `LogoutTest` | Logout clears the session and returns to login | TC-LOGOUT-01 |
| `UserIsolationTest` | User A cannot see User B's meals | TC-USER-ISOLATION-01 |
| `MealPersistenceTest` | Recorded meals are saved and reloaded correctly | TC-MEAL-PERSIST-01 |
| `RestaurantAverageRecomputeTest` | Restaurant average score updates after a new meal is added | TC-SCORE-01 |
| `LanguageSwitchTest` | App text changes when device language is switched | TC-LANG-01 |

### End-to-end tests (`app/src/androidTest/e2e/`)

| Test class | What it tests | Test plan area |
|---|---|---|
| `HappyPathTest` | Full journey: register → browse restaurants → record meal → view meal detail | TC-E2E-HAPPY-01 |
| `ContextualBackTest` | Back navigation works from Meal Detail to both Restaurant Detail and My Meals | TC-NAV-01 |
| `HistoricMealImmutabilityTest` | Historic meals cannot be edited | TC-MEAL-IMMUTABLE-01 |
| `OfflineSyncTest` | App works with local Room database (no network required) | TC-OFFLINE-01 |
| `UnauthAccessTest` | Unauthenticated users cannot reach protected screens | TC-AUTH-GUARD-01 |

---

## Notes

- Min Android SDK: 24 (Android 7.0)
- Language: Kotlin
- Architecture: MVVM with Room, Navigation Component, and Hilt-style manual DI
- Biometric login is shown only if the device supports biometrics and a user has previously logged in with a password
- Database version: 3 (migrations from v1 and v2 are included)
- No internet access is required — all data is stored locally
