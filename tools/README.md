# Development and verification tools

These scripts support reproducible checks; they are not part of the app UI.

| Script | Purpose |
| --- | --- |
| `synthesise_audio.py` | Reproduce the bundled original sound assets. |
| `validate_content_sql.py` | Validate bundled learning content and SQL assumptions. |
| `probe_public_apis.py` | Report current public API reachability independently of deterministic tests. |
| `run_device_checks.sh` | Run instrumented tests, reinstall the test APK and verify full reset. Use only a disposable emulator. |
| `check_reset_on_device.py` | Seed a genuine quiz, confirm reset and verify that local data is gone. Deletes target app data. |

Other audio-generation or screenshot helpers retain their original development purpose. Read each script before running it. CI uses the same checked-in scripts so results are reviewable.
