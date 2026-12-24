<p align="center">
  <img src="assets/logo.svg" width="104" alt="Photidy ロゴ">
</p>

<h1 align="center">Photidy</h1>

<p align="center"><b>Powerful underneath. Effortless on the surface.</b><br>
静かでプライバシー優先の Android 向け写真整理アプリ。</p>

<p align="center">
  <a href="../README.md">English</a> ·
  <a href="README.zh-CN.md">简体中文</a> ·
  <a href="README.zh-TW.md">繁體中文</a> ·
  <a href="README.de.md">Deutsch</a> ·
  <b>日本語</b> ·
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
  <a href="#-ダウンロード">📥 ダウンロード</a> ·
  <a href="#-できること">✨ 機能</a> ·
  <a href="#-プライバシーと権限">🔒 プライバシー</a> ·
  <a href="#-よくある質問">❓ FAQ</a> ·
  <a href="#-開発者向け">🧑‍💻 開発者</a>
</p>

---

Photidy は写真を消せと急かしません ☕️ 「残すか手放すか」を心地よいスワイプに変え、削除やアルバム移動は Android 本体の確認ダイアログに任せます。アカウントなし、広告なし、サブスクなし。写真は端末の中に留まります。

<p align="center">
  <img src="assets/screenshots/organizer.png" width="190" alt="スマートフォン：スワイプで整理">
  <img src="assets/screenshots/foldable-home.png" width="320" alt="折りたたみ：ホーム">
  <img src="assets/screenshots/tablet-timeline.png" width="390" alt="タブレット：タイムライン">
</p>

<p align="center"><sub>📱 スマートフォン · 📖 折りたたみ · 💻 タブレット — 同じ落ち着いたレイアウトがどの画面にも合わせて適応</sub></p>

<p align="center">
  <img src="assets/screenshots/timeline.png" width="180" alt="タイムライン">
  <img src="assets/screenshots/review.png" width="180" alt="削除リスト">
  <img src="assets/screenshots/insights.png" width="180" alt="振り返り">
  <img src="assets/screenshots/settings.png" width="180" alt="設定と 9 つのスタイル">
</p>

<p align="center"><sub>🗓️ タイムライン · 🗑️ 削除リスト · 📊 振り返り · 🎨 9 つのビジュアルスタイル</sub></p>

<p align="center">
  ⭐ <b>Photidy を気に入っていただけましたか？</b> プロジェクトにスターを付けてください。静かな写真整理アプリをより多くの人に見つけてもらえますし、<a href="#-コントリビュート">新しいコントリビューターもいつでも歓迎</a>しています。
</p>

## 📥 ダウンロード

