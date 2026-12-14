# SmartBrew AI — Intelligent Coffee Machine Prototype (Java)

**Course:** DVA332 – Software Engineering 1 (Lab Assignment 3)  
**Model Used:** Google Gemini (via Antigravity AI Assistant)

---

## 1. System Overview

**SmartBrew AI** is an interactive Java prototype simulating a next-generation IoT/AI smart coffee machine for offices, lounges, and modern homes. It realizes **10 core non-trivial functionalities** selected from the LLM-elicited requirements in [docs/TaskA_Requirements_Elicitation.md](docs/TaskA_Requirements_Elicitation.md):

| # | Implemented Functionality | Requirement Traceability | Key Classes |
| :- | :--- | :--- | :--- |
| **F1** | **Account Registration, Credential/NFC Login & 3-Attempt Lockout** | `FR1`, `NFR3` | `AuthenticationService`, `UserProfile` |
| **F2** | **Allergen Profile Management & Automatic Beverage Flagging** | `FR3` (from `G21Lab2` `R6`) | `MenuAndCustomizationService`, `Allergen` |
| **F3** | **Menu Category Browsing, Nutrition Info & Depleted Ingredient Blocking** | `FR2` | `MenuAndCustomizationService`, `InventoryAndMaintenanceService` |
| **F4** | **Real-Time Beverage Customization & Live Price/Nutrition Recalculation** | `FR4` | `BeverageCustomization`, `NutritionSummary` |
| **F5** | **Saved Custom Recipes & One-Touch Ordering** | `FR5` | `SavedRecipe`, `MenuAndCustomizationService` |
| **F6** | **Context-Aware Recommendation Engine & Dynamic Menu Reordering** | `FR6`, `NFR2` | `RecommendationService`, `RecommendationResult` |
| **F7** | **In-Memory Mood Detection (RAM Wiped) & Modular Local LLM Barista** | `FR7`, `FR8`, `NFR1`, `NFR5` | `MoodAnalyzerService`, `LocalLlmBaristaService` |
| **F8** | **Order Confirmation, Multi-Method Payment & Offline Graceful Fallback** | `FR9`, `FR10`, `NFR2` | `PaymentAndReceiptService`, `PaymentMethod` |
| **F9** | **Automatic Transaction Recording & Digital Receipts (ASCII QR / Email)** | `FR9`, `FR11` | `TransactionRecord`, `PaymentAndReceiptService` |
| **F10** | **Secure Admin Mode, Refills, Bin Overflow Halt & Diagnostic Event Logs** | `FR12`–`FR15`, `NFR3`, `NFR4` | `InventoryAndMaintenanceService`, `DiagnosticEvent` |

### Repository Artifacts
- `docs/TaskA_Requirements_Elicitation.md` — Model metadata, FR/NFRs, User Stories, and Product Backlog matching Assignment 2 (`G21Lab2`) structure.
- `docs/TaskA_Prompting_Transcript.md` — Prompt engineering strategy, main prompts, and key responses.
- `docs/TaskA_Comparison_With_Assignment2.md` — Side-by-side table, Git-diff comparison, improvements, blind spots, and rejected LLM suggestions with justifications.
- `docs/TaskB_Code_Generation_Notes.md` — Code generation prompts, architecture decisions, and traceability.
- `src/main/java/edu/mdu/smartbrew/...` — Fully documented Java source code (every class and method includes purpose, `@param`, and `@return` Javadocs).
- `src/test/java/edu/mdu/smartbrew/SmartBrewTestSuite.java` — Zero-dependency automated verification suite covering all 10 functionalities.

---

## 2. Environment & Prerequisites

- **Java Development Kit (JDK):** Java **17** or **21 LTS** (verified on Java `21.0.10`).
- **External Libraries:** **None** (100% pure Java standard library — zero external JARs or network downloads needed to compile and run).
- **Optional Build / Container Tools:** `pom.xml` (Maven 3.9+) and `Dockerfile` (Eclipse Temurin 21) are included for standardized independent-machine evaluation.

---

## 3. Execution Guide

### Option A: Pure JDK (`javac` + `java`) — Works on Any Machine with JDK 17/21+

From the repository root:

1. **Compile main sources:**
   ```bash
   mkdir -p out/main out/test
   javac -d out/main $(find src/main/java -name "*.java")
   ```
   *(On Windows PowerShell: `javac -d out/main (Get-ChildItem -Recurse -Filter *.java src/main/java).FullName`)*

