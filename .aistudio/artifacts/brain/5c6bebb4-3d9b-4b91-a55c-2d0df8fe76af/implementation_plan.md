# LiminalityCyber (LC) — Vulnerability & Patch Intelligence Command Center

LiminalityCyber (**LC**) is a dark cybersecurity command center Android app that lets users check any vulnerability by CVE ID, popular codename, product keyword, or software package/version against live security feeds, immediately verify whether a patch is available, review explicit **"Things to Avoid"** warnings, and track critical threats in a device-local watchlist.

---

## User Review & Critical Decisions

> [!IMPORTANT]
> **Confirmed Choices from Clarification & Remaining Gate**
> - **Confirmed Data & AI Strategy**: Live public vulnerability feeds (NVD API v2.0, OSV.dev, and CISA Known Exploited Vulnerabilities) combined with **Firebase AI Logic** (`Gemini`) for codename resolution, plain-English patch verdicts, and structured **"Things to Avoid"** guidance.
> - **Confirmed Persistence**: Local-only **Room** database on device for saving a tracked Watchlist of CVEs and software packages (no account or sign-in required).
> - **Confirmed Aesthetic & Identity**: **Dark Cybersecurity Command Center** theme branded **LiminalityCyber** (monogram **LC**).
> - **Remaining Setup Gate (Next Phase)**: Enabling Firebase AI Logic requires accepting Firebase Terms in the AI Studio setup dialog during implementation so App Check attestation and Gemini inference are provisioned on the backend without embedding any client-side API key.

---

## 1. Overview & Core Concept

- **What It Does**:
  - **Instant Vulnerability Lookup**: Search by CVE ID (e.g., `CVE-2021-44228`), popular vulnerability codename (e.g., `Log4Shell`, `Heartbleed`, `RegreSSHion`), vendor/product name, or open-source package + version (e.g., `npm`, `PyPI`, `Maven`, `Go`, `Android`).
  - **Clear Patch Status Verdict**: Prominently displays whether the flaw is **Patched**, **Workaround Only / Partial**, **Unpatched / Zero-Day**, or **End-of-Life**, along with exact fixed version numbers and version-range checks.
  - **Things to Avoid & Remediation**: Dedicated high-contrast **"Things to Avoid"** safety briefing highlighting dangerous versions, broken workarounds, risky default settings, and unsafe flags, paired with actionable remediation steps.
  - **Codename & Full Threat Dossier**: Surfaces popular codenames, CVE/GHSA aliases, CVSS severity score and vector breakdown, CWE weakness type, CISA KEV active exploitation & ransomware flags, published/modified dates, and official vendor advisories, plus an interactive AI Analyst Q&A inside each dossier.
  - **Live Threat Radar & Local Watchlist**: Surfaces newly added actively exploited vulnerabilities from CISA KEV and saves user-tracked CVEs and packages locally in Room with one-tap live patch re-checks.
- **Target Audience / Persona**: Security-conscious developers, sysadmins, IT teams, and tech-savvy users who want rapid, reliable answers to *"Is this patched yet, what is its codename, and what should I avoid doing right now?"* on mobile or tablet.
- **Key Value**: Eliminates bouncing between dense government advisories and scattered blog posts by fusing authoritative NVD/OSV/CISA feeds with structured AI threat briefings in one tactical mobile interface.

---

## 2. User Experience & Visual Design

### Key User Flows

1. **First Launch & Threat Radar (`Radar` Tab)**:
   - Opens directly into the **LC Threat Radar** command dashboard with a subtle tactical grid header, live CISA Known Exploited Vulnerabilities (KEV) metrics (total actively exploited threats, recent ransomware-linked alerts), a quick-search bar, and curated codename quick-chips (`Log4Shell`, `Heartbleed`, `RegreSSHion`, `xz backdoor`).
   - Users can tap any live KEV alert card to open its full **Vulnerability Dossier**, or jump straight into search.
2. **Vulnerability & Package Checker (`Lookup` Tab)**:
   - **Mode A — CVE / Codename / Keyword**: Enter a CVE ID, popular codename, or software name. If the user types a codename (e.g., `"Heartbleed"` or `"Dirty Pipe"`), the app resolves matching CVE IDs via AI + keyword search against NVD and CISA KEV and loads full live telemetry.
   - **Mode B — Package & Version Check**: Select an ecosystem (`npm`, `PyPI`, `Maven`, `Go`, `crates.io`, `NuGet`, `Debian`, `Android`), enter package name and optional installed version, and query OSV.dev to inspect exact vulnerable ranges, patched versions, and whether the user's installed version is safe or exposed.
