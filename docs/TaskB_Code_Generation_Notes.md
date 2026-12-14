# Task B: Code Generation & Architecture Notes

**Model Used:** Google Gemini (via Antigravity AI Assistant)  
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

## 2. Prompting & Code-Review Workflow Used in Task B

1. **Layered Architecture Prompt:** Instructed the LLM to separate domain models (`edu.mdu.smartbrew.model`), business services (`edu.mdu.smartbrew.service`), and terminal UI/demo orchestration (`edu.mdu.smartbrew.ui`), coordinated via a `SmartBrewController` facade.
2. **Javadoc & Style Constraint (Task C integration):** Required every constructor and method to include structured Javadocs covering **Purpose**, **Input (`@param`)**, and **Output (`@return`)**.
3. **Edge-Case & Safety Verification:** Generated `SmartBrewTestSuite.java` to explicitly test non-trivial invariants:
   - Lockout after 3 failed password attempts blocks both password and NFC login until Admin unlock.
   - Switching milk from `WHOLE_MILK` to `OAT_MILK` updates calories, price, inventory feasibility, and clears `DAIRY` allergen warnings dynamically.
   - In-memory mood buffer is overwritten with zeros in a `finally` block (`isLastBufferWiped() == true`) with zero disk or network I/O.
   - Digital wallets fail gracefully during network outage while EMV/Prepaid cards queue offline and sync automatically when connectivity returns.
   - Bin overflow immediately halts brewing until a technician empties the bins in Admin Mode.