2. **Run the Automated 10-Functionality Showcase (`--demo`):**
   ```bash
   java -cp out/main edu.mdu.smartbrew.ui.ConsoleApp --demo
   ```

3. **Run the Interactive Touchscreen CLI:**
   ```bash
   java -cp out/main edu.mdu.smartbrew.ui.ConsoleApp
   ```

4. **Compile & Run the Automated Verification Test Suite:**
   ```bash
   javac -cp out/main -d out/test src/test/java/edu/mdu/smartbrew/SmartBrewTestSuite.java
   java -cp out/main:out/test edu.mdu.smartbrew.SmartBrewTestSuite
   ```
   *(On Windows CMD/PowerShell, replace `:` with `;`: `java -cp "out/main;out/test" edu.mdu.smartbrew.SmartBrewTestSuite`)*

### Option B: Convenience Script (macOS / Linux)
```bash
chmod +x run.sh
./run.sh demo        # Compiles and runs the 10-feature showcase
./run.sh test        # Compiles and runs the automated test suite
./run.sh             # Launches the interactive CLI
```

### Option C: Maven (`pom.xml`)
```bash
mvn compile
mvn exec:java -Dexec.mainClass="edu.mdu.smartbrew.ui.ConsoleApp" -Dexec.args="--demo"
```

### Option D: Docker
```bash
docker build -t smartbrew-ai .
docker run --rm smartbrew-ai                 # Runs the automated 10-feature showcase
docker run --rm -it smartbrew-ai java -cp out/main edu.mdu.smartbrew.ui.ConsoleApp
```

---

## 4. Demo Credentials & CLI Walkthrough

| Role | Method | Credential / Token |
| :--- | :--- | :--- |
| **Customer 1 (`alex`)** | Username / Password | `alex` / `coffee123` |
| **Customer 1 (`alex`)** | NFC Tap | `NFC-1001` *(Pre-configured with `DAIRY` allergen & 1 saved recipe)* |
| **Customer 2 (`maya`)** | Username / Password | `maya` / `brew2026` |
| **Customer 2 (`maya`)** | NFC Tap | `NFC-2002` |
| **Technician (Admin)** | PIN | `4829` |
| **Technician (Admin)** | NFC Master Card | `NFC-MASTER-99` |
| **Technician (Admin)** | Physical Key | `KEY-TECH-01` |

### Manual Testing Steps for All 10 Functionalities in Interactive CLI
1. **Option 1 (Account & Lockout):** Register a new user, log out, tap `NFC-1001`, or test 3 wrong passwords on `maya` to observe account lockout.
2. **Option 2 (Allergens & History):** Toggle `DAIRY`/`GLUTEN`/`NUTS`/`SOY` allergens and inspect stored transaction parameters.
3. **Option 4 (Categories, Nutrition, Depletion & Customization):** Browse categories, inspect calories/caffeine/sugar, customize milk/strength/temperature/syrup, and observe real-time price & allergen warning updates.
4. **Option 5 (Saved Recipes):** Save a customized drink under Option 4, then use Option 5 to rename or place a **One-Touch Order**.
5. **Option 3 & 8 (Recommendations & Context):** Switch Time/Weather/Network in Option 8, then view Option 3 to see dynamic scores and reordered `[RECOMMENDED]` items.
6. **Option 6 (Mood Scan):** Run an in-memory mood scan (`TIRED`, `STRESSED`, `HAPPY`, `RELAXED`) and verify `RAM frame wiped = true`.
7. **Option 7 (Local LLM Barista):** Enter `"Give me something sweet with a kick, but low on dairy"` and confirm the generated recipe (`Oat Milk | Strong | Vanilla`).
8. **Option 8 + Checkout (Payments & Offline Fallback):** Set Network Offline in Option 8, try `APPLE_PAY` (gracefully blocked), pay via `EMV_CARD` (queued offline), then restore Network Online to watch automatic sync.
9. **Checkout Receipts:** Select `QR_CODE` for an ASCII QR matrix or `EMAIL` for simulated inbox dispatch.
10. **Option 9 (Admin Mode):** Enter PIN `4829`, inspect inventory, simulate bin overflow (option 5) to trigger machine halt, empty bins (option 4) to resume, refill depleted milk (option 2), trigger `"Grinder Jammed"` (option 6), and inspect logs (option 7).
