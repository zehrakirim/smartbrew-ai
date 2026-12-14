# Task A: LLM-Assisted Requirements Elicitation — SmartBrew AI

## 1. Model & Tooling Documentation

| Task | Assistant / Tool | Model | Usage Scope |
| :--- | :--- | :--- | :--- |
| **Task A** (Requirements Elicitation, Refinement & Comparison) | Antigravity AI Assistant | Google Gemini | Eliciting Functional & Non-Functional Requirements, User Stories, and Product Backlog matching Assignment 2 (`G21Lab2`) format, plus critical review against Assignment 2. |
| **Task B** (Java Prototype Implementation) | Antigravity AI Assistant | Google Gemini | Designing modular Java 21 architecture, generating and verifying the 10 core functionalities and automated test suite. |
| **Task C** (Documentation & Repository Management) | Antigravity AI Assistant | Google Gemini | Generating Javadoc comments (purpose, inputs, outputs), `README.md`, build/container configs (`pom.xml`, `Dockerfile`), and organizing the Git repository. |

---

## 2. Requirements (Functional & Non-Functional)

> **Format Note:** To preserve the exact artifact structure from Assignment 2 (`G21Lab2`), every requirement uses the fields `ID`, `Description`, `Inputs`, `Outputs`, `Precondition`, and `Postcondition`, while explicitly separating **Functional Requirements (FR)** and **Non-Functional Requirements (NFR)** as requested in Lab 3.

### 2.1 Functional Requirements (FR)

**ID:** FR1  
**Description:** Allow users to register a new account, authenticate via credentials or NFC/card tap, maintain personal preference profiles, and lock login for a cooldown period after 3 consecutive failed attempts.  
**Inputs:** Registration details (username, password, optional NFC ID, email) or login credentials / NFC card tap.  
**Outputs:** Registered profile confirmation, active user session, or authentication error / temporary lockout notice.  
**Precondition:** Machine is operational; for login, user has an existing account.  
**Postcondition:** User profile is created or session is active; account is locked after 3 failed login attempts.  

**ID:** FR2  
**Description:** Display beverage categories with nutritional information (calories, caffeine, sugar, dairy) and disable selection of beverages whose required ingredients are depleted or below the minimum threshold.  
**Inputs:** Selected category, current ingredient inventory levels, minimum ingredient thresholds.  
**Outputs:** Categorized beverage list with nutritional breakdown; unavailable beverages clearly marked as disabled.  
**Precondition:** Machine is operational and not halted due to bin overflow.  
**Postcondition:** Only beverages with sufficient ingredients can be selected.  

**ID:** FR3  
**Description:** Allow logged-in users to save and manage allergens in their profile and automatically flag beverages or customizations containing those allergens.  
**Inputs:** Selected allergen tags (e.g., Dairy, Nuts, Soy, Gluten).  
**Outputs:** Visual allergen warning banner on matching beverages and during customization.  
**Precondition:** User is logged in.  
**Postcondition:** Allergen preferences are persisted in the user profile and applied during browsing and ordering.  

**ID:** FR4  
**Description:** Enable users to customize a beverage in real time (milk type, coffee strength, temperature, syrup shots) with live price and nutritional updates.  
**Inputs:** Base beverage, milk type, coffee strength, temperature, syrup shots.  
**Outputs:** Updated beverage configuration, recalculated price, and updated nutritional totals.  
**Precondition:** A beverage is selected and all required base/chosen ingredients are above minimum threshold.  
**Postcondition:** Customized beverage configuration is ready for ordering or saving.  

**ID:** FR5  
**Description:** Enable logged-in users to save, name, modify, and delete custom beverage recipes in their profile for one-touch ordering.  
**Inputs:** Customized beverage configuration, custom recipe name, edit/delete action.  
**Outputs:** Saved recipe entry in user profile; one-touch populated order when selected.  
**Precondition:** User is logged in.  
**Postcondition:** Custom recipe list in the user profile is updated and persisted.  

**ID:** FR6  
**Description:** Generate personalized drink recommendations using time of day, weather data, and historical user choices, and reorder/highlight menu items on the touchscreen by recommendation score.  
**Inputs:** Current time of day, weather condition/temperature, user transaction history, beverage catalog.  
**Outputs:** Ranked list of beverages with recommendation scores, explanatory badges, and reordered/highlighted menu display.  
**Precondition:** Machine is operational; if user is guest, falls back to time/weather popularity scoring.  
**Postcondition:** Menu items are ordered and highlighted according to calculated recommendation scores.  

