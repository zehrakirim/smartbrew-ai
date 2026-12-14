# Task B: Code Generation, Architecture & Conversation Log

**Model Used:** Google Gemini (via Antigravity AI Assistant)  
**GitHub Repository:** https://github.com/zehrakirim/smartbrew-ai  
**Target Language & Version:** Java 21 LTS (pure standard library, zero third-party dependencies for maximum portability across evaluation machines).

---

## 1. Selected 10 Core Functionalities (Traceable to Task A)

1. **F1 — User Registration, Credential/NFC Login & 3-Attempt Lockout** (`FR1`, `NFR3`)
2. **F2 — Allergen Profile Management & Automatic Beverage Flagging** (`FR3`, preserved from `G21Lab2`)
3. **F3 — Menu Category Browsing, Nutritional Info & Depleted Ingredient Blocking** (`FR2`)
4. **F4 — Real-Time Beverage Customization & Live Price/Nutrition Recalculation** (`FR4`)
5. **F5 — Saved Custom Recipes & One-Touch Ordering** (`FR5`)
6. **F6 — Context-Aware Recommendations (Time, Weather, History) & Dynamic Menu Reordering** (`FR6`, `NFR2`)
7. **F7 — Privacy-Preserving In-Memory Mood Analysis & Modular Local LLM Barista** (`FR7`, `FR8`, `NFR1`, `NFR5`)
8. **F8 — Order Confirmation, Multi-Method Payment & Offline Graceful Fallback** (`FR9`, `FR10`, `NFR2`)
9. **F9 — Automatic Transaction History & Digital Receipts (ASCII QR / Email)** (`FR9`, `FR11`)
10. **F10 — Secure Admin Mode, Ingredient Refills, Bin Overflow Halt & Diagnostic Event Logs** (`FR12`–`FR15`, `NFR3`, `NFR4`)

---

## 2. LLM Code Generation Conversation Log (Task B)

> Included per Assignment 3 instructions: *"In case of complete code generation, you need to add the conversation."*

### Turn 1 — Toolchain Verification & Language Selection
- **User Prompt:** Requested Java implementation (`"java"`) and supplied Assignment 2 (`G21Lab2`) artifacts.
- **Assistant Action & Analysis:** Verified local toolchain (`java 21.0.10`, `javac 21.0.10`, `git 2.39.5`; Maven/Gradle not pre-installed). Decided on a **zero-dependency pure Java 21 architecture** (`edu.mdu.smartbrew`) with standard `pom.xml`, `Dockerfile`, and `run.sh` so the project compiles and runs identically on any independent evaluation machine.

### Turn 2 — Domain Model Generation (`edu.mdu.smartbrew.model`)
- **Generation Prompt / Design Spec:** Generate strongly typed domain entities and enums covering allergens, beverage categories, milk/strength/temperature/syrup options with pricing/nutrition metadata, user profiles (3-attempt lockout, prepaid balance, saved recipes, order history), transaction records, diagnostic events, and recommendation results. Every constructor and method must carry Javadocs specifying **Purpose**, **Inputs (`@param`)**, and **Outputs (`@return`)**.
- **Generated Files:** `Allergen.java`, `BeverageCategory.java`, `MilkType.java`, `CoffeeStrength.java`, `Temperature.java`, `SyrupType.java`, `PaymentMethod.java`, `ReceiptMethod.java`, `MoodState.java`, `TimeOfDay.java`, `WeatherCondition.java`, `Ingredient.java`, `Beverage.java`, `BeverageCustomization.java`, `SavedRecipe.java`, `UserProfile.java`, `TransactionRecord.java`, `DiagnosticEvent.java`, `NutritionSummary.java`, `RecommendationResult.java`.

### Turn 3 — Core Service Layer & Controller Facade (`edu.mdu.smartbrew.service`)
- **Generation Prompt / Design Spec:** Implement cohesive service modules realizing all 10 selected functionalities without duplicated logic:
  - `InventoryAndMaintenanceService`: threshold blocking, deduction, refills to max capacity, 80% bin warning + 100% overflow brew halt, simulated hardware faults (`"Grinder Jammed"`, `"Water Heater Fault"`), and event logging.
  - `AuthenticationService`: registration, credential + NFC login, 3-attempt lockout, and admin auth (`KEY`, `NFC`, `PIN`).
  - `MenuAndCustomizationService`: category browsing, real-time price/nutrition calculation, dynamic allergen conflict detection, and saved custom recipe CRUD.
  - `RecommendationService`: scoring by time of day, weather API, and historical orders, with graceful offline fallback when network is disconnected.
  - `MoodAnalyzerService`: transient `byte[]` frame buffer in RAM, zeroed in a `finally` block (`Arrays.fill(..., (byte) 0)`) to enforce `NFR1` privacy with no disk or network I/O.
  - `LocalLlmBaristaService`: toggleable (`setEnabled`) natural-language-to-recipe parser (`"sweet with a kick, low on dairy"` -> `Oat Milk | Strong | Vanilla`).
  - `PaymentAndReceiptService`: EMV, Apple Pay, Google Pay, Prepaid Employee Card; offline wallet rejection and offline card queuing + sync; ASCII QR matrix and simulated email receipt generation.
  - `SmartBrewController`: unified facade coordinating all services.

### Turn 4 — Executable UI, Automated Showcase & Verification Suite
- **Generation Prompt / Design Spec:** Create an interactive touchscreen CLI (`ConsoleApp`), an automated 10-feature showcase (`DemoRunner` triggered via `--demo`), and a dependency-free assertion test suite (`SmartBrewTestSuite`) covering all 10 functionalities and safety/privacy/offline edge cases.
- **Verification Outcome:** Compiled cleanly under `javac 21.0.10`; `SmartBrewTestSuite` executed **35/35 passing assertions** (`0 failed`); `--demo` walkthrough and interactive CLI exit verified with exit code `0`.

---

## 3. Code Quality & Review Summary

- **Invariants Verified:**
  - Lockout after 3 failed password attempts blocks both password and NFC login until Admin unlock.
  - Switching milk from `WHOLE_MILK` to `OAT_MILK` updates calories, price, inventory feasibility, and clears `DAIRY` allergen warnings dynamically.
  - In-memory mood buffer is overwritten with zeros in a `finally` block (`isLastBufferWiped() == true`) with zero disk or network I/O.
  - Digital wallets fail gracefully during network outage while EMV/Prepaid cards queue offline and sync automatically when connectivity returns.
  - Bin overflow immediately halts brewing until a technician empties the bins in Admin Mode.
