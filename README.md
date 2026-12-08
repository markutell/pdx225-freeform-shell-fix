# PDX225 LineageOS 24 legacy Freeform patch (v2)

Base source: `LineageOS/android_frameworks_base` commit `2944bd692daa13ad76fdf9a1914f15d62b2f846f` (the source revision identified in the uploaded source archive).

## What this patch changes

1. `FreeformFallbackTransitionObserver` now filters orphan-Freeform recovery to displays that actually support Desktop Mode. It leaves legacy Freeform tasks on unsupported displays under the existing Freeform task handling path instead of trying to move them into a desk.
2. `WMShellModule` injects `DisplayController` and `DesktopState` into that observer. This closes the constructor/DI wiring omission in v1.
3. `CaptionVisibilityHelper.shouldCreateCaption()` allows explicitly Freeform tasks to create window decorations even when projected-display Desktop Mode eligibility would reject the display.
4. The observer unit test covers the unsupported-display case.

## Validation boundary

The workflow checks patch applicability, whitespace, and key DI/source wiring, then uploads the patched source. It does **not** compile WMShell, run Android unit tests, build a ROM, or prove runtime behavior. Do not flash this patch as a prebuilt binary; it is a source patch for the matching `frameworks/base` revision.

Run the workflow from the Actions tab after pushing these files. If it passes, the artifact is named `pdx225-freeform-patched-source-v2`.