**ID:** FR7  
**Description:** Capture a facial image via the embedded camera to infer user mood (e.g., tired, happy, stressed) and suggest tailored drink recipes while processing the frame strictly in memory.  
**Inputs:** In-memory camera frame / mood sensor signal.  
**Outputs:** Detected mood label and tailored drink suggestion with rationale.  
**Precondition:** Camera module is active and user opts into mood-based suggestion.  
**Postcondition:** Mood recommendation is displayed and the transient image buffer is immediately wiped from memory.  

**ID:** FR8  
**Description:** Translate free-form natural language drink requests into explicit machine customization parameters using a locally hosted LLM agent (modular feature).  
**Inputs:** Natural language request string (e.g., `"Give me something sweet with a kick, but low on dairy"`).  
**Outputs:** Structured beverage selection and customization parameters (base drink, milk type, strength, temperature, syrup shots).  
**Precondition:** Local LLM agent module is enabled and machine is operational.  
**Postcondition:** Explicit machine-executable drink recipe is presented to the user for confirmation or adjustment.  

**ID:** FR9  
**Description:** Display order summary with total price, request user confirmation, deduct used ingredients, increment waste/grounds counters, and automatically record every completed transaction with full customization parameters.  
**Inputs:** Customized beverage, calculated price, user confirmation.  
**Outputs:** Order summary, updated inventory/waste state, persisted transaction record.  
**Precondition:** Beverage is selected and all required ingredients are available.  
**Postcondition:** Order is confirmed (and recorded after payment) or cancelled without modifying inventory.  

**ID:** FR10  
**Description:** Accept payment via EMV chip/contactless Credit/Debit cards, Mobile Digital Wallets (Apple Pay, Google Pay), and Prepaid Employee Cards, supporting offline card/cashless recording when network services fail.  
**Inputs:** Payment method, total amount, card/wallet token, network connectivity status.  
**Outputs:** Payment authorization confirmation or queued offline transaction record.  
**Precondition:** Order is confirmed; prepaid employee card has sufficient balance if selected.  
**Postcondition:** Order is marked as paid (online or queued offline) or payment is declined.  

**ID:** FR11  
**Description:** Generate and deliver a purchase receipt via on-screen QR code or email after successful payment.  
**Inputs:** Completed transaction record, receipt delivery choice (QR code or email), user email address.  
**Outputs:** Scannable QR code representation or simulated email receipt dispatch confirmation.  
**Precondition:** Payment succeeded.  
**Postcondition:** User receives proof of purchase and receipt delivery status is logged.  

**ID:** FR12  
**Description:** Provide a secure administrative mode reserved for maintenance personnel, authenticated via physical key, NFC master card, or technician PIN.  
**Inputs:** Physical key token, NFC master card ID, or technician PIN.  
**Outputs:** Admin dashboard access granted or access denied warning.  
**Precondition:** Machine is powered on.  
**Postcondition:** Admin session is active or failed authentication attempt is recorded in the diagnostic log.  

**ID:** FR13  
**Description:** Allow technicians in admin mode to register ingredient refills (milk, beans, cocoa, cups, syrups, etc.) and reset ingredient counters to maximum capacity.  
**Inputs:** Selected ingredient identifier, refill confirmation.  
**Outputs:** Updated ingredient counter at 100% capacity and confirmation message.  
**Precondition:** Admin mode is active.  
**Postcondition:** Ingredient level is reset to maximum capacity, previously disabled beverages become available, and refill event is logged.  

**ID:** FR14  
**Description:** Monitor liquid waste and coffee-ground bin capacities, issue technician alerts at warning threshold, allow bin emptying in admin mode, and halt beverage brewing if any bin reaches overflow capacity.  
**Inputs:** Liquid waste level, coffee-ground bin level, technician empty-bin action.  
**Outputs:** Warning alert on admin dashboard, machine operational halt on overflow, or bin reset confirmation.  
**Precondition:** Machine is operational (or halted awaiting bin maintenance).  
**Postcondition:** Brewing is blocked during overflow; technician is alerted; normal operation resumes once bins are emptied.  

**ID:** FR15  
**Description:** Display real-time hardware and threshold error messages (e.g., `"Grinder Jammed"`, `"Water Heater Fault"`, `"Low Ingredient Threshold"`) on the admin dashboard and persist them to diagnostic event logs.  
**Inputs:** System/sensor error events, timestamp, severity level.  
**Outputs:** Real-time dashboard alert banner and structured event log entry.  
**Precondition:** Machine is operational or in diagnostic state.  
**Postcondition:** Error is visible on the admin dashboard and persisted for remote diagnostics.  

---

### 2.2 Non-Functional Requirements (NFR)

**ID:** NFR1 (Privacy — In-Memory Facial Processing)  
**Description:** Facial images captured by the embedded camera for mood detection must be processed entirely in volatile memory (in-memory inference) and immediately zeroed/discarded without local disk storage or external network transmission.  
**Inputs:** Raw facial frame byte buffer in RAM.  
**Outputs:** Ephemeral mood classification enum; zero persisted image artifacts.  
**Precondition:** Camera mood inference is invoked.  
**Postcondition:** Raw frame buffer is overwritten/cleared immediately after inference; zero image bytes written to disk or sent over network.  