3. **Vulnerability Dossier & AI Threat Brief (Detail Screen)**:
   - **Hero Patch Status Banner**: Full-width color-coded verdict (`PATCHED`, `PARTIAL / WORKAROUND`, `UNPATCHED`, `UNKNOWN`) with fixed version pills and "Check my version" quick verifier when applicable.
   - **Codename & Identity Strip**: Monospace CVE ID, prominent Codename badge, GHSA/OSV aliases, and Watchlist bookmark toggle.
   - **Things to Avoid Card**: Distinct amber-accented warning block listing specific configurations, versions, deprecated flags, and behaviors to avoid.
   - **Telemetry Grid**: CVSS score ring/gauge, Severity level, CISA KEV Active Exploitation & Ransomware badge, CWE category, Attack Vector breakdown (Network/Local, Complexity, Privileges, User Interaction), and Published/Updated timestamps.
   - **Remediation & Advisories**: Step-by-step fix checklist and clickable external vendor patch links.
   - **Ask LC Analyst (Follow-up Q&A)**: Contextual Gemini chat drawer/card pre-loaded with the vulnerability's live data for follow-up questions (e.g., *"Does disabling lookup flags mitigate this?"*).
4. **Local Watchlist (`Watchlist` Tab)**:
   - Displays locally saved CVEs and packages stored in Room, filterable by **All**, **Unpatched**, **Patched**, and **Actively Exploited**.
   - Supports personal mitigation notes per tracked item, swipe/button removal, and a **"Refresh Status"** action to re-query live feeds for updated patch availability.

### Visual Identity & Theme

- **Aesthetic Direction**: **Dark Cybersecurity Command Center** — high-contrast telemetry surfaces, razor-thin tactical borders, crisp status beacons, and zero generic gray-card clutter.
- **Color Palette & Mood**:
  - *Primary Background*: Obsidian Void (`#070B12`)
  - *Elevated Surfaces*: Tactical Slate (`#0F1622`) and Card Surface (`#162032`) with hairline outlines (`#24324A`)
  - *Primary Accent*: Cyber Cyan (`#00E5FF`) for active controls, focus rings, and interactive radar highlights
  - *Semantic Status Tokens*:
    - **Patched / Safe**: Tactical Emerald (`#10B981`)
    - **Things to Avoid / Partial**: Amber Alert (`#F59E0B`)
    - **Unpatched / Critical / Active Exploit**: Threat Crimson (`#FF3B5C`)
  - *Typography Ink*: Crisp Ice White (`#F1F5F9`) primary text, Cool Steel (`#94A3B8`) secondary metadata
- **Typography & Hierarchy**:
  - *Display & Headings*: **Space Grotesk** (geometric, sharp technical character)
  - *Body & Briefings*: **Inter** (high legibility for dense security descriptions and checklists)
  - *Codes, Versions & Scores*: **JetBrains Mono** (CVE IDs, CVSS scores, version bounds, and CVSS vector strings)
- **Component Styling & Adaptive Layout**:
  - Material 3 dark theme with custom `ColorScheme`, `Typography`, and crisp `12.dp`–`16.dp` chamfered-feel rounded corners.
  - Edge-to-edge rendering (`enableEdgeToEdge()`) with safe-area `WindowInsets` on top app bars and bottom navigation.
  - **Responsive Window Size Classes**: Bottom `NavigationBar` on compact phones; `NavigationRail` and side-by-side **List-Detail** split pane on medium/expanded tablets and foldables.
  - Custom **LiminalityCyber (LC)** adaptive launcher icon (shield + radar sweep motif on `#070B12` background).

### Interactive Feedback & Motion

- Animated radar pulse indicator during live API + AI synthesis, with progressive streaming/loading states (live feed telemetry renders immediately while the AI **"Things to Avoid"** & codename brief streams in).
- Spring-based expand/collapse transitions for CVSS vector breakdowns and AI Q&A panels, Material ripple feedback on all interactive cards/chips (`>= 48.dp` touch targets), and clear inline retry banners on network or rate-limit errors.

