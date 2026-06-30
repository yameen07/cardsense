# CardSense - Bank SMS Parser

A React Native Android app with a native Kotlin module that parses real-world Indian bank SMS messages into structured credit-card transaction data.

## Screenshots

| Summary & Results                        | Included Transaction Detail                      | Excluded SMS Detail                              |
| ---------------------------------------- | ------------------------------------------------ | ------------------------------------------------ |
| ![Summary](screenshots/Screenshot_1.png) | ![Included Detail](screenshots/Screenshot_2.png) | ![Excluded Detail](screenshots/Screenshot_3.png) |

---

## How to Run

### Prerequisites

- Node.js >= 22.11.0
- Yarn
- Android SDK (API 36)
- Android emulator or device

### Running the App

```bash
yarn install
yarn android
```

If the Metro bundler doesn't auto-start:

```bash
npx react-native start --reset-cache
```

### Running Kotlin Unit Tests

```bash
cd android
./gradlew :app:testDebugUnitTest
```

Test report is generated at `android/app/build/reports/tests/testDebugUnitTest/index.html`.

---

## Parsing Architecture

### Directory Structure

```
android/app/src/main/java/com/cardsense/smsparser/
├── config/
│   ├── BankConfig.kt          # Bank name patterns + fintech issuer mappings
│   ├── CurrencyConfig.kt      # Currency detection patterns (INR, USD, EUR, etc.)
│   └── ExclusionRules.kt      # Configurable exclusion rule definitions
├── models/
│   └── ParsedResult.kt        # Data classes: ParsedResult, Transaction, enums
├── parser/
│   ├── SmsClassifier.kt       # Decides INCLUDE/EXCLUDE + assigns reason
│   ├── TransactionExtractor.kt # Extracts amount, merchant, date, card, bank
│   └── SmsParser.kt           # Orchestrator: classify → extract → score
└── bridge/
    ├── SmsParserModule.kt     # React Native native module (exposes parseSms)
    └── SmsParserPackage.kt    # React Native package registration
```

### How the React Native Bridge Works

1. `App.tsx` loads `samples.json`, extracts the `text` field from each sample.
2. Calls `SmsParserModule.parseSms(smsStrings)` via the native bridge (`src/native/SmsParser.ts`).
3. The Kotlin module iterates over each SMS string and returns an array of `ParsedResult` objects serialized as `ReadableArray`/`ReadableMap`.
4. React Native renders the results using `SummaryHeader`, `ResultRow`, and `DetailModal` components.

### Note on Native Module Architecture

The native module uses the legacy `ReactContextBaseJavaModule` bridge API, as specified in the assignment's starter scaffolding. However, since this project runs on React Native 0.86 with `newArchEnabled=true`, a **Turbo Module** would have been the better choice. Turbo Modules offer synchronous access, lazy loading, and type-safe codegen via a JS spec file (`NativeSmsParser.ts` with `TurboModuleRegistry.getEnforcing`). The current module works via the interop/compatibility layer, but migrating to a Turbo Module would eliminate the bridge serialization overhead and align with the New Architecture that RN 0.86 enables by default.

### Exclusion vs Extraction Pipeline

The parser uses a two-phase pipeline:

**Phase 1 - Classification (`SmsClassifier`)**

- First checks for malformed SMS (< 20 chars -> `MALFORMED_SMS`).
- Runs through `ExclusionRules` - a config-driven list of reason+pattern pairs. If any pattern matches, the SMS is excluded immediately with that reason.
- Then checks for credit card indicators (`Credit Card`, `Avl Limit`, `BLOCK CC`) and spend indicators (`spent`, `debited`).
- Refunds are detected separately via refund-specific patterns.
- If no clear credit card signal exists, falls back to `LOW_CONFIDENCE` exclusion.

**Phase 2 - Extraction (`TransactionExtractor`)**

- Only runs for INCLUDED SMS.
- Extracts: amount+currency (via `CurrencyConfig`), bank (via `BankConfig`), card last four, merchant, date, transaction type.
- If extraction fails (no amount found), the SMS is downgraded to `MALFORMED_SMS` exclusion.

### Bank Detection

Bank detection reads the SMS body, not the sender ID. The pipeline is:

1. **Fintech/co-branded check first**: `BankConfig.fintechMappings` maps fintech branding to the actual issuer bank. Examples:
   - "Jupiter" / "Edge Federal" -> Federal Bank
   - "BOBCARD" -> BOBCARD (Bank of Baroda)
   - "Slice" -> SBI
   - "Fi Money" -> Federal Bank
2. **Standard bank pattern matching**: Falls back to matching bank name patterns against the SMS body.

This ensures that a Jupiter card SMS correctly resolves to "Federal Bank" instead of "Jupiter", and BOBCARD resolves to "BOBCARD (Bank of Baroda)".

