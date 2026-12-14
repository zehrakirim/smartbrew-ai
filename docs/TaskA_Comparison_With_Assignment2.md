# Task A: Critical Comparison — Assignment 2 (`G21Lab2`) vs. LLM-Elicited Artifacts

**Model Used:** Google Gemini (via Antigravity AI Assistant)  
**Baseline:** Human-elicited submission `G21Lab2` (Assignment 2)

---

## 1. High-Level Coverage Comparison (Side-by-Side)

| System Description Capability | Assignment 2 (`G21Lab2`) | LLM-Elicited (Task A) | Status / Assessment |
| :--- | :--- | :--- | :--- |
| **Account creation, credential/NFC login & preference profile** | `R1` / `US1` (Login + 3-fail lock only; **no registration or profile preferences**) | `FR1` / `US1` / `NFR3` (Adds registration + preference profiles + preserves 3-fail lock) | **Improved by LLM** |
| **Browse categories, nutrition info, block depleted drinks** | `R2` / `US2` / `Backlog 1` | `FR2` / `US2` / `Backlog 1` | **Aligned** |
| **Allergen preferences & drink flagging** | `R6` / `US6` / `Backlog 11` *(Human own feature)* | `FR3` / `US3` / `Backlog 14` *(Preserved)* | **Human strength preserved** |
| **Real-time drink customization** | `R5` / `US5` / `Backlog 2` | `FR4` / `US4` / `Backlog 2` *(Added live price/nutrition recalc)* | **Refined by LLM** |
| **Save, modify, name custom recipes for one-touch ordering** | **Missing** | `FR5` / `US5` / `Backlog 7` | **Missing in A2; recovered by LLM** |
| **Recommendations (time, weather, history) & dynamic menu reordering** | **Missing** | `FR6` / `US6` / `Backlog 6` | **Missing in A2; recovered by LLM** |
| **Camera mood detection & tailored drink suggestion** | **Missing** | `FR7` / `US7` / `Backlog 12` | **Missing in A2; recovered by LLM** |
| **In-memory facial image privacy (zero storage/transmission)** | **Missing** | `NFR1` | **Missing in A2; recovered by LLM** |
| **Local LLM natural-language drink ordering (modular)** | **Missing** | `FR8` / `NFR5` / `US8` / `Backlog 12` | **Missing in A2; recovered by LLM** |
| **Order confirmation & automatic transaction logging** | `R3` / `US3` / `Backlog 3` | `FR9` / `US9` / `Backlog 3` *(Added ingredient/waste deduction)* | **Refined by LLM** |
| **Payments (EMV, Apple/Google Pay, Prepaid) + offline fallback** | `R4` / `US4` / `Backlog 4` *(Offline card only)* | `FR10` / `NFR2` / `US10` / `Backlog 4` *(Full network/weather/wallet fallback)* | **Improved by LLM** |
| **Receipts via QR code or email** | `R7` / `US7` / `Backlog 10` | `FR11` / `US11` / `Backlog 13` | **Aligned** |
| **Secure admin mode (physical key, NFC master, PIN)** | `R8` / `US8` / `Backlog 6` | `FR12` / `US12` / `Backlog 8` | **Aligned** |
| **Ingredient refills & counter reset** | `R11` / `US11` / `Backlog 7` | `FR13` / `US13` / `Backlog 9` | **Aligned** |
| **Waste & coffee-ground bin monitoring + halt on overflow** | `R9` / `US9` / `Backlog 8` | `FR14` / `NFR4` / `US14` / `Backlog 10` | **Refined with NFR safety interlock** |
| **Real-time errors on admin dashboard & remote diagnostic logs** | `R10` / `US10` / `Backlog 9` | `FR15` / `US15` / `Backlog 11` | **Aligned** |
| **Explicit Non-Functional Requirements section** | **Missing** (mixed into R1/R4/R9) | `NFR1`–`NFR5` | **Structural improvement by LLM** |

---

## 2. Highlighted Differences (Git Diff Format)