---

## 3. Key Product Decisions & Trade-Offs

- **Decision 1: Multi-Feed Aggregation (NVD + OSV.dev + CISA KEV)**
  - *Chosen Approach*: Query CISA KEV for active exploitation and codenames/titles, NVD API v2.0 for official CVE metadata/CVSS/CPE patch bounds, and OSV.dev for package-level fixed version verification.
  - *Why*: No single public database has everything—NVD excels at CVSS and CPEs, OSV.dev gives exact open-source package fixed versions, and CISA KEV flags real-world active exploitation and ransomware risk.
  - *Alternatives Considered*: Relying solely on NVD (misses package-level fixed versions and active exploit flags) or solely on AI memory (risks stale patch data).
- **Decision 2: Firebase AI Logic (`Gemini`) with Structured JSON & Failover**
  - *Chosen Approach*: Use `Firebase.ai` with `gemini-4-hydrogen` (`ThinkingLevel.LOW`) and automatic failover to `gemini-3.5-flash-lite` (`ThinkingLevel.MINIMAL`), enforcing a strict `responseSchema` (`Schema.obj`) for codenames, patch verdict, and "Things to Avoid", secured via App Check.
  - *Why*: Eliminates client-side API key exposure, guarantees structured UI rendering without brittle text parsing, and resolves human codenames (like *Heartbleed* or *Log4Shell*) that raw CVE ID search misses.
  - *Alternatives Considered*: Direct REST calls with a client API key (insecure and disallowed when Firebase AI Logic is available) or raw unformatted text output.
- **Decision 3: Device-Local Room Persistence**
  - *Chosen Approach*: Store the user's tracked Watchlist, cached threat dossiers, and personal remediation notes in a local Room database with reactive `Flow` queries.
  - *Why*: Matches the user's preference for local device tracking with zero login friction, instant offline access to saved "Things to Avoid" briefs, and reactive UI updates.
  - *Alternatives Considered*: Cloud Firestore with Google Sign-In (unnecessary friction for a device-local tracker).
- **Decision 4: Graceful Degradation on Rate Limits**
  - *Chosen Approach*: Cache CISA KEV catalog in memory/Room with TTL and display live feed facts immediately even if NVD rate-limits or AI analysis is retrying, surfacing transparent error messages with retry actions.
  - *Why*: Public NVD endpoints enforce unauthenticated rate limits; decoupling feed rendering from AI enrichment keeps the app fast and resilient.

---

## 4. Technical Architecture & Data Strategy *(Technical Reference)*

### System Architecture Diagram

```
┌───────────────────────────────────────────────────────────────────────────┐
│                         LiminalityCyber (LC) UI                           │
│   ┌───────────────┐   ┌──────────────────┐   ┌────────────────────────┐   │
│   │  Threat Radar │   │  Vuln & Package  │   │     Local Watchlist    │   │
│   │   (CISA KEV)  │   │  Lookup + Check  │   │   (Saved CVEs/Pkgs)    │   │
│   └───────┬───────┘   └────────┬─────────┘   └───────────┬────────────┘   │
│           └────────────────────┼─────────────────────────┘                │
│                                ▼                                          │
│                  ┌────────────────────────────┐                           │
│                  │   Vulnerability Dossier    │                           │
│                  │  (Patch, Codename, Avoid,  │                           │
│                  │   CVSS, AI Analyst Q&A)    │                           │
│                  └─────────────┬──────────────┘                           │
└────────────────────────────────┼──────────────────────────────────────────┘
                                 ▼
┌───────────────────────────────────────────────────────────────────────────┐
│                      MVVM ViewModels & StateFlows                         │
│         (RadarViewModel, LookupViewModel, DossierViewModel, WatchlistVM)  │
└────────────────────────────────┬──────────────────────────────────────────┘
                                 ▼
┌───────────────────────────────────────────────────────────────────────────┐
│                      VulnerabilityRepository                              │
│  ┌──────────────────────┐  ┌─────────────────────┐  ┌──────────────────┐  │
│  │  Live Feeds (Retrofit│  │  Firebase AI Logic  │  │  Room Database   │  │
│  │  + OkHttp + Moshi)   │  │  (App Check +       │  │  (WatchlistDao,  │  │
│  │  • NVD API v2.0      │  │   gemini-4-hydrogen │  │   CachedDossier  │  │
│  │  • OSV.dev API v1    │  │   -> 3.5-flash-lite │  │   Entities)      │  │
│  │  • CISA KEV Feed     │  │   failover)         │  │                  │  │
│  └──────────────────────┘  └─────────────────────┘  └──────────────────┘  │
└───────────────────────────────────────────────────────────────────────────┘
```

