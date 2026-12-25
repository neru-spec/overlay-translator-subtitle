# overlay-translator 字幕読み上げ改造版（v0.4.8ベース）

ブラウザ動画の日本語字幕をOCRし、翻訳せず原文のまま自動で読み上げます。
日本語字幕のみ・字幕エリア自動判定・通常1.7倍速／追いつき上限2.5倍速。
読み上げは途中で切らず、到着順（FIFO）に最後まで読みます。
一時停止／再開・スキップ・全停止は画面下部の字幕バーから操作できます。

## ビルド方法A: GitHub Actions（推奨・PCにAndroid Studio不要）

1. このソース一式を自分のGitHubリポジトリへpushする
   （公開リポジトリにするとソースが公開されます。非公開でもビルドできます）。
   注意: zipには `third_party/llama.cpp`（git submodule）の中身は含まれていません。
   push前に、上流 v0.4.8 を `git clone --recurse-submodules` したフォルダへ
   このzipを上書き展開するか、`third_party/llama.cpp` を submodule として
   追加してください（.gitmodules は同梱済み。固定commitは 620d2225cc436ab0b001e3200e590e3b286ef9ab です。最新版を掴むとビルドが壊れる場合があります）。
   手動実行（Run workflow）はデフォルトブランチにworkflowがある場合のみ使えます。
2. リポジトリの「Actions」タブ →「Build APK」→「Run workflow」。
3. 完了後、実行結果ページ下部の Artifacts から
   `overlay-translator-subtitle-apk` をダウンロードし、中のAPKをAndroidへ入れる。

## ビルド方法B: Windows + Android Studio

1. Android Studio（JDK 17同梱版）をインストールする。
2. 上流を `git clone --recurse-submodules` したフォルダへこのzipを上書き展開し、Android Studio で開く（Open）。zip単体では submodule が無くビルドできません。
3. SDK Manager で Android 15（API 35）、NDK 26.1.10909125、CMake 3.22.1 を入れる。
4. メニュー Build → Build APK(s)。完了通知の「locate」からAPKを取り出す
   （`app\build\outputs\apk\debug\` 配下）。

## インストールと初回設定

1. APKをAndroid端末で開いてインストール（不明なアプリの許可を求められたら許可）。
2. 初回起動: 字幕読み上げの確認画面を進める。
3. 「開始」を押すと「他のアプリの上に表示」の許可を求められるので許可する。
4. Androidの画面キャプチャ確認（MediaProjection）を許可する。
5. 日本語の音声合成（TTS）データが端末にない場合は、
   Android設定 → ユーザー補助／音声合成 で日本語音声を入れる。
   （日本語OCRモデルはアプリ同梱のため追加ダウンロードは不要な想定）

## 毎回の使い方

1. アプリで「開始」を1回押す。
2. 画面キャプチャ確認を1回許可する。
3. ブラウザで動画を再生する。字幕が出ると自動で読み上げ、
   読み上げ中の字幕だけが画面下部に表示されます。

設定画面の「字幕読み上げ」でON/OFF・通常速度・追いつき上限・
安定判定待ち時間・字幕エリアを変更できます。OFFにすると元の翻訳アプリに戻ります。

## 注意

- この改造版はAPKビルドと実機確認が未実施の状態で納品されています。
  ビルドエラーや実機での不具合が出たら、エラー文をそのまま送ってください。
- 元アプリ: https://github.com/ciddwd/overlay-translator （Apache License 2.0）
