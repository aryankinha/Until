# Feature spec — true-size pin preview + confirmation

## 1. Problem and evidence

The pin sheet preview is 250×110, while a placed 4×2 is ~361×217; the user judges a smaller widget than they get. After “Add to home screen” there is no confirmation that the widget was placed; a refused pin only shows a fallback Toast. Evidence: `docs/audit/01-codebase.md` P1.2 (pin preview 250×110); `docs/audit/04-competitive.md` GAP-1/manual placement; `docs/ux-flows.md` pin journey.

## 2. Identity fit

Makes the widget the object and the preview honest. No new surface, card, permission, or color.

## 3. User story and flow

As someone placing a widget, I want the preview to match the placed card and a confirmation when it lands, so I trust the pin.

- Tap “Add home screen widget” → system pin sheet with a current-size preview.
- Add → success callback → Toast “Widget added. Long-press it to change settings.”
- Bind the callback's widget ID when supplied; Pixel launchers omit it, so a confirmed callback may bind the newest unconfigured widget once. A cancelled sheet must never bind.
- Cancel/unsupported → existing fallback / no confirmation.
- No custom sheet, no notification.

## 4. UI states

- Pin preview: `WidgetRenderer.build` at `min(screenWidth - 48, 360)` × 220, not 250×110; Frost; bound event.
- Success: one Toast; no persistent UI.
- Unsupported: existing “Long-press your Home screen…” Toast.
- Canceled: no Toast.
- Empty event: preview uses TAP TO CHOOSE; success still lands; tap config.
- Dark/2.0: the system sheet handles it; preview uses the theme.

## 5. Data and migration

Existing `PendingPin` 120 s TTL. Add a non-exported `PinResultReceiver` with a unique action and a success `PendingIntent`; no new permission. No stored data.

## 6. Accessibility

The system pin sheet handles TalkBack; the Toast is announced. The preview has a real content description via the renderer. 48 dp action.

## 7. Battery / privacy

No network, no alarm, no foreground service. The receiver is a one-shot broadcast.

## 8. Tests

- Manual: supported launcher (Pixel), unsupported path, cancel, dark/light, bound event and empty.
- Regression: pending pin still binds the new widget; no retarget.
- Build/lint.

## 9. Rollback

Remove the receiver and callback; revert preview size. No data impact.