### Data Model & State

- **VulnerabilityDossier (Domain Model)**:
  - `id` (CVE ID or OSV/GHSA ID), `codename` (primary popular name or alias), `aliases` (list of CVE/GHSA IDs), `title`, `summary`.
  - `patchStatus` (`PATCHED`, `PARTIAL_OR_WORKAROUND`, `UNPATCHED_ZERO_DAY`, `END_OF_LIFE`, `UNKNOWN`), `patchedVersions` (list of fixed version strings), `affectedProducts` / `affectedRanges`.
  - `thingsToAvoid` (list of actionable warnings), `remediationSteps` (list of fix steps).
  - `cvssScore`, `severity`, `cvssVector`, `cweIds`, `isActivelyExploited` (CISA KEV match), `ransomwareUse`, `kevDueDate`, `publishedDate`, `lastModifiedDate`, `references`.
- **Room Entities (Local Persistence)**:
  - `WatchlistItemEntity`: Persists tracked CVE IDs / package identifiers, codename, cached `patchStatus`, severity, `thingsToAvoid` summary, user notes, `isPinned`, and `lastCheckedAt`.
  - `CachedFeedSnapshotEntity` (optional/lightweight): Stores recent CISA KEV highlights or recently viewed dossiers for fast offline recall.
- **UI State Sealed Interfaces**:
  - Each ViewModel exposes `StateFlow<UiState>` (`Idle`, `Loading`, `Success`, `Error`) using `collectAsStateWithLifecycle()`.

### Interactive Component & State Mapping

- **Lookup Input & Mode Switcher**: Toggling between *CVE / Codename* and *Package / Version* updates `LookupUiState.mode`, clears incompatible fields, and invokes either `searchByQuery()` (codename resolution + NVD + KEV match) or `checkPackageVersion()` (`POST api.osv.dev/v1/query`).
- **Dossier AI Enrichment & Version Check**: Opening a dossier immediately renders live NVD/OSV/KEV facts while triggering `generateAiThreatBrief()` via `generateContentStream()` into a structured JSON parser (`Schema.obj`); entering an installed version in the inline checker evaluates whether it falls before `fixed` bounds or within affected ranges.
- **Watchlist Actions**: Tapping the bookmark button on a dossier inserts/removes `WatchlistItemEntity` in Room via `suspend` DAO calls; tapping **"Refresh All"** iterates tracked items through `VulnerabilityRepository` and updates their local `patchStatus` and `lastCheckedAt`.
- **Navigation**: Type-safe `@Serializable` routes via Navigation Compose (`Radar`, `Lookup`, `Watchlist`, `Dossier(vulnId)`) with proper backstack handling and two-pane adaptive layout support on wide screens.

### Key Sequences & Integrations

- **App Check Initialization**: `configureAppCheck(this, intent)` runs in `MainActivity.onCreate()` before `setContent` or ViewModel access, using synchronous `.commit()` for debug tokens and reCAPTCHA Enterprise for release builds.
- **Query Resolution Sequence**:
  1. User enters `"Log4Shell"` or `"CVE-2021-44228"` or package `"log4j-core"`.
  2. If input matches `CVE-\d{4}-\d+`, repository queries NVD `cveId`, OSV `/v1/vulns/{id}`, and checks cached CISA KEV in parallel.
  3. If input is a codename or natural-language phrase, Gemini resolves likely official CVE ID(s) and aliases, then the repository fetches live NVD/OSV/KEV telemetry for the resolved CVE(s).
  4. Gemini (`gemini-4-hydrogen` with `ThinkingLevel.LOW`, 25s timeout -> `gemini-3.5-flash-lite` with `ThinkingLevel.MINIMAL`, 35s timeout) synthesizes the live data into structured JSON for `codename`, `patchStatus`, `patchedVersions`, `thingsToAvoid`, and `remediationSteps`.
