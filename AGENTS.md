# Until — project rules for OpenCode

Local-first Android countdown app + home-screen widget. The widget is the object; each placed widget keeps its own settings. Code is the source of truth; the docs under `docs/` are hints and must be verified against the current commit.

## Product principles (do not break)

1. One number, one line of context. Hierarchy from scale and spacing, not containers or colour.
2. Ink on paper: flat, 1 dp hairlines, zero elevation, no cards, no shadows.
3. Whitespace is the layout. Generous margins and a 4/8 dp rhythm.
4. Numerals are the interface: Inter, tabular figures, tight tracking, one dominant count.
5. Restraint: one applied accent, a small type set, three motion behaviours, no looping motion.
6. The widget is the object: per-widget settings, no silent retargeting of deleted events.

## Hard constraints

- No `INTERNET`, accounts, analytics, ads, backend, notifications/alarms, exact alarms, foreground services, per-second RemoteViews updates.
- No new permissions. No heavy dependencies; justify any library with size cost and alternative.
- `targetSdk 36`, 16 KB page-size alignment, Data safety remains "no data collected".
- Saved countdowns and per-widget settings must survive; add migrations/defaults.
- Never commit keystores, credentials, or `keystore.properties`. Never `git push` from this project.
- Keep changes small, reversible, and committed in logical chunks.

## Build / verify

```bash
export JAVA_HOME=/Library/Java/JavaVirtualMachines/zulu-17.jdk/Contents/Home
./gradlew assembleDebug testDebugUnitTest lintDebug
./gradlew bundleRelease
```

Emulator: Pixel 8 API 36, 1080×2400, 420 dpi. Phone: OnePlus CPH2585 (do not modify during automated runs). Screenshots: `artifacts/baseline/` before, `artifacts/after/` after.

## Skills

Load the relevant skill with the `skill` tool BEFORE touching code. If the skill tool is unavailable or errors in a long-running session, read `.opencode/skills/<id>/SKILL.md` directly and say which file you loaded.

- `until-design-system` — tokens, principles, UI pass/fail checklist.
- `apple-widget-rulebook` — Apple HIG/WidgetKit rules with portability notes.
- `android-widget-engineering` — RemoteViews, sizing, scheduler, launcher matrix, battery.
- `countdown-semantics` — date/time rules and required unit tests.
- `until-feature-spec` — template to fill before coding any feature.
- `until-qa-verification` — build/test/screenshot/font-scale/TalkBack loop.
- `play-release-readiness` — version, AAB, Data safety, screenshots, release notes.

## Phase tracking

State lives in `docs/run/STATE.md`; decisions in `docs/run/decisions.md`; doc drift in `docs/run/doc-drift.md`; owner decisions in `docs/research/needs-user-decision.md`. Update STATE after every phase and critic round.
