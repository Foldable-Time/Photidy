<p align="center">
  <img src="assets/logo.svg" width="104" alt="Photidy logo">
</p>

<h1 align="center">Photidy · 相簿輕理</h1>

<p align="center"><b>Powerful underneath. Effortless on the surface.</b><br>
一款安靜、精緻、隱私優先的 Android 本機相片整理應用程式。</p>

<p align="center">
  <a href="../README.md">English</a> ·
  <a href="README.zh-CN.md">简体中文</a> ·
  <b>繁體中文</b> ·
  <a href="README.de.md">Deutsch</a> ·
  <a href="README.ja.md">日本語</a> ·
  <a href="README.ko.md">한국어</a> ·
  <a href="README.es.md">Español</a> ·
  <a href="README.fr.md">Français</a> ·
  <a href="README.it.md">Italiano</a>
</p>

<p align="center">
  <a href="https://github.com/Foldable-Time/Photidy/releases/latest"><img alt="Latest release" src="https://img.shields.io/github/v/release/Foldable-Time/Photidy?label=release&color=6b8f7a"></a>
  <a href="https://github.com/Foldable-Time/Photidy/stargazers"><img alt="Stars" src="https://img.shields.io/github/stars/Foldable-Time/Photidy?color=6b8f7a"></a>
  <a href="../LICENSE"><img alt="License: MIT + NO CLAUDE (MITNC-1.0)" src="https://img.shields.io/badge/license-MIT%20%2B%20NO%20CLAUDE%20(MITNC--1.0)-6b8f7a"></a>
  <img alt="Android 10+" src="https://img.shields.io/badge/Android-10%2B-6b8f7a">
  <img alt="Kotlin + Compose" src="https://img.shields.io/badge/Kotlin-Compose-6b8f7a">
  <img alt="On-device" src="https://img.shields.io/badge/privacy-on--device-6b8f7a">
  <img alt="Languages" src="https://img.shields.io/badge/languages-9-6b8f7a">
</p>

<p align="center">
  <a href="#-下載">📥 下載</a> ·
  <a href="#-能做什麼">✨ 功能</a> ·
  <a href="#-隱私與權限">🔒 隱私</a> ·
  <a href="#-常見問題">❓ 常見問題</a> ·
  <a href="#-開發者">🧑‍💻 開發者</a>
</p>

---

Photidy 不會催你清空相簿 ☕️ 它把「這張要不要留下」變成一次舒服的滑動，把重複、截圖、連拍這些瑣碎判斷藏進背景，把刪除與移動交還給 Android 系統確認。沒有帳號、沒有廣告、沒有訂閱，相片始終留在你的裝置上。

<p align="center">
  <img src="assets/screenshots/organizer.png" width="190" alt="手機：滑動整理">
  <img src="assets/screenshots/foldable-home.png" width="320" alt="摺疊螢幕：首頁">
  <img src="assets/screenshots/tablet-timeline.png" width="390" alt="平板：時間軸">
</p>

<p align="center"><sub>📱 手機 · 📖 摺疊螢幕 · 💻 平板 —— 同一套安靜版面，自動適應每種螢幕</sub></p>

<p align="center">
  <img src="assets/screenshots/timeline.png" width="180" alt="時間軸">
  <img src="assets/screenshots/review.png" width="180" alt="待刪除清單">
  <img src="assets/screenshots/insights.png" width="180" alt="回顧與洞察">
  <img src="assets/screenshots/settings.png" width="180" alt="設定與七套主題">
</p>

<p align="center"><sub>🗓️ 時間軸 · 🗑️ 待刪除清單 · 📊 回顧與洞察 · 🎨 七套視覺風格</sub></p>

<p align="center">
  ⭐ <b>喜歡 Photidy 嗎？</b> 給專案點個 Star，讓更多人發現這款安靜的照片整理工具；也隨時<a href="#-參與貢獻">歡迎新朋友一起參與貢獻</a>。
</p>

## 📥 下載

