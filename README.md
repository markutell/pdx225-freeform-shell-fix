# PDX225 Freeform Shell investigation

Stage 1 only: inspect the exact LineageOS 24.0 Shell source related to
`FreeformFallbackTransitionObserver` and freeform window decorations.

This workflow does not build, flash, or modify the phone. It collects source
files from the public LineageOS `lineage-24.0` branch into a GitHub Actions
artifact so the patch can be designed against the real implementation.
