# Open issues during evidence collection

## PTER-SAMPLES-001: built-in pterygium samples return to home

- Reported by the user on 28 November 2026.
- Action: select a built-in pterygium sample.
- Observed by user: module closes/returns to the home screen instead of showing the result.
- Status: untriaged; not independently reproduced. No crash log or exact installed APK version has been supplied. A process crash has not been established.
- Current demonstration path: import/select a saved photo. The user supplied two result/heatmap pairs from this workflow.
- This evidence upload does not fix the bug or count built-in sample execution as passing.
- Next investigation: identify the installed APK version, reproduce on that build and inspect the relevant Android logs before changing code.


## DE-SYMPTOM-TEXT-001: replacement characters in symptom-answer separators

The original user-supplied 0.9.18 symptom text contains three U+FFFD characters between question labels and the answer “Occasionally”. All answer words and timing values are legible. Original bytes are retained in the evidence; no encoding repair was silently applied. Root cause is untriaged and could involve export or subsequent text handling. This observation alone does not establish an app-side encoding bug. A future check should compare the phone's original share text/file with the received bytes.