### Where Config Lives

All configuration is in the `config/` package:

- **`BankConfig.kt`**: `banks` list (name + regex patterns) and `fintechMappings` list (fintech pattern -> issuer bank).
- **`ExclusionRules.kt`**: `rules` list where each rule has a reason string, regex patterns, and a default confidence.
- **`CurrencyConfig.kt`**: `currencies` list (code + patterns) and `amountWithCurrencyPatterns` for joint detection.

### Adding a New Bank

Add a new entry to `BankConfig.banks`:

```kotlin
BankPattern(
    bankName = "DBS Bank",
    patterns = listOf(
        Regex("DBS\\s+Bank", RegexOption.IGNORE_CASE),
    )
)
```

For a fintech card, add to `BankConfig.fintechMappings`:

```kotlin
FintechMapping(
    fintechPattern = Regex("digibank", RegexOption.IGNORE_CASE),
    issuerBank = "DBS Bank"
)
```

### Adding a New Exclusion Rule

Add to `ExclusionRules.rules`:

```kotlin
ExclusionRule(
    reason = "LOAN_DISBURSEMENT",
    patterns = listOf(
        Regex("\\bloan\\s+disbursed\\b", RegexOption.IGNORE_CASE),
    ),
    confidence = 0.95
)
```

No parser logic changes needed.

### Why This Structure

- **Separation of classification from extraction** prevents the parser from partially extracting a transaction that should have been excluded.
- **Config-driven rules** mean new banks or exclusion categories don't require touching parser logic.
- **Fintech-first bank detection** ensures co-branded cards resolve to the correct issuer before falling back to generic bank matching.
- **Ordered exclusion rules** let high-confidence exclusions (OTP, debit card) short-circuit before ambiguous checks.

---

## Confidence Scoring

### What Makes a Parse High Confidence (>= 0.90)

- SMS explicitly says "Credit Card" AND has a clear spend indicator ("spent", "debited").
- The exclusion rule has a high default confidence (OTP: 0.98, balance alert: 0.97).

### What Lowers Confidence

- Missing `Credit Card` keyword but has other CC indicators (e.g., "BLOCK CC" footer): starts at 0.88.
- SMS says "Card" but not "Credit Card", with a spend indicator: starts at 0.75.
- Missing fields from extraction:
  - No card last four: -0.05
  - No merchant: -0.05
  - No date: -0.05
  - Unknown bank: -0.10

### Low-Confidence Exclusion

When the SMS doesn't match any exclusion rule AND doesn't have enough credit card indicators, it's excluded with `LOW_CONFIDENCE` at 0.30. This is the "when in doubt, exclude" behavior.

### Malformed SMS

Malformed messages (truncated, too short, unparseable) are excluded with confidence 0.1-0.2. If classification succeeds but extraction fails (no amount found), confidence is 0.2.

---

## Samples I Struggled With

### Sample 1 - HDFC A/C \*4521 to BIGBASKET

This SMS uses "A/C \*4521" (account format) rather than "Credit Card xx5678". The only CC indicator is the footer "SMS BLOCK CC to ... to block CC". The same account number 4521 appears in savings-related SMS (samples 4, 11, 16, 20, 23, 24).

My parser includes it at 88% confidence because "BLOCK CC" is a genuine HDFC CC footer (debit cards use "BLOCK DC"). Processing each SMS independently, the parser can't cross-reference that 4521 is also a savings account. I chose to trust the "BLOCK CC" signal rather than penalize for the "A/C" format.

In production, I'd resolve this by maintaining a per-user card registry: if 4521 is known to be a savings account from other SMS, downgrade CC confidence.

### Sample 22 - USD 49.99 at NETFLIX.COM/US