```diff
--- Assignment2_G21Lab2.md
+++ TaskA_LLM_Elicited.md
@@ User Stories @@
- US1: As a user, I want to log in with credentials or an NFC/card tap so that I can use my profile quickly.
+ US1: As a user, I want to create an account and log in with credentials or an NFC/card tap so that I can quickly access my profile and preferences.
  US2: As a user, I want to browse beverage categories, view nutritional information, and see depleted drinks disabled...
  US3 (was US6 in A2): As a user with allergies, I want to save my allergens in my profile and have drinks containing them flagged so that I stay safe.
  US4 (was US5 in A2): As a user, I want to customize milk type, coffee strength, temperature, and syrup shots in real time...
+ US5: As a user, I want to save, name, and modify my custom beverage recipes in my profile so that I can reorder my favorites with one touch.
+ US6: As a user, I want the menu to recommend and highlight drinks based on time of day, weather, and my order history so that I can discover great choices effortlessly.
+ US7: As a user, I want the machine to detect my mood via the camera (without saving my photo) and suggest a tailored drink so that I get an ideal beverage for how I feel.
+ US8: As a user, I want to ask for a drink in plain natural language (e.g., "something sweet with a kick, low on dairy") so that the machine configures a matching custom recipe for me.
  US9..US15: Order confirmation, multi-method payment + offline fallback, QR/email receipt, Admin mode, Refills, Bin monitoring, Error dashboard.

@@ Requirements Structure @@
- Single flat list R1..R11 (no Functional vs Non-Functional separation; missed AI/ML, saved recipes, and privacy constraints).
+ Separated into Functional Requirements (FR1..FR15) and Non-Functional Requirements (NFR1..NFR5) while keeping the exact Assignment 2 field schema (ID, Description, Inputs, Outputs, Precondition, Postcondition).

@@ Key Requirement Additions & Refinements @@
- ID: R1 (Login + 3-attempt lock only; assumed pre-created accounts)
+ ID: FR1 (Account registration + credential/NFC login + preference profiles + 3-attempt lock)
+ ID: FR5 (Save, name, modify, and one-touch order custom recipes)
+ ID: FR6 (Time/weather/history recommendations + dynamic menu reordering)
+ ID: FR7 (In-memory camera mood inference and recipe suggestion)
+ ID: FR8 (Modular local LLM natural-language drink translator)
+ ID: NFR1 (In-memory facial image privacy — zero local disk storage or external network transfer)
+ ID: NFR2 (Graceful degradation to manual ordering + offline card processing when weather API or payment gateways fail)
+ ID: NFR3 (Security: 3-attempt lockout, masked logs, RBAC admin isolation)
+ ID: NFR4 (Hard safety interlock halting brewing on bin overflow or critical fault)
+ ID: NFR5 (Modular decoupling of optional local LLM agent)

@@ Initial Product Backlog @@
- 11 Backlog Items (ID 1..11; omitted saved recipes, recommendations, mood scan, and local LLM barista)
+ 14 Backlog Items (ID 1..14; added Backlog 6 Recommendations, Backlog 7 Saved Custom Recipes, Backlog 12 Mood & Local LLM Barista; prioritized by Imp 100 -> 45)
```

---

## 3. Critical Evaluation

### 3.1 What the LLM Improved
1. **Complete Specification Traceability:** Assignment 2 (`G21Lab2`) omitted **5 core functional features** explicitly stated in the SmartBrew AI system description (saved custom recipes, weather/time/history recommendations, dynamic menu reordering, camera mood detection, and the local LLM natural-language agent) as well as **account registration**. The LLM systematically traced every bullet point in the specification so zero mandatory features were dropped.
2. **Explicit Non-Functional Requirements (`NFR1`–`NFR5`):** Assignment 2 had no dedicated NFR section, leaving the strict **in-memory facial privacy requirement** completely unstated and only partially addressing offline fallback (`R4` covered offline card payment, but ignored weather API / recommendation fallback to manual ordering).
3. **Cleaner State & Side-Effect Modeling:** In `FR9`, `FR13`, and `FR14`, the LLM made hidden state transitions explicit (e.g., confirming an order deducts ingredients and increments liquid/grounds bin levels; refilling resets counters and re-enables previously disabled drinks; emptying bins clears the operational halt).

### 3.2 Missing Aspects / Blind Spots in the LLM's Initial Output
1. **Missed Domain-Specific Safety Feature (Allergens):** On its initial zero-shot pass from the system description alone, the LLM did **not** propose allergen profile tracking (`US6` / `R6` in Assignment 2). Because the human team in `G21Lab2` introduced allergen flagging as their own custom safety feature, it had to be explicitly preserved as `FR3` / `US3`.
2. **Missed Brute-Force Lockout Detail:** The LLM initially specified generic authentication (`login with credentials or NFC`), missing Assignment 2's concrete security rule (`lock login after 3 failed attempts`). This was restored in `FR1` and `NFR3`.
3. **Unrealistic Backlog Story Point Calibration Without Constraints:** Initially, the LLM assigned uniform estimates (`Est: 5` for almost everything) and omitted edge-case verification steps in `How to demo` (such as testing offline network failure recovery or overflow halt recovery). Prompt refinement was needed to produce realistic `Est` values (`3`–`13`) and testable demo steps.

### 3.3 Rejected LLM Suggestions & Justifications

During iterative elicitation, the LLM proposed four extra features beyond the SmartBrew AI description. Each was critically evaluated and **rejected**:

| Rejected LLM Suggestion | Justification for Rejection |
| :--- | :--- |
| **1. Facial Recognition Auto-Login (storing facial embeddings in user profiles)** | **Rejected (Privacy Violation & Contradiction):** Directly violates the system requirement that *"facial images captured by the camera for mood detection must be processed entirely in memory and immediately discarded without being stored locally or transmitted."* Storing facial biometric embeddings introduces unnecessary GDPR/biometric liability when NFC/card tap and credentials already provide fast login. |
| **2. Smartphone Companion App & Social Media Drink Sharing** | **Rejected (Scope Creep):** The system description defines an embedded touchscreen smart coffee machine (`SmartBrew AI`). Developing and maintaining a separate iOS/Android companion app and social feed adds substantial complexity outside the assignment's system boundaries. |
| **3. Cryptocurrency Payments & Dynamic Surge Pricing** | **Rejected (Contradicts Specification):** The system description explicitly restricts payment methods to EMV credit/debit cards, Apple Pay/Google Pay, and Prepaid Employee Cards. Dynamic surge pricing in an office/home coffee machine also degrades user trust and was never requested. |
| **4. Remote Unattended Brewing via Cloud API** | **Rejected (Physical Safety Hazard):** Allowing remote API calls to trigger hot water/espresso dispensing without a cup placed on the drip tray risks scalding, spills, and hardware damage, violating the physical safety ethos of the machine. |