**ID:** NFR2 (Fault Tolerance & Graceful Degradation)  
**Description:** If network connectivity or external services (weather API, digital wallet processors) fail, the system must automatically fall back to manual ordering, local rule-based operation, and offline card/prepaid transaction queuing.  
**Inputs:** Network health status, external service timeout/error state.  
**Outputs:** Offline fallback mode notice, manual catalog ordering, queued offline payment record.  
**Precondition:** One or more external network services become unreachable.  
**Postcondition:** Core beverage ordering and card/prepaid checkout remain functional without crashing; queued transactions sync when online.  

**ID:** NFR3 (Security — Authentication & Access Control)  
**Description:** User logins must lock after 3 consecutive failed attempts, passwords/PINs must not be stored in plaintext logs, and administrative maintenance operations must strictly require verified technician credentials.  
**Inputs:** Authentication attempts, admin action requests.  
**Outputs:** Lockout enforcement, masked credentials in logs, RBAC enforcement.  
**Precondition:** Any login or admin operation is attempted.  
**Postcondition:** Unauthorized access is blocked and audit-logged.  

**ID:** NFR4 (Reliability & Safety Interlock)  
**Description:** The machine must prevent physical spills or hardware damage by enforcing hard operational halts whenever liquid waste or coffee-ground bins reach 100% capacity or critical hardware faults occur.  
**Inputs:** Bin sensor levels, critical fault flags.  
**Outputs:** Immediate brew lock state and safety message on user/admin UI.  
**Precondition:** Overflow or critical fault state is triggered.  
**Postcondition:** No dispense command can execute until technician resolves the condition.  

**ID:** NFR5 (Modularity — Optional Local LLM Agent)  
**Description:** The local LLM natural-language barista component must be decoupled behind a modular interface so the machine operates identically when the LLM module is disabled or unavailable.  
**Inputs:** Module configuration flag, user ordering flow.  
**Outputs:** Seamless toggling between NL assistant mode and standard GUI customization.  
**Precondition:** System startup or configuration update.  
**Postcondition:** Core ordering pipeline has zero hard dependency on the LLM module.  

---

## 3. User Stories

- **US1:** As a user, I want to create an account and log in with credentials or an NFC/card tap so that I can quickly access my profile and preferences.
- **US2:** As a user, I want to browse beverage categories, view nutritional information, and see depleted drinks disabled so that I only choose drinks that suit my diet and are currently available.
- **US3:** As a user with allergies, I want to save my allergens in my profile and have drinks containing them flagged so that I stay safe.
- **US4:** As a user, I want to customize milk type, coffee strength, temperature, and syrup shots in real time so that my drink matches my taste.
- **US5:** As a user, I want to save, name, and modify my custom beverage recipes in my profile so that I can reorder my favorites with one touch.
- **US6:** As a user, I want the menu to recommend and highlight drinks based on time of day, weather, and my order history so that I can discover great choices effortlessly.
- **US7:** As a user, I want the machine to detect my mood via the camera (without saving my photo) and suggest a tailored drink so that I get an ideal beverage for how I feel.
- **US8:** As a user, I want to ask for a drink in plain natural language (e.g., "something sweet with a kick, low on dairy") so that the machine configures a matching custom recipe for me.
- **US9:** As a user, I want to review my order summary with total price, confirm my purchase, and have my transaction parameters automatically recorded so that my history stays accurate.
- **US10:** As a user, I want to pay via credit/debit card, Apple Pay/Google Pay, or prepaid employee card—even if the network goes down for card payments—so that checkout is always smooth.
- **US11:** As a user, I want to receive my receipt via QR code or email so that I have convenient proof of purchase.
- **US12:** As a technician, I want a secure admin mode protected by a physical key, NFC master card, or PIN so that only authorized personnel can service the machine.
- **US13:** As a technician, I want to register ingredient refills and reset counters to maximum capacity so that stock levels stay accurate.
- **US14:** As a technician, I want alerts when waste or coffee-ground bins are nearly full and an automatic machine halt on overflow so that spills and damage are prevented.
- **US15:** As a technician, I want real-time error messages displayed on an admin dashboard and saved to event logs so that I can diagnose faults remotely.

---

## 4. Initial Product Backlog

**ID:** 1  
**Name:** Browse beverages & depletion check  
**Imp:** 100  
**Est:** 5  
**Description:** Categories, nutritional info, disabled state when ingredients are below minimum threshold.  
**How to demo:** Open the menu, select a category, inspect a Latte's nutrition info, then lower milk below threshold and verify milk-based drinks are disabled.  