This says "Axis Bank Card" without the word "Credit". The parser includes it at 75% confidence because it has "spent" + "Card" with a card reference (XX9876), but no explicit "Credit Card" text. The "Foreign currency markup" language is a CC indicator in practice (debit cards don't typically show forex markup in SMS), but I didn't add this as a specific rule to avoid overfitting to this sample.

### Sample 1 vs Sample 6 - Same Bank, Different Card Types

Sample 1 (A/C \*4521, BLOCK CC footer -> included) vs Sample 6 (explicitly "Debit Card" -> excluded) illustrates why explicit keywords matter more than format patterns. The word "Debit Card" in sample 6 triggers a high-confidence exclusion, while sample 1's ambiguous "A/C" format falls through to CC indicators.

### Sample 9 - BOBCARD One

"BOBCARD One Credit Card" - correctly detected via fintech mapping. The challenge was ensuring "BOBCARD" matches before the generic "Bank of Baroda" pattern would, and resolving to a name that conveys both the fintech brand and the issuer.

---

## What I Would Do Differently with a Full Week

1. **Rule engine with priority and conflict resolution**: Replace the current linear scan with a weighted scoring system where multiple weak signals can combine (e.g., "A/C" format + "BLOCK CC" + "forex markup" = high CC confidence).

2. **More robust merchant extraction**: The current regex-based merchant extraction is fragile. I'd build a merchant name normalizer that handles abbreviations, suffixes ("PVT LTD", "INDIA"), and maps to canonical merchant names.

3. **Stronger date parsing**: Handle edge cases like "today", "yesterday", relative dates, and multiple date formats within the same SMS. Add timezone awareness.

4. **Cross-SMS context**: Maintain a card/account registry per user to disambiguate "A/C" vs "Card" references. If 4521 has been seen in salary credits, lower CC confidence for future 4521 SMS.

5. **Test coverage**: Add property-based tests with randomized SMS templates, fuzz testing for parser robustness, and integration tests that verify the full RN bridge round-trip.

6. **Config as JSON**: Move bank/exclusion/currency configs to bundled JSON files loadable at runtime, enabling hot-updates without app releases.

7. **Parser telemetry**: Log low-confidence parses, unclassified SMS, and extraction failures to identify gaps in the rule set.

8. **Real SMS permission flow**: Implement the full ContentObserver-based SMS monitoring pipeline (see Production Design Note below).

---

## Production Android Design Note

### Runtime SMS Permission Flow

The app would request `READ_SMS` and `RECEIVE_SMS` permissions at runtime using Android's permission request APIs. On first launch, a clear explanation screen would describe why SMS access is needed ("to analyze your credit card spending and suggest better cards") before triggering the system permission dialog.

If permission is denied, the app would degrade gracefully: show a manual entry mode, periodically re-prompt (respecting `shouldShowRequestPermissionRationale`), and provide a deep-link to system settings for users who permanently denied. The app would never block core functionality behind SMS permission - it would work with reduced features.

### Google Play Policy Risk

Google Play restricts SMS permissions to apps where SMS is a core function. A credit card optimization app would need to apply for the "SMS or Call Log" permission declaration and justify the use case. The app would need to demonstrate that SMS reading is essential (not just convenient), that data stays local, and that no SMS content is transmitted to servers. If rejected, the alternative is the SMS Retriever API or Notification Listener Service, though both have limitations (SMS Retriever requires cooperation from the SMS sender; Notification Listener requires a separate user-granted permission).

### Incremental SMS Parsing and Duplicate Prevention

On first permission grant, the app would do a one-time backfill of existing SMS (limited to the last 90 days). Each parsed SMS would be stored with a hash of its content + timestamp as a dedup key in a local Room database. Subsequent reads would use `ContentObserver` on `content://sms/inbox` to detect new messages, querying only SMS newer than the last-processed timestamp.

Deduplication is critical because SMS providers can deliver duplicates, and the `ContentObserver` may fire multiple times for the same insert. The content hash + timestamp combo handles both exact duplicates and near-duplicates (same text, different delivery times).

### Background Execution Approach

For real-time notifications within 30 seconds of SMS arrival, the most reliable path is a `BroadcastReceiver` registered for `android.provider.Telephony.SMS_RECEIVED` in the manifest. This is delivered even when the app is not running, with priority ordering to ensure the app receives it before other SMS apps.

The `BroadcastReceiver` would:

1. Extract the SMS text from the intent extras.
2. Run the Kotlin parser synchronously (parsing is sub-millisecond).
3. If it's a credit card transaction, post a notification immediately.
4. Enqueue a `WorkManager` one-time task to persist the result and update UI state.

**Why `BroadcastReceiver` wins for the 30-second budget:**

- `BroadcastReceiver` fires within seconds of SMS delivery - well within budget.
- `ContentObserver` requires a running process and polls; unreliable when the app is killed.
- `WorkManager` has a minimum 15-minute interval for periodic work and no real-time guarantee for one-time work.
- `AlarmManager` with `setExactAndAllowWhileIdle` could work as a fallback but adds complexity.

**What cannot reliably meet 30 seconds:**

- `WorkManager` periodic tasks (15-minute minimum interval).
- `JobScheduler` (batched, no real-time guarantee).
- `ContentObserver` without a foreground service (process death kills the observer).
- Any approach that depends on the app being in the foreground.

**Where the parser must run:**
The parser runs in the `BroadcastReceiver`'s `onReceive` on the main thread (parsing is fast enough). For notification construction and database writes, the receiver delegates to `WorkManager` or a coroutine scope tied to `goAsync()`.

### App Process Death and Retry

If the app is killed during parsing or notification delivery, `WorkManager` provides retry semantics. The `BroadcastReceiver` itself is invoked by the system regardless of app state. If `onReceive` completes but the notification fails, `WorkManager` with `ExistingWorkPolicy.KEEP` ensures the work is retried with exponential backoff.

On app restart, a one-time sync job queries `content://sms/inbox` for any SMS received since the last processed timestamp, catching anything missed during downtime.

### Indian OEM Background-Kill Behavior

Indian Android devices are overwhelmingly Xiaomi/MIUI, Realme, OPPO/ColorOS, Vivo/FuntouchOS, and OnePlus/OxygenOS. These OEMs aggressively kill background processes beyond stock Android's Doze mode:

**Xiaomi / MIUI / HyperOS:**

- Has its own "Battery Saver" that kills apps not in the MIUI whitelist.
- Requires users to enable "Autostart" permission AND lock the app in recents AND disable "Battery Saver" for the app.
- MIUI may silently revoke autostart permission after updates.
- The app needs to detect MIUI (via `ro.miui.ui.version.name` system property) and guide users to: Settings > Apps > Manage Apps > [App] > Autostart.

**Realme / OPPO / ColorOS:**

- "App Quick Freeze" and "Battery Optimization" aggressively suspend background apps.
- Requires manual whitelisting in: Settings > Battery > App Launch Manager > set to "Manage Manually" with all three toggles enabled (Auto-launch, Secondary launch, Run in background).
- ColorOS also has "Smart Power Saver" that is more aggressive than stock Doze.

**Vivo / FuntouchOS:**

- "High background power consumption" list blocks background execution entirely for listed apps.
- Requires: Settings > Battery > Background Power Consumption Management > whitelist the app.
- Also has "i Manager" that can independently restrict background behavior.

**OnePlus / OxygenOS:**

- Closest to stock Android but still has "Battery Optimization" and "Smart Battery" that can defer or kill background tasks.
- Less aggressive than MIUI/ColorOS but still requires attention.
- Whitelist via: Settings > Battery > Battery Optimization > [App] > Don't optimize.

**The UX approach to handle these restrictions:**

1. **Detection**: On each app launch, check if the `BroadcastReceiver` received SMS since the last check. If there's a gap (SMS in inbox that weren't processed), the background execution was likely killed.

