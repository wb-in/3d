# Design: Systems, Economy, Progression, Balance & Ethical Monetization

Systemic mechanics, resource flows, unlocks, balancing math and monetization that never exploits the player.

> **How to read this file.** The sections below are complementary expert lenses on the same domain, merged from several independent skill sets. When two sections give different numbers, prefer (1) the project's declared budgets and platform rules, then (2) the stricter guidance. Where a section lists quality gates or checks, use them as acceptance criteria, not decoration.

---

## Systemic Mechanics & Emergence
*Gameplay · Use when: Designing sandbox, immersive sim, survival, strategy, or systems-heavy action games.*

**Core instruction:** Model mechanics as data and shared rules, not one-off scripted outcomes. Include edge-case precedence, upper bounds, debug inspection, and tests for interactions between at least three systems.

**Procedure**
1. Define resources, entities, verbs, states, and rule precedence in a compact system grammar.
2. Make at least two mechanics interact through shared state rather than special-case scripts.
3. Add counters and caps to prevent infinite loops, dominant strategies, and exponential simulation cost.
4. Build a debug sandbox for combining states and reproducing surprising outcomes.

**Deliverables**
- System relationship map
- State and rule table
- Interaction sandbox

**Quality gates**
- [ ] Rules compose consistently
- [ ] Dominant loops have counters
- [ ] Simulation remains bounded

---

## Economy, Progression & Unlocks
*Gameplay · Use when: A game has currencies, crafting, shops, upgrades, loot, technology trees, or long-term progression.*

**Core instruction:** Centralize currencies and prices in validated data. Simulate progression, test negative and maximum values, prevent duplication exploits, and make each unlock expand strategy or expression rather than only inflate stats.

**Procedure**
1. Draw every resource source, sink, conversion, cap, and failure-state grant.
2. Spreadsheet or simulate early, mid, and late progression under conservative and optimal play.
3. Prefer sidegrades and new verbs over linear inflation; define catch-up and respec rules.
4. Detect infinite generation, negative-cost cycles, dead currencies, and mandatory grinding.

**Deliverables**
- Economy flow graph
- Progression curves
- Unlock table and exploit tests

**Quality gates**
- [ ] No unbounded resource loops
- [ ] Choices remain competitive
- [ ] Progress never requires idle repetition

---

## Economy, Balancing & Monetization

### Core formulas
~~~
XP to next level      = base * level^1.5              (base 40-100)
Enemy HP at wave n    = baseHP * 1.12^n
Enemy damage at wave n= baseDmg * 1.07^n
Upgrade cost at tier n= baseCost * 1.15^n
Damage reduction      = def / (def + 100)  (never reaches 100%)
Crit                  = 5% base, 1.5x-2x
Drop rate (rarity)    = common 60, uncommon 25, rare 10, epic 4, legendary 1
Pity timer            = guarantee rare after 15 drops without one
~~~

### Balancing method (do this in code, not by feel)
1. Put all numbers in one balance.json
2. Write a headless **simulator**: run 1000 fake runs with bots, output win rate, avg run length, DPS per weapon
3. Target: top option ≤ 1.3× median option; win rate 35–55% on Normal
4. Adjust numbers, re-run, commit the sim report

### Source/sink design
Every currency needs sources and sinks with a target flow: player earns ~1 meaningful upgrade per 2–3 runs; sinks must scale faster than sources late-game (prestige, cosmetics).

### Monetization models (pick ONE primary)
| Model | Best for | Notes |
|---|---|---|
| Premium (paid) | PC, narrative, tight games | $2–$15, no ads, Steam/itch |
| Free + rewarded ads | Hyper/casual mobile | Opt-in only: revive, 2× coins; 1 interstitial per 3+ min max |
| Free + IAP | Mid-core mobile | Remove ads, starter pack, cosmetics; never pay-to-win |
| Cosmetics / battle pass | Online games | Time-limited, no power |
| Pay-what-you-want | Jam/itch | Free download, optional support |

### Ethical rules (also improves reviews and store approval)
- No fake countdowns or dark patterns; clear prices; restore purchases button
- Children's content: COPPA/Families policy compliance, no behavioral ads
- Never gate core fun behind a wait timer

### Integrations (when asked)
- Android: Google Play Billing Library, AdMob (use test IDs in dev)
- PC: Steamworks (achievements, cloud saves) via GodotSteam / Steamworks.NET
- Web: itch.io, Poki/CrazyGames SDKs

### Analytics (privacy-respecting)
Track: session length, level fail rate, funnel drop-off, retention D1/D7. Keep opt-in and anonymous.

---

## Progression & Unlocks
*Design · Expand possibility without flattening early choices.*

Paces abilities, content and mastery goals across short and long-term progression.

**Procedure**
1. Separate horizontal unlocks that create options from vertical upgrades that increase power.
2. Give the player a meaningful choice within the first session and avoid mandatory tutorial-only unlocks.
3. Model power growth against enemy complexity and ensure old content does not become entirely trivial.
4. Define duplicate, max-level and save-migration behavior before implementing unlock grants.

**Outputs**
- Unlock cadence
- Power curve
- Build archetypes
- Mastery goals

**Checks**
- [ ] Each unlock changes a decision, route or expression.
- [ ] No single upgrade is strictly optimal in every situation.
- [ ] Progress can be restored deterministically after save migration.

**Useful tools / techniques:** Progression matrix, Power curve spreadsheet, Unlock transaction log

---

## Economy & Balance
*Design · Make choices viable with transparent math and live tuning.*

Models economies, damage, costs and difficulty with reproducible formulas and sensitivity analysis.

**Procedure**
1. Move balance values into versioned external data with units, allowed ranges and defaults.
2. Model baseline, optimal and worst-case play; simulate at least 1,000 seeded runs for stochastic economies.
3. Compare options using opportunity cost and situational utility, not damage per second alone.
4. Change one variable family at a time and record the hypothesis, result and rollback value.

**Outputs**
- Tuning data tables
- Economy sources and sinks
- Time-to-kill model
- Balance simulations

**Checks**
- [ ] No required progression depends on lucky drops without a pity or deterministic path.
- [ ] Dominant strategies and trap options are identified by simulation and playtest.
- [ ] The economy cannot overflow, go negative or duplicate through repeated claims.

**Useful tools / techniques:** Seeded Monte Carlo, Spreadsheets, Remote config

---

## Ethical Monetization & Live Content
*Design · Sustain the game without undermining its design.*

Evaluates premium, expansion, cosmetic and free-to-play models against audience and platform constraints.

**Procedure**
1. Choose the simplest model that fits the experience and audience before designing stores or currencies.
2. Keep paid power, loot boxes and energy timers out unless explicitly required and legally reviewed; disclose odds where applicable.
3. Price in local storefront tiers using server-verified catalog data and restore purchases idempotently.
4. Plan live content around reusable systems and player stories rather than an unsustainable manual content treadmill.

**Outputs**
- Monetization fit analysis
- Offer and price rules
- Content cadence
- Parental and refund handling

**Checks**
- [ ] Non-paying players can understand the value and limitations before purchase.
- [ ] Purchases survive retries, reinstall and offline launch according to store rules.
- [ ] Children are never targeted with manipulative urgency or disguised advertising.

**Useful tools / techniques:** StoreKit, Google Play Billing, Steam IAP, Remote catalog