**ID:** 2  
**Name:** Customize beverage in real time  
**Imp:** 95  
**Est:** 8  
**Description:** Real-time customization of milk type, coffee strength, temperature, and syrup shots with live price/nutrition updates.  
**How to demo:** Select a Latte, change milk to Oat, strength to Strong, temperature to Extra Hot, add Vanilla syrup, and verify the summary updates immediately.  

**ID:** 3  
**Name:** Confirm order & record transaction  
**Imp:** 90  
**Est:** 5  
**Description:** Order summary, total price, user confirmation, automatic transaction recording with full customization parameters.  
**How to demo:** Confirm an order, verify the total price, complete payment, and inspect the order history to see the recorded customization parameters.  

**ID:** 4  
**Name:** Multi-method payment & offline fallback  
**Imp:** 85  
**Est:** 13  
**Description:** EMV card, Apple Pay, Google Pay, prepaid employee card, and offline fallback queuing when network fails.  
**How to demo:** Pay using each method. Then toggle Network Offline, verify digital wallets show unavailable, pay via EMV/Prepaid card, and check the queued offline payment record.  

**ID:** 5  
**Name:** User registration, login & lockout  
**Imp:** 80  
**Est:** 8  
**Description:** Create account, log in via credentials or NFC/card tap, lock account after 3 failed attempts.  
**How to demo:** Register a user, log out, log in via NFC tap, then enter a wrong password 3 times and verify the account locks.  

**ID:** 6  
**Name:** Personalized recommendations & menu reordering  
**Imp:** 78  
**Est:** 8  
**Description:** Score drinks by time of day, weather, and order history; reorder and highlight top recommendations on the menu.  
**How to demo:** Change simulated weather to Cold/Rainy and time to Morning, place an order, and verify recommended drinks move to the top with highlight badges.  

**ID:** 7  
**Name:** Saved custom recipes (one-touch order)  
**Imp:** 76  
**Est:** 5  
**Description:** Save, name, modify, and one-touch order custom beverage configurations in user profile.  
**How to demo:** Customize an Iced Oat Vanilla Latte, save it as "Morning Boost", modify syrup shots, and place a one-touch order from saved recipes.  

**ID:** 8  
**Name:** Secure admin mode  
**Imp:** 75  
**Est:** 5  
**Description:** Physical key, NFC master card, or technician PIN authentication.  
**How to demo:** Attempt admin login with an invalid PIN (denied and logged), then authenticate with valid technician PIN / NFC master card (admin dashboard opens).  

**ID:** 9  
**Name:** Refill ingredients  
**Imp:** 70  
**Est:** 3  
**Description:** Register refills in admin mode and reset ingredient counters to 100% capacity.  
**How to demo:** In admin mode, refill depleted milk, confirm counter resets to maximum, and verify milk drinks become selectable again.  

**ID:** 10  
**Name:** Waste & ground bin monitoring  
**Imp:** 65  
**Est:** 8  
**Description:** Threshold alerts for liquid waste and coffee ground bins, automatic brew halt on overflow, and bin empty reset.  
**How to demo:** Brew or simulate bin fill to 85% (warning alert appears), then 100% (machine halts brewing), then empty bin in admin mode to resume.  

**ID:** 11  
**Name:** Error dashboard & diagnostic logs  
**Imp:** 60  
**Est:** 8  
**Description:** Real-time error alerts ("Grinder Jammed", "Water Heater Fault", "Low Ingredient Threshold") on admin dashboard and event log persistence.  
**How to demo:** Trigger a "Grinder Jammed" fault and verify it appears immediately on the admin dashboard and in the diagnostic event log.  

**ID:** 12  
**Name:** Mood detection & local LLM NL barista  
**Imp:** 58  
**Est:** 13  
**Description:** In-memory camera mood analysis (with zero persistence) and free-form natural language drink request translation via modular local LLM agent.  
**How to demo:** Run mood scan (e.g., Tired -> suggests Extra Shot Espresso; verify frame buffer is zeroed), then enter `"Give me something sweet with a kick, low on dairy"` and verify structured recipe output.  

**ID:** 13  
**Name:** Receive receipt (QR / Email)  
**Imp:** 55  
**Est:** 5  
**Description:** Generate scannable QR code or dispatch email receipt after checkout.  
**How to demo:** Complete a payment, choose QR code receipt (inspect rendered QR matrix/payload) and email receipt (verify simulated inbox dispatch).  

**ID:** 14  
**Name:** Allergen preferences & flagging  
**Imp:** 45  
**Est:** 5  
**Description:** Save user allergens in profile and flag beverages containing matching allergens.  
**How to demo:** Add "Dairy" to user allergens, return to menu/customization, and verify dairy-containing drinks display an allergen warning.  