2. **Guided setup**: Show a one-time setup screen after SMS permission is granted. Use `Build.MANUFACTURER` to detect the OEM and show device-specific instructions with screenshots for enabling autostart/background permissions. Libraries like `AutoStarter` can deep-link directly to the right settings page on each OEM.

3. **Ongoing monitoring**: If the app detects it was background-killed (missed SMS), show a persistent notification or in-app banner: "CardSense missed some transactions. Tap to fix background permissions." Link to the OEM-specific settings page.

4. **Graceful degradation**: If background execution is unreliable despite user configuration, fall back to parsing on app open. Show a banner: "For instant recommendations, enable background permissions" with a one-tap fix button.

5. **App standby buckets**: Encourage frequent app opens to maintain the "Active" bucket. Use `UsageStatsManager` to check the current bucket and warn users if the app is in "Rare" (which severely limits background execution).

The key insight is that on Indian devices, background execution is a UX problem, not just a technical one. The app must detect, explain, and guide - not just request permissions and hope.

---

## AI Tool Usage

### Tools Used

- **Claude Code (Opus)**: Primary tool for architecture design, Kotlin parser implementation, React Native components, and this README.

### What Prompts Worked Well

- Providing the full assignment document upfront and asking for step-by-step implementation gave strong results for the overall architecture.
- Asking for config-driven design patterns with concrete examples (bank config, exclusion rules) produced clean, extensible code.

### What Prompts Failed

- Initial attempts at merchant extraction regex were too greedy - had to refine patterns to avoid capturing bank names and card numbers as part of the merchant.
- First-pass date parsing didn't handle all Indian SMS date formats (DD-MMM-YY, DD/MM/YY, DD-MM-YYYY).

### What AI Wrote

- All Kotlin parser code (config, models, classifier, extractor, bridge module).
- All React Native components (SummaryHeader, ResultRow, DetailModal, App.tsx).
- TypeScript types and native bridge wrapper.
- Unit tests.
- This README.

### What I Changed / Rewrote

- Reviewed and adjusted confidence thresholds based on manual analysis of each sample.
- Verified exclusion rule patterns against all 25 samples.
- Manually verified bank detection logic for fintech/co-branded cards.
- Tested the app on an Android emulator and verified all 25 SMS parse correctly.

### What I Verified Manually

- Each of the 25 SMS samples and their expected classification (INCLUDE/EXCLUDE).
- Bank attribution for fintech cards (Jupiter -> Federal Bank, BOBCARD -> Bank of Baroda).
- Currency detection for USD sample (#22).
- All 21 unit tests pass.
- App builds and runs on Android emulator.
- Summary totals are correct (Rs 5,905 debit, Rs 450 refund, 8 included, 17 excluded).
