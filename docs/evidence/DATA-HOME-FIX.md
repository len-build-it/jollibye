# Data folder location fix

Recorded: 2026-12-08T21:50:00+08:00
Branch: `claude/project-thread-ll0hn5`

## Problem

Len ran `jollibye.jar` from `C:\Users\User\Desktop\Jollibye-Submission` and on exit saw "Save Failed Before Exit: Could not save data files to data: C:\Windows\system32\data".
`App.java` opened `data` and `backend` relative to the working directory.
The `.jar` file association runs `javaw.exe -jar "%1"` without a working directory, so a double-click can start in `C:\Windows\System32`.

## Change

- New `jollibye.persistence.AppHome` picks the folder for `data` and `backend`: the folder of `Jollibye.exe` (from `jpackage.app-path`), else the folder of the JAR, else the working directory for runs from compiled classes (IntelliJ and `scripts\run.ps1`).
- If the chosen install folder cannot be written, it falls back to `%USERPROFILE%\Jollibye`.
- `App.java` writes the seed data on the first start when the `data` folder is missing, so the folder exists before the first exit.
- `README.md` Data section now says where the files go.
- New `AppHomeChecks` covers the JAR, exe, compiled classes, unknown code source, and unwritable-folder cases.

## Checks

| Time | Check | Result |
| --- | --- | --- |
| 2026-12-08T21:40+08:00 | Reproduce: old Submission JAR copy started with working directory `C:\Windows\System32` (`scripts\smoke.ps1 -WorkingDir`) | Failure reproduced: stderr `[SqlExporter] Export failed: C:\Windows\System32\backend`; the exit save uses the same relative path. |
| 2026-12-08T21:44+08:00 | `.\scripts\check.ps1` | Pass: 17 passed, 0 failed (includes new `AppHomeChecks`). |
| 2026-12-08T21:44+08:00 | `.\scripts\package.ps1` | Pass: `out\jollibye.jar`, 22,433,050 bytes. |
| 2026-12-08T21:45+08:00 | New JAR copy in a temp folder, smoke with working directory `C:\Windows\System32` | Pass: ran 10 seconds, empty stderr, `data\` (5 files) and `backend\jollibye_data.sql` created next to the JAR, nothing in System32. |
| 2026-12-08T21:46+08:00 | Association command (`LibericaJDK-21-Full\bin\javaw.exe -jar <jar>`) with working directory `C:\Windows\System32` | Pass: running after 8 seconds, `data\` and `backend\` seeded next to the JAR. |
| 2026-12-08T21:47+08:00 | Rebuilt `out\windows\Jollibye-Windows.zip` (65,198,066 bytes, 188 entries, same layout), unzipped `Jollibye.exe` started with working directory System32 and with `%USERPROFILE%` | Pass: both running after 9 seconds, `data\` and `backend\` seeded next to `Jollibye.exe`, no `data` in System32 or the user folder. |
| 2026-12-08T21:48+08:00 | JAR in a folder with write denied (icacls), working directory System32 | Pass: data seeded in `%USERPROFILE%\Jollibye`; that test folder was then deleted. |

## Limitations

- An Explorer double-click (`Start-Process` on the `.jar`) did not start a process from this automated shell, so the double-click was emulated with the association's exact command and a System32 working directory.
- The Exit System save itself was not clicked through; the first-start seed save exercises the same `TextFileDataStore.save` path and folder.
- Pending Len: double-click `jollibye.jar` and `Jollibye.exe` in `Jollibye-Submission`, then Exit System, and confirm no error.

## Copies updated

`out\jollibye.jar`, `out\windows\Jollibye-Windows.zip`, `out\windows\dist\Jollibye\app\jollibye.jar`, and in both `C:\Users\User\Desktop\Jollibye-Submission` and `out\Jollibye-Submission`: `jollibye.jar`, `Jollibye-Windows.zip`, `README.md`, and the changed source files.
