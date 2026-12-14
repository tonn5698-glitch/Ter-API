# Ter:API

API thông báo Android cho proot-distro / Termux, qua HTTP `127.0.0.1:8765`.

## Cài đặt
1. Cài APK, mở app, cho phép thông báo.
2. Bấm **Copy lệnh lưu token**, dán vào terminal.
3. `install -m755 terapi /usr/local/bin/terapi` (cần python3)

## Dùng
```bash
terapi notify -t "Ter:API" -c "Build Successful in 38s" -l "38s" --color "#00C853"
terapi notify -c "Đã hoàn thành việc sửa đổi" -r report.md   # nhấn để xem bảng
terapi run -n Gradle -- ./build.sh                           # tự báo kết quả
```

## Build
JDK 17, Gradle 8.14, Android SDK 34: `gradle assembleDebug`

`gradle.properties` đang trỏ aapt2 bản ARM64 (`/usr/local/bin/aapt2`). Máy x86-64 thì xoá dòng đó.
