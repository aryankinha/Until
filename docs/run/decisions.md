# Decisions

- Use OpenCode V2 syntax (`opencode.json` with ordered `permissions`, `.opencode/agents/*.md`).
- Keep the default Build primary agent; subagents: until-researcher, until-critic, built-in general.
- Critic model: `opencode-go/glm-5.3` (different from builder `opencode-go/deepseek-v4.1-flash`).
- No git push, release, or Play upload.
- Research reports may only be written under `docs/research/`; critic may only write untracked screenshots under `artifacts/critic/`.
- Baseline captured from the current 1.2.1 debug build on the Pixel 8 API 36 emulator. The 4x2 widget and empty widget are real; 2x1/2x2/4x4 are the debug Widget Lab at 110/250 dp because only one real 4x2 widget is placed.
- `todowrite` is not exposed in this running session despite `experimental.todo`; STATE.md is the durable tracker and is updated after every phase/critic round.
- Custom agents were created in `.opencode/agents/`, but the currently running OpenCode process did not reload discovery (`Unknown agent: until-researcher`). Research/critic runs therefore use the built-in `general` subagent with the exact researcher/critic brief and the same file restrictions; the critic uses `opencode-go/glm-5.3` explicitly. A fresh OpenCode session will discover the custom agents.
- Verified fresh-session discovery: `opencode debug agents` lists `until-researcher`/`until-critic`; `opencode run --agent build ... skill until-design-system` loaded the skill and returned “# Skill: until-design-system — LOADED”. The current long-running session’s skill catalog is static, so this run reads SKILL.md directly and tells subagents the same.

- Today uses the word `Today` as the single dominant hero, not a numeral; on a widget with a timed Hours/Minutes unit the count keeps counting to the event time, and the word appears only when the displayed amount is 0. Affixes are hidden with Today.
- Transparent widget background keeps its meaning; add a config warning rather than a scrim. Corrupt-row tolerance, Frost-on-missing-key, and seconds rebase for auto-bound widgets are correctness prerequisites.

- Gate B round 1: **9.0/10 PASS**. Addressed non-blocking items: mirrored month/mini chevrons and Start/End labels, confirmed-pin binding via `EXTRA_APPWIDGET_ID` (no TTL race), component geometry boundary tests, and doc-drift/selection/report corrections. Play screenshot refresh remains owner-side.
- Gate B delta re-check at `948a2f0`: **5/10 FAIL** (hard cap). The exact-ID-only binding assumed `EXTRA_APPWIDGET_ID`, which Pixel launcher omits; pinning End Game placed Today Event. Fixed by treating the success callback as confirmation and binding the newest unconfigured widget once on the next update, with the exact-ID path retained. Live re-test bound End Game; docs softened to the launcher-dependent contract.
- Gate B round 2 at `db0d7ac`: **9.5/10 PASS**. Independent pin of End Game bound id 15 to `future`; cancelled-sheet test with three bait widgets bound nothing. Remaining non-blocking: add unit coverage for the pin state machine, launcher ghost IDs, 120 s confirmed window, roadmap items.
- 1.3.1 Play readiness: add a local in-app Privacy screen reachable from populated and empty Home states; no WebView or network permission; online policy opens through the system browser. Policy email is `aryankinha2@gmail.com`; policy date 14 Dec 2026. Play screenshots are 24-bit RGB PNGs (no alpha). Do not rename the package or upload key yet; present brand/name options before the first Play upload because the package becomes permanent after upload.

- 14 Dec 2026: changed applicationId and namespace to `com.untilstudio.until` (Until Studio) after user decision. App display name remains Until; support email and public developer name remain unchanged. Existing upload key/certificate subject (`O=Aryan Kinha`) was left unchanged per instruction; upload-key regeneration remains optional before first Play upload. Rebuilt 1.3.1 (6) artifacts.
