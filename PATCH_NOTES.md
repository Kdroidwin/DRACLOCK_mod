# パッチ記録

- `AndroidManifest.xml`: `resizeableActivity=true` を設定し、各Activityの固定 `screenOrientation` 指定を削除。Application を `FullScreenApplication` に変更。
- `classes2.dex`: 設定入口ボタンと画面切替検出を追加。設定変更後はActivityを再生成し、AndroidにSurfaceViewの生成・破棄通知を正しい順序で行わせる。
- `FullScreenApplication`: 全Activityに没入型全画面表示を適用。ナビゲーションバーが通常時に画面領域を占めないようにする。
- 元APKの `classes.dex`、Androidリソース、素材を土台にしています。公開前にTweet機能のコードから埋め込みOAuth秘密情報を除去しました。
- Tweet投稿の認証には使えない場合があります。
- Release APKはローカル生成の署名鍵で署名。署名鍵とパスワードは公開物に含めない。

Javaソースとパッチ記録を公開しています。元APKがこのリポジトリにないため、このリポジトリ単体での再ビルド手順は含めていません。
