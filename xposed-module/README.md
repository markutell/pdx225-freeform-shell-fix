# PDX225 Freeform Xposed module (experimental 0.1.0)

This is a runtime Xposed workaround for the LineageOS 24.0 Xperia 10 IV (`pdx225`) issue where `FreeformFallbackTransitionObserver` tries to move legacy freeform tasks into a Desktop Mode desk on the internal display.

## What it does

- Hooks only `com.android.systemui`.
- Hooks `com.android.wm.shell.desktopmode.FreeformFallbackTransitionObserver.onTransitionReady`.
- If a transition contains a task in `WINDOWING_MODE_FREEFORM` (5) on display 0, it skips this observer callback. This prevents that observer from trying to move the internal-display task into a Desktop Mode desk.
- It does not replace `SystemUI.apk`, patch framework files, or create a custom titlebar.

## Caption behavior

The supplied LOS 24 source for `CaptionWindowDecorViewModel.shouldShowWindowDecor()` already returns true for `WINDOWING_MODE_FREEFORM` after confirming that `DisplayController` tracks the display. This initial module intentionally leaves that native caption path untouched. The `CaptionVisibilityHelper` hook is not used because it is not the legacy caption view-model's direct gate.

## Important limitations

- Experimental: it has not been run on the device yet.
- It does not build or flash a ROM.
- It suppresses the fallback observer for any display-0 freeform task in a transition. It does not inspect desk membership. This is deliberately limited to the internal display and the specific observer.
- It cannot guarantee the task remains visible; that must be tested on the phone.
- If the hook is not invoked, check Vector/LSPosed logs and make sure `System UI` (`com.android.systemui`) is enabled in the module scope.

## Build

The GitHub Actions workflow at `.github/workflows/build-freeform-xposed.yml` builds the APK. Artifact name: `pdx225-freeform-xposed-debug`.

## Install and enable

1. Install the built APK.
2. Enable `PDX225 Freeform Hook` in Vector/LSPosed.
3. Add **System UI** (`com.android.systemui`) to its scope.
4. Reboot.
5. Check Xposed logs for `Hook installed in SystemUI`.
6. Test by launching a freeform task, then opening a fullscreen app.

Disable the module and reboot to revert.
