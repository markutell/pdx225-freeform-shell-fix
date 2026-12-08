# PDX225 LineageOS 24 Legacy Freeform patch (v3)

Base: `LineageOS/android_frameworks_base`, commit `2944bd692daa13ad76fdf9a1914f15d62b2f846f`.

## Changes

1. `FreeformFallbackTransitionObserver` now checks the task's display before trying Desktop Mode recovery. It only sends orphan Freeform tasks to a desk when the display is tracked and supports Desktop Mode. This avoids the fallback path trying to recover legacy Freeform tasks into a desk on an unsupported display.
2. `WMShellModule` supplies the observer's new `DisplayController` and `DesktopState` dependencies.
3. `CaptionVisibilityHelper.shouldCreateCaption()` lets legacy Freeform tasks bypass the projected-display Desktop Mode eligibility gate. It still returns false when the display is not tracked.
4. Observer tests cover both unsupported and untracked displays.

## Apply

Apply `pdx225-los24-freeform-legacy.patch` at the root of the matching `frameworks/base` checkout:

```sh
git apply --check /path/to/pdx225-los24-freeform-legacy.patch
git apply /path/to/pdx225-los24-freeform-legacy.patch
git diff --check
```

## Validation boundary

The included GitHub Actions workflow checks applicability, whitespace, and source wiring against the exact base commit, then uploads the patched source files. It does **not** compile WMShell, run `WMShellUnitTests`, build a ROM, or establish runtime success. A full LineageOS build/test is still required before flashing.
