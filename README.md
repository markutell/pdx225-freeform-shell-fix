# PDX225 LineageOS 24.0 legacy Freeform patch

Base source:
- Repository: LineageOS/android_frameworks_base
- Branch: lineage-24.0
- Commit: 2944bd692daa13ad76fdf9a1914f15d62b2f846f

## What this patch changes

1. FreeformFallbackTransitionObserver only attempts desk recovery when the task's
   display is actually reported as supporting desktop mode. This prevents a
   legacy freeform task on an unsupported internal display from being moved to
   a nonexistent desk.
2. CaptionVisibilityHelper allows an existing FREEFORM task to create its
   caption on any display tracked by DisplayController, even when the display
   does not support Desktop Mode.
3. Adds a unit test for the unsupported-display fallback case.

## Important

This is a source patch, NOT a flashable ZIP, APK, or compiled SystemUI/Shell.
The GitHub workflow validates patch applicability and packages the patched
source. A full LineageOS build is still required to produce installable system
images/APKs. Do not flash this patch directly.
