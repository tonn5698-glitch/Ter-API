# Ter:API

A tiny Android app and CLI that let shell scripts in **proot-distro / Termux** post native Android notifications, similar in spirit to Termux:API. Any program that can run a command or send an HTTP request can use it.

## Features

- **Custom notifications:** title, content, highlighted text and accent color.
- **Heads-up alerts:** uses a high-importance channel so results pop up on screen (subject to your system settings).
- **Command wrapper:** `terapi run` executes any command, then reports success or failure with the elapsed time. The command's exit code is preserved.
- **Markdown reports:** attach a report to a notification; tap it to open a rendered view with tables.
- **Updatable notifications:** reuse an `--id` to replace a previous notification.
- **Local only:** the server listens on `127.0.0.1:8765` and requires a per-install token.

## Requirements

- Android 8.0 or newer
- Python 3 for the `terapi` CLI

## Setup

1. Install the APK from [Releases](https://github.com/tonn5698-glitch/Ter-API/releases).
2. Open the app and allow notifications. This starts the background service.
3. Tap the copy button and paste the command into your terminal. It saves the token to `~/.terapi_token`.
4. Install the CLI from the cloned repo or the downloaded release asset:

```bash
install -m755 terapi /usr/local/bin/terapi    # in Termux: $PREFIX/bin/terapi
```

Open the app again after a reboot or if it was force-stopped.

## Usage

### Send a notification

```bash
terapi notify -t "Ter:API" -c "Build Successful in 38s" -l "38s" --color "#00C853"
```

| Option | Description | Default |
|---|---|---|
| `-c`, `--content` | Body text (required) | |
| `-t`, `--title` | Title | `Ter:API` |
| `-l`, `--highlight` | Part of the content to emphasize (first match) | none |
| `--color` | Accent and highlight color | `#00C853` |
| `--id` | Notification ID, reuse it to update | auto |
| `-r`, `--report` | Markdown file, or `-` for stdin | none |

Highlighted text is bold. Some devices do not show the color inside the text.

### Wrap a long-running command

```bash
terapi run -- python3 build.py
terapi run -n Gradle -- ./gradlew assembleDebug
```

### Attach a report

```bash
terapi notify -c "Changes completed" -r report.md
```

Supported Markdown: headings, tables, bullet lists, fenced code blocks, bold and inline code.

## HTTP API

Use it directly without the CLI:

```bash
curl -X POST http://127.0.0.1:8765/notify \
  -H "X-Token: $(cat ~/.terapi_token)" \
  -d '{"title":"Ter:API","content":"Done in 38s","highlight":"38s"}'
```

JSON fields: `title`, `content`, `highlight`, `color`, `id`, `report`. Maximum body size is 1 MiB.

Responses: `200` OK, `400` bad request, `401` wrong token.

The token can also be set with the `TERAPI_TOKEN` environment variable (CLI only).

## Build

Requires JDK 17, Gradle 8.14 and Android SDK 34.

```bash
gradle assembleDebug
```

`gradle.properties` points to an ARM64 `aapt2` at `/usr/local/bin/aapt2`. On x86-64, remove that line. Set `ANDROID_HOME` or create `local.properties` with your SDK path.

## License

See [LICENSE](LICENSE).