最新の `Photidy-x.y.z.apk` を **[Releases](https://github.com/Foldable-Time/Photidy/releases/latest)** から入手してください。

| 項目 | 内容 |
| --- | --- |
| 📱 Android | Android 10（API 29）以上 |
| 📦 パッケージ | arm64-v8a / armeabi-v7a / x86 / x86_64 対応の単一ユニバーサル APK |
| 🚀 初回起動 | 写真へのアクセスを許可して、自分の写真を整理 |
| 💚 料金 | 永久無料。アカウント・広告・アプリ内課金なし |

インストール手順：

1. スマートフォンで APK をダウンロードします。
2. Android から求められたら、ブラウザまたはファイルマネージャーに「提供元不明のアプリ」のインストールを許可します。
3. Photidy を起動し、写真権限の案内が表示されたら許可します。写真はすべて端末内に留まります。

> 公式ビルドはプロジェクトのキーで署名されています。署名シークレットが未設定のビルドはファイル名が `-debug-signed` で終わり、テスト用のみです。

## ✨ できること

### 👆 整理

- ⬅️ **4 方向スワイプ**：左で削除リスト、右でキープ、上でお気に入り、下でアルバム選択。動作としきい値は設定で変更できます。
- 🍃 **既定では整理済みを除く**：同じアルバムをもう一度開いても最初からやり直しになりません。フィルターで全写真に戻せます。
- 🗂️ **まとめて選択**：スワイプせずに、グリッドで複数の写真をまとめてキープまたはマークできます。
- 🕘 **最近のフィルター**：直近 3 回の開始条件を記憶し、ワンタップで再利用できます。
- 🧭 **いつでも選び直し**：整理画面からフィルターに戻り、アルバムや並び順（ランダム含む）を変更できます。
- ↩️ **元に戻す**：スワイプをすぐ取り消せます。削除リスト内の写真は削除前に復元できます。

### 🖼️ 閲覧と検索

- 🗓️ **タイムライン**：月別と日別のグループ化を切り替えられ、右端のスクロールバーで任意の月や日へすばやく移動できます（ドラッグで閲覧、指を離すとその位置に移動）。日付のない写真は別グループになります。
- 🔍 **検索**：ファイル名、アルバム名、日付（`2026-11` など）で検索できます。
- ❤️ **お気に入り**：お気に入りの写真を見返したり、お気に入りだけを整理したりできます。
- 🔎 **写真の詳細**：写真を全画面表示し、ピンチズーム、ダブルタップズーム、パンニングが使えます。
- 🔁 **アルバムを選択**：整理する端末内のアルバムを設定で選べます。選択は再起動後も保持されます。
- 💫 **スワイプの手応え**：4 方向それぞれで写真に色付きの枠と対応アイコン（削除・キープ・お気に入り・アルバム）がはっきり表示され、指を離すとカードがスッと滑り出ます。スワイプごとに短い振動は 1 回だけで、設定でオフにできます。

### 📊 振り返り

- 📊 **振り返り**：構成リング、撮影月ごとの分布、ストレージ使用量、容量の大きいアルバム、削除リストから回収できる容量。スクリーンショットの枚数はファイル名とアルバム名のみを読み取ります。

### 🎨 外観と言語

- 🌗 **9 つの配色スタイル**：Liquid Glass（既定、柔らかな半透明素材と控えめなハイライト）、Swiss Minimal、Fluid Cloud、Editorial、Neo-Brutalist、ドラえもん、名探偵コナン、水墨画（画仙紙、淡墨と朱印）、青花磁器（白磁とコバルトブルー）。すべてのスタイルは配色のみで、装飾的な動きはなく即座に切り替わります。
- 🌙 **ダークモード**：システムに従う、ライト、ダークの 3 択。
- 🫧 **既定で静か**：ボタン・タブ・装飾のアニメーションはなく、棒グラフとカードの短い遷移のみ。システムの「アニメーションを減らす」に従います。
- 🌍 **9 言語**：簡体字中国語、繁体字中国語、英語、ドイツ語、日本語、韓国語、スペイン語、フランス語、イタリア語。アプリの言語はシステム言語と別に設定できます。
- ⬆️ **アップデート**：GitHub Releases を 1 日最大 1 回確認し、新しいバージョンがあればダイアログで知らせます。設定画面から更新の確認や手動チェックもできます。

## 🔒 プライバシーと権限

> **登録不要、アップロードなし、広告なし、解析・クラッシュレポート SDK なし。** ネットワーク通信は GitHub Releases でアプリの更新を確認するときのみです。

| 権限 | 用途 |
| --- | --- |
| `READ_MEDIA_IMAGES` / `READ_MEDIA_VIDEO` | Android 13+ で写真と動画を読む |
| `READ_MEDIA_VISUAL_USER_SELECTED` | Android 14+ の「選択した写真のみ」に対応 |
| `READ_EXTERNAL_STORAGE` | Android 10–12 で写真を読む |
| `INTERNET` | GitHub Releases でアプリの更新を確認するときのみ使用 |
| `VIBRATE` | オプションのスワイプ触覚フィードバックのみ。設定でオフにできます |

権限が拒否された場合や一部の写真だけが共有された場合は、空のライブラリや誤った枚数を表示せず、状態を明示します。

Photidy がファイルを直接編集することはありません。削除やアルバム移動は UI でキューに入れ、Android のシステムダイアログで 1 件ずつ確認します。システムが成功を返したときだけ状態を更新して再スキャンします。システムのゴミ箱内の写真は Android の猶予期間内なら復元でき、削除リスト画面に復元可能な枚数と残り日数が表示されます。

ローカルの補助機能はすべてメタデータのみを使用します — 画像のデコードなし、モデルファイルなし。ネットワーク通信は GitHub Releases で新しいバージョンを確認するときのみで、写真や個人データは送信されません。スクリーンショットの枚数はファイル名とアルバム名のみを読み取ります。

## ❓ よくある質問

**写真はどこかにアップロードされますか？** 🌐
いいえ。アップロードするコードパスはありません。Photidy が通信するのは GitHub Releases でアプリの更新を確認するときだけです。

**削除した写真は復元できますか？** 🗑️
削除は Android のシステムゴミ箱を通ります。復元できるかは OS のバージョンと残り時間次第です。Photidy は削除リストに残り日数を表示しますし、端末のギャラリーのゴミ箱からも復元できます。

**なぜ写真権限が必要ですか？** 🔐
ライブラリを読むために必要です。一部の写真だけ許可しても動作し、アプリは見える範囲で動き、状態を説明します。

**Android 10 で使えますか？** 📱
はい。整理、閲覧、検索、お気に入り、振り返りはすべて動きます。システム確認付きの削除とアルバム移動は Android 11 以上が必要で、それより古い端末ではファイルに触れず計画だけを記録します。

**インストール時に「提供元不明」と出るのはなぜ？** ⚠️
APK はアプリストアではなく GitHub Releases から直接取得するため、Android が一度だけ確認を求めます。

## ⚠️ 既知の制限

- Android 14 以降で「一部の写真のみ許可」を選ぶと、Photidy は共有された写真だけを表示・整理し、それ以外はどの画面にも表示されません。
- 削除は Android のシステム ゴミ箱を経由します。システムの保持期間内に復元できるかどうかは Android のバージョンと設定によって異なります。
- ライブラリのスキャンは最大 20,000 枚の写真と 200 個のアルバムまでです。それ以上は読み込まれません。
- アルバムへの移動には Android 11 以降と書き込み可能なシステム アルバムが必要です。Android 10 では整理プランの記録のみ行います。

## 🧑‍💻 開発者向け

ビルド手順、モジュール境界、デザイントークン、リリースパイプラインは **[DEVELOPMENT.md](DEVELOPMENT.md)**（中国語）にまとめています：

- 🛠️ 必要環境、ビルド・テストコマンド
- 🧱 モジュール構成と依存の向き
- 🎨 デザインシステムとモーションのルール
- 🔐 署名、`dev → main` リリースフロー、GitHub Actions

## 🤝 コントリビュート

**新しいコントリビューターを歓迎します！** コード、新しい言語、ビジュアルスタイル、ドキュメント、丁寧な不具合報告のどれでも Photidy をより良くできます 🎉

Photidy が役に立ったら、GitHub で [⭐ スター](https://github.com/Foldable-Time/Photidy/stargazers) を付けていただけると嬉しいです。スターはプロジェクトを多くの人に知ってもらい、開発を続ける力になります。また、[開発者にコーヒーを一杯](https://www.buymeacoffee.com/fdjiehuae) ☕️ おごることもできます。

まずは [DEVELOPMENT.md](DEVELOPMENT.md) と [../.trae/rules/project_rules.md](../.trae/rules/project_rules.md) をお読みください。モジュール境界、プライバシールール、テストは必須です。

- 🌿 機能と修正は `dev` に入れ、`main` へ直接プッシュしない
- 🧪 セッションエンジン、フィルター、統計、タイムラインの変更にはユニットテストが必要
- 🚫 解析 SDK なし、写真アップロードなし、不要な権限なし

## 📄 ライセンスと組織

Photidy は **[MIT + NO CLAUDE License (MITNC-1.0)](../LICENSE)** © 2026 Foldable Time で公開されています。

**Anthropic, PBC** とその関連会社（Claude、Claude Code、関連するクローラーや学習・評価パイプラインを含む）を除くすべての人に MIT 同等の許諾を与えます。全文は [LICENSE](../LICENSE) を参照してください。

Photidy は [Foldable Time](https://github.com/Foldable-Time) がメンテナンスするオープンソース組織です。良いツールは静かで、無料で、プライバシーを尊重すべきだと考えています。トラッキングなし、サブスクなし、写真が端末の外に出ることもありません。組織ページでほかのプロジェクトもご覧いただけますし、Issue や Pull Request で Photidy の改善に参加できます。
