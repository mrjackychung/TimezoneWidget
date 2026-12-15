# Honolulu Time Widget
桌面小工具：顯示 Honolulu 時間，點擊後把系統時區切到 Pacific/Honolulu；再點一下切回 Australia/Sydney（來回切換）。

Android 不允許一般 App 直接改系統時區，需要一次性用 adb 授權：

    adb shell pm grant com.mrjackychung.tzwidget android.permission.SET_TIME_ZONE
    adb shell pm grant com.mrjackychung.tzwidget android.permission.WRITE_SECURE_SETTINGS

未授權時，點擊會跳到系統「日期與時間」設定頁。APK 在 Releases 下載。
