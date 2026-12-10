# パッチ記録

- `AndroidManifest.xml`: `resizeableActivity=true` を設定し、各Activityの固定 `screenOrientation` 指定を削除。
- `classes2.dex`: `PatchedMainActivity` を追加。設定入口ボタンを表示し、設定値が変わった際に既存の `CharacterSurfaceView` を再初期化。
- 元APKの `classes.dex`、Androidリソース、素材を土台にしています。公開前にTweet機能のコードから埋め込みOAuth秘密情報を除去しました。
- Tweet投稿の認証には使えない場合があります。
- Release APKはローカル生成の署名鍵で署名。署名鍵とパスワードは公開物に含めない。

Javaソースとパッチ記録を公開しています。元APKがこのリポジトリにないため、このリポジトリ単体での再ビルド手順は含めていません。