前往 **[Releases](https://github.com/Foldable-Time/Photidy/releases/latest)** 下載最新的 `Photidy-x.y.z.apk`。

| 項目 | 說明 |
| --- | --- |
| 📱 系統版本 | Android 10（API 29）以上 |
| 📦 安裝包 | 單一通用 APK，涵蓋 arm64-v8a / armeabi-v7a / x86 / x86_64 |
| 🚀 首次啟動 | 授權相片存取權限後直接整理自己的相簿 |
| 💚 費用 | 永久免費，無帳號、無廣告、無內購 |

安裝步驟：

1. 在手機上下載 APK；
2. 開啟檔案時若提示「未知來源」，允許目前的瀏覽器或檔案管理員安裝應用程式；
3. 啟動後依引導授予相片存取權限，所有內容都留在本機。

> 正式版本使用專案簽名金鑰；如果某次建置未設定簽名，產物檔名會帶 `-debug-signed`，僅供測試安裝。

## ✨ 能做什麼

### 👆 整理

- ⬅️ **四向滑動**：左滑待刪除、右滑保留、上滑收藏、下滑選相簿，四個方向的動作與觸發門檻都可以在設定裡修改。
- 🍃 **預設只看沒整理過的相片**：第二次開啟同一個相簿不會從頭再來，可在篩選頁切回全部相片。
- 🗂️ **批次多選**：不想逐張滑時，進入格狀檢視一次保留或標記多張。
- 🕘 **最近篩選**：自動記住最近 3 次開始整理時的條件，一鍵重複使用。
- 🧭 **隨時退出重選**：整理頁頂部可返回篩選頁，重新挑選相簿或更換排序方式（含隨機順序）。
- ↩️ **復原**：滑錯了可以立即撤回；待刪除清單裡的相片在刪除前都能拿回來。

### 🖼️ 瀏覽與搜尋

- 🗓️ **時間軸**：可在按月與按天分組間切換，右側滑塊可快速拖曳定位到任意月份或日期（拖曳瀏覽、放手停靠），未標註日期的相片單獨歸組。
- 🔍 **搜尋**：依檔名、相簿名、日期（如 `2026-11`、`2026年11月`）或畫面內容搜尋；開啟本機 AI 辨識後，輸入「貓」「海邊」「汽車」等詞就能找到對應相片，支援 9 種語言同義詞。
- ❤️ **收藏檢視**：集中檢視收藏相片，也可以只整理收藏。
- 🔎 **相片詳情**：點擊大圖進入全螢幕，雙指縮放、雙點放大、拖曳平移。
- 🔁 **自選相簿**：可在設定裡選擇要整理的本機相簿，冷啟動會恢復上次的選擇。
- 💫 **滑動手勢**：四個方向都會在相片上顯示清晰的彩色邊框與對應圖示（刪除、保留、收藏、相簿），鬆手後卡片乾淨俐落地滑出，每次滑動只震動一次，可在設定中關閉。

### 🧠 智慧整理

- 🏷️ **本機中繼資料篩選**：截圖、連拍、長影片、大檔案、可能重複，預設只讀檔名、大小、解析度與拍攝時間，不連網（僅近似重複會在本機解碼極小縮圖計算雜湊）。
- 👯 **重複相片比對**：依大小與解析度找出完全相同的副本，也會在本機計算 64 位元感知雜湊，辨識縮放或重新壓縮後的相似相片；預設優先保留收藏、其次較新的相片，其餘一鍵加入待刪除，並支援原地復原。
- 🤖 **可選本機 AI 辨識**：輕量 / 均衡 / 精準三檔模型（約 4 / 6 / 8 MB，預設均衡），辨識 36 類常見內容；首次開啟會在背景掃完整個相片庫，之後只處理新增相片，切換檔位會自動用新模型重新辨識。全程在本機執行，模型可隨時刪除。
- 📊 **回顧與洞察**：相片組成環、每月拍攝分布、儲存空間使用量、最佔空間的相簿、待刪除與重複相片可回收的空間。

### 🎨 外觀與語言

- 🌗 **七套視覺風格**：Swiss Minimal（瑞士/包浩斯）、Liquid Glass（柔和半透明材質與輕高光）、Fluid Cloud、Editorial（雜誌紙感）、Neo-Brutalist（新粗野）、哆啦A夢、名偵探柯南。每套都有獨立配色，無裝飾性動效，切換即時生效。
- 🌙 **深色模式**：跟隨系統、淺色、深色三檔。
- 🫧 **預設安靜**：按鈕、標籤與裝飾皆無動效，僅保留短暫的長條圖與卡片過渡，並遵循系統「減少動態效果」。
- 🌍 **9 種語言**：简体中文、繁體中文、English、Deutsch、日本語、한국어、Español、Français、Italiano。語言可單獨設定，不跟隨系統也沒問題。

## 🔒 隱私與權限

> **不需要註冊，不上傳相片，不接入廣告、分析或崩潰回報 SDK。** 唯一使用網路的地方是下載那個可選的本機 AI 模型。

| 權限 | 用途 |
| --- | --- |
| `READ_MEDIA_IMAGES` / `READ_MEDIA_VIDEO` | Android 13+ 讀取本機相片與影片 |
| `READ_MEDIA_VISUAL_USER_SELECTED` | Android 14+ 支援「僅選擇部分相片」的授權方式 |
| `READ_EXTERNAL_STORAGE` | Android 10–12 讀取相片 |
| `INTERNET` | 僅用於下載可選 AI 模型，不上傳任何資料 |
| `VIBRATE` | 僅用於可選的滑動觸覺回饋，可在設定中關閉 |

權限被拒絕或只授權了部分相片時，應用程式會明確說明目前狀態，而不是顯示成空相簿或報出錯誤的相片數量。

刪除與相簿移動都不會由應用程式直接改檔案：先在你確認的介面裡標記，再透過 Android 系統對話框逐次確認，只有系統回傳成功才會更新介面並重新掃描。系統回收桶裡的相片仍可在 Android 允許的時間內復原，待刪除頁會提示還能復原多少張、還剩幾天。

智慧篩選預設只使用中繼資料；近似重複辨識會在本機背景解碼一張很小（9×8）的縮圖計算感知雜湊，結果只保存在本機、絕不上傳。本機 AI 推論全程在裝置上完成；模型檔案保存在應用程式私有目錄，刪除應用程式即一併清除。

## ❓ 常見問題

**會把我的相片傳到伺服器嗎？** 🌐
不會。應用程式沒有上傳程式路徑，唯一的網路請求是下載可選的 AI 模型檔案。

**刪除的相片還能復原嗎？** 🗑️
刪除會進入 Android 系統回收桶，能否復原取決於系統版本與剩餘時間。Photidy 會在待刪除頁提示剩餘天數；也可以直接在系統相簿的回收桶裡復原。

**為什麼一定要相片權限？** 🔐
讀取相簿內容必須有授權。你可以只授權部分相片，應用程式會依實際可見範圍運作並說明狀態。

**Android 10 能用嗎？** 📱
可以。整理、瀏覽、搜尋、收藏、洞察都可用；真實刪除與相簿移動的系統確認介面需要 Android 11 以上，舊系統上只記錄整理計畫，不改動檔案。

**AI 辨識可以不用嗎？** 🤖
可以，預設關閉。不開啟時不下載模型、不申請額外能力，其他智慧篩選只依賴中繼資料。

**為什麼安裝時提示「未知來源」？** ⚠️
APK 直接從 GitHub Releases 安裝，不經過應用程式商店，Android 會要求你手動允許一次。

## ⚠️ 已知限制

- Android 14+ 選擇「僅允許部分照片」時，Photidy 只能看到並整理你勾選的照片，其餘照片不會出現在任何頁面。
- 刪除會經過 Android 系統回收站，能否在系統保留期限內復原取決於 Android 版本與系統設定。
- 單次掃描最多載入 20,000 張照片與 200 個相冊，超出部分不會進入整理清單。
- 相冊移動需要 Android 11+ 且目標相冊在系統中可寫入；Android 10 上只記錄整理計畫，不移動檔案。

## 🧑‍💻 開發者

想自己編譯、了解模組結構、視覺權杖或發布流程？所有技術細節都在 **[DEVELOPMENT.md](DEVELOPMENT.md)**：

- 🛠️ 環境需求、建置與測試指令
- 🧱 模組邊界與依賴方向
- 🎨 設計系統與動效約束
- 🔐 簽名設定、`dev → main` 發布流程與 GitHub Actions

## 🤝 參與貢獻

**歡迎新朋友加入貢獻！** 無論是程式碼、新語言、新視覺風格、文件，還是用心的問題回報，都能幫助 Photidy 變得更好 🎉

如果 Photidy 對你有幫助，也請考慮在 GitHub 上給它一個 [⭐ Star](https://github.com/Foldable-Time/Photidy/stargazers)——Star 能讓更多人發現這個專案，也是持續維護的動力。

開始之前請先閱讀 [DEVELOPMENT.md](DEVELOPMENT.md) 與 [../.trae/rules/project_rules.md](../.trae/rules/project_rules.md)：模組邊界、隱私約束與測試要求都是硬性的。

- 🌿 功能與修正合併到 `dev` 分支，不直接推 `main`
- 🧪 工作階段狀態機、篩選、統計、去重與時間軸的改動需要補充單元測試
- 🚫 不引入分析 SDK，不上傳相片，不新增非必要權限

## 📄 授權與組織

Photidy 採用 **[MIT + NO CLAUDE 授權（MITNC-1.0）](../LICENSE)** 發布，© 2026 Foldable Time。

它向所有人授予 MIT 風格的授權，但明確排除 **Anthropic, PBC** 及其關聯方——包括 Claude、Claude Code 及相關爬蟲、訓練與評測管線。完整條款見 [LICENSE](../LICENSE)。

Photidy 由開源組織 [Foldable Time](https://github.com/Foldable-Time) 維護。我們相信好工具應該安靜、免費、尊重隱私：不追蹤、不訂閱、不把你的相片帶離裝置。歡迎到組織主頁看看我們的其他專案，或透過 Issue / PR 一起改進 Photidy。
