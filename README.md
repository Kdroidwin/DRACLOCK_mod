# DRACLOCK_mod

Androidアプリ DRACLOCK 1.1（`jp.co.yuzusoft.draclock`）向けの互換性修正です。

## 修正内容

- メイン画面に「設定」ボタンを追加し、既存の設定一覧を開けるようにしました。
- キャラ・衣装・表情・背景を変更した後、メイン画面を再生成して表示を更新します。SurfaceView のコールバックを直接呼び出さないため、切替時に描画状態が壊れる問題を避けます。
- 初回起動時に SurfaceView のレイアウト後の実寸を描画バッファへ設定します。
- アプリをリサイズ可能にし、縦向き固定を解除しました。縦長スマートフォン、タブレット、折りたたみ端末の画面比率に合わせて表示できます。
- メイン画面をシステムバーの背面まで広げ、SurfaceView の描画サイズも実際の画面サイズに同期します。ナビゲーションバーの下に残る黒い帯をなくし、端からスワイプするとシステムバーが透明で一時的に重なって表示されます。

`maxAspectRatio` は画面比率の上限を設定する属性で、リサイズ可能なアプリでは無視されます。このmodでは比率の上限を設けず、リサイズ可能にしています。

## Release APK

[`DRACLOCK_mod.apk` は GitHub Releases](https://github.com/Kdroidwin/DRACLOCK_mod/releases) から取得できます。APKはGitの履歴には含めず、Release資産として公開します。

元アプリと同じパッケージ名を使います。mod版は別の署名鍵で署名しているため、異なる署名の元アプリへ上書きインストールできません。元アプリをアンインストールしてから入れる場合、保存データが削除されることがあります。

公開APKから元アプリに埋め込まれていたTwitter OAuth秘密情報を除去しました。そのため、Tweet投稿機能は認証できない場合があります。

## ソース

`src/main/java/jp/co/yuzusoft/draclock/activity/PatchedMainActivity.java` と `src/main/java/jp/co/yuzusoft/draclock/application/FullScreenApplication.java` に画面ボタン、画面更新、没入型表示の追加処理があります。元アプリのコンパイル済みコード、Androidリソース、画像・音声素材はGitリポジトリに含めていません。
