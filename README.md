# Honolulu Time Widget

Android 桌面小工具：點一下，在 **Pacific/Honolulu** 與 **Australia/Sydney** 之間切換系統時區。

## Widget
| Widget | 大小 | 說明 |
|---|---|---|
| Honolulu Time | 2×2 | 顯示 Honolulu 時間與日期，點擊切換時區 |
| Honolulu 1x1 | 1×1 | 精簡版，點擊切換時區 |
| SIM 設定 | 2×1 | 點擊開啟手機 SIM／行動網路設定頁（不能直接開關 SIM） |

## 原理
Android 不允許一般 App 直接改系統時區。本 App 使用**無障礙服務（AccessibilityService）**：
點 widget → 開啟系統「日期與時間」設定 → 自動關閉自動時區、選擇地區（United States / Australia）與時區（Honolulu / Sydney）→ 回到桌面。
不需要 Shizuku、不需要 root。

## 使用
1. 安裝 APK。若無法開啟無障礙：設定 → 應用 → Honolulu Time → ⋮ → **允許受限制的設定**。
2. 設定 → 無障礙 → 已下載的應用 → Honolulu Time → 開啟。
3. 桌面加入 widget，點擊即可。

## 建置依賴
Java 17、Android Gradle Plugin 8.5.2、Gradle 8.7、compileSdk/targetSdk 34、minSdk 24；無第三方函式庫。
推送到 `main` 後由 GitHub Actions 自動建置並發佈到 Releases。

## 已知限制
- 依賴系統設定頁的文字（支援 English／繁體中文／简体中文），不同廠牌或版本畫面不同時可能失敗；失敗時會用提示顯示卡住的畫面文字。
- 切換時畫面會短暫閃過設定頁。
- 部分銀行／支付 App 會偵測無障礙服務；不用時可到系統設定關閉。
- 只支援 Honolulu / Sydney。
