# DRACLOCK_mod

Androidアプリ DRACLOCK 1.1（`jp.co.yuzusoft.draclock`）向けの互換性修正です。

## 修正内容

- メイン画面に「設定」ボタンを追加し、既存の設定一覧を開けるようにしました。
- キャラ・衣装・表情・背景を変更した後、メイン画面の表示を再読込します。
- アプリをリサイズ可能にし、縦向き固定を解除しました。縦長スマートフォン、タブレット、折りたたみ端末の画面比率に合わせて表示できます。

`maxAspectRatio` は画面比率の上限を設定する属性で、リサイズ可能なアプリでは無視されます。このmodでは比率の上限を設けず、リサイズ可能にしています。

## Release APK

[`DRACLOCK_mod.apk` は GitHub Releases](https://github.com/Kdroidwin/DRACLOCK_mod/releases) から取得できます。APKはGitの履歴には含めず、Release資産として公開します。

元アプリと同じパッケージ名を使います。mod版は別の署名鍵で署名しているため、異なる署名の元アプリへ上書きインストールできません。元アプリをアンインストールしてから入れる場合、保存データが削除されることがあります。

公開APKから元アプリに埋め込まれていたTwitter OAuth秘密情報を除去しました。そのため、Tweet投稿機能は認証できない場合があります。

## ソース

`src/main/java/jp/co/yuzusoft/draclock/activity/PatchedMainActivity.java` に画面ボタンと表示更新の追加処理があります。元アプリのコンパイル済みコード、Androidリソース、画像・音声素材はGitリポジトリに含めていません。
