# Ter:API guide for agents

Use `terapi` to notify the user on their Android phone. It is installed at `/usr/local/bin/terapi`.

## Rules
- For long tasks (builds, downloads, installs): wrap the command with `terapi run`, start it in the background, tell the user it is running, then stop. Do not poll.
- Read the log only when the user asks or reports the result.
- Send one notification per finished task. Never put tokens or secrets in a notification or report.
- Write notification text in the user's language.

## Long task
```bash
nohup terapi run -n "Gradle" -- gradle assembleDebug > build.log 2>&1 &
```
`terapi run` sends success or failure with the elapsed time and keeps the exit code.
It takes a single program; for pipes or `&&` use `terapi run -- sh -c '...'`.

## Task finished
```bash
terapi notify -c "Đã hoàn thành việc sửa đổi"
```

## Finished with a report
```bash
terapi notify -c "Đã hoàn thành việc sửa đổi" -r - <<'MD'
# Changes
| File | Change |
|---|---|
| `path/to/file` | What changed |

- Build: **OK**
MD
```
Supported: headings, tables, bullet lists, fenced code, bold, inline code. The user taps the notification to read it.

## Options
`-c` content (required), `-t` title, `-l` highlight, `--color #RRGGBB`, `--id N` (update), `-r FILE|-` report.

## If it fails
- `Connection refused`: ask the user to open the Ter:API app.
- `401`: ask the user to copy the token command from the app again.
- Missing `~/.terapi_token`: same as above.
