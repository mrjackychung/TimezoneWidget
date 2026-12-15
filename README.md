# Honolulu Time Widget

Android 桌面小工具：點一下，在 **Pacific/Honolulu** 與 **Australia/Sydney** 之間切換系統時區。

## 功能

| Widget | 大小 | 說明 |
|---|---|---|
| Honolulu Time | 2×2 | 顯示 Honolulu 時間與日期，點擊切換系統時區 |
| Honolulu 1x1 | 1×1 | 精簡版，只顯示 🌺 與時間，點擊切換系統時區 |
| Sydney + Honolulu 雙時鐘 | 2×1 | 同時顯示兩地時間，不改系統時區，**不需要 Shizuku 或任何權限** |
| SIM 設定 | 2×1 | 點擊直接開啟手機的 SIM／行動網路設定頁（不能直接開關 SIM） |

切換規則：目前不是 Honolulu → 切到 Honolulu；目前是 Honolulu → 切回 Sydney。切換時會同時關閉「自動時區」，否則系統會立刻改回去。

## 運行時依賴

- **Android 7.0（API 24）以上**
- **Shizuku**（必須）：Android 不允許一般 App 修改系統時區，本 App 透過 Shizuku 以 shell 權限執行命令：
  - `settings put global auto_time_zone 0`
  - `cmd time_zone_detector set_auto_detection_enabled false`
  - `cmd time_zone_detector suggest_manual_time_zone --zone_id <ID>`
  - `cmd alarm set-timezone <ID>`

### 第一次使用
1. 安裝並啟動 Shizuku（Android 11+ 可用「無線調試」在手機上啟動，不需電腦）。
2. 開啟本 App，按「授權 Shizuku」並允許。
3. 桌面加入 widget，點擊即可切換。

啟動成功後可關閉無線調試與開發者選項，Shizuku 通常仍會繼續運行；**手機重新開機後需要重新啟動 Shizuku**。

## 建置依賴

| 項目 | 版本 |
|---|---|
| 語言 | Java 17 |
| Android Gradle Plugin | 8.5.2 |
| Gradle | 8.7 |
| compileSdk / targetSdk | 34 |
| minSdk | 24 |
| `dev.rikka.shizuku:api` | 13.1.5 |
| `dev.rikka.shizuku:provider` | 13.1.5 |
| AndroidX | 啟用（Shizuku 函式庫間接需要） |

依賴來源：Google Maven、Maven Central。沒有其他第三方函式庫。

## 建置

### GitHub Actions（預設）
推送到 `main` 會自動執行 `.github/workflows/build.yml`：
1. JDK 17（Temurin）
2. Gradle 8.7（使用 runner 預裝的 Android SDK）
3. `gradle assembleDebug`
4. 把 `app-debug.apk` 發佈到 **Releases**（`HonoluluWidget.apk`）

### 本機建置
需要 JDK 17、Android SDK（platform 34、build-tools），以及 Gradle 8.7：

    gradle assembleDebug

輸出：`app/build/outputs/apk/debug/app-debug.apk`

## 專案結構

    app/src/main/java/com/mrjackychung/tzwidget/
      HonoluluWidget.java       2×2 widget，接收點擊並呼叫切換
      HonoluluWidgetSmall.java  1×1 widget
      SimWidget.java            SIM 設定捷徑 widget
      ShizukuSwitch.java        透過 Shizuku 執行切換命令
      MainActivity.java         授權 Shizuku 與測試切換
    app/src/main/res/           layout / xml(widget 設定) / drawable
    .github/workflows/build.yml 自動建置與發佈

## 已知限制

- 只能切換 Honolulu / Sydney；要改其他時區需修改 `ShizukuSwitch.java` 中的 `TZ`、`HOME`，以及 widget layout 裡 TextClock 的 `android:timeZone`。
- Widget 的時鐘固定顯示 Honolulu 時間，不會跟著系統時區變。
- 命令在不同 Android 版本／廠牌上可能有差異，未在所有機型上測試。
- 目前是 debug 簽名的 APK。
- SIM widget 無法直接開關 SIM 卡（需要系統簽名權限）。
