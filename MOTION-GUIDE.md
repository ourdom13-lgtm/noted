# Motion guide — what I learned, free

Notes from studying the free sources, and what each one changed in this codebase.
Kept in the repo because the rules are easier to obey when they sit next to the code
that breaks them.

Sources studied (all free): Apple *Designing Fluid Interfaces* (WWDC18/803), Material 3
motion physics + spring tokens, the Compose animation docs and codelab, and Emil
Kowalski's public `skills` repository (~106 KB of distilled rules and formulas).

---

## The ten rules that matter

1. **Every animation answers "why".** Purpose must be one of: spatial consistency,
   state indication, feedback, explanation, preventing a jarring change, or delight
   at a rare moment. "It looks cool" on something seen often is not a purpose.
2. **Frequency decides everything.** 100+ times a day → no animation. Tens a day →
   remove or drastically reduce. Occasional (sheets, dialogs) → standard. Rare →
   delight is allowed.
3. **Product UI motion lives under 300 ms.** Modals, drawers, sheets and toasts are
   the documented exceptions at 200–500 ms. Exits run slightly faster than entrances.
4. **Ease-out for entering and exiting, ease-in-out for on-screen movement.**
   `ease-in` on UI is always a bug. Built-in curves are too weak; use
   `cubic-bezier(.23, 1, .32, 1)`.
5. **Never scale from zero.** Start at 0.9–0.97 plus opacity. Nothing in the world
   appears from nothing.
6. **Interruptible or it is broken.** A retargeted animation must continue from the
   current value and velocity. Springs do this; tweens and keyframes restart.
7. **Never make the user wait for an animation.** State changes on the click, not on
   animation end. No `isAnimating` guards, no disabled triggers.
8. **Animate from frequency-appropriate weight.** Press feedback 0.95–0.98 over
   100–160 ms. Silent gaps, not staged queues.
9. **Stagger sparingly.** 30–80 ms steps, whole group under ~300 ms, first handful
   only. Never on high-frequency lists. Uniform delays read as a metronome.
10. **Reduced motion means fewer and gentler, not none.** Keep opacity and colour,
    remove position changes.

And the one that reframes the whole effort:

> **Weight comes from amplitude and easing, not from duration.** A long duration does
> not read as heavy, it reads as slow. A big move with a violent ease-out and a long
> visible tail reads as heavy *and* fast.

---

## What that changed here

| Was | Now | Why |
| --- | --- | --- |
| travel = 620 ms tween | travel = spring, ζ 0.9 / k 700 (~290–324 ms settle) | interruptible, inside the 300 ms norm |
| card entrance 520 ms, rise 22 dp, from 0.94 | 260 ms, rise 16 dp, from 0.96 | rule 3 + rule 5 |
| stagger 45 ms × 6 = 270 ms tail | 30 ms × 4 = 120 ms | rule 9 |
| press dip 0.955 with a spring | 0.97 over 160 ms ease-out | rule 8 |
| the page behind recedes to 0.955 | recedes to 0.98 | a big drop was heavy-handed |
| fallback reveal scaled from **0.18** | 0.94 | rule 5 — this is almost certainly why that version felt wrong |
| reduced motion = everything snaps to 0 ms | movement dropped, fade kept at 150 ms | rule 10 |
| "calm for travel, bouncy for touch" | **spatial vs effects** | M3's axis: spatial springs may overshoot (0.8, fast 0.6), effects springs never do (1.0) |

Our springs, mapped to Material 3's published tokens:

| Ours | ζ / k | M3 token |
| --- | --- | --- |
| `calmTravel()` | 0.9 / 700 | standard default-spatial |
| `calmSlow()` | 0.9 / 300 | standard slow-spatial |
| `calmSpring()` | 1.0 / 380 | critically damped settle |
| `bouncy()` | 0.6 / 800 | expressive fast-spatial |

---

## Where I disagree with the rules, honestly

Two rules conflict with the direction asked for on this project, and it is worth
naming rather than quietly obeying or quietly ignoring:

- **The grid entrance stagger is, strictly, a finding.** The note grid is high-frequency
  list navigation, and rule 2 says reduce or remove. It survives at 30 ms × 4 because
  it is the app's one expressive moment per shelf visit — but if it ever feels like a
  queue rather than a wave, delete it rather than tune it.
- **Rule 3 says under 300 ms; the reference clips that were rejected as "not heavy
  enough" run at 600–900 ms.** Those clips are showreels seen once, not an app opened
  forty times a day. The resolution is the reframe above: keep it short, buy weight
  from amplitude and the ease-out tail. If it still reads light, the answer is a
  bigger move, not a longer one.

---

## Done in beta8

- **Velocity handoff.** `ui/components/Gestures.kt` — edge-swipe back and the
  pull-down-into-the-button collapse both write position per event while the finger
  is down and pass `initialVelocity` to the settling spring on release. Dismissal is
  distance *or* flick (700 dp/s back, 900 dp/s down), and crossing the threshold
  ticks the haptics once.
- **Measurement.** `perf/Smoothness.kt` tracks every frame with `JankStats` in debug
  builds and logs magnitude *and* percentile: `screen / frames / janky % / p50 / p95
  / worst`. It is the only way to know whether any of the above actually works,
  because a dropped frame is invisible in a screenshot and I have no device.

## Still not done (from the same sources)

- **Momentum projection.** Resting position should be projected from velocity, not
  snapped to the nearest boundary.
- **Rubber-banding** at scroll and sheet limits instead of hard stops.
- **`LookaheadAnimationVisualDebugging`** (Compose 1.11+) would replace my browser
  filmstrip as the way to debug shared elements. Worth upgrading for.
- **Asymmetric timing** on press-and-hold interactions: slow while the user is
  deciding, fast when the system responds.

---

## How to check any of this without a phone

`motion-lab/motion-lab.py` renders the grid, the button and the reveal using the
numbers parsed out of `ui/theme/Motion.kt`, pauses the animation clock at fixed
timestamps, and screenshots a filmstrip. It has already caught four bugs that would
have shipped blind:

1. an easing string copied from Kotlin verbatim (`cubic-bezier(.16f, 1f, .3f, 1f)`) —
   invalid CSS, every animation silently dead;
2. clip insets fed in the wrong order;
3. clipping alone sweeping over blank paper, then snapping text in;
4. the page invisible because the stylesheet still said `opacity: 0`.

It verifies timing and geometry. It cannot verify the Compose implementation, and it
cannot verify feel.
