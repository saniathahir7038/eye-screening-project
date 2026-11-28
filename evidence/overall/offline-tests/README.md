# Offline demonstration evidence
+
+The user approved public publication of the pterygium, keratoconus and dry-eye offline-test screenshots for this collection on 28 November 2026. This approval covers the identified three-module screenshot set, not other eye media or unrelated exports.
+
+| Module | Evidence status |
+|---|---|
+| Pterygium | Result screenshot with Airplane mode icon received |
+| Keratoconus | Offline rerun evidence pending |
+| Dry eye | Offline rerun evidence pending |
+
+## Pterygium final-state screenshot
+
+![Pterygium result with Airplane mode visible](pterygium-airplane-result.jpg)
+
+The status bar shows the Airplane mode icon. The app displays **No visible pterygium pattern**, model score **0.062**, threshold **0.168**, and technical quality values matching the earlier own-eye demonstration: 1082 × 1442 pixels, brightness 112.7, contrast 59.2 and sharpness 2730.5. Clinical normality is not established.
+
+The screenshot was supplied in response to instructions to disable networking, reopen the app and freshly analyse a locally saved image. It documents a result displayed with Airplane mode enabled. A final-state screenshot does not independently establish that Wi-Fi remained disabled, that inference started after networking was disabled, or that a cached result was not used. Those execution steps are not visible. This is supporting user-assisted demonstration evidence, not an instrumented end-to-end network test.
+
+The “Pterygium sample 1609” selector and “Run sample test” button are visible above the own-eye image. Their presence does not prove that a bundled sample ran; the [reported sample failure](../KNOWN-ISSUES.md) remains open. The installed app version is not visible.
+
+## Remaining offline checks
+
+Keep Airplane mode enabled and Wi-Fi disabled. Recalculate maps from a locally stored keratoconus image rather than merely reopening saved maps. Reanalyse the locally stored dry-eye video rather than reopening its saved result. Capture the fresh results with the status bar visible; a short screen recording that includes the network settings and analysis steps would provide stronger execution evidence.
+
+[Structured observations](observations.json) distinguish the visible result from unobserved execution steps. APP04 remains Partial until the required three-module demonstration is documented; architecture/source evidence alone is not a measured pass for every path.
+