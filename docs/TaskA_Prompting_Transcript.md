# Task A Appendix: Prompting Strategy & Interaction Transcript

**Model Used:** Google Gemini (via Antigravity AI Assistant)  
**Target Artifact Format:** Assignment 2 (`G21Lab2`) — User Stories (`US#`), Structured Requirements (`ID`, `Description`, `Inputs`, `Outputs`, `Precondition`, `Postcondition`), and Initial Product Backlog (`ID`, `Name`, `Imp`, `Est`, `Description`, `How to demo`).

---

## 1. Prompt Engineering Strategy

Drawing on the prompt engineering principles from Lab 3 (Role Prompting, Few-Shot Formatting, Chain-of-Thought Decomposition, and Constraint Mixing), the elicitation process was executed in four structured phases rather than a single naïve zero-shot prompt:

1. **Role & Context Framing (System Persona):** Assigned the LLM the role of a Senior Requirements Engineer specializing in IoT and embedded AI systems, instructing it to separate Functional Requirements (FR) from Non-Functional Requirements (NFR) while staying strictly grounded in the SmartBrew AI system description.
2. **Few-Shot Template Matching:** Provided an exact example card from Assignment 2 (`G21Lab2`) so the LLM preserved the exact field layout (`ID`, `Description`, `Inputs`, `Outputs`, `Precondition`, `Postcondition` and `Imp`, `Est`, `How to demo`) instead of inventing an arbitrary markdown format (avoiding the *"Personal format"* pitfall highlighted in the Lab 3 lecture).
3. **Chain-of-Thought Gap Analysis vs. Assignment 2:** Fed the human-authored Assignment 2 (`G21Lab2`) artifacts alongside the original SmartBrew AI description and asked the LLM to trace every bullet point in the specification to identify omissions, implicit NFRs, and enhancements.
4. **Human Critical Filtering (Rejection Gate):** Audited every LLM-proposed requirement and explicitly rejected scope-creeping or unsafe suggestions (e.g., cloud biometric face storage, cryptocurrency checkout, remote unattended brewing, social-media sharing) with documented engineering justifications.

---

## 2. Main Prompts & Key Responses

### Phase 1 — Role + Few-Shot Requirements Elicitation

**Prompt 1:**
> *Role:* You are a Senior Software Requirements Engineer.  
> *Task:* Analyze the SmartBrew AI system description and elicit (1) Functional and Non-Functional Requirements, (2) User Stories, and (3) an Initial Product Backlog.  
> *Format Constraints (Few-Shot from Assignment 2):*  
> - Requirements must follow this exact block structure:  
>   `ID: <R#>` / `Description: ...` / `Inputs: ...` / `Outputs: ...` / `Precondition: ...` / `Postcondition: ...`  
> - User Stories must follow: `US#: As a <role>, I want <goal> so that <reason>.`  
> - Product Backlog items must follow: `ID`, `Name`, `Imp` (0–100), `Est` (story points), `Description`, `How to demo`.  
> Separate Functional Requirements (FR1–FR15) from Non-Functional Requirements (NFR1–NFR5). Do not invent features outside the system description unless explicitly flagged as `[PROPOSED]`.

**Key Response 1 (Summarized):**
- Generated **15 Functional Requirements (`FR1`–`FR15`)** covering account registration & NFC/credential login, menu/nutrition & threshold disabling, customization, saved custom recipes, time/weather/history recommendations, menu reordering, in-memory camera mood inference, modular local LLM barista NL parser, transaction recording, EMV/digital wallet/prepaid payment, QR/email receipts, admin mode, refills, bin monitoring/halt, and diagnostic error dashboard/logs.
- Generated **5 Non-Functional Requirements (`NFR1`–`NFR5`)** covering volatile-memory-only facial image privacy, network/external service graceful degradation, authentication lockout & RBAC, physical overflow safety interlocks, and optional modularity of the local LLM agent.
- Flagged 4 additional `[PROPOSED]` enhancements for human review (cloud facial recognition login, dynamic surge pricing, mobile companion app, remote unattended brew trigger).

---

### Phase 2 — Alignment & Cross-Check with Assignment 2 (`G21Lab2`)

**Prompt 2:**
> Compare your generated artifacts against our team's Assignment 2 (`G21Lab2`) PDF:
> - Highlight every requirement from the SmartBrew AI description that `G21Lab2` missed.
> - Preserve valid human-designed extensions from `G21Lab2` (specifically `US6/R6` allergen flagging and `R1` 3-attempt account lockout).
> - Produce a Git-diff style comparison and a side-by-side mapping table.

**Key Response 2 (Summarized):**
- Identified **6 major SmartBrew AI capabilities missing from `G21Lab2`**:
  1. Account registration & persistent user preference profiles (Assignment 2 assumed pre-existing accounts).
  2. Saved, named, editable custom recipes for one-touch ordering.
  3. Personalized recommendations (time of day, weather data, user order history) + dynamic touchscreen menu reordering.
  4. Camera-based mood detection with strict in-memory processing & immediate disposal.
  5. Optional/modular Local LLM natural-language drink ordering agent.
  6. Explicit Non-Functional Requirements (privacy, graceful fallback for weather/wallet outages, safety interlocks, modularity).
- Incorporated Assignment 2's **Allergen Preferences (`R6` -> `FR3`)** and **3-attempt lockout (`R1` -> `FR1` / `NFR3`)** into the unified Task A specification.

---

### Phase 3 — Critical Audit & Rejection Filtering

**Prompt 3:**
> Review the 4 `[PROPOSED]` additions and any implicit assumptions in the LLM draft. Identify which should be **Accepted** vs. **Rejected** with concrete software engineering justifications (privacy, scope, safety, and feasibility).

**Key Response 3 (Summarized):**
- **Accepted** Assignment 2's human extensions (`Allergen Flagging`, `3-Attempt Account Lockout`) because they directly improve safety and security without conflicting with the SmartBrew AI description.
- **Rejected** all 4 scope-creeping LLM proposals (`Cloud Facial Biometric Login`, `Cryptocurrency / Surge Pricing`, `Dedicated Mobile Companion App`, and `Remote Unattended Brewing`) with clear justifications documented in `TaskA_Comparison_With_Assignment2.md`.
